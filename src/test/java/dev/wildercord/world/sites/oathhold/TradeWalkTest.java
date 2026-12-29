package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.GuildLane.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class TradeWalkTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void fourHandsOfTradeAndNoOverlap(){
        assertEquals(48,ALL.size());
        assertEquals(ALL.size(),TradeWalk.PLANS.size());
        var positions=new HashSet<Long>();
        for(var l:ALL){
            var plan=TradeWalk.PLANS.get(l.id());
            var road=GateRoad.values()[l.road()];
            var old=Boulevards.plan(road);
            ShipyardTest.together(l.toString(),plan);
            var roles=new HashSet<Integer>();
            for(int i=0;i<4;i++){
                assertTrue(roles.add(l.trade(i)));
                int a=bench(i),b=side(i)*3;
                assertTrue(plan.at(l.x(a,b),1,l.z(a,b)).is(TradeWalk.HOOK));
                a=upright(i);
                for(int side:new int[]{-3,3}){
                    int height=i==0 || i==3?7:l.light();
                    assertTrue(plan.at(l.x(a,side),height,l.z(a,side)).is(TradeWalk.HOOK));
                    assertTrue(plan.at(l.x(a,side),height+1,l.z(a,side)).is(OCHRE_FROGLIGHT));
                }
            }
            for(int a=FIRST;a<=LAST;a++)for(int b=-4;b<=4;b++){
                int x=l.x(a,b),z=l.z(a,b);
                assertEquals(road.x(l.hand()*a,l.stripe()*48+b*l.hand()),x);
                assertEquals(road.z(l.hand()*a,l.stripe()*48+b*l.hand()),z);
                assertEquals(x+.5,l.east(a,b));
                assertEquals(z+.5,l.south(a,b));
                assertTrue(positions.add(((long)x<<32) ^ (z&0xffffffffL)));
                if(Math.abs(b)<4){
                    assertFalse(plan.at(x,0,z).isAir());
                    if(Math.abs(b)==3)assertTrue(old.at(x,0,z)==null || old.at(x,0,z).is(TUFF_BRICKS));
                }
                for(int y=1;y<=15;y++){
                    var block=plan.at(x,y,z);
                    if(Math.abs(b)<=1 || Math.abs(b)==4 || Math.abs(b)==2 && y<=3 || a>=24 && a<=28)
                        assertNull(block);
                    if(block==null)continue;
                    var other=old.at(x,y,z);
                    assertTrue(other==null || other.isAir(),()->"shop at "+x+","+z+" "+other);
                }
            }
        }
        assertEquals(48*33*9,positions.size());
    }
}
