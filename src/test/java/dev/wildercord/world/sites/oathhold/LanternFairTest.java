package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class LanternFairTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private static void clear(CivicPlan plan,int x,int y,int z){
        var b=plan.at(x,y,z);
        assertTrue(b!=null && !b.isAir(),"foot "+x+" "+y+" "+z);
        for(int h=1;h<=2;h++){
            var state=plan.at(x,y+h,z);
            assertTrue(state==null || state.isAir(),"blocked "+x+" "+(y+h)+" "+z+" "+state);
        }
    }

    @Test void gates(){
        int jobs=0;
        var seen=new java.util.HashSet<String>();
        for(var q:FairPitch.ROWS){
            var p=LanternFair.plan(q);
            String name=Fairbook.at(q).title();
            assertTrue(seen.add(name));
            ShipyardTest.together(name,p);
            int x=q.x(0,0),z=q.z(0,0);
            int u=q.stage()?10:0;
            clear(p,q.x(u,9)-x,0,q.z(u,9)-z);
            int[] b=p.bounds();
            for(var post:FairPitch.ALL){
                int a=post.lx()-x,v=post.lz()-z;
                if(a<b[0] || a>b[2] || v<b[1] || v>b[3])continue;
                clear(p,a,0,v);jobs++;
            }
            for(int i=-15;i<=16;i++)for(int j=13;j<=15;j++){
                clear(p,q.x(i,j)-x,0,q.z(i,j)-z);
                for(int y=3;y<=5;y++){
                    var a=p.at(q.x(i,j)-x,y,q.z(i,j)-z);
                    assertTrue(a==null || a.isAir(),q+" "+i+" "+j+" "+y+" "+a);
                }
            }
            if(q.stage()){
                assertTrue(p.at(q.x(-10,9)-x,2,q.z(-10,9)-z).is(BELL));
                assertTrue(p.at(q.x(0,7)-x,2,q.z(0,7)-z).is(GILDED_BLACKSTONE));
            }
        }
        assertEquals(21,seen.size());
        assertEquals(74,jobs);
        assertTrue(OathholdPopulation.sampleAllPlannedCitizens().containsAll(FairPitch.ALL));
    }

    @Test void corners(){
        for(int s:new int[]{-1,1}){
            var p=LanternFair.corner(s);
            ShipyardTest.together("corner",p);
            clear(p,4*s,0,-4);
            clear(p,3*s,0,-3);
            clear(p,-6*s,0,2);
        }
    }
}
