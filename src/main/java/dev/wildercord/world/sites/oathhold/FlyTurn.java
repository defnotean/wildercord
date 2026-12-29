package dev.wildercord.world.sites.oathhold;

/** The hands and the public knot are the only synchronized detail.
 * A listener has no mouth pose without their own recorded line. */
public final class FlyTurn {
    private FlyTurn(){}
    public static final int WAIT=1,LISTEN=2,SAY=3,TIE=4,POUR=5,FEEL=6,OBSERVE=7;
    public static final int KNOT=53,SPAN=110;
    public static final double REACH=FlyBend.REACH,HEIGHT=1.246;
    private static final long MASK=(1L<<38)-1;
    public static long cue(long t,int motion,int duration,int pattern){
        return ((t&MASK)<<17) | (long)Math.clamp(duration,1,2047)<<6 | (pattern&3)<<4 | (motion&15);
    }
    public static int pose(OathholdCitizen actor,double t){
        var role=actor.boatwatch();
        if(role==null || !FlyStory.teaches(role) && role.station()!=11)return 0;
        return pose(actor.chorusTime(),t,FlyBook.knot(actor));
    }
    public static int pose(long cue,double t,int saved){
        if(cue<0)return (saved&3)<<4;
        int duration=(int)(cue>>>6)&2047;
        double age=(((long)t-(cue>>>17))&MASK)+t-Math.floor(t);
        if(age>=duration)return (saved&3)<<4;
        return (int)(cue&63) | (int)(age*8)<<6 | duration<<20;
    }
    public static int motion(int p){return p&15;}
    public static int style(int p){return p>>>4&3;}
    public static double age(int p){return (p>>>6&16383)/8.;}
    public static double weight(int p){
        double t=age(p);
        return Math.clamp(Math.min(t/10,((p>>>20)-t)/11),0,1);
    }
    public static double bring(int p){
        double t=age(p);
        double f=Math.clamp(Math.min((t-8)/29,(SPAN-t-8)/29),0,1);
        return f*f*(3-2*f);
    }
    public static double dip(int p){
        return Math.clamp(1-Math.abs(age(p)-KNOT)/18,0,1);
    }
}
