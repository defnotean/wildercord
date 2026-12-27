package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.NineLives.*;

/** The only test furniture is a visitor's bed. The animal, meal and
 * morning present use the same path as the long walk. */
public final class OneMoreNightTest extends BasketWalkTest {
    private static final CatInTheBasket CAT=CatInTheBasket.SKIP;
    private BlockPos here;
    private long morning;
    private int gifts;
    private void lie(boolean make){
        server(()->{
            var p=user();
            var bed=lane.local(0,170,-3);
            if(make){
                here=bed;
                var state=Blocks.BED.pick(DyeColor.LIGHT_BLUE).defaultBlockState().setValue(BedBlock.FACING,Direction.NORTH);
                level.setBlock(bed.south(),state.setValue(BedBlock.PART,BedPart.FOOT),2);
                level.setBlock(bed,state.setValue(BedBlock.PART,BedPart.HEAD),2);
            }
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,bed.getX()+1.5,bed.getY(),bed.getZ()+.5,Set.of(),90,31,false);
            p.setDeltaMovement(Vec3.ZERO);
            check(p.startSleeping(bed),"bed occupied");
            level.updateSleepingPlayerList();
        });
        client.waitFor(mc->mc.player.isSleeping(),72);
    }
    @Override protected void record(){
        open(CAT);
        supper(CAT,false,false);
        bowl(CAT,true);
        server(()->{
            gifts=user().getInventory().countItem(found(CAT));
            check(giftDay(user())==Long.MIN_VALUE,"gift at supper");
        });
        time(14600);
        world.getServer().runCommand("gamerule advance_time true");
        lie(true);
        client.waitTicks(21);
        server(()->user().stopSleepInBed(true,true));
        client.waitTicks(16);
        server(()->{
            check(!user().isSleeping() && giftDay(user())==Long.MIN_VALUE,"day on waking early");
            check(user().getInventory().countItem(found(CAT))==gifts,"early gift");
        });
        lie(false);
        client.waitTicks(22);picture("skip_night");
        world.getServer().waitFor(s->!user().isSleeping(),286);
        client.waitTicks(26);
        server(()->{
            morning=Math.floorDiv(level.getOverworldClockTime(),24000L);
            check(giftDay(user())==morning,"morning "+morning+" clock "+level.getOverworldClockTime()+" gift "+giftDay(user()));
            check(user().getInventory().countItem(found(CAT))==gifts+1,"missing gift");
            System.out.println("WASH woke with "+found(CAT)+" at "+morning+" in "+here);
        });
        picture("skip_dawn");
        worn("skip_bed");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && pet(mc.player)==CAT,299);
            client.waitTicks(34);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(knows(trust(p),CAT) && pet(p)==CAT && giftDay(p)==morning,"lost present");
                check(p.getInventory().countItem(found(CAT))==gifts+1,"another roll");
                check(!p.isSleeping(),"still in bed");
            });
        }
    }
}
