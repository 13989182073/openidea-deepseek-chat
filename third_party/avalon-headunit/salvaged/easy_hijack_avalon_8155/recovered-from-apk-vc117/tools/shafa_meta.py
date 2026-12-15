# -*- coding: utf-8 -*-
import sys
sys.stdout.reconfigure(encoding="utf-8", errors="replace")
from loguru import logger
logger.remove()
from androguard.core.apk import APK
a = APK(sys.argv[1])
print("package:", a.get_package())
print("app_name:", a.get_app_name())
print("version:", a.get_androidversion_name(), a.get_androidversion_code())
print("min/target sdk:", a.get_min_sdk_version(), a.get_target_sdk_version())
print("main activity:", a.get_main_activity())
print("permissions:")
for p in sorted(a.get_permissions()): print(" ", p)
print("activities:", len(a.get_activities()), "services:", len(a.get_services()), "receivers:", len(a.get_receivers()), "providers:", len(a.get_providers()))
for c in a.get_certificates():
    print("cert subject:", c.subject.human_friendly, "| issuer:", c.issuer.human_friendly)
    print("cert sha256:", c.sha256.hex())
print("manifest app attrs:", {k:v for k,v in a.get_android_manifest_attributes("application").items()} if hasattr(a,"get_android_manifest_attributes") else "")
xml = a.get_android_manifest_axml().get_xml().decode("utf-8","replace")
import re
for line in xml.splitlines():
    if any(k in line for k in ["package=","versionName","uses-permission","exported=\"true\"","android:name=\"com.shafa","android:name=\"com.umeng","android:name=\"com.tencent","android:name=\"com.baidu","android:name=\"cn.jpush","android:name=\"com.igexin"]):
        print(line.strip()[:220])
