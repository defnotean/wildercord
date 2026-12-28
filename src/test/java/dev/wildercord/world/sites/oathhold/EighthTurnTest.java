package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.ButtonFolk.*;
import static dev.wildercord.world.sites.oathhold.EighthTurn.*;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class EighthTurnTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static final BlockPos HUB=new BlockPos(TREE_X,169,TREE_Z);

    @Test void eightFreeSpacesExactlyWherePartnersCross(){
        var yard=RibbonSquare.PLAN;
        assertTrue(yard.at(TREE_X,1,TREE_Z).is(RoyalMasonry.COPPER_ROSE));
        assertTrue(yard.at(TREE_X,13,TREE_Z).is(RoyalMasonry.GOLD));
        assertTrue(yard.at(TREE_X,14,TREE_Z).is(RoyalMasonry.LIT));
        var words=new HashSet<String>();
        for(int s=0;s<8;s++){
            assertTrue(words.add(title(s)));
            assertTrue(words.add(invitation(s)));
            assertTrue(words.add(taught(s)));
            var game=next(HUB,s,0);
            var slots=new HashSet<BlockPos>();
            var others=new HashSet<ButtonFolk>();
            var f=game.partner();
            for(int i=0;i<8;i++){
                long t=game.due(i);
                var q=game.shoe(i);
                assertTrue(slots.add(BlockPos.containing(q)));
                assertNotNull(yard.at((int)floor(q.x),0,(int)floor(q.z)));
                for(int h=1;h<=2;h++){
                    var air=yard.at((int)floor(q.x),h,(int)floor(q.z));
                    assertTrue(air==null || air.isAir());
                }
                var rest=ALL.stream().filter(x->x.dancer()>=0 && x.way()!=f.way() &&
                    abs(IEEEremainder(f.bearing(t)-x.bearing(t),2*PI))<.001).toList();
                assertEquals(1,rest.size());
                var other=rest.getFirst();
                others.add(other);
                assertEquals(1.462,abs(f.radius(t)-other.radius(t)),1.e-7);
                assertTrue(q.distanceTo(game.shoe((i+1)%8))<4.64);
                var a=q.subtract(Vec3.atBottomCenterOf(HUB.above()));
                assertEquals(f.bearing(t),game.angle(i),1.e-7);
                assertEquals(5.991,a.length(),1.e-5);
            }
            assertEquals(4,others.size());
        }
    }
    @Test void followTheWholeCircleOnEitherFootAndKeepTheCard(){
        int card=0;
        assertEquals(-1,selected(0));
        var fixed=Vec3.atCenterOf(HUB);
        for(int step=0;step<8;step++){
            for(long t=1457;t<=1457+432;t++){
                var a=next(HUB,step,t);
                assertTrue(a.first()>=t+64 && a.first()<t+64+BEAT);
                assertSame(a,a.dance(t,fixed));
            }
            var circle=next(HUB,step,76341);
            var slow=circle;
            for(int n=0;n<8;n++){
                var shoe=circle.shoe(n);
                long tick=circle.due(n);
                assertSame(circle,circle.dance(tick-GRACE-1,shoe));
                assertSame(circle,circle.dance(tick+GRACE+1,shoe));
                assertSame(circle,circle.dance(tick,shoe.add(0,.33,0)));
                assertSame(circle,circle.dance(tick,shoe.add(0,0,1.18)));
                assertEquals(n,circle.now(tick-GRACE));
                assertEquals(n+1,circle.now(tick+GRACE+1));
                var b=circle.dance(tick-GRACE,shoe);
                assertEquals(b,circle.dance(tick+GRACE,shoe));
                assertSame(b,b.dance(tick,shoe));
                assertEquals(n+1,b.score());
                assertEquals(n>=5,knows(learn(card,b),step));
                circle=b;
                slow=slow.dance(tick,slow.shoe(0));
            }
            assertEquals(1,slow.score());
            card=learn(card,circle);
            assertEquals(step+1,known(card));
            assertEquals(step,selected(card));
            assertEquals(card,learn(card,circle));
            assertEquals(card,learn(card,slow));
        }
        assertEquals(2047,card);
        assertFalse(knows(card,-1));
        assertFalse(knows(card,8));
        assertEquals(-1,selected(512));
    }
}
