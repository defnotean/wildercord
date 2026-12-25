package dev.wildercord.monster;

import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import static dev.wildercord.monster.GiantRules.Matriarch.*;

public final class MatriarchGalleryTest extends GiantGallery {
    private boolean stopped;
    public MatriarchGalleryTest() { super(GiantRules.Kind.MATRIARCH); }

    @Override protected void reactions() {
        tryMove(POUNCE,"spring",POUNCE_TELL,POUNCE_TELL+POUNCE_LEAP-1,36);
        tryMove(POUNCE,"wall",POUNCE_TELL,POUNCE_TELL+POUNCE_LEAP-1,36);
        tryMove(SWIPES,"swipes",SWIPE_TELL+4,SWIPE_TELL+4,46);
        tryMove(TAIL,"tail",TAIL_TELL,TAIL_TELL,20);
        tryMove(TAIL,"vault",TAIL_TELL,TAIL_TELL,20);
        tryMove(HOWL,"pups",HOWL_TELL,HOWL_TELL,31);
        tryMove(BREATH,"breath",BREATH_TELL,BREATH_TELL,50);
        tryMove(VANISH,"vanish",VANISH_TELL,VANISH_TELL+CIRCLE_MIN+LUNGE_TELL,109);
        tryMove(ICICLES,"hail",ICICLES_TELL,ICICLES_TELL+ICICLE_FALL,68);
        total(34);
    }

    @Override protected double range() {
        stopped=false;
        return switch(slot){
            case TAIL -> -4.3;
            case SWIPES -> 4.27;
            case POUNCE,ICICLES,VANISH -> 9.19;
            default -> 5.94;
        };
    }

    @Override protected boolean attributed() {
        if(slot==BREATH)return target.getLastDamageSource()!=null && target.getLastDamageSource().is(DamageTypes.FREEZE);
        return super.attributed();
    }

    @Override protected void step(int t){
        if(slot==HOWL) {
            if(t<warning)check(!target.hasEffect(MobEffects.SLOWNESS),"Howled early");
            if(t==warning+3) {
                var pups=level.getEntitiesOfClass(Gloomstalker.class,actor.getBoundingBox().inflate(18),
                    g->g.entityTags().contains(MatriarchFight.PUP));
                check(pups.size()==PUPS,"Wrong litter: "+pups.size());
                for(var pup:pups)pup.discard();
                confirmed(target.getTicksFrozen()>=60 && target.hasEffect(MobEffects.SLOWNESS),"chill");
                done=true;
            }
        }
        if(damage)return;
        switch(event) {
            case "wall" -> {
                if(t==warning+2)wall(true);
                if(t>=warning+2 && move()==SPRAWL)stopped=true;
                if(t==last)check(stopped && actor.getZ()<origin.z+4,"Jump clipped the barrier");
            }
            case "vault" -> {if(t==warning-4)moveTarget(origin.add(0,1.16,-4.3));}
            case "tail" -> {if(t==warning-4)moveTarget(origin.add(0,0,4.1));}
            case "swipes" -> {if(t==warning-2)moveTarget(origin.add(11.67,0,-6.5));}
            case "pups" -> {if(t==warning-3)moveTarget(origin.add(13,0,10));}
            case "breath" -> {if(t==warning-4)moveTarget(origin.add(0,0,-6));}
            case "spring" -> {
                if(t==warning-4)moveTarget(origin.add(7,0,9.19));
                if(t==last)check(move()==SPRAWL,"Miss did not leave an opening");
            }
            case "hail" -> {
                if(t==warning+4)moveTarget(origin.add(-12,0,-7));
                if(t==warning+12)moveTarget(origin.add(11,0,-10));
                if(t==warning+20)moveTarget(origin.add(-11,0,8));
                if(t==warning+28)moveTarget(origin.add(10,0,11));
                if(t==warning+36)moveTarget(origin.add(-11,0,-9));
            }
            case "vanish" -> {
                if(t==warning+14) {
                    check(actor.hurtServer(level,level.damageSources().playerAttack(target),8),"Could not interrupt stalking");
                    check(move()==SPRAWL,"She was not revealed");
                    stopped=true;
                }
                if(stopped && t>=warning+31){
                    check(target.getHealth()==HEALTH,"Strike after reveal");
                    confirmed(false,"reveal");done=true;
                }
            }
        }
    }
}
