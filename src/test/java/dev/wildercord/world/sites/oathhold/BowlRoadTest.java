package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.BreadRun.*;
import static dev.wildercord.world.sites.oathhold.BowlRoad.*;

class BowlRoadTest {
    @Test void noStepOverACutStreet(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        class Road implements BlockGetter {
            private final java.util.Map<BlockPos,BlockState> blocks=new java.util.HashMap<>();
            public int getHeight(){return 256;}
            public int getMinY(){return -64;}
            public BlockEntity getBlockEntity(BlockPos p){return null;}
            public BlockState getBlockState(BlockPos p){return blocks.getOrDefault(p,Blocks.AIR.defaultBlockState());}
            public FluidState getFluidState(BlockPos p){return getBlockState(p).getFluidState();}
        }
        var road=new Road();
        var pos=new BlockPos(-49,169,-11);
        assertFalse(CarryBowl.footing(road,-49,170,-11));
        road.blocks.put(pos.below(2),Blocks.STONE.defaultBlockState());
        assertFalse(CarryBowl.footing(road,-49,170,-11));
        road.blocks.put(pos.below(),Blocks.STONE.defaultBlockState());
        assertTrue(CarryBowl.footing(road,-49,170,-11));
        for(var hazard:new net.minecraft.world.level.block.Block[]{Blocks.LAVA,Blocks.WATER}){
            road.blocks.put(pos,hazard.defaultBlockState());
            assertFalse(CarryBowl.footing(road,-49,170,-11));
        }
        road.blocks.put(pos,Blocks.QUARTZ_STAIRS.defaultBlockState());
        assertTrue(CarryBowl.footing(road,-49,170.5,-11));
        road.blocks.put(pos,Blocks.STONE_BRICKS.defaultBlockState());
        assertTrue(CarryBowl.footing(road,-49,170,-11));
    }

    @Test void luteKeepsBothShouldersOffTheBakersPostAndBothAppointments(){
        var r=link(19);
        var shop=ParadeCast.ALL.stream().filter(a->a.lz()==r.from().z() && a.lx()==r.from().x()+r.dx()*2)
            .findFirst().orElseThrow();
        assertEquals("Lute Aster",r.name());
        assertEquals(OathholdCitizenRules.Archetype.BAKER_COOK,shop.archetype());
        double reach=0;
        for(int i=0;i<8*2*HALF;i++){
            var beat=r.beat(i/8.);
            double dx=Math.abs(beat.x()-shop.lx()),dz=Math.abs(beat.z()-shop.lz());
            // Both body boxes and the extra horizontal push margin.
            assertTrue(Math.max(dx,dz)>.805,"against the baker "+beat);
            reach=Math.max(reach,dz);
            var reverse=r.beat(2*HALF+REST-i/8.);
            assertEquals(beat.x(),reverse.x(),1e-6);
            assertEquals(beat.z(),reverse.z(),1e-6);
        }
        assertTrue(reach>.95 && reach<1.04);
        for(int i=0;i<=END;i++){
            assertEquals(-11,r.beat(i).z(),1e-6);
            assertEquals(-11,r.beat(i+HALF).z(),1e-6);
        }
    }

    @Test void theRoadIsContinuousAndAllPairsHaveSixMatchingLids(){
        var names=new HashSet<String>();
        var posts=new HashSet<String>();
        assertEquals(25,ROW.size());
        int reach=0;
        for(var r:ROW){
            var p=r.post();
            assertTrue(names.add(r.name()));
            assertTrue(posts.add(p.lx()+"/"+p.ly()+"/"+p.lz()));
            assertSame(r,BowlRoad.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(r,BowlRoad.read(r.number(),p.archetype()));
            assertEquals(1,Math.abs(r.dx())+Math.abs(r.dz()));
            assertTrue(r.length()>=12 && r.length()<=20);
            reach+=r.length();
            for(int t=0;t<HALF*2;t++){
                var a=r.beat(t);
                var b=r.beat(t+.5);
                assertTrue(Math.hypot(a.x()-b.x(),a.z()-b.z())<=.091);
                assertTrue(Math.abs(Math.IEEEremainder(a.angle()-b.angle(),360))<8);
            }
            if(r.number()==25)continue;
            var next=link(r.number()+1);
            assertEquals(r.to(),next.from());
            var lids=new HashSet<Integer>();
            for(int i=0;i<6;i++){
                int t=HALF*(2*i+r.number());
                var a=r.beat(t+MEET);
                var b=next.beat(t+MEET);
                assertTrue(a.hot() && !b.hot());
                assertFalse(r.beat(t+END).hot());
                assertTrue(next.beat(t+END).hot());
                assertEquals(a.pot(),b.pot());
                assertEquals(r.beat(t-1).pot(),a.pot());
                assertTrue(lids.add(a.pot()));
                assertEquals(180,Math.abs(Math.IEEEremainder(a.angle()-b.angle(),360)),.001);
                double delta=Math.toDegrees(Math.atan2(a.x()-b.x(),b.z()-a.z()));
                assertEquals(0,Math.IEEEremainder(delta-a.angle(),360),.001);
                assertEquals(1,Math.hypot(a.x()-b.x(),a.z()-b.z()),.48);
            }
        }
        assertEquals(411,reach);
    }

    @Test void eachSpareBowlHasOneReceiverOneReplyAndOneCredit(){
        int log=0;
        var stories=new HashSet<String>();
        for(var r:ROW){
            int i=r.number(),other=neighbor(i);
            var words=TrayStory.forPost(i);
            for(String text:new String[]{words.intro(),words.detail(),words.request(),words.answer()}){
                assertTrue(text.length()<=150 && stories.add(text),text);
            }
            var menu=TrayVoice.menu(r,0,log,0,false);
            assertEquals(2,menu.menu().getFirst().next());
            int taken=move(log,i,2);
            assertEquals(i,sender(taken));
            assertEquals(log,move(taken,i,4));
            for(var there:ROW){
                int at=there.number();
                assertEquals(taken,move(taken,at,2));
                if(at!=i)assertEquals(taken,move(taken,at,4));
                if(at!=other)assertEquals(taken,move(taken,at,3));
                var options=TrayVoice.menu(there,0,taken,63,true).menu();
                assertEquals(at==other,options.stream().anyMatch(c->c.next()==3));
                assertEquals(at==i,options.stream().anyMatch(c->c.next()==4));
                assertEquals(count(taken)>=4,options.stream().anyMatch(c->c.next()==5));
                assertTrue(options.size()<=3);
            }
            var yes=TrayVoice.menu(link(other),3,taken,63,false);
            assertEquals(words.answer(),yes.words().getString());
            if(i<25)assertEquals(2,yes.menu().getFirst().next());
            assertEquals(i>=4,yes.menu().stream().anyMatch(c->c.next()==5));
            log=move(taken,other,3);
            assertEquals(i,count(log));
            assertTrue(helped(log,i));
            assertEquals(0,sender(log));
            assertEquals(log,move(log,i,2));
            assertEquals(log,move(log,other,3));
            assertTrue(TrayVoice.menu(r,0,log,63|(63<<18),true).menu().stream().noneMatch(c->c.next()==5));
        }
        assertEquals(24,neighbor(25));
        assertEquals(25,count(log));
    }
}
