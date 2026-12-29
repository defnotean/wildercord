package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;
import static dev.wildercord.world.sites.oathhold.WindowScene.*;

/** One conversation shared by exactly two neighbours and, if both
 * agree, one visitor. Closing a menu leaves the remaining lines intact.
 * Neither the meeting nor an unconfirmed player choice survives a load. */
final class WindowCall {
    static final int ORDINARY=20,ASK=21,EXPLAIN=22,FIRST=23,SECOND=24,PUSH=25,LISTEN=26;
    private final OathholdCitizen maker,visitor;
    private final Lane lane;
    private final BlockPos window;
    private final long round;
    private final @Nullable WindowOrder order;
    private final long token;
    private WindowScene scene;
    private long began,until,checked=Long.MIN_VALUE;
    private int paused;
    private @Nullable UUID seat;
    private @Nullable OathholdCitizen host;
    private boolean welcomed;

    private WindowCall(OathholdCitizen a,OathholdCitizen b,Lane l,BlockPos desk,long now,
                       WindowScene scene,@Nullable WindowOrder job){
        maker=a;visitor=b;lane=l;window=desk;order=job;round=a.errand.round(now);
        token=a.getRandom().nextLong()|1;
        play(scene,now);
    }
    static @Nullable WindowCall of(OathholdCitizen person){
        return person.windowShift==null?null:person.windowShift.call;
    }
    private static long day(OathholdCitizen actor){
        return WindowOrder.day(actor.level().getOverworldClockTime());
    }
    static boolean meet(OathholdCitizen a,OathholdCitizen b,Lane l,long now){
        if(a.windowShift==null || b.windowShift==null || of(a)!=null || of(b)!=null
                || a.errand==null || b.errand==null || !a.errand.keeper() || b.errand.keeper())return false;
        var desk=a.errand.marker(a.workplace(),now);
        if(!desk.equals(b.errand.marker(b.workplace(),now)))return false;
        var job=WindowOrder.at(a,desk);
        var peer=WindowOrder.at(b,desk);
        WindowScene scene;
        if(job==null){
            // Spread first requests across visits. Keep the existing
            // lighter counter tales between jobs, including quiet days.
            if(peer!=null || a.errand.story(now)==Math.floorMod(a.getUUID().hashCode(),3)
                    || WindowOrder.of(a).size()>=2 || WindowOrder.of(b).size()>=2
                    || WindowOrder.empty(a.getInventory())<0)return false;
            scene=QUESTION;
        }else{
            if(!job.equals(peer) || !job.belongs(a.getUUID(),b.getUUID(),l.trade()))return false;
            scene=job.next(day(a));
            // Don't animate the generic handoff ahead of an outstanding
            // delivery or when there is nowhere to put the parcel.
            if(scene==PASSING)return job.stage()==WindowOrder.WAITING;
            if(scene.delivery() && (job.find(a.getInventory())<0 || WindowOrder.empty(b.getInventory())<0))return true;
            if(!scene.delivery() && job.find(b.getInventory())<0)return false;
        }
        var call=new WindowCall(a,b,l,desk,now,scene,job);
        a.windowShift.call=call;b.windowShift.call=call;
        return true;
    }
    private void play(WindowScene next,long tick){
        scene=next;began=tick;
        maker.walkAbout(next.beginAt(tick,lane.trade(),true));
        visitor.walkAbout(next.beginAt(tick,lane.trade(),false));
    }
    private OathholdCitizen other(OathholdCitizen here){return here==maker?visitor:maker;}
    private long now(){return maker.level().getGameTime();}
    private boolean ready(OathholdCitizen actor,long t){
        var route=actor.errand;
        if(route==null || !actor.isAlive() || actor.isRemoved() || actor.hurtTime>0 || !actor.freeForWork()
                || actor.getTarget()!=null || actor.isInvisible() || of(actor)!=this
                || route.round(t)!=round || route.phase(t)>=END || !route.lane(t).equals(lane))return false;
        var feet=route.standingAt(actor.workplace(),lane);
        return actor.distanceToSqr(feet.getX()+.5,feet.getY(),feet.getZ()+.5)<.41;
    }
    private boolean together(long t){
        return t>=began && maker.level()==visitor.level() && ready(maker,t) && ready(visitor,t)
            && maker.distanceToSqr(visitor)<8.6 && Math.abs(maker.getY()-visitor.getY())<.42
            && maker.hasLineOfSight(visitor) && visitor.hasLineOfSight(maker)
            && open(maker.level().getOverworldClockTime()) && maker.level().hasChunkAt(window)
            && maker.level().getBlockState(window).is(Blocks.CHISELED_TUFF_BRICKS)
            && maker.level().getBlockState(window.offset(-lane.side(),0,0)).is(RoyalMasonry.BRASS);
    }
    private boolean close(ServerPlayer p){
        return p.level()==maker.level() && p.isAlive() && !p.isSpectator() && !p.isInvisible()
            && p.distanceToSqr(maker)<=25 && p.distanceToSqr(visitor)<=25
            && p.hasLineOfSight(maker) && p.hasLineOfSight(visitor)
            && maker.hasLineOfSight(p) && visitor.hasLineOfSight(p)
            && maker.willing(p) && visitor.willing(p);
    }
    boolean admits(ServerPlayer p,OathholdCitizen here){
        return seat==null || seat.equals(p.getUUID()) && here==host;
    }
    long context(){return token;}
    void end(){
        if(of(maker)==this){maker.windowShift.call=null;maker.walkAbout(0);}
        if(of(visitor)==this){visitor.windowShift.call=null;visitor.walkAbout(0);}
        seat=null;host=null;
    }
    private void resume(long t){
        seat=null;host=null;welcomed=false;
        play(QUESTION,t-paused);
    }
    void leave(ServerPlayer p,OathholdCitizen here){
        if(here==host && p.getUUID().equals(seat))resume(now());
    }
    private @Nullable ServerPlayer listener(){
        return seat==null?null:maker.level().getServer().getPlayerList().getPlayer(seat);
    }
    LivingEntity focus(OathholdCitizen here){
        var p=listener();
        return p==null?other(here):p;
    }
    // One shared transition even when both goals tick on the same frame.
    boolean tick(long t){
        if(checked==t)return of(maker)==this;
        checked=t;
        if(!together(t)){end();return false;}
        if(seat!=null){
            var p=listener();
            if(p!=null && t<until && close(p) && FolkTalk.listening(p,host))return true;
            resume(t);
            return true;
        }
        long age=t-began;
        if(scene.delivery() && age==CONTACT && !order.deliver(maker,visitor,day(maker))){
            end();return false;
        }
        if(age<scene.end())return true;
        if(scene==QUESTION && agree(null,natural(),false,t))return true;
        if(scene==WEEK || scene==RESULT)order.returnVisit(maker,visitor,day(maker));
        end();
        return false;
    }
    private boolean natural(){
        var guest=Life.toward(visitor,maker.getUUID());
        var keeper=Life.toward(maker,visitor.getUUID());
        int venture=Life.trait(visitor,CURIOSITY)+Life.trait(maker,AMBITION)+guest.trust()+keeper.respect()/2;
        int careful=Life.trait(visitor,CAUTION)+Life.trait(maker,PATIENCE)+guest.resentment()+keeper.fear();
        return venture>careful;
    }
    private boolean agree(@Nullable ServerPlayer p,boolean change,boolean pushed,long t){
        var job=new WindowOrder(maker.getUUID(),visitor.getUUID(),maker.neighbourName(),visitor.neighbourName(),
            window,lane.trade().ordinal(),change,p==null?LifeHistory.NONE:p.getUUID(),pushed,
            day(maker),0,WindowOrder.WAITING);
        if(!job.accept(maker,visitor,p))return false;
        seat=null;host=null;welcomed=false;
        play(change?ADAPT:AGREE,t);
        return true;
    }
    private static Choice ask(String label,int route){return new Choice(Component.literal(label),route);}
    private static Page say(String text,Choice... choices){return new Page(Component.literal(text),0,choices);}
    private static final Choice SHOP=ask("I came about something else.",ORDINARY);
    private static final Choice BACK=ask("I'll let you finish.",LISTEN);
    private String word(int elapsed){
        int turn=Math.clamp(elapsed/CHANGE,0,scene.spoken()/CHANGE-1);
        String name=(turn%2==0?visitor:maker).neighbourName();
        return name+" · "+scene.line(lane.trade(),turn);
    }
    static boolean privateMatter(LifeHistory.Tie tie){
        return tie.fear()>=10 || tie.resentment()>=10 || tie.trust()<=-5;
    }
    private boolean refuse(ServerPlayer p){
        return privateMatter(Life.toward(maker,p.getUUID())) || privateMatter(Life.toward(visitor,p.getUUID()));
    }
    private Page options(OathholdCitizen here,boolean more){
        var story=WindowStory.at(lane.trade());
        var partner=other(here);
        String line=more?partner.neighbourName()+" · "+(partner==maker?story.maker():story.customer())
            :"Go on. "+(here==maker?story.maker():story.customer());
        Choice follow=more?ask("What do you think?",ASK):ask("And "+partner.neighbourName()+"?",EXPLAIN);
        return say(line,ask(story.first().suggest(),FIRST),ask(story.second().suggest(),SECOND),follow,
            ask("You're paying. Make them do it your way.",PUSH),BACK);
    }
    Page page(ServerPlayer p,OathholdCitizen here,int route){
        long t=now();
        if(!admits(p,here))return say("Just a moment. We're listening to someone.");
        if(!together(t)){end();return say("We've lost each other. Try the window again.",SHOP);}
        if(seat!=null && t>=until){
            leave(p,here);
            return say("We're nearly out of time. We'll sort this out between us.",SHOP);
        }
        if(!close(p)){
            leave(p,here);
            return say("Come round this side. We both need to see you.",SHOP);
        }
        if(scene!=QUESTION){
            if(t-began>=scene.spoken())return say("Both hands full. Give us a moment.",SHOP);
            return say(word((int)(t-began)),SHOP);
        }
        if(route==LISTEN){
            leave(p,here);
            return say("Thank you. Now, where were we?",SHOP);
        }
        if(seat==null){
            if(route!=FolkTalk.INTRO || t-began>=QUESTION.end())return say("You're just in time to hear the answer.",SHOP);
            paused=(int)(t-began);
            int left=END-maker.errand.phase(t)-(QUESTION.end()-paused)-AGREE.end()-16;
            if(left<50)return say("We're due back. Catch us next time.",SHOP);
            seat=p.getUUID();host=here;until=t+Math.min(left,480);
            maker.walkAbout(cue(t,Act.COUNTER,lane.trade(),0,true));
            visitor.walkAbout(cue(t,Act.BROWSE,lane.trade(),0,false));
        }
        if(route==FolkTalk.INTRO)return say(word(paused),ask("May I join you?",ASK),BACK,SHOP);
        if(refuse(p)){
            leave(p,here);
            return say("No. That's between the two of us.",SHOP);
        }
        if(route==ASK){welcomed=true;return options(here,false);}
        if(!welcomed)return say("Give us a moment.",BACK);
        if(route==EXPLAIN)return options(here,true);
        if(route!=FIRST && route!=SECOND && route!=PUSH)return say("Which did you mean?",BACK);
        boolean pressed=route==PUSH;
        boolean change=pressed?natural():route==SECOND;
        if(!agree(p,change,pressed,t)){
            resume(t);
            return say("We've no room to take that on today.",SHOP);
        }
        String wording=pressed?"Don't set us against each other. We'll take a day to think, then meet the day after tomorrow."
            :"Give us until tomorrow. Come back a week after the handover. We'll put aside a sample for you.";
        return say(wording+"\n"+LaneTrade.at(lane.trade()).sign()+" "+SupperBook.address(window),SHOP);
    }
}
