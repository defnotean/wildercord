package dev.wildercord.world.sites.oathhold;

/** Use the existing public work cue. The appointment, participant
 * id and other private events never travel on this channel. */
public final class ProofPulse {
    private ProofPulse(){}
    public static final int WAIT=1,SAY=2,LISTEN=3,DRAW=4,MAKE=5,TEACH=6,CARRY=7,GIVE=8,TAKE=9,OFFER=10;
    public static final int SPAN=91,CONTACT=45;
    public static final double HEIGHT=1.233,REACH=ProofStreet.REACH;
    private static final long MASK=(1L<<40)-1;
    public static long cue(long now,int action,int length,int style){
        return ((now&MASK)<<18) | ((long)Math.clamp(length,1,2047)<<7) | ((style&7)<<4) | (action&15);
    }
    public static int read(OathholdCitizen a,double t){return read(a.chorusTime(),t,ProofBook.mark(a));}
    public static int read(long cue,double t,int saved){
        int length=(int)(cue>>>7)&2047;
        double age=(((long)t-(cue>>>18))&MASK)+t-Math.floor(t);
        if(cue<0 || age>=length)return (saved&7)<<4;
        // A preview can have a model without a lapel tab. Keep the
        // recipient's own mark through every pose and spoken line.
        int proposal=(int)(cue>>>4)&3;
        int tag=saved>0?saved:proposal>0?proposal+4:0;
        return (int)(cue&15) | tag<<4 | (int)(age*4)<<7 | length<<20;
    }
    /** Hold the floor for the whole party, including pauses and the
     * hand-off. A saved tab alone must never silence a later shift. */
    public static boolean engaged(long cue,double time){
        return move(read(cue,time,0))!=0;
    }
    public static int move(int p){return p&15;}
    public static int badge(int p){int tag=p>>>4&7;return tag>4?0:tag;}
    public static int design(int p){
        int tag=p>>>4&7;
        return tag==0 || move(p)==0?tag:1+((tag-1)&1);
    }
    public static double age(int p){return (p>>>7&8191)/4.;}
    public static double weight(int p){
        double age=age(p);
        return Math.clamp(Math.min(age/9,((p>>>20)-age)/10),0,1);
    }
    public static boolean handover(int p){return move(p)==GIVE || move(p)==TAKE;}
    public static boolean paper(int p){
        return switch(move(p)){
            case GIVE->age(p)<CONTACT;
            case TAKE->age(p)>=CONTACT;
            case CARRY,DRAW,TEACH,OFFER->true;
            default->false;
        };
    }
    public static double reach(int p){
        double age=age(p);
        double v=Math.clamp(Math.min((age-7)/25,(SPAN-age-7)/25),0,1);
        return v*v*(3-2*v);
    }
}
