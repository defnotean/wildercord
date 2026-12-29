package dev.wildercord.folk;

import dev.wildercord.mixin.FishingHookAccessor;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.Fireside.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** Isolated pond. As in MirrorPoolTest, shorten only a positive
 * time-until-lured countdown. Vanilla supplies the dip, missed bite,
 * loot roll and statistic. Neither memory nor loot is injected. */
public final class FloatsideTest extends BuildingGallery {
    private ServerPlayer p;
    private Wolf dog;
    private UUID keeper,friend;
    private int caught,actor;
    private Place bank;
    private Vec3 step;

    @Override protected int distance(){return 5;}
    @Override protected int fieldOfView(){return 76;}
    private void stand(double x,double z){
        p.teleportTo(level,x,169,z,Set.of(),180,22,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private int fish(){return p.getStats().getValue(Stats.CUSTOM.get(Stats.FISH_CAUGHT));}
    private String status(){
        return "FLOAT tick="+level.getGameTime()+" now="+dog.position()+" keeper="+p.position()
            +" activity="+AnimalDay.doing(dog)+" sit="+dog.isOrderedToSit()+"/"+dog.isInSittingPose()
            +" rod="+(p.fishing==null?"none":p.fishing.position())+" bank="+dog.getAttached(Data.SPOT)
            +" missed="+Life.history(dog).last(keeper,LOST_FISH)+" fish="+fish();
    }
    private void pond(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();keeper=p.getUUID();
        for(int x=-9;x<=9;x++)for(int z=-20;z<=19;z++){
            boolean pool=z<0 && z> -20 && x> -9 && x<9;
            for(int y=165;y<=168;y++){
                var material=pool?(y==165?Blocks.SAND:Blocks.WATER):
                    y==168 && z>=0?Blocks.SPRUCE_PLANKS:Blocks.STONE;
                level.setBlock(new BlockPos(x,y,z),material.defaultBlockState(),2);
            }
        }
        p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();stand(.5,2.5);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FISHING_ROD));
        caught=fish();
        dog=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
        for(int i=0;i<5000;i++){
            var id=new UUID(9100523,i);
            if(Temperament.innate(id,CURIOSITY)>=72 && Temperament.innate(id,PATIENCE)>=78
                    && Temperament.innate(id,CAUTION)<35 && FamiliarGround.first(id,level.getGameTime()).energy()>=65){
                friend=id;break;
            }
        }
        check(friend!=null,"no patient observer");
        dog.setUUID(friend);dog.snapTo(-1.5,169,.5,180,0);dog.tame(p);
        dog.setOrderedToSit(true);dog.setInSittingPose(true);
        check(level.addFreshEntity(dog),"wolf");
        actor=dog.getId();
    }
    private void rod(){
        client.runOnClient(mc->{mc.player.setYRot(180);mc.player.setXRot(22);});
        client.waitTicks(3);
        var keys=client.getInput();
        try{keys.pressKey(o->o.keyUse);client.waitTicks(1);}
        finally{keys.releaseKey(o->o.keyUse);}
    }
    private void watch(){
        var server=world.getServer();
        rod();
        client.waitFor(mc->mc.player.fishing!=null,95);
        server.waitFor(s->FiresideLine.wet(level,p,p.fishing),105);
        server(()->{
            dog.setOrderedToSit(false);dog.setInSittingPose(false);
            System.out.println("CAST "+status());
        });
        server.waitFor(s->AnimalDay.doing(dog)==AnimalDay.Action.WATCH_ROD && dog.isInSittingPose(),222);
        client.runOnClient(mc->{mc.player.setYRot(154);mc.player.setXRot(14);});
    }
    private void lure(){
        server(()->{
            check(FiresideLine.wet(level,p,p.fishing),status());
            var hook=(FishingHookAccessor)(Object)p.fishing;
            if(hook.wildercord$timeUntilLured()>11)hook.wildercord$setTimeUntilLured(11);
        });
        world.getServer().waitFor(s->p.fishing!=null && ((FishingHookAccessor)(Object)p.fishing).wildercord$nibble()>0
                && AnimalDay.doing(dog)==AnimalDay.Action.WATCH_ROD && dog.isInterested(),805);
        server(()->System.out.println("DIP "+status()));
    }
    private void first(){
        var server=world.getServer();
        watch();
        server.waitFor(s->dog.hasAttached(Data.SPOT),160);
        server(()->{
            bank=dog.getAttached(Data.SPOT);
            check(bank.bank() && bank.keeper().equals(keeper) && bank.spot().pos().equals(dog.blockPosition()),status());
        });
        client.takeScreenshot(TestScreenshotOptions.of("float_together").disableCounterPrefix());
        lure();
        client.waitTicks(3);
        client.takeScreenshot(TestScreenshotOptions.of("float_dip").disableCounterPrefix());
        server.waitFor(s->Life.history(dog).last(keeper,LOST_FISH)!=null,70);
        server(()->{
            check(fish()==caught && Life.history(dog).last(keeper,CATCH)==null,status());
            check(p.fishing!=null && dog.isInSittingPose() && !dog.isInterested(),"left after one miss "+status());
            System.out.println("SLIPPED "+status());
        });
    }
    private void land(){
        for(int attempt=1;attempt<=5;attempt++){
            if(attempt>1)watch();
            lure();
            rod();
            client.waitFor(mc->mc.player.fishing==null,125);
            client.waitTicks(9);
            if(world.getServer().computeOnServer(s->fish()>caught)){
                server(()->{
                    var record=Life.history(dog).last(keeper,CATCH);
                    check(record!=null && record.subject().equals("fish_at_our_feet"),"dog missed catch "+status());
                    check(Life.history(p).last(friend,CATCH).when()==record.when(),"missed paired memory");
                    System.out.println("LANDED "+status());
                });
                return;
            }
            server(()->check(Life.history(dog).last(keeper,CATCH)==null,"non-fish counted "+status()));
        }
        throw new AssertionError("five authentic non-fish rolls, no catch fixture");
    }
    private void returnToPorch(){
        var server=world.getServer();
        server(()->{
            stand(-1.5,7.5);
            check(dog.getNavigation().moveTo(-1.5,169,5.5,.76),"path to porch "+status());
        });
        server.waitFor(s->dog.getZ()>4.1,100);
        server(()->{dog.getNavigation().stop();dog.setOrderedToSit(true);dog.setInSittingPose(true);});
        client.waitTicks(41);
        server(()->{
            step=dog.position();
            check(Fireside.plan(level,dog,p,level.getGameTime()).want()==Want.BANK,status());
            stand(-1.5,17.5);
        });
        server.waitFor(s->dog.hasAttached(Data.WATCH),90);
        client.waitTicks(AWAY+16);
        server(()->stand(-1.5,7.5));
        server.waitFor(s->Life.history(dog).last(keeper,RETURN)!=null
            && Life.history(dog).last(keeper,RETURN).subject().equals(Want.BANK.memory),105);
        client.waitFor(mc->mc.level.getEntity(actor) instanceof Wolf shown && shown.isInterested()
                && shown.isInSittingPose(),68);
        client.takeScreenshot(TestScreenshotOptions.of("float_return").disableCounterPrefix());
        client.waitTicks(46);
        server(()->{
            check(dog.isOrderedToSit() && dog.distanceToSqr(step)<.12 && Life.history(dog).last(keeper,TRIP)==null,
                    "overrode sit or invented a walk "+status());
            System.out.println("REMEMBERED "+status());
        });
    }
    @Override protected void record(){
        server(this::pond);
        world.getServer().waitFor(s->!p.isInvisible() && p.onGround() && dog.onGround(),120);
        client.waitTicks(88);
        first();land();returnToPorch();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            var server=again.getServer();
            server.waitFor(s->s.overworld().getEntity(friend) instanceof Wolf,510);
            server.runOnServer(s->{
                level=s.overworld();p=s.getPlayerList().getPlayer(keeper);dog=(Wolf)level.getEntity(friend);
                check(bank.equals(dog.getAttached(Data.SPOT)) && dog.isOrderedToSit(),"bank lost");
                check(Life.history(dog).last(keeper,LOST_FISH)!=null && Life.history(dog).last(keeper,CATCH)!=null
                    && Life.history(p).last(friend,CATCH)!=null,"lost outcome "+status());
                System.out.println("FLOAT reloaded the bank and both outcomes");
            });
        }
    }
}
