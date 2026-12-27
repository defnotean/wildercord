package dev.wildercord.world.sites.oathhold;

import java.util.UUID;
import static java.lang.Math.*;

/** Four cuts in the floor, read from the keys facing north. There are
 * 24 flight orders. The player can always step off the brass and
 * change keys freely, without submitting an answer. */
public final class TideKeys {
    private TideKeys(){}
    public static final int REST=-100;
    private static final int[] INLAYS={-10,-3,3,10};
    private static final String[] SIGNS={"Sun","Wing","Moon","Star"};

    public static int keyAt(int x,int z){
        if(x< -12 || x>12 || z<8 || z>12)return REST;
        if((x&1)==0 || z<=10 && TideOrgan.black(x))return x;
        // The white space in front of a short key belongs to the
        // neighbouring natural to the left, as marked by the seams.
        return x-1;
    }
    public static int mark(int k){return k>=0 && k<4?INLAYS[k]:REST;}
    static int inlay(int x,int z){
        if(z!=9)return -1;
        for(int i=0;i<4;i++)if(x==INLAYS[i])return i;
        return -1;
    }
    public static int night(UUID visitor){
        return floorMod(visitor.hashCode(),24);
    }
    public static int hatch(int night,int beat){
        if(beat<0 || beat>=4)return -1;
        int bag=15,rule=floorMod(night,24);
        for(int i=0;i<=beat;i++){
            int index=rule%(4-i);
            rule/=(4-i);
            int pick=bag;
            for(int j=0;j<index;j++)pick&=pick-1;
            int fly=Integer.numberOfTrailingZeros(pick);
            if(i==beat)return fly;
            bag&=~(1<<fly);
        }
        return -1;
    }
    public static boolean south(int night){return (night&1)==0;}
    public static String sign(int i){return i<0||i>=4?"":SIGNS[i];}
    public static String order(int night){
        return sign(hatch(night,0))+" / "+sign(hatch(night,1))+" / "+
            sign(hatch(night,2))+" / "+sign(hatch(night,3));
    }
    static int accept(int night,int before,int sign){
        if(sign<0 || sign>=4 || before<0 || before>=4)return before;
        if(sign==hatch(night,before))return before+1;
        return sign==hatch(night,0)?1:0;
    }
    // Each step plays one player-selected pitch, independent of the
    // puzzle. Range remains inside the game's two-octave sample range.
    public static int semitone(int k){
        int base=floorDiv(k,2),octave=floorDiv(base,7);
        int degree=switch(floorMod(base,7)){
            case 1->2;case 2->4;case 3->5;case 4->7;case 5->9;case 6->11;default->0;
        };
        return octave*12+degree+(k&1);
    }
    static float pitch(int k){return (float)pow(2.,semitone(k)/12.);}
}
