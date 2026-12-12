#include "../app/src/main/cpp/board.hpp"
#include "../app/src/main/cpp/feedback.hpp"
#include <cassert>
#include <cstdio>
#include <random>
using namespace riff;

float run(const Patch& p,int sr,float leak,int millis,bool protect,bool pedal,bool guitar){
    Board board(sr);
    FeedbackGuard guard(sr);
    Patch initial=p;
    if(pedal) initial[Fuzz*4]=0;
    else for(int k=0;k<Count;k++) initial[k*4]=0;
    board.configure(initial,true);
    std::mt19937 rng(17);
    std::uniform_real_distribution<float> noise(-.00002f,.00002f);
    std::vector<float> loop(int(sr*millis/1000));
    float late=0,playing=0;
    for(int n=0;n<sr*2;n++){
        float x=noise(rng)+leak*loop[n%loop.size()];
        if(guitar && n<sr/2) x+=.07f*std::sin(2*pi*110*n/sr);
        if(n==sr/5){
            board.configure(p,!pedal);
            if(!pedal) guard.restartRamp();
        }
        float y=board.tick(x);
        if(protect){
            y=guard.tick(x,y,p[4*Echo]||p[4*Room]);
            assert(std::isfinite(y) && std::abs(y)<=.20001f);
            assert(!guard.tripped());
        }
        loop[n%loop.size()]=y;
        if(n>sr/3&&n<sr/2)playing=std::max(playing,std::abs(y));
        if(n>sr*1.8f) late=std::max(late,std::abs(y));
    }
    if(guitar) assert(playing>.005f);
    return late;
}
int main(){
    Patch p{};
    for(int i=0;i<4;i++) for(int& value:p)assert(scanf("%d",&value)==1);
    assert(p[4*Fuzz]);
    float baseline=run(p,48000,.005f,12,false,false,false);
    float guarded=run(p,48000,.005f,12,true,false,false);
    printf("Fuzz / 0.5%% return / 12 ms: late peak %.6f -> %.6f\n",baseline,guarded);
    assert(baseline>.01f && guarded<.0003f);
    for(int sr:{44100,48000,96000}){
        FeedbackGuard guard(sr);
        for(int i=0;i<sr/2;i++){
            float x=.15f*std::sin(2*pi*220*i/sr);
            guard.tick(x,x,false);
        }
        assert(!guard.tripped());
        for(int i=0;i<sr/5;i++){
            float x=.15f*std::sin(2*pi*2630*i/sr);
            guard.tick(x,x,false);
        }
        assert(guard.tripped());
        guard.restartRamp();assert(guard.tick(.2f,.2f,false)==0);
        for(float leak:{-.04f,.005f,.02f,.06f}) for(int ms:{5,12,35})
            for(bool pedal:{true,false})assert(run(p,sr,leak,ms,true,pedal,true)<.0006f);
        printf("%d Hz: preset, footswitch, loop decay and latched mute OK\n",sr);
    }
    p[4*Room]=p[4*Echo]=1;
    assert(run(p,48000,.02f,12,true,true,true)<.002f);
}
