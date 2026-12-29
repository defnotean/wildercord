package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.CounterRelief.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static org.junit.jupiter.api.Assertions.*;

class CounterReliefTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void helpersMustAlreadyHaveAVisitAndLeaveTheWayHomeClear(){
        int clear=0,shortEnough=0,across=0;
        var posts=new HashSet<Integer>();
        var jobs=new HashSet<String>();
        for(var person:CivicRoads.all()){
            var host=person.friend();
            if(host==null)continue;
            boolean clearPath=true;
            for(int i=0;i<=host.sleep.last();i++)if(person.visit.end()==host.sleep.step(i))clearPath=false;
            if(!separate(person,host)){
                if(person.role.equals(host.role) && person.visit.place==CivicRoads.Place.COLLEAGUE && !clearPath)across++;
                continue;
            }
            clear++;assertTrue(clearPath);
            assertEquals(host.role,person.role);
            assertTrue(ofId(host.role).merchant);
            assertFalse(ofId(host.role).essential || person.lease() || host.lease());
            var hours=CityHours.make(host,new UUID(355,host.post),58,50,51,false,false);
            if(span(host,hours)<=2200){
                shortEnough++;
                posts.add(host.post);jobs.add(host.role);
            }
        }
        assertTrue(clear>3000 && across>1000 && shortEnough>2500);
        assertEquals(8,jobs.size());
        System.out.println("RELIEF mapped clear approaches "+clear+", within span "+shortEnough+
            ", distinct posts "+posts.size()+", roles "+jobs.size()+" before checking real shifts or authored roles");
    }
    private static LifeHistory.Tie friend(int trust,int fear,int resentment){
        return new LifeHistory.Tie(UUID.randomUUID(),trust,0,0,0,resentment,fear,0,0,0);
    }
    @Test void realTrustCanChangeACautiousAnswerButNeitherPersonIsForced(){
        var strangers=friend(0,0,0);
        var familiar=friend(18,0,0);
        assertFalse(willing(37,35,strangers,strangers));
        assertTrue(willing(37,35,familiar,strangers));
        assertFalse(willing(78,80,familiar,friend(10,8,0)));
        assertFalse(willing(91,96,friend(50,0,16),familiar));
    }

    private CityHours.Rhythm hours(CivicRoads.Home h,int n,boolean authored,boolean essential){
        var id=new UUID(h.post,n);
        return CityHours.make(h,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
            Temperament.innate(id,SOCIABILITY),authored,essential);
    }
    @Test void aVisitMustFitBothCalendarsAndAFullWalkInEachDirection(){
        var helper=CivicRoads.find(-420,1,645,FISHMONGER_SAILOR);
        var owner=CivicRoads.find(-416,1,641,FISHMONGER_SAILOR);
        assertTrue(separate(helper,owner));
        int start=1760;
        for(int t=1;t<=1000;t++){
            var a=hours(helper,t,false,false);
            var id=new UUID(helper.post,t);
            if(Temperament.innate(id,COMPASSION)+Temperament.innate(id,LOYALTY)<94 ||
                    a.plan(start,false,false,19,13)!=VISIT || !a.free(start))continue;
            for(int k=1;k<=100;k++){
                var b=hours(owner,k,false,false);
                int active=span(owner,b);
                if(!fits(a,b,start,active+130) || b.plan(start,false,true,19,13)!=RECOVER)continue;
                assertTrue(fits(a,b,start+75,active));
                assertFalse(fits(b,a,start,active));
                assertFalse(fits(a,b,start,2500));
                assertFalse(fits(a,b,start-a.phase(start)+a.lunch(),active));
                assertFalse(fits(a,b,start-b.phase(start)+b.wakeful()+1,active));
                assertFalse(fits(a,hours(owner,k,true,false),start,active));
                assertFalse(fits(a,hours(owner,k,false,true),start,active));
                assertTrue(active>REST+2*owner.sleep.last()/b.speed());
                System.out.println("RELIEF visitor "+t+" owner "+k+" budget "+active+" clocks "+a+" "+b);
                return;
            }
        }
        fail("Missing natural visit before lunch");
    }
}
