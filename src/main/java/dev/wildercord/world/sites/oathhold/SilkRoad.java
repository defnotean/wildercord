package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import static java.lang.Math.*;

/** A company hands you the end of the silk. Its five stitches may be
 * worked over several visits. A singer will open the organ once both
 * companies have made their crossing. Select a colour, join it to the
 * gold, then give the remaining end back to the abbey. */
public final class SilkRoad {
    private SilkRoad(){}
    public static final int LENGTH=5, RED=64, BLUE=128, VOICE=256;
    private static final int STOP=512, FIRST=STOP, SECOND=STOP*2, KEYS=STOP*3,
        SUN=2048, MOON=4096, ASLEEP=8192, KNOT=16384;
    public static final long REST=2400;
    public static int u(int i){return 24+i*10;}
    public static int v(int side,int i){return side*(i%2==0?4:-4);}
    public static BlockPos mark(BlockPos h,int side,int i){return h.offset(u(i)*side,0,Mummer.MARKET+v(side,i));}
    public static int steps(int bits,int s){return min(LENGTH,(bits>>>(s<0?0:3))&7);}
    public static boolean invited(int bits,int side){return (bits&(side<0?RED:BLUE))!=0;}
    public static boolean joined(int bits){return steps(bits,-1)==LENGTH && steps(bits,1)==LENGTH;}
    public static boolean stage(int bits){return joined(bits) && (bits&VOICE)!=0;}
    public static int dragon(int bits){return (bits&SUN)!=0?-1:(bits&MOON)!=0?1:0;}
    public static int awake(int bits){return (bits&ASLEEP)!=0?0:dragon(bits);}
    static int toggle(int bits){return dragon(bits)==0?bits:bits^ASLEEP;}

    static int invite(int old,int side){
        if(side==-1)return old|RED;
        if(side==1)return old|BLUE;
        return joined(old)?old|VOICE:old;
    }
    static int cross(int old,int s,int index){
        if(abs(s)!=1 || !invited(old,s) || index!=steps(old,s) || index>=LENGTH)return old;
        return old+(s<0?1:8);
    }
    public static int first(int bits){
        if(dragon(bits)!=0)return dragon(bits);
        return (bits&FIRST)!=0?-1:(bits&SECOND)!=0?1:0;
    }
    public static boolean knot(int bits){return (bits&KNOT)!=0;}
    /** The two ends keep their colour throughout the join. */
    static int play(int bits,int button){
        if(!stage(bits) || dragon(bits)!=0 || abs(button)>1)return bits;
        int s=first(bits);
        boolean gold=(bits&KNOT)!=0;
        int clean=bits&~(KEYS|KNOT);
        if(button==0)return s==0?bits:bits|KNOT;
        if(gold && button==-s)return clean|(s<0?SUN:MOON);
        return clean|(button<0?FIRST:SECOND);
    }
    public static boolean ready(long now,long last){return now>=last && now-last>=REST;}
}
