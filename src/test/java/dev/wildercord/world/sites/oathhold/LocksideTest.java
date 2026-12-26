package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class LocksideTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static void clear(CivicPlan p,int x,int y,int z){
        for(int v=1;v<=3;v++){
            var b=p.at(x,y+v,z);
            assertTrue(b==null || b.isAir(),"closed at "+x+","+(y+v)+","+z+" by "+b);
        }
    }


    @Test void eachReachHasAnOpenChannelFiveCitizensAndAccessibleCommerce(){
        int bridges=0,boats=0,shops=0,beds=0;
        var posts=new java.util.HashSet<>(OathholdPopulation.sampleAllPlannedCitizens());
        for(RingReach reach:RingReach.ALL){
            var p=Lockside.plan(reach);
            int x=reach.x(0,0),z=reach.z(0,0);
            for(int u=-23;u<=23;u++)for(int v=-2;v<=2;v++){
                int a=reach.x(u,v)-x,b=reach.z(u,v)-z;
                clear(p,a,-1,b);
                assertNull(p.at(a,-1,b),"draft "+reach+" at "+u+","+v);
            }
            if(reach.span()){
                for(int v=-14;v<=14;v++){
                    int a=reach.x(0,v)-x,b=reach.z(0,v)-z,h=Math.min(5,(16-Math.abs(v))/2);
                    clear(p,a,h,b);
                    assertTrue(p.at(a,h,b).is(v%2==0 && Math.abs(v)>=6?STONE_BRICK_STAIRS:POLISHED_DIORITE));
                }
                bridges++;
            }else{
                for(int v=5;v<=8;v++){
                    int a=reach.x(0,v*reach.deck())-x,b=reach.z(0,v*reach.deck())-z;
                    clear(p,a,0,b);
                    assertFalse(p.at(a,0,b).isAir());
                }
                boats++;
            }
            assertEquals(5,reach.people().size());
            for(var q:reach.people()){
                assertTrue(posts.contains(q));
                clear(p,q.lx()-x,0,q.lz()-z);
            }
            for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
                House h=Lockside.home(reach,s,t);
                assertEquals(reach.x(12*s,t*20),reach.x(12*s,t*27)+h.dx(0,7));
                assertEquals(reach.z(12*s,t*20),reach.z(12*s,t*27)+h.dz(0,7));
                var frame=h.plan();
                for(int j=1;j<h.floors();j++){
                    for(int k=0;k<2;k++)clear(frame,h.dx(4+k,-3),5*j,h.dz(4+k,-3));
                    beds++;
                }
                shops++;
            }
        }
        System.out.println("RING SURVEY "+bridges+" bridges "+boats+" working boats "+shops+" shops "+beds+" beds");
        assertEquals(22,bridges);
        assertEquals(50,boats);
        assertEquals(288,shops);
        assertTrue(beds>=500);
    }

    @Test void fourToTheBelfry(){
        int n=0;
        for(int k=0;k<4;k++){
            var p=CanalTurn.tower(k);
            for(int j=0;j<4;j++){
                var dir=RoyalMasonry.FACES[Math.floorMod(k-j,4)];
                for(int u=-4;u<=4;u++){
                    int x=dir.getStepZ()*u+dir.getStepX()*6;
                    int z=dir.getStepZ()*6-dir.getStepX()*u;
                    int h=j*9+u+5;
                    assertTrue(p.at(x,h,z).is(SPRUCE_STAIRS));
                    clear(p,x,h,z);
                    n++;
                }
            }
            assertTrue(p.at(0,36,0).is(QUARTZ_BRICKS));
            clear(p,0,36,0);
        }
        assertEquals(144,n);
    }
}
