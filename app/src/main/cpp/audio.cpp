#include "board.hpp"
#include "feedback.hpp"
#include <aaudio/AAudio.h>
#include <jni.h>
#include <atomic>
#include <memory>
#include <cstring>

using namespace riff;
namespace {
struct Change { Patch patch{}; int generation=0; };
// Single writer (Java control thread), single reader (AAudio callback).
// At most one unpublished patch. Neither side waits for the other.
struct Mailbox {
    Change data[3];
    int writer=0,reader=1;
    std::atomic<int> middle{2};
    void send(const Change& c){
        data[writer]=c;
        writer=middle.exchange(writer|4,std::memory_order_acq_rel)&3;
    }
    bool receive(Change& c){
        if(!(middle.load(std::memory_order_acquire)&4)) return false;
        reader=middle.exchange(reader,std::memory_order_acq_rel)&3;
        c=data[reader]; return true;
    }
};
static_assert(std::atomic<int>::is_always_lock_free);
struct Engine {
    AAudioStream *in=nullptr,*out=nullptr;
    int rate=0,burst=0,channels=0,left=0,warmup=0,primed=0,headroom=0;
    int generation=0;
    std::atomic<int> error{0},peak{0},missed{0};
    std::unique_ptr<Board> board;
    std::unique_ptr<FeedbackGuard> guard;
    int expectedIn=0,expectedOut=0;
    static constexpr int feedbackStop=-10001;
    Mailbox mail;
    Change pending;
    Patch current{};
    int ramp=0,untilStep=0;
    void smoothControls(){
        // Discrete switches use the Board's own dry/wet crossfade.
        for(int i=0;i<Count*4;i++){
            int value=pending.patch[i];
            current[i]=i%4 ? current[i]+(value-current[i])/ramp : value;
        }
        current[Master]=pending.patch[Master];
        current[Trim]=pending.patch[Trim];
        for(int i=Eq;i<Words;i++) current[i]+=(pending.patch[i]-current[i])/ramp;
        board->configure(current);
        --ramp;
        untilStep=std::max(1,rate/1600);
    }
    bool switching=false;
    float fader=1;
    float input[2048]{};
    static void failed(AAudioStream*,void* obj,aaudio_result_t e){
        static_cast<Engine*>(obj)->error.store(e);
    }
    static aaudio_data_callback_result_t render(AAudioStream*,void* obj,void* raw,int32_t frames){
        return static_cast<Engine*>(obj)->process(static_cast<float*>(raw),frames);
    }
    aaudio_data_callback_result_t process(float* dst,int frames){
        std::fill_n(dst,2*frames,0.f);
        if(error.load()) return AAUDIO_CALLBACK_RESULT_STOP;
        if(mail.receive(pending)){
            if(pending.generation!=generation){switching=true;ramp=0;}
            else {ramp=8;untilStep=0;}
        }
        // Drain stale input. Minimum mode reads on the very next callback.
        if(!primed){
            int got=0;
            for(int i=0;i<8;i++){
                int n=AAudioStream_read(in,input,1024,0);
                if(n<0){ error=n; return AAUDIO_CALLBACK_RESULT_STOP; }
                got+=n;
                if(n<1024) break;
            }
            if(got>0) primed=1;
            if((warmup+=frames)>rate*2) error=-1;
            return AAUDIO_CALLBACK_RESULT_CONTINUE;
        }
        if(headroom>0){headroom-=frames; return AAUDIO_CALLBACK_RESULT_CONTINUE;}
        float meter=0;
        while(frames>0){
            int n=std::min(1024,frames);
            int got=AAudioStream_read(in,input,n,0);
            if(got<0){ error=got; return AAUDIO_CALLBACK_RESULT_STOP; }
            if(got<n) missed.fetch_add(1);
            for(int i=0;i<n;i++){
                float x=i<got?input[channels*i+left]:0;
                meter=std::max(meter,std::abs(x));
                if(ramp && untilStep--<=0) smoothControls();
                if(switching){
                    fader-=250.f/rate;
                    if(fader<=0){
                        current=pending.patch;
                        board->configure(current,true);
                        if(guard) guard->restartRamp();
                        generation=pending.generation;
                        switching=false; fader=0;
                    }
                } else if(fader<1) fader=std::min(1.f,fader+250.f/rate);
                float y=board->tick(x,fader);
                if(guard){
                    y=guard->tick(x,y,current[Echo*4]||current[Room*4]);
                    if(guard->tripped()){
                        // The rest of the output block is already zero. Do not
                        // resume until the user explicitly opens a new stream.
                        error=feedbackStop;
                        return AAUDIO_CALLBACK_RESULT_STOP;
                    }
                }
                *dst++=y; *dst++=y;
            }
            frames-=n;
        }
        peak.store(std::max(int(std::min(1.f,meter)*1000),peak.load()*97/100));
        return AAUDIO_CALLBACK_RESULT_CONTINUE;
    }
    aaudio_result_t open(bool capture,int device,int ch,bool exclusive,int preset){
        AAudioStreamBuilder* b=nullptr;
        auto r=AAudio_createStreamBuilder(&b);
        if(r<0) return r;
        AAudioStreamBuilder_setDeviceId(b,device);
        AAudioStreamBuilder_setDirection(b,capture?AAUDIO_DIRECTION_INPUT:AAUDIO_DIRECTION_OUTPUT);
        AAudioStreamBuilder_setChannelCount(b,ch);
        AAudioStreamBuilder_setFormat(b,AAUDIO_FORMAT_PCM_FLOAT);
        AAudioStreamBuilder_setSharingMode(b,exclusive?AAUDIO_SHARING_MODE_EXCLUSIVE:AAUDIO_SHARING_MODE_SHARED);
        AAudioStreamBuilder_setPerformanceMode(b,AAUDIO_PERFORMANCE_MODE_LOW_LATENCY);
        AAudioStreamBuilder_setErrorCallback(b,failed,this);
        if(capture){
            AAudioStreamBuilder_setSampleRate(b,rate);
            AAudioStreamBuilder_setInputPreset(b,preset);
        } else {
            AAudioStreamBuilder_setUsage(b,AAUDIO_USAGE_GAME);
            AAudioStreamBuilder_setContentType(b,AAUDIO_CONTENT_TYPE_MUSIC);
            AAudioStreamBuilder_setDataCallback(b,render,this);
        }
        auto& stream=capture?in:out;
        r=AAudioStreamBuilder_openStream(b,&stream);
        AAudioStreamBuilder_delete(b);
        if(r<0) return r;
        if(AAudioStream_getDeviceId(stream)!=device || AAudioStream_getChannelCount(stream)!=ch ||
            AAudioStream_getFormat(stream)!=AAUDIO_FORMAT_PCM_FLOAT ||
            (capture && AAudioStream_getSampleRate(stream)!=rate)){
            AAudioStream_close(stream); stream=nullptr;
            return AAUDIO_ERROR_UNAVAILABLE;
        }
        return AAUDIO_OK;
    }
    int start(int inputId,int outputId,int bursts,int channel,bool analog,const Change& initial){
        expectedIn=inputId;expectedOut=outputId;
        int r=open(false,outputId,2,true,0);
        if(r<0) r=open(false,outputId,2,false,0);
        if(r<0) return r;
        rate=AAudioStream_getSampleRate(out);
        burst=AAudioStream_getFramesPerBurst(out);
        if(rate<16000 || rate>384000 || burst<1) return AAUDIO_ERROR_INVALID_RATE;
        AAudioStream_setBufferSizeInFrames(out,burst*bursts);
        headroom=bursts==1?0:bursts==2?burst:2*burst;
        for(int preset:{AAUDIO_INPUT_PRESET_UNPROCESSED,AAUDIO_INPUT_PRESET_VOICE_RECOGNITION}){
            for(int ch:{1,2}){
                if(channel==1 && ch==1) continue;
                r=open(true,inputId,ch,true,preset);
                if(r<0) r=open(true,inputId,ch,false,preset);
                if(r>=0) break;
            }
            if(r>=0) break;
        }
        if(r<0) return r;
        channels=AAudioStream_getChannelCount(in);
        left=channel;
        if(analog) guard=std::make_unique<FeedbackGuard>(rate);
        board=std::make_unique<Board>(rate);
        generation=initial.generation;
        current=initial.patch;
        board->configure(current,true);
        r=AAudioStream_requestStart(in);
        return r<0?r:AAudioStream_requestStart(out);
    }
    ~Engine(){
        // Closing output first waits for its last callback, which can still read input.
        if(out){ AAudioStream_requestStop(out); AAudioStream_close(out); }
        if(in){ AAudioStream_requestStop(in); AAudioStream_close(in); }
    }
};
std::unique_ptr<Engine> engine;
Change latest;
}
extern "C" JNIEXPORT void JNICALL Java_br_com_riffbox_Native_set(JNIEnv* env,jclass,jintArray values,jboolean reset){
    if(env->GetArrayLength(values)!=Words) return;
    env->GetIntArrayRegion(values,0,Words,latest.patch.data());
    if(reset) latest.generation++;
    if(engine) engine->mail.send(latest);
}
extern "C" JNIEXPORT jint JNICALL Java_br_com_riffbox_Native_start(JNIEnv*,jclass,jint in,jint out,jint bursts,jint channel,jboolean analog){
    if(in<=0 || out<=0 || channel<0 || channel>1) return -1;
    engine.reset();
    auto e=std::make_unique<Engine>();
    int r=e->start(in,out,std::clamp(bursts,1,4),channel,analog,latest);
    if(r==0) engine=std::move(e);
    return r;
}
extern "C" JNIEXPORT void JNICALL Java_br_com_riffbox_Native_stop(JNIEnv*,jclass){
    engine.reset();
}
extern "C" JNIEXPORT void JNICALL Java_br_com_riffbox_Native_stats(JNIEnv* env,jclass,jintArray values){
    if(!engine || env->GetArrayLength(values)<9) return;
    Engine& e=*engine;
    if(!e.error.load() && (AAudioStream_getDeviceId(e.in)!=e.expectedIn ||
                          AAudioStream_getDeviceId(e.out)!=e.expectedOut))
        e.error=AAUDIO_ERROR_DISCONNECTED;
    jint v[]={e.error.load(),e.rate,e.burst,AAudioStream_getBufferSizeInFrames(e.out),
        std::max(0,AAudioStream_getXRunCount(e.out)),e.missed.load(),e.peak.load(),
        AAudioStream_getSharingMode(e.out)==AAUDIO_SHARING_MODE_EXCLUSIVE,
        AAudioStream_getPerformanceMode(e.out)==AAUDIO_PERFORMANCE_MODE_LOW_LATENCY};
    env->SetIntArrayRegion(values,0,9,v);
}
