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
    /** Recreated companions own their journal through their keeper.
     * Other mobs keep it on the entity and cost nothing on disk until
     * something happens. A single conversion keeps the original self. */
    public interface Journal {
        UUID individual();
        LifeHistory story();
        void story(LifeHistory next);
    }
    private static final AttachmentType<UUID> BORN=AttachmentRegistry.create(
        Wildercord.id("first_identity"),b->b.persistent(net.minecraft.core.UUIDUtil.CODEC));
    public static UUID identity(LivingEntity who){
        if(who instanceof Journal journal)return journal.individual();
        return who.getAttachedOrElse(BORN,who.getUUID());
    }
    static void inherit(LivingEntity original,LivingEntity changed){
        if(original==changed || changed instanceof Journal || original instanceof Journal)return;
        var born=identity(original);
        if(!born.equals(changed.getUUID()))changed.setAttached(BORN,born);
        if(original.hasAttached(RECORD) && !changed.hasAttached(RECORD))
            changed.setAttached(RECORD,history(original));
    }
    public static void init(){Everyday.init();}
    public static LifeHistory history(LivingEntity who){
        if(who instanceof Journal journal)return journal.story();
        return who.getAttachedOrElse(RECORD,LifeHistory.EMPTY);
    }
    public static int trait(LivingEntity actor,Temperament.Trait t){
        return history(actor).nature().value(identity(actor),t);
    }
    public static LifeHistory.Tie toward(LivingEntity actor,UUID other){
        return history(actor).toward(identity(actor),other,actor.level().getGameTime());
    }
    public static boolean remember(LivingEntity actor,LivingEntity other,LifeHistory.Event what,String about){
        return remember(actor,identity(other),what,about,null,0);
    }
    public static boolean remember(LivingEntity actor,UUID other,LifeHistory.Event what,String about,
                                   @Nullable LivingEntity witness,int cost){
        if(actor.level().isClientSide() || about.length()>96)return false;
        var before=history(actor);
        var next=before.learn(identity(actor),new LifeHistory.Memory(other,
            witness==null?LifeHistory.NONE:identity(witness),what,about,
            actor.blockPosition().immutable(),actor.level().getGameTime(),cost));
        if(before==next)return false;
        if(actor instanceof Journal journal)journal.story(next);
        else actor.setAttached(RECORD,next);
        return true;
    }
}
