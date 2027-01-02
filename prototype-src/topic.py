"""Builds android/keyboard/assets/topic.bin: what each word is about, so that Rang can ask about one that doesn't fit its sentence.
Usage: python3 topic.py <glove-wiki-gigaword-100.gz> [out]

The input is GloVe (Wikipedia and Gigaword 5, 100 numbers a word), as packed at github.com/RaRe-Technologies/gensim-data.
The file: the number of words and of numbers for each, the words in lines, then a signed byte for each number.
A word's numbers have length 127 in all, so the product of two words divided by 127 * 127 says how alike they are.
"""
import gzip, pathlib, struct, sys
import numpy as np

A = pathlib.Path(__file__).parent.parent / "android/keyboard/assets"
SIZE = 64
z = {}
for l in open(A / "words.txt", encoding="utf-8"):
    w, n = l.split()
    if not w.startswith("!"):
        z[w.lower()] = int(n)
indian = {l.strip().lower() for l in open(A / "indian.txt", encoding="utf-8")}
keep = {w for w in z if z[w] >= 30 or w in indian}
words, rows = [], []
for l in gzip.open(sys.argv[1], "rt", encoding="utf-8"):
    w, _, v = l.partition(" ")
    if w in keep and len(w) > 2 and w.isascii() and w.isalpha():
        words.append(w)
        rows.append(np.array(v.split(), dtype=np.float32))
m = np.stack(rows)
m -= m.mean(0)
# The two strongest directions only say how common a word is
_, _, d = np.linalg.svd(m, full_matrices=False)
m = m @ d[2:2 + SIZE].T
m /= np.linalg.norm(m, axis=1, keepdims=True)
b = np.clip(np.round(m * 127), -127, 127).astype(np.int8)
with open(sys.argv[2] if len(sys.argv) > 2 else A / "topic.bin", "wb") as o:
    o.write(struct.pack(">II", len(words), SIZE) + ("\n".join(words) + "\n").encode() + b.tobytes())
print(len(words), "words")
