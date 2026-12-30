package com.ash.assistant;
import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.view.*;import android.widget.*;
final class Ui {
 static final int BG=0xff090d18,PANEL=0xff151b2c,INK=0xfff3f2ff,MUTED=0xffa9b4cc,ACCENT=0xffa99aff;
 static int dp(Context c,float n){return (int)(n*c.getResources().getDisplayMetrics().density+.5f);}
 static GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
 static TextView text(Context c,String s,int size,int color){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 static LinearLayout column(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(1);return l;}
 static void pad(View v,int n){int d=dp(v.getContext(),n);v.setPadding(d,d,d,d);}
 static void add(LinearLayout a,View v,int margin){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(a.getContext(),margin);a.addView(v,p);}
 static Button button(Context c,String s,boolean primary){Button b=new Button(c);b.setText(s);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(primary?BG:INK);b.setBackground(bg(primary?ACCENT:PANEL,dp(c,16)));b.setMinHeight(dp(c,52));return b;}
 static class Orb extends View{
  Paint p=new Paint(3); boolean active=false;
  Orb(Context c){super(c);setContentDescription("Speak to ASH");}
  protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)*.78f;for(int i=4;i>=1;i--){p.setColor(Color.argb(12+i*5,155,130,255));c.drawCircle(x,y,r+i*r*.07f,p);}p.setShader(new RadialGradient(x-r*.25f,y-r*.35f,r*1.4f,new int[]{0xffded7ff,0xff7867ef,0xff272452},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,r,p);p.setShader(null);p.setColor(0xfff4f1ff);p.setStrokeWidth(r*.045f);p.setStyle(Paint.Style.STROKE);c.drawCircle(x,y,r*.83f,p);p.setStyle(Paint.Style.FILL);p.setStrokeCap(Paint.Cap.ROUND);for(int i=-2;i<=2;i++){float h=r*(active?(.22f+.12f*(2-Math.abs(i))):(.12f+.08f*(2-Math.abs(i))));c.drawLine(x+i*r*.17f,y-h,x+i*r*.17f,y+h,p);}}
 }
}
