"""Builds android/keyboard/assets/emoji.txt from the npm package unicode-emoji-json, unpacked in a folder.
Usage: python3 emoji.py <folder>/data-by-group.json
One line for each group. A ~ after an emoji means it comes in skin tones."""
import json, sys

g = json.load(open(sys.argv[1], encoding="utf-8"))
open("../android/keyboard/assets/emoji.txt", "w", encoding="utf-8").write("".join(" ".join(e["emoji"] + "~" * e["skin_tone_support"] for e in x["emojis"]) + "\n" for x in g))
print([(x["name"], len(x["emojis"])) for x in g])
