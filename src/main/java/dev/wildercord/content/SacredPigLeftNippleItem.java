package dev.wildercord.content;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Buttercup's second bell. Empty activations keep the charge. */
public class SacredPigLeftNippleItem extends Item {
	public SacredPigLeftNippleItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(player instanceof ServerPlayer owner)) return InteractionResult.SUCCESS;
		var held = player.getItemInHand(hand);
		if (owner.isSpectator() || !owner.isAlive() || owner.getCooldowns().isOnCooldown(held))
			return InteractionResult.FAIL;
		var world = owner.level();
		int helped = 0;
		for (var friend : world.getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(8))) {
			if (!friend.isAlive() || friend.getHealth() >= friend.getMaxHealth() || friend.isSpectator()
					|| friend.distanceToSqr(owner) > 64) continue;
			if (friend != owner && (!(friend instanceof OwnableEntity pet) || pet.getOwner() != owner)
					&& (!(friend instanceof Player ally) || !ally.isAlliedTo(owner))) continue;
			if (friend != owner && !owner.hasLineOfSight(friend)) continue;
			friend.heal(6);
			world.sendParticles(ParticleTypes.HEART, friend.getX(), friend.getY()+friend.getBbHeight(), friend.getZ(),
					5, .36, .26, .36, .03);
			helped++;
		}
		if (helped == 0) {
			owner.sendSystemMessage(SacredPigQuest.text("quiet"));
			return InteractionResult.FAIL;
		}
		owner.getCooldowns().addCooldown(held, 1200);
		world.playSound(null, owner.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, .65F, 1.58F);
		owner.sendSystemMessage(SacredPigQuest.text("ring", helped).withColor(0xf8cf83));
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
		builder.accept(Component.translatable("tooltip.wildercord.sacred_pig_left_nipple").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		builder.accept(Component.translatable("tooltip.wildercord.sacred_pig_left_nipple.use").withStyle(ChatFormatting.GOLD));
		builder.accept(Component.translatable("tooltip.wildercord.sacred_pig_left_nipple.lore").withStyle(ChatFormatting.DARK_GRAY));
	}
}
