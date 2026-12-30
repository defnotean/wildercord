package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.UUID;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;

class CityHoursTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void aSavedBreakCannotExcuseAWholeShift(){
        for(var slot:java.util.List.of(STROLL,SHOP,VISIT,BREAKFAST,DINNER,SUPPER))
            assertSame(slot,CityHours.Task.finished(slot.name()));
        for(String key:new String[]{"","DUTY","BEAT","SLEEP","FIGHT","LEAVE","READ","21","unknown"})
            assertNull(CityHours.Task.finished(key));
    }
    @Test void oneStableDayAndOneRealWeeklyBreak(){
        var starts=new HashSet<Integer>();
        var samples=new HashSet<String>();
        int watch=0,late=0;
        for(var h:CivicRoads.all()){
            var id=new UUID(7653421,CityHours.mix(h.post));
            var p=CityHours.make(h,id,42,57,70,false,false);
            assertEquals(p,CityHours.make(h,id,42,57,70,false,false));
            assertTrue(p.phase(0)>=0 && p.phase(0)<24000);
            assertEquals(p.phase(101),p.phase(24000+101));
            assertEquals(p.phase(-3),p.phase(23997));
            assertTrue(p.pace()>=135 && p.pace()<180);
            assertTrue(p.wakeful()>=14500 && p.wakeful()<=18960);
            assertTrue(p.sleeping(p.dawn()-13));
            assertEquals(SLEEP,p.plan(p.dawn()-12,true,true,88,89));
            assertEquals(DRESS,p.plan(p.dawn(),false,false,17,18));
            assertEquals(BREAKFAST,p.plan(p.dawn()+p.work()-8,false,false,0,0));
            assertEquals(WASH,p.plan(p.dawn()+241,false,false,0,0));
            assertEquals(SUPPER,p.plan(p.dawn()+p.wakeful()-50,false,false,0,0));
            assertEquals(RECOVER,p.plan(p.dawn()+p.work()+235,false,true,14,33));
            assertEquals(DINNER,p.plan(p.dawn()+p.lunch()+238,false,false,15,22));
            int away=0;
            for(int d=0;d<7;d++)if(p.free(d*24000L+p.dawn()))away++;
            assertTrue(away>=1 && away<=2);
            samples.add(p.dawn()+" "+p.weekDay()+" "+p.work()+" "+p.tea()+" "+p.lunch());
            starts.add(p.lunch());
            if(p.watch()){watch++;if(p.night())late++;}
        }
        assertTrue(samples.size()>13000 && starts.size()>1850,"calendars "+samples.size()+" starts "+starts.size());
        assertEquals(776,watch);
        assertTrue(late>220 && late<370);
    }
    @Test void ticketHoldersSeeTheLatePerformanceAndStillSleep(){
        var room=CivicRoads.all().iterator().next();
        var dawns=new HashSet<Integer>();
        int missed=0;
        for(int i=1;i<=1200;i++){
            var first=CityHours.make(room,new UUID(23,i),43,72,50,true,false);
            if(first.plan(16900,false,false,69,73)!=DUTY)missed++;
            var last=first.lateCurtain();
            dawns.add(last.dawn());
            assertEquals(first.wakeful(),last.wakeful());
            for(int t:new int[]{2100,12400,16900,17520})
                assertEquals(DUTY,last.plan(t,false,false,69,73));
            assertEquals(SUPPER,last.plan(last.dawn()+last.wakeful()-224,false,false,69,73));
            assertEquals(SLEEP,last.plan(20900,false,false,69,73));
            assertEquals(BREAKFAST,last.plan(last.dawn()+last.work()-1,false,false,69,73));
        }
        assertTrue(missed>30 && dawns.size()>400);
    }
    @Test void injuredResidentsAndWorkingStagesHaveDistinctResponsibilities(){
        var home=CivicRoads.all().iterator().next();
        var id=new UUID(0,13);
        var show=CityHours.make(home,id,30,85,14,true,false);
        long start=show.dawn();
        for(int day=0;day<7;day++){
            assertFalse(show.free(start+day*24000L));
            assertEquals(DUTY,show.plan(start+day*24000L+8800,true,true,74,99));
            assertEquals(SLEEP,show.plan(start+day*24000L+20110,false,false,0,0));
        }
        assertEquals("06:00",CityHours.clock(0));
        assertEquals("18:00",CityHours.clock(12000));
        assertEquals("00:00",CityHours.clock(18000));
        for(var task:values())assertSame(task,CityHours.Task.read((1200001L<<6)|task.ordinal()));
    }
}
