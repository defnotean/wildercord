package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class CityGatesTest {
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

    @Test void linked(){
        for(var r:GateRoad.values())for(boolean outer:new boolean[]{true,false}){
            var plan=CityGates.plan(r,outer);
            ShipyardTest.together(r.name(),plan);
            for(int v=0;v<=(outer?30:24);v++){
                int floor=outer || v<=6?1:v<11?v-5:v<20?5:25-v;
                for(int u=-5;u<=5;u++)clear(plan,r.x(u,v),floor,r.z(u,v));
            }
            if(!outer)for(int u=-18;u<=18;u++)for(int v=12;v<=17;v++){
                int x=r.x(u,v),z=r.z(u,v);
                for(int h=-5;h<0;h++)assertTrue(plan.at(x,h,z).is(WATER));
                for(int h=0;h<=3;h++)assertTrue(plan.at(x,h,z).isAir());
                assertFalse(plan.at(x,4,z).isAir());
            }
            int floor=outer?20:17;
            for(int s:new int[]{-1,1}){
                clear(plan,r.x(30*s,0),floor,r.z(30*s,0));
                for(int y:new int[]{1,9,17,25,33})clear(plan,r.x(19*s,1),y,r.z(19*s,1));
                var post=plan.at(r.x(23*s,0),18,r.z(23*s,0));
                assertTrue(post!=null && !post.isAir());
            }
            if(!outer && r==GateRoad.NORTH)for(int i=1;i<=15;i++){
                for(int u=-7;u<=7;u++)clear(plan,r.x(u,-i),i+1,r.z(u,-i));
            }else{
                for(int u=-6;u<=6;u++)clear(plan,r.x(u,-7),1,r.z(u,-7));
            }
        }
    }

    @Test void northLandingKeepsEveryTopStep(){
        var path=new CivicPlan(Portico::paths,true);
        var gate=CityGates.plan(GateRoad.NORTH,false);
        for(int x=-7;x<=7;x++){
            var tread=gate.at(x,16,15);
            assertTrue(tread.is(Math.abs(x)==6?POLISHED_ANDESITE_STAIRS:QUARTZ_STAIRS));
            assertEquals(net.minecraft.core.Direction.SOUTH,
                tread.getValue(net.minecraft.world.level.block.StairBlock.FACING));
            assertNull(path.at(x,0,-209),"paving over step at "+x);
            for(int z=-208;z<=-206;z++)clear(path,x,0,z);
        }
        for(int x:new int[]{-8,8})assertNotNull(path.at(x,0,-209));
    }

    @Test void archSocketsTurnWithTheirOwnStreet(){
        assertEquals(8,GateLivery.ALL.size());
        var anchors=new java.util.HashSet<String>();
        for(var g:GateLivery.ALL){
            var way=GateRoad.valueOf(g.face().name());
            var plan=CityGates.plan(way,g.outer());
            int x=g.x(0,0),z=g.z(0,0);
            assertTrue(anchors.add(x+"/"+z));
            for(int s:new int[]{-1,1}){
                for(int side:new int[]{-5,5}){
                    int u=g.x(6*s,side)-x,v=g.z(6*s,side)-z;
                    assertEquals(6*s*Math.cos(g.angle())+side*Math.sin(g.angle()),u,.001);
                    assertEquals(-6*s*Math.sin(g.angle())+side*Math.cos(g.angle()),v,.001);
                    assertTrue(plan.at(u,18,v).is(OCHRE_FROGLIGHT));
                }
                if(!g.stair())assertTrue(plan.at(g.x(13*s,-11)-x,22,g.z(13*s,-11)-z).is(OCHRE_FROGLIGHT));
            }
            for(int u=-6;u<=6;u++)for(int v=g.stair()?0:-6;v<=6;v++){
                clear(plan,g.x(u,v)-x,1,g.z(u,v)-z);
            }
        }
    }

    @Test void farBankCanSeeTheMainGatesWithoutComingUnderTheWatch(){
        for(var road:GateRoad.values()){
            for(int side:new int[]{-1,1}){
                for(int i:new int[]{1,18,69,124}){
                    int x=road.x(side*26,GateRoad.OUTER+i),z=road.z(side*26,GateRoad.OUTER+i);
                    assertTrue(GateLivery.approach(x,z));
                    assertFalse(OathholdLawRules.isInsideCityWalls(0,0,x,z));
                }
            }
            assertFalse(GateLivery.approach(road.x(0,960),road.z(0,960)));
            assertFalse(GateLivery.approach(road.x(146,980),road.z(146,980)));
            assertFalse(GateLivery.approach(road.x(0,1109),road.z(0,1109)));
        }
    }

    @Test void duty(){
        assertEquals(40,GateRoad.ALL.size());
        assertTrue(OathholdPopulation.sampleAllPlannedCitizens().containsAll(GateRoad.ALL),
            "The outer end of a guardroom can be beyond the curtain line");
        for(var station:GateRoad.ALL){
            boolean outer=Math.max(Math.abs(station.lx()),Math.abs(station.lz()))>500;
            int r=outer?GateRoad.OUTER:GateRoad.INNER;
            for(var w:GateRoad.values()){
                int dx=station.lx()-w.x(0,r),dz=station.lz()-w.z(0,r);
                if(Math.abs(dx)>32 || Math.abs(dz)>32)continue;
                clear(CityGates.plan(w,outer),dx,station.ly()-1,dz);
            }
        }
    }
}
