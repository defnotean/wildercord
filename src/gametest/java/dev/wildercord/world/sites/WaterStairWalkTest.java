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

public final class WaterStairWalkTest extends FleetWalk {
    private static final int[] X={77,85,88,85,77,69,66,69},Z={-195,-192,-184,-176,-173,-176,-184,-192};
    private ServerPlayer reader(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private int side;
    private int x(int v){return side*(184+v);}
    private int z(int u){return -128-side*u;}

    private void inspect(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var route=new CityFootpath(level,169,Math.min(x(-10),x(28)),-212,Math.max(x(-10),x(28)),-44)
            .from(x(25),0,z(0));
        int count=0;
        for(int v=24;v<=27;v++)for(int u=-83;u<=83;u++)route.steps(x(v),0,z(u));
        for(int s:new int[]{-1,1}){
            route.steps(x(-3),16,z(s*70));
            for(int i=-5;i<=5;i++){
                route.steps(x(0),16,z(s*70+i));
                route.steps(x(1),16,z(s*70+i));
            }
            for(int i=-3;i<=3;i++){
                int y=0;
                for(int v=23;v>=0;v--){
                    if(v>=16 || v>=5 && v<=12)y++;
                    route.steps(x(v),y,z(s*70+i));
                }
            }
        }
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(p.lx()*side<185 || p.lx()*side>211 || p.lz()<-211 || p.lz()>-45)continue;
            route.steps(p.lx(),p.ly()-1,p.lz());
            count++;
        }
        check(count>=15,"posts "+count);
        book(x(5),1,z(-4),3);
        book(x(10),1,z(51),2);
        route.near(x(5),0,z(-4));
        route.near(x(10),0,z(51));
        for(int i=-19;i<=19;i++)route.steps(x(7),0,z(i));
        for(int u=-10;u<=10;u++){
            var a=BlockPos.containing(pos(x(10),18,z(u)));
            if(level.getBlockState(a).is(WATER))
                level.scheduleTick(a,net.minecraft.world.level.material.Fluids.WATER,1);
        }
        System.out.println("FALLS "+side+" "+count+" posts from street, two flights and reading room");
    }

    private void checkWater(){
        int wet=0;
        for(int i=-23;i<=23;i++)for(int v=3;v<=26;v++)for(int y=0;y<=20;y++){
            if(at(x(v),y,z(i)).getFluidState().isEmpty())continue;
            boolean basin=y==20 && v>=7 && v<=10 || y==6 && v>=10 && v<=14 ||
                y==3 && v>=14 && v<=17 || y==0 && v>=17 && v<=20;
            boolean chute=v==10 && y>6 || v==14 && y>3 && y<6 || v==17 && y>0 && y<3;
            check((basin || chute) && Math.abs(i)<=17,"spill "+i+" "+y+" "+v);
            wet++;
        }
        check(wet>540,"dry bowl "+wet);
        for(int y=6;y<=20;y++)check(at(x(10),y,z(5)).is(WATER),"gap at "+y);
        System.out.println("FALLS "+side+" after flow "+wet+" wet cells");
    }

    private void scene(String name,double u,double y,double v,double a,double h,double b){
        view(name,side*(184+v),y,-128-side*u,side*(184+b),h,-128-side*a);
    }

    private void district(int d){
        side=d;
        place(d>0?"glass":"lion",d>0?32:-256,-240,d>0?255:-81,-17,WillowWalkTest::build);
        server(this::inspect);
        scene("along",-52,5,25,6,14,14);
        loaded(x(5),1,z(-4));
        scene("crown",4,43,35,0,16,8);
        scene("wall",0,14,33,0,15,7);
        scene("veil",0,6,30,0,11,7);
        scene("below",1,3,27,1,15,7);
        scene("diagonal",-25,9,23,0,14,11);
        scene("steps",-66,5,26,-70,16,4);
        scene("white",70,14,14,69,21,0);
        scene("shops",34,3,15,58,5,11);
        scene("street",62,3,25,5,6,23);
        scene("rest",39,3.2,23,39,3,32);
        scene("enter",-25,3,8,0,2.2,7);
        scene("room",-17,2.75,7,2,3,7);
        scene("page",-5,2.88,8,-3,2.4,5);
        time(17660);
        scene("night",-19,5,25,3,14,10);
        time(1800);
        server(this::checkWater);
    }

    private void tap(int i,boolean empty){
        server(()->{
            var p=reader();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,X[i]+1.5,186,Z[i]+.5,Set.of(),90,18,false);
            p.setItemInHand(InteractionHand.MAIN_HAND,empty?ItemStack.EMPTY:new ItemStack(Items.STICK));
            var q=BlockPos.containing(pos(X[i],18,Z[i]));
            var click=new BlockHitResult(Vec3.atCenterOf(q),Direction.EAST,q,false);
            var result=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,click);
            check(result==(empty?InteractionResult.SUCCESS:InteractionResult.PASS),"lamp "+i+" "+result);
        });
        client.waitTicks(8);
    }

    private void read(int pages,int xp){
        server(()->{
            var p=reader();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,x(7)+.5,170,z(-3)+.5,Set.of(),90*side,15,false);
            var block=BlockPos.containing(pos(x(5),2,z(-3)));
            var hit=new BlockHitResult(Vec3.atCenterOf(block),side>0?Direction.EAST:Direction.WEST,block,false);
            var hand=InteractionHand.MAIN_HAND;
            p.setItemInHand(hand,ItemStack.EMPTY);
            var result=UseBlockCallback.EVENT.invoker().interact(p,level,hand,hit);
            check(result==InteractionResult.SUCCESS,"no reading");
            check(EarlyBell.pages(p)==pages && p.totalExperience==xp,"pages "+EarlyBell.pages(p)+" xp "+p.totalExperience);
            if(pages==3)check(p.hasEffect(MobEffects.SPEED),"crossing");
            if(pages==7)check(p.hasEffect(MobEffects.WATER_BREATHING),"canal breath");
            p.setGameMode(GameType.SPECTATOR);
        });
        client.waitTicks(8);
    }

    @Override protected void record(){
        district(1);
        read(0,0);
        for(int i=0;i<8;i++)tap(i,true);
        read(3,108);
        read(3,108);
        district(-1);
        read(7,180);
        read(7,180);
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(30);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(EarlyBell.pages(p)==7 && p.totalExperience==180,"ledger");
                System.out.println("FALLS three readings saved");
            });
        }
    }
}
