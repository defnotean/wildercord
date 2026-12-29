package dev.wildercord.folk;

import dev.wildercord.wildlife.FoxCompanions;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** A fish-bonded fox has its own keeper record. Its native trust list,
 * sleep, hunting, sitting and navigation keep their original meaning. */
public final class FoxFriend {
    private FoxFriend(){}
    static UUID keeper(Fox fox){
        if(fox.getType()!=EntityTypes.FOX)return LifeHistory.NONE;
        var vow=fox.getAttached(FoxCompanions.BOND);
        return vow==null?LifeHistory.NONE:vow.owner();
    }
    static boolean occupied(Fox fox){
        var vow=fox.getAttached(FoxCompanions.BOND);
        return vow!=null && vow.sitting() || fox.isSitting() || fox.isCrouching()
            || fox.isPouncing() || fox.isFaceplanted();
    }
    public static void fed(Fox fox,Player visitor,Item fish,boolean first){
        if(!(visitor instanceof ServerPlayer p) || !visitor.getUUID().equals(keeper(fox))
                || !Everyday.close(p,fox))return;
        var place=Everyday.ground(fox);
        var key=BuiltInRegistries.ITEM.getKey(fish).toString();
        if(key.length()>96)return;
        boolean familiar=place.dish().equals(key);
        Everyday.keep(fox,place.greet(p.getUUID(),FamiliarGround.here(fox),key));
        Life.remember(fox,p,FED,first?"first_fish":familiar?"familiar_fish":"healing_fish");
        if(first)Life.remember(p,fox,SHARED,"first_fish");
    }
    public static boolean attentive(int curiosity,LifeHistory.Tie bond,boolean injured){
        return bond.familiarity()>0 && bond.fear()<=Math.max(6,bond.trust())
            && (injured || curiosity+bond.affection()+bond.trust()>=38);
    }
    /** Fox.aiStep clears the hunting flag before every goal update.
     * The keeper gesture has its own short, continuous attention span. */
    public static boolean tilt(UUID fox,long now,long began){
        return began>=0 && now>=began && now-began<25+Math.floorMod(fox.hashCode(),12);
    }
    public static boolean watches(Fox fox,Player p){
        if(!(p instanceof ServerPlayer owner) || !keeper(fox).equals(p.getUUID()) || !Everyday.close(owner,fox)
                || !fox.isSitting() || fox.hurtTime>0 || fox.isSleeping() || fox.isInWater() || fox.isOnFire()
                || fox.getTarget()!=null || !fox.hasLineOfSight(p))return false;
        boolean injured=p.getHealth()<p.getMaxHealth()*.55;
        return (injured || FoxCompanions.fish(p.getMainHandItem()) || FoxCompanions.fish(p.getOffhandItem()))
            && attentive(Life.trait(fox,CURIOSITY),Life.toward(fox,p.getUUID()),injured);
    }
}
