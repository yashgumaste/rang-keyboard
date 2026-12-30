package com.rang.keyboard;
import android.graphics.Path;
import java.util.*;
/** Every key is a site with a reach. A touch goes to the smallest (distance² - reach²), so cells never leave gaps. */
final class Engine {
  static final float[] F={8.25f,1.6f,2.95f,3.66f,12.05f,2.23f,2.16f,5.06f,7.34f,.22f,.88f,4.15f,2.54f,7.04f,7.96f,2.02f,.09f,6.02f,6.32f,9.18f,2.91f,1.05f,1.98f,.19f,2.07f,.08f};
  static final String[][] PAGES={{"qwertyuiop","asdfghjkl","zxcvbnm"},{"1234567890","@#₹_&-+()/","*\"':;!?"},{"~`|•√π÷×§∆","£¢€¥^°={}\\","%©®™✓[]"}};
  /** The symbol pages when the number row already shows the digits. */
  static final String[][] WITH_ROW={PAGES[0],{"@#₹_&-+()/","%=<>[]{}|\\","*\"':;!?"},{"~`^°•√π∆§¶","£¢€¥×÷©®™","¿¡«»✓…–"}};
  /** Devanagari in the InScript order, which Indian computers use. The third row's keys are a little narrower. */
  static final String[] DEVA={"ौैाीूबहगदजड","ोे्िुपरकतचट","ृॉंमनवलसय"},DEVA_UP={"औऐआईऊभङघधझढ","ओएअइउफऱखथछठ","ःॅँणञ़ळशष"};
  private static final String DK=DEVA[0]+DEVA[1]+DEVA[2],DU=DEVA_UP[0]+DEVA_UP[1]+DEVA_UP[2];
  /** How often each Devanagari key is used, half Hindi and half Marathi, from prototype-src/devanagari.py. */
  static final float[] FD={.39f,1f,10.65f,4.47f,.94f,1.95f,3.25f,1.53f,2.4f,1.53f,1.1f,2.25f,6.29f,6.75f,3.93f,1.69f,3.46f,6.81f,6.97f,4.36f,1.52f,1.51f,.2f,.38f,2.92f,3.7f,3.72f,2.96f,3.26f,4.88f,3.26f};
  static int di(String k){return k.length()==1?DK.indexOf(k.charAt(0)):-1;}
  /** The letter on a Devanagari key's second level. */
  static String up(String k){int i=di(k);return i<0?k:""+DU.charAt(i);}
  /** Vowel signs join on to a consonant. Anywhere else the full vowel is meant. */
  static String full(String k){int i=di(k);if(i<0)return k;char c=k.charAt(0);return c=='ृ'?"ऋ":c=='ॉ'?"ऑ":"ौैाीूोे्िु".indexOf(c)>=0?""+DU.charAt(i):k;}
  /** The sign that goes on a consonant can follow this letter: a consonant, or one with a dot below. */
  static boolean joins(char c){return c>='\u0915'&&c<='\u0939'||c=='\u093c'||c>='\u0958'&&c<='\u095f';}
  /** A letter whose key grows with how common it is. */
  static boolean sized(String k){return li(k)>=0||di(k)>=0;}
  static final class Site{String k;float x,y,hw,a;/** On the right half of a split keyboard. */boolean right;Site(String k,float x,float y,float hw,float a){this.k=k;this.x=x;this.y=y;this.hw=hw;this.a=a;}}
  static final class Pad{final List<Site> s=new ArrayList<>();float w,h,m;}
  /** The sign typed by holding each letter, in the places people know from Gboard. */
  private static final String[] SIGNS={"%\\|=[]<>{}","@#₹_&-+()","*\"':;!?"};
  static String sign(String k){if(li(k)>=0)for(int r=0;r<3;r++){int i=PAGES[0][r].indexOf(k);if(i>=0)return""+SIGNS[r].charAt(i);}return null;}
  static int li(String k){return k.length()==1&&k.charAt(0)>='a'&&k.charAt(0)<='z'?k.charAt(0)-'a':-1;}
  static float norm(String k){int i=li(k);if(i>=0)return(float)Math.sqrt(F[i]/12.05);i=di(k);return i<0?.5f:(float)Math.sqrt(FD[i]/10.65);}
  static float grow(String k,float s){return!sized(k)?1:1+s*.6f*(norm(k)-.5f);}
  /** touch: how far each letter's touches usually land from its middle, in key widths and heights, or null. */
  static Pad pad(float W,float H,String[] rows,float st,boolean vary,int[] next,float[][] touch){
    Pad p=new Pad();float u=W/10,h=H/3;p.w=W;p.h=H;p.m=(u/h)*(u/h);
    for(int r=0;r<3;r++){String row=rows[r];int n=row.length();float edge=rows==DEVA?1.2f:1.5f,side=r==2?edge:n>=10?0:vary?.22f:.5f,span=10-2*side,sum=0,y=h*(r+.5f);
      for(int i=0;i<n;i++)sum+=vary?grow(""+row.charAt(i),st):1;float k=span/sum,x=side*u;
      if(r==2)p.s.add(new Site("shift",edge/2*u,y,edge/2*u,edge*.4f*u));
      for(int i=0;i<n;i++){String c=""+row.charAt(i);float w=(vary?grow(c,st):1)*k*u,a=vary?w/2:u/2*grow(c,st);int l=li(c);
        if(next!=null&&l>=0)a*=1+st*.26f*(next[l]/9f-.33f);p.s.add(new Site(c,x+w/2+(touch!=null&&l>=0?touch[l][0]*u:0),y+(touch!=null&&l>=0?touch[l][1]*h:0),w/2,a));x+=w;}
      if(r==2){Site b=new Site("back",W-edge/2*u,y,edge/2*u,edge*.4f*u);b.right=true;p.s.add(b);}
      for(int i=(n+1)/2,at=p.s.size()-n-(r==2?1:0);i<n;i++)p.s.get(at+i).right=true;}
    return p;}
  /** gap: how far the right half has moved away from the left one. */
  static Site hit(Pad p,float x,float y,float gap){Site b=null;float m=Float.MAX_VALUE;for(Site s:p.s){float q=s.right?x-gap:x,d=(q-s.x)*(q-s.x)+p.m*(y-s.y)*(y-s.y)-s.a*s.a;if(d<m){m=d;b=s;}}return b;}
  /** Where x would be if the halves were together. In the gap it is the edge between them. */
  static float shut(Pad p,float x,float y,float gap){if(gap<=0)return x;float e=0,row=Math.max(0,Math.min(2,(float)Math.floor(y/(p.h/3))));for(Site s:p.s)if(!s.right&&Math.abs(s.y-p.h/3*(row+.5f))<p.h/6)e=Math.max(e,s.x+s.hw);return x<=e?x:x>=e+gap?x-gap:e;}
  static List<float[]> cell(Pad p,Site s,float gap,float cap){
    float l=Math.max(gap,s.x-s.hw*cap+gap),r=Math.min(p.w-gap,s.x+s.hw*cap-gap),v=cap<9?p.h*.215f:p.h,t=Math.max(gap,s.y-v),b=Math.min(p.h-gap,s.y+v);
    List<float[]> P=new ArrayList<>(Arrays.asList(new float[]{l,t},new float[]{r,t},new float[]{r,b},new float[]{l,b}));
    for(Site o:p.s){if(o==s||Math.abs(o.y-s.y)>p.h*.4f)continue;
      float nx=2*(o.x-s.x),ny=2*p.m*(o.y-s.y),c=o.x*o.x-s.x*s.x+p.m*(o.y*o.y-s.y*s.y)+s.a*s.a-o.a*o.a,L=(float)Math.hypot(nx,ny);nx/=L;ny/=L;c=c/L-gap;
      List<float[]> Q=new ArrayList<>();for(int i=0;i<P.size();i++){float[] a=P.get(i),q=P.get((i+1)%P.size());float da=nx*a[0]+ny*a[1]-c,dq=nx*q[0]+ny*q[1]-c;
        if(da<=0)Q.add(a);if(da*dq<0){float z=da/(da-dq);Q.add(new float[]{a[0]+z*(q[0]-a[0]),a[1]+z*(q[1]-a[1])});}}P=Q;}
    List<float[]> o=new ArrayList<>();for(int i=0;i<P.size();i++){float[] a=P.get(i),q=P.get((i+1)%P.size());if(Math.hypot(a[0]-q[0],a[1]-q[1])>.6)o.add(a);}return o;}
  static Path soft(List<float[]> P,float r){Path d=new Path();int n=P.size();for(int i=0;i<n;i++){float[] p=P.get(i),s=to(p,P.get((i+n-1)%n),r),e=to(p,P.get((i+1)%n),r);if(i==0)d.moveTo(s[0],s[1]);else d.lineTo(s[0],s[1]);d.quadTo(p[0],p[1],e[0],e[1]);}d.close();return d;}
  static float[] to(float[] p,float[] q,float r){float L=(float)Math.hypot(q[0]-p[0],q[1]-p[1]),t=Math.min(r,L/2)/L;return new float[]{p[0]+t*(q[0]-p[0]),p[1]+t*(q[1]-p[1])};}
}
