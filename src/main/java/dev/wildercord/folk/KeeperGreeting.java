package dev.wildercord.folk;

import dev.wildercord.monster.CofferMimic;
import dev.wildercord.wildlife.FungalGarden;
import dev.wildercord.wildlife.MossveilDormouse;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** Quiet greetings for companions whose orders require them to stay
 * put. No movement, targeting or inventory rights come from a memory. */
public final class KeeperGreeting {
    private UUID keeper=LifeHistory.NONE;
    private long away=-1,next,stamp,quietUntil;
    private static final int ABSENCE=140,REST=2400,LENGTH=38;

    private static boolean present(Mob m,ServerPlayer p){
        return p.level().getEntity(p.getUUID())==p && p.level().getEntity(m.getUUID())==m
            && Everyday.close(p,m);
    }
    /** Called only after this specific payment and the paid effect
     * survived the dormouse's claimant, position and hand checks. */
    public static void gills(MossveilDormouse m,ServerPlayer p,boolean adopted){
        if(!present(m,p))return;
        if(!m.isTame()){
            if(!adopted && p.getUUID().equals(m.claimant()) && (m.feedings()==1 || m.feedings()==2))
                Life.remember(m,p.getUUID(),FED,m.feedings()==1?"first_gills":"another_taste",null,1);
            return;
        }
        if(!m.isOwnedBy(p))return;
        Everyday.keep(m,Everyday.ground(m).greet(p.getUUID(),FamiliarGround.here(m),
                BuiltInRegistries.ITEM.getKey(FungalGarden.GILLS).toString()));
        Life.remember(m,p.getUUID(),FED,adopted?"settled_in":"gills_to_mend",null,1);
        if(adopted)Life.remember(p,m,SHARED,"mossveil_home");
    }
    /** The mimic remembers an accepted book by its use alone. No
     * item payload, title, contents or inventory is copied. */
    public static void book(CofferMimic m,Player visitor,boolean adopted,int spent){
        if(!(visitor instanceof ServerPlayer p) || !m.isOwnedBy(p) || !present(m,p))return;
        Life.remember(m,p.getUUID(),FED,adopted?"bound_by_a_book":"mended_with_pages",null,
                Math.clamp(spent,0,1));
        if(adopted)Life.remember(p,m,SHARED,"a_book_for_the_coffer");
    }
    public static void scratch(CofferMimic m,Player visitor){
        if(visitor instanceof ServerPlayer p && m.isOwnedBy(p) && present(m,p))
            Life.remember(m,p,SHARED,"a_scratch_at_the_hinge");
    }

    boolean approach(UUID id,long now,boolean far,boolean visible){
        if(!id.equals(keeper)){
            keeper=id;
            away=-1;
            quietUntil=stamp=0;
        }
        if(id.equals(LifeHistory.NONE))return false;
        if(far){
            if(away<0 || away>now)away=now;
            return false;
        }
        // Keep the pending greeting while the owner walks the last
        // few blocks, including past a wall or a closed door.
        if(away<0)return false;
        if(now-away<ABSENCE){away=-1;return false;}
        if(!visible)return false;
        away=-1;
        return now>=quietUntil;
    }
    static int manner(LifeHistory.Tie tie,int playful,int wary){
        if(tie.familiarity()<6 || tie.trust()<4 || tie.fear()>=6 || tie.resentment()>=10)return 0;
        if(wary>70 && tie.affection()<18)return 1;
        return playful+Math.min(16,tie.affection()/2)>=64?3:2;
    }
    static long signal(long now,int manner){return ((now+1)<<2)|manner;}
    private static float lift(float t){
        if(t<=0 || t>=1)return 0;
        double s=Math.sin(Math.PI*t);
        return (float)(s*s);
    }
    /** Synchronized once on the server clock. No countdown packets. */
    public static float pulse(long stamp,long now,float partial){
        if(stamp<=0)return 0;
        float t=now-((stamp>>>2)-1)+partial;
        if(t<=0 || t>=LENGTH)return 0;
        return switch((int)(stamp&3)){
            case 1->.58F*lift(t/23);
            case 2->lift(t/LENGTH);
            case 3->lift(t/20)+.76F*lift((t-20)/18);
            default->0;
        };
    }
    /** A first sighting beside the keeper never invents a reunion.
     * Departure observations are transient, successful returns durable. */
    public long tick(ServerLevel level,Mob m,String memory,boolean ready){
        long now=level.getGameTime();
        if(!ready || !m.isAlive() || m.isRemoved() || m.isNoAi() || m.isOnFire() || m.isInLava()
                || Life.temporary(m) || m.hurtTime>0 || m.getTarget()!=null || m.isPassenger()
                || m.isVehicle() || m.isLeashed() || m.isSleeping() || m.isInWater()){
            away=-1;
            return stamp=0;
        }
        UUID id=Everyday.owner(m);
        if(id.equals(keeper) && now<next)return stamp;
        next=now+9+Math.floorMod(m.getId(),5);
        var p=level.getPlayerByUUID(id);
        boolean far=p==null || p.distanceToSqr(m)>100;
        boolean seen=!far && (away>=0 || stamp!=0) && p.distanceToSqr(m)<=16
                && p instanceof ServerPlayer actual && present(m,actual) && m.hasLineOfSight(p);
        if(stamp!=0 && (!seen || now-((stamp>>>2)-1)>=LENGTH))stamp=0;
        if(!approach(id,now,far,seen))return stamp;
        var last=Life.history(m).last(id,RETURN);
        if(last!=null && now-last.when()<REST)return 0;
        int style=manner(Life.toward(m,id),Life.trait(m,PLAYFULNESS),Life.trait(m,CAUTION));
        if(style==0 || !Life.remember(m,id,RETURN,memory,null,0))return 0;
        quietUntil=now+REST;
        return stamp=signal(now,style);
    }
}
