package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.WheelClock.*;
import static net.minecraft.world.InteractionHand.*;

public class GreatWheelTest extends FairWalk {
    @Override protected int fieldOfView(){return 75;}

    protected void queue(){
        server(()->{
            var p=user();
            var at=BlockPos.containing(pos(x+2,2,z+7));
            var hit=new BlockHitResult(Vec3.atCenterOf(at),Direction.SOUTH,at,false);
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(MAIN_HAND,new ItemStack(Items.STICK));
            p.teleportTo(level,x+2.5,171,z+9.5,Set.of(),180,12,false);
            var button=UseBlockCallback.EVENT.invoker();
            check(button.interact(p,level,MAIN_HAND,hit)!=InteractionResult.SUCCESS,"full hand");
            p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            check(button.interact(p,level,OFF_HAND,hit)!=InteractionResult.SUCCESS,"off hand");
            check(button.interact(p,level,MAIN_HAND,hit)==InteractionResult.SUCCESS,"wheel entry");
            check(button.interact(p,level,MAIN_HAND,hit)==InteractionResult.SUCCESS,"queue double click");
        });
        client.waitFor(mc->mc.player.getVehicle() instanceof HourCoach,113);
        server(()->{
            check(user().getVehicle() instanceof HourCoach,"server agreed");
            check(count()==1,"one coach");
        });
    }
    private int count(){
        return level.getEntitiesOfClass(HourCoach.class,new AABB(pos(x-25,-2,z-8),pos(x+25,55,z+8))).size();
    }
    protected void safelyOff(){
        client.waitFor(mc->!mc.player.isPassenger() && mc.player.getY()<172 && mc.player.getZ()<z-2,115);
        client.waitTicks(12);
        server(()->{
            var p=user();
            check(!(p.getVehicle() instanceof HourCoach) && count()==0,"coach left the circuit");
            check(p.isAlive() && p.getHealth()==p.getMaxHealth(),"safe landing");
            check(p.position().distanceTo(pos(x,2,z-6))<1,"north exit "+p.position());
        });
    }

    private double peak,left=48,right=-48;
    private void read(){
        var p=user();
        if(!(p.getVehicle() instanceof HourCoach h))return;
        double r=h.getX()-.5-x,height=h.getY()-169;
        check(Math.abs(Math.hypot(r,height+DROP-H)-R)<.015,"axle "+r+" "+height);
        check(p.position().distanceTo(h.position())<1.8,"seat "+p.position());
        check(p.getHealth()==p.getMaxHealth(),"safe ride");
        peak=Math.max(peak,height);
        left=Math.min(left,r);
        right=Math.max(right,r);
    }

    @Override protected void record(){
        square(FairDay.WHEEL);
        server(()->check(HourCoach.TYPE.canSerialize(),"rideable vehicle type"));
        shot("station",1,4,15,0,9,0);
        queue();
        try{
            for(int i=0;i<95;i++){
                client.waitTicks(8);
                server(this::read);
                if(i==1)picture("aboard");
                if(i==6)client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
                if(i==15)picture("climb");
                if(i==24)client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
                if(i==40)picture("top");
                if(i==51)picture("lookout");
                if(client.computeOnClient(mc->!mc.player.isPassenger()))break;
            }
        }finally{client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));}
        safelyOff();
        check(peak>38 && left< -17 && right>17,"journey "+peak+" "+left+" "+right);
        server(()->check((PennyPost.pages(user())&PennyPost.VIEW)!=0,"remember a ride before the story"));
        System.out.println("TURN left "+left+" right "+right+" high "+peak);
        queue();
        client.waitTicks(148);
        server(()->{
            check(user().getY()>179,"high early exit "+user().position());
            user().stopRiding();
        });
        safelyOff();
        queue();
        client.waitTicks(175);
        server(()->check(user().getY()>180 && count()==1 && user().isPassenger(),"sign out at height"));
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && !mc.player.isPassenger() && mc.player.getY()<172,103);
            client.waitTicks(32);
            again.getServer().runOnServer(h->{
                level=h.overworld();
                var p=user();
                check(p.isAlive() && p.getHealth()==p.getMaxHealth() && p.position().distanceTo(pos(x,2,z-6))<1,"exit after save "+p.position());
                check(count()==0 && !p.isPassenger(),"no saved coach");
                System.out.println("TURN full turn, early exit and return from a save at height");
            });
        }
    }
}
