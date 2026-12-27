package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.HotRolls.*;
import static dev.wildercord.world.sites.oathhold.RedRam.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

final class RedRamTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void theDoughRisesOnceEachRoundAndOnlyTheNextBoardWorks(){
        int n=0;
        for(int i=0;i<4;i++){
            int raised=0;
            for(long t=900_000_005L;t<900_000_077L;t++){
                boolean open=ready(i,t);
                if(open)raised++;
                for(int j=-1;j<=4;j++)assertEquals(open && j==i?n+1:n,cook(n,j,t));
            }
            assertEquals(i==0?72:32,raised);
            for(var f:RamHand.ALL){
                assertEquals(n,serve(n,f));
                assertEquals(n,settle(n,f));
            }
            assertFalse(hint(n).isBlank());
            n=cook(n,i,72-31*i);
        }
        assertEquals(4,n);
        assertEquals(n,cook(n,0,0));
        assertEquals(0,rest(1,-1));
        assertEquals(0,rest(201,791));
        assertEquals(1199,rest(1202,1201));
        assertEquals(0,rest(1400,200));
    }

    @Test void everyGuestPairHasTwoDifferentMemoriesAndOneTray(){
        var endings=new HashSet<Integer>();
        for(int picks=0;picks<16;picks++){
            int n=4;
            var route=MarinerRoute.TABLE;
            assertEquals(13,route.suggest(1L<<32));
            assertEquals(14,route.suggest(4098L<<32));
            assertEquals(pad(1,2),route.stop(14,4098L<<32).local());
            for(int i:new int[]{2,1,3,0}){
                int id=9+2*i+(picks>>>i&1);
                var f=RamHand.get(id);
                assertEquals(4,RamVoice.words(f,n,0).menu().getFirst().next());
                int before=n;
                n=serve(n,f);
                assertEquals(eaten(before)+4,eaten(n));
                assertEquals(id,chosen(n,i));
                assertTrue(route.stop(15+i,(long)n<<32).done());
                int target=route.suggest((long)n<<32);
                assertTrue(paid(n)?target==19:target>=15 && target<19 && !served(n,target-15));
                assertEquals(n,serve(n,RamHand.get(id%2==0?id-1:id+1)));
                assertEquals(n,serve(n,f));
                assertNotEquals(4,RamVoice.words(f,n,0).menu().getFirst().next());
                for(var h:RamHand.ALL){
                    if(!paid(n) || h.id()!=5)assertEquals(n,settle(n,h));
                }
                assertFalse(hint(n).isBlank());
                assertFalse(taught(n));
            }
            assertTrue(paid(n));
            assertEquals(16,eaten(n));
            n=settle(n,RamHand.get(5));
            assertTrue(taught(n));
            assertTrue(endings.add(n));
            assertEquals(n,settle(n,RamHand.get(5)));
            for(int i=0;i<4;i++)assertEquals(9+2*i+(picks>>>i&1),chosen(n,i));
            for(var f:RamHand.ALL){
                for(int r=0;r<=5;r++){
                    var word=RamVoice.words(f,n,r);
                    assertFalse(word.words().getString().isBlank());
                    assertTrue(word.menu().size()<=6);
                }
            }
        }
        assertEquals(16,endings.size());
    }

    static void tile(int x,int y,int z,Block expected){
        var b=RedRam.PLAN.at(x,y,z);
        assertNotNull(b,()->x+" "+y+" "+z+" missing");
        assertTrue(b.is(expected),()->x+" "+y+" "+z+" "+b);
    }
    static void clear(int x,int y,int z){
        var b=RedRam.PLAN.at(x,y,z);
        assertTrue(b==null || b.isAir(),()->x+" "+y+" "+z+" "+b);
    }

    @Test void everyCrossingAndTouchPointSurvivesTheUpperDeck(){
        assertArrayEquals(new int[]{-108,-98,-45,-47},RedRam.PLAN.bounds());
        for(int x=-108;x<=-45;x++)for(int z=-98;z<=-47;z++){
            var floor=RedRam.PLAN.at(x,0,z);
            if(floor==null)continue;
            assertTrue(floor.isSolidRender() || floor.is(GILDED_BLACKSTONE));
        }
        for(int x=X-4;x<=X+4;x++)for(int z=-66;z<=-47;z++)
            for(int h=1;h<=5;h++)clear(x,h,z);
        for(int x=-100;x<=-45;x++)for(int z=-62;z<=-61;z++){
            if(Math.abs(Math.abs(x-X)-20)<=4)continue;
            for(int h=1;h<=3;h++)clear(x,h,z);
        }
        for(int x=-99;x<=-97;x++)for(int z=-97;z<=-64;z++)
            for(int h=1;h<=3;h++)clear(x,h,z);
        for(int s:new int[]{-1,1}){
            for(int i=0;i<4;i++){
                var q=pad(s,i);
                tile(q.getX(),0,q.getZ(),GILDED_BLACKSTONE);
                tile(q.getX(),1,q.getZ(),board(i));
                for(int y=1;y<=3;y++)clear(q.getX(),y,q.getZ()+2);
            }
            tile(X+s*3,20,Z+5,DIAMOND_BLOCK);
            tile(X+s*13,19,Z+5,GOLD_BLOCK);
            tile(X+s*4,20,Z+5,SEA_LANTERN);
            for(int u=10;u<=12;u++)for(int z=-3;z<=7;z++){
                clear(X+s*u,19,Z+z);
                clear(X+s*u,18,Z+z);
            }
        }
        for(int i=0;i<4;i++)tile(-106,3,RamHand.bay(i),OCHRE_FROGLIGHT);
        tile(X,20,Z-5,GOLD_BLOCK);
    }

    @Test void allSixteenPeopleHaveAnUnobstructedJobAndAUniqueIdentity(){
        Set<String> lines=new HashSet<>();
        Set<BlockPos> addresses=new HashSet<>();
        var posts=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(16,RamHand.ALL.size());
        assertTrue(DockHand.ALL.size()<384 && RamHand.ALL.size()<64);
        for(var f:RamHand.ALL){
            var p=f.post();
            assertSame(f,RamHand.get(f.id()));
            assertSame(f,RamHand.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,RamHand.read(f.id(),p.archetype()));
            assertNull(RamHand.read(f.id(),null));
            assertTrue(lines.add(f.name()) && lines.add(f.memory()) && lines.add(f.reply()));
            assertEquals(1,posts.stream().filter(q->q.lx()==p.lx() && q.ly()==17 && q.lz()==p.lz()).count());
            assertTrue(addresses.add(new BlockPos(p.lx(),17,p.lz())));
            boolean arrived=false;
            for(int t=0;t<520;t++){
                var q=f.step(t);
                if(Math.hypot(q.dx()-f.dx(),q.dz()-f.dz())<.1)arrived=true;
                assertTrue(Math.hypot(q.dx(),q.dz())<p.tether());
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int x=p.lx()+(int)Math.round(q.dx()+.306*i);
                    int z=p.lz()+(int)Math.round(q.dz()+.306*j);
                    clear(x,1,z);clear(x,2,z);
                }
            }
            assertTrue(arrived);
        }
        for(var p:posts)if(p.ly()==17){
            clear(p.lx(),1,p.lz());clear(p.lx(),2,p.lz());
        }
    }
}
