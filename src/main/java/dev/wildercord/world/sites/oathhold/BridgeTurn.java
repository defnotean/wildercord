package dev.wildercord.world.sites.oathhold;

/** The gate crew already have a synchronized activity clock. The three
 * bridge jobs use it only during a live meeting. Every player sees the
 * same speaker, turn start, listeners and gauge demonstration. */
public final class BridgeTurn {
    private BridgeTurn(){}
    private static final int MEETING=128,SPEAKING=64,WORK=32,RAISE=16;
    private static final long MASK=(1L<<41)-1;
    public static long cue(long now,int duration,int plan,boolean speaks,boolean test,boolean show){
        return ((now&MASK)<<16) | (long)Math.clamp(duration,1,255)<<8 | MEETING |
            (speaks?SPEAKING:0) | (test?WORK:0) | (show?RAISE:0) | (plan&3);
    }
    public static int frame(long cue,double now){
        if(cue<0 || (cue&MEETING)==0)return 0;
        int span=(int)(cue>>8)&255;
        double age=(((long)now-(cue>>16))&MASK)+now-Math.floor(now);
        if(age>=span+8 || span==0)return 0;
        return (int)(cue&255) | (int)Math.clamp(255.*age/span,0,255)<<8;
    }
    public static int frame(OathholdCitizen actor,double now){return frame(actor.chorusTime(),now);}
    public static boolean active(OathholdCitizen actor){
        return actor.watch()!=null && frame(actor,actor.level().getGameTime())!=0;
    }
    public static boolean speaking(int pose){return (pose&SPEAKING)!=0;}
    public static boolean test(int pose){return (pose&WORK)!=0;}
    public static int mark(int pose){return pose&3;}
    private static double fraction(int pose){return (pose>>>8)/255.;}
    public static double gesture(int pose){
        if((pose&MEETING)==0)return 0;
        double part=fraction(pose);
        return Math.min(1,Math.min(part*5,(1-part)*4));
    }
    public static double lift(int pose){return (pose&RAISE)==0?0:gesture(pose);}
}
