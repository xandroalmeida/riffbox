package br.com.riffbox;
import java.util.Arrays;
public class PatchTest {
    public static void main(String[] args) {
        for(int i=0;i<Patch.factory.length;i++){
            Patch p=Patch.factory(i);
            assert Arrays.equals(p.v,Patch.decode(p.encode()).v);
            assert p.v.length==75 && p.id(0)==3 && p.id(13)==7;
            assert p.position(8)==(i==3?6:7);
            Patch legacy=Patch.decode(Arrays.toString(Arrays.copyOf(p.v,72)));
            assert Arrays.equals(legacy.v,p.v);
            assert Patch.param(6,0)==25 && Patch.param(6,5)==27;
            for(int k=1;k<=3;k++)assert p.v[Patch.param(6,k)]==500;
            for(int n:p.v) System.out.print(n+" ");
            System.out.println();
            p.swap(0,5);p.swap(2,10);p.v[0]^=1;p.v[Patch.param(6,2)]=815;p.v[21]=910;p.v[Patch.MASTER]=75;
            Patch restored=Patch.decode(p.encode());
            assert restored.id(5)==3 && restored.position(1)==10;
            assert Arrays.equals(restored.v,p.v);
            p.v[Patch.ORDER]=p.v[Patch.ORDER+1];
            assert Patch.decode(p.encode())==null;
        }
        assert Patch.decode("[]")==null && Patch.decode(null)==null;
    }
}
