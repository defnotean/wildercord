package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.AnimalDay.Action.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** A pet that has been asked to wait can still notice an arrival.
 * One remembered outing and one pending absence at most. Dinner and
 * resting places already belong to FamiliarGround. No permanent order
 * is ever inferred from an outing, and no inventory is touched. */
final class Fireside {
    private Fireside(){}
    static final int AWAY=180,QUIET=2400,INVITATION=160;
    record Place(UUID keeper,GlobalPos spot,long when,boolean bank){
        static final Codec<Place> CODEC=RecordCodecBuilder.create(i->i.group(
                UUIDUtil.CODEC.fieldOf("keeper").forGetter(Place::keeper),
                GlobalPos.CODEC.fieldOf("place").forGetter(Place::spot),
                Codec.LONG.fieldOf("when").forGetter(Place::when),
                Codec.BOOL.optionalFieldOf("bank",false).forGetter(Place::bank)
        ).apply(i,Place::new));
        boolean ours(UUID visitor,GlobalPos here,long now){
            return when>=0 && when<=now && spot.dimension()==here.dimension()
                    && keeper.equals(visitor) && !keeper.equals(LifeHistory.NONE);
        }
        boolean waiting(UUID visitor,GlobalPos here,long now){
            return ours(visitor,here,now) && spot.equals(here) && now-when>=AWAY;
        }
    }
    static final class Data {
        private Data(){}
        static final AttachmentType<Place> SPOT=AttachmentRegistry.create(
                Wildercord.id("shared_pet_outing"),b->b.persistent(Place.CODEC));
        static final AttachmentType<Place> WATCH=AttachmentRegistry.create(
                Wildercord.id("pet_at_the_door"),b->b.persistent(Place.CODEC));
        static void init(){}
    }
    static void init(){Data.init();}
    static boolean household(Mob m){
        return m.getType()==EntityTypes.CAT && m.getClass()==Cat.class
            || m.getType()==EntityTypes.WOLF && m.getClass()==Wolf.class;
    }
    static void enrol(Mob m,int priority){
        if(!household(m) || !(m instanceof TamableAnimal pet))return;
        var greeting=new FiresideGreeting(pet);
        // Vanilla sitting still owns MOVE and JUMP. Begging has first
        // refusal at priority nine. The walk runs at AnimalDay priority.
        m.getGoalSelector().addGoal(m instanceof Wolf?9:11,greeting);
        m.getGoalSelector().addGoal(priority,new FiresideWalk(pet,greeting));
    }
    static void remember(Mob pet,ServerPlayer keeper,GlobalPos site,boolean bank){
        if(!household(pet) || Life.temporary(pet) || pet.level()!=keeper.level()
                || !(pet instanceof TamableAnimal tame) || !tame.isOwnedBy(keeper)
                || !Everyday.owner(pet).equals(keeper.getUUID()) || !pet.isAlive() || pet.isRemoved()
                || !keeper.isAlive() || keeper.isSpectator() || keeper.isRemoved() || !pet.hasLineOfSight(keeper)
                || site.dimension()!=keeper.level().dimension() || !Pasture.dry(keeper.level(),site.pos(),pet)
                || bank && !Pasture.allowed(keeper.level(),pet,site.pos(),DRINK))return;
        pet.setAttached(Data.SPOT,new Place(keeper.getUUID(),site,pet.level().getGameTime(),bank));
    }
    static boolean known(LifeHistory story,UUID pet,UUID person,long now){
        var bond=story.toward(pet,person,now);
        if(bond.familiarity()<4 || bond.fear()>5 || bond.trust()<1 || bond.resentment()>8)return false;
        for(var m:story.memories().reversed()){
            if(m.when()>now || !m.other().equals(person))continue;
            switch(m.what()){
                case HARM,FRIGHT-> {return false;}
                case TRAINED,SHARED,FED,CATCH,RESCUE,TRIP-> {return true;}
                default->{}
            }
        }
        return false;
    }
    static boolean quiet(LifeHistory book,UUID owner,long now){
        var prior=book.last(owner,RETURN);
        return prior!=null && prior.subject().startsWith("door_")
                && now>=prior.when() && now-prior.when()<QUIET;
    }
    enum Want {
        HELLO("door_hello",""), REST("door_eyes_heavy",""), CARE("door_stay_close",""),
        BOWL("door_supper","A glance at your hand, then at the usual place for dinner."),
        PERCH("door_window","Whiskers turn towards the old lookout."),
        HEARTH("door_warmth","A look towards the warm stones, then back to you."),
        TURN("door_turn","The same quick turn as the feather game."),
        BANK("door_cast","Both ears point towards the old fishing bank.");
        final String memory,hint;
        Want(String memory,String hint){this.memory=memory;this.hint=hint;}
        boolean walk(){return !hint.isEmpty();}
    }
    static Want choose(boolean cat,int play,int independence,int affection,int food,int water,
                       int energy,boolean hurt,boolean fed,Want familiar,Want rest){
        if(hurt)return Want.CARE;
        if(energy<24)return Want.REST;
        if(fed && food<=40)return Want.BOWL;
        if(water<=36 && familiar==Want.BANK)return Want.BANK;
        if(rest.walk() && (energy<=45 || cat && independence>play+affection/3))return rest;
        if(familiar.walk() && (familiar==Want.BANK || play+affection>=36))return familiar;
        return rest.walk()?rest:Want.HELLO;
    }
    record Invitation(UUID owner,Want want,GlobalPos start,GlobalPos goal,long when){
        boolean fresh(UUID who,GlobalPos here,long now){
            return owner.equals(who) && start.equals(here) && now>=when && now-when<=INVITATION;
        }
    }
    private static boolean at(ServerLevel level,Tag point,TamableAnimal pet,ServerPlayer p){
        return point.place()!=null && point.place().dimension()==level.dimension()
                && FiresideWalk.open(level,pet,p,point.place().pos(),point.want());
    }
    private record Tag(Want want,GlobalPos place){}
    static Invitation plan(ServerLevel l,TamableAnimal pet,ServerPlayer keeper,long now){
        var id=keeper.getUUID();
        var home=Everyday.ground(pet);
        var here=FamiliarGround.here(pet);
        var book=Life.history(pet);
        var bond=Life.toward(pet,id);
        var route=pet.getAttached(Data.SPOT);
        var usual=new Tag(Want.HELLO,here);
        if(route!=null && route.ours(id,here,now)){
            var place=new Tag(route.bank?Want.BANK:Want.TURN,route.spot);
            if(at(l,place,pet,keeper))usual=place;
        }
        var meal=new Tag(Want.BOWL,home.grazing().orElse(null));
        var paid=book.last(id,FED);
        boolean supper=paid!=null && !home.dish().isBlank() && meal.place!=null
                && paid.where().equals(meal.place.pos()) && home.food()<=40 && at(l,meal,pet,keeper);
        var rest=new Tag(Want.HELLO,here);
        if(pet instanceof Cat && home.bed().isPresent()){
            var shelf=new Tag(Want.PERCH,home.bed().get());
            var warmth=new Tag(Want.HEARTH,home.bed().get());
            if(at(l,shelf,pet,keeper))rest=shelf;
            else if(at(l,warmth,pet,keeper))rest=warmth;
        }
        var choice=choose(pet instanceof Cat,Life.trait(pet,PLAYFULNESS),Life.trait(pet,INDEPENDENCE),
                bond.affection(),home.food(),home.water(),home.energy(),pet.getHealth()<pet.getMaxHealth()*.55
                || keeper.getHealth()<keeper.getMaxHealth()*.55 && Life.trait(pet,COMPASSION)+bond.trust()>34,
                supper,usual.want,rest.want);
        GlobalPos goal=switch(choice){
            case BOWL->meal.place;
            case TURN,BANK->usual.place;
            case HEARTH,PERCH->rest.place;
            default->here;
        };
        return new Invitation(id,choice,here,goal,now);
    }
}
