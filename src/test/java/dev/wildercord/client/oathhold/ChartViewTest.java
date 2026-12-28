package dev.wildercord.client.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import dev.wildercord.world.sites.oathhold.MarinerRoute;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static java.lang.Math.*;

class ChartViewTest {
    @BeforeAll static void setup(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void allStopsStayOnTheSheetAndNorthIsUp(){
        assertEquals(0,ChartView.CITY.x(-1024));
        assertEquals(128,ChartView.CITY.x(0));
        assertEquals(256,ChartView.CITY.z(1024));
        for(var route:MarinerRoute.ALL)for(int i=0;i<route.size;i++){
            var p=route.stop(i,0).local();
            double x=p.getX()+.5,z=p.getZ()+.5;
            for(int power=0;power<=ChartView.MAX;power++){
                var v=new ChartView(power,0,0).centre(x,z);
                assertTrue(ChartView.within(v.x(x),v.z(z)));
                assertEquals(x,v.blockX(v.x(x)));
                assertEquals(z,v.blockZ(v.z(z)));
                assertTrue(v.u()+v.size()<=(power==0?256:512));
                assertTrue(v.v()+v.size()<=(power==0?256:512));
                assertTrue(v.z(z-1)<v.z(z));
                assertTrue(v.x(x+1)>v.x(x));
                var farther=v.drag(-2.*ChartView.W*v.scale(),2.*ChartView.W*v.scale());
                assertEquals(0,farther.v());
                assertEquals(power==0?256:512,farther.u()+farther.size());
            }
        }
    }
    @Test void zoomKeepsTheBlockUnderTheCursor(){
        for(int z=1;z<=255;z+=7)for(int x=1;x<=255;x+=7){
            var v=ChartView.CITY;
            for(int i=0;i<ChartView.MAX;i++){
                var next=v.zoom(1,x,z);
                assertEquals(2*v.scale(),next.scale());
                assertTrue(abs(v.blockX(x)-next.blockX(x))<=2.01);
                assertTrue(abs(v.blockZ(z)-next.blockZ(z))<=2.01);
                v=next;
            }
            assertEquals(v,v.zoom(1,x,z));
            assertEquals(ChartView.CITY,v.zoom(-10,x,z));
        }
    }

    @Test void thereIsAClearClickForEveryCoin(){
        assertEquals(16,MarinerRoute.COINS.size());
        assertEquals(16,MarinerRoute.SUPPER.size);
        for(var r:MarinerRoute.COINS){
            int i=r.ordinal();
            int x=ChartMedals.x(i),y=ChartMedals.y(i),w=ChartMedals.radius(i);
            assertTrue(x-w>=291 && x+w<=516 && y-w>=196 && y+w<268);
            for(int j=0;j<i;j++)assertTrue(abs(x-ChartMedals.x(j))>w+ChartMedals.radius(j)
                || abs(y-ChartMedals.y(j))>w+ChartMedals.radius(j));
        }
    }
}
