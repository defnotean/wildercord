package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.content.WildercordSounds.house;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.content.WildercordItems;
import dev.wildercord.cooking.Meals;
import dev.wildercord.wildlife.WetlandGarden;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

/**
 * Articulated humanoid inhabitant of Oathhold spanning 16 distinct civic, guild, merchant,
 * scholarly, clerical, and working-class archetypes. Never despawns, stays tethered near its
 * assigned shop/plaza/street post, reacts to player Adventurer Rank &amp; Oathhold Wanted status,
 * and offers rank-discounted profession trades or Guild quest interactions.
 */
public class OathholdCitizen extends WanderingTrader {
	private static final EntityDataAccessor<Integer> DATA_WITNESS =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_ARCHETYPE =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_SKIN_TONE =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_STYLE =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_WAVE_TICK =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.INT);

	private static final EntityDataAccessor<Long> SPECTATOR =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Long> FISHING =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.LONG);
	private @Nullable QuayAngler angler;
	private static final EntityDataAccessor<Long> CONTEST =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.LONG);
	@Nullable GamesShift games;
    @Nullable GlassFolk craft;
    @Nullable BoatClub club;
    private static final EntityDataAccessor<Integer> MASK=
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> FLIGHT=
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> TABLE=
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> LAMP=
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.INT);
    private @Nullable LampRound light;
    // Use the same tracked word for the mutually exclusive walks.
    private static final int IN_STEP=ProcessionKind.IN_STEP;
    public @Nullable LoftFolk lamplighter(){return LoftFolk.get(entityData.get(LAMP)&(IN_STEP-1));}
    public @Nullable RiverHand boatwatch(){return RiverHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.RIVER.base);}
    public @Nullable PostFolk courierPost(){return PostFolk.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.POST.base);}
    public @Nullable RamHand baker(){return RamHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.BAKER.base);}
    public @Nullable BellCrew bellCrew(){return BellCrew.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.BELL.base);}
    public @Nullable DockHand stevedore(){return DockHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.DOCK.base);}
    public @Nullable WashDay washer(){return WashDay.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.WASH.base);}
    public @Nullable WingMaker wingMaker(){return WingMaker.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.WINGS.base);}
    public @Nullable WillowFolk underCarp(){return WillowFolk.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.WILLOW.base);}
    public @Nullable SillFolk atSill(){return SillFolk.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.SILL.base);}
    public @Nullable BenchHand atBench(){return BenchHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.BENCH.base);}
    public @Nullable Teahouse atSteamer(){return Teahouse.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.TEA.base);}
    public @Nullable FeatherFolk atFairDesk(){return FeatherFolk.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.FAIR.base);}
    public @Nullable Visitors atExhibit(){return Visitors.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.VISITORS.base);}
    public @Nullable RescueCrew firstBell(){return RescueCrew.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.KENNEL.base);}
    public @Nullable CurioHands curio(){return CurioHands.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.CURIO.base);}
    public @Nullable FieldHand fieldHand(){return FieldHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.WILD.base);}
    public @Nullable TiltFolk tilt(){return TiltFolk.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.TILT.base);}
    public @Nullable Fishmonger pond(){return Fishmonger.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.POOL.base);}
    public @Nullable ShoreFolk glass(){return ShoreFolk.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.GLASS.base);}
    public @Nullable FogHand rig(){return FogHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.RIG.base);}
    public @Nullable YardHand yard(){return YardHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.YARD.base);}
    public @Nullable PennyPlayer puppets(){return PennyPlayer.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.PLAY.base);}
    public @Nullable LanternFamily artisan(){return LanternFamily.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.CRANES.base);}
    public @Nullable SunTroupe performer(){return SunTroupe.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.TROUPE.base);}
    public @Nullable Outrider rider(){return Outrider.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.MUSTER.base);}
    public @Nullable BellFoundry founder(){return BellFoundry.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.FOUNDRY.base);}
    public @Nullable GateHours watch(){return GateHours.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.WATCH.base);}
    public @Nullable RelayHand relay(){return RelayHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.RELAY.base);}
    public @Nullable SunBearer standard(){return SunBearer.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.PARADE.base);}
    public @Nullable StreetCook kitchen(){return StreetCook.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.COOK.base);}
    public @Nullable MarketHand atMarket(){return MarketHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.MARKET.base);}
    public @Nullable Roundsman delivery(){return Roundsman.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.ROUNDS.base);}
    public @Nullable GateCrew gateCrew(){return GateCrew.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.GATE.base);}
    public @Nullable GuildHand guildHand(){return GuildHand.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.GUILD.base);}
    public @Nullable WardFolk ward(){return WardFolk.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.WARD.base);}
    public @Nullable ButtonFolk buttonMaker(){return ButtonFolk.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.BUTTON.base);}
    public @Nullable RingRunner ringRunner(){return RingRunner.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.RUNNER.base);}
    public @Nullable RailWatch rail(){return RailWatch.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.RAIL.base);}
    public @Nullable CourtGuest atCourt(){return CourtGuest.get((entityData.get(LAMP)&(IN_STEP-1))-ProcessionKind.COURT.base);}
    public @Nullable Procession procession(){return ProcessionKind.decode(entityData.get(LAMP));}
    public boolean lighting(){return (entityData.get(LAMP)&IN_STEP)!=0;}
    void atLamp(boolean on){
        int n=entityData.get(LAMP);
        int k=on?n|IN_STEP:n&~IN_STEP;
        if(n!=k)entityData.set(LAMP,k);
    }
    // The porter puts the load down for a short break when someone
    // takes the order. Save the end of the break as city clock time.
    private static final int BREAK=IN_STEP<<1;
    private static final int PARCEL=IN_STEP<<2;
    public boolean parcel(){return (entityData.get(LAMP)&PARCEL)!=0;}
    void parcel(boolean full){
        int n=entityData.get(LAMP);
        entityData.set(LAMP,full?n|PARCEL:n&~PARCEL);
    }
    private long restUntil;
    public boolean offDuty(){return (entityData.get(LAMP)&BREAK)!=0;}
    void restUntil(long end){
        restUntil=end;
        int n=entityData.get(LAMP);
        entityData.set(LAMP,end>level().getGameTime()?n|BREAK:n&~BREAK);
    }
    private void takeLamp(@Nullable Procession f){
        if(light!=null)goalSelector.removeGoal(light);
        entityData.set(LAMP,f==null?0:ProcessionKind.encode(f));
        light=f==null?null:new LampRound(this,f);
        if(light!=null)goalSelector.addGoal(3,light);
    }
    // An eight-bit garden post, at work, then the last real handoff.
    private static final EntityDataAccessor<Long> GARDEN=
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    private @Nullable WaterCarriers garden;
    public @Nullable Gardener gardener(){return Gardener.get((int)(entityData.get(GARDEN)&255));}
    public boolean tending(){return (entityData.get(GARDEN)&256)!=0;}
    public long lastPour(){return (entityData.get(GARDEN)>>>9)-1;}
    void gardening(boolean ready){
        long old=entityData.get(GARDEN);
        long now=ready?old|256:old&~256L;
        if(old!=now)entityData.set(GARDEN,now);
    }
    void watered(long t){entityData.set(GARDEN,((t+1)<<9)|(entityData.get(GARDEN)&511));}
    private void tend(@Nullable Gardener f){
        if(garden!=null)goalSelector.removeGoal(garden);
        entityData.set(GARDEN,f==null?0L:(long)f.id());
        garden=f==null?null:new WaterCarriers(this,f);
        if(garden!=null)goalSelector.addGoal(3,garden);
    }
    private static final EntityDataAccessor<Long> CHORUS=
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    private @Nullable CallStep singer;
    private @Nullable UUID caller;
    public @Nullable StreetChorus chorus(){return StreetChorus.get((int)(entityData.get(CHORUS)&63));}
    public boolean singing(){return (entityData.get(CHORUS)&64)!=0;}
    public long chorusTime(){return (entityData.get(CHORUS)>>>7)-1;}
    void performance(boolean active){
        long old=entityData.get(CHORUS);
        long next=active?old|64:old&~64L;
        if(old!=next)entityData.set(CHORUS,next);
    }
    void verse(long when){entityData.set(CHORUS,((when+1)<<7)|(entityData.get(CHORUS)&127));}
    void promiseSong(ServerPlayer p){caller=p.getUUID();}
    private boolean secondTurn;
    void requestSalute(ServerPlayer p,boolean second){
        if(!p.getUUID().equals(neighbour))return;
        caller=p.getUUID();
        secondTurn=second;
    }
    void finishSalute(ServerPlayer p){
        if(!p.getUUID().equals(caller))return;
        caller=null;
        if(p.getUUID().equals(neighbour))RoadSalute.invite(this,p,secondTurn);
    }
    void salute(ServerPlayer p,long stamp){
        if(light==null || !(light.role instanceof SunBearer))return;
        light.toward=(float)Math.toDegrees(Math.atan2(getX()-p.getX(),p.getZ()-getZ()));
        verse(stamp);
    }
    void beginSong(ServerPlayer p){
        if(!p.getUUID().equals(caller))return;
        caller=null;
        if(p.getUUID().equals(neighbour) && ChorusVoice.atShow(this,p))CallStep.start(this,p);
    }
    private void play(@Nullable StreetChorus f){
        if(singer!=null)goalSelector.removeGoal(singer);
        entityData.set(CHORUS,f==null?0L:(long)f.id());
        singer=f==null?null:new CallStep(this,f);
        if(singer!=null)goalSelector.addGoal(3,singer);
    }
    // Seven bits identify a vendor or regular, the next is on duty.
    // A bell marks a real meeting. Neither flag survives a reload.
    private static final EntityDataAccessor<Long> BARROW=
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    private @Nullable BarrowShift round;
    public @Nullable BarrowFolk barrow(){return BarrowFolk.get((int)(entityData.get(BARROW)&127));}
    public boolean onRound(){return (entityData.get(BARROW)&128)!=0;}
    public long lastCall(){return (entityData.get(BARROW)>>>8)-1;}
    void stepOut(boolean moving){
        long old=entityData.get(BARROW);
        long next=moving?old|128:old&~128L;
        if(old!=next)entityData.set(BARROW,next);
    }
    void ring(long when){entityData.set(BARROW,((when+1)<<8)|(entityData.get(BARROW)&255));}
    private void setRound(@Nullable BarrowFolk f){
        if(round!=null)goalSelector.removeGoal(round);
        entityData.set(BARROW,f==null?0L:(long)f.id());
        if(f!=null && f.seller())stall=f.tale().shop();
        round=f==null?null:new BarrowShift(this,f);
        if(round!=null)goalSelector.addGoal(3,round);
    }
    // Only the runner's identity is persistent. Lower five bits are
    // the stretch, then duty and the most recent real exchange time.
    private static final EntityDataAccessor<Long> RELAY=
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    private @Nullable CarryBowl run;
    public @Nullable BowlRoad runner(){return BowlRoad.link((int)(entityData.get(RELAY)&31));}
    public boolean onBowlRoad(){return (entityData.get(RELAY)&32)!=0;}
    public long lastExchange(){return (entityData.get(RELAY)>>>6)-1;}
    void carrying(boolean carry){
        long old=entityData.get(RELAY);
        long mark=carry?old|32:old&31;
        if(mark!=old)entityData.set(RELAY,mark);
    }
    void exchange(long when){entityData.set(RELAY,((when+1)<<6)|(entityData.get(RELAY)&63));}
    private void runBetween(@Nullable BowlRoad r){
        if(run!=null)goalSelector.removeGoal(run);
        entityData.set(RELAY,r==null?0L:(long)r.number());
        run=r==null?null:new CarryBowl(this,r);
        if(run!=null)goalSelector.addGoal(3,run);
    }
    private @Nullable ServingShift serving;
    private @Nullable UUID supperGuest;
    // Six bits for a post, one for work, then the cue. Save only the post.
    public @Nullable CrewSeat crewSeat(){return CrewSeat.get((int)(entityData.get(TABLE)&63));}
    public boolean onDuty(){return (entityData.get(TABLE)&64)!=0;}
    public long toastTime(){return (entityData.get(TABLE) >>> 7)-1;}
    private void toast(long when){entityData.set(TABLE,((when+1) << 7)|(entityData.get(TABLE)&127));}
    void promiseToast(ServerPlayer p){supperGuest=p.getUUID();}
    void finishMeal(ServerPlayer p){
        if(!p.getUUID().equals(supperGuest))return;
        supperGuest=null;
        var at=crewSeat();
        if(at==null || at.job()!=CrewSeat.Job.GUEST || !(level() instanceof ServerLevel city))return;
        long now=city.getGameTime();
        toast(now);
        for(var other:city.getEntitiesOfClass(OathholdCitizen.class,getBoundingBox().inflate(8,3,4))){
            var r=other.crewSeat();
            if(r!=null && r.job()==CrewSeat.Job.MATE && at.boat()==r.boat() && other.freeForWork())
                other.toast(now+9);
        }
    }
    void tableDuty(boolean active){
        long before=entityData.get(TABLE);
        long next=active?before|64:before&~64L;
        if(before!=next)entityData.set(TABLE,next);
    }
    private void assignTable(@Nullable CrewSeat r){
        if(serving!=null)goalSelector.removeGoal(serving);
        entityData.set(TABLE,r==null?0L:(long)r.id());
        serving=r==null?null:new ServingShift(this,r);
        if(serving!=null)goalSelector.addGoal(3,serving);
    }
    private @Nullable Listener gallery;
    private Listener.@Nullable Watch watch;
    public @Nullable Listener listener(){return gallery;}
    private void seat(@Nullable Listener at){
        if(watch!=null)goalSelector.removeGoal(watch);
        gallery=at;
        watch=at==null?null:new Listener.Watch(this);
        if(watch!=null)goalSelector.addGoal(3,watch);
    }
    public long flight(){return entityData.get(FLIGHT);}
    // Hold the bird at the desk until the visitor puts the dialogue
    // away. Reading a long reply must never cost them the flight.
    private @Nullable UUID courier;
    void carry(ServerPlayer p){courier=p.getUUID();}
    void releaseMessage(ServerPlayer p,boolean finished){
        if(finished && gallery!=null && p.getUUID().equals(courier) && p.getUUID().equals(neighbour)
                && p.distanceToSqr(this)<=36 && willing(p)){
            long t=level().getGameTime();
            if(Listener.returned(flight(),t)){
                entityData.set(FLIGHT,(t+9)<<5|gallery.id());
                level().playSound(null,blockPosition(),house("turn",SoundEvents.BOOK_PAGE_TURN),SoundSource.NEUTRAL,.53F,1.045F);
            }
        }
        if(!finished || p.getUUID().equals(courier))courier=null;
    }
    @Nullable Mummer company;
    private @Nullable MasqueStep dancing;
    // Low bits keep the saved FestivalRole. The wrap itself comes
    // from the same performer's journal and only needs two bits.
    public @Nullable Mummer mask(){return Mummer.part(entityData.get(MASK)&63);}
    public int masqueWrap(){return (entityData.get(MASK)>>>6)&3;}
    // One bit announces a change of pose. Keep it out of the
    // 21-bit clock, including when the chime is re-tied mid-reply.
    static final int RAISED=1<<30;
    private float maskFrom,maskTo;
    static int pole(int packed){return (packed&(RAISED-1))>>>6;}
    public int poleState(){return pole(entityData.get(MASK));}
    public float uncovered(float fraction){
        float z=maskFrom+(maskTo-maskFrom)*Math.clamp(fraction,0,1);
        return z*z*(3-2*z);
    }
    static float hinge(float at,boolean up){
        return Math.clamp(at+(up?.167F:-.095F),0,1);
    }
    private void stageMask(){
        int pose=entityData.get(MASK);
        if(level().isClientSide()){
            maskFrom=maskTo;
            maskTo=hinge(maskTo,(pose&RAISED)!=0);
        }else if(company!=null && !company.choir()){
            boolean open=neighbour!=null || day().stage().conversing();
            if(open!=((pose&RAISED)!=0))entityData.set(MASK,open?pose|RAISED:pose&~RAISED);
        }
    }
    void bowToDog(int mark){
        if(company==DancersBow.REMI)
            entityData.set(MASK,(entityData.get(MASK)&RAISED)|company.id()|(mark<<6));
    }
    void chime(int tie,long first){
        if(CopperSwing.player(company))
            entityData.set(MASK,(entityData.get(MASK)&RAISED)|company.id()|(CopperSwing.pack(tie,first)<<6));
    }
    void showScale(int mark){
        if(CuffStep.dancers(company))
            entityData.set(MASK,(entityData.get(MASK)&RAISED)|company.id()|(mark<<6));
    }
    void masqueWrap(int braid){
        if(company!=null)entityData.set(MASK,(entityData.get(MASK)&RAISED)|(company.id()&63)|((braid&3)<<6));
    }
    private void join(@Nullable Mummer act){
        if(dancing!=null)goalSelector.removeGoal(dancing);
        company=act;
        entityData.set(MASK,act==null?0:act.id());
        dancing=act==null?null:new MasqueStep(this);
        if(dancing!=null)goalSelector.addGoal(3,dancing);
    }
    private @Nullable CounterRound dutyRound;
    public boolean glassworker(){return craft!=null;}
    public boolean atBoats(){return club!=null;}
    private void post(@Nullable GlassFolk seat,@Nullable BoatClub berth){
        if(dutyRound!=null)goalSelector.removeGoal(dutyRound);
        craft=seat;
        club=berth;
        dutyRound=seat!=null?new CounterRound(this,seat):berth==null?null:new CounterRound(this,berth);
        if(dutyRound!=null)goalSelector.addGoal(3,dutyRound);
    }

    @Nullable SwanFolk passenger;
	private @Nullable SwanShift platform;
	public boolean byTram(){return passenger!=null;}
	private void duty(@Nullable SwanFolk position){
		if(platform!=null)goalSelector.removeGoal(platform);
		passenger=position;platform=null;
		if(position!=null && position.work()!=SwanFolk.Work.NETS && position.work()!=SwanFolk.Work.TEACHER){
			platform=new SwanShift(this,position);
			goalSelector.addGoal(3,platform);
		}
	}
	public long game() { return entityData.get(CONTEST); }
	public boolean atGames() { return game()>0; }
    @Nullable SandShift sand;
    private SandStand.@Nullable Watch party;
    public @Nullable SandStand stand(){return SandStand.decode(game());}
    private void onTerrace(@Nullable SandStand seat){
        if(party!=null)goalSelector.removeGoal(party);
        party=null;
        if(seat!=null && games==null && sand==null && hasHome && archetype()==seat.post().archetype()){
            party=new SandStand.Watch(this,seat);
            goalSelector.addGoal(3,party);
            pair(seat.ticket());
        }
    }
    private @Nullable SandCard cached;
    private long lastCard;
    public @Nullable SandFighter fighter(){return SandCard.fighter(game());}
    public @Nullable SandCard exhibition(){
        long value=game();
        if(value!=lastCard){
            lastCard=value;
            cached=SandCard.read(value);
        }
        return cached;
    }
    private void drawLots(@Nullable SandFighter who){
        if(sand!=null)goalSelector.removeGoal(sand);
        sand=null;
        if(who!=null && games==null && hasHome && archetype()==OathholdCitizenRules.Archetype.TOWNSFOLK){
            sand=new SandShift(this,who);
            goalSelector.addGoal(3,sand);
            pair(SandCard.rail(who));
        }
    }
	void pair(long value) { entityData.set(CONTEST,value); }
	private void enter(int post) {
		if(games!=null) goalSelector.removeGoal(games);
		games=post<0?null:new GamesShift(this,post);
		if(games!=null){
			goalSelector.addGoal(3,games);
			pair(TrialPair.pack(post,0,0));
		}else pair(0);
	}
	private static final EntityDataAccessor<Long> WINDOW_ACTIVITY =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.LONG);
	@Nullable LaneTrip errand;
    @Nullable DawnWitness witness;
    public boolean eyewitness(){return portrait()!=null;}
	public @Nullable DawnWitness portrait(){return DawnWitness.named(entityData.get(DATA_WITNESS));}
	private void cast(@Nullable DawnWitness member){
		if(witness!=DawnWitness.TAM && member==DawnWitness.TAM)
			goalSelector.addGoal(3,new GardenRound(this));
		witness=member;
		entityData.set(DATA_WITNESS,member==null?0:member.ordinal()+1);
	}
	@Nullable LaneShift windowShift;
	@Nullable MarketRounds market;

	private void workIn(MarketDay day){
		if(market!=null)goalSelector.removeGoal(market);
		market=day==null?null:new MarketRounds(this,day);
		if(market!=null)goalSelector.addGoal(3,market);
	}
    private static final EntityDataAccessor<Integer> FALL_IN =
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.INT);
    @Nullable Maying supper;
    public int dance(){return entityData.get(FALL_IN);}
    void playStep(int sign){entityData.set(FALL_IN,sign);}
	@Nullable PennyRow ticket;
	@Nullable OrderSeat bench;
	private FairPitch.@Nullable Use window;
	private @Nullable Vec3 attention;

    private @Nullable UUID neighbour;
    private long listeningUntil;
    private long greetedUntil;
	private String givenName = "Citizen";
	private static final EntityDataAccessor<Long> OUTING =
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    private AfterWork away;
    private static final EntityDataAccessor<Long> ON_GUARD =
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> ON_DOORSTEP =
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> STREET_GLANCE =
        SynchedEntityData.defineId(OathholdCitizen.class,EntityDataSerializers.LONG);
    public long streetGlance(){return entityData.get(STREET_GLANCE);}
    public long doorstep(){return entityData.get(ON_DOORSTEP);}
    void doorstep(long role){entityData.set(ON_DOORSTEP,role);}
    private WatchPatrol response;
    private int dutyCount;
    private long standDown;
    public int service(){return dutyCount;}
    void served(){dutyCount=Math.min(250,dutyCount+1);}
    WatchPatrol response(){return response;}
    public long guardCue(){return entityData.get(ON_GUARD);}
    void guardCue(long cue){entityData.set(ON_GUARD,cue);}
    public dev.wildercord.aura.world.WatchWeapon.Action guardMove(){
        return dev.wildercord.aura.world.WatchWeapon.Action.of(guardCue());
    }
    boolean mayAnswer(){
        return hasHome && !temporaryCrew && neighbour==null && fighter()==null && !atGames()
            && atSill()==null && !atOars() && watch()==null && rail()==null && ward()==null && attention==null;
    }
    boolean availableForPursuit(){
        return pursuitTargetId==null && guardCue()==0 && level().getGameTime()>=standDown && mayAnswer()
            && archetype()==OathholdCitizenRules.Archetype.CITY_WATCHMAN && isAlive() && !isSleeping()
            && !isTrading() && !isPassenger() && getHealth()>getMaxHealth()*.35F;
    }
    public long outing(){return entityData.get(OUTING);}
    public CityHours.Task activity(){return CityHours.Task.read(outing());}
    void showTask(CityHours.Task task){
        if(activity()!=task)entityData.set(OUTING,task==CityHours.Task.DUTY?0L:(level().getGameTime()<<6)|task.ordinal());
    }
    boolean engaged(){
        return streetSpeaker() || errand!=null || bench!=null || ticket!=null || supper!=null || angler!=null ||
            market!=null || window!=null || stall!=null || attention!=null || dancing!=null;
    }
    boolean calledOut(){return pursuitTargetId!=null || repairTargetPos!=null;}
    AfterWork day(){return away;}
    private int homeX;
	private int homeY;
	private int homeZ;
	private int tetherRadius = 12;
	private boolean hasHome;
	private static final EntityDataAccessor<Boolean> DATA_AT_OARS =
		SynchedEntityData.defineId(OathholdCitizen.class, EntityDataSerializers.BOOLEAN);
	private boolean temporaryCrew;
	private @Nullable BlockPos repairTargetPos;
	private @Nullable UUID pursuitTargetId;
	private int dialogueIndex;
	private Frontage.@Nullable Shop stall;

	public OathholdCitizen(EntityType<? extends WanderingTrader> type, Level level) {
		super(type, level);
		setDespawnDelay(0);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 40.0)
			.add(Attributes.MOVEMENT_SPEED, 0.45)
			.add(Attributes.FOLLOW_RANGE, 20.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ARCHETYPE, OathholdCitizenRules.Archetype.TOWNSFOLK.ordinal());
		builder.define(DATA_SKIN_TONE, 0);
		builder.define(DATA_WITNESS, 0);
		builder.define(FALL_IN, 0);
        builder.define(MASK,0);
        builder.define(FLIGHT,0L);
        builder.define(TABLE,0L);
        builder.define(RELAY,0L);
        builder.define(BARROW,0L);
        builder.define(CHORUS,0L);
        builder.define(LAMP,0);
        builder.define(GARDEN,0L);
		builder.define(DATA_STYLE, 0);
		builder.define(OUTING,0L);
        builder.define(ON_GUARD,0L);
        builder.define(ON_DOORSTEP,0L);
        builder.define(STREET_GLANCE,0L);
		builder.define(DATA_WAVE_TICK, 0);
		builder.define(DATA_AT_OARS, false);
		builder.define(SPECTATOR, 0L);
		builder.define(FISHING, 0L);
		builder.define(CONTEST, 0L);
		builder.define(WINDOW_ACTIVITY, 0L);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
		response=new WatchPatrol(this);
        goalSelector.addGoal(1,response);
        goalSelector.addGoal(1,new AvoidEntityGoal<Zombie>(this, Zombie.class, 8.0F, 0.5, 0.55){
            @Override public boolean canUse(){
                return (archetype()!=OathholdCitizenRules.Archetype.CITY_WATCHMAN || !mayAnswer()) && super.canUse();
            }
        });
		goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
		goalSelector.addGoal(2, new WatchmanPursuitGoal(this, 0.72));
		goalSelector.addGoal(2, new RepairWorkGoal(this, 0.62));
		away=new AfterWork(this);
        goalSelector.addGoal(2,away);
		goalSelector.addGoal(3, new QuayAngler.Shift(this));
		goalSelector.addGoal(3, new PennyRow.Attend(this));
		goalSelector.addGoal(3, new OrderSeat.Watch(this));
		goalSelector.addGoal(3, new Maying.Supper(this));
		goalSelector.addGoal(3, new Maying.Call(this));
		windowShift = new LaneShift(this);
		goalSelector.addGoal(3, windowShift);
		goalSelector.addGoal(4, new HomeTetherGoal(this, 0.42));
		goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.30) {
            @Override public boolean canUse(){return !away.hasPlans() && neighbour==null && super.canUse();}
            @Override public boolean canContinueToUse(){return !away.hasPlans() && neighbour==null && super.canContinueToUse();}
        });
		goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3.0F, 0.5F));
		goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
	}

	public long walkAbout() { return entityData.get(WINDOW_ACTIVITY); }
	void walkAbout(long cue) { entityData.set(WINDOW_ACTIVITY, cue); }
	public @Nullable LaneTrip errand() { return errand; }
	public long line() { return entityData.get(FISHING); }
	void line(long value) { entityData.set(FISHING, value); }
	@Nullable QuayAngler angler() { return angler; }
	public int marketTrips() { return angler == null ? 0 : angler.batches(); }
	public int basket() { return angler == null ? -1 : angler.stock(); }
	public BlockPos workplace() { return new BlockPos(homeX, homeY, homeZ); }
    boolean workingBesideGuest(){
        return neighbour!=null && atSill()!=null && !temporaryCrew && !isTrading() && !isPassenger() && !isSleeping()
            && pursuitTargetId==null && repairTargetPos==null && StillWater.handsBusy(this,neighbour);
    }
	boolean freeForWork() {
		return hasHome && guardCue()==0 && neighbour == null && attention == null && !temporaryCrew && pursuitTargetId == null
			&& repairTargetPos == null && !isTrading() && !isPassenger() && !isSleeping();
	}

    String neighbourName(){return givenName;}
    private boolean streetSpeaker(){
        return party!=null || sand!=null || witness!=null || games!=null || passenger!=null || craft!=null || club!=null
            || company!=null || gallery!=null || serving!=null || run!=null || round!=null || singer!=null || garden!=null || light!=null;
    }
    boolean ordinary(){
        return hasHome && away.hasPlans() && !temporaryCrew && !engaged() && !atOars() && !HarborFerry.isPilot(this);
    }
    public dev.wildercord.folk.FolkTalk.@Nullable Speaker personalVoice(){
        return ordinary()?new AboutTown(this):null;
    }
    boolean willing(ServerPlayer p){
        return (errand!=null || streetSpeaker() || ordinary()) && (neighbour==null || neighbour.equals(p.getUUID()))
            && (attention==null || party!=null || sand!=null || games!=null || club!=null) && pursuitTargetId==null && repairTargetPos==null
            && !isTrading() && !isPassenger() && !isSleeping() && !isBaby();
    }

    private void turnToVisitor(ServerPlayer p){
        var act=LaneTrip.act(walkAbout());
        boolean seated=act.seated() && act!=LaneTrip.Act.RISE;
        if(seated && waveTick()>0)entityData.set(DATA_WAVE_TICK,0);
        float yaw=yBodyRot;
        var market=away.market;
        if(seated && market!=null && market.atStop() && market.venue()!=null){
            var seat=market.venue().place().toward();
            if(seat!=null)yaw=(float)Math.toDegrees(Math.atan2(-seat.getStepX(),seat.getStepZ()));
        }
        entityData.set(STREET_GLANCE,StreetGlance.start(p.getId(),level().getGameTime(),yaw,seated));
    }

    private void endVisit(){
        if(neighbour!=null && streetGlance()!=0)dev.wildercord.folk.Utterance.endReading(this,neighbour);
        neighbour=null;
        if(streetGlance()!=0)entityData.set(STREET_GLANCE,0L);
    }

    void listenAtWindow(ServerPlayer p,boolean first,boolean done){
        if(done){
            if(p.getUUID().equals(neighbour))endVisit();
        }else if(willing(p)){
            if(first && (games!=null || club!=null || sand!=null || party!=null)){
                attention=null;
                entityData.set(SPECTATOR,0L);
                if(games!=null)games.interrupt();
                if(sand!=null)sand.interrupt();
            }
            if(first && ordinary() && line()==0)turnToVisitor(p);
            neighbour=p.getUUID();
            listeningUntil=level().getGameTime()+dev.wildercord.folk.FolkTalk.TIMEOUT;
            if(first && line()==0 && !StreetGlance.seated(streetGlance()))triggerWorkSwing();
            dev.wildercord.folk.LocalFolk.greet(this,first);
            getNavigation().stop();
        }
    }

    private void takeNotice(ServerLevel field){
        long now=field.getGameTime();
        if(neighbour!=null){
            var visitor=field.getEntity(neighbour);
            if(now>=listeningUntil || !(visitor instanceof ServerPlayer guest) || !guest.isAlive()
                    || guest.isSpectator() || distanceToSqr(guest)>36 || !willing(guest)
                    || !dev.wildercord.folk.FolkTalk.listening(guest,this)){
                endVisit();
                courier=null;
                supperGuest=null;
                caller=null;
                return;
            }
            getNavigation().stop();
            getLookControl().setLookAt(guest,34,28);
            if(StreetGlance.seated(streetGlance()) && LaneTrip.act(walkAbout()).seated()){
                // Stay on the bench. A visitor beside a reader gets a glance, never a spinning seat.
                setYRot(net.minecraft.util.Mth.wrapDegrees(StreetGlance.bearing(streetGlance())));
                setYBodyRot(getYRot());
                return;
            }
            if(workingBesideGuest())return;
            if(round!=null && round.role.seller())return;
            float to=(float)Math.toDegrees(Math.atan2(getX()-guest.getX(),guest.getZ()-getZ()));
            setYRot(net.minecraft.util.Mth.rotLerp(.29F,getYRot(),to));
            setYBodyRot(getYRot());
        }else if(errand!=null && tickCount%31==0 && now>=greetedUntil && freeForWork() && waveTick()==0){
            var action=LaneTrip.act(walkAbout());
            if(action!=LaneTrip.Act.REST && action!=LaneTrip.Act.COUNTER && action!=LaneTrip.Act.BROWSE)return;
            for(var p:field.players()){
                if(p.isSpectator() || !p.isAlive() || distanceToSqr(p)>22 || !SupperBook.of(p).knows(getUUID())
                    || !hasLineOfSight(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))continue;
                getLookControl().setLookAt(p,36,27);
                entityData.set(DATA_WAVE_TICK,22);
                dev.wildercord.folk.LocalFolk.greet(this,true);
                greetedUntil=now+1413;
                return;
            }
        }
    }

	public void triggerWorkSwing() {
		entityData.set(DATA_WAVE_TICK, 16);
	}

	public void assignRepairTarget(BlockPos pos) {
		this.repairTargetPos = pos.immutable();
	}

	public void clearRepairTarget() {
		this.repairTargetPos = null;
	}

	public void assignPursuit(UUID targetId) {
		this.pursuitTargetId = targetId;
	}

	public void clearPursuit() {
		this.pursuitTargetId = null;
	}

	public @Nullable UUID pursuitTargetId() {
		return pursuitTargetId;
	}

	public boolean atOars() {
		return entityData.get(DATA_AT_OARS);
	}

	void takeOars() {
		entityData.set(DATA_AT_OARS, true);
	}

	public void markTemporaryCrew(boolean temp) {
		this.temporaryCrew = temp;
	}

	public boolean isTemporaryCrew() {
		return temporaryCrew;
	}

	public OathholdCitizenRules.Archetype archetype() {
		return OathholdCitizenRules.Archetype.byIndex(entityData.get(DATA_ARCHETYPE));
	}

	public int skinTone() {
		return entityData.get(DATA_SKIN_TONE);
	}

	public int style() {
		return entityData.get(DATA_STYLE);
	}

	public int waveTick() {
		return entityData.get(DATA_WAVE_TICK);
	}

	public void configure(OathholdCitizenRules.Archetype archetype, int lx, int ly, int lz, BlockPos worldHome, int tetherRadius) {
		OathholdCitizenRules.Identity id = OathholdCitizenRules.identityFor(lx, ly, lz, archetype);
		this.entityData.set(DATA_ARCHETYPE, archetype.ordinal());
		this.entityData.set(DATA_SKIN_TONE, id.skinTone());
		this.givenName = id.givenName();
		stall = Frontage.counter(lx, ly, lz, archetype);
		ticket = PennyRow.at(lx, ly, lz);
		supper = Maying.at(lx,ly,lz);
		bench = OrderSeat.at(lx, ly, lz);
		errand = LaneTrip.at(lx, ly, lz, archetype);
		cast(DawnWitness.at(lx,ly,lz,archetype));
		workIn(MarketDay.at(lx,ly,lz,archetype));
		window = FairPitch.counter(lx, ly, lz, archetype);
		angler = archetype == OathholdCitizenRules.Archetype.FISHMONGER_SAILOR ? QuayAngler.at(lx, ly, lz) : null;
		entityData.set(DATA_STYLE, CityDress.outfit(id, lx, ly, lz));
		this.homeX = worldHome.getX();
		this.homeY = worldHome.getY();
		this.homeZ = worldHome.getZ();
		this.tetherRadius = Math.max(2, tetherRadius);
		this.hasHome = true;
		enter(GamesRoad.position(lx,ly,lz,archetype));
        drawLots(SandFighter.at(lx,ly,lz,archetype));
        onTerrace(SandStand.at(lx,ly,lz,archetype));
		duty(SwanFolk.at(lx,ly,lz,archetype));
        post(GlassFolk.at(lx,ly,lz,archetype),BoatClub.find(lx,ly,lz,archetype));
        join(Mummer.seat(lx,ly,lz,archetype));
        seat(Listener.seat(lx,ly,lz,archetype));
        var crew=CrewSeat.find(lx,ly,lz,archetype);
        assignTable(crew);
        var road=BowlRoad.at(lx,ly,lz,archetype);
        runBetween(road);
        var parcel=BarrowFolk.at(lx,ly,lz,archetype);
        setRound(parcel);
        var player=StreetChorus.at(lx,ly,lz,archetype);
        play(player);
        var worker=Gardener.at(lx,ly,lz,archetype);
        tend(worker);
        Procession lamp=LoftFolk.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=RiverHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=PostFolk.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=WingMaker.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=WashDay.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=DockHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=BellCrew.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=RamHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=CourtGuest.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=RailWatch.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=RingRunner.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=ButtonFolk.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=WardFolk.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=GuildHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=GateCrew.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=Roundsman.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=MarketHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=StreetCook.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=SunBearer.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=RelayHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=GateHours.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=BellFoundry.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=Outrider.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=SunTroupe.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=LanternFamily.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=PennyPlayer.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=YardHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=FogHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=WillowFolk.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=SillFolk.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=BenchHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=Teahouse.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=FeatherFolk.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=Visitors.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=RescueCrew.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=CurioHands.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=FieldHand.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=TiltFolk.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=Fishmonger.at(lx,ly,lz,archetype);
        if(lamp==null)lamp=ShoreFolk.at(lx,ly,lz,archetype);
        takeLamp(lamp);
        away.assign(CivicRoads.find(lx,ly,lz,archetype));
        var title=sand!=null?sand.who.name:lamp!=null?lamp.name():worker!=null?worker.name():player!=null?player.name():parcel!=null?parcel.name():road!=null?road.name():crew!=null?crew.name():gallery!=null?gallery.name():company!=null?company.title():club!=null?club.name():craft!=null?craft.name:games!=null?GamesGuest.title(games.index):
            passenger==null?null:passenger.title();
		if(title!=null){
			givenName=title;
			setCustomName(Component.literal(givenName));
		}else setCustomName(Component.literal(id.fullName()));
		setCustomNameVisible(false);
		setPersistenceRequired();
	}

	/** A single packet starts the reaction, including for a late viewer.
	 * Hands do not clap on the same frame along an entire terrace. */
	public long spectator(){return entityData.get(SPECTATOR);}
	void theatreBeat(long beat){
		if (attention == null && beat != spectator()) entityData.set(SPECTATOR, beat);
	}

	public static void watchDrill(ServerLevel level, BlockPos court, Vec3 point, int beat) {
		var rows = new net.minecraft.world.phys.AABB(court).inflate(17, 5, 10);
		for (var citizen : level.getEntitiesOfClass(OathholdCitizen.class, rows, m -> m.bench != null)) {
			if (citizen.freeForWork() && (beat > 1 || Math.floorMod(citizen.style() + level.getGameTime(), 3) == 0))
				citizen.watchBout(point, beat);
		}
	}

	void watchBout(Vec3 point, int beat) {
		if (temporaryCrew || neighbour!=null || pursuitTargetId != null || repairTargetPos != null || isTrading()) return;
		attention = point;
		long start = level().getGameTime() + Math.floorMod(homeX * 13 + homeZ * 31 + style(), 11);
		entityData.set(SPECTATOR, (start << 2) | beat);
		getNavigation().stop();
	}

	@Override
	public void tick() {
		super.tick();
        if(company!=null || level().isClientSide() && (entityData.get(MASK)!=0 || maskFrom>0))stageMask();
        // A second courier must be able to distinguish a new departure
        // from an old return, even if the seat stayed loaded all night.
        if(gallery!=null && flight()!=0 && level() instanceof ServerLevel desk
                && Listener.returned(flight(),desk.getGameTime()))entityData.set(FLIGHT,0L);
        if(!temporaryCrew && hasHome && level() instanceof ServerLevel server){
            away.visitClock(server);
            if(pursuitTargetId!=null && tickCount%13==0){
                var visitor=server.getServer().getPlayerList().getPlayer(pursuitTargetId);
                if(visitor==null || visitor.level()!=level() || !(OathholdJustice.isPersecuted(visitor) || OathholdLaw.isWanted(visitor)))clearPursuit();
            }
        }
        if(!level().isClientSide() && (streetGlance()!=0 || atSill()!=null
                || light!=null && light.role instanceof DockHand dock && SecondWick.actor(dock)
                || singer!=null && GroundDance.actor(singer.part)))dev.wildercord.folk.Utterance.tick(this);
        if(restUntil>0 && level().getGameTime()>=restUntil)restUntil(0);
        if(isSleeping() && light!=null && light.role instanceof RailShift.Tenant watch && level() instanceof ServerLevel)
            RailShift.wake(this,watch);
        if((neighbour!=null || errand!=null || streetSpeaker()) && level() instanceof ServerLevel street)takeNotice(street);
		if (!level().isClientSide() && attention != null) {
			long since = level().getGameTime() - (spectator() >>> 2);
			if (since >= 60 || isTrading() || pursuitTargetId != null || repairTargetPos != null) {
				attention = null;
				entityData.set(SPECTATOR, 0L);
			} else {
				getNavigation().stop();
				getLookControl().setLookAt(attention.x, attention.y, attention.z, 40, 23);
				float to = (float)Math.toDegrees(Math.atan2(getX() - attention.x, attention.z - getZ()));
				setYRot(net.minecraft.util.Mth.rotLerp(.36F, getYRot(), to));
				setYBodyRot(getYRot());
			}
		}
		if (!level().isClientSide() && waveTick() > 0) {
			entityData.set(DATA_WAVE_TICK, waveTick() - 1);
		}
	}

    // A city resident inherits the merchant inventory and bargaining
    // protocol. Idle trader calls carry no information about this person.
    @Override protected net.minecraft.sounds.@Nullable SoundEvent getAmbientSound(){return null;}
    @Override protected net.minecraft.sounds.SoundEvent getTradeUpdatedSound(boolean acceptable){
        return acceptable?house("pocket",SoundEvents.BOOK_PAGE_TURN):house("purse",SoundEvents.ITEM_FRAME_ROTATE_ITEM);
    }
    @Override public net.minecraft.sounds.SoundEvent getNotifyTradeSound(){
        return house("coin",SoundEvents.BOOK_PAGE_TURN);
    }

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		OathholdCitizenRules.Archetype role = archetype();
		if(sand!=null)sand.interrupt();
        boolean watcher=role==OathholdCitizenRules.Archetype.CITY_WATCHMAN && response!=null;
        float offered=amount;
        if(watcher)amount=response.resist(level,source,amount);
        if ((role.essential || sand!=null) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			float allowed = Math.max(0.0F, getHealth() - 4.0F);
			boolean damaged = allowed > 0.0F && super.hurtServer(level, source, Math.min(amount, allowed));
			if (!damaged) {
				OathholdLaw.onEntityAttacked(level, this, source);
			}
            if(watcher && damaged)response.hit(level,source,offered,amount<offered);
            return damaged;
        }
        boolean hurt=super.hurtServer(level,source,amount);
        if(watcher && hurt)response.hit(level,source,offered,amount<offered);
        return hurt;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!(player instanceof ServerPlayer server) || hand != InteractionHand.MAIN_HAND) {
			return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.PASS;
		}
        if(isSleeping() && ward()!=null){
            server.sendOverlayMessage(Component.literal(ward().name()+" is asleep. Come back after breakfast or talk to the herbalist."));
            return InteractionResult.SUCCESS;
        }
        if(isSleeping() && watch()!=null){
            String rest=watch().job()==GateHours.Job.COOK?"The kitchen opens for supper.":"The linen goes out at dawn.";
            server.sendOverlayMessage(Component.literal(givenName+" is asleep. "+rest));
            return InteractionResult.SUCCESS;
        }
        if(isSleeping() && rail()!=null){
            var who=rail();
            var other=RailWatch.get(who.id()+(who.loft()?-6:6));
            if(other!=null)server.sendOverlayMessage(Component.literal(who.name()+" is asleep. Try "+other.name()+
                (who.loft()?" downstairs.":" upstairs.")));
            return InteractionResult.SUCCESS;
        }
        if(isSleeping() && away.hours()!=null){
            server.sendOverlayMessage(Component.literal(givenName+" is asleep. Expect me at my post around "+away.hours().opening()+"."));
            return InteractionResult.SUCCESS;
        }
		if (HarborFerry.isPilot(this)) {
			server.sendOverlayMessage(Component.literal("Stay aboard for the opposite pier. Sneak to step off into the water."));
			return InteractionResult.SUCCESS;
		}
		if(!LaneTrip.act(walkAbout()).seated())entityData.set(DATA_WAVE_TICK, 24);
		OathholdCitizenRules.Archetype role = archetype();

		if (OathholdQuests.tryDeliverToCitizen(server, this)) {
			return InteractionResult.SUCCESS;
		}

		if (OathholdLaw.isWanted(server)) {
			if ((role == OathholdCitizenRules.Archetype.PRIEST_CLERIC || role == OathholdCitizenRules.Archetype.CITY_WATCHMAN)
					&& (server.isSecondaryUseActive() || server.getMainHandItem().is(Items.EMERALD))) {
				OathholdLaw.tryPayFine(server);
				return InteractionResult.SUCCESS;
			}
			String warn = OathholdCitizenRules.dialogue(role, OathholdQuests.rank(server), true, dialogueIndex++);
			server.sendSystemMessage(Component.literal("[" + givenName + "] " + warn).withStyle(ChatFormatting.RED));
			level().playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.NEUTRAL, 0.57F, 0.84F);
			return InteractionResult.SUCCESS;
		}

        if(SecondLantern.interview(this,server))return InteractionResult.SUCCESS;
        if(guardCue()!=0){
            server.sendOverlayMessage(Component.literal(givenName+"  ·  Behind me. Leave me room to turn."));
            return InteractionResult.SUCCESS;
        }
        // At the two original counters normal use still opens the
        // board or the trade. Crouch there for a personal conversation.
        var staff=guildHand();
        boolean privateWord=staff!=null && staff.clerk();
        if(StillWater.rodTalk(this,server) && !server.isSecondaryUseActive()
                || streetSpeaker() && server.getMainHandItem().isEmpty() && server.isSecondaryUseActive()==privateWord
                || (errand!=null || streetSpeaker()) && dev.wildercord.folk.RoadVoice.writing(server.getMainHandItem())){
            if(!willing(server) || !dev.wildercord.folk.FolkTalk.greet(server,this))
                server.sendOverlayMessage(Component.literal(givenName+" is busy. Try again in a moment."));
            return InteractionResult.SUCCESS;
        }

		if(ordinary() && (server.isSecondaryUseActive() && server.getMainHandItem().isEmpty()
                || dev.wildercord.folk.RoadVoice.writing(server.getMainHandItem())
                || !role.merchant && !role.essential && server.getMainHandItem().isEmpty()
                || server.getMainHandItem().is(Items.BREAD) && !server.isSecondaryUseActive())){
            if(!willing(server) || !dev.wildercord.folk.FolkTalk.greet(server,this))
                server.sendOverlayMessage(Component.literal(givenName+" is occupied. Give them a moment."));
            return InteractionResult.SUCCESS;
        }

        if (angler != null && !isTrading() && angler.swap(server, this)) return InteractionResult.SUCCESS;

		if (TournamentPrizes.offer(server, this)) return InteractionResult.SUCCESS;

		if (role == OathholdCitizenRules.Archetype.GUILD_RECEPTIONIST || role == OathholdCitizenRules.Archetype.GUILD_MASTER) {
			if (server.isSecondaryUseActive()) {
				String line = OathholdCitizenRules.dialogue(role, OathholdQuests.rank(server), false, dialogueIndex++);
				server.sendSystemMessage(Component.literal("[" + givenName + "] " + line).withStyle(ChatFormatting.GOLD));
				return InteractionResult.SUCCESS;
			}
			OathholdQuests.openBoard(server, blockPosition());
			return InteractionResult.SUCCESS;
		}

		if (role == OathholdCitizenRules.Archetype.ARENA_PROMOTER) {
			if (OathholdQuests.tryStartArenaBout(server, (ServerLevel) level(), blockPosition())) {
				return InteractionResult.SUCCESS;
			}
			OathholdQuests.openBoard(server, blockPosition());
			return InteractionResult.SUCCESS;
		}

		if (role.merchant && !isTrading()) {
			OathholdQuestRules.Rank rank = OathholdQuests.rank(server);
			this.offers = localOffers(rank);
            var windowWorker=atSill();
            boolean thanks=windowWorker!=null && HouseSignature.serve(this.offers,SmallKindnesses.list(server),windowWorker,rank);
            String terms=thanks?"Friend of the house":"Guild Rank "+rank.name()+" Rates";
			server.sendOverlayMessage(Component.literal(givenName + " — " + role.title + " (" + terms + ")")
				.withStyle(ChatFormatting.GOLD));
			return super.mobInteract(player, hand);
		}

		String line = OathholdCitizenRules.dialogue(role, OathholdQuests.rank(server), false, dialogueIndex++);
		server.sendSystemMessage(Component.literal("[" + givenName + " — " + role.title + "] " + line).withStyle(ChatFormatting.WHITE));
		return InteractionResult.SUCCESS;
	}

	/** A visitor can buy the actual piece on display at either counter.
	 * Retain the profession's inventory and rank discount. */
	public MerchantOffers localOffers(OathholdQuestRules.Rank rank) {
		MerchantOffers list = buildOffers(archetype(), rank);
		if (window != null) {
			int count = list.size();
			switch (window) {
				case KITES -> sell(list, rank, 1, new ItemStack(Items.PAPER, 4));
				case GLASS -> sell(list, rank, 2, new ItemStack(Items.GLASS_BOTTLE, 6));
				case POTTERY -> sell(list, rank, 2, new ItemStack(Items.DECORATED_POT));
				case RIBBON -> sell(list, rank, 2, new ItemStack(Items.DYE.blue(), 4));
				case ORANGE -> addMealOffer(list, rank, 3, "spiced_compote");
				case TEAHOUSE -> addMealOffer(list, rank, 5, "scholars_tea");
				case SUGAR -> addMealOffer(list, rank, 3, "sweetberry_tart");
				case SAFFRON -> addMealOffer(list, rank, 6, "emberroot_curry");
				default -> { }
			}
			if (list.size() > count) list.addFirst(list.removeLast());
			return list;
		}
		if (stall == null || stall.office != archetype()) return list;
		Item sample = CounterSample.item(stall);
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getResult().is(sample)) {
				if (i != 0) list.addFirst(list.remove(i));
				return list;
			}
		}
		switch (stall) {
			case DYE -> sell(list, rank, 2, new ItemStack(Items.DYE.magenta(), 5));
			case BOWS -> sell(list, rank, 4, new ItemStack(Items.BOW));
			case QUILL -> sell(list, rank, 3, new ItemStack(Items.WRITABLE_BOOK));
			case CHARTS -> sell(list, rank, 5, new ItemStack(Items.COMPASS));
			default -> { return list; }
		}
		list.addFirst(list.removeLast());
		return list;
	}

	/** Builds rank-discounted trades tailored to each merchant profession. */
	public static MerchantOffers buildOffers(OathholdCitizenRules.Archetype role, OathholdQuestRules.Rank rank) {
		MerchantOffers offers = new MerchantOffers();
		switch (role) {
			case BLACKSMITH -> {
				buy(offers, Items.RAW_IRON, 12);
				buy(offers, Items.COAL, 16);
				sell(offers, rank, 4, new ItemStack(Items.IRON_SWORD));
				sell(offers, rank, 5, new ItemStack(Items.IRON_AXE));
				sell(offers, rank, 4, new ItemStack(Items.SHIELD));
				sell(offers, rank, 8, new ItemStack(Items.IRON_CHESTPLATE));
				sell(offers, rank, 3, new ItemStack(WildercordItems.BLANK_RUNE, 2));
			}
			case ALCHEMIST_HERBALIST -> {
				buy(offers, Items.DANDELION, 12);
				buy(offers, Items.POPPY, 12);
				buy(offers, Items.PINK_PETALS, 12);
				buy(offers, WetlandGarden.FLOSS, 4);
				sell(offers, rank, 2, new ItemStack(Items.GLOW_BERRIES, 6));
				sell(offers, rank, 3, new ItemStack(Items.HONEY_BOTTLE, 2));
				sell(offers, rank, 4, new ItemStack(Items.GOLDEN_CARROT, 3));
				sell(offers, rank, 6, new ItemStack(WildercordItems.MANA_CRYSTAL));
			}
			case BAKER_COOK -> {
				buy(offers, Items.WHEAT, 20);
				buy(offers, Items.POTATO, 16);
				sell(offers, rank, 2, new ItemStack(Items.BREAD, 6));
				sell(offers, rank, 3, new ItemStack(Items.BAKED_POTATO, 6));
				sell(offers, rank, 3, new ItemStack(Items.PUMPKIN_PIE, 3));
				addMealOffer(offers, rank, 4, "hearty_stew");
				addMealOffer(offers, rank, 4, "forager_soup");
				addMealOffer(offers, rank, 5, "hunters_skewer");
			}
			case CLOTHIER_TAILOR -> {
				buy(offers, Items.STRING, 16);
				buy(offers, Items.LEATHER, 8);
				sell(offers, rank, 3, new ItemStack(Items.LEATHER_CHESTPLATE));
				sell(offers, rank, 2, new ItemStack(Items.LEAD, 2));
				sell(offers, rank, 6, new ItemStack(Items.SADDLE));
				sell(offers, rank, 5, new ItemStack(Items.NAME_TAG));
			}
			case FISHMONGER_SAILOR -> {
				buy(offers, Items.SALMON, 8);
				buy(offers, Items.COD, 10);
				sell(offers, rank, 2, new ItemStack(Items.COOKED_SALMON, 4));
				sell(offers, rank, 2, new ItemStack(Items.COOKED_COD, 5));
				sell(offers, rank, 3, new ItemStack(Items.OAK_BOAT));
				sell(offers, rank, 5, new ItemStack(Items.COMPASS));
				sell(offers, rank, 7, new ItemStack(Items.NAUTILUS_SHELL));
			}
			case SCHOLAR_SCRIBE -> {
				buy(offers, Items.PAPER, 24);
				buy(offers, Items.LAPIS_LAZULI, 12);
				sell(offers, rank, 3, new ItemStack(Items.BOOK, 3));
				sell(offers, rank, 5, new ItemStack(Items.BOOKSHELF, 2));
				sell(offers, rank, 4, new ItemStack(Items.INK_SAC, 6));
				sell(offers, rank, 5, new ItemStack(Items.EXPERIENCE_BOTTLE, 3));
				sell(offers, rank, 3, new ItemStack(WildercordItems.BLANK_RUNE, 2));
			}
			case JEWELER_BANKER -> {
				buy(offers, Items.GOLD_INGOT, 4);
				sell(offers, rank, 2, new ItemStack(Items.GOLD_INGOT, 2));
				sell(offers, rank, 4, new ItemStack(Items.AMETHYST_SHARD, 4));
				sell(offers, rank, 6, new ItemStack(Items.CLOCK));
				sell(offers, rank, 8, new ItemStack(AuraWorld.AURA_SHARD));
			}
			case CARPENTER_MASON -> {
				buy(offers, Items.CLAY_BALL, 20);
				sell(offers, rank, 2, new ItemStack(Items.SPRUCE_PLANKS, 16));
				sell(offers, rank, 2, new ItemStack(Items.STONE_BRICKS, 16));
				sell(offers, rank, 3, new ItemStack(Items.LANTERN, 4));
				sell(offers, rank, 4, new ItemStack(Items.BRUSH));
			}
			case PRIEST_CLERIC -> {
				buy(offers, Items.ROTTEN_FLESH, 24);
				sell(offers, rank, 2, new ItemStack(Items.BREAD, 6));
				sell(offers, rank, 4, new ItemStack(Items.EXPERIENCE_BOTTLE, 3));
				sell(offers, rank, 8, new ItemStack(Items.GOLDEN_APPLE));
			}
			default -> {
			}
		}
		return offers;
	}

	private static void addMealOffer(MerchantOffers offers, OathholdQuestRules.Rank rank, int emeralds, String mealId) {
		Item meal = Meals.MEALS.get(mealId);
		if (meal != null) {
			sell(offers, rank, emeralds, new ItemStack(meal));
		}
	}

	private static void sell(MerchantOffers offers, OathholdQuestRules.Rank rank, int baseEmeralds, ItemStack stack) {
		int price = rank.tradeDiscountEmeralds(baseEmeralds);
		offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, price), stack, 64, 0, 0.0F));
	}

	private static void buy(MerchantOffers offers, Item item, int count) {
		offers.add(new MerchantOffer(new ItemCost(item, count), new ItemStack(Items.EMERALD), 64, 0, 0.0F));
	}

	@Override
	protected void updateTrades(ServerLevel level) {
	}

	@Override
	protected void rewardTradeXp(MerchantOffer offer) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putString("Archetype", archetype().id);
		output.putInt("SkinTone", skinTone());
		output.putInt("CityDress", style());
		output.putString("GivenName", givenName);
        if(dutyCount>0)output.putInt("WatchService",dutyCount);
		if (stall != null) output.putString("ShopCounter", stall.name());
		output.putBoolean("HasHome", hasHome);
		if(!temporaryCrew && hasHome)away.save(output);
		output.putInt("HomeX", homeX);
		output.putInt("HomeY", homeY);
		output.putInt("HomeZ", homeZ);
		output.putInt("TetherRadius", tetherRadius);
		output.putBoolean("OathholdTempCrew", temporaryCrew);
		if (angler != null) angler.save(output);
		if (passenger != null) output.putInt("SwanStreet",passenger.key());
        if (craft != null) output.putInt("GlassOffice",craft.code());
        if (gallery != null) output.putInt("ClockListener",gallery.id());
        if(parcel())output.putBoolean("TradedSample",true);
        if(restUntil>0)output.putLong("RoundsRest",restUntil);
        var crew=crewSeat();
        if(crew!=null)output.putInt("LongTable",crew.id());
        if(run!=null)output.putInt("BowlRoad",run.leg.number());
        if(round!=null)output.putInt("StreetCart",round.role.id());
        if(singer!=null)output.putInt("SongCrossing",singer.part.id());
        if(light!=null)output.putInt(ProcessionKind.of(light.role).key,light.role.id());
        if(garden!=null)output.putInt("WaterGarden",garden.role.id());
        if (company != null) output.putInt("FestivalRole",company.code());
        if (club != null) output.putInt("CanalClub",club.id());
		if(party!=null)output.putInt("SandSeats",party.seat.id());
        if(sand!=null)output.putInt("SandSchool",sand.who.ordinal());
        if (games != null) {
			var address=GamesRoad.PEOPLE.get(games.index);
			output.putInt("GamesStreet", ((address.lx()+1024)<<12)|((address.lz()+1024)<<1)|(address.ly()-1));
		}
		if (window != null) output.putString("FairTrade", window.name());
		if (bench != null) output.putInt("OrderBench", bench.save());
		if (witness != null) output.putString("FloodWitness",witness.name());
		if (market != null) output.putInt("SquareStall",market.day.key());
		if (errand != null) output.putInt("SideShop", (errand.x()+1024)*2048+errand.z()+1024);
		if (supper != null) output.putInt("Maying",supper.code());
		if (ticket != null) output.putInt("Seat", (ticket.boat() ? 80 : -80) - ticket.u());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		OathholdCitizenRules.Archetype role = OathholdCitizenRules.Archetype.ofId(input.getStringOr("Archetype", "townsfolk"));
		entityData.set(DATA_ARCHETYPE, role.ordinal());
		entityData.set(DATA_SKIN_TONE, input.getIntOr("SkinTone", 0));
		givenName = input.getStringOr("GivenName", "Citizen");
        dutyCount=Math.clamp(input.getIntOr("WatchService",0),0,250);
		stall = null;
		String craft = input.getStringOr("ShopCounter", "");
		for (var s : Frontage.Shop.values()) {
			if (s.name().equals(craft) && s.office == role) stall = s;
		}
		hasHome = input.getBooleanOr("HasHome", false);
		homeX = input.getIntOr("HomeX", 0);
		homeY = input.getIntOr("HomeY", 64);
		homeZ = input.getIntOr("HomeZ", 0);
		entityData.set(DATA_STYLE, input.getIntOr("CityDress", CityDress.appearance(givenName, homeX, homeY, homeZ)) & 8191);
		tetherRadius = Math.max(2, input.getIntOr("TetherRadius", 12));
		temporaryCrew = input.getBooleanOr("OathholdTempCrew", false);
		window = null;
		String booth = input.getStringOr("FairTrade", "");
		for (var q : FairPitch.ROWS) {
			if (!q.stage() && q.craft() == role && q.use().name().equals(booth)) window = q.use();
		}
		duty(SwanFolk.read(input.getIntOr("SwanStreet",0),role));
        seat(Listener.read(input.getIntOr("ClockListener",0),role));
        // The old fifth-hour stand-in carried Ada's full name in both fields.
        // Keep this person's UUID, coat, home, history and any player name tag.
        if(gallery!=null && gallery.id()==5 && givenName.equals("Ada Rivet")){
            if(Component.literal(givenName).equals(getCustomName()))
                setCustomName(Component.literal(gallery.name()));
            givenName=gallery.name();
        }
        assignTable(CrewSeat.read(input.getIntOr("LongTable",0),role));
        runBetween(BowlRoad.read(input.getIntOr("BowlRoad",0),role));
        setRound(BarrowFolk.read(input.getIntOr("StreetCart",0),role));
        play(StreetChorus.read(input.getIntOr("SongCrossing",0),role));
        var walk=ProcessionKind.read(input,role);
        if(walk instanceof DockHand wharf && wharf.post().archetype()!=role){
            entityData.set(DATA_ARCHETYPE,wharf.post().archetype().ordinal());
        }
        takeLamp(walk);
        if(walk instanceof YardHand)parcel(input.getBooleanOr("TradedSample",false));
        if(walk instanceof Roundsman)restUntil(input.getLongOr("RoundsRest",0L));
        tend(Gardener.read(input.getIntOr("WaterGarden",0),role));
        join(Mummer.read(input.getIntOr("FestivalRole",0),role));
        post(GlassFolk.read(input.getIntOr("GlassOffice",0),role),BoatClub.read(input.getIntOr("CanalClub",0),role));
		int gamesPost=input.getIntOr("GamesStreet",0);
		enter(gamesPost==0?-1:GamesRoad.position((gamesPost>>>12)-1024,(gamesPost&1)+1,((gamesPost>>>1)&2047)-1024,role));
		drawLots(SandFighter.named(input.getIntOr("SandSchool",-1)));
        onTerrace(SandStand.get(input.getIntOr("SandSeats",-1)));
        bench = OrderSeat.read(input.getIntOr("OrderBench", 0));
		cast(DawnWitness.restore(input.getStringOr("FloodWitness",""),role));
		var roster=MarketDay.read(input.getIntOr("SquareStall",0), role);
		if(roster==null && witness!=null)roster=MarketDay.at(witness.x,witness.y,witness.z,role);
		workIn(roster);
		int address = input.getIntOr("SideShop", 0);
		errand = address <= 0 ? null : LaneTrip.at(address/2048-1024,2,address%2048-1024,role);
		ticket = PennyRow.at(input.getIntOr("Seat", 0), 1, 202);
		supper = Maying.read(input.getIntOr("Maying",0));
		angler = role == OathholdCitizenRules.Archetype.FISHMONGER_SAILOR ? QuayAngler.load(input) : null;
        away.load(input,hasHome && !temporaryCrew);
		setPersistenceRequired();
	}

    /** Follow only the last observed position. Other watchmen keep
     * their posts. Disengage if the warrant lapses or the trail goes cold. */
    private static final class WatchmanPursuitGoal extends Goal {
        private final OathholdCitizen mob;
        private final double speed;
        private net.minecraft.world.phys.Vec3 heard,from;
        private long last,until;
        WatchmanPursuitGoal(OathholdCitizen mob,double speed){
            this.mob=mob;this.speed=speed;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        }
        private @Nullable ServerPlayer target(){
            if(mob.pursuitTargetId==null || !(mob.level() instanceof ServerLevel l))return null;
            var suspect=l.getServer().getPlayerList().getPlayer(mob.pursuitTargetId);
            if(suspect==null || !suspect.isAlive() || suspect.level()!=l || suspect.isSpectator()
                    || suspect.isCreative() || !(OathholdJustice.isPersecuted(suspect) || OathholdLaw.isWanted(suspect)) || OathholdJustice.isImprisoned(suspect))
                return null;
            return suspect;
        }
        @Override public boolean canUse(){
            if(mob.pursuitTargetId==null || mob.isSleeping() || mob.isTrading())return false;
            var suspect=target();
            if(suspect==null || suspect.isInvisible() || !mob.hasLineOfSight(suspect)){mob.clearPursuit();return false;}
            heard=suspect.position();
            return true;
        }
        @Override public void start(){
            from=mob.position();last=mob.level().getGameTime();until=last+451;
        }
        @Override public boolean canContinueToUse(){
            long now=mob.level().getGameTime();
            return GuardDetail.within(now,last,until,from.distanceToSqr(mob.position())) && target()!=null;
        }
        @Override public void stop(){
            mob.clearPursuit();
            mob.getNavigation().stop();
            mob.standDown=mob.level().getGameTime()+123;
        }
        @Override public void tick(){
            var suspect=target();
            if(suspect==null)return;
            long now=mob.level().getGameTime();
            if(GuardDetail.fresh(now,last,mob.distanceToSqr(suspect),mob.level()==suspect.level(),
                    !suspect.isInvisible() && mob.hasLineOfSight(suspect))){
                last=now;heard=suspect.position();
            }
            mob.getLookControl().setLookAt(heard.x,heard.y+1.4,heard.z,30,30);
            if(mob.distanceToSqr(heard)<3.39)mob.getNavigation().stop();
            else if(mob.getNavigation().isDone() || now%9<2)
                mob.getNavigation().moveTo(heard.x,heard.y,heard.z,speed);
        }
    }

	private static final class RepairWorkGoal extends Goal {
		private final OathholdCitizen mob;
		private final double speed;

		RepairWorkGoal(OathholdCitizen mob, double speed) {
			this.mob = mob;
			this.speed = speed;
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return mob.repairTargetPos != null;
		}

		@Override
		public boolean canContinueToUse() {
			return mob.repairTargetPos != null;
		}

		@Override
		public void tick() {
			BlockPos pos = mob.repairTargetPos;
			if (pos == null) return;
			mob.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 30.0F, 30.0F);
			double d2 = mob.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			if (d2 > 6.25) {
				mob.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, speed);
			} else {
				mob.getNavigation().stop();
			}
		}
	}

	/** Version-independent stroll tether keeping merchants and guards near their assigned post. */
	private static final class HomeTetherGoal extends Goal {
		private final OathholdCitizen mob;
		private final double speed;

		HomeTetherGoal(OathholdCitizen mob, double speed) {
			this.mob = mob;
			this.speed = speed;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (!mob.freeForWork()) return false;
			double dx = mob.getX() - (mob.homeX + 0.5);
			double dy = mob.getY() - mob.homeY;
			double dz = mob.getZ() - (mob.homeZ + 0.5);
			return dx * dx + dy * dy + dz * dz > (double) (mob.tetherRadius * mob.tetherRadius);
		}

		@Override
		public boolean canContinueToUse() {
			return !mob.getNavigation().isDone() && canUse();
		}

		@Override
		public void start() {
			mob.getNavigation().moveTo(mob.homeX + 0.5, mob.homeY, mob.homeZ + 0.5, speed);
		}
	}
}
