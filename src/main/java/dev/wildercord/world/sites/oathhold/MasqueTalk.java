package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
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
    static final int ASK=20;
    public static boolean voice(OathholdCitizen citizen,String key){return voice(citizen.mask(),key);}
    static boolean voice(@Nullable Mummer role,String key){
        return role==TYNE && key.startsWith("tyne/") || role==NASH && key.startsWith("nash/");
    }
    private final OathholdCitizen actor;
    private @Nullable FerryGrip grip;
    private int heard;
    private long quiet,previous=Long.MIN_VALUE;
    private @Nullable Turn live;
    private float look;
    MasqueTalk(OathholdCitizen actor){this.actor=actor;}
    @Nullable FerryGrip grip(){return grip;}
    @Nullable MasqueLines lines(){return live==null?null:live.lines;}
    int beat(){return live==null?0:live.beat;}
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
        previous=in.getLongOr("LastRefrain",Long.MIN_VALUE);
        quiet=in.getLongOr("BetweenVerses",0);
        if(actor.company==TYNE)in.read("FerryGrip",FerryGrip.CODEC).filter(FerryGrip::valid).ifPresent(this::wrap);
        if(actor.company==NASH)heard=clamp(in.getIntOr("SawFerryGrip",0),0,2);
    }
    void save(ValueOutput out){
        if(previous!=Long.MIN_VALUE)out.putLong("LastRefrain",previous);
        if(quiet>actor.level().getGameTime())out.putLong("BetweenVerses",quiet);
        if(grip!=null && actor.company==TYNE)out.store("FerryGrip",FerryGrip.CODEC,grip);
        if(heard>0 && actor.company==NASH)out.putInt("SawFerryGrip",heard);
    }
    private void wrap(FerryGrip next){grip=next;actor.masqueWrap(next.braid());}
    private long day(){return floorDiv(actor.level().getOverworldClockTime(),CityHours.DAY);}
    private boolean working(){
        return actor.company!=null && actor.day().road()==0 && actor.day().goal()==CityHours.Task.DUTY
            && !actor.calledOut() && !actor.isInvisible() && Knock.peaceful(actor)
            && actor.position().distanceToSqr(Vec3.atBottomCenterOf(actor.workplace()))<=22;
    }
    static boolean close(boolean choir,boolean start,double distance,double rise){
        double r=start?(choir?6.46:4.45):6.94;
        return abs(rise)<=1.18 && distance<=r*r;
    }
    private boolean together(OathholdCitizen right,boolean start){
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
        if(live!=null){
            if(live.left.equals(actor.getUUID()))advance(level,now,live);
            else if(now-live.checked>3 || now<live.checked)end(now,live,false);
            return;
        }
        if(role==null || role.place()==Mummer.SIZE-1 || now<quiet)return;
        int seed=actor.getUUID().hashCode();
        // Other pairs have a personal lead-in. A torn glove needs a
        // quicker answer than a joke, particularly after returning to work.
        boolean urgent=role==TYNE && (grip==null || !grip.tried() && day()>grip.opened());
        if(actor.tickCount<(urgent?22:125+floorMod(seed,654))
                || floorMod(now+seed,urgent?13:47)!=0 || !working() || !actor.freeForWork())return;
        if(!urgent && previous!=Long.MIN_VALUE && day()<=previous+1)return;
        var neighbour=Mummer.of(role.side(),role.place()+1);
        OathholdCitizen right=null;
        // Space the conversations as well as the speakers. One local
        // query per opportunity, never a scan of offscreen residents.
        for(var c:level.getEntitiesOfClass(OathholdCitizen.class,actor.getBoundingBox().inflate(19,2,19),
                p->p!=actor && p.company!=null)){
            if(c.day().stage().live!=null)return;
            if(c.company==neighbour && c.freeForWork() && c.day().stage().quiet<=now && together(c,true))right=c;
        }
        if(right==null)return;
        var words=choose(role,grip,right.getUUID(),day(),previous);
        if(words==null)return;
        if(words==TRIAL)wrap(grip.prepare(right.getUUID(),day()));
        live=new Turn(actor.getUUID(),right.getUUID(),words,now);
        right.day().stage().live=live;
        advance(level,now,live);
    }
    private void advance(ServerLevel level,long now,Turn turn){
        if(!(level.getEntity(turn.right) instanceof OathholdCitizen right) || right.day().stage().live!=turn){
            end(now,turn,false);return;
        }
        var other=right.day().stage();
        boolean available=actor.freeForWork() && right.freeForWork();
        if(now<turn.checked || now-turn.checked>3 || !working() || !together(right,false)
                || turn.lines==TRIAL && !grip.nextShift(right.getUUID(),day())){
            end(now,turn,false);other.end(now,turn,false);return;
        }
        turn.checked=now;
        aim(right);other.aim(actor);
        if(!available){
            if(!turn.paused){
                // Someone joined. Leave room for a question, then
                // resume the very line they interrupted.
                hush(right,turn);
                if(turn.beat>0 && now<turn.next-9)turn.beat--;
                turn.paused=true;turn.next=now+240;
            }else if(now>=turn.next){
                end(now,turn,false);other.end(now,turn,false);
            }
            return;
        }
        if(turn.paused){turn.paused=false;turn.next=now+18;}
        if(now<turn.next)return;
        if(turn.beat==4){
            if(turn.lines==NAIL)agree(right);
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
    private void aim(OathholdCitizen target){
        look=(float)toDegrees(atan2(actor.getX()-target.getX(),target.getZ()-actor.getZ()));
    }
    static float partner(float dance,float target){
        // Retain a little of the running turn. A dancer on the far
        // side cannot answer a neighbour directly behind their back.
        return target+19F*(float)sin(toRadians(dance-target));
    }
    float bearing(float dance){
        float goal=live==null || actor.company.choir()?dance:partner(dance,look);
        float current=actor.getYRot();
        return current+clamp(.318F*Mth.wrapDegrees(goal-current),-11F,11F);
    }
    float glance(float yaw){
        float turn=live==null?0:clamp(Mth.wrapDegrees(look-yaw),-48,48);
        return Mth.rotLerp(.24F,actor.getYHeadRot(),yaw+turn);
    }
    private void hush(OathholdCitizen right,Turn turn){
        if(turn.spoken && turn.beat>0)Utterance.stop(turn.lines.startsLeft(turn.beat-1)?actor:right);
        turn.spoken=false;
    }
    private void end(long now,Turn turn,boolean completed){
        if(!completed && turn.spoken && turn.beat>0 &&
                turn.lines.startsLeft(turn.beat-1)==turn.left.equals(actor.getUUID()))Utterance.stop(actor);
        live=null;
        quiet=now+(completed?910+floorMod(actor.getUUID().hashCode(),247):119);
    }

    private boolean snagged(){return live!=null && live.lines==NAIL && live.started;}
    long context(){
        if(actor.company==NASH)return heard>0?heard:snagged()?3:0;
        return grip!=null?2+grip.braid()+(grip.tried()?4:0):snagged()?1:0;
    }
    Page invite(Page greeting){
        if(context()==0)return greeting;
        var choices=new ArrayList<>(greeting.menu());
        String words=actor.company==NASH?"How’s Tyne’s hand?":grip!=null && grip.braid()!=BARE?
            "How did the grip turn out?":"Can I ask about your glove?";
        choices.add(ask(words,ASK));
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
