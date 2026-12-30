package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.SectMember;
import java.util.WeakHashMap;
import org.jspecify.annotations.Nullable;

/** The transition is authored with the same footprint as the rest loop.
 * A linear descent from the upright pose would push the ankle through
 * the floor as the knee bends. No extra actors, packets or client ticks. */
public final class SchoolRest {
    private SchoolRest(){}
    static final int LENGTH=12;
    private static final WeakHashMap<SectMember,Seat> SEATED=new WeakHashMap<>();
    public record Frame(String clip,float seconds,float blend){}

    // SectDuty uses the empty string for a bare pair of hands.
    // A preferred stance can also explicitly put a weapon away.
    static boolean freeHands(@Nullable String kit){
        return kit==null || kit.isEmpty() || "unarmed".equals(kit);
    }

    /** The clip actually selected during the last portrait extraction.
     * Checking a turn should never advance the descent a second time. */
    public static @Nullable String selected(SectMember member){
        var seat=SEATED.get(member);
        return seat==null?null:seat.selected();
    }

    /** Called only from client render-state extraction. Forget absent
     * actors rather than replaying a departure after a long absence. */
    public static @Nullable Frame sample(SectMember member,@Nullable String action,@Nullable String kit,
                                          float elapsed,float partial,boolean available){
        if(!available || !freeHands(kit)){
            SEATED.remove(member);
            return null;
        }
        boolean rest="vigil".equals(action) || "doze".equals(action);
        Seat seat=rest?SEATED.computeIfAbsent(member,key->new Seat()):SEATED.get(member);
        if(seat==null)return null;
        var frame=seat.pose(action,elapsed,member.level().getGameTime()+(double)partial);
        if(frame==null)SEATED.remove(member);
        return frame;
    }

    static final class Seat {
        private String pose="";
        private double seen=Double.NEGATIVE_INFINITY;
        private double rise;
        private float bent;
        private boolean leaving;

        private String selected(){
            if(!leaving && bent==LENGTH)return pose;
            return "doze".equals(pose)?"sit":"fold";
        }

        @Nullable Frame pose(@Nullable String action,float elapsed,double now){
            // The same actor may be extracted twice during one tick.
            // Preserve the latest sub-frame, including on a quiet rise.
            if(now<seen && Math.floor(now)==Math.floor(seen))now=seen;
            if("vigil".equals(action) || "doze".equals(action)){
                if(!pose.equals(action) || leaving){
                    // A newly tracked resident may have been sitting for
                    // hours. Reuse the server's origin in that case.
                    double age=now>=seen && now-seen<=4 && leaving
                        ?Math.max(0,rise-now):Math.min(LENGTH,Math.max(0,elapsed));
                    pose=action;
                    rise=now-age;
                    leaving=false;
                }
                seen=now;
                bent=(float)Math.clamp(now-rise,0,LENGTH);
                if(bent==LENGTH)return new Frame(pose,Math.max(0,elapsed-LENGTH)/20,1);
            }else{
                if(now<seen || now-seen>4 || !quiet(action))return null;
                seen=now;
                if(!leaving){
                    leaving=true;
                    rise=now+bent;
                }
                bent=(float)(rise-now);
                if(bent<=0)return null;
            }
            return new Frame(selected(),bent/20,Math.min(1,bent));
        }

        private static boolean quiet(@Nullable String action){
            return action==null || "idle".equals(action) || "watch".equals(action)
                || "listen".equals(action) || "at_ease".equals(action);
        }
    }
}
