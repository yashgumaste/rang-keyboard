package com.rang.keyboard;
import android.graphics.Color;
/** Two colours in, a whole readable keyboard out. */
final class Palette {
  static final int SOFT=0,FULL=1,LINE=2,/** The soft tint with a line around each key. */EDGED=3;final int bg,ac,on,ink,fn,edge,soft,send,/** The one colour of the letters on all keys. */text;final int st;/** What the keys are tinted with, mostly the accent. */private final int tc;private final float t0,t1;
  static int mix(int a,int b,float t){return Color.rgb(Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*t),Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*t),Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*t));}
  static double lum(int c){return Color.luminance(c);}
  static double cr(int a,int b){double x=lum(a),y=lum(b);return(Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
  static int read(int on,int ac){int b=Color.BLACK;for(float t:new float[]{.72f,.86f,1}){int d=mix(ac,Color.BLACK,t),l=mix(ac,Color.WHITE,t);b=cr(d,on)>cr(l,on)?d:l;if(cr(b,on)>=6)return b;}return b;}
  Palette(int bg,int a,int st){this(bg,a,0,st);}
  /** send: the colour of the app's send button for the enter key, or 0 to use the accent. */
  Palette(int bg,int a,int sd,int st){this.bg=bg|0xff000000;this.st=st;a|=0xff000000;int far=lum(bg)>.35?Color.BLACK:Color.WHITE;for(int i=0;i<9&&cr(a,this.bg)<2.2;i++)a=mix(a,far,.14f);ac=a;if(sd==0)sd=a;sd|=0xff000000;for(int i=0;i<9&&cr(sd,this.bg)<1.6;i++)sd=mix(sd,far,.14f);send=sd;
    boolean dk=lum(bg)<.2,full=st==FULL;
    // Black or white is chosen once for the whole keyboard. The key colours then move closer together until that choice is easy to read on all of them.
    float a0=full?0:dk?.16f:.13f,a1=full?.16f:.2f,af=full?.3f:st==LINE?.1f:dk?.44f:.42f,best=-1;double most=0;int side=Color.BLACK,tint=ac;
    // On a middling background that can leave the keys as good as invisible, so the accent is also tried darker (or lighter, under black letters).
    for(float q:new float[]{0,.5f,.8f}){if(q>0&&(full||st==LINE||cr(fn(tint,this.bg,st,af*best,side),this.bg)>=1.3))break;
      for(int c:new int[]{Color.BLACK,Color.WHITE}){int a2=mix(ac,c==Color.BLACK?Color.WHITE:Color.BLACK,q);
        for(int i=20;i>=0;i--){float s=i/20f;double w=worst(c,c,this.bg,a2,st,a0*s,a1*s,af*s);if(w<EASY)continue;
          boolean better=q>0?cr(fn(a2,this.bg,st,af*s,c),this.bg)>cr(fn(tint,this.bg,st,af*best,side),this.bg):s>best||s==best&&w>most;
          if(better){best=s;most=w;side=c;tint=a2;}break;}}}
    tc=tint;t0=a0*best;t1=a1*best;fn=fn(tc,this.bg,st,af*best,side);int tx=side;for(float t:new float[]{.72f,.86f}){int c=mix(ac,side,t);if(worst(c,side,this.bg,tc,st,t0,t1,af*best)>=6){tx=c;break;}}text=tx;
    on=over(ac);ink=read(this.bg,ac);edge=mix(this.bg,ac,.7f);soft=mix(ink,this.bg,.24f);}
  /** The least contrast that is easy to read. */
  static final double EASY=4.5;
  private static int fn(int ac,int bg,int st,float t,int side){return st==FULL?mix(ac,side==Color.BLACK?Color.WHITE:Color.BLACK,t):mix(bg,ac,t);}
  private static int key(int ac,int bg,int st,float t0,float t1,float f){return st==FULL?mix(ac,bg,t1*(1-f)):st==LINE?bg:mix(bg,ac,t0+t1*f);}
  /** The contrast of c on the key where it is hardest to read. */
  private static double worst(int c,int side,int bg,int ac,int st,float t0,float t1,float tf){double w=Math.min(cr(c,fn(ac,bg,st,tf,side)),st==FULL?cr(c,ac):99);for(int i=0;i<=4;i++)w=Math.min(w,cr(c,key(ac,bg,st,t0,t1,i/4f)));return w;}
  /** The colour to write with on a fill: the same as on the letters wherever that is easy to read. */
  int over(int fill){return cr(text,fill)>=EASY?text:read(fill,ac);}
  int key(float f){return key(tc,bg,st,t0,t1,f);}
  int card(){return st==FULL||st==LINE?mix(bg,ac,lum(bg)<.2?.22f:.19f):key(.3f);}
}
