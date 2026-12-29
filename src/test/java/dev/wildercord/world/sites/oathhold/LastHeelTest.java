package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.Temperament;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CivicRoads.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.LastHeel.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static org.junit.jupiter.api.Assertions.*;

class LastHeelTest {
    private static final UUID IVOR=new UUID(5601,10),GISELLE=new UUID(5602,48),GUEST=new UUID(914,2);
    private static CityHours.Rhythm hours(Home h,UUID id){
        return CityHours.make(h,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
            Temperament.innate(id,SOCIABILITY),false,false);
    }
    private static LastHeel reload(LastHeel plan){
        var json=CODEC.encodeStart(JsonOps.INSTANCE,plan).getOrThrow();
        return CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
    }
    @Test void sameStairsSeparateDoorsNeitherBlocksTheWayPast(){
        int pairs=0;
        for(var home:CivicRoads.all()){
            var pal=home.friend();
            if(pal==null)continue;
            var where=landing(home,pal);
            if(where==null)continue;
            var a=local(where.mine());
            var b=local(where.theirs());
            assertEquals(a.getY(),b.getY());
            assertTrue(a.distSqr(b)>=1 && a.distSqr(b)<=2);
            var m=new LastHeel(1,743,12433,14442,where.mine(),true,GISELLE,"Giselle",GUEST,MEET);
            var n=new LastHeel(1,743,12500,14442,where.theirs(),false,IVOR,"Ivor",NONE,MEET);
            assertTrue(m.valid(home));assertTrue(n.valid(pal));
            assertFalse(m.valid(pal));assertFalse(n.valid(home));
            assertTrue(m.matches(n,IVOR,GISELLE));
            pairs++;
        }
        assertTrue(pairs>100);
        System.out.println("LANDING "+pairs+" mapped directional pairs before occupation, hours and consent");
    }
    @Test void twoWorkingBakersHaveTimeForARealVisitAndCanWalkHomeForSupper(){
        var left=find(-26,1,609,BAKER_COOK);
        var right=find(-26,1,614,BAKER_COOK);
        var h=hours(left,IVOR);
        var g=hours(right,GISELLE);
        assertSame(left.friend(),right);
        assertSame(right.friend(),left);
        int start=8480;
        assertEquals(DUTY,h.plan(start-100,false,false,19,13));
        assertEquals(SHOP,h.plan(start,false,false,20,15));
        assertTrue(MarketHours.room(h,start,SHOP,true)>840);
        assertEquals(DUTY,g.plan(start,false,false,20,15));
        long until=close(left,h,right,g,start);
        assertEquals(13654,bell(h,start));assertEquals(13617,bell(g,start));
        assertEquals(15203,until);
        assertEquals(0,close(left,h,right,g,13475));
        assertEquals(SUPPER,h.plan(bell(h,start),false,false,30,22));
        assertEquals(SUPPER,g.plan(bell(g,start),false,false,30,22));
        var spot=landing(left,right);
        assertEquals(pack(-104,11,603),spot.mine());
        assertEquals(pack(-105,11,604),spot.theirs());
    }
    @Test void aSharedMealNeedsBothMatchingTicketsAndAChoiceCannotBeReplayed(){
        var h=find(-26,1,609,BAKER_COOK);
        var g=find(-26,1,614,BAKER_COOK);
        var order=new LastHeel(27,7584,13654,15168,h.sleep.end(),true,NONE,"",NONE,LOOK);
        var alone=reload(order.advice(GUEST,false));
        assertEquals(OWN,alone.state());
        assertEquals(alone,alone.advice(IVOR,true));
        assertTrue(alone.reserved());
        var where=landing(h,g);
        var a=reload(new LastHeel(27,7584,13654,15168,where.mine(),true,GISELLE,"Giselle",GUEST,MEET));
        var b=reload(new LastHeel(27,7584,13617,15168,where.theirs(),false,IVOR,"Ivor",NONE,MEET));
        assertFalse(a.tonight(13653));
        assertTrue(a.tonight(13654));
        assertFalse(a.tonight(15169));
        assertFalse(b.reserved());
        assertTrue(a.matches(b,IVOR,GISELLE));
        assertFalse(a.matches(b,GUEST,GISELLE));
        assertFalse(a.matches(b,IVOR,GUEST));
        assertFalse(a.matches(null,IVOR,GISELLE));
        assertFalse(a.matches(b.finish(MISSED),IVOR,GISELLE));
        var done=reload(a.finish(SHARED));
        assertFalse(done.matches(b,IVOR,GISELLE));
        assertFalse(done.reserved());
        assertTrue(done.answer().contains("Giselle"));
        assertEquals(done,done.advice(IVOR,false));
        assertTrue(a.finish(ALONE).answer().contains("alone"));
        assertFalse(a.finish(MISSED).tonight(13664));
    }
}
