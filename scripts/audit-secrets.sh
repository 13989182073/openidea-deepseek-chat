#!/usr/bin/env bash
# FAIL if the plugin, repo or package can persist or leak an API key.
set -euo pipefail
cd "$(dirname "$0")/.."
python -I scripts/audit-secrets.py
