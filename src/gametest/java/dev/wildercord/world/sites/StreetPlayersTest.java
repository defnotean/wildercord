package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;


/** A camera in the audience and a second participant by the bell.
 * The bell changes the live performance on both sides of the wire.
 * The participant earns the part. The spectator earns nothing. */
public final class StreetPlayersTest extends FleetWalk {
    private ServerPlayer viewer(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private long previous;
    private FakePlayer visitor;
    private long next(){
        var s=world.getServer();
        s.runOnServer(server->{
            previous=level.getGameTime();
            check(server.tickRateManager().stepGameIfPaused(1),"step");
        });
        s.waitFor(server->level.getGameTime()>previous,15);
        client.waitTicks(1);
        client.waitFor(mc->!mc.level.tickRateManager().runsNormally()
            && !mc.level.tickRateManager().isSteppingForward(),16);
        long stamp=s.computeOnServer(server->level.getGameTime());
        check(stamp==previous+1,"skipped tick");
        return stamp;
    }


    private void signal(boolean boat){
        int x=boat?90:-70;
        visitor.setPos(x+.5,170,201.5);
        BlockPos at=BlockPos.containing(pos(x,2,203));
        var hit=new BlockHitResult(Vec3.atCenterOf(at),Direction.NORTH,at,false);
        var hand=InteractionHand.MAIN_HAND;
        visitor.setItemInHand(hand,ItemStack.EMPTY);
        var r=UseBlockCallback.EVENT.invoker().interact(visitor,level,hand,hit);
        check(r==InteractionResult.SUCCESS && Playbill.parts(visitor)==(boat?1:3),"participant");
        check(Playbill.parts(viewer())==0,"spectator credited");
    }

    private void show(boolean boat){
        int x=boat?80:-80;
        String title=boat?"boat":"key";
        view(title,x,3.41,193,x,8.018,207);
        loaded(x,2,205);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,40);
        world.getServer().waitFor(s->{
            if(Playbill.phase(boat,level.getGameTime())<506)return false;
            s.tickRateManager().setFrozen(true);
            return true;
        },600);
        try{
            client.waitTicks(5);
            int i=0;
            while(i<Playbill.LOOP){
                long tick=next();
                int phase=Playbill.phase(boat,tick);
                if(i==0 && phase>480)continue;
                check(phase==i,"cue "+phase+" wanted "+i);
                server(()->{
                    if(phase==224)signal(boat);
                    viewer().connection.send(new ClientboundSetTimePacket(tick,java.util.Map.of()));
                });
                client.waitFor(mc->mc.level.getGameTime()==tick && (phase<224 ||
                    Playbill.watching(mc.player).since(boat,tick)==phase-224),20);
                client.takeScreenshot(TestScreenshotOptions.of(title+"_"+String.format(java.util.Locale.ROOT,"%03d",phase))
                    .disableCounterPrefix());
                if(i%100==0)System.out.println("PUPPETS "+title+" "+i);
                i++;
            }
        }finally{server(()->level.getServer().tickRateManager().setFrozen(false));}
        server(()->System.out.println("PUPPETS "+title+" complete. Participant "+Playbill.parts(visitor)+" viewer "+Playbill.parts(viewer())));
    }

    @Override protected void record(){
        place("show",-111,155,111,231,WillowWalkTest::build);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            visitor=FakePlayer.get(level);
        });
        time(12560);
        show(true);
        time(16400);
        show(false);
    }
}
