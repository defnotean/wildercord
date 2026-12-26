package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** One record per reader, including journeys between cities. */
public final class EarlyBell {
    private EarlyBell(){}
    private static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(
        Wildercord.id("oathhold_hours"),b->b.persistent(Codec.INT).copyOnDeath());
    static final int DIAL=1;
    static void init(){}
    public static int pages(ServerPlayer p){return p.getAttachedOrElse(BOOK,0);}

    static boolean learn(ServerPlayer p,int flag){
        int old=pages(p);
        if((old&flag)!=0)return false;
        p.setAttached(BOOK,old|flag);
        return true;
    }

    static void solve(ServerPlayer p){
        if(learn(p,DIAL)){
            p.sendSystemMessage(Component.literal("Tev   ·   The shutters follow the harbor lamp. The sun would have cast the shadows the other way. I swore to the court it was dawn.").withStyle(ChatFormatting.GOLD));
            p.sendSystemMessage(Component.literal("Behind the east waterfall I left two pages with the hours sewn back in order. Check /adventurer for your notes.").withStyle(ChatFormatting.AQUA));
            p.giveExperiencePoints(72);
        }
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,14400,0,false,false));
        p.sendOverlayMessage(Component.literal("Eight lights   ·   Twelve minutes of night vision").withStyle(ChatFormatting.AQUA));
    }

    static String status(ServerPlayer p){
        if((pages(p)&DIAL)==0)return "";
        return "\nThe Early Bell   ·   The harbor lamp woke the bell tower six hours early."+
            "\nFind Tev’s pages behind the eastern falls of the high court. Light the eight lenses again for night vision.";
    }
}
