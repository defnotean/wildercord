package dev.wildercord.wildlife;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.FamiliarGround;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;

/** Only a retired journal entry needs a second copy of the individual.
 * A new tame of the same variant starts its own life. Never replay an
 * inventory, equipment, trial, effects, owner rights or active AI. */
record SuzuMemory(UUID keeper,int variant,UUID first,LifeHistory story,Optional<FamiliarGround> home){
    static final Codec<SuzuMemory> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("keeper").forGetter(SuzuMemory::keeper),
        Codec.intRange(0,3).fieldOf("variant").forGetter(SuzuMemory::variant),
        UUIDUtil.CODEC.fieldOf("first").forGetter(SuzuMemory::first),
        LifeHistory.CODEC.optionalFieldOf("story",LifeHistory.EMPTY).forGetter(SuzuMemory::story),
        FamiliarGround.CODEC.optionalFieldOf("home").forGetter(SuzuMemory::home)
    ).apply(i,SuzuMemory::new));
    static Optional<SuzuMemory> retire(ShrineCat cat){
        var owner=ShrineCatJournal.ownerUuid(cat);
        if(owner==null || !cat.isTame() || cat.getRole()!=ShrineCatRules.ROLE_TAMED)return Optional.empty();
        return Optional.of(new SuzuMemory(owner,cat.variant().id,Life.identity(cat),Life.history(cat),
            Everyday.savedGround(cat).filter(h->owner.equals(h.keeper()))));
    }
    boolean belongs(UUID owner,ShrineCatRules.Variant which){
        return owner.equals(keeper) && which.id==variant && !first.equals(LifeHistory.NONE);
    }
    static boolean restore(ShrineCat cat,UUID owner,ShrineCatJournal.Entry entry){
        if(!entry.retired() || entry.transferring() || cat.getRole()!=ShrineCatRules.ROLE_TAMED ||
            cat.getUUID().equals(entry.entityId()))return false;
        var before=entry.memory().orElseGet(()->new SuzuMemory(owner,cat.variant().id,entry.entityId(),
            LifeHistory.EMPTY,Optional.empty()));
        return before.belongs(owner,cat.variant()) &&
            Life.restoreCompanion(cat,owner,before.first,before.story,before.home);
    }
}
