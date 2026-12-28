package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import net.minecraft.world.level.block.Blocks;
import java.util.List;
import static java.lang.Math.*;

class TurnkeyTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void sevenTravellersCanPassOneAnotherAndTheCart(){
        var persons=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new java.util.HashSet<String>();
        for(var f:Visitors.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            assertSame(f,Visitors.get(f.id()));
            assertSame(f,Visitors.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,Visitors.read(f.id(),p.archetype()));
            assertTrue(persons.contains(p));
            assertEquals(1,persons.stream().filter(b->p.lx()==b.lx() && p.lz()==b.lz() && p.ly()==b.ly()).count());
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
            var plan=switch(f.address()){case 0->Turnkey.LODGE;case 1->Turnkey.BOAT;default->Turnkey.PAPER;};
            for(int t=0;t<460;t++){
                var a=f.step(t);var b=f.step(t+1);
                assertTrue(hypot(b.dx()-a.dx(),b.dz()-a.dz())<.151,f.name()+" "+t);
                double x=p.lx()+a.dx(),z=p.lz()+a.dz();
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int u=(int)round(x+.362*i),v=(int)round(z+.362*j);
                    for(int k=p.ly();k<=p.ly()+1;k++){
                        var state=plan.at(u,k,v);
                        assertTrue(state==null || state.isAir(),f.name()+" at "+u+","+v);
                    }
                }
                for(var g:Visitors.ALL){
                    if(g==f || g.address()!=f.address())continue;
                    var other=g.step(t);
                    double dx=x-g.post().lx()-other.dx(),dz=z-g.post().lz()-other.dz();
                    double gap=hypot(dx,dz);
                    assertTrue(gap>.891,f.name()+" near "+g.name()+" "+t+" gap "+gap);
                    if(f.job()==Visitors.Job.TRUNK){
                        double yaw=toRadians(a.yaw());
                        assertTrue(hypot(dx-.932*sin(yaw),dz+.932*cos(yaw))>1.03,"cart near "+g.name()+" "+t);
                    }
                }
            }
        }
        assertEquals(7,names.size());
    }
    @Test void aSecondEntranceAndTwoPlacesToSleep(){
        var p=Turnkey.LODGE;
        var r=p.bounds();
        assertTrue(r[0]>=-280 && r[2]<=-273 && r[1]>=263 && r[3]<=277);
        assertTrue(p.at(-280,6,270).is(Turnkey.KEY));
        for(int z=270;z<=271;z++)assertTrue(p.at(-275,7,z).is(net.minecraft.world.level.block.Blocks.BARREL));
        assertTrue(p.at(-275,8,271).is(net.minecraft.world.level.block.Blocks.LANTERN));
        for(int s:new int[]{-1,1})assertTrue(p.at(-276,2,270+2*s).is(Turnkey.KEY));
        for(int x=-280;x<=-273;x++)for(int z=269;z<=271;z++){
            for(int y=1;y<=3;y++){
                var b=p.at(x,y,z);
                if(x==-276)assertNotNull(b);
                assertTrue(b==null || b.isAir(),x+","+y+","+z);
            }
        }
        for(int x=-275;x<=-274;x++)for(int z:new int[]{269,272})for(int y=6;y<=9;y++)
            assertNull(p.at(x,y,z));
    }
    @Test void guestBookWorksFromEitherEnd(){
        var empty=dev.wildercord.folk.VisitorBook.EMPTY;
        for(int i:new int[]{1,7}){
            var guest=Visitors.get(i);
            var other=Visitors.get(8-i);
            var start=LuggageVoice.scene(guest,0,empty);
            assertEquals(2,start.menu().size());
            assertEquals(0,start.remember());
            var heard=LuggageVoice.scene(other,1,empty);
            var book=empty.with("turnkey/"+other.id(),heard.remember());
            var returned=LuggageVoice.scene(guest,0,book);
            assertEquals(3,returned.menu().size());
            assertEquals(3,returned.menu().get(2).next());
            assertEquals(3,LuggageVoice.scene(guest,3,book).remember());
            assertEquals(1,LuggageVoice.scene(other,0,book).remember());
            assertEquals(2,LuggageVoice.scene(guest,0,empty).menu().size());
        }
    }
    @Test void theExhibitionKeepsTheSailAndItsThreeLecterns(){
        var p=Turnkey.BOAT;
        for(int s:new int[]{-1,1})assertTrue(p.at(346+s*2,3,-29).is(Turnkey.KEY));
        for(int x=344;x<=348;x++)for(int y=6;y<=9;y++)assertNull(p.at(x,y,-29));
        for(int z=-35;z<=-21;z++){
            for(int x:new int[]{343,349,350})for(int y=2;y<=4;y++)assertNull(p.at(x,y,z));
        }
        var q=Turnkey.PAPER;
        for(int z:new int[]{-453,-448})assertTrue(q.at(-34,5,z).is(Turnkey.KEY));
        for(int x=-34;x<=-25;x++)for(int z=-454;z<=-443;z++)
            for(int y=2;y<=4;y++)assertNull(q.at(x,y,z));
    }
}
