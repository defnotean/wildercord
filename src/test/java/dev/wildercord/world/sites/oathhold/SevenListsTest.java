package dev.wildercord.world.sites.oathhold;

import net.minecraft.resources.Identifier;
import java.util.HashSet;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class SevenListsTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void bothRailsHaveSixLionsSixteenWorkersAndAnOpenApproach(){
        var road=Boulevards.plan(GateRoad.WEST);
        var people=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        var stories=new HashSet<String>();
        var marks=new HashSet<BlockPos>();
        for(int i=0;i<LanceClock.ALL;i++){
            var b=LanceClock.start(i);
            assertTrue(marks.add(b));assertEquals(i,LanceClock.at(b));
            assertTrue(road.at(b.getX(),1,b.getZ()).is(SevenLists.BOSS));
            assertTrue(road.at(b.getX(),1,b.getZ()-LanceClock.side(i)).is(RoyalMasonry.GOLD));
            for(var off:new BlockPos[]{b.above(),b.below(),b.north(),b.south(),b.east(),b.west()})
                assertEquals(-1,LanceClock.at(off));
        }
        for(int s:new int[]{-1,1})for(int x=-282;x<=-254;x++)for(int z=45;z<=46;z++){
            var state=road.at(x,2,z*s);
            assertTrue(state==null || state.isAir(),"stairs "+state+" "+x+" "+z);
        }
        assertEquals(16,TiltFolk.ALL.size());
        for(var f:TiltFolk.ALL){
            var p=f.post();
            assertTrue(people.contains(p));
            assertTrue(names.add(f.name()));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
            assertSame(f,TiltFolk.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,TiltFolk.read(f.id(),p.archetype()));
            for(int page=0;page<=1;page++){
                var text=TiltVoice.scene(f,page,0,false).words().getString();
                assertTrue(stories.add(text),text);
                assertTrue(text.length()<=155,text);
            }
            for(int t=0;t<400;t++){
                var a=f.step(t);var b=f.step(t+1);
                assertTrue(hypot(a.dx(),a.dz())<p.tether()-.5);
                assertTrue(hypot(b.dx()-a.dx(),b.dz()-a.dz())<.104);
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int x=(int)round(p.lx()+a.dx()+.32*i),z=(int)round(p.lz()+a.dz()+.32*j);
                    var base=road.at(x,1,z);
                    assertTrue(base!=null && !base.isAir() && !base.is(Blocks.WATER),f.name()+" floor "+x+" "+z);
                    for(int y=2;y<=3;y++){
                        var air=road.at(x,y,z);
                        assertTrue(air==null || air.isAir(),f.name()+" walk "+x+" "+z+" "+air);
                    }
                }
                for(var g:TiltFolk.ALL)if(f!=g && f.side()==g.side()){
                    var r=g.step(t);
                    double gap=hypot(p.lx()+a.dx()-g.post().lx()-r.dx(),p.lz()+a.dz()-g.post().lz()-r.dz());
                    assertTrue(gap>.815,f.name()+" vs "+g.name()+" at "+t+" distance "+gap);
                }
            }
        }
    }
    @Test void theLanceRunsThroughTheMarkEvenAfterALongTimeOnline(){
        for(int n=0;n<6;n++){
            int s=LanceClock.side(n),p=LanceClock.period(s);
            var centre=Vec3.atBottomCenterOf(LanceClock.start(n).above());
            var body=new net.minecraft.world.phys.AABB(centre.add(-.3,0,-.3),centre.add(.3,1.8,.3));
            for(long now:new long[]{0,1,44,71,113,999,1L<<34}){
                long h=LanceClock.next(n,now);
                assertTrue(h>=now+55 && h<now+55+p);
                assertEquals(h+p,LanceClock.next(n,now+p));
                var actual=LanceClock.place(s,LanceClock.thrust(n,h,0).tip());
                assertTrue(actual.distanceTo(centre.add(0,1.163,s*.07))<.00001,n+" "+actual);
                assertTrue(LanceClock.contact(n,h,h,body));
                for(int dt=-23;dt<=24;dt++){
                    for(int sign:new int[]{-1,1})if(LanceClock.contact(n,h+dt,h,body.move(1.09*sign,0,0)))
                        fail(n+" side "+sign+" at "+dt+" "+LanceClock.thrust(n,h+dt,dt).tip());
                    if(abs(dt)<2)assertFalse(LanceClock.contact(n,h+dt,h,body.move(0,0,-s*2.8)));
                }
                var lance=LanceClock.thrust(n,h,0);
                double length=lance.wrist().distanceTo(lance.tip());
                for(int dt=-62;dt<=23;dt++){
                    var l=LanceClock.thrust(n,h+dt,dt);
                    assertEquals(length,l.wrist().distanceTo(l.tip()),.0001);
                }
            }
            for(int t=-p;t<p;t++){
                var a=LanceClock.ride(s,t);
                var b=LanceClock.ride(s,t+.25);
                assertTrue(hypot(a.x()-b.x(),a.z()-b.z())<.093);
            }
        }
        assertTrue(LanceClock.drop(2,-35)>.66);
        assertEquals(0,LanceClock.drop(2,-21));
        assertEquals(0,LanceClock.drop(0,-35));
    }
    @Test void blockingEarlyWorksOnlyAtTheFirstLion(){
        for(int i=0;i<3;i++){
            assertFalse(LionShield.parry(i,true,10,-.8));
            assertFalse(LionShield.parry(i,false,16,.8));
            assertTrue(LionShield.parry(i,true,12,.8));
            assertEquals(i==0,LionShield.parry(i,true,44,.8));
            assertEquals(i<2,LionShield.parry(i,true,28,.8));
        }
        for(int i=3;i<6;i++){
            assertFalse(LionShield.clean(i,1,0,true));
            assertFalse(LionShield.clean(i,.52,.2,false));
            assertFalse(LionShield.clean(i,3.1,0,false));
            assertFalse(LionShield.clean(i,1,1.3,false));
            assertEquals(i!=5,LionShield.clean(i,-1.45,0,false));
            assertEquals(i!=4,LionShield.clean(i,1.45,0,false));
        }
    }
    @Test void bothSmithsWaitForTheSeventhWitness(){
        for(int a=0;a<=63;a++){
            assertFalse(LionShield.asked(a));assertFalse(LionShield.active(a));
            assertEquals(a,LionShield.forge(a,true));assertEquals(a,LionShield.forge(a,false));
            assertEquals(a==63,LionShield.asked(LionShield.request(a)));
            for(int i=0;i<6;i++){
                int x=LionShield.record(a,i);
                assertTrue(LionShield.done(x,i));
                assertEquals(x,LionShield.record(x,i));
                assertEquals(Integer.bitCount(a)+(LionShield.done(a,i)?0:1),LionShield.count(x));
            }
        }
        int b=LionShield.forge(LionShield.request(63),true),r=LionShield.forge(b,false);
        assertTrue(LionShield.kin(b));assertFalse(LionShield.kin(r));
        assertTrue(LionShield.active(b));assertTrue(LionShield.active(r));
        assertEquals(b,LionShield.forge(r,true));
        assertEquals(6,LionShield.count(r));
    }
}
