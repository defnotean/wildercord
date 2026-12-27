package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class TournamentTest {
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

    @Test void onlyTheEightGateTorchesStandOnTheFightingFloor(){
        var p=TournamentGround.PLAN;
        int posts=0,open=0;
        for(int x=-30;x<=30;x++)for(int z=-30;z<=30;z++){
            if(x*x+z*z>=31*31)continue;
            int u=Math.abs(x),v=Math.abs(z);
            if(Math.max(u,v)==30 && Math.min(u,v)==4){
                assertTrue(p.at(x,1,z).is(CHISELED_STONE_BRICKS));
                assertTrue(p.at(x,2,z).is(POLISHED_BLACKSTONE_WALL));
                assertTrue(p.at(x,5,z).is(GLOWSTONE));
                posts++;
            }else{
                clear(p,x,0,z);
                open++;
            }
        }
        assertEquals(8,posts);
        assertEquals(2989,open);
    }

    @Test void civicPostsAndEquipment(){
        var p=TournamentGround.PLAN;
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        for(var guest:TournamentSeats.ALL)assertTrue(all.contains(guest));
        int n=0;
        int fighters=0,supporters=0;
        for(var who:all){
            int x=who.lx()+612,z=who.lz(),y=who.ly()-1;
            if(Math.abs(x)>72 || Math.abs(z)>72)continue;
            clear(p,x,y,z);
            assertTrue(p.at(x,y,z)!=null && !p.at(x,y,z).isAir(),"ground missing "+who);
            if(SandFighter.at(who.lx(),who.ly(),who.lz(),who.archetype())!=null)fighters++;
            else if(SandStand.at(who.lx(),who.ly(),who.lz(),who.archetype())!=null)supporters++;
            else n++;
        }
        assertEquals(118,n);
        assertEquals(16,fighters);
        assertEquals(96,supporters);
        for(var guest:SandStand.ALL){
            assertTrue(all.contains(guest.post()));
            assertSame(guest,SandStand.decode(guest.ticket()));
            assertNull(SandCard.fighter(guest.ticket()));
            assertNull(SandCard.read(guest.ticket()));
            var post=guest.post();
            assertEquals(1,all.stream().filter(a->a.lx()==post.lx() && a.ly()==post.ly() && a.lz()==post.lz()).count());
        }
        for(var fighter:SandFighter.ALL)assertTrue(all.contains(fighter.post));
        clear(p,37,14,0);
        clear(p,37,14,-3);
        clear(p,-38,14,2);
        clear(p,68,0,-6);
        clear(p,-46,0,3);
        clear(p,46,0,-3);
        clear(p,-3,0,-46);
    }

    @Test void floorAndFourFightersGates(){
        var p=TournamentGround.PLAN;
        assertTrue(p.at(0,0,-14).is(SAND));
        assertTrue(p.at(0,0,0).is(GOLD_BLOCK));
        for(int x=-29;x<=29;x++)for(int z=-29;z<=29;z++){
            if(x*x+z*z<29*29)clear(p,x,0,z);
        }
        for(int s:new int[]{-1,1})for(int u=-2;u<=2;u++)for(int i=0;i<=76;i++){
            clear(p,s*i,0,u);
            clear(p,u,0,s*i);
        }
    }

    @Test void theSparringMarksStayLitBetweenMatches(){
        var p=TournamentGround.PLAN;
        for(int i=0;i<3;i++){
            int row=SandCard.row(i),lamps=0;
            for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
                if(p.at(x,0,z+row).is(OCHRE_FROGLIGHT)){
                    clear(p,x,0,z+row);
                    lamps++;
                }
            }
            assertEquals(8,lamps);
        }
    }

    @Test void adjacentPatchesCheckLandingHeightAndRelativeCourtPosition(){
        for (int ox : new int[]{9536,-179248}) {
            int oz=-ox/2;
            var p=new net.minecraft.core.BlockPos(ox-612,69,oz);
            var target=p.offset(-8,0,-9);
            assertTrue(OathholdTerrain.courtSurface(target,ox,68,oz));
            assertTrue(OathholdTerrain.courtSurface(p.offset(30,0,7),ox,68,oz));
            assertFalse(OathholdTerrain.courtSurface(p.offset(-30,0,-8),ox,68,oz));
            assertFalse(OathholdTerrain.courtSurface(p.offset(31,0,0),ox,68,oz));
            assertFalse(OathholdTerrain.courtSurface(target.below(),ox,68,oz));
            assertFalse(OathholdTerrain.courtSurface(target.above(),ox,68,oz));
            assertFalse(OathholdTerrain.courtSurface(target,ox+65536,68,oz));
            assertFalse(OathholdTerrain.courtDecoration(null,target));
        }
    }

    @Test void keepDryPlantsOffTheFightingSurfaceOnly(){
        for(var plant:new net.minecraft.world.level.block.Block[]{DEAD_BUSH,SHORT_DRY_GRASS,TALL_DRY_GRASS,CACTUS,CACTUS_FLOWER}){
            var state=plant.defaultBlockState();
            assertTrue(OathholdTerrain.onCourt(0,-14,state));
            assertTrue(OathholdTerrain.onCourt(-30,1,state));
            assertFalse(OathholdTerrain.onCourt(0,31,state));
            assertFalse(OathholdTerrain.onCourt(25,25,state));
        }
        assertFalse(OathholdTerrain.onCourt(2,9,OCHRE_FROGLIGHT.defaultBlockState()));
        assertFalse(OathholdTerrain.onCourt(0,0,AZALEA_LEAVES.defaultBlockState()));
    }

    @Test void everyLowerStandHasStepsFromTheMiddleLanding(){
        var p=TournamentGround.PLAN;
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
            for(int axis=0;axis<2;axis++){
                int stairs=0;
                for(int j=11;j<29;j++)for(int i=j;i<=40;i++){
                    int x=s*(axis==0?i:j),z=t*(axis==0?j:i);
                    if((int)Math.hypot(x,z)!=40)continue;
                    var step=p.at(x,9,z);
                    if(step==null || !step.is(QUARTZ_STAIRS))continue;
                    var way=step.getValue(net.minecraft.world.level.block.StairBlock.FACING);
                    assertEquals(axis==0?s:0,way.getStepX());
                    assertEquals(axis==1?t:0,way.getStepZ());
                    clear(p,x,9,z);
                    if((int)Math.hypot(i-1,j)==39 && (int)Math.hypot(i+1,j)==41){
                        assertNotNull(p.at(x-way.getStepX(),8,z-way.getStepZ()));
                        assertNotNull(p.at(x+way.getStepX(),9,z+way.getStepZ()));
                        stairs++;
                    }
                }
                assertTrue(stairs>=4,"few entries on aisle "+s+","+t+","+axis+" = "+stairs);
            }
        }
    }

    @Test void pairedFlights(){
        var p=TournamentGround.PLAN;
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
            for(int h=1;h<=16;h++){
                for(int k=8;k<=10;k++){
                    clear(p,s*k,h,t*(31+h));
                    clear(p,t*(31+h),h,s*k);
                    assertTrue(p.at(s*k,h,t*(31+h)).getBlock() instanceof net.minecraft.world.level.block.StairBlock);
                }
            }
            for(int h=1;h<=10;h++)for(int k=50;k<=52;k++){
                clear(p,s*(1+h),16+h,t*k);
                clear(p,t*k,16+h,s*(1+h));
            }
        }
    }
}
