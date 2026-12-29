package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.WallBannerBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class LanternAndGuildTest {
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

    @Test void bothReceptionDesksAndTheGallery(){
        var p=CopperGuild.PLAN;
        for(int z=-13;z<=22;z++)clear(p,0,0,z);
        for(int x=-23;x<=14;x++)clear(p,x,0,0);
        clear(p,12,0,13);
        for(int j=0;j<10;j++)for(int x=-18;x<=-16;x++){
            assertTrue(p.at(x,j+1,-6-j).is(SPRUCE_STAIRS));
            clear(p,x,j+1,-6-j);
        }
        clear(p,-17,10,-16);
        assertTrue(p.at(-17,10,-16).is(SPRUCE_PLANKS));
        assertTrue(p.at(0,26,24).is(OCHRE_FROGLIGHT));
        assertTrue(p.at(0,0,0).is(OCHRE_FROGLIGHT));
    }

    @Test void bedsAndStairs(){
        var p=LanternHouse.PLAN;
        assertTrue(p.at(-27,5,11).is(OCHRE_FROGLIGHT));
        assertTrue(p.at(-11,6,-7).is(DARK_OAK_PLANKS));
        for(int x:new int[]{-13,-1,11})for(int k=0;k<2;k++)clear(p,x+k,5,7);
        for(int k=0;k<2;k++){
            clear(p,13+k,5,-3);
            clear(p,16+k,10,-15);
        }
        for(int y:new int[]{10,16})for(int row:new int[]{-1,1}){
            for(int x=-15;x<=9;x+=8)if(row>0 || x<9){
                clear(p,x,y,10*row);
                clear(p,x+1,y,10*row);
            }
        }
        for(int y:new int[]{0,5,10}){
            int z=y==0?-11:y==5?3:-7,n=y==10?6:5;
            for(int i=-1;i<=1;i++)for(int j=0;j<n;j++){
                assertTrue(p.at(15-j,y+j+1,z+i).is(DARK_OAK_STAIRS));
                clear(p,15-j,y+j+1,z+i);
            }
            assertNotNull(p.at(15-n,y+n,z));
            clear(p,15-n,y+n,z);
        }
        clear(p,-1,0,19);
        clear(p,-5,0,5);
        clear(p,-7,0,4);
        assertTrue(p.at(-12,4,-16).isAir());
    }

    private static boolean open(CivicPlan p,int x,int y,int z){
        var b=p.at(x,y,z);
        return b==null || b.isAir();
    }

    @Test void everyPlaceHasAProperBenchAnAisleAndASurface(){
        var p=LanternHouse.PLAN;
        int garden=0;
        for(int y:new int[]{1,6,11,17}){
            int count=0;
            for(int x=-18;x<=18;x++)for(int z=-16;z<=34;z++){
                var b=p.at(x,y,z);
                if(b==null || !b.is(SPRUCE_STAIRS))continue;
                var face=StreetSeat.Place.facing(b);
                assertNotNull(face);
                int u=face.getStepX(),v=face.getStepZ();
                var left=p.at(x-v,y,z+u);
                var right=p.at(x+v,y,z-u);
                assertTrue(left!=null && StreetSeat.Place.row(b,left) || right!=null && StreetSeat.Place.row(b,right));
                for(int i=0;i<2;i++){
                    assertTrue(open(p,x,y+i+1,z),"low beam over "+x+" "+y+" "+z);
                    assertTrue(open(p,x+u,y+i,z+v),"no dismount at "+x+" "+y+" "+z);
                }
                assertTrue(p.at(x+u,y-1,z+v).isSolidRender());
                assertTrue(p.at(x+2*u,y,z+2*v).isSolidRender());
                var back=p.at(x-u,y+1,z-v);
                assertFalse(back!=null && face==StreetSeat.Place.facing(back));
                if(z>=23)garden++;
                count++;
            }
            assertEquals(switch(y){case 1->88;case 6->21;case 11->20;default->24;},count);
        }
        assertEquals(40,garden);
    }

    @Test void laundryHangsAboveTheLoomAndTheOldStairHasItsFooting(){
        var p=LanternHouse.PLAN;
        for(int x=-16;x<=-11;x++){
            var cloth=p.at(x,9,-11);
            assertTrue(cloth.getBlock() instanceof WallBannerBlock);
            assertEquals(Direction.SOUTH,cloth.getValue(WallBannerBlock.FACING));
            assertTrue(p.at(x,9,-12).isSolidRender());
            assertTrue(open(p,x,8,-11));
        }
        assertTrue(p.at(-14,6,-12).is(LOOM));
        assertTrue(p.at(-15,6,-12).is(WATER_CAULDRON));
        assertTrue(p.at(7,1,-9).is(CARTOGRAPHY_TABLE));
        assertTrue(p.at(11,1,-10).is(SPRUCE_PLANKS));
        assertTrue(p.at(9,1,13).is(JUKEBOX));
        assertTrue(p.at(10,1,13).is(NOTE_BLOCK));
    }

    @Test void theInnAndItsGardenStillCarryTheDailyWalks(){
        var p=LanternHouse.PLAN;
        int halls=0,garden=0;
        for(var h:CivicRoads.all())for(var walk:java.util.List.of(h.sleep,h.dinner,h.wash,h.leisure,h.visit)){
            for(int i=0;i<=walk.last();i++){
                int cell=walk.step(i);
                int x=CivicRoads.x(cell)-55,y=CivicRoads.y(cell),z=CivicRoads.z(cell)-113;
                boolean inside=Math.abs(x)<=18 && Math.abs(z)<=16;
                boolean outside=Math.abs(x)<=16 && z>=23 && z<=34;
                if(!inside && !outside)continue;
                var floor=p.at(x,y-1,z);
                assertTrue(floor!=null && !floor.isAir(),"no floor at "+x+" "+y+" "+z);
                assertTrue(open(p,x,y,z) || p.at(x,y,z).is(CARPET.blue()),"furniture at "+x+" "+y+" "+z);
                assertTrue(open(p,x,y+1,z));
                if(inside)halls++;
                else garden++;
            }
        }
        assertTrue(halls>0 && garden>0);
    }

    @Test void allPostsRemainUsable(){
        int n=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            boolean guild=x>=116 && x<=156 && z>=43 && z<=87;
            boolean inn=x>=36 && x<=75 && z>=96 && z<=149;
            if(!inn && !guild)continue;
            clear(guild?CopperGuild.PLAN:LanternHouse.PLAN,x-(guild?136:55),who.ly()-1,z-(guild?63:113));
            n++;
        }
        assertEquals(22,n);
    }
}
