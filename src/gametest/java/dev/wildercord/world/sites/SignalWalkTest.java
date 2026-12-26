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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

public final class SignalWalkTest extends FleetWalk {
    @Override protected int delay(boolean first){return first?81:16;}
    @Override protected int distance(){return 10;}
    @Override protected int fieldOfView(){return 58;}
    private ServerPlayer sailor(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private void docks(){
        var road=new CityFootpath(level,169,697,-109,949,109).from(708,1,0);
        for(int x=710;x<948;x++)for(int z=-2;z<=2;z++){
            int i=min(abs(x-729),min(abs(x-798),abs(x-879)));
            road.steps(x,max(1,min(7,14-i)),z);
        }
        for(int x:new int[]{729,798,879})channel(x);
        vessel(road,760,-58,1,10,7,14,12);
        vessel(road,760,58,1,14,8,14,12);
        for(int x=764;x<=768;x++)for(int z=-25;z<=25;z++)road.steps(x,1,z);
        for(int x=914;x<=926;x+=2)road.steps(x,1,-4);
        road.steps(923,1,3);
        for(int s:new int[]{-1,1})for(int j=-1;j<=1;j++)road.steps(764+17*s+j,1,4*s);
        road.near(756,1,-3);
        road.near(909,1,-4);
        road.near(919,1,-10);
        book(756,2,-3,3);
        book(764,11,1,2);
        book(909,2,-4,3);
        book(919,2,-10,2);
        var loft=new CityFootpath(level,169,758,-13,775,13).from(766,10,0);
        for(int s:new int[]{-1,1}){
            road.steps(764,1,10*s);
            for(int y=2;y<=11;y++)check(at(763,y,10*s).is(LADDER),"missing rung "+s+" "+y);
            loft.steps(764,10,10*s);
            loft.steps(761,10,s*5);
        }
        loft.near(764,10,1);
        int duty=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(p.lx()<754 || p.lx()>935 || abs(p.lz())>9)continue;
            if(p.lx()>775 && p.lx()<900)continue;
            (p.ly()==11?loft:road).steps(p.lx(),p.ly()-1,p.lz());
            duty++;
        }
        check(duty==15,"mooring watch "+duty);
        System.out.println("SIGNALS ship approaches, three channels, four books and "+duty+" stations");
    }

    private void touch(int x,int z,boolean free){
        var p=sailor();
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,x+.5,171,z+.5-signum(z)*2,Set.of(),z<0?180:0,16,false);
        var at=new BlockPos(x,171,z);
        var hit=new BlockHitResult(Vec3.atCenterOf(at),z<0?Direction.SOUTH:Direction.NORTH,at,false);
        var result=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
        check(result==(free?InteractionResult.SUCCESS:InteractionResult.PASS),x+" "+z+" "+result);
        p.setGameMode(GameType.SPECTATOR);
    }
    private void contact(){
        var p=sailor();
        p.getInventory().clearContent();
        p.getInventory().setSelectedSlot(8);
        touch(923,4,true);
        touch(920,-5,true);
        check(Daybreak.pages(p)==0,"before ring");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.PAPER));
        touch(759,-4,false);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        touch(759,-4,true);
        check(Daybreak.pages(p)==1,"first stroke");
        touch(760,-4,true);
        check(Daybreak.pages(p)==0,"wrong stroke");
        touch(759,-4,true);
        touch(761,-4,true);
        check(Daybreak.pages(p)==2,"halftime");
    }

    private void answer(){
        var p=sailor();
        check(Daybreak.pages(p)==2,"remember");
        touch(759,-4,true);
        touch(760,-4,true);
        check(Daybreak.pages(p)==4,"all aboard");
        touch(759,-4,true);
        check(p.getInventory().countItem(Items.SEA_LANTERN)==7,"paid once");
        for(int x=914;x<=926;x+=2)if(x!=920)touch(x,-5,true);
        check(Daybreak.pages(p)==4,"six boats");
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        touch(920,-5,true);
        touch(920,-5,true);
        check(Daybreak.pages(p)==12 && p.getInventory().countItem(Items.HEART_OF_THE_SEA)==1,"the last boat");
        System.out.println("SIGNALS 7 lights in order");
    }

    private void scene(int n){
        client.waitFor(mc->{
            int phase=Math.floorMod(mc.level.getGameTime(),Daybreak.TURN);
            return phase>=n*Daybreak.BEAT && phase<n*Daybreak.BEAT+6;
        },380);
        view("wave"+n,730.1,11.941,3.521,766,17,0);
    }
    @Override protected void record(){
        time(23561);
        place("flags",693,-111,951,111,this::basin);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            docks();
        });
        view("sunrise",703,4.61,2.2,767,15,0);
        loaded(766,23,0);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,90);
        view("first",722,7.576,-1.132,766,14,0);
        time(3018);
        for(int i=0;i<5;i++)scene(i);
        view("west",732,8,.467,766,12.643,0);
        view("near",741,4.768,1.2,766,12,.19);
        view("badge",749,15.261,-1,766,15.036,0);
        view("arch",750.6,2.847,0,766,6.813,0);
        view("arms",762,24.303,-20,766,24,-10);
        view("left",766,4,-31,766,6,0);
        view("right",766,4.65,33,766,7.6,0);
        view("north",773,6,-21,766,10,0);
        view("loft",766,12.726,-8,766,12.542,2);
        view("keys",759.978,3.537,-1.948,760,3.291,-4);
        view("both",755,3.5,-2.63,762,3.5,-3.9);
        view("east",794.67,10,-1.76,766,12.9,0);
        view("crowd",821,53,-56,766,7,0);
        time(13654);
        view("moons",728,9.137,1.34,766,14,0);
        view("crossing",755,3.282,0,766,6,0);
        server(this::contact);
        client.waitFor(mc->Daybreak.pages(mc.player)==2,64);
        view("half",760,3.668,-1.57,760,3.115,-4);
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer morning"));
        view("fromwater",939,7.8,12,920,6,-6);
        loaded(920,7,-7);
        view("shelter",927,4.6,8,920,6,-6);
        view("dark",920,4.164,3.69,920,5.764,-6);
        view("missing",920,3.419,-.413,920,5.277,-5);
        view("waiting",923.5,4.016,1.54,923,3.712,4);
        view("reverse",932,6.35,-19,920,6,-7);
        time(11528);
        view("pier",904,3.139,-.813,920,4.871,-4);
        server(this::answer);
        client.waitFor(mc->Daybreak.pages(mc.player)==12,69);
        view("late",924,4.544,5.532,920,5.811,-6);
        view("seven",920,4.625,3.029,920,5.585,-6);
        view("light",915,3.594,-1.13,917,5.036,-5);
        view("wale",912,4.178,-2.06,917,5.863,-5);
        view("dog",921.96,3.895,2.32,923,3.874,4);
        server(()->touch(923,4,true));
        client.waitFor(mc->Daybreak.pages(mc.player)==28,69);
        view("give",923.036,3.89,2.122,923,3.82,4);
        view("paw",922.108,3.946,2.197,923,3.801,4);
        view("room",913,3.97,-8.859,922,4.21,-9);
        time(15411);
        view("night",915.02,4.03,7.354,920,6.162,-7);
        view("last",920,3.339,-.26,920,5.273,-5);
        view("bed",925,3.643,.09,923,3.451,4);
        view("air",928,19,19,920,4,-6);
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var first=save.open()){
            client.waitTicks(40);
            first.getServer().runOnServer(server->{
                level=server.overworld();
                check(Daybreak.pages(sailor())==28,"saved lights");
                check(sailor().getInventory().countItem(Items.HEART_OF_THE_SEA)==1,"keepsake on relog");
                System.out.println("SIGNALS the dog's scrap, call and lights survived");
            });
            client.waitFor(mc->Daybreak.pages(mc.player)==28,60);
        }
    }
}
