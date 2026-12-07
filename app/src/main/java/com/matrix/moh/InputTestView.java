package com.matrix.moh;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

/** Responsive multitouch HUD prototype. Engine callbacks are intentionally isolated for later wiring. */
public class InputTestView extends View {
  public interface InputListener {
    void onMove(float x, float y);
    void onLook(float x, float y);
    void onButton(String name, boolean pressed);
  }
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final float density;
  private int movePointer=-1, lookPointer=-1;
  private float baseX,baseY,knobX,knobY,lookDX,lookDY;
  private final String[] names={"FIRE","AIM","JUMP","CROUCH","SPRINT","USE"};
  private final int[] glyph={0,1,2,3,4,5};
  private final boolean[] pressed=new boolean[6];
  private final float[] bx=new float[6], by=new float[6];
  private InputListener listener;
  private float radius;
  public InputTestView(Context c){super(c);density=getResources().getDisplayMetrics().density;setFocusable(true);}
  public void setInputListener(InputListener l){listener=l;}
  private float dp(float v){return v*density;}
  private void fill(int color){p.setColor(color);p.setStyle(Paint.Style.FILL);p.setStrokeWidth(dp(2));}
  private void stroke(int color,float width){p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(width));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
  private void line(Canvas c,float x1,float y1,float x2,float y2){c.drawLine(x1,y1,x2,y2,p);}
  private void circle(Canvas c,float x,float y,float r){c.drawCircle(x,y,r,p);}
  private void drawButton(Canvas c,int i){
    float r=radius;
    fill(pressed[i]?0xffb77c36:0xff292d31);circle(c,bx[i],by[i],r);
    stroke(pressed[i]?0xffffd28a:0xffbd9256,2);circle(c,bx[i],by[i],r);
    stroke(0xffe8d7b8,3);
    float x=bx[i],y=by[i],s=r*.42f;
    switch(glyph[i]){
      case 0: // muzzle / fire
        Path flame=new Path();flame.moveTo(x,y-s);flame.lineTo(x+s*.35f,y-s*.25f);flame.lineTo(x+s*.15f,y);flame.lineTo(x+s*.55f,y+s*.2f);flame.lineTo(x,y+s);flame.lineTo(x-s*.5f,y+s*.15f);flame.close();c.drawPath(flame,p);break;
      case 1: // aim reticle
        circle(c,x,y,s*.48f);line(c,x-s,y,x-s*.48f,y);line(c,x+s*.48f,y,x+s,y);line(c,x,y-s,x,y-s*.48f);line(c,x,y+s*.48f,x,y+s);break;
      case 2: // jump arrow
        line(c,x,y+s,x,y-s);line(c,x,y-s,x-s*.55f,y-s*.35f);line(c,x,y-s,x+s*.55f,y-s*.35f);break;
      case 3: // crouch chevron
        line(c,x-s,y-s*.3f,x,y+s*.35f);line(c,x,y+s*.35f,x+s,y-s*.3f);line(c,x-s*.65f,y+s*.65f,x+s*.65f,y+s*.65f);break;
      case 4: // sprint speed lines
        line(c,x-s,y-s*.55f,x+s*.2f,y-s*.55f);line(c,x-s*.8f,y,x+s*.45f,y);line(c,x-s,y+s*.55f,x+s*.2f,y+s*.55f);line(c,x+s*.2f,y-s*.55f,x+s,y);line(c,x+s,y,x+s*.2f,y+s*.55f);break;
      case 5: // hand/use
        c.drawRoundRect(new RectF(x-s*.45f,y-s*.55f,x+s*.45f,y+s*.55f),dp(5),dp(5),p);line(c,x,y-s*.3f,x,y+s*.25f);line(c,x-s*.22f,y,x+s*.22f,y);break;
    }
    fill(0xffeee5d5);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(9));p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);c.drawText(names[i],x,y+r+dp(13),p);
  }
  @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
    radius=Math.max(dp(24),Math.min(dp(34),Math.min(w,h)*.075f));
    float left=w*.62f, top=h*.28f;
    bx[0]=w-dp(65);by[0]=h-dp(68); // FIRE
    bx[1]=w-dp(145);by[1]=h-dp(128); // AIM
    bx[2]=w-dp(65);by[2]=h-dp(190); // JUMP
    bx[3]=w-dp(145);by[3]=h-dp(258); // CROUCH
    bx[4]=dp(68);by[4]=dp(58); // SPRINT
    bx[5]=dp(155);by[5]=dp(58); // USE
    baseX=dp(100);baseY=h-dp(105);knobX=baseX;knobY=baseY;
  }
  @Override protected void onDraw(Canvas c){
    super.onDraw(c);c.drawColor(0xff101318);
    fill(0xff20252b);c.drawRoundRect(new RectF(dp(8),dp(8),getWidth()-dp(8),getHeight()-dp(8)),dp(16),dp(16),p);
    fill(0xffc18a43);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(12));c.drawText("TOUCH HUD TEST  •  ENGINE CONNECTION PENDING",getWidth()/2f,dp(28),p);
    stroke(0xff82745e,2);circle(c,baseX,baseY,dp(57));fill(0xff343a40);circle(c,knobX,knobY,dp(23));
    stroke(0xffd0a15f,2);circle(c,knobX,knobY,dp(23));
    for(int i=0;i<names.length;i++)drawButton(c,i);
    fill(0xffd8d0c1);p.setTextSize(dp(11));c.drawText("LOOK  "+(int)lookDX+" / "+(int)lookDY,getWidth()*.53f,getHeight()-dp(18),p);
  }
  private int buttonAt(float x,float y){for(int i=0;i<bx.length;i++)if(Math.hypot(x-bx[i],y-by[i])<=radius*1.35f)return i;return -1;}
  private void setButton(int i,boolean value){if(i<0||pressed[i]==value)return;pressed[i]=value;if(listener!=null)listener.onButton(names[i],value);}
  private void updatePointer(MotionEvent e,int index){
    int id=e.getPointerId(index);float x=e.getX(index),y=e.getY(index);
    if(id==movePointer){
      float dx=x-baseX,dy=y-baseY,limit=dp(48),len=(float)Math.hypot(dx,dy);
      if(len>limit){dx*=limit/len;dy*=limit/len;}
      knobX=baseX+dx;knobY=baseY+dy;
      if(listener!=null)listener.onMove(dx/limit,dy/limit);
    }else if(id==lookPointer){lookDX=x;lookDY=y;if(listener!=null)listener.onLook(x,y);}
  }
  @Override public boolean onTouchEvent(MotionEvent e){
    int action=e.getActionMasked(),index=e.getActionIndex(),id=e.getPointerId(index);
    if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){
      float x=e.getX(index),y=e.getY(index);int b=buttonAt(x,y);
      if(b>=0)setButton(b,true);
      else if(x<getWidth()*.42f&&movePointer==-1){movePointer=id;baseX=x;baseY=y;knobX=x;knobY=y;}
      else if(lookPointer==-1){lookPointer=id;lookDX=0;lookDY=0;}
    }else if(action==MotionEvent.ACTION_MOVE){
      for(int i=0;i<e.getPointerCount();i++)updatePointer(e,i);
      for(int i=0;i<names.length;i++)if(pressed[i]){
        boolean still=false;for(int j=0;j<e.getPointerCount();j++)if(buttonAt(e.getX(j),e.getY(j))==i)still=true;
        if(!still)setButton(i,false);
      }
    }else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP||action==MotionEvent.ACTION_CANCEL){
      if(id==movePointer){movePointer=-1;knobX=baseX;knobY=baseY;if(listener!=null)listener.onMove(0,0);}
      if(id==lookPointer){lookPointer=-1;lookDX=lookDY=0;if(listener!=null)listener.onLook(0,0);}
      int b=buttonAt(e.getX(index),e.getY(index));if(b>=0)setButton(b,false);
      if(action==MotionEvent.ACTION_CANCEL){movePointer=lookPointer=-1;for(int i=0;i<names.length;i++)setButton(i,false);}
    }
    invalidate();return true;
  }
}