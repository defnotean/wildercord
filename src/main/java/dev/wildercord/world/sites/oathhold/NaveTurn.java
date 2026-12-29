package dev.wildercord.world.sites.oathhold;

/** The public pose contains only who is working, what the hands are
 * doing, time and the visible page marker. No personal letter data. */
public final class NaveTurn {
    private NaveTurn(){}
    public static final int CLEAR=0,LISTEN=1,TELL=2,GIVE=3,TAKE=4,WRITE=5,KEEP=6;
    public static final int CONTACT=36,SPAN=76;
    public static final int SHARED=NavePage.MARGIN_MARK,SOLO=NavePage.PERSONAL_MARK;
    public static final double REACH=NavePath.GAP*.5,HEIGHT=1.30;
    private static final long MASK=(1L<<41)-1;
    public static long cue(long now,int action,int length){
        return ((now&MASK)<<11) | (long)Math.clamp(length,1,255)<<3 | (action&7);
    }
    public static int pose(OathholdCitizen actor,double now){
        if(actor.lamplighter()==null || !actor.lamplighter().nave())return 0;
        return pose(actor.chorusTime(),now,NavePage.mark(actor));
    }
    public static int pose(long cue,double now,int mark){
        int saved=(mark&3)<<3;
        if(cue<0)return saved;
        double t=(((long)now-(cue>>>11))&MASK)+now-Math.floor(now);
        int length=(int)(cue>>>3)&255;
        if(t>=length || length==0)return saved;
        return saved | ((int)cue&7) | (int)(t*16)<<5 | length<<17;
    }
    public static int action(int p){return p&7;}
    public static int mark(int p){return p>>>3&3;}
    public static double age(int p){return (p>>>5&4095)/16.;}
    public static double expression(int p){
        double t=age(p);
        return Math.clamp(Math.min(t/8,((p>>>17)-t)/10),0,1);
    }
    public static double reach(int p){
        double k=Math.clamp(1-Math.abs(age(p)-CONTACT)/27,0,1);
        return k*k*(3-2*k);
    }
    public static boolean hasSlip(int p){
        return switch(action(p)){
            case GIVE->age(p)<CONTACT;
            case TAKE->age(p)>=CONTACT;
            case WRITE->true;
            default->false;
        };
    }
}
