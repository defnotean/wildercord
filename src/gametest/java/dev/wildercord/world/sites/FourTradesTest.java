package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.world.sites.oathhold.GuildLane.*;
import static java.lang.Math.*;

/** Assemble both sides of all four boulevards with the existing
 * shops. Cross each lane in survival using keyboard movement. */
public class FourTradesTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 66;}
    @Override protected int distance(){return 7;}
    @Override protected int delay(boolean first){return first?68:11;}
    private double distance;

    protected void prepare(GuildLane l,String label){
        int x=l.x(-63,-53),z=l.z(-63,-53);
        int endX=l.x(81,56),endZ=l.z(81,56);
        street(label,min(x,endX),min(z,endZ),max(x,endX),max(z,endZ),true);
        time(3650);
        shot(l,"top",26.98,49.43,-4.051,26.5,1,0);
        loaded(l.x(22,0),0,l.z(22,0));
        client.waitFor(mc->Playbill.watching(mc.player)!=null,319);
    }
    protected void shot(GuildLane l,String name,double a,double y,double b,double u,double dy,double v){
        view(name,l.east(a,b)-.5,y,l.south(a,b)-.5,l.east(u,v)-.5,dy,l.south(u,v)-.5);
    }
    private void inspect(GuildLane l){
        var hook=Blocks.CHISELED_COPPER.waxed().oxidized();
        int low=15;
        for(int a=FIRST;a<=LAST;a++){
            for(int b=-2;b<=2;b++){
                int x=l.x(a,b),z=l.z(a,b);
                var space=new AABB(x+.052,170.017,z+.052,x+.948,abs(b)<2?173.98:172.97,z+.948);
                check(level.noCollision(space) && !level.noCollision(space.move(0,-.187,0)),
                    "path "+l.id()+" at "+a+" "+b);
                low=min(low,level.getBrightness(LightLayer.BLOCK,new BlockPos(x,170,z)));
            }
        }
        for(int i=0;i<4;i++){
            for(int b:new int[]{-3,3}){
                int a=upright(i),y=i==0 || i==3?7:l.light();
                check(at(l.x(a,b),y,l.z(a,b)).is(hook),"crest "+l.id()+" "+a+" "+b);
            }
            int a=bench(i),b=side(i)*3;
            check(at(l.x(a,b),1,l.z(a,b)).is(hook),"bench "+i);
        }
        check(low>=8,"unlit lane "+l+" "+low);
        System.out.println("TRADES "+l+" 165 clear stones, minimum light "+low);
    }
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
                check(p.isAlive() && !p.isPassenger() && !p.isSpectator() && !p.getAbilities().flying && p.onGround() && abs(p.getY()-170)<.031,"leave the ground");
                if(hypot(dx,dz)<.314)return true;
                p.setYRot((float)toDegrees(atan2(-dx,dz)));p.setXRot(pitch);
                return false;
            },(int)(start.distanceTo(new Vec3(x,start.y,z))*7)+54);
        }finally{
            k.releaseKey(o->o.keyUp);
            client.waitTicks(6);
            var end=client.computeOnClient(mc->mc.player.position());
            System.out.println("TRADES target "+x+" "+z+" walked from "+start+" to "+end);
            distance+=end.distanceTo(start);
        }
    }

    private void passage(GuildLane l,String label){
        prepare(l,label);
        var other=ALL.get(l.id()+1);
        var far=ALL.get(l.id()+2);
        server(()->{
            inspect(l);
            inspect(other);
        });
        shot(l,"day",10.654,2.62,.029,20.1,4.95,0);
        shot(l,"near",12.982,2.667,.108,20.4,5.619,0);
        shot(l,"oldview",32.5,2.621,.544,41.5,2.669,.551);
        shot(l,"return",41.71,2.625,.14,31,5.107,0);
        shot(l,"above",15.513,6.236,.094,19.9,7.119,.05);
        shot(l,"back",24.112,5.948,-.159,20.1,6.463,0);
        shot(other,"other",11.4,2.674,-.295,20,5.551,0);
        for(int i=0;i<4;i++){
            int a=bench(i),s=side(i);
            shot(l,"table"+i,a+.507*s,2.761,-.91*s,a,2.486,3*s);
        }
        time(12782);
        shot(l,"lit",11.541,2.638,.072,20.6,5.412,0);
        shot(l,"torch",13.41,2.698,-.355,20.7,5.472,.127);
        shot(l,"high",13.872,3.683,.031,20.1,6.114,0);
        shot(l,"crown",14.986,4.672,-.459,19.9,6.881,0);
        shot(l,"lights",39.204,2.645,-.421,31,4.256,.04);
        shot(far,"swapped",40.643,2.654,.216,30.9,5.002,.031);
        time(13963);
        shot(l,"night",11.506,2.637,-.216,20.2,5.223,0);
        shot(l,"vigil",13.117,2.702,.119,20.2,5.534,.105);
        double previous=distance;
        server(()->{
            var p=user();
            p.teleportTo(level,l.east(FIRST,0),170,l.south(FIRST,0),Set.of(),
                (float)toDegrees(atan2(-l.ax(),l.az())),-6,false);
            p.setGameMode(GameType.SURVIVAL);
            p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitTicks(16);
        move(l.east(20,0),l.south(20,0),-24);
        move(l.east(29,0),l.south(29,0),-9);
        move(l.east(LAST,0),l.south(LAST,0),-4);
        server(()->{
            var p=user();
            check(distance-previous>31.1 && p.position().distanceTo(new Vec3(
                l.east(LAST,0),170,l.south(LAST,0)))<1.1,"short walk in "+l);
            p.setGameMode(GameType.SPECTATOR);
            System.out.println("TRADES "+l+" survival "+(distance-previous));
        });
    }
    @Override protected void record(){
        passage(ALL.get(0),"tailors");
        passage(ALL.get(14),"forge");
        passage(ALL.get(28),"college");
        passage(ALL.get(42),"sails");
    }
    @Override protected void afterClose(TestWorldSave save){}
}
