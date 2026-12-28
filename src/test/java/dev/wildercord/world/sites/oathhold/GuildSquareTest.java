package dev.wildercord.world.sites.oathhold;

import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuildSquareTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void separationAndAddresses(){
        var names=new HashSet<String>();
        var kinds=new HashSet<GuildSquare.Trade>();
        var variations=new HashSet<String>();
        assertEquals(157,GuildSquare.ALL.size());
        for(var a:GuildSquare.ALL){
            int x=a.x(),z=a.z();
            assertSame(a,GuildSquare.at(x,z));
            assertSame(a,GuildSquare.get(a.number()));
            assertTrue(names.add(a.name()) && a.name().length()<=16);
            assertTrue(variations.add(a.trade()+"/"+a.trim()));
            assertEquals((x>0?1:0)+(z>0?2:0),a.quarter(),a.name());
            assertNull(FairDay.at(x,z));
            assertEquals(WardPlan.Layout.COMMON,WardPlan.at(x-20,z-20).layout());
            assertFalse(OathholdOrigin.overlapsMajorFeature(x-20,z-20,x+20,z+20));
            assertEquals(24,Math.floorMod(x,48));
            assertEquals(24,Math.floorMod(z,48));
            kinds.add(a.trade());
            for(var b:GuildSquare.ALL)if(a!=b && a.trade()==b.trade()){
                assertTrue(Math.hypot(x-b.x(),z-b.z())>=240,a.name()+" and "+b.name());
            }
        }
        assertEquals(32,kinds.size());
        assertNull(GuildSquare.at(0,0));
    }

    private static boolean empty(CivicPlan plan,int x,int z){
        for(int y=1;y<=2;y++){
            var b=plan.at(x,y,z);
            if(b!=null&&!b.isAir())return false;
        }
        return true;
    }
    private static int index(int x,int z){return (x+20)*41+z+20;}
    @Test void walkingRoomOnAllFourSides(){
        for(var a:GuildSquare.ALL){
            var plan=CraftMarket.plan(a);
            assertSame(plan,WardStreets.yard(WardPlan.at(a.x()-20,a.z()-20)));
            boolean[] seen=new boolean[41*41];
            var queue=new ArrayDeque<Integer>();
            queue.add(index(0,20));
            while(!queue.isEmpty()){
                int i=queue.removeFirst(),x=i/41-20,z=i%41-20;
                if(seen[i]||!empty(plan,x,z))continue;
                seen[i]=true;
                assertNotNull(plan.at(x,0,z));
                assertFalse(plan.at(x,0,z).isAir());
                if(x<20)queue.add(i+41);
                if(x>-20)queue.add(i-41);
                if(z<20)queue.add(i+1);
                if(z>-20)queue.add(i-1);
            }
            for(int s:SIDES){
                assertTrue(seen[index(20*s,0)] && seen[index(0,20*s)],a.name());
                assertTrue(plan.at(0,1,s*17).is(CHISELED_QUARTZ_BLOCK));
                assertTrue(plan.at(3*s,1,s*17).is(TEAL));
                assertTrue(plan.at(-3*s,1,s*17).is(COPPER));
                for(int t:SIDES){
                    for(int v=6;v<=15;v++)
                        assertTrue(seen[index(4*t,s*v)],a.name()+" at "+4*t+","+s*v);
                    for(int u=-5;u<=5;u++){
                        int z=(t==1?15:19)*s;
                        assertTrue(seen[index(u,z)],a.name()+" at "+u+","+z);
                    }
                }
            }
        }
    }
}
