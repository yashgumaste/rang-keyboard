package com.rang.keyboard;
import java.io.*;import java.util.*;
/** Desktop checks for autocorrect that follows the sentence. Run with android/test/run.sh. */
public class SenseTest {
  static int bad;static Lang L;
  /** Types a line word by word, as the keyboard does it. */
  static String type(String line){List<String> o=new ArrayList<>();for(String w:line.split(" ")){String b=o.isEmpty()?"":String.join(" ",o)+" ";String f=L.look(w,null,true,Follow.spot(b,true)).fix,now=f==null?w:f;
      if(!o.isEmpty()&&now.indexOf(' ')<0){String one=o.get(o.size()-1),r=L.back(Follow.spot(b.substring(0,b.length()-one.length()-1),true),one.toLowerCase(),now.toLowerCase());if(r!=null)o.set(o.size()-1,Lang.cased(one,r));}o.add(now);}return String.join(" ",o);}
  static void check(boolean ok,String s){if(!ok){bad++;System.out.println("FAIL "+s);}}
  public static void main(String[] a)throws Exception{L=GlideTest.lang(a[0]);long t=System.nanoTime();L.sense.load(new FileInputStream(a[0]+"/sense.bin"));System.out.printf("sense.bin read in %d ms%n",(System.nanoTime()-t)/1000000);
    String[][] fix={{"how ate you","how are you"},{"i will call yoi later","I will call you later"},{"thank you fir your help","thank you for your help"},{"a letter form my friend","a letter from my friend"},{"i want too go home","I want to go home"},{"she is taller then me","she is taller than me"},{"what is you name","what is your name"},{"are you going too the party","are you going to the party"},
      {"i ma on my way","I am on my way"},{"he is at hone","he is at home"},{"i will be their in ten minutes","I will be there in ten minutes"},{"its raining here","it's raining here"},{"i ate a apple and an banana","I ate an apple and a banana"},{"A hour ago","An hour ago"},{"can you here me","can you hear me"},{"one off my friends","one of my friends"},{"teh next day","the next day"}};
    for(String[] s:fix){String o=type(s[0]);check(o.equals(s[1]),s[0]+" became "+o);}
    for(String s:("a university|an hour|a one time thing|a European trip|an umbrella|he works for a us company|this is too much|me too|then we went home|better than nothing|I form my own opinion|is it their house|you and your friends|kya kar raha hai|mala mahit nahi to ala|main ghar pe hu|tu kay kartoy|kal milte hai|theek hai yaar|mi ghari aahe|ho na|see you there|there is a problem|take a right turn|"
        +"I know now|no I will not|write it down|the rest of the day|get off the bus|where were you|we were late|it lost its way|a few days|I had a fun day|send me the file|he is in the meeting|the dog ate it|we ate at home").split("\\|")){String o=type(s);check(o.equals(s),s+" became "+o);}
    // Without the sentence it works as before, and blocked words stay blocked
    check(L.look("form",null,true,null).fix==null,"form changed on its own");L.blocked=new HashSet<>(Arrays.asList("from"));check(!type("a letter form my friend").contains("from"),"blocked word");L.blocked=Collections.emptySet();
    check(L.look("na",null,true,Follow.spot("my ",true)).show.contains("name"),"completion "+L.look("na",null,true,Follow.spot("my ",true)).show);
    check(L.look("ides",null,true,Follow.spot("is a good ",true)).show.contains("idea"),"idea wasn't offered");
    // Sloppy swipes
    String[] sw={"what is your ","name","i have to ","go","she is on the ","phone","see you ","soon","good ","morning"};Random r=new Random(3);int was=0,is=0,n=0;for(int k=0;k<60;k++)for(int i=0;i<sw.length;i+=2){float[][] g=GlideTest.swipe(L.mid,sw[i+1],r,.32f,5);n++;List<String> x=L.glide(g[0],g[1],g[0].length,1.5f),y=L.glide(g[0],g[1],g[0].length,1.5f,Follow.spot(sw[i],true));if(!x.isEmpty()&&x.get(0).equals(sw[i+1]))was++;if(!y.isEmpty()&&y.get(0).equals(sw[i+1]))is++;}
    System.out.println("sloppy swipes right: "+was+" alone, "+is+" with the sentence, of "+n);check(is>=was,"swipes");
    t=System.nanoTime();for(int i=0;i<100;i++){L.look("frme",null,true,Follow.spot("a letter ",true));L.back(Follow.spot("a letter ",true),"form","my");}System.out.printf("%.1f ms a word%n",(System.nanoTime()-t)/1e8);
    System.out.println(bad==0?"all passed":bad+" failed");System.exit(bad==0?0:1);}
}
