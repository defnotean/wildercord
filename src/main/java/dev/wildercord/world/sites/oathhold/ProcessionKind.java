package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.function.IntFunction;
import net.minecraft.world.level.storage.ValueInput;
import org.jspecify.annotations.Nullable;

/** A role has one saved key and one range of the existing 13-bit wire
 * number. Gaps are deliberate. The original quay and lamp assignments
 * keep their IDs when a new procession comes through town. */
enum ProcessionKind {
    BELL("DivingBell",8128,BellCrew.class,BellCrew::get,BellCrew::read),
    COURT("Audience",8096,CourtGuest.class,CourtGuest::get,CourtGuest::read),
    BAKER("RamCourt",8064,RamHand.class,RamHand::get,RamHand::read),
    RAIL("SplitRail",8032,RailWatch.class,RailWatch::get,RailWatch::read),
    WILLOW("SilkRiver",8000,WillowFolk.class,WillowFolk::get,WillowFolk::read),
    FAIR("FeatherFair",7968,FeatherFolk.class,FeatherFolk::get,FeatherFolk::read),
    TEA("EightLadles",7936,Teahouse.class,Teahouse::get,Teahouse::read),
    DOCK("Wharf",7680,DockHand.class,DockHand::get,DockHand::read),
    WASH("WashDay",7168,WashDay.class,WashDay::get,WashDay::read),
    MUSTER("Muster",7136,Outrider.class,Outrider::get,Outrider::read),
    FOUNDRY("Foundry",7088,BellFoundry.class,BellFoundry::get,BellFoundry::read),
    WATCH("TowerDuty",6992,GateHours.class,GateHours::get,GateHours::read),
    CRANES("LampFamily",6936,LanternFamily.class,LanternFamily::get,LanternFamily::read),
    TROUPE("SunTroupe",6912,SunTroupe.class,SunTroupe::get,SunTroupe::read),
    VISITORS("Turnkey",6904,Visitors.class,Visitors::get,Visitors::read),
    KENNEL("FirstBell",6896,RescueCrew.class,RescueCrew::get,RescueCrew::read),
    CURIO("FerryGlove",6880,CurioHands.class,CurioHands::get,CurioHands::read),
    WILD("FieldHand",6816,FieldHand.class,FieldHand::get,FieldHand::read),
    TILT("TiltFolk",6784,TiltFolk.class,TiltFolk::get,TiltFolk::read),
    POOL("Fishmonger",6752,Fishmonger.class,Fishmonger::get,Fishmonger::read),
    GLASS("ShoreFolk",6736,ShoreFolk.class,ShoreFolk::get,ShoreFolk::read),
    RIG("FogHand",6688,FogHand.class,FogHand::get,FogHand::read),
    YARD("YardHand",6432,YardHand.class,YardHand::get,YardHand::read),
    PLAY("PennyPlayer",6240,PennyPlayer.class,PennyPlayer::get,PennyPlayer::read),
    WINGS("WingMaker",6144,WingMaker.class,WingMaker::get,WingMaker::read),
    RELAY("GateLetters",6128,RelayHand.class,RelayHand::get,RelayHand::read),
    PARADE("SunRoad",6080,SunBearer.class,SunBearer::get,SunBearer::read),
    COOK("StreetKitchen",5440,StreetCook.class,StreetCook::get,StreetCook::read),
    SILL("MarketWindow",4800,SillFolk.class,SillFolk::get,SillFolk::read),
    BENCH("TradeWalk",4352,BenchHand.class,BenchHand::get,BenchHand::read),
    RIVER("RiverHand",4096,RiverHand.class,RiverHand::get,RiverHand::read),
    MARKET("LastBasket",4000,MarketHand.class,MarketHand::get,MarketHand::read),
    ROUNDS("RoundTrip",2368,Roundsman.class,Roundsman::get,Roundsman::read),
    POST("PostOffice",2048,PostFolk.class,PostFolk::get,PostFolk::read),
    WARD("WardHouse",1792,WardFolk.class,WardFolk::get,WardFolk::read),
    RUNNER("RingStreet",1536,RingRunner.class,RingRunner::get,RingRunner::read),
    BUTTON("SixthButton",1280,ButtonFolk.class,ButtonFolk::get,ButtonFolk::read),
    GATE("Kingfisher",1248,GateCrew.class,GateCrew::get,GateCrew::read),
    GUILD("GuildBench",256,GuildHand.class,GuildHand::get,GuildHand::read),
    LOFT("LoftLamp",0,LoftFolk.class,LoftFolk::get,LoftFolk::read);

    static final int IN_STEP=8192;
    private static final ProcessionKind[] DESCENDING=values();
    private interface Saved { @Nullable Procession read(int id,Archetype role); }
    final String key;
    final int base;
    private final Class<? extends Procession> type;
    private final IntFunction<? extends Procession> lookup;
    private final Saved saved;
    ProcessionKind(String key,int base,Class<? extends Procession> type,IntFunction<? extends Procession> lookup,Saved saved){
        this.key=key;
        this.base=base;
        this.type=type;
        this.lookup=lookup;
        this.saved=saved;
    }
    static ProcessionKind of(Procession actor){
        for(var k:DESCENDING)if(k.type.isInstance(actor))return k;
        throw new IllegalArgumentException("Unregistered procession "+actor.getClass().getName());
    }
    static int encode(Procession actor){
        var k=of(actor);
        int number=k.base+actor.id();
        int limit=k.ordinal()==0?IN_STEP:DESCENDING[k.ordinal()-1].base;
        if(number<=k.base || number>=limit)throw new IllegalArgumentException("Invalid "+k.key+" "+actor.id());
        return number;
    }
    static @Nullable Procession decode(int bits){
        int n=bits&(IN_STEP-1);
        if(n==0)return null;
        for(var k:DESCENDING)if(n>=k.base)return k.lookup.apply(n-k.base);
        return null;
    }
    static @Nullable Procession read(ValueInput input,Archetype job){
        for(var k:DESCENDING){
            int id=input.getIntOr(k.key,0);
            if(id<=0)continue;
            var actor=k.saved.read(id,job);
            if(actor!=null)return actor;
        }
        return null;
    }
}
