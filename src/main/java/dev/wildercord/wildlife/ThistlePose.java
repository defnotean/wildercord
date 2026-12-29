package dev.wildercord.wildlife;

/** A paw and a questioning turn of the ears, timed on the same server
 * clock for the keeper, passing observers and late arrivals. */
public record ThistlePose(float weight,float nod,float ear,float paw,boolean right) {
    public static final int CALL=1,SEARCH=2,FOUND=3;
    public static final ThistlePose NONE=new ThistlePose(0,0,0,0,false);
    static long cue(long now,int kind,boolean right,int ticks){
        return ((now+1)<<11) | (Math.clamp(ticks,1,255)<<3) | (right?4:0) | (kind&3);
    }
    public static int phase(long cue){return (int)(cue&3);}
    public static ThistlePose sample(long cue,long now,float partial){
        if(cue<=0)return NONE;
        double t=now-((cue>>>11)-1)+partial;
        int duration=(int)((cue>>>3)&255);
        if(t<=0 || t>=duration)return NONE;
        double w=Math.min(1,Math.min(t/6,(duration-t)/8));
        w=w*w*(3-2*w);
        double dip=.5-.5*Math.cos(t*.55);
        boolean right=(cue&4)!=0;
        return switch(phase(cue)){
            case CALL->new ThistlePose((float)w,(float)(w*(-.27+.055*dip)),
                    (float)(w*(.25+.18*Math.sin(t*.36))),0,right);
            case SEARCH->new ThistlePose((float)w,(float)(w*(.31+.19*dip)),
                    (float)(-.15*w),(float)(w*Math.max(0,Math.sin(.43*t))),right);
            case FOUND->new ThistlePose((float)w,(float)(w*(-.21+.12*Math.cos(t*.24))),
                    (float)(w*(.37-.23*dip)),(float)(w*.21),right);
            default->NONE;
        };
    }
}
