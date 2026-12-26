package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class HarborFerryTest {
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

    @Test void landings(){
        var p=CrossingPier.PLAN;
        for(int s:new int[]{-1,1}){
            int v=s*CrossingPier.BELL_AT;
            assertTrue(p.at(893,2,v).is(GOLD_BLOCK));
            assertTrue(p.at(893,3,v).is(BELL));
            for(int j=183;j<210;j++){
                clear(p,894,1,j*s);
                if(j!=186)clear(p,893,1,j*s);
            }
            for(int x=942;x<=955;x++)for(int z=-11;z<=11;z++){
                int w=s*120+z;
                assertTrue(OathholdTerrain.isHarborBasinWater(x,w));
                var zone=OathholdOrigin.classify(x,w);
                assertTrue(zone==OathholdOrigin.Zone.OUTER_WALL || zone==OathholdOrigin.Zone.OUTER_HARBOR,
                    "graded as "+zone+" at "+x+","+w);
            }
            assertFalse(OathholdTerrain.isHarborBasinWater(952,s*133));
        }
    }

    @Test void throughTheBridge(){
        var plans=new CivicPlan[]{CrossingPier.PLAN,HarborPiers.PLAN,
            ImperialFleet.plan(ShipRegister.FIRE_SALT),ImperialFleet.plan(ShipRegister.TWILIGHT_SCHOOL)};
        for(int z=-181;z<=181;z++){
            double lane=HarborFerry.channel(z);
            assertEquals(lane,HarborFerry.channel(-z));
            assertTrue(Math.abs(HarborFerry.channel(z+1)-lane)<.34);
            for(int k=-2;k<=2;k++)for(int y=-2;y<4;y++)for(var p:plans){
                var b=p.at((int)lane+k,y,z);
                assertTrue(b==null || b.isAir(),"crossing at "+z+" "+k+" "+y+" "+b);
            }
        }
        assertTrue(HarborFerry.speed(100,0)<HarborFerry.speed(100,30));
        assertTrue(HarborFerry.speed(.1,600)<HarborFerry.speed(35,530));
        assertEquals(879.5,HarborFerry.channel(0));
        assertEquals(893.5,HarborFerry.channel(181));
    }

    @Test void flowersNeedSoil(){
        var plan=new CivicPlan(p->{
            p.put(4,0,0,OAK_LEAVES);
            p.put(4,1,0,POPPY);
            p.put(5,0,0,OAK_LEAVES);
        });
        assertTrue(plan.at(4,0,0).is(MOSS_BLOCK));
        assertTrue(plan.at(5,0,0).is(OAK_LEAVES));
    }
}
