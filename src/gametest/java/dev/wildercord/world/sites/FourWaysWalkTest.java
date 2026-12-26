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

public final class FourWaysWalkTest extends FleetWalk {
    @Override protected int delay(boolean first){return first?73:16;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 64;}
    private ServerPlayer visitor(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private void read(Waypost w,int s,int t){
        var p=visitor();
        int x=w.x()+3*s,z=w.z()+3*t;
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,x+.5-2*s,170,z+.5,Set.of(),-s*90,-12,false);
        var at=new BlockPos(x,172,z);
        var hit=new BlockHitResult(Vec3.atCenterOf(at),s>0?Direction.WEST:Direction.EAST,at,false);
        var r=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
        check(r==InteractionResult.SUCCESS,w+" read "+at+" "+r);
        p.setGameMode(GameType.SPECTATOR);
    }

    private void verify(Waypost w){
        int x=w.x(),z=w.z();
        var street=new CityFootpath(level,169,x-43,z-43,x+43,z+43).from(x,0,z);
        for(int i=-40;i<=40;i++)for(int k=-1;k<=1;k++){
            street.steps(x+k,0,z+i);
            street.steps(x+i,0,z+k);
        }
        for(int a:new int[]{-1,1})for(int b:new int[]{-1,1}){
            check(at(x+3*a,3,z+3*b).is(CHISELED_STONE_BRICKS),"no plate");
            for(var q:Lane.block(x+a*24,z+b*24)){
                if(q.side()!=-a)continue;
                street.steps(q.x(2),1,q.z());
                street.steps(q.x(2),1,q.z(-3));
                street.steps(q.x(-7),1,q.z());
            }
        }
        check(at(x,10,z).is(SEA_LANTERN),"no center");
        System.out.println("FOUR WAYS "+w+" four plates and six free lanes");
    }

    private void visit(int x,int z,int ahead){
        var w=Waypost.at(x,z);
        check(w!=null,"missing crossing");
        place("corner"+w.ward(),x-59,z-59,x+59,z+59,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            verify(w);
        });
        time(1828);
        view("high",x+1.34,15,z-23*ahead,x,12,z);
        loaded(x,10,z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,70);
        view("walk",x+.41,2.629,z-ahead*45,x,4.9,z-ahead*20);
        view("first",x-.314,2.771,z-ahead*25,x,5.841,z);
        view("front",x+.16,2.806,z-ahead*14,x,6.242,z);
        view("closer",x-.434,3.479,z-ahead*10,x,7.87,z-2*ahead);
        view("profile",x-.779,8.947,z-ahead*9,x,8.672,z-3*ahead);
        view("post",x-6.21,3.494,z+1.42,x-3,3.566,z+3);
        view("out",x,3,z+1.034,x-17,6,z);
        view("lane",x+16,3.481,z-.39,x,6.628,z);
        view("north",x,4.147,z+18*ahead,x,6,z);
        time(7580);
        view("afternoon",x+.337,7.362,z-10*ahead,x,8.835,z-3*ahead);
        time(14581);
        view("night",x+.47,2.676,z-ahead*18,x,6.629,z);
        view("dark",x-9.412,3.893,z+.471,x,7.136,z);
        view("above",x+17,42,z+17,x,8,z);
        server(()->{
            int n=0;
            for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){read(w,s,t);n++;}
            System.out.println("FOUR WAYS "+w.ward()+" read "+n+" directions and found "+Whereabouts.nearby(w).size()+" counters");
        });
    }
    @Override protected void record(){
        visit(-816,-288,-1);
        visit(480,-336,-1);
        visit(-816,528,1);
        visit(336,720,1);
    }
}
