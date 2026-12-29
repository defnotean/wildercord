package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.phys.Vec3;

/** A short-lived meeting in the current level. Its clock is never
 * saved or used to decide who owns a stack. Only the server can
 * authorize a transfer of the matching, persisted agreement. */
public final class BreadPass {
    public static final int CONTACT=24,END=48;
    private BreadPass(){}

    public enum Turn { OFFER, ACCEPT, SPEAK, LISTEN }
    private static final Turn[] TURNS=Turn.values();

    static long cue(int other,long tick,Turn turn){
        // Low 30 bits of game time. Age is modulo the same period.
        return tick<<34 | Integer.toUnsignedLong(other)<<2 | turn.ordinal();
    }
    public static int other(long cue){return (int)(cue>>>2);}
    public static int age(long cue,long now){return (int)((now-(cue>>>34))&0x3fff_ffffL);}
    public static Turn turn(long cue){return TURNS[(int)(cue&3L)];}
    public static boolean passing(long cue){return cue!=0 && (cue&2)==0;}
    public static boolean matched(long a,long b,int self,int peer){
        return a!=0 && b!=0 && (a^b)>>>34==0 && other(a)==peer && other(b)==self &&
            ((a^b)&3L)==1;
    }

    static boolean inReach(Vec3 gap){
        double d=gap.horizontalDistanceSqr();
        return Math.abs(gap.y)<=.51 && d>=.73*.73 && d<=1.68*1.68;
    }
}
