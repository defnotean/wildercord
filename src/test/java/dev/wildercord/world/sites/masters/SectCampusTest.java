package dev.wildercord.world.sites.masters;

import com.google.gson.JsonParser;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDay;
import dev.wildercord.aura.world.SectDuty;
import java.nio.file.Files;
import java.nio.file.Path;
import dev.wildercord.aura.world.SectRole;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SectCampusTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void everyDutyHasItsAnimationToolAndRoom() throws Exception {
        Path base=Path.of("src/main/resources/assets/wildercord");
        var errors=new HashSet<String>();
        var land=SchoolPlan.campus("ember");
        for(var c:SectCast.ROLL){
            var id=c.rig();
            var anim=JsonParser.parseString(Files.readString(base.resolve("animations/entity/folk/"+id+".animation.json")))
                .getAsJsonObject().getAsJsonObject("animations");
            String shape=Files.readString(base.resolve("models/entity/folk/"+id+".geo.json"));
            var seat=SectRoster.CLASS.get(c.ordinal());
            assertEquals(c.rank,seat.role());
            var plans=new HashSet<SectDay.Plan>();
            for(int seed=0;seed<28;seed++)for(int t=0;t<24000;t+=97)
                plans.add(SectDay.now(c,t,seed));
            var tasks=new HashSet<SectDuty>();
            for(var plan:plans){
                var duty=plan.duty();
                if(tasks.add(duty)){
                    String clip=duty==SectDuty.DRILL && c.rank.sword()?"form_ember":duty.clip;
                    if(!anim.has("animation."+id+"."+clip))errors.add(id+" has no "+clip);
                    if(duty!=SectDuty.DRILL && !duty.kit.isEmpty() && !shape.contains("\""+duty.kit+"\""))
                        errors.add(id+" needs "+duty.kit);
                }
                if(plan.place()==SectDay.Place.COURT){
                    var column=land.column(plan.x(),plan.z());
                    if(column==null || column.at(0)==null || column.at(0).isAir())
                        errors.add(id+" missing ground "+plan);
                    else for(int y=1;y<=2;y++){
                        var state=column.at(y);
                        if(state!=null && !state.isAir())errors.add(id+" "+duty+" "+plan.x()+"/"+plan.z()+" "+state);
                    }
                }
            }
            if(tasks.size()<4)errors.add(id+" only "+tasks);
        }
        assertTrue(errors.isEmpty(),errors.toString());
    }

    @Test void noScheduledBladeBetweenTheTwoClassmates(){
        var scene=SectDay.pair(SectDay.Incident.BOUT);
        for(int k=0;k<=2;k++)for(var seat:SectRoster.CLASS){
            var p=seat.drill();
            if(p.y()!=1)continue;
            int dx=p.x()-scene.taskX()-k*scene.dx();
            int dz=p.z()-scene.taskZ()-k*scene.dz();
            assertTrue(dx*dx+dz*dz>=9,"reserved "+p);
        }
    }

    @Test void gatesAndJettyHaveOpenWalkways(){
        for(int id=0;id<MastersRules.SCHOOLS;id++){
            String school=MastersRules.schoolId(id);
            var plan=SchoolPlan.campus(school);
            for(int side:new int[]{1,-1})for(int x:new int[]{20,34}){
                for(int z=-22;z<=-18;z++)check(plan,new SectRoster.Place(side*x,1,z),school+" shutters");
            }
            for(int x=24;x<=33;x++)check(plan,new SectRoster.Place(x,1,-23),school+" jetty");
        }
    }

    @Test void theEntireHouseSleepsAtMidnight(){
        for(var who:SectCast.ROLL){
            for(int d=0;d<16;d++)assertEquals(SectDuty.SLEEP,SectDay.now(who,24000L*d+21000,551).duty());
        }
    }

    @Test void eachSceneIsPairedAndResolves(){
        var seen=new HashSet<SectDay.Incident>();
        for(int day=0;day<8;day++){
            long now=24000L*day+9000;
            var incident=SectDay.incident(now,43);
            assertTrue(seen.add(incident));
            var pair=SectDay.pair(incident);
            for(int delta:new int[]{0,1100,2100}){
                var a=SectDay.now(pair.pupil(),now+delta,43);
                var b=SectDay.now(pair.witness(),now+delta,43);
                assertEquals(incident,a.event());
                assertEquals(a.event(),b.event());
                assertEquals(a.beat(),b.beat());
                assertNotEquals(a.duty(),b.duty());
                int d=Math.abs(a.x()-b.x())+Math.abs(a.z()-b.z());
                assertTrue(d>=2 && d<=4);
            }
        }
    }

    @Test void approachFitsTheLastTenColumns(){
        for(int low=-11;low<=6;low++){
            int last=low;
            for(int z=-31;z<=-21;z++){
                int next=SchoolCourtPiece.arrival(low,z);
                assertTrue(Math.abs(next-last)<=1,low+" "+z);
                last=next;
            }
            assertEquals(0,last);
        }
    }

    @Test void allOccupationsHaveSpaceAllDay(){
        Set<String> marks=new HashSet<>();
        for(int id=0;id<MastersRules.SCHOOLS;id++){
            String school=MastersRules.schoolId(id);
            var plan=SchoolPlan.campus(school);
            assertTrue(marks.add(SectSilk.of(school).crest()));
            assertTrue(plan.blocks>30000);
            for(var spot:dev.wildercord.aura.world.SectExchange.spots()){
                for(int i=0;i<=spot.width();i++)
                    check(plan,new SectRoster.Place(spot.x()+i,1,spot.z()),school+" meeting");
            }
            assertEquals(21,SectRoster.CLASS.size());
            for(var period:SectRole.Period.values()){
                var busy=new HashSet<SectRoster.Place>();
                for(var member:SectRoster.CLASS){
                    var at=switch(period){
                        case DRILL -> member.drill();
                        case READING -> member.study();
                        case SUPPER -> member.dinner();
                        case VIGIL -> member.night();
                    };
                    assertTrue(busy.add(at),at.toString());
                    check(plan,at,school+" "+period+" "+member.role());
                }
            }
            for(int z=-21;z<=31;z++)for(int x=-4;x<=4;x++)
                check(plan,new SectRoster.Place(x,1,z),school+" middle stair");
        }
    }

    private static void check(SchoolPlan plan,SectRoster.Place pos,String label){
        var c=plan.column(pos.x(),pos.z());
        assertNotNull(c,label+" no support "+pos);
        assertNotNull(c.at(pos.y()-1),label+" above air "+pos);
        for(int h=0;h<2;h++){
            var block=c.at(pos.y()+h);
            if(block!=null && !block.isAir())fail(label+" blocked "+pos+" "+block);
        }
    }
}
