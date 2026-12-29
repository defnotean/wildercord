package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import java.util.LinkedHashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** A birth is the evidence of parentage. A familiar movement, a nearby
 * adult or a similar coat cannot establish a family. All lasting state
 * belongs to participants' ordinary histories. */
public final class FamilyTable {
    private FamilyTable(){}
    private record Parents(UUID first,UUID second,long tick){}
    private static final class Nearby {
        static void init(){}
        static final AttachmentType<Parents> EXPECTED=AttachmentRegistry.create(
                Wildercord.id("expected_child"),b->{});
        static final AttachmentType<LinkedHashSet<UUID>> VILLAGE=AttachmentRegistry.create(
                Wildercord.id("loaded_families"),b->{});
    }
    static void init(){
        Nearby.init();
        ServerEntityEvents.ENTITY_LOAD.register((entity,level)->{
            if(entity instanceof AgeableMob child && child.hasAttached(Nearby.EXPECTED)){
                Parents parents=child.removeAttached(Nearby.EXPECTED);
                if(parents!=null && parents.tick==level.getGameTime()
                        && level.getEntity(parents.first) instanceof Animal first
                        && level.getEntity(parents.second) instanceof Animal second)
                    welcome(level,first,second,child);
            }
            if(entity instanceof Villager v)register(v);
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity,level)->{
            if(entity instanceof Villager){
                var villagers=level.getAttached(Nearby.VILLAGE);
                if(villagers!=null)villagers.remove(entity.getUUID());
            }
        });
        ServerTickEvents.END_LEVEL_TICK.register(FamilyTable::visits);
    }
    private static boolean eligible(ServerLevel level,AgeableMob actor){
        return actor.level()==level && actor.isAlive() && !actor.isRemoved()
                && !(actor instanceof Life.Journal) && !Life.temporary(actor) && Kindred.of(actor.getType()).knows();
    }
    public static void expect(ServerLevel level,Animal first,Animal second,AgeableMob child){
        if(first==second || !eligible(level,first) || !eligible(level,second) || !eligible(level,child))return;
        child.setAttached(Nearby.EXPECTED,new Parents(first.getUUID(),second.getUUID(),level.getGameTime()));
    }
    public static void welcome(ServerLevel level,AgeableMob first,AgeableMob second,AgeableMob child){
        if(!child.isBaby() || first.isBaby() || second.isBaby() || first==second || !eligible(level,first)
                || !eligible(level,second) || !eligible(level,child)
                || level.getEntity(first.getUUID())!=first || level.getEntity(second.getUUID())!=second
                || level.getEntity(child.getUUID())!=child)return;
        var a=Life.identity(first);var b=Life.identity(second);var baby=Life.identity(child);
        if(a.equals(b) || a.equals(baby) || b.equals(baby))return;
        Life.remember(child,a,BIRTH,"my_parent",second,0);
        Life.remember(child,b,BIRTH,"my_parent",first,0);
        Life.remember(first,baby,BIRTH,"my_child",second,0);
        Life.remember(second,baby,BIRTH,"my_child",first,0);
        register(child);
    }
    static void register(Mob child){
        if(child.getType()!=EntityTypes.VILLAGER || !(child.level() instanceof ServerLevel level))return;
        for(var event:Life.history(child).memories()){
            if(event.what()==BIRTH && event.subject().equals("my_parent")){
                level.getAttachedOrCreate(Nearby.VILLAGE,LinkedHashSet::new).add(child.getUUID());
                return;
            }
        }
    }
    static void loss(ServerLevel level,Villager fallen,LivingEntity cause){
        if(fallen.getType()!=EntityTypes.VILLAGER || Life.history(fallen).memories().isEmpty())return;
        var lost=Life.identity(fallen);
        for(var witness:level.getEntitiesOfClass(Villager.class,fallen.getBoundingBox().inflate(10,4,10),
                v->v!=fallen && v.getType()==EntityTypes.VILLAGER && v.isAlive() && !v.isSleeping()
                        && !v.isNoAi() && v.distanceToSqr(fallen)<100)){
            boolean parent=Life.history(witness).raisedBy(lost);
            if(!parent && !Life.history(fallen).raisedBy(Life.identity(witness)) || !witness.hasLineOfSight(fallen))continue;
            boolean saw=cause!=null && !Life.temporary(cause) && cause!=witness && cause!=fallen
                    && cause.distanceToSqr(witness)<=144 && !cause.isInvisible() && witness.hasLineOfSight(cause);
            Life.remember(witness,lost,LOSS,parent?"lost_parent":"lost_child",saw?cause:null,0);
            if(saw)Life.remember(witness,cause,FRIGHT,"saw_loss");
        }
    }
    private static void visits(ServerLevel level){
        if(level.getGameTime()%20!=0)return;
        var queue=level.getAttached(Nearby.VILLAGE);
        if(queue==null || queue.isEmpty() || !level.getGameRules().get(GameRules.MOB_GRIEFING))return;
        // Only children of witnessed births, limited to two local
        // checks per second regardless of the village population.
        int budget=Math.min(2,queue.size());
        while(budget-->0){
            var id=queue.removeFirst();
            if(level.getEntity(id) instanceof Villager v && v.isAlive()){
                queue.add(id);
                visit(level,v);
            }
        }
    }
    private static boolean free(Villager v){
        if(v.getType()!=EntityTypes.VILLAGER || !v.isAlive() || v.isRemoved() || v.isNoAi() || v.isSleeping()
                || v.isPassenger() || v.isUsingItem() || v.isTrading() || v.isOnFire() || v.hurtTime>0
                || v.getTarget()!=null || v.getLastHurtByMob()!=null && v.tickCount-v.getLastHurtByMobTimestamp()<160
                || LocalFolk.forSite(v.entityTags())!=LocalFolk.NONE || RoadHand.look(v)!=null)return false;
        var mind=v.getBrain();
        return !mind.isActive(Activity.PANIC) && !mind.isActive(Activity.RAID) && !mind.isActive(Activity.PRE_RAID)
            && !mind.isActive(Activity.WORK) && !mind.isActive(Activity.HIDE)
            && !mind.hasMemoryValue(MemoryModuleType.BREED_TARGET)
            && !mind.hasMemoryValue(MemoryModuleType.INTERACTION_TARGET);
    }
    static boolean recentlyFed(LifeHistory book,long now){
        for(var memory:book.memories())if(memory.what()==FED && memory.subject().equals("family_loaf")
                && now-memory.when()<12000)return true;
        return false;
    }
    static boolean willing(LifeHistory.Tie tie,int compassion,int loyalty,boolean forChild){
        return tie.fear()<10 && tie.resentment()<12 && tie.trust()>0
                && compassion+loyalty/2+tie.affection()>(forChild?37:55);
    }
    private static void visit(ServerLevel level,Villager child){
        if(!free(child))return;
        boolean need=child.wantsMoreFood() && !recentlyFed(Life.history(child),level.getGameTime());
        boolean offer=!child.isBaby() && child.hasExcessFood();
        if(!need && !offer)return;
        var book=Life.history(child);
        for(var parent:level.getEntitiesOfClass(Villager.class,child.getBoundingBox().inflate(2.5),
                v->v!=child && v.distanceToSqr(child)<=6.25 && book.raisedBy(Life.identity(v)))){
            if(!free(parent) || parent.isBaby() || !child.hasLineOfSight(parent) || !parent.hasLineOfSight(child))continue;
            if(need && parent.hasExcessFood() && pass(parent,child,true))return;
            if(offer && parent.wantsMoreFood() && !recentlyFed(Life.history(parent),level.getGameTime())
                    && pass(child,parent,false))return;
        }
    }
    private static void glance(Villager self,Villager kin){
        var brain=self.getBrain();
        if(!brain.hasMemoryValue(MemoryModuleType.LOOK_TARGET))
            brain.setMemoryWithExpiry(MemoryModuleType.LOOK_TARGET,new EntityTracker(kin,true),24);
    }
    private static boolean pass(Villager giver,Villager receiver,boolean forChild){
        if(!willing(Life.toward(giver,Life.identity(receiver)),Life.trait(giver,COMPASSION),
                Life.trait(giver,LOYALTY),forChild))return false;
        var from=giver.getInventory();
        var to=receiver.getInventory();
        var loaf=new ItemStack(Items.BREAD);
        if(!to.canAddItem(loaf))return false;
        for(int slot=0;slot<from.getContainerSize();slot++){
            var stack=from.getItem(slot);
            if(!ItemStack.isSameItemSameComponents(stack,loaf))continue;
            var gift=from.removeItem(slot,1);
            if(gift.isEmpty())return false;
            var refused=to.addItem(gift);
            if(!refused.isEmpty()){
                from.addItem(refused);
                return false;
            }
            glance(giver,receiver);glance(receiver,giver);
            if(giver.level() instanceof ServerLevel level){
                var hand=giver.getEyePosition().lerp(receiver.getEyePosition(),.65).add(0,-.26,0);
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM,Items.BREAD),
                        hand.x,hand.y,hand.z,4,.084,.07,.084,.014);
            }
            Life.remember(giver,Life.identity(receiver),SHARED,forChild?"for_my_child":"for_my_parent",null,1);
            Life.remember(receiver,giver,FED,"family_loaf");
            return true;
        }
        return false;
    }
}
