package br.com.riffbox;

final class Native {
    static { System.loadLibrary("riffbox"); }
    static native void set(int[] values,boolean reset);
    static native int start(int input,int output,int bursts,int channel,boolean analog);
    static native void stop();
    static native void stats(int[] stats);
}
