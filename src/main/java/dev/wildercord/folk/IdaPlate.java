package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

/** Only an elapsed serving and a slice count are visible to observers.
 * No guest identity, text, permission or calendar is sent with the pose. */
public final class IdaPlate {
    private IdaPlate(){}
    public static final int LENGTH=120;
    private static final AttachmentType<Long> CUT=AttachmentRegistry.create(
        Wildercord.id("cut_cake"),b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
    static void init(){}
    public static long mark(LivingEntity actor){return actor.getAttachedOrElse(CUT,-1L);}
    static boolean busy(OathholdCitizen a){
        long start=mark(a);
        return start>=0 && a.level().getGameTime()-(start>>>4)<LENGTH;
    }
    static void serve(OathholdCitizen a,ServerPlayer guest,int slice,boolean second){
        a.setAttached(CUT,(a.level().getGameTime()<<4)|(slice<<1)|(second?1L:0L));
        a.getLookControl().setLookAt(guest,36,22);
        guest.getFoodData().eat(2,.1F);
        a.level().playSound(null,a.blockPosition(),SoundEvents.WOOL_PLACE,SoundSource.NEUTRAL,.42F,.77F);
    }
}
