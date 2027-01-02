"""Turns LanguageTool's English grammar rules into android/keyboard/assets/languagetool/rules.txt, which Book.java reads.
Usage: python3 book.py <grammar.xml> all.txt examples.txt      every rule that Book.java can follow, and its example sentences
       python3 book.py keep all.txt <kept numbers> rules.txt   only the rules that did well in BookTest

grammar.xml is languagetool-language-modules/en/src/main/resources/org/languagetool/rules/en/grammar.xml from
https://github.com/languagetool-org/languagetool, licensed under LGPL 2.1 or later. So is what this script makes from it.

One rule a line, with tabs: name, kind, index of the first and last marked word, words that lead to the rule, suggestions,
reason, words, and patterns in which the rule stays quiet. Inside, ¶ parts words, ¦ their features, ‡ exceptions.
"""
import math, pathlib, re, sys
try:
    from re import _parser as P
except ImportError:
    import sre_parse as P
from xml.etree import ElementTree as ET

KINDS = {"GRAMMAR": "Grammar", "CONFUSED_WORDS": "Word choice", "TYPOS": "Word choice", "COLLOCATIONS": "Word choice", "NONSTANDARD_PHRASES": "Word choice", "SEMANTICS": "Word choice", "PUNCTUATION": "Punctuation", "COMPOUNDING": "Word choice"}
MOST = 300
class No(Exception):
    pass

def expand(rx):
    """All the words that a pattern stands for, or None when there is no short list."""
    if "\\" in rx and not re.search(r"\\[.\-']", rx) or "(?" in rx:
        return None
    try:
        t = P.parse(rx)
    except re.error:
        return None
    def go(seq):
        out = [""]
        for op, av in seq:
            op = str(op)
            if op == "LITERAL": new = [chr(av)]
            elif op == "IN":
                new = []
                for o, v in av:
                    if str(o) == "LITERAL": new.append(chr(v))
                    elif str(o) == "RANGE" and v[1] - v[0] < 12: new += [chr(c) for c in range(v[0], v[1] + 1)]
                    else: raise No
            elif op == "BRANCH": new = [w for b in av[1] for w in go(b)]
            elif op == "SUBPATTERN": new = go(av[3])
            elif op == "MAX_REPEAT" and av[1] == 1: new = ([""] if av[0] == 0 else []) + go(av[2])
            else: raise No
            out = [a + b for a in out for b in new]
            if len(out) > MOST: raise No
        return out
    try:
        return sorted(set(go(t)))
    except No:
        return None

def clean(s):
    if re.search("[\t\n¶¦‡†]", s): raise No
    return s

def token(t, cased, main=True):
    """The features of one word: w a list, r a pattern, p part of speech, and so on."""
    if t.tag == "or": return "¦".join(["o" + "†".join(token(x, cased, False) for x in t)])
    if t.tag != "token" and t.tag != "exception": raise No
    a = t.attrib; f = []; text = (t.text or "").strip()
    if text:
        if a.get("regexp") == "yes":
            w = expand(text)
            f.append("w" + clean("|".join(w)) if w and "|" not in "".join(w) else "r" + clean(text))
        else: f.append("w" + clean(text))
    if cased and a.get("case_sensitive") != "no" or a.get("case_sensitive") == "yes": f.append("c")
    if a.get("inflected") == "yes": f.append("i")
    if a.get("negate") == "yes": f.append("n")
    if a.get("postag"): f.append("p" + clean(a["postag"] if a.get("postag_regexp") == "yes" else re.sub(r"([$+.])", r"\\\1", a["postag"])))
    if a.get("negate_pos") == "yes": f.append("N")
    if a.get("spacebefore") in ("yes", "no"): f.append("s" + a["spacebefore"][0])
    if t.tag == "token":
        for k, c in (("min", "m"), ("max", "M"), ("skip", "k")):
            if k in a: f.append(c + a[k])
        for e in t:
            if e.tag != "exception": raise No
            f.append("x" + (e.get("scope") or "current")[0] + token(e, cased, False).replace("¦", "‡"))
    return "¦".join(f)

def pattern(p, cased):
    o = []; first = last = None
    for x in p:
        if x.tag == "marker":
            first = len(o)
            for y in x: o.append(token(y, cased))
            last = len(o) - 1
        else: o.append(token(x, cased))
    return o, 0 if first is None else first, len(o) - 1 if last is None else last

def put(e):
    """A suggestion, with its references to words written as {number:tag:tag after:case:find:put:text}."""
    o = e.text or ""
    for m in e:
        if m.tag != "match": raise No
        a = m.attrib
        if a.get("include_skipped") or a.get("setpos"): raise No
        q = [a["no"], a.get("postag", ""), a.get("postag_replace", ""), a.get("case_conversion", ""), a.get("regexp_match", ""), a.get("regexp_replace", ""), (m.text or "").strip()]
        o += "{" + "¦".join(q) + "}" + (m.tail or "")
    return clean(re.sub(r"\s+", " ", o).strip())

def reason(m, n):
    o = m.text or ""
    for e in m:
        if e.tag == "suggestion": o += "“" + put(e) + "”"
        elif e.tag == "match":
            x = ET.Element("s"); x.append(e); tail, e.tail = e.tail, None; o += put(x); e.tail = tail
        else: o += "".join(e.itertext())
        o += e.tail or ""
    o = re.sub(r"\s+", " ", o).strip()
    return clean(o)

def main(src, out, ex):
    z = {}
    for l in open(pathlib.Path(__file__).parent.parent / "android/keyboard/assets/words.txt", encoding="utf-8"):
        w, n = l.split(); z[w.lstrip("!").lower()] = 10 ** (int(n) / 10)
    root = ET.parse(src).getroot(); n = made = 0
    with open(out, "w", encoding="utf-8") as O, open(ex, "w", encoding="utf-8") as X:
        for cat in root.iter("category"):
            kind = KINDS.get(cat.get("id"))
            if not kind or cat.get("default"): continue
            for g in cat:
                for i, r in enumerate([g] if g.tag == "rule" else g.findall("rule") if g.tag == "rulegroup" else []):
                    if r.get("default") or g.get("default") or r.get("tags") == "picky" or g.get("tags") == "picky": continue
                    n += 1
                    try:
                        p = r.find("pattern")
                        if p is None or r.find("filter") is not None: raise No
                        cased = p.get("case_sensitive") == "yes"; toks, a, b = pattern(p, cased)
                        quiet = []
                        for q in (g.findall("antipattern") if g.tag == "rulegroup" else []) + r.findall("antipattern"):
                            try: quiet.append("¶".join(pattern(q, q.get("case_sensitive") == "yes")[0]))
                            except No: pass
                        # The rarest word that has to be there
                        best = None
                        for t in toks:
                            f = t.split("¦")
                            if f[0][:1] != "w" or "n" in f or "m0" in f: continue
                            ws = f[0][1:].lower().split("|")
                            if any(not w for w in ws): continue
                            c = sum(z.get(w, 3) for w in ws)
                            if best is None or c < best[0]: best = c, ws
                        if best is None: raise No
                        m = r.find("message"); s = [put(x) for x in (m.iter("suggestion") if m is not None else [])] + [put(x) for x in r.findall("suggestion")]
                        s = list(dict.fromkeys(s))
                        if not s: raise No
                        name = (g.get("id") or r.get("id")) + (f".{i + 1}" if g.tag == "rulegroup" else "")
                        O.write("\t".join([name, kind, str(a), str(b), "|".join(sorted(set(best[1]))), "¶".join(s), reason(m, n), "¶".join(toks), "⁂".join(quiet)]) + "\n")
                    except No: continue
                    for e in r.findall("example"):
                        k = e.find("marker"); t = "".join(e.itertext())
                        if "\n" in t: t = re.sub(r"\s+", " ", t)
                        if e.get("correction") is not None or e.get("type") == "incorrect" :
                            if k is None: continue
                            X.write(f"{made}\t{re.sub(chr(9), ' ', e.text or '')}\t{re.sub(chr(9), ' ', ''.join(k.itertext()))}\t{k.tail or ''}\t{e.get('correction') or ''}\n".replace("\n", "") + "\n")
                        elif e.get("type") != "triggers_error": X.write(f"{made}\t{t}\n")
                    made += 1
    print(n, "rules,", made, "that can be followed")

def keep(src, which, out):
    k = {int(x.split()[0]) for x in open(which)}
    with open(out, "w", encoding="utf-8") as O:
        for i, l in enumerate(open(src, encoding="utf-8")):
            if i in k: O.write(l)

if sys.argv[1] == "keep": keep(*sys.argv[2:])
else: main(*sys.argv[1:])
