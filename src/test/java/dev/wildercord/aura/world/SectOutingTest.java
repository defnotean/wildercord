package dev.wildercord.aura.world;

import com.mojang.serialization.JsonOps;
import dev.wildercord.aura.world.Friendship.Memory;
import dev.wildercord.aura.world.Friendship.Outing;
import dev.wildercord.aura.world.Friendship.Part;
import dev.wildercord.aura.world.SectOuting.Job;
import dev.wildercord.aura.world.SectPantry.Dish;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SectOutingTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void olderBooksKeepTheirAppointmentsGiftsAndTraining(){
        var prior=new Memory("home",18,1,6,1,3,4,2,5,2);
        var old=Memory.CODEC.encodeStart(JsonOps.INSTANCE,prior).getOrThrow().getAsJsonObject();
        old.remove("outings");
        var read=Memory.CODEC.parse(JsonOps.INSTANCE,old).getOrThrow();
        assertEquals(prior,read);
        for(var kind:Outing.values()){
            assertTrue(read.available(kind,6));
            assertFalse(read.available(kind,5));
            read=read.spend(kind,6);
            assertSame(read,read.spend(kind,6));
            assertSame(read,read.spend(kind,4));
            var encoded=Memory.CODEC.encodeStart(JsonOps.INSTANCE,read).getOrThrow();
            assertEquals(read,Memory.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow());
        }
        assertEquals(45,read.affinity());
        assertEquals(3,read.practices());
        assertEquals(4,read.defences());
        assertEquals(2,read.gifts());
        assertEquals(2,read.request());
        assertEquals(5,read.walks());
        assertTrue(read.available(Part.MEAL,6));
        assertTrue(read.available(Part.STARS,6));
        assertTrue(read.available(Part.KITCHEN,6));
        var same=read.share(Part.KITCHEN,2,6,0);
        assertFalse(same.available(Outing.COOK,6));
        assertTrue(same.share(Part.MEAL,3,7,0).available(Outing.COOK,7));
        assertTrue(same.spend(Outing.SKY,7).available(Part.KITCHEN,7));
        assertFalse(same.spend(Outing.SKY,7).available(Outing.TABLE,6));
        assertTrue(new Memory("other").available(Outing.FIELD,6));
    }

    @Test void dailyRotaNamesEveryActualWorkerAndChangesWithTheSchool(){
        for(int campus:new int[]{-213,0,23,1483105})for(long day=-1;day<17;day++){
            String line=SectOutingTalk.rota(campus,day,false);
            var seen=new HashSet<Job>();
            for(var who:SectCast.ROLL){
                var errand=SectErrand.duty(who,day,campus);
                if(errand==SectErrand.NONE)continue;
                assertTrue(seen.add(Job.gather(errand)));
                assertTrue(line.contains(who.nameIn(campus)));
                assertEquals(errand,Job.gather(errand).errand);
            }
            assertEquals(4,seen.size());
            assertNotEquals(line,SectOutingTalk.rota(campus,day+1,false));
        }
    }

    @Test void shareOneServingAndRespectHungerAndTime(){
        var pantry=new SectPantry();
        var neighbor=pantry.at(-5);
        var guest=new DiscipleLife(SectCast.NOVICE,0);
        var stock=pantry.at(5);
        var meal=pantry.split(5,guest,4);
        assertEquals(Dish.FLATBREAD,meal);
        assertEquals(17,guest.food());
        assertEquals(meal.food,guest.food()-13+meal.food/2);
        assertEquals(stock.portions()-1,pantry.at(5).portions());
        assertEquals(stock.eaten()+1,pantry.at(5).eaten());
        assertEquals(neighbor,pantry.at(-5));
        assertEquals(Dish.NONE,pantry.split(5,guest,5));
        assertEquals(Dish.NONE,pantry.serve(5,guest,550));
        assertEquals(1,guest.meals());
        var reserved=pantry.reserve(5);
        assertEquals(Dish.BROTH,reserved);
        pantry.finish(5,reserved);
        assertEquals(Dish.BROTH,pantry.split(5,guest,1204));
        assertEquals(Dish.NONE,pantry.split(5,guest,3600));
        assertEquals(2,guest.meals());
        assertEquals(2,pantry.at(5).eaten());
    }

    @Test void theEveningDoesNotOverrideAnAppointmentOrCostASleeperANight(){
        for(int t:new int[]{11500,12000,12440}){
            assertTrue(SectOuting.enoughTime(Job.DUSK,t));
            assertFalse(SectOuting.enoughTime(Job.NIGHT,t));
        }
        assertTrue(SectOuting.window(Job.DUSK,13000));
        assertFalse(SectOuting.enoughTime(Job.DUSK,13000));
        assertTrue(SectOuting.enoughTime(Job.NIGHT,24000+15200));
        assertFalse(SectOuting.window(Job.NIGHT,18400));
        for(var person:SectCast.ROLL)for(int t=0;t<24000;t+=61){
            var work=SectDay.now(person,t,12345);
            if(work.event()!=SectDay.Incident.NONE || work.duty()==SectDuty.SLEEP || work.duty()==SectDuty.WATCH
                    || work.duty()==SectDuty.BELL || work.duty()==SectDuty.COOK)assertFalse(SectDay.canWatch(work));
        }
        assertEquals(0,SectOuting.step(.25,0,4));
        assertEquals(0,SectOuting.step(.25,2.5,1));
        assertEquals(0,SectOuting.step(3,.18,4));
        assertEquals(0,SectOuting.step(.3,.3,100));
        assertEquals(.28,SectOuting.step(.3,.28,9),1e-6);
    }

    @Test void eyesRiseToTheSkyAndBrieflyFollowTheVisitor(){
        for(var role:SectCast.ROLL)for(var job:new Job[]{Job.NIGHT,Job.DUSK}){
            float pitch=0;
            for(int beat=1;beat<=210;beat++){
                boolean turn=beat>=76 && beat<123;
                float next=SectOuting.followSky(job,pitch,beat,role.ordinal(),turn,-.3,2);
                assertTrue(Math.abs(next-pitch)<=3.301F);
                assertTrue(next>=-31 && next<=24);
                if(beat==53 || beat==172)assertTrue(job==Job.NIGHT?next< -23:next< -4 && next> -12);
                if(beat==106)assertEquals(8.5F,next,.2F);
                pitch=next;
            }
        }
    }

    @Test void personalLinesAreDistinctAndUseTheActualDish(){
        var voices=new HashSet<String>();
        for(var who:SectCast.ROLL)assertTrue(voices.add(SectOutingTalk.wish(who)));
        var asks=new HashSet<String>();
        for(var task:Job.values()){
            assertTrue(asks.add(SectOutingTalk.invitation(task)));
            int route=SectOutingTalk.START+task.ordinal();
            assertTrue(SectOutingTalk.accepts(route));
            assertFalse(TheBandage.accepts(route));
            assertFalse(SchoolPledge.accepts(route));
            assertFalse(CourtStory.accepts(route));
            if(task==Job.POT || task==Job.BOWL){
                for(var dish:Dish.values())if(dish!=Dish.NONE){
                    var subject=task.id()+"."+dish.id();
                    assertTrue(SectOutingTalk.reply(subject).contains(SectOutingTalk.food(dish)));
                }
            }else assertFalse(SectOutingTalk.reply(task.id()).isEmpty());
        }
        assertFalse(SectOutingTalk.accepts(55));
        assertFalse(SectOutingTalk.accepts(100));
        assertTrue(SectOutingTalk.reply("court.low_catch").isEmpty());
    }
}
