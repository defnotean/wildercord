package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.Comparator;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadCompany.*;

/** Visits never require a quest, calendar or an always-ticking world.
 * A morning promise belongs to the two people who made it. Each can
 * discover what happened on a later visit after ordinary chunk unload. */
record RoadCall(UUID worker,UUID guest,String job,String world,long dawn,long until) {
    static final Codec<RoadCall> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("worker").forGetter(RoadCall::worker),
        UUIDUtil.CODEC.fieldOf("guest").forGetter(RoadCall::guest),
        Codec.string(1,32).fieldOf("job").forGetter(RoadCall::job),
        Codec.string(1,256).fieldOf("level").forGetter(RoadCall::world),
        Codec.LONG.fieldOf("dawn").forGetter(RoadCall::dawn),
        Codec.LONG.fieldOf("until").forGetter(RoadCall::until)
    ).apply(i,RoadCall::new));
    private static final class Plans {
        private static final AttachmentType<RoadCall> PLANS=AttachmentRegistry.create(
                Wildercord.id("road_morning"),b->b.persistent(CODEC).copyOnDeath());
        private static final AttachmentType<Long> GREET=AttachmentRegistry.create(
                Wildercord.id("road_welcome"),b->{});
        private static final AttachmentType<Long> APPROACH=AttachmentRegistry.create(
                Wildercord.id("road_approach"),b->{});
        static void register(){}
    }
    private static final String PROMISED="road.morning";

    static RoadCall morning(UUID host,UUID friend,String role,String dimension,long clock){
        long dawn=(Math.floorDiv(clock,24000)+1)*24000;
        return new RoadCall(host,friend,role,dimension,dawn,dawn+6000);
    }
    boolean ready(long clock){return clock>=dawn && clock<until;}

    static boolean unresolved(Mob m,ServerPlayer p){
        var story=Life.history(m);
        var who=Life.identity(p);
        var missed=story.last(who,FORGOT);
        var sorry=story.last(who,APOLOGY);
        return missed!=null && missed.subject().equals(PROMISED) && (sorry==null || missed.when()>sorry.when());
    }

    static String repair(Mob m,ServerPlayer p){
        if(!near(p,m) || !unresolved(m,p))return "changed";
        Life.remember(m,p,APOLOGY,PROMISED);
        Life.remember(p,m,APOLOGY,PROMISED);
        changed(m);
        return "peace";
    }

    static LifeHistory.@Nullable Memory memory(Mob actor,ServerPlayer p,RoadHand job){
        var stories=Life.history(actor).memories();
        String prefix="road."+job.id+".";
        UUID player=Life.identity(p);
        for(int i=stories.size()-1;i>=0;i--){
            var memory=stories.get(i);
            if(memory.other().equals(player) && memory.subject().startsWith(prefix)
                    && (memory.what()==TRIP || memory.what()==SHARED || memory.what()==TRAINED))return memory;
        }
        return null;
    }

    /** Never reveal a different visitor's name or history to this one. */
    static @Nullable RoadCall check(Mob m,RoadHand role,ServerPlayer p){
        var date=m.getAttached(Plans.PLANS);
        long now=p.level().getOverworldClockTime();
        if(date!=null){
            boolean current=date.worker.equals(m.getUUID()) && date.job.equals(role.id)
                    && date.world.equals(dimension(p.level()));
            if(!current || now>=date.until){
                if(current)Life.remember(m,date.guest,FORGOT,PROMISED,null,0);
                m.removeAttached(Plans.PLANS);
                changed(m);
                date=null;
            }
        }
        var mine=p.getAttached(Plans.PLANS);
        if(mine!=null && (now>=mine.until || mine.worker.equals(m.getUUID()) && !mine.equals(date)))
            p.removeAttached(Plans.PLANS);
        return date;
    }

    static String promise(Mob m,RoadHand job,ServerPlayer p){
        if(!near(p,m) || !free(m) || trip(m)!=null || RoadHand.look(m)!=job
                || memory(m,p,job)==null || unresolved(m,p))return "changed";
        if(check(m,job,p)!=null || p.hasAttached(Plans.PLANS))return "booked";
        var date=morning(m.getUUID(),p.getUUID(),job.id,dimension(p.level()),p.level().getOverworldClockTime());
        m.setAttached(Plans.PLANS,date);
        p.setAttached(Plans.PLANS,date);
        Life.remember(m,p,INVITED,PROMISED);
        changed(m);
        return "promised";
    }

    static String decline(Mob m,RoadHand job,ServerPlayer p){
        var date=check(m,job,p);
        if(!near(p,m) || date==null || !date.guest.equals(p.getUUID()) || !date.equals(p.getAttached(Plans.PLANS)))
            return "changed";
        m.removeAttached(Plans.PLANS);
        p.removeAttached(Plans.PLANS);
        // Giving notice keeps trust intact without paying out the
        // substantial relationship gain for a completed outing.
        Life.remember(m,p,REFUSED,"road.notice");
        changed(m);
        return "notice";
    }

    static void met(Mob m,RoadHand job,ServerPlayer p){
        var date=check(m,job,p);
        if(date==null || !date.ready(p.level().getOverworldClockTime()) || !date.guest.equals(p.getUUID())
                || !date.equals(p.getAttached(Plans.PLANS)))return;
        m.removeAttached(Plans.PLANS);
        p.removeAttached(Plans.PLANS);
        Life.remember(m,p,KEPT,PROMISED);
        Life.remember(p,m,KEPT,PROMISED);
        changed(m);
    }

    static void init(){
        Plans.register();
        // One staggered, local search per visitor every two seconds.
        // No scan over unloaded workers or all pairs of residents.
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers())
                if(Math.floorMod(server.getTickCount()+p.getId(),40)==0)nearby(p);
        });
    }

    static void nearby(ServerPlayer p){
        var l=p.level();
        long now=l.getGameTime();
        if(!visitor(p) || !daytime(l) || p.isPassenger() || p.hurtTime>0 || booked(p)
                || p.containerMenu!=p.inventoryMenu || p.getAttachedOrElse(Plans.GREET,0L)>now
                || FolkTalk.inConversation(p) || Utterance.listening(p))return;
        var expected=p.getAttached(Plans.PLANS);
        if(expected!=null && l.getOverworldClockTime()>=expected.until){
            p.removeAttached(Plans.PLANS);
            expected=null;
        }
        if(expected==null && Life.history(p).memories().stream().noneMatch(h->h.subject().startsWith("road.")))return;
        var workers=l.getEntitiesOfClass(AbstractVillager.class,p.getBoundingBox().inflate(11,4,11),
            m->RoadHand.look(m)!=null && trip(m)==null && free(m) && p.hasLineOfSight(m) && m.distanceToSqr(p)<=121);
        workers.sort(Comparator.comparingDouble(m->m.distanceToSqr(p)));
        for(var m:workers){
            var job=RoadHand.look(m);
            if(job==null)continue;
            var date=check(m,job,p);
            long clock=l.getOverworldClockTime();
            boolean waiting=date!=null && date.ready(clock);
            if(waiting && !date.guest.equals(p.getUUID()))continue;
            var memory=memory(m,p,job);
            if(memory==null && !waiting)continue;
            var tie=Life.toward(m,Life.identity(p));
            if(tie.fear()>=10 || tie.resentment()>=12 || unresolved(m,p))continue;
            var invited=Life.history(m).last(Life.identity(p),INVITED);
            if(waiting){
                if(invited!=null && invited.subject().equals("road.dawn."+date.dawn))continue;
            }else{
                if(date!=null || expected!=null || now-memory.when()<1600
                        || invited!=null && now-invited.when()<18000)continue;
            }
            double dist=m.distanceToSqr(p);
            if(dist>25){
                // Come part of the way. Never pull the visitor into a
                // conversation, override a trade or chase across a village.
                if(!waiting && !tie.warm() && Life.trait(m,Temperament.Trait.SOCIABILITY)<49)continue;
                if(m.getAttachedOrElse(Plans.APPROACH,0L)>now)continue;
                m.setAttached(Plans.APPROACH,now+480);
                if(m instanceof Villager v)v.getBrain().setMemory(MemoryModuleType.WALK_TARGET,
                        new WalkTarget(p.blockPosition(),.51F,3));
                else m.getNavigation().moveTo(p.getX(),p.getY(),p.getZ(),.58F);
                return;
            }
            m.getLookControl().setLookAt(p,31,24);
            LocalFolk.greet(m,true);
            Life.remember(m,p,INVITED,waiting?"road.dawn."+date.dawn:"road.visit");
            p.setAttached(Plans.GREET,now+320);
            if(waiting)tell(m,job,p,"dawn");
            else if(memory.what()==TRAINED && RoadCraft.forHand(job).recognizes(p.getInventory(),job,name(m,job),
                    p.getGameProfile().name()))tell(m,job,p,job.id+".recognize");
            else tell(m,job,p,job.id+".invite");
            return;
        }
    }
}
