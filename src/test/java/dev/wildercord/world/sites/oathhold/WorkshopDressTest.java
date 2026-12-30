package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class WorkshopDressTest {
    @org.junit.jupiter.api.BeforeAll static void boot(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    @Test void fourOutfitsPreserveTheFacesAndTheOther938Workers(){
        var clothes=java.util.Map.of(
            "Ophelia Quinn Mariner","city_townsfolk_chime_1",
            "Petra Mira Oakenshield","city_sweeper_satchel_1",
            "Dorian Barleycorn","city_townsfolk_striker_2",
            "Matthias Greymantle","city_sweeper_brush_2");
        Set<String> names=new HashSet<>();
        for(var f:GuildHand.ALL){
            var p=f.post();
            var job=p.archetype();
            var who=OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),job);
            int style=CityDress.outfit(who,p.lx(),p.ly(),p.lz());
            String rig=CityDress.rig(job,style,f);
            assertEquals(clothes.getOrDefault(f.name(),CityDress.rig(job,style)),rig,f.name());
            if(CityDress.workshop(f)==null)continue;
            assertTrue(names.add(f.name()));
            assertEquals(CityDress.rig(job,style^1),CityDress.rig(job,style^1,f));
            assertEquals(CityDress.rig(job,style),CityDress.rig(job,style,null));
            var other=OathholdCitizenRules.Archetype.PRIEST_CLERIC;
            assertEquals(CityDress.rig(other,style),CityDress.rig(other,style,f));
            assertEquals(switch(f.name()){
                case "Ophelia Quinn Mariner" -> 396;
                case "Petra Mira Oakenshield" -> 889;
                case "Dorian Barleycorn" -> 980;
                case "Matthias Greymantle" -> 1018;
                default -> -1;
            },CityDress.palette(who.skinTone(),style),rig);
            var home=java.nio.file.Path.of("src/main/resources/assets/wildercord");
            for(String file:new String[]{"models/entity/folk/"+rig+".geo.json",
                "animations/entity/folk/"+rig+".animation.json","textures/entity/folk/"+rig+".png"})
                assertTrue(java.nio.file.Files.isRegularFile(home.resolve(file)),file);
        }
        assertEquals(clothes.keySet(),names);
        assertEquals(938,GuildHand.ALL.size()-names.size());
    }
}
