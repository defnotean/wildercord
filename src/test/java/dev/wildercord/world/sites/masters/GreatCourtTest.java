package dev.wildercord.world.sites.masters;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static dev.wildercord.world.sites.masters.SchoolPlan.*;
import static org.junit.jupiter.api.Assertions.*;

class GreatCourtTest {
    private static final List<String> SCHOOLS=List.of("ember","crimson","gale","thunder","stone","iron","rime","tide","verdant","venom","dune","hourglass","starlit","dawn","hollow","echo");

    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void approachesJoinTheFirstLandingAtEveryAcceptedGrade(){
        for(int street=-32;street<=6;street++){
            int last=street;
            for(int z=-64;z<=-36;z++){
                int y=SchoolCourtPiece.tread(street,z);
                assertTrue(Math.abs(y-last)<=1);
                last=y;
            }
            assertEquals(-6,last);
        }
    }

    @Test void silhouettesAreDistinctAndTheChallengeIsReachable(){
        var outlines=new HashSet<List<Integer>>();
        for(String school:SCHOOLS){
            var plan=of(school);
            assertSame(plan,of(school));
            int width=0,top=0,lights=0;
            var profile=new java.util.ArrayList<Integer>();
            for(int x=-R;x<=R;x++){
                int high=0;
                for(int z=-R;z<=R;z++){
                    var col=plan.column(x,z);
                    if(col==null)continue;
                    int last=-BELOW-1;
                    for(int j=0;j<col.heights.length;j++){
                        int y=col.heights[j];
                        assertTrue(y>last);
                        last=y;
                        if(col.states[j].isAir())continue;
                        if(col.states[j].getLightEmission()>0)lights++;
                        high=Math.max(high,y);
                        if(Math.abs(x)<=4 && z>=-64 && z< -16 && y>=(z< -36?SchoolCourtPiece.tread(-32,z):col.grade+1)
                            && y<=(z< -36?SchoolCourtPiece.tread(6,z)+3:col.grade+3))
                            fail(school+" obstruction "+x+"/"+y+"/"+z+" "+col.states[j]);
                    }
                }
                if(high>4)width++;
                top=Math.max(top,high);
                profile.add(high);
            }
            System.out.println(school+" width="+width+" top="+top+" volume="+plan.blocks+" lights="+lights);
            assertTrue(top>=92 && width>=96,school+" "+width+" x "+top);
            assertTrue(plan.blocks>=35000 && lights>=160,school);
            assertTrue(outlines.add(profile),school);
            int height=-6;
            for(int z=-36;z<-16;z++){
                var col=plan.column(0,z);
                assertNotNull(col,school);
                assertTrue(Math.abs(height-col.grade)<=1,school+" at "+z);
                height=col.grade;
                assertFalse(col.at(height).isAir());
            }
            assertEquals(0,height);
        }
    }

    @Test void climbToTheWritingGalleryWithoutFlying(){
        for(String key:List.of("starlit","dawn"))for(int side:new int[]{-1,1}){
            var plan=of(key);
            for(int x:new int[]{8,9,10}){
                for(int i=1;i<=13;i++){
                    headroom(plan,side*x,i,17+i);
                    headroom(plan,side*(8+x),13+i,31-i);
                }
            }
            for(int x=8;x<=18;x++)headroom(plan,side*x,13,33);
            for(int z=14;z<=17;z++)headroom(plan,side*17,26,z);
            for(int x=1;x<=16;x++)headroom(plan,side*x,x<=14?27:26,14);
        }
    }

    private static void headroom(SchoolPlan plan,int x,int y,int z){
        var cell=plan.column(x,z);
        String pos=x+"/"+y+"/"+z;
        assertNotNull(cell,pos);
        var floor=cell.at(y);
        assertNotNull(floor,pos);
        assertFalse(floor.isAir(),pos);
        for(int j=1;j<=3;j++){
            var above=cell.at(y+j);
            assertTrue(above==null || above.isAir(),pos+" +"+j+" "+above);
        }
    }
}
