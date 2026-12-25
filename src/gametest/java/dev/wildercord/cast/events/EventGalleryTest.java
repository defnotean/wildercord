package dev.wildercord.cast.events;

import dev.wildercord.cast.CastLock;
import dev.wildercord.cast.RuneBolt;
import dev.wildercord.cast.Runebound;
import dev.wildercord.gametest.TimedGallery;
import dev.wildercord.player.WildercordAttachments;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Every field hits and misses in separate exchanges. The rival's equipment,
 * interruptions on live casts, and the three actual axe paths are independent
 * checks. An untagged mob gets no replacement goal or attachment. */
public final class EventGalleryTest extends TimedGallery {
    private EventLeader role;
    private EventLeader.Move plan;
    private EventDuel duel;
    private boolean wall;
    private int bolts,breaks;

    @Override protected void record(){
        server(()->{
            var plain=net.minecraft.world.entity.EntityTypes.VINDICATOR.create(level,
                net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            check(plain!=null,"No ordinary guard");
            int count=plain.getGoalSelector().getAvailableGoals().size();
            EventDuel.install(plain);
            check(count==plain.getGoalSelector().getAvailableGoals().size()
                && !plain.hasAttached(WildercordAttachments.LEADER_POSE),"Altered ordinary mob");
        });
        for(var leader:EventLeader.values()){
            role=leader;
            for(int id=1;id<=leader.count();id++){
                plan=role.move(id);
                event=plan.key();
                if(plan.field()!=null)runAction(id,plan.field());
                else if(plan.steel()){
                    tryMove(id,event,plan.warning(),plan.warning()+1,plan.end()+4);
                    if(id==2)tryMove(2,"axe_and_wall",plan.warning(),plan.warning()+1,plan.end()+4);
                }else tryMove(id,event,plan.warning(),plan.warning(),plan.end()+6);
            }
        }
        check(bolts==3 && breaks==3,"Three actual Cords and three interruptions");
        total(39);
    }

    @Override protected void enter(){
        challenger(origin.add(0,0,plan.steel()?5.24:5.12));
        actor=EventActors.make(level,role,false);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYBodyRot(0);
        actor.setYHeadRot(0);
        actor.setOnGround(true);
        actor.setPersistenceRequired();
        check(level.addFreshEntity(actor),"Could not add "+role);
        actor.setTarget(target);
        duel=EventDuel.of(actor);
        check(duel!=null && EventLeader.of(actor)==role,role+" load");
        EventDuel.install(actor);
        check(EventDuel.of(actor)==duel,"Duplicate goal");
        for(var wrapper:actor.getGoalSelector().getAvailableGoals())
            check(wrapper.getGoal()==duel || wrapper.getGoal() instanceof FloatGoal,"Extra attack "+wrapper.getGoal());
        if(!damage && event.equals("axe_and_wall"))barrier(true);
        duel.begin(level,slot,target);
        check(actor.getAttached(WildercordAttachments.LEADER_POSE).move()==slot,role+" pose");
        if(plan.rune())check(Runebound.casting(actor),"No Cord warning");
        camera(-5.16,plan.steel()?1.8:4.6,10.14,0,1.21,2.37);
    }

    @Override protected boolean eyeLevel(){return true;}
    @Override protected int move(){return duel.move();}
    @Override protected Vec3 feet(){return actor.position();}

    private void barrier(boolean put){
        wall=put;
        for(int x=-2;x<=2;x++)for(int y=0;y<4;y++)
            level.setBlockAndUpdate(center.offset(x,y,2),(put?Blocks.DEEPSLATE:Blocks.AIR).defaultBlockState());
    }

    @Override protected void step(int t){
        if(plan.rune()){
            if(!damage && t==warning-7){
                if(role==EventLeader.HERALD)CastLock.interrupt(actor,36);
                else check(Runebound.interrupt(actor),"Cannot interrupt "+event);
                check(!Runebound.casting(actor) && duel.move()==0,"Leaked cast "+event);
                check(actor.getAttached(WildercordAttachments.RUNE_MARKS).castAt()==0,"Marks held "+event);
                breaks++;
            }
            if(t==warning-6)moveTarget(origin.add(3.72,0,5.12));
            var fired=level.getEntitiesOfClass(RuneBolt.class,actor.getBoundingBox().inflate(18),b->b.getOwner()==actor);
            check(target.getHealth()==HEALTH,"The locked spell followed the last dodge "+event);
            if(!fired.isEmpty()){
                check(t==warning,"Unexpected spell tick "+event+" "+t);
                for(var bolt:fired){
                    Vec3 velocity=bolt.getDeltaMovement();
                    check(velocity.z>0 && Math.abs(velocity.x)<velocity.z*.38,"Rune tracked after warning "+velocity);
                    bolt.discard();
                }
                check(!Runebound.casting(actor),"Spell still preparing");
                bolts++;
                confirmed(true,event+" released");done=true;
            }
            return;
        }
        if(t==warning-5){
            Vec3 destination=switch(slot){
                case 1 -> damage?origin.add(.6,0,1.72):origin.add(0,0,.72);
                case 2 -> damage || wall?origin.add(0,0,3.66):origin.add(.6,0,1.72);
                case 3 -> origin.add(0,0,damage?1.72:2.39);
                default -> throw new AssertionError("Unexpected axe");
            };
            moveTarget(destination);
        }
        if(wall)check(actor.getZ()-origin.z<1.51,"Captain crossed stone");
        if(damage && t>plan.end())throw new AssertionError("Missed axe "+event);
    }

    @Override protected void leave(){
        check(actor.getCustomName()!=null && actor.getCustomName().getString().equals(role.model),
            "Name replaced "+actor.getCustomName());
        if(role==EventLeader.SHADOW){
            check(actor.getItemBySlot(EquipmentSlot.HEAD).is(Items.PLAYER_HEAD),"Lost profile");
            check(actor.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE),"Lost chest");
            check(actor.getMainHandItem().is(Items.IRON_SWORD),"Lost blade");
        }
        if(wall)barrier(false);
        super.leave();
    }
}
