package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import java.util.UUID;

/** One listener may ask a question. Only the same listener, at
 * the same speaker, can confirm a proposal before the clock runs
 * out. Checking a price cannot itself buy anything. */
record GuestTurn(UUID player,UUID speaker,long expires,int proposal,long version){
    private static final int OPEN=0,LAST_OPTION=3;
    static GuestTurn free(long stamp){return new GuestTurn(LifeHistory.NONE,LifeHistory.NONE,0,OPEN,stamp);}
    boolean empty(){return player.equals(LifeHistory.NONE);}
    boolean holds(UUID who,UUID at,long t){
        return !empty() && t<expires && player.equals(who) && speaker.equals(at);
    }
    GuestTurn ask(UUID who,UUID at,long t,long last){
        if(!empty() || who.equals(LifeHistory.NONE) || at.equals(LifeHistory.NONE) || last-t<80)return this;
        return new GuestTurn(who,at,Math.min(t+222,last),OPEN,version+1);
    }
    GuestTurn quote(UUID who,UUID at,int option,long t){
        return holds(who,at,t) && option>=OPEN && option<=LAST_OPTION?
            new GuestTurn(player,speaker,expires,option,version+1):this;
    }
    boolean accepts(UUID who,UUID at,int choice,long stamp,long t){
        return proposal!=OPEN && proposal==choice && version==stamp && holds(who,at,t);
    }
    GuestTurn release(){return free(version+1);}
}
