package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.BreadPass.Turn.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.DUTY;

/** A question is audible immediately. Only a reply can commit both
 * calendars. No live entity or pending question is saved. */
final class CounterAsk {
    static final int REPLY=79,END=REPLY+84;
    private final UUID buyer,guest;
    private final LastHeel original,first,second;
    private final @Nullable LastHeel prior;
    private final long began;
    private long left,right;
    private boolean answered;

    CounterAsk(AfterWork a,AfterWork b,LastHeel original,LastHeel first,LastHeel second){
        buyer=a.actor.getUUID();guest=b.actor.getUUID();
        this.original=original;this.first=first;this.second=second;prior=b.supper;
        began=a.actor.level().getGameTime();
        a.question=b.question=this;
        turn(a,b,began);
        LandingMeal.say(a,"I've got a loaf. Meet me upstairs for the heel after work?");
    }
    private void turn(AfterWork a,AfterWork b,long now){
        left=BreadPass.cue(b.actor.getId(),now,answered?LISTEN:SPEAK);
        right=BreadPass.cue(a.actor.getId(),now,answered?SPEAK:LISTEN);
        a.actor.doorstep(left);b.actor.doorstep(right);
        a.actor.getLookControl().setLookAt(b.actor,35,17);
        b.actor.getLookControl().setLookAt(a.actor,35,17);
    }
    private void clear(@Nullable AfterWork day){
        if(day==null || day.question!=this)return;
        day.question=null;
        var p=day.actor;
        if(p.doorstep()==(buyer.equals(p.getUUID())?left:right))p.doorstep(0);
    }
    static boolean canAnswer(long age,long sky,LastHeel plan,@Nullable LastHeel present,
                             @Nullable LastHeel other,int stock){
        return age==REPLY && present==plan && plan.state()==LastHeel.LOOK && (other==null || !other.busy(sky)) &&
            sky>=plan.bought() && sky<plan.evening() && stock>0;
    }
    private boolean together(AfterWork a,AfterWork b,long sky){
        var p=a.actor;var q=b.actor;
        if(!LastHeel.ready(a) || !LastHeel.ready(b) || b.goal()!=DUTY || !PostNews.atPost(q) ||
                p.doorstep()!=left || q.doorstep()!=right || p.hurtTime!=0 || q.hurtTime!=0 ||
                p.distanceToSqr(q)>15 || Math.abs(p.getY()-q.getY())>.55 ||
                !p.hasLineOfSight(q) || !q.hasLineOfSight(p))return false;
        if(a.market==null?a.goal()!=DUTY || !PostNews.atPost(p):!a.market.atStop())return false;
        if(sky<original.bought() || sky>=Math.min(first.evening(),second.evening()))return false;
        return answered?a.supper==first && b.supper==second:a.supper==original && b.supper==prior;
    }
    void tick(ServerLevel level,AfterWork day){
        boolean asking=day.actor.getUUID().equals(buyer);
        var link=level.getEntity(asking?guest:buyer);
        var peer=link instanceof OathholdCitizen q?q.day():null;
        long now=level.getGameTime(),age=now-began;
        if(age<0 || age>=END || peer==null || peer.question!=this){
            clear(day);clear(peer);return;
        }
        // The same owner advances both sides regardless of entity order.
        if(!asking)return;
        long sky=level.getOverworldClockTime();
        if(!together(day,peer,sky)){
            clear(day);clear(peer);return;
        }
        if(!answered && age>=REPLY){
            if(!canAnswer(age,sky,original,day.supper,peer.supper,TwoLoaves.loaves(day.actor.getInventory())) ||
                    !first.matches(second,buyer,guest)){
                clear(day);clear(peer);return;
            }
            answered=true;
            day.supper=first;peer.supper=second;
            turn(day,peer,now);
            Life.remember(day.actor,peer.actor,PROMISE,"the heel upstairs");
            Life.remember(peer.actor,day.actor,INVITED,"the heel upstairs");
            LandingMeal.say(peer,"Yes, please. Try to leave me some crust on the way up.");
        }else if(age%7==0){
            day.actor.getLookControl().setLookAt(peer.actor,33,16);
            peer.actor.getLookControl().setLookAt(day.actor,33,16);
        }
    }
}
