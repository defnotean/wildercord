package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.MastersRules;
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
