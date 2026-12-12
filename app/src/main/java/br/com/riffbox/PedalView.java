package br.com.riffbox;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;

final class PedalView extends View {
    final MainActivity host;
    final PedalArt art;
    final int slop;
    float scale=1,step=1,offset,downX,downY;
    int drag=-1,initial;
    long time;
    boolean pressed,moved;
    ValueAnimator animation;
    PedalView(MainActivity activity){
        super(activity);host=activity;art=new PedalArt(getResources());
        slop=ViewConfiguration.get(activity).getScaledTouchSlop();
        setClickable(true);
        setFocusable(true);
    }
    void refresh(){
        int id=host.patch.id(host.pos);
        setContentDescription(Patch.type[id]+(host.patch.on(id)?", ligado":", desligado")+". Toque para alternar.");
        invalidate();
    }
    @Override protected void onDraw(Canvas c){
        int w=getWidth(),h=getHeight();
        scale=Math.min(w/440f,h/485f);
        step=scale*352;
        art.floor(c,w,h);
        for(int i=0;i<Patch.N;i++){
            float center=w*.5f+offset+scale*PedalArt.distance(host.patch,host.pos,i);
            if(center+scale*205<0 || center-scale*205>w) continue;
            c.save();
            c.translate(center-150*scale,(h-450*scale)*.5f);
            c.scale(scale,scale);
            art.draw(c,host.patch,i,i==host.pos?drag:-1,i==host.pos&&pressed);
            c.restore();
        }
    }
    void cancelScroll(){
        if(animation!=null) animation.cancel();
        offset=0;drag=-1;pressed=false;
    }
    void scroll(int delta){
        if(animation!=null) animation.cancel();
        int next=Math.max(0,Math.min(Patch.N-1,host.pos+delta));
        offset+=scale*PedalArt.distance(host.patch,host.pos,next);
        host.pos=next;
        host.selected();
        animation=ValueAnimator.ofFloat(offset,0);
        animation.setDuration(205);
        animation.addUpdateListener(a->{offset=(float)a.getAnimatedValue();invalidate();});
        animation.start();
    }
    @Override public boolean performClick(){
        super.performClick();
        host.toggle(host.patch.id(host.pos));
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        return true;
    }
    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){
        super.onInitializeAccessibilityNodeInfo(info);
        info.setScrollable(true);
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
    }
    @Override public boolean performAccessibilityAction(int action,android.os.Bundle args){
        if(action==AccessibilityNodeInfo.ACTION_SCROLL_FORWARD || action==AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD){
            scroll(action==AccessibilityNodeInfo.ACTION_SCROLL_FORWARD?1:-1);return true;
        }
        return super.performAccessibilityAction(action,args);
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        float x=e.getX(),y=e.getY();
        float u=(x-getWidth()*.5f)/scale+150,v=(y-getHeight()*.5f)/scale+225;
        int id=host.patch.id(host.pos);
        PedalArt.Layout l=PedalArt.L[id];
        switch(e.getActionMasked()){
        case MotionEvent.ACTION_DOWN:
            cancelScroll();moved=false;
            downX=x;downY=y;time=e.getEventTime();
            drag=l.dial(u,v);
            if(id==2 && l.tread(u,v)) drag=0;
            if(drag>=0) initial=host.patch.v[Patch.param(id,drag)];
            pressed=l.switchHit(id,u,v) && (drag<0 || (id==2 && drag==0));
            invalidate();return true;
        case MotionEvent.ACTION_MOVE:
            float dx=x-downX,dy=downY-y;
            if(!moved && Math.hypot(dx,dy)<=slop) return true;
            if(!moved && Math.abs(dx)>Math.abs(dy)*1.4f) drag=-1;
            moved=true;pressed=false;
            if(drag>=0){
                host.patch.v[Patch.param(id,drag)]=Math.max(0,Math.min(1000,Math.round(initial+dy/(scale*220)*1000)));
                host.changed(false);
            } else {
                float limit=Math.abs(scale*PedalArt.distance(host.patch,host.pos,host.pos+(dx>0?-1:1)));
                if(limit==0) limit=step;
                offset=Math.max(-limit,Math.min(limit,dx));
                if(host.pos==0&&dx>0 || host.pos==Patch.N-1&&dx<0) offset*=.22f;
            }
            invalidate();return true;
        case MotionEvent.ACTION_UP:
            if(!moved && pressed) performClick();
            else if(!moved && (u<l.left() || u>300-l.left())) scroll(u<150?-1:1);
            else if(drag<0){
                long elapsed=e.getEventTime()-time;
                float min=elapsed<240?step*.105f:step*.24f;
                scroll(offset>min?-1:offset<-min?1:0);
            }
            pressed=false;drag=-1;invalidate();return true;
        case MotionEvent.ACTION_CANCEL:
            cancelScroll();invalidate();return true;
        default:return true;
        }
    }
}
