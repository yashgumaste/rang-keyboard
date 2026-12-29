"""Builds android/keyboard/assets/words.txt for version 2.
Needs: pip install wordfreq, the hunspell program, and a folder holding the npm packages dictionary-en and
dictionary-en-gb unpacked as en/ and gb/. Usage: python3 words.py <folder>

Each line is a word and its Zipf frequency times ten. A leading "!" marks a word that is known, so it is never
corrected, but is never offered either. Capitals are kept for names ("Mumbai").
"""
import re, subprocess, sys
from wordfreq import top_n_list, zipf_frequency

D = sys.argv[1]
BAD = set("fuck fucks fucker fuckers fucking fucked shit shits shitty bitch bitches cunt cunts nigga niggas nigger niggers dick dicks pussy cock cocks "
          "porn porno sex sexy nude nudes rape raped rapes rapist slut sluts whore whores fag fags faggot faggots ass asses asshole assholes tits boobs boob "
          "cum anal xxx bullshit motherfucker motherfucking penis vagina nazi nazis dildo blowjob orgasm hentai milf retard retarded wank wanker twat".split())
ONE = {"a", "i"}
TWO = set("am an as at be by do go he hi if in is it me my no of oh ok on or so to tv up us we".split())


def spelled(words):
    """The words that hunspell accepts in British or American English."""
    good = set()
    for d in ("en", "gb"):
        out = subprocess.run(["hunspell", "-d", f"{D}/{d}/index", "-i", "utf-8", "-l"], input="\n".join(words), text=True, capture_output=True, check=True).stdout
        good |= set(words) - set(out.split("\n"))
    return good


def edits(w):
    L = "abcdefghijklmnopqrstuvwxyz'"
    s = [(w[:i], w[i:]) for i in range(len(w) + 1)]
    return {a + b[1:] for a, b in s if b} | {a + b[1] + b[0] + b[2:] for a, b in s if len(b) > 1} | {a + c + b[1:] for a, b in s if b for c in L} | {a + c + b for a, b in s for c in L}


raw = [w for w in top_n_list("en", 70000) if re.fullmatch(r"[a-z]+('[a-z]+)?", w)]
low, cap = spelled(raw), spelled([w.capitalize() for w in raw])
z = {w: zipf_frequency(w, "en") for w in raw}
out = []
for w in raw:
    if len(w) == 1 and w not in ONE or len(w) == 2 and w not in TWO:
        continue
    n = round(z[w] * 10)
    if w in BAD:
        out.append(f"!{w} {n}")
    elif w in low:
        out.append(f"{w} {n}")
    elif w.capitalize() in cap:
        if n >= 27:
            out.append(f"{w.capitalize()} {n}")
    elif z[w] >= 3.1 and not any(e in low and z.get(e, 0) > z[w] + 1.2 for e in edits(w)):
        out.append(f"!{w} {n}")  # not in a dictionary, but common and no obvious typo
open("../android/keyboard/assets/words.txt", "w").write("\n".join(out) + "\n")
print(len(out), "words;", sum(o[0] == "!" for o in out), "known but not offered;", sum(o[0].isupper() for o in out), "names")
