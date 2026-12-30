package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.ProofBook.*;
import static dev.wildercord.world.sites.oathhold.ProofPulse.*;
import static dev.wildercord.world.sites.oathhold.ProofSheet.*;
import static dev.wildercord.world.sites.oathhold.ProofStory.Line;

/** The three workers already come together on their rounds. Start
 * only there, never summon a missing worker. In particular, nobody
 * covers for a guard called away on an alarm. */
final class ProofCircle {
    private static final Line[] EARLY={Line.FOUND,Line.PURPOSE,Line.STAKE,Line.QUESTION};
    private static final Line[] SOUTH={Line.REQUEST,Line.DOUBT,Line.TEST};
    private final ServerLevel level;
    private final GuildSquare square;
    private final OathholdCitizen[] group;
    private final Vec3[] posts;
    private final ProofVoice voice=new ProofVoice();
    private final int act;
    private final long began;
    private GuestTurn seat;
    private @Nullable ProofSheet page;
    private long previous=-1,next,waitUntil,work=-1;
    private int turn,closing;
    private boolean struck;

    private ProofCircle(ServerLevel level,OathholdCitizen[] actors,@Nullable ProofSheet held){
        this.level=level;group=actors;
        square=actors[0].guildHand().square();
        posts=new Vec3[]{actors[0].position(),actors[1].position(),actors[2].position()};
        page=held;
        act=held==null || held.stage()==AGREED?DRAW:held.stage()==LODGED?MAKE:TEACH;
        began=level.getGameTime();next=began+11;
        seat=GuestTurn.free(actors[0].getRandom().nextLong()|1);
        for(var a:actors){join(a,this);a.verse(cue(began,WAIT,25,pattern()));}
    }
    private int pattern(){return page==null?0:page.pattern();}
    private long clock(){return level.getOverworldClockTime();}
    private long day(){return ProofStreet.day(clock());}
    private long now(){return level.getGameTime();}

    static boolean tryStart(ServerLevel level,OathholdCitizen lead,GuildHand f,long tick){
        var g=f.square();
        double at=f.local(tick);
        if(at<.323 || at>.397 || !free(lead) || rests(lead,tick) || Utterance.speaking(lead)
            || !ProofStreet.shift(g,level.getOverworldClockTime(),false))return false;
        var own=sheet(lead);
        boolean south=f.duty()==0;
        if(south && own!=null || !south && own!=null && own.stage()!=AGREED && own.stage()!=SIGNED)return false;
        var core=ProofStreet.centre(f,lead.workplace());
        if(lead.distanceToSqr(Vec3.atBottomCenterOf(core).add(0,0,f.side()*14.657))>.293)return false;
        int worker=south?2:4;
        var arms=new OathholdCitizen[]{lead,null,null};
        var nearby=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(lead.blockPosition()).inflate(4.2,1,4.2));
        for(var member:nearby){
            var q=member.guildHand();
            if(q==null || q.square()!=g || q.duty()<worker || q.duty()>worker+1 ||
                !ProofStreet.post(q,core).equals(member.workplace()))continue;
            int i=q.duty()-worker+1;
            if(arms[i]!=null || busy(member) || !free(member) || Utterance.speaking(member)
                || member.distanceToSqr(lead)>14.44 || !member.hasLineOfSight(lead)
                || !lead.hasLineOfSight(member) || point(member)!=0)return false;
            arms[i]=member;
        }
        if(arms[1]==null || arms[2]==null || !arms[1].hasLineOfSight(arms[2]) ||
            !arms[2].hasLineOfSight(arms[1]))return false;
        var held=sheet(arms[1]);var other=sheet(arms[2]);
        long day=ProofStreet.day(level.getOverworldClockTime());
        if(held!=null && (held.due()>day || !held.owns(arms[1].guildHand(),arms[1].getUUID())))return false;
        if(south){
            if(held==null || held.stage()!=LODGED || other!=null)return false;
        }else if(held==null){
            if(own!=null || other!=null || guest(arms[1])!=null)return false;
        }else if((held.stage()!=AGREED && held.stage()!=HOME) || own==null || !own.equals(other)
            || !held.same(own) || !held.owns(f,lead.getUUID()) || !held.owns(arms[2].guildHand(),arms[2].getUUID())
            || own.stage()!=(held.stage()==AGREED?AGREED:SIGNED))return false;
        return new ProofCircle(level,arms,held).tick(lead,tick);
    }
    private boolean present(){
        for(int i=0;i<group.length;i++){
            var a=group[i];
            if(!free(a) || a.level()!=level || gathered(a)!=this || a.guildHand()==null ||
                a.guildHand().square()!=square || a.position().distanceToSqr(posts[i])>.061)return false;
        }
        return true;
    }
    private boolean visible(){
        for(var a:group)for(var b:group)if(a!=b && !a.hasLineOfSight(b))return false;
        return true;
    }
    boolean end(){
        voice.stop();
        for(var a:group)if(gathered(a)==this){
            join(a,null);
            a.verse(-1);
        }
        seat=seat.release();
        return false;
    }
    long context(){return seat.version();}
    int line(){return turn;}
    int action(){return act;}
    boolean debating(){return page==null;}
    boolean ready(){return debating() && waitUntil>0 && waitUntil>now();}
    boolean holds(OathholdCitizen a,ServerPlayer p){return seat.holds(p.getUUID(),a.getUUID(),now());}
    void leave(OathholdCitizen a,ServerPlayer p){
        if(seat.player().equals(p.getUUID()) && seat.speaker().equals(a.getUUID()))seat=seat.release();
    }
    private boolean near(ServerPlayer p){
        for(var a:group)if(!ProofInvite.close(a,p))return false;
        return true;
    }
    boolean enter(OathholdCitizen a,ServerPlayer p){
        if(!ready() || !seat.empty() || gathered(a)!=this || !present() || !near(p))return false;
        for(var person:group){
            var feeling=Life.toward(person,p.getUUID());
            if(feeling.trust()<-7 || feeling.fear()>=10 || feeling.resentment()>=14)return false;
        }
        seat=seat.ask(p.getUUID(),a.getUUID(),now(),began+1410);
        if(!holds(a,p))return false;
        waitUntil=Math.max(waitUntil,seat.expires()+8);
        return true;
    }
    boolean propose(OathholdCitizen a,ServerPlayer p,int pattern){
        if(!holds(a,p) || pattern<0 || pattern>SECOND || !near(p))return false;
        seat=seat.quote(p.getUUID(),a.getUUID(),pattern,now());
        return true;
    }
    private int preference(){
        var tie=Life.toward(group[0],group[1].getUUID());
        return decide(Life.trait(group[0],AMBITION),Life.trait(group[2],PATIENCE),
            Life.trait(group[1],CURIOSITY),tie.trust()-tie.resentment(),level.isRainingAt(group[1].blockPosition()));
    }
    private void remember(ProofSheet value){
        page=value;
        for(var a:group)save(a,value);
    }
    boolean accept(@Nullable OathholdCitizen a,@Nullable ServerPlayer p,int pattern,boolean walk){
        if(!debating() || waitUntil==0 || !present() || !visible() || guest(group[1])!=null)return false;
        if(p==null){
            if(a!=null || walk || !seat.empty() || now()<waitUntil)return false;
            pattern=preference();
        }else if(a==null || gathered(a)!=this || !ready() || !near(p)
            || !seat.accepts(p.getUUID(),a.getUUID(),pattern,context(),now()))return false;
        var plan=ProofSheet.agree(square.number(),group[0].getUUID(),group[1].getUUID(),group[2].getUUID(),pattern,day());
        if(!plan.valid())return false;
        remember(plan);
        Life.remember(group[1],group[0],PROMISE,plan.subject());
        Life.remember(group[0],group[2],pattern==FIRST?SHARED:TRAINED,plan.subject());
        if(p!=null){
            var invitation=new ProofPromise(p.getUUID(),ProofPromise.HELPED,day()+1,0,false);
            note(group[1],walk?invitation.promise(day()+1):invitation);
            Life.remember(group[0],p,HELP,plan.subject());
            Life.remember(group[1],p,walk?PROMISE:HELP,plan.subject());
            if(walk)Life.remember(p,group[1],PROMISE,plan.subject());
        }
        seat=seat.release();waitUntil=0;turn=0;next=now()+16;
        return true;
    }
    private void aim(OathholdCitizen a){
        var focus=voice.actor();
        if(focus==null || focus==a)focus=group[a==group[0]?1:0];
        var target=focus.getEyePosition();
        var visitor=seat.empty()?null:level.getServer().getPlayerList().getPlayer(seat.player());
        if(visitor!=null)target=visitor.getEyePosition();
        if(work>=0 && a!=group[0])target=target.add(0,-.39,0);
        NavePath.hold(a);a.atLamp(true);
        NavePath.look(a,target);a.getLookControl().setLookAt(target.x,target.y,target.z,26,19);
    }
    private void say(Line part){
        var who=part.role(square);
        int i=group[0].guildHand()==who?0:group[1].guildHand()==who?1:2;
        next=voice.say(level,part,group[i],group[i==0?1:0],group[i==2?1:2],pattern());
        turn++;
    }
    private boolean plan(long t){
        if(turn<EARLY.length){say(EARLY[turn]);return true;}
        if(waitUntil==0){
            waitUntil=t+237;
            for(var a:group)a.verse(cue(t,WAIT,481,0));
        }
        return t<waitUntil || accept(null,null,0,false);
    }
    private boolean strike(){
        var draw=page;
        if(draw==null || !visible())return false;
        var after=switch(act){
            case DRAW->draw.sign(day());
            case MAKE->draw.tryOut(day(),group[0].getUUID(),group[2].getUUID());
            default->draw.teach(day());
        };
        if(after==draw)return false;
        remember(after);
        if(act==DRAW){
            var invite=guest(group[1]);
            if(invite!=null && invite.state()==ProofPromise.EXPECTED && invite.appointment()!=after.due())
                note(group[1],new ProofPromise(invite.guest(),ProofPromise.EXPECTED,after.due(),0,false));
        }
        Life.remember(group[0],group[1],act==TEACH?FIRST_SUCCESS:SHARED,after.subject());
        Life.remember(group[1],group[0],act==DRAW?HELP:KEPT,after.subject());
        Life.remember(group[2],group[0],act==TEACH?TRAINED:SHARED,after.subject());
        ProofVoice.touch(level,group[0].getEyePosition().add(0,-.37,0),act==MAKE);
        struck=true;return true;
    }
    private boolean action(long t){
        if(work<0 && !struck){
            if(act==DRAW && turn==0){say(pattern()==FIRST?Line.PLAN_A:Line.PLAN_B);return true;}
            if(act==MAKE && turn<SOUTH.length){say(SOUTH[turn]);return true;}
            work=t;
            for(var a:group)a.verse(cue(t,a==group[0]?act:LISTEN,SPAN,pattern()));
            return true;
        }
        if(work>=0){
            if(t-work>=CONTACT && !struck && !strike())return false;
            if(t-work<SPAN)return true;
            work=-1;
        }
        if(closing++==0){
            say(switch(act){
                case DRAW->Line.LEAVE;
                case MAKE->pattern()==FIRST?Line.RESULT_A:Line.RESULT_B;
                default->pattern()==FIRST?Line.SHOW_A:Line.SHOW_B;
            });
            return true;
        }
        if(act==TEACH && closing<=3){say(closing==2?Line.LAST:Line.FINISH);return true;}
        return false;
    }
    boolean tick(OathholdCitizen a,long t){
        if(previous!=t){
            previous=t;
            if(t<began || t-began>2165 || !present() || t%9==0 && !visible())return end();
            if(!seat.empty()){
                var p=level.getServer().getPlayerList().getPlayer(seat.player());
                boolean live=p!=null && near(p) && seat.holds(p.getUUID(),seat.speaker(),t);
                if(live)for(var worker:group)if(worker.getUUID().equals(seat.speaker()) && !FolkTalk.listening(p,worker))live=false;
                if(!live)seat=seat.release();
            }
            voice.tick(level,t);
            if(t>=next && !voice.live() && !(debating()?plan(t):action(t)))return end();
        }
        aim(a);return true;
    }
}
