package dev.wildercord.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wildercord.cast.Imbuing;
import dev.wildercord.world.sites.oathhold.OathholdLaw;
import dev.wildercord.content.WildercordComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * An imbued block item, placed: the block becomes a glyph holding what the item held. And a block a player puts
 * down inside a dungeon's warded arena is remembered as theirs, so they can break it again (see DungeonWards).
 */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
	// The use callback can run before the block exists and even when
	// placement will fail. Read the actual target on both sides of the
	// placement, keeping nested placements on their own call stack.
	@WrapMethod(method = "placeBlock")
	private boolean wildercord$placedInCity(BlockPlaceContext context, BlockState state, Operation<Boolean> place) {
		if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer visitor)
				|| visitor.isSpectator() || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
			return place.call(context, state);
		}
		var at = context.getClickedPos().immutable();
		var prior = level.getBlockState(at);
		boolean changed = place.call(context, state);
		if (changed) OathholdLaw.visitorPlaced(level, visitor, at, prior, state);
		return changed;
	}

	@Inject(method = "placeBlock", at = @At("RETURN"))
	private void wildercord$placedInWard(BlockPlaceContext context, BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && context.getLevel() instanceof ServerLevel level) {
			dev.wildercord.world.dungeons.DungeonWards.placedBy(level, context.getPlayer(), context.getClickedPos());
		}
	}

	@Inject(method = "placeBlock", at = @At("RETURN"))
	private void wildercord$placeImbued(BlockPlaceContext context, BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && context.getLevel() instanceof ServerLevel level && context.getPlayer() instanceof ServerPlayer player
				&& context.getItemInHand().has(WildercordComponents.IMBUED)) {
			Imbuing.placed(player, level, context.getClickedPos(), context.getClickedFace(), context.getItemInHand().get(WildercordComponents.IMBUED));
		}
	}
}
