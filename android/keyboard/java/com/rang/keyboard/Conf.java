package com.rang.keyboard;
import android.content.*;
/** Settings shared by the setup screen and the keyboard. */
final class Conf {
  static SharedPreferences sp(Context c){return c.getSharedPreferences("rang",0);}
  static final String[] SHAPES={"Pebble","Honeycomb","Bubble","Tile"},STYLES={"Soft tint","Full accent","Outline","Tint with outline"};
  /** Every on/off setting with its starting value. The settings screens and the keyboard both read it from here. */
  enum Sw{
    NUM("num",true),EMOROW("emojiRow",false),DEVA("deva",false),EMOJI("emoji",true),SIZE("sizeBtn",true),FLOAT("float",true),HOLD("hold",true),SYMS("syms",true),
    SWIPE("swipe",true),TRAIL("trail",true),SUGGEST("suggest",true),NEXT("next",true),EMOSUG("emoSug",true),AUTO("auto",true),TOUCH("touch",true),OWN("own",true),INDIAN("indian",true),CAPS("caps",true),DOT("dot",true),CUTS("cuts",true),SUMS("sums",true),HEAT("heat",true),VOICE("voice",true),LOCAL("local",false),
    CLIP("clip",true),PICS("pics",true),SHOTS("shots",false),PICKS("picks",true),
    READ("read",true),WARN("warn",true),SEND("send",true),RIPPLE("ripple",true),POPS("pops",true),BUZZ("buzz",true),ZONES("zones",false),UPDATES("updates",true),DEV("dev",false),BLINK("blink",true);
    final String key;final boolean def;Sw(String k,boolean d){key=k;def=d;}
    boolean on(SharedPreferences p){return p.getBoolean(key,def);}
  }
  /** How long unpinned clips stay, in minutes. 0 is for good. */
  static final String[] KEEP={"10 minutes","1 hour","1 day","1 week","Until I delete them"};static final int[] KEEP_MIN={10,60,1440,10080,0};static final int KEEP_DEF=1;
  static int keep(SharedPreferences p){return KEEP_MIN[Math.max(0,Math.min(4,p.getInt("clipKeep",KEEP_DEF)))];}
  /** How long a key is held before its second letter comes, in milliseconds. */
  static final int PRESS=400,PRESS_MIN=200,PRESS_MAX=800;
  final int style,row,width,dock,press;final float z;int shape;private final int all;private final java.util.EnumMap<Sw,Boolean> sw=new java.util.EnumMap<>(Sw.class);
  Conf(SharedPreferences p){this(p,p.getInt("row",54),p.getInt("width",100),p.getInt("dock",1));}
  /** The settings with a size that is still being dragged, so not saved yet. */
  static Conf sized(SharedPreferences p,int row,int width,int dock){return new Conf(p,row,width,dock);}
  private Conf(SharedPreferences p,int r,int w,int k){row=r;width=w;dock=k;all=shape=p.getInt("shape",0);style=p.getInt("style",0);press=Math.max(PRESS_MIN,Math.min(PRESS_MAX,p.getInt("press",PRESS)));z=p.getInt("z",70)/100f;for(Sw s:Sw.values())sw.put(s,s.on(p));}
  boolean on(Sw s){return sw.get(s);}
  /** Uses the shape chosen for one app, or the general one. */
  void app(SharedPreferences p,String pkg){shape=p.getInt("shape:"+pkg,all);}
  boolean vary(){return shape==0||shape==2;}
}
