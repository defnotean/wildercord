package dev.wildercord.aura.world;

import dev.wildercord.cooking.Meals;
import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.oathhold.SecondHelping;
import java.util.Comparator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/** A pair of friends stop where they really are for a few bites.
 * The food, answer and trust change together on the server. The pose
 * expires and cannot consume a second gift on reload or chunk return. */
public final class SharedPlate {
    public static final int LENGTH=112;
    private @Nullable LivingEntity companion;
    private String response="";
    private long start;

    static long show(SchoolDish d,long time,boolean second){
        return time<<6|(second?32:0)|(d.school+1);
    }
    public static long begin(long pose){return pose>>>6;}
    public static boolean other(long pose){return (pose&32)!=0;}
    public static @Nullable SchoolDish dish(long pose,long now){
        int code=(int)pose&31;
        long age=now-begin(pose);
        return code<1 || code>SchoolDish.ALL.size() || age<0 || age>=LENGTH?null:SchoolDish.of(code-1);
    }
    static int strength(boolean familiar,boolean first){
        return familiar && first?100:0;
    }

    private static boolean free(SectMember m){
        return m.resident() && m.isAlive() && !m.busy() && !m.onDuty(m.level().getOverworldClockTime())
            && !m.isSleeping() && !m.isPassenger() && !m.isInWater() && m.plate()==0 &&
            m.duty()!=SectDuty.SLEEP && m.duty()!=SectDuty.SNOOZE && m.duty()!=SectDuty.EAT
            && m.speechEnd()<=m.level().getGameTime() && !m.life().full()
            && !m.life().ateRecently(m.level().getGameTime());
    }
    private static @Nullable SectMember invite(SectMember host){
        // Never feed an unloaded friend, steal another conversation
        // or reach through a dormitory wall to share a plate.
        var world=host.level();
        return world.getEntitiesOfClass(SectMember.class,host.getBoundingBox().inflate(4.25,1.5,4.25),
            mate->mate!=host && mate.person()!=host.person() && mate.school()==host.school() &&
                mate.address()==host.address() && mate.campus()==host.campus() && free(mate)
                && mate.distanceToSqr(host)<16 && mate.hasLineOfSight(host)).stream()
            .max(Comparator.comparingDouble(mate->host.friends().affinity(mate.person())-.86*host.distanceToSqr(mate)))
            .orElse(null);
    }

    static void serve(SectMember a,ServerPlayer p,ItemStack item,Meals.StreetMeal meal){
        if(!p.isAlive() || p.isSpectator() || p.level()!=a.level() || item.isEmpty() || item.getItem()!=meal ||
            p.getMainHandItem()!=item || p.distanceToSqr(a)>36 || !p.hasLineOfSight(a))return;
        if(!a.resident() || Friendship.of(p,a).affinity()<8){
            p.sendOverlayMessage(Component.literal("Get to know each other first. Talk with an empty hand."));
            return;
        }
        if(!free(a)){
            String reason=a.life().full() || a.life().ateRecently(a.level().getGameTime())?
                "I've just eaten. Save it for later.":"I'll need a free moment. Keep it for me.";
            p.sendOverlayMessage(Component.literal(reason));
            return;
        }
        long now=a.level().getGameTime();
        var d=meal.dish;
        var b=invite(a);
        boolean home=a.school()==d.school;
        if(!a.life().feed(b==null?8:5,now))return;
        item.consume(1,p);
        boolean first=Friendship.record(p,a,Friendship.Part.KITCHEN,home?5:2,0);
        a.life().improve(strength(home,first),now);
        dev.wildercord.world.sites.oathhold.CourtMap.visit(p,a);
        String answer=SecondHelping.deliver(p,a,d);
        if(answer.isEmpty())answer=home?remark(a.person()):"I've never tasted anything from "+d.hall()+" quite like this.";
        var words=Component.literal(answer);
        p.sendSystemMessage(a.getName().copy().append("   ").append(words));
        if(b!=null && b.life().feed(5,now)){
            SectFriends.exchange(a.friends(),b.friends(),-2-now,3);
            a.lunch.begin(a,d,b,false,"");
            b.lunch.begin(b,d,a,true,remark(b.person()));
        }else a.lunch.begin(a,d,p,false,"");
        a.tell(words,now+66);
    }
    static String remark(SectCast who){
        return switch(who){
            case NOVICE -> "I kept you the biggest piece.";
            case COPYIST -> "Oh no, my cuffs. Will it wash out?";
            case ORCHARD -> "Take another bite. I'll stand watch.";
            case SPRINTER -> "I ran the last lap just thinking of this.";
            case VOTARY -> "I'll leave a crumb on the step for luck.";
            case RUNNER -> "It came all that way in one piece?";
            case SLEEPER -> "I was dreaming about breakfast.";
            case DANCER -> "Try to balance it on your palm.";
            case HERBALIST -> "Close your eyes. What do you smell?";
            case WANDERER -> "That's the street next to the clock!";
            case ANGLER -> "I can taste the salt from here.";
            case READER -> "My book can wait a minute.";
            case INTERMEDIATE -> "I'll wash up if you fetch the tea.";
            case INNER -> "Here, take the first bite.";
            case RINGER -> "I'm going to let the bell wait.";
            case SENTINEL -> "Even the gate smells good now.";
            case INSTRUCTOR -> "Careful. The centre stays hot.";
            case ELDER -> "They've changed the wrapping again.";
            case ARCHIVIST -> "Someone needs to write this one down.";
            case SWEEPER -> "Crumbs. I'll come back with a brush.";
            case GARDENER -> "You brought some for me too?";
        };
    }
    private void begin(SectMember a,SchoolDish d,LivingEntity with,boolean other,String reply){
        start=a.level().getGameTime();
        companion=with;
        response=reply;
        a.life().brighten(start);
        a.updateFitness();
        a.getNavigation().stop();
        a.attend(SectDuty.EAT);
        a.plate(show(d,start,other));
    }

    boolean tick(SectMember a,long now){
        if(a.plate()==0)return false;
        long age=now-start;
        if(age<0 || age>=LENGTH || a.isSleeping() || a.isPassenger()){
            a.plate(0);
            companion=null;
            return false;
        }
        if(companion!=null && companion.isAlive() && a.level()==companion.level() && companion.distanceToSqr(a)<49){
            double x=companion.getX()-a.getX(),z=companion.getZ()-a.getZ();
            float target=(float)toDegrees(atan2(-x,z));
            a.face(net.minecraft.util.Mth.rotLerp(.214F,a.getYRot(),target));
            a.getLookControl().setLookAt(companion,25,14);
        }
        if(age==67 && !response.isEmpty())a.tell(Component.literal(response),now+49);
        int delay=other(a.plate())?10:0;
        if(age-delay==31 || age-delay==72)a.playSound(SoundEvents.GENERIC_EAT.value(),.38F,1.07F+a.seat()*.009F);
        return true;
    }
}
