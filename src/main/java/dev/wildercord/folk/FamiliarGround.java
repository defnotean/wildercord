package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.Mob;

/** An animal remembers places it actually reached. Outside simulation
 * distance only its clock advances. Hunger never inflicts damage,
 * claims an item, or kills an animal in an unloaded field. */
public record FamiliarGround(long time,int food,int water,int energy,Optional<GlobalPos> bed,
        Optional<GlobalPos> grazing,Optional<GlobalPos> landing,UUID friend,UUID rider,String dish,
        int rides,long lastRide,long lastVisit,UUID keeper) {
    private static final Codec<Integer> GAUGE=Codec.intRange(0,100);
    public static final Codec<FamiliarGround> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.LONG.fieldOf("observed").forGetter(FamiliarGround::time),
        GAUGE.fieldOf("full").forGetter(FamiliarGround::food),
        GAUGE.fieldOf("drink").forGetter(FamiliarGround::water),
        GAUGE.fieldOf("rest").forGetter(FamiliarGround::energy),
        GlobalPos.CODEC.optionalFieldOf("resting").forGetter(FamiliarGround::bed),
        GlobalPos.CODEC.optionalFieldOf("feeding").forGetter(FamiliarGround::grazing),
        GlobalPos.CODEC.optionalFieldOf("route").forGetter(FamiliarGround::landing),
        UUIDUtil.CODEC.optionalFieldOf("company",LifeHistory.NONE).forGetter(FamiliarGround::friend),
        UUIDUtil.CODEC.optionalFieldOf("rider",LifeHistory.NONE).forGetter(FamiliarGround::rider),
        Codec.string(0,96).optionalFieldOf("taste","").forGetter(FamiliarGround::dish),
        Codec.intRange(0,1024).optionalFieldOf("rides",0).forGetter(FamiliarGround::rides),
        Codec.LONG.optionalFieldOf("ridden",-1L).forGetter(FamiliarGround::lastRide),
        Codec.LONG.optionalFieldOf("attention",-1L).forGetter(FamiliarGround::lastVisit),
        UUIDUtil.CODEC.optionalFieldOf("keeper",LifeHistory.NONE).forGetter(FamiliarGround::keeper)
    ).apply(i,FamiliarGround::new));
    private static int amount(long n){return Math.clamp(n,0,100);}
    static FamiliarGround first(UUID identity,long now){
        long s=Temperament.seed(identity);
        return new FamiliarGround(now,34+((int)s&63),32+((int)(s>>>9)&63),30+((int)(s>>>17)&63),
                Optional.empty(),Optional.empty(),Optional.empty(),LifeHistory.NONE,LifeHistory.NONE,"",0,-1,-1,LifeHistory.NONE);
    }
    /** A route practised with one rider isn't experience with a new
     * keeper. Older saves have no keeper field. Keep a matching rider's
     * training there, and keep social memories separately in LifeHistory. */
    FamiliarGround withKeeper(UUID owner,boolean exclusive){
        if(keeper.equals(owner) && (!exclusive || rider.equals(LifeHistory.NONE) || rider.equals(owner)))return this;
        boolean familiar=!owner.equals(LifeHistory.NONE) && owner.equals(rider);
        boolean retain=keeper.equals(owner) || keeper.equals(LifeHistory.NONE) && friend.equals(owner);
        return new FamiliarGround(time,food,water,energy,bed,grazing,familiar?landing:Optional.empty(),
                friend.equals(keeper) && !retain?LifeHistory.NONE:friend,
                familiar?rider:LifeHistory.NONE,dish,familiar?rides:0,familiar?lastRide:-1,retain?lastVisit:-1,owner);
    }
    private int spend(long now,long period){
        // Compute whole crossed intervals. Frequent petting or saving
        // between intervals cannot keep a companion permanently full.
        return amount(Math.floorDiv(now,period)-Math.floorDiv(time,period));
    }
    FamiliarGround at(long now){
        if(now<=time)return this;
        return new FamiliarGround(now,amount(food-spend(now,304)),amount(water-spend(now,236)),
            amount(energy-spend(now,261)),bed,grazing,landing,friend,rider,dish,rides,lastRide,lastVisit,keeper);
    }
    FamiliarGround refresh(GlobalPos at,AnimalDay.Action task,UUID other){
        boolean rest=task.rest(),eat=task.food(),drink=task==AnimalDay.Action.DRINK;
        return new FamiliarGround(time,amount(food+(eat?36:0)),amount(water+(drink?54:eat?5:0)),
            amount(energy+(rest?45:-1)),rest?Optional.of(at):bed,eat?Optional.of(at):grazing,landing,
            other.equals(LifeHistory.NONE)?friend:other,rider,dish,rides,lastRide,lastVisit,keeper);
    }
    /** Resting where we were ordered to wait needn't erase the
     * window or hearth that the animal chose for itself. */
    FamiliarGround rested(){
        return new FamiliarGround(time,food,water,amount(energy+24),bed,grazing,landing,
                friend,rider,dish,rides,lastRide,lastVisit,keeper);
    }
    FamiliarGround greet(UUID who,GlobalPos at,String flavour){
        boolean meal=!flavour.isBlank();
        return new FamiliarGround(time,meal?amount(food+36):food,meal?amount(water+12):water,energy,
                bed,meal?Optional.of(at):grazing,landing,who,rider,meal?flavour:dish,rides,lastRide,time,keeper);
    }
    FamiliarGround homecoming(UUID who,GlobalPos at){
        int count=rider.equals(who)?Math.min(1024,rides+1):1;
        return new FamiliarGround(time,food,water,amount(energy-6),bed,grazing,Optional.of(at),
                friend,who,dish,count,time,lastVisit,keeper);
    }
    static GlobalPos here(Mob m){return GlobalPos.of(m.level().dimension(),m.blockPosition().immutable());}
}
