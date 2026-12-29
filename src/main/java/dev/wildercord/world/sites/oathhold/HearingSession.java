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
import static dev.wildercord.world.sites.oathhold.HearingBook.*;
import static dev.wildercord.world.sites.oathhold.HearingLines.Line;

/** The two neighbours invite one of the regular ushers down the
 * aisle. A single session owns all three walks and all three clocks.
 * The public decision concerns their trial, never a visitor's grant. */
final class HearingSession {
    private static final int MAX=2000,ARRIVAL=373;
    final HearingLines story;
    final OathholdCitizen[] crew;
    private final Vec3[] marks=new Vec3[3];
    private final HearingRoute path;
    private final HearingSpeech voice=new HearingSpeech();
    private final ServerLevel level;
    private final long began;
    private final boolean initial,reunion;
    private final double aisle;
    private long checked=Long.MIN_VALUE,next,until,motion;
    private int turn,speaker=-1;
    private boolean ready;
    private @Nullable HearingBook record;
    private GuestTurn seat;
    private HearingSession(ServerLevel level,HearingRoute path,OathholdCitizen[] crew,@Nullable HearingBook saved){
        this.path=path;this.crew=crew;this.level=level;record=saved;
        story=HearingLines.forRoad(path.arch());
        initial=saved==null;
        reunion=saved!=null && saved.stage()==SEEN;
        boolean farther=saved!=null && saved.plan()==FAR && !reunion;
        aisle=HearingRoute.aisle(crew[2].atCourt(),crew[2].workplace());
        began=now();
        seat=GuestTurn.free(crew[2].getRandom().nextLong()|1);
        if(saved!=null && saved.stage()==TESTED)turn=2;
        for(int i=0;i<3;i++){
            marks[i]=path.mark(i,farther);
            attend(crew[i],this);
        }
    }
    private static boolean free(OathholdCitizen a){
        return a.isAlive() && !a.isRemoved() && a.freeForWork() && !a.isInvisible() && Knock.peaceful(a)
            && !a.isInLava() && !a.isBaby() && a.getTarget()==null && Math.abs(a.getY()-a.workplace().getY())<.04;
    }
    private static @Nullable HearingSession gather(ServerLevel level,OathholdCitizen host,CourtGuest role){
        if(!free(host) || Utterance.speaking(host))return null;
        long sky=level.getOverworldClockTime();
        for(var arch:Petition.ALL){
            if(arch.side!=role.side() || !HearingRoute.service(arch,sky))continue;
            var story=HearingLines.forRoad(arch);
            if(story.role(2)!=role)return null;
            var route=HearingRoute.at(role,host.workplace(),arch);
            var desk=route.middle().offset(AudienceHall.desk(arch),0,0);
            if(!level.hasChunkAt(desk) || !level.getBlockState(desk).is(net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE))
                return null;
            var group=new OathholdCitizen[]{null,null,host};
            for(int i=0;i<2;i++){
                var expected=story.role(i);
                var post=route.position(expected);
                int reach=expected.post().tether();
                for(var a:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(post).inflate(reach,.6,reach))){
                    if(a.atCourt()!=expected || !post.equals(a.workplace()))continue;
                    if(group[i]!=null || !free(a) || Utterance.speaking(a) || active(a)!=null)return null;
                    group[i]=a;
                }
                if(group[i]==null)return null;
            }
            var saved=at(group[0]);
            if(!java.util.Objects.equals(saved,at(group[1])) || saved!=null &&
                (!saved.ready(NavePath.day(sky)) || !saved.present(arch.road.slot,group[0].getUUID(),
                    group[1].getUUID(),host.getUUID())))return null;
            return new HearingSession(level,route,group,saved);
        }
        return null;
    }
    static boolean step(OathholdCitizen actor,CourtGuest role){
        if(!(actor.level() instanceof ServerLevel level))return false;
        var session=active(actor);
        long t=level.getGameTime();
        if(session==null && role.usher()){
            if(HearingRoute.returning(actor,role))return true;
            if((t+role.id())%31==0)session=gather(level,actor,role);
        }
        if(session==null || !session.tick(t))return false;
        session.steer(actor);
        return true;
    }
    static void stop(OathholdCitizen actor){
        var talk=active(actor);
        if(talk!=null)talk.end();
    }
    private boolean end(){
        voice.stop();
        for(var actor:crew)if(active(actor)==this){
            attend(actor,null);actor.verse(-1);
        }
        seat=seat.release();
        return false;
    }
    private int index(OathholdCitizen who){return who==crew[0]?0:who==crew[1]?1:2;}
    private boolean present(){
        for(int i=0;i<3;i++){
            var a=crew[i];
            if(!free(a) || a.level()!=level || active(a)!=this || story.role(i)!=a.atCourt()
                || !a.workplace().equals(path.position(a.atCourt())))return false;
            if(i!=2 && !java.util.Objects.equals(at(a),record))return false;
        }
        return true;
    }
    private boolean together(){
        for(int i=0;i<3;i++){
            var a=crew[i];
            if(a.distanceToSqr(marks[i])>.00012)return false;
            for(int j=i+1;j<3;j++)if(!a.hasLineOfSight(crew[j]) || !crew[j].hasLineOfSight(a))return false;
        }
        return true;
    }
    private void steer(OathholdCitizen a){
        int i=index(a);
        if(!ready && a.distanceToSqr(marks[i])>.00008){
            HearingRoute.move(a,marks[i],i,aisle);
            return;
        }
        NavePath.hold(a);a.atLamp(true);
        var guest=listener();
        int focus=speaker<0?i==2?0:2:speaker!=i?speaker:i==2?turn&1:1-i;
        var target=guest==null?crew[focus].getEyePosition():guest.getEyePosition();
        NavePath.look(a,target);
        a.getLookControl().setLookAt(target.x,target.y,target.z,31,19);
    }
    private long now(){return level.getGameTime();}
    private long day(){return NavePath.day(level.getOverworldClockTime());}
    private @Nullable ServerPlayer listener(){
        return seat.empty()?null:level.getServer().getPlayerList().getPlayer(seat.player());
    }
    int turn(){return turn;}
    boolean gathering(){return initial && record==null;}
    boolean floor(){return gathering() && until!=0;}
    long context(){return seat.version();}
    boolean near(ServerPlayer p){
        for(var a:crew)if(!HearingInvite.able(a,p))return false;
        return true;
    }
    private boolean invited(ServerPlayer p){
        for(var a:crew){
            var tie=Life.toward(a,p.getUUID());
            if(tie.fear()>=9 || tie.resentment()>=14 || tie.trust()<=-7)return false;
        }
        return true;
    }
    boolean holds(OathholdCitizen actor,ServerPlayer p){
        return active(actor)==this && seat.holds(p.getUUID(),actor.getUUID(),now());
    }
    boolean ask(OathholdCitizen actor,ServerPlayer p){
        if(!floor() || now()>=until || !seat.empty() || !near(p) || !invited(p) || !present() || !together()
            || active(actor)!=this || actor==crew[2])return false;
        seat=seat.ask(p.getUUID(),actor.getUUID(),now(),began+MAX-211);
        return holds(actor,p);
    }
    boolean propose(OathholdCitizen actor,ServerPlayer p,int plan){
        if(!holds(actor,p) || !near(p) || plan<0 || plan>FAR)return false;
        seat=seat.quote(p.getUUID(),actor.getUUID(),plan,now());
        return true;
    }
    void release(OathholdCitizen actor,ServerPlayer p){
        if(seat.player().equals(p.getUUID()) && seat.speaker().equals(actor.getUUID()))seat=seat.release();
    }
    static int weigh(int patience,int courage,int trust,int caution,int pride){
        return patience+Math.clamp(trust,-19,26)+caution>courage+pride?CLOSE:FAR;
    }
    private int decide(){
        var tie=Life.toward(crew[1],crew[0].getUUID());
        return weigh(Life.trait(crew[0],PATIENCE),Life.trait(crew[1],COURAGE),
            tie.trust()-tie.resentment(),Life.trait(crew[2],CAUTION),Life.trait(crew[1],PRIDE));
    }
    private void save(HearingBook changed,@Nullable ServerPlayer guest){
        record=changed;
        changed.remember(crew[0],guest);
        changed.remember(crew[1],guest);
    }
    boolean agree(@Nullable OathholdCitizen actor,@Nullable ServerPlayer guest,int plan){
        if(!floor() || !present() || !together())return false;
        if(guest==null){
            if(actor!=null || !seat.empty() || now()<until || plan!=0)return false;
            plan=decide();
        }else if(actor==null || active(actor)!=this || !near(guest) || !invited(guest) || plan<CLOSE || plan>FAR
            || !seat.accepts(guest.getUUID(),actor.getUUID(),plan,context(),now()))return false;
        var trial=new HearingBook(story.petition().road.slot,crew[0].getUUID(),crew[1].getUUID(),crew[2].getUUID(),
            plan,AGREED,day()+1);
        if(!trial.valid())return false;
        save(trial,guest);
        String key=trial.subject();
        for(int i=0;i<2;i++){
            Life.remember(crew[i],crew[1-i],PROMISE,key);
            if(guest!=null)Life.remember(crew[i],guest,HELP,key);
        }
        Life.remember(crew[2],crew[plan-1],MET,key);
        if(guest!=null)Life.remember(guest,crew[plan-1],SHARED,key);
        seat=seat.release();
        next=now()+9;
        return true;
    }
    private boolean say(Line line,long t){
        speaker=line.who;
        next=voice.start(level,story,line,crew,record==null?0:record.plan(),t);
        turn++;
        return true;
    }
    private boolean invite(long t){
        if(until==0){
            until=t+180;speaker=-1;
            for(var a:crew)a.verse(HearingTurn.cue(t,HearingTurn.WAIT,180,0));
        }
        return t<until || !seat.empty() || agree(null,null,0) || end();
    }
    private boolean advance(int goal){
        var old=record;
        if(old==null)return false;
        var changed=old.advance(goal,day());
        if(old==changed)return false;
        save(changed,null);
        var key=changed.subject();
        int leader=changed.plan()-1;
        if(goal==TESTED){
            HearingSpeech.knot(level,crew[leader],leader==1);
            Life.remember(crew[leader],crew[1-leader],FIRST_SUCCESS,key);
        }else if(goal==SEEN){
            for(int i=0;i<2;i++)Life.remember(crew[i],crew[1-i],KEPT,key);
            Life.remember(crew[2],crew[leader],SHARED,key);
        }else{
            for(int i=0;i<2;i++)Life.remember(crew[i],crew[1-i],RETURN,key);
        }
        return true;
    }
    private boolean trial(long t){
        if(record==null || !record.ready(day()))return end();
        motion=t;speaker=record.plan()-1;
        for(var a:crew)a.verse(HearingTurn.cue(t,HearingTurn.TRY,HearingTurn.SPAN,record.plan()));
        return true;
    }
    private boolean follow(long t){
        if(gathering())return switch(turn){
            case 0->say(Line.OPEN,t);case 1->say(Line.ANSWER,t);case 2->say(Line.NOTICE,t);
            case 3->say(Line.HURT,t);case 4->say(Line.CHANGE,t);case 5->say(Line.INVITE,t);
            default->invite(t);
        };
        if(record==null)return end();
        boolean far=record.plan()==FAR;
        if(initial)return turn==6?say(far?Line.FAR:Line.NEAR,t):end();
        if(reunion)return switch(turn){
            case 0->say(Line.LATER,t);case 1->say(Line.LAST,t);
            default->{advance(RECALLED);yield end();}
        };
        return switch(turn){
            case 0->say(Line.TEST,t);
            case 1->say(far?Line.SIGN:Line.DETAIL,t);
            case 2->record.stage()==AGREED?trial(t):say(far?Line.DISTANCE:Line.DISCOVERY,t);
            case 3->say(Line.VERDICT,t);
            default->{advance(SEEN);yield end();}
        };
    }
    private boolean tick(long t){
        if(t==checked)return active(crew[0])==this;
        checked=t;
        if(t<began || t-began>=MAX || !present())return end();
        if(!ready){
            if(!together())return t-began<ARRIVAL || end();
            ready=true;next=t+18;
        }
        if(!together())return end();
        voice.tick(level,t);
        if(!seat.empty()){
            var p=listener();
            var a=seat.speaker().equals(crew[0].getUUID())?crew[0]:crew[1];
            if(p==null || !holds(a,p) || !near(p) || !FolkTalk.listening(p,a))seat=seat.release();
        }
        if(motion!=0){
            long age=t-motion;
            if(age==HearingTurn.NOD && !advance(TESTED))return end();
            if(age<HearingTurn.SPAN)return true;
            motion=0;
        }
        if(t<next)return true;
        for(var a:crew)if(Utterance.speaking(a))return true;
        return follow(t);
    }
}
