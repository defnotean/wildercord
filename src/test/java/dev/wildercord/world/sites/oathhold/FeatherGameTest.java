package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FeatherGameTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void bothFamiliesHaveAClearFloor(){
        var road=Boulevards.plan(GateRoad.SOUTH);
        for(int side:new int[]{-1,1})for(int z:new int[]{266,268,270})
            assertTrue(road.at(44*side,1,z).is(CHISELED_COPPER.waxed().unaffected()));
        var homes=new HashSet<BlockPos>();
        var names=new HashSet<String>();
        var roll=OathholdPopulation.sampleAllPlannedCitizens();
        for(var f:SunTroupe.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            assertTrue(homes.add(new BlockPos(p.lx(),p.ly(),p.lz())));
            assertEquals(1,roll.stream().filter(a->p.lx()==a.lx() && p.ly()==a.ly() && p.lz()==a.lz()).count());
            assertSame(f,SunTroupe.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,SunTroupe.read(f.id(),p.archetype()));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
        }
        assertEquals(12,homes.size());
        var cast=SunTroupe.ALL;
        var seen=new HashSet<BlockPos>();
        var u=new double[13];var v=new double[13];
        double min=999,fastest=0;
        String here="",there="";
        // lcm of the dance and the eight turns of the shuttle.
        for(int t=-1;t<14208;t++){
            for(var f:cast){
                var a=f.step(t);var p=f.post();
                double x=p.lx()+a.dx(),z=p.lz()+a.dz();
                double speed=hypot(x-u[f.id()],z-v[f.id()]);
                if(t>=0 && speed>fastest){fastest=speed;there=f.name()+" at "+t;}
                u[f.id()]=x;v[f.id()]=z;
                for(int j=1;j<f.id();j++){
                    double gap=hypot(x-u[j],z-v[j]);
                    if(gap<min){min=gap;here=f.name()+" and "+SunTroupe.get(j).name()+" at "+t;}
                }
                for(int b=-1;b<=1;b+=2)for(int c=-1;c<=1;c+=2){
                    int i=(int)floor(x+.5+.369*b),k=(int)floor(z+.5+.369*c);
                    var square=new BlockPos(i,1,k);
                    if(!seen.add(square))continue;
                    assertNotNull(road.at(i,1,k),square.toString());
                    for(int y=2;y<=3;y++)assertNull(road.at(i,y,k),square.toString());
                }
            }
            assertEquals(1.704,hypot(u[7]-u[8],v[7]-v[8]),.0001);
        }
        System.out.println("TROUPE tightest "+here+" "+min+" fastest "+there+" "+fastest);
        assertTrue(min>.82,here+" "+min);
        assertTrue(fastest<.148,there+" "+fastest);
    }

    @Test void medalsArePerGameAndEveryMissLeavesEnoughTimeToReset(){
        int flags=0;
        for(boolean west:new boolean[]{false,true}){
            assertEquals(flags,FestivalStage.prizes(flags,west,FestivalStage.needed(west)-1));
            int reward=FestivalStage.prizes(flags,west,FestivalStage.needed(west));
            assertEquals(1,Integer.bitCount(reward^flags));
            for(int j=-11;j<=9342;j++){
                var c=FestivalStage.next(west,j);
                assertTrue(c.time()>=j);
                var a=FestivalStage.next(west,c.time()+1);
                assertEquals((c.index()+1)%FestivalStage.rounds(west),a.index());
                assertTrue(a.time()-c.time()>FestivalStage.EARLY+FestivalStage.LATE);
                assertTrue(c.inTime(c.time()));
                assertFalse(c.inTime(a.time()));
                var at=FestivalStage.copper(west,c.row());
                assertEquals(west?-1:1,FestivalStage.lane(at));
                assertEquals(0,FestivalStage.lane(at.north()));
                assertEquals(0,FestivalStage.lane(at.below()));
            }
            flags=FestivalStage.prizes(reward,west,FestivalStage.rounds(west));
            assertEquals(1,Integer.bitCount(flags^reward));
            assertEquals(flags,FestivalStage.prizes(flags,west,FestivalStage.rounds(west)));
        }
        assertTrue(FeatherGame.atFeet(.35,0,-.475));
        assertFalse(FeatherGame.atFeet(0,0,1));
        assertFalse(FeatherGame.atFeet(0,1,0));
        assertTrue(FestivalStage.complete(flags));
        assertTrue(FestivalStage.gold(flags));
    }
    @Test void twelveVoicesWhoRemember(){
        var calls=new HashSet<String>();
        var stories=new HashSet<String>();
        for(var f:SunTroupe.ALL){
            var book=dev.wildercord.folk.VisitorBook.EMPTY;
            assertTrue(calls.add(FeatherVoice.call(f)));
            var first=FeatherVoice.words(f,0,book,0);
            var past=FeatherVoice.words(f,first.menu().getFirst().next(),book,0);
            assertTrue(stories.add(past.words().getString()));
            assertEquals(1,past.remember());
            book=book.with(FeatherVoice.key(f),1);
            var full=FeatherVoice.words(f,0,book,FestivalStage.GAME|FestivalStage.LION);
            assertEquals(f.inside()?5:3,full.menu().size());
            var last=FeatherVoice.words(f,full.menu().getFirst().next(),book,3);
            assertTrue(stories.add(last.words().getString()));
            assertEquals(2,last.remember());
        }
    }

    @Test void footToFootToDrum(){
        var old=FeatherPass.at(-.125).position();
        for(int e=0;e<FeatherPass.LENGTH*8;e++){
            double t=e/8.;
            var a=FeatherPass.at(t);
            var p=a.position();
            assertTrue(p.y>=2.1 && p.y<6.51);
            assertTrue(old.distanceTo(p)<.15,"jump in trajectory at "+t);
            assertTrue(a.velocity().length()<.849);
            old=p;
            if(a.tick()!=0)continue;
            int n=FeatherPass.round(t);
            if(FeatherPass.phase(t)==FeatherPass.touch(n)){
                assertEquals(FeatherPass.mark(n),p);
            }else{
                int side=FeatherPass.phase(t)==0?1-FeatherPass.receiver(n):FeatherPass.receiver(n);
                assertEquals(FeatherPass.shoe(side,n),p);
                assertEquals(1.,FeatherPass.kick(side,t),.0001);
                assertEquals(n,FeatherPass.step(side,t));
            }
        }
    }
}
