//! Checks English text. Java calls Checker.check(text) and gets one line for each problem:
//! rule, kind, start, end, message and replacements, split by tabs. The replacements are split by \u{1},
//! an empty one means taking the words out, and \u{2} means there is nothing to put instead.
//! Words that are not in the dictionary come as the rule "Odd".
//! Every known word also comes as the rule "Tag": its part of speech here as the kind, and what it can be as the message.
//! Start and end count as Java does, in UTF-16.
use harper_core::linting::{LintGroup, Suggestion};
use harper_core::parsers::PlainEnglish;
use harper_core::spell::{Dictionary, MutableDictionary};
use harper_core::{get_plurals, Dialect, Document, IrregularNouns, Token};
use jni::objects::{JClass, JString};
use jni::sys::jstring;
use jni::JNIEnv;
use std::sync::{Arc, Mutex};

struct Checker {
    dict: Arc<MutableDictionary>,
    group: LintGroup,
}

static ONE: Mutex<Option<Checker>> = Mutex::new(None);

/// A problem, with its place counted in characters.
struct Found {
    rule: String,
    kind: String,
    start: usize,
    end: usize,
    message: String,
    fixes: Vec<String>,
}

impl Checker {
    fn new() -> Self {
        let dict = MutableDictionary::curated();
        let mut group = LintGroup::new_curated(dict.clone(), Dialect::Indian);
        // Rang checks spelling itself, with Hinglish, Marathi and your own words
        group.config.set_rule_enabled("SpellCheck", false);
        Checker { dict, group }
    }

    fn check(&mut self, text: &str) -> Vec<Found> {
        let doc = Document::new(text, &PlainEnglish, &self.dict);
        let src: Vec<char> = text.chars().collect();
        let mut out = own_rules(&doc, &src, &self.dict);
        for (rule, lints) in self.group.organized_lints(&doc) {
            for l in lints {
                let old: String = src[l.span.start..l.span.end].iter().collect();
                let fixes = l
                    .suggestions
                    .iter()
                    .map(|s| match s {
                        Suggestion::ReplaceWith(c) => c.iter().collect(),
                        Suggestion::InsertAfter(c) => old.clone() + &c.iter().collect::<String>(),
                        Suggestion::Remove => String::new(),
                    })
                    .collect();
                out.push(Found { rule: rule.clone(), kind: format!("{:?}", l.lint_kind), start: l.span.start, end: l.span.end, message: l.message, fixes });
            }
        }
        // Words that aren't in the dictionary. Rang decides if one is a mistake
        for t in doc.get_tokens().iter().filter(|t| t.kind.is_word()) {
            let w: Vec<char> = src[t.span.start..t.span.end].iter().map(|c| if *c == '’' { '\'' } else { *c }).collect();
            if !self.dict.contains_word(&w) {
                out.push(Found { rule: "Odd".into(), kind: "Spelling".into(), start: t.span.start, end: t.span.end, message: String::new(), fixes: vec![] });
            }
        }
        // What each word can be, for Rang's own rules in Gram.java
        for t in doc.get_tokens() {
            let harper_core::TokenKind::Word(Some(m)) = &t.kind else { continue };
            let can = [
                ('n', m.is_singular_noun()),
                ('p', m.is_plural_noun()),
                ('m', m.is_mass_noun()),
                ('o', m.is_proper_noun()),
                ('j', m.is_adjective()),
                ('r', m.is_adverb()),
                ('b', m.is_verb_lemma()),
                ('s', m.is_verb_third_person_singular_present_form()),
                ('g', m.is_verb_progressive_form()),
                ('d', m.is_verb_simple_past_form() || m.is_verb_preterite_and_participle_form()),
                ('e', m.is_verb_past_participle_form() || m.is_verb_preterite_and_participle_form()),
            ];
            let can: String = can.iter().filter(|c| c.1).map(|c| c.0).collect();
            let tag = m.pos_tag.map(|p| format!("{p:?}")).unwrap_or_default();
            out.push(Found { rule: "Tag".into(), kind: tag, start: t.span.start, end: t.span.end, message: can, fixes: vec![] });
        }
        out.sort_by_key(|f| (f.start, f.end));
        out
    }
}

/// Mistakes that are common in chats and that Harper misses.
fn own_rules(doc: &Document, src: &[char], dict: &MutableDictionary) -> Vec<Found> {
    let mut out = vec![];
    // Words and punctuation only, so neighbours are neighbours
    let t: Vec<&Token> = doc.get_tokens().iter().filter(|t| !t.kind.is_whitespace()).collect();
    let w: Vec<String> = t.iter().map(|t| src[t.span.start..t.span.end].iter().collect::<String>().to_lowercase().replace('’', "'")).collect();
    let at = |i: usize| w.get(i).map(String::as_str).unwrap_or("");
    let mut add = |rule: &str, i: usize, message: String, fix: &str| {
        let old = &src[t[i].span.start..t[i].span.end];
        let mut fix = fix.to_string();
        if old[0].is_uppercase() {
            fix = fix[..1].to_uppercase() + &fix[1..];
        }
        out.push(Found { rule: rule.into(), kind: "Agreement".into(), start: t[i].span.start, end: t[i].span.end, message, fixes: vec![fix] });
    };
    let many = ["many", "several", "few", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten"];
    let be = |s: &str| match s {
        "is" => Some("are"),
        "was" => Some("were"),
        "isn't" => Some("aren't"),
        "wasn't" => Some("weren't"),
        _ => None,
    };
    for i in 0..t.len() {
        // "There is many people"
        if let (true, Some(fix)) = (at(i) == "there" && many.contains(&at(i + 2)) && at(i + 3) != "a" && at(i + 3) != "of" && t.get(i + 3).is_some_and(|t| t.kind.is_plural_noun()), be(at(i + 1))) {
            add("RangThereIs", i + 1, format!("There is more than one, so use “{fix}”."), fix);
        }
        // "What is you doing"
        if let (true, Some(fix)) = (["what", "where", "how", "why", "when"].contains(&at(i)) && at(i + 2) == "you", be(at(i + 1))) {
            add("RangIsYou", i + 1, format!("“You” goes with “{fix}”."), fix);
        }
        // "One of my friend is"
        if at(i) == "one" && at(i + 1) == "of" && ["my", "our", "your", "his", "her", "their", "these", "those"].contains(&at(i + 2)) {
            if let Some(n) = t.get(i + 3) {
                let ends = i + 4 >= t.len() || !t[i + 4].kind.is_word() || ["is", "was", "has", "had", "will", "who", "that", "from", "in", "at", "and", "told", "said", "came", "called"].contains(&at(i + 4));
                if ends && n.kind.is_singular_noun() && !n.kind.is_plural_noun() && !n.kind.is_mass_noun() && !["family", "team", "group", "class", "staff", "own"].contains(&at(i + 3)) {
                    let c: Vec<char> = at(i + 3).chars().collect();
                    let plural = IrregularNouns::curated().get_plural_for_singular(at(i + 3)).map(String::from).or_else(|| get_plurals(dict, &c).first().map(|p| p.iter().collect()));
                    if let Some(p) = plural {
                        add("RangOneOf", i + 3, "“One of” needs more than one to choose from.".into(), &p);
                    }
                }
            }
        }
        // "The list of items are"
        if ["list", "number", "group", "box", "set", "pair", "bunch"].contains(&at(i)) && at(i) != "number" && i > 0 && ["the", "this", "that", "my", "your", "our"].contains(&at(i - 1)) && at(i + 1) == "of" && t.get(i + 2).is_some_and(|t| t.kind.is_plural_noun()) && ["are", "were", "have"].contains(&at(i + 3)) && at(i) != "bunch" && at(i) != "group" {
            let fix = match at(i + 3) {
                "are" => "is",
                "were" => "was",
                _ => "has",
            };
            add("RangListOf", i + 3, format!("This is about one {}, so use “{fix}”.", at(i)), fix);
        }
        // "Each of the students have"
        if ["each", "either", "neither"].contains(&at(i)) && at(i + 1) == "of" && t.get(i + 3).is_some_and(|t| t.kind.is_plural_noun()) && ["have", "are", "were"].contains(&at(i + 4)) {
            let fix = match at(i + 4) {
                "are" => "is",
                "were" => "was",
                _ => "has",
            };
            add("RangEachOf", i + 4, format!("“{}” means one at a time, so use “{fix}”.", at(i)), fix);
        }
    }
    out
}

/// The problems as lines of text.
pub fn lines(text: &str) -> String {
    let mut one = ONE.lock().unwrap_or_else(|e| e.into_inner());
    let found = one.get_or_insert_with(Checker::new).check(text);
    // Characters before each place, in UTF-16
    let mut to16 = vec![0usize];
    for c in text.chars() {
        to16.push(to16[to16.len() - 1] + c.len_utf16());
    }
    let clean = |s: &str| s.replace(['\t', '\n', '\r'], " ");
    found
        .iter()
        .map(|f| format!("{}\t{}\t{}\t{}\t{}\t{}", f.rule, f.kind, to16[f.start], to16[f.end], clean(&f.message), if f.fixes.is_empty() { "\u{2}".into() } else { f.fixes.iter().map(|s| clean(s)).collect::<Vec<_>>().join("\u{1}") }))
        .collect::<Vec<_>>()
        .join("\n")
}

#[no_mangle]
pub extern "system" fn Java_com_rang_keyboard_Checker_check<'a>(mut env: JNIEnv<'a>, _c: JClass<'a>, text: JString<'a>) -> jstring {
    let Ok(s) = env.get_string(&text) else { return std::ptr::null_mut() };
    let s: String = s.into();
    // A rule that trips over odd text must not take the keyboard with it
    let out = std::panic::catch_unwind(|| lines(&s)).unwrap_or_else(|_| {
        *ONE.lock().unwrap_or_else(|e| e.into_inner()) = None;
        String::new()
    });
    env.new_string(out).map(|s| s.into_raw()).unwrap_or(std::ptr::null_mut())
}
