package dev.wildercord.aura.world;

/** What a bystander can see. A carried prop is mutually exclusive with
 * drawn steel. No job lends the NPC an attack or drops equipment. */
public enum SectDuty {
    IDLE("idle",null),
    DRILL("work","steel"),
    BOW("greet",null),
    SPEAK("talk",null),
    VIGIL("vigil",null),
    STUDY("study","book"),
    COPY("write","brush"),
    EAT("meal","bowl"),
    SWEEP("sweep","broom"),
    COOK("stir","pan"),
    DELIVER("carry","basket"),
    FISH("fish","pole"),
    GARDEN("garden","trowel"),
    LEISURE("fan","fan"),
    SNOOZE("doze",null),
    SLEEP("sleep","quilt"),
    HIDE("hide","secret"),
    SCOLD("scold",null),
    APOLOGIZE("sorry",null),
    WAIT("watch",null),
    BELL("bell","mallet"),
    SOCIAL("talk",null),
    WATCH("watch",null),
    TRAVEL("amble",null),
    PREPARE("chop","board"),
    SERVE("carry","basket"),
    LISTEN("listen",null),
    FETCH("porter","pail"),
    DRAW_WATER("draw","pail"),
    WATER("porter","water"),
    PROVISIONS("laden","basket"),
    HUNT("pursue","steel"),
    STALK("stalk","steel"),
    TAKE("work","steel"),
    CREEL("laden","creel"),
    HAUL("laden","bundle");

    public final String clip;
    public final String kit;
    SectDuty(String clip,String kit){
        this.clip=clip;
        this.kit=kit==null?"":"kit_"+kit;
    }
    private static final SectDuty[] ALL=values();
    public static SectDuty of(int ordinal){return ordinal>=0 && ordinal<ALL.length?ALL[ordinal]:IDLE;}
}
