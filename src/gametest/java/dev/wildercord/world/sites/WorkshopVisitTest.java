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

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

import dev.wildercord.content.WildercordItems;
import net.fabricmc.fabric.api.entity.FakePlayer;

import static dev.wildercord.world.sites.oathhold.OuterWorkshop.*;

public final class WorkshopVisitTest extends FleetWalk {
    private OuterWorkshop q;
    private ServerPlayer reader(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private int x(int u){return q.x(u);}
    private int z(int v){return q.z(v);}
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    @Override protected int delay(boolean initial){return initial?88:16;}

    private void click(ServerPlayer p,int u,int v,boolean works){
        var block=BlockPos.containing(pos(x(u),2,z(v)));
        var hit=new BlockHitResult(Vec3.atCenterOf(block),q.face(),block,false);
        var r=UseBlockCallback.EVENT.invoker().interact(p,level,HAND,hit);
        check(r==(works?InteractionResult.SUCCESS:InteractionResult.PASS),"click "+q+" "+r);
    }
    private void attend(int u){
        var p=reader();
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,x(u)+.5,170,z(16)+.5,Set.of(),q.face().getOpposite().toYRot(),0,false);
        p.getInventory().setSelectedSlot(8);
    }
    private void peek(String label,int u,double h,int v,int a,double y,int b){
        view(label,x(u),h,z(v),x(a),y,z(b));
    }
    private void approach(OuterWorkshop lot,String name){
        q=lot;
        peek(name+"Long",1,7,32,0,13,1);
        loaded(x(4),2,z(14));
        client.waitFor(mc->WorkshopDay.current(mc.player)!=null,46);
        peek(name,0,3.07,20,0,10,3);
        server(()->{
            var p=reader();
            click(p,4,14,false);
            attend(-9);
            click(p,4,14,false);
            attend(4);
            p.setItemInHand(HAND,new ItemStack(Items.STICK));
            click(p,4,14,false);
            p.setItemInHand(HAND,ItemStack.EMPTY);
        });
    }

    private void sister(){
        approach(BELLHOUSE,"forge");
        server(()->{
            var p=reader();
            var dummy=pos(x(5),2,z(14));
            var bell=BlockPos.containing(dummy);
            level.setBlock(bell.below(),GILDED_BLACKSTONE.defaultBlockState(),2);
            level.setBlock(bell,BELL.defaultBlockState(),2);
            click(p,5,14,false);
            check(WorkshopDay.done(p)==0,"found a copy");
            level.removeBlock(bell,false);
            level.removeBlock(bell.below(),false);
            for(int i=0;i<2;i++){
                click(p,4,14,true);
                check(WorkshopDay.done(p)==1 && p.totalExperience==36 && p.getInventory().countItem(Items.BELL)==1,"bell");
            }
            check(WorkshopDay.current(p).bell()==level.getGameTime(),"ring");
            p.setGameMode(GameType.SPECTATOR);
        });
        peek("sing",1,6.83,16,0,11,4);
        peek("shard",0,3.39,12,0,4,4);
        peek("yoke",-3,10,16,0,12,4);
        peek("mouth",2,2.918,6,0,12,4);
        System.out.println("HOROLOGY Bell mould, toll and duplicate");
    }
    private void goods(){
        var p=reader();
        boolean flowers=q==GLASSHOUSE;
        var item=flowers?Items.POPPY:Items.WHEAT;
        int cost=flowers?1:3;
        int flags=flowers?3:7;
        p.setItemInHand(HAND,new ItemStack(item,cost-1));
        click(p,4,14,true);
        var food=new ItemStack(item,cost*2);
        p.setItemInHand(HAND,food);
        food.set(DataComponents.CUSTOM_NAME,Component.literal("My first harvest"));
        click(p,4,14,true);
        check(WorkshopDay.done(p)==(flowers?1:3) && food.getCount()==2*cost,"keepsake");
        food.remove(DataComponents.CUSTOM_NAME);
        if(flowers)p.setHealth(7);
        for(int i=0;i<2;i++){
            click(p,4,14,true);
            check(WorkshopDay.done(p)==flags && food.getCount()==cost,"batch count");
            check(p.totalExperience==(flowers?72:108),"xp");
            if(flowers){
                check(p.getHealth()>=13 && p.hasEffect(MobEffects.REGENERATION),"medicine");
                check(p.getInventory().countItem(Items.PINK_PETALS)==2,"petals");
            }else check(p.getInventory().countItem(Items.BREAD)==4,"bread");
        }
        p.setGameMode(GameType.SPECTATOR);
    }
    private void cutting(){
        approach(GLASSHOUSE,"garden");
        server(this::goods);
        peek("open",10,2.93,17,10,1,13);
        peek("leaves",0,3.02,16,0,6,-3);
        peek("crown",-4,6,7,0,10,-2);
        peek("petals",14,2.91,15,8,1.31,13);
        client.waitTicks(84);
        // A second practitioner treats the player from across the pool.
        server(()->{
            var p=reader();
            attend(-7);
            p.removeEffect(MobEffects.REGENERATION);
            p.setHealth(7);
            var friend=FakePlayer.get(level);
            friend.setPos(x(4)+.5,170,z(16)+.5);
            friend.setItemInHand(HAND,new ItemStack(Items.POPPY,2));
            click(friend,4,14,true);
            check(WorkshopDay.done(friend)==2 && WorkshopDay.done(p)==3,"shared award");
            check(p.getHealth()>=13 && p.hasEffect(MobEffects.REGENERATION),"did not heal group");
            check(WorkshopDay.current(p).equals(WorkshopDay.current(friend)),"separate shows");
            p.setGameMode(GameType.SPECTATOR);
        });
        peek("group",-7,2.793,16,3,3.6,12);
        peek("blossom",0,5.33,29,0,12,-1);
        peek("arch",1,3.147,17,0,8,6);
        System.out.println("HOROLOGY Flowers, custom supplies, shared treatment and private seals");
    }
    private void supper(){
        approach(BREADHOUSE,"mill");
        server(this::goods);
        peek("loaves",10,2.51,10,11,2.408,8);
        peek("turn",4,15,25,0,26,6);
        peek("vanes",2,25,17,0,25,5);
        peek("wheat",-9,7,23,0,18,-2);
        peek("frame",-6,20,-1,0,25,5);
        peek("street",0,5.366,31,0,15,3);
        peek("counter",-12,3.014,15,-11,2.1,7);
        peek("sheaf",-10,7,17,-12,8,6);
        System.out.println("HOROLOGY Wheat quantities, batch of four and mill");
    }
    private void add(int u,int expected){
        server(()->{
            attend(u);
            var p=reader();
            p.setItemInHand(HAND,ItemStack.EMPTY);
            for(int i=0;i<2;i++){
                click(p,u,14,true);
                int n=WorkshopDay.current(p).display(level.getGameTime());
                check(n==expected,"balance "+n);
                if(n==7)paid(p);
                else check(WorkshopDay.done(p)==7 && p.totalExperience==108,"early payment");
            }
            p.setGameMode(GameType.SPECTATOR);
        });
        client.waitFor(mc->WorkshopDay.current(mc.player).load()==expected,38);
    }
    private void paid(ServerPlayer p){
        check(WorkshopDay.done(p)==15 && p.totalExperience==240,"record "+WorkshopDay.done(p)+" "+p.totalExperience);
        var inv=p.getInventory();
        check(inv.countItem(Items.GOLDEN_APPLE)==2 && inv.countItem(WildercordItems.MANA_CRYSTAL)==4
            && inv.countItem(Items.GOLD_INGOT)==6 && inv.countItem(Items.BELL)==1,"awards");
    }
    private void six(){
        approach(WEIGHHOUSE,"measure");
        add(4,1);
        peek("low",0,7,23,0,11,7);
        add(7,6);
        peek("iron",0,7,23,0,11,7);
        peek("weight",8,10,16,6,9,7);
        add(4,7);
        peek("justice",0,7,23,0,11,7);
        peek("gold",-7,10,16,-6,9,7);
        time(16100);
        peek("night",2,5,26,0,13,6);
        System.out.println("HOROLOGY Both pans, two slopes and balance");
    }

    @Override protected void record(){
        place("north",-112,-731,112,-648,HighStreetWalkTest::build);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        sister();
        cutting();
        place("south",-112,648,112,731,HighStreetWalkTest::build);
        supper();
        six();
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(44);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                paid(p);
                var d=WorkshopDay.current(p);
                check(d==null || d.display(p.level().getGameTime())==0,"weights carried into new session");
                System.out.println("HOROLOGY Four seals and 240 XP saved, machines reset");
            });
        }
    }
}
