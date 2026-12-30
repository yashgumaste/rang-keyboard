package android.graphics;
/** The parts of Android's Color that Palette needs, because android.jar has no working code in it. */
public class Color {
  public static final int BLACK=0xff000000,WHITE=0xffffffff;
  public static int red(int c){return c>>16&255;}
  public static int green(int c){return c>>8&255;}
  public static int blue(int c){return c&255;}
  public static int alpha(int c){return c>>>24;}
  public static int rgb(int r,int g,int b){return 0xff000000|r<<16|g<<8|b;}
  private static double lin(int v){double x=v/255d;return x<=.04045?x/12.92:Math.pow((x+.055)/1.055,2.4);}
  public static float luminance(int c){return(float)(.2126*lin(red(c))+.7152*lin(green(c))+.0722*lin(blue(c)));}
}
