package dev.wildercord.content;

import java.util.Set;
import java.util.UUID;

/** The bell used to ring three times before anyone took it for granted.
 * A separate page number per medicine makes two open conversations safe. */
public enum Buttercup {
    COLD("cold",3), AWAKE("awake",1), STANDING("standing",1), WELL("well",0);
    public static final int FIRST_REMEDY=10;
    private static final String SIGN="wildercord.buttercup.";
    public final String key;
    public final int quantity;
    Buttercup(String key,int quantity){this.key=key;this.quantity=quantity;}

    public int offer(){return FIRST_REMEDY+ordinal();}
    public boolean matches(int page){return this!=WELL && page==offer();}
    public String mark(){return SIGN+key;}

    public static Buttercup read(Set<String> signs){
        if(signs.contains(WELL.mark()) || signs.contains(SacredPigQuest.DONE_TAG))return WELL;
        if(signs.contains(STANDING.mark()))return STANDING;
        if(signs.contains(AWAKE.mark()))return AWAKE;
        return COLD;
    }

    public Buttercup next(){
        return switch(this){
            case COLD -> AWAKE;
            case AWAKE -> STANDING;
            case STANDING, WELL -> WELL;
        };
    }

    /** Confirmation is an unsaved attachment on the living player.
     * A different patient or a change in treatment cancels it. */
    public record Promise(UUID priest,UUID pig,Buttercup step,long at){
        public boolean valid(UUID person,UUID patient,Buttercup now,long tick){
            return priest.equals(person) && pig.equals(patient) && step==now && step!=WELL && tick>=at && tick-at<600;
        }
    }
}
