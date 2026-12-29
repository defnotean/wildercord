package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

final class AudienceTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void everySavedRoleKeepsItsOriginalWireNumber(){
        Set<Integer> used=new HashSet<>();
        var actors=List.of(LoftFolk.ALL,PostFolk.ALL,RiverHand.ALL,WingMaker.ALL,WashDay.ALL,
            DockHand.ALL,RamHand.ALL,BellCrew.ALL,CourtGuest.ALL,RailWatch.ALL,RingRunner.ALL,ButtonFolk.ALL,WardFolk.ALL,GuildHand.ALL,GateCrew.ALL,Roundsman.ALL,MarketHand.ALL,StreetCook.people(),SunBearer.ALL,RelayHand.ALL,GateHours.ALL,BellFoundry.ALL,Outrider.ALL,SunTroupe.ALL,LanternFamily.ALL,PennyPlayer.ALL,YardHand.ALL,FogHand.ALL,ShoreFolk.ALL,Fishmonger.ALL,TiltFolk.ALL,FieldHand.ALL,CurioHands.ALL,RescueCrew.ALL,Visitors.ALL,WillowFolk.ALL,FeatherFolk.ALL,Teahouse.ALL,BenchHand.ALL,SillFolk.ALL);
        var keys=List.of("LoftLamp","PostOffice","RiverHand","WingMaker","WashDay","Wharf",
            "RamCourt","DivingBell","Audience","SplitRail","RingStreet","SixthButton","WardHouse","GuildBench","Kingfisher","RoundTrip","LastBasket","StreetKitchen","SunRoad","GateLetters","TowerDuty","Foundry","Muster","SunTroupe","LampFamily","PennyPlayer","YardHand","FogHand","ShoreFolk","Fishmonger","TiltFolk","FieldHand","FerryGlove","FirstBell","Turnkey","SilkRiver","FeatherFair","EightLadles","TradeWalk","MarketWindow");
        int[] base={0,2048,4096,6144,7168,7680,8064,8128,8096,8032,1536,1280,1792,256,1248,2368,4000,5440,6080,6128,6992,7088,7136,6912,6936,6240,6432,6688,6736,6752,6784,6816,6880,6896,6904,8000,7968,7936,4352,4800};
        assertEquals(base.length,ProcessionKind.values().length);
        for(int k=0;k<base.length;k++){
            assertNull(ProcessionKind.decode(base[k]));
            for(Procession f:actors.get(k)){
                var kind=ProcessionKind.of(f);
                int id=ProcessionKind.encode(f);
                assertEquals(keys.get(k),kind.key);
                assertEquals(base[k]+f.id(),id);
                assertTrue(used.add(id));
                assertSame(f,ProcessionKind.decode(id));
                assertSame(f,ProcessionKind.decode(id|8192));
            }
        }
        assertNull(ProcessionKind.decode(8127));
        assertNull(ProcessionKind.decode(8191));
    }

    private static void clear(int x,int y,int z){
        var b=OathholdGreatHall.plan().at(x,y,z);
        if(b==null)b=SovereignSteps.plan().at(x,16+y,z);
        if(b!=null && !b.isAir())fail("Passage blocked at "+x+","+y+","+z+" by "+b);
    }

    @Test void thirtyDifferentPeopleCanMoveBetweenTheTablesAndUpTheSteps(){
        var roster=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        assertEquals(30,CourtGuest.ALL.size());
        for(var f:CourtGuest.ALL){
            assertTrue(names.add(f.name()));
            assertTrue(names.add(f.greeting()));
            var p=f.post();
            assertEquals(1,roster.stream().filter(b->p.lx()==b.lx() && p.lz()==b.lz() && p.ly()==b.ly()).count());
            assertSame(f,CourtGuest.get(f.id()));
            assertSame(f,CourtGuest.read(f.id(),p.archetype()));
            assertNull(CourtGuest.read(f.id(),null));
            assertSame(f,CourtGuest.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertNull(CourtGuest.at(p.lx(),p.ly()+1,p.lz(),p.archetype()));
            boolean from=false,to=false;
            long begin=3_110_306_099L;
            for(long tick=begin;tick<begin+660;tick++){
                var q=f.step(tick);
                from|=q.work()<.01;
                to|=q.work()>.98;
                assertTrue(q.work()>=0 && q.work()<=1 && Double.isFinite(q.yaw()));
                assertTrue(hypot(q.dx(),q.dz())+.55<p.tether(),f.name());
                var next=f.step(tick+1);
                double stride=hypot(q.dx()-next.dx(),q.dz()-next.dz());
                if(stride>.148)fail("unreachable step "+f.name()+" "+stride);
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int x=p.lx()+(int)round(q.dx()+i*.349),z=p.lz()+(int)round(q.dz()+j*.349);
                    assertTrue(abs(x)>=5);
                    clear(x,1,z);
                    clear(x,2,z);
                }
            }
            assertTrue(from && to,f.name());
        }
    }

    @Test void theSixLacqueredDesksSitInsideTheOldTableFootprint(){
        var hall=OathholdGreatHall.plan();
        var stations=new HashSet<String>();
        assertEquals(6,AudienceHall.TABLES);
        for(int n=0;n<AudienceHall.TABLES;n++){
            int x=AudienceHall.tableX(n),z=AudienceHall.tableZ(n);
            assertTrue(stations.add(x+","+z));
            assertTrue(hall.at(x,1,z).is(Blocks.GILDED_BLACKSTONE));
            for(int d:new int[]{-1,1}){
                assertTrue(hall.at(x,2,z+5*d).is(Blocks.GOLD_BLOCK));
                assertTrue(hall.at(x,3,z+5*d).is(Blocks.LANTERN));
                for(int y=2;y<=5;y++)assertTrue(hall.at(x,y,z+2*d).is(Blocks.DARK_OAK_FENCE));
                for(int a=-4;a<=4;a+=2)assertTrue(hall.at(x+d,2,z+a).is(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE));
            }
        }
    }

    @Test void travellersHaveRoomForEachOtherAndTheProcessionalAisle(){
        for(var r:Petition.ALL){
            assertTrue(OathholdGreatHall.plan().at(AudienceHall.desk(r),1,r.z).is(Blocks.GILDED_BLACKSTONE));
            assertEquals(r,CourtGuest.get(r.number(true)).hearing());
            assertEquals(r,CourtGuest.get(r.number(false)).hearing());
            for(int i=0;i<2;i++)assertEquals(r,Petition.forSchool(r.road.tokens.get(i).id));
        }
        for(int z=-53;z>=-109;z--)for(int x=-4;x<=4;x++)for(int y=1;y<=3;y++)clear(x,y,z);
        for(int t=0;t<2400;t+=2){
            for(var a:CourtGuest.ALL){
                var h=a.post();
                var q=a.step(t);
                for(var b:CourtGuest.ALL){
                    var k=b.post();
                    if(a.id()<=b.id() || abs(h.lz()-k.lz())>17 || a.side()!=b.side())continue;
                    var w=b.step(t);
                    if(hypot(h.lx()+q.dx()-k.lx()-w.dx(),h.lz()+q.dz()-k.lz()-w.dz())<.95)
                        fail(a.name()+" cut across "+b.name()+" at "+t);
                }
            }
        }
    }
}
