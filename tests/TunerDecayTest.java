package br.com.riffbox;

import java.util.Random;

public class TunerDecayTest {
    static double frequency(int note,double cents){
        return 440*Math.pow(2,(note-69+cents*.01)/12);
    }

    static void decay(int rate){
        Random random=new Random(97);
        int valid=0,total=0;
        double worst=0;
        for(int note:PitchDetector.STANDARD){
            PitchDetector detector=new PitchDetector(rate,true);
            PitchTracker tracker=new PitchTracker();
            short[] pcm=new short[detector.frames()];
            double hz=frequency(note,-9);
            for(int b=0;b<100;b++){
                for(int i=0;i<pcm.length;i++){
                    double t=(b*pcm.length+i)/(double)rate;
                    double p=2*Math.PI*hz*t;
                    double wave=Math.sin(p)+.85*Math.sin(2*p+.1)+.5*Math.sin(3*p+.22);
                    double amplitude=1800*Math.exp(-2.1*t);
                    // Pluck, decaying string, microphone hiss, DC and low rumble.
                    pcm[i]=(short)Math.round(amplitude*wave+random.nextGaussian()*4
                            +3+2*Math.sin(2*Math.PI*19*t));
                }
                double raw=detector.read(pcm,1,0);
                double measured=tracker.update(raw);
                if(b>=76){
                    total++;
                    if(measured==0) continue;
                    double error=100*Math.abs(PitchDetector.midi(measured)-PitchDetector.midi(hz));
                    worst=Math.max(worst,error);
                    if(error<5) valid++;
                }
            }
            // A short hold must expire, including with ongoing unpitched background noise.
            for(int b=0;b<48;b++){
                for(int i=0;i<pcm.length;i++) pcm[i]=(short)Math.round(4*random.nextGaussian());
                double measured=tracker.update(detector.read(pcm,1,0));
                if(b>18) assert measured==0:"Leitura presa no ruído";
            }
        }
        System.out.printf("Microfone %d Hz: cauda da nota, %d/%d leituras dentro de 5 cents, pior erro %.2f%n",rate,valid,total,worst);
        assert valid>=total*.95 && worst<10;
    }

    static void movement(){
        PitchTracker tracker=new PitchTracker();
        for(int i=0;i<12;i++) tracker.update(110);
        assert tracker.note()==45;
        double worst=0;
        for(int i=0;i<60;i++){
            double hz=tracker.update(frequency(45,i%2==0?8:-8));
            worst=Math.max(worst,Math.abs(100*(PitchDetector.midi(hz)-45)));
        }
        assert worst<2;
        System.out.printf("Oscilação alternada de ±8 cents: desvio máximo no visor %.2f%n",worst);
        tracker.update(220);
        tracker.update(220);
        assert tracker.note()==45:"Salto de oitava";
        for(int i=0;i<8;i++) assert tracker.update(0)>0;
        for(int i=0;i<3;i++) tracker.update(82.407);
        assert tracker.note()==40:"Troca de corda";
        for(int i=0;i<10;i++) tracker.update(frequency(40,47));
        for(int i=0;i<20;i++){
            tracker.update(frequency(40,i%2==0?53:47));
            assert tracker.note()==40:"Oscilação entre notas";
        }
        for(int i=0;i<8;i++) tracker.update(frequency(40,64));
        assert tracker.note()==41;
        for(int i=0;i<11;i++) tracker.update(0);
        assert tracker.note()==-1;
    }

    static void quietAttack(int rate){
        Random random=new Random(461);
        for(int note:PitchDetector.STANDARD){
            PitchDetector detector=new PitchDetector(rate,true);
            PitchTracker tracker=new PitchTracker();
            short[] pcm=new short[detector.frames()];
            double hz=frequency(note,12);
            for(int b=0;b<24;b++){
                for(int i=0;i<pcm.length;i++){
                    double t=(b*pcm.length+i)/(double)rate;
                    double p=t*2*Math.PI*hz;
                    double wave=6*Math.sin(p)+3*Math.sin(2*p)+2*Math.sin(3*p);
                    pcm[i]=(short)Math.round(random.nextGaussian()*3+(b<10?0:wave));
                }
                double measured=tracker.update(detector.read(pcm,1,0));
                if(b<10) assert measured==0;
                if(b>=17) assert Math.abs(PitchDetector.midi(measured)-PitchDetector.midi(hz))<.05;
            }
        }
    }

    public static void main(String[] args){
        movement();
        for(int rate:new int[]{44100,48000}) quietAttack(rate);
        for(int rate:new int[]{44100,48000}) decay(rate);
    }
}
