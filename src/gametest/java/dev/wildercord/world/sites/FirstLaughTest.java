package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.FirstLaugh.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionResult.SUCCESS;
import static net.minecraft.world.level.block.Blocks.*;

/** Two fresh worlds exercise the two sides of the choice.
 * Players walk, use the wheel and reply through the ordinary dialogue
 * UI. The camera transfers between three disjoint built areas. */
public class FirstLaughTest extends WindPeopleTest {
    protected boolean river(){return false;}
    protected String take(){return river()?"river":"sun";}
    protected CarpKite chosen(){return river()?CarpKite.RIVER:CarpKite.SUN;}
    private int progress(){return pages(user());}
    private void state(int mask){server(()->check((progress()&mask)==mask,"stage "+mask+" actual "+progress()));}
    private void detail(String name){picture(take()+"_"+name);}

    private void turn(){
        var p=user();
        var at=new BlockPos(928,171,-265);
        var hit=new BlockHitResult(Vec3.atCenterOf(at),Direction.WEST,at,false);
        p.getInventory().clearContent();
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,925.5,170,-264.5,Set.of(),-90,8,false);
        p.setItemInHand(MAIN_HAND,new ItemStack(Items.STICK));
        check(UseBlockCallback.EVENT.invoker().interact(p,level,MAIN_HAND,hit)!=SUCCESS && progress()==0,"full hand");
        p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
        check(UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.OFF_HAND,hit)!=SUCCESS && progress()==0,"off hand");
        p.setGameMode(GameType.SPECTATOR);
        touch(928,2,-265,Direction.WEST);
        touch(928,2,-265,Direction.WEST);
        check(progress()==UP,"one lift for two quick turns");
    }

    private void sketch(){
        town(-1);
        witness("Miri","before_"+take(),2);
        server(()->check(progress()==0,"no sketch yet"));
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer kite"));
        server(this::turn);
        client.waitFor(mc->pages(mc.player)==UP,52);
        view("rise",922,4.841,-272,932,6,-273);
        view("high",923,3.317,-269,932,6,-273);
        view("board",932,2.25,-273,932,6.315,-273);
        server(()->{
            var p=user();
            check(progress()==UP,"spectator saw the drawing");
            p.teleportTo(level,932.5,170,-272.5,Set.of(),-90,0,false);
            p.setGameMode(GameType.SURVIVAL);
        });
        client.waitTicks(10);
        server(()->{
            check(progress()==UP,"must look up");
            user().teleportTo(level,932.5,170,-272.5,Set.of(),-90,-88,false);
        });
        client.waitFor(mc->(pages(mc.player)&SEEN)!=0,68);
        detail("chalk");
        state(UP|SEEN);
        server(()->user().setGameMode(GameType.SPECTATOR));
        meet("Miri","slate_"+take());
        pick(2);
        detail("send");
        state(SLATE);
        leave();
    }

    private void silk(){
        town(1);
        server(()->{
            touch(938,17,246,Direction.SOUTH);
            check((progress()&FLY)==0,"cannot fly the blank");
        });
        meet("Yun","yun_"+take());
        pick(2);
        detail("choice");
        pick(river()?1:0);
        detail("paint");
        state(SILK);
        server(()->check(((progress()&JOKE)!=0)==river() && ((progress()&WAVE)!=0)==river(),"matching pattern"));
        leave();
        view("rail",927.2,19,242,928,18.6,244);
        meet("Nim","nim_"+take());
        pick(2);
        detail("line");
        state(READY);
        leave();
        server(()->touch(938,17,246,Direction.SOUTH));
        state(FLY);
        view("paper",927,19,244,925,20,245);
        view("growing",927,19.156,244,921,22,245);
        view("wings",927.21,21.265,245,921,23,245);
        view("picture",926.07,23.327,247,922,23,245);
        view("three",936,33,243,921,28,244);
    }

    private int count(){return user().getInventory().countItem(chosen());}
    private void sailor(){
        place("gift_"+take(),787,99,945,226,this::basin);
        view("way",850,3.83,216,850,8,199);
        loaded(850,1,190);
        view("hello",850,3.21,193,850,3.421,190);
        meet("Tob","tob_"+take());
        pick(2);
        state(GIFT);
        detail("thanks");
        leave();
        server(()->{
            var p=user();
            check(count()==1,"one gift");
            var second=FakePlayer.get(level);
            check(pages(second)==0,"player specific");
            second.setItemInHand(MAIN_HAND,new ItemStack(chosen()));
            chosen().use(level,second,MAIN_HAND);
            check(flight(second)==0 && pages(second)==0,"borrowed kite");
        });
        witness("Tob",take()+"_again",2);
        server(()->check(count()==1,"no duplicate"));
    }

    private double top,far;
    private void travel(){
        var p=user();
        double h=p.getY()-171,d=932.5-p.getX();
        top=Math.max(top,h);far=Math.max(far,d);
        check(p.isAlive(),"alive at "+p.position());
    }

    private void pull(){
        var p=user();
        int slot=p.getInventory().findSlotMatchingItem(new ItemStack(chosen()));
        check(slot>=0,"missing on launch");
        if(slot!=8)p.setItemInHand(MAIN_HAND,p.getInventory().removeItem(slot,1));
        check(p.getMainHandItem().is(chosen()),"held");
        check(chosen().use(level,p,MAIN_HAND)==SUCCESS,"kite use");
        check(flight(p)!=0 && (flight(p)<0)==river(),"visible line");
        check(p.getCooldowns().isOnCooldown(new ItemStack(CarpKite.RIVER)) &&
              p.getCooldowns().isOnCooldown(new ItemStack(CarpKite.SUN)),"two reels share the wind");
        check(chosen().use(level,p,MAIN_HAND)==InteractionResult.FAIL,"double launch");
    }

    private void flightTest(){
        view("takeoff",932,3.54,217,911,9,217);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            p.teleportTo(level,932.5,171,217.5,Set.of(),90,-9,false);
        });
        client.waitTicks(12);
        client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        try{
            server(this::pull);
            client.waitFor(mc->flight(mc.player)!=0,40);
            for(int j=1;j<=22;j++){
                client.waitTicks(3);
                server(this::travel);
                if(j==2 || j==4 || j==6 || j==9)detail("glide"+j);
            }
            server(()->{
                System.out.println("CARP "+take()+" rise "+top+" range "+far+" ends "+user().position());
                check(top>(river()?1.4:11) && far>(river()?14:2),"flight envelope "+top+" "+far);
            });
            client.waitFor(mc->mc.player.onGround() && flight(mc.player)==0,343);
            server(()->{
                check(user().isAlive() && user().getHealth()==user().getMaxHealth(),"safe landing");
                user().setGameMode(GameType.SPECTATOR);
            });
        }finally{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
        }
    }

    private void ask(String name,int index){
        meet("Nim",take()+"_"+name+"_return");
        pick(2);
        if(name.equals("change"))detail("knots");
        pick(index);
        detail(name);
        leave();
    }

    private CarpKite cut(){return river()?CarpKite.SUN:CarpKite.RIVER;}
    private void recut(){
        view("again",927.2,19,242,928,18.6,244);
        loaded(929,22,242);
        server(()->{
            var p=user();
            var bag=p.getInventory();
            check(bag.getItem(0).isEmpty() && bag.getItem(8).is(chosen()),"in hand");
            bag.setItem(0,bag.removeItem(8,1));
            p.getCooldowns().addCooldown(bag.getItem(0),112);
        });
        ask("wait",0);
        server(()->{
            var p=user();
            check(count()==1,"wait for the pull");
            for(int i=0;i<485;i++)p.getCooldowns().tick();
            p.getInventory().getItem(0).set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                net.minecraft.network.chat.Component.literal("Tob"));
        });
        ask("name",0);
        server(()->{
            check(count()==1 && user().getInventory().getItem(0).getHoverName().getString().equals("Tob"),"preserve the name");
            user().getInventory().getItem(0).remove(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
        });
        ask("change",0);
        server(()->{
            var bag=user().getInventory();
            check(count()==0 && bag.countItem(cut())==1 && ((progress()&WAVE)!=0)!=river(),"one reel exchanged");
            check(((progress()&JOKE)!=0)==river(),"painting unchanged");
            bag.setItem(1,new ItemStack(Items.STRING));
            bag.setItem(2,new ItemStack(Items.PAPER));
        });
        ask("have",1);
        server(()->{
            var bag=user().getInventory();
            check(bag.countItem(cut())==1 && bag.countItem(Items.PAPER)==1 && bag.countItem(Items.STRING)==1,
                "already in pack");
            bag.removeItem(bag.findSlotMatchingItem(new ItemStack(cut())),1);
            check(bag.countItem(cut())==0,"lost");
            bag.getItem(2).set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                net.minecraft.network.chat.Component.literal("My deed"));
        });
        ask("deed",1);
        server(()->{
            var bag=user().getInventory();
            check(bag.countItem(cut())==0 && bag.countItem(Items.STRING)==1 &&
                bag.getItem(2).getHoverName().getString().equals("My deed"),"deed protected");
            bag.setItem(3,new ItemStack(Items.PAPER));
        });
        ask("mend",1);
        server(()->{
            var bag=user().getInventory();
            check(count()==0 && bag.countItem(cut())==1 && bag.countItem(Items.PAPER)==1 &&
                bag.countItem(Items.STRING)==0 && bag.getItem(2).getHoverName().getString().equals("My deed"),
                "one of each to mend");
            System.out.println("CARP "+take()+" kept a name and deed, changed reels and replaced a lost kite");
        });
    }

    @Override protected void record(){
        sketch();
        silk();
        sailor();
        flightTest();
        recut();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(35);
            again.getServer().runOnServer(h->{
                level=h.overworld();
                check(count()==0 && user().getInventory().countItem(cut())==1 && ((progress()&WAVE)!=0)!=river() &&
                    (progress()&GIFT)!=0 && ((progress()&JOKE)!=0)==river(),"saved picture and reel");
                System.out.println("CARP "+take()+" saved the sailor's gift and decision");
            });
            client.waitFor(mc->(pages(mc.player)&GIFT)!=0,66);
        }
    }
}
