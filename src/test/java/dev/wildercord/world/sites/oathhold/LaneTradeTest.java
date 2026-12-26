package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class LaneTradeTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static void clear(CivicPlan p,int x,int y,int z){
        var b=p.at(x,y,z);
        assertTrue(b==null || b.isAir(),()->"blocked at "+x+","+y+","+z+" by "+b);
    }

    @Test void everyPavementLeavesRoomForCustomersAndResidents(){
        var locs=new java.util.HashSet<Long>();
        var jobs=OathholdPopulation.sampleAllPlannedCitizens();
        for(var job:jobs)locs.add(job.lx()*8192L+job.lz());
        java.util.Set<Lane> all=new java.util.HashSet<>();
        int[] counts=new int[16];
        for(int x=-888;x<=888;x+=48)for(int z=-888;z<=888;z+=48)for(var l:Lane.block(x,z)){
            assertTrue(all.add(l));
            assertEquals(l,Lane.counter(l.x(1),l.z()));
            assertNull(Lane.counter(l.x(),l.z()));
            assertNull(Lane.counter(l.x(1),l.z(1)));
            counts[l.trade().ordinal()]++;
            var plan=LaneWindows.plan(l);
            for(int u=-4;u<=4;u++)for(int out=1;out<=2;out++){
                if(!locs.contains(l.x(out)*8192L+l.z(u)))continue;
                for(int i=1;i<=3;i++)clear(plan,l.side()*out,i,-l.side()*u);
            }
        }
        assertEquals(2418,all.size());
        for(int k:counts)assertTrue(k>100);
        assertTrue(Lane.block(-936,-24).isEmpty());
        assertTrue(Lane.block(24,912).isEmpty());
        assertTrue(Lane.block(25,408).isEmpty());
    }

    @Test void everyStyleHasClearStepsAndASeat(){
        var names=new java.util.HashSet<String>();
        var stock=new java.util.HashSet<net.minecraft.world.item.Item>();
        for(var trade:Lane.Use.values()){
            var offer=LaneTrade.at(trade);
            assertTrue(names.add(offer.sign()));
            assertTrue(stock.add(offer.goods()));
            assertTrue(offer.amount()>0 && offer.amount()<=16);
            assertTrue(offer.price()>0);
            for(int k=0;k<4;k++)for(int s:new int[]{-1,1})for(boolean high:new boolean[]{true,false}){
                var p=LaneWindows.plan(new Lane(0,0,s,trade,k,high));
                for(int u=-4;u<=4;u++)for(int y=1;y<=2;y++)clear(p,2*s,y,u);
                assertTrue(p.at(s,1,0).is(CHISELED_TUFF_BRICKS));
                assertTrue(p.at(0,1,0).is(RoyalMasonry.BRASS));
                assertTrue(p.at(s,1,3*s).is(trade.ward()==1?QUARTZ_SLAB:SPRUCE_SLAB));
                clear(p,s*2,3,3*s);
                for(int y=2;y<=3;y++){
                    clear(p,s,y,3*s);
                    for(int x=-1;x<=1;x++)clear(p,s,y,x);
                }
            }
        }
        assertEquals(16,names.size());
    }
}
