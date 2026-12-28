package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.cooking.Fold;
import io.netty.buffer.Unpooled;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FoldBook.*;
import static org.junit.jupiter.api.Assertions.*;

class FoldBookTest {
    private static void round(FoldBook b){
        var buf=Unpooled.buffer();
        try{
            WIRE.encode(buf,b);
            assertEquals(b,WIRE.decode(buf));
            assertEquals(0,buf.readableBytes());
            var saved=SAVE.encodeStart(JsonOps.INSTANCE,b).getOrThrow();
            assertEquals(b,SAVE.parse(JsonOps.INSTANCE,saved).getOrThrow());
        }finally{buf.release();}
    }
    private static FoldBook make(FoldBook b,Fold f){
        b=b.learn(f).lay(f);
        int i=0;
        assertFalse(b.basket());
        round(b);
        long time=Long.MAX_VALUE/7;
        for(;i<f.length();i++){
            assertEquals(508+f.pinch(i),b.next());
            assertSame(b,b.press(b.next(),-1,true));
            for(int x=506;x<=512;x++)if(x!=b.next())assertSame(b,b.press(x,time,true));
            if(i==0 && b.made(f))assertSame(b,b.press(b.next(),time,false));
            assertEquals(b.made(f) && i==0,b.needsFood());
            b=b.press(b.next(),time++,i==0 && b.made(f));
            assertEquals(i+1,b.presses());
            for(var g:Fold.ALL)assertSame(b,b.lay(g));
            round(b);
        }
        assertTrue(b.basket());
        assertSame(b,b.press(507,time,true));
        b=b.press(511,time,false);
        assertSame(b,b.press(511,time+STEAM,true));
        round(b);
        assertSame(b,b.press(507,time+STEAM-1,true));
        assertTrue(b.done(time+STEAM));
        var n=b.press(507,time+STEAM,true);
        assertNull(n.dish());
        assertSame(n,n.press(507,time+STEAM,true));
        assertEquals(b.made(f)?0:25,n.gain(b));
        round(n);
        return n;
    }
    @Test void nothingForSkippingTheLessonOrServingAnUncookedDish(){
        round(BLANK);
        var patterns=new HashSet<String>();
        for(var f:Fold.ALL){
            assertSame(BLANK,BLANK.give(f));
            assertSame(BLANK,BLANK.lay(f));
            var b=BLANK.learn(f);
            assertSame(b,b.give(f));
            assertSame(b,b.sign(1));
            assertSame(b,b.press(b.next(),111,true));
            var order=new StringBuilder();
            for(int i=0;i<f.length();i++)order.append(f.direction(i));
            assertTrue(patterns.add(order.toString()));
        }
        assertThrows(IllegalArgumentException.class,()->new FoldBook(7,7,6,1,0,0,0));
        assertThrows(IllegalArgumentException.class,()->new FoldBook(6,7,0,0,0,0,0));
        assertThrows(IllegalArgumentException.class,()->new FoldBook(0,0,0,0,1,0,0));
        assertThrows(IllegalArgumentException.class,()->new FoldBook(1,0,0,0,1,6,0));
        assertThrows(IllegalArgumentException.class,()->new FoldBook(7,0,0,0,1,2,1));
    }
    @Test void dinnerInAnyOrderAndAChoiceOfSignatures(){
        int paths=0;
        for(var a:Fold.ALL)for(var b:Fold.ALL)for(var c:Fold.ALL){
            if(a==b || b==c || c==a)continue;
            paths++;
            var v=BLANK.learn(b).learn(c);
            for(var f:new Fold[]{a,b,c}){
                v=make(v,f);
                var given=v.give(f);
                assertEquals(60,given.gain(v));
                assertSame(given,given.give(f));
                assertEquals(given,make(given,f));
                v=given;
            }
            assertEquals(2,v.portions());
            for(int mark=1;mark<=2;mark++){
                var end=v.sign(mark);
                assertEquals(3,end.portions());
                assertEquals(370,end.gain(BLANK));
                assertSame(end,end.sign(3-mark));
                assertEquals(end,make(end,b));
                round(end);
            }
        }
        assertEquals(6,paths);
    }
}
