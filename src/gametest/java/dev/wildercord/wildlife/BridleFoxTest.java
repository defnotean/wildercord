package dev.wildercord.wildlife;

import com.mojang.authlib.GameProfile;
import dev.wildercord.folk.AnimalDay;
import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Temperament;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

public final class BridleFoxTest extends BuildingGallery {
    private ServerPlayer p;
    private Fox fox;
    private UUID keeper,vixen,original,second;
    private Vec3 waiting,from;
    private BondedSkyray first;
    private int loyalty;
    private long mounted,dismounted;
    private static final class Stranger extends FakePlayer {
        Stranger(ServerLevel level){super(level,new GameProfile(new UUID(187605,26615),"Stranger"));}
    }
    private void stand(double x){
        p.teleportTo(level,x,169,3.5,Set.of(),180,-11,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private void yard(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();keeper=p.getUUID();
        for(int x=-6;x<=18;x++)for(int z=-10;z<=10;z++)
            level.setBlock(new BlockPos(x,168,z),Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
        for(int z=-86;z< -10;z++)for(int x=7;x<=14;x++)
            level.setBlock(new BlockPos(x,168,z),Blocks.OAK_PLANKS.defaultBlockState(),2);
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        p.teleportTo(level,.5,169,3.5,Set.of(),180,19,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private void feed(){
        fox=EntityTypes.FOX.create(level,EntitySpawnReason.NATURAL);
        check(fox!=null,"fox");
        for(int i=0;i<800;i++){
            var id=new UUID(79224,i);
            if(Temperament.innate(id,CURIOSITY)>=61){fox.setUUID(id);break;}
        }
        vixen=fox.getUUID();
        fox.snapTo(.5,169,1.5,0,0);
        check(level.addFreshEntity(fox),"fox spawn");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COD,64));
        for(int n=0;n<64 && !fox.hasAttached(FoxCompanions.BOND);n++)
            FoxCompanions.use(fox,p,InteractionHand.MAIN_HAND);
        check(fox.hasAttached(FoxCompanions.BOND) && fox.isSitting(),"fish taming");
        check(Everyday.ground(fox).keeper().equals(keeper),"no keeper");
        check(Life.history(fox).last(keeper,FED).subject().equals("first_fish"),"first offer");
        check(Life.history(p).last(vixen,SHARED)!=null,"keeper forgot fish");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COD,2));
        waiting=fox.position();
    }
    private void watch(String phase,boolean tilt){
        String status="BRIDLE "+phase+" tick="+fox.tickCount+" start="+waiting+" now="+fox.position()
                +" grounded="+fox.onGround()+" sitting="+fox.isSitting()+" interested="+fox.isInterested()
                +" bond="+fox.getAttached(FoxCompanions.BOND)+" idle="+AnimalDay.doing(fox)
                +" goals="+fox.getGoalSelector().getAvailableGoals().stream().filter(g->g.isRunning())
                    .map(g->g.getGoal().getClass().getName()).toList();
        System.out.println(status);
        check(fox.getAttached(FoxCompanions.BOND).sitting(),"sit order lost "+status);
        check(fox.isSitting() && fox.onGround(),"left sitting pose "+status);
        check(fox.distanceToSqr(waiting)<.4,"slid off place "+status);
        check(AnimalDay.doing(fox)==AnimalDay.Action.WAIT,"idle plan overrode sit "+status);
        check(fox.isInterested()==tilt,"head tilt "+status);
    }
    private void tend(){
        watch("relaxed",false);
        var history=Life.history(fox);
        fox.setHealth(fox.getMaxHealth());
        FoxCompanions.use(fox,p,InteractionHand.MAIN_HAND);
        check(p.getMainHandItem().getCount()==2 && Life.history(fox).equals(history),"unneeded food counted");
        fox.setHealth(fox.getMaxHealth()-4);
        float low=fox.getHealth();
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.SALMON,2));
        FoxCompanions.use(fox,p,InteractionHand.MAIN_HAND);
        check(fox.getHealth()>low && p.getMainHandItem().getCount()==1,"fish healing");
        check(Everyday.ground(fox).dish().equals("minecraft:salmon")
                && Life.history(fox).last(keeper,FED).subject().equals("healing_fish"),"wrong meal");
        var other=new Stranger(level);
        other.snapTo(p.position());
        FoxCompanions.use(fox,other,InteractionHand.MAIN_HAND);
        check(fox.getAttached(FoxCompanions.BOND).sitting(),"stranger cancelled sit");
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        FoxCompanions.use(fox,p,InteractionHand.MAIN_HAND);
        stand(10.5);
    }
    private void call(){
        client.runOnClient(mc->mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND));
        world.getServer().waitFor(s->p.getVehicle() instanceof BondedSkyray,95);
        client.waitTicks(6);
    }
    @Override protected void record(){
        server(this::yard);
        var server=world.getServer();
        server.waitFor(s->!p.isInvisible() && p.onGround(),120);
        client.waitFor(mc->mc.level.getBlockState(new BlockPos(0,168,1)).is(Blocks.SPRUCE_PLANKS),120);
        client.waitTicks(28);
        server(this::feed);
        server.waitFor(s->fox.onGround() && fox.isInterested() && fox.isSitting(),157);
        server(()->watch("look",true));
        client.waitTicks(9);
        server(()->watch("held",true));
        client.waitFor(mc->mc.level.getEntity(fox.getId()) instanceof Fox shown
                && shown.isSitting() && shown.isInterested(),28);
        client.takeScreenshot(TestScreenshotOptions.of("fox_on_watch").disableCounterPrefix());
        server.waitFor(s->!fox.isInterested(),62);
        client.waitTicks(9);
        client.takeScreenshot(TestScreenshotOptions.of("fox_at_rest").disableCounterPrefix());
        server(this::tend);
        server.waitFor(s->fox.distanceToSqr(p)<11 && fox.position().distanceToSqr(waiting)>25,226);
        server(()->{
            FoxCompanions.use(fox,p,InteractionHand.MAIN_HAND);
            check(fox.getAttached(FoxCompanions.BOND).sitting(),"sit after follow");
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(MountContent.SKYRAY_BRIDLE));
        });
        client.waitTicks(8);
        call();
        server(()->{
            first=(BondedSkyray)p.getVehicle();mounted=level.getGameTime();
            original=Life.identity(first);from=first.position();loyalty=Life.trait(first,LOYALTY);
            check(first.writable() && first.story().last(keeper,MET)!=null,"first ride");
            check(BondedSkyray.call(level,p)==null && first.writable(),"invalid second call");
        });
        var forward=client.computeOnClient(mc->mc.options.keyUp);
        client.getInput().holdKey(forward);
        try{server.waitFor(s->level.getGameTime()-mounted>=68 && from.z-first.getZ()>19,150);}
        finally{client.getInput().releaseKey(forward);}
        var shift=client.computeOnClient(mc->mc.options.keyShift);
        client.getInput().holdKey(shift);
        try{client.waitTicks(3);}finally{client.getInput().releaseKey(shift);}
        server.waitFor(s->!p.isPassenger() && first.story().last(keeper,TRIP)!=null,90);
        server(()->{
            dismounted=level.getGameTime();
            check(p.hasEffect(MobEffects.SLOW_FALLING),"dismount protection");
            check(first.route()!=null && first.route().landing().isPresent() && first.route().rides()==1,"landing");
            check(Life.history(p).last(original,TRIP)!=null,"rider did not remember");
            System.out.println("BRIDLE flight "+from+" -> "+first.position()+" route "+first.route());
            stand(10.5);
        });
        server.waitFor(s->level.getGameTime()-dismounted>=65 && !p.getCooldowns().isOnCooldown(p.getMainHandItem()),165);
        call();
        server(()->{
            var recalled=(BondedSkyray)p.getVehicle();
            second=recalled.getUUID();
            check(first.isRemoved() && !first.writable() && !second.equals(first.getUUID()),"old body");
            check(recalled.writable() && Life.identity(recalled).equals(original),"logical id");
            check(recalled.story().last(keeper,TRIP)!=null && recalled.route().rides()==1,"new body forgot");
            check(Life.trait(recalled,LOYALTY)==loyalty,"changed disposition");
            check(!Life.remember(first,p,TRIP,"stale_flight"),"stale body wrote");
            p.stopRiding();
            var visitor=new Stranger(level);visitor.snapTo(p.position());
            check(!recalled.canAddPassenger(visitor) && !visitor.startRiding(recalled),"non-owner rode");
            var duplicate=MountContent.BONDED_SKYRAY.create(level,EntitySpawnReason.COMMAND);
            check(duplicate!=null,"test body");
            duplicate.setOwner(keeper);duplicate.snapTo(12,170,1,0,0);
            check(level.addFreshEntity(duplicate),"duplicate");
            check(!duplicate.writable() && !duplicate.canAddPassenger(p) && !p.startRiding(duplicate),"inactive body");
            duplicate.discard();
            stand(10.5);
        });
        client.waitTicks(15);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            var server=again.getServer();
            server.waitFor(s->s.overworld().getEntity(second)!=null && s.overworld().getEntity(vixen)!=null,485);
            server.runOnServer(s->{
                level=s.overworld();p=s.getPlayerList().getPlayer(keeper);
                var w=(BondedSkyray)level.getEntity(second);
                fox=(Fox)level.getEntity(vixen);
                check(Life.identity(w).equals(original) && w.writable() && w.story().last(keeper,TRIP)!=null
                        && w.route().rides()==1 && w.route().rider().equals(keeper),"reloaded flight");
                check(fox.getAttached(FoxCompanions.BOND).sitting() && Everyday.ground(fox).keeper().equals(keeper)
                        && Everyday.ground(fox).dish().equals("minecraft:salmon"),"reloaded fox");
                check(Life.history(fox).last(keeper,FED).subject().equals("healing_fish"),"forgot fish");
                System.out.println("BRIDLE original "+original+" current "+second+" fox "+vixen);
            });
        }
    }
}
