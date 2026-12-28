package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.world.sites.masters.SectSilk;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.TwinWindows.*;
import static java.lang.Math.*;

/** A flight between the Asters' east court and the practice court
 * of a friend. The player supplies no coordinates. A return is a
 * receipt for an actual arrival. It survives leaving the school,
 * changing the address book, death, reload and a blocked homecoming. */
public final class CranePassage {
    private CranePassage(){}
    public static final int WAIT=105;
    record Seat(BlockPos city,CourtRoll.Host guest){
        static final Codec<Seat> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("city").forGetter(Seat::city),
            CourtRoll.Host.CODEC.fieldOf("friend").forGetter(Seat::guest)).apply(i,Seat::new));
        BlockPos east(){return city.offset(LIGHT).above();}
    }
    private record Trip(Seat seat,boolean back,Vec3 from,long since){
        BlockPos goal(){return back?seat.east():seat.guest.gate();}
    }
    private static final class Data {
        static final AttachmentType<Seat> HOME=AttachmentRegistry.create(Wildercord.id("crane_roost"),
            b->b.persistent(Seat.CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodec(Seat.CODEC),AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Trip> TRIP=AttachmentRegistry.create(Wildercord.id("crane_flight"),b->{});
        static final AttachmentType<Long> TIME=AttachmentRegistry.create(Wildercord.id("crane_takeoff"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<CompletableFuture<ChunkResult<ChunkAccess>>> COURT=
            AttachmentRegistry.create(Wildercord.id("crane_court"),b->{});
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var trip=p.getAttached(Data.TRIP);
                if(trip!=null)tick(p,trip);
            }
        });
    }
    public static boolean flying(ServerPlayer p){return p.hasAttached(Data.TRIP);}
    public static long start(Player p){return p.getAttachedOrElse(Data.TIME,-10000L);}
    public static CourtRoll.Host guest(Player p){
        var seat=p.getAttached(Data.HOME);
        return seat==null?null:seat.guest;
    }
    public static BlockPos school(Player p){
        var f=guest(p);
        if(f==null)return null;
        if(p.level().getEntity(f.who()) instanceof SectMember m && f.here(m) && m.isAlive()
                && f.gate().closerToCenterThan(m.position(),130))return m.blockPosition();
        return f.gate();
    }
    static BlockPos destination(ServerPlayer p,MarinerChart.Pin pin,BlockPos city){
        if(pin.stop()<0 && guest(p)!=null)return school(p);
        return city==null?null:city.offset(pin.place(StreetGuide.windows(p)).local());
    }
    private static boolean safe(ServerPlayer p){
        return ReedPassage.ready(p) && !ReedPassage.sailing(p) && !FeatherGame.active(p)
            && !p.getAbilities().flying && lit(score(p));
    }
    static boolean near(CourtRoll.Host f,Vec3 pos){
        return abs(f.gate().getY()-pos.y)<30 && f.gate().closerToCenterThan(pos,124);
    }
    private static boolean clear(ServerPlayer p){
        if(flying(p))return false;
        if(safe(p))return true;
        say(p,"Land somewhere dry and let the fighting die down first.");
        return false;
    }
    static void take(ServerPlayer p,BlockPos city){
        if(!clear(p))return;
        var friend=selected(p);
        if(friend==null){read(p);return;}
        var seat=new Seat(city,friend);
        if(!seat.east().closerToCenterThan(p.position(),5.4))return;
        var previous=p.getAttached(Data.HOME);
        if(previous!=null && !previous.city.equals(city)){
            say(p,"Your return goes to "+previous.east().toShortString()+". Take it first or use /adventurer cranes stay to give up that return.");
            return;
        }
        begin(p,new Trip(seat,false,p.position(),p.level().getGameTime()));
    }
    static int home(ServerPlayer p){
        var seat=p.getAttached(Data.HOME);
        if(seat==null){say(p,"No return yet. Crouch and touch the gold flecked stone at the east fountain outside High Bell.");return 0;}
        if(!near(seat.guest,p.position())){
            say(p,"Come back to "+address(seat.guest)+" to fly home.   "+seat.guest.gate().toShortString());
            return 0;
        }
        if(!clear(p))return 0;
        begin(p,new Trip(seat,true,p.position(),p.level().getGameTime()));
        return 1;
    }
    static int stay(ServerPlayer p,boolean confirm){
        if(flying(p)){cancel(p,"The crane folds its wings. You can try again.");return 1;}
        if(!p.hasAttached(Data.HOME))return 0;
        if(!confirm){
            say(p,"This gives up your return flight. Use /adventurer cranes stay confirm if you mean to stay.");
            return 0;
        }
        p.removeAttached(Data.HOME);
        say(p,"You have sent the crane home.");
        return 1;
    }

    private static void begin(ServerPlayer p,Trip trip){
        p.setAttached(Data.TRIP,trip);
        p.setAttached(Data.TIME,trip.since);
        say(p,"For "+(trip.back?"High Bell":address(trip.seat.guest))+". Stand still for takeoff. Move to cancel.");
        p.level().playSound(null,p.blockPosition(),SoundEvents.BOOK_PAGE_TURN,SoundSource.PLAYERS,.86F,.72F);
    }
    private static void cancel(ServerPlayer p,String reason){
        p.removeAttached(Data.TRIP);
        p.removeAttached(Data.TIME);
        p.removeAttached(Data.COURT);
        if(reason!=null && p.isAlive())say(p,reason);
    }
    private static boolean open(ServerPlayer p,BlockPos at,boolean city,SectSilk silk){
        var l=p.level();
        if(!l.getWorldBorder().isWithinBounds(at) || !l.hasChunkAt(at))return false;
        var b=l.getBlockState(at.below());
        if(city?!b.is(PaperPavilions.STAR) && !b.is(net.minecraft.world.level.block.Blocks.CHISELED_COPPER.waxed().unaffected()):
            !b.is(silk.flagstone()) && !b.is(silk.paint()) && !b.is(silk.light()))return false;
        if(!l.getBlockState(at).isAir() || !l.getBlockState(at.above()).isAir() || !l.getBlockState(at.above(2)).isAir())return false;
        var box=p.getBoundingBox().move(Vec3.atBottomCenterOf(at).subtract(p.position()));
        return l.noCollision(p,box) && l.getEntities(p,box.inflate(.15,0,.15),a->a.isAlive() && !a.isSpectator()).isEmpty();
    }
    private static BlockPos landing(ServerPlayer p,Trip t){
        var gate=t.goal();
        var silk=SectSilk.of(MastersRules.schoolId(t.seat.guest.school()));
        if(!p.level().hasChunkAt(gate))return null;
        if(t.back && !p.level().getBlockState(gate.below()).is(PaperPavilions.STAR))return null;
        // Only land on known paving in the already reserved chunk.
        for(int i=0;i<9;i++){
            int x=switch(i){case 1,5,6->1;case 2,7,8->-1;default->0;};
            int z=switch(i){case 3,5,7->1;case 4,6,8->-1;default->0;};
            var spot=gate.offset(x,0,z);
            if((spot.getX()>>4)!=(gate.getX()>>4) || (spot.getZ()>>4)!=(gate.getZ()>>4))continue;
            if(open(p,spot,t.back,silk))return spot;
        }
        return null;
    }
    private static void tick(ServerPlayer p,Trip t){
        var l=p.level();
        var h=t.seat;
        var from=t.from;
        long age=l.getGameTime()-t.since;
        if(age<0 || age>WAIT+600 || !safe(p) || p.position().distanceToSqr(from)>.36 ||
            (t.back?!h.equals(p.getAttached(Data.HOME)) || !near(h.guest,p.position()):
                !h.guest.equals(selected(p)) || !h.east().closerToCenterThan(p.position(),5.5)
                || !l.getBlockState(h.east().below()).is(PaperPavilions.STAR))){
            cancel(p,"The crane folded its wings. Your place is still yours.");return;
        }
        if(age%20==0)p.sendOverlayMessage(Component.literal((t.back?"High Bell":h.guest.name())+"   ·   "+
            (age<WAIT?((WAIT-age+19)/20)+"s":"Looking for a place to land")));
        if(age%3==0){
            double a=age*PI/29;
            l.sendParticles(ParticleTypes.END_ROD,from.x+cos(a),from.y+.52+age%36*.047,from.z+sin(a),1,.13,.128,.13,.017);
        }
        if(age<WAIT)return;
        var goal=t.goal();
        if(!l.getWorldBorder().isWithinBounds(goal)){cancel(p,"The far end is beyond the border.");return;}
        var work=p.getAttached(Data.COURT);
        if(work==null){
            var q=ChunkPos.containing(goal);
            p.setAttached(Data.COURT,l.getChunkSource().getChunkFuture(q.x(),q.z(),ChunkStatus.FULL,true));
            return;
        }
        if(!work.isDone())return;
        if(work.isCompletedExceptionally() || !work.getNow(null).isSuccess()){
            cancel(p,"The far end is out of reach. Try again later.");return;
        }
        var city=OathholdLaw.chart(l,h.east()).orElse(null);
        var pad=landing(p,t);
        if(city==null || city.originX()!=h.city.getX() || city.originZ()!=h.city.getZ() ||
                city.baseY()!=h.city.getY() || pad==null){
            cancel(p,"The crane can't land. Check the paving and leave room to stand.");return;
        }
        Vec3 spot=Vec3.atBottomCenterOf(pad);
        if(!p.teleportTo(l,spot.x,spot.y,spot.z,Set.of(),t.back?90:0,0,false)){
            cancel(p,"Your flight was called off.");return;
        }
        cancel(p,null);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        l.playSound(null,pad,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.9F,1.261F);
        l.sendParticles(ParticleTypes.CHERRY_LEAVES,spot.x,spot.y+1.465,spot.z,24,.72,.906,.72,.064);
        if(t.back){
            p.removeAttached(Data.HOME);
            say(p,"Bryn   ·   There. Both windows again.");
        }else{
            p.setAttached(Data.HOME,h);
            read(p);
        }
    }
}
