package com.rang.keyboard;
/** What a swipe on backspace takes, when the evening dims the colours, and what the edit buttons are. No Android classes, so it can be tested on a desktop. */
final class Edits {
  /** The buttons of the edit row, in order. */
  static final String[] ROW={"edUndo","edRedo","edAll","edCut","edCopy","edPaste"};
  private static boolean part(int c){int t=Character.getType(c);return Character.isLetterOrDigit(c)||c=='\''||c=='’'||t==Character.NON_SPACING_MARK||t==Character.COMBINING_SPACING_MARK;}
  /** How many characters at the end of b make up the last word, with the spaces and signs after it. A line break is taken by itself. */
  static int word(String b){int i=b.length();while(i>0&&Character.isWhitespace(b.charAt(i-1))){i--;if(b.charAt(i)=='\n')return b.length()-i;}
    while(i>0){int c=b.codePointBefore(i);if(part(c)||Character.isWhitespace(c))break;i-=Character.charCount(c);}
    while(i>0){int c=b.codePointBefore(i);if(!part(c))break;i-=Character.charCount(c);}return b.length()-i;}
  /** Whether hour is in the evening that starts at from and ends at to. The same hour twice means always. */
  static boolean night(int from,int to,int hour){return from==to||(from<to?hour>=from&&hour<to:hour>=from||hour<to);}
  /** How wide the gap of a split keyboard is, or 0 where the screen is too narrow for one. Both in dp. */
  static float gap(float w){return w<520?0:Math.max(.18f*w,Math.min(.5f*w,w-500));}
  /** An hour as people say it. */
  static String hour(int h){return(h%12==0?12:h%12)+(h<12?" am":" pm");}
}
