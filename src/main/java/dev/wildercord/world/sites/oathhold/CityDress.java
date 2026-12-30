package dev.wildercord.world.sites.oathhold;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Identity;

/** A cut selects a mesh. Each sheet contains four independent shades
 * for the skin, hair, main cloth, facing and eyes. Two bits per channel
 * let the client dress a crowd with a single draw per person and shared textures. */
public final class CityDress {
    private record House(int x,int y,int z,Archetype office){}
    private record Look(Archetype office,int tone,int style){}
    private record Fit(float height,float seconds,String[] cuts){
        Fit(Archetype job,float height,float seconds){
            this(height,seconds,new String[]{"city_"+job.id,"city_"+job.id+"_1",
                "city_"+job.id+"_2","city_"+job.id+"_3"});
        }
    }

    private static final Map<Archetype,Fit> OFFICE=Map.ofEntries(
        Map.entry(Archetype.GUILD_RECEPTIONIST,new Fit(Archetype.GUILD_RECEPTIONIST,0.944F,4.61F)),
        Map.entry(Archetype.GUILD_MASTER,new Fit(Archetype.GUILD_MASTER,1.044F,5.19F)),
        Map.entry(Archetype.BLACKSMITH,new Fit(Archetype.BLACKSMITH,1.037F,3.06F)),
        Map.entry(Archetype.ALCHEMIST_HERBALIST,new Fit(Archetype.ALCHEMIST_HERBALIST,0.92F,4.38F)),
        Map.entry(Archetype.BAKER_COOK,new Fit(Archetype.BAKER_COOK,0.981F,4.73F)),
        Map.entry(Archetype.CLOTHIER_TAILOR,new Fit(Archetype.CLOTHIER_TAILOR,0.967F,3.58F)),
        Map.entry(Archetype.FISHMONGER_SAILOR,new Fit(Archetype.FISHMONGER_SAILOR,1.009F,5.62F)),
        Map.entry(Archetype.SCHOLAR_SCRIBE,new Fit(Archetype.SCHOLAR_SCRIBE,0.957F,4.92F)),
        Map.entry(Archetype.JEWELER_BANKER,new Fit(Archetype.JEWELER_BANKER,0.953F,4.03F)),
        Map.entry(Archetype.ARENA_PROMOTER,new Fit(Archetype.ARENA_PROMOTER,1.014F,4.91F)),
        Map.entry(Archetype.CARPENTER_MASON,new Fit(Archetype.CARPENTER_MASON,0.98F,3.87F)),
        Map.entry(Archetype.PRIEST_CLERIC,new Fit(Archetype.PRIEST_CLERIC,1.06F,6.73F)),
        Map.entry(Archetype.CITY_WATCHMAN,new Fit(Archetype.CITY_WATCHMAN,1.03F,5.24F)),
        Map.entry(Archetype.STREET_SWEEPER,new Fit(Archetype.STREET_SWEEPER,0.935F,3.16F)),
        Map.entry(Archetype.TOWNSFOLK,new Fit(Archetype.TOWNSFOLK,0.96F,4.54F)),
        Map.entry(Archetype.NOBLE_PATRON,new Fit(Archetype.NOBLE_PATRON,1.026F,5.47F)));

    private CityDress(){}

    public static String rig(Archetype role,int style){return OFFICE.get(role).cuts[style&3];}
    /** Keep the face and dyework of a saved visit. Borrowed costumes,
     * substituted staff and earlier cuts still have the ordinary wardrobe. */
    public static String rig(Archetype role,int style,GuildHand hand){
        if(hand!=null && role==hand.post().archetype()){
            String cut=workshop(hand);
            if(cut!=null && (style&3)==(hand.square().number()==5?1:2))return cut;
        }
        return rig(role,style);
    }
    public static String workshop(GuildHand hand){
        return switch(hand.square().number()){
            case 5 -> switch(hand.duty()){
                case 1 -> "city_townsfolk_chime_1";
                case 4 -> "city_sweeper_satchel_1";
                default -> null;
            };
            case 10 -> switch(hand.duty()){
                case 1 -> "city_townsfolk_striker_2";
                case 4 -> "city_sweeper_brush_2";
                default -> null;
            };
            default -> null;
        };
    }
    public static float seconds(Archetype role){return OFFICE.get(role).seconds;}
    public static float height(Archetype role,int style){
        return OFFICE.get(role).height+((style>>10&7)-3)*.009F;
    }
    public static int palette(int tone,int style){return (tone&3)|(style&0x3fc);}

    /** Older saves and temporary workers keep their names and tones. */
    public static int appearance(String name,int x,int y,int z){
        int value=name.hashCode() ^ x*28461731 ^ y*157801 ^ z*1843699;
        value=(value^(value>>>16))*0x7feb352d;
        value=(value^(value>>>15))*0x846ca68b;
        int cut=OathholdCitizenRules.feminine(name)?1:0;
        return ((value^(value>>>16))&0x1ffe)|cut;
    }

    // Resolve occasional duplicate combinations once for the entire
    // planned city, independently of chunk visitation or spawn order.
    private static class Wardrobes {
        static final Map<House,Integer> PLANNED=assign();
        private static Map<House,Integer> assign(){
            var map=new HashMap<House,Integer>();
            Set<Look> seen=new HashSet<>();
            for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
                var place=new House(p.lx(),p.ly(),p.lz(),p.archetype());
                if(map.containsKey(place))continue;
                var who=OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype());
                int code=appearance(who.givenName(),p.lx(),p.ly(),p.lz());
                for(int attempt=0;attempt<512;attempt++){
                    if(seen.add(new Look(p.archetype(),who.skinTone(),code&1023)))break;
                    code=(code&~1023)|((code+302)&1023);
                }
                map.put(place,code);
            }
            return Map.copyOf(map);
        }
    }

    public static int outfit(Identity who,int x,int y,int z){
        return Wardrobes.PLANNED.getOrDefault(new House(x,y,z,who.archetype()),appearance(who.givenName(),x,y,z));
    }
}
