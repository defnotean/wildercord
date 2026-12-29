package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.NamedTurn;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.BridgeBook.*;
import static dev.wildercord.world.sites.oathhold.GateHours.Job.*;

/** Three real workers meet after the existing chain of watch calls.
 * No actor is created or moved into place. An alarm releases all three.
 * A decision belongs to the captain and survives the interruption, but
 * an unconfirmed offer only exists while all four people can hear it. */
final class BridgeTalk {
    static final int LIMIT=514;
    final OathholdCitizen rope,brass,captain;
    final GateHours gate;
    final BridgeStory story;
    final long shift,started;
    final boolean testing;
    private final List<OathholdCitizen> crew;
    private final ServerLevel level;
    private final Set<UUID> heard=new HashSet<>();
    private long checked=Long.MIN_VALUE,next;
    private @Nullable OathholdCitizen speaker;
    private String words="";
    private boolean recorded,signed,waiting;
    private int line;
    private GuestTurn floor;
    private BridgeBook book;

    private BridgeTalk(OathholdCitizen a,OathholdCitizen b,OathholdCitizen c,GateHours office,
                       ServerLevel level,long t,BridgeBook job){
        rope=a;brass=b;captain=c;crew=List.of(a,b,c);
        gate=office;this.level=level;shift=gate.round(t);started=t;
        book=job;testing=book.pending();story=BridgeStory.at(gate.arch());
        floor=GuestTurn.free(c.getRandom().nextLong()|1);
        for(var actor:crew)BridgeBook.set(actor,this);
        next=t;
    }
    private static BlockPos city(OathholdCitizen a,GateHours duty){
        var post=duty.post();
        return a.workplace().offset(-post.lx(),-post.ly(),-post.lz());
    }
    private static boolean ready(OathholdCitizen a){
        if(!a.freeForWork() || !a.isAlive() || a.isRemoved() || a.hurtTime>0 || a.isInvisible()
                || a.getTarget()!=null || a.isInLava() || !a.lighting())return false;
        var f=a.watch();
        if(f==null || !f.atDrum())return false;
        var where=f.step(516-f.offset());
        var base=a.workplace();
        return Math.abs(a.getY()-base.getY())<=.19 &&
            a.distanceToSqr(base.getX()+.5+where.dx(),base.getY(),base.getZ()+.5+where.dz())<=.32;
    }
    private static boolean paired(OathholdCitizen a,OathholdCitizen b){
        return a.level()==b.level() && a.distanceToSqr(b)<21 && a.hasLineOfSight(b) && b.hasLineOfSight(a);
    }
    private boolean together(){
        for(var actor:crew)if(!ready(actor) || BridgeBook.meet(actor)!=this ||
            actor!=speaker && Utterance.speaking(actor))return false;
        return paired(rope,brass) && paired(brass,captain) && paired(captain,rope);
    }
    private static @Nullable BridgeTalk find(OathholdCitizen captain,GateHours gate,long t){
        if(!(captain.level() instanceof ServerLevel level) || !ready(captain) || Utterance.speaking(captain))return null;
        var job=BridgeBook.read(captain);
        long shift=gate.round(t),today=Math.floorDiv(level.getOverworldClockTime(),24000);
        if(job!=null && !job.ready(shift,today))return null;
        var base=city(captain,gate);
        OathholdCitizen rope=null,brass=null;
        for(var a:level.getEntitiesOfClass(OathholdCitizen.class,captain.getBoundingBox().inflate(4.9,.72,4.9))){
            var f=a.watch();
            if(a==captain || f==null || f.arch()!=gate.arch() || !f.job().crossing() ||
                !base.equals(city(a,f)))continue;
            if(BridgeBook.meet(a)!=null || !ready(a) || Utterance.speaking(a))return null;
            if(f.job()==ROPE){if(rope!=null)return null;rope=a;}
            else {if(brass!=null)return null;brass=a;}
        }
        if(rope==null || brass==null || !paired(rope,brass) || !paired(brass,captain) || !paired(captain,rope))return null;
        if(job!=null && !job.tested() && !job.same(gate.arch(),rope.getUUID(),brass.getUUID(),captain.getUUID()))return null;
        if(job==null || !job.pending()){
            // An unfinished conversation retains no visitor, credit or
            // payment. It can open again on a fresh crossing.
            job=new BridgeBook(gate.arch(),rope.getUUID(),brass.getUUID(),captain.getUUID(),
                LifeHistory.NONE,OPEN,shift,today,false);
            job.save(captain);
        }
        return new BridgeTalk(rope,brass,captain,gate,level,t,job);
    }
    static boolean step(OathholdCitizen actor,GateHours gate){
        long t=actor.level().getGameTime();
        var talk=BridgeBook.meet(actor);
        if(talk==null && gate.job()==DRUM && gate.canMeet(t))talk=find(actor,gate,t);
        if(talk==null || !talk.tick(t))return false;
        talk.look(actor);
        return true;
    }
    static void stop(OathholdCitizen actor){
        var talk=BridgeBook.meet(actor);
        if(talk!=null)talk.end();
    }
    void end(){
        if(recorded && speaker!=null && Utterance.speaking(speaker))Utterance.stop(speaker);
        for(var member:crew)if(BridgeBook.meet(member)==this){
            member.verse(-1);
            BridgeBook.set(member,null);
        }
        floor=floor.release();
    }
    private OathholdCitizen member(GateHours.Job which){
        return which==ROPE?rope:which==BRASS?brass:captain;
    }
    private @Nullable ServerPlayer guest(){
        return floor.empty()?null:level.getServer().getPlayerList().getPlayer(floor.player());
    }
    private @Nullable OathholdCitizen host(){
        for(var m:crew)if(m.getUUID().equals(floor.speaker()))return m;
        return null;
    }
    private void look(OathholdCitizen actor){
        LivingEntity face=waiting?guest():speaker;
        if(face==null || actor==face)face=actor==rope?brass:actor==brass?rope:line%2==0?brass:rope;
        actor.getNavigation().stop();actor.setXxa(0);actor.setZza(0);
        actor.atLamp(true);
        actor.getLookControl().setLookAt(face,34,20);
        float goal=(float)Math.toDegrees(Math.atan2(actor.getX()-face.getX(),face.getZ()-actor.getZ()));
        float yaw=Mth.rotLerp(.26F,actor.getYRot(),goal);
        actor.setYRot(yaw);actor.setYBodyRot(yaw);actor.setYHeadRot(yaw);
    }
    private void gesture(long now,int length,boolean rest){
        for(var actor:crew){
            boolean demonstrates=testing && (actor==captain || book.plan()==BOTH ||
                (actor==rope)==(book.plan()==CORD));
            boolean leading=actor==speaker && !rest;
            actor.verse(BridgeTurn.cue(now,length,book.plan(),leading,testing,
                !rest && (testing?demonstrates:leading)));
        }
    }
    private static int textTicks(String words){
        return Math.clamp(20+words.length(),55,156);
    }
    // When the visitor asks during the captain's turn, the workers still
    // deserve their last answer if the visitor leaves or hesitates.
    // Reserve the longer of its voice take and its caption fallback.
    static int closingTicks(BridgeStory story,int arch){
        var line=Speech.get("bridge/"+arch+"_0_3");
        return 7+Math.max(textTicks(story.open(3)),line==null?0:3+line.ticks());
    }
    private void tell(OathholdCitizen actor,String line,String track,long t){
        speaker=actor;words=line;heard.clear();waiting=false;
        var a=actor==rope?brass:rope;
        var b=actor==captain?brass:captain;
        var voice=Speech.get(track);
        int length=voice==null || !line.equals(voice.words()) || !actor.watch().name().equals(voice.speaker())
            ?0:Utterance.begin(actor,a,b,track,Utterance.STREET);
        recorded=length>0;
        if(!recorded)length=textTicks(line);
        next=t+length+7;
        gesture(t,length,false);
        if(!recorded)caption();
    }
    private void caption(){
        if(speaker==null || recorded || waiting)return;
        for(var p:level.players()){
            if(!p.isAlive() || heard.contains(p.getUUID()) || p.distanceToSqr(speaker)>121
                || speaker.isInvisibleTo(p) || !p.hasLineOfSight(speaker) || Utterance.listening(p)
                || FolkTalk.inConversation(p))continue;
            Aside.to(p,speaker,speaker.watch().name(),words,false);
            heard.add(p.getUUID());
        }
    }
    private void speak(long t){
        if(testing){
            var actor=member(line==0?ROPE:line==1?BRASS:DRUM);
            tell(actor,story.trial(book.plan()).reply(actor.watch().job()),
                "bridge/"+gate.arch()+"_"+book.plan()+"_"+line,t);
        }else{
            tell(member(story.speaker(line)),story.open(line),"bridge/"+gate.arch()+"_0_"+line,t);
        }
        line++;
    }
    private boolean tick(long t){
        if(checked==t)return BridgeBook.meet(captain)==this;
        checked=t;
        if(t<started || t>=started+LIMIT || !together()){end();return false;}
        if(recorded && speaker!=null)Utterance.tick(speaker);
        var listener=guest();var desk=host();
        if(!floor.empty() && (listener==null || desk==null || t>=floor.expires() ||
                !near(listener) || !FolkTalk.listening(listener,desk)))release();
        if(t<next){
            if(!recorded && next-t>38 && t%7==0)caption();
            return true;
        }
        if(signed){end();return false;}
        if(!floor.empty()){
            if(!waiting){waiting=true;gesture(t,(int)(floor.expires()-t),true);}
            return true;
        }
        waiting=false;
        if(line<(testing?3:4)){speak(t);return true;}
        if(testing)finish();
        else commit(null,OPEN);
        end();
        return false;
    }
    long now(){return level.getGameTime();}
    long context(){return floor.version();}
    int turn(){return line;}
    boolean near(ServerPlayer p){
        if(p.level()!=level || !p.isAlive() || p.isSpectator() || p.isInvisible() || p.hurtTime>0
                || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return false;
        for(var a:crew)if(!a.willing(p) || p.distanceToSqr(a)>36 || !a.hasLineOfSight(p)
                || !p.hasLineOfSight(a) || a.isInvisibleTo(p))return false;
        return true;
    }
    boolean refuses(ServerPlayer p){
        for(var actor:crew){
            var tie=Life.toward(actor,p.getUUID());
            if(tie.fear()>=10 || tie.resentment()>=13 || tie.trust()<=-6)return true;
        }
        return false;
    }
    private int inclination(){
        int a=Life.trait(rope,story.ropeValue()),b=Life.trait(brass,story.brassValue());
        var left=Life.toward(captain,rope.getUUID());var right=Life.toward(captain,brass.getUUID());
        return lean(story,a,b,Life.trait(captain,story.ropeValue()),Life.trait(captain,story.brassValue()),
            left.trust()+left.respect()-left.resentment(),right.trust()+right.respect()-right.resentment(),
            level.isRaining());
    }
    private int result(@Nullable ServerPlayer p,int offer){
        int confidence=p==null?0:Life.toward(captain,p.getUUID()).respect();
        return outcome(inclination(),offer,confidence);
    }
    private void finish(){
        var done=book.finish(shift,Math.floorDiv(level.getOverworldClockTime(),24000));
        if(done==book || !book.equals(BridgeBook.read(captain)))return;
        done.save(captain);book=done;
        var topic=done.subject();
        Life.remember(rope,brass,done.plan()==CORD?SHARED:TRAINED,topic);
        Life.remember(brass,rope,done.plan()==METAL?SHARED:TRAINED,topic);
        Life.remember(captain,rope,KEPT,topic);
        Life.remember(captain,brass,KEPT,topic);
        if(!done.helper().equals(LifeHistory.NONE)){
            Life.remember(captain,done.helper(),KEPT,topic,brass,0);
            var p=level.getServer().getPlayerList().getPlayer(done.helper());
            if(p!=null && near(p))Life.remember(p,captain,RETURN,topic);
        }
    }
    private boolean commit(@Nullable ServerPlayer p,int offer){
        if(signed || testing || !together() || !book.equals(BridgeBook.read(captain)))return false;
        var helper=p==null?LifeHistory.NONE:p.getUUID();
        var job=book.choose(result(p,offer),helper,shift,Math.floorDiv(level.getOverworldClockTime(),24000));
        if(job==book)return false;
        if(offer==BOTH){
            if(p==null || p.isCreative())return false;
            var bag=p.getInventory();
            int n=material(bag);
            if(n<0 || bag.removeItem(n,1).isEmpty())return false;
            bag.setChanged();
        }
        job.save(captain);book=job;signed=true;
        var topic=job.subject();
        Life.remember(captain,rope.getUUID(),PROMISE,topic,p,0);
        Life.remember(captain,brass.getUUID(),PROMISE,topic,p,0);
        Life.remember(rope,brass.getUUID(),job.plan()==METAL?RIVAL:CONFIDENCE,topic,captain,0);
        Life.remember(brass,rope.getUUID(),job.plan()==CORD?RIVAL:CONFIDENCE,topic,captain,0);
        if(p!=null){
            Life.remember(captain,helper,PROMISE,topic,rope,0);
            Life.remember(rope,helper,offer==BOTH?GIFT:offer==CORD?SHARED:MET,topic,brass,offer==BOTH?1:0);
            Life.remember(brass,helper,offer==BOTH?SHARED:offer==METAL?SHARED:MET,topic,rope,0);
            Life.remember(p,captain,INVITED,topic);
        }
        release();
        return true;
    }
    private void release(){
        floor=floor.release();
        if(waiting)next=now();
        waiting=false;
    }
    void leave(ServerPlayer p,OathholdCitizen here){
        if(floor.player().equals(p.getUUID()) && floor.speaker().equals(here.getUUID()))release();
    }
    boolean canReadBook(ServerPlayer p,OathholdCitizen here){
        return floor.empty() || floor.holds(p.getUUID(),here.getUUID(),now());
    }
    private static final int ASK=30,EXPLAIN=31,STEP_OUT=32,QUOTE=33,CONFIRM=37;
    static final int BOOK=41,RECORD=42;
    private static FolkTalk.Choice ask(String line,int route){
        return new FolkTalk.Choice(Component.literal(line),route);
    }
    private static final FolkTalk.Choice SHOP=ask("I came about the gate book.",BOOK);
    private static final FolkTalk.Choice LEAVE=ask("I'll leave it to you.",STEP_OUT);
    private static FolkTalk.Page reply(String text,FolkTalk.Choice... choices){
        return reply(Component.literal(text),choices);
    }
    private static FolkTalk.Page reply(Component text,FolkTalk.Choice... choices){
        return new FolkTalk.Page(text,0,choices);
    }
    private static Component quoted(OathholdCitizen speaker,String line){
        var post=speaker.watch();
        return NamedTurn.line(speaker.getType(),speaker.getUUID(),post.name(),post.first(),line);
    }
    private Component heard(){
        var current=speaker;
        if(current==null)return Component.literal(story.title());
        return NamedTurn.line(current,current.watch().name(),words);
    }
    private FolkTalk.Page opinions(OathholdCitizen who){
        var other=who==rope?brass:rope;
        String why=other==rope?story.rope():story.brass();
        return reply(NamedTurn.join(NamedTurn.line(other,other.watch().name(),why),quoted(captain,story.captain())),
            ask(story.cord().proposal(),QUOTE+CORD),ask(story.metal().proposal(),QUOTE+METAL),
            ask("Could we use both? I have string.",QUOTE+BOTH),LEAVE);
    }
    private FolkTalk.Page introduce(){
        if(testing || signed)return reply(heard(),SHOP);
        if(!floor.empty())return reply(NamedTurn.join(heard(),Component.literal("Give us a moment. Someone else has the floor.")));
        if(line<3)return reply(heard(),ask("What does the captain say?",EXPLAIN),SHOP);
        return reply(heard(),ask("Could I weigh in?",ASK),ask("How did this start?",EXPLAIN),SHOP);
    }
    FolkTalk.Page page(ServerPlayer p,OathholdCitizen here,int n){
        long t=now();
        if(!near(p) || !together() || BridgeBook.meet(here)!=this || t>=started+LIMIT){
            leave(p,here);
            return reply("Gather round. We need to hear one another.",SHOP);
        }
        var id=p.getUUID();var at=here.getUUID();
        if(n==STEP_OUT){leave(p,here);return reply("All right. Give us room to try the rings.",SHOP);}
        if(testing || signed || n==FolkTalk.INTRO)return introduce();
        if(n==EXPLAIN && floor.empty()){
            if(line<3)return reply(NamedTurn.join(heard(),Component.literal("The captain hasn't had a turn yet.")),
                ask("Listen a moment.",FolkTalk.INTRO),SHOP);
            return reply(NamedTurn.join(quoted(rope,story.rope()),quoted(brass,story.brass()),
                quoted(captain,story.captain())),ask("Could I weigh in?",ASK),SHOP);
        }
        if(refuses(p)){
            leave(p,here);
            return reply("Not this time. We need to get it right between ourselves.",SHOP);
        }
        if(n==ASK && floor.empty() && line>=3){
            long latest=started+LIMIT-8-(line<4?closingTicks(story,gate.arch()):0);
            floor=floor.ask(id,at,t,latest);
            if(floor.empty())return reply("We're due back on our feet. Catch the next crossing.",SHOP);
            return opinions(here);
        }
        if(!floor.holds(id,at,t))return reply("That turn has passed. Nobody has taken anything.");
        if(n==ASK){
            floor=floor.quote(id,at,OPEN,t);
            return opinions(here);
        }
        if(n>QUOTE && n<=QUOTE+BOTH){
            int plan=n-QUOTE;
            floor=floor.quote(id,at,plan,t);
            String explanation=plan==BOTH?"We can bind both marks with one plain string from your pack.":
                "We'll take your side into account. The captain has the final say.";
            return reply(story.trial(plan).proposal()+"\n"+explanation,
                ask(plan==BOTH?"Give one plain string. Test both.":"Make that recommendation.",CONFIRM+plan),
                ask("Let me think again.",ASK),LEAVE);
        }
        if(n>CONFIRM && n<=CONFIRM+BOTH){
            int which=n-CONFIRM;
            if(!floor.accepts(id,at,which,context(),t))return reply("I need you to say which one again.",LEAVE);
            if(which==BOTH && (p.isCreative() || material(p.getInventory())<0)){
                floor=floor.quote(id,at,OPEN,t);
                return reply("Save anything marked. We need one ordinary string in Survival.",
                    ask("Try a different answer.",ASK),LEAVE);
            }
            if(!commit(p,which))return reply("Give us a moment to check the gauge.",LEAVE);
            String opening=book.plan()==which?"We'll try it.":"I hear you. We're going to try the other way first.";
            return reply(opening+" Meet us on this bridge next crossing.\n"+story.trial(book.plan()).proposal(),SHOP);
        }
        return introduce();
    }

    static FolkTalk.Page report(ServerPlayer p,OathholdCitizen here,GateHours f,FolkTalk.Page ordinary,int route){
        if(f.job()!=DRUM)return ordinary;
        var job=BridgeBook.read(here);
        if(job==null || job.plan()==OPEN || !job.helper().equals(p.getUUID()))return ordinary;
        var issue=BridgeStory.at(f.arch());
        if(route==RECORD){
            var plan=issue.trial(job.plan());
            String note=job.tested()?f.partner(ROPE).first()+" · "+plan.rope()+"\n"+
                f.partner(BRASS).first()+" · "+plan.brass()+"\n"+f.first()+" · "+plan.captain():
                "We've kept your place. On the next crossing, listen for the three calls, then stay a little longer.";
            return reply(plan.proposal()+"\n"+note,ask("Back to the watch.",FolkTalk.INTRO));
        }
        if((route==0 || route==6) && ordinary.menu().size()<6){
            var options=new java.util.ArrayList<>(ordinary.menu());
            options.add(ask("How did the test go? · "+issue.title(),RECORD));
            return new FolkTalk.Page(ordinary.words(),List.copyOf(options),ordinary.remember());
        }
        return ordinary;
    }
}
