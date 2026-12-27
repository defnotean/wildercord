package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import static java.lang.Math.*;

/** Ten rising lanterns, two columns of five in the register. Only the
 * chosen page, the sealed replies and the invitation persist. */
public final class LampBook {
    private LampBook(){}
    public static final int COUNT=10, SENT=(1<<COUNT)-1;
    static final int SEEN=1<<10;
    private static final int PIN=15<<11,MUTE=1<<15,CHART=1023<<16;
    public static final int FLIGHT=396;
    public static final BlockPos DESK=new BlockPos(0,1,186);
    public static boolean valid(int i){return i>=0 && i<COUNT;}
    public static int focus(int bits){
        int n=((bits&PIN)>>>11)-1;
        return valid(n)?n:-1;
    }
    public static int number(int bits){return Integer.bitCount(bits&SENT);}
    public static int wind(int bits){
        int n=number(bits);
        return n<3?0:n<6?1:n<10?2:3;
    }
    public static boolean quiet(int bits){return (bits&MUTE)!=0;}
    static int turn(int bits){return bits^MUTE;}
    static int mark(int bits,int i){
        return valid(i) || i==-1?bits&~(PIN|CHART)|(i+1)<<11:bits;
    }
    static int seal(int bits,int i,int complete){
        if(!valid(i) || (complete&1<<i)==0)return bits;
        return (focus(bits)==i?mark(bits,-1):bits)|1<<i;
    }
    static int sendable(int bits,int complete){
        int fresh=complete&SENT&~bits;
        int chosen=focus(bits);
        if(chosen>=0 && (fresh&1<<chosen)!=0)return chosen;
        return fresh==0?-1:Integer.numberOfTrailingZeros(fresh);
    }
    public static int step(int page,int diff){return floorMod(page+diff,COUNT);}
    static long delay(long now,long before){
        return before>now?0:max(0,FLIGHT-(now-before));
    }
}
