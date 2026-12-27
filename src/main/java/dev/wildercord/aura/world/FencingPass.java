package dev.wildercord.aura.world;

import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.aura.world.GuardPose.*;

/**
 * One immutable exchange shared by two entities. At no point is the
 * second pupil asked to guess when the first will be at the crossing.
 * All coordinates are in the leading pupil's frame, except each actor's
 * own offset (facing down -Z). The server moves both collision boxes.
 */
public final class FencingPass {
    public enum Cue {STEP, CUT, MISS, CROSS, LOCK, HEEL, CHECK, YIELD, RETURN}
    public record Anchor(float x,float y,float z){}
    public record Side(GuardPose pose,float x,float z){}
    public record Beat(int tick,Side lead,Side reply,Cue cue,Anchor meet){}
    public record Motion(Beat from,Beat to,float amount,float time){
        public Side start(boolean lead){return lead?from.lead:from.reply;}
        public Side end(boolean lead){return lead?to.lead:to.reply;}
        public float x(boolean lead){return mix(start(lead).x,end(lead).x,amount);}
        public float z(boolean lead){return mix(start(lead).z,end(lead).z,amount);}
        public float since(){return time-from.tick;}
        public float until(){return to.tick-time;}
        public boolean bound(){return from.meet!=null && to.meet!=null;}
        public static float mix(float a,float b,float u){return a+(b-a)*u;}
    }

    final FencingSchool school;
    private final FencingSchool defence;
    private final int style,leadSeat,replySeat;
    private final boolean leadWins;
    private final float pace;
    private final List<Beat> beats;
    private final GuardPose a,b;
    private int last;
    private final int line;

    /** Encode once when the bell admits the two partners. Keep time
     * and outcome stable even if a pupil improves part way through. */
    public static int deal(int school,int round,int home,int first,int pa,int pb){
        var method=FencingSchool.of(school);
        int salt=SectFriends.mix((long)home*31+first*167L+round*73L);
        int form=method.lessons[Math.floorMod(round+first/2+home,3)];
        boolean evenStarts=((round+home+(first>>1))&1)==0;
        boolean evenWins=Math.floorMod(salt,100)<Math.clamp(50+(pa-pb),13,87);
        return form | (evenStarts?16:0) | (evenWins?32:0) | (salt&64)
            | (Math.clamp(pa,0,100)<<7) | (Math.clamp(pb,0,100)<<14) | ((salt&3)<<21);
    }

    public FencingPass(int house,int first,int code){
        this(house,house,first,code);
    }

    /** A guest brings their guard and counter even when they do not
     * open. The timing and contact points still belong to both blades. */
    public FencingPass(int house,int visitor,int first,int code){
        school=FencingSchool.of(house);
        defence=FencingSchool.of(visitor);
        style=(code&15)%12;
        leadSeat=first+((code&16)!=0?0:1);
        replySeat=leadSeat^1;
        leadWins=((code&32)!=0)==((code&16)!=0);
        line=(code&64)==0?1:-1;
        int mean=((code>>7&127)+(code>>14&127))/2;
        var tempo=SchoolCadence.of(MastersRules.schoolId(house));
        pace=Math.clamp(1.23F-mean*.0044F+(tempo.sweep-11)*.04F,.73F,1.25F);
        a=school.rest(leadSeat);
        b=defence.rest(replySeat);
        beats=new ArrayList<>();
        measure(code>>21&3);
        switch(style){
            case 0 -> forge();
            case 1 -> passing();
            case 2 -> shoulder();
            case 3 -> thrust();
            case 4 -> brokenTime();
            case 5 -> lowGate();
            case 6 -> slip();
            case 7 -> kneeling();
            case 8 -> sand();
            case 9 -> leg();
            case 10 -> spiral();
            default -> descend();
        }
        decide();
    }

    public int style(){return style;}
    public int duration(){return last;}
    public int leader(){return leadSeat;}
    public int winner(){return leadWins?leadSeat:replySeat;}
    public List<Beat> beats(){return List.copyOf(beats);}
    public Beat cue(int tick){
        for(Beat k:beats)if(k.tick==tick)return k;
        return null;
    }

    public Motion sample(float tick){
        float t=Math.clamp(tick,0,last);
        int lo=0,hi=beats.size()-1;
        while(hi-lo>1){
            int mid=(lo+hi)>>>1;
            if(t<beats.get(mid).tick)hi=mid;else lo=mid;
        }
        Beat now=beats.get(lo),next=beats.get(hi);
        float u=(t-now.tick)/(next.tick-now.tick);
        float ease=u*u*(3-2*u);
        // A sharp attack carries velocity into contact. An arrested
        // strike loses it abruptly. Strides have no synthetic hit stop.
        float factor=switch(next.cue){
            case CUT,MISS,CROSS,HEEL,CHECK -> u*u*(1.3F-.3F*u);
            default -> switch(now.cue){
                case MISS,YIELD,HEEL,CHECK -> 1-(1-u)*(1-u);
                default -> ease;
            };
        };
        return new Motion(now,next,factor,t);
    }

    private Side s(GuardPose g,float x,float z){return new Side(g,x,z);}
    private void key(int ticks,Side front,Side back,Cue cue,Anchor meet){
        last+=ticks==0?0:Math.max(2,Math.round(ticks*pace));
        beats.add(new Beat(last,front,back,cue,meet));
    }
    private void step(int dt,Side front,Side back){key(dt,front,back,Cue.STEP,null);}
    private void attack(int dt,Side front,Side back,Cue cue){key(dt,front,back,cue,null);}
    private void cross(int dt,Side front,Side back,float x,float y,float z){
        key(dt,front,back,Cue.CROSS,new Anchor(x,y,z));
    }
    private void lock(int dt,Side front,Side back,float x,float y,float z){
        key(dt,front,back,Cue.LOCK,new Anchor(x,y,z));
    }
    private void hold(int dt){
        Beat k=beats.getLast();
        key(dt,k.lead,k.reply,k.meet==null?Cue.STEP:Cue.LOCK,k.meet);
    }

    private GuardPose firstGuard(){
        if(defence==school)return PARRY;
        // A slip is a clean evasion. For a bind the sword must stay
        // in front as the head leaves the line, or it cannot reach.
        if(defence.answer==SLIP)return switch(defence){
            case DUNE->SLIP.body(9,19,-24,-4,-3,0).lead(-6,1,-6,41,29,58);
            case THUNDER->SLIP.body(-14,25,-17,-2,4,2).lead(-4,3,-7,34,21,19);
            default->SLIP.body(6,39,-13,-3,5,0).lead(-7,2,-5,9,35,-51);
        };
        return defence.answer;
    }
    private void measure(int hesitation){
        step(0,s(SALUTE,0,24),s(SALUTE,0,24));
        step(7,s(SALUTE.body(-22,2,0,-1,1,0),0,24),s(SALUTE.body(-16,2,0,-1,1,0),0,24));
        // Circle in step, one side trades space for the first attack.
        // The corners of the square are a retreat away from the line.
        step(10,s(a,line*10,26),s(b,line*10,27));
        switch(hesitation){
            case 0 -> {
                step(8,s(a,13*line,34),s(b,14*line,34));
                step(7,s(school.prepare,8*line,30),s(b,5*line,27));
            }
            case 1 -> {
                step(7,s(a,1*line,34),s(COVER,14*line,34));
                step(6,s(DRAW,-6*line,31),s(ROOF,9*line,28));
                step(5,s(school.prepare,-2*line,31),s(OPEN,7*line,28));
            }
            case 2 -> {
                step(10,s(a,0,34),s(b,1,34));
                step(6,s(a,-8*line,32),s(WIDE,-7*line,30));
                step(6,s(school.prepare,-7*line,29),s(LEFT,-5*line,28));
            }
            default -> {
                step(7,s(COIL,12*line,34),s(b,12*line,34));
                hold(6);
                step(5,s(READY,4*line,26),s(COVER,8*line,31));
                step(5,s(school.prepare,-1,28),s(b,0,29));
            }
        }
        cross(6,s(school.blow,3*line,23),s(firstGuard(),2*line,25),9,23,-1);
        hold(2);
        lock(5,s(SWING,1,22),s(BRACE,0,25),6,28,-2);
    }

    /** Bind, grind the high line, clear it, come back low. */
    private void forge(){
        lock(7,s(RISE,0,20),s(ROOF,-3,25),-4,31,-3);
        step(8,s(HIGH,-1,25),s(OPEN,-4,28));
        cross(6,s(DROP,0,24),s(BRACE,-4,26),-10,19,1);
        hold(3);
        lock(6,s(DOWN,6,21),s(DEFLECT,-3,26),11,11,-1);
        step(8,s(PAST,10,26),s(COIL,-5,23));
    }

    /** A real miss. Both fighters move to their own right to pass. */
    private void passing(){
        step(7,s(WIDE,7,21),s(CROUCH,6,17));
        attack(6,s(FOLLOW,12,8),s(DUCK,10,10),Cue.MISS);
        step(6,s(DOWN,15,4),s(RISE,12,5));
        step(7,s(PARRY,12,12),s(LEFT,10,14));
        cross(5,s(COVER,6,19),s(SWING,5,19),0,26,1);
        hold(2);
        step(10,s(OPEN,1,26),s(LEFT,-2,24));
    }

    private void shoulder(){
        lock(7,s(ROOF,-5,18),s(ROOF,1,17),-4,33,1);
        step(6,s(COVER,-2,12),s(SLIP,2,14));
        attack(5,s(CHECK,-1,8),s(OPEN,1,11),Cue.CHECK);
        step(8,s(WIDE,-3,18),s(STAGGER,-2,22));
        step(6,s(HIGH,-1,23),s(KNEEL,1,26));
        cross(6,s(DROP,1,22),s(ROOF,2,25),6,25,-3);
        hold(4);
    }

    private void thrust(){
        step(8,s(COIL,4,30),s(PARRY,3,27));
        hold(5);
        cross(5,s(LUNGE,2,28),s(DEFLECT,4,27),9,15,-4);
        lock(3,s(LUNGE,5,24),s(PARRY,1,28),13,20,-2);
        step(8,s(OPEN,7,28),s(COIL,2,28));
        attack(6,s(SLIP,14,22),s(LUNGE,3,23),Cue.MISS);
        step(7,s(WIDE,12,24),s(DOWN,4,21));
    }

    private void brokenTime(){
        step(8,s(LEFT,-4,29),s(a,2,24));
        step(4,s(RISE,-2,25),s(ROOF,2,23));
        // A false start has no contact, no impact effect and no recoil.
        step(5,s(DRAW,-3,27),s(ROOF,-3,26));
        hold(7);
        cross(4,s(LUNGE,-2,23),s(DEFLECT,0,26),-7,13,-3);
        hold(2);
        step(7,s(LEFT,-8,23),s(HIGH,2,26));
        cross(5,s(RISE,-7,24),s(DROP,3,24),-9,25,0);
        step(8,s(OPEN,-5,27),s(DRAW,1,28));
    }

    private void lowGate(){
        lock(5,s(PAST,6,21),s(DEFLECT,-2,22),11,11,0);
        step(8,s(DRAW,9,23),s(WIDE,-3,24));
        attack(6,s(DUCK,11,16),s(SWING,-2,19),Cue.MISS);
        step(6,s(CROUCH,10,16),s(FOLLOW,1,17));
        cross(6,s(RISE,5,19),s(PARRY,1,21),8,24,1);
        lock(5,s(RISE,3,20),s(ROOF,0,23),0,32,-3);
        step(8,s(PAST,0,23),s(OPEN,0,27));
    }

    private void slip(){
        step(7,s(LEFT,-4,22),s(COIL,2,26));
        attack(6,s(SLIP,-13,16),s(LUNGE,2,21),Cue.MISS);
        step(6,s(WIDE,-16,13),s(DOWN,-1,19));
        cross(6,s(SWING,-10,18),s(PARRY,5,21),-11,24,1);
        lock(7,s(PARRY,-6,18),s(COVER,3,19),6,21,1);
        step(11,s(FLOAT,3,25),s(DRAW,2,26));
    }

    /** The lower guard buys time to stand. Keep the point of contact
     * moving between both blades through the change in knee height. */
    private void kneeling(){
        lock(7,s(DROP,0,19),s(KNEEL,1,24),-7,15,-1);
        step(8,s(HIGH,6,21),s(SEATED,-5,32));
        cross(7,s(DROP,1,22),s(KNEEL,2,24),5,21,-5);
        hold(4);
        lock(8,s(SWING,0,24),s(COVER,0,21),9,24,1);
        lock(5,s(OPEN,0,25),s(RISE,1,20),7,30,3);
        step(9,s(STAGGER,6,35),s(LEFT,-3,17));
    }

    private void sand(){
        step(6,s(DRAW,3,23),s(HIGH,2,23));
        attack(6,s(DUCK,10,17),s(DOWN,1,19),Cue.MISS);
        step(7,s(CROUCH,14,18),s(FOLLOW,0,20));
        step(6,s(LEFT,9,23),s(BRACE,3,21));
        hold(6);
        cross(6,s(SWING,1,23),s(PARRY,5,22),10,20,-2);
        lock(4,s(FOLLOW,-1,24),s(PARRY,6,22),-9,18,0);
        step(8,s(DRAW,-4,28),s(OPEN,4,26));
    }

    private void leg(){
        lock(6,s(COVER,1,17),s(ROOF,0,18),6,32,1);
        step(5,s(COIL,2,14),s(LEFT,1,13));
        attack(6,s(HEEL,2,9),s(BRACE,0,9),Cue.HEEL);
        hold(2);
        step(9,s(PAST,4,18),s(STAGGER,-1,23));
        step(7,s(FLOAT,7,21),s(CROUCH,0,24));
        cross(7,s(DROP,3,21),s(ROOF,1,24),4,29,-3);
        hold(3);
    }

    private void spiral(){
        lock(6,s(PARRY,-6,19),s(ROOF,2,22),-8,28,-3);
        step(8,s(WIDE,-10,22),s(COIL,5,25));
        cross(6,s(SWING,-8,21),s(RISE,7,22),-12,18,-2);
        lock(7,s(FOLLOW,-1,21),s(COVER,9,24),-3,25,1);
        lock(8,s(COVER,7,23),s(LEFT,5,21),10,28,1);
        step(9,s(OPEN,11,29),s(LEFT,-1,22));
    }

    private void descend(){
        step(9,s(CROUCH,5,27),s(DRAW,-1,24));
        step(7,s(FLOAT,5,24),s(READY,1,24));
        cross(7,s(DROP,3,20),s(ROOF,1,23),3,28,-3);
        hold(4);
        lock(7,s(DROP,1,21),s(KNEEL,-1,22),6,15,0);
        step(7,s(DOWN,-4,19),s(LEFT,2,23));
        cross(5,s(COVER,-3,23),s(SWING,1,22),-11,23,1);
    }

    private void decide(){
        step(8,s(a,-6,26),s(b,-6,27));
        step(7,s(leadWins?school.prepare:COIL,1,25),s(leadWins?BRACE:defence.prepare,0,27));
        var reply=leadWins?school.riposte:defence.riposte;
        GuardPose counter=reply==CHECK?PARRY:reply;
        cross(6,s(leadWins?counter:COVER,2,21),s(leadWins?COVER:counter,1,23),
            line*9,21,leadWins?-3:3);
        hold(3);
        lock(6,s(leadWins?RISE:OPEN,2,20),s(leadWins?OPEN:RISE,1,21),line*-3,30,leadWins?-4:4);
        // Control the last cut. The pupil under pressure yields with an
        // open hand, the stronger pupil checks the sword and salutes.
        var stop=READY.body(-10,21,2,-2,4,0).lead(3,-3,-5,24,14,8);
        attack(6,s(leadWins?stop:STAGGER,6,leadWins?18:34),
            s(leadWins?STAGGER:stop,6,leadWins?34:18),Cue.YIELD);
        step(9,s(leadWins?stop:KNEEL,10,leadWins?22:35),s(leadWins?KNEEL:stop,-6,leadWins?35:22));
        hold(8);
        step(10,s(leadWins?a:BREATHE,1,25),s(leadWins?BREATHE:b,0,26));
        key(14,s(SALUTE,0,24),s(SALUTE,0,24),Cue.RETURN,null);
    }
}
