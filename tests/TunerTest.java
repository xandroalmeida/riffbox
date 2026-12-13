package br.com.riffbox;

import java.util.Random;

public class TunerTest {
    static final Random random=new Random(73);
    static double play(PitchDetector detector,int rate,double frequency,int channels,int channel){
        short[] pcm=new short[channels*detector.frames()];
        double result=0;
        for(int b=0;b<7;b++){
            for(int i=0;i<detector.frames();i++){
                double t=(i+b*detector.frames())/(double)rate;
                double phase=t*frequency*2*Math.PI;
                double wave=.65*Math.sin(phase)+Math.sin(2*phase+.2)+.34*Math.sin(3*phase);
                pcm[i*channels+channel]=(short)(2400*wave*Math.exp(-3*t)+130+random.nextGaussian()*45);
            }
            result=detector.read(pcm,channels,channel);
        }
        return result;
    }
    public static void main(String[] args){
        assert PitchDetector.name(PitchDetector.note(440)).equals("A4");
        assert PitchDetector.name(PitchDetector.note(82.407)).equals("E2");
        assert PitchDetector.name(PitchDetector.note(329.63)).equals("E4");
        double worst=0;
        for(int rate:new int[]{44100,48000}){
            PitchDetector detector=new PitchDetector(rate);
            for(int note=33;note<=88;note++){
                for(int cents:new int[]{-42,-13,0,8,38}){
                    double hz=440*Math.pow(2,(note-69+cents*.01)/12);
                    double detected=play(detector,rate,hz,1,0);
                    double error=Math.abs(PitchDetector.midi(detected)-PitchDetector.midi(hz))*100;
                    assert error<3:"Erro de "+error+" cents em "+hz+" Hz, detectou "+detected;
                    worst=Math.max(error,worst);
                    assert PitchDetector.note(detected)==note;
                    assert Math.abs(PitchDetector.cents(detected)-cents)<=3;
                }
            }
            assert Math.abs(play(detector,rate,110,2,1)-110)<.1;
            short[] pcm=new short[detector.frames()];
            for(int b=0;b<5;b++) assert detector.read(pcm,1,0)==0;
            for(int b=0;b<16;b++){
                for(int i=0;i<pcm.length;i++) pcm[i]=(short)random.nextInt();
                assert detector.read(pcm,1,0)==0;
            }
            assert Math.abs(play(detector,rate,73.416,1,0)-73.416)<.1;
        }
        System.out.printf("Afinador: erro máximo nos sinais simulados %.2f cents%n",worst);
    }
}
