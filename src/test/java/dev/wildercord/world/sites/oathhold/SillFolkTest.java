package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import java.util.HashSet;
import java.util.Collections;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.SillFolk.*;
import static dev.wildercord.world.sites.oathhold.OverTheSill.*;
import static dev.wildercord.world.sites.oathhold.GiftList.*;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class SillFolkTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void newPeopleComeAfterThePreviousRollAndHaveAUniqueFaceAndPlace(){
        var city=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(132,ALL.size());
        assertEquals(ALL.stream().map(SillFolk::post).toList(),city.subList(city.size()-ALL.size(),city.size()));
        var names=new HashSet<String>();
        var faces=new HashSet<String>();
        var tones=new HashSet<Integer>();
        var cuts=new HashSet<Integer>();
        for(var f:ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            var who=OathholdCitizenRules.identityFor(p.lx(),1,p.lz(),p.archetype());
            assertEquals(f.name(),who.givenName());
            assertEquals(f.job().title,who.title());
            int style=CityDress.outfit(who,p.lx(),1,p.lz());
            assertTrue(faces.add(f.rig(style)+"/"+CityDress.palette(who.skinTone(),style)),f.name());
            tones.add(who.skinTone());cuts.add(style&1);
            if(f.id()%6==0){
                assertTrue(tones.size()>=2 && cuts.size()==2,f.name()+" "+tones+" "+cuts);
                tones.clear();cuts.clear();
            }
            assertSame(f,at(p.lx(),1,p.lz(),p.archetype()));
            assertNull(at(p.lx(),2,p.lz(),p.archetype()));
            assertSame(f,read(f.id(),p.archetype()));
            assertNull(read(f.id(),OathholdCitizenRules.Archetype.CITY_WATCHMAN));
            assertEquals(1,city.stream().filter(q->q.lx()==p.lx() && q.lz()==p.lz() && q.ly()==1).count());
        }
        System.out.println("WINDOWS faces "+faces.size()+" total "+city.size());
    }

    @Test void walkBothWaysFaceBothNeighboursAndKeepTheThroughLaneOpen(){
        double speed=0,turn=0;
        int pairs=0;
        for(var f:ALL){
            var met=new HashSet<Integer>();
            var h=f.shop();
            for(int t=0;t<2*f.trip();t++){
                var prev=f.step(t-1);
                var p=f.step(t);
                speed=max(speed,hypot(p.dx()-prev.dx(),p.dz()-prev.dz()));
                turn=max(turn,abs(p.yaw()-prev.yaw()));
                assertTrue(hypot(p.dx(),p.dz())<f.post().tether());
                var g=f.other(t);
                double x=p.dx()+f.post().lx(),z=p.dz()+f.post().lz();
                double u=(x-h.cx())*h.face(),v=(z-h.cz())*h.face()-5;
                if(f.buyer()){
                    assertTrue(v>=1.13 && v<=2 && abs(p.dx())<=8.001);
                    if(v<1.84)assertTrue(abs(abs(p.dx())-8)<.92);
                }else{
                    assertTrue(abs(u+3)<=.351 && v<=-.85 && v>=-1.046);
                }
                if(f.call(t)>.1){
                    met.add(g.id());
                    assertEquals(f,g.other(t));
                    double a=g.post().lx()+g.step(t).dx()-x;
                    double b=g.post().lz()+g.step(t).dz()-z;
                    double gap=hypot(a,b),angle=toRadians(p.yaw());
                    assertEquals(2.181,gap,.009);
                    assertTrue((cos(angle)*b-sin(angle)*a)/gap>.994);
                    assertEquals(0,g.call(t),.001);
                }
            }
            assertEquals(f.buyer()?2:1,met.size());
            pairs+=met.size();
        }
        System.out.println("WINDOWS contacts "+pairs+" pace "+speed+" turn "+turn);
        assertEquals(176,pairs);assertTrue(speed<.14 && speed>.1 && turn<10);
    }

    @Test void everyFamilyHasItsOwnChoicesAndTheWrongOneLeadsToAFreshClue(){
        var b=EMPTY;
        var lines=new HashSet<String>();
        var gifts=new HashSet<String>();
        for(int pair=0;pair<44;pair++){
            var f=get(3*pair+3);
            var h=Household.get(f);
            var good=f.friend(h.answer());
            var bad=f.friend(1-h.answer());
            for(var line:new String[]{h.need(),h.title(),h.hint(),h.home(),h.left().words(),h.right().words()})
                assertTrue(!line.isBlank() && lines.add(line),line);
            for(var a:new Household.Suggestion[]{h.left(),h.right()}){
                assertTrue(gifts.add(a.name()));
                assertTrue(a.call().length()<36);
            }
            assertSame(b,decide(f,2,b));
            assertSame(b,decide(f,3,b));
            assertSame(b,decide(good,2,b));
            assertSame(b,decide(good,1,b));
            var start=decide(f,1,b);
            assertEquals(ASKED,start.page(pair));
            assertEquals(0,b.page(pair));
            var wrong=decide(bad,2,start);
            assertSame(wrong,decide(good,3,wrong));
            assertTrue(scene(f,0,wrong).menu().stream().anyMatch(c->c.next()==3));
            var retry=decide(f,3,wrong);
            assertEquals(RETRY,retry.page(pair));
            assertSame(retry,decide(bad,2,retry));
            assertTrue(scene(f,3,retry).words().getString().contains(h.hint()));
            var ready=decide(good,2,retry);
            assertEquals(ready,decide(good,2,start));
            assertTrue(scene(f,0,ready).menu().getFirst().text().getString().contains(h.offer(good.seat()).name()));
            b=decide(f,3,ready);
            assertEquals(pair+1,b.count());
            assertSame(b,decide(f,3,b));
            assertSame(b,decide(bad,2,b));
            assertEquals(h.home(),scene(f,5,b).words().getString());
            for(var p:new SillFolk[]{good,bad,f})for(var x:new GiftList[]{EMPTY,start,wrong,retry,ready,b}){
                for(int n=0;n<=8;n++){
                    var s=scene(p,n,x);
                    assertFalse(s.words().getString().isBlank());
                    assertTrue(!s.menu().isEmpty() && s.menu().size()<=4);
                    assertTrue(s.words().getString().length()<=285);
                }
            }
        }
        assertNull(SmallKindnesses.closest(b,0,0,1000));
        assertEquals(0,EMPTY.count());
        assertEquals(44,b.count());
        assertThrows(IllegalArgumentException.class,()->new GiftList(Collections.nCopies(44,6)));
        assertThrows(IllegalArgumentException.class,()->new GiftList(Collections.nCopies(45,0)));
        var raw=GiftList.SAVE.encodeStart(JsonOps.INSTANCE,b).getOrThrow();
        assertEquals(b,GiftList.SAVE.parse(JsonOps.INSTANCE,raw).getOrThrow());
        var buf=Unpooled.buffer();
        try{
            GiftList.WIRE.encode(buf,b);
            assertEquals(44,buf.readableBytes());
            assertEquals(b,GiftList.WIRE.decode(buf));
        }finally{buf.release();}
    }

    @Test void theTwoCountersKeepTheirOwnPricesAndNeverDiscountBuybacks(){
        int savings=0;
        for(var f:ALL){
            if(f.buyer())continue;
            var guest=f.friend(2);
            var ready=EMPTY.ask(guest).take(f.friend(Household.get(f).answer())).suggest(guest);
            assertFalse(SmallKindnesses.friend(EMPTY,f));
            assertFalse(SmallKindnesses.friend(ready,guest));
            assertFalse(SmallKindnesses.friend(ready,get(3*((f.pair()+1)%44)+1)));
            assertTrue(SmallKindnesses.friend(ready,f));
            for(var rank:OathholdQuestRules.Rank.values())for(int base=1;base<=8;base++){
                int price=rank.tradeDiscountEmeralds(base);
                assertFalse(SmallKindnesses.discount(false,price,0));
                assertFalse(SmallKindnesses.discount(true,price,-1));
                assertEquals(price>1,SmallKindnesses.discount(true,price,0));
                if(price>1)savings++;
            }
        }
        assertTrue(savings>400);
    }
}
