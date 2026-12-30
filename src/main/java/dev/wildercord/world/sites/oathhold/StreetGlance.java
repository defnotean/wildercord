package dev.wildercord.world.sites.oathhold;

/** A transient, public facing cue, never a conversation or a saved identity.
 * One update on greeting, one when leaving. The age wraps after 109 minutes. */
public final class StreetGlance {
    private StreetGlance(){}
    private static final long SEAT=1L<<29;
    private static final int CLOCK=(1<<17)-1;

    static long start(int visitor,long now,float bearing,boolean seated){
        long angle=Math.round(bearing*4096.0/360)&4095;
        return (long)visitor<<32 | (seated?SEAT:0) | angle<<17 | now&CLOCK;
    }
    public static int visitor(long cue){return (int)(cue>>>32);}
    public static int elapsed(long cue,long now){
        int ticks=(int)(now-cue)&CLOCK;
        // Synched entity data can arrive a few ticks before the clock.
        return ticks>CLOCK-80?0:ticks;
    }
    public static boolean seated(long cue){return (cue&SEAT)!=0;}
    public static float bearing(long cue){return (cue>>>17&4095)*(360F/4096);}
}
