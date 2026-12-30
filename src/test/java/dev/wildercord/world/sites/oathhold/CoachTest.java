package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.Nosebag.*;

final class CoachTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void onlyTheCrossSequenceGrantsTheArmor(){
        int solutions=0;
        for(int word=0;word<256;word++){
            int record=247;
            for(int i=0;i<4;i++)record=next(record,(word>>2*i)&3);
            assertEquals(7,count(record));
            assertFalse(full(record));
            if(full(record|8)){
                assertEquals(0xe4,word);
                assertEquals(4,wheels(record));
                assertEquals(record,next(record,1));
                solutions++;
            }
        }
        assertEquals(1,solutions);
        assertEquals("Rushlight",winner(2048));
        assertEquals("Ink",winner(4096));
    }

    @Test void actualHubsMatchTheFourCarpets(){
        int found=0;
        var plan=BluePavilions.PLAN;
        for(int x=-709;x<-679;x++)for(int z=53;z<=80;z++){
            int j=pin(x,z);
            if(j<0)continue;
            assertTrue(plan.at(x,2,z).is(GOLD_BLOCK));
            assertTrue(plan.at(x,1,z).is(GILDED_BLACKSTONE));
            var b=plan.at(x,0,z+2*Integer.signum(z-65));
            assertTrue(b.is(switch(j){
                case 0->WOOL.red();case 1->WOOL.green();case 2->WOOL.white();default->LAPIS_BLOCK;
            }));
            found|=1<<j;
        }
        assertEquals(15,found);
    }


    private static void clear(CivicPlan p,int x,int y,int z){
        var b=p.at(x,y,z);
        assertTrue(b==null || b.isAir(),()->"obstruction at "+x+", "+y+", "+z);
    }

    private static void sight(Vec3 from,Vec3 mark){
        for(BlockPos q:BlockPos.betweenClosed(BlockPos.containing(from),BlockPos.containing(mark))){
            var b=RedStables.PLAN.at(q.getX(),q.getY(),q.getZ());
            if(b==null || b.isAir())continue;
            assertNull(b.getShape(EmptyBlockGetter.INSTANCE,q).clip(from,mark,q),
                ()->"unreadable from "+from+" to "+mark+" at "+q);
        }
    }

    @Test void theRightHorseReceivesEachOrderAndTheDrawingIsVisibleFromTheLanding(){
        var p=RedStables.PLAN;
        for(int i=0;i<8;i++){
            int x=RedStables.stall(i);
            assertEquals(RedStables.NAMES[i],runner(i));
            assertSame(switch(i){
                case 0,3 -> Items.SUGAR;
                case 1,6 -> Items.APPLE;
                case 4 -> Items.GOLDEN_CARROT;
                default -> Items.WHEAT;
            },ration(i));
            for(int j=0;j<=1;j++){
                assertTrue(p.at(x+j,5,-81).is(DYED_TERRACOTTA.yellow()));
                for(int y=1;y<=4;y++)for(int z=-82;z<=-80;z++)clear(p,x+j,y,z);
            }
            for(int y=1;y<=2;y++)for(int z=-81;z<=-80;z++)clear(p,x-2,y,z);
            for(double u:new double[]{-2.48,0,2.48})for(double h:new double[]{5.17,5.48,5.8})
                sight(new Vec3(x+.5,2.62,-76.5),new Vec3(x+1+u,h,-79.87));
        }
        assertTrue(p.at(-670,10,-82).is(STRIPPED_SPRUCE_LOG));
        assertTrue(p.at(-670,8,-82).is(SPRUCE_FENCE));
        for(double u:new double[]{-2.18,0,2.18})for(double h:new double[]{9.21,9.86,10.64})
            sight(new Vec3(-669.5,9.62,-85.5),new Vec3(-669.5+u,h,-82.04));
        for(int z=1;z<=3;z++){
            clear(p,-714,z,-78);
            clear(p,-670,z+7,-86);
        }
        assertTrue(p.at(-714,1,-77).is(DARK_OAK_STAIRS));
        assertTrue(p.at(-660,8,-90).is(CARTOGRAPHY_TABLE));
    }

    @Test void keepTwoHorseLanesBothSidesAndTheWheelPinsAndBellsInReach(){
        var p=RedStables.PLAN;
        for(int x=-715;x<=-659;x++)for(int y=1;y<=3;y++)for(int z:new int[]{-81,-80,-78,-77})
            if(z!=-77 || x>=-710)clear(p,x,y,z);
        var blue=BluePavilions.PLAN;
        for(int x:new int[]{-699,-693})for(int s:new int[]{-1,1})for(int k=3;k<=5;k++)
            for(int y=1;y<=3;y++)clear(blue,x,y,65+s*k);
        for(int x:new int[]{-669,-655}){
            assertTrue(blue.at(x,2,80).is(BELL));
            for(int z=78;z<=79;z++)for(int y=1;y<=3;y++)clear(blue,x,y,z);
        }
    }

    @Test void frontOfEveryBenchAndAllStandingPostsStayAvailable(){
        var seats=new java.util.HashSet<BlockPos>();
        var foot=new java.util.HashSet<BlockPos>();
        int[] n=new int[3];
        for(int x=-720;x<=-641;x++)for(int z=-96;z<=95;z++)for(int y:new int[]{1,8}){
            var p=z<0?RedStables.PLAN:BluePavilions.PLAN;
            var seat=p.at(x,y,z);
            if(seat==null || !seat.is(DARK_OAK_STAIRS))continue;
            var f=StreetSeat.Place.facing(seat);
            assertNotNull(f);
            int a=f.getStepX(),b=f.getStepZ();
            var near=p.at(x+b,y,z-a);
            var far=p.at(x-b,y,z+a);
            assertTrue(near!=null && StreetSeat.Place.row(seat,near) || far!=null && StreetSeat.Place.row(seat,far));
            assertTrue(p.at(x,y-1,z).isSolidRender());
            assertTrue(p.at(x+a,y-1,z+b).isSolidRender());
            for(int k=0;k<2;k++){
                clear(p,x,y+1+k,z);
                clear(p,x+a,y+k,z+b);
            }
            var back=p.at(x-a,y+1,z-b);
            assertFalse(back!=null && StreetSeat.Place.facing(back)==f);
            seats.add(new BlockPos(x,y,z));
            assertTrue(foot.add(new BlockPos(x+a,y,z+b)));
            n[z>0?2:y==8?1:0]++;
        }
        assertArrayEquals(new int[]{43,32,44},n);
        for(var h:CivicRoads.all()){
            for(var path:java.util.List.of(h.sleep,h.dinner,h.wash,h.leisure,h.visit)){
                for(int i=0;i<=path.last();i++){
                    int v=path.step(i),x=CivicRoads.x(v),z=CivicRoads.z(v);
                    if(x< -720 || x> -641 || Math.abs(z)>96)continue;
                    var q=CivicRoads.local(v);
                    assertFalse(seats.contains(q) || seats.contains(q.below()),()->"route over "+q);
                }
            }
        }
    }

    @Test void stallsAndHands(){
        var plan=RedStables.PLAN;
        for(int i=0;i<8;i++){
            int x=RedStables.stall(i);
            for(int k=0;k<=1;k++)assertTrue(plan.at(x+k,1,-83).is(DARK_OAK_FENCE_GATE));
            assertTrue(plan.at(x-2,1,-82).is(CHISELED_RESIN_BRICKS));
            assertTrue(plan.at(x-2,0,-82).is(GILDED_BLACKSTONE));
            for(int a=-1;a<=1;a++)for(int z=-88;z<=-84;z++)for(int y=1;y<=3;y++){
                var block=plan.at(x+a,y,z);
                assertTrue(block==null || block.isAir());
            }
        }
        assertEquals(8,java.util.Set.of(RedStables.NAMES).size());
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(56,PaddockHands.ALL.size());
        assertTrue(all.containsAll(PaddockHands.ALL));
        for(var who:PaddockHands.ALL){
            for(int[] b:new int[][]{{-648,-82},{-714,-79},{-675,-85},{-703,-66},
                    {-704,60},{-710,73},{-687,80},{-666,78}})
                assertFalse(who.lx()==b[0] && who.lz()==b[1],who.toString());
            var p=who.lz()<0?plan:BluePavilions.PLAN;
            for(int y=0;y<=1;y++){
                var state=p.at(who.lx(),who.ly()+y,who.lz());
                assertTrue(state==null || state.isAir(),who+" "+state);
            }
        }
    }
}
