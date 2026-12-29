package dev.wildercord.folk;

import dev.wildercord.trials.BiomeTrialContent;
import dev.wildercord.trials.CalderaCinderhound;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.AnimalDay.Action.*;
import static dev.wildercord.folk.HoldGround.Response.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** One visitor returns to the same animals. The friendly runner has
 * an earlier lesson supplied as a fixture. The other two animals
 * experience actual damage, a withdrawal and a later encounter. */
public final class RevisitTest extends BuildingGallery {
    private ServerPlayer p;
    private Wolf runner,wary;
    private CalderaCinderhound ash;
    private UUID wolf,other,hunter;
    private int subject,initialFear;
    private long began;
    private Vec3 turn,start;

    @Override protected int distance(){return 5;}
    @Override protected int fieldOfView(){return 73;}
    private UUID pick(int band){
        for(int n=0;n<100000;n++){
            var id=new UUID(9122567+band,n);
            if(band==1){
                if(Temperament.innate(id,COURAGE)>62 && Temperament.innate(id,INTELLIGENCE)>60
                        && Temperament.innate(id,CAUTION)<38)return id;
            }else if(Temperament.innate(id,SOCIABILITY)>59 && Temperament.innate(id,INDEPENDENCE)<52
                    && FamiliarGround.first(id,began).energy()>63)return id;
        }
        throw new AssertionError("no individual");
    }
    private void place(double x,double z){
        p.teleportTo(level,x,169,z,Set.of(),180,14,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private Wolf dog(UUID id,double x,double z){
        var dog=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
        dog.setUUID(id);
        dog.snapTo(x,169,z,0,0);dog.setOnGround(true);
        dog.tame(p);dog.setOrderedToSit(false);dog.setInSittingPose(false);
        check(level.addFreshEntity(dog),"wolf");
        return dog;
    }
    private void first(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();
        began=level.getGameTime();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        for(int z=-6;z<=14;z++){
            for(int x=-21;x<=21;x++){
                var spot=new BlockPos(x,168,z);
                level.setBlock(spot,Blocks.GRASS_BLOCK.defaultBlockState(),2);
                if(x==0)for(int y=1;y<5;y++)level.setBlock(spot.above(y),Blocks.BRICKS.defaultBlockState(),2);
                if(x== -21 || x==21 || z==14)level.setBlock(spot.above(),Blocks.SPRUCE_FENCE.defaultBlockState(),2);
            }
        }
        place(-9.5,1.5);
        ash=BiomeTrialContent.CALDERA_CINDERHOUND.create(level,EntitySpawnReason.COMMAND);
        hunter=pick(1);ash.setUUID(hunter);ash.snapTo(-9.5,169,-.5,0,0);ash.setOnGround(true);
        // Keep this test subject for the second visit, without fighting
        // anyone during the two household scenes on the other side.
        ash.setPersistenceRequired();ash.setNoAi(true);
        check(level.addFreshEntity(ash),"cinderhound");
        check(ash.getGoalSelector().getAvailableGoals().stream()
            .anyMatch(g->g.getGoal() instanceof HoldGround && g.getPriority()==1),"yielded ordinary melee");
        var custom=BiomeTrialContent.CALDERA_CINDERHOUND.create(level,EntitySpawnReason.COMMAND);
        custom.getGoalSelector().addGoal(2,new Goal(){@Override public boolean canUse(){return false;}});
        check(HoldGround.priority(custom)==2,"preempted a borrowed goal");
        check(HoldGround.priority(EntityTypes.ZOMBIE.create(level,EntitySpawnReason.COMMAND))==2,"vanilla priority");
        check(ash.hurtServer(level,level.damageSources().playerAttack(p),9),"first blow");
        var wound=Life.history(ash).last(p.getUUID(),HARM);
        check(wound!=null && wound.cost()>=4,"missing wound");
        place(5.5,4.5);
        wary=dog(other=pick(2),5.5,2.5);
        check(wary.hurtServer(level,level.damageSources().playerAttack(p),3),"hurt a tame animal");
        wary.setOrderedToSit(true);wary.setInSittingPose(true);
        initialFear=Life.toward(wary,p.getUUID()).fear();
        check(initialFear>=10,"fear");
        place(14.5,9.5);
        runner=dog(wolf=pick(3),14.5,2.5);
        Life.remember(runner,p,TRAINED,"waited_at_the_turn");
        subject=runner.getId();
        System.out.println("REVISIT first "+wound+" familiar "+wolf+" fear "+initialFear);
    }
    private String status(){
        return p.position()+" player hand "+p.getMainHandItem()+" sore "+wary.position()+" "+AnimalDay.doing(wary)
            +" runner "+runner.position()+" "+AnimalDay.doing(runner)+" threat "+ash.position()+" "+HoldGround.current(ash)
            +" sight "+ash.hasLineOfSight(p)+" wound "+Life.history(ash).last(p.getUUID(),HARM);
    }
    private void until(String label,int frames,BooleanSupplier done){
        for(int i=0;i<frames;i++){
            if(world.getServer().computeOnServer(s->done.getAsBoolean()))return;
            if(i%60==0)server(()->System.out.println("REVISIT "+label+" "+status()));
            client.waitTicks(1);
        }
        throw new AssertionError(label+" "+world.getServer().computeOnServer(s->status()));
    }
    private void aim(){
        client.runOnClient(mc->{
            var m=mc.level.getEntity(subject);
            var d=m.getEyePosition().add(0,-.09,0).subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
        });
    }
    private void frame(String name){
        aim();client.waitTicks(2);
        client.takeScreenshot(TestScreenshotOptions.of("return_"+name).disableCounterPrefix());
    }

    @Override protected void record(){
        square("reunion",22);
        world.getServer().runCommand("difficulty normal");
        server(this::first);
        until("at the turn",490,()->AnimalDay.doing(runner)==GREET && runner.isInterested() && runner.distanceTo(p)>2.1);
        server(()->turn=runner.position());
        frame("look_back");
        until("remember us",210,()->Life.history(runner).last(p.getUUID(),RETURN)!=null);
        frame("last_two_steps");
        server(()->{
            var memory=Life.history(runner).last(p.getUUID(),RETURN);
            check(memory.subject().equals("looked_back_for_you"),"wrong lesson");
            check(turn.distanceTo(runner.position())>.65 && runner.distanceTo(p)<2.08,"skipped second approach");
            runner.setOrderedToSit(true);runner.setInSittingPose(true);
        });
        until("time to cool down",170,()->level.getGameTime()-began>=153);
        server(()->{
            place(wary.getX(),wary.getZ()+2.26);
            subject=wary.getId();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
        });
        client.waitTicks(10);
        var keys=client.getInput();
        keys.holdKey(o->o.keyShift);
        try{
            client.waitTicks(5);aim();client.waitTicks(3);
            server(()->{wary.setOrderedToSit(false);wary.setInSittingPose(false);});
            keys.pressKey(o->o.keyUse);client.waitTicks(3);
        }finally{keys.releaseKey(o->o.keyUse);keys.releaseKey(o->o.keyShift);}
        until("flinch",50,()->AnimalDay.doing(wary)==GIVE_SPACE);
        frame("flinch");
        keys.pressKey(o->o.keyHotbarSlots[1]);client.waitTicks(4);
        until("empty hands",18,()->p.getMainHandItem().isEmpty());
        server(()->check(Life.history(wary).last(p.getUUID(),APOLOGY)==null,"empty pockets are not an apology"));
        keys.holdKey(o->o.keyDown);
        try{until("back off",38,()->wary.distanceTo(p)>5.1);}
        finally{keys.releaseKey(o->o.keyDown);}
        frame("space");
        until("wary",73,()->Life.history(wary).last(p.getUUID(),APOLOGY)!=null);
        server(()->{
            int fear=Life.toward(wary,p.getUUID()).fear();
            check(fear<initialFear && fear>6 && Life.history(wary).last(p.getUUID(),TRAINED)==null,"too quickly "+fear);
            check(p.getInventory().countItem(Items.FEATHER)==1,"feather");
            check(Life.history(ash).last(p.getUUID(),MET)==null,"recognized through a wall");
            wary.setOrderedToSit(true);wary.setInSittingPose(true);
            System.out.println("REVISIT withdrawal "+initialFear+" to "+fear+" "+status());
        });
    }
    private void recover(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();
        wary=(Wolf)level.getEntity(other);
        runner=(Wolf)level.getEntity(wolf);
        ash=(CalderaCinderhound)level.getEntity(hunter);
        check(wary!=null && runner!=null && ash!=null,"missing actors");
    }
    @Override protected void afterClose(TestWorldSave save){
        TestWorldSave another;
        try(var again=save.open()){
            world=again;
            var server=again.getServer();
            server.waitFor(s->s.overworld().getEntity(hunter)!=null && s.overworld().getEntity(wolf)!=null,480);
            server.runOnServer(s->{
                level=s.overworld();recover();
                check(Life.toward(wary,p.getUUID()).fear()==initialFear-2,"fear changed across save");
                check(Life.history(runner).last(p.getUUID(),RETURN).subject().equals("looked_back_for_you"),"lost reunion");
                check(Recall.danger(Life.history(ash),p.getUUID(),level.getGameTime(),true).learned(),"old injury lost");
                check(!ash.hasLineOfSight(p),"no intervening wall");
                ash.setNoAi(false);ash.setTarget(p);
            });
            client.waitTicks(48);
            server(()->{
                check(HoldGround.current(ash)==STAND && Life.history(ash).last(p.getUUID(),MET)==null,"through wall");
                ash.setNoAi(true);ash.setTarget(null);ash.getNavigation().stop();
                ash.snapTo(-9.5,169,-.5,0,0);ash.setDeltaMovement(Vec3.ZERO);
                place(-9.5,10.5);subject=ash.getId();
            });
            client.waitTicks(46);
            frame("again");
            server(()->{
                start=ash.position();
                check(ash.hasLineOfSight(p),"blocked test lane");
                ash.setTarget(p);ash.setNoAi(false);
            });
            until("recognition",50,()->HoldGround.current(ash)==CUT_ACROSS);
            frame("angle");
            until("moved",22,()->Life.history(ash).last(p.getUUID(),MET)!=null);
            frame("cross");
            server(()->{
                var m=Life.history(ash).last(p.getUUID(),MET);
                check(m.subject().equals("recognized_threat") && Math.abs(start.x-ash.getX())>.45,"false step "+status());
                check(!Recall.danger(Life.history(ash),p.getUUID(),level.getGameTime(),true).learned(),"loop");
                System.out.println("REVISIT reaction "+m+" side "+(ash.getX()-start.x)+" "+status());
                p.setGameMode(GameType.SPECTATOR);
            });
            client.waitTicks(10);
            server(()->{
                check(HoldGround.current(ash)==STAND,"pursuing a spectator");
                ash.setNoAi(true);
            });
            another=again.getWorldSave();
        }
        try(var last=another.open()){
            var s=last.getServer();
            s.waitFor(side->side.overworld().getEntity(hunter)!=null,480);
            s.runOnServer(side->{
                level=side.overworld();recover();
                check(!Recall.danger(Life.history(ash),p.getUUID(),level.getGameTime(),true).learned(),"replayed after restart");
                check(Life.history(ash).last(p.getUUID(),MET).subject().equals("recognized_threat"),"response forgotten");
                System.out.println("REVISIT second reload preserved the change");
            });
        }
    }
}
