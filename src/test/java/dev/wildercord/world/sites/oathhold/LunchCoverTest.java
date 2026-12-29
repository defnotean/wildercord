package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Temperament;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.LunchCover.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class LunchCoverTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static CityHours.Rhythm rota(CivicRoads.Home h,int n){
        var id=new UUID(h.post,n);
        return CityHours.make(h,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
            Temperament.innate(id,SOCIABILITY),false,false);
    }

    @Test void noPretendLunchAtAGrainStoreOrMissingKitchen(){
        for(var block:new net.minecraft.world.level.block.Block[]{FURNACE,SMOKER,CAKE,CAMPFIRE})
            assertTrue(serves(block.defaultBlockState()));
        for(var block:new net.minecraft.world.level.block.Block[]{AIR,WATER,BARREL,HAY_BLOCK,CHEST,CRAFTING_TABLE})
            assertFalse(serves(block.defaultBlockState()));
        int sites=0,bypassed=0;
        var jobs=new HashSet<String>();
        for(var visitor:CivicRoads.all()){
            var owner=visitor.friend();
            if(owner==null || !CounterRelief.separate(visitor,owner,owner.dinner))continue;
            if(counter(owner)){
                assertEquals(CivicRoads.Place.KITCHEN,owner.dinner.place);
                assertTrue(owner.dinner.last()>=2 && owner.dinner.last()<=42);
                for(int i=0;i<=owner.dinner.last();i++)assertNotEquals(owner.dinner.step(i),visitor.visit.end());
                jobs.add(owner.role);sites++;
            }else bypassed++;
        }
        assertTrue(sites>2500 && bypassed>300);
        assertEquals(8,jobs.size());
    }

    @Test void enoughTimeForTheOwnerToQueueEatAndReturnAndTheVisitorToGetHome(){
        var g=CivicRoads.find(-420,1,645,FISHMONGER_SAILOR);
        var d=CivicRoads.find(-416,1,641,FISHMONGER_SAILOR);
        var r=CivicRoads.find(-420,1,668,CLOTHIER_TAILOR);
        var helper=rota(g,62);
        var owner=rota(d,56);
        var neighbour=rota(r,514);
        int start=4860,meet=start+60;
        assertTrue(CounterRelief.separate(g,d,d.dinner));
        assertEquals(r.dinner.end(),d.dinner.end());
        assertEquals(VISIT,helper.plan(start,false,false,19,13));
        assertEquals(DUTY,owner.plan(start,false,false,19,13));
        assertEquals(DINNER,owner.plan(start+369,false,false,19,13));
        assertEquals(DINNER,neighbour.plan(start+282,false,false,19,13));
        assertTrue(helper.free(meet));
        assertFalse(owner.free(meet));
        int span=budget(g,helper,d,owner,meet);
        int there=CivicCommute.walk(d.dinner,0,owner.pace());
        int home=CivicCommute.walk(g.visit,0,helper.pace());
        assertTrue(span>=160+2*there+CounterQueue.allowance(d.dinner,true)+86+74);
        assertTrue(TwoLoaves.canBreak(helper,meet,span+home));
        assertEquals(VISIT,helper.plan(meet+span+home,false,false,27,19));
        assertEquals(DINNER,helper.plan(start+1781,false,false,29,23));
        assertEquals(0,budget(g,helper,d,owner,start-905));
        assertEquals(0,budget(g,helper,d,owner,start+225));
        assertEquals(0,budget(d,owner,g,helper,meet));
        // A helper with an earlier lunch cannot volunteer at the cost
        // of their own break, even when already at the correct post.
        for(int i=1;i<24000;i++){
            var early=rota(g,i);
            if(!early.free(meet) || early.plan(meet,false,false,19,13)!=VISIT ||
                    early.plan(meet+span,false,false,19,13)!=DINNER)continue;
            assertEquals(0,budget(g,early,d,owner,meet));
            return;
        }
        fail("no competing free morning");
    }
}
