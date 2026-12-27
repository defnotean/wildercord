package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** A pedestrian using the ordinary movement and interaction controls. Record
 * individual people seen through an unobstructed sight line up to 24 blocks
 * in front of the player. Only count samples taken while walking. */
abstract class WalkingVisitor implements FabricClientGameTest {
    abstract String route();
    final Set<Integer> inLane=new HashSet<>();
    int inLaneViews;
    ClientGameTestContext client;
    int x,y,z,checks,withPeople;
    final Set<Integer> known=new HashSet<>();
    Vec3 previous;
    double total,last,widest;
    String end;
    int samples;

    void check(boolean ok,String error){
        if(!ok)throw new AssertionError(error+" after "+Math.round(total)+" blocks");
    }

    void shot(String title){
        client.waitTicks(3);
        OathholdMegacityTest.shot(client,"onfoot_"+title);
    }
    static void turn(Minecraft mc,Vec3 target){
        var eye=mc.player.getEyePosition();
        var d=target.subtract(eye);
        mc.player.setYRot((float)toDegrees(atan2(-d.x,d.z)));
        mc.player.setXRot((float)-toDegrees(atan2(d.y,d.horizontalDistance())));
    }
    void face(double a,double h,double b){
        client.runOnClient(mc->turn(mc,new Vec3(a+x,h+y,b+z)));
        client.waitTicks(5);
    }
    void key(int n){
        try{
            client.getInput().pressKey(n);
            client.waitTicks(2);
        }finally{client.getInput().releaseKey(n);}
        client.waitTicks(7);
    }
    void close(){
        key(InputConstants.KEY_ESCAPE);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"still talking");
    }
    String local(){
        return client.computeOnClient(mc->mc.player.position().subtract(x,y,z).toString());
    }

    void walk(String dest,double a,double b,float pitch){
        var input=client.getInput();
        client.runOnClient(mc->{
            double dx=x+a-mc.player.getX(),dz=z+b-mc.player.getZ();
            mc.player.setYRot((float)toDegrees(atan2(-dx,dz)));
            mc.player.setXRot(pitch);
        });
        client.waitTicks(2);
        double max=client.computeOnClient(mc->hypot(x+a-mc.player.getX(),z+b-mc.player.getZ()));
        try{
            input.holdKey(o->o.keyUp);
            client.waitFor(mc->{
                var p=mc.player;
                var pos=p.position();
                double delta=pos.distanceTo(previous);
                check(p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.getAbilities().flying && delta<2,
                    "lost walker near "+dest);
                total+=delta;
                previous=pos;
                double dx=x+a-pos.x,dz=z+b-pos.z,d=hypot(dx,dz);
                if(d<.431)return true;
                p.setYRot((float)toDegrees(atan2(-dx,dz)));
                p.setXRot(pitch);
                if(samples++%10==0){
                    checks++;
                    boolean seen=false,road=false;
                    for(var resident:mc.level.getEntitiesOfClass(OathholdCitizen.class,p.getBoundingBox().inflate(24,6,24))){
                        var toward=resident.position().subtract(pos);
                        double ahead=(toward.x*dx+toward.z*dz)/d;
                        double across=(toward.x*dz-toward.z*dx)/d;
                        if(ahead<0 || abs(across)>1.2*ahead || toward.lengthSqr()>24*24 || !p.hasLineOfSight(resident))continue;
                        known.add(resident.getId());
                        if(abs(across)<5.6){
                            inLane.add(resident.getId());
                            road=true;
                        }
                        seen=true;
                    }
                    if(road)inLaneViews++;
                    if(seen){
                        last=total;
                        withPeople++;
                    }else if(total-last>widest){
                        widest=total-last;
                        end=dest+" "+(int)(pos.x-x)+","+(int)(pos.z-z);
                    }
                }
                return false;
            },(int)(max*7+92));
        }catch(AssertionError error){
            throw new AssertionError("stuck going to "+dest+" at "+local(),error);
        }finally{input.releaseKey(o->o.keyUp);}
        client.waitTicks(7);
        System.out.printf(Locale.ROOT,"%s reached %s at %s, visible %d samples %d/%d, gap %.2f%n",
            route(),dest,local(),known.size(),withPeople,checks,widest);
    }
}
