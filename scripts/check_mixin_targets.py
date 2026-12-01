"""Finds the mod's mixins that NeoForge's patched game may break, before the game is started.

    python scripts/check_mixin_targets.py <vanilla jar> <NeoForge patched jar>

For every mixin, each method it names (method = "...") and each field and method it shadows is looked up in both the
game Fabric runs and the game NeoForge patches; a name that is gone, or whose overloads or type differ, is listed. Not
everything listed breaks (an added overload is often harmless), and not everything that breaks is listed (a changed
method body moves what an @At finds), but a list here is the first place to look.
"""

import os
import re
import subprocess
import sys
from functools import lru_cache

VANILLA, PATCHED = sys.argv[1], sys.argv[2]
ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src", "main", "java")
MIXIN = re.compile(r"@Mixin\(\s*(?:value\s*=\s*)?\{?([^)]*?)\}?\s*(?:,\s*\w+\s*=.*)?\)", re.S)
CLASS = re.compile(r"([A-Za-z_][\w.$]*)\.class")
TARGET_STRING = re.compile(r"@Mixin\([^)]*targets\s*=\s*\{?\s*\"([^\"]+)\"")
METHOD = re.compile(r"method\s*=\s*\{?\s*\"([^\"]+)\"")
SHADOW = re.compile(r"@Shadow[^;{]*?\s(?:abstract\s+|final\s+|static\s+|private\s+|protected\s+|public\s+)*([\w.<>\[\], ?]+?)\s+(\w+)\s*(\(|;)", re.S)


@lru_cache(maxsize=None)
def members(jar, cls):
    out = subprocess.run(["javap", "-p", "-cp", jar, cls], capture_output=True, text=True).stdout
    methods, fields = {}, {}
    for line in out.splitlines()[1:]:
        line = line.strip().rstrip(";")
        match = re.match(r".*?([\w$<>]+)\((.*)\)", line)
        if match:
            methods.setdefault(match.group(1), set()).add(line)
            continue
        match = re.match(r".*\s([\w.$<>\[\]]+)\s+(\w+)$", line)
        if match:
            fields[match.group(2)] = match.group(1)
    return methods, fields


def imports(text):
    table = {}
    for match in re.finditer(r"^import\s+([\w.]+);", text, re.M):
        table[match.group(1).rsplit(".", 1)[1]] = match.group(1)
    package = re.search(r"^package\s+([\w.]+);", text, re.M).group(1)
    return table, package


def qualify(name, table):
    if "." in name and name[0].islower():
        return name
    head = name.split(".")[0]
    if head in table:
        return table[head] + name[len(head):].replace(".", "$")
    return name


def main():
    problems = 0
    for folder, _, files in os.walk(ROOT):
        for file in files:
            if not file.endswith(".java"):
                continue
            path = os.path.join(folder, file)
            with open(path, encoding="utf-8") as read:
                text = read.read()
            if "@Mixin" not in text or "life" + os.sep + "shizune" + os.sep + "mistinn" + os.sep + "neoforge" in path:
                continue
            table, _ = imports(text)
            targets = []
            for match in TARGET_STRING.finditer(text):
                targets.append(match.group(1).replace("/", "."))
            mixin = MIXIN.search(text)
            if mixin:
                targets += [qualify(c, table) for c in CLASS.findall(mixin.group(1))]
            names = sorted(set(m.split("(")[0].split(";")[0] for m in METHOD.findall(text)))
            for target in targets:
                if target.startswith("net.irisshaders") or not target.startswith("net.minecraft") and not target.startswith("com.mojang"):
                    continue
                old_methods, old_fields = members(VANILLA, target)
                new_methods, new_fields = members(PATCHED, target)
                for name in names:
                    if name.startswith("<"):
                        continue
                    if old_methods.get(name) != new_methods.get(name):
                        problems += 1
                        print("%s -> %s.%s\n    fabric:   %s\n    neoforge: %s" % (file, target, name, sorted(old_methods.get(name, [])),
                            sorted(new_methods.get(name, []))))
                for match in SHADOW.finditer(text):
                    member = match.group(2)
                    if match.group(3) == ";" and old_fields.get(member) != new_fields.get(member):
                        problems += 1
                        print("%s -> %s field %s: fabric %s, neoforge %s" % (file, target, member, old_fields.get(member), new_fields.get(member)))
                    if match.group(3) == "(" and old_methods.get(member) != new_methods.get(member):
                        problems += 1
                        print("%s -> %s shadowed method %s differs" % (file, target, member))
    print("%d differences" % problems)


main()
