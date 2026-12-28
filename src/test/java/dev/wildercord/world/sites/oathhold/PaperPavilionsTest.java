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

class PaperPavilionsTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void twoCourtsSixteenArtisansAndTwoClearLandings(){
        var road=Boulevards.plan(GateRoad.NORTH);
        for(int side:new int[]{-1,1}){
            assertTrue(road.at(41*side,1,-268).is(PaperPavilions.STAR));
            for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)for(int y=2;y<8;y++){
                assertNull(road.at(41*side+x,y,-268+z));
            }
            for(int k=-7;k<=7;k++)for(int h=2;h<=4;h++)assertNull(road.at(46*side,h,-268+k));
            for(int j=-1;j<=1;j++)for(int k=-2;k<=2;k++)for(int h=8;h<=17;h++)
                assertNull(road.at(41*side+j,h,-268+k),"the paper needs open sky");
            for(int t:new int[]{-1,1}){
                assertNotNull(road.at(36*side,3,-268+t*9));
                for(int h=9;h<15;h++)for(int j=9;j<=16;j++)
                    assertNull(road.at(41*side,h,-268+t*j),"the eaves must be visible from the lane");
            }
        }
        var homes=new HashSet<BlockPos>();
        var names=new HashSet<String>();
        var roll=OathholdPopulation.sampleAllPlannedCitizens();
        for(var f:LanternFamily.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            assertTrue(homes.add(new BlockPos(p.lx(),p.ly(),p.lz())));
            assertEquals(1,roll.stream().filter(a->p.lx()==a.lx() && p.ly()==a.ly() && p.lz()==a.lz()).count());
            assertSame(f,LanternFamily.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,LanternFamily.read(f.id(),p.archetype()));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
        }
        assertEquals(16,homes.size());
        var cast=LanternFamily.ALL;
        var seen=new HashSet<BlockPos>();
        var u=new double[17];var v=new double[17];
        double min=999,fastest=0;
        String here="",there="";
        for(int t=-1;t<LanternFamily.LOOP;t++){
            for(var f:cast){
                var a=f.step(t);var p=f.post();
                double x=p.lx()+a.dx(),z=p.lz()+a.dz();
                double speed=hypot(x-u[f.id()],z-v[f.id()]);
                if(t>=0 && speed>fastest){fastest=speed;there=f.name()+" at "+t;}
                u[f.id()]=x;v[f.id()]=z;
                for(int j=1;j<f.id();j++){
                    double gap=hypot(x-u[j],z-v[j]);
                    if(gap<min){min=gap;here=f.name()+" and "+LanternFamily.get(j).name()+" at "+t;}
                }
                for(int b=-1;b<=1;b+=2)for(int c=-1;c<=1;c+=2){
                    int i=(int)floor(x+.5+.369*b),k=(int)floor(z+.5+.369*c);
                    var square=new BlockPos(i,1,k);
                    if(!seen.add(square))continue;
                    assertNotNull(road.at(i,1,k),square.toString());
                    for(int y=2;y<=3;y++)assertNull(road.at(i,y,k),square.toString());
                }
            }
            for(int i=1;i<=16;i++)assertFalse(abs(abs(u[i])-41)<1.55 && abs(v[i]+268)<1.55,"landing "+i);
        }
        System.out.println("CRANE tightest "+here+" "+min+" fastest "+there+" "+fastest);
        assertTrue(min>.94,here+" "+min);
        assertTrue(fastest<.148,there+" "+fastest);
    }
}
