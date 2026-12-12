package br.com.riffbox;

import android.content.res.Resources;
import android.graphics.*;
import java.util.Locale;
import java.util.Random;

// All dimensions are local to a 300 x 450 die-cast enclosure.
final class PedalArt {
    final Bitmap shell,hardware,classic,head,motion,echoes;
    final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    final Typeface label=Typeface.create("sans-serif-condensed",Typeface.BOLD);
    final Typeface heavy=Typeface.create("sans-serif-black",Typeface.BOLD_ITALIC);
    final Typeface serif=Typeface.create("serif",Typeface.BOLD_ITALIC);
    final ColorMatrixColorFilter cold=new ColorMatrixColorFilter(new float[]{
        .14f,.23f,.04f,0,0, .10f,.27f,.04f,0,0, .09f,.25f,.12f,0,0, 0,0,0,1,0});
    final String[][] labels=new String[Patch.N][];
    final Rect[] parts={new Rect(21,18,603,604),new Rect(643,14,1228,601),
                        new Rect(22,635,601,1214),new Rect(645,632,1233,1219)};
    static final int INK=0xfff7ecd1;
    final BitmapShader cloth;
    final RadialGradient shadow=new RadialGradient(0,0,1,new int[]{0xff000000,0xca000000,0},new float[]{0,.64f,1},Shader.TileMode.CLAMP);
    final RadialGradient lamp=new RadialGradient(-2,-3,10,new int[]{0xffffffff,0xfffff5b0,0xffff5315,0xffba1400},new float[]{0,.27f,.74f,1},Shader.TileMode.CLAMP);
    final RadialGradient bloom=new RadialGradient(0,0,29,new int[]{0xefff3800,0x80ff2a00,0},new float[]{0,.4f,1},Shader.TileMode.CLAMP);
    PedalArt(Resources res){
        head=BitmapFactory.decodeResource(res,R.drawable.head);
        classic=BitmapFactory.decodeResource(res,R.drawable.classic);
        motion=BitmapFactory.decodeResource(res,R.drawable.motion);
        echoes=BitmapFactory.decodeResource(res,R.drawable.echoes);
        shell=BitmapFactory.decodeResource(res,R.drawable.shell);
        hardware=BitmapFactory.decodeResource(res,R.drawable.hardware);
        for(int i=0;i<Patch.N;i++){
            labels[i]=Patch.knobs[i].toUpperCase(Locale.ROOT).split(" ");
        }
        int[] pixels=new int[256*256];
        Random noise=new Random(71);
        for(int y=0;y<256;y++) for(int x=0;x<256;x++){
            int v=18+noise.nextInt(13)+((x+y*2)%8<2?4:0)-((x-y*2+512)%8<3?5:0);
            pixels[y*256+x]=Color.rgb(v,v+1,v+1);
        }
        cloth=new BitmapShader(Bitmap.createBitmap(pixels,256,256,Bitmap.Config.ARGB_8888),Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);
    }
    void floor(Canvas c,int w,int h){
        paint.setColor(0xffffffff);paint.setShader(cloth); c.drawRect(0,0,w,h,paint); paint.setShader(null);
        paint.setShader(new LinearGradient(0,0,0,h,new int[]{0xe0000000,0,0,0xe0000000},new float[]{0,.12f,.85f,1},Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,paint); paint.setShader(null);
    }
    void circle(Canvas c,float x,float y,float rad,int color){
        paint.setColor(color);c.drawCircle(x,y,rad,paint);
    }
    void rect(Canvas c,float l,float t,float r,float b,int color){
        paint.setColor(color); c.drawRect(l,t,r,b,paint);
    }
    void line(Canvas c,float x,float y,float u,float v,float width,int color){
        paint.setColor(color); paint.setStrokeWidth(width); c.drawLine(x,y,u,v,paint);
    }
    void word(Canvas c,String text,float x,float y,float size,float width,Typeface face,int color,float spacing){
        paint.setTypeface(face);paint.setTextSize(size);paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(color);paint.setLetterSpacing(spacing);
        float scale=Math.min(1,width/Math.max(1,paint.measureText(text)));
        c.save();c.translate(x,y);c.scale(scale,1);c.drawText(text,0,0,paint);c.restore();
    }
    void hardware(Canvas c,int part,float x,float y,float r,float angle){
        c.save(); c.translate(x,y);
        c.save(); c.translate(r*.065f,r*.15f); c.scale(r*1.32f,r*1.36f);
        paint.setShader(shadow); circle(c,0,0,1,0xff000000);paint.setShader(null);c.restore();
        c.rotate(angle);
        Path mask=new Path();mask.addCircle(0,0,r*.99f,Path.Direction.CW);c.clipPath(mask);
        c.drawBitmap(hardware,parts[part],new RectF(-r,-r,r,r),paint);
        c.restore();
    }
    void plug(Canvas c){
        // Nickel jack and strain relief on a short shielded patch cable.
        rect(c,-64,178,4,193,0xff090a0a);
        rect(c,-64,180,4,182,0xff474746);
        paint.setShader(new LinearGradient(0,165,0,205,new int[]{0xff252220,0xffe3d9bf,0xff57524e,0xffece6d5,0xff7b7467,0xff282322,0xff151513},null,Shader.TileMode.CLAMP));
        rect(c,-9,165,3,205,0xffffffff); rect(c,-34,172,-10,198,0xffffffff);
        paint.setShader(null);
        for(int j=-35;j<-12;j+=3) rect(c,j,172,j+1,198,0x88000000);
        for(int j=-50;j<-35;j+=4) rect(c,j,175,j+3,195,0xff181818);
    }
    void emblem(Canvas c,int id){
        for(int i:new int[]{-1,1}){
            c.save(); c.translate(150,0); c.scale(i,1);
            for(int j=0;j<3;j++){
                float w=111-j*26,y=250+j*4;
                line(c,14,y,w,y,2.2f,0xeaf8edcf);
            }
            c.restore();
        }
        Path bolt=new Path();
        bolt.moveTo(151,244);bolt.lineTo(143,255);bolt.lineTo(149,255);bolt.lineTo(145,265);
        bolt.lineTo(158,252);bolt.lineTo(152,252);bolt.lineTo(158,244);bolt.close();
        paint.setColor(INK);c.drawPath(bolt,paint);
        Typeface font=heavy;
        word(c,Patch.names[id],151,302,43,245,font,0x980b0b08,-.042f);
        word(c,Patch.names[id],150,300,43,245,font,0xf3fff2d3,-.042f);
        word(c,Patch.type[id].toUpperCase(Locale.ROOT),150,321,13,208,label,INK,.26f);
    }
    // Physical controls and hit testing share one layout. Each dial is x, y, radius.
    static final class Layout {
        final float width,height,swX,swY,ledX,ledY;
        final int ink;
        final float[] dials;
        Layout(float width,float height,int ink,float swX,float swY,float ledX,float ledY,float... dials){
            this.width=width;this.height=height;this.ink=ink;
            this.swX=swX;this.swY=swY;this.ledX=ledX;this.ledY=ledY;this.dials=dials;
        }
        float left(){return 150-width/2;}
        float top(){return 225-height/2;}
        int dial(float x,float y){
            int hit=-1;
            double min=Double.MAX_VALUE;
            for(int i=0;i<dials.length;i+=3){
                if(dials[i+2]==0) continue;
                double d=Math.hypot(x-dials[i],y-dials[i+1]);
                if(d<dials[i+2]+16 && d<min){min=d;hit=i/3;}
            }
            return hit;
        }
        boolean tread(float x,float y){
            return Math.abs(x-150)<width*.44f && y>205 && y<425;
        }
        boolean switchHit(int id,float x,float y){
            if((id==5||id==2) && tread(x,y)) return true;
            if(id==6 && Math.abs(x-150)<165 && y>70 && y<182) return true;
            if(id==7) return Math.abs(x-swX)<=32 && y>=70 && y<=153;
            return Math.hypot(x-swX,y-swY)<(id==6?33:46) || Math.hypot(x-ledX,y-ledY)<24;
        }
    }
    static final int DARK=0xff211b18, GOLD=0xffffd687;
    static final Layout[] L={
        new Layout(276,444,INK,150,350,150,296, 87,76,28, 150,100,23, 213,76,28), // gate
        new Layout(322,406,DARK,150,379,72,379, 64,241,29, 150,241,29, 236,241,29),
        new Layout(218,458,INK,150,355,150,181, 150,205,0, 105,58,32, 195,58,32),
        new Layout(366,366,GOLD,150,340,66,319, 82,141,23, 150,105,23, 218,141,23),
        new Layout(300,450,INK,150,378,73,378, 80,81,41, 220,81,41, 150,178,41),
        new Layout(261,446,INK,150,340,150,169, 73,77,27, 150,77,27, 227,77,27),
        new Layout(398,414,DARK,280,313,280,242, 30,235,30, 115,235,30, 200,235,30,
            30,328,30, 115,328,30, 200,328,30),
        new Layout(358,392,INK,256,124,256,85, 38,105,25, 110,105,25, 182,105,25),
        new Layout(309,430,DARK,150,356,86,356, 88,93,41, 202,94,30, 217,295,23),
        new Layout(290,448,0xff0a2440,93,254,150,246, 76,90,32, 224,90,32, 150,163,33),
        new Layout(250,444,0xff0d2936,150,364,76,364, 75,79,27, 150,79,27, 225,79,27),
        new Layout(285,447,GOLD,150,391,91,391, 77,107,26, 150,76,31, 223,107,26),
        new Layout(284,448,INK,150,376,78,376, 65,255,30, 150,255,30, 235,255,30),
        new Layout(278,452,INK,150,383,82,384, 76,119,25, 150,65,27, 224,119,25)
    };
    final Rect[] crop={
        new Rect(532,767,981,1519),new Rect(51,604,581,1239),new Rect(814,0,1067,599),
        new Rect(36,10,581,590),new Rect(17,15,1007,1522),new Rect(44,767,482,1521),
        new Rect(0,0,1363,1154),new Rect(641,607,1233,1239),new Rect(522,14,1002,727),
        new Rect(26,749,499,1520),new Rect(81,14,462,730),new Rect(530,748,1002,1518),
        new Rect(49,19,476,739),new Rect(531,4,975,741)
    };
    Bitmap sheet(int id){
        switch(id){
            case 6:return head;
            case 4:return shell;
            case 1:case 2:case 3:case 7:return classic;
            case 8:case 9:case 10:case 11:return motion;
            default:return echoes;
        }
    }
    void face(Canvas c,int id,boolean on){
        Layout l=L[id];
        Rect src=crop[id];
        float left=l.left(),top=l.top(),right=300-left,bottom=450-top;
        paint.setColor(0xffffffff);
        if(id==6 || id==7){
            // Preserve the grille geometry while making the control plate finger-sized.
            int split=id==6?595:741;
            float seam=id==6?184:157;
            if(id==6 && !on) paint.setColorFilter(cold);
            c.drawBitmap(sheet(id),new Rect(src.left,src.top,src.right,split),new RectF(left,top,right,seam),paint);
            paint.setColorFilter(null);
            if(id==6){
                c.drawBitmap(head,new Rect(0,split,src.right,1008),new RectF(left,seam,right,385),paint);
                c.drawBitmap(head,new Rect(0,1008,src.right,src.bottom),new RectF(left,385,right,bottom),paint);
            }else c.drawBitmap(sheet(id),new Rect(src.left,split,src.right,src.bottom),new RectF(left,seam,right,bottom),paint);
        }else{
            c.save();
            RectF dest=new RectF(left,top,right,bottom);
            if(id==4){
                Path edge=new Path();edge.addRoundRect(dest,22,22,Path.Direction.CW);c.clipPath(edge);
            }
            c.drawBitmap(sheet(id),src,dest,paint);c.restore();
        }
    }
    void dial(Canvas c,int id,int k,Patch p,boolean active){
        Layout l=L[id];
        float x=l.dials[3*k],y=l.dials[3*k+1],r=l.dials[3*k+2];
        float a=-135+270*p.v[Patch.param(id,k)]/1000f;
        if(r==0) return;
        c.save();c.translate(x,y);
        int ticks=id==4?20:id==3||id==0?0:10;
        for(int n=0;n<=ticks && ticks>0;n++){
            c.save();c.rotate(-135+n*270f/ticks);
            if(id==11 || id==8 || id==13) circle(c,0,-r-6,n%5==0?2:1.2f,l.ink);
            else rect(c,-1,-r-(n%5==0?9:6),1,-r-2,l.ink);
            c.restore();
        }
        int part=id==2||id==3||id==8||id==11||id==12||id==13?2:0;
        hardware(c,part,0,0,r,a);
        float base=r+16;
        if(!active && (id==3 || id==8 || id==10)){
            paint.setColor(id==3?0xdd50100f:0xdff8e7bb);
            c.drawRoundRect(-32,base-13,32,base+3,3,3,paint);
        }
        if(active){
            paint.setColor(0xff140f0b);c.drawRoundRect(-39,base-14,39,base+4,4,4,paint);
        }
        word(c,active?p.readout(id,k):labels[id][k],0,base,id==4?14:13,active?74:id==0?59:72,
                label,active?GOLD:l.ink,.03f);
        c.restore();
    }
    void led(Canvas c,Layout l,boolean on){
        c.save();c.translate(l.ledX,l.ledY);
        circle(c,0,1,12,0xff171411);circle(c,0,0,11,0xffbaa98d);circle(c,0,0,9.6f,0xff170800);
        if(on){
            paint.setShader(bloom);circle(c,0,0,29,0xffffffff);
            paint.setShader(lamp);circle(c,0,0,8,0xffffffff);paint.setShader(null);
        }else {
            circle(c,0,0,8,0xff551309);circle(c,-2,-3,2.6f,0x9cfbcba6);
        }
        c.restore();
    }
    void cabinetPower(Canvas c,Layout l,boolean on,boolean pressed){
        c.save();c.translate(l.swX,l.swY);
        paint.setColor(0xff82796a);c.drawRoundRect(-16,-22,16,23,4,4,paint);
        paint.setColor(0xff070706);c.drawRoundRect(-15,-21,15,22,4,4,paint);
        boolean raised=on^pressed;
        float y=raised?-19:-12;
        paint.setShader(new LinearGradient(0,y,0,y+31,new int[]{
                0xff8c8980,0xff484743,0xff24231f,0xff13120f},null,Shader.TileMode.CLAMP));
        c.drawRoundRect(-12,y,12,y+31,2,2,paint);paint.setShader(null);
        line(c,0,y+5,0,y+12,2,INK);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.5f);
        circle(c,0,y+22,3.4f,INK);paint.setStyle(Paint.Style.FILL);
        c.restore();
        c.save();c.translate(l.ledX,l.ledY);c.scale(.76f,.76f);
        c.translate(-l.ledX,-l.ledY);led(c,l,on);c.restore();
    }
    void details(Canvas c,int id,Patch p,int drag,boolean pressed){
        Layout l=L[id];
        if(id==4){
            for(int j=0;j<4;j++) hardware(c,3,j%2==0?19:281,j<2?19:431,8.7f,41+j*35);
            word(c,"IN",31,190,12,32,label,INK,.08f);
            word(c,"OUT",266,190,12,35,label,INK,.08f);
            emblem(c,id);
            word(c,"RIFFBOX",150,435,11,120,heavy,0xddffefd2,.18f);
            word(c,"RB–05",229,382,11,58,label,0xe0f8e2bd,.08f);
        }
        if(id==1){
            word(c,"Squeeze",150,324,34,190,serif,0xff682e1b,-.04f);
            word(c,"COMPRESSOR",150,340,10,185,label,DARK,.3f);
        }
        if(id==6){
            word(c,p.on(6)?"ON":"OFF",280,274,14,54,label,DARK,.05f);
            paint.setColor(0xff382a1c);c.drawRoundRect(258,281,302,344,5,5,paint);
            paint.setColor(0xff090908);c.drawRoundRect(261,284,299,341,4,4,paint);
            float y=p.on(6)^pressed?285:309;
            paint.setShader(new LinearGradient(0,y,0,y+31,0xff736f63,0xff171613,Shader.TileMode.CLAMP));
            c.drawRoundRect(263,y,297,y+31,3,3,paint);paint.setShader(null);
            line(c,277,y+5,283,y+5,2,INK);
            word(c,"POWER",280,362,13,65,label,DARK,.06f);
        } else if(id==7){
            line(c,220,83,220,143,1,0x80665d52);
            cabinetPower(c,l,p.on(id),pressed);
            return;
        } else if(id==2 || id==5){
            if(pressed) rect(c,68,230,232,409,0x44000000);
            if(id==2){
                float y=405-185*p.v[Patch.param(2,0)]/1000f;
                rect(c,78,217,84,409,0xff121212);
                rect(c,79,y,83,408,0xffd3994c);
                rect(c,74,y-2,88,y+2,INK);
                word(c,drag==0?p.readout(2,0):"WAH",150,373,17,110,label,GOLD,.12f);
            }
        }else{
            hardware(c,1,l.swX,l.swY,pressed?26:id==4?37:id==3||id==11||id==1?28:31,0);
        }
        led(c,l,p.on(id));
    }
    static float distance(Patch p,int from,int to){
        if(to<0 || to>=Patch.N) return 0;
        int sign=Integer.compare(to,from);
        float gap=0;
        for(int i=from;i!=to;i+=sign)
            gap+=sign*(52+(L[p.id(i)].width+L[p.id(i+sign)].width)*.5f);
        return gap;
    }
    void draw(Canvas c,Patch patch,int pos,int drag,boolean pressed){
        int id=patch.id(pos);
        Layout l=L[id];
        float left=l.left(),top=l.top();
        float gapL=pos==0?1000:26;
        float gapR=pos==Patch.N-1?1000:26;
        for(int side:new int[]{-1,1}){
            c.save();c.translate(side<0?left:300-left, 41);
            float gap=Math.max(0,side<0?gapL:gapR);
            c.scale(-side,1);
            rect(c,-gap-1,178,1,193,0xff080808);
            rect(c,-gap-1,180,1,182,0xff41403e);
            c.scale(Math.min(1,gap/64),1);plug(c);c.restore();
        }
        for(int j=0;j<6;j++){
            paint.setColor(0x26000000);
            if(id==3) c.drawCircle(152,232,l.width/2+j,paint);
            else if(id!=8 && id!=13 && id!=9 && id!=0)
                c.drawRoundRect(left-j,top+5-j,303-left+j,455-top+j,28,28,paint);
        }
        face(c,id,patch.on(id));
        details(c,id,patch,drag,pressed);
        for(int k=0;k<Patch.controls(id);k++) if(k!=drag) dial(c,id,k,patch,false);
        if(drag>=0) dial(c,id,drag,patch,true);
    }
}
