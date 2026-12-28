package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Repeat the view down each lane from both ends. Keep the two sightlines
 * fixed for comparisons, including when a shop closes or new people move in. */
public final class QuietStreetsTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 72;}
    @Override protected int distance(){return 7;}
    @Override protected int delay(boolean first){return first?58:15;}

    private void sight(String name,int x,int y,int z){
        var feet=new BlockPos(x,169+y,z);
        var here=new AABB(feet).deflate(.18,0,.18).expandTowards(0,.904,0);
        check(level.noCollision(here.move(0,.031,0)) && !level.noCollision(here.move(0,-.128,0)),
            "blocked camera or no pavement at "+name+" "+feet);
    }

    private void lane(String name,int x,int y,int z,int axis,int a,int b,int side){
        street(name,x-52,z-52,x+54,z+54,true);
        time(2830);
        int dx=axis==0?1:0, dz=1-dx;
        view("top",x+6.375,y+49.5,z-9.41,x+.5,y,z+.5);
        loaded(x,y-1,z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,264);
        if(name.equals("northwall")){
            var at=new BlockPos(-54,170,-37);
            client.waitFor(mc->mc.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,at)>=6,227);
        }
        server(()->{
            sight(name,x-10*dx,a,z-10*dz);
            sight(name,x+10*dx,b,z+10*dz);
            sight(name,x,y,z);
            var middle=new BlockPos(x,169+y,z);
            var here=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(middle).inflate(24,4,24));
            System.out.println("QUIET "+name+" "+here.size()+" residents nearby");
        });
        view("morning",x+.53-10*dx,a+1.62,z+.42-10*dz,x+.5,y+2.92,z+.5);
        view("return",x+.37+10*dx,b+1.62,z+.54+10*dz,x+.5,y+2.41,z+.5);
        view("side",x+.56,y+1.62,z+.43,x+.31+10*dz*side,y+3.68,z+.21-10*dx*side);
        time(14248);
        view("night",x+.53-10*dx,a+1.62,z+.42-10*dz,x+.5,y+2.92,z+.5);
    }

    @Override protected void record(){
        lane("northwall",-52,1,-37,0,1,1,1);
        lane("seats",479,1,-255,1,1,1,-1);
        lane("ribbons",33,1,337,0,1,1,1);
        lane("iron",-237,1,-261,0,1,1,-1);
        lane("beams",152,1,128,0,1,1,-1);
        lane("lean",-157,1,160,0,1,1,1);
        lane("corner",513,2,-33,0,2,2,1);
        lane("palms",580,1,-479,0,1,1,1);
        lane("westgate",-585,1,143,1,1,1,1);
        lane("cross",534,2,206,1,2,2,1);
        lane("rampart",-936,1,728,1,1,1,-1);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
