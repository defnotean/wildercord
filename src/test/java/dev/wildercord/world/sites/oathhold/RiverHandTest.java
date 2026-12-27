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

    @Test void onBothBanksOfEachTower(){
        var h=new BlockPos(7551,-20,-2927);
        var spots=new HashSet<BlockPos>();
        for(int k=0;k<4;k++){
            var plan=CanalTurn.tower(k);
            var base=offset(h,k,0,0,0);
            for(int m=-3;m<=3;m++){
                var p=Towline.place(h,k,m);
                assertTrue(spots.add(p));
                assertEquals(k,Towline.bend(p.getX()-h.getX(),p.getZ()-h.getZ()));
                var q=p.subtract(base);
                var a=plan.at(q.getX(),q.getY(),q.getZ());
                assertTrue(a!=null && a.is(net.minecraft.world.level.block.Blocks.SEA_LANTERN),k+" / "+m+" "+q);
                assertEquals(m,Towline.station(h,k,p));
                assertEquals(9,Towline.station(h,k,p.below()));
            }
            for(int n=0;n<Towline.length(k);n++){
                var r=new SailBook.Cast(h,k,n,100);
                assertNotEquals(0,r.mark());
                assertNotEquals(r.last(),r.mark());
                int time=100+SailBook.ARRIVE;
                for(int m=-3;m<=3;m++)
                    assertEquals(r.mark()==m,SailBook.accepts(r,h,k,m,time));
                assertFalse(SailBook.accepts(r,h,k,r.mark(),time-1));
                assertFalse(SailBook.accepts(r,h.above(),k,r.mark(),time+1));
                assertFalse(SailBook.accepts(r,h,(k+1)%4,r.mark(),time));
            }
            var end=new SailBook.Cast(h,k,Towline.length(k),100);
            assertFalse(SailBook.accepts(end,h,k,0,200));
        }
    }
    @Test void lotaHearsItOnce(){
        var daughter=get(SailBook.LOTA);
        assertEquals("Lota Coil",daughter.name());
        int flags=0;
        assertFalse(SailBook.help(flags,-1,true));
        for(int k=0;k<4;k++){
            assertEquals(k,SailBook.raised(flags));
            assertEquals(flags,SailBook.accept(flags,daughter,8));
            flags=SailBook.accept(flags,get(k*32+14),6);
            assertEquals(1<<k,flags&(1<<k));
            flags|=16<<k;
        }
        assertTrue(SailBook.all(flags));
        assertEquals(flags,SailBook.accept(flags,get(42),8));
        for(int n=8;n<=9;n++){
            int finished=SailBook.accept(flags,daughter,n);
            assertEquals(flags|(n==8?SailBook.HIGH:SailBook.LOOSE),finished);
            assertEquals(finished,SailBook.accept(finished,daughter,17-n));
            assertFalse(SailBook.help(finished,43,true));
            assertFalse(SailBook.help(finished,0,false));
            assertFalse(SailBook.help(finished|SailBook.SLEEP,0,true));
            assertTrue(SailBook.help(finished,42,true));
        }
    }
}
