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
        int rides,long lastRide,long lastVisit) {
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
        Codec.LONG.optionalFieldOf("attention",-1L).forGetter(FamiliarGround::lastVisit)
    ).apply(i,FamiliarGround::new));
    private static int amount(long n){return Math.clamp(n,0,100);}
    static FamiliarGround first(UUID identity,long now){
        long s=Temperament.seed(identity);
        return new FamiliarGround(now,34+((int)s&63),32+((int)(s>>>9)&63),30+((int)(s>>>17)&63),
                Optional.empty(),Optional.empty(),Optional.empty(),LifeHistory.NONE,LifeHistory.NONE,"",0,-1,-1);
    }
    private int spend(long now,long period){
        // Compute whole crossed intervals. Frequent petting or saving
        // between intervals cannot keep a companion permanently full.
        return amount(Math.floorDiv(now,period)-Math.floorDiv(time,period));
    }
    FamiliarGround at(long now){
        if(now<=time)return this;
        return new FamiliarGround(now,amount(food-spend(now,304)),amount(water-spend(now,236)),
            amount(energy-spend(now,261)),bed,grazing,landing,friend,rider,dish,rides,lastRide,lastVisit);
    }
    FamiliarGround refresh(GlobalPos at,AnimalDay.Action task,UUID other){
        boolean rest=task.rest(),eat=task.food(),drink=task==AnimalDay.Action.DRINK;
        return new FamiliarGround(time,amount(food+(eat?36:0)),amount(water+(drink?54:eat?5:0)),
            amount(energy+(rest?45:-1)),rest?Optional.of(at):bed,eat?Optional.of(at):grazing,landing,
            other.equals(LifeHistory.NONE)?friend:other,rider,dish,rides,lastRide,lastVisit);
    }
    FamiliarGround greet(UUID who,GlobalPos at,String flavour){
        boolean meal=!flavour.isBlank();
        return new FamiliarGround(time,meal?amount(food+36):food,meal?amount(water+12):water,energy,
                bed,meal?Optional.of(at):grazing,landing,who,rider,meal?flavour:dish,rides,lastRide,time);
    }
    FamiliarGround homecoming(UUID who,GlobalPos at){
        int count=rider.equals(who)?Math.min(1024,rides+1):1;
        return new FamiliarGround(time,food,water,amount(energy-6),bed,grazing,Optional.of(at),
                friend,who,dish,count,time,lastVisit);
    }
    static GlobalPos here(Mob m){return GlobalPos.of(m.level().dimension(),m.blockPosition().immutable());}
}
