package com.rang.keyboard;
/** Desktop checks for sums and for the Devanagari keys. */
public class SumsTest {
  static int bad;
  static void is(String in,String want){Sums.Sum s=Sums.find(in);String got=s==null?null:s.answer;if(want==null?got!=null:!want.equals(got)){bad++;System.out.println("FAIL "+in+" gave "+got+", not "+want);}}
  public static void main(String[] a){
    String[] ok={"450*3","1350","450*3=","1350","450 * 3 = ","1350","I paid 200+50","250","total is 1,00,000+500","100500","1,000*2","2000","450x3","1350","12÷4","3","10/4","2.5","10/3","3.333333","2+3*4","14","(2+3)*4","20","200+10%","220","200-10%","180","18%*500","90","2^10","1024","-5+3","-2","0.1+0.2","0.3","₹450*3","1350","1.5*2","3","99999*99999","9999800001","5-5","0","2*(3+4)","14","9×9","81","room 5 450*3","1350","4 + 5","9"};
    for(int i=0;i<ok.length;i+=2)is(ok[i],ok[i+1]);
    for(String s:new String[]{"","450","450*","hello","29-12-2026","29/12/2026","2026-12-29","24/7","+91 98765 43210","+91-9876543210","022-23456789","98765-43210","1-800-555-1234","5/0","abc-12","a@5+5","x3","1,2","3.5","50%","www.x.com/2-3","3:30-4","192.168.1.1","(5)","1,23+4","9^999","call 555 1234","hello 5"})is(s,null);
    for(String k:"क ख ह ़ ऱ ळ क़ य़".replace("क\u093c","\u0958").replace("य\u093c","\u095f").split(" "))if(!Engine.joins(k.charAt(0))){bad++;System.out.println("FAIL joins "+k);}
    for(String k:"ा ् ं अ । a".split(" "))if(Engine.joins(k.charAt(0))){bad++;System.out.println("FAIL joins "+k);}
    String[] full={"ा","आ","ि","इ","ी","ई","ु","उ","ू","ऊ","े","ए","ै","ऐ","ो","ओ","ौ","औ","ृ","ऋ","ॉ","ऑ","्","अ","क","क","ं","ं"},up={"क","ख","र","ऱ","ल","ळ","स","श","य","ष","म","ण","च","छ","ट","ठ","ह","ङ","त","थ","व","\u093c","न","ञ","ज","झ","ड","ढ","द","ध","ग","घ","ब","भ","प","फ","ं","ँ","ॉ","ॅ","ृ","ः"};
    for(int i=0;i<full.length;i+=2)if(!Engine.full(full[i]).equals(full[i+1])){bad++;System.out.println("FAIL full "+full[i]);}
    for(int i=0;i<up.length;i+=2)if(!Engine.up(up[i]).equals(up[i+1])){bad++;System.out.println("FAIL up "+up[i]+" "+Engine.up(up[i]));}
    Engine.Pad p=Engine.pad(1000,450,Engine.DEVA,.7f,true,null,null);for(Engine.Site s:p.s)if(!Engine.hit(p,s.x,s.y,0).k.equals(s.k)||s.hw<30){bad++;System.out.println("FAIL key "+s.k+" "+s.hw);}
    System.out.println(bad==0?"sums and Devanagari passed":bad+" failed");System.exit(bad==0?0:1);}
}
