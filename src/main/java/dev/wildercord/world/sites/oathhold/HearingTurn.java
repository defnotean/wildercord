package dev.wildercord.world.sites.oathhold;

/** Public actor clock and action. The original court book is visible
 * only to the visitor carrying it and is never part of the pose. */
public final class HearingTurn {
    private HearingTurn(){}
    public static final int LISTEN=1,SPEAK=2,WAIT=3,TRY=4;
    public static final int NOD=42,SPAN=93;
    private static final long MASK=(1L<<40)-1;
    public static long cue(long t,int action,int length,int plan){
        return ((t&MASK)<<14) | (long)Math.clamp(length,1,511)<<5 | (plan&3)<<3 | (action&7);
    }
    public static int pose(OathholdCitizen actor,double now){
        var g=actor.atCourt();
        if(g==null || !g.usher() && g.hearing()==null)return 0;
        return pose(actor.chorusTime(),now,HearingBook.ribbon(actor));
    }
    public static int pose(long cue,double now,int ribbon){
        int point=(ribbon&3)<<5;
        if(cue<0)return point;
        double k=(((long)now-(cue>>>14))&MASK)+now-Math.floor(now);
        int span=(int)(cue>>>5)&511;
        if(k>=span || span==0)return point;
        return point | (int)(cue&31) | (int)(k*8)<<7 | span<<19;
    }
    public static int action(int p){return p&7;}
    public static int plan(int p){return p>>>3&3;}
    public static int ribbon(int p){return p>>>5&3;}
    public static boolean far(int p){return plan(p)==HearingBook.FAR;}
    public static double age(int p){return (p>>>7&4095)/8.;}
    public static double weight(int p){
        double age=age(p);
        double v=Math.clamp(Math.min(age/9,((p>>>19)-age)/12),0,1);
        return v*v*(3-2*v);
    }
    public static double lift(int p){
        if(action(p)!=TRY)return 0;
        double u=Math.clamp(1-Math.abs(age(p)-NOD)/31,0,1);
        return u*u*(3-2*u);
    }
}
