package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.minecraft.world.level.GameType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;

/** Take away an already-booked landing. Then stop a car with a
 * real obstruction. Neither a cancellation nor a fall earns ink. */
public final class SwanWindTest extends SwanJourneyTest {
    @Override protected void record(){
        prepare();
        int i=1;
        var lamp=landing(home,i).below();
        view("platform",483,16.23,-145,486,16,-143);
        loaded(platform(i),14,-144);
        world.getServer().waitFor(s->in(level.getGameTime(),i)>113,GAP+11);
        server(()->{
            move(landing(home,i));
            user().setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.PAPER));
            check(use(counter(home,i,false))==InteractionResult.PASS && !SwanRide.waiting(user()),"occupied hand");
            boardAt(i,false);
            check(SwanRide.waiting(user()),"ticket");
            level.setBlock(lamp,STONE.defaultBlockState(),3);
        });
        client.waitTicks(7);
        server(()->{
            check(!user().isPassenger() && !SwanRide.waiting(user()),"station closed");
            level.setBlock(lamp,SEA_LANTERN.defaultBlockState(),3);
            boardAt(i,false);
        });
        world.getServer().waitFor(s->user().getVehicle() instanceof SwanRide,GAP+47);
        server(()->{
            var seat=(SwanRide)user().getVehicle();
            var stop=BlockPos.containing(carAt(i,HOLD+68).seat(home,seat.bench())).above();
            check(level.isEmptyBlock(stop),"clear before obstacle "+stop);
            level.setBlock(stop,STONE.defaultBlockState(),3);
        });
        world.getServer().waitFor(s->!user().isPassenger(),PACE+10);
        server(()->{
            var p=user();
            check(p.hasEffect(MobEffects.SLOW_FALLING) && p.getY()>180 && p.getZ()<-73 && p.getZ()>-141,"early stop "+p.position());
            check(level.noCollision(p,p.getBoundingBox()),"traveller clipped the obstruction");
        });
        world.getServer().waitFor(s->user().onGround(),375);
        server(()->{
            var p=user();
            check(p.isAlive() && p.getHealth()==p.getMaxHealth() && CrossingBook.ink(p)==0 && p.totalExperience==0,"early reward or injury");
            p.setGameMode(GameType.SPECTATOR);
            System.out.println("SWANS lost landing, halted journey and safe descent "+p.position());
        });
    }
    @Override protected void afterClose(TestWorldSave save){}
}
