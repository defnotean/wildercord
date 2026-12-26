package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.SectRole.Period.*;
import static org.junit.jupiter.api.Assertions.*;

final class SectRoleTest {
    private static final Path ASSETS=Path.of("src/main/resources/assets/wildercord");

    @Test void occupationsAndSchoolsHaveStableSavedNames(){
        for(int i=0;i<MastersRules.SCHOOLS;i++)assertEquals(i,SectRole.school(MastersRules.schoolId(i)));
        for(SectRole role:SectRole.values()){
            assertSame(role,SectRole.get(role.ordinal()));
            assertSame(role,SectRole.read(role.id()));
        }
        assertSame(SectRole.NOVICE,SectRole.get(-1));
        assertSame(SectRole.NOVICE,SectRole.get(Integer.MAX_VALUE));
        assertSame(SectRole.NOVICE,SectRole.read("missing"));
    }

    @Test void courtyardFollowsTheSunIncludingClockChanges(){
        assertSame(DRILL,at(24000));
        assertSame(DRILL,at(5499));
        assertSame(READING,at(5500));
        assertSame(READING,at(8499));
        assertSame(DRILL,at(8500));
        assertSame(SUPPER,at(11700));
        assertSame(VIGIL,at(13900));
        assertSame(VIGIL,at(-1));
    }

    @Test void everyClassHasDistinctSilksAndEverySchoolCanFinishItsForm() throws Exception {
        for(var role:SectRole.values()){
            var id=role.id();
            var textures=new HashSet<String>();
            var moves=new HashSet<String>();
            var file=ASSETS.resolve("animations/entity/folk/"+id+".animation.json");
            var anim=JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonObject("animations");
            var prefix="animation."+id+".";
            for(var key:new String[]{"idle","walk","talk","greet","vigil"})assertTrue(anim.has(prefix+key),id);
            for(int i=0;i<MastersRules.SCHOOLS;i++){
                var school=MastersRules.schoolId(i);
                String suffix=i==0?"":"_"+school;
                byte[] bytes=Files.readAllBytes(ASSETS.resolve("textures/entity/folk/"+id+suffix+".png"));
                assertTrue(textures.add(java.util.Base64.getEncoder().encodeToString(bytes)),school+" "+id);
                var work=anim.getAsJsonObject(prefix+(role.sword()?"form_"+school:"work"));
                assertNotNull(work);
                if(role.sword()){
                    assertEquals(4.8,work.get("animation_length").getAsDouble());
                    assertTrue(moves.add(work.get("bones").toString()),id+" "+school);
                }
            }
        }
    }
}
