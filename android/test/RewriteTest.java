package com.rang.keyboard;
import java.util.*;
/** Desktop checks for what a rewrite button sends, and for how its answer is read. Nothing goes online here. */
public class RewriteTest {
  static int bad;
  static void is(Object got,Object want,String what){if(!got.equals(want)){bad++;System.out.println("FAIL "+what+" gave "+got+", not "+want);}}
  static void lost(String from,String to,String...want){is(Rewrite.lost(from,to),Arrays.asList(want),"lost \""+from+"\"");}
  public static void main(String[] a){
    // What is sent: the rule, examples with an answer each, and the message last
    for(Rewrite.Tone t:Rewrite.Tone.values()){List<String[]> l=Rewrite.talk(t,"did you eat?",null);is(l.size()%2,0,"talk "+t);is(l.get(0)[0],"system","first "+t);is(l.get(0)[1].endsWith(t.how),true,"rule "+t);is(l.get(l.size()-1)[1],"Message: did you eat?","last "+t);for(int i=1;i<l.size();i++){is(l.get(i)[0],i%2==1?"user":"assistant","turn "+i);is(l.get(i)[1]!=null&&!l.get(i)[1].isEmpty(),true,"text "+i);}}
    // The examples themselves leave nothing out, in any tone
    for(Rewrite.Tone t:Rewrite.Tone.values()){List<String[]> l=Rewrite.talk(t,"x",null);for(int i=1;i<l.size()-1;i+=2)is(Rewrite.lost(l.get(i)[1].substring(9),l.get(i+1)[1]),Collections.emptyList(),t+" example "+i);}
    List<String[]> l=Rewrite.talk(Rewrite.Tone.FUNNY,"hi","Hello!");is(l.get(l.size()-2)[1],"Hello!","again");is(l.get(l.size()-3)[1],"Message: hi","again");
    is(Rewrite.talk(Rewrite.Tone.PRO,"मी उद्या येतोय",null).get(0)[1].contains("Devanagari"),true,"letters");is(Rewrite.talk(Rewrite.Tone.PRO,"mi udya yetoy",null).get(0)[1].contains("Devanagari"),false,"letters");
    // What models put around an answer
    is(Rewrite.clean("  \"See you at 5.\"\n","see you at 5"),"See you at 5.","quotes");is(Rewrite.clean("“See you.”","see you"),"See you.","curly");is(Rewrite.clean("I’m in the co\u2011op—the 4\u202fpm call can wait","x"),"I'm in the co-op, the 4 pm call can wait","signs");is(Rewrite.clean("It’s “fine” — really","it’s “ok” — no"),"It’s “fine” — really","own signs");is(Rewrite.clean("\"Yes\" is what she said, not \"no\"","x"),"\"Yes\" is what she said, not \"no\"","two quotes");is(Rewrite.clean("\"Hi\"","\"hi\""),"\"Hi\"","own quotes");is(Rewrite.clean("Message: Hi","hi"),"Hi","label");is(Rewrite.clean(null,"hi"),"","nothing");is(Rewrite.clean("'","hi"),"'","one quote");is(Rewrite.clean("I'm late, boss'","x"),"I'm late, boss'","apostrophe");
    // What a new version leaves out
    lost("rent is Rs 18,500, due on the 1st","Your rent of Rs 18500 was due on the 1st");lost("meet at 7:00 with Priya","See Priya at 7");lost("call 98200 12345 by 5:30","Call 98200 12345 by 5","5:30");lost("give my wishes to Sneha and Amit","Best wishes to Sneha!","Amit");lost("see https://a.co/x1, ok","Look at https://a.co/x1");lost("see https://a.co/x1, ok","Look there","https://a.co/x1");lost("gpay me on yash@okbank","Pay me","yash@okbank");lost("i need 2 days","I need two days");lost("i need 2 days","I need days","2");lost("I am at home. Then I go","Home, then out");lost("ask @ravi about #food","Ask Ravi","@ravi","#food");lost("due on the 1st","It is due","1st");lost("due on 14th Feb","Due Feb 14");lost("","x");
    is(Rewrite.in(0),"in a moment","in");is(Rewrite.in(7),"in 7 seconds","in");is(Rewrite.in(432),"in 7 minutes","in");is(Rewrite.in(20000),"in about 6 hours","in");
    is(Rewrite.key(" gsk_abcDEF0123456789abcd \n"),true,"key");is(Rewrite.key("hello gsk_abcDEF0123456789abcd"),false,"not key");is(Rewrite.key(null),false,"no key");
    System.out.println(bad==0?"ok rewrites":bad+" bad");if(bad>0)System.exit(1);}
}
