package dev.wildercord.world.sites;

import dev.wildercord.pet.*;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionResult.SUCCESS;
import static net.minecraft.world.level.block.Blocks.*;

public class RuskWalkTest extends NamesAtDawnTest {
    @Override protected boolean publicReading(){return false;}

    private void openRoad(){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        check(p.getMainHandItem().isEmpty(),"empty hand");
        stand(699);
        int slot=p.getInventory().findSlotMatchingItem(new ItemStack(RuskBell.BELL));
        check(slot>=0,"bell in pack");
        p.setItemInHand(MAIN_HAND,p.getInventory().removeItem(slot,1));
        check(RuskBell.BELL.use(level,p,MAIN_HAND)==SUCCESS,"call");
        var pet=hound();
        check(pet.belongsTo(p) && !pet.isAttackable() && !pet.canBeHitByProjectile(),"no combat");
        check(RuskBell.BELL.use(level,p,MAIN_HAND)==SUCCESS && hound()==pet && !pet.leading(),"double click");
        p.getInventory().setSelectedSlot(7);
    }
    private void stand(int z){
        var p=user();
        p.teleportTo(level,.5,170,z+.5,Set.of(),180,22,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }

    private RuskHound hound(){
        var p=user();
        check(RuskBond.onRoad(p) && RuskBond.of(p).walking(),"on the road");
        var dog=RuskBond.live(p);
        check(dog!=null && dog.isAlive() && dog.level()==level && dog.belongsTo(p),"one live dog");
        check(level.getEntitiesOfClass(RuskHound.class,p.getBoundingBox().inflate(72)).size()==1,"one nearby dog");
        return dog;
    }
    private void tap(ItemStack stack){
        var p=user();
        p.setItemInHand(MAIN_HAND,stack);
        var dog=hound();
        check(dog.mobInteract(p,MAIN_HAND)==SUCCESS,"touch "+stack+" "+dog.position()+" from "+p.position());
    }

    private void pLook(){
        var p=user();
        var d=hound();
        p.teleportTo(level,d.getX()+1.772,170,d.getZ()+1.606,Set.of(),132,31,false);
    }

    private void notYours(){
        var other=net.fabricmc.fabric.api.entity.FakePlayer.get(level);
        other.setGameMode(GameType.SURVIVAL);
        other.snapTo(user().position(),180,0);
        other.setItemInHand(MAIN_HAND,new ItemStack(RuskBell.BELL));
        check(RuskBell.BELL.use(level,other,MAIN_HAND)==SUCCESS && RuskBond.live(other)==null,"a borrowed bell");
        check(!RuskBond.of(other).walking() && !RuskBond.onRoad(other),"no other owner");
        other.setItemInHand(MAIN_HAND,new ItemStack(Items.SALMON));
        var dog=hound();
        check(dog.mobInteract(other,MAIN_HAND)!=SUCCESS && dog.trust()==0,"reject another person's fish");
        check(other.getMainHandItem().getCount()==1,"do not take it");
        other.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
        other.setShiftKeyDown(true);
        check(dog.mobInteract(other,MAIN_HAND)!=SUCCESS && dog==hound(),"an interloper cannot dismiss him");
        other.setShiftKeyDown(false);
    }

    private void earn(){
        findProof();
        exchange();
        time(3109);
        view("again",0,3,696,0,8,670);
        witness("Nessa Plover","rusk_key",2);
        server(()->touch(87,1,578,EAST));
        view("high",2,10,676,0,9,670);
        meet("Nessa Plover","rusk_choice");
        pick(2);
        pick(0);
        pick(0);
        picture("dog_bell");
        leave();
        checkAward();
        meet("Nessa Plover","rusk_replacement");
        pick(2);
        pick(0);
        picture("dog_terms");
        server(()->user().getInventory().add(new ItemStack(Items.COPPER_INGOT,2)));
        pick(0);
        server(()->check(user().getInventory().countItem(Items.COPPER_INGOT)==2,"no charge for a bell you still have"));
        leave();
        checkAward();
    }

    @Override protected void record(){
        earn();
        server(this::openRoad);
        server(this::notYours);
        client.waitFor(mc->RuskBond.onRoad(mc.player),80);
        client.waitTicks(29);
        server(()->{
            var p=user();
            var dog=hound();
            check(dog.distanceToSqr(p)<10,"on the road");
            p.teleportTo(level,.5,170,700.967,Set.of(),180,26,false);
            tap(ItemStack.EMPTY);
        });
        client.waitTicks(30);
        picture("dog_good_paw");
        client.waitTicks(35);
        server(()->{
            var meal=new ItemStack(Items.COOKED_COD);
            meal.set(DataComponents.CUSTOM_NAME,Component.literal("Blue Jo's first catch"));
            pLook();
            tap(meal);
            check(meal.getCount()==1 && hound().trust()==0,"special");
        });
        client.waitTicks(15);
        server(()->{
            var meal=new ItemStack(Items.SALMON,2);
            tap(meal);
            check(meal.getCount()==1 && hound().trust()==1,"first fish");
        });
        client.waitTicks(15);
        picture("dog_fish");
        server(()->{
            var fish=new ItemStack(Items.COOKED_SALMON);
            tap(fish);
            check(hound().trust()==1 && fish.getCount()==1,"same breakfast");
        });
        for(int i=2;i<=7;i++){
            world.getServer().runCommand("time add 1d");
            client.waitTicks(18);
            int step=i;
            server(()->{
                var fish=new ItemStack(Items.COD);
                tap(fish);
                check(fish.isEmpty() && hound().trust()==step,"breakfast "+step+" "+level.getOverworldClockTime());
            });
            if(i==3)picture("dog_ribbon");
        }
        client.waitTicks(48);
        picture("dog_family");
        server(()->{
            user().getInventory().setSelectedSlot(8);
            RuskBell.BELL.use(level,user(),MAIN_HAND);
            check(hound().leading(),"a nearby story");
        });
        client.waitTicks(66);
        server(()->{
            var pet=hound();
            double d=pet.distanceToSqr(user());
            check(pet.leading() && d>4 && d<93,"a short lead "+d);
            System.out.println("RUSK walking to a speaker "+Math.sqrt(d)+" blocks away");
            user().getInventory().setSelectedSlot(8);
            RuskBell.BELL.use(level,user(),MAIN_HAND);
            check(!pet.leading(),"return");
            user().getInventory().setSelectedSlot(7);
            stand(706);
        });
        client.waitTicks(91);
        server(()->{
            check(hound().distanceToSqr(user())<10,"follow");
            var p=user();
            p.setRespawnPosition(new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(level.dimension(),
                new BlockPos(0,170,693),180,0),true),false);
            tap(new ItemStack(Items.COMPASS));
            check(hound().leading(),"homeward");
            p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            stand(693);
        });
        client.waitTicks(83);
        server(()->check(!hound().leading() && hound().distanceToSqr(user())<12,"arrival"));
        swim();
    }

    private void swim(){
        server(()->{
            // A pool beyond the feast keeps the depth and the air loss repeatable.
            for(int x=-4;x<=4;x++)for(int z=706;z<=716;z++)for(int y=165;y<=169;y++){
                boolean wall=y==165 || Math.abs(x)==4 || z==706 || z==716;
                level.setBlock(new BlockPos(x,y,z),(wall?STONE_BRICKS:WATER).defaultBlockState(),2);
            }
            stand(706);
        });
        client.waitTicks(89);
        server(()->{
            check(hound().distanceToSqr(user())<12,"at the water");
            user().teleportTo(level,.5,166,710.5,Set.of(),180,-22,false);
        });
        client.waitTicks(7);
        server(()->{
            var p=user();
            check(p.isUnderWater(),"submerged");
            p.setAirSupply(36);
        });
        client.waitTicks(5);
        picture("dog_air");
        server(()->{
            var p=user();
            check(p.hasEffect(MobEffects.WATER_BREATHING) && p.getAirSupply()>270 && RuskBond.of(p).rescues()==1,"first rescue "+p.getAirSupply());
            p.removeEffect(MobEffects.WATER_BREATHING);
            p.setAirSupply(27);
        });
        client.waitTicks(13);
        server(()->{
            var p=user();
            check(!p.hasEffect(MobEffects.WATER_BREATHING) && RuskBond.of(p).rescues()==1,"shared cooldown");
            stand(703);
            p.setAirSupply(p.getMaxAirSupply());
            check(RuskBond.of(p).trust()==7,"family");
        });
        client.waitTicks(33);
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var session=save.open()){
            world=session;
            client.waitTicks(60);
            world.getServer().runOnServer(h->level=h.overworld());
            client.waitFor(mc->RuskBond.onRoad(mc.player),92);
            server(()->{
                var p=user();
                check(hound().trust()==7 && RuskBond.of(p).rescues()==1,"kept after logout");
                check(hound().individual().equals(RuskBond.friendOf(p.getUUID())) &&
                    hound().story().last(p.getUUID(),dev.wildercord.folk.LifeHistory.Event.FED)!=null &&
                    hound().story().last(p.getUUID(),dev.wildercord.folk.LifeHistory.Event.RESCUE)!=null,
                    "Rusk's meals and rescue after logout");
                check(RuskBond.of(p).safeAfter()>level.getGameTime(),"still tired");
                var before=hound();
                p.kill(level);
                p.connection.handleClientCommand(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
                check(user()!=p && before.isRemoved() && RuskBond.of(user()).trust()==7,"death");
            });
            client.waitTicks(41);
            server(()->{
                var p=user();
                check(hound().leading() && hound().trust()==7 && RuskBond.of(p).rescues()==1,"remembers last place");
                check((recordOfDay()&Daybreak.PAID)!=0,"receipt copied");
                stand(703);
            });
            client.waitTicks(78);
            server(()->{
                var p=user();
                check(!hound().leading(),"trail ends");
                check(hound().distanceToSqr(p)<12,"caught up");
                p.setShiftKeyDown(true);
                tap(ItemStack.EMPTY);
                p.setShiftKeyDown(false);
                check(RuskBond.live(p)==null && !RuskBond.onRoad(p) && !RuskBond.of(p).walking(),"release without the bell");
                p.getInventory().clearContent();
                p.getInventory().add(new ItemStack(Items.COPPER_INGOT,2));
                p.setGameMode(GameType.SPECTATOR);
            });
            client.waitFor(mc->!RuskBond.onRoad(mc.player),50);
            meet("Nessa Plover","dog_again");
            pick(2);
            pick(0);
            pick(0);
            picture("dog_spare");
            leave();
            server(()->{
                var p=user();
                check(p.getInventory().countItem(Items.COPPER_INGOT)==1 && p.getInventory().countItem(RuskBell.BELL)==1,"one plain ingot for a new bell");
                openRoad();
                check(hound().trust()==7 && RuskBond.of(p).rescues()==1,"same dog");
                check(hound().story().last(p.getUUID(),dev.wildercord.folk.LifeHistory.Event.RESCUE)!=null,
                        "the second bell lost the first rescue");
                System.out.println("RUSK daily trust 7, scent, home, air, relog, death, recovery, replacement");
            });
        }
    }
}
