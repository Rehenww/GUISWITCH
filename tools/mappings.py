"""Build mappings.jar where the "named" namespace equals intermediary.

Usage: python3 tools/mappings.py <minecraft version>
"""
import io
import re
import sys
import urllib.request
import zipfile

mc = sys.argv[1]
url = f"https://maven.fabricmc.net/net/fabricmc/intermediary/{mc}/intermediary-{mc}-v2.jar"
data = urllib.request.urlopen(url).read()
lines = zipfile.ZipFile(io.BytesIO(data)).read("mappings/mappings.tiny").decode().splitlines()

classes = {}
for line in lines[1:]:
    p = line.split("\t")
    if p[0] == "c":
        classes[p[1]] = p[2]


def remap(desc):
    return re.sub(r"L([^;]+);", lambda m: "L" + classes.get(m.group(1), m.group(1)) + ";", desc)


out = ["tiny\t2\t0\tintermediary\tnamed"]
for line in lines[1:]:
    p = line.split("\t")
    if p[0] == "c":
        out.append(f"c\t{p[2]}\t{p[2]}")
    elif len(p) >= 5 and p[0] == "" and p[1] in ("f", "m"):
        out.append(f"\t{p[1]}\t{remap(p[2])}\t{p[4]}\t{p[4]}")

with zipfile.ZipFile("mappings.jar", "w") as z:
    z.writestr("mappings/mappings.tiny", "\n".join(out) + "\n")
