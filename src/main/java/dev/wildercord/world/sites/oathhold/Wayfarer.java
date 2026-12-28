package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/** A runner knots an ordinary length of twine around their off hand.
 * The lesson survives death. The modifiers never enter the save. */
public final class Wayfarer {
    private Wayfarer(){}
    private static final Identifier STEP=Wildercord.id("ring_stride"),PACE=Wildercord.id("ring_pace");
    private static final class Data {
        static final AttachmentType<Integer> THREAD=AttachmentRegistry.create(Wildercord.id("running_thread"),
            a->a.syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static int worn(Player p){return p.getAttachedOrElse(Data.THREAD,0);}
    static int percent(int signs){return signs>=7?20:signs>=3?10:0;}
    static String note(int n){
        if(n==0)return "Carry one parcel. I'll teach you to take a full block in a step. At three signs you'll move 10% faster. At seven you'll make 20%.";
        return "String in your off hand lets you step up a full block."+
            (n>=3?" Travel speed +"+percent(n)+"%.":"")+
            (n<3?" Deliver to three different signs for speed.":n<7?" Seven signs for the full lesson.":"")+
            " Crouch to pause.";
    }
    static void walk(ServerPlayer p,int signs){
        int last=worn(p);
        if(signs==0 && last==0)return;
        int next=signs>0 && p.getOffhandItem().is(Items.STRING)
            && p.isAlive() && !p.isSpectator() && !p.isShiftKeyDown() && !p.isFallFlying()
            && !p.isPassenger() && !p.isInWater() && !p.getAbilities().flying?signs:0;
        if(last==next)return;
        if(next==0)p.removeAttached(Data.THREAD);
        else p.setAttached(Data.THREAD,next);
        apply(p,Attributes.STEP_HEIGHT,STEP,next==0?0:.45,AttributeModifier.Operation.ADD_VALUE);
        apply(p,Attributes.MOVEMENT_SPEED,PACE,percent(next)*.01,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }
    private static void apply(ServerPlayer p,Holder<Attribute> a,Identifier id,double n,AttributeModifier.Operation op){
        var stats=p.getAttribute(a);
        if(stats==null)return;
        if(n==0)stats.removeModifier(id);
        else stats.addOrUpdateTransientModifier(new AttributeModifier(id,n,op));
    }
}
