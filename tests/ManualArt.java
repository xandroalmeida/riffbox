package br.com.riffbox;

import java.io.*;
import android.graphics.*;

// Reuse the live controls and textures, without phone status bars or user data.
final class ManualArt {
    static final String[] names={"hush","squeeze","voodoo","woolly","green-fire","riot","hot-glass","stack","orbit","jet-stream","pacific","pulse","tape-echo","cathedral"};
    static void export(PedalArt art) throws IOException {
        MeterArt meter=new MeterArt();
        for(int angle:new int[]{-15,180}){
            // The web demo draws its own movable needle over the blank dial.
            Bitmap face=Bitmap.createBitmap(1020,444,Bitmap.Config.ARGB_8888);
            Canvas dial=new Canvas(face);
            dial.scale(3,3);
            meter.render(dial,angle);
            write(face,angle==180?"escala":"afinador");
            face.recycle();
        }
        Patch patch=Patch.factory(0);
        for(int id=0;id<Patch.N;id++){
            patch.v[id*4]=1;
            Bitmap bmp=Bitmap.createBitmap(672,768,Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(bmp);c.translate(336,384);c.scale(1.6f,1.6f);c.translate(-150,-225);
            art.face(c,id,true);art.details(c,id,patch,-1,false);
            for(int k=0;k<Patch.controls(id);k++) art.dial(c,id,k,patch,false);
            write(bmp,names[id]);bmp.recycle();
        }
        Bitmap hero=Bitmap.createBitmap(1640,506,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(hero);
        art.floor(c,1640,506);
        int[] order={3,4,6,10,12};
        for(int j=0;j<order.length;j++){
            int id=order[j];
            patch.swap(j,patch.position(id));
        }
        for(int i=0;i<5;i++){
            c.save();c.translate(174+PedalArt.distance(patch,0,i)*.87f,253);
            c.scale(.87f,.87f);c.translate(-150,-225);
            art.draw(c,patch,i,-1,false);c.restore();
        }
        write(hero,"riffbox");
    }
    static void write(Bitmap b,String name)throws IOException {
        try(FileOutputStream out=new FileOutputStream("docs/img/"+name+".webp")){
            if(!b.compress(Bitmap.CompressFormat.WEBP_LOSSY,92,out))throw new IOException(name);
        }
    }
}
