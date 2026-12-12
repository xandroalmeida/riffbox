// Original plucked-string phrase played through the eight factory patches.
// Run from the project root, reading the output of PatchTest on stdin.
#include "../app/src/main/cpp/board.hpp"
#include <cassert>
#include <cstdio>
#include <string>
using namespace riff;
constexpr int sr=44100, length=sr*8;
float dry[length]{};
void note(float start,float beats,float midi,float amp,float bend=0){
    float hz=440*std::exp2((midi-69)/12);
    float duration=beats*.5f;
    float phase=0;
    for(int j=0;j<int(duration*sr);j++){
        float t=float(j)/sr;
        int n=int(start*sr*.5f)+j;
        if(n>=length) break;
        float slide=bend*unit((t-.06f)*8);
        float vibrato=unit((t-.2f)*6)*.10f*std::sin(2*pi*5.5f*t);
        phase+=2*pi*hz*std::exp2((slide+vibrato+.06f*std::exp(-40*t))/12)/sr;
        float y=0;
        for(int k=1;k<=22;k++){
            float pick=std::sin(.81f*k)*std::sin(.48f*k);
            y+=std::sin(phase*k*std::sqrt(1+.000019f*k*k))*pick*std::exp(-t*(2.4f+.082f*k*k))/k;
        }
        dry[n]+=amp*y*unit(t*1150)*unit((duration-t)*72);
    }
}
int main(){
    note(0,.62f,40,.22f);note(.02f,.58f,47,.16f);
    note(.68f,.28f,40,.19f);note(1,.9f,55,.22f,.32f);
    note(2,.55f,57,.20f);note(2.62f,.28f,58,.15f);note(3,1.7f,59,.24f);
    note(4.75f,.26f,52,.12f);note(5,.69f,55,.20f);note(5.68f,.3f,52,.18f);
    note(6,1.75f,45,.18f);note(6.04f,1.68f,52,.14f);note(6.08f,1.6f,57,.10f);
    note(8,.64f,59,.17f);note(8.68f,.28f,62,.18f);
    note(9,1.82f,62,.22f,2);note(11,.6f,59,.19f);note(11.66f,.29f,55,.13f);
    note(12,2.85f,40,.18f);note(12.04f,2.78f,47,.16f);note(12.08f,2.74f,52,.14f);
    for(int rig=0;rig<8;rig++){
        Board board(sr);Patch p{};
        for(int& i:p)if(scanf("%d",&i)!=1)return 1;
        board.configure(p,true);
        for(int i=0;i<sr/3;i++)board.tick(0);
        std::vector<float> clip(length);
        double sum=0;float peak=0;
        for(int i=0;i<length;i++){
            float y=board.tick(dry[i])*unit(float(length-i)/(sr*.28f));
            assert(std::isfinite(y));
            sum+=y*y;peak=std::max(peak,std::abs(y));clip[i]=y;
        }
        float rms=std::sqrt(sum/length);
        assert(peak>.001 && rms>.001);
        float scale=std::min(.08f/rms,.52f/peak);
        std::string path="docs/audio/"+std::to_string(rig+1)+".wav";
        auto f=fopen(path.c_str(),"wb");assert(f);
        auto num=[&](int x,int size){for(int j=0;j<size;j++)fputc((x>>(8*j))&255,f);};
        fputs("RIFF",f);num(36+length*2,4);fputs("WAVEfmt ",f);
        num(16,4);num(1,2);num(1,2);num(sr,4);num(2*sr,4);num(2,2);num(16,2);
        fputs("data",f);num(length*2,4);
        for(float y:clip)num(int(std::lrint(y*scale*32767)),2);
        fclose(f);
        printf("%d: %.2f dBFS peak, %.2f dBFS RMS\n",rig+1,20*std::log10(peak*scale),20*std::log10(rms*scale));
    }
}
