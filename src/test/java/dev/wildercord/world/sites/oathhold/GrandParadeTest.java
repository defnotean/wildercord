package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class GrandParadeTest {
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


    @Test void noBlockedSceneryOrPosts(){
        var p=GrandParade.PLAN;
        var stair=SovereignSteps.plan();
        var by=OathholdPopulation.sampleAllPlannedCitizens();
        for(var who:ParadeCast.ALL){
            assertTrue(by.contains(who));
            int x=who.lx(),y=who.ly()-1,z=who.lz();
            clear(p,x,y,z);
            clear(stair,x,y,z);
        }
        assertEquals(36,ParadeCast.ALL.size());
        for(int x=-192;x<=192;x++)clear(p,x,0,-9);
        for(int x:new int[]{-132,80,150})for(int z=-29;z<=-9;z++)clear(p,x,0,z);
        for(int x:new int[]{-92,112}){
            for(int z=-6;z>=-18;z--)clear(p,x,0,z);
        }
        for(int z=-19;z>=-24;z--)clear(p,112,z==-19?1:2,z);
        for(int x=-190;x<=190;x++)for(int z=-37;z<=-14;z++){
            for(int y=1;y<=31;y++){
                var a=p.at(x,y,z);
                var b=stair.at(x,y,z);
                if(a!=null && !a.isAir() && b!=null && !b.isAir())
                    fail("flight overlap "+x+","+y+","+z+" "+a+" over "+b);
            }
        }
    }

    @Test void cargoAndBellCrews(){
        var people=OathholdPopulation.sampleAllPlannedCitizens();
        int aboard=0;
        for(var hand:RingReach.HANDS)assertTrue(people.contains(hand));
        assertEquals(58,RingReach.HANDS.size());
        for(var r:RingReach.ALL){
            if(r.span())continue;
            int z=r.deck()*5;
            var plan=Lockside.plan(r);
            var x=r.x(1,z)-r.x(0,0);
            var y=r.z(1,z)-r.z(0,0);
            assertTrue(plan.at(x,0,y).is(BIRCH_PLANKS));
            clear(plan,x,0,y);
            aboard++;
        }
        assertEquals(50,aboard);
        for(int k=0;k<4;k++)for(int sign:new int[]{-2,2}){
            var p=CanalTurn.tower(k);
            clear(p,sign,sign<0?0:36,0);
        }
    }
}
