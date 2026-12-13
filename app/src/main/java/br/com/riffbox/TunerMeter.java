package br.com.riffbox;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Backlit analog scale. One degree per cent on either side of the reference. */
final class TunerMeter extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface font=Typeface.create("sans-serif-condensed",Typeface.BOLD);
    private final Shader paper=new RadialGradient(170,112,182,new int[]{0xfffff8cf,0xffffdda0,0xff9b642e},null,Shader.TileMode.CLAMP);
    private final Shader rim=new LinearGradient(0,0,0,148,new int[]{0xff070707,0xff333231,0xff696967},null,Shader.TileMode.CLAMP);
    private final Shader glass=new LinearGradient(0,8,0,132,new int[]{0x990f0800,0x00ffffff,0x00ffffff,0x77ffffff,0x06ffffff,0x33060000},
            new float[]{0,.09f,.32f,.325f,.52f,1},Shader.TileMode.CLAMP);
    private float target=-58,angle=target;
    private long lastFrame;

    TunerMeter(Context context){super(context);}
    void show(int cents,boolean valid){
        target=valid?Math.max(-50,Math.min(50,cents)):-58;
        invalidate();
    }
    @Override protected void onDraw(Canvas c){
        float scale=Math.min(getWidth()/340f,getHeight()/148f);
        c.save();
        c.translate((getWidth()-340*scale)/2,(getHeight()-148*scale)/2);
        c.scale(scale,scale);
        long now=android.os.SystemClock.uptimeMillis();
        long elapsed=Math.min(32,now-lastFrame);
        lastFrame=now;
        if(Math.abs(target-angle)>.25f){
            angle+=(float)(1-Math.exp(-elapsed/125.))*(target-angle);
            postInvalidateOnAnimation();
        }else angle=target;
        drawFace(c,paint,font,rim,paper,glass,angle);
        c.restore();
    }

    private static void drawFace(Canvas c,Paint p,Typeface font,Shader rim,Shader paper,Shader glass,float angle){
        p.setShader(rim);c.drawRoundRect(0,1,340,147,10,10,p);
        p.setShader(null);p.setColor(0xff0c0b09);c.drawRoundRect(3,4,337,144,8,8,p);
        p.setShader(paper);c.drawRoundRect(8,9,332,138,4,4,p);
        p.setShader(null);
        c.save();c.clipRect(9,10,331,137);
        c.translate(170,164);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(0xff412e21);
        c.drawArc(-143,-143,143,143,-140,100,false,p);
        p.setColor(0xff27743e);p.setStrokeWidth(8);
        c.drawArc(-143,-143,143,143,-90-PitchDetector.TOLERANCE,2*PitchDetector.TOLERANCE,false,p);
        p.setStyle(Paint.Style.FILL);p.setTypeface(font);p.setTextAlign(Paint.Align.CENTER);
        for(int i=-50;i<=50;i+=2){
            c.save();c.rotate(i);
            p.setColor(i==0?0xff226535:0xff372c22);
            p.setStrokeWidth(i%10==0?2:1);
            c.drawLine(0,-143,0,i%10==0?-131:-137,p);
            if(i%10==0){
                p.setTextSize(13);
                c.drawText(i>0?"+"+i:Integer.toString(i),0,-116,p);
            }
            c.restore();
        }
        p.setTextSize(24);c.drawText("♭",-133,-44,p);c.drawText("♯",133,-44,p);
        p.setTextSize(12);c.drawText("C E N T S",0,-84,p);
        p.setTextSize(14);c.drawText("LÁ  440 Hz",0,-61,p);
        c.save();c.rotate(angle);
        p.setStrokeWidth(3);p.setColor(0x59422311);c.drawLine(3,-145,3,0,p);
        p.setStrokeWidth(2);p.setColor(0xffa01b10);c.drawLine(0,-150,0,0,p);
        p.setStrokeWidth(4);p.setColor(0xff211c17);c.drawLine(0,-91,0,0,p);
        c.restore();
        c.drawCircle(0,0,40,p);p.setColor(0xff53473a);c.drawCircle(0,1,36,p);
        c.restore();
        p.setColor(Color.WHITE);p.setShader(glass);c.drawRoundRect(8,9,332,138,4,4,p);
        p.setShader(null);
    }
}
