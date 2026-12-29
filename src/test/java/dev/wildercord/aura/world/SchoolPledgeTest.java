package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.Petition;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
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
        int count=0;
        for(var person:SectCast.ROLL)if(person.rank.sword()){
            var form=DiscipleForm.of(person);
            int duration=form.period(DiscipleLife.initial(person));
            assertTrue(SchoolCircle.BELL-18-5*2>=duration,person.toString());
            for(int school=0;school<16;school++)for(int skill:new int[]{DiscipleLife.initial(person),100})
                for(int power:new int[]{1,skill})for(int order=0;order<6;order++){
                    long first=19_000_000L+18+order*2;
                    int pace=order%2==0?0:15;
                    long value=PracticeClock.inClass(first,form,school,pace,skill,power);
                    var start=PracticeClock.sample(value,first,0,form,school);
                    int n=start.duration();
                    assertTrue(PracticeClock.valid(value));
                    assertEquals(0,start.phase());
                    assertEquals(pace,start.accent());
                    assertTrue(n+18+order*2<SchoolCircle.BELL);
                    assertEquals(4.8,PracticeClock.sample(value,first+n-1,1,form,school).seconds(0),.0001);
                    count++;
                }
        }
        assertEquals(6144,count);
    }

    @Test void signedLessonsAndMealsFollowTheirOwnPetitions() throws Exception {
        var data=JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/wildercord/lang/en_us.json")))
            .getAsJsonObject();
        var chapters=new HashSet<String>();
        var starts=new HashSet<String>();
        for(int school=0;school<16;school++)for(boolean drill:new boolean[]{false,true})
            for(boolean returning:new boolean[]{false,true}){
                var house=MastersRules.schoolId(school);
                var story=SchoolCompany.scene(house,drill,returning);
                assertFalse(story.isEmpty());
                if(!chapters.add(story)){
                    assertTrue(returning);
                    continue;
                }
                var lines=new HashSet<String>();
                for(int i=0;i<7;i++){
                    String text=data.get("sect.wildercord.class."+story+"."+i).getAsString();
                    assertTrue(lines.add(text) && !text.isBlank() && text.length()<=56,story+" "+i);
                    if(i==0)assertTrue(starts.add(text),text);
                }
                for(int i=0;i<3;i++)assertNotNull(SchoolCompany.recall("class/"+story+"/"+i));
                assertNull(SchoolCompany.recall("class/"+story+"/3"));
            }
        assertEquals(48,chapters.size());
        assertNull(SchoolCompany.recall("class/foreign/0"));
        assertNull(SchoolCompany.recall("form/heels/0"));
    }

    @Test void aThirdSpeakerNeverAppearsInAnEmptySeat(){
        for(int i=0;i<4;i++){
            assertEquals(i%2,SchoolCompany.voice(i,false));
            assertEquals(i==2?2:i%2,SchoolCompany.voice(i,true));
            assertEquals(i,SchoolCompany.turn(SchoolCompany.at(i)));
            assertEquals(i-1,SchoolCompany.turn(SchoolCompany.at(i)-1));
            int next=i==3?SchoolCircle.BELL:SchoolCompany.at(i+1);
            assertTrue(next-SchoolCompany.at(i)>=55);
        }
        assertEquals(-1,SchoolCompany.turn(SchoolCircle.BELL));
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
