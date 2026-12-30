package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.ServerState;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.OathboundBannerMarshal;
import dev.wildercord.aura.world.OathboundBastion;
import dev.wildercord.aura.world.OathboundBladeChampion;
import dev.wildercord.aura.world.OathboundHalberdier;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.wildlife.SakuraVillager;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Oathhold city registry, criminal law enforcement, and neutral-by-default Oathbound Knight targeting.
 * Oathbound High Knights patrol Oathhold in peace and defend against monsters; they pursue a player
 * only when the player is Wanted for a crime (assault, murder, theft, vandalism), is attacked directly,
 * or enters a sanctioned Colosseum Arena Bout.
 */
public final class OathholdLaw {
	private OathholdLaw() {}

	public static final String ARENA_DUELIST_TAG = "wildercord.arena_duelist";

	public record CrimeRecord(int bountyEmeralds, long wantedUntil, String lastCrime) {
		public static final CrimeRecord CLEAN = new CrimeRecord(0, 0L, "none");
		public static final Codec<CrimeRecord> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.optionalFieldOf("bounty", 0).forGetter(CrimeRecord::bountyEmeralds),
			Codec.LONG.optionalFieldOf("wanted_until", 0L).forGetter(CrimeRecord::wantedUntil),
			Codec.STRING.optionalFieldOf("last_crime", "none").forGetter(CrimeRecord::lastCrime)
		).apply(i, CrimeRecord::new));
	}

	public static final AttachmentType<CrimeRecord> CRIME = AttachmentRegistry.create(Wildercord.id("oathhold_crime"),
		builder -> builder.initializer(() -> CrimeRecord.CLEAN).persistent(CrimeRecord.CODEC));

	public static final class CityLedger extends SavedData {
		private static final Codec<OathholdOrigin.Origin> ORIGIN_CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.fieldOf("ox").forGetter(OathholdOrigin.Origin::originX),
			Codec.INT.fieldOf("by").forGetter(OathholdOrigin.Origin::baseY),
			Codec.INT.fieldOf("oz").forGetter(OathholdOrigin.Origin::originZ)
		).apply(i, OathholdOrigin.Origin::new));

		private static final Codec<CityLedger> CODEC = RecordCodecBuilder.create(i -> i.group(
			ORIGIN_CODEC.listOf().optionalFieldOf("cities", List.of()).forGetter(l -> l.cities),
			Codec.LONG.listOf().optionalFieldOf("placed", List.of()).forGetter(l -> new ArrayList<>(l.placed))
		).apply(i, CityLedger::new));
		static final SavedDataType<CityLedger> TYPE = new SavedDataType<>(Wildercord.id("oathhold_law"), CityLedger::new, CODEC, null);

		private final List<OathholdOrigin.Origin> cities = new ArrayList<>();
		private final LongSet placed = new LongOpenHashSet();

		public CityLedger() {}

		private CityLedger(List<OathholdOrigin.Origin> cities, List<Long> placed) {
			this.cities.addAll(cities);
			this.placed.addAll(placed);
		}

		public boolean addCity(OathholdOrigin.Origin o) {
			for (OathholdOrigin.Origin existing : cities) {
				if (existing.originX() == o.originX() && existing.originZ() == o.originZ()) {
					return false;
				}
			}
			cities.add(o);
			setDirty();
			return true;
		}

		boolean ownNewBlock(long pos, BlockState prior, BlockState expected, BlockState actual) {
			if (!prior.canBeReplaced() || prior.is(expected.getBlock()) || actual.isAir()
					|| !actual.is(expected.getBlock())) return false;
			markPlaced(pos);
			return true;
		}

		public void markPlaced(long posLong) {
			if (placed.add(posLong)) setDirty();
		}

		public boolean isPlaced(long posLong) {
			return placed.contains(posLong);
		}

		public boolean consumePlaced(long posLong) {
			boolean removed = placed.remove(posLong);
			if (removed) setDirty();
			return removed;
		}

		public Optional<OathholdOrigin.Origin> find(int wx, int wz) {
			for (OathholdOrigin.Origin o : cities) {
				if (OathholdLawRules.isInsideCityWalls(o.originX(), o.originZ(), wx, wz)) {
					return Optional.of(o);
				}
			}
			return Optional.empty();
		}

		public boolean isInsideFootprint(int wx, int wz) {
			for (OathholdOrigin.Origin o : cities) {
				if (Math.abs(wx - o.originX()) <= OathholdOrigin.HALF_SIZE
						&& Math.abs(wz - o.originZ()) <= OathholdOrigin.HALF_SIZE) {
					return true;
				}
			}
			return false;
		}
	}

	private static final Queue<OathholdOrigin.Origin> PENDING_CITIES = new ConcurrentLinkedQueue<>();
	private static final Map<UUID, Long> LAST_THEFT_WARN = new HashMap<>();

	public static void init() {
		OathholdJustice.init();
        GuardDetail.init();
        KnightBeat.init();
		ExchangeTime.init();
		TurningGlass.init();
		ShipyardWheel.init();
		MillWheel.init();
		EarlyBell.init();
		Playbill.init();
		WorkshopDay.init();
		EightEnds.init();
        HotRolls.init();
        CourtRoll.init();
        WatchLights.init();
        LongRound.init();
        LentButton.init();
        Quilt.init();
        GuildLetters.init();
        FisherVoice.init();
        WalkersBook.init();
        LastBasket.init();
        SecondHelping.init();
        FirstPost.init();
        WingLesson.init();
        RescueWing.init();
        QuiltFire.init();
		Nosebag.init();
		HighLetters.init();
		SupperBook.init();
		Daybreak.init();
        FirstLaugh.init();
        GreatWheel.init();
        StreetSeat.init();
        RoadCoach.init();
        PennyPost.init();
        LetterRun.init();
        Sounding.init();
        BlueThread.init();
        FirstRain.init();
        RingCall.init();
        SwanRide.init();
        CrossingBook.init();
        SeventhPane.init();
        PaperFleet.init();
        RunningSilk.init();
        FamilySupper.init();
        BarrowBook.init();
        PocketMarket.init();
        KnotBook.init();
        MoonThief.init();
        LionShield.init();
        SixPrints.init();
        FerryKnot.init();
        RopeDogs.init();
        Understudy.init();
        FirstReader.init();
        TouchKitchen.init();
        GuildOrders.init();
        SmallKindnesses.init();
        SeedBook.init();
        LoftWatch.init();
        SailBook.init();
        CourierVoice.init();
        WingForge.init();
        NineLives.init();
        PilotBook.init();
        FifthBell.init();
        MusterBook.init();
        FeatherGame.init();
        TwinWindows.init();
        LastVerse.init();
        SoundingBook.init();
        Lifeline.init();
        LanternRegister.init();
        PaperLaunch.init();
		dev.wildercord.aura.world.OrderDrill.init();
		StarDial.init();
		Armillary.init();
		LongBreath.init();
		HarborFerry.init();
		ServerState.forgetOnDisconnect(LAST_THEFT_WARN);
		ServerState.resetOnStop(LAST_THEFT_WARN);
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> PENDING_CITIES.clear());

		ServerTickEvents.END_SERVER_TICK.register(OathholdLaw::flushPendingCities);
		ServerTickEvents.END_SERVER_TICK.register(Spray::tick);
		ServerLivingEntityEvents.ALLOW_DAMAGE.register(OathholdJustice::allowDamage);

		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer server)) {
				return InteractionResult.PASS;
			}
			if (OathholdJustice.isImprisoned(server)) {
				server.sendOverlayMessage(Component.literal("You are imprisoned in the Watch Stockade until your sentence ends.")
					.withStyle(ChatFormatting.RED));
				return InteractionResult.FAIL;
			}
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
            if(hand==net.minecraft.world.InteractionHand.MAIN_HAND){
                if(state.getBlock() instanceof net.minecraft.world.level.block.StairBlock){
                    var seat=StreetSeat.trySit(server,pos,state);
                    if(seat!=InteractionResult.PASS)return seat;
                }
                if(state.is(Blocks.CRAFTING_TABLE)){
                    var result=PocketMarket.touch(server,pos);
                    if(result!=InteractionResult.PASS)return result;
                }
                if(TouchKitchen.counter(state)){
                    var result=TouchKitchen.touch(server,pos);
                    if(result!=InteractionResult.PASS)return result;
                }
                if(state.is(FirstBellHouse.BELL)){
                    var result=RopeDogs.touch(server,pos);
                    if(result!=InteractionResult.PASS)return result;
                }
                if(state.is(RopeYards.PRINT)){
                    var result=FerryKnot.touch(server,pos);
                    if(result!=InteractionResult.PASS)return result;
                }
                if(SixPrints.lit(state)){
                    var result=SixPrints.touch(server,pos);
                    if(result!=InteractionResult.PASS)return result;
                }
                if(state.is(SevenLists.BOSS)){
                    var result=LionShield.touch(server,pos);
                    if(result!=InteractionResult.PASS)return result;
                }
                if(state.is(MirrorPool.CUP)){
                    var result=MoonThief.touch(server,pos);
                    if(result!=InteractionResult.PASS)return result;
                }
                if(state.is(TideGlass.TILE)){
                    var light=BlankFare.touch(server,pos);
                    if(light!=InteractionResult.PASS)return light;
                }
                if(state.is(FogLoom.DRUM)){
                    var signal=KnotBook.touch(server,pos);
                    if(signal!=InteractionResult.PASS)return signal;
                }
                if(state.is(PaperPavilions.STAR)){
                    var lamp=TwinWindows.touch(server,pos);
                    if(lamp!=InteractionResult.PASS)return lamp;
                }
                if(state.is(Blocks.CHISELED_COPPER.waxed().unaffected())){
                    var court=FeatherGame.touch(server,pos);
                    if(court!=InteractionResult.PASS)return court;
                    var camp=MusterBook.desk(server,pos);
                    if(camp!=InteractionResult.PASS)return camp;
                }
                if(state.is(Blocks.LODESTONE) || state.is(Blocks.GOLD_BLOCK)){
                    var bell=FifthBell.touch(server,pos,state);
                    if(bell!=InteractionResult.PASS)return bell;
                }
                if(state.is(Blocks.CARTOGRAPHY_TABLE) || state.is(Blocks.STRIPPED_DARK_OAK_WOOD)){
                    var press=FirstPost.touch(server,pos);
                    if(press!=InteractionResult.PASS)return press;
                }
                if(state.is(Blocks.LECTERN))WatchLights.log(server,pos);
                var lesson=WingLesson.touch(server,pos,state);
                if(lesson!=InteractionResult.PASS)return lesson;
                if(state.is(Blocks.CHISELED_COPPER.waxed().weathered())){
                    var game=LentButton.touch(server,pos);
                    if(game!=InteractionResult.PASS)return game;
                }
                if(state.is(Blocks.LODESTONE)){
                    var boarding=RoadCoach.touch(server,pos);
                    if(boarding!=InteractionResult.PASS)return boarding;
                }
                var meal=HotRolls.use(server,pos,state);
                if(meal!=InteractionResult.PASS)return meal;
            }
            if(hand==net.minecraft.world.InteractionHand.MAIN_HAND &&
                    state.is(Blocks.GLAZED_TERRACOTTA.orange())){
                var result=Lifeline.box(server,pos);
                if(result!=InteractionResult.PASS)return result;
            }
            if(hand==net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (LostSoundings.isKey(state.getBlock()) || state.is(Blocks.PEARLESCENT_FROGLIGHT))){
                var result=SoundingBook.touch(server,pos,state);
                if(result!=InteractionResult.PASS)return result;
            }
            if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && state.is(Blocks.GLAZED_TERRACOTTA.lime())){
                var result=PilotBook.winch(server,pos);
                if(result!=InteractionResult.PASS)return result;
            }
            if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && state.is(Blocks.GLAZED_TERRACOTTA.yellow())){
                var result=NineLives.bowl(server,pos);
                if(result!=InteractionResult.PASS)return result;
            }
            if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && WingForge.key(state)){
                var result=WingForge.touch(server,pos,state);
                if(result!=InteractionResult.PASS)return result;
            }
            if(hand == net.minecraft.world.InteractionHand.MAIN_HAND && state.is(Blocks.SEA_LANTERN)){
                var result=SailBook.touch(server,pos);
                if(result!=InteractionResult.PASS)return result;
            }
            if(hand == net.minecraft.world.InteractionHand.MAIN_HAND && state.is(Blocks.PEARLESCENT_FROGLIGHT)){
                var reply=LoftWatch.touch(server,pos);
                if(reply!=InteractionResult.PASS)return reply;
            }
            if(hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.WATER_CAULDRON) || state.is(Blocks.GOLD_BLOCK) || state.is(Blocks.FLOWER_POT))){
                var result=SeedBook.use(server,pos);
                if(result!=InteractionResult.PASS)return result;
            }
            if(hand == net.minecraft.world.InteractionHand.MAIN_HAND && FamilySupper.control(state)){
                var result=FamilySupper.use(server,pos);
                if(result!=InteractionResult.PASS)return result;
            }
            if(hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.REDSTONE_BLOCK) || state.is(Blocks.GOLD_BLOCK) || state.is(Blocks.LAPIS_BLOCK))){
                if(state.is(Blocks.GOLD_BLOCK)){
                    var desk=LanternRegister.desk(server,pos);
                    if(desk!=InteractionResult.PASS)return desk;
                }
                var reply=RunningSilk.key(server,pos);
                if(reply!=InteractionResult.PASS)return reply;
            }
            if(hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.CHISELED_TUFF_BRICKS) || state.is(Blocks.LODESTONE) || state.is(Blocks.ANVIL) ||
                    state.is(Blocks.CARTOGRAPHY_TABLE) || state.is(Blocks.LAPIS_BLOCK) || state.is(Blocks.CUT_COPPER.waxed().unaffected()))){
                var result=SeventhPane.touch(server,pos);
                if(result!=InteractionResult.PASS)return result;
            }
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.GOLD_BLOCK) || state.is(Blocks.LAPIS_BLOCK) || state.is(Blocks.BELL))) {
                if(state.is(Blocks.GOLD_BLOCK)){
                    var heat=PaperFleet.tile(server,pos);
                    if(heat!=InteractionResult.PASS)return heat;
                }
                var result = SwanRide.ask(server,pos);
                if (result != InteractionResult.PASS) return result;
            }
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.LECTERN) || state.is(Blocks.IRON_CHAIN) || state.is(Blocks.LANTERN))) {
                var result = CrossingBook.touch(server,pos);
                if (result != InteractionResult.PASS) return result;
            }
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.GOLD_BLOCK) || state.is(Blocks.GILDED_BLACKSTONE) || state.is(Blocks.BELL))) {
                var result = RingCall.touch(server, pos);
                if (result != InteractionResult.PASS) return result;
            }
			if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
					(state.is(Blocks.CHISELED_TUFF_BRICKS) || state.is(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE))) {
				var result = MillTrade.use(server, pos);
				if (result == InteractionResult.PASS && state.is(Blocks.CHISELED_TUFF_BRICKS)) {
					result = LaneTrade.use(server, pos);
				}
				if (result != InteractionResult.PASS) return result;
			}
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.CHISELED_QUARTZ_BLOCK) || state.is(Blocks.GILDED_BLACKSTONE))) {
                var result = AbbeyLinen.use(server,pos);
                if (result == InteractionResult.PASS) result = Daybreak.harbor(server,pos);
                if (result == InteractionResult.PASS) result = SixWages.transfer(server,pos);
                if (result != InteractionResult.PASS) return result;
            }
			if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && state.is(Blocks.FLETCHING_TABLE)) {
				var result = EightEnds.table(server, pos);
				if (result != InteractionResult.PASS) return result;
			}
			if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
					(state.is(Blocks.DARK_OAK_SLAB) || state.is(Blocks.GILDED_BLACKSTONE))) {
				var result = HighLetters.tap(server, pos);
				if (result != InteractionResult.PASS) return result;
			}
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.TERRACOTTA) || state.is(Blocks.CLAY) || state.is(Blocks.STRIPPED_SPRUCE_LOG)
                        || state.is(Blocks.CUT_COPPER.waxed().unaffected()))) {
                var result = PennyPost.touch(server,pos);
                if (result != InteractionResult.PASS) return result;
            }
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && FirstRain.control(state)) {
                var result = FirstRain.touch(server,pos);
                if (result != InteractionResult.PASS) return result;
            }
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.LODESTONE) || state.is(Blocks.LOOM) || state.is(Blocks.PUMPKIN)
                        || state.is(Blocks.HONEYCOMB_BLOCK) || state.is(Blocks.STRIPPED_JUNGLE_LOG))) {
                var result = BlueThread.touch(server,pos);
                if (result != InteractionResult.PASS) return result;
            }
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
                    (state.is(Blocks.LODESTONE) || state.is(Blocks.CHISELED_BOOKSHELF))) {
                var result = Sounding.touch(server,pos);
                if (result != InteractionResult.PASS) return result;
            }
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && state.is(Blocks.LODESTONE)) {
                var result = FirstLaugh.touch(server,pos);
                if (result == InteractionResult.PASS) result = GreatWheel.board(server,pos);
                if (result != InteractionResult.PASS) return result;
            }
			if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && Nosebag.control(state)) {
				var result = Nosebag.use(server, pos, state);
				if (result != InteractionResult.PASS) return result;
			}
			if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && WorkshopDay.control(state)) {
				var result = WorkshopDay.use(server, pos, state);
				if (result != InteractionResult.PASS) return result;
			}
			if (hand == net.minecraft.world.InteractionHand.MAIN_HAND &&
					(state.is(Blocks.BELL) || state.is(Blocks.LANTERN) &&
					(server.getMainHandItem().isEmpty() || server.getMainHandItem().is(Items.PAPER)))) {
                if (state.is(Blocks.LANTERN) && server.getMainHandItem().isEmpty()) {
                    var flight = LetterRun.ask(server,pos);
                    if (flight != InteractionResult.PASS) return flight;
                }
                var result = Playbill.visit(server, pos, state);
				if (result != InteractionResult.PASS) return result;
			}
			if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && server.getMainHandItem().isEmpty()) {
				if (state.is(Blocks.CHISELED_STONE_BRICKS)) {
					var here = Whereabouts.use(server, pos);
					if (here != InteractionResult.PASS) return here;
				}
				var result = StarDial.touch(server, pos);
				if (result == InteractionResult.PASS && (state.is(Blocks.LAPIS_BLOCK) || state.is(Blocks.REDSTONE_BLOCK))) {
					result = EarlyBell.copy(server, pos);
				}
				if (result != InteractionResult.PASS) return result;
			}
			CityLedger ledger = ledger(level.getServer());
			ItemStack held = server.getItemInHand(hand);
			if (!server.isSpectator() && state.is(Blocks.TNT) && findContainingCity(level, pos).isPresent()
					&& (held.is(Items.FLINT_AND_STEEL) || held.is(Items.FIRE_CHARGE))) {
				OathholdJustice.recordTntPlaced(server, pos, level.getGameTime());
			}
			if (!server.isCreative() && !server.isSpectator()
					&& (state.getBlock() instanceof ChestBlock || state.getBlock() instanceof BarrelBlock)
					&& findContainingCity(level, pos).isPresent()
					&& !ledger.isPlaced(pos.asLong())
					&& hasWitness(level,server,pos,24.0)) {
				long now = level.getGameTime();
				long last = LAST_THEFT_WARN.getOrDefault(server.getUUID(), -100L);
				if (now - last >= 40L) {
					LAST_THEFT_WARN.put(server.getUUID(), now);
					recordCrime(server, OathholdLawRules.CrimeKind.THEFT);
				}
			}
			return InteractionResult.PASS;
		});

		PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> {
			if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer server)) {
				return true;
			}
			boolean probing = dev.wildercord.cast.Casters.probing();
			if (OathholdJustice.isImprisoned(server) || OathholdJustice.isProtectedPrisonBlock(level.getServer(), pos)) {
				return false;
			}
			if (!probing && OathholdQuests.onBlockBroken(level, server, pos, state)) {
				return true;
			}
			if (server.isCreative() || server.isSpectator()) {
				return true;
			}
			if (findContainingCity(level, pos).isEmpty()) {
				return true;
			}
			CityLedger ledger = ledger(level.getServer());
			if (probing) {
				if (ledger.isPlaced(pos.asLong()) || state.isAir() || state.canBeReplaced()) {
					return true;
				}
				return false;
			}
			if (ledger.consumePlaced(pos.asLong())) {
				return true;
			}
			if (state.isAir() || state.canBeReplaced()) {
				return true;
			}
			if (state.getBlock() instanceof GuildRequestBoardBlock) {
				return false;
			}
			level.levelEvent(2001, pos, Block.getId(state));
			LinkedHashMap<BlockPos, BlockState> captured = new LinkedHashMap<>();
			captureTargetWithPartner(level, captured, pos);
			List<OathholdJustice.SavedBlock> damaged = clearCapturedWithCascade(level, captured);
			OathholdJustice.onCityDamaged(level, server, pos, damaged, false);
			return false;
		});

		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (entity.level() instanceof ServerLevel level && !blocked && taken>0) {
				onContact(level,entity,source,taken,false);
			}
		});

		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (!(entity.level() instanceof ServerLevel)) return;
			if (entity instanceof ServerPlayer dead && isKnightEntity(source.getEntity())) {
				clearCrime(dead, false);
				dead.sendSystemMessage(Component.literal("[Oathhold Watch] Your bounty was settled by defeat.").withStyle(ChatFormatting.GRAY));
				return;
			}
			onContact((ServerLevel)entity.level(),entity,source,Float.MAX_VALUE,true);
		});
	}

	/** Queues a discovered/generated Oathhold origin from a worldgen worker thread. */
	public static void rememberCity(WorldGenLevel worldGenLevel, int originX, int baseY, int originZ) {
		PENDING_CITIES.add(new OathholdOrigin.Origin(originX, baseY, originZ));
	}

	/** A visitor can recover a step they really set down. No provisional
	 * permission on the pavement, slabs they merged or a failed placement. */
	public static void visitorPlaced(ServerLevel level, ServerPlayer player, BlockPos at, BlockState prior, BlockState expected) {
		if (player.level() != level || player.isSpectator() || level.dimension() != net.minecraft.world.level.Level.OVERWORLD
				|| !prior.canBeReplaced() || findContainingCity(level, at).isEmpty()) return;
		if (ledger(level.getServer()).ownNewBlock(at.asLong(), prior, expected, level.getBlockState(at))
				&& expected.is(Blocks.TNT)) {
			OathholdJustice.recordTntPlaced(player, at, level.getGameTime());
		}
	}

	/** Immediately registers a city origin on the server thread (also used in tests). */
	public static void registerCityNow(ServerLevel level, int originX, int baseY, int originZ) {
		ledger(level.getServer()).addCity(new OathholdOrigin.Origin(originX, baseY, originZ));
	}

	private static void flushPendingCities(MinecraftServer server) {
		if (PENDING_CITIES.isEmpty()) return;
		CityLedger ledger = ledger(server);
		for (OathholdOrigin.Origin o; (o = PENDING_CITIES.poll()) != null; ) {
			ledger.addCity(o);
		}
	}

	public static CityLedger ledger(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(CityLedger.TYPE);
	}

	public static Optional<OathholdOrigin.Origin> findContainingCity(ServerLevel level, BlockPos pos) {
		if (!level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) {
			return Optional.empty();
		}
		return ledger(level.getServer()).find(pos.getX(), pos.getZ());
	}

	/** Give the orchard a home for its scenery and pilot service without
	 * changing the walls, the watch or ownership of the surrounding land. */
	static Optional<OathholdOrigin.Origin> chart(ServerLevel level, BlockPos pos) {
		if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return Optional.empty();
		var book = ledger(level.getServer());
		for (var o : book.cities) {
			int x = pos.getX() - o.originX(), z = pos.getZ() - o.originZ();
			if (OathholdLawRules.isInsideCityWalls(0, 0, x, z) || (
					Math.abs(x - FigIsland.X) <= 178 && Math.abs(z - FigIsland.Z) <= 178
					&& pos.getY() >= o.baseY() + 31 && pos.getY() <= o.baseY() + 224)) {
				return Optional.of(o);
			}
		}
		return Optional.empty();
	}

	/** Show a gate from the far bank. Keep its draw range separate from
	 * jurisdiction, navigation and the performers on the main square. */
	static Optional<BlockPos> viewOfGateway(ServerLevel level, BlockPos pos) {
		if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return Optional.empty();
		for (var o : ledger(level.getServer()).cities) {
			if (GateLivery.approach(pos.getX() - o.originX(), pos.getZ() - o.originZ())) {
				return Optional.of(new BlockPos(o.originX(), o.baseY(), o.originZ()));
			}
		}
		return Optional.empty();
	}

	public static boolean isInsideCityFootprint(ServerLevel level, BlockPos pos) {
		return level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)
			&& ledger(level.getServer()).isInsideFootprint(pos.getX(), pos.getZ());
	}

	public static void onEntityAttacked(ServerLevel level, LivingEntity victim, DamageSource source) {
		// Essential residents can refuse the damage. A direct blow is
		// still a deliberate strike even when it cannot lower health.
		onContact(level,victim,source,0,false);
	}

	private static void onContact(ServerLevel level,LivingEntity victim,DamageSource source,float force,boolean fatal){
		if(!(source.getEntity() instanceof ServerPlayer attacker))return;
		if(GuardDetail.assess(level,attacker,victim,source,force,fatal)!=GuardDetail.Contact.ASSAULT)return;
		recordCrime(attacker,fatal?OathholdLawRules.CrimeKind.MURDER:OathholdLawRules.CrimeKind.ASSAULT,victim);
	}

	public static boolean isProtectedPerson(net.minecraft.world.entity.Entity e) {
		if (e.entityTags().contains(ARENA_DUELIST_TAG)) {
			return false;
		}
		return e instanceof OathholdCitizen
			|| e instanceof Villager
			|| e instanceof WayfarerKeeper
			|| e instanceof SakuraVillager
			|| e instanceof IronGolem
			|| isKnightEntity(e);
	}

	public static boolean isKnightEntity(net.minecraft.world.entity.Entity e) {
		return e instanceof OathboundBastion
			|| e instanceof OathboundBladeChampion
			|| e instanceof OathboundHalberdier
			|| e instanceof OathboundBannerMarshal;
	}

	public static boolean isWanted(ServerPlayer player) {
		CrimeRecord rec = player.getAttachedOrElse(CRIME, CrimeRecord.CLEAN);
		long now = player.level().getServer().overworld().getGameTime();
		return OathholdLawRules.isWanted(rec.bountyEmeralds(), rec.wantedUntil(), now);
	}

	public static int bountyOf(ServerPlayer player) {
		if (!isWanted(player)) return 0;
		return player.getAttachedOrElse(CRIME, CrimeRecord.CLEAN).bountyEmeralds();
	}

	public static void recordCrime(ServerPlayer criminal, OathholdLawRules.CrimeKind crime) {
		recordCrime(criminal,crime,null);
	}

	private static void recordCrime(ServerPlayer criminal,OathholdLawRules.CrimeKind crime,
			@org.jspecify.annotations.Nullable LivingEntity victim){
		if (crime == OathholdLawRules.CrimeKind.NONE || criminal.isCreative() || criminal.isSpectator()) return;
		ServerLevel overworld = criminal.level().getServer().overworld();
		long now = overworld.getGameTime();
		CrimeRecord cur = criminal.getAttachedOrElse(CRIME, CrimeRecord.CLEAN);
		int baseBounty = OathholdLawRules.isWanted(cur.bountyEmeralds(), cur.wantedUntil(), now) ? cur.bountyEmeralds() : 0;
		int nextBounty = OathholdLawRules.updatedBounty(baseBounty, crime);
		long nextUntil = OathholdLawRules.updatedWantedUntil(cur.wantedUntil(), now);
		criminal.setAttached(CRIME, new CrimeRecord(nextBounty, nextUntil, crime.id));

		boolean structural=crime==OathholdLawRules.CrimeKind.DEMOLITION || crime==OathholdLawRules.CrimeKind.VANDALISM;
		criminal.sendSystemMessage(Component.literal(
			"[Oathhold Watch] "+crime.id+" costs you a bounty of "+nextBounty
				+" emeralds. "+(structural?"At one heart the watch can arrest you. ":"")
				+"Sneak and pay a watchman or prelate, or run /adventurer payfine.")
			.withStyle(ChatFormatting.RED));
		criminal.level().playSound(null, criminal.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 0.55F, 1.25F);
        // A structural incident assigns both uniforms from the
        // repair site. Do not call a second detail for the charge.
        if(!structural)
            alertNearbyKnights((ServerLevel)criminal.level(),criminal,victim);
	}

	public static void alertNearbyKnights(ServerLevel level, ServerPlayer criminal) {
        alertNearbyKnights(level,criminal,null);
    }

    private static void alertNearbyKnights(ServerLevel level,ServerPlayer criminal,
                                            @org.jspecify.annotations.Nullable LivingEntity victim){
        var visible=level.getEntitiesOfClass(Mob.class,criminal.getBoundingBox().inflate(37,6,37),
            m->GuardDetail.available(m) && m.distanceToSqr(criminal)<=38*38 && m.hasLineOfSight(criminal)
                && (victim==null || m==victim || m.hasLineOfSight(victim)));
        visible.sort(java.util.Comparator.comparingDouble(m->m.distanceToSqr(criminal)));
        int sent=0;
        for(var m:visible){
            if(GuardDetail.send(level,criminal,m,"witnessed_charge") && ++sent==2)break;
        }
	}

	public static void onExplosionBlocks(ServerLevel level, ServerExplosion explosion, Vec3 center, List<BlockPos> blown) {
		if (blown.isEmpty() || findContainingCity(level, BlockPos.containing(center)).isEmpty()) {
			return;
		}
		CityLedger ledger = ledger(level.getServer());
		LinkedHashMap<BlockPos, BlockState> captured = new LinkedHashMap<>();
		for (Iterator<BlockPos> it = blown.iterator(); it.hasNext(); ) {
			BlockPos pos = it.next();
			if (OathholdJustice.isProtectedPrisonBlock(level.getServer(), pos)) {
				it.remove();
				continue;
			}
			BlockState state = level.getBlockState(pos);
			if (state.getBlock() instanceof GuildRequestBoardBlock) {
				it.remove();
				continue;
			}
			if (state.isAir() || state.is(Blocks.TNT)) {
				continue;
			}
			if (ledger.consumePlaced(pos.asLong())) {
				continue;
			}
			captureTargetWithPartner(level, captured, pos);
			it.remove();
		}
		if (!captured.isEmpty()) {
			List<OathholdJustice.SavedBlock> damaged = clearCapturedWithCascade(level, captured);
			ServerPlayer culprit = OathholdJustice.findExplosionCulprit(level, explosion, center);
			OathholdJustice.onCityDamaged(level, culprit, BlockPos.containing(center), damaged, true);
		}
	}

	private static boolean captureTargetWithPartner(ServerLevel level, LinkedHashMap<BlockPos, BlockState> captured, BlockPos rawPos) {
		BlockPos pos = rawPos.immutable();
		if (captured.containsKey(pos) || OathholdJustice.isProtectedPrisonBlock(level.getServer(), pos)) {
			return false;
		}
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || state.is(Blocks.TNT) || state.getBlock() instanceof GuildRequestBoardBlock) {
			return false;
		}
		captured.put(pos, state);
		BlockPos partner = OathholdJustice.partnerBlockPos(pos, state);
		if (partner != null && !captured.containsKey(partner)) {
			BlockState partnerState = level.getBlockState(partner);
			if (partnerState.is(state.getBlock())) {
				captured.put(partner.immutable(), partnerState);
			}
		}
		return true;
	}

	private static List<OathholdJustice.SavedBlock> clearCapturedWithCascade(ServerLevel level, LinkedHashMap<BlockPos, BlockState> captured) {
		List<BlockPos> frontier = new ArrayList<>(captured.keySet());
		for (BlockPos p : frontier) {
			level.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
		}
		for (int pass = 0; pass < 3 && !frontier.isEmpty(); pass++) {
			List<BlockPos> nextFrontier = new ArrayList<>();
			for (BlockPos c : frontier) {
				for (Direction dir : Direction.values()) {
					BlockPos nb = c.relative(dir);
					if (captured.containsKey(nb) || OathholdJustice.isProtectedPrisonBlock(level.getServer(), nb)) {
						continue;
					}
					BlockState nbState = level.getBlockState(nb);
					if (nbState.isAir() || nbState.is(Blocks.TNT) || nbState.getBlock() instanceof GuildRequestBoardBlock) {
						continue;
					}
					if (!nbState.canSurvive(level, nb)) {
						int prevSize = captured.size();
						captureTargetWithPartner(level, captured, nb);
						if (captured.size() > prevSize) {
							List<BlockPos> added = new ArrayList<>(captured.keySet()).subList(prevSize, captured.size());
							for (BlockPos ap : added) {
								level.setBlock(ap, Blocks.AIR.defaultBlockState(), 18);
								nextFrontier.add(ap);
							}
						}
					}
				}
			}
			frontier = nextFrontier;
		}
		List<OathholdJustice.SavedBlock> result = new ArrayList<>(captured.size());
		for (var entry : captured.entrySet()) {
			result.add(new OathholdJustice.SavedBlock(entry.getKey(), entry.getValue()));
		}
		return result;
	}

	public static void pacifyKnightsFor(ServerPlayer player) {
		if (player.level() instanceof ServerLevel level) {
			AABB box = player.getBoundingBox().inflate(64.0);
			for (Mob knight : level.getEntitiesOfClass(Mob.class, box, m -> isKnightEntity(m) && m.isAlive())) {
				if (knight.getTarget() == player) {
					knight.setTarget(null);
				}
				if (knight.getLastHurtByMob() == player) {
					knight.setLastHurtByMob(null);
				}
				if (knight.getLastHurtByPlayer() == player) {
					knight.setLastHurtByPlayer((Player) null, 0);
				}
			}
		}
	}

	public static void clearCrime(ServerPlayer player, boolean pacifyNearbyKnights) {
        GuardDetail.clear(player,pacifyNearbyKnights);
        player.setAttached(CRIME, CrimeRecord.CLEAN);
        OathholdJustice.dismiss(player.level().getServer().overworld(),player.getUUID());
        if (pacifyNearbyKnights) {
			pacifyKnightsFor(player);
		}
	}

	public static boolean tryPayFine(ServerPlayer player) {
		int bounty = bountyOf(player);
		if (bounty <= 0) {
			player.sendSystemMessage(Component.literal("[Oathhold Watch] You have no active bounty in Oathhold.").withStyle(ChatFormatting.GREEN));
			return false;
		}
		int have = player.getInventory().countItem(Items.EMERALD);
		if (have < bounty) {
			player.sendSystemMessage(Component.literal("[Oathhold Watch] Restitution requires " + bounty + " Emeralds (you carry " + have + ").")
				.withStyle(ChatFormatting.YELLOW));
			return false;
		}
		int need = bounty;
		var inv = player.getInventory();
		for (int s = 0; s < inv.getContainerSize() && need > 0; s++) {
			ItemStack st = inv.getItem(s);
			if (st.is(Items.EMERALD)) {
				int take = Math.min(need, st.getCount());
				st.shrink(take);
				need -= take;
			}
		}
		inv.setChanged();
		clearCrime(player, true);
		player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.9F, 1.2F);
		player.sendSystemMessage(Component.literal("[Oathhold Watch] Paid " + bounty + " Emeralds in restitution. You are no longer Wanted!")
			.withStyle(ChatFormatting.GREEN));
		return true;
	}

	private static boolean hasWitness(ServerLevel level,ServerPlayer visitor,BlockPos pos,double radius){
		if(visitor.isInvisible())return false;
		Vec3 box=Vec3.atCenterOf(pos);
		for(var m:level.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(radius),
				a->a instanceof OathholdCitizen || isKnightEntity(a))){
			if(m.isAlive() && !m.isSleeping() && !m.isNoAi() && !TournamentRound.duelist(m)
					&& m.distanceToSqr(box)<=radius*radius && m.hasLineOfSight(visitor)
					&& OathholdJustice.hasClearBlockSight(level,m,box,pos))return true;
		}
		return false;
	}

	/** True when {@code knight} is permitted to initiate combat against {@code player}. */
	public static boolean shouldKnightAttack(Mob knight, ServerPlayer player) {
		if (!player.isAlive() || player.isCreative() || player.isSpectator() || OathholdJustice.isImprisoned(player)) {
			return false;
		}
		if (knight.entityTags().contains(ARENA_DUELIST_TAG)) {
			return knight.entityTags().contains(OathholdQuests.challengerTag(player.getUUID()));
		}
		return isWanted(player) || OathholdJustice.isPersecuted(player);
	}

	/**
	 * Oathhold guards watch wanted/persecuted players instead of attacking. Arrest happens
	 * through OathholdJustice when the player reaches one heart.
	 */
	public static final class LawEnforcementTargetGoal extends TargetGoal {
		private ServerPlayer candidate;
		private int scanCooldown;

		public LawEnforcementTargetGoal(Mob knight) {
			super(knight, false);
		}

		@Override
		public boolean canUse() {
            // A warrant grants authority to a specific detail only.
            // Targeting is exclusively for agreed bouts.
            if (!mob.entityTags().contains(ARENA_DUELIST_TAG) || mob.isSleeping())return false;
			if (!(mob.level() instanceof ServerLevel level)) return false;
			if (scanCooldown > 0) {
				scanCooldown--;
				return false;
			}
			scanCooldown = 10;
			double maxDistSqr = getFollowDistance() * getFollowDistance();
			ServerPlayer best = null;
			double bestDist = Double.MAX_VALUE;
			for (ServerPlayer p : level.players()) {
				double d2 = p.distanceToSqr(mob);
				if (d2 <= maxDistSqr && shouldKnightAttack(mob, p) && mob.getSensing().hasLineOfSight(p) && d2 < bestDist) {
					best = p;
					bestDist = d2;
				}
			}
			this.candidate = best;
			return best != null;
		}

		@Override
		public void start() {
            mob.setTarget(candidate);
            super.start();
        }

		@Override
		public boolean canContinueToUse() {
			if (!(candidate instanceof ServerPlayer sp) || !sp.isAlive()) {
				return false;
			}
			if (sp.isCreative() || sp.isSpectator()) {
				return false;
			}
			if (!shouldKnightAttack(mob, sp)) {
				return false;
			}
			return sp.distanceToSqr(mob) <= getFollowDistance() * getFollowDistance();
		}

		@Override
		public void stop() {
			candidate = null;
			super.stop();
		}
	}

	/** Allows Oathbound Knights to patrol and slay hostile wild monsters near walls and roads. */
	public static final class CityMonsterDefenseGoal extends TargetGoal {
		private LivingEntity targetMonster;
		private final WatchRelief.Pursuit response=new WatchRelief.Pursuit();
		private int scanCooldown;

		public CityMonsterDefenseGoal(Mob knight) {
			super(knight, true);
		}

		@Override
		public boolean canUse() {
			if (mob.entityTags().contains(ARENA_DUELIST_TAG) || mob.isSleeping()) return false;
			if (!(mob.level() instanceof ServerLevel level)) return false;
			boolean posted=WatchRelief.posted(mob);
			Mob alarm=posted?WatchRelief.calledFor(level,mob):null;
			if (scanCooldown > 0 && alarm==null) {
				scanCooldown--;
				return false;
			}
			scanCooldown = 15;
			if(posted && !GuardDetail.ready(mob))return false;
			AABB box = mob.getBoundingBox().inflate(Math.min(28.0, getFollowDistance()));
			TargetingConditions cond = TargetingConditions.forCombat().range(28.0);
			LivingEntity best = null;
			double bestDist = Double.MAX_VALUE;
			for (Mob candidate : level.getEntitiesOfClass(Mob.class, box,
					m -> m != mob && m.isAlive() && m instanceof Enemy && !isKnightEntity(m) && !TournamentRound.duelist(m))) {
				if (cond.test(level, mob, candidate)) {
					double d2 = candidate.distanceToSqr(mob);
					if(posted){
						boolean signal=alarm==candidate;
						boolean emergency=WatchRelief.protects(candidate.getTarget());
						if(!WatchRelief.enemy(mob,candidate) || !WatchRelief.visible(mob,candidate)
								|| !KnightBeat.available(mob,level,candidate,signal)
								|| !WatchRelief.allowed(level,mob,candidate,emergency && d2<=9))continue;
						// Honor a directed call. Otherwise relieve the least defended street first.
						d2+=signal?-4000:WatchRelief.others(level,candidate,mob)*1800-(emergency?900:0);
					}
					if (d2 < bestDist) {
						best = candidate;
						bestDist = d2;
					}
				}
			}
			this.targetMonster = best;
			return best != null;
		}

		@Override
		public void start() {
			mob.setTarget(targetMonster);
			super.start();
			response.start(mob);
		}

		@Override
		public boolean canContinueToUse() {
			return response.current(mob) && super.canContinueToUse();
		}

		@Override
		public void stop() {
			targetMonster=null;
			if(response.stop(mob))super.stop();
		}
	}
}
