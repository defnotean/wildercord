package dev.wildercord.aura.world;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * An edge turned by an actual perfect guard belongs to its defender.
 * A late strike, a new commitment or a wound costs the opening. Two
 * clean returns in succession teach the challenger to use more of the
 * master's weight. Nothing here supplies reach or applies damage.
 */
final class MasterRiposte {
    static final int WAIT=1, WINDOW=42, FLOW=145;
    private record Opening(long caught,int hurtAt){}
    private record Answer(long at,int level){}
    private final Map<UUID,Opening> ready=new HashMap<>();
    private final Map<UUID,Answer> replies=new HashMap<>();

    void caught(UUID defender,long now,int hurtAt){
        ready.put(defender,new Opening(now,hurtAt));
    }
    void committed(){ready.clear();}
    void prune(Set<UUID> roster){
        ready.keySet().retainAll(roster);
        replies.keySet().retainAll(roster);
    }
    void interrupt(UUID who){
        ready.remove(who);
        replies.remove(who);
    }

    /** Captured before the one native melee call. A denied call cannot
     * advance the chain. Hold the opening out of reach of nested hits. */
    record Stroke(UUID who,long at,int rank,float bonus){}
    @Nullable Stroke weigh(UUID who,long now,int hurtAt,boolean exposed,
                           float swing,float force,float hp,int party){
        var open=ready.get(who);
        if(open==null)return null;
        long age=now-open.caught();
        if(age<0 || age>WINDOW || open.hurtAt()!=hurtAt){
            interrupt(who);
            return null;
        }
        if(age<WAIT || !exposed || !Float.isFinite(swing) || swing<.95F ||
            !Float.isFinite(force) || force<=0 || !Float.isFinite(hp) || hp<=0)return null;
        var last=replies.get(who);
        int rank=last!=null && now>last.at() && now-last.at()<=FLOW ? Math.min(3,last.level()+1):1;
        // Normalise against the solo trial so a larger party cannot
        // each cash in a fraction of the entire enlarged health pool.
        double solo=hp*MastersRules.HEALTH/MastersRules.health(party);
        double cap=solo*(.050+.016*rank);
        double leverage=force*(9+4*rank);
        ready.remove(who);
        return new Stroke(who,now,rank,(float)Math.min(leverage,cap));
    }
    int landedAt(UUID who,long now){
        var last=replies.get(who);
        return last!=null && last.at()==now?last.level():0;
    }
    void landed(Stroke hit){replies.put(hit.who(),new Answer(hit.at(),hit.rank()));}
}
