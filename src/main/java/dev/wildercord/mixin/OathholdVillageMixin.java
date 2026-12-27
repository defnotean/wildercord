package dev.wildercord.mixin;

import dev.wildercord.world.sites.oathhold.VillageBoundary;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A village's jigsaw houses can sit a dozen storeys above the city deck.
 * Decide before the start is registered or any villagers are created.
 * Manual placement passes a ServerLevel, natural worldgen a chunk. */
@Mixin(Structure.class)
abstract class OathholdVillageMixin {
    @Inject(method="generate",at=@At("RETURN"),cancellable=true)
    private void wildercord$reserveCity(Holder<Structure> type,ResourceKey<Level> dimension,
            RegistryAccess registry,ChunkGenerator generator,BiomeSource biomes,Climate.Sampler climate,
            RandomState state,StructureTemplateManager templates,long seed,ChunkPos chunk,int references,
            LevelHeightAccessor height,Predicate<Holder<Biome>> valid,CallbackInfoReturnable<StructureStart> cir){
        if(dimension!=Level.OVERWORLD || !(height instanceof ChunkAccess) ||
                !(generator instanceof NoiseBasedChunkGenerator) || !cir.getReturnValue().isValid() ||
                !VillageBoundary.village(type))return;
        var ctx=new Structure.GenerationContext(registry,generator,biomes,climate,state,templates,
            seed,chunk,height,valid);
        if(VillageBoundary.crosses(ctx,cir.getReturnValue()))cir.setReturnValue(StructureStart.INVALID_START);
    }
}
