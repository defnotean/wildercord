package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.Petition;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.SectPantry.Supply.*;
import static org.junit.jupiter.api.Assertions.*;

class SchoolPledgeTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void aGrantKeepsAHotMealAndNeverOverfillsTheLarder(){
        var pantry=new SectPantry();
        pantry.finish(3,SectPantry.Dish.FISH_CAKES);
        var other=pantry.at(4);
        var first=pantry.at(3);
        for(var p:Petition.ALL){
            var filling=SchoolPledge.food(p);
            var before=pantry.at(3);
            pantry.grant(3,filling);
            var after=pantry.at(3);
            assertEquals(before.deliveries()+1,after.deliveries());
            assertEquals(Math.min(96,before.wheat()+8),after.wheat());
            assertEquals(Math.min(96,before.water()+4),after.water());
            assertEquals(Math.min(96,before.count(filling)+4),after.count(filling));
            assertEquals(first.portions(),after.portions());
            assertEquals(first.dish(),after.dish());
        }
        for(int i=0;i<27;i++)pantry.grant(3,FISH);
        assertEquals(96,pantry.at(3).count(WHEAT));
        assertEquals(96,pantry.at(3).count(WATER));
        assertEquals(96,pantry.at(3).count(FISH));
        assertEquals(other,pantry.at(4));
    }

    @Test void evenOnTheLastMarkTheSlowestPupilCompletesAWholeForm(){
        for(var person:SectCast.ROLL)if(person.rank.sword()){
            int duration=DiscipleForm.of(person).period(DiscipleLife.initial(person));
            assertTrue(SchoolCircle.BELL-18-5*2>=duration,person.toString());
        }
    }

    @Test void onlyAFreshBowOnTheBellCounts(){
        int width=0;
        for(int tick=0;tick<=SchoolCircle.END;tick++){
            assertFalse(SchoolCircle.salute(tick,false,true));
            assertFalse(SchoolCircle.salute(tick,true,true));
            if(SchoolCircle.salute(tick,true,false))width++;
        }
        assertFalse(SchoolCircle.salute(SchoolCircle.BELL-1,true,false));
        assertTrue(SchoolCircle.salute(SchoolCircle.BELL,true,false));
        assertEquals(31,width);
    }

    @Test void signaturesArePermanentAndReturnVisitsWaitForDawn(){
        var first=new Friendship.Memory("4/yard").share(Friendship.Part.PLEDGE,12,18,0);
        assertFalse(first.available(Friendship.Part.PLEDGE,19));
        var again=first.share(Friendship.Part.CLASS,7,18,0);
        assertEquals(19,again.affinity());
        assertFalse(again.available(Friendship.Part.CLASS,18));
        assertTrue(again.available(Friendship.Part.CLASS,19));
        assertTrue(again.available(Friendship.Part.PRACTICE,18));
        assertFalse(SchoolPledge.accepts(179));
        assertTrue(SchoolPledge.accepts(181));
        assertFalse(SchoolPledge.accepts(200));
    }
}
