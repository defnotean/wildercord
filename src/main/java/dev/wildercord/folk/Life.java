package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

public final class Life {
    private Life(){}
    private static final AttachmentType<LifeHistory> RECORD=AttachmentRegistry.create(
        Wildercord.id("life_history"),b->b.persistent(LifeHistory.CODEC).copyOnDeath());
    public static void init(){}
    public static LifeHistory history(LivingEntity who){
        return who.getAttachedOrElse(RECORD,LifeHistory.EMPTY);
    }
    public static int trait(LivingEntity actor,Temperament.Trait t){
        return history(actor).nature().value(actor.getUUID(),t);
    }
    public static LifeHistory.Tie toward(LivingEntity actor,UUID other){
        return history(actor).toward(actor.getUUID(),other,actor.level().getGameTime());
    }
    public static boolean remember(LivingEntity actor,LivingEntity other,LifeHistory.Event what,String about){
        return remember(actor,other.getUUID(),what,about,null,0);
    }
    public static boolean remember(LivingEntity actor,UUID other,LifeHistory.Event what,String about,
                                   @Nullable LivingEntity witness,int cost){
        if(actor.level().isClientSide() || about.length()>96)return false;
        var before=history(actor);
        var next=before.learn(actor.getUUID(),new LifeHistory.Memory(other,
            witness==null?LifeHistory.NONE:witness.getUUID(),what,about,
            actor.blockPosition().immutable(),actor.level().getGameTime(),cost));
        if(before==next)return false;
        actor.setAttached(RECORD,next);
        return true;
    }
}
