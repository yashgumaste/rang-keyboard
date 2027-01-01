#!/usr/bin/env python3
"""Collects the licences of the checker's Rust libraries in keyboard/assets/checker-licences.txt. Run it after changing checker/Cargo.toml."""
import json, pathlib, subprocess
here = pathlib.Path(__file__).parent.parent
meta = json.loads(subprocess.check_output(["cargo", "metadata", "--locked", "--format-version", "1", "--filter-platform", "aarch64-linux-android"], cwd=here / "checker"))
tree = subprocess.check_output(["cargo", "tree", "--locked", "-e", "normal,no-proc-macro", "--prefix", "none", "--target", "aarch64-linux-android", "--format", "{p}"], cwd=here / "checker", text=True)
used = {tuple(l.split()[:2]) for l in tree.splitlines() if l}
texts, bare = {}, []
for p in sorted((p for p in meta["packages"] if (p["name"], "v" + p["version"]) in used and p["name"] != "checker"), key=lambda p: p["name"]):
    name = f'{p["name"]} {p["version"]} ({p["license"]})'
    folder = pathlib.Path(p["manifest_path"]).parent
    files = sorted(f for f in folder.iterdir() if f.is_file() and f.name.upper().startswith(("LICENSE", "LICENCE", "COPYING", "NOTICE", "UNLICENSE")))
    mit = [f for f in files if "MIT" in f.name.upper()]
    # Where there is a choice, MIT, as it is the shortest
    if mit and "MIT" in (p["license"] or "") and " AND " not in p["license"]: files = mit + [f for f in files if "NOTICE" in f.name.upper()]
    for f in files: texts.setdefault(f.read_text(errors="replace").strip(), []).append(name)
    if not files: bare.append(name)
out = "The grammar checker in Rang uses these Rust libraries.\n"
if bare: out += "\nThese name their licence, but bring no text of it:\n" + "\n".join(bare) + "\n"
for t, names in texts.items(): out += "\n" + "=" * 72 + "\n" + "\n".join(dict.fromkeys(names)) + "\n\n" + t + "\n"
(here / "keyboard/assets/checker-licences.txt").write_text(out)
print(len(used) - 1, "libraries,", len(out), "characters; without text:", bare)
