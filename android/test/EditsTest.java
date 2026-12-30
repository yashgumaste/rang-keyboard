package com.rang.keyboard;
/** Desktop checks for swipes on backspace, night hours and the split keyboard. */
public class EditsTest {
  static int bad;
  static void is(String what,Object got,Object want){if(!got.equals(want)){bad++;System.out.println("FAIL "+what+" gave "+got+", not "+want);}}
  static void left(String in,String want){is("\""+in+"\"",in.substring(0,in.length()-Edits.word(in)),want);}
  public static void main(String[] a){
    left("","");left("hello","");left("hello world","hello ");left("hello world ","hello ");left("hello world!","hello ");left("hello, ","");left("don't","");left("a don’t","a ");left("hi 😀","hi ");left("hi 👍🏽","hi ");left("one\ntwo","one\n");left("one\n","one");left("one\n  ","one\n".trim());
    left("नमस्ते दुनिया","नमस्ते ");left("me@site.com","me@site.");left("   ","");left("price 1,350","price 1,");
    is("22 to 7 at 23",Edits.night(22,7,23),true);is("22 to 7 at 7",Edits.night(22,7,7),false);is("22 to 7 at 3",Edits.night(22,7,3),true);is("1 to 5 at 5",Edits.night(1,5,5),false);is("1 to 5 at 1",Edits.night(1,5,1),true);is("same hour",Edits.night(9,9,20),true);
    is("0",Edits.hour(0),"12 am");is("12",Edits.hour(12),"12 pm");is("22",Edits.hour(22),"10 pm");
    is("a phone upright",Edits.gap(411),0f);for(float w=520;w<1400;w+=20){float g=Edits.gap(w);if(g<.18f*w-1||g>.5f*w+1){bad++;System.out.println("FAIL gap at "+w);}}
    // Every key of a split keyboard is found at its own middle, and shut() brings that middle back to where it was.
    for(String[] rows:new String[][]{Engine.PAGES[0],Engine.PAGES[1],Engine.WITH_ROW[1],Engine.WITH_ROW[2],Engine.DEVA})for(boolean vary:new boolean[]{true,false})for(float gap:new float[]{0,300}){Engine.Pad p=Engine.pad(1000,360,rows,.7f,vary,null,null);int r=0;
      for(Engine.Site s:p.s){float x=s.x+(s.right?gap:0);is(s.k+" split",Engine.hit(p,x,s.y,gap).k,s.k);if(Math.abs(Engine.shut(p,x,s.y,gap)-s.x)>1){bad++;System.out.println("FAIL shut "+s.k);}if(s.right)r++;}
      if(gap>0){is("left hand t",Engine.hit(p,p.s.get(4).x+20,60,gap).k,p.s.get(4).k);if(rows==Engine.PAGES[0]){StringBuilder b=new StringBuilder();for(Engine.Site s:p.s)if(s.right)b.append(s.k);is("right half",b.toString(),"yuiophjklbnmback");}}}
    // A honeycomb: every cell is found at its middle, and its six corners are shared with its neighbours.
    for(String[] rows:new String[][]{Engine.PAGES[0],Engine.PAGES[1],Engine.PAGES[2],Engine.WITH_ROW[1],Engine.WITH_ROW[2],Engine.DEVA})for(float gap:new float[]{0,300}){Engine.Pad p=Engine.comb(1000,360,rows,0,null,null);StringBuilder all=new StringBuilder();
      for(Engine.Site s:p.s){float x=s.x+(s.right?gap:0);is(s.k+" honeycomb",Engine.hit(p,x,s.y,gap).k,s.k);if(s.x>0&&Math.abs(Engine.shut(p,x,s.y,gap)-s.x)>1){bad++;System.out.println("FAIL honeycomb shut "+s.k);}if(s.k.length()==1)all.append(s.k);
        if(s.k.length()==1&&gap==0){float v=120*Engine.POINT/2;for(float q:new float[]{-.9f,.9f}){is(s.k+" inside its point",Engine.hit(p,s.x,s.y+q*(60+v),0).k,s.y+q*(60+v)<0||s.y+q*(60+v)>360?Engine.hit(p,s.x,s.y+q*(60+v),0).k:s.k);}}}
      is("honeycomb letters",all.toString(),rows[0]+rows[1]+rows[2]);}
    System.out.println(bad==0?"Edits: all right":"Edits: "+bad+" wrong");if(bad>0)System.exit(1);}
}
