package com.rang.keyboard;
import java.io.*;import java.util.*;
/** Desktop checks for next words and emojis. Run with android/test/run.sh. */
public class FollowTest {
  static int bad;
  static void check(boolean ok,String s){if(!ok){bad++;System.out.println("FAIL "+s);}}
  static String at(String b,boolean whole){Follow.Spot s=Follow.spot(b,whole);return s==null?"none":s.two+"|"+s.one;}
  public static void main(String[] a)throws Exception{
    Lang L=new Lang();L.load(new FileInputStream(a[0]+"/words.txt"),new FileInputStream(a[0]+"/indian.txt"),new FileInputStream(a[0]+"/next.txt"));
    Follow F=new Follow(L);F.load(new FileInputStream(a[0]+"/follow.txt"),new FileInputStream(a[0]+"/emoji-words.txt"));
    String[][] spots={{"","null|^"},{"Hello ","^|hello"},{"how are ","how|are"},{"how are","none"},{"See you. ","null|^"},{"Hi\n","null|^"},{"Hi. how are ","how|are"},{"yes, i ",",|i"},{"yes, ","null|,"},{"it costs 50 ","none"},{"😀 ","none"},{"me@home ","none"},{"(good ","null|good"},{"Hi\nthank you ","thank|you"},{"Hi\nthank ","^|thank"},{"well-known ","none"},{"I'm ","^|i'm"},{"मी घरी ","मी|घरी"}};
    for(String[] s:spots)check(at(s[0],true).equals(s[1]),"spot '"+s[0]+"' was "+at(s[0],true));
    check(at("abc you ",false).equals("null|you"),"cut off word "+at("abc you ",false));check(at("you ",false).equals("none"),"cut off");
    String[][] n={{"how are ","you"},{"thank you ","so"},{"on my ","way"},{"happy ","birthday"},{"good ","morning"},{"let me ","know"},{"kya kar ","raha"},{"kay ","kartoy"},{"mala mahit ","nahi"},{"theek ","hai"},{"i am going ","to"},{"Do you ","want"},{"","I"}};
    for(String[] s:n){List<String> g=F.next(Follow.spot(s[0],true),3,false);check(g.contains(s[1]),"after '"+s[0]+"' came "+g);}
    L.indian=false;check(!F.next(Follow.spot("kya kar ",true),3,false).contains("raha"),"Hinglish when off");L.indian=true;
    for(String w:"how are|i will|the|you|to|my|is|want to|a".split("\\|"))System.out.println(w+" > "+F.next(Follow.spot(w+" ",true),3,false));
    Set<String> no=new HashSet<>();try(BufferedReader r=new BufferedReader(new FileReader(a[0]+"/follow.txt"))){String s=r.readLine();no.addAll(Arrays.asList(s.substring(1).split(" ")));int lines=0;while((s=r.readLine())!=null){lines++;for(String w:s.split("[\t ]"))check(!no.contains(w),"rude word "+w);}check(lines>8000,"list");}
    String[][] e={{null,"pizza","🍕"},{"happy","birthday","🎂"},{"good","night","🌙"},{null,"Birthday","🎂"},{null,"dhanyavaad","🙏"},{null,"chaha","☕"}};
    for(String[] s:e){String[] g=F.emojis(s[0],s[1]);check(g.length>0&&g[0].equals(s[2]),s[1]+" gave "+Arrays.toString(g));}check(F.emojis(null,"the").length==0,"the");
    System.out.println(bad==0?"all passed":bad+" failed");System.exit(bad==0?0:1);}
}
