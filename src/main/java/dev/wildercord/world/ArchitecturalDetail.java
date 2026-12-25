package dev.wildercord.world;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Masonry courses in local coordinates. Only replace solid decorative blocks. Never
 * consume world RNG, query a neighbour, alter support shape or write beyond a piece.
 */
public final class ArchitecturalDetail {
    private ArchitecturalDetail() {}

    public enum Motif {
        KEY, TIDE, CHEVRON, BLOSSOM, LOZENGE, GEAR, EMBER, REED, KNOT, RAY, FROST, VAULT;

        public int relief(int x, int y, int z) {
            int a = Math.floorMod(x, 8), b = Math.floorMod(z, 8), h = Math.floorMod(y, 6);
            int dx = Math.abs(a - 4), dz = Math.abs(b - 4);
            int d = dx + dz;
            int bay = Math.floorMod(x+z, 8);
            int fold = Math.abs(bay-4);
            return switch (this) {
                case KEY -> d == 0 || (bay == 0 && h == 4) ? 2 :
                    (a==0 && b<=4 || b==0 && a>=4 || h==4 && bay<=3) ? 1 : 0;
                case TIDE -> (a==4 && b==4 || h==2 && fold==0) ? 2 :
                    (b==(a<4?a:8-a) || h==1+fold/2) ? 1 : 0;
                case CHEVRON -> a==4 && b==0 ? 2 : (b==dx || h==fold && h>0) ? 1 : 0;
                case BLOSSOM -> d==0 || (h==3 && fold==0) ? 2 :
                    (dx==dz && dx<=2 || d==2 || h==4 && fold==1) ? 1 : 0;
                case LOZENGE -> d==0 ? 2 : (d==3 || Math.abs(h-3)+fold==2) ? 1 : 0;
                case GEAR -> d==0 || h==4 && fold==1 ? 2 :
                    (Math.max(dx,dz)==2 && dx!=dz || h==3 && fold<=2) ? 1 : 0;
                case EMBER -> h==4 && fold==1 || a==4 && b==0 ? 2 :
                    (b==2*dx || h==5-fold && fold<=2) ? 1 : 0;
                case REED -> d==0 ? 2 : (a%4==0 && b<5 || h<4 && fold==2) ? 1 : 0;
                case KNOT -> d==4 && dx==2 ? 2 : (a==b || a+b==8 || h==4 && bay%2==0) ? 1 : 0;
                case RAY -> d==0 || h==5 && fold==0 ? 2 :
                    (dx*dz==0 && d<4 || h==4 && fold<2) ? 1 : 0;
                case FROST -> dx==0 && dz==0 ? 2 :
                    (dx==dz && dx<3 || h==Math.abs(fold-2)+2) ? 1 : 0;
                case VAULT -> h==5 && fold==0 || d==0 ? 2 :
                    (a==0 && b%2==0 || h==5-fold && fold<=3) ? 1 : 0;
            };
        }
    }

    // Per-class lookup is cached once. Subclasses without a design retain the original material.
    private static final ClassValue<Motif> MOTIFS = new ClassValue<>() {
        @Override protected Motif computeValue(Class<?> type) {
            return switch(type.getSimpleName()) {
                case "ArchivePiece","RuneLibraryPiece","CrystalLabPiece",
                     "ResonanceChamberPiece","EchoPostPiece","ListeningStationPiece","CartographerHutPiece" -> Motif.KEY;
                case "DrownedScriptoriumPiece","CoralDomeSanctuaryPiece","PierBoathousePiece","LastCrossingPiece",
                     "SakuraCanalTownPiece","WaterfallShrinePiece","TidepoolGrottoPiece","SunkenShrinePiece" -> Motif.TIDE;
                case "WayfarerInnPiece","GranaryPiece","HillsideMinePiece","BrokenBridgePiece","CairnLodgePiece",
                     "ProspectorCampPiece","IronGatehousePiece","WatermillPiece","WindGatePiece" -> Motif.CHEVRON;
                case "CatSanctuaryPiece","SakuraVillagePiece","MojitoGrovePiece","ApiaryPiece","HerbalistPiece",
                     "OrchardPiece","LivingGreenhousePiece","SakuraOnsenVillagePiece","DawnPavilionPiece" -> Motif.BLOSSOM;
                case "SwordTombPiece","SleepingBladePiece","DeepVaultPiece","QuarryHallPiece","StandingStonesPiece",
                     "AbyssalCitadelPiece","SakuraCastleTownPiece","VowCirclePiece" -> Motif.LOZENGE;
                case "ClockworkCryptPiece","ForgeHallPiece","WindmillPiece","BellSanctumPiece","HydrothermalForgePiece",
                     "StormSpirePiece","BellChapelPiece","SurveyRingPiece" -> Motif.GEAR;
                case "EmberSanctumPiece","AshenGladePiece","AshenCruciblePiece","BasaltFoundryPiece","EmberOutpostPiece",
                     "ForgeDojoPiece","KilnCourtPiece","CharcoalYardPiece" -> Motif.EMBER;
                case "ReedkeeperLandingPiece","StiltSmokehousePiece","KelpSpireWatchtowerPiece","ShepherdPiece",
                     "ScarecrowPiece","NetweaverVillagePiece","LanternBathhousePiece","SunkenGalleonPiece" -> Motif.REED;
                case "RootboundMazePiece","SilkHollowPiece","RootTemplePiece","MushroomRingPiece","VenomZigguratPiece",
                     "SerpentGrovePiece","SacredPigVillagePiece","CaravanCampPiece" -> Motif.KNOT;
                case "AstralObservatoryPiece","AstralEclipsePiece","StarTerracePiece","SundialCourtPiece",
                     "DuneTemplePiece","LighthousePiece","WaysideShrinePiece","MovingSkyRuinPiece" -> Motif.RAY;
                case "GlacierDenPiece","IceCampPiece","RimeMonasteryPiece","VoidLanternPiece","LeylineSanctumPiece" -> Motif.FROST;
                case "BarrowFieldPiece","OldBattlefieldPiece","WatchtowerPiece","CollapsedDelvePiece","MinersRestPiece" -> Motif.VAULT;
                default -> null;
            };
        }
    };

    public static BlockState inlay(Object piece, BlockState state, int x, int y, int z) {
        if (state.isAir() || y<0) return state;
        Motif motif = MOTIFS.get(piece.getClass());
        return motif == null ? state : inlay(motif,state,x,y,z);
    }

    public static BlockState inlay(Motif motif, BlockState state, int x, int y, int z) {
        int style = motif.relief(x,y,z);
        if (style==0) return state;
        boolean centre = style==2;
        Block b = state.getBlock();
        Block result;
        if (b==Blocks.SMOOTH_STONE || b==Blocks.STONE_BRICKS || b==Blocks.MOSSY_STONE_BRICKS || b==Blocks.CRACKED_STONE_BRICKS)
            result = centre ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE;
        else if (b==Blocks.DEEPSLATE_BRICKS || b==Blocks.DEEPSLATE_TILES || b==Blocks.POLISHED_DEEPSLATE)
            result = centre ? Blocks.CHISELED_DEEPSLATE : b==Blocks.DEEPSLATE_TILES ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES;
        else if (b==Blocks.POLISHED_BLACKSTONE || b==Blocks.POLISHED_BLACKSTONE_BRICKS || b==Blocks.BLACKSTONE)
            result = centre ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE;
        else if (b==Blocks.PRISMARINE_BRICKS || b==Blocks.PRISMARINE)
            result = centre ? Blocks.PRISMARINE_BRICKS : Blocks.DARK_PRISMARINE;
        else if (b==Blocks.DARK_PRISMARINE)
            result = centre ? Blocks.PRISMARINE : Blocks.PRISMARINE_BRICKS;
        else if (b==Blocks.SMOOTH_QUARTZ || b==Blocks.QUARTZ_BRICKS)
            result = centre ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.QUARTZ_BLOCK;
        else if (b==Blocks.SMOOTH_SANDSTONE || b==Blocks.CUT_SANDSTONE || b==Blocks.SANDSTONE)
            result = centre ? Blocks.CHISELED_SANDSTONE : Blocks.SMOOTH_SANDSTONE;
        else if (b==Blocks.PURPUR_BLOCK)
            result = centre ? Blocks.END_STONE_BRICKS : Blocks.PURPUR_PILLAR;
        else if (b==Blocks.SPRUCE_PLANKS || b==Blocks.OAK_PLANKS)
            result = centre ? Blocks.DARK_OAK_PLANKS : b==Blocks.OAK_PLANKS ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS;
        else if (b==Blocks.CHERRY_PLANKS || b==Blocks.MANGROVE_PLANKS || b==Blocks.DARK_OAK_PLANKS)
            result = centre ? Blocks.OAK_PLANKS : b==Blocks.CHERRY_PLANKS ? Blocks.MANGROVE_PLANKS : Blocks.SPRUCE_PLANKS;
        else if (b==Blocks.MUD_BRICKS || b==Blocks.BRICKS)
            result = centre ? Blocks.PACKED_MUD : b==Blocks.MUD_BRICKS ? Blocks.BRICKS : Blocks.MUD_BRICKS;
        else if (b==Blocks.COBBLESTONE || b==Blocks.MOSSY_COBBLESTONE || b==Blocks.TUFF || b==Blocks.ANDESITE)
            result = centre ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS;
        else return state;
        return result.defaultBlockState();
    }
}
