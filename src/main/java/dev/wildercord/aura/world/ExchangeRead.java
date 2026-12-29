package dev.wildercord.aura.world;

import dev.wildercord.folk.Life;
import org.joml.Vector3f;
import static dev.wildercord.folk.Temperament.Trait.*;
import static java.lang.Math.*;

/** Read the first crossing only after both sets of feet have arrived.
 * The original pass is still needed by spectators and by the recitals
 * in town, where the outcome is already a part of a story. */
final class ExchangeRead {
    private ExchangeRead(){}
    static final int OPEN=1<<30;
    static final int ANSWER=7<<25;
    static final int EARLY=1<<28;
    enum Turn { UNDECIDED, PRESS, COUNTER, RISE, LET_PASS, FALSE_RETURN, WRIST, RESET }
    static final Turn[] turns=Turn.values();
    static Turn turn(int code){return turns[code>>25&7];}
    record Student(int power,int rest,int nerve,int sense,int pride,int caution,int trust,
                   int practice,int last,boolean won,int hurt){}
    record Grip(double section,double height,double balance,double speed,double angle){}
    record Decision(Turn turn,boolean firstWins,boolean early){
        int apply(int code){
            boolean evenWins=firstWins==((code&16)!=0);
            return (code & ~(ANSWER|EARLY|32)) | turn.ordinal()<<25 | (early?EARLY:0) | (evenWins?32:0);
        }
    }
    static String after(Turn turn,boolean won,boolean led){
        return switch(turn){
            case PRESS->won?(led?"You let me walk you back. Try the post side.":"One step less. Your point went by."):
                (led?"I chased the shoulder. Again?":"Left foot by the post. Show me.");
            case COUNTER->won?(led?"I saw that return in your elbow.":"I waited for the second hand."):
                (led?"My back hand gave it away.":"Too wide. I'll tuck it in.");
            case RISE->won?(led?"That's low enough. Can you stand?":"When I stand, your point comes off line."):
                (led?"I felt it ride up. Let me take the low side.":"Knee's fine. Give me a breath.");
            case LET_PASS->won?(led?"I left room for the turn this time.":"Did you see me go or feel the blade go light?"):
                (led?"Felt it. By then I was facing the wall.":"One step too early. Switch?");
            case FALSE_RETURN->won?(led?"I didn't bite on the first one.":"You went for the empty sleeve."):
                (led?"I was sure I had you there.":"Did my foot move first?");
            case WRIST->won?"See that gap under the wrist?":"Here? Keep it there a moment.";
            case RESET->won?"Let's sit the next one out.":"Good. My forearm's shaking.";
            case UNDECIDED->"";
        };
    }
    static Student profile(SectMember m,SectMember other){
        var history=m.sparring();
        var friend=Life.toward(m,Life.identity(other));
        return new Student(m.power(),m.life().rest(),Life.trait(m,COURAGE),
            (Life.trait(m,DISCIPLINE)+Life.trait(m,PATIENCE)+Life.trait(m,INTELLIGENCE))/3,
            Life.trait(m,PRIDE),Life.trait(m,CAUTION),
            clamp(m.friends().affinity(other.person())+friend.trust()-friend.resentment(),-100,100),
            min(30,history.rounds()),history.lastTurn(),history.lastWinner()==m.seat(),
            round((1-m.getHealth()/max(1,m.getMaxHealth()))*100));
    }
    /** Both students make this choice. Caution changes the reserve a
     * person keeps for their walk home, even against a trusted partner. */
    static boolean accepts(Student s){
        return s.rest>=28+max(0,s.caution-55)/8 && s.hurt<=24 && s.trust>=-24;
    }
    static String decline(Student s){
        if(s.hurt>24)return "My arm still aches. Let me watch your feet instead.";
        if(s.trust< -24)return "I don't feel safe crossing blades with you. I'll practise alone.";
        return "Give me a few minutes. I can't keep my guard up.";
    }
    /** Changing initiative changes who has the first committed step.
     * Keep the lesson, power, bearing and unsigned score fields intact. */
    static int approach(int code,Student a,Student b,int first,int invited){
        if(invited==first)code|=16;
        if(invited==first+1)code&=~16;
        var front=(code&16)!=0?a:b;
        var back=front==a?b:a;
        int variation=code>>21&3;
        if(!front.won && front.practice>0 && front.sense>46){
            variation=switch(turns[front.last]){
                case PRESS,WRIST->2; // leave by the side gate
                case RISE,LET_PASS->3; // hold and catch the recovery
                default->1;
            };
        }else if(front.sense<42 && front.practice<3 || front.rest<42)variation=1;
        else if(front.pride>70 && front.nerve>back.caution && back.trust>=0)variation=0;
        return (code&~(3<<21))|(variation<<21);
    }

    private static double control(Student s,Grip g){
        double experience=min(s.practice,12)*.85;
        double grip=clamp(.58-g.section,-.36,.36)*21;
        return s.power*.51+s.rest*.10+s.sense*.16+s.nerve*.06+s.caution*.045+experience+grip
                -s.hurt*.46-g.balance*7.8-(s.won && s.pride>70?6:0);
    }
    // A delayed answer after a previous defeat can turn a familiar
    // opening. No result can be rolled again after the shared lock.
    static Decision read(Student lead,Student back,Grip a,Grip b,int line,int style,int rhythm){
        double pressure=lead.nerve*.09+lead.pride*.08+lead.power*.04+a.speed*2.3-
                back.caution*.08-balance(lead,a);
        double margin=control(lead,a)-control(back,b)+.55*(pressure-7)+rhythm;
        boolean familiar=back.practice>0 && !back.won;
        if(familiar && back.sense>39)margin-=4+min(back.practice,12)*.42;
        boolean open=b.angle*line<-.08;
        boolean late=back.sense+back.power+back.rest/2<109 || back.hurt>24;
        Turn r;
        if(!accepts(lead) || !accepts(back))
            r=Turn.RESET;
        else if(a.balance>.8 && a.speed>.48 && back.sense>42)r=Turn.LET_PASS;
        else if(b.height<1.35 || style==7 || margin<1 && pressure>9 && open)r=Turn.RISE;
        else if(late && margin>0)r=Turn.PRESS;
        else if(familiar && back.caution>52 && !late)r=Turn.FALSE_RETURN;
        else if(a.section<.52 && lead.nerve>51 && lead.sense>49 || style==2 || style==9)r=Turn.WRIST;
        else if(a.speed>.65 && pressure>9 || margin>=2 && !open)r=Turn.PRESS;
        else if(open && !late)r=Turn.LET_PASS;
        else r=margin<0?Turn.COUNTER:Turn.FALSE_RETURN;
        if(r!=Turn.RESET && back.last==r.ordinal())r=switch(r){
            case PRESS->late?Turn.LET_PASS:Turn.WRIST;
            case RISE->Turn.COUNTER;
            case COUNTER,LET_PASS->Turn.FALSE_RETURN;
            case WRIST->Turn.RISE;
            default->margin<1?Turn.COUNTER:Turn.PRESS;
        };
        // A trap only works against commitment. A restrained lead can
        // read it and decline the chase.
        margin+=switch(r){
            case PRESS->pressure*.54-3.8;
            case RISE->late?2:-4;
            case FALSE_RETURN->lead.sense>back.sense && lead.caution>52?4:-4;
            case WRIST->(lead.nerve-back.nerve)*.10;
            case COUNTER,LET_PASS->a.balance*-5.4;
            default->0;
        };
        return new Decision(r,margin>0,abs(margin)>14 || r==Turn.RESET);
    }
    private static double balance(Student s,Grip g){
        return 2*g.balance+max(0,50-s.rest)*.11+max(0,42-s.sense)*.09;
    }
    static Grip grip(FencingPass pass,int age,boolean lead,float height,SwordMesh blade){
        return grip(pass,age,lead,height,blade,FencingGround.FLAT);
    }
    static Grip grip(FencingPass pass,int age,boolean lead,float height,SwordMesh blade,FencingGround floor){
        var motion=pass.sample(age);
        var mark=motion.from().meet();
        if(mark==null)return null;
        var at=FighterRig.crossing(mark,motion,lead,height);
        var weapon=FighterRig.pose(motion,lead,height,blade,false,floor).weapon();
        var hand=weapon.getTranslation(new Vector3f());
        var d=hand.distance(at);
        var centre=weapon.transformPosition(blade.centerline(d));
        if(!centre.isFinite() || d<=4 || d>=blade.reach() || centre.distance(at)>.024F)return null;
        var previous=pass.sample(age-1);
        var then=FighterRig.pose(previous,lead,height,blade,false,floor).weapon().transformPosition(blade.centerline(d));
        then.add((previous.x(lead)-motion.x(lead))/height,0,(previous.z(lead)-motion.z(lead))/height);
        var stance=motion.start(lead).pose();
        double reach=(abs(stance.lean())*.018+abs(stance.bank())*.014+abs(stance.raised())*.08);
        return new Grip(d/blade.reach(),mark.y()/16.,reach,centre.distance(then)*height/16,
                (centre.x-hand.x)/d);
    }
    static Grip grip(SectMember m,FencingPass pass,int age,boolean lead){
        var form=DiscipleForm.of(m.person());
        var blade=SwordMesh.practice(m.school(),form.grade(m.strength()));
        return grip(pass,age,lead,m.person().height,blade,m.sparring().ground(m));
    }
    static Decision assess(SectMember m,SectMember n,FencingPass pass,int age){
        var a=grip(m,pass,age,true);
        var b=grip(n,pass,age,false);
        if(a==null || b==null)return null;
        var code=m.matchCode();
        int rhythm=floorMod(SectFriends.mix(m.matchStart()+m.campus()*53L+m.sparring().rounds()*7L),17)-8;
        return read(profile(m,n),profile(n,m),a,b,(code&64)==0?1:-1,pass.style(),rhythm);
    }
}
