#!/usr/bin/env python3
"""FAIL if the plugin, repo or package can persist or leak an API key.

The plugin must use the host's secret store only:
  * secret_is_set(names) for presence
  * {{secret:<name>}} placeholders in request headers
It must never call secret_set/secret_get, write a key to storage, log one, or
ask for one in the WebView/settings.
"""
import re
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
failures: list[str] = []


def fail(message: str) -> None:
    failures.append(message)


rust_files = sorted((ROOT / "rust/src").glob("*.rs"))
for path in rust_files:
    text = path.read_text(encoding="utf-8")
    if "secret_set" in text or "secret_get" in text:
        fail(f"{path}: calls secret_set/secret_get; use secret_is_set + placeholders")
    for line in text.splitlines():
        if "storage::set" in line or "storage_set" in line:
            low = line.lower()
            if "secret" in low or "authorization" in low or "api-key" in low:
                fail(f"{path}: storage write mentions a secret: {line.strip()}")
    for match in re.finditer(r"Authorization", text):
        block = text[match.start() : match.start() + 320]
        if "{{secret:" not in block and "{{{{secret:" not in block:
            fail(f"{path}: Authorization header without a secret placeholder")
    for match in re.finditer(r"sk-[A-Za-z0-9_-]{16,}", text):
        fail(f"{path}: looks like a live API key: {match.group(0)[:10]}…")

page = ROOT / "plugin/web/index.html"
text = page.read_text(encoding="utf-8")
if re.search(r'<input[^>]*(type="password"|id="[^"]*key|name="[^"]*key)', text, re.I):
    fail(f"{page}: has a key/password input; keys belong in IDE Secrets")

settings = ROOT / "plugin/settings/general.json"
if re.search(r'"(api[_-]?key|apikey|password)"\s*:', settings.read_text(encoding="utf-8"), re.I):
    fail(f"{settings}: has an API key/password setting")

try:
    tracked = subprocess.check_output(["git", "ls-files"], cwd=ROOT, text=True).splitlines()
except Exception as error:  # noqa: BLE001 - report and keep checking
    tracked = []
    fail(f"git ls-files failed: {error}")

for name in tracked:
    low = name.lower()
    if low.startswith(".secrets/") or low.endswith(".key") or "publisher.key" in low or "credential" in low:
        fail(f"git tracks a secret-looking file: {name}")

packages = sorted((ROOT / "dist").glob("*.oiplugin"))
for package in packages:
    try:
        with zipfile.ZipFile(package) as archive:
            for name in archive.namelist():
                low = name.lower()
                if low.startswith(".secrets") or low.endswith(".key") or "publisher.key" in low or "credential" in low:
                    fail(f"{package.name}: ships {name}")
    except zipfile.BadZipFile:
        fail(f"{package}: not a zip")

if failures:
    print("SECRET AUDIT FAILED")
    for message in failures:
        print(" -", message)
    sys.exit(1)

print(
    f"PASS: {len(rust_files)} Rust files, {len(tracked)} tracked files, "
    f"{len(packages)} package(s) checked."
)
print("The plugin uses host secrets only: secret_is_set + {{secret:...}} placeholders.")
