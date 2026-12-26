"""Turn a failed Gradle log into GitHub error annotations."""
import sys

mc, path = sys.argv[1], sys.argv[2]
lines = open(path, encoding="utf-8", errors="replace").read().splitlines()
keep = []
for i, line in enumerate(lines):
    if ": error:" in line:
        keep.append(line.split("/src/main/java/")[-1])
        keep += [x.strip() for x in lines[i + 1:i + 5] if x.strip().startswith(("symbol", "location", "required", "found", "reason"))]
if not keep:
    keep = lines[-80:]

chunks, cur = [], ""
for line in keep:
    if len(cur) + len(line) > 3500 and cur:
        chunks.append(cur)
        cur = ""
    cur += line + "\n"
chunks.append(cur)

for n, chunk in enumerate(chunks[:10], 1):
    text = chunk.replace("%", "%25").replace("\r", "").replace("\n", "%0A")
    print(f"::error title={mc} part {n} of {len(chunks)}::{text}")
