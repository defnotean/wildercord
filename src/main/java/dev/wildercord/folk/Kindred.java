package dev.wildercord.folk;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/** Explicit opt-in. A third-party mount never acquires goals through an
 * inherited class. PastureTest reports unassigned entries on both lists. */
public enum Kindred {
    PERSON("brine_merchant oathhold_citizen sakura_villager sect_member wayfarer_keeper",
            "villager wandering_trader"),
    TEACHER("sword_master duelist",
            ""),
    SENTRY("oathbound_banner_marshal oathbound_bastion oathbound_blade_champion oathbound_halberdier",
            "iron_golem snow_golem copper_golem"),
    CHAMPION("archivist ashen_stag barnacle_hulk_dredger cinder_bailiff cinder_warden dread_nautilus_sentinel" +
            " drowned_bell_warden fallen_knight frost_wyrmling galeclaw glass_cartographer gravekeeper" +
            " hollow_bell hollow_matron kharvok kiln_widow lantern_bearer mojito nyxara reed_crowned_ferryman" +
            " root_guardian rootcoil_serpent sandmaw_wyrm singing_moon_whale star_eater stonehorn" +
            " storm_conductor thalassor tide_scribe timbermaul_bear vaelkhor",
            "ender_dragon elder_guardian wither warden"),
    HOUND("cinnamon rusk pearl_pup cinderfox",
            "wolf"),
    CAT("shrine_cat black_bobcat dune_cougar frost_lynx",
            "cat ocelot"),
    GRAZER("lumen_stag cinnabar_panda mirebath_capybara mossback_tortoise",
            "cow sheep mooshroom llama trader_llama goat pig panda sniffer turtle polar_bear"),
    LITTLE("glowberry_dormouse mossveil_dormouse thistle_hedgehog blossom_tanuki capcrown_snail rimehare" +
            " snowcap_stoat sunwatch_meerkat tussock_pika white_rabbit sporeback_snail",
            "armadillo fox rabbit frog chicken"),
    FLIER("glimmerwing hushwing_owlet leyweaver_moth wisp",
            "allay bat bee parrot"),
    SHORE("brook_otter brookbill_duck floe_penguin lantern_newt reedback_crab siltcrest_bittern" +
            " stonecrest_puffin",
            "axolotl"),
    SWIM("",
            "cod dolphin glow_squid pufferfish salmon squid tadpole tropical_fish"),
    MOUNT("bonded_skyray delver_mole lumi_seahorse reefback_turtle ridgeback_stag skyray",
            "camel donkey happy_ghast horse mule nautilus skeleton_horse strider zombie_horse"),
    PACK("cackling_hyena caldera_cinderhound cragcleaver_ram foxfire_kitsune rimecoat_wolverine" +
            " thunderwing_harpy",
            "piglin piglin_brute pillager vindicator zombie husk drowned zombie_villager zombified_piglin" +
            " hoglin zoglin"),
    HUNTER("bloomclaw_mantis bog_witch_frog bramblewalker dripfang_lurker dunestinger gloomstalker" +
            " karakuri_sentinel mage_hunter pitchback_beetle rootmolt_strider",
            "cave_spider spider ravager skeleton wither_skeleton stray bogged parched witch evoker" +
            " illusioner"),
    REEF("coral_spine_mako glowlure_angler reefgrasp_octopus siren_veil_jelly snapjaw_turtle",
            "guardian zombie_nautilus"),
    AMBUSH("coffer_mimic geode_crawler gulper_pitcher paper_lantern_spirit strawman mana_ooze",
            "blaze breeze camel_husk creaking creeper enderman endermite ghast giant magma_cube phantom" +
            " shulker silverfish slime sulfur_cube vex"),
    EXCLUDED("training_dummy",
            "player armor_stand mannequin"),
    UNKNOWN("","");

    public final String mod,base;
    Kindred(String mod,String base){this.mod=mod;this.base=base;}
    private static final Map<String,Kindred> ROLL=roll();
    private static Map<String,Kindred> roll(){
        var book=new HashMap<String,Kindred>();
        for(var family:values()){
            for(String key:family.mod.split(" "))if(!key.isEmpty())put(book,"wildercord:"+key,family);
            for(String key:family.base.split(" "))if(!key.isEmpty())put(book,"minecraft:"+key,family);
        }
        return Map.copyOf(book);
    }
    private static void put(Map<String,Kindred> out,String key,Kindred family){
        if(out.putIfAbsent(key,family)!=null)throw new IllegalStateException("Two families for "+key);
    }
    public static Kindred named(String key){return ROLL.getOrDefault(key,UNKNOWN);}
    public static Kindred of(EntityType<?> type){return named(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());}
    public static Map<String,Kindred> entries(){return ROLL;}
    boolean knows(){return this!=EXCLUDED && this!=UNKNOWN;}
    boolean companion(){return this==HOUND || this==CAT || this==MOUNT;}
    boolean wild(){return this==GRAZER || this==LITTLE || this==SHORE || this==SWIM || this==FLIER;}
    boolean hunts(){return this==PACK || this==HUNTER || this==REEF || this==AMBUSH;}
}
