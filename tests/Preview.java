package br.com.riffbox;
import java.util.*;
import java.io.*;
import com.android.layoutlib.bridge.Bridge;
import com.android.ide.common.rendering.api.ILayoutLog;
import android.graphics.*;
public class Preview {
    static Bitmap loadBitmap(String name){try{var image=javax.imageio.ImageIO.read(new File(name));int w=image.getWidth(),h=image.getHeight();return Bitmap.createBitmap(image.getRGB(0,0,w,h,null,0,w),w,h,Bitmap.Config.ARGB_8888);}catch(Exception e){throw new RuntimeException(e);}}
    public static void main(String[] args) throws Exception {
        String l=args[0];
        if(!new Bridge().init(new HashMap<>(),new File(l,"fonts"),l+"/mac-arm/lib64",l+"/icu/icudt76l.dat",l+"/hyphen-data",new String[]{},new HashMap<>(),new ILayoutLog(){
            public void error(String tag,String message,Throwable t,Object a,Object b){System.out.println(message);t.printStackTrace();}
        })) throw new IllegalStateException();
        Bridge.prepareThread();
        PedalArt art=new PedalArt(null);
        if(args.length>1 && args[1].equals("--manual")) ManualArt.export(art);
        PedalArt.Layout cab=PedalArt.L[7];
        if(cab.switchHit(7,150,329) || cab.switchHit(7,96,329)
                || !cab.switchHit(7,cab.ledX,cab.ledY) || !cab.switchHit(7,cab.swX,cab.swY)
                || cab.dial(cab.swX,cab.swY)!=-1 || cab.dial(cab.ledX,cab.ledY)!=-1)
            throw new AssertionError("Área da chave do Stack");
        Patch p=Patch.factory(0);
        Bitmap sheet=Bitmap.createBitmap(1320,990,Bitmap.Config.ARGB_8888);
        Canvas all=new Canvas(sheet);
        for(int id=0;id<Patch.N;id++){
            int index=p.position(id);
            p.v[id*4]=1;
            all.save();all.translate(id%5*264,id/5*330);
            all.clipRect(0,0,264,330);
            art.floor(all,264,330);
            all.translate(132,165);all.scale(.64f,.64f);all.translate(-150,-225);
            art.draw(all,p,index,-1,false);all.restore();
            Bitmap bmp=Bitmap.createBitmap(880,970,Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(bmp);art.floor(c,880,970);
            c.translate(140,35);c.scale(2,2);
            for(int i=-1;i<=1;i++) if(index+i>=0 && index+i<Patch.N){
                c.save();c.translate(PedalArt.distance(p,index,index+i),0);art.draw(c,p,index+i,-1,false);c.restore();
            }
            try(FileOutputStream f=new FileOutputStream("build/pedal"+id+".png")){
                bmp.compress(Bitmap.CompressFormat.PNG,100,f);
            }
        }
        all.save();all.translate(1056,660);art.floor(all,264,330);
        art.word(all,"RIFFBOX",132,165,40,210,art.heavy,0xffff824d,-.045f);
        art.word(all,"14 EFEITOS    /    v1.4",132,190,13,202,art.label,0xfff2e3cb,.14f);
        all.restore();
        try(FileOutputStream f=new FileOutputStream("build/board.png")){
            sheet.compress(Bitmap.CompressFormat.PNG,100,f);
        }
        System.exit(0);
    }
}
