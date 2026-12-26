package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class BeaconTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private static void clear(HarborSignal d,int x,int y,int z){
        var plan=HarborLights.plan(d);
        var below=plan.at(d.turn*x,y,d.turn*z);
        assertTrue(below!=null && !below.isAir(),"floor "+x+" "+y+" "+z);
        for(int j=1;j<=3;j++){
            var b=plan.at(d.turn*x,y+j,d.turn*z);
            assertTrue(b==null || b.isAir(),"blocked "+d+" "+x+" "+(y+j)+" "+z+" by "+b);
        }
    }

    @Test void workAndBooks(){
        var people=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(20,HarborSignal.ALL.size());
        for(var p:HarborSignal.ALL){
            assertTrue(people.contains(p));
            var d=p.lx()<880?HarborSignal.WEST:HarborSignal.EAST;
            clear(d,(p.lx()-d.x)*d.turn,p.ly()-1,(p.lz()-d.z)*d.turn);
        }
        for(var l:HarborSignal.values()){
            clear(l,0,1,-2);
            clear(l,2,l.top(),-8);
        }
        clear(HarborSignal.WEST,0,37,2);
    }

    @Test void signalPaths(){
        for(var l:HarborSignal.values())for(int s:new int[]{1,-1}){
            for(int z=11;z<=14;z++)clear(l,s*7,1,z);
            for(int x=7;x<=9;x++)clear(l,s*x,1,12);
        }
    }

    @Test void corners(){
        for(var l:HarborSignal.values()){
            for(int i=0;i<l.flights;i++){
                for(int a=-4;a<=4;a++)for(int b=5;b<=7;b++){
                    int dx=switch(i%4){case 0->a;case 1->b;case 2->-a;default->-b;};
                    int dz=switch(i%4){case 0->b;case 1->-a;case 2->-b;default->a;};
                    int y=i*9+6+a;
                    clear(l,dx,y,dz);
                    assertTrue(HarborLights.plan(l).at(dx*l.turn,y,dz*l.turn)
                        .is(b==6?BIRCH_STAIRS:DARK_OAK_STAIRS));
                }
            }
            for(int z=9;z<=(l==HarborSignal.WEST?19:52);z++)clear(l,0,1,z);
        }
    }

    @Test void oneAndTwo(){
        int west=0,east=0;
        for(var panel:TurningGlass.values()){
            if(panel.bright){
                if(panel.tower==HarborSignal.WEST)west++;
                else east++;
            }
            int period=panel.period();
            var end=panel.lens(Long.MAX_VALUE);
            var start=panel.lens(Long.MAX_VALUE-period);
            assertEquals(end.getMatrix(),start.getMatrix());
            var a=panel.lens(0).translation();
            var b=panel.lens(period/4).translation();
            assertEquals(0,a.x()*b.x()+a.z()*b.z(),.001f);
            assertTrue(Math.signum(a.z()*b.x()-b.z()*a.x())==panel.tower.turn);
        }
        assertEquals(1,west);
        assertEquals(2,east);
    }
}
