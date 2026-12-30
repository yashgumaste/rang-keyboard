package com.rang.keyboard;
import java.io.*;import java.util.*;
/** Desktop checks for autocorrect and the colour sampler. Run with android/test/run.sh. */
public class LangTest {
  static int bad;
  static void check(boolean ok,String s){if(!ok){bad++;System.out.println("FAIL "+s);}}
  public static void main(String[] a)throws Exception{
    Lang L=new Lang();L.load(new FileInputStream(a[0]+"/words.txt"),new FileInputStream(a[0]+"/indian.txt"),new FileInputStream(a[0]+"/next.txt"));
    String[] rows={"qwertyuiop","asdfghjkl","zxcvbnm"};for(int i=0;i<3;i++)for(int k=0;k<rows[i].length();k++)L.mid[rows[i].charAt(k)-'a']=new float[]{k+.5f+(i==0?0:i==1?.5f:1.5f),i+.5f};
    // Typos that must be fixed
    for(String s:("teh=the recieve=receive definately=definitely wierd=weird seperate=separate thier=their becuase=because tommorow=tomorrow dont=don't hwllo=hello wprk=work tgat=that jist=just meetinf=meeting tonigjt=tonight whta=what thsi=this adn=and yuo=you "
        +"freind=friend beleive=believe adress=address occured=occurred goverment=government messge=message abput=about sonething=something shoukd=should thnaks=thanks alot=a_lot im=I'm Teh=The").split(" ")){String[] x=s.split("=");String f=L.look(x[0],null,true).fix;check(x[1].replace('_',' ').equals(f),x[0]+" became "+f);}
    // Words that must be left alone
    for(String s:("nahi kya acha ahe aahe nako kasa bhai yaar zomato swiggy upi whatsapp mhanje karto pathavto okk hmm hahaha yesss lol brb omg btw idk tbh gm gn thx pls abt yaaar arre kaise gpay hdfc icici sbi api sql json github repo apk async config rutuja shinde patil "
        +"kulkarni joshi pawar gumaste chavan the hello Thane iPhone McD A1B2 fuck shit").split(" ")){String f=L.look(s,null,true).fix;check(f==null,s+" became "+f);}
    // Touches near the edge of the right key beat the letters that were typed
    Random r=new Random(5);int right=0,hurt=0,n=1500;String[] w="message because about where there people think water house right great world place sound still learn plant cover study never start school father train under story while along might close night".split(" ");
    for(int i=0;i<n;i++){String s=w[i%w.length];List<Lang.Tap> t=new ArrayList<>();StringBuilder b=new StringBuilder();for(char c:s.toCharArray()){float x=L.mid[c-'a'][0]+.3f*(float)r.nextGaussian(),y=L.mid[c-'a'][1]+.2f*(float)r.nextGaussian();int k=0;double best=99;for(int q=0;q<26;q++){double e=Math.hypot(x-L.mid[q][0],y-L.mid[q][1]);if(e<best){best=e;k=q;}}b.append((char)(k+'a'));t.add(new Lang.Tap((char)(k+'a'),x,y));}
      String f=L.look(b.toString(),t,true).fix,end=f==null?b.toString():f;if(end.equals(s))right++;else if(b.toString().equals(s))hurt++;}
    System.out.printf("simulated typing: %.1f%% right after autocorrect%n",100f*right/n);check(right>n*.88,"simulated typing");check(hurt==0,"correct words changed");
    // Colours: a white screen whose only colour is thin blue text, then a chat with a solid send button
    int W=1080,H=1600;int[] px=new int[W*H];Arrays.fill(px,-1);for(int y=600;y<640;y++)for(int x=100;x<500;x+=12)for(int k=0;k<3;k++)px[y*W+x+k]=k==1?0xff0747a6:0xff8fb0dd;
    int[] c=Sampler.read(px,W,H,3);check(c[0]==0xffffffff&&Sampler.dist(c[1],0xff0747a6)<20&&c[2]==0,"thin text "+hex(c));
    Arrays.fill(px,0xffefeae2);for(int y=0;y<250;y++)for(int x=0;x<W;x++)px[y*W+x]=0xff7a1fa2;for(int y=1440;y<1570;y++)for(int x=930;x<1060;x++)px[y*W+x]=0xffff7a00;
    c=Sampler.read(px,W,H,3);check(c[0]==0xffefeae2&&c[2]==0xffff7a00,"send button "+hex(c));Arrays.fill(px,0xff000000);for(int x=0;x<W;x+=3)px[60*W+x]=-1;check(Sampler.blank(px,W,3),"blank");px[900*W+500]=-1;check(!Sampler.blank(px,W,3),"black app");
    // Blocked words are never offered or corrected to, and can still be typed
    check(L.look("teh",null,true).fix.equals("the"),"teh before blocking");L.blocked=new HashSet<>(Arrays.asList("the","hello","don't"));check(!"the".equals(L.look("teh",null,true).fix),"blocked word was a correction");
    for(String s:new String[]{"hell","hwllo","th","dont"})for(String o:L.look(s,null,true).show)check(!L.blocked.contains(o.toLowerCase()),"blocked "+o+" was offered for "+s);check(L.look("hello",null,true).fix==null,"a blocked word was changed");check(L.show("hello")==null,"blocked next word");L.blocked=Collections.emptySet();
    System.out.println(bad==0?"all passed":bad+" failed");System.exit(bad==0?0:1);}
  static String hex(int[] c){StringBuilder b=new StringBuilder();for(int x:c)b.append(String.format("#%08X ",x));return b.toString();}
}
