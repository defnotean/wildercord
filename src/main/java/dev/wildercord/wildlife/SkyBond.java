package dev.wildercord.wildlife;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.FamiliarGround;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/** The Circle Ten reward is a call to the rider's one skyray. No
 * bridle carries a creature ID. A borrowed bridle calls the borrower's
 * own companion, and never grants access to the lender's history. */
record SkyBond(UUID keeper,UUID first,UUID current,LifeHistory history,Optional<FamiliarGround> route){
    static final Codec<SkyBond> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("keeper").forGetter(SkyBond::keeper),
        UUIDUtil.CODEC.fieldOf("first").forGetter(SkyBond::first),
        UUIDUtil.CODEC.fieldOf("body").forGetter(SkyBond::current),
        LifeHistory.CODEC.optionalFieldOf("story",LifeHistory.EMPTY).forGetter(SkyBond::history),
        FamiliarGround.CODEC.optionalFieldOf("journey").forGetter(SkyBond::route)
    ).apply(i,SkyBond::new));
    private static final class Record {
        static final AttachmentType<SkyBond> FLIGHT=AttachmentRegistry.create(
                Wildercord.id("bridle_companion"),b->b.persistent(CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){Record.init();}
    static @Nullable SkyBond get(ServerPlayer owner){
        var bond=owner.getAttached(Record.FLIGHT);
        return bond!=null && bond.keeper.equals(owner.getUUID())?bond:null;
    }
    void save(ServerPlayer owner){
        if(keeper.equals(owner.getUUID()))owner.setAttached(Record.FLIGHT,this);
    }
    static SkyBond meet(ServerPlayer owner,BondedSkyray ray){
        return new SkyBond(owner.getUUID(),ray.individual(),ray.getUUID(),
                Life.embedded(ray),Everyday.savedGround(ray));
    }
    boolean active(UUID who,UUID body){return keeper.equals(who) && current.equals(body);}
    SkyBond called(UUID body){return new SkyBond(keeper,first,body,history,route);}
    SkyBond learn(LifeHistory next){return new SkyBond(keeper,first,current,next,route);}
    SkyBond landed(FamiliarGround next){return new SkyBond(keeper,first,current,history,Optional.of(next));}

    /** Riderless motion only. A ray that knows its rider dips a little
     * to meet them at a familiar landing. No change to steering. */
    double hover(long tick,double attention){
        int curious=history.nature().value(first,Temperament.Trait.CURIOSITY);
        double phase=Math.floorMod(Temperament.seed(first),1024)*Math.PI/512;
        double rhythm=.076+.00052*curious;
        return Math.sin(phase+tick*rhythm)*(.0029+curious*.000021)*(1-.36*attention);
    }
    double attention(){
        int rides=route.map(FamiliarGround::rides).orElse(0);
        var bond=history.toward(first,keeper,0);
        return rides<1?0:Math.clamp(.16+rides*.083+(bond.affection()-bond.fear())*.009,0,1);
    }
}
