package dev.wildercord.pet;

import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RuskBondTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void neverSpendTwoMealsAtOneSunrise(){
        var bond=RuskBond.PIER;
        assertSame(bond,bond.dine(1));
        bond=bond.walk(true);
        for(int day=0;day<12;day++){
            bond=bond.dine(day);
            assertEquals(Math.min(day+1,7),bond.trust());
            assertSame(bond,bond.dine(day));
            assertSame(bond,bond.dine(day-1));
            var atHome=bond.walk(false);
            assertSame(atHome,atHome.dine(day+1));
            assertEquals(bond,atHome.walk(true));
        }
    }

    @Test void realDangerAndARestBetweenRescues(){
        assertSame(RuskBond.PIER,RuskBond.PIER.save(0,30,true,1));
        for(int trust=0;trust<=7;trust++){
            var bond=new RuskBond(true,trust,22,0,0);
            int reach=trust<3?6:trust<7?8:11;
            assertEquals(reach,bond.reach());
            assertSame(bond,bond.save(51,46,true,0));
            assertSame(bond,bond.save(51,30,false,0));
            assertSame(bond,bond.save(51,30,true,reach*reach+.003));
            var saved=bond.save(51,45,true,reach*reach);
            assertEquals(1,saved.rescues());
            assertEquals(7+trust*2,saved.seconds());
            assertEquals(51+1200-80*trust,saved.safeAfter());
            var after=saved.walk(false).walk(true).dine(23);
            assertSame(after,after.save(saved.safeAfter()-1,0,true,4));
            assertEquals(2,after.save(saved.safeAfter(),0,true,4).rescues());
            var json=RuskBond.CODEC.encodeStart(JsonOps.INSTANCE,after).getOrThrow();
            assertEquals(after,RuskBond.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
            json.getAsJsonObject().addProperty("trust",8);
            assertFalse(RuskBond.CODEC.parse(JsonOps.INSTANCE,json).isSuccess());
        }
    }

    @Test void aScentWaitsForTheTraveller(){
        var p=new Vec3(-1700,80,2670);
        assertTrue(Scent.close(p,p.add(-2,2,1)));
        assertFalse(Scent.close(p,p.add(.24,3,0)));
        assertFalse(Scent.close(p,p.add(3,0,0)));
        var far=p.add(-1000000,21,1000000);
        assertTrue(Scent.hint(p,far).startsWith("southwest"));
        assertTrue(Scent.hint(p,p.add(0,-3,-10)).startsWith("north"));
        assertTrue(Scent.hint(p,p.add(0,-3,-10)).endsWith("3 below"));
        assertEquals("overhead",Scent.hint(p,p.add(0,8,1)));
        assertTrue(Scent.hint(p,p.add(17,2,0)).startsWith("east"));
        for(int t=0;t<=7;t++){
            var lead=Scent.lead(p,far,t).subtract(p);
            assertEquals(4.375+.244*t,lead.horizontalDistance(),.0001);
            assertEquals(-lead.x,lead.z,.001);
            assertEquals(p.add(0,-2,0),Scent.lead(p,p.add(0,-155,0),t));
            assertEquals(p,Scent.lead(p,p,t));
        }
    }
}
