package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.ProofBook.*;
import static dev.wildercord.world.sites.oathhold.ProofPromise.START;
import static dev.wildercord.world.sites.oathhold.ProofPromise.MIDDLE;
import static dev.wildercord.world.sites.oathhold.ProofPromise.DESK;
import static dev.wildercord.world.sites.oathhold.ProofPromise.MENDED;
import static dev.wildercord.world.sites.oathhold.ProofPulse.*;
import static dev.wildercord.world.sites.oathhold.ProofSheet.*;
import static dev.wildercord.world.sites.oathhold.ProofStory.Line;
import static dev.wildercord.world.sites.oathhold.ProofStreet.touching;

/** The sweep can carry a folded drawing even if an invited player
 * never turns up. A successful handover needs a present clerk, a
 * clear counter and matching papers. Saving during the walk keeps
 * the last waypoint and which direction the carrier was going. */
final class ProofWalk {
    private final ServerLevel level;
    private final OathholdCitizen sweep;
    private final ProofStreet road;
    private final List<Vec3> way;
    private final ProofSheet paper;
    private final ProofVoice voice=new ProofVoice();
    private final boolean returning;
    private final long began;
    private long checked=-1,lastMoving,atDesk=-1,joined=-1,work=-1,next;
    private boolean struck;
    private @Nullable OathholdCitizen clerk;
    private int turn;

    private ProofWalk(ServerLevel level,OathholdCitizen sweep,ProofStreet route,ProofSheet proof,long t){
        this.level=level;this.sweep=sweep;road=route;way=route.way();paper=proof;
        returning=paper.stage()==LODGED;
        began=t;lastMoving=t;next=t;
        carry(sweep,this);
        if(point(sweep)==0){
            point(sweep,1);
            var pending=guest(sweep);
            if(pending!=null && pending.waiting() && pending.appointment()==day()){
                var friend=local(pending,72);
                next=t+113;
                if(friend!=null)Aside.to(friend,sweep,sweep.guildHand().name(),
                    returning?"Come and see what they've made. We'll take the same way back.":
                        route.lane()<0?"Walk with me. We'll go round the west side.":"Long way round today. Keep to the east.",true);
            }
        }
        travelling(t);
    }
    private long day(){return ProofStreet.day(level.getOverworldClockTime());}
    private void travelling(long t){
        boolean holds=point(sweep)>0?paper.stage()==SIGNED:sheet(sweep).stage()==HOME;
        sweep.verse(cue(t,holds?CARRY:WAIT,2020,paper.pattern()));
    }
    static boolean tryStart(ServerLevel level,OathholdCitizen a,GuildHand f,long t){
        int step=point(a);
        var paper=sheet(a);
        if(paper==null || !paper.owns(f,a.getUUID())){if(step!=0)point(a,0);return false;}
        if(!free(a) || rests(a,t) || Utterance.speaking(a))return false;
        if(step==0 && (!paper.trip(ProofStreet.day(level.getOverworldClockTime())) ||
            !ProofStreet.shift(f.square(),level.getOverworldClockTime(),true) ||
            a.position().distanceToSqr(Vec3.atBottomCenterOf(a.workplace()))>.042))return false;
        var route=ProofStreet.at(f.square(),ProofStreet.centre(f,a.workplace()));
        if(route==null || Math.abs(step)>=route.way().size() ||
            step>0 && paper.stage()!=SIGNED && paper.stage()!=LODGED){
            point(a,0);return false;
        }
        return new ProofWalk(level,a,route,paper,t).tick(a,t);
    }
    ProofStreet road(){return road;}
    boolean receipt(){return returning;}
    boolean together(){return clerk!=null && touching(sweep,road.counter(true))
        && touching(clerk,road.counter(false)) && sweep.hasLineOfSight(clerk) && clerk.hasLineOfSight(sweep);}
    private void detach(){
        voice.stop();
        if(clerk!=null && walking(clerk)==this){
            carry(clerk,null);clerk.verse(-1);
        }
        clerk=null;
    }
    boolean end(){
        detach();
        if(walking(sweep)==this){
            carry(sweep,null);sweep.verse(-1);
        }
        return false;
    }
    private @Nullable ServerPlayer local(ProofPromise invitation,int range){
        var p=level.getServer().getPlayerList().getPlayer(invitation.guest());
        return p!=null && p.level()==level && p.onGround() && p.distanceToSqr(sweep)<=range &&
            !p.isInvisible() && SeventhPane.valid(p) && Knock.peaceful(p) && sweep.hasLineOfSight(p)?p:null;
    }
    private void witness(int landmark){
        var before=guest(sweep);
        if(before==null || !before.waiting())return;
        var p=local(before,10);
        if(p==null)return;
        var after=before.meet(day(),p.getUUID(),landmark);
        if(after!=before)note(sweep,after);
    }
    private void acknowledge(){
        var offer=guest(sweep);
        if(offer==null || !offer.waiting())return;
        var outcome=offer.result(day());
        note(sweep,outcome);
        Life.remember(sweep,offer.guest(),outcome.earned()?KEPT:FORGOT,paper.subject(),null,0);
        var companion=local(offer,13);
        if(outcome.earned() && companion!=null){
            Life.remember(companion,sweep,TRIP,paper.subject());
            if(outcome.state()==MENDED)Life.remember(sweep,companion,REPAIR,paper.subject());
        }
    }
    private boolean admit(long t){
        var person=sweep.guildHand().peer(2);
        var desk=ProofStreet.post(person,road.centre());
        if(!level.hasChunkAt(desk))return false;
        OathholdCitizen found=null;
        for(var a:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(desk).inflate(.41,.31,.41))){
            if(a.guildHand()!=person || !a.workplace().equals(desk))continue;
            if(found!=null || !free(a) || busy(a) || Utterance.speaking(a) ||
                a.position().distanceToSqr(Vec3.atBottomCenterOf(desk))>.063 || !a.hasLineOfSight(sweep))return false;
            found=a;
        }
        if(found==null)return false;
        var saved=sheet(found);
        if(returning){
            if(saved==null || saved.stage()!=PRINTED || !saved.same(paper) || !paper.clerk().equals(found.getUUID())
                || !saved.clerk().equals(found.getUUID()) || day()<saved.due())return false;
        }else if(saved!=null)return false;
        clerk=found;
        carry(found,this);
        joined=t;
        next=t+27;
        return true;
    }
    private void back(long t,int previous){
        detach();
        point(sweep,-previous);
        lastMoving=t;
        if(!struck)retry(sweep,t+124);
        travelling(t);
    }
    private boolean crossing(long t){
        int step=point(sweep);
        if(step==0)return end();
        if(step>0 && t<next){
            NavePath.hold(sweep);sweep.atLamp(true);
            var invite=guest(sweep);
            var p=invite==null?null:local(invite,72);
            if(p!=null)NavePath.look(sweep,p.getEyePosition());
            return true;
        }
        if(step==1 && sweep.position().distanceToSqr(way.getFirst())<2.2)witness(START);
        var goal=way.get(step>0?step:-step-1);
        double length=sweep.position().distanceToSqr(goal);
        if(!ProofStreet.walk(sweep,goal,step>0?.094:.116)){
            if(sweep.position().distanceToSqr(goal)<length-.00008)lastMoving=t;
            if(t-lastMoving>136){
                if(step>0)back(t,step);
                else{
                    point(sweep,0);retry(sweep,t+230);
                    return end();
                }
            }
            return true;
        }
        lastMoving=t;
        if(step<0){
            point(sweep,step+1);
            return step==-1?end():true;
        }
        if(step==way.size()/2)witness(MIDDLE);
        if(step<way.size()-1)point(sweep,step+1);
        else atDesk=t;
        return true;
    }
    private void face(OathholdCitizen a,OathholdCitizen other){
        NavePath.hold(a);a.atLamp(true);
        var goal=other.getEyePosition();
        NavePath.look(a,goal);
        a.getLookControl().setLookAt(goal.x,goal.y,goal.z,27,18);
    }
    private boolean strike(OathholdCitizen desk){
        if(!together() || !paper.equals(sheet(sweep)))return false;
        var at=sheet(desk);
        ProofSheet after;
        if(returning){
            if(at==null || !at.same(paper) || !at.clerk().equals(desk.getUUID()) || at.stage()!=PRINTED)return false;
            after=at.collect(day(),sweep.getUUID());
            if(after==at)return false;
        }else{
            if(at!=null)return false;
            after=paper.deliver(day(),desk.getUUID());
            if(after==paper)return false;
        }
        witness(DESK);
        acknowledge();
        save(sweep,after);save(desk,after);
        Life.remember(desk,sweep,returning?KEPT:SHARED,paper.subject());
        Life.remember(sweep,desk,returning?RETURN:HELP,paper.subject());
        ProofVoice.touch(level,sweep.position().lerp(desk.position(),.5).add(0,HEIGHT,0),false);
        // Persist the way back on contact, even if interrupted mid-fold.
        point(sweep,1-way.size());
        struck=true;return true;
    }
    private boolean desk(long t){
        var a=clerk;
        if(a==null){
            ProofStreet.walk(sweep,road.counter(true),.083);
            if(t-atDesk>866){back(t,way.size()-1);return true;}
            if(t%5==0)admit(t);
            return true;
        }
        if(!free(a) || a.level()!=level || walking(a)!=this || t-joined>826 || !a.hasLineOfSight(sweep)){
            back(t,way.size()-1);return true;
        }
        if(!ProofStreet.walk(sweep,road.counter(true),.074)){
            if(t-joined>65)back(t,way.size()-1);
            return true;
        }
        face(sweep,a);
        if(!ProofStreet.walk(a,road.counter(false),.093)){
            if(t-joined>65)back(t,way.size()-1);
            return true;
        }
        face(a,sweep);
        if(!together()){back(t,way.size()-1);return true;}
        voice.tick(level,t);
        if(t<next || voice.live())return true;
        if(turn==0){
            next=voice.say(level,returning?Line.COLLECT:Line.GIVE,returning?a:sweep,returning?sweep:a,null,paper.pattern());
            turn=1;
        }else if(work<0){
            work=t;
            sweep.verse(cue(t,returning?TAKE:GIVE,SPAN,paper.pattern()));
            a.verse(cue(t,returning?GIVE:TAKE,SPAN,paper.pattern()));
        }else if(!struck && t-work>=CONTACT && !strike(a))back(t,way.size()-1);
        else if(t-work>=SPAN){
            if(turn==1){
                next=voice.say(level,returning?Line.BACK:Line.KEEP,returning?sweep:a,returning?a:sweep,null,paper.pattern());
                turn=2;
            }else back(t,way.size()-1);
        }
        return true;
    }
    boolean tick(OathholdCitizen a,long t){
        if(checked!=t){
            checked=t;
            if(t<began || !free(sweep) || sweep.level()!=level || walking(sweep)!=this)return end();
            if(t-began>2530){retry(sweep,t+53);return end();}
            if(atDesk>=0){
                if(!desk(t))return false;
                if(clerk==null && point(sweep)<0)atDesk=-1;
            }else if(!crossing(t))return false;
        }
        return walking(a)==this;
    }
}
