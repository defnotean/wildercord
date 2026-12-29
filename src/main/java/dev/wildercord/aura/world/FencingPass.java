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
    public record Motion(Beat from,Beat to,float amount,float time,int driver,int receiver){
        // Single-actor weapons (including the road sweep and the rail) own
        // their exact timing, sockets and hit windows.
        public Motion(Beat from,Beat to,float amount,float time){this(from,to,amount,time,-1,-1);}
        public boolean paired(){return driver>=0;}
        public float control(boolean lead){return Math.clamp((lead?driver:receiver)*.01F,0,1);}
        /** The hips turn before the weapon is thrown. The defender picks
         * up the loaded shoulder, then compresses into the catch. Both
         * end exactly at the authored key, regardless of skill. */
        float twist(boolean lead){
            if(!paired() || bound())return amount;
            if(slipping())return travel(lead);
            float anticipation=(amount*(1-amount))*(.14F+.34F*control(lead));
            if(to.meet!=null || to.cue==Cue.MISS || to.cue==Cue.CHECK || to.cue==Cue.HEEL)
                return lead==initiator()?amount+anticipation:amount+anticipation*(control(lead)*1.7F-.86F);
            return amount+anticipation*(lead?.52F:-.26F);
        }
        public boolean initiator(){
            if(to.cue==Cue.MISS)return !evasion(to.lead.pose);
            if(to.cue==Cue.CHECK || to.cue==Cue.HEEL)return true;
            if(to.meet!=null){
                boolean a=strike(to.lead.pose),b=strike(to.reply.pose);
                if(a!=b)return a;
            }
            return drive(from.lead,to.lead)>=drive(from.reply,to.reply);
        }
        private static boolean evasion(GuardPose g){return g==DUCK || g==SLIP || g==CROUCH || SlipLine.evade(g);}
        private static boolean strike(GuardPose g){return g==LUNGE || g==DROP || g==RISE || g==LowBrace.RETURN || g==SWING;}
        private static float drive(Side a,Side b){
            return a.z-b.z+Math.abs(a.pose.turn()-b.pose.turn())*.2F;
        }
        public Side start(boolean lead){return lead?from.lead:from.reply;}
        public Side end(boolean lead){return lead?to.lead:to.reply;}
        boolean slipping(){return paired() && to.cue==Cue.MISS;}
        public float intentTime(){return slipping()?mix(from.tick,to.tick,SlipLine.release(this)):to.tick;}
        float stride(boolean lead){
            float u=Math.clamp(since()/(to.tick-from.tick),0,1);
            return slipping()?SlipLine.step(this,lead,u):u;
        }
        float transfer(){return slipping()?.5F:curve(from,to,.5F);}
        float travel(boolean lead){
            if(!slipping())return amount;
            float u=stride(lead);
            return u*u*(3-2*u);
        }
        public float x(boolean lead){return mix(start(lead).x,end(lead).x,travel(lead));}
        public float z(boolean lead){return mix(start(lead).z,end(lead).z,travel(lead));}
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
    private final int line,driver,receiver;
    private final boolean live,together;
    private final ExchangeRead.Turn response;
    public int turn(){return response.ordinal();}
    public boolean answered(){return live && turn()!=0;}

    // The opening read may earn a low catch, never an automatic
    // riposte. Both answers share one clock through the loaded guard.
    private int catchAt=-1,loadAt=-1,freeAt=-1;
    int catchAt(){return catchAt;}
    int loadAt(){return loadAt;}
    int freeAt(){return freeAt;}

    /** The recital score is fixed. On the school's actual practice
     * marks a low catch still has to survive the moving bind. */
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
        driver=code>>((code&16)!=0?7:14)&127;
        receiver=code>>((code&16)!=0?14:7)&127;
        int mean=(driver+receiver)/2;
        var tempo=SchoolCadence.of(MastersRules.schoolId(house));
        pace=Math.clamp(1.23F-mean*.0044F+(tempo.sweep-11)*.04F,.73F,1.25F);
        a=school.rest(leadSeat);
        b=defence.rest(replySeat);
        beats=new ArrayList<>();
        live=(code&ExchangeRead.OPEN)!=0;
        together=live && (code&LowBrace.TOGETHER)!=0;
        response=live?ExchangeRead.turn(code):ExchangeRead.Turn.UNDECIDED;
        measure(code>>21&3);
        if(answered()){
            answer();
            if(response==ExchangeRead.Turn.RESET){
                // A raised palm ends the lesson. No attack, no score
                // and no return to an earlier pattern after a stop.
                step(8,s(BREATHE,1,27),s(BREATHE.free(3,1,-6),1,28));
                key(10,s(SALUTE,0,24),s(SALUTE,0,24),Cue.RETURN,null);
                return;
            }
        }
        if(!answered() || (code&ExchangeRead.EARLY)==0 && !(style==7 && response==ExchangeRead.Turn.RISE))switch(style){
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
        if(answered())settle();
        else decide();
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
        return new Motion(now,next,curve(now,next,u),t,driver,receiver);
    }

    private static float curve(Beat now,Beat next,float u){
        // A sharp attack carries velocity into contact. An arrested
        // strike loses it abruptly. Strides have no synthetic hit stop.
        return switch(next.cue){
            case CUT,MISS,CROSS,HEEL,CHECK -> u*u*(1.3F-.3F*u);
            default -> switch(now.cue){
                case MISS,YIELD,HEEL,CHECK -> 1-(1-u)*(1-u);
                default -> u*u*(3-2*u);
            };
        };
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
        if(defence==school && !live)return PARRY;
        if(live && defence.answer==DUCK)return CROUCH.lead(-3,2,-7,-17,29,-31);
        if(live && defence.answer==SLIP)return SLIP.body(7,24,-16,-3,4,1).lead(-3,1,-7,21,42,-12);
        // A slip is a clean evasion. For a bind the sword must stay
        // in front as the head leaves the line, or it cannot reach.
        if(defence.answer==SLIP)return switch(defence){
            case DUNE->SLIP.body(9,19,-24,-4,-3,0).lead(-6,1,-6,41,29,58);
            case THUNDER->SLIP.body(-14,25,-17,-2,4,2).lead(-4,3,-7,34,21,19);
            default->SLIP.body(6,39,-13,-3,5,0).lead(-7,2,-5,9,35,-51);
        };
        return defence.answer;
    }
    static final GuardPose PROP=SEATED.body(-11,-27,37,-7.65F,5,0)
            .lead(4,2,-5,-66,30,-23).free(-1,-7.13F,2);
    static final GuardPose CATCH=LowBrace.CATCH;
    private static final GuardPose TURN=RISE.body(-24,27,19,-5,4,0)
            .lead(-1,-1,-6,45,8,34).free(-1,-7,4);

    private void measure(int hesitation){
        step(0,s(SALUTE,0,24),s(SALUTE,0,24));
        if(live){
            // Offer, then acknowledge. The receiver finishes the bow
            // after the first student has started to open the guard.
            step(4,s(SALUTE.body(-20,2,0,-1,1,0),0,24),s(SALUTE,0,24));
            step(5,s(READY.body(-8,6,0,-1,2,0),1,25),
                s(SALUTE.body(-16,-4,2,-1,1,0),0,24));
        }else step(7,s(SALUTE.body(-22,2,0,-1,1,0),0,24),s(SALUTE.body(-16,2,0,-1,1,0),0,24));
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
        float y=!live?23:school.blow==DROP?27:school.blow==LUNGE?18:school.blow==RISE?20:23;
        cross(6,s(school.blow,3*line,23),s(firstGuard(),2*line,25),live?line*8:9,y,-1);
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
        step(7,s(SlipLine.LOADED,5,17),s(SlipLine.WATCH,0,18));
        attack(6,s(SlipLine.PASS,10,11),s(SlipLine.UNDER,11,17),Cue.MISS);
        step(6,s(DOWN,15,4),s(RISE,12,6));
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
        step(8,s(SlipLine.OPEN_GUARD,1,24),s(SlipLine.READY_POINT,2,25));
        attack(6,s(SlipLine.OUTSIDE,13,22),s(SlipLine.LATE,3,20),Cue.MISS);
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
        step(8,s(DRAW,1,22),s(SlipLine.LOADED,-3,22));
        attack(6,s(SlipLine.UNDER,13,19),s(SlipLine.SWEEP,-2,19),Cue.MISS);
        step(6,s(CROUCH,10,16),s(PAST,1,17));
        cross(6,s(RISE,5,19),s(PARRY,1,21),8,24,1);
        lock(5,s(RISE,3,20),s(ROOF,0,23),0,32,-3);
        step(8,s(PAST,0,23),s(OPEN,0,27));
    }

    private void slip(){
        step(7,s(LEFT,-1,22),s(SlipLine.LEFT_POINT,2,25));
        attack(6,s(SlipLine.INSIDE,-13,20),s(LUNGE,2,20),Cue.MISS);
        step(6,s(WIDE,-16,13),s(FOLLOW,-1,19));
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
        step(6,s(DRAW,1,23),s(HIGH,2,23));
        attack(6,s(SlipLine.UNDER,12,20),s(DOWN,1,17),Cue.MISS);
        step(7,s(CROUCH,14,18),s(DRAW,0,20));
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

    /** Frame zero for every continuation is SWING / BRACE. The seven
     * ticks of the catch and its slide remain identical over a re-read. */
    private void answer(){
        switch(response){
            case PRESS->{
                lock(5,s(DROP,4,20),s(BRACE,2,23),10,17,-4);
                lock(4,s(DOWN,6,19),s(DEFLECT,-3,26),12,12,-1);
                step(5,s(SlipLine.LEFT_POINT,7,21),s(SlipLine.OPEN_GUARD,-1,25));
                attack(5,s(SlipLine.LATE,5,17),s(SlipLine.INSIDE,-13,24),Cue.MISS);
                step(7,s(FOLLOW,9,25),s(LEFT,-10,26));
            }
            case COUNTER->{
                lock(5,s(FOLLOW,-3,20),s(PARRY,5,21),-8,19,1);
                step(5,s(OPEN,-7,27),s(COIL,4,20));
                cross(4,s(COVER,-7,28),s(LUNGE,3,19),-6,19,3);
                hold(3);
                step(4,s(LEFT,-10,30),s(DRAW,1,24));
                cross(4,s(PARRY,-8,29),s(RISE,2,22),-7,23,3);
                hold(2);
            }
            case RISE->{
                lock(6,s(DROP,1,20),s(KNEEL,2,23),-5,14,-2);
                step(6,s(HIGH,4,24),s(PROP,-3,29));
                cross(5,s(DROP,1,22),s(CATCH,2,24),5,21,-5);
                catchAt=last;
                // Arrest the blades first. The pursuing shoulder and the
                // lower pupil's knees continue taking the weight.
                lock(3,s(LowBrace.PURSUIT,1,22),
                    s(together?LowBrace.GUIDE:LowBrace.SINK,2,24),5,21,-5);
                lock(4,s(SWING,1,23),s(together?LowBrace.DRIVE:LowBrace.PIVOT,1,23),8,22,-3);
                lock(4,s(SWING,0,24),s(LowBrace.LEVER,0,21),9,25,1);
                loadAt=last;
                lock(2,s(LowBrace.RECOVER,0,24),s(LowBrace.SPRING,0,21),9,25,1);
                if(leadWins){
                    // The pursuer closes the line and rolls over the
                    // weaker end of the rising blade before thrusting.
                    var fold=DEFLECT.lead(3,-4,-5.4F,13,5,72);
                    lock(5,s(PARRY,1,21),s(fold,2,25),5,22,-1);
                    freeAt=last;
                    step(5,s(COIL,-2,21),s(OPEN,4,29));
                    cross(4,s(LUNGE,-3,20),s(PARRY,5,28),-6,19,-4);
                }else{
                    // The rear boot comes loose on the stagger, after
                    // the last crossing. Until then it bears weight.
                    var give=OPEN.body(17,-34,15,-2,3,0).lead(4,2,-5.8F,75,55,22);
                    lock(5,s(give,0,25),s(LowBrace.RETURN,1,20),7,30,3);
                    freeAt=last;
                    step(5,s(STAGGER,5,31),s(COIL,-2,21));
                    cross(4,s(DEFLECT,6,29),s(LUNGE,-4,20),7,17,4);
                }
                hold(2);
            }
            case LET_PASS->{
                step(5,s(SlipLine.LOADED,5,18),s(SlipLine.WATCH,0,19));
                attack(5,s(SlipLine.PASS,10,11),s(SlipLine.UNDER,11,17),Cue.MISS);
                step(5,s(DOWN,13,8),s(TURN,14,12));
                // The missed high line leaves the legs open. Sweep the
                // guard low, then climb the far edge before separating.
                cross(4,s(DEFLECT,11,16),s(DOWN,11,17),1,13,1);
                lock(4,s(COVER,8,18),s(SWING,9,18),-3,22,2);
                step(4,s(DRAW,7,22),s(COIL,6,21));
                cross(4,s(ROOF,5,21),s(RISE,6,20),-3,27,1);
                hold(2);
                step(6,s(COVER,4,24),s(READY,3,23));
            }
            case FALSE_RETURN->{
                step(7,s(DRAW,-3,23),s(OPEN,1,30));
                step(4,s(HIGH,-1,22),s(COIL,3,28));
                hold(4);
                step(4,s(SlipLine.FEINT,0,20),s(SLIP,1,22));
                attack(5,s(SlipLine.RETURN,1,17),s(SlipLine.EMPTY,13,22),Cue.MISS);
                cross(5,s(COVER,1,29),s(SWING,7,28),-8,21,1);
                hold(3);
                step(6,s(READY,-3,25),s(PAST,7,22));
            }
            case WRIST->{
                lock(5,s(ROOF,-2,17),s(ROOF,1,17),-2,32,1);
                // Keep steel high and outboard. The heel of the free
                // palm checks the partner before the point comes back.
                step(4,s(COVER.free(-1,-1,-8),0,12),s(LEFT,2,14));
                attack(3,s(CHECK,1,9),s(OPEN,1,10),Cue.CHECK);
                step(3,s(CHECK.free(2,-2,-5),1,12),s(STAGGER,-1,17));
                step(4,s(COIL,2,16),s(STAGGER,-2,21));
                step(6,s(READY,3,23),s(BRACE,-3,26));
            }
            case RESET->{
                lock(6,s(PARRY,-3,24),s(COVER,3,22),-7,21,0);
                step(9,s(BREATHE.lead(3,-3,-4,29,8,25),-5,30),s(READY,5,32));
                hold(8);
            }
            default->throw new IllegalStateException();
        }
    }
    private void settle(){
        // A short guard break, a closing point or an arrest at the wrist.
        // Both blades stay on their own side after the surrender.
        boolean point=response==ExchangeRead.Turn.FALSE_RETURN || response==ExchangeRead.Turn.LET_PASS;
        boolean low=response==ExchangeRead.Turn.RISE || response==ExchangeRead.Turn.COUNTER;
        var ready=point?COIL:low?DRAW:HIGH;
        step(7,s(leadWins?ready:COVER,1,26),s(leadWins?COVER:ready,2,26));
        var attack=point?LUNGE:low?RISE:DROP;
        var brace=point?DEFLECT:low?PARRY:ROOF;
        cross(point?4:6,s(leadWins?attack:brace,1,22),s(leadWins?brace:attack,1,22),
            point?7:low?-7:3,point?16:low?22:27,leadWins?-2:2);
        hold(low?2:3);
        if(!point)lock(6,s(leadWins?RISE:OPEN,2,20),s(leadWins?OPEN:RISE,1,21),
            line*-3,30,leadWins?-4:4);
        var press=point?COIL.body(-18,23,-2,-2,4,0).lead(-1,-1,-7,18,12,28):
            READY.body(-9,17,1,-1,4,0).lead(0,-3,-6,23,10,14);
        var give=point?SLIP:STAGGER;
        attack(6,s(leadWins?press:give,6,leadWins?20:32),s(leadWins?give:press,5,leadWins?32:20),Cue.YIELD);
        var hand=BREATHE.free(2,3,-5);
        step(8,s(leadWins?a:hand,4,leadWins?24:32),s(leadWins?hand:b,-3,leadWins?32:24));
        hold(5);
        step(8,s(leadWins?SALUTE:BREATHE,2,25),s(leadWins?BREATHE:SALUTE,1,25));
        key(10,s(SALUTE,0,24),s(SALUTE,0,24),Cue.RETURN,null);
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
