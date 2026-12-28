package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.AuctionVoice.*;
import static dev.wildercord.world.sites.oathhold.MarketHand.Role.*;
import static dev.wildercord.world.sites.oathhold.MarketHand.by;

class LastBasketTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static LastBasket reload(LastBasket b){
        var row=LastBasket.CODEC.encodeStart(JsonOps.INSTANCE,b).getOrThrow();
        var restored=LastBasket.CODEC.parse(JsonOps.INSTANCE,row).getOrThrow();
        assertEquals(b,restored);
        return restored;
    }
    @Test void eachSideHasSomethingDifferentToSayAfterEveryPossibleDecision(){
        var words=new HashSet<String>();
        var lots=new HashSet<String>();
        int offer=0;
        for(int i=0;i<12;i++){
            var red=by(i,WEST);var blue=by(i,EAST);
            var scale=by(i,SCALES);var clerk=by(i,CLERK);
            var lot=HerringLots.at(i);
            assertTrue(lots.add(lot.name()));
            var first=LastBasket.EMPTY.hear(red);
            assertSame(first,first.hear(red));
            assertSame(first,first.close(scale,1));
            assertSame(first,first.close(clerk,3));
            assertEquals(i,LastBasket.suggest(first.ink()));
            var both=first.hear(blue);
            assertTrue(both.both(i));
            assertSame(both,both.close(scale,3));
            assertSame(both,both.close(red,1));
            assertSame(both,both.close(blue,2));
            assertSame(both,both.close(scale,4));
            assertFalse(LastBasket.stop(i,both.ink()).done());
            var all=reload(both.hear(clerk));
            assertEquals(LastBasket.EMPTY.hear(clerk).hear(blue).hear(red),all);
            var menu=words(scale,all,0,42,false).menu();
            assertTrue(menu.size()<=5);
            for(int side=1;side<=3;side++){
                assertEquals(CHOOSE+side,menu.get(side-1).next());
                var page=words(scale,all,CHOOSE+side,42,false);
                assertEquals(CONFIRM+side,page.menu().getFirst().next());
                assertEquals(0,page.menu().get(1).next());
                assertTrue(page.words().getString().contains(lot.forSide(side).label()));
                var done=reload(all.close(scale,side));
                assertTrue(LastBasket.stop(i,done.ink()).done());
                assertEquals(side,done.decision(i));
                assertEquals(1,done.count());
                for(int j=1;j<=3;j++)assertSame(done,done.close(scale,j));
                for(var f:new MarketHand[]{blue,red}){
                    assertEquals(3,words(f,done,0,42,false).remember());
                    assertTrue(words.add(words(f,done,0,42,false).words().getString()));
                    assertFalse(cry(f,done).equals(cry(f,both)));
                }
                offer++;
            }
            for(var f:new MarketHand[]{blue,red,clerk}){
                assertTrue(words.add(words(f,all,STORY,42,true).words().getString()));
            }
        }
        assertEquals(36,offer);
        assertEquals(108,words.size());
    }

    @Test void movementOfTheBookmarkAndTheMealSurviveAMixedSeriesOfDecisions(){
        var b=LastBasket.EMPTY;
        var other=LastBasket.EMPTY;
        var pan=by(6,SCALES);
        int n=0;
        for(int i:new int[]{0,1,2,3,4,5,11,10,9,8,7,6}){
            assertEquals(i,LastBasket.suggest(b.ink()));
            assertEquals(0,b.panniers());
            b=b.hear(by(i,WEST)).hear(by(i,EAST)).hear(by(i,CLERK));
            b=reload(b.close(by(i,SCALES),i%3+1));
            assertEquals(++n,b.count());
            assertEquals(n/3,b.servings());
            assertEquals(n>=3,b.ready(60));
            assertSame(b,b.serve(by(i,WEST),60));
            if(n<3)assertSame(b,b.serve(pan,60));
        }
        assertEquals(3<<17,b.panniers());
        assertEquals(0,other.count());
        var dinner=reload(b.serve(pan,60));
        assertTrue(dinner.ready(24060));
        assertFalse(dinner.ready(24059));
        assertSame(dinner,dinner.serve(by(0,SCALES),24059));
        assertSame(dinner,dinner.serve(pan,61));
        assertEquals(4,dinner.servings());
        assertEquals(dinner.ink(),b.ink());
        assertEquals(11,LastBasket.suggest(dinner.ink()));
        for(int s=1;s<=3;s++){
            b=LastBasket.EMPTY;
            for(int i=0;i<12;i++)
                b=b.hear(by(i,WEST)).hear(by(i,EAST)).hear(by(i,CLERK)).close(by(i,SCALES),s);
            assertEquals(s<<17,reload(b).panniers());
        }
    }
    @Test void noDialoguePathPaysAPasserby(){
        for(var f:MarketHand.ALL){
            var b=LastBasket.EMPTY;
            if(f.role()==SCALES || f.role()==USHER || f.role()==SELLER)assertSame(b,b.hear(f));
            for(int n:new int[]{0,1,2,3,4,5,11,12,13}){
                var page=words(f,b,n,6189,false);
                assertTrue(page.words().getString().length()<=224,page.words().getString());
                assertTrue(page.menu().size()<=5 && !page.menu().isEmpty());
                for(var choice:page.menu())assertTrue(choice.next()<=CHOOSE);
            }
        }
    }
}
