package dev.wildercord.world.sites.oathhold;

import net.minecraft.resources.Identifier;
import java.util.HashSet;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

import net.minecraft.world.item.Items;
import java.util.UUID;
import com.mojang.serialization.JsonOps;

class SixPrintsTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void everyVoiceHasSomethingOfItsOwn(){
        var words=new HashSet<String>();
        for(var f:FieldHand.ALL){
            for(int i=0;i<3;i++){
                var p=Understory.scene(f,i,CampBook.NEW).words().getString();
                assertTrue(p.length()<=155,p);
                if(i<=1)assertTrue(words.add(p),p);
            }
            if(f.partner()>0)assertTrue(words.add(Understory.call(f)));
        }
        assertEquals(96,words.size());
    }
    @Test void aSingleSketchbookHoldsAllSixFirstLocations(){
        var b=CampBook.NEW;
        var id=Identifier.parse("wildwood");
        for(var c:WildCamp.ALL){
            assertFalse(b.started());
            assertSame(b,b.trace(c,BlockPos.ZERO,id));
            assertSame(b,b.choose(c));
        }
        b=b.visit(WildCamp.MOTH);
        assertEquals(WildCamp.MOTH,b.choice());
        b=b.fold(true);
        assertSame(b,b.trace(WildCamp.MOSS,BlockPos.ZERO,id));
        b=b.fold(false);
        for(var c:WildCamp.ALL.reversed()){
            assertSame(b,b.visit(c));
            assertSame(b,b.print(c));
            assertSame(b,b.choose(c));
            var point=new BlockPos(c.ordinal()*7148,-43,113);
            b=b.trace(c,point,id);
            assertSame(b,b.trace(c,BlockPos.ZERO,Identifier.parse("beach")));
            assertEquals(point,b.get(c).where());
            assertFalse(b.done(c));
            assertEquals(c.mark(),b.chart()>>8&c.mark());
        }
        assertEquals(6,b.pages().size());
        assertSame(b,b.share(892));
        for(var c:WildCamp.ALL){
            b=b.print(c);
            assertEquals(c,b.choice());
            assertSame(b,b.print(c));
            assertEquals(c.slot()+1,b.finished());
            assertEquals(b,CampBook.SAVE.parse(JsonOps.INSTANCE,CampBook.SAVE.encodeStart(JsonOps.INSTANCE,b)
                .getOrThrow()).getOrThrow());
        }
        assertEquals(6,b.finished());
        assertEquals(63,b.chart()&63);
        assertEquals(6,WildCamp.ALL.stream().map(SixPrints::gift).distinct().count());
        b=b.choose(WildCamp.FOX).share(71);
        assertEquals(6071,b.dinner());
        assertSame(b,b.share(6070));
        assertEquals(6071,b.choose(WildCamp.MOTH).dinner());
        var shut=b.fold(true);
        assertSame(shut,shut.share(7028));
        assertEquals(12071,b.share(6071).dinner());
        assertEquals(1800,SixPrints.duration(1));
        assertEquals(4800,SixPrints.duration(6));
    }
    @Test void keepTheSameSubjectInTheWindow(){
        var brush=new SixPrints.Sitting(UUID.randomUUID());
        for(int n=1;n<=4;n++)assertEquals(n,brush.advance(4*n,true));
        assertEquals(4,brush.advance(20,false));
        assertEquals(5,brush.advance(24,true));
        assertEquals(0,brush.advance(40,false));
        assertEquals(1,brush.advance(44,true));
        for(int i=1;i<=8;i++)assertEquals(min(6,i+1),brush.advance(44+4*i,true));
        assertEquals(1,brush.advance(3,true));
        for(boolean moth:new boolean[]{false,true}){
            var here=new Vec3(.1,.4,7);
            var front=new Vec3(0,0,1);
            assertTrue(SixPrints.aimed(Vec3.ZERO,front,here,.6,moth));
            assertFalse(SixPrints.aimed(Vec3.ZERO,front,here.scale(-1),.6,moth));
            assertFalse(SixPrints.aimed(Vec3.ZERO,front,here.scale(2),.6,moth));
            assertEquals(moth,SixPrints.aimed(Vec3.ZERO,front,here.add(.65,0,0),.6,moth));
            assertFalse(SixPrints.aimed(Vec3.ZERO,front,here.add(1.6,0,0),.6,moth));
        }
    }
    @Test void theBookAsksForSomethingTheAnimalKnows(){
        for(var c:WildCamp.ALL){
            assertEquals(c==WildCamp.STAG,SixPrints.held(c,Items.AIR,false));
            assertEquals(c==WildCamp.HARE || c==WildCamp.HEDGE,SixPrints.held(c,Items.SWEET_BERRIES,false));
            assertEquals(c==WildCamp.MOTH,SixPrints.held(c,Items.LANTERN,false));
            assertEquals(c==WildCamp.FOX,SixPrints.held(c,Items.COOKED_RABBIT,false));
            assertEquals(c==WildCamp.FOX,SixPrints.held(c,Items.SALMON,true));
            assertFalse(SixPrints.held(c,Items.SALMON,false));
            assertEquals(c==WildCamp.MOSS,SixPrints.held(c,Items.BLUE_ORCHID,false));
        }
    }
}
