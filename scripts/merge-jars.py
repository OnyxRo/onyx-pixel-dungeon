"""Merge jars into one runnable jar. Usage: merge_jars.py out.jar main.jar other.jar ...
The first jar's manifest is kept. Later jars only add entries not already present.
Signature files are dropped."""
import sys, zipfile

out, jars = sys.argv[1], sys.argv[2:]
seen = set()
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
    for i, j in enumerate(jars):
        with zipfile.ZipFile(j) as src:
            for info in src.infolist():
                n = info.filename
                u = n.upper()
                if n in seen:
                    continue
                if u.startswith("META-INF/") and (u.endswith(".SF") or u.endswith(".RSA") or u.endswith(".DSA")):
                    continue
                if i > 0 and u == "META-INF/MANIFEST.MF":
                    continue
                seen.add(n)
                z.writestr(info, src.read(n))
print(out, len(seen), "entries")
