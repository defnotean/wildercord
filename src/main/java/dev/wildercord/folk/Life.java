package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.player.WildercordAttachments;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

public final class Life {
    private Life(){}
    private static final AttachmentType<LifeHistory> RECORD=AttachmentRegistry.create(
        Wildercord.id("life_history"),b->b.persistent(LifeHistory.CODEC));
    private static final AttachmentType<LifeHistory> BRIEF=AttachmentRegistry.create(
        Wildercord.id("brief_history"),b->{});
    static boolean temporary(LivingEntity who){
        return who.hasAttached(WildercordAttachments.SPIRIT_UNTIL)
                || who instanceof dev.wildercord.familiar.Wisp wisp && wisp.wild();
    }
    /** Recreated companions own their journal through their keeper.
     * Other mobs keep it on the entity and cost nothing on disk until
     * something happens. A single conversion keeps the original self. */
    public interface Journal {
        UUID individual();
        LifeHistory story();
        void story(LifeHistory next);
        default boolean writable(){return true;}
    }
    private static final AttachmentType<UUID> BORN=AttachmentRegistry.create(
        Wildercord.id("first_identity"),b->b.persistent(net.minecraft.core.UUIDUtil.CODEC));
    public static UUID identity(LivingEntity who){
        if(who instanceof Journal journal)return journal.individual();
        return who.getAttachedOrElse(BORN,who.getUUID());
    }
    /** A retired animal's journal can supply a replacement, while the
     * fresh body keeps its own entity UUID. Never overwrite a live
     * animal, a fresh tame with existing memories, or another owner. */
    public static boolean restoreCompanion(net.minecraft.world.entity.TamableAnimal animal,UUID owner,
                UUID original,LifeHistory history,java.util.Optional<FamiliarGround> home){
        if(!(animal.level() instanceof net.minecraft.server.level.ServerLevel level) || animal instanceof Journal ||
                !animal.isTame() || !animal.isAlive() || animal.isRemoved() || temporary(animal) ||
                original.equals(LifeHistory.NONE) || owner.equals(LifeHistory.NONE) ||
                level.getEntity(animal.getUUID())!=null || !owner.equals(Everyday.owner(animal)) ||
                animal.hasAttached(BORN) || animal.hasAttached(RECORD) || Everyday.hasHome(animal))return false;
        if(!original.equals(animal.getUUID()))animal.setAttached(BORN,original);
        if(!history.equals(LifeHistory.EMPTY))animal.setAttached(RECORD,history);
        home.filter(before->before.keeper().equals(owner)).ifPresent(before->Everyday.keep(animal,before));
        return true;
    }
    static void inherit(LivingEntity original,LivingEntity changed){
        if(original==changed || changed instanceof Journal || original instanceof Journal)return;
        var born=identity(original);
        if(!born.equals(changed.getUUID()))changed.setAttached(BORN,born);
        if(original.hasAttached(RECORD) && !changed.hasAttached(RECORD))
            changed.setAttached(RECORD,history(original));
    }
    public static void init(){
        // Fabric's copyOnDeath also transfers a record to every child
        // of a split slime. Only respawning players and one-to-one
        // conversions (see Everyday) are the same individual.
        ServerPlayerEvents.COPY_FROM.register((before,after,alive)->{
            if(before.hasAttached(RECORD))after.setAttached(RECORD,history(before));
        });
        OfferedHand.init();
        Everyday.init();
    }
    /** A waiting companion from an earlier save may still have a
     * body-bound record predating its keeper's private journal. */
    public static LifeHistory embedded(LivingEntity who){
        return who.getAttachedOrElse(RECORD,LifeHistory.EMPTY);
    }
    public static LifeHistory history(LivingEntity who){
        if(who instanceof Journal journal)return journal.story();
        return who.getAttachedOrElse(temporary(who)?BRIEF:RECORD,LifeHistory.EMPTY);
    }
    public static int trait(LivingEntity actor,Temperament.Trait t){
        return history(actor).nature().value(identity(actor),t);
    }
    public static LifeHistory.Tie toward(LivingEntity actor,UUID other){
        return history(actor).toward(identity(actor),other,actor.level().getGameTime());
    }
    public static boolean remember(LivingEntity actor,LivingEntity other,LifeHistory.Event what,String about){
        if(temporary(other) && !temporary(actor) || other instanceof Journal j && !j.writable())return false;
        return remember(actor,identity(other),what,about,null,0);
    }
    public static boolean remember(LivingEntity actor,UUID other,LifeHistory.Event what,String about,
                                   @Nullable LivingEntity witness,int cost){
        if(actor.level().isClientSide() || about.length()>96 || actor instanceof Journal j && !j.writable())return false;
        var before=history(actor);
        var next=before.learn(identity(actor),new LifeHistory.Memory(other,
            witness==null?LifeHistory.NONE:identity(witness),what,about,
            actor.blockPosition().immutable(),actor.level().getGameTime(),cost));
        if(before==next)return false;
        if(actor instanceof Journal journal)journal.story(next);
        else actor.setAttached(temporary(actor)?BRIEF:RECORD,next);
        return true;
    }
}
