package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class SixKeelsTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static void clear(CivicPlan plan,int x,int z){
        var base=plan.at(x,0,z);
        assertTrue(base!=null && !base.isAir(),"paving at "+x+" "+z);
        for(int y=1;y<=3;y++){
            var tile=plan.at(x,y,z);
            assertTrue(tile==null || tile.isAir(),"closed at "+x+" "+y+" "+z);
        }
    }

    @Test void fourGatewaysAndTwoThroughStreets(){
        for(var plan:new CivicPlan[]{SixKeels.KITCHEN,SixKeels.TABLES}){
            assertArrayEquals(new int[]{-9,-15,9,15},plan.bounds());
            for(int x=-9;x<=9;x++)for(int z=-15;z<=15;z++)
                if(Math.abs(x)<=3 || Math.abs(z)<=2)clear(plan,x,z);
            for(int sign:new int[]{-1,1}){
                assertTrue(plan.at(0,9,13*sign).is(SEA_LANTERN));
                for(int i=0;i<3;i++){
                    int z=CrewSeat.row(i);
                    clear(plan,4*sign,z);
                    clear(plan,5*sign,z);
                    if(plan==SixKeels.KITCHEN){
                        assertTrue(plan.at(6*sign,1,z).is(SixKeels.PANS[i]));
                        assertTrue(plan.at(6*sign,1,9).is(GOLD_BLOCK));
                    }else{
                        clear(plan,8*sign,z);
                        clear(plan,9*sign,z);
                    }
                }
            }
        }
        assertArrayEquals(new int[]{-3,-6,3,6},SixKeels.BREAD.bounds());
        for(int z=-6;z<=6;z++)for(int x=-1;x<=3;x++)clear(SixKeels.BREAD,x,z);
        assertTrue(SixKeels.BREAD.at(-2,6,0).is(SEA_LANTERN));
        assertTrue(SixKeels.BREAD.at(-2,2,0).is(SHROOMLIGHT));
    }

    @Test void theOldHedgeDoesNotSealTheNewGate(){
        var p=new CivicPlan(Portico::paths);
        for(int x=-178;x<=-174;x++)for(int z=-76;z<=-72;z++)for(int y=1;y<=3;y++){
            var b=p.at(x,y,z);
            assertTrue(b==null || b.isAir(),"arcade "+x+" "+y+" "+z);
        }
        assertTrue(p.at(-174,4,-77).is(LANTERN));
        assertTrue(p.at(-174,4,-71).is(LANTERN));
    }

    @Test void distinctPostsAndRecoverableIdentity(){
        var seats=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        var styles=new HashSet<Integer>();
        assertEquals(34,CrewSeat.ALL.size());
        for(var r:CrewSeat.ALL){
            var p=r.post();
            assertSame(r,CrewSeat.get(r.id()));
            assertSame(r,CrewSeat.read(r.id(),p.archetype()));
            assertSame(r,CrewSeat.find(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertNull(CrewSeat.find(p.lx(),p.ly()+1,p.lz(),p.archetype()));
            assertTrue(names.add(r.name()));
            var identity=OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype());
            styles.add(CityDress.outfit(identity,p.lx(),p.ly(),p.lz()));
            assertEquals(1,seats.stream().filter(a->p.lx()==a.lx() && p.ly()==a.ly() && p.lz()==a.lz()).count(),r.name());
        }
        assertEquals(34,styles.size());
        assertNull(CrewSeat.get(35));
        assertNull(CrewSeat.get(-4));
        for(int i=1;i<=6;i++){
            assertEquals(CrewSeat.get(i).ship(),CrewSeat.get(i+6).ship());
            assertEquals(CrewSeat.get(i).ship(),CrewSeat.get(i+16).ship());
        }
    }

    @Test void neitherCarrierNorCookHasToJump(){
        for(var r:CrewSeat.ALL){
            var p=r.post();
            double path=0;
            for(int t=-30;t<=531;t++){
                var a=ServingShift.step(r,t);
                var b=ServingShift.step(r,t+1);
                var speed=Math.hypot(a.dx()-b.dx(),a.dz()-b.dz());
                assertTrue(speed<.14,r.name());
                path+=speed;
                assertTrue(Float.isFinite(a.yaw()));
                var plan=switch(r.job()){
                    case PORTER,COOK->SixKeels.KITCHEN;
                    case MATE,GUEST->SixKeels.TABLES;
                    case BAKER->SixKeels.BREAD;
                    case PUPPETEER->LanternStages.plan(r.boat());
                    default->null;
                };
                if(plan==null){
                    assertTrue(Math.abs(a.dx())<=.53 && Math.abs(a.dz())<=10.6);
                    continue;
                }
                if(r.job()==CrewSeat.Job.PUPPETEER){
                    double x=a.dx()+p.lx()-ClockworkHouse.x(r.boat());
                    double z=a.dz()+p.lz()-ClockworkHouse.z(r.boat());
                    assertTrue(Math.abs(x)<2.04 && z>=3.17 && z<=4.83);
                    continue;
                }
                double x=a.dx()+p.lx()-(plan==SixKeels.KITCHEN?86:plan==SixKeels.TABLES?-165:-30);
                double z=a.dz()+p.lz()-(plan==SixKeels.KITCHEN?111:plan==SixKeels.TABLES?-74:21);
                for(double i:new double[]{-.31,.31})for(double j:new double[]{-.31,.31})
                    clear(plan,(int)Math.round(x+i),(int)Math.round(z+j));
            }
            assertTrue(path>5,r.name());
        }
    }
}
