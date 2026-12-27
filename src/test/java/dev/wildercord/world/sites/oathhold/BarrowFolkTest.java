package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.BarrowBook.*;
import static dev.wildercord.world.sites.oathhold.BarrowFolk.*;
import static org.junit.jupiter.api.Assertions.*;
import static java.lang.Math.*;

class BarrowFolkTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void everyStreetMerchantHasALocalShopAndTwoRealNeighbours(){
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        var asks=new HashSet<String>();
        var look=new HashSet<String>();
        var item=new HashSet<String>();
        var goods=new HashSet<Integer>();
        assertEquals(93,ALL.size());
        for(var f:ALL){
            var a=f.post();
            assertTrue(names.add(f.name()),f.name());
            assertSame(f,BarrowFolk.get(f.id()));
            assertSame(f,BarrowFolk.at(a.lx(),a.ly(),a.lz(),a.archetype()));
            assertSame(f,BarrowFolk.read(f.id(),a.archetype()));
            assertNull(BarrowFolk.read(f.id(),OathholdCitizenRules.Archetype.CITY_WATCHMAN));
            assertNull(BarrowFolk.at(a.lx(),a.ly()+1,a.lz(),a.archetype()));
            assertEquals(1,census.stream().filter(b->a.lx()==b.lx() && a.lz()==b.lz() && a.ly()==b.ly()).count(),f.name());
            var who=OathholdCitizenRules.identityFor(a.lx(),1,a.lz(),a.archetype());
            int dress=CityDress.outfit(who,a.lx(),1,a.lz());
            assertTrue(look.add(CityDress.rig(a.archetype(),dress)+"/"+CityDress.palette(who.skinTone(),dress)));
            if(f.seller()){
                assertTrue(item.add(f.tale().item()));
                assertTrue(asks.add(f.tale().offer()));
                assertTrue(a.archetype().merchant);
                assertSame(a.archetype(),f.tale().shop().office);
                goods.add(f.cargo());
                assertTrue(Frontage.LOTS.stream().anyMatch(l->l.road()==f.road() && l.shop()==f.tale().shop()
                    && abs(l.middle()-f.centre())<=10));
            }else{
                var speech=f.tale().visitor(f.part());
                assertTrue(asks.add(speech.wish()) && asks.add(speech.kept()) && asks.add(speech.shared()));
            }
        }
        assertEquals(16,goods.size());
        assertEquals(31,item.size());
        assertEquals(217,asks.size());
        assertNull(BarrowFolk.get(94));
        assertNull(BarrowFolk.get(0));
    }

    @Test void theKeeperWalksAroundTheAxleAndBothCustomersArrive(){
        for(var f:ALL){
            var post=f.post();
            var road=f.road().face;
            int dx=road.getStepX(),dz=road.getStepZ();
            double axleX=0,axleZ=0;
            int bells=0;
            for(int k=0;k<2*f.half();k++){
                int tick=k-f.offset();
                var a=f.step(tick);
                var b=f.step(tick+1);
                assertTrue(hypot(a.dx()-b.dx(),a.dz()-b.dz())<.182,f::name);
                double x=post.lx()+a.dx(),z=post.lz()+a.dz();
                assertTrue(abs(x*dz-z*dx)<4.82 && abs(x*dx+z*dz-f.centre())<18.1);
                assertTrue(hypot(a.dx(),a.dz())<post.tether());
                if(!f.seller())continue;
                double ax=x-REACH*sin(toRadians(a.yaw())),az=z+REACH*cos(toRadians(a.yaw()));
                double u=abs(ax*dz-az*dx);
                assertTrue(u>2.5 && u<3.6);
                if(a.local()==0){axleX=ax;axleZ=az;}
                if(a.local()<STOP+TURN){
                    assertEquals(axleX,ax,1e-7);
                    assertEquals(axleZ,az,1e-7);
                    assertEquals(a.miles(),b.miles(),1e-8);
                }
                if(a.local()==SALE){
                    var g=f.person(a.guest());
                    var seat=g.step(tick);
                    assertEquals(1.664,abs((g.post().lx()+seat.dx()-ax)*dz-(g.post().lz()+seat.dz()-az)*dx),1e-6);
                    assertEquals(.313,abs((g.post().lx()+seat.dx()-ax)*dx+(g.post().lz()+seat.dz()-az)*dz),1e-6);
                    bells++;
                }
            }
            assertEquals(f.seller()?2:0,bells);
        }
    }

    @Test void eitherGiftCanBeReservedReturnedAndKeptExactlyOnce(){
        for(int k=1;k<=2;k++){
            long page=0;
            for(var seller:ALL)if(seller.seller()){
                var me=seller.person(k);
                var other=seller.person(3-k);
                assertEquals(page,advance(page,me,1));
                assertEquals(page,advance(page,me,3));
                assertEquals(1,BarrowVoice.menu(seller,0,page,false).menu().getFirst().next());
                long pending=advance(page,seller,1);
                assertEquals(page,advance(pending,seller,2));
                assertEquals(3,state(pending,seller.block()));
                assertEquals(pending,advance(pending,seller,3));
                assertEquals(7,BarrowVoice.menu(me,0,pending,false).menu().getFirst().next());
                assertEquals(3,BarrowVoice.menu(me,7,pending,false).menu().getFirst().next());
                long next=advance(pending,me,3);
                assertEquals(k,state(next,seller.block()));
                assertEquals(next,advance(next,other,3));
                assertEquals(next,advance(next,seller,1));
                assertEquals(next,advance(next,seller,2));
                assertEquals(me.tale().visitor(k).kept(),BarrowVoice.menu(me,0,next,false).words().getString());
                assertEquals(other.tale().visitor(3-k).shared(),BarrowVoice.menu(other,0,next,false).words().getString());
                assertEquals(seller.block()+1,helped(next,-1));
                page=next;
            }
            for(int i=0;i<4;i++)assertEquals(i==3?4:9,helped(page,i));
            assertEquals(31,helped(page,-1));
        }
    }
}
