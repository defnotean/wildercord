package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import java.util.HashSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.RiverHand.*;

class RiverHandTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void fourCornersAndTwoBanks(){
        var spots=new HashSet<BlockPos>();
        var names=new HashSet<String>();
        var lines=new HashSet<String>();
        var city=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(128,ALL.size());
        for(var lamp:LoftFolk.ALL)names.add(lamp.name());
        for(var g:Gardener.ALL)names.add(g.name());
        for(var f:ALL){
            var p=f.post();
            var at=new BlockPos(p.lx(),p.ly(),p.lz());
            assertTrue(spots.add(at),f.name());
            assertTrue(names.add(f.name()),f.name());
            assertTrue(lines.add(f.story()),f.name());
            assertSame(f,RiverHand.at(p.lx(),1,p.lz(),p.archetype()));
            assertSame(f,RiverHand.read(f.id(),p.archetype()));
            assertNull(RiverHand.read(f.id(),OathholdCitizenRules.Archetype.CITY_WATCHMAN));
            assertEquals(1,city.stream().filter(q->q.lx()==p.lx() && q.lz()==p.lz() && q.ly()==1).count(),f.name());
            assertEquals(f.story(),MooringVoice.tell(f,0,0,false).words().getString());
            assertEquals(f.story(),MooringVoice.tell(f,5,1,false).words().getString());
            assertNotEquals(MooringVoice.tell(f,3,0,false).words(),MooringVoice.tell(f,3,0,true).words());
        }
    }
    @Test void gesturesAndPrivateConversationsDoNotObstructTheQuay(){
        for(var f:ALL){
            var p=f.post();
            var b=RiverHand.offset(BlockPos.ZERO,f.bend(),0,0,0);
            var plan=CanalTurn.tower(f.bend());
            int working=0;
            var prev=f.step(-1);
            for(int t=0;t<f.period();t++){
                var q=f.step(t);
                assertTrue(Math.hypot(q.dx()-prev.dx(),q.dz()-prev.dz())<=.15,f.name());
                int u=(int)Math.round(p.lx()-b.getX()+q.dx());
                int v=(int)Math.round(p.lz()-b.getZ()+q.dz());
                assertNotNull(plan.at(u,0,v),f.name());
                for(int y=1;y<=2;y++){
                    var a=plan.at(u,y,v);
                    assertTrue(a==null || a.isAir(),f.name()+" "+u+" "+y+" "+v);
                }
                if(q.work()>.98)working++;
                prev=q;
            }
            assertTrue(working>50);
        }
    }
    @Test void noCollisionOverTheCanal(){
        for(int k=0;k<4;k++){
            var plan=CanalTurn.tower(k);
            for(int i=-21;i<=37;i++)for(int j=-21;j<=37;j++){
                if(Math.max(i,j)<23)continue;
                int a=x(k,i,j),b=z(k,i,j);
                for(int y=0;y<=24;y++)assertNull(plan.at(a,y,b));
            }
            assertTrue(plan.at(x(k,39,39),1,z(k,39,39)).is(net.minecraft.world.level.block.Blocks.SEA_LANTERN));
        }
    }
}
