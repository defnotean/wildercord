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


import net.minecraft.world.entity.projectile.arrow.Arrow;

public final class EightEndsTest extends FleetWalk {
    private ServerPlayer reader(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private int card;
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    @Override protected int delay(boolean initial){return initial?124:23;}

    private void trails(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var path=new CityFootpath(level,169,-179,-195,-43,-55).from(-74,16,-66);
        int n=0;
        for(var job:OathholdPopulation.sampleAllPlannedCitizens()){
            if(job.lx()>-47 || job.lx()<-90 || job.lz()<-189 || job.lz()>-61 || job.ly()<17)continue;
            path.steps(job.lx(),job.ly()-1,job.lz());
            n++;
        }
        check(n==58,"posts "+n);
        for(int i=0;i<4;i++){
            int x=EightEnds.laneX(i);
            for(int u=-3;u<=3;u++)path.steps(x+u,16,-164);
            path.near(x+2,16,-158);
            for(int s:new int[]{-1,1}){
                check(at(x+s,18,-184).is(TARGET),"lost target");
                for(int z=-183;z<=-164;z++)for(int y=17;y<=20;y++)
                    check(at(x+s,y,z).isAir(),"lane "+(x+s)+" "+y+" "+z);
            }
        }
        for(int x=-94;x<=-49;x++)path.steps(x,16,-128);
        for(int x:new int[]{-85,-62})for(int u:new int[]{-3,-2,2,3})
            for(int z=-153;z<=-133;z++)path.steps(x+u,16,z);
        book(-85,17,-158,3);
        book(-58,17,-155,2);
        book(-75,17,-78,2);
        book(-48,17,-93,1);
        System.out.println("ENDS 58 posts, 8 targets, 28 marks, 4 books, two tilts and an open cross street");
    }
    private void table(){
        var p=reader();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        p.teleportTo(level,-82.5,186,-155.5,Set.of(),180,0,false);
        var pos=BlockPos.containing(pos(-83,17,-158));
        var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.SOUTH,pos,false);
        for(int i=-1;i<=1;i++){
            p.setItemInHand(HAND,i<0?new ItemStack(Items.STICK):ItemStack.EMPTY);
            var r=UseBlockCallback.EVENT.invoker().interact(p,level,HAND,hit);
            check(r==(i<0?InteractionResult.PASS:InteractionResult.SUCCESS),"bow "+r);
            check(p.getInventory().countItem(Items.ARROW)==(i<0?0:32),"supply");
            check(p.getInventory().countItem(Items.BOW)==(i<0?0:1),"supply");
        }
    }

    /** Real server arrows with the vertical release velocity solved
     * for the chosen impact point. No direct calls to the scoring hook. */
    private void shoot(int i,boolean fair,boolean center){
        server(()->{
            var p=reader();
            int lane=i/2;
            int x=EightEnds.laneX(lane)+((i&1)==0?-1:1);
            double z=fair?-163.5:-176.5;
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,x+.5,186,z,Set.of(),180,0,false);
            var arrow=new Arrow(level,p,new ItemStack(Items.ARROW),new ItemStack(Items.BOW));
            double x0=x+(center?.5:.674);
            arrow.setPos(x0,187.5,z);
            double distance=183+z,fall=0,vy=0;
            for(double speed=3;distance>0;speed*=.99){
                fall+=Math.min(1,distance/speed)*vy;
                distance-=speed;
                vy=vy*.99+.05;
            }
            arrow.setDeltaMovement(0,fall*3/(183+z),-3);
            check(level.addFreshEntity(arrow),"launch");
        });
        client.waitTicks(14);
        server(()->{
            var p=reader();
            int value=EightEnds.scores(p);
            if(!fair)check(value==card,"short shot");
            else{
                int score=EightEnds.best(value,i);
                check(center?score==15:score>=8 && score<15,"shot "+i+" score "+score);
                check(EightEnds.touched(value)==(center?8:i+1),"tally "+value);
            }
            card=value;
        });
    }
    private void receipts(ServerPlayer p){
        check(EightEnds.total(EightEnds.scores(p))==120,"centers");
        check(p.totalExperience==220,"paid "+p.totalExperience);
        check(p.getInventory().countItem(Items.BOW)==2 && p.getInventory().countItem(Items.ENCHANTED_GOLDEN_APPLE)==1,"prizes");
        boolean prize=false;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            var bow=p.getInventory().getItem(i);
            if(bow.is(Items.BOW) && bow.isEnchanted() && bow.getHoverName().getString().contains("Laundry"))prize=true;
        }
        check(prize,"prize bow");
    }

    @Override protected void record(){
        place("lists",-181,-212,16,-30,c->{
            highCity(c);
            OathholdPopulation.build(c);
        });
        server(this::trails);
        view("yard",-56,37,-81,-77,18,-117);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,47);
        loaded(-74,16,-101);
        view("floor",-70,19.21,-83,-74,21,-108);
        view("benches",-76,20,-92,-87,21,-111);
        view("cross",-45,20,-123,-93,26,-129);
        view("path",-51,18.88,-107,-50,20,-82);
        view("tilt",-74,19.91,-130,-74,21,-162);
        view("work",-77,19,-142,-79,18,-147);
        view("bows",-73,20,-154,-73,20,-179);
        view("butts",-73,21,-170,-73,21,-184);
        view("long",-94,44,-166,-74,18,-151);
        view("line",-84,18.65,-163,-85,18,-184);
        view("borrow",-84,19,-154,-84,18,-158);
        server(this::table);
        shoot(0,false,false);
        for(int i=0;i<8;i++)shoot(i,true,false);
        server(()->{
            check(reader().totalExperience==120,"bow");
            System.out.println("ENDS Eight marks "+EightEnds.total(card)+" XP "+reader().totalExperience);
            reader().setGameMode(GameType.SPECTATOR);
        });
        view("eight",-73,19,-169,-73,20,-184);
        for(int i=7;i>=0;i--)shoot(i,true,true);
        shoot(7,true,true);
        server(()->{receipts(reader());reader().setGameMode(GameType.SPECTATOR);});
        view("perfect",-85,19,-175,-85,19,-184);
        view("range",-72,21,-168,-73,22,-184);
        view("cloth",-79,24,-78,-74,23,-100);
        time(16100);
        view("gold",-73,21,-161,-73,21,-184);
        view("night",-74,21,-79,-74,22,-108);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(35);
            again.getServer().runOnServer(s->{
                receipts(s.getPlayerList().getPlayers().getFirst());
                System.out.println("ENDS Eight centers, 220 XP, two bows and one apple after reopen");
            });
        }
    }
}
