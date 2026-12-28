package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.Roundsman.*;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class RoundsmanTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void assignedOnceToTheRightClip(){
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        var known=new HashSet<>(census);
        var faces=new HashSet<String>();
        var names=new HashSet<String>();
        var supplied=new HashSet<GuildSquare>();
        assertEquals(1622,ALL.size());
        assertEquals(816,ALL.stream().filter(Roundsman::vertical).count());
        for(var f:ALL){
            var p=f.post();
            assertSame(f,get(f.id()));
            assertSame(f,street(f.x(),f.z()));
            assertSame(f,at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,read(f.id(),p.archetype()));
            assertTrue(known.contains(p),p::toString);
            assertTrue(names.add(f.name()),f::name);
            var face=OathholdCitizenRules.identityFor(p.lx(),1,p.lz(),p.archetype());
            int suit=CityDress.outfit(face,p.lx(),1,p.lz());
            String style=CityDress.rig(p.archetype(),suit)+"/"+CityDress.palette(face.skinTone(),suit);
            assertTrue(faces.add(style),style);
            int[] n={0};
            OathholdPopulation.emitCityCitizens(p.lx(),p.lx(),p.lz(),p.lz(),q->{if(q.equals(p))n[0]++;});
            assertEquals(1,n[0],p::toString);
            var a=f.nearest();
            assertNotNull(a);
            supplied.add(a);
            assertEquals(f.x()>0,a.x()>0);
            assertEquals(f.z()>0,a.z()>0);
            assertEquals(max(abs(f.x()),abs(f.z()))>644,max(abs(a.x()),abs(a.z()))>644);
        }
        assertEquals(new HashSet<>(GuildSquare.ALL),supplied);
        var lanterns=street(144,-552);
        assertEquals(Load.LAMPS,lanterns.load());
        assertSame(GuildSquare.at(120,-552),lanterns.nearest());
        assertNull(street(-24,-48));
        assertNull(get(-1));
        assertNull(read(1,null));
        assertNull(at(0,1,0,null));
    }
    @Test void bothWaysOneKerbTwoStops(){
        var jobs=new HashSet<Load>();
        for(var f:ALL){
            jobs.add(f.load());
            int starts=0;
            var p=f.post();
            var prev=f.step(-1);
            boolean left=false,right=false;
            for(int t=0;t<f.period();t++){
                var here=f.step(t);
                if(f.call(t) && !f.call(t-1))starts++;
                double x=p.lx()-f.x()+here.dx(),z=p.lz()-f.z()+here.dz();
                double u=f.vertical()?z:x,v=f.vertical()?x:z;
                if(hypot(here.dx()-prev.dx(),here.dz()-prev.dz())>.1481 || hypot(here.dx(),here.dz())>=p.tether() ||
                    v*f.side()<.69 || v*f.side()>1.11 || abs(u)>18.33 || f.call(t) && abs(u)>.001)
                    fail(f+" "+t+" step "+here+" after "+prev);
                left|=u< -18;
                right|=u>18;
                prev=here;
            }
            assertTrue(left && right && starts==2);
            var rest=f.offDuty();
            assertEquals(0,rest.work());
            assertTrue(hypot(rest.dx(),rest.dz())<.02);
        }
        assertEquals(16,jobs.size());
    }
    @Test void theFourVoicesAtEachIntersectionDiffer(){
        int junctions=0;
        for(int i=-912;i<=912;i+=48)for(int j=-912;j<=912;j+=48){
            var calls=new HashSet<Load>();
            for(var f:new Roundsman[]{street(i+24,j),street(i-24,j),street(i,j+24),street(i,j-24)})
                if(f!=null)assertTrue(calls.add(f.load()));
            if(calls.size()==4)junctions++;
        }
        assertTrue(junctions>440);
    }
    @Test void onlyTheNamedApprenticeCanTakeTheirParcel(){
        var b=WalkersBook.EMPTY;
        int n=0;
        for(var f:ALL){
            var q=b.take(f);
            var g=GuildHand.assigned(f.nearest(),1);
            assertSame(f,q.carrier());
            assertSame(q,q.take(ALL.get(0)));
            assertSame(q,q.deliver(g.peer(0)));
            assertSame(q,q.deliver(GuildHand.assigned(GuildSquare.get(g.square().number()%157+1),1)));
            assertEquals(b,q.giveBack());
            for(int nPage=0;nPage<=7;nPage++){
                var page=RunnersCall.words(f,q,nPage,false,false);
                if(page.words().getString().length()>216 || page.menu().size()>5)fail(f+" "+page);
            }
            if(++n%180==0)assertEquals(q,WalkersBook.CODEC.parse(JsonOps.INSTANCE,
                WalkersBook.CODEC.encodeStart(JsonOps.INSTANCE,q).getOrThrow()).getOrThrow());
            b=q.deliver(g);
            assertNull(b.carrier());
            assertSame(b,b.deliver(g));
            assertSame(b,b.take(f));
            assertTrue(b.knows(f));
        }
        assertEquals(16,b.trades());
        assertEquals(1622,b.helped().size());
        assertEquals(new WalkersBook(0,List.of(1)),new WalkersBook(1,List.of(1,99999,-8,1)));
    }
}
