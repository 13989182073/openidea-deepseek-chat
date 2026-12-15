# -*- coding: utf-8 -*-
import sys
sys.stdout.reconfigure(encoding="utf-8", errors="replace")
from loguru import logger
logger.remove()
from androguard.misc import AnalyzeAPK
apk, dexes, dx = AnalyzeAPK(r"C:\Users\15526\analysis_dl\AvalonLite.apk")
for m in dx.get_methods():
    name = m.get_method().get_name()
    cls = m.get_method().get_class_name()
    if name in ("kick","startDrive","ensure") or (cls.endswith("FwScripts;") and name=="ensure"):
        print("METHOD", cls, name, "xref_from:", len(m.get_xref_from()))
        for ref, off in m.get_xref_from():
            print("   called from:", ref.get_class_name(), ref.get_name(), ref.get_descriptor(), "off", off)
