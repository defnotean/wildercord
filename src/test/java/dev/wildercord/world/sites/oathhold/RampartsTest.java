package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class RampartsTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private static void clear(CivicPlan plan,int x,int y,int z){
        var b=plan.at(x,y,z);
        assertTrue(b!=null && !b.isAir(),"foot "+x+" "+y+" "+z);
        for(int h=1;h<=3;h++){
            var state=plan.at(x,y+h,z);
            assertTrue(state==null || state.isAir(),"blocked "+x+" "+(y+h)+" "+z+" "+state);
        }
    }

    @Test void lights(){
        assertEquals(40,BeaconPost.TOWERS.size());
        assertEquals(88,BeaconPost.ALL.size());
        var seen=new java.util.HashSet<CivicPlan>();
        assertTrue(OathholdPopulation.sampleAllPlannedCitizens().containsAll(BeaconPost.ALL));
        for(var tower:BeaconPost.TOWERS){
            var plan=BeaconTower.plan(tower);
            var r=tower.road();
            if(seen.add(plan))ShipyardTest.together(tower.toString(),plan);
            for(int y:tower.outer()?new int[]{0,6,13,20,27,34}:new int[]{0,6,12,17,23,29}){
                clear(plan,r.x(3,-1),y,r.z(3,-1));
            }
            for(int u=-10;u<=0;u++){
                clear(plan,r.x(u,0),tower.walk(),r.z(u,0));
                int j=tower.corner()?0:-u,v=tower.corner()?u:0;
                if(!tower.corner() || u<=-6)
                    clear(plan,r.x(j,v),tower.walk(),r.z(j,v));
            }
            for(var person:BeaconPost.ALL){
                int x=person.lx()-tower.x(0,0),z=person.lz()-tower.z(0,0);
                if(Math.max(Math.abs(x),Math.abs(z))<=10)clear(plan,x,person.ly()-1,z);
            }
        }
    }

    @Test void walkway(){
        for(var r:GateRoad.values())for(boolean outer:new boolean[]{false,true}){
            var p=Curtain.plan(r,outer,true);
            ShipyardTest.together(r.road,p);
            for(int i=-8;i<=7;i++)for(int j=-2;j<=2;j++){
                clear(p,r.x(i,j),outer?20:17,r.z(i,j));
            }
        }
    }
}
