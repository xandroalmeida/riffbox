package br.com.riffbox;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

import static br.com.riffbox.MainActivity.*;
import static br.com.riffbox.PitchDetector.*;

final class TunerDialog implements TunerInput.Listener {
    static final int PERMISSION=11;
    private static final String[] SOLFEGE={"Dó","Dó♯","Ré","Ré♯","Mi","Fá","Fá♯","Sol","Sol♯","Lá","Lá♯","Si"};
    private final MainActivity app;
    private final MainActivity.Sheet sheet;
    private final TextView microphone,interfaceKey,note,detail,hint;
    private final TextView[] strings=new TextView[STANDARD.length];
    private final TunerMeter meter;
    private boolean mic,waiting,waitingForRelease;
    private TunerInput capture;

    TunerDialog(MainActivity app){
        this.app=app;
        sheet=app.dialog("Afinador");
        LinearLayout panel=app.panel(),inputs=app.box(false);
        microphone=sourceKey("MICROFONE",true);
        interfaceKey=sourceKey("iRig",false);
        app.add(inputs,microphone,0,50,1);
        app.add(inputs,interfaceKey,0,50,1);
        app.add(panel,inputs,-1,-2,0);
        meter=new TunerMeter(app);
        app.add(panel,meter,-1,154,0);
        LinearLayout display=app.box(false);
        display.setBackground(new Rack(app,Rack.Part.DISPLAY));
        note=app.text("",WHITE,42);app.amber(note);
        detail=app.text("",WHITE,15);app.amber(detail);detail.setSingleLine(false);
        app.add(display,note,0,-1,2);app.add(display,detail,0,-1,3);
        app.add(panel,display,-1,86,0);
        TextView standard=app.text("PADRÃO   •   DA GRAVE À AGUDA",MUTED,12);
        app.engraved(standard);app.add(panel,standard,-1,29,0);
        LinearLayout strip=app.box(false);
        strip.setBackground(new Rack(app,Rack.Part.DISPLAY));
        for(int i=0;i<strings.length;i++){
            TextView key=app.text(name(STANDARD[i]),MUTED,16);
            app.amber(key);strings[i]=key;
            app.add(strip,key,0,47,1);
        }
        app.add(panel,strip,-1,-2,0);
        hint=app.text("",WHITE,14);hint.setSingleLine(false);
        hint.setMinLines(2);hint.setPadding(0,app.dp(5),0,0);
        app.add(panel,hint,-1,-2,0);
        sheet.setView(app.scrolled(panel)).setPositiveButton("Fechar",null);
        sheet.window.setOnDismissListener(d->{
            stop();
            if(app.tuner==this) app.tuner=null;
        });
        select(app.pair()==null || app.prefs.getBoolean("tunerMic",false));
    }

    void show(){sheet.show();request();}
    void dismiss(){stop();sheet.dismiss();}

    private TextView sourceKey(String title,boolean internal){
        TextView key=app.button(title,WHITE,14,v->{
            if(mic!=internal || capture==null){
                if(capture!=null) capture.cancel();
                select(internal);
                app.prefs.edit().putBoolean("tunerMic",internal).apply();
                request();
            }
        });
        key.setPadding(app.dp(22),0,app.dp(5),0);
        key.setBackground(new Rack(app,Rack.Part.SELECT));
        return key;
    }
    private void select(boolean internal){
        mic=internal;
        microphone.setSelected(mic);interfaceKey.setSelected(!mic);
        reading(0,-1);
        detail.setText("AGUARDE…");
        hint.setText(mic?"Aproxime o celular das cordas.\nGanho automático do microfone."
                :"Toque uma corda de cada vez.\nA saída fica muda durante a afinação.");
    }
    private void request(){
        if(!app.visible || !sheet.window.isShowing() || waiting) return;
        waitingForRelease=app.tunerInput!=null;
        if(waitingForRelease) return;
        if(app.checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
            waiting=true;
            app.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},PERMISSION);
        }else start();
    }
    void permission(boolean granted){
        if(!waiting) return;
        waiting=false;
        if(granted) start();
        else unavailable("Permita o uso do microfone nas configurações do Android para afinar.");
    }
    private void unavailable(String reason){
        reading(0,-1);
        detail.setText("SEM ENTRADA");
        hint.setText(reason);
    }
    private void start(){
        if(!app.visible || app.running || !sheet.window.isShowing() || capture!=null) return;
        AudioDeviceInfo source=null;
        if(mic){
            for(AudioDeviceInfo d:app.manager.getDevices(AudioManager.GET_DEVICES_INPUTS)){
                if(d.getType()==AudioDeviceInfo.TYPE_BUILTIN_MIC){source=d;break;}
            }
        }else{
            AudioDeviceInfo[] pair=app.pair();
            if(pair!=null) source=pair[0];
        }
        if(source==null){
            unavailable(mic?"Microfone do celular indisponível.":"Conecte a interface e toque em iRig ou escolha Microfone.");
            return;
        }
        int channel=mic || source.getType()==AudioDeviceInfo.TYPE_WIRED_HEADSET?0:app.channel;
        capture=new TunerInput(source,channel,app.handler,this);
        app.tunerInput=capture;
        sheet.window.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        reading(0,-1);
        capture.start();
    }
    private void stop(){
        waiting=waitingForRelease=false;
        if(capture==null) return;
        capture.cancel();
        sheet.window.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    @Override public void finished(String error){
        if(app.tunerInput==capture) app.tunerInput=null;
        capture=null;
        if(sheet.window.isShowing()){
            sheet.window.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            if(error!=null) unavailable(error);
        }
        // A source change or quick reopen waits for the previous recorder to release.
        if(app.tuner!=null && app.tuner.waitingForRelease) app.tuner.request();
    }
    @Override public void reading(double hz,int midi){
        int deviation=hz>0?(int)Math.round(100*(midi(hz)-midi)):0;
        boolean tuned=hz>0 && Math.abs(deviation)<=TOLERANCE;
        meter.show(deviation,hz>0);
        note.setTextColor(tuned?0xff99ef9c:Rack.AMBER);
        for(int i=0;i<strings.length;i++){
            boolean match=midi==STANDARD[i];
            strings[i].setTextColor(match?note.getCurrentTextColor():0xffb5956d);
            strings[i].setShadowLayer(match?app.dp(5):0,0,0,note.getCurrentTextColor());
        }
        if(hz<=0){
            note.setText("–");
            detail.setText("OUVINDO…");
            return;
        }
        note.setText(name(midi));
        String action=tuned?"AFINADA":deviation<0?"APERTE":"SOLTE";
        detail.setText(String.format(Locale.getDefault(),"%s  %.1f Hz\n%+d cents\n%s",SOLFEGE[midi%12],hz,deviation,action));
    }
}
