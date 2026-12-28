package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.PupTrot.*;
import static dev.wildercord.world.sites.oathhold.RopeDogs.*;
import static org.junit.jupiter.api.Assertions.*;

class RopeDogsTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static final BlockPos H=new BlockPos(3119,169,-1219);
    private static final Vec3 PRINT=new Vec3(23,0,-27);

    @Test void anEmptyHandWhenHeComesAcrossButNeverOnTheWayBack(){
        for(int offset:new int[]{-1,0,1}){
            int success=0;
            for(int trial=0;trial<6;trial++){
                Run last=null;
                for(long t=3200;t<3520;t++){
                    var spot=PRINT.add(offset,trial==4?1:0,trial==5?-2:0);
                    last=advance(last,H,t,false,spot,trial!=2,trial!=1);
                    if(trial==3 && last!=null)last=advance(last,H.above(),t,false,spot,true,true);
                    if(last!=null && last.clear(false)){
                        assertEquals(0,trial);
                        assertTrue(SLOOP.age(t)>67 && SLOOP.age(t)<126);
                        success++;
                    }
                }
            }
            assertTrue(success>=4,"missed line at "+offset);
        }
    }

    private static Run follow(int mode){
        Run last=null;
        for(long t=0;t<269;t++){
            var q=TEACAKE.at(t);
            Vec3 pos=switch(mode){
                case 1->new Vec3(576,0,-269);
                case 2->new Vec3(576,0,-274);
                case 3->new Vec3(576,0,t<85?-279:-269);
                case 4->new Vec3(576,0,-279+Math.clamp((t-58)*.212,0,10));
                case 5->new Vec3(576,0,-279+Math.clamp((t-54)*.181,0,10));
                default->new Vec3(q.x()+1,0,q.z());
            };
            last=advance(last,H,t,true,pos,false,mode!=6 || t<72 || t>87);
            if(last!=null && last.clear(true))return last;
        }
        return null;
    }
    @Test void aNormalWalkWorksButNotStandingAtTheFarEndOrJumpingBetweenWindows(){
        for(int trial:new int[]{0,4,5}){
            var r=follow(trial);
            assertNotNull(r,"walk "+trial);
            assertTrue(r.close()>=36 && r.beat()<=131);
        }
        for(int trial:new int[]{1,2,3,6})assertNull(follow(trial),"shortcut "+trial);
    }
    @Test void partialStepsCannotSurviveALapseOrSwitchCourtyards(){
        var r=new Run(H,71,33,new Vec3(577,0,-279),new Vec3(576,0,-275),32,0);
        var next=new Vec3(576,0,-274.5);
        assertNotNull(advance(r,H,72,true,next,false,true));
        assertNull(advance(r,H.above(),72,true,next,false,true));
        assertNull(advance(r,H,75,true,next,false,true));
        assertNull(advance(r,H,72+TEACAKE.period,true,next,false,true));
    }
    @Test void holdStillAtLowHealthAndRespectTheClock(){
        var k=kneel(null,900,900,PRINT,6,true);
        assertNotNull(k);
        assertNull(kneel(k,901,902,PRINT,5,true));
        assertNull(kneel(k,902,902,PRINT,0,true));
        assertNull(kneel(k,932,0,PRINT,6.01F,true));
        assertNull(kneel(k,936,0,PRINT,3,false));
        assertSame(k,kneel(k,940,0,PRINT,4,true));
        assertEquals(939,kneel(k,939,0,PRINT.add(.2,0,0),4,true).start());
        assertEquals(40,STILL);
        assertEquals(3*60*20,REST);
    }
}
