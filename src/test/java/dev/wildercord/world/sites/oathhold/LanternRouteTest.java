package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.world.sites.oathhold.GuildLane.ALL;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static java.lang.Math.*;

class LanternRouteTest {
    private static GuildBook listen(GuildBook b,GuildLane l,int n){
        return b.hear(BenchHand.get(l.id()*6+n+1));
    }
    private static GuildBook sign(GuildBook b,GuildLane l){
        return listen(listen(b,l,0),l,1).sign(BenchHand.get(l.id()*6+5),1);
    }
    @Test void allFortyEightStreetsCanBeFollowedWithoutCoordinates(){
        var b=GuildBook.EMPTY;
        double x=4.5,z=336.5;
        int ticks=0;
        BenchHand last=null;
        while(ticks<160000){
            var advice=LanternRoute.next(b,x,z,ticks,last);
            if(advice==null)break;
            var f=advice.contact();
            last=f;
            double dx=advice.x()-x,dz=advice.z()-z;
            double dist=hypot(dx,dz);
            if(advice.atBench() && dist<2.86){
                var next=f.runner()?b.sign(f,2):b.hear(f);
                assertNotSame(b,next);
                b=next;
            }else{
                assertTrue(dist>.035,"stalled at "+x+" "+z+" for "+advice);
                double step=min(.205,dist)/dist;
                x+=dx*step;z+=dz*step;
            }
            ticks++;
        }
        assertEquals(48,b.done(-1),"tick "+ticks+" x "+x+" z "+z);
        assertNull(LanternRoute.next(b,x,z,ticks,null));
        for(int r=0;r<4;r++)assertEquals(4,b.rank(r));
    }

    @Test void guideKnowsWhichOfTwoWalkingCouriersIsWithinReach(){
        for(var l:ALL){
            var f=BenchHand.get(l.id()*6+5);
            var b=listen(listen(GuildBook.EMPTY,l,3),l,1);
            for(int t=0;t<384;t++){
                var step=f.step(t);
                double x=f.post().lx()+.5+step.dx(),z=f.post().lz()+.5+step.dz();
                var g=LanternRoute.next(b,x,z,t,null);
                assertSame(f,g.contact());
                assertTrue(g.atBench());
                assertEquals(x,g.x(),.001);
                assertEquals(z,g.z(),.001);
            }
            var end=sign(b,l);
            var next=LanternRoute.next(end,l.east(18,0),l.south(18,0),0,f);
            assertEquals(2,next.contact().seat());
            assertSame(l,next.contact().lane());
            var go=LanternRoute.next(listen(end,l,2),l.east(18,0),l.south(18,0),0,null);
            assertNotSame(l,go.contact().lane());
            assertFalse(go.atBench());
            assertEquals(l.east(4,0),go.x());
            assertEquals(l.south(4,0),go.z());
        }
    }

    @Test void theShortQuayCanEarnACrownToo(){
        var b=GuildBook.EMPTY;
        for(var light:GuildLight.values()){
            int road=light.ordinal(),count=0;
            assertEquals(0,b.rank(road));
            assertSame(light,GuildLight.at(road+1));
            for(var l:ALL)if(l.road()==road){
                count++;
                b=sign(b,l);
                assertEquals(count<3?1:count<6?2:3,b.rank(road));
            }
            for(var l:ALL)if(l.road()==road){
                b=listen(listen(b,l,2),l,3);
                assertEquals(--count==0?4:3,b.rank(road));
            }
            for(int tier=1;tier<=4;tier++){
                assertTrue(light.seconds(tier)<90);
                if(tier>1)assertTrue(light.seconds(tier)>light.seconds(tier-1));
            }
        }
        assertEquals(1800,GuildLight.rest(121,121));
        assertEquals(1800,GuildLight.rest(115,121));
        assertEquals(1,GuildLight.rest(1920,121));
        assertEquals(0,GuildLight.rest(1921,121));
        assertEquals(0,GuildLight.rest(9999,121));
    }
}
