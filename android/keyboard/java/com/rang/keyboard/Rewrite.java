package com.rang.keyboard;
import java.util.*;import java.util.regex.*;
/** What a rewrite button asks for, and what to make of the answer. Plain Java, so it can be checked on a desktop. Writer sends it. */
final class Rewrite {
  /** Longer messages aren't sent. */
  static final int MOST=2000;
  enum Tone{
    CONCISE("Concise","Make it much shorter: drop greetings, filler and anything said twice, and use short sentences. Keep the facts."),
    FUNNY("Funny","Make it funny with one playful joke or comparison about what the message says, and only one. Never change or make up a reason or a fact for the joke: what really happened must still be clear. At most two or three short sentences."),
    PRO("Professional","Make it polite, polished and professional, as to a colleague or a customer."),
    WARM("Friendly","Make it warm, cheerful and friendly, as to a good friend.");
    final String name,how;Tone(String n,String h){name=n;how=h;}
  }
  private static final String RULES="You rewrite messages for the person who is about to send them. Keep the sender's point of view: \"I\" stays the sender and \"you\" stays the receiver. Keep every name, number, date, time and link. Never answer or comment on the message, and never add facts. A question stays a question. Reply with the rewritten message only, in the language and the letters of the message, so Hindi in English letters stays in English letters. Write it as people type on a phone, without dashes between parts of a sentence. ",ASK="Message: ";
  /** Messages with a good answer for each tone, in the order of Tone. They keep it from answering the message, and show that Hinglish stays Hinglish. */
  private static final String[][] SHOWN={
    {"i will be late today, traffic is very bad near the airport. start the meeting without me, i will join by 10:15",
     "Running late, bad traffic near the airport. Start without me, I'll join by 10:15.",
     "I'm late. The traffic near the airport is so slow that a snail just overtook me and waved. Start the meeting without me, I'll crawl in by 10:15.",
     "I will be running late today because of heavy traffic near the airport. Please go ahead and start the meeting without me. I expect to join by 10:15.",
     "Hey, I'm running late today, the traffic near the airport is awful! Please start without me and I'll hop on by 10:15 😊"},
    {"yaar mera phone kharab ho gaya, kal naya lene jaa raha hu, tu chalega kya",
     "Phone kharab ho gaya, kal naya lene jaa raha hu. Chalega?",
     "Yaar mera phone shaheed ho gaya, ab bas paperweight ka kaam karta hai. Kal naya lene jaa raha hu, tu chalega kya?",
     "Mera phone kharab ho gaya hai, isliye main kal naya lene jaa raha hu. Kya aap mere saath chalenge?",
     "Yaar, mera phone kharab ho gaya 😅 Kal naya lene jaa raha hu, tu bhi chal na, maza aayega!"},
    {"the room was dirty and nobody picked up the phone at reception. i want my money back",
     "Dirty room, no answer at reception. I want a refund.",
     "The room was so dirty that the dust had its own check-in time, and the reception phone was clearly just decoration. I want my money back before the dust sends me a bill.",
     "Unfortunately, the room was not clean, and nobody answered when I called reception. I would therefore like to request a refund.",
     "Hi! Sadly the room was pretty dirty, and nobody picked up when I called reception. Could I please get my money back? Thank you so much!"},
    {"I just wanted to check with you once whether you will be able to come to the office on Friday, because we are planning a small farewell for Meera at 4 pm and it would be really nice if the whole team is there. Also please don't tell them, it is a surprise",
     "Can you come to the office on Friday? Surprise farewell for Meera at 4 pm, we want the whole team there. Don't tell them.",
     "Can you come to the office on Friday? We're giving Meera a small farewell at 4 pm, and we need the whole team so the cake doesn't outnumber us. It's a surprise, so please act as if you know nothing.",
     "Could you please let me know whether you will be able to come to the office on Friday? We are planning a small farewell for Meera at 4 pm and would be glad to have the whole team there. As it is a surprise, please do not mention it to them.",
     "Hey! Will you be able to make it to the office on Friday? We're planning a little farewell for Meera at 4 pm, and it would be so lovely to have the whole team there 🎉 It's a surprise though, so don't tell them!"}};

  private static final Pattern DEVA=Pattern.compile("[\\u0900-\\u097f]");
  /** The conversation to send, as {who, what}. before: the version you didn't want, or null. */
  static List<String[]> talk(Tone t,String text,String before){List<String[]> l=new ArrayList<>();l.add(new String[]{"system",RULES+t.how+(DEVA.matcher(text).find()?" The last message is in Devanagari letters. Answer in the same language, Marathi or Hindi, and in Devanagari letters.":"")});for(String[] s:SHOWN){l.add(new String[]{"user",ASK+s[0]});l.add(new String[]{"assistant",s[1+t.ordinal()]});}l.add(new String[]{"user",ASK+text});
    if(before!=null){l.add(new String[]{"assistant",before});l.add(new String[]{"user","Write another version of my message, in the same style but with other words."});}return l;}
  /** Room for the answer and for the thinking before it. Groq counts all of it towards the limit for each minute, so no more than needed. */
  static int room(String text){return 700+text.length();}

  /** The answer without what models sometimes put around it, and in the signs a phone types. Empty when nothing is left. */
  static String clean(String s,String text){if(s==null)return"";s=s.replaceAll("[\u00a0\u202f\u2009]"," ").replace('\u2011','-').trim();if(text.indexOf('’')<0)s=s.replace('’','\'').replace('‘','\'');if(text.indexOf('“')<0)s=s.replace('“','"').replace('”','"');if(text.indexOf('—')<0)s=s.replaceAll("(?<=\\S) ?— ?(?=\\S)",", ");if(s.startsWith(ASK.trim())&&!text.startsWith(ASK.trim()))s=s.substring(ASK.trim().length()).trim();
    int n=s.length();if(n>1&&"\"“'".indexOf(s.charAt(0))>=0&&"\"”'".indexOf(s.charAt(n-1))>=0&&"\"“'".indexOf((text.trim()+" ").charAt(0))<0&&s.substring(1,n-1).indexOf(s.charAt(0))<0&&s.substring(1,n-1).indexOf(s.charAt(n-1))<0)s=s.substring(1,n-1).trim();return s;}

  private static final Pattern LINK=Pattern.compile("(?:https?://|www\\.)\\S+|\\S+@\\S+|(?<!\\S)[@#]\\w+"),NUM=Pattern.compile("\\d+(?:[.,:/]\\d+)*(?:(?:st|nd|rd|th)\\b)?"),NAME=Pattern.compile("(?<=[\\p{L}\\d,;] )\\p{Lu}[\\p{Ll}]{2,}");
  /** Links, numbers and names of the message that the new one leaves out, so you can look before you use it. */
  static List<String> lost(String from,String to){Set<String> l=new LinkedHashSet<>();String low=to.toLowerCase(Locale.ROOT),rest=from;
    for(Matcher m=LINK.matcher(from);m.find();){String s=m.group().replaceAll("[.,;:!?)]+$","");if(!low.contains(s.toLowerCase(Locale.ROOT)))l.add(s);rest=rest.replace(m.group()," ");}
    Set<String> has=new HashSet<>();for(Matcher m=NUM.matcher(to);m.find();)has.add(bare(m.group()));for(Matcher m=NUM.matcher(rest);m.find();)if(!has.contains(bare(m.group()))&&!spelled(m.group(),low))l.add(m.group());
    for(Matcher m=NAME.matcher(rest);m.find();)if(!low.contains(m.group().toLowerCase(Locale.ROOT)))l.add(m.group());return new ArrayList<>(l);}
  /** 18,500 is 18500, 7:00 is 7 and 1st is 1. */
  private static String bare(String s){return s.replaceAll(":00$|[a-z]+$","").replace(",","");}
  private static final String[] WORDS={"zero","one","two","three","four","five","six","seven","eight","nine","ten"};
  private static boolean spelled(String n,String low){return n.length()<3&&n.matches("\\d|10")&&Pattern.compile("\\b"+WORDS[Integer.parseInt(n)]+"\\b").matcher(low).find();}

  /** How long to wait, in words. */
  static String in(long s){return s<1?"in a moment":s==1?"in 1 second":s<100?"in "+s+" seconds":s<5400?"in "+Math.round(s/60f)+" minutes":s<5400*2?"in about 2 hours":"in about "+Math.round(s/3600f)+" hours";}
  /** A key of Groq's, as it looks on the clipboard. */
  static boolean key(String s){return s!=null&&s.trim().matches("gsk_[A-Za-z0-9_-]{16,200}");}
}
