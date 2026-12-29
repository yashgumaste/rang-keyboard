package com.rang.keyboard;
import android.content.*;
/** Settings shared by the setup screen and the keyboard. */
final class Conf {
  static SharedPreferences sp(Context c){return c.getSharedPreferences("rang",0);}
  int shape,style,row,width,dock;float z;boolean zones,buzz,pops;
  Conf(SharedPreferences p){shape=p.getInt("shape",0);style=p.getInt("style",0);row=p.getInt("row",54);width=p.getInt("width",100);dock=p.getInt("dock",1);z=p.getInt("z",70)/100f;zones=p.getBoolean("zones",false);buzz=p.getBoolean("buzz",true);pops=p.getBoolean("pops",true);}
  static final String[] SHAPES={"Pebble","Honeycomb","Bubble","Tile"},STYLES={"Soft tint","Full accent","Outline"};
}
