#!/usr/bin/env python3
"""Offline developer packaging for the pinned Linux x86_64 launcher installation."""
import argparse
import hashlib
import json
import os
import platform
import subprocess
import tempfile
import zipfile
from pathlib import Path

p = argparse.ArgumentParser(description=__doc__)
p.add_argument("--launcher", type=Path, required=True)
p.add_argument("--mods", type=Path, required=True)
args = p.parse_args()
root = Path(__file__).resolve().parents[1]
launcher = args.launcher.resolve()
mods = args.mods.resolve()
if platform.system() != "Linux" or platform.machine() != "x86_64":
    raise SystemExit("Local dev builder supports Linux x86_64 only")
java = Path(os.environ["JAVA_HOME"]) / "bin" / "javac"
components = [("net.minecraft", "26.3"), ("net.fabricmc.fabric-loader", "0.20.1"),
              ("org.lwjgl3", "3.4.3")]
cp = []

def add(lib):
    group, artifact, version, *classifier = lib["name"].split(":")
    if "-natives-" in artifact or any(c.startswith("natives-") for c in classifier):
        return
    if "rules" in lib:
        rules = lib["rules"]
        if any(r["action"] != "allow" or set(r.get("os", {})) != {"name"} for r in rules):
            raise ValueError("Unsupported launcher rule")
        if not any(r["os"]["name"] == "linux" for r in rules):
            return
    name = artifact + "-" + version + ("-" + classifier[0] if classifier else "") + ".jar"
    f = launcher / "libraries" / group.replace(".", "/") / artifact / version / name
    if not f.is_file():
        raise FileNotFoundError(f)
    sha1 = lib.get("downloads", {}).get("artifact", {}).get("sha1")
    if sha1 and hashlib.sha1(f.read_bytes()).hexdigest() != sha1:
        raise ValueError("Launcher checksum mismatch: " + name)
    cp.append(f)

for uid, version in components:
    meta = json.loads((launcher / "meta" / uid / (version + ".json")).read_text())
    if meta["uid"] != uid or meta["version"] != version:
        raise ValueError("Unexpected launcher component")
    if "mainJar" in meta:
        add(meta["mainJar"])
    for lib in meta["libraries"]:
        add(lib)

svc = mods / "voicechat-fabric-2.6.27+26.3.jar"
fabric = mods / "fabric-api-0.166.2+26.3.jar"
for path, digest in [
    (mods / "modmenu-21.0.1.jar", "d7be5d007b1d908ee3c3109e337b208d94e6ef7dd6bd143397237a0e03579005"),
    (svc, "9e1c93144a3f7498e546102f6786aea6e4992866c4c5d21bd2e0edb702399153"),
    (fabric, "e8acacc7836f39237c83c2a664b039647ee36f93822797acc40cda44666002ea"),
]:
    if hashlib.sha256(path.read_bytes()).hexdigest() != digest:
        raise ValueError("Target mod checksum mismatch: " + path.name)
    cp.append(path)

build = root / "build" / "local-dev"
build.mkdir(parents=True, exist_ok=True)
version = next(s.split("=", 1)[1] for s in (root / "gradle.properties").read_text().splitlines()
               if s.startswith("mod_version=")) + "+local"
with tempfile.TemporaryDirectory(prefix="compile-", dir=build) as temp:
    temp = Path(temp)
    classes = temp / "classes"
    classes.mkdir()
    with zipfile.ZipFile(fabric) as z:
        for name in sorted(z.namelist()):
            if name.startswith("META-INF/jars/") and name.endswith(".jar"):
                dest = temp / Path(name).name
                if dest.exists():
                    raise ValueError("Duplicate nested dependency")
                dest.write_bytes(z.read(name))
                cp.append(dest)
    sources = sorted((root / "src/main/java").rglob("*.java"))
    subprocess.run([str(java), "-proc:none", "--release", "25", "-cp",
                    os.pathsep.join(map(str, cp)), "-d", str(classes),
                    *map(str, sources)], check=True)
    resources = root / "src/main/resources"
    entries = {str(f.relative_to(classes)): f.read_bytes()
               for f in classes.rglob("*.class")}
    for f in resources.rglob("*"):
        if f.is_file():
            name = str(f.relative_to(resources))
            if name in entries:
                raise ValueError("Duplicate resource")
            data = f.read_bytes()
            if name == "fabric.mod.json":
                data = data.replace(b"${version}", version.encode())
                json.loads(data)
            entries[name] = data
    for name in ("LICENSE", "LINKING-EXCEPTION.md"):
        entries[name] = (root / name).read_bytes()
    if any(n.endswith(".class") and not n.startswith("io/github/g633/voicechatplus/")
           for n in entries):
        raise ValueError("Foreign class in output")
    out = build / ("voicechatplus-" + version + ".jar")
    tmp = temp / "artifact.jar"
    with zipfile.ZipFile(tmp, "w", compression=zipfile.ZIP_DEFLATED) as z:
        for name, data in sorted(entries.items()):
            info = zipfile.ZipInfo(name, (1980, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o100644 << 16
            z.writestr(info, data)
    with zipfile.ZipFile(tmp) as z:
        if z.testzip() is not None:
            raise ValueError("Invalid archive")
    os.replace(tmp, out)
print("LOCAL_DEV_JAR=" + str(out))
print("SHA256=" + hashlib.sha256(out.read_bytes()).hexdigest())
print("COMPILE_CLASSPATH_ENTRIES=" + str(len(cp)))
