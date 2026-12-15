# -*- coding: utf-8 -*-
import sys
sys.stdout.reconfigure(encoding='utf-8', errors='replace')
from loguru import logger
logger.remove()
from androguard.core.apk import APK
from androguard.core.dex import DEX

path = sys.argv[1]
a = APK(path)

print("== BASIC ==")
for label, fn in [
    ("package", a.get_package),
    ("app_name", a.get_app_name),
    ("version_name", a.get_androidversion_name),
    ("version_code", a.get_androidversion_code),
    ("min_sdk", a.get_min_sdk_version),
    ("target_sdk", a.get_target_sdk_version),
    ("effective_target_sdk", a.get_target_sdk_version),
    ("main_activity", a.get_main_activity),
    ("debuggable", lambda: a.get_attribute_value("application", "debuggable")),
    ("sharedUserId", lambda: a.get_attribute_value("manifest", "sharedUserId")),
    ("usesCleartextTraffic", lambda: a.get_attribute_value("application", "usesCleartextTraffic")),
    ("allowBackup", lambda: a.get_attribute_value("application", "allowBackup")),
]:
    try:
        print(f"{label}: {fn()}")
    except Exception as e:
        print(f"{label}: ERR {e}")

print("\n== PERMISSIONS ==")
for p in sorted(a.get_permissions()):
    print(" ", p)
print("\n== DECLARED PERMISSIONS ==")
for p in a.get_declared_permissions():
    print(" ", p)

print("\n== COMPONENTS ==")
for kind, getter in [("activity", a.get_activities), ("service", a.get_services),
                     ("receiver", a.get_receivers), ("provider", a.get_providers)]:
    print(f"-- {kind} --")
    for name in getter():
        print(" ", name)
        try:
            print("   exported:", a.get_element(kind, name).get("android:exported"))
        except Exception:
            pass

print("\n== MANIFEST XML (decoded) ==")
try:
    xml = a.get_android_manifest_axml().get_xml()
    print(xml.decode("utf-8", "replace")[:12000])
except Exception as e:
    print("manifest decode err:", e)

print("\n== CERTIFICATES ==")
try:
    for c in a.get_certificates():
        print(" subject:", c.subject, "| issuer:", c.issuer, "| serial:", c.serial_number)
        print(" sha256:", c.sha256.hex() if hasattr(c, "sha256") else "")
except Exception as e:
    print("cert err:", e)

print("\n== DEX CLASSES/METHODS ==")
for d in a.get_all_dex():
    dx = DEX(d)
    print("dex size:", len(d), "strings:", len(dx.get_strings()))
    for cls in dx.get_classes():
        print("CLASS", cls.get_name(), "super:", cls.get_superclassname())
        for m in cls.get_methods():
            print("   method:", m.get_name(), m.get_descriptor())
            code = m.get_code()
            if code:
                for ins in code.get_bc().get_instructions():
                    print("      ", ins.get_name(), ins.get_output())
        for f in cls.get_fields():
            print("   field:", f.get_name(), f.get_descriptor())

print("\n== ALL STRINGS (filtered interesting) ==")
strings = set()
for d in a.get_all_dex():
    dx = DEX(d)
    for s in dx.get_strings():
        strings.add(str(s))
for s in sorted(strings):
    if any(k in s.lower() for k in ["http", "sdcard", "sh", "prop", "settings", "appops", "pm ", "am ", "accessibility", "install", "avalon", "fw", "firewall", "miui", "net", "wifi", "ethernet", "shell", "su", "root", "update", "store", "shafa", "ota", "debug", "desaysv"]):
        print(" ", repr(s))
