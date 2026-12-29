package dev.wildercord.wildlife;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.folk.Temperament.Trait;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/** A cat left at home can remember the departure across chunk saves.
 * Only the current keeper may answer. Neither a successful greeting
 * nor an ignored one changes the cat's sit, loaf, follow or combat orders. */
final class SuzuDay {
    private SuzuDay(){}
    record Absence(UUID keeper,long since,BlockPos bed){
        static final Codec<Absence> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("keeper").forGetter(Absence::keeper),
            Codec.LONG.fieldOf("since").forGetter(Absence::since),
            BlockPos.CODEC.fieldOf("bed").forGetter(Absence::bed)
        ).apply(i,Absence::new));
        boolean matches(UUID current,long now,BlockPos pos){
            return current.equals(keeper) && now>=since && bed.distSqr(pos)<=4;
        }
        boolean missed(long now){return now>=since && now-since>=180;}
    }
    private static final class Data {
        static final AttachmentType<Absence> AWAY=AttachmentRegistry.create(Wildercord.id("suzu_wait"),
            b->b.persistent(Absence.CODEC));
        static final AttachmentType<SuzuRitual> INVITATION=AttachmentRegistry.create(
            Wildercord.id("suzu_invitation"),b->{});
        static final AttachmentType<SuzuRitual> PENDING=AttachmentRegistry.create(
            Wildercord.id("suzu_waiting_for_answer"),b->{});
        static final AttachmentType<Long> POSE=AttachmentRegistry.create(Wildercord.id("suzu_welcome"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){Data.init();}
    static void join(ShrineCat cat,Player p){
        if(!cat.isOwnedBy(p) || cat.getRole()!=ShrineCatRules.ROLE_TAMED)return;
        String name="suzu.first."+cat.variant().key;
        Life.remember(cat,p,Event.SHARED,name);
        Life.remember(p,cat,Event.SHARED,name);
    }
    static void found(ShrineCat cat,ServerPlayer p){
        if(!cat.isOwnedBy(p) || cat.getRole()!=ShrineCatRules.ROLE_TAMED)return;
        String name="suzu.rejoined."+cat.variant().key;
        Life.remember(cat,p,Event.RETURN,name);
        Life.remember(p,cat,Event.RETURN,name);
        cat.setAttached(Data.POSE,SuzuPosture.stamp(cat.variant(),p.level().getGameTime(),true));
    }
    static void clear(ShrineCat cat){
        var request=cat.getAttached(Data.PENDING);
        if(request!=null){request.cancel();cat.removeAttached(Data.PENDING);}
        if(cat.hasAttached(Data.AWAY))cat.removeAttached(Data.AWAY);
        if(cat.hasAttached(Data.POSE))cat.removeAttached(Data.POSE);
        if(cat.getOwner() instanceof ServerPlayer p){
            var turn=p.getAttached(Data.INVITATION);
            if(turn!=null && turn.cat.equals(cat.getUUID()))p.removeAttached(Data.INVITATION);
        }
    }
    static long pose(ShrineCat cat){return cat.getAttachedOrElse(Data.POSE,0L);}
    private static boolean calm(ShrineCat cat){
        return cat.isTame() && cat.getRole()==ShrineCatRules.ROLE_TAMED && cat.isOrderedToSit() &&
            cat.onGround() && SuzuRescue.free(cat) && !cat.isOnFire() && !cat.isInWater() &&
            cat.getTarget()==null && cat.hurtTime==0;
    }
    private static boolean present(ShrineCat cat,ServerPlayer p){
        return p.level()==cat.level() && p.isAlive() && !p.isRemoved() && !p.isInvisible() &&
            !p.isSpectator() && !p.isSleeping() && !p.isPassenger() && p.hurtTime==0 &&
            p.onGround() && !p.isOnFire() && cat.distanceToSqr(p)<=25 && cat.isOwnedBy(p) &&
            cat.hasLineOfSight(p) && p.hasLineOfSight(cat) && !FolkTalk.inConversation(p);
    }
    private static String subject(ShrineCat cat){return "suzu.welcome."+cat.variant().key;}
    private static boolean familiar(ShrineCat cat,ServerPlayer p){
        var old=Life.history(cat).last(p.getUUID(),Event.RETURN);
        return old!=null && old.subject().equals(subject(cat));
    }
    static void tick(ServerLevel l,ShrineCat cat){
        if(Math.floorMod(cat.tickCount+cat.getId(),5)!=0)return;
        var gone=cat.getAttached(Data.AWAY);
        var active=cat.getAttached(Data.PENDING);
        if(!calm(cat)){
            // A recovered cat may be standing during its short welcome.
            if(gone!=null || active!=null)clear(cat);
            return;
        }
        long now=l.getGameTime();
        if(active!=null && (!active.live(now) || !(cat.getOwner() instanceof ServerPlayer guest)
            || guest.getAttached(Data.INVITATION)!=active || cat.distanceToSqr(guest)>49 ||
            !guest.isAlive() || guest.hurtTime>0 || guest.isSpectator())){
            clear(cat);
            return;
        }
        var owner=ShrineCatJournal.ownerUuid(cat);
        if(owner==null || gone!=null && !gone.matches(owner,now,cat.blockPosition())){
            clear(cat);
            return;
        }
        if(!(cat.getOwner() instanceof ServerPlayer p) || cat.distanceToSqr(p)>121){
            if(gone==null){
                var tie=Life.toward(cat,owner);
                if(tie.familiarity()>=3 && tie.fear()<12)
                    cat.setAttached(Data.AWAY,new Absence(owner,now,cat.blockPosition().immutable()));
            }
            return;
        }
        var turn=p.getAttached(Data.INVITATION);
        if(turn!=null && !turn.live(now)){
            p.removeAttached(Data.INVITATION);
            turn=null;
        }
        if(turn!=null){
            if(turn.cat.equals(cat.getUUID()) && present(cat,p))respond(l,cat,p,turn,false);
            return;
        }
        if(gone==null || cat.distanceToSqr(p)>25)return;
        if(!gone.missed(now)){cat.removeAttached(Data.AWAY);return;}
        if(!present(cat,p))return;
        cat.removeAttached(Data.AWAY);
        var previous=Life.history(cat).last(owner,Event.RETURN);
        if(previous!=null && now-previous.when()<1200 || Life.toward(cat,owner).fear()>=12)return;
        var offer=new SuzuRitual(cat.getUUID(),cat.variant(),now,Life.trait(cat,Trait.PATIENCE),familiar(cat,p));
        p.setAttached(Data.INVITATION,offer);
        cat.setAttached(Data.PENDING,offer);
        cat.setAttached(Data.POSE,SuzuPosture.stamp(cat.variant(),now,false));
        cat.getLookControl().setLookAt(p,28,22);
        p.sendOverlayMessage(Component.literal(offer.invitation()));
        if(!cat.isSilent())l.playSound(null,cat.blockPosition(),
            cat.variant().bellCollar?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.CAT_PURREOW_BABY.value(),
            SoundSource.NEUTRAL,.41F,.92F+cat.variant().id*.061F);
    }
    static void chime(ServerLevel l,ShrineCat cat,ServerPlayer p){
        var turn=p.getAttached(Data.INVITATION);
        if(turn==null || !turn.cat.equals(cat.getUUID()) || !calm(cat) || !present(cat,p) ||
            p.isShiftKeyDown() || !p.getMainHandItem().is(ShrineCatContent.CAT_BELL_CHARM)
            && !p.getOffhandItem().is(ShrineCatContent.CAT_BELL_CHARM))return;
        respond(l,cat,p,turn,true);
    }
    private static void respond(ServerLevel l,ShrineCat cat,ServerPlayer p,SuzuRitual turn,boolean bell){
        if(turn.who!=cat.variant() || turn!=cat.getAttached(Data.PENDING) || !turn.live(l.getGameTime()))return;
        cat.getLookControl().setLookAt(p,28,22);
        var direction=cat.getEyePosition().subtract(p.getEyePosition()).normalize();
        boolean gaze=p.getLookAngle().dot(direction)>.91;
        boolean still=p.getDeltaMovement().horizontalDistanceSqr()<.0025 && !p.isSprinting();
        if(!turn.answer(l.getGameTime(),p.position().subtract(cat.position()),still,gaze,
            p.getMainHandItem().isEmpty(),p.isShiftKeyDown(),bell))return;
        p.removeAttached(Data.INVITATION);
        cat.removeAttached(Data.PENDING);
        boolean old=familiar(cat,p);
        Life.remember(cat,p,Event.RETURN,subject(cat));
        Life.remember(p,cat,Event.RETURN,subject(cat));
        cat.setAttached(Data.POSE,SuzuPosture.stamp(cat.variant(),l.getGameTime(),true));
        if(!cat.isSilent())l.playSound(null,cat.blockPosition(),
            bell?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.CAT_PURR_BABY.value(),
            SoundSource.NEUTRAL,.48F,bell?1.32F:.75F+cat.variant().id*.071F);
        p.sendOverlayMessage(Component.literal(turn.greeting(old)));
    }
}
