package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StairBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.core.Direction.NORTH;
import static dev.wildercord.world.sites.oathhold.KingfisherGate.*;
import static org.junit.jupiter.api.Assertions.*;

class KingfisherGateTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static void clear(int x,int y,int z){
        var b=PLAN.at(x,y,z);
        if(b==null || b.isAir())fail("no support "+x+","+y+","+z);
        for(int j=1;j<=2;j++){
            var above=PLAN.at(x,y+j,z);
            if(above!=null && !above.isAir())fail("blocked "+x+","+y+","+z+" by "+above);
        }
    }
    @Test void acrossAndUp(){
        assertArrayEquals(new int[]{-10,-18,10,20},PLAN.bounds());
        for(int v=-15;v<=-11;v++)for(int u=-10;u<=10;u++)clear(u,0,v);
        for(int u=-3;u<=3;u++)for(int v=-14;v<=19;v++)clear(u,0,v);
        for(int s:new int[]{-1,1}){
            for(int j=6;j<=8;j++){
                clear(s*j,0,17);
                for(int i=0;i<=8;i++){
                    clear(s*j,1+i,16-i);
                    assertEquals(NORTH,PLAN.at(s*j,1+i,16-i).getValue(StairBlock.FACING));
                }
                clear(s*j,9,7);
            }
            for(int v=-6;v<=5;v++)clear(3*s,9,v);
            for(int j=0;j<=8;j++)clear(s*j,9,6);
        }
        for(int x=-2;x<=4;x++){
            clear(x,1,20);
            assertEquals(NORTH.getOpposite(),PLAN.at(x,1,20).getValue(StairBlock.FACING));
        }
        clear(-4,0,3);
        clear(4,9,1);
    }
    @Test void twelveStoriesFromTheSoupBoat(){
        var names=new java.util.HashSet<>();
        var roll=new java.util.HashSet<>(OathholdPopulation.sampleAllPlannedCitizens());
        for(var f:GateCrew.ALL){
            var p=f.post();
            assertSame(f,GateCrew.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,f.mate().mate());
            assertTrue(names.add(f.name()));
            assertTrue(roll.contains(p));
            assertSame(f,GateCrew.read(f.id(),p.archetype()));
            int moving=0,talking=0;
            for(int i=0;i<2*f.period();i++){
                var q=f.step(i);
                double x=p.lx()-X+q.dx(),z=p.lz()-Z+q.dz();
                if(Math.hypot(q.dx(),q.dz())>1)moving++;
                if(f.speaking(i)){
                    assertFalse(f.mate().speaking(i));
                    talking++;
                }
                for(int u=(int)Math.floor(x+.191);u<=(int)Math.floor(x+.809);u++)
                    for(int v=(int)Math.floor(z+.191);v<=(int)Math.floor(z+.809);v++){
                        clear(u,p.ly()-1,v);
                        if(p.ly()==1 && u==-4 && v==3 || p.ly()==10 && u==4 && v==1)fail("reading desk "+f);
                    }
            }
            assertTrue(talking>53 && moving>80,f.title()+" active "+moving+" speaking "+talking);
        }
        assertEquals(12,names.size());
    }
    @Test void noFloatingTimber(){
        ShipyardTest.together("Kingfisher Gate",PLAN);
    }
    @Test void separateFromTheOriginalDocks(){
        for(int v=-18;v<=19;v++)for(int u=-10;u<=10;u++){
            assertNull(HerringHall.PLAN.at(X+u,0,Z+v));
            assertNull(NetHouses.PLAN.at(X+u,0,Z+v));
        }
    }
}
