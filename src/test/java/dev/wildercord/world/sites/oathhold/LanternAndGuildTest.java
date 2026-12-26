package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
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
