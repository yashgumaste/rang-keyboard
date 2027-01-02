"""Fits the weights in Topic.java. Usage: python3 topic-fit.py <rows to learn from> <rows to check with>

Each row: 0 for a right sentence, 1 for one with a slip where the best replacement is right, 2 where it is another word and
3 where there was none, then the sentence's number, the word, the replacement, the right word, the numbers and the sentence.
"""
import sys
import numpy as np


def read(p):
    r = [l.rstrip("\n").split("\t") for l in open(p, encoding="utf-8")]
    s = [q for q in r if q[0] != "3"]
    x = np.array([[float(v) for v in q[5].split()] for q in s])
    return r, s, x, np.array([int(q[0]) for q in s])


_, _, x, k = read(sys.argv[1])
x[:, 14] = 0
y = (k == 1).astype(float)
weight = np.where(k == 0, 6.0, 1.0)
m, d = x.mean(0), x.std(0) + 1e-6
u = np.c_[(x - m) / d, np.ones(len(x))]
w = np.zeros(u.shape[1])
for _ in range(60):
    p = 1 / (1 + np.exp(-u @ w))
    g = u.T @ (weight * (p - y)) + 1e-2 * w
    h = (u * (weight * p * (1 - p))[:, None]).T @ u + 1e-2 * np.eye(len(w))
    w -= np.linalg.solve(h, g)
real = w[:-1] / d
real[14] = 2.5  # slips were put in at random, so this one is set by hand
bias = w[-1] - (w[:-1] * m / d).sum()
print("WEIGHT", ",".join(f"{v:.3g}f" for v in real), "BIAS", round(bias, 3))
r, s, x, k = read(sys.argv[2])
q = x @ real + bias
bad = sum(1 for v in r if v[0] in "123")
for t in (1, 2, 3, 4, 5, 6, 7):
    print(t, "asked about", (q[k == 0] > t).sum(), "right words; fixed", round(100 * (q[k == 1] > t).sum() / bad, 1), "%, other", round(100 * (q[k == 2] > t).sum() / bad, 1), "%")
o = [(a, v) for a, v in zip(q, s) if v[0] == "0"]
for a, v in sorted(o, key=lambda e: -e[0])[:25]:
    print(round(a, 1), v[2], ">", v[3], "|", v[6][:110])
