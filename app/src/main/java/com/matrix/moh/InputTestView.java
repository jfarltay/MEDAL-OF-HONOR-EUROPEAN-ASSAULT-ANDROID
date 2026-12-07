package com.matrix.moh;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.Locale;

/** Standalone touch-input test surface. It is not connected to game code yet. */
public class InputTestView extends View {
  private final Paint p = new Paint(3);
  private float stickX, stickY, knobX, knobY;
  private float lookX, lookY;
  private boolean fire, aim, jump, crouch, sprint, interact;
  private String active = "NONE";
  private final float density;
  public InputTestView(Context c) { super(c); density=getResources().getDisplayMetrics().density; setFocusable(true); }
  private float dp(float v){ return v*density; }
  private void circle(Canvas c,float x,float y,float r,int color,Paint.Style style,float sw){
    p.setColor(color);p.setStyle(style);p.setStrokeWidth(dp(sw));c.drawCircle(x,y,r,p);
  }
  private void label(Canvas c,String s,float x,float y,int size,int color){
    p.setStyle(Paint.Style.FILL);p.setColor(color);p.setTextSize(dp(size));p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);
  }
  @Override protected void onDraw(Canvas c){
    super.onDraw(c); c.drawColor(0xff101318);
    float w=getWidth(),h=getHeight(),baseX=dp(112),baseY=h-dp(112),r=dp(66);
    p.setColor(0xff20252b);p.setStyle(Paint.Style.FILL);c.drawRoundRect(new RectF(dp(16),dp(16),w-dp(16),h-dp(16)),dp(18),dp(18),p);
    label(c,"TOUCH CONTROL TEST  •  ENGINE NOT CONNECTED",w/2,dp(42),13,0xffc18a43);
    circle(c,baseX,baseY,r,0xff343a40,Paint.Style.STROKE,3);
    circle(c,baseX,baseY,dp(12),0xff77736a,Paint.Style.STROKE,2);
    circle(c,knobX==0?baseX:knobX,knobY==0?baseY:knobY,dp(25),0xffc18a43,Paint.Style.FILL,1);
    label(c,"MOVE",baseX,baseY+r+dp(25),11,0xffe8d7b8);
    float bx=w-dp(100),by=h-dp(105);
    drawButton(c,"FIRE",bx,by,fire);drawButton(c,"AIM",bx-dp(95),by-dp(78),aim);
    drawButton(c,"JUMP",bx-dp(5),by-dp(165),jump);drawButton(c,"CROUCH",bx-dp(105),by-dp(245),crouch);
    drawButton(c,"SPRINT",dp(95),dp(95),sprint);drawButton(c,"USE",dp(205),dp(95),interact);
    label(c,String.format(Locale.US,"LOOK Δ  X: %.2f   Y: %.2f",lookX,lookY),w/2,h-dp(24),12,0xffd8d0c1);
    label(c,"Hold left stick to move • drag right side to look",w/2,dp(72),11,0xffa9a9a9);
    label(c,"ACTIVE: "+active,w/2,dp(96),11,0xffc18a43);
  }
  private void drawButton(Canvas c,String s,float x,float y,boolean on){
    circle(c,x,y,dp(31),on?0xffb77c36:0xff41464c,Paint.Style.FILL,1);
    label(c,s,x,y+dp(4),10,0xffffffff);
  }
  @Override public boolean onTouchEvent(MotionEvent e){
    float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();
    int a=e.getActionMasked();
    if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_DOWN){
      if(x<w*0.42f){stickX=x;stickY=y;knobX=x;knobY=y;active="MOVE";}
      else {lookX=0;lookY=0;active="LOOK";}
    } else if(a==MotionEvent.ACTION_MOVE){
      for(int i=0;i<e.getPointerCount();i++){
        float px=e.getX(i),py=e.getY(i);
        if(px<w*0.42f){float dx=px-stickX,dy=py-stickY,lim=dp(55),len=(float)Math.hypot(dx,dy);if(len>lim){dx*=lim/len;dy*=lim/len;}knobX=stickX+dx;knobY=stickY+dy;}
        else {lookX=px-w*0.72f;lookY=py-h*0.5f;}
      }
    } else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_POINTER_UP||a==MotionEvent.ACTION_CANCEL){
      if(x<w*0.42f){knobX=stickX=0;knobY=stickY=0;}
      else {lookX=0;lookY=0;}
      if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL)active="NONE";
    }
    // Simple test toggles: tap named areas to verify button hit regions.
    if(a==MotionEvent.ACTION_UP){
      float bx=w-dp(100),by=h-dp(105);
      fire=near(x,y,bx,by);aim=near(x,y,bx-dp(95),by-dp(78));
      jump=near(x,y,bx-dp(5),by-dp(165));crouch=near(x,y,bx-dp(105),by-dp(245));
      sprint=near(x,y,dp(95),dp(95));interact=near(x,y,dp(205),dp(95));
      if(!fire&&!aim&&!jump&&!crouch&&!sprint&&!interact){fire=aim=jump=crouch=sprint=interact=false;}
    }
    invalidate();return true;
  }
  private boolean near(float x,float y,float cx,float cy){return Math.hypot(x-cx,y-cy)<dp(42);}
}