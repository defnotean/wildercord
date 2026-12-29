package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.NONE;

/** The two neighbours remember what they meant to try and who actually
 * turned up. There is no grant, witness signature, visitor or payment
 * in this record. A public ribbon means the test really took place. */
record HearingBook(int slot,UUID tray,UUID cloth,UUID usher,int plan,int stage,long due){
    static final int CLOSE=1,FAR=2;
    static final int AGREED=1,TESTED=2,SEEN=3,RECALLED=4;
    static final Codec<HearingBook> CODEC=RecordCodecBuilder.<HearingBook>create(i->i.group(
        Codec.intRange(0,7).fieldOf("arch").forGetter(HearingBook::slot),
        UUIDUtil.CODEC.fieldOf("tray").forGetter(HearingBook::tray),
        UUIDUtil.CODEC.fieldOf("cloth").forGetter(HearingBook::cloth),
        UUIDUtil.CODEC.fieldOf("usher").forGetter(HearingBook::usher),
        Codec.intRange(CLOSE,FAR).fieldOf("trial").forGetter(HearingBook::plan),
        Codec.intRange(AGREED,RECALLED).fieldOf("stage").forGetter(HearingBook::stage),
        Codec.LONG.fieldOf("day").forGetter(HearingBook::due)
    ).apply(i,HearingBook::new)).validate(b->b.valid()?DataResult.success(b):
        DataResult.error(()->"The arch needs both claimants and an usher"));
    private static final class Data {
        static final AttachmentType<HearingBook> TRIAL=AttachmentRegistry.create(Wildercord.id("arch_trial"),
            b->b.persistent(CODEC));
        static final AttachmentType<Integer> RIBBON=AttachmentRegistry.create(Wildercord.id("arch_ribbon"),
            b->b.persistent(Codec.intRange(CLOSE,FAR)).syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<UUID> FRIEND=AttachmentRegistry.create(Wildercord.id("arch_volunteer"),
            b->b.persistent(UUIDUtil.CODEC));
        static final AttachmentType<HearingSession> ACTIVE=AttachmentRegistry.create(Wildercord.id("arch_speaker"));
        static void init(){}
    }
    static void init(){Data.init();HearingSpeech.init();}
    static @Nullable HearingBook at(OathholdCitizen actor){return actor.getAttached(Data.TRIAL);}
    static @Nullable HearingSession active(OathholdCitizen actor){return actor.getAttached(Data.ACTIVE);}
    static int ribbon(OathholdCitizen actor){return actor.getAttachedOrElse(Data.RIBBON,0);}
    static boolean helped(OathholdCitizen actor,ServerPlayer p){
        return p.getUUID().equals(actor.getAttached(Data.FRIEND));
    }
    static void attend(OathholdCitizen actor,@Nullable HearingSession talk){
        if(talk==null)actor.removeAttached(Data.ACTIVE);else actor.setAttached(Data.ACTIVE,talk);
    }
    void remember(OathholdCitizen actor,@Nullable ServerPlayer guest){
        if(!actor.getUUID().equals(tray) && !actor.getUUID().equals(cloth))return;
        actor.setAttached(Data.TRIAL,this);
        if(stage==AGREED && guest!=null)actor.setAttached(Data.FRIEND,guest.getUUID());
        if(stage==TESTED)actor.setAttached(Data.RIBBON,plan);
    }
    boolean valid(){
        return !tray.equals(NONE) && !cloth.equals(NONE) && !usher.equals(NONE)
            && !tray.equals(cloth) && !tray.equals(usher) && !cloth.equals(usher);
    }
    boolean present(int arch,UUID cook,UUID teacher,UUID witness){
        return arch==slot && tray.equals(cook) && cloth.equals(teacher) && usher.equals(witness);
    }
    boolean ready(long day){return day>=due && stage<RECALLED;}
    HearingBook advance(int target,long day){
        if(target!=stage+1 || !ready(day))return this;
        return new HearingBook(slot,tray,cloth,usher,plan,target,day+(target==SEEN?7:0));
    }
    String subject(){return "arch/"+slot+(plan==FAR?"/signal":"/beside");}
}
