package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.VisitorBook;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.WorkbenchTalk.*;
import static org.junit.jupiter.api.Assertions.*;

class OpenOrdersTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    private static void save(GuildBook b){
        var tag=GuildBook.SAVE.encodeStart(JsonOps.INSTANCE,b).getOrThrow();
        assertEquals(b,GuildBook.SAVE.parse(JsonOps.INSTANCE,tag).getOrThrow());
        var buf=Unpooled.buffer();
        try{
            GuildBook.WIRE.encode(buf,b);
            assertEquals(49,buf.readableBytes());
            assertEquals(b,GuildBook.WIRE.decode(buf));
            assertFalse(buf.isReadable());
        }finally{buf.release();}
    }

    @Test void allCasesHaveSixDistinctWitnessesAndIndependentEndings(){
        var writing=new HashSet<String>();
        var keys=new HashSet<String>();
        var calls=new HashSet<String>();
        for(var l:GuildLane.ALL){
            var o=OpenOrders.get(l);
            for(var text:List.of(o.title(),o.problem(),o.first(),o.second(),o.afterFirst(),o.afterSecond())){
                assertTrue(writing.add(text),text);
            }
            for(int i=0;i<6;i++){
                var f=BenchHand.get(l.id()*6+i+1);
                assertTrue(keys.add(key(f)));
                assertTrue(writing.add(o.saw(f)),o.saw(f));
                var a=scene(f,0,VisitorBook.EMPTY,GuildBook.EMPTY);
                assertTrue(a.words().getString().contains(o.problem()));
                var heard=decide(f,1,GuildBook.EMPTY);
                var story=scene(f,1,VisitorBook.EMPTY,heard);
                assertTrue(story.words().getString().contains(o.saw(f)));
                assertEquals(!f.runner(),heard.heard(f));
                assertEquals(1,story.remember());
                if(!f.runner()){
                    double t=268-l.clock(0)-i%2*117-i/2*192;
                    for(int j=0;j<2;j++,t+=384){
                        var partner=f.colleague(t);
                        assertSame(f,partner.colleague(t));
                        assertEquals(1,partner.call(t));
                        assertEquals(1,f.call(t+26));
                        calls.add(call(partner,t));calls.add(call(f,t+26));
                    }
                }
            }
        }
        assertEquals(576,writing.size());
        assertEquals(288,keys.size());
        assertEquals(64,calls.size());
    }

    @Test void aWitnessCannotSignAndAnOrderCannotPayTwice(){
        var blank=GuildBook.EMPTY;
        for(var l:GuildLane.ALL){
            var o=OpenOrders.get(l);
            var first=BenchHand.get(l.id()*6+1);
            for(int i=0;i<4;i++)for(int j=i+1;j<4;j++)for(int k=4;k<6;k++)for(int answer=1;answer<=2;answer++){
                var runner=first.neighbour(k);
                var x=first.neighbour(i);
                var y=first.neighbour(j);
                var once=blank.hear(x);
                assertSame(once,once.hear(x).hear(runner).sign(runner,answer));
                assertSame(once,decide(runner,5+answer,once));
                var ready=once.hear(y);
                assertTrue(ready.ready(l));
                assertSame(ready,ready.sign(x,answer).sign(runner,3));
                assertEquals(0,ready.gained(blank,l));
                var menu=scene(runner,3,VisitorBook.EMPTY,ready);
                int ask=menu.menu().get(answer-1).next();
                var confirm=scene(runner,ask,VisitorBook.EMPTY,ready);
                assertSame(ready,decide(runner,ask,ready));
                assertTrue(confirm.words().getString().startsWith(answer==1?o.first():o.second()));
                assertEquals(3,confirm.menu().get(1).next());
                var done=decide(runner,confirm.menu().getFirst().next(),ready);
                assertEquals(answer,done.choice(l));
                assertEquals(65,done.gained(ready,l));
                assertEquals(l.road()+1,done.light());
                assertSame(done,done.sign(first.neighbour(9-k),3-answer));
                for(int p=0;p<6;p++){
                    var read=scene(first.neighbour(p),3,VisitorBook.EMPTY,done);
                    assertEquals(o.ending(answer),read.words().getString());
                }
                assertEquals(0,done.gained(done,l));
                assertEquals(0,blank.choice(l));
            }
        }
    }

    @Test void findEveryStreetComeBackForTheOtherVoicesAndKeepTheBook(){
        var b=GuildBook.EMPTY;
        int gain=0;
        assertSame(b,b.carry(1));
        for(int i=0;i<48*5;i++){
            var l=GuildOrders.nearest(b,0,0,-1);
            var f=GuildOrders.suggest(b,l,0,0);
            assertNotNull(f);
            assertSame(l,f.lane());
            var next=f.runner()?b.sign(f,1+i%2):b.hear(f);
            assertNotSame(b,next);
            gain+=next.gained(b,l);
            b=next;
            save(b);
        }
        assertEquals(48*40+35*4,gain);
        assertEquals(48,b.done(-1));
        assertNull(GuildOrders.nearest(b,0,0,-1));
        for(int r=0;r<4;r++){
            assertEquals(r==3?6:14,b.done(r));
            assertNull(GuildOrders.nearest(b,0,0,r));
            var lamp=b.carry(r+1);
            assertEquals(r+1,lamp.light());
            save(lamp);
            save(lamp.carry(0));
        }
        assertSame(b,b.carry(5));
    }

    @Test void runnersOfferStoriesBeforeSwitchingLights(){
        var b=GuildBook.EMPTY;
        for(int i=0;i<4;i++){
            var shop=BenchHand.get(i*84+1);
            var f=shop.neighbour(4);
            var g=shop.neighbour(5);
            var log=VisitorBook.EMPTY;
            assertSame(b,decide(f,11+i,b));
            assertEquals(8,scene(f,0,log,b).menu().get(3).next());
            int meet=scene(f,8,log,b).menu().get(i).next();
            assertEquals(20+i,meet);
            assertEquals(8,scene(f,meet,log,b).menu().getFirst().next());
            b=b.hear(shop).hear(shop.neighbour(2)).sign(g,1);
            assertEquals(meet,scene(g,6,log,b).menu().getFirst().next());
            assertSame(b,decide(f,meet,b));
            assertSame(b,decide(shop,10,b));
            var rested=decide(g,10,b);
            assertEquals(0,rested.light());
            int call=scene(f,meet,log,rested).menu().getFirst().next();
            assertEquals(11+i,call);
            assertSame(rested,decide(shop,call,rested));
            var next=decide(f,call,rested);
            assertEquals(i+1,next.light());
            assertEquals(b.pages(),next.pages());
            assertEquals(0,next.gained(b,f.lane()));
            assertTrue(scene(f,call,log,next).words().getString().contains(GuildLight.at(i+1).name));
            assertEquals(6,scene(g,8,log,next).menu().size());
            b=next;
            save(b);
        }
    }

    @Test void damagedBookDoesNotOpenOrdersOrAwardLanterns(){
        var data=new ArrayList<>(Collections.nCopies(48,0));
        assertThrows(IllegalArgumentException.class,()->new GuildBook(data,1));
        data.set(47,17);
        assertThrows(IllegalArgumentException.class,()->new GuildBook(data,0));
        data.set(47,63);
        assertThrows(IllegalArgumentException.class,()->new GuildBook(data,0));
        var bad=GuildBook.SAVE.encodeStart(JsonOps.INSTANCE,GuildBook.EMPTY).getOrThrow().getAsJsonArray();
        for(int n:new int[]{-1,16,33,63,128}){
            bad.set(0,new com.google.gson.JsonPrimitive(n));
            assertTrue(GuildBook.SAVE.parse(JsonOps.INSTANCE,bad).error().isPresent());
        }
    }
}
