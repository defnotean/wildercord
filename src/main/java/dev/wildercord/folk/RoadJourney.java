package dev.wildercord.folk;

import dev.wildercord.compat.McEntities;
import dev.wildercord.cooking.CampPotBlock;
import dev.wildercord.cooking.CookingRules;
import dev.wildercord.cooking.Meals;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import dev.wildercord.world.sites.oathhold.SixPrints;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadTrip.*;
import static dev.wildercord.folk.RoadTrail.Stage;
import static dev.wildercord.folk.RoadTrail.Stop;
import static dev.wildercord.folk.RoadTale.Turn;

/** This is still the original trip and reservation. Interruptions can
 * change the next stop, but never move or clone a character. */
final class RoadJourney {
    private RoadJourney(){}
    static final int SHARE_TICKS=91;
    static boolean live(Mob actor,ServerPlayer p,RoadTrip a){
        var job=RoadHand.look(actor);
        return a.equals(trip(actor)) && job!=null && job.id.equals(a.job()) && a.trail().isPresent()
                && owns(actor,p,a) && free(actor) && near(p,actor) && daytime(p.level()) && p.hurtTime==0;
    }

    private static boolean arrived(ServerLevel l,Mob m,ServerPlayer p,RoadTrip a,RoadTrail route){
        if(!settled(m,p,a))return false;
        return switch(route.stop()){
            case MARK -> l.isLoaded(a.feature());
            case FIRE -> RoadStops.lit(l,a.feature()) && inView(l,m,a.feature()) && inView(l,p,a.feature());
            case INN,WAGON -> RoadStops.here(l,m,p,route)!=null;
        };
    }

    private static boolean inView(ServerLevel l,net.minecraft.world.entity.LivingEntity actor,BlockPos fire){
        var hit=l.clip(new net.minecraft.world.level.ClipContext(actor.getEyePosition(),
                net.minecraft.world.phys.Vec3.atCenterOf(fire),net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,actor));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS || hit.getBlockPos().equals(fire)
                || hit.getBlockPos().equals(fire.above()) && l.getBlockState(fire.above()).is(Meals.CAMP_POT);
    }

    static String stopLine(ServerPlayer p,RoadTrip a,RoadTrail r){
        return switch(r.stop()){
            case MARK -> "arrived."+id(a.place());
            case WAGON -> "reach.wagon";
            case INN -> "reach.inn";
            case FIRE -> {
                var pot=a.feature().above();
                yield p.level().getBlockState(pot).is(Meals.CAMP_POT) && CampPotBlock.heated(p.level(),pot)
                        ?"reach.pot":"reach.fire";
            }
        };
    }

    private static void dock(Mob m,RoadHand job,ServerPlayer p,RoadTrip a,RoadTrail r,long now){
        var next=a.leg()==Leg.OUT?a.move(Leg.HERE,now):a;
        if(!arrived(p.level(),m,p,a,r)){
            if(r.stage()!=Stage.WAIT){
                set(m,next.with(r.stage(Stage.WAIT,now)));
                tell(m,job,p,r.hosted()?"wait.host":"wait.coals");
            }
            return;
        }
        var host=RoadStops.here(p.level(),m,p,r);
        set(m,next.with(r.stage(Stage.VISIT,now)));
        RoadTale.record(m,p,a,r.hosted()?Turn.MET:r.wet()?Turn.WET:Turn.ARRIVED,0,host);
        RoadCall.met(m,job,p);
        if(host!=null){
            host.getLookControl().setLookAt(m,40,24);
            m.getLookControl().setLookAt(host,40,24);
            LocalFolk.greet(host,true);
            say(host,p,host.getName().getString(),"welcome."+id(r.stop()),name(m,job));
        }else tell(m,job,p,stopLine(p,a,r));
    }

    static String shelter(Mob actor,ServerPlayer p,RoadTrip a){
        if(!live(actor,p,a))return "changed";
        var r=a.trail().orElseThrow();
        if(r.stage()!=Stage.RAIN)return "changed";
        var place=RoadStops.shelter(actor,p.level());
        if(place==null)return "no_roof";
        set(actor,a.with(r.weather(Stage.SEEK,place,p.level().getGameTime())));
        return "found_roof";
    }

    static String resume(Mob actor,ServerPlayer p,RoadTrip a){
        if(!live(actor,p,a))return "changed";
        var r=a.trail().orElseThrow();
        if(r.stage()!=Stage.REST && r.stage()!=Stage.RAIN)return "changed";
        var level=p.level();
        int care=Life.trait(actor,Temperament.Trait.CAUTION);
        if(level.isThundering() || level.isRainingAt(a.stop()) && (care>70 || actor.getHealth()<actor.getMaxHealth()*.6F))
            return "refuse_storm";
        set(actor,a.with(r.stage(Stage.WALK,level.getGameTime())));
        return "carry_on";
    }

    private static void dryOff(ServerLevel l,Mob m,RoadHand job,ServerPlayer p,RoadTrip a,
                               RoadTrail r,Driver driver,long now){
        if(r.stage()==Stage.SEEK){
            if(now-r.since()>155 || !RoadSurvey.clear(l,r.refuge()) || l.isRainingAt(r.refuge())){
                set(m,a.with(r.stage(Stage.RAIN,now)));
                tell(m,job,p,"no_roof");
            }else if(at(m,r.refuge()) && !l.isRainingAt(m.blockPosition())){
                waitHere(m,p);
                set(m,a.with(r.stage(Stage.REST,now)));
                RoadTale.record(m,p,a,Turn.SHELTER,0,null);
                tell(m,job,p,"take_cover");
            }else if(m.distanceToSqr(p)<=32)move(m,r.refuge(),driver,now,false);
            else waitHere(m,p);
            return;
        }
        waitHere(m,p);
        if(!l.isRaining() && now-r.since()>45){
            set(m,a.with(r.stage(Stage.WALK,now)));
            tell(m,job,p,"rain_over");
        }
    }

    private static boolean onCourse(Mob m,ServerPlayer p,RoadHand job,RoadTrip a,RoadTrail r,
                                    Driver driver,long now){
        var l=p.level();
        if(!r.wet() && (l.isRainingAt(m.blockPosition()) || l.isRainingAt(a.stop()))){
            waitHere(m,p);
            set(m,a.with(r.weather(Stage.RAIN,m.blockPosition(),now)));
            tell(m,job,p,"rain");
            return false;
        }
        if(!r.passed() && at(m,r.via())){
            set(m,a.with(r.checkpoint()));
            tell(m,job,p,job.id+".walk");
            return false;
        }
        if(r.hosted()?RoadTrail.atCounter(a.stop(),m.blockPosition(),m.getY()):at(m,a.stop())){
            waitHere(m,p);
            return settled(m,p,a);
        }
        if(now-r.since()>770){
            tell(m,job,p,"blocked");
            home(m,p,a,now);
        }else if(m.distanceToSqr(p)>32)waitHere(m,p);
        else move(m,r.passed()?a.stop():r.via(),driver,now,false);
        return false;
    }

    static void tick(ServerLevel l,Mob m,RoadHand job,ServerPlayer p,RoadTrip a,Driver driver,long now){
        var r=a.trail().orElseThrow();
        if(r.stage()==Stage.SHARE){
            waitHere(m,p);
            eat(m,job,p,a,r,driver,now);
            return;
        }
        // Opening the host's own trade is a real pause even if the
        // player has moved away from their companion to reach the till.
        // Leave the pending stage intact until the server closes the menu.
        if(r.hosted() && (r.stage()==Stage.VISIT || r.stage()==Stage.WAIT)
                && RoadStops.owner(l,r) instanceof net.minecraft.world.entity.npc.villager.AbstractVillager host
                && host.getTradingPlayer()==p){
            waitHere(m,p);
            if(r.stage()!=Stage.WAIT)set(m,a.with(r.stage(Stage.WAIT,now)));
            return;
        }
        if(FolkTalk.listening(p,m) && FolkTalk.inConversation(p)){
            waitHere(m,p);
            return;
        }
        switch(r.stage()){
            case RAIN,SEEK,REST -> dryOff(l,m,job,p,a,r,driver,now);
            case WALK -> {
                if(onCourse(m,p,job,a,r,driver,now))dock(m,job,p,a,r,now);
            }
            case WAIT -> {
                if(!at(m,a.stop()) && r.hosted() && now-r.since()<=340 && m.distanceToSqr(p)<32){
                    move(m,a.stop(),driver,now,false);
                    return;
                }
                waitHere(m,p);
                if(arrived(l,m,p,a,r))dock(m,job,p,a,r,now);
                else if(now-r.since()>340)leave(m,job,p,a,r,now);
            }
            case VISIT -> {
                if(!at(m,a.stop()) && r.hosted() && now-r.since()<WAIT && m.distanceToSqr(p)<32){
                    move(m,a.stop(),driver,now,false);
                    return;
                }
                waitHere(m,p);
                if(!settled(m,p,a))return;
                if(!arrived(l,m,p,a,r)){
                    set(m,a.with(r.stage(Stage.WAIT,now)));
                    tell(m,job,p,r.hosted()?"wait.host":"wait.coals");
                    return;
                }
                var host=RoadStops.here(l,m,p,r);
                if(host!=null && now-r.since()<70)m.getLookControl().setLookAt(host,35,22);
                if(!driver.observed && r.stop()==Stop.FIRE && observe(m,job,p,a,r,now)){
                    driver.observed=true;
                    driver.spoke=true;
                    return;
                }
                if(!driver.spoke && now-r.since()>88 && now-r.since()<150){
                    driver.spoke=true;
                    tell(m,job,p,r.hosted()?"reach."+id(r.stop()):job.id+".camp");
                }
                if(now-r.since()>WAIT)home(m,p,a,now);
            }
            case FINISHED -> {
                waitHere(m,p);
                if(now-r.since()>195)home(m,p,a,now);
            }
            default -> {}
        }
    }

    static void leave(Mob m,RoadHand job,ServerPlayer p,RoadTrip a,RoadTrail r,long now){
        if(r.stage()==Stage.WAIT){
            RoadTale.record(m,p,a,r.hosted()?Turn.LEFT:Turn.DARK,0,null);
            tell(m,job,p,r.hosted()?"miss.host":"miss.coals");
        }else if(r.stage()==Stage.RAIN || r.stage()==Stage.SEEK)
            RoadTale.record(m,p,a,Turn.WET,0,null);
        home(m,p,a,now);
    }

    private static boolean observe(Mob m,RoadHand job,ServerPlayer p,RoadTrip a,RoadTrail r,long now){
        var print=SixPrints.fire(p);
        var quilt=QuiltFire.at(p);
        Turn moment=null;
        if(print!=null && print.at().equals(a.feature()) && now-print.began()<SixPrints.VISIT)moment=Turn.SKETCH;
        else if(quilt!=null && quilt.active(now) && now-quilt.start()>=QuiltFire.OPEN
                && quilt.hearth().dimension()==p.level().dimension() && quilt.hearth().pos().equals(a.feature()))
            moment=Turn.QUILT;
        if(moment==null || now-r.since()<38)return false;
        var prior=Life.history(m).last(Life.identity(p),LifeHistory.Event.CONFIDENCE);
        if(prior!=null && prior.when()>=a.started())return false;
        RoadTale.record(m,p,a,moment,0,null);
        m.getLookControl().setLookAt(a.feature().getX()+.5,a.feature().getY()+.54,a.feature().getZ()+.5);
        tell(m,job,p,"see."+id(moment));
        return true;
    }

    static boolean ingredient(ServerPlayer p,CookingRules.Recipe meal,boolean spend){
        var item=Meals.MEALS.get(meal.id());
        return item!=null && RoadCraft.supplies(p.getInventory(),List.of(new RoadCraft.Part(item,1)),spend);
    }

    static String share(Mob m,ServerPlayer p,RoadTrip a,int index){
        if(!live(m,p,a))return "changed";
        var r=a.trail().orElseThrow();
        long now=p.level().getGameTime();
        if(index<0 || index>=CookingRules.RECIPES.size() || r.stage()!=Stage.VISIT || a.expires()-now<115
                || !arrived(p.level(),m,p,a,r))return "changed";
        var meal=CookingRules.RECIPES.get(index);
        if(!ingredient(p,meal,false))return "lost_dish";
        set(m,a.with(r.share(meal.id(),now)));
        return "pour";
    }

    private static void eat(Mob m,RoadHand job,ServerPlayer p,RoadTrip a,RoadTrail r,Driver driver,long now){
        var l=p.level();
        var dish=CookingRules.RECIPES.stream().filter(k->k.id().equals(r.recipe())).findFirst().orElse(null);
        if(dish==null || !arrived(l,m,p,a,r) || !ingredient(p,dish,false)){
            home(m,p,a,now);
            tell(m,job,p,"changed");
            return;
        }
        var item=Meals.MEALS.get(dish.id());
        long elapsed=now-r.since();
        if(elapsed<SHARE_TICKS){
            int beat=bite(true,elapsed<44?0:1);
            if(elapsed>=beat && elapsed<beat+5 && driver.holdUntil<=beat){
                driver.holdUntil=beat+8;
                crumbs(m,l,item,4);
            }
            return;
        }
        // Invalidate stale choices before changing inventory. The visitor
        // keeps half the food value and their bowl, without duplicate buffs.
        set(m,a.with(r.stage(Stage.FINISHED,now)));
        if(!ingredient(p,dish,true)){tell(m,job,p,"lost_dish");return;}
        McEntities.placeItemBackInInventory(p,new ItemStack(Items.BOWL));
        p.getFoodData().eat((dish.nutrition()+1)/2,dish.saturation());
        m.heal(1.5F);
        RoadTale.record(m,p,a,Turn.SUPPER,1,RoadStops.here(l,m,p,r));
        tell(m,job,p,job.id+".meal");
    }
}
