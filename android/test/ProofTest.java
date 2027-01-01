package com.rang.keyboard;
import java.nio.file.*;import java.util.*;
/** Desktop checks for the writing checks. The checker itself isn't here, so its answers are written out. */
public class ProofTest {
  static int bad;static Lang l;
  static String line(String s,String rule,String kind,String old,String why,String... to){int i=s.indexOf(old);return rule+"\t"+kind+"\t"+i+"\t"+(i+old.length())+"\t"+why+"\t"+(to.length==0?"\2":String.join("\1",to));}
  /** want: each problem as old>new, split by commas. */
  static void is(String s,String raw,String want){StringBuilder b=new StringBuilder();for(Proof.Issue i:Proof.sentence(l,s,raw)){if(!s.substring(i.start,i.end).equals(i.old)||i.why.isEmpty()){bad++;System.out.println("FAIL place in "+s);}b.append(b.length()>0?",":"").append(i.old).append('>').append(i.fixes.isEmpty()?"":i.fixes.get(0));}if(!b.toString().equals(want)){bad++;System.out.println("FAIL \""+s+"\" gave "+b+", not "+want);}}
  public static void main(String[] a)throws Exception{Path d=Paths.get(a[0]);Lang w=new Lang();w.load(Files.newInputStream(d.resolve("words.txt")),Files.newInputStream(d.resolve("indian.txt")),Files.newInputStream(d.resolve("next.txt")));w.sense.load(Files.newInputStream(d.resolve("sense.bin")));l=w.calm(new HashSet<>(Arrays.asList("zorbix")),true,Collections.emptySet());
    // Without the checker: spelling, mix-ups and a few phrases
    is("I will recieve it tomorrow",null,"recieve>receive");is("He is taller then me",null,"then>than");is("The zorbix is here",null,"");is("Please revert back to me.",null,"revert back>revert");is("She replied back.",null,"replied back>replied");is("He is back",null,"");is("Yesterday I go to the office",null,"go>went");is("I have to cope up with this",null,"cope up with>cope with");is("Mail me at tehre@gmial.com or see www.recieve.com/teh",null,"");is("The actress's hand",null,"");is("",null,"");is("🙂 recieve",null,"recieve>receive");
    // Hinglish and Marathi are left alone
    is("kal milte hai yaar",null,"");is("mala mahit nahi",null,"");is("मला माहीत नाही",null,"");is("Haan bhai kal go karte hai","PronounVerbAgreement\tAgreement\t14\t16\tx\tgoes","");
    // Only words that the checker doesn't know either are misspelled
    String s="The raisiny bread";is(s,"","");is(s,line(s,"Odd","Spelling","raisiny",""),"raisiny>raising");
    // Rules that suit chats, and those that don't
    s="He go home.";is(s,line(s,"PronounVerbAgreement","Agreement","go","x","goes"),"go>goes");s="Has he come?";is(s,line(s,"PronounVerbAgreement","Agreement","come","x","comes"),"");s="When she come I will go";is(s,line(s,"PronounVerbAgreement","Agreement","come","x","comes"),"come>comes");s="wait for it...";is(s,line(s,"UseEllipsisCharacter","Formatting","...","x","…"),"");s="very very good";is(s,line(s,"RepeatedWords","Repetition","very very","x","very"),"");s="in the the end";is(s,line(s,"RepeatedWords","Repetition","the the","x","the"),"the the>the");s="an information";is(s,line(s,"MassNouns","Agreement","an information","x","a piece of information","information"),"an information>information");s="What is pe";is(s,line(s,"OrthographicConsistency","Capitalization","pe","x","PE"),"");s="See you tmrw";is(s,line(s,"Abbr","Style","tmrw","Try expanding this initialism.","tomorrow"),"");s="A thing";is(s,line(s,"Odd2","Agreement","thing","No way out"),"");
    s="It is really long";is(s,line(s,"LongSentences","Readability","It is really long","x"),"It is really long>");s="It is good of you";is(s,line(s,"X","Miscellaneous","good","x",""),"good>");
    StringBuilder b=new StringBuilder();String t="  One. Two?\nthree 3.5 four… five ";for(int[] q:Proof.sentences(t))b.append('[').append(t,q[0],q[1]).append(']');if(!b.toString().equals("[One.][Two?][three 3.5 four…][five]")){bad++;System.out.println("FAIL sentences "+b);}
    Proof.Issue i=new Proof.Issue(3,5,"go","","","",new ArrayList<>());if(!Proof.fixed("He go home",i,"goes").equals("He goes home")||i.by(4).start!=7){bad++;System.out.println("FAIL fixed");}
    System.out.println(bad==0?"ok writing checks":bad+" bad");if(bad>0)System.exit(1);}
}
