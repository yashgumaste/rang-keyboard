package com.rang.keyboard;
import android.content.*;import android.graphics.*;import android.os.Build;
import java.io.*;import java.util.*;
/** Rang's own screens in Material 3 Expressive: one accent, the colours made from it, the fonts and the icons. */
final class Look {
  static final String[] ACCENTS={"Rang purple","Teal","Green","Yellow","Orange","Red","Pink","Blue"},MODES={"Device","Light","Dark"};
  /** Each accent for light screens, then for dark ones. */
  private static final int[][] AC={{0xff4a1fc4,0xffb9a2ff},{0xff007a7a,0xff3fe3e3},{0xff00764a,0xff5cf2a6},{0xff7a5a00,0xffffd84a},{0xff9a4600,0xffffa366},{0xffb3262e,0xffff8f86},{0xffb3207d,0xffff7fd6},{0xff1f63b0,0xff7ab8ff}};
  /** Containers and what goes on them, for the coloured icon shapes. */
  static final int VIOLET=0,PINK=1,AMBER=2,MINT=3,SKY=4,MAIN=5;
  private static final int[][] TL={{0xffe6deff,0xff1c0062},{0xffffd8ee,0xff3d0029},{0xffffdfa6,0xff2b1a00},{0xffb2f5cf,0xff002112},{0xffd3e4ff,0xff001c3a}},TD={{0xff2c1d63,0xffe5dbff},{0xff4a0e3c,0xffffd5f2},{0xff463000,0xffffe5b0},{0xff00391f,0xffb8ffd9},{0xff0e2c4f,0xffd3e6ff}};
  final boolean dark;final int pri,onPri,priC,onPriC,bg,card,high,top,ink,soft,faint,line;

  /** Settings about Rang's own screens and updates, kept apart from the keyboard's settings. */
  static SharedPreferences sp(Context c){return c.getSharedPreferences("app",0);}
  Look(Context c){SharedPreferences s=sp(c);int m=s.getInt("mode",0),a=s.getInt("accent",0);dark=m==2||m==0&&AppColors.night(c);pri=accent(c,a,dark);
    int w=Color.WHITE,b=Color.BLACK;onPri=Palette.cr(w,pri)>=4.5?w:Palette.mix(pri,b,.85f);
    if(dark){priC=Palette.mix(b,pri,.3f);onPriC=Palette.mix(w,pri,.45f);bg=b;card=Palette.mix(0xff151517,pri,.055f);high=Palette.mix(0xff202023,pri,.075f);top=Palette.mix(0xff2c2c30,pri,.09f);ink=Palette.mix(0xfff4f4f6,pri,.05f);soft=Palette.mix(0xffb4b4ba,pri,.08f);faint=Palette.mix(0xff8a8a92,pri,.08f);line=Palette.mix(0xff36363b,pri,.1f);}
    else{priC=Palette.mix(w,pri,.17f);onPriC=Palette.mix(b,pri,.55f);bg=Palette.mix(0xfffbfbfd,pri,.02f);card=Palette.mix(0xfff1f1f4,pri,.04f);high=Palette.mix(0xffe6e6ea,pri,.06f);top=Palette.mix(0xffd6d6dc,pri,.07f);ink=Palette.mix(0xff141418,pri,.06f);soft=Palette.mix(0xff4a4a52,pri,.08f);faint=Palette.mix(0xff6a6a73,pri,.08f);line=Palette.mix(0xffc8c8d0,pri,.08f);}}
  /** The last accent follows the wallpaper, on Android 12 and later. */
  static int accent(Context c,int i,boolean dark){if(i==AC.length&&Build.VERSION.SDK_INT>=31)return c.getColor(dark?android.R.color.system_accent1_200:android.R.color.system_accent1_600);return AC[i<0||i>=AC.length?0:i][dark?1:0];}
  int tone(int k){return k==MAIN?priC:(dark?TD:TL)[k][0];}
  int on(int k){return k==MAIN?onPriC:(dark?TD:TL)[k][1];}

  /* ---- fonts ---- */
  private static final Map<String,Typeface> FACES=new HashMap<>();private static Map<String,String> codes;
  static Typeface face(Context c,String n){return FACES.computeIfAbsent(n,k->{try{boolean f=k.equals("filled");Typeface.Builder b=new Typeface.Builder(c.getAssets(),"fonts/"+(f?"icons":k)+".ttf");if(f)b.setFontVariationSettings("'FILL' 1");Typeface t=b.build();return t==null?Typeface.DEFAULT:t;}catch(RuntimeException e){return Typeface.DEFAULT;}});}
  /** The character that draws a Material Symbol. A name this version doesn't know draws a star. */
  static String icon(Context c,String n){if(codes==null){codes=new HashMap<>();try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getAssets().open("fonts/icons.txt")))){for(String l;(l=r.readLine())!=null;){int i=l.indexOf(' ');codes.put(l.substring(0,i),new String(Character.toChars(Integer.parseInt(l.substring(i+1),16))));}}catch(IOException e){}}
    String s=codes.get(n);return s!=null?s:codes.getOrDefault("star","");}
}
