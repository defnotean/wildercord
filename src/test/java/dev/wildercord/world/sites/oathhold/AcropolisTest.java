package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class AcropolisTest {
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

    private static int count(CivicPlan p,Block what){
        int n=0;
        int[] r=p.bounds();
        for(int z=r[1];z<=r[3];z++)for(int x=r[0];x<=r[2];x++){
            for(int h=0;h<=116;h++){
                var v=p.at(x,h,z);
                if(v!=null && v.is(what))n++;
            }
        }
        return n;
    }

    @Test void neighboursStandBesideThePlantsAndTheSmithsBench(){
        var posts=OathholdPopulation.sampleAllPlannedCitizens();
        for(int s:new int[]{-1,1}){
            int x=35*s;
            assertEquals(1,posts.stream().filter(p->p.lx()==x && p.ly()==17 && p.lz()==-57).count());
            clear(SovereignSteps.plan(),x,16,-57);
        }
        assertEquals(1,posts.stream().filter(p->p.lx()==-119 && p.ly()==17 && p.lz()==-125).count());
        clear(OrderKeep.PLAN,13,0,17);
    }

    @Test void ordersHaveBunksAnOpenTiltAndTwoWaysOut(){
        var p=OrderKeep.PLAN;
        assertArrayEquals(new int[]{-41,-47,78,77},p.bounds());
        for(int x=-28;x<=12;x+=8)for(int y:new int[]{0,9})for(int z=-31;z<=-29;z++){
            assertTrue(p.at(x,y,z).is(SPRUCE_PLANKS));
            clear(p,x,y,z);
        }
        for(int dx=-3;dx<=3;dx++)for(int z=15;z<90;z++)clear(p,dx,0,z);
        for(int x=33;x<=78;x++)clear(p,x,0,14);
        for(int x:new int[]{47,70})for(int s:new int[]{-3,-2,2,3})
            for(int z=-11;z<=9;z++)clear(p,x+s,0,z);
        for(int[] guard:new int[][]{{54,32},{62,40},{48,50},{66,56}}){
            assertNotNull(p.at(guard[0],0,guard[1]));
            clear(p,guard[0],0,guard[1]);
        }
        assertEquals(8,count(p,TARGET));
        for(int t=0;t<9;t++)for(int x=21;x<=25;x++)for(int s:new int[]{-1,1}){
            assertTrue(p.at(x*s,t+1,9-t).is(SPRUCE_STAIRS));
            clear(p,x*s,t+1,9-t);
        }
    }

    @Test void galleriesHaveHeadroomAtBothTurns(){
        var p=ArcanumCourt.PLAN;
        // Meet the last row of the star garden without paving over its paths.
        assertArrayEquals(new int[]{-31,-33,31,70},p.bounds());
        for(int dx=-1;dx<=1;dx++)for(int z=-33;z<=-4;z++)clear(p,dx,0,z);
        for(int x=-31;x<=31;x++)assertNull(p.at(x,0,-34));
        for(int dx=-1;dx<=1;dx++)for(int z=4;z<=71;z++)clear(p,dx,0,z);
        for(int s:new int[]{-1,1}){
            for(int t=0;t<10;t++)for(int dx=0;dx<3;dx++){
                int lower=s*(17+dx),upper=s*(21+dx);
                assertTrue(p.at(lower,t+1,5-t).is(QUARTZ_STAIRS));
                assertTrue(p.at(upper,t+11,t-5).is(QUARTZ_STAIRS));
                clear(p,lower,t+1,5-t);
                clear(p,upper,t+11,t-5);
            }
            for(int x=17;x<=23;x++){
                assertTrue(p.at(s*x,10,-6).is(DARK_OAK_PLANKS));
                clear(p,s*x,10,-6);
                clear(p,s*x,20,6);
            }
            clear(p,s*18,20,9);
            clear(p,s*8,0,0);
        }
        assertTrue(p.at(0,3,0).is(ENCHANTING_TABLE));
        assertTrue(count(p,BOOKSHELF)>1350);
    }

    @Test void twoChoirsAndFourBellsBelowTheHeightLimit(){
        var p=HighCovenant.PLAN;
        assertArrayEquals(new int[]{-28,-57,28,58},p.bounds());
        assertTrue(p.at(-9,1,-2).is(DARK_OAK_STAIRS));
        assertEquals(16*16,count(p,DARK_OAK_STAIRS));
        assertEquals(4,count(p,BELL));
        assertTrue(p.at(0,99,0).is(GOLD_BLOCK));
        assertTrue(p.at(0,CivicPlan.HIGH-OathholdOrigin.ACROPOLIS_Y,0).is(OCHRE_FROGLIGHT));
        for(int z=-36;z<=87;z++)for(int x=-2;x<=2;x++)clear(p,x,0,z);
        clear(p,-5,1,-38);
        clear(p,4,2,-41);
        for(int[] pos:new int[][]{{-4,-35},{4,26},{-2,16}})clear(p,pos[0],0,pos[1]);
    }

    private static int benches(CivicPlan p,boolean keep){
        var fronts=new java.util.HashSet<net.minecraft.core.BlockPos>();
        for(int y:keep?new int[]{1,10}:new int[]{1,11,21}){
            for(int x=-28;x<=28;x++)for(int z=-24;z<=21;z++){
                if(keep && Math.abs(x)>=21 && z>=0)continue; // gallery stairs
                var b=p.at(x,y,z);
                if(b==null || !b.is(SPRUCE_STAIRS) && !b.is(DARK_OAK_STAIRS))continue;
                var front=StreetSeat.Place.facing(b);
                assertNotNull(front);
                int u=front.getStepX(),v=front.getStepZ();
                var a=p.at(x-v,y,z+u);
                var c=p.at(x+v,y,z-u);
                assertTrue(a!=null && StreetSeat.Place.row(b,a) || c!=null && StreetSeat.Place.row(b,c));
                var up=p.at(x-u,y+1,z-v);
                assertTrue(up==null || StreetSeat.Place.facing(up)!=front);
                assertTrue(p.at(x,y-1,z).isSolidRender());
                assertTrue(p.at(x+u,y-1,z+v).isSolidRender());
                assertTrue(p.at(x+u*2,y,z+v*2).isSolidRender());
                assertTrue(fronts.add(new net.minecraft.core.BlockPos(x+u,y,z+v)));
                for(int k=0;k<2;k++){
                    var over=p.at(x,y+1+k,z);
                    var ahead=p.at(x+u,y+k,z+v);
                    assertTrue(over==null || over.isAir());
                    assertTrue(ahead==null || ahead.isAir());
                }
            }
        }
        return fronts.size();
    }

    @Test void keepAndScriptoriumHaveSeparateApproachesAndWorkSurfaces(){
        var keep=OrderKeep.PLAN;
        assertEquals(90,benches(keep,true));
        assertEquals(61,benches(ArcanumCourt.PLAN,false));
        assertTrue(keep.at(-12,1,24).is(SMOKER));
        assertTrue(keep.at(12,1,24).is(BLAST_FURNACE));
        assertTrue(keep.at(8,1,23).is(SMITHING_TABLE));
        assertTrue(keep.at(-27,11,-22).is(BELL));
        for(int s:new int[]{-1,1}){
            assertEquals(3,keep.at(8*s,1,26).getValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL));
            for(int x=9;x<12;x++)for(int z=20;z<=27;z++)clear(keep,x*s,0,z);
            for(int t:new int[]{-1,1})for(int y:new int[]{11,21}){
                assertTrue(ArcanumCourt.PLAN.at(8*s,y,20*t).is(CARTOGRAPHY_TABLE));
                clear(ArcanumCourt.PLAN,8*s,y-1,21*t);
            }
        }
    }

    @Test void worktablesLeaveTheUpperCityRoutesClear(){
        int keep=0,court=0;
        for(var h:CivicRoads.all())for(var walk:java.util.List.of(h.sleep,h.dinner,h.wash,h.leisure,h.visit)){
            for(int i=0;i<=walk.last();i++){
                int at=walk.step(i),x=CivicRoads.x(at),z=CivicRoads.z(at),y=CivicRoads.y(at);
                if(y<17)continue; // routes through the vaults have their own plans
                boolean west=x<0;
                x-=west?-132:80;
                z-=west?-142:-124;
                y-=16;
                if(Math.abs(x)>28 || z< -24 || z>27)continue;
                var plan=west?OrderKeep.PLAN:ArcanumCourt.PLAN;
                var base=plan.at(x,y-1,z);
                assertTrue(base!=null && !base.isAir() && !base.is(SPRUCE_STAIRS) && !base.is(DARK_OAK_STAIRS));
                for(int h2=0;h2<=1;h2++){
                    var block=plan.at(x,y+h2,z);
                    assertTrue(block==null || block.isAir(),()->"blocked at "+CivicRoads.local(at));
                }
                if(west)keep++;else court++;
            }
        }
        assertTrue(keep>=600 && court>=140);
    }

    @Test void theCopyistCanSeeTheGoldenEquatorThroughTheSightingFrameAndPorch(){
        var p=ArcanumCourt.PLAN;
        assertTrue(p.at(0,20,19).is(RoyalMasonry.LIT));
        clear(p,0,20,19);
        for(int u=16;u<=17;u++){
            var from=new net.minecraft.world.phys.Vec3(.5,22.62,19.5);
            var to=new net.minecraft.world.phys.Vec3(u+.5,22.5,52.5);
            assertTrue(p.at(u-2,22,49).is(GOLD_BLOCK));
            for(int z=19;z<49;z++)for(int x=0;x<=u;x++){
                var b=p.at(x,22,z);
                if(b==null || b.isAir() || b.getBlock() instanceof net.minecraft.world.level.block.StainedGlassBlock)continue;
                var q=new net.minecraft.core.BlockPos(x,22,z);
                assertNull(b.getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE,q).clip(from,to,q),
                    ()->"daylight blocked by "+q);
            }
        }
    }
}
