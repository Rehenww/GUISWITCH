"""Check every mixin target against the real Minecraft jar (names and parameters).

The mixins use require=0, so a wrong target name would otherwise fail silently in game,
and a wrong handler signature would crash it.

Usage: python3 tools/check_mixins.py <minecraft version>   (after gradle build writeClasspath)
"""
import glob
import re
import subprocess
import sys

mc = sys.argv[1]
classpath = ":".join(open("build/classpath.txt").read().split("\n"))
own = "build/classes/java/main"


def methods(cp, name):
    out = subprocess.run(["javap", "-p", "-s", "-cp", cp, name], capture_output=True, text=True).stdout
    found, last = [], None
    for line in out.splitlines():
        line = line.strip()
        if line.startswith("descriptor:") and last:
            found.append((last, line.split()[1]))
            last = None
        elif "(" in line:
            last = line.split("(")[0].split()[-1]
    return found


def params(desc):
    return re.findall(r"\[*(?:L[^;]+;|[ZBCSIJFD])", desc[1:desc.index(")")])


problems = []
files = glob.glob("src/main/java/guiswitch/mixin/*.java") + glob.glob(f"src/v{mc.replace('.', '_')}/java/guiswitch/mixin/*.java")
for path in files:
    src = open(path, encoding="utf-8").read()
    mixin = path.split("/")[-1][:-5]
    m = re.search(r'@Mixin\(targets = "([^"]+)"\)', src)
    target = m.group(1) if m else "net.minecraft." + re.search(r"@Mixin\((\w+)\.class\)", src).group(1)
    have = methods(classpath, target)
    if not have:
        problems.append(f"{mixin}: class {target} not found")
        continue
    for shadow in re.findall(r"@Shadow\(remap = false\)\s*private \S+ (method_\d+)\(", src):
        if not any(n == shadow for n, d in have):
            problems.append(f"{mixin}: shadow {target}.{shadow} not found")
    handlers = methods(own, "guiswitch.mixin." + mixin)
    pattern = r'@(Inject|ModifyVariable)\(method = "([^"]+)".*?\)\s*private \S+ (guiswitch\$\w+)\('
    for kind, ref, handler in re.findall(pattern, src, re.S):
        name, _, desc = ref.partition("(")
        desc = "(" + desc if desc else ""
        matches = [d for n, d in have if n == name and (not desc or d == desc)]
        if not matches:
            others = [d for n, d in have if n == name]
            problems.append(f"{mixin}: {target}.{ref} not found (same name: {others})")
            continue
        args = params(next(d for n, d in handlers if n == handler))
        if kind == "ModifyVariable":
            if args[0] not in params(matches[0]):
                problems.append(f"{mixin}: {name} has no {args[0]} argument: {matches[0]}")
            continue
        args = [a for a in args if "CallbackInfo" not in a]
        if args and args != params(matches[0]):
            problems.append(f"{mixin}: {name} handler args {args} but target is {matches[0]}")

print(f"checked {len(files)} mixins for {mc}: {len(problems)} problem(s)")
for p in problems:
    print(p)
if problems:
    print("::error title=" + mc + " mixins::" + "%0A".join(problems).replace("%2", "%2"))
    sys.exit(1)
