package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

/** Extra directions for a longer visit. The parent trip still owns the
 * visitor, clock, reservation and the one worker walking this path. */
record RoadTrail(Stop stop,BlockPos via,Optional<UUID> host,Stage stage,long since,
                 BlockPos refuge,boolean passed,boolean wet,String recipe) {
    static boolean toward(@org.jspecify.annotations.Nullable BlockPos wanted,BlockPos actual){
        return wanted!=null && actual.getX()==wanted.getX() && actual.getZ()==wanted.getZ()
            && Math.abs(wanted.getY()-actual.getY())<=1;
    }
    /** A visitor can be close to the destination and still be standing
     * on the far side of an inn table. Step onto the tile we reserved. */
    static boolean atCounter(BlockPos landing,BlockPos feet,double y){
        return landing.equals(feet) && Math.abs(y-landing.getY())<.4;
    }
    // An adult can be within the usual arrival radius with half their
    // body still inside an inn's door. Finish the last step before the
    // companion gives control back to their ordinary work schedule.
    static boolean clearedDoor(Stop place,BlockPos home, BlockPos feet){
        return place!=Stop.INN || home.equals(feet);
    }
    enum Stop { FIRE, INN, WAGON, MARK }
    enum Stage { WALK, RAIN, SEEK, REST, VISIT, WAIT, SHARE, FINISHED }
    static final int RANGE=28;
    static final Codec<RoadTrail> CODEC=RecordCodecBuilder.create(i->i.group(
        symbol(Stop.class).fieldOf("stop").forGetter(RoadTrail::stop),
        BlockPos.CODEC.fieldOf("via").forGetter(RoadTrail::via),
        UUIDUtil.CODEC.optionalFieldOf("host").forGetter(RoadTrail::host),
        symbol(Stage.class).fieldOf("stage").forGetter(RoadTrail::stage),
        Codec.LONG.fieldOf("since").forGetter(RoadTrail::since),
        BlockPos.CODEC.fieldOf("refuge").forGetter(RoadTrail::refuge),
        Codec.BOOL.fieldOf("passed").forGetter(RoadTrail::passed),
        Codec.BOOL.fieldOf("wet").forGetter(RoadTrail::wet),
        Codec.string(0,40).optionalFieldOf("dish","").forGetter(RoadTrail::recipe)
    ).apply(i,RoadTrail::new));

    static <E extends Enum<E>> Codec<E> symbol(Class<E> type) {
        return Codec.STRING.comapFlatMap(name->{
            try{return com.mojang.serialization.DataResult.success(Enum.valueOf(type,name));}
            catch(IllegalArgumentException e){return com.mojang.serialization.DataResult.error(()->"Unknown outing option");}
        },Enum::name);
    }

    boolean hosted(){return stop==Stop.INN || stop==Stop.WAGON;}

    boolean fits(RoadTrip a){
        boolean visiting=stage==Stage.VISIT || stage==Stage.WAIT || stage==Stage.SHARE || stage==Stage.FINISHED;
        return a.activity()==RoadTrip.Activity.WALK && host.isPresent()==hosted()
            && (a.leg()==RoadTrip.Leg.BACK || visiting==(a.leg()==RoadTrip.Leg.HERE))
            && a.started()<=since && since<=a.expires()
            && a.door().distSqr(via)<=RANGE*RANGE && via.distSqr(a.stop())<=RANGE*RANGE
            && a.door().distSqr(refuge)<=(RANGE+9)*(RANGE+9)
            && (stage!=Stage.SHARE || dev.wildercord.cooking.CookingRules.RECIPES.stream().anyMatch(r->r.id().equals(recipe)));
    }

    RoadTrail stage(Stage next,long now){
        return new RoadTrail(stop,via,host,next,now,refuge,passed,wet,"");
    }
    RoadTrail checkpoint(){
        return new RoadTrail(stop,via,host,stage,since,refuge,true,wet,recipe);
    }
    RoadTrail weather(Stage next,BlockPos under,long now){
        return new RoadTrail(stop,via,host,next,now,under.immutable(),passed,true,"");
    }
    RoadTrail share(String dish,long now){
        return new RoadTrail(stop,via,host,Stage.SHARE,now,refuge,passed,wet,dish);
    }
}
