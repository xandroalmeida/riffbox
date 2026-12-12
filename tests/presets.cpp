#include "../app/src/main/cpp/board.hpp"
#include <cassert>
#include <cstdio>
using namespace riff;
int main(){
    Board board(48000);
    Patch p{};
    for(int rig=0;rig<8;rig++){
        for(int& i:p){int ok=scanf("%d",&i);assert(ok==1);}
        board.configure(p,true);
        double power=0;
        float peak=0;
        for(int j=0;j<48000;j++){
            float t=j/48000.f;
            float x=.15f*(std::sin(2*pi*110*t)+.35f*std::sin(2*pi*165*t)+.16f*std::sin(2*pi*220*t));
            float y=board.tick(x);
            peak=std::max(peak,std::abs(y));power+=y*y;
        }
        printf("Preset %d: RMS %+.2f dBFS, peak %.3f\n",rig+1,10*std::log10(power/48000),peak);
        assert(peak<.98f && power>.01);
    }
    Curves c;
    assert(std::abs(c.triode(0))<.00001);
    assert(std::abs(c.triode(2)+c.triode(-2))>.05f);
    for(int j=1;j<=c.size;j++){
        assert(c.plate[j]<=c.plate[j-1]);
        assert(c.feedback[j]>=c.feedback[j-1]);
        assert(c.shunt[j]>=c.shunt[j-1]);
    }
}
