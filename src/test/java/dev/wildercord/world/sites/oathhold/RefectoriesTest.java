package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefectoriesTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static boolean floor(BlockPos q){
        var plan=SovereignAbbey.PLAN;
        var under=plan.at(q.getX(),q.getY()-1,q.getZ());
        if(under==null || !under.isSolidRender())return false;
        for(int i=0;i<=1;i++){
            var state=plan.at(q.getX(),q.getY()+i,q.getZ());
            if(state!=null && !state.isAir())return false;
        }
        return true;
    }
    @Test void everyPlaceOnBothSidesOfBothTablesHasStepsBackToTheAisle(){
        int reached=0;
        var plan=SovereignAbbey.PLAN;
        for(int wing:new int[]{-55,55}){
            var home=new BlockPos(wing,1,-38);
            for(int offset:new int[]{-6,-2,2,6})for(int z=-44;z<=-28;z++){
                int x=wing+offset;
                var b=plan.at(x,2,z);
                if(b==null || !b.is(Blocks.SPRUCE_STAIRS))continue;
                var face=StreetSeat.Place.facing(b);
                assertNotNull(face);
                var aisle=new BlockPos(x,2,z).relative(face);
                // Use the near staircase and cross the platform to
                // reach the other half of the table.
                int ramp=wing+2*Integer.signum(offset);
                var lower=new BlockPos(ramp,1,-38);
                var stairs=plan.at(ramp,1,-38);
                assertTrue(stairs.is(Blocks.BIRCH_STAIRS));
                var foot=lower.relative(StreetSeat.Place.facing(stairs));
                var top=lower.above().relative(StreetSeat.Place.facing(stairs).getOpposite());
                var path=MarketPath.landing(BlockPos.ZERO,home,aisle,lower.above(),foot,top,RefectoriesTest::floor);
                assertNotNull(path,"no way up to "+x+" "+z);
                assertEquals(aisle,CivicRoads.local(path.end()));
                assertEquals(home,CivicRoads.local(path.step(0)));
                reached++;
            }
        }
        assertEquals(72,reached);
    }
}
