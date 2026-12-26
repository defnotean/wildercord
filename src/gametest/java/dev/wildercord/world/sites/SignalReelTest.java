package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

public final class SignalReelTest extends StreetFilm {
    @Override protected int distance(){return 10;}
    @Override protected int fieldOfView(){return 58;}
    private void touch(int x,int z,boolean free){
        var p=reader();
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,x+.5,171,z+.5-signum(z)*2,Set.of(),z<0?180:0,16,false);
        var at=new BlockPos(x,171,z);
        var hit=new BlockHitResult(Vec3.atCenterOf(at),z<0?Direction.SOUTH:Direction.NORTH,at,false);
        var result=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
        check(result==(free?InteractionResult.SUCCESS:InteractionResult.PASS),x+" "+z+" "+result);
        p.setGameMode(GameType.SPECTATOR);
    }

    @Override protected void record(){
        time(3018);
        place("harbour",693,-111,951,111,this::basin);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            reader().getInventory().clearContent();
            reader().getInventory().setSelectedSlot(8);
        });
        view("wide",724,10,0,766,14,0);
        loaded(766,23,0);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,90);
        client.waitFor(mc->Math.floorMod(mc.level.getGameTime(),Daybreak.TURN)>=Daybreak.TURN-16,338);
        roll("fourflags",238,(i,t)->{
            double q=i/237.;
            angle(t,725+7.7*q,10.2+4.1*q,3.7-5.7*q,766,13.4+1.16*q,0);
        });
        server(()->{
            touch(759,-4,true);touch(761,-4,true);touch(759,-4,true);touch(760,-4,true);
            check(Daybreak.pages(reader())==4,"called");
        });
        time(12137);
        view("seven",922,5,5,920,6,-6);
        loaded(920,7,-7);
        roll("paperfleet",102,(i,t)->{
            if(i==39)touch(920,-5,true);
            double q=i/101.;
            angle(t,925-7.4*q,4.08+.33*sin(q*PI),3.62-2.54*q,920,5.41,-6);
        });
        client.waitFor(mc->Daybreak.pages(mc.player)==12,59);
        roll("ruskwags",110,(i,t)->{
            if(i==21)touch(923,4,true);
            double q=i/109.;
            angle(t,921.8+1.969*q,3.906,2.232-.308*sin(q*PI),923,3.817,4);
        });
        server(()->check(Daybreak.pages(reader())==28,"blanket scrap"));
    }
}
