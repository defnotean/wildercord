package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Enter from the street and go up on the real stairs. Try the cyan
 * pillow, spend the night under the red canopy, and walk out again. */
public final class ChimneyRoomsTest extends CrewWalkTest {
    private double distance;
    private long day;
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 65;}
    @Override protected int delay(boolean first){return first?66:13;}

    private void move(double x,double z,float pitch){
        var k=client.getInput();
        var start=client.computeOnClient(mc->mc.player.position());
        client.runOnClient(mc->{
            mc.player.setYRot((float)toDegrees(atan2(mc.player.getX()-x,z-mc.player.getZ())));
            mc.player.setXRot(pitch);
        });
        client.waitTicks(2);
        try{
            k.holdKey(o->o.keyUp);
            client.waitFor(mc->{
                var p=mc.player;
                double dx=x-p.getX(),dz=z-p.getZ();
                check(p.isAlive() && !p.isPassenger() && !p.isSpectator() && !p.getAbilities().flying,"leave the ground");
                if(hypot(dx,dz)<.314)return true;
                p.setYRot((float)toDegrees(atan2(-dx,dz)));p.setXRot(pitch);
                return false;
            },(int)(start.distanceTo(new Vec3(x,start.y,z))*7)+54);
        }finally{
            k.releaseKey(o->o.keyUp);
            client.waitTicks(6);
            var end=client.computeOnClient(mc->mc.player.position());
            System.out.println("CHIMNEY target "+x+" "+z+" walked from "+start+" to "+end);
            distance+=end.distanceTo(start);
        }
    }
    private void lie(int z,String label,boolean leaveEarly){
        move(-272.38,z+.5,23);
        var foot=new BlockPos(-274,176,z);
        var head=foot.west();
        client.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atCenterOf(foot)));
        client.waitTicks(6);
        client.waitFor(mc->mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(foot),43);
        picture(label+"_cover");
        var k=client.getInput();
        k.pressKey(o->o.keyUse);
        try{client.waitFor(mc->mc.player.isSleeping(),97);}
        finally{k.releaseKey(o->o.keyUse);}
        client.waitTicks(9);
        server(()->{
            check(user().getSleepingPos().orElseThrow().equals(head),"wrong pillow");
            check(level.getBlockState(head).getValue(BedBlock.OCCUPIED),"cold bed");
        });
        picture(label+"_pillow");
        if(leaveEarly)server(()->user().stopSleepInBed(true,true));
        client.waitFor(mc->!mc.player.isSleeping(),348);
        client.waitTicks(15);
        picture(label+"_morning");
        server(()->{
            check(!level.getBlockState(head).getValue(BedBlock.OCCUPIED) && level.noCollision(user()),"no room to get up");
            check(floorDiv(level.getOverworldClockTime(),24000L)==day+(leaveEarly?0:1),"daybreak");
            System.out.println("CHIMNEY woke from "+label+" at "+user().position());
        });
        move(-272.38,z+.5,12);
    }
    @Override protected void record(){
        street("lodging",-350,211,-208,341,true);
        time(2680);
        view("valance",-282.431,2.523,267.417,-275.091,3.21,270);
        loaded(-277,1,272);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,286);
        view("day",-270.526,8.834,271.085,-275.469,8.634,271.052);
        view("both",-270.896,8.857,270.501,-274.286,8.33,270.5);
        view("key",-272.581,8.93,270.501,-275,8.899,270.5);
        view("teal",-271.378,8.566,271.265,-274.35,8.245,269);
        view("fringe",-272.641,7.943,269.816,-274.35,8.328,272.689);
        time(14400);
        view("night",-270.896,8.857,270.501,-274.286,8.33,270.5);
        world.getServer().runCommand("gamerule advance_time true");
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            check(p.getMainHandItem().isEmpty(),"empty hand");
            p.teleportTo(level,-282.58,170,269.476,Set.of(),-90,3,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
            day=floorDiv(level.getOverworldClockTime(),24000L);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitTicks(22);
        move(-266.269,269.485,1);
        move(-266.259,266.031,10);
        client.runOnClient(mc->WalkingVisitor.turn(mc,new Vec3(-274,176,266)));
        picture("stair");
        move(-273.57,266,-19);
        move(-273.58,268.489,13);
        move(-272.319,268.548,7);
        server(()->check(abs(user().getY()-176)<.021,"floor"));
        lie(269,"jade",true);
        lie(272,"red",false);
        move(-272.323,268.494,9);
        move(-273.58,268.496,6);
        move(-273.583,266.09,11);
        move(-266.223,266.09,27);
        move(-266.218,269.463,12);
        move(-282.324,269.49,1);
        picture("out");
        server(()->{
            check(user().getX()< -282 && abs(user().getY()-170)<.052 && distance>62,"doorstep "+user().position());
            System.out.println("CHIMNEY walked "+distance+" blocks and used both pillows");
        });
    }
    @Override protected void afterClose(TestWorldSave save){}
}
