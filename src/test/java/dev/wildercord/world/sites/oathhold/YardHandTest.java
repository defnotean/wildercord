package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import java.util.HashSet;
import java.util.ArrayList;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class YardHandTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void noNewPostBorrowsAnotherPersonsJobOrName(){
        assertEquals(248,YardHand.ALL.size());
        var addresses=new HashSet<BlockPos>();
        var names=new HashSet<String>();
        var yards=new HashSet<String>();
        var posts=OathholdPopulation.sampleAllPlannedCitizens();
        for(var f:YardHand.ALL){
            var p=f.post();
            assertTrue(posts.contains(p),p.toString());
            assertTrue(addresses.add(new BlockPos(p.lx(),p.ly(),p.lz())));
            assertTrue(names.add(f.name()),f.name());
            assertSame(f,YardHand.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,YardHand.read(f.id(),p.archetype()));
            assertSame(f,f.partner().partner());
            assertSame(f.master(),f.runner().master());
            var piece=new ArrayList<OathholdPopulation.PlannedSpawn>();
            OathholdPopulation.emitCityCitizens(p.lx(),p.lx(),p.lz(),p.lz(),piece::add);
            assertEquals(1,piece.stream().filter(n->n.ly()==2).count(),piece.toString());
            assertTrue(piece.contains(p));
            assertEquals(f.ward(),f.cart().ward());
            assertEquals(f.yard().middle()/48,f.cart().centre()/48);
            if(f.maker())assertTrue(yards.add(f.block()+"/"+f.shop()));
        }
        assertEquals(124,yards.size());
        assertNull(YardHand.get(0));assertNull(YardHand.get(249));
    }

    private double gap(YardHand a,YardHand b,double t){
        var p=a.step(t);var q=b.step(t);
        return hypot(a.post().lx()-b.post().lx()+p.dx()-q.dx(),a.post().lz()-b.post().lz()+p.dz()-q.dz());
    }
    private static void gate(YardHand f,double x,double z){
        var w=f.yard();
        double a=8*f.sign()+x*(w.x(1,0)-w.x(0,0))+z*(w.z(1,0)-w.z(0,0));
        double b=-5+x*(w.x(0,1)-w.x(0,0))+z*(w.z(0,1)-w.z(0,0));
        if(b<-.64 && b> -3.44)assertTrue(abs(a)<1.14,f.id()+" through the fence "+a+","+b);
    }
    @Test void synchronizedEveryDayWithTwoReachableHandoffs(){
        for(var f:YardHand.ALL)if(!f.maker()){
            Step prev=f.step(-1);double length=0;
            for(int i=0;i<YardHand.PERIOD;i++){
                var p=f.step(i);double q=f.tick(i);
                double diff=hypot(p.dx()-prev.dx(),p.dz()-prev.dz());
                assertTrue(diff<.146,"too fast "+f.id()+" "+i+" "+diff);
                length+=diff;prev=p;
                gate(f,p.dx(),p.dz());
                assertEquals(q,f.partner().tick(i));
                assertEquals(q,f.master().tick(i));
                assertTrue(gap(f,f.master(),i)>1.32);
                assertTrue(gap(f,f.partner(),i)>1.49);
                if(q>=340 && q<=352)assertEquals(1.502,gap(f,f.partner(),i),.001);
                if(q>=601 && q<=625)assertEquals(1.43,gap(f,f.master(),i),.001);
            }
            assertTrue(length>34.8);
        }
    }
    @Test void lateArrivalAndConversationRecoverThroughTheGate(){
        for(var f:YardHand.ALL)if(!f.maker() && f.block()%6==0){
            for(int u:new int[]{0,185,310,498,573,-1}){
                double x=u<0?0:f.step(u).dx(),z=u<0?0:f.step(u).dz();
                int caughtUp=0;
                for(int i=0;i<1100;i++){
                    var p=f.step(i+271);var target=f.catchUp(p,x,z);
                    double a=target.dx()-x,b=target.dz()-z;
                    double m=min(1,.148/max(1e-6,hypot(a,b)));
                    x+=m*a;z+=m*b;
                    gate(f,x,z);
                    if(hypot(x-p.dx(),z-p.dz())<.124)caughtUp++;
                }
                assertTrue(caughtUp>760,f.id()+" after "+u+" followed "+caughtUp);
            }
        }
    }
    @Test void seenFromBothWindows(){
        var results=new HashSet<String>();
        var parts=new HashSet<String>();
        for(var f:YardHand.ALL){
            assertTrue(YardTales.call(f).length()<30);
            assertTrue(YardTales.part(f).length()<160);
            parts.add(YardTales.part(f));
            if(f.id()%8!=1)continue;
            for(int i=1;i<=2;i++){
                var entry=YardTales.order(f.block(),i);
                assertTrue(entry.length()<150,entry);
                assertTrue(results.add(entry));
            }
        }
        assertEquals(32,parts.size());
        assertEquals(62,results.size());
    }
}
