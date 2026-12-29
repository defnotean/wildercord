package dev.wildercord.folk;

import com.google.gson.JsonParser;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class CityDressTest {
    @org.junit.jupiter.api.BeforeAll static void prepare(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    @Test void eachResidentHasANameAndRecognizableOutfit(){
        var names=new HashSet<String>();
        var faces=new HashSet<String>();
        for(var at:OathholdPopulation.sampleAllPlannedCitizens()){
            var who=OathholdCitizenRules.identityFor(at.lx(),at.ly(),at.lz(),at.archetype());
            int fit=CityDress.outfit(who,at.lx(),at.ly(),at.lz());
            String rig=CityDress.rig(at.archetype(),fit);
            int palette=CityDress.palette(who.skinTone(),fit);
            assertTrue(names.add(who.givenName()),who.givenName());
            assertTrue(faces.add(rig+" "+palette),who.givenName());
            assertEquals(who.skinTone(),palette&3);
            assertEquals(fit,CityDress.outfit(who,at.lx(),at.ly(),at.lz()));
        }
        assertEquals(OathholdPopulation.countPlannedCitizens(),names.size());
        assertEquals(names.size(),faces.size());
    }

    @Test void skinToneIsIndependentOfEveryFirstName(){
        var choices=new java.util.HashMap<String,Set<Integer>>();
        for(int i=0;i<6000;i++){
            var who=OathholdCitizenRules.identityFor(2048+i,14,0,Archetype.GUILD_RECEPTIONIST);
            choices.computeIfAbsent(who.givenName().split(" ")[0],k->new HashSet<>()).add(who.skinTone());
        }
        assertEquals(64,choices.size());
        choices.forEach((name,tones)->assertEquals(Set.of(0,1,2,3),tones,name));
    }

    @Test void stableCutsAcrossOldNamesAndSkinChoices(){
        int a=CityDress.appearance("Wren Holm",127,6,37);
        int b=CityDress.appearance("Julian Stonehelm",127,6,37);
        assertEquals(1,a&1);
        assertEquals(0,b&1);
        assertEquals(a,CityDress.appearance("Wren Holm",127,6,37));
        assertEquals(3,CityDress.palette(-1,a)&3);
        assertEquals(CityDress.palette(0,a)&~3,CityDress.palette(3,a)&~3);
    }

    @Test void wholeCrowdHasPaintedMaterialBandsAndTheCorrectWorkLoop() throws Exception {
        var distinct=new HashSet<String>();
        var base=Path.of("src/main/resources/assets/wildercord");
        for(var role:Archetype.values())for(int i=0;i<4;i++){
            String id=CityDress.rig(role,i);
            var model=Files.readString(base.resolve("models/entity/folk/"+id+".geo.json"));
            assertTrue(distinct.add(model.replace(id,"")));
            var root=JsonParser.parseString(model).getAsJsonObject().getAsJsonArray("minecraft:geometry")
                .get(0).getAsJsonObject();
            var desc=root.getAsJsonObject("description");
            var sheet=ImageIO.read(base.resolve("textures/entity/folk/"+id+".png").toFile());
            assertEquals(desc.get("texture_width").getAsInt(),sheet.getWidth());
            assertEquals(desc.get("texture_height").getAsInt(),sheet.getHeight());
            var masks=new HashSet<Integer>();
            var parts=new HashSet<String>();
            for(var bone:root.getAsJsonArray("bones")){
                var b=bone.getAsJsonObject();
                assertTrue(parts.add(b.get("name").getAsString()),id);
                for(var box:b.getAsJsonArray("cubes")){
                    for(var size:box.getAsJsonObject().getAsJsonArray("size")){
                        double extent=size.getAsDouble();
                        assertTrue(extent>0 && extent<50,id);
                    }
                }
            }
            for(var side:List.of("left","right"))for(var limb:List.of("grip","fore","shin","foot"))
                assertTrue(parts.contains(limb+"_"+side),id);
            if(role==Archetype.GUILD_MASTER)assertTrue(parts.contains("cape"));
            if(role==Archetype.CITY_WATCHMAN)assertTrue(parts.contains("crest"));
            int step=sheet.getHeight()/4;
            for(var part:root.getAsJsonArray("bones"))for(var cube:part.getAsJsonObject().getAsJsonArray("cubes")){
                for(var face:cube.getAsJsonObject().getAsJsonObject("uv").entrySet()){
                    var tile=face.getValue().getAsJsonObject();
                    if(!tile.has("wildercord_dye"))continue;
                    int mask=tile.get("wildercord_dye").getAsInt();
                    masks.add(mask);
                    int x=tile.getAsJsonArray("uv").get(0).getAsInt();
                    int y=tile.getAsJsonArray("uv").get(1).getAsInt();
                    assertTrue(y+tile.getAsJsonArray("uv_size").get(1).getAsInt()<=step,id);
                    for(int band=0;band<4;band++)assertEquals(255,sheet.getRGB(x,y+band*step)>>>24,id);
                }
            }
            assertEquals(Set.of(0,2,4,6,8),masks,id);
            var clips=JsonParser.parseString(Files.readString(base.resolve("animations/entity/folk/"+id+".animation.json")))
                .getAsJsonObject().getAsJsonObject("animations");
            String prefix="animation."+id+".";
            for(var anim:clips.entrySet()){
                for(var part:anim.getValue().getAsJsonObject().getAsJsonObject("bones").keySet())
                    assertTrue(parts.contains(part),id+" orphan motion "+part);
            }
            for(var name:List.of("sleep","idle","work","greet","talk","walk","hush","gasp","cheer"))assertTrue(clips.has(prefix+name),id);
            if(role!=Archetype.PRIEST_CLERIC && role!=Archetype.GUILD_RECEPTIONIST
                    && role!=Archetype.GUILD_MASTER && role!=Archetype.ARENA_PROMOTER){
                for(var key:List.of("trug","handle","guide","arrange","consider","answer","attend","give","take",
                        "study","drink","lunch"))assertTrue(clips.has(prefix+key),id+" "+key);
                for(var name:List.of("study","drink","lunch")){
                    var bones=clips.getAsJsonObject(prefix+name).getAsJsonObject("bones");
                    for(var joint:List.of("root","leg_left","leg_right","shin_left","shin_right","foot_right","foot_left"))
                        assertTrue(bones.has(joint),id+" "+joint);
                }
            }
            assertEquals(CityDress.seconds(role),clips.getAsJsonObject(prefix+"work").get("animation_length").getAsFloat(),.001F,id);
            if(role==Archetype.FISHMONGER_SAILOR){
                var cast=clips.getAsJsonObject(prefix+"cast");
                assertEquals(dev.wildercord.world.sites.oathhold.QuayAngler.CAST,
                    Math.round(20*cast.get("animation_length").getAsFloat()));
                for(String joint:List.of("kit_line","carried_net","reed_0","reed_1","reed_2","rod_eye")){
                    assertTrue(root.getAsJsonArray("bones").asList().stream()
                        .anyMatch(b->joint.equals(b.getAsJsonObject().get("name").getAsString())),joint);
                    if(joint.startsWith("reed_"))assertTrue(cast.getAsJsonObject("bones").has(joint),joint);
                }
                var clip=clips.getAsJsonObject(prefix+"row");
                assertTrue(clip.get("loop").getAsBoolean());
                assertEquals(1F,clip.get("animation_length").getAsFloat(),.001F,id);
                var joints=clip.getAsJsonObject("bones");
                for(String b:List.of("leg_right","shin_left","body","head","fore_right","fore_left","root"))
                    assertTrue(joints.has(b),b);
            }
            if(role==Archetype.CARPENTER_MASON)
                assertEquals(.8F,clips.getAsJsonObject(prefix+"repair").get("animation_length").getAsFloat(),.001F,id);
        }
    }
}
