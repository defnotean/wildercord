package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Temperament.Trait;
import dev.wildercord.folk.Utterance;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.FerryGrip.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.MasqueLines.*;
import static java.lang.Math.*;

/** Talk between neighbouring real performers. No audience, loaded city
 * singleton or particular stage location is required to have a life. */
public final class MasqueTalk {
    private static final Mummer TYNE=Mummer.of(-1,5), NASH=Mummer.of(-1,6);
    private static final Mummer DIO=Mummer.of(-1,7), ADA=RivetNote.ADA;
    static final int ASK=20,TRY=25;
    public static boolean voice(OathholdCitizen citizen,String key){return voice(citizen.mask(),key);}
    static boolean voice(@Nullable Mummer role,String key){
        return role==TheLittleMoon.KAVI && key.startsWith("kavi/")
            || role==TheLittleMoon.ELVA && key.startsWith("elva/")
            || role==DancersBow.REMI && key.startsWith("remi/") || role==TYNE && key.startsWith("tyne/") || role==NASH && key.startsWith("nash/")
            || role==DIO && key.startsWith("dio/") || role==ADA && key.startsWith("ada/")
            || role==RivetNote.LINN && key.startsWith("linn/");
    }
    private final OathholdCitizen actor;
    private @Nullable DogAtTheDance greeting;
    DogAtTheDance dog(){
        if(greeting==null)greeting=new DogAtTheDance(actor);
        return greeting;
    }
    private @Nullable TheLittleMoon memento;
    private @Nullable MoonRound moonRound;
    TheLittleMoon moon(){
        if(memento==null)memento=new TheLittleMoon(actor);
        return memento;
    }
    @Nullable MoonRound turn(){return moonRound;}
    void enter(MoonRound round){
        moonRound=round;
        look=actor.getYRot();
    }
    void leave(MoonRound round,long now,boolean completed){
        if(moonRound!=round)return;
        moonRound=null;
        if(CuffStep.dancers(actor.company))actor.showScale(moon().resting());
        quiet=round.resume(now,completed,actor.getUUID());
    }
    boolean paired(){return live!=null || moonRound!=null;}
    boolean ready(long now){
        return !paired() && now>=quiet && working() && actor.freeForWork() && !Utterance.speaking(actor);
    }
    private @Nullable FerryGrip grip;
    private int heard;
    private @Nullable TwoCoppers pair;
    private int copperHeard;
    private long tapping=-1;
    @Nullable TwoCoppers coppers(){return pair;}
    int echo(){return copperHeard;}
    private long quiet,previous=Long.MIN_VALUE;
    private @Nullable Turn live;
    private float look;
    MasqueTalk(OathholdCitizen actor){this.actor=actor;}
    @Nullable FerryGrip grip(){return grip;}
    @Nullable MasqueLines lines(){return live==null?null:live.lines;}
    int beat(){return live==null?0:live.beat;}
    boolean conversing(){return moonRound!=null && moonRound.speaking() || live!=null && !live.paused || greeting!=null && greeting.posing();}
    private static final class Turn {
        final UUID left,right;
        final MasqueLines lines;
        long next,checked;
        int beat;
        boolean spoken,paused,started;
        Turn(UUID left,UUID right,MasqueLines lines,long now){
            this.left=left;this.right=right;this.lines=lines;
            next=now+9;checked=now;
        }
    }
    void load(ValueInput in){
        if(TheLittleMoon.cast(actor.company))moon().load(in);
        previous=in.getLongOr("LastRefrain",Long.MIN_VALUE);
        quiet=in.getLongOr("BetweenVerses",0);
        if(actor.company==TYNE)in.read("FerryGrip",FerryGrip.CODEC).filter(FerryGrip::valid).ifPresent(this::wrap);
        if(actor.company==DIO)in.read("TwoCoppers",TwoCoppers.CODEC).filter(TwoCoppers::valid).ifPresent(this::hang);
        if(actor.company==ADA)copperHeard=clamp(in.getIntOr("HeardCoppers",0),0,3);
        if(actor.company==NASH)heard=clamp(in.getIntOr("SawFerryGrip",0),0,2);
    }
    void save(ValueOutput out){
        if(memento!=null)memento.save(out);
        if(previous!=Long.MIN_VALUE)out.putLong("LastRefrain",previous);
        if(quiet>actor.level().getGameTime())out.putLong("BetweenVerses",quiet);
        if(grip!=null && actor.company==TYNE)out.store("FerryGrip",FerryGrip.CODEC,grip);
        if(pair!=null && actor.company==DIO)out.store("TwoCoppers",TwoCoppers.CODEC,pair);
        if(copperHeard>0 && actor.company==ADA)out.putInt("HeardCoppers",copperHeard);
        if(heard>0 && actor.company==NASH)out.putInt("SawFerryGrip",heard);
    }
    private void wrap(FerryGrip next){grip=next;actor.masqueWrap(next.braid());}
    private void hang(TwoCoppers next){
        pair=next;
        actor.chime(next.tie(),tapping);
    }
    private void knock(long now){
        tapping=now+7;
        actor.chime(pair==null?TwoCoppers.LOOSE:pair.tie(),tapping);
    }
    private void stopKnock(){
        if(tapping<0)return;
        tapping=-1;
        actor.chime(pair==null?TwoCoppers.LOOSE:pair.tie(),-1);
    }
    private long day(){return floorDiv(actor.level().getOverworldClockTime(),CityHours.DAY);}
    boolean working(){
        return actor.company!=null && actor.day().road()==0 && actor.day().goal()==CityHours.Task.DUTY
            && !actor.calledOut() && !actor.isInvisible() && Knock.peaceful(actor)
            && actor.position().distanceToSqr(Vec3.atBottomCenterOf(actor.workplace()))<=22;
    }
    static boolean close(boolean choir,boolean start,double distance,double rise){
        double r=start?(choir?6.46:4.45):6.94;
        return abs(rise)<=1.18 && distance<=r*r;
    }
    boolean together(OathholdCitizen right,boolean start){
        var a=actor.company;
        var b=right.company;
        if(a==null || b==null || a.side()!=b.side() || a.place()+1!=b.place()
                || !close(a.choir(),start,actor.distanceToSqr(right),actor.getY()-right.getY()))return false;
        return actor.workplace().offset(b.home().lx()-a.home().lx(),0,0).equals(right.workplace())
            && right.day().stage().working() && actor.hasLineOfSight(right) && right.hasLineOfSight(actor);
    }
    static @Nullable MasqueLines choose(Mummer part,@Nullable FerryGrip grip,UUID other,long date,long last){
        if(part.place()==Mummer.SIZE-1)return null;
        if(part==TYNE){
            if(grip==null)return NAIL;
            if(grip.nextShift(other,date))return TRIAL;
        }
        // Once a pair has finished its everyday story, leave at least a
        // full day between tellings. Interruptions do not consume it.
        return last==Long.MIN_VALUE || date>last+1?between(part):null;
    }
    void tick(ServerLevel level){
        Utterance.tick(actor);
        var role=actor.company;
        long now=level.getGameTime();
        if(tapping>=0 && (now>tapping+27 || now<tapping-7))stopKnock();
        if(role==TheLittleMoon.ELVA)moon().settle();
        if(moonRound!=null){moonRound.advance(level,actor,now);return;}
        if(role==TheLittleMoon.KAVI && live==null)return;
        if(role==TheLittleMoon.ELVA && live==null){
            MoonRound.seek(level,actor,now);
            var current=moon().scale();
            if(moonRound!=null || current==null || !current.shown())return;
        }
        if(live!=null){
            if(live.left.equals(actor.getUUID()))advance(level,now,live);
            else if(now-live.checked>3 || now<live.checked)end(now,live,false);
            return;
        }
        if(role==DancersBow.REMI && dog().tick(level,now))return;
        if(role==null || role.place()==Mummer.SIZE-1 || now<quiet)return;
        int seed=actor.getUUID().hashCode();
        // Other pairs have a personal lead-in. A torn glove needs a
        // quicker answer than a joke, particularly after returning to work.
        boolean testing=role==DIO && pair!=null && !pair.played() && day()>pair.day();
        boolean urgent=role==TYNE && (grip==null || !grip.tried() && day()>grip.opened()) || testing;
        if(role==DIO && pair!=null && !testing)return;
        if(actor.tickCount<(urgent?22:125+floorMod(seed,654))
                || floorMod(now+seed,urgent?13:47)!=0 || !working() || !actor.freeForWork())return;
        if(!urgent && previous!=Long.MIN_VALUE && day()<=previous+1)return;
        var neighbour=Mummer.of(role.side(),role.place()+1);
        OathholdCitizen right=null;
        // Space the conversations as well as the speakers. One local
        // query per opportunity, never a scan of offscreen residents.
        for(var c:level.getEntitiesOfClass(OathholdCitizen.class,actor.getBoundingBox().inflate(19,2,19),
                p->p!=actor && p.company!=null)){
            if(c.day().stage().paired())return;
            // Let the two owners start their story before putting
            // either of them into another neighbour's conversation.
            if(neighbour==TheLittleMoon.KAVI && c.company==TheLittleMoon.ELVA
                    && c.day().stage().moon().scale()==null && c.day().stage().ready(now)
                    && actor.tickCount<590)return;
            if(c.company==neighbour && c.freeForWork() && c.day().stage().quiet<=now
                    && (neighbour!=DancersBow.REMI || !c.day().stage().dog().busy() && !Utterance.speaking(c))
                    && together(c,true))right=c;
        }
        if(right==null)return;
        var words=choose(role,grip,right.getUUID(),day(),previous);
        if(testing){
            if(!pair.tomorrow(right.getUUID(),day()))return;
            hang(pair.ready(right.getUUID(),day(),Life.trait(actor,Trait.PATIENCE),Life.trait(actor,Trait.PLAYFULNESS)));
            words=pair.tie()==TwoCoppers.LATCH?HARBOUR:STEPS;
        }
        if(words==null)return;
        if(words==TRIAL)wrap(grip.prepare(right.getUUID(),day()));
        live=new Turn(actor.getUUID(),right.getUUID(),words,now);
        right.day().stage().live=live;
        if(role==DIO){
            // Hear both pieces before anyone answers.
            knock(now);
            live.next=tapping+CopperSwing.gap(actor.poleState())+9;
        }
        advance(level,now,live);
    }
    private void advance(ServerLevel level,long now,Turn turn){
        if(!(level.getEntity(turn.right) instanceof OathholdCitizen right) || right.day().stage().live!=turn){
            end(now,turn,false);return;
        }
        var other=right.day().stage();
        boolean available=actor.freeForWork() && right.freeForWork();
        if(now<turn.checked || now-turn.checked>3 || !working() || !together(right,false)
                || turn.lines==TRIAL && !grip.nextShift(right.getUUID(),day())
                || (turn.lines==HARBOUR || turn.lines==STEPS) &&
                    (pair==null || !pair.tomorrow(right.getUUID(),day()))){
            end(now,turn,false);other.end(now,turn,false);return;
        }
        turn.checked=now;
        aim(right);other.aim(actor);
        if(!available){
            if(!turn.paused){
                // Someone joined. Leave room for a question, then
                // resume the very line they interrupted.
                hush(right,turn);
                stopKnock();
                if(turn.beat>0 && now<turn.next-9)turn.beat--;
                turn.paused=true;turn.next=now+240;
            }else if(now>=turn.next){
                end(now,turn,false);other.end(now,turn,false);
            }
            return;
        }
        if(turn.paused){
            turn.paused=false;turn.next=now+18;
            if(actor.company==DIO && turn.beat==0){
                knock(now);
                turn.next=tapping+CopperSwing.gap(actor.poleState())+9;
            }
        }
        if(now<turn.next)return;
        if(turn.beat==4){
            if(turn.lines==NAIL)agree(right);
            if(turn.lines==COPPERS)share(right);
            if(turn.lines==HARBOUR || turn.lines==STEPS){
                hang(pair.play(right.getUUID(),day()));
                other.copperHeard=1+pair.tie();
                String what=turn.lines==HARBOUR?"holding our breath on the harbour wall":"the shoes she wore to bed";
                Life.remember(actor,right,SHARED,what);
                Life.remember(right,actor,SHARED,what);
            }
            if(turn.lines==TRIAL){
                wrap(grip.test(right.getUUID(),day()));
                other.heard=2;
                Life.remember(actor,right,REPAIR,"Nash let go of the mended ferry pole");
                Life.remember(right,actor,HELP,"Tyne took the full weight of the dragon");
            }
            if(turn.lines!=NAIL && turn.lines!=TRIAL)previous=day();
            end(now,turn,true);other.end(now,turn,true);
            return;
        }
        boolean left=turn.lines.startsLeft(turn.beat);
        var speaker=left?actor:right;
        var listener=left?right:actor;
        String key=turn.lines.key(turn.beat), words=turn.lines.words(turn.beat++);
        turn.started=true;
        int speech=key==null?0:Utterance.begin(speaker,listener,null,key,Utterance.STREET);
        turn.spoken=speech>0;
        if(!turn.spoken){
            for(var p:level.players())if(!p.isSpectator() && !speaker.isInvisibleTo(p)
                    && p.distanceToSqr(speaker)<=121 && p.hasLineOfSight(speaker)
                    && !Utterance.listening(p) && !FolkTalk.inConversation(p))
                Aside.to(p,speaker,speaker.company.title(),words,false);
            speech=clamp(20+words.length(),55,156);
        }
        turn.next=now+speech+9;
    }
    private void agree(OathholdCitizen right){
        if(grip!=null)return;
        wrap(FerryGrip.snag(right.getUUID(),day()));
        right.day().stage().heard=1;
        Life.remember(actor,right,SHARED,"keeping the ferry nail in the pole");
        Life.remember(right,actor,CONFIDENCE,"six people on the old ferry rope");
    }
    void aim(OathholdCitizen target){
        look=(float)toDegrees(atan2(actor.getX()-target.getX(),target.getZ()-actor.getZ()));
    }
    static float partner(float dance,float target){
        // Retain a little of the running turn. A dancer on the far
        // side cannot answer a neighbour directly behind their back.
        return target+19F*(float)sin(toRadians(dance-target));
    }
    Vec3 danceSpot(Vec3 foot,Vec3 target){
        return moonRound!=null && moonRound.meeting(actor.company)?CuffStep.stop(foot,actor.company):target;
    }
    float bearing(float dance){
        if(moonRound!=null){
            var directed=moonRound.turn(actor,actor.level().getGameTime());
            if(!Float.isNaN(directed))return directed;
        }
        float goal=!paired() || actor.company.choir()?dance:partner(dance,look);
        float current=actor.getYRot();
        return current+clamp(.318F*Mth.wrapDegrees(goal-current),-11F,11F);
    }
    float glance(float yaw){
        if(moonRound!=null && moonRound.spinning())return yaw;
        float turn=!paired()?0:clamp(Mth.wrapDegrees(look-yaw),-48,48);
        return Mth.rotLerp(.24F,actor.getYHeadRot(),yaw+turn);
    }
    private void hush(OathholdCitizen right,Turn turn){
        if(turn.spoken && turn.beat>0)Utterance.stopStreet(turn.lines.startsLeft(turn.beat-1)?actor:right);
        turn.spoken=false;
    }
    private void end(long now,Turn turn,boolean completed){
        if(!completed && turn.spoken && turn.beat>0 &&
                turn.lines.startsLeft(turn.beat-1)==turn.left.equals(actor.getUUID()))Utterance.stopStreet(actor);
        if(!completed)stopKnock();
        live=null;
        quiet=now+(completed?910+floorMod(actor.getUUID().hashCode(),247):119);
    }

    private void share(OathholdCitizen ada){
        if(pair!=null)return;
        hang(TwoCoppers.remember(ada.getUUID(),day()));
        ada.day().stage().copperHeard=1;
        Life.remember(actor,ada,SHARED,"the morning the boats came home");
        Life.remember(ada,actor,CONFIDENCE,"the sound his niece wanted to keep");
    }
    private boolean ringing(){return live!=null && live.lines==COPPERS && live.started;}
    private boolean snagged(){return live!=null && live.lines==NAIL && live.started;}
    long context(){
        if(actor.company==DancersBow.REMI)return dog().context()*2+(moon().lesson()?1:0);
        if(actor.company==TheLittleMoon.KAVI || actor.company==TheLittleMoon.ELVA)return moon().context();
        if(actor.company==DIO)return pair!=null?10+pair.tie()+(pair.played()?4:0):ringing()?9:0;
        if(actor.company==ADA)return copperHeard>0?copperHeard:ringing()?4:0;
        if(actor.company==NASH)return heard>0?heard:snagged()?3:0;
        return grip!=null?2+grip.braid()+(grip.tried()?4:0):snagged()?1:0;
    }
    Page invite(Page greeting){
        if(context()==0 || TheLittleMoon.cast(actor.company))return greeting;
        var choices=new ArrayList<>(greeting.menu());
        String words=actor.company==NASH?"How’s Tyne’s hand?":grip!=null && grip.braid()!=BARE?
            "How did the grip turn out?":"Can I ask about your glove?";
        if(actor.company==DIO || actor.company==ADA){
            words=actor.company==ADA?"What did you hear in the coins?":
                pair!=null && pair.tie()!=TwoCoppers.LOOSE?"How do the coins sound now?":"Can I listen to the coins?";
            choices.add(ask(words,TRY));
        }else choices.add(ask(words,ASK));
        return new Page(greeting.words(),java.util.List.copyOf(choices),greeting.remember());
    }
    private boolean join(){
        if(grip!=null)return true;
        if(!snagged() || !(actor.level() instanceof ServerLevel l)
                || !(l.getEntity(live.right) instanceof OathholdCitizen nash) || !together(nash,false)
                || nash.day().stage().live!=live || !nash.freeForWork())return false;
        // A direct question can replace the remaining public lines. Both
        // performers must still be here to agree on trying a wrap.
        var turn=live;
        hush(nash,turn);
        agree(nash);
        end(l.getGameTime(),turn,true);nash.day().stage().end(l.getGameTime(),turn,true);
        return true;
    }
    Page answer(ServerPlayer p,int route){
        if(!working() || !Knock.peaceful(p) || p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))
            return next("Another time. I need to find my place.",0);
        if(actor.company==DIO || actor.company==ADA)return coins(p,route);
        if(actor.company==NASH)return next(heard==2?
            "She took the full weight on that turn. Didn’t flinch. She kept the nail, too.":
            "Old iron’s gone through her glove. Ask Tyne before you try to help. That pole’s hers.",1);
        if(actor.company!=TYNE || !join())return next("Let me get round this bend. I need to catch up with Nash.",0);
        if(grip.braid()!=BARE)return next(grip.answer(p.getUUID()),1);
        if(route==ASK)return new Page(Component.literal(
            "That nail held the ferry rope. Six of us clung to it. I need to feel it under my thumb, but I’m through my last glove. How would you wrap it?"),1,
            ask("Tie on one plain string.",ASK+STRING),
            ask("Fold over your old cuff.",ASK+CUFF),
            ask("You and Nash decide.",0));
        int method=route-ASK;
        var fixed=grip.help(p.getUUID(),method);
        if(fixed==grip)return next(grip.answer(p.getUUID()),0);
        if(method==STRING && !giveString(p))return next(
            "I could use one plain string. Bring it in your pack. Keep anything you’ve put work into.",0);
        wrap(fixed);
        Life.remember(actor,Life.identity(p),method==STRING?GIFT:HELP,
            method==STRING?"string for the ferry nail":"folding my old cuff over the ferry nail",null,method==STRING?1:0);
        Life.remember(p,actor,HELP,"a wrap for Tyne’s pole");
        return next(grip.answer(p.getUUID()),1);
    }
    private Page coins(ServerPlayer p,int route){
        if(actor.company==ADA)return next(switch(copperHeard){
            case 2->"He left a space in the middle. I could almost feel the stones of that wall under my feet.";
            case 3->"I did a terrible thing. I laughed about her clogs. Turns out she went to bed in them so she'd be first down to the boats.";
            default->"Stand near his pole when we turn. Listen for the little click after the first knock.";
        },0);
        if(pair==null && route==TRY && ringing() && actor.level() instanceof ServerLevel level
                && level.getEntity(live.right) instanceof OathholdCitizen ada && together(ada,false)
                && ada.freeForWork() && ada.day().stage().live==live){
            var exchange=live;
            hush(ada,exchange);
            stopKnock();
            share(ada);
            end(level.getGameTime(),exchange,true);
            ada.day().stage().end(level.getGameTime(),exchange,true);
        }
        if(pair==null || route<TRY || route>TRY+TwoCoppers.SHOES)
            return next("Give me a moment. We're coming round the bend.",0);
        if(route==TRY && tapping<0 && live==null)knock(actor.level().getGameTime());
        if(pair.tie()!=TwoCoppers.LOOSE)return next(pair.result(p.getUUID()),0);
        if(route==TRY)return new Page(Component.literal(
            "My niece had just turned six when the boats came home. She wants to hear that morning again. Two old coins and a bit of cord. What would you try?"),0,
            ask("Leave a breath between them. Like the chain and latch.",TRY+TwoCoppers.LATCH),
            ask("Two quick taps. Like feet running to the boats.",TRY+TwoCoppers.SHOES),
            ask("I'll leave it to you and Ada.",0));
        var tied=pair.suggest(p.getUUID(),route-TRY);
        if(tied==pair)return next(pair.result(p.getUUID()),0);
        stopKnock();
        hang(tied);
        String memory=tied.tie()==TwoCoppers.LATCH?"a pause between the chain and latch":"two quick steps to the boats";
        Life.remember(actor,p,HELP,memory);
        Life.remember(p,actor,SHARED,memory);
        return next(tied.result(p.getUUID()),0);
    }
    private static boolean giveString(ServerPlayer p){
        var bag=p.getInventory();
        var sample=new ItemStack(Items.STRING);
        for(int i=0;i<36;i++){
            var item=bag.getItem(i);
            if(item.isEmpty() || !ItemStack.isSameItemSameComponents(item,sample))continue;
            item.shrink(1);bag.setChanged();return true;
        }
        return false;
    }
}
