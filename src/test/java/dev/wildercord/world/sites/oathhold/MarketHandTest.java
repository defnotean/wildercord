package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.MarketHand.Role.*;

final class MarketHandTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void noTwoPeopleAreSentToTheSameJobOrHouse(){
        var roster=OathholdPopulation.sampleAllPlannedCitizens();
        var seen=new HashSet<String>();
        assertEquals(66,MarketHand.ALL.size());
        assertEquals(24,BerthFolk.BIDDERS.size());
        for(var f:MarketHand.ALL){
            var p=f.post();
            assertTrue(seen.add(f.name()),"two called "+f.name());
            assertEquals(1,roster.stream().filter(b->p.lx()==b.lx() && p.lz()==b.lz() && p.ly()==b.ly()).count());
            assertSame(f,MarketHand.get(f.id()));
            assertSame(f,MarketHand.read(f.id(),p.archetype()));
            assertNull(MarketHand.read(f.id(),null));
            assertSame(f,MarketHand.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertNull(MarketHand.at(p.lx(),p.ly()+1,p.lz(),p.archetype()));
        }
        for(int i=0;i<12;i++){
            var seller=MarketHand.by(i,SELLER);
            assertEquals(0,seller.peer(SCALES).bid());
            assertEquals(12,seller.peer(CLERK).post().ly());
            assertEquals(1,seller.peer(WEST).bid());
            assertEquals(2,seller.peer(EAST).bid());
        }
    }

    private static void clear(int x,int y,int z,MarketHand f){
        var b=HerringHall.PLAN.at(x,y-1,z);
        if(b==null || b.isAir())fail(f+" no footing at "+x+","+y+","+z);
        for(int i=y;i<=y+1;i++){
            var block=HerringHall.PLAN.at(x,i,z);
            if(block!=null && !block.isAir())fail(f+" walks into "+block+" at "+x+","+i+","+z);
        }
        if(abs(z-MarketHand.ROW)<2)fail("blocks the street "+f);
    }

    @Test void everyRouteCanBeWalkedAndReturnsWithoutASnap(){
        for(var f:MarketHand.ALL){
            var p=f.post();
            boolean call=false,down=false;
            long start=3_110_306_099L;
            for(long tick=start;tick<start+f.period();tick++){
                var q=f.step(tick);
                call|=f.call(tick)>.99;
                down|=q.work()<.01;
                assertTrue(q.work()>=0 && q.work()<=1 && Double.isFinite(q.yaw()));
                assertTrue(hypot(q.dx(),q.dz())+.55<p.tether(),f.name());
                var next=f.step(tick+1);
                double stride=hypot(q.dx()-next.dx(),q.dz()-next.dz());
                if(stride>.148 || abs(q.yaw()-next.yaw())>14)fail("skip "+f+" "+stride+" "+q+" to "+next);
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int x=p.lx()+(int)round(q.dx()+i*.349),z=p.lz()+(int)round(q.dz()+j*.349);
                    clear(x,p.ly(),z,f);
                }
                if(f.buyer() && f.call(tick)>.1){
                    assertTrue(abs(q.dx()+p.lx()-f.centre())<=1.4);
                    assertEquals(5.15,abs(q.dz()+p.lz()-MarketHand.ROW),.01);
                    assertTrue(f.peer(f.role()==WEST?EAST:WEST).call(tick)<.34);
                }
            }
            assertTrue(call && down,f.name());
        }
    }

    @Test void theOtherBidderHasRoomToWalkOutAndTheScalesNeverOverlapTheSeller(){
        int n=MarketHand.ALL.size();
        var xs=new double[n];
        var zs=new double[n];
        for(int t=0;t<3430;t+=2)for(var a:MarketHand.ALL){
            var h=a.post();
            var q=a.step(t);
            int i=a.id()-1;
            xs[i]=h.lx()+q.dx();zs[i]=h.lz()+q.dz();
            for(int j=0;j<i;j++)if(abs(xs[i]-xs[j])<.72 && abs(zs[i]-zs[j])<.72){
                var b=MarketHand.ALL.get(j);
                if(h.ly()==b.post().ly())fail("overlap "+a+" "+b+" at "+t);
            }
        }
    }
}
