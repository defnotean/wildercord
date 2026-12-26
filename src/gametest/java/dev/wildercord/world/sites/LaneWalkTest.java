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

public final class LaneWalkTest extends FleetWalk {
    @Override protected int delay(boolean first){return first?87:20;}
    @Override protected int distance(){return 8;}
    private ServerPlayer visitor(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private void tap(Lane l,boolean buy){
        var p=visitor();
        p.teleportTo(level,l.x(2)+.5,171,l.z()+.5,Set.of(),90*l.side(),45,false);
        var at=new BlockPos(l.x(1),171,l.z());
        var hit=new BlockHitResult(Vec3.atCenterOf(at),l.side()>0?Direction.EAST:Direction.WEST,at,false);
        p.setShiftKeyDown(buy);
        var r=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
        p.setShiftKeyDown(false);
        check(r==InteractionResult.SUCCESS,l.trade()+" "+r);
    }

    private void visit(Lane l){
        var p=visitor();
        p.setGameMode(GameType.SURVIVAL);
        var inv=p.getInventory();
        inv.setSelectedSlot(8);
        var deal=LaneTrade.at(l.trade());
        int n=inv.countItem(deal.goods());
        check(deal.amount()<=deal.goods().getDefaultInstance().getMaxStackSize(),"pack");
        inv.setItem(8,ItemStack.EMPTY);
        tap(l,false);
        tap(l,true);
        inv.setItem(8,new ItemStack(Items.PAPER));
        tap(l,true);
        check(inv.countItem(Items.PAPER)==1 && inv.countItem(deal.goods())==n,"bad tender "+l);
        inv.setItem(8,new ItemStack(Items.EMERALD,deal.price()+2));
        tap(l,false);
        check(inv.countItem(Items.EMERALD)==deal.price()+2 && inv.countItem(deal.goods())==n,"inspection "+l);
        tap(l,true);
        check(inv.countItem(Items.EMERALD)==2 && inv.countItem(deal.goods())==n+deal.amount(),"sale "+l);
        inv.setItem(8,ItemStack.EMPTY);
        p.setGameMode(GameType.SPECTATOR);
        System.out.println("LANE bought "+deal.sign()+" "+deal.amount()+" for "+deal.price());
    }

    private void row(int ward,int x,int z,int ahead){
        int z0=z-37+Math.min(0,ahead*48),z1=z+37+Math.max(0,ahead*48);
        var four=new java.util.ArrayList<Lane>();
        var all=new java.util.ArrayList<Lane>();
        for(int offset:new int[]{0,48*ahead})for(int s:new int[]{-1,1})
            for(var l:Lane.block(x+24*s,z+offset)){
                if(l.side()!=-s)continue;
                if(offset==0)four.add(l);
                all.add(l);
            }
        check(four.size()==4 && four.stream().map(Lane::trade).distinct().count()==4,"four trades");
        place("lane"+ward,x-51,z0,x+51,z1,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            var street=new CityFootpath(level,169,x-43,z0,x+43,z1).from(x,0,z);
            for(var l:all){
                check(at(l.x(1),2,l.z()).is(CHISELED_TUFF_BRICKS),"display "+l);
                check(at(l.x(1),2,l.z(-3)).is(ward==1?QUARTZ_SLAB:SPRUCE_SLAB),"bench "+l);
                for(int i=-4;i<=4;i++)street.steps(l.x(2),1,l.z(i));
                street.steps(l.x(-7),1,l.z());
            }
            System.out.println("LANE "+ward+" nine flagstones and inside of "+all.size()+" shops");
        });
        time(2800);
        view("far",x,11,z-ahead*26,x,9,z+ahead*34);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,60);
        loaded(four.getFirst().x(1),2,four.getFirst().z());
        view("walk",x+.41,2.629,z-ahead*21,x,4.9,z+ahead*4);
        view("front",x-.37,3.19,z-ahead*16,x,5.9,z);
        view("rope",x-.71,7.69,z-ahead*19,x,8.39,z);
        view("pair",x,3.49,z+ahead*5,x,3.97,z+ahead*19);
        view("back",x-.34,3,z+ahead*26,x,4.2,z-ahead*6);
        for(var l:four){
            String a=l.trade().name().toLowerCase(java.util.Locale.ROOT);
            int s=l.side();
            view(a+"_wall",l.x(6),4.307,l.z()+s*4.81,l.x(1),5.274,l.z());
            view(a+"_good",l.x(3)+s*.213,3.983,l.z()-s*.341,l.x(1),3.542,l.z());
            view(a+"_face",l.x(5),3.488,l.z(),l.x(1),4.061,l.z());
        }
        time(17242);
        view("night",x+.11,2.68,z-ahead*18,x,4.49,z+ahead*7);
        view("lamp",x-.514,5.448,z+ahead*8,x,6.024,z+ahead*15);
        server(()->four.forEach(this::visit));
    }

    @Override protected void record(){
        row(0,-816,-264,-1);
        row(1,480,-312,-1);
        row(2,-816,504,1);
        row(3,336,696,1);
    }
}
