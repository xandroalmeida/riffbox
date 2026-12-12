package br.com.riffbox;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.util.StateSet;
import android.widget.SeekBar;
import java.util.Random;

/** Finishes for the amplifier chassis and its moving controls. Coordinates are in dp. */
final class Rack extends Drawable {
    enum Part { PANEL, BED, DISPLAY, KEY, IVORY, POWER, METER, SWITCH, SELECT }
    static final int AMBER=0xffffb753, PAPER=0xfff7eddb, INK=0xff211e19;
    private static Bitmap brush;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Part part;
    private final float density;
    private final BitmapShader grain;
    private final Bitmap hardware;
    private float w,h;
    private boolean down,on;
    private int level;
    private final boolean screws;
    Rack(Context context,Part part){this(context,part,null);}
    Rack(Context context,Part part,Bitmap hardware){
        this.part=part;
        this.hardware=hardware;
        screws=hardware!=null;
        density=context.getResources().getDisplayMetrics().density;
        if(brush==null){
            int[] pix=new int[512*256];
            Random r=new Random(82);
            for(int y=0;y<256;y++){
                int band=r.nextInt(11)-5;
                float streak=0;
                for(int x=0;x<512;x++){
                    streak=streak*.93f+(r.nextFloat()-.5f)*6;
                    int value=(int)(band+streak+r.nextInt(11)-5);
                    pix[y*512+x]=value<0?Color.argb(Math.min(95,-value*5),0,0,0)
                            :Color.argb(value,255,250,235);
                }
            }
            brush=Bitmap.createBitmap(pix,512,256,Bitmap.Config.ARGB_8888);
        }
        grain=new BitmapShader(brush,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);
        Matrix m=new Matrix();m.setScale(.5f,.5f);grain.setLocalMatrix(m);
    }
    void signal(int value){
        int n=value<3?0:Math.max(1,Math.min(16,16+(int)Math.floor(6.1*Math.log10(value/1000.))));
        if(level!=n){level=n;invalidateSelf();}
    }
    @Override public boolean isStateful(){return true;}
    @Override protected boolean onStateChange(int[] state){
        boolean press=StateSet.stateSetMatches(new int[]{android.R.attr.state_pressed},state);
        boolean active=StateSet.stateSetMatches(new int[]{android.R.attr.state_selected},state)
                || StateSet.stateSetMatches(new int[]{android.R.attr.state_checked},state);
        if(press==down && active==on) return false;
        down=press;on=active;invalidateSelf();return true;
    }
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    @Override public void setAlpha(int a){p.setAlpha(a);}
    @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
    private void solid(int color){p.setShader(null);p.setColor(color);}
    private void shader(Shader s){p.setColor(Color.WHITE);p.setShader(s);}
    private void fade(float y,float end,int... colors){
        shader(new LinearGradient(0,y,0,end,colors,null,Shader.TileMode.CLAMP));
    }
    private void box(Canvas c,float x,float y,float right,float bottom,float r){
        c.drawRoundRect(x,y,right,bottom,r,r,p);
    }
    private void fill(Canvas c,float x,float y,float right,float bottom,float r,int color){
        solid(color);box(c,x,y,right,bottom,r);
    }
    private void screw(Canvas c,float x,float y){
        c.save();c.translate(x,y);c.rotate(x>20?35:113);
        fill(c,-6,-5,6,7,6,0x90000000);
        Path edge=new Path();edge.addCircle(0,0,5.4f,Path.Direction.CW);c.clipPath(edge);
        solid(0xffffffff);
        c.drawBitmap(hardware,new Rect(645,632,1233,1219),new RectF(-5.5f,-5.5f,5.5f,5.5f),p);
        c.restore();
    }
    private void panel(Canvas c){
        fade(0,h,0xff494b4a,0xff333536,0xff292a2b,0xff202123);box(c,0,0,w,h,0);
        shader(new LinearGradient(0,0,w,0,new int[]{0x55000000,0x0effffff,0x12000000,0x08ffffff,0x5a000000},null,Shader.TileMode.CLAMP));
        box(c,0,0,w,h,0);
        shader(grain);box(c,0,0,w,h,0);
        fill(c,0,0,w,1,0,0xff828282);
        fill(c,0,h-2,w,h-1,0,0xff111214);
        fill(c,0,h-1,w,h,0,0xff030303);
        if(screws){screw(c,10,h*.5f);screw(c,w-10,h*.5f);}
    }
    private void recess(Canvas c,float x,float y,float r,float b,float radius){
        fill(c,x,y+1,r,b+1,radius,0xff666562);
        fill(c,x,y-1,r,b,radius,0xff101112);
        fade(y,b,0xff010101,0xff131413,0xff20211e);
        box(c,x+2,y+2,r-2,b-2,radius-1);
    }
    private void display(Canvas c){
        float t=4,b=h-5;
        recess(c,1,t,w-1,b,5);
        fade(t+2,b-2,0xff0c0906,0xff291a0a,0xff1c1207);
        box(c,4,t+2,w-4,b-2,3);
        for(float y=t+4;y<b-2;y+=2) fill(c,5,y,w-5,y+.45f,0,0x42000000);
        fade(t+2,h*.5f,0x20fff6e0,0x08fff4d8);
        box(c,4,t+2,w-4,h*.49f,2);
        if(down)fill(c,4,t+2,w-4,b-2,3,0x33ffad48);
    }
    private void key(Canvas c,boolean ivory){
        float t=4,b=h-5;
        recess(c,2,t,w-2,b,5);
        float cap=t+(down?5:2),base=b-(down?2:5);
        fill(c,4,cap,w-4,b-1,4,ivory?0xff736858:0xff111111);
        if(ivory)fade(cap,base,0xfffff5dd,0xffe7dcc5,0xffc1b49c);
        else fade(cap,base,0xff545556,0xff37393b,0xff252628);
        box(c,4,cap,w-4,base,3);
        shader(grain);if(ivory) p.setAlpha(95);box(c,4,cap,w-4,base,3);
        fill(c,6,cap,w-6,cap+1,1,ivory?0xfffff9ea:0xff939392);
        fill(c,5,cap+1,6,base-1,0,0x30ffffff);
        fill(c,w-6,cap+1,w-5,base-1,0,0x45000000);
        if(down)fill(c,4,cap,w-4,base,3,0x2e000000);
    }
    private void rocker(Canvas c){
        float x=w-39,y=h*.5f-19;
        recess(c,x,y,w-1,y+39,5);
        fill(c,x+2,y+1,w-3,y+38,4,0xff040404);
        c.save();c.translate(x+19,y+19.5f);
        if(on^down)c.scale(1,-1);
        fade(-16,16,on?0xffff6d3c:0xffc04833,on?0xfff83508:0xffa72112,0xff620f06,0xff420700);
        box(c,-14,-16,14,16,3);
        fade(-15,13,on?0xffff9a63:0xffed6148,on?0xffff4a16:0xffcc2d1b,on?0xfff82d07:0xff851306);
        box(c,-12,-15,12,13,2);
        fill(c,-11,-15,11,-13.6f,1,0x88ffead6);
        fill(c,-12,10,12,12,1,0x44ff8d5c);
        if(on^down)c.scale(1,-1);
        fill(c,-.95f,-11,1,-4,1,0xffffeedb);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);c.drawCircle(0,7,3.2f,p);p.setStyle(Paint.Style.FILL);
        c.restore();
    }
    private void meter(Canvas c){
        recess(c,3,4,w-3,h-4,4);
        float step=(w-19)/16;
        for(int i=0;i<16;i++){
            int col=i>=14?0xffff5437:i>=11?0xffffba41:0xff95da89;
            float x=10+i*step;
            fill(c,x,10,x+step-1.3f,19,1,i<level?col:(col&0xffffff)|0x35000000);
        }
        if(down)fill(c,4,5,w-4,h-5,3,0x23ffffff);
    }
    private void select(Canvas c){
        recess(c,0,2,w,h-3,4);
        if(down||on) fill(c,2,4,w-2,h-5,3,0x44aa6222);
        float y=h*.5f;
        fill(c,9,y-5,19,y+5,5,0xff040302);
        fill(c,10,y-4,18,y+4,4,on?0xffff9331:0xff4a3725);
        if(on){
            shader(new RadialGradient(14,y,12,0x99ffac47,0,Shader.TileMode.CLAMP));c.drawCircle(14,y,12,p);
            fill(c,12,y-2,15,y,1,0xfffff5cd);
        }
    }
    private void toggle(Canvas c){
        float x=w-62,y=h/2;
        recess(c,x,y-13,w-3,y+13,4);
        fill(c,x+3,y-10,w-6,y+10,2,on?0xffad591e:0xff151514);
        float f=on?w-32:x+3;
        fade(y-10,y+10,0xffe3ded2,0xff726e67,0xffbcb5aa);
        box(c,f,y-10,f+26,y+10,2);
        for(int i=0;i<4;i++)fill(c,f+8+3*i,y-7,f+9+3*i,y+7,0,0xff302c29);
    }
    @Override public void draw(Canvas c){
        Rect bounds=getBounds();w=bounds.width()/density;h=bounds.height()/density;
        if(w<=0||h<=0)return;
        c.save();c.translate(bounds.left,bounds.top);c.scale(density,density);
        switch(part){
            case PANEL:panel(c);break;
            case BED:fade(0,h,0xff060606,0xff1e1f20,0xff111213,0xff050505);box(c,0,0,w,h,0);shader(grain);box(c,0,0,w,h,0);break;
            case KEY:case IVORY:key(c,part==Part.IVORY);break;
            case POWER:rocker(c);break;
            case METER:meter(c);break;
            case DISPLAY:display(c);break;
            case SWITCH:toggle(c);break;
            case SELECT:select(c);break;
            default:break;
        }
        c.restore();
    }

    // Keep the platform range/keyboard/accessibility implementation. Paint the rail
    // ourselves using the same padded endpoints as SeekBar's touch mapping.
    static final class Fader extends SeekBar {
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        final float d;
        private Shader chrome,slot;
        Fader(Context context){
            super(context);
            d=getResources().getDisplayMetrics().density;
            setLayoutDirection(LAYOUT_DIRECTION_LTR);
            setBackground(null);setThumb(null);setProgressDrawable(null);
            setPadding(Math.round(16*d),0,Math.round(16*d),0);
            chrome=new LinearGradient(0,-14,0,14,new int[]{0xff595653,0xfffffbed,0xff908f87,0xffd6d4c9,0xff73716b,0xffe1ddd7,0xff4b4945},null,Shader.TileMode.CLAMP);
            slot=new LinearGradient(0,-4,0,4,0xff000000,0xff161514,Shader.TileMode.CLAMP);
        }
        @Override protected synchronized void onDraw(Canvas c){
            float w=getWidth()/d,start=getPaddingLeft()/d,end=w-getPaddingRight()/d;
            float x=start+(end-start)*(getProgress()/(float)getMax());
            c.save();c.translate(0,getHeight()*.5f);c.scale(d,d);
            p.setShader(null);p.setColor(0xffb2ad9f);
            for(int i=0;i<=20;i++){
                float tx=start+(end-start)*i/20;
                float len=i%5==0?16:12;
                c.drawRect(tx-.5f,-len,tx+.5f,-7,p);c.drawRect(tx-.5f,7,tx+.5f,len,p);
            }
            p.setColor(0xff696762);c.drawRoundRect(start-6,-4,end+6,5,4,4,p);
            p.setShader(slot);c.drawRoundRect(start-6,-5,end+6,3.5f,4,4,p);
            p.setShader(null);p.setColor(0xffd58a36);c.drawRect(start-2,-1.5f,x,0,p);
            p.setColor(0x88000000);c.drawRoundRect(x-11,-15,x+14,20,3,3,p);
            p.setColor(0xff090909);c.drawRoundRect(x-12,-17,x+12,17,3,3,p);
            p.setShader(chrome);c.drawRoundRect(x-10,-14,x+10,14,2,2,p);
            p.setShader(null);p.setColor(0xff252424);
            for(int i=-1;i<=1;i+=2){
                c.drawRect(x-9,i*9-1,x+9,i*9+1,p);
                c.drawRect(x-9,i*6-.65f,x+9,i*6+.65f,p);
            }
            c.drawRect(x-2,-15,x+2,15,p);
            p.setColor(isPressed()?0xffffe6a0:0xffff782e);c.drawRect(x-1,-15,x+1,15,p);
            c.restore();
        }
        @Override public synchronized void setProgress(int value){super.setProgress(value);invalidate();}
    }
}
