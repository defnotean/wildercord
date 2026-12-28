package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.BladeSweep;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.RailLesson.*;
import static dev.wildercord.world.sites.oathhold.FerryKnot.*;
import static org.junit.jupiter.api.Assertions.*;

class SlippingSteelTest {
    private static final UUID FIRST=new UUID(18,1),OTHER=new UUID(20,1);
    static AABB body(double x,double y,double h){
        return new AABB(x-.3,y,-.3,x+.3,y+h,.3);
    }
    static BladeSweep contactAt(RailLesson f){
        return new BladeSweep(f.sword,List.of(f.weapon(f.hit-.25F),f.weapon(f.hit),f.weapon(f.hit+.25F)),f.height);
    }
    @Test void theOldBodyHasToBeInTheEdgeAndTheNewOneOut(){
        for(var cut:List.of(BOOM,CHAIN,KEEL,NEEDLE,MAUL)){
            var before=body(0,0,1.8);
            var after=body(cut.side<0?0:1.12,cut==CHAIN?.76:0,cut==BOOM?1.5:1.8);
            var blade=contactAt(cut);
            assertTrue(blade.hits(Vec3.ZERO,before),cut.name);
            assertFalse(blade.hits(Vec3.ZERO,after),cut.name);
            var trail=new SlippingSteel.Trail();
            for(int i=0;i<13;i++)trail.step(i,before);
            assertFalse(trail.crossed(13,blade,Vec3.ZERO,before));
            assertTrue(trail.crossed(13,blade,Vec3.ZERO,after));
            assertFalse(trail.crossed(13,blade,new Vec3(-5,0,0),after));
            for(int i=13;i<20;i++)trail.step(i,after);
            assertTrue(trail.crossed(20,blade,Vec3.ZERO,after));
            trail.step(20,after);
            assertFalse(trail.crossed(21,blade,Vec3.ZERO,after));
        }
    }
    @Test void aGapOrTeleportBreaksAllThreeStages(){
        var trail=new SlippingSteel.Trail();
        var box=body(0,0,1.8);
        for(int t=0;t<6;t++)trail.step(t,box);
        assertFalse(trail.crossed(6,contactAt(BOOM),Vec3.ZERO,body(2.8,0,1.8)));
        assertFalse(trail.crossed(7,contactAt(BOOM),Vec3.ZERO,body(0,0,1.5)));
        trail.watch(FIRST,8);
        trail.step(8,box);
        assertNull(trail.finish(8));
        trail.watch(OTHER,9);trail.step(9,box);
        assertEquals(OTHER,trail.finish(9));
        trail.step(10,box.move(0,0,4));
        assertFalse(trail.accepts(OTHER,10));
    }
    @Test void finishTheStrokeAndOnlyAnswerTheSameOpponent(){
        var w=new SlippingSteel.Trail();
        w.watch(FIRST,9);
        w.watch(FIRST,6);
        assertTrue(w.following(FIRST));
        assertNull(w.finish(6));
        w.tear(FIRST);
        assertFalse(w.following(FIRST));
        assertNull(w.finish(9));
        w.watch(OTHER,21);w.watch(FIRST,21);
        assertNull(w.finish(20));
        assertEquals(FIRST,w.finish(21));
        assertNull(w.finish(21));
        assertTrue(w.accepts(FIRST,21));
        assertFalse(w.accepts(OTHER,22));
        assertFalse(w.accepts(FIRST,20));
        assertTrue(w.accepts(FIRST,21+SlippingSteel.WINDOW-1));
        assertFalse(w.accepts(FIRST,21+SlippingSteel.WINDOW));
        w.finish(21+SlippingSteel.WINDOW);
        w.watch(OTHER,89);assertEquals(OTHER,w.finish(89));
        w.tear(OTHER);assertFalse(w.accepts(OTHER,89));
    }
    private static int round(RailLesson f,boolean avoid,boolean late){
        int state=WAIT;
        for(int age=0;age<=f.hit+7;age++){
            int t=age-f.hit;
            boolean move=avoid && t>=-8 && (!late || t<0);
            double x=move && f.side>0?1.18:0,y=move && f.action==Cut.JUMP?.78:0;
            double h=move && f.action==Cut.DUCK?1.5:1.8;
            state=judge(state,f,age,Vec3.ZERO,new Vec3(x,y,0),body(x,y,h),y==0);
        }
        return state;
    }
    @Test void steppingBackEarlyIsNotSafe(){
        for(var f:values()){
            assertEquals(ARMED,round(f,true,false),f.name);
            assertEquals(CONTACT,round(f,false,false),f.name);
            assertEquals(CONTACT,round(f,true,true),f.name);
            var side=new Vec3(1,0,0);
            assertEquals(EARLY,judge(WAIT,f,f.hit-15,Vec3.ZERO,side,body(1,0,1.8),true));
            assertEquals(AWAY,judge(ARMED,f,f.hit-1,Vec3.ZERO,side.scale(3),body(3,0,1.8),true));
            assertEquals(CONTACT,judge(CONTACT,f,f.hit,Vec3.ZERO,side,body(1,0,1.8),true));
        }
    }
}