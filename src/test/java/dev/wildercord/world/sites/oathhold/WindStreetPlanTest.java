package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class WindStreetPlanTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }



    @Test void masonry(){
        ShipyardTest.together("rescue",WindStreet.LAUNCH);
        ShipyardTest.together("kites",WindStreet.FLY);
    }

    @Test void crossLane(){
        for(int s:new int[]{-1,1}){
            var p=s<0?WindStreet.LAUNCH:WindStreet.FLY;
            var r=p.bounds();
            assertTrue(r[0]>=924 && r[2]<=946 && r[1]>=257*s-28 && r[3]<=257*s+28,
                ()->java.util.Arrays.toString(r));
            for(int x=927;x<=943;x++)for(int u=-2;u<=2;u++){
                clear(p,x,0,257*s+u,4);
            }
            for(int u:WindStreet.COTS)for(int x=931;x<=932;x++)clear(p,x,8,257*s+u,2);
            for(int i=0;i<8;i++){
                for(int x=939;x<=940;x++){
                    clear(p,x,i+1,257*s+12+i,3);
                    if(s>0)clear(p,x,i+9,257*s-10-i,3);
                }
            }
        }
        assertTrue(WindStreet.FLY.at(929,22,242).is(SEA_LANTERN));
        assertTrue(WindStreet.LAUNCH.at(932,12,-273).is(SEA_LANTERN));
    }

    @Test void workplaces(){
        var all=new java.util.HashSet<>(OathholdPopulation.sampleAllPlannedCitizens());
        assertEquals(28,WindHands.ALL.size());
        for(var a:WindHands.ALL){
            assertTrue(all.contains(a));
            clear(a.lz()<0?WindStreet.LAUNCH:WindStreet.FLY,a.lx(),a.ly()-1,a.lz(),3);
        }
    }

    private static void clear(CivicPlan p,int x,int y,int z,int n){
        assertTrue(p.at(x,y,z)!=null && !p.at(x,y,z).isAir(),"missing floor "+x+","+y+","+z);
        for(int j=y+1;j<=y+n;j++){
            var b=p.at(x,j,z);
            assertTrue(b==null || b.isAir(),"occupied "+x+","+j+","+z+" "+b);
        }
    }
}
