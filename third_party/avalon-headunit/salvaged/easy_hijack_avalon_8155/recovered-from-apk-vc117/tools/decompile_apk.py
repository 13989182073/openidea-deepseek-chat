# -*- coding: utf-8 -*-
import sys
sys.stdout.reconfigure(encoding="utf-8", errors="replace")
from loguru import logger
logger.remove()
from androguard.misc import AnalyzeAPK
from androguard.decompiler.decompiler import DecompilerDAD

path = sys.argv[1]
out = sys.argv[2]
apk, dexes, dx = AnalyzeAPK(path)
d = dexes[0]
dad = DecompilerDAD(d, dx)

classes = [c for c in d.get_classes() if not c.get_name().startswith("Lcom/autoai/appstore/R")]
with open(out, "w", encoding="utf-8") as f:
    for cls in classes:
        name = cls.get_name()
        if "$" in name:
            continue
        f.write("\n\n// ============================================================\n")
        f.write("// CLASS " + name + "\n")
        f.write("// ============================================================\n")
        try:
            src = dad.get_source_class(cls)
            f.write(src if src else "// <no source>\n")
        except Exception as e:
            f.write("// DECOMPILE ERROR: %r\n" % (e,))
            # fallback: list methods
            for m in cls.get_methods():
                f.write("// method " + m.get_name() + " " + m.get_descriptor() + "\n")
print("done", len(classes))
