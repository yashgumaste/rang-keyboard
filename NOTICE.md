# Third-party data

The word list and letter frequencies are derived from [wordfreq](https://github.com/rspeer/wordfreq) by Robyn Speer. The data is available under the [Creative Commons Attribution-ShareAlike 4.0 licence](https://creativecommons.org/licenses/by-sa/4.0/), and the derived data here stays under that licence. It is in:

- `android/keyboard/assets/words.txt`
- `android/keyboard/assets/next.txt`
- `prototype-src/lang.json`
- the Hindi half of the Devanagari key frequencies in `android/keyboard/java/com/rang/keyboard/Engine.java`
- the word and letter tables embedded in `index.html`

Changes made: `prototype-src/lang.py` filtered the English list to about 9,000 words for the prototype and calculated letter and letter-pair frequencies from it. `prototype-src/words.py` made `words.txt`: about 49,000 words, checked against the SCOWL-based British and American Hunspell dictionaries, with rounded frequencies. `prototype-src/devanagari.py` counted the Devanagari letters. Its Marathi half was counted from the translations in Ubuntu's Marathi language packs, and no text from them is included.

wordfreq includes data from [Google Books Ngrams](http://books.google.com/ngrams), the [Leeds Internet Corpus](http://corpus.leeds.ac.uk/list.html), [Wikipedia](http://www.wikipedia.org), [ParaCrawl](https://paracrawl.eu) and other sources listed in its README.

# Next words

`android/keyboard/assets/follow.txt` was made by `prototype-src/pairs.py`. It counts which words follow each other in English sentences from [Tatoeba](https://tatoeba.org), under the [Creative Commons Attribution 2.0 licence](https://creativecommons.org/licenses/by/2.0/), taken from the English and Spanish pairs selected by [ManyThings.org](https://www.manythings.org/anki/). Changes made: only word sequences and their order are kept, some words were left out, and chat phrases in English, Hinglish and Marathi were added by hand.

# Words in a sentence

`android/keyboard/assets/sense.bin` was made by `prototype-src/sense.c` and `prototype-src/sense.py`. It says how likely a word is after the word or two before it. It is made from:

- the English Fiction 2-grams of [Google Books Ngrams](https://books.google.com/ngrams), version 20200217, under the [Creative Commons Attribution 3.0 licence](https://creativecommons.org/licenses/by/3.0/)
- the same [Tatoeba](https://tatoeba.org) sentences as the next words, and the phrases written by hand
- the words and frequencies in `words.txt`, from [wordfreq](https://github.com/rspeer/wordfreq). The file stays under the [Creative Commons Attribution-ShareAlike 4.0 licence](https://creativecommons.org/licenses/by-sa/4.0/)

Changes made: only pairs of words in Rang's list from books since 1970 were counted, rare pairs were left out, short forms such as "it's" were put back together, and the counts were turned into rounded chances.

# Grammar rules

The writing checks use [Harper](https://github.com/Automattic/harper) (`harper-core` 3.2.0) by Automattic and its contributors, under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0). It is used unchanged, through `android/checker`, which adds a few rules. The licences of Harper's own libraries are in `android/keyboard/assets/checker-licences.txt`, which is also in the app. Their source, including the ones under the Mozilla Public License 2.0, is on [crates.io](https://crates.io) under the names and versions listed there.

`android/keyboard/assets/languagetool/rules.txt` holds 2,710 of the English grammar rules of [LanguageTool](https://github.com/languagetool-org/languagetool) by Daniel Naber, Marcin Miłkowski and its contributors, under the [GNU Lesser General Public License 2.1 or later](https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html). The file stays under that licence, whose text is next to it in `LICENSE.txt` and in the app. Changes made on 1 January 2027: `prototype-src/book.py` turned `grammar.xml` into lines of text, and left out rules about style, rules that Rang can't follow, and rules that were wrong too often. `Book.java`, which follows the rules, was written for Rang and has no code from LanguageTool.

# Words that are mixed up

`android/keyboard/assets/mix.bin` was made by `prototype-src/mix.py`. It says how often words such as "me" and "my" stand next to others. It is made from the English Fiction 2-grams of [Google Books Ngrams](https://books.google.com/ngrams), version 20200217, under the [Creative Commons Attribution 3.0 licence](https://creativecommons.org/licenses/by/3.0/). Changes made: only 354 pairs of words that are often mixed up were kept, and the counts were turned into rounded chances.

# What words are about

`android/keyboard/assets/topic.bin` was made by `prototype-src/topic.py` from [GloVe](https://nlp.stanford.edu/projects/glove/) by Jeffrey Pennington, Richard Socher and Christopher D. Manning, trained on Wikipedia and Gigaword 5, under the [Public Domain Dedication and License](https://opendatacommons.org/licenses/pddl/1-0/). Changes made: only words in Rang's lists were kept, with 64 rounded numbers each.

# Icons

`back.xml`, `check.xml`, `clip.xml`, `close.xml`, `delete.xml`, `mic.xml`, `pin.xml`, `resize.xml` and `search.xml` in `android/keyboard/res/drawable` are [Material Symbols](https://github.com/google/material-design-icons) by Google, under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0). They were converted to Android vector drawables.

`android/keyboard/assets/fonts/icons.ttf` is a small part of Material Symbols Rounded, under the same licence.

# Fonts

`title.ttf`, `bold.ttf` and `text.ttf` in `android/keyboard/assets/fonts` are made from [Roboto Flex](https://github.com/googlefonts/roboto-flex), under the [SIL Open Font License 1.1](https://openfontlicense.org). `android/tools/fonts.py` cut them down to Latin letters and three fixed styles.

The fonts for the keys are under the same licence, which is in `android/keyboard/assets/fonts/OFL.txt`. The same script cut them down, changed the size of some and renamed them:

- `key-cond.ttf`: [Roboto Condensed](https://github.com/googlefonts/roboto-classic), copyright 2011 The Roboto Project Authors
- `key-serif.ttf`: [Noto Serif](https://github.com/notofonts/latin-greek-cyrillic), copyright 2022 The Noto Project Authors
- `key-type.ttf`: [Courier Prime](https://github.com/quoteunquoteapps/CourierPrime), copyright 2015 The Courier Prime Project Authors
- `key-casual.ttf`: [Comic Neue](https://github.com/crozynski/comicneue), copyright 2014 The Comic Neue Project Authors
- `key-cursive.ttf`: [Dancing Script](https://github.com/googlefonts/DancingScript), copyright 2016 The Dancing Script Project Authors, with Reserved Font Name 'Dancing Script'

# Emoji list

`android/keyboard/assets/emoji.txt` was made by `prototype-src/emoji.py` from [unicode-emoji-json](https://github.com/muan/unicode-emoji-json) by Mu-An Chiou, under the [MIT licence](https://github.com/muan/unicode-emoji-json/blob/main/LICENSE). It holds only the emoji characters in their Unicode order. The pictures come from the phone's own font.

`android/keyboard/assets/emoji-words.txt` was made by `prototype-src/emojiwords.py`. Most of its words were chosen by hand, and the rest are emoji names from the same source.

# Shizuku client

Developer mode uses the [Shizuku API](https://github.com/RikkaApps/Shizuku-API) client, version 13.1.5, which `android/build.sh` downloads from Maven Central. It is under the MIT licence:

> MIT License
>
> Copyright (c) 2021 RikkaW
>
> Permission is hereby granted, free of charge, to any person obtaining a copy
> of this software and associated documentation files (the "Software"), to deal
> in the Software without restriction, including without limitation the rights
> to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
> copies of the Software, and to permit persons to whom the Software is
> furnished to do so, subject to the following conditions:
>
> The above copyright notice and this permission notice shall be included in all
> copies or substantial portions of the Software.
>
> THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
> IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
> FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
> AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
> LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
> OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
> SOFTWARE.

`android/keyboard/assets/emoji-find.txt`, the words for the emoji search, was made by `prototype-src/emojifind.py` from:

- [emojilib](https://github.com/muan/emojilib) 4.0.3 by Mu-An Chiou, under the MIT licence
- the English, Hindi and Marathi emoji names and keywords of [Unicode CLDR](https://cldr.unicode.org) 49.1, copyright © Unicode, Inc., under the [Unicode License v3](https://www.unicode.org/license.txt)
- the word lists in `emoji-words.txt` and a list of popular emojis, written by hand

Changes made: the words were split, put in lower case without accents, and sorted by how well they fit, and most words of one or two letters were left out. Both licences are in `android/keyboard/assets/emoji-licences.txt`, which is also in the app.

# Animations

The animations were written for Rang in Java. These projects, all under the MIT licence, gave the ideas for some of them:

- [RepGem](https://github.com/ismnoiet/repgem-catalog), copyright (c) 2026 ismnoiet: a deleted clip or word that turns to dust
- [Pow](https://github.com/EmergeTools/Pow), copyright (c) 2023 Emerge Tools, Inc.: things that hop, float up and glow
- [NumberFlow](https://github.com/barvian/number-flow), copyright (c) 2024 Maxwell Barvian: numbers whose digits roll
- [interior](https://github.com/ddoemonn/interior), copyright (c) 2026 ozzy: buttons that fill while they are held
- [icons](https://github.com/pqoqubbw/icons), copyright (c) 2024-2027 pqoqubbw: icons that move when they are tapped
- [goey-toast](https://github.com/anl331/goey-toast), copyright (c) 2026 the goey-toast author, anl331: a message that grows out of a small pill

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
