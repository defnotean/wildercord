package dev.wildercord.world.sites.oathhold;

import dev.wildercord.compat.McWorldgen;
import dev.wildercord.world.sites.Sites;
import dev.wildercord.world.sites.SiteStructure;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Column-wise terrain grading, foundation pouring, canal/moat/harbor excavation, and Acropolis terracing.
 * Operates exclusively within the chunk's {@code clip} bounds in O(256) columns per chunk.
 */
public final class OathholdTerrain {
	private OathholdTerrain() {}

	private static final BlockState DIRT = Blocks.DIRT.defaultBlockState();
	private static final BlockState GRASS = Blocks.GRASS_BLOCK.defaultBlockState();
	private static final BlockState STONE = Blocks.STONE.defaultBlockState();
	private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();

	public static void prepareChunk(OathholdCanvas c) {
		int minX = Math.max(c.clipMinLx(), -OathholdOrigin.HALF_SIZE + 1);
		int maxX = Math.min(c.clipMaxLx(), OathholdOrigin.HALF_SIZE - 1);
		int minZ = Math.max(c.clipMinLz(), -OathholdOrigin.HALF_SIZE + 1);
		int maxZ = Math.min(c.clipMaxLz(), OathholdOrigin.HALF_SIZE - 1);
		if (minX > maxX || minZ > maxZ) return;

		int minLocalY = Math.max(-24, c.clip().minY() - c.baseY());
		int maxLocalY = c.clip().maxY() - c.baseY();

		for (int lx = minX; lx <= maxX; lx++) {
			for (int lz = minZ; lz <= maxZ; lz++) {
				OathholdOrigin.Zone zone = OathholdOrigin.classify(lx, lz);
				if (zone == OathholdOrigin.Zone.OUTSIDE) continue;

				int wx = c.wx(lx);
				int wz = c.wz(lz);
				int natWorldY = c.level().getHeight(Heightmap.Types.OCEAN_FLOOR_WG, wx, wz);
				int wgSurfY = c.level().getHeight(Heightmap.Types.WORLD_SURFACE_WG, wx, wz);
				int liveSurfY = c.level().getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
				int natLocal = natWorldY - c.baseY();
				int surfLocal = Math.max(natLocal, Math.max(wgSurfY, liveSurfY) - c.baseY());

				int ax = Math.abs(lx);
				int az = Math.abs(lz);
				int cheb = Math.max(ax, az);

				if (zone == OathholdOrigin.Zone.APPROACH) {
					boolean road = ax <= 11 || az <= 11;
					// Leave a level landing at the foot of the four drawbridges.
					int foot = OathholdOrigin.OUTER_MOAT_OUTER + (road ? 5 : 0);
					float t = Math.clamp((cheb - foot) / (float) (OathholdOrigin.HALF_SIZE - foot), 0.0F, 1.0F);
					int targetY = Math.round((road ? 0.0F : t - 1.0F) + t * natLocal);
					gradeSlopeColumn(c, lx, lz, targetY, surfLocal, minLocalY, maxLocalY, road);
					continue;
				}

				if (zone == OathholdOrigin.Zone.OUTER_MOAT) {
					carveWaterColumn(c, lx, lz, -6, -1, Math.max(surfLocal + 4, 24), minLocalY, maxLocalY);
					continue;
				}
				if (zone == OathholdOrigin.Zone.INNER_MOAT) {
					carveWaterColumn(c, lx, lz, -5, -1, Math.max(surfLocal + 4, 24), minLocalY, maxLocalY);
					continue;
				}
				if (zone == OathholdOrigin.Zone.OUTER_CANAL) {
					// Stone embankments on edges of canal, water in inner channel
					boolean edge = cheb == 622 || cheb == 638;
					if (edge) {
						gradeDeckColumn(c, lx, lz, 1, natLocal, surfLocal, minLocalY, maxLocalY, OathholdCanvas.STONE_BRICKS);
					} else {
						carveWaterColumn(c, lx, lz, -5, -1, Math.max(surfLocal + 4, 24), minLocalY, maxLocalY);
					}
					continue;
				}
				if (zone == OathholdOrigin.Zone.INNER_CANAL && ax <= 9) {
					carveWaterColumn(c, lx, lz, -4, -1, Math.max(surfLocal + 4, 24), minLocalY, maxLocalY);
					continue;
				}
				if ((zone == OathholdOrigin.Zone.OUTER_HARBOR || zone == OathholdOrigin.Zone.OUTER_WALL)
						&& isHarborBasinWater(lx, lz)) {
					carveWaterColumn(c, lx, lz, -8, -1, Math.max(surfLocal + 4, 28), minLocalY, maxLocalY);
					continue;
				}

				boolean isAcropolis = ax <= OathholdOrigin.ACROPOLIS_HALF_X
					&& lz >= OathholdOrigin.ACROPOLIS_MIN_Z - 6
					&& lz <= OathholdOrigin.ACROPOLIS_MAX_Z + 2;
				int deckY = isAcropolis ? OathholdOrigin.ACROPOLIS_Y : 0;

				BlockState top = isAcropolis ? acropolisCap(lx, lz) : lowerCap(lx, lz, zone);
				gradeDeckColumn(c, lx, lz, deckY, natLocal, surfLocal, minLocalY, maxLocalY, top);
			}
		}
	}

	public static boolean isHarborBasinWater(int lx, int lz) {
		// The east curtain starts at 956. Grading the seven columns
		// between quay and gate as street used to dam both channels.
		if (lx >= 949 && lx <= 955) return Math.abs(Math.abs(lz) - 120) <= 11;
		if (lx < 556 || lx > 948 || Math.abs(lz) > 224) return false;
		if (Math.abs(lz) >= 210) return false;
		// Stone cargo finger piers extending from seawall at z ~ -120, 0, +120
		if (lx <= 710 && (Math.abs(lz) <= 6 || Math.abs(lz - 120) <= 6 || Math.abs(lz + 120) <= 6)) return false;
		return true;
	}

	private static void carveWaterColumn(OathholdCanvas c, int lx, int lz, int bedY, int waterTopY, int surfLocal,
			int minLocalY, int maxLocalY) {
		int startY = Math.max(minLocalY, Math.min(bedY - 2, surfLocal - 2));
		for (int y = startY; y < bedY; y++) c.set(lx, y, lz, STONE);
		int h = OathholdCanvas.hash(lx, bedY, lz);
		c.set(lx, bedY, lz, h < 45 ? OathholdCanvas.MOSSY_STONE_BRICKS : h < 75 ? GRAVEL : STONE);
		// A suspended grid used to show through the whole harbour.
		// Maritime lights are now set into the bed along navigable leads.
		if (bedY == -8 && fairwayLamp(lx, lz)) c.set(lx, bedY, lz, OathholdCanvas.SEA_LANTERN);
		boolean thermal = bedY < -3 && bedY != -8 && Math.floorMod(lx, 16) == 8 && Math.floorMod(lz, 16) == 8;
		for (int y = bedY + 1; y <= waterTopY; y++) {
			c.set(lx, y, lz, (thermal && y == -3) ? OathholdCanvas.SEA_LANTERN : OathholdCanvas.WATER);
		}
		int clearTop = Math.min(maxLocalY, Math.max(waterTopY + 56, surfLocal + 24));
		c.clearNonAirColumn(lx, waterTopY + 1, clearTop, lz);
	}

	static boolean fairwayLamp(int x, int z) {
		int shore = Math.abs(z);
		if (shore < 12 || x <= 710) return false;
		// Pairs mark the two sea gates. They open into four widely
		// spaced chevrons towards the mouth of each shipping channel.
		if (shore >= 109 && shore <= 131 && x >= 756 && x <= 948) {
			int cross = Math.abs(shore - 120);
			int phase = (x - 756) % 38;
			return cross == 7 && phase == 0 ||
					cross <= 3 && phase == 22 - cross && (cross & 1) == 1;
		}
		// One lamp on each side of the ferry, clear of its keel.
		return shore < 183 && shore % 24 == 14 && Math.abs(x - (int)HarborFerry.channel(z)) == 4;
	}

	private static void gradeSlopeColumn(OathholdCanvas c, int lx, int lz, int targetY, int surfLocal,
			int minLocalY, int maxLocalY, boolean road) {
		int fillStart = Math.max(minLocalY, Math.min(targetY - 6, surfLocal - 3));
		for (int y = fillStart; y < targetY; y++) {
			c.set(lx, y, lz, y >= targetY - 2 ? DIRT : STONE);
		}
		if (road) {
			c.set(lx, targetY, lz, OathholdCanvas.hash(lx, targetY, lz) < 55 ? OathholdCanvas.STONE_BRICKS : OathholdCanvas.COBBLESTONE);
		} else {
			c.set(lx, targetY, lz, GRASS);
		}
		int clearTop = Math.min(maxLocalY, Math.max(targetY + 56, surfLocal + 24));
		c.clearNonAirColumn(lx, targetY + 1, clearTop, lz);
	}

	private static void gradeDeckColumn(OathholdCanvas c, int lx, int lz, int deckY, int natLocal, int surfLocal,
			int minLocalY, int maxLocalY, BlockState cap) {
		int fillStart = Math.max(minLocalY, Math.min(deckY - 12, natLocal - 2));
		for (int y = fillStart; y < deckY; y++) {
			c.set(lx, y, lz, y >= deckY - 3 ? OathholdCanvas.COBBLESTONE : STONE);
		}
		c.set(lx, deckY, lz, cap);
		int clearTop = Math.min(maxLocalY, Math.max(deckY + 56, surfLocal + 24));
		c.clearNonAirColumn(lx, deckY + 1, clearTop, lz);
	}

	private static BlockState acropolisCap(int lx, int lz) {
		int h = OathholdCanvas.hash(lx, OathholdOrigin.ACROPOLIS_Y, lz);
		if (Math.floorMod(lx, 8) == 0 || Math.floorMod(lz, 8) == 0) return OathholdCanvas.POLISHED_ANDESITE;
		return h < 60 ? OathholdCanvas.STONE_BRICKS : h < 85 ? OathholdCanvas.TUFF_BRICKS : OathholdCanvas.POLISHED_ANDESITE;
	}

	private static BlockState lowerCap(int lx, int lz, OathholdOrigin.Zone zone) {
		int h = OathholdCanvas.hash(lx, 0, lz);
		if (zone == OathholdOrigin.Zone.OUTER_ABBEY && (Math.abs(lx) <= 22 && Math.abs(lz + 604) <= 22)) {
			return GRASS;
		}
		if (Math.floorMod(lx, 6) == 0 || Math.floorMod(lz, 6) == 0) return OathholdCanvas.POLISHED_ANDESITE;
		return h < 45 ? OathholdCanvas.STONE_BRICKS : h < 72 ? OathholdCanvas.COBBLESTONE : h < 90 ? OathholdCanvas.TUFF_BRICKS : OathholdCanvas.ANDESITE;
	}

	/** Check references of the destination chunk. Only the inner 3x3
	 * has them at decoration time. Do not query or load new chunks. */
	public static boolean courtDecoration(WorldGenLevel level, BlockPos pos) {
		if (!(level instanceof WorldGenRegion region)) return false;
		int cx=pos.getX()>>4, cz=pos.getZ()>>4;
		if (region.getCenter().getChessboardDistance(cx,cz)>1) return false;
		var refs=region.getChunk(cx,cz,ChunkStatus.STRUCTURE_REFERENCES).getAllReferences();
		if (refs.isEmpty()) return false;
		for (var entry : refs.entrySet()) {
			if (!(entry.getKey() instanceof SiteStructure site) || !OathholdSites.SECTOR_ID.equals(site.site())) continue;
			for (long packed : entry.getValue()) {
				ChunkPos at=ChunkPos.unpack(packed);
				if (!region.hasChunk(at.x(),at.z())) continue;
				var chunk=region.getChunk(at.x(),at.z(),ChunkStatus.STRUCTURE_STARTS);
				var start=chunk.getStartForStructure(site);
				if (start==null || !start.isValid()) continue;
				for (var piece : start.getPieces()) {
					if (piece instanceof OathholdSectorPiece city &&
							courtSurface(pos,city.originX(),city.baseY(),city.originZ())) return true;
				}
			}
		}
		return false;
	}

	static boolean courtSurface(BlockPos pos,int ox,int floor,int oz) {
		if (pos.getY()!=floor+1) return false;
		long x=(long)pos.getX()-ox-TournamentGround.CENTER_X, z=(long)pos.getZ()-oz;
		return x*x+z*z<31*31;
	}

	/** Sweep only freshly generated sand, in the current decoration chunk.
	 * The surface pass runs after biome vegetation. Do not change a loaded
	 * player's street, or the planting around the galleries. */
	private static void sweepSand(WorldGenRegion region, OathholdSectorPiece sector, int minX, int minZ) {
		int centre=sector.originX()+TournamentGround.CENTER_X;
		int z0=sector.originZ(), y=sector.baseY()+1;
		if(minX>centre+31 || minX+15<centre-31 || minZ>z0+31 || minZ+15<z0-31)return;
		BlockPos.MutableBlockPos tile=new BlockPos.MutableBlockPos();
		for(int x=minX;x<minX+16;x++)for(int z=minZ;z<minZ+16;z++){
			tile.set(x,y,z);
			if(!onCourt(x-centre,z-z0,region.getBlockState(tile)))continue;
			// The only growth above one block here can be a cactus.
			for(int h=0;h<5;h++){
				tile.set(x,y+h,z);
				if(!dryPlant(region.getBlockState(tile)))break;
				region.setBlock(tile,Blocks.AIR.defaultBlockState(),net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
			}
		}
	}

	private static boolean dryPlant(BlockState b) {
		return b.is(Blocks.DEAD_BUSH) || b.is(Blocks.SHORT_DRY_GRASS) || b.is(Blocks.TALL_DRY_GRASS)
				|| b.is(Blocks.CACTUS) || b.is(Blocks.CACTUS_FLOWER);
	}

	static boolean onCourt(int x,int z,BlockState state) {
		return x*x+z*z<31*31 && dryPlant(state);
	}

	/** Finish biome decoration on the graded deck. True when this chunk
	 * is inside the city and should keep its water open and roofs clear. */
	public static boolean finishTopLayer(WorldGenLevel level, BlockPos origin) {
		StructureManager structures;
		if (level instanceof WorldGenRegion region) {
			structures = region.getLevel().structureManager().forWorldGenRegion(region);
		} else if (level instanceof ServerLevel server) {
			structures = server.structureManager();
		} else {
			return false;
		}
		int cx = origin.getX() >> 4;
		int cz = origin.getZ() >> 4;
		int chunkMinX = cx << 4;
		int chunkMaxX = chunkMinX + 15;
		int chunkMinZ = cz << 4;
		int chunkMaxZ = chunkMinZ + 15;
		for (StructureStart start : McWorldgen.startsForStructure(structures, cx, cz, s -> s.type() == Sites.SITE)) {
			for (StructurePiece piece : start.getPieces()) {
				int ox;
				int oz;
				if (piece instanceof OathholdSectorPiece sp) {
					ox = sp.originX();
					oz = sp.originZ();
				} else if (piece instanceof OathholdAnchorPiece ap) {
					ox = ap.originX();
					oz = ap.originZ();
				} else {
					continue;
				}
				if (chunkMaxX >= ox - OathholdOrigin.HALF_SIZE && chunkMinX <= ox + OathholdOrigin.HALF_SIZE
						&& chunkMaxZ >= oz - OathholdOrigin.HALF_SIZE && chunkMinZ <= oz + OathholdOrigin.HALF_SIZE) {
					if (level instanceof WorldGenRegion region && piece instanceof OathholdSectorPiece sector) {
						sweepSand(region, sector, chunkMinX, chunkMinZ);
					}
					return true;
				}
			}
		}
		return false;
	}

	/** Whether live precipitation ticks on a loaded server level should skip snow/ice inside a registered Oathhold city. */
	public static boolean blocksLiveWeatherSnow(LevelReader level, BlockPos pos) {
		return level instanceof ServerLevel server && OathholdLaw.isInsideCityFootprint(server, pos);
	}
}
