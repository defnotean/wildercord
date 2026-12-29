package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OpenHouses;
import dev.wildercord.world.sites.oathhold.Playbill;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** The same cameras as QuietStreetsTest at two previous blind spots.
 * Also inspect all 88 entrances in the survey and walk both streets. */
public class TownhouseDoorsTest extends FourTradesTest {
    private final HashSet<Integer> visited=new HashSet<>();
    private double distance;
    private void inspect(OpenHouses h){
        var copper=Blocks.CHISELED_COPPER.waxed();
        check(at(h.x(3),5,h.z(1)).is(copper.weathered()),"bracket "+h);
        check(at(h.x(3),4,h.z(1)).isAir(),"swing "+h);
        check(at(h.x(-3),4,h.z(1)).is(copper.oxidized()),"awning "+h);
        check(at(h.x(-3),1,h.z(0)).is(copper.exposed()),"sill "+h);
        for(int i=-4;i<=-2;i++){
            check(at(h.x(i),2,h.z(0)).isAir() && at(h.x(i),3,h.z(0)).isAir(),"opening "+h);
            for(int y=1;y<=3;y++)check(at(h.x(i),y,h.z(-1)).isAir(),"staff "+h);
        }
        for(int u=-5;u<=5;u++)for(int v=-1;v<=2;v++){
            if(v<2 && !(u==0 || u>=-4 && u<=-2 && v==-1))continue;
            var box=new AABB(h.x(u)+.146,170.021,h.z(v)+.146,h.x(u)+.854,171.967,h.z(v)+.854);
            check(level.noCollision(box) && !level.noCollision(box.move(0,-.14,0)),"walk "+u+" "+v+" "+h);
        }
    }
    private void ward(String title,int x0,int z0,int x1,int z1){
        street(title,x0,z0,x1,z1,true);
        time(3410);
        double x=(x0+x1)/2.,z=(z0+z1)/2.;
        view("above",x+1,71,z-8,x,0,z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,292);
        server(()->{
            int start=visited.size();
            for(var h:OpenHouses.ALL){
                if(h.cx()<x0 || h.cx()>x1 || h.cz()<z0 || h.cz()>z1)continue;
                check(visited.add(h.id()),"duplicate "+h);
                inspect(h);
            }
            System.out.println("WINDOWS "+title+" "+(visited.size()-start)+" clear fronts");
        });
    }
    protected void close(OpenHouses h,String title){
        view(title+"_entry",h.east(-2.84)-.5,2.763,h.south(4.196)-.5,
            h.east(-3)-.5,3.029,h.south(.509)-.5);
        loaded(h.x(-3),1,h.z(0));
        view(title+"_stall",h.east(-2.344)-.5,2.636,h.south(3.426)-.5,
            h.east(-3.14)-.5,2.696,h.south(.381)-.5);
        view(title+"_mark",h.east(-.047)-.5,2.927,h.south(2.492)-.5,
            h.east(3.11)-.5,4.119,h.south(1.981)-.5);
        view(title+"_back",h.east(6.241)-.5,2.962,h.south(2.151)-.5,
            h.east(3.011)-.5,4.096,h.south(1.966)-.5);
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
            System.out.println("WINDOWS target "+x+" "+z+" walked from "+start+" to "+end);
            distance+=end.distanceTo(start);
        }
    }


    private void walk(int x,int z){
        time(2830);
        view("morning",x+.53-10,2.62,z+.42,x+.5,3.92,z+.5);
        loaded(x,0,z);
        view("street",x+.53-10,2.62,z+.42,x+.5,3.92,z+.5);
        view("return",x+.37+10,2.62,z+.54,x+.5,3.41,z+.5);
        time(14248);
        view("night",x+.53-10,2.62,z+.42,x+.5,3.92,z+.5);
        server(()->{
            var p=user();
            p.teleportTo(level,x-12.5,170,z+.5,Set.of(),-90,-7,false);
            p.setGameMode(GameType.SURVIVAL);
            p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitTicks(16);
        move(x+1.5,z+.5,-16);
        move(x+14.5,z+.5,-4);
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    @Override protected void record(){
        ward("west", -96,-16,-17,63);
        close(OpenHouses.ALL.get(22),"coins");
        close(OpenHouses.ALL.get(20),"smith");
        ward("lean",-208,112,-17,207);
        walk(-157,160);
        time(11205);
        close(OpenHouses.ALL.get(6),"curio");
        close(OpenHouses.ALL.get(8),"saw");
        ward("east",16,-16,207,79);
        close(OpenHouses.ALL.get(41),"map");
        close(OpenHouses.ALL.get(33),"catch");
        ward("beams",48,80,207,207);
        time(5880);
        close(OpenHouses.ALL.get(60),"tailor");
        close(OpenHouses.ALL.get(61),"baker");
        close(OpenHouses.ALL.get(62),"herbs");
        walk(152,128);
        server(()->check(visited.size()==88 && distance>52,"visited "+visited.size()+" distance "+distance));
        view("closing",144.3,2.719,128.027,153.344,4.087,127.981);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && Playbill.watching(mc.player)!=null,463);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                for(int i:new int[]{58,59,60,61})inspect(OpenHouses.ALL.get(i));
                System.out.println("WINDOWS 88 entries, two survival streets, four windows reopened");
            });
            client.waitTicks(44);
            picture("saved_windows");
        }
    }
}
