package dev.wildercord.world.sites.oathhold;

import java.util.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.PilotBook.*;
import static java.lang.Math.*;

class SevenWharvesTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void sunAndRiverHaveAnOpenRunFromTheKiteLoft(){
        var plan=SevenWharves.PLAN;
        for(int x=915;x<=933;x++)for(int y=2;y<=22;y++){
            var b=plan.at(x,y,217);
            assertTrue(b==null || b.isAir(),x+" "+y+" "+b);
        }
        assertTrue(plan.at(932,10,219).is(Blocks.SMOOTH_QUARTZ));
    }
    @Test void clearDecksAndWorkingCranes(){
        var key=new HashSet<BlockPos>();
        var sites=new HashSet<String>();
        var ids=new HashSet<Integer>();
        var plan=SevenWharves.PLAN;
        for(var a:Manifest.ALL){
            var k=a.key();
            assertTrue(key.add(k));
            assertTrue(sites.add(a.lair));
            assertTrue(ids.add(a.proof.slot));
            assertEquals(a.ordinal(),Manifest.ALL.indexOf(a));
            assertSame(a,Manifest.nearby(a.x,k.getZ()));
            assertTrue(plan.at(a.x,2,k.getZ()).is(Blocks.GLAZED_TERRACOTTA.lime()));
            assertTrue(plan.at(a.x,1,k.getZ()).is(Blocks.GOLD_BLOCK));
            assertTrue(plan.at(a.x,8,k.getZ()-a.side).is(Blocks.OCHRE_FROGLIGHT));
            assertTrue(plan.at(a.x,10,a.pier+a.side*12).is(Blocks.OCHRE_FROGLIGHT));
            assertTrue(a.proof.slot>=0 && a.proof.slot<7);
            for(int u=-12;u<13;u++)for(int v=8;v<=17;v++)for(int y=0;y<=4;y++){
                var b=plan.at(a.x+u,y,a.pier+a.side*v);
                assertTrue(b==null || b.isAir());
            }
        }
        for(int r:new int[]{-120,0,120})for(int x=557;x<711;x++){
            for(int u=-2;u<=2;u++)for(int y=2;y<=5;y++){
                var b=plan.at(x,y,r+u);
                assertTrue(b==null || b.isAir(),x+" "+y+" "+(r+u));
            }
        }
        for(int anchor:new int[]{729,798,879})for(int x=anchor-5;x<=anchor+5;x++)
            for(int z=-7;z<=7;z++)for(int y=-2;y<4;y++)assertNull(plan.at(x,y,z));
        assertEquals(7,sites.size());
    }
    @Test void peopleAndTheGoodsInTheirHands(){
        var labels=new HashSet<String>();
        var voices=new HashSet<String>();
        for(var r:LoftFolk.ALL)labels.add(r.name());
        for(var r:PostFolk.ALL)labels.add(r.name());
        for(var r:RiverHand.ALL)labels.add(r.name());
        for(var r:WingMaker.ALL)labels.add(r.name());
        for(var r:WashDay.ALL)labels.add(r.name());
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        var ships=EnumSet.noneOf(Manifest.class);
        assertEquals(174,DockHand.ALL.size());
        for(var f:DockHand.ALL){
            var p=f.post();
            assertSame(f,DockHand.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,DockHand.read(f.id(),p.archetype()));
            assertNull(DockHand.at(p.lx(),p.ly()+2,p.lz(),p.archetype()));
            assertTrue(census.contains(p));
            assertEquals(1,census.stream().filter(u->p.lx()==u.lx() && p.ly()==u.ly() && p.lz()==u.lz()).count());
            assertTrue(labels.add(f.name()),f.name());ships.add(f.vessel());
            int m=0;
            for(int j=0;j<4;j++)for(int a:new int[]{0,127,32767}){
                var line=WharfVoice.words(f,a,a==0?0:127,j);
                assertFalse(line.words().getString().isBlank());
                voices.add(line.words().getString());
            }
            for(int i=0;i<f.period();i+=4){
                var q=f.step(i);
                assertTrue(hypot(q.dx(),q.dz())<p.tether());
                if(q.work()>.964)m++;
                for(int k=-1;k<=1;k++)for(int j=-1;j<=1;j++){
                    int x=(int)floor(.5+p.lx()+q.dx()+k*.317);
                    int z=(int)floor(.5+p.lz()+q.dz()+j*.317);
                    for(int y=p.ly();y<=p.ly()+1;y++){
                        var b=SevenWharves.PLAN.at(x,y,z);
                        var c=HarborPiers.PLAN.at(x,y,z);
                        if(b!=null && !b.isAir() || c!=null && !c.isAir())
                            fail(f+" at "+x+" "+y+" "+z+" "+b+" "+c);
                    }
                }
            }
            assertTrue(m>7);
        }
        assertEquals(7,ships.size());
        assertTrue(voices.size()>51,"heard "+voices.size());
    }
    @Test void workersFaceAColleagueFromAnotherTrade(){
        int pairs=0;
        for(var a:DockHand.ALL){
            if(a.side()!=1 || Math.abs(a.post().lz())>123)continue;
            for(var b:DockHand.ALL){
                if(a.post().lx()==b.post().lx() && a.post().lz()==b.post().lz()+6){
                    assertNotEquals(a.job(),b.job());
                    assertNotEquals(a.post().archetype(),b.post().archetype(),a.toString());
                    pairs++;
                }
            }
        }
        assertTrue(pairs>35);
        var old=DockHand.at(608,2,3,OathholdCitizenRules.Archetype.CARPENTER_MASON);
        assertNotNull(old);
        assertSame(old,DockHand.read(old.id(),OathholdCitizenRules.Archetype.SCHOLAR_SCRIBE));
        for(var a:Manifest.ALL){
            var role=DockHand.at(a==Manifest.TENDER?669:a.x-6,2,a.pier+3*a.side,OathholdCitizenRules.Archetype.CARPENTER_MASON);
            assertNotNull(role,a.name());
            assertEquals(DockHand.Job.WINCH,role.job());
        }
    }
    @Test void oneLoadOneShareEvenForReturningVisitors(){
        int n=0;
        var items=new HashSet<Object>();
        for(var a:Manifest.ALL){
            long t=512;
            while(!a.onTime(t))t++;
            int ready=0;
            for(long v=t;v<t+a.period();v++){
                if(a.green(v)){
                    assertTrue(a.onTime(v+5));
                    ready++;
                }else if(!a.onTime(v))assertEquals(n,next(n,a,127,v,-1));
            }
            assertTrue(ready>=31 && ready<51);
            assertTrue(items.add(fee(a).item()) && fee(a).count()>0);
            int s=next(n,a,127,t,-1L);
            assertTrue(a.sent(s) && !a.paid(s));
            long start=t<<3|a.ordinal();
            assertEquals(0,passed(a,start,t));
            assertEquals(s,next(s,a,127,t+37,start));
            assertEquals(s,next(s,a,127^a.proof.bit,t+48,start));
            int paid=next(s,a,a.proof.bit,t+38,start);
            assertTrue(a.paid(paid));
            for(int i=0;i<50;i++)assertEquals(paid,next(paid,a,127,t+60+i,start));
            assertEquals(complete(n)+1,complete(paid));
            n=paid;
        }
        assertEquals(0x7f7f,n);
    }
    @Test void atSeaOnlyTheOwnersDayAndSettledBoatsCount(){
        long tab=0;
        for(int c=0;c<7;c++){
            int n=(1<<c)-1;
            assertEquals(0,turns(127,tab,468));
            int record=n|(n<<8);
            assertEquals(c,turns(record,tab,468+c));
            for(int i=0;i<c;i++){
                assertEquals(c-i,turns(record,tab,468+c));
                tab=debit(tab,468+c);
            }
            assertEquals(0,turns(record,tab,468+c));
            assertEquals(c,turns(record,tab,469+c));
        }
        assertEquals(Integer.MAX_VALUE,turns(0x7f7f,tab,474));
    }
}
