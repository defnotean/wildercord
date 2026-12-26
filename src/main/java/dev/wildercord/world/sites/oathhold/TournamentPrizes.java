package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dev.wildercord.world.sites.oathhold.Laurel.Tally;

/** The cloth, iron and food that went to the harbor are the prizes of
 * the unfinished round. Keep normal trading on an ordinary interaction. */
final class TournamentPrizes {
    private TournamentPrizes(){}
    private static final AttachmentType<Tally> LAURELS=AttachmentRegistry.create(
        Wildercord.id("oathhold_laurels"),
        builder->builder.initializer(()->Tally.EMPTY).persistent(Tally.CODEC).copyOnDeath());

    static void init(){}
    static Tally tally(ServerPlayer player){return player.getAttachedOrElse(LAURELS,Tally.EMPTY);}
    static long day(ServerPlayer p){return Math.floorDiv(p.level().getOverworldClockTime(),24000L);}

    static void win(ServerPlayer p,Laurel prize){
        Tally old=tally(p);
        if(old.holds(prize))return;
        p.setAttached(LAURELS,old.earn(prize));
        p.sendSystemMessage(Component.literal(prize.victory).withStyle(ChatFormatting.GOLD));
        p.sendSystemMessage(Component.literal("Crouch and speak to a "+prize.host.title+" for "+
            prize.gift+" each day."+(prize==Laurel.EDGE?" Hold the damaged item.":" Keep your hand empty.")+
            " See /adventurer for your laurels.").withStyle(ChatFormatting.AQUA));
    }

    static String status(ServerPlayer p){
        Tally record=tally(p);
        if(record.won()==0)return Nosebag.status(p);
        StringBuilder b=new StringBuilder("\nLaurels · Crouch and use an empty hand, or show a damaged item to the smith.");
        for(var k:Laurel.values())if(record.holds(k)){
            b.append("\n").append(k.host.title).append(" · ").append(k.gift);
            if(!record.available(k,day(p)))b.append(" (at dawn)");
        }
        return b.append(Nosebag.status(p)).toString();
    }

    static boolean offer(ServerPlayer p,OathholdCitizen citizen){
        if(!p.isSecondaryUseActive() || citizen.isTemporaryCrew())return false;
        var prize=Laurel.forHost(citizen.archetype());
        if(prize==null || !tally(p).holds(prize))return false;
        var hand=p.getMainHandItem();
        if(!hand.isEmpty() && (prize!=Laurel.EDGE || !hand.isDamageableItem()))return false;
        return grant(p,prize);
    }

    static boolean grant(ServerPlayer p,Laurel prize){
        Tally old=tally(p);
        long today=day(p);
        if(!old.holds(prize))return false;
        if(!old.available(prize,today)){
            p.sendOverlayMessage(Component.literal("Come back at dawn. I owe you "+prize.gift+"."));
            return true;
        }
        String line;
        switch(prize){
            case SQUIRE -> {
                var lunch=new ItemStack(Items.GOLDEN_CARROT,3);
                if(!p.getInventory().add(lunch))p.spawnAtLocation((ServerLevel)p.level(),lunch);
                line="Three for the road. One for you, one for a friend, one for a stranger.";
            }
            case PIKE -> {
                p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,12000,0));
                p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE,3600,0));
                line="Ten minutes of air. Swim hard for the first three.";
            }
            case EDGE -> {
                var stack=p.getMainHandItem();
                if(!stack.isDamaged()){
                    p.sendOverlayMessage(Component.literal("Let me see a damaged tool, weapon or piece of armor."));
                    return true;
                }
                int repair=Math.min(stack.getDamageValue(),Math.max(1,stack.getMaxDamage()/4));
                stack.setDamageValue(stack.getDamageValue()-repair);
                line="A little of Red's pay. Restored "+repair+" durability.";
            }
            case SHIELD -> {
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,12000,1));
                line="Four hearts of gold for ten minutes. Pass it on.";
            }
            case STANDARD -> {
                p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,7200,0));
                p.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST,7200,1));
                line="Blue's silk. Jump higher and fall like a feather for six minutes.";
            }
            default -> throw new IllegalStateException();
        }
        p.setAttached(LAURELS,old.use(prize,today));
        p.sendSystemMessage(Component.literal(line).withStyle(ChatFormatting.GOLD));
        p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.NEUTRAL,.9F,1.22F);
        return true;
    }
}
