package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;

/**
 * A visitor can ask a colleague to mention that they stopped by. Until
 * they speak in person only the colleague knows. Delivery becomes one
 * ordinary private memory, carrying the witness and the visitor's UUID.
 */
final class LeftWord {
    enum Result { ACCEPTED, ALREADY, FULL }
    private static final String LUNCH="called over lunch via ",REST="called while out via ";
    static final String CHECKED="came back to see me";
    private @Nullable UUID visitor;
    Result take(UUID guest){
        if(visitor!=null)return visitor.equals(guest)?Result.ALREADY:Result.FULL;
        visitor=guest;
        return Result.ACCEPTED;
    }
    static String subject(String speaker,boolean meal){
        String first=PostNews.firstName(speaker);
        return (meal?LUNCH:REST)+(first.length()>64?"the person covering":first);
    }
    static boolean close(double distance,boolean sight,boolean ready){
        return sight && ready && distance<=8.41;
    }
    boolean deliver(OathholdCitizen owner,OathholdCitizen helper,boolean meal){
        if(visitor==null || !close(owner.distanceToSqr(helper),owner.hasLineOfSight(helper),
                owner.freeForWork() && helper.freeForWork()) || !PostNews.atPost(owner))return false;
        var guest=visitor;
        visitor=null;
        if(!Life.remember(owner,guest,RUMOUR,subject(PostNews.fullName(helper),meal),helper,0))return false;
        return waiting(Life.history(owner),guest,owner.level().getGameTime())!=null;
    }
    static LifeHistory.@Nullable Memory waiting(LifeHistory life,UUID visitor,long now){
        for(var m:life.memories().reversed()){
            if(!visitor.equals(m.other()))continue;
            if(m.what()==SHARED && m.subject().equals(CHECKED))return null;
            if(m.what()!=RUMOUR || !(m.subject().startsWith(LUNCH) || m.subject().startsWith(REST)))continue;
            if(m.witness().equals(LifeHistory.NONE) || now<m.when() || now-m.when()>7L*CityHours.DAY)return null;
            return m;
        }
        return null;
    }
    static String greeting(LifeHistory.Memory m){
        boolean meal=m.subject().startsWith(LUNCH);
        var from=m.subject().substring((meal?LUNCH:REST).length());
        return from+" said you came looking for me "+(meal?"over lunch.":"while I was away.")+
            " I'm glad you came back. Did you need something?";
    }
    static String answer(LifeHistory.Memory m){
        return m.subject().startsWith(LUNCH)?
            "Just checking on me? That's kind. You picked a good day. I got to finish my lunch for once.":
            "I got some rest. I was afraid I'd let people down. It's good to know someone thought to ask.";
    }
}
