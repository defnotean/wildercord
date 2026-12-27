package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import static dev.wildercord.world.sites.oathhold.Sounding.*;
import static dev.wildercord.world.sites.oathhold.FairDay.*;

/** Start without commands or a granted reward. The separate districts
 * are built at their own addresses. Walk onto the physical pressure
 * points on the server, including a deliberate wrong step. */
public class LastPassengerTest extends FairWalk {
    private int kept;
    protected boolean sea(){return false;}
    @Override protected int fieldOfView(){return 65;}
    @Override protected int delay(boolean first){return first?71:14;}

    private void expect(int flag){
        server(()->check((pages(user())&flag)==flag,"expected "+flag+" got "+pages(user())));
    }
    private void rooms(){
        square(ORRERY);
        server(()->{
            user().getInventory().clearContent();
            touch(x,12,z,Direction.SOUTH);
            check(pages(user())==0,"telescope before Sorel");
        });
        witness("Sorel","map",2);
        expect(STORY);
        server(()->touch(x,12,z,Direction.SOUTH));
        expect(SKY);
        client.waitTicks(42);
        shot("constellation",0,12.7,7,0,20,0);
        shot("carried",0,17.55,11,0,20,0);
        shot("sign",-3,15,6,-1,19,0);
        square(STACKS);
        shot("aisle",-3,3.61,9,-4,3,6);
        witness("Tal","key",2);
        expect(READER);
        shot("cabinets",5,30,0,0,32,9);
        server(()->{
            int s=TideKeys.south(TideKeys.night(user().getUUID()))?1:-1;
            touch(x,30,z-s*9,s>0?Direction.SOUTH:Direction.NORTH);
            check((pages(user())&DRAWING)==0,"wrong shelf");
            touch(x,30,z+s*9,s<0?Direction.SOUTH:Direction.NORTH);
        });
        expect(DRAWING);
        square(LILY);
        shot("watering",0,3.61,8,-4,3,6);
        witness("Aster","water",2);
        expect(GARDEN);
        server(()->touch(x,18,z-7,Direction.SOUTH));
        expect(FLIGHT);
        shot("rope",0,19.8,-4.2,0,21,-9);
        client.waitTicks(65);
        shot("first",1,20,-6.3,0,21,-10.5);
        client.waitTicks(114);
        shot("wings",0,19.69,-4.663,0,22.8,-10);
    }

    private void foot(int at,int south){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,x+at+.5,171.0625,z+south+.5,Set.of(),180,-19,false);
        });
        client.waitTicks(10);
    }
    private void step(int night,int i,int expect){
        int dx=TideKeys.mark(TideKeys.hatch(night,i));
        foot(dx,11);
        foot(dx,9);
        server(()->{
            var p=user();
            check(progress(pages(p))==expect,"step "+dx+" expected "+expect+" got "+pages(p)+
                " at "+p.position()+" ground "+p.onGround()+" sound "+key(p));
            check((key(p)&63)==dx+12,"pipe "+dx);
        });
    }
    private void organ(){
        square(ORGAN);
        int night=client.computeOnClient(mc->TideKeys.night(mc.player.getUUID()));
        step(night,0,0);
        server(()->user().setGameMode(GameType.SPECTATOR));
        meet("Perrin","ask");
        pick(2);
        picture("last");
        pick(sea()?0:1);
        picture("promise");
        leave();
        expect(STAGE);
        server(()->check(((pages(user())&SEA)!=0)==sea(),"choice"));
        time(sea()?17400:12550);
        shot("cuts",2,8.2,16,0,2,9);
        step(night,0,1);
        step(night,2,0);
        for(int i=0;i<4;i++){
            step(night,i,i+1);
            if(i==1)picture("pipe");
        }
        expect(CALLED);
        server(()->user().setGameMode(GameType.SPECTATOR));
        show();
    }

    protected void show(){
        shot("rise",0,5,18,0,20,-7);
        shot("breathe",-6,11,25,0,28,-4);
        client.waitTicks(43);
        shot("halo",7,35,29,-4,43,-4);
        shot("sky",9,38,29,-7,42,-4);
        shot("smile",21,42,14,1,42,-4);
        shot("rider",10,48,14,3,43,-4);
        shot("water",-11,39,26,-4,39,-4);
        shot("tail",-32,41,10,-12,40,0);
        shot("across",1,9,23,-3,36,0);
        shot("plaza",4,29,32,-1,36,0);
        shot("last",1,41,27,0,42,0);
        client.waitTicks(53);
        shot("end",9,34,34,4,43,0);
        shot("leave",13,42,37,9,46,0);
        client.waitTicks(115);
    }

    private void reward(){
        shot("barefoot",0,3.61,11,-4,3,6);
        int[] exp={0};
        server(()->exp[0]=user().totalExperience);
        var chosen=sea()?SeaConch.DEEP:SeaConch.HIGH;
        var other=sea()?SeaConch.HIGH:SeaConch.DEEP;
        witness("Perrin","promise_kept",2);
        expect(GIFT);
        witness("Perrin","news",2);
        server(()->{
            var p=user();
            check(p.totalExperience==exp[0]+380 && p.getInventory().countItem(chosen)==1,"one shell");
        });
        meet("Perrin","again");
        pick(2);pick(0);
        picture("trade");
        leave();
        server(()->{
            var p=user();
            check(p.getInventory().countItem(other)==1 && p.getInventory().countItem(chosen)==0,"traded");
            p.getInventory().setItem(5,new ItemStack(Items.NAUTILUS_SHELL));
        });
        meet("Perrin","replace");
        pick(2);pick(1);leave();
        server(()->{
            var bag=user().getInventory();
            check(bag.countItem(other)==1 && bag.countItem(Items.NAUTILUS_SHELL)==1,"spare refused");
            for(int i=0;i<bag.getContainerSize();i++)if(bag.getItem(i).is(other))bag.setItem(i,ItemStack.EMPTY);
        });
        meet("Perrin","lost");
        pick(2);pick(1);leave();
        server(()->{
            var p=user();
            check(p.getInventory().countItem(other)==1 && p.getInventory().countItem(Items.NAUTILUS_SHELL)==0,"replaced");
            check(((pages(p)&SEA)!=0)==sea() && p.totalExperience==exp[0]+380,"choice kept");
            kept=pages(p);
            System.out.println("LAST LIGHT "+TideKeys.order(TideKeys.night(p.getUUID()))+" sea "+sea()+" flags "+kept);
        });
    }

    @Override protected void record(){
        rooms();
        organ();
        reward();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && pages(mc.player)==kept,111);
            again.getServer().runOnServer(h->{
                level=h.overworld();
                check(pages(user())==kept && (kept&GIFT)!=0,"saved");
                check(user().getInventory().countItem(sea()?SeaConch.HIGH:SeaConch.DEEP)==1,"carried shell");
            });
        }
    }
}
