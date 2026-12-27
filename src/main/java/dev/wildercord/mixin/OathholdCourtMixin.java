package dev.wildercord.mixin;

import dev.wildercord.world.sites.oathhold.OathholdTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.BlockColumnFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A patch from the next chunk can land after this chunk's snow pass.
 * Check where the plant lands, independently of where the patch began. */
@Mixin({SimpleBlockFeature.class, BlockColumnFeature.class})
abstract class OathholdCourtMixin {
	@Inject(method = "place", at = @At("HEAD"), cancellable = true)
	private void wildercord$clearTournamentFloor(WorldGenLevel level, ChunkGenerator generator,
			RandomSource random, BlockPos origin, CallbackInfoReturnable<Boolean> cir) {
		if (OathholdTerrain.courtDecoration(level, origin)) cir.setReturnValue(false);
	}
}
