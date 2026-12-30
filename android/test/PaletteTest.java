package com.rang.keyboard;
/** Desktop checks that all letters share one colour that is easy to read. Prints how far the key colours had to move together. */
public class PaletteTest {
  static int bad,n,tight;
  static void check(int bg,int ac,String why){for(int st=0;st<4;st++){Palette p=new Palette(bg,ac,st);n++;double w=Palette.cr(p.text,p.fn);for(int i=0;i<=10;i++)w=Math.min(w,Palette.cr(p.text,p.key(i/10f)));
      if(w<4.45||Palette.cr(p.on,p.ac)<4.45){bad++;if(bad<20)System.out.printf("FAIL %s bg %06x accent %06x style %d: %.2f%n",why,bg&0xffffff,ac&0xffffff,st,w);}
      if(st==0&&Palette.cr(p.fn,p.bg)<1.25)tight++;}}
  public static void main(String[] a){int[] v={0,64,128,192,255};
    check(0xff004d00,0xff00ff00,"Yash's green app");
    for(int r:v)for(int g:v)for(int b:v)for(int x:v)for(int y:v)for(int z:v)check(0xff000000|r<<16|g<<8|b,0xff000000|x<<16|y<<8|z,"any");
    java.util.Random q=new java.util.Random(7);for(int i=0;i<20000;i++)check(0xff000000|q.nextInt(1<<24),0xff000000|q.nextInt(1<<24),"random");
    Palette p=new Palette(0xff004d00,0xff00ff00,0);System.out.printf("green: text %06x keys %06x %06x special %06x%n",p.text&0xffffff,p.key(0)&0xffffff,p.key(1)&0xffffff,p.fn&0xffffff);
    System.out.println(tight+" of "+n/4+" soft tints have special keys close to the background");System.out.println(bad==0?"key letters passed":bad+" failed");System.exit(bad==0?0:1);}
}
