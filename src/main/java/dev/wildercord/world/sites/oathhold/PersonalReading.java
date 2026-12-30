package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** A visitor's private page can use an existing performance only when
 * both the full name on the roll and the complete sentence agree. */
public final class PersonalReading {
    private PersonalReading(){}

    public static boolean recorded(String key){return key.startsWith("shoelace/");}

    private static class Cast {
        static final Map<String,Map<String,String>> BOOK=index();
        private static Map<String,Map<String,String>> index(){
            var rows=new HashMap<String,Map<String,String>>();
            for(var line:Speech.all().values())if(recorded(line.key())){
                var lines=rows.computeIfAbsent(line.speaker(),id->new HashMap<>());
                lines.put(line.words(),line.key());
            }
            return rows;
        }
    }
    static @Nullable String find(String speaker,String words){
        return Cast.BOOK.getOrDefault(speaker,Map.of()).get(words);
    }
    static boolean matches(String display,String name){
        return display.equals(name) || display.startsWith(name+" — ");
    }
    public static boolean fits(OathholdCitizen actor,Speech.Line line){
        // Clients see the synchronized name, which can include an office.
        return matches(actor.getName().getString(),line.speaker());
    }
    static void read(OathholdCitizen actor,ServerPlayer guest,String words){
        if(StreetGlance.visitor(actor.streetGlance())!=guest.getId())return;
        var lines=Cast.BOOK.get(actor.neighbourName());
        if(lines!=null)Utterance.privateLine(actor,guest,lines.get(words));
    }
}
