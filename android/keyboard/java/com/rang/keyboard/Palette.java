package com.rang.keyboard;
import android.graphics.Color;
/** Two colours in, a whole readable keyboard out. */
final class Palette {
  static final int SOFT=0,FULL=1,LINE=2,/** The soft tint with a line around each key. */EDGED=3;final int bg,ac,on,ink,fn,edge,soft,send;final int st;private final float t0,t1;
  static int mix(int a,int b,float t){return Color.rgb(Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*t),Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*t),Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*t));}
  static double lum(int c){return Color.luminance(c);}
  static double cr(int a,int b){double x=lum(a),y=lum(b);return(Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
  static int read(int on,int ac){int b=Color.BLACK;for(float t:new float[]{.72f,.86f,1}){int d=mix(ac,Color.BLACK,t),l=mix(ac,Color.WHITE,t);b=cr(d,on)>cr(l,on)?d:l;if(cr(b,on)>=6)return b;}return b;}
  Palette(int bg,int a,int st){this(bg,a,0,st);}
  /** send: the colour of the app's send button for the enter key, or 0 to use the accent. */
  Palette(int bg,int a,int sd,int st){this.bg=bg|0xff000000;this.st=st;a|=0xff000000;int far=lum(bg)>.35?Color.BLACK:Color.WHITE;for(int i=0;i<9&&cr(a,this.bg)<2.2;i++)a=mix(a,far,.14f);ac=a;if(sd==0)sd=a;sd|=0xff000000;for(int i=0;i<9&&cr(sd,this.bg)<1.6;i++)sd=mix(sd,far,.14f);send=sd;
    boolean dk=lum(bg)<.2;t0=dk?.16f:.13f;t1=.2f;on=read(ac,ac);ink=read(this.bg,ac);edge=mix(this.bg,ac,.7f);soft=mix(ink,this.bg,.24f);
    fn=st==LINE?mix(this.bg,ac,.1f):st==FULL?mix(ac,lum(ac)>.35?Color.WHITE:Color.BLACK,.3f):mix(this.bg,ac,dk?.44f:.42f);}
  int key(float f){return st==FULL?mix(ac,bg,.16f*(1-f)):st==LINE?bg:mix(bg,ac,t0+t1*f);}
  int card(){return mix(bg,ac,t0+t1*.3f);}
}
