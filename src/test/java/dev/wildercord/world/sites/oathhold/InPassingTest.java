package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import java.util.EnumMap;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.InPassing.*;

class InPassingTest {
    private static final UUID HOME=new UUID(14117,4849),P=new UUID(222,961),OTHER=new UUID(171,42);
    @BeforeAll static void ready(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private LifeHistory note(LifeHistory h,LifeHistory.Event e,String message,long time){
        return h.learn(HOME,new LifeHistory.Memory(P,OTHER,e,message,BlockPos.ZERO,time,0));
    }
    private InPassing why(LifeHistory h,long now){return forGuest(h,HOME,P,now,49,64,32,false);}
    @Test void doNotThankTheWitnessOrRepeatTheSameInvitation(){
        var paid=note(LifeHistory.EMPTY,HELP,"paid bread",115);
        assertEquals(LOAF,why(paid,724));
        assertNull(forGuest(paid,HOME,OTHER,724,95,86,69,false));
        var seen=note(paid,INVITED,"walk to the water",995);
        assertNull(why(seen,996));
        assertNull(why(seen,96000));
        assertNull(why(note(seen,RESCUE,"the wall",69900),70000));
        assertEquals(AFTERCARE,why(note(seen,RESCUE,"the wall",69900),81400));
        assertNull(why(note(paid,HARM,"blow",676),2144));
        assertNull(why(note(paid,REFUSED,"space outside",676),5400));
    }
    @Test void watchThePersonAndWhatActuallyHappened(){
        var gift=note(LifeHistory.EMPTY,GIFT,"bread for supper",3200);
        assertNull(why(gift,3257));
        assertEquals(GARDEN,why(gift,6483));
        assertEquals(BAKER,forGuest(gift,HOME,P,9420,44,61,27,true));
        var joke=note(LifeHistory.EMPTY,SHARED,"shared laugh",2020);
        assertNull(why(joke,2877));
        assertNull(forGuest(joke,HOME,P,15000,27,57,87,false));
        assertEquals(JOKE,why(joke,21400));
        assertNull(why(joke,321000));
        assertEquals(PEACE,why(note(LifeHistory.EMPTY,APOLOGY,"sorry at the door",587),4380));
        assertNull(why(note(LifeHistory.EMPTY,MET,"in the street",80),92000));
    }
    @Test void aSecondOutingFollowsRealTimeSpentTogether(){
        var first=note(LifeHistory.EMPTY,RESCUE,"street",500);
        var offered=note(first,INVITED,"walk to the garden",1600);
        var actual=note(offered,TRIP,"break at the garden",2531);
        assertNull(why(actual,47612));
        assertNull(why(offered,112531));
        assertEquals(MISSED,why(actual,112531));
    }
    @Test void censusChecksTheCalendarAndNotJustTheAddress(){
        int checked=0,ready=0,protectedPost=0;
        var sites=new EnumMap<CivicRoads.Place,Integer>(CivicRoads.Place.class);
        for(var h:CivicRoads.all()){
            if(h.lease())continue;
            var a=CityHours.make(h,new UUID(311,h.post),52,33,59,false,Archetype.ofId(h.role).essential);
            int n=h.leisure.last();
            if(CivicRoads.x(h.post)==643 && CivicRoads.z(h.post)==-943)
                System.out.println("SHORT ROAD tenant "+h.role+" "+n+" "+h.leisure.place+
                    " at "+CivicRoads.x(h.leisure.end())+" "+CivicRoads.z(h.leisure.end()));
            assertFalse(room(a,a.dawn()-358,n,32,24));
            assertFalse(room(a,a.dawn()+a.work()+221,n,94,4));
            assertFalse(room(a,a.dawn()+a.work()+221,n,24,85));
            assertFalse(room(a,a.dawn()+a.lunch()+600,200,23,32));
            checked++;
            if(a.watch() || a.essential()){
                assertFalse(room(a,a.dawn()+a.work()+551,n,22,22));
                protectedPost++;
                continue;
            }
            for(int day=0;day<7;day++){
                int sky=day*24000+a.dawn()+a.work()+72;
                if(a.plan(sky,false,false,23,22)!=CityHours.Task.DUTY || !room(a,sky,n,23,22))continue;
                sites.merge(h.leisure.place,1,Integer::sum);
                ready++;break;
            }
        }
        System.out.println("SHORT ROAD mapped "+checked+" protected "+protectedPost+" fit "+ready+" "+sites);
        assertTrue(ready>1300 && protectedPost>500 && sites.size()>=3,sites.toString());
    }
}
