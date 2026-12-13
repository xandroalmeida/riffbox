package br.com.riffbox;

import android.media.*;
import android.os.Handler;
import android.os.SystemClock;

/** Dedicated input-only session. The worker owns and releases the recorder. */
final class TunerInput extends Thread {
    interface Listener {
        void reading(double hz,int note);
        void finished(String error);
    }

    final AudioDeviceInfo source;
    private final int channel;
    private final Handler ui;
    private final Listener listener;
    private volatile boolean cancelled;

    TunerInput(AudioDeviceInfo source,int channel,Handler ui,Listener listener){
        super("Riffbox tuner");
        this.source=source;
        this.channel=channel;
        this.listener=listener;
        this.ui=ui;
    }

    void cancel(){cancelled=true;}

    private AudioRecord open(){
        int mask=channel==1?AudioFormat.CHANNEL_IN_STEREO:AudioFormat.CHANNEL_IN_MONO;
        int pcm=AudioFormat.ENCODING_PCM_16BIT;
        for(int rate:new int[]{48000,44100}){
            int min=AudioRecord.getMinBufferSize(rate,mask,pcm);
            if(min<=0) continue;
            AudioFormat format=new AudioFormat.Builder().setSampleRate(rate)
                    .setChannelMask(mask).setEncoding(pcm).build();
            for(int preset:new int[]{MediaRecorder.AudioSource.UNPROCESSED,MediaRecorder.AudioSource.VOICE_RECOGNITION}){
                try{
                    return new AudioRecord.Builder().setAudioSource(preset).setAudioFormat(format)
                            .setBufferSizeInBytes(Math.max(min,rate/4*(channel+1))).build();
                }catch(UnsupportedOperationException|IllegalArgumentException ignored){}
            }
        }
        return null;
    }

    private String listen(AudioRecord record){
        String routeError=source.getType()==AudioDeviceInfo.TYPE_BUILTIN_MIC
                ?"Microfone do celular indisponível. Desconecte a interface e tente de novo."
                :"Entrada do iRig indisponível. Confira a conexão e tente de novo.";
        if(!record.setPreferredDevice(source)) return routeError;
        if(cancelled) return null;
        record.startRecording();
        if(record.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING) return routeError;
        PitchDetector detector=new PitchDetector(record.getSampleRate(),source.getType()==AudioDeviceInfo.TYPE_BUILTIN_MIC);
        PitchTracker tracker=new PitchTracker();
        int lastNote=-1,updates=0;
        int channels=record.getChannelCount();
        if(channel>=channels) return "Canal direito indisponível. Desmarque o canal direito em Áudio.";
        short[] pcm=new short[detector.frames()*channels];
        int offset=0;
        long last=SystemClock.elapsedRealtime();
        while(!cancelled){
            int n=record.read(pcm,offset,pcm.length-offset,AudioRecord.READ_NON_BLOCKING);
            if(n<0 || SystemClock.elapsedRealtime()-last>2000) return "Entrada interrompida. Confira o microfone ou o iRig.";
            offset+=n;
            if(offset<pcm.length){SystemClock.sleep(8);continue;}
            last=SystemClock.elapsedRealtime();
            // A preferred route is only a request. Reject fallback before analyzing a block.
            AudioDeviceInfo routed=record.getRoutedDevice();
            if(routed==null || routed.getId()!=source.getId()) return routeError;
            double hz=tracker.update(detector.read(pcm,channels,channel));
            int note=tracker.note();
            if(note!=lastNote || (note>=0 && ++updates>=3)){
                lastNote=note;
                updates=0;
                ui.post(()->{if(!cancelled) listener.reading(hz,note);});
            }
            offset=0;
        }
        return null;
    }

    @Override public void run(){
        String error="Não foi possível abrir a entrada. Feche outros apps de áudio e tente de novo.";
        AudioRecord record=null;
        try{
            record=open();
            if(record!=null && !cancelled) error=listen(record);
        }catch(SecurityException e){
            error="Permita o uso do microfone nas configurações do Android.";
        }catch(IllegalStateException|IllegalArgumentException e){
            error="O Android interrompeu a entrada. Toque na entrada para tentar de novo.";
        }finally{
            if(record!=null) record.release();
            String result=error;
            ui.post(()->listener.finished(cancelled?null:result));
        }
    }
}
