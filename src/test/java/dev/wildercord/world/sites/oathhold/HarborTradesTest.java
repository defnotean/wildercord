package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class HarborTradesTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    @Test void shoreCrew(){
        ShipyardTest.together("sail loft",SailLoft.PLAN);
        ShipyardTest.together("baths",ShellBaths.PLAN);
        var seen=new java.util.HashSet<net.minecraft.core.BlockPos>();
        for(var station:ShoreTrades.ALL){
            var plan=station.lz()<0?ShellBaths.PLAN:SailLoft.PLAN;
            int x=station.lx(),y=station.ly(),z=station.lz();
            assertTrue(seen.add(new net.minecraft.core.BlockPos(x,y,z)));
            var below=plan.at(x,y-1,z);
            assertTrue(below!=null && !below.isAir());
            for(int j=0;j<3;j++){
                var b=plan.at(x,y+j,z);
                assertTrue(b==null || b.isAir(),"blocked "+station);
            }
        }
        assertEquals(56,seen.size());
        for(int s:new int[]{-1,1})for(int y=1;y<=11;y++)for(int d=3;d<=7;d++)
            assertTrue(SailLoft.PLAN.at(852+s*(42-d),y,232+y).is(SPRUCE_STAIRS));
    }

    @Test void plunge(){
        for(int x=490;x<577;x++)for(int z=-285;z<=-222;z++){
            var p=ShellBaths.PLAN.at(x,-1,z);
            boolean warm=p!=null && p.is(WATER) && z>=-246;
            assertEquals(warm,LongBreath.inside(x,z));
            if(warm){
                assertTrue(ShellBaths.PLAN.at(x,0,z).isAir());
                var bed=ShellBaths.PLAN.at(x,-2,z);
                assertTrue(bed.is(SEA_LANTERN) || bed.is(PRISMARINE_BRICKS));
            }
        }
        assertEquals(0,LongBreath.elapsed(100,-1,-1));
        assertEquals(99,LongBreath.elapsed(199,100,-1));
        assertEquals(100,LongBreath.elapsed(200,100,-1));
        assertEquals(-1,LongBreath.elapsed(24199,-1,200));
        assertEquals(0,LongBreath.elapsed(24200,-1,200));
    }

    @Test void pairedLoomSeatsHaveRealFootingAndNothingProjectsIntoAWalk(){
        var p=SailLoft.PLAN;
        var feet=new java.util.HashSet<net.minecraft.core.BlockPos>();
        int looms=0;
        for(int y:new int[]{1,12}){
            int chairs=0;
            for(int x=786;x<=918;x++)for(int z=220;z<=289;z++){
                var chair=p.at(x,y,z);
                if(chair==null)continue;
                if(chair.is(LOOM))looms++;
                if(!chair.is(OAK_STAIRS))continue;
                var front=StreetSeat.Place.facing(chair);
                assertNotNull(front);
                int a=front.getStepX(),b=front.getStepZ();
                var left=p.at(x-b,y,z+a);
                var right=p.at(x+b,y,z-a);
                assertTrue(left!=null && StreetSeat.Place.row(chair,left) || right!=null && StreetSeat.Place.row(chair,right));
                assertTrue(p.at(x,y-1,z).isSolidRender() && p.at(x+a,y-1,z+b).isSolidRender());
                assertTrue(p.at(x+a*2,y,z+b*2).isSolidRender());
                var behind=p.at(x-a,y+1,z-b);
                assertFalse(behind!=null && StreetSeat.Place.facing(behind)==front);
                for(int k=0;k<2;k++){
                    var top=p.at(x,y+1+k,z);
                    var out=p.at(x+a,y+k,z+b);
                    assertTrue(top==null || top.isAir());
                    assertTrue(out==null || out.isAir());
                }
                assertTrue(feet.add(new net.minecraft.core.BlockPos(x+a,y,z+b)));
                chairs++;
            }
            assertEquals(y==1?80:70,chairs);
        }
        assertEquals(111,looms);
        for(var resident:CivicRoads.all()){
            for(var walk:java.util.List.of(resident.sleep,resident.wash,resident.dinner,resident.leisure,resident.visit)){
                for(int i=0;i<=walk.last();i++){
                    int at=walk.step(i),x=CivicRoads.x(at),z=CivicRoads.z(at),y=CivicRoads.y(at);
                    if(x<788 || x>916 || z<223 || z>287)continue;
                    var under=p.at(x,y-1,z);
                    assertTrue(under!=null && !under.isAir() && !under.is(OAK_STAIRS),()->"footing "+CivicRoads.local(at));
                    for(int j=0;j<2;j++){
                        var b=p.at(x,y+j,z);
                        assertTrue(b==null || b.isAir() || b.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE,
                            CivicRoads.local(at).above(j)).isEmpty(),()->"walk "+CivicRoads.local(at)+" blocked by "+b);
                    }
                }
            }
        }
    }

    @Test void solAndIvoHaveTablesByTheStoveAndPairedPlacesUpstairs(){
        var p=SailLoft.PLAN;
        for(int wing:new int[]{810,894}){
            assertTrue(p.at(wing-1,1,269).is(BRICKS));
            assertTrue(p.at(wing-1,2,269).is(SMOKER));
            for(int y:new int[]{1,12}){
                for(int x=wing+3;x<=wing+6;x++){
                    assertTrue(p.at(x,y,271).is(OAK_STAIRS));
                    assertTrue(p.at(x,y,275).is(OAK_STAIRS));
                }
                assertTrue(p.at(wing+3,y,273).is(LOOM));
                assertTrue(p.at(wing+6,y,273).is(LOOM));
                assertEquals(3,p.at(wing+7,y,273).getValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL));
            }
            for(int x:new int[]{-14,-5,5,14}){
                assertTrue(p.at(wing+x,25,277).is(IRON_CHAIN));
                assertTrue(p.at(wing+x,24,277).is(STRIPPED_SPRUCE_WOOD));
                for(int z=277;z<=279;z++)assertTrue(p.at(wing+x,26,z).is(DARK_OAK_WOOD));
            }
        }
    }

    @Test void allSevenStitchesShowFromTheSouthYard(){
        var p=SailLoft.PLAN;
        for(int x=882;x<=906;x+=4){
            int hem=16+Math.abs(x-894)/6;
            assertTrue(p.at(x,hem,278).is(GOLD_BLOCK));
            assertTrue(p.at(x,hem+1,278).is(PEARLESCENT_FROGLIGHT));
            var a=new net.minecraft.world.phys.Vec3(x+.5,2.62,287.5);
            var b=new net.minecraft.world.phys.Vec3(x+.5,hem+.5,278.5);
            for(int z=279;z<=287;z++)for(int y=2;y<=hem;y++){
                var tile=p.at(x,y,z);
                if(tile==null || tile.isAir())continue;
                var q=new net.minecraft.core.BlockPos(x,y,z);
                var hit=tile.getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE,q).clip(a,b,q);
                assertNull(hit,()->"hem hidden by "+q);
            }
        }
    }
}
