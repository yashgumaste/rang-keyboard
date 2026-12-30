#!/usr/bin/env python3
"""Prints the release page for a version from the app's changelog, and stops if the version or one of its icons is missing."""
import json, pathlib, sys

assets = pathlib.Path(__file__).parent.parent / "keyboard/assets"
version = sys.argv[1]
log = json.loads((assets / "changelog.json").read_text(encoding="utf-8"))["releases"]
if log[0]["version"] != version:
    sys.exit(f"::error::The top of changelog.json is {log[0]['version']}, not {version}. Add an entry for {version} first.")
icons = {l.split()[0] for l in (assets / "fonts/icons.txt").read_text().splitlines()}
missing = [i["icon"] for i in log[0]["items"] if i["icon"] not in icons]
if missing:
    sys.exit(f"::error::Not in the icon font: {', '.join(missing)}. Run android/tools/fonts.py.")
print("Download **Rang-Keyboard.apk** and open it on your phone, or tap **Update** in Rang from version 3.0 on. It needs Android 8.0 or later. "
      "It installs over your old version and keeps your settings.\n\n**What's new**\n")
for i in log[0]["items"]:
    print(f"- **{i['title']}**: {i['text']}")
