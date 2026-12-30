package dev.wildercord.world.sites.oathhold;

import dev.wildercord.content.WildercordSounds;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.FlyBook.*;
import static dev.wildercord.world.sites.oathhold.FlyStory.Line;
import static dev.wildercord.world.sites.oathhold.FlyTurn.*;

/** Four scheduled miniature workshops. The same two residents agree,
 * tie a fly, test it on a tray and compare notes after a week.
 * Only the outer-bank witness can certify what a visitor actually did. */
final class FlyLesson {
    final OathholdCitizen baker,tier;
    final FlyStory story;
    final FlyBend site;
    private final ServerLevel level;
    private final long began;
    private final FlyVoice speaker=new FlyVoice();
    private final int visit;
    private final Vec3 left,right;
    private @Nullable FlyBook book;
    private GuestTurn turn;
    private int line,quiet;
    private long checked=-1,next,waitUntil,work=-1;
    private boolean arrived,contact;

    private FlyLesson(ServerLevel level,OathholdCitizen baker,OathholdCitizen tier,FlyBend site,
                     @Nullable FlyBook record){
        this.level=level;this.baker=baker;this.tier=tier;this.site=site;
        story=FlyStory.ALL.get(site.bend());
        book=record;
        visit=record==null?PROMISED:record.stage();
        left=site.mark(false);right=site.mark(true);
        began=level.getGameTime();
        turn=GuestTurn.free(tier.getRandom().nextLong()|1);
        join(baker,this);join(tier,this);
    }
    private static boolean free(OathholdCitizen a){
        return a.isAlive() && !a.isRemoved() && a.freeForWork() && Knock.peaceful(a) && !a.isInvisible()
            && !a.isInLava() && !a.isBaby() && a.getTarget()==null && Math.abs(a.getY()-a.workplace().getY())<.03;
    }
    private static @Nullable FlyLesson find(ServerLevel level,OathholdCitizen baker,RiverHand job){
        if(!free(baker) || Utterance.speaking(baker) || !FlyBend.hour(job.bend(),level.getOverworldClockTime()))return null;
        var book=page(baker);
        if(book!=null && !book.ready(NavePath.day(level.getOverworldClockTime())))return null;
        var site=FlyBend.at(job,baker.workplace());
        var other=FlyStory.ALL.get(job.bend()).actor(true);
        var post=site.tierPost();
        OathholdCitizen tier=null;
        int r=other.post().tether();
        for(var a:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(post).inflate(r,.71,r))){
            if(a.boatwatch()!=other || !post.equals(a.workplace()))continue;
            if(tier!=null || !free(a) || active(a)!=null || Utterance.speaking(a))return null;
            tier=a;
        }
        if(tier==null || !java.util.Objects.equals(book,page(tier)) ||
            book!=null && !book.together(job.bend(),baker.getUUID(),tier.getUUID()) ||
            book==null && order(tier)!=null || !site.water(level))return null;
        return new FlyLesson(level,baker,tier,site,book);
    }
    static boolean step(OathholdCitizen a,RiverHand role){
        if(!(a.level() instanceof ServerLevel level))return false;
        if(role.station()==11){
            var cast=FlyPass.watching(a);
            return cast!=null && cast.tick();
        }
        if(!FlyStory.teaches(role))return false;
        var meeting=active(a);
        long t=level.getGameTime();
        if(meeting==null && role.station()==1 && Math.floorMod(t+role.id(),23)==0)
            meeting=find(level,a,role);
        if(meeting==null || !meeting.tick(t))return false;
        meeting.steer(a);
        return true;
    }
    static void stop(OathholdCitizen a,RiverHand role){
        if(role.station()==11)FlyWatch.stop(a);
        if(!FlyStory.teaches(role))return;
        var lesson=active(a);
        if(lesson!=null)lesson.end();
    }
    private boolean end(){
        speaker.stop();
        for(var a:new OathholdCitizen[]{baker,tier})if(active(a)==this){
            join(a,null);
            a.verse(-1);
        }
        turn=turn.release();
        return false;
    }
    private long now(){return level.getGameTime();}
    private long day(){return NavePath.day(level.getOverworldClockTime());}
    private boolean present(){
        return free(tier) && free(baker) && active(tier)==this && active(baker)==this &&
            tier.level()==level && baker.level()==level && tier.boatwatch()==story.actor(true) &&
            baker.boatwatch()==story.actor(false) && tier.workplace().equals(site.tierPost()) &&
            baker.workplace().equals(site.post());
    }
    // A passing shoulder can move someone a few pixels. Keep an active
    // conversation in earshot, but require both hands at the table for work.
    static boolean withinStep(boolean seated,double offset){
        return offset>=0 && offset<(seated?.16:.00008);
    }
    private boolean together(){
        return withinStep(arrived,tier.distanceToSqr(right)) && withinStep(arrived,baker.distanceToSqr(left))
            && tier.hasLineOfSight(baker) && baker.hasLineOfSight(tier);
    }
    private @Nullable ServerPlayer guest(){
        return turn.empty()?null:level.getServer().getPlayerList().getPlayer(turn.player());
    }
    private void steer(OathholdCitizen a){
        var spot=a==tier?right:left;
        if(a.distanceToSqr(spot)>=.00008){
            site.walk(a,spot,a==tier);return;
        }
        NavePath.hold(a);a.atLamp(true);
        var p=guest();
        var target=p==null?(a==tier?baker:tier).getEyePosition():p.getEyePosition();
        NavePath.look(a,target);a.getLookControl().setLookAt(target.x,target.y,target.z,29,17);
    }

    long context(){return turn.version();}
    int line(){return line;}
    boolean deciding(){return visit==TRIED;}
    boolean open(){return book==null && arrived;}
    boolean floor(){return open() && waitUntil>0 && now()<waitUntil;}
    boolean holds(OathholdCitizen a,ServerPlayer p){return turn.holds(p.getUUID(),a.getUUID(),now());}
    private boolean near(ServerPlayer p){
        return FlyInvite.close(tier,p) && FlyInvite.close(baker,p) && tier.willing(p) && baker.willing(p);
    }
    boolean ask(OathholdCitizen a,ServerPlayer p){
        if(!floor() || !turn.empty() || active(a)!=this || !near(p) || !present() || !together())return false;
        for(var member:new OathholdCitizen[]{tier,baker}){
            var tie=Life.toward(member,p.getUUID());
            if(tie.fear()>=9 || tie.trust()<=-7 || tie.resentment()>=14)return false;
        }
        turn=turn.ask(p.getUUID(),a.getUUID(),now(),began+1460);
        if(!holds(a,p))return false;
        waitUntil=Math.max(waitUntil,turn.expires()+9);
        return true;
    }
    boolean quote(OathholdCitizen a,ServerPlayer p,int style){
        if(!holds(a,p) || style<0 || style>SINK || !near(p))return false;
        turn=turn.quote(p.getUUID(),a.getUUID(),style,now());return true;
    }
    void release(OathholdCitizen a,ServerPlayer p){
        speaker.close(p);
        if(turn.player().equals(p.getUUID()) && turn.speaker().equals(a.getUUID()))turn=turn.release();
    }
    boolean confidence(OathholdCitizen a,ServerPlayer p){
        var request=order(tier);
        return a.boatwatch()==story.actor(Line.PRIVATE) && request!=null && request.owns(p.getUUID())
            && !request.told() && book!=null && book.stage()>=TIED && near(p) && together()
            && !speaker.busy() && work<0 && quiet>0;
    }
    boolean tell(OathholdCitizen a,ServerPlayer p){
        if(!confidence(a,p))return false;
        customer(tier,order(tier).notice());
        Life.remember(a,p,CONFIDENCE,book.subject());
        speaker.aside(a,p,story,book.style());
        next=Math.max(next,now()+128);
        return true;
    }
    private void record(FlyBook after){
        book=after;after.save(tier);after.save(baker);
    }
    private int preference(){
        var tie=Life.toward(baker,tier.getUUID());
        return prefer(site.bend(),Life.trait(baker,PATIENCE),Life.trait(tier,CURIOSITY),
            tie.trust()-tie.resentment(),level.isRainingAt(site.post()));
    }
    boolean agree(@Nullable OathholdCitizen a,@Nullable ServerPlayer p,int style,boolean rod){
        if(book!=null || waitUntil==0 || !present() || !together() || order(tier)!=null)return false;
        if(p==null){
            if(a!=null || !turn.empty() || now()<waitUntil || rod)return false;
            style=preference();
        }else{
            if(a==null || active(a)!=this || !near(p) || !floor() ||
                !turn.accepts(p.getUUID(),a.getUUID(),style,context(),now()))return false;
            var invited=new FlyOrder(p.getUUID(),rod?UUID.randomUUID():dev.wildercord.folk.LifeHistory.NONE,
                rod?FlyOrder.PARTS:FlyOrder.LESSON,0,false);
            if(rod && !invited.supply(p,tier.getInventory()))return false;
            customer(tier,invited);
        }
        var saved=new FlyBook(site.bend(),baker.getUUID(),tier.getUUID(),style,PROMISED,day(),PENDING);
        record(saved);
        Life.remember(baker,tier,PROMISE,saved.subject());Life.remember(tier,baker,SHARED,saved.subject());
        if(p!=null){
            Life.remember(tier,p,HELP,saved.subject());Life.remember(baker,p,HELP,saved.subject());
            Life.remember(p,tier,PROMISE,saved.subject());
        }
        turn=turn.release();line=0;waitUntil=0;next=now()+23;
        return true;
    }

    private void say(Line part){
        var who=story.actor(part)==tier.boatwatch()?tier:baker;
        next=speaker.pair(who,who==tier?baker:tier,story,part,book==null?0:book.style());
        line++;
    }
    private void motion(int action,int second){
        work=now();
        baker.verse(cue(work,action,SPAN,book.style()));
        tier.verse(cue(work,second,SPAN,book.style()));
    }
    private boolean strike(){
        var sample=book;
        boolean demo=visit==TIED;
        if(sample==null || !site.water(level) || !together())return false;
        var after=sample.change(demo?TRIED:TIED,day(),demo?DISPLAY:PENDING);
        if(after==sample)return false;
        var materials=order(tier);
        if(!demo && materials!=null && materials.stock()==FlyOrder.PARTS){
            var done=materials.tie(sample,tier.getInventory());
            if(done==materials)return false;
            customer(tier,done);
        }
        record(after);
        Life.remember(tier,baker,demo?FIRST_SUCCESS:KEPT,after.subject());
        Life.remember(baker,tier,demo?SHARED:TRAINED,after.subject());
        var click=WildercordSounds.kit(demo?"house_float":"house_turn");
        if(click!=null){
            var mid=left.lerp(right,.5).add(0,HEIGHT,0);
            level.playSound(null,mid.x,mid.y,mid.z,click,SoundSource.NEUTRAL,.28F,demo?1.15F:.979F);
        }
        contact=true;return true;
    }
    private boolean plan(long t){
        if(line<6){say(Line.values()[line]);return true;}
        if(waitUntil==0){
            waitUntil=t+261;
            tier.verse(cue(t,WAIT,495,0));baker.verse(cue(t,WAIT,495,0));
        }
        if(t<waitUntil)return true;
        return agree(null,null,0,false);
    }
    private boolean trial(long t){
        if(work>=0){
            long age=t-work;
            if(age>=KNOT && !contact && !strike())return false;
            if(age<SPAN)return true;
            work=-1;
            say(visit==TIED?(book.style()==FLOAT?Line.HIGH:Line.LOW):Line.TOMORROW);
            return true;
        }
        if(!contact){
            if(visit==PROMISED){
                if(line==0)say(book.style()==FLOAT?Line.UP:Line.DOWN);
                else motion(TIE,TIE);
            }else if(line==0)say(Line.RETURN);
            else if(line==1)say(Line.OFFER);
            else if(line==2)say(Line.ON_WATER);
            else motion(POUR,FEEL);
            return true;
        }
        if(quiet==0){
            quiet=1;next=t+188;
            tier.verse(cue(t,WAIT,419,book.style()));baker.verse(cue(t,WAIT,419,book.style()));
            return true;
        }
        return false;
    }
    private boolean reunion(){
        var invitation=order(tier);
        int report=invitation==null?PENDING:invitation.report();
        if(line==0)say(switch(report){
            case CAUGHT->Line.LAND;case MISSED->Line.SLIP;case EMPTY->Line.EMPTY;default->Line.SOLO;
        });
        else if(line==1)say(Line.WEEK);
        else if(line==2)say(Line.LAST);
        else{
            var outcome=book.change(REUNION,day(),report);
            if(outcome==book)return false;
            record(outcome);
            Life.remember(tier,baker,RETURN,book.subject());
            Life.remember(baker,tier,RETURN,book.subject());
            return false;
        }
        return true;
    }
    private boolean tick(long t){
        if(checked==t)return true;
        checked=t;
        if(!present() || t-began>=2111 || t<began)return end();
        if(!arrived){
            if(t-began>271)return end();
            if(!together())return true;
            arrived=true;next=t+16;
        }
        if(!together())return end();
        var guest=guest();
        if(!turn.empty() && (guest==null || !near(guest) || !turn.holds(guest.getUUID(),turn.speaker(),t)
            || !FolkTalk.listening(guest,turn.speaker().equals(tier.getUUID())?tier:baker)))turn=turn.release();
        speaker.tick(level,t);
        if(t<next || speaker.busy())return true;
        if(!withinStep(false,tier.distanceToSqr(right)) || !withinStep(false,baker.distanceToSqr(left)))return true;
        if(book==null)return plan(t) || end();
        return (visit==TRIED?reunion():trial(t)) || end();
    }
}
