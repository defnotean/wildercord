package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.world.ferryman.FerrymanContent;
import dev.wildercord.world.sites.water.LastCrossingPiece;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.BellMould.LILY;
import static dev.wildercord.world.sites.oathhold.Outfit.WAKE;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Passage for the long route to the Reedlands. Only a verified Lily
 * bearing can supply the start. Land on dry boards, away from the
 * bell. Do not spend the return until the passenger is safely home. */
public final class ReedPassage {
    private ReedPassage(){}
    static final int WAIT=84;
    record Ticket(BlockPos home,BlockPos quay,BlockPos bell){
        static final Codec<Ticket> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("home").forGetter(Ticket::home),
            BlockPos.CODEC.fieldOf("quay").forGetter(Ticket::quay),
            BlockPos.CODEC.fieldOf("bell").forGetter(Ticket::bell)).apply(i,Ticket::new));
    }
    private record Offer(BlockPos city,BlockPos start,long time){}
    private record Trip(Ticket ticket,boolean back,Vec3 from,BlockPos bell,long since){
        BlockPos goal(){return back?ticket.home.offset(WAKE.x,1,34):ticket.quay;}
    }
    private static final class Data {
        static final AttachmentType<Ticket> BACK=AttachmentRegistry.create(Wildercord.id("reed_quay"),
            b->b.persistent(Ticket.CODEC).copyOnDeath());
        static final AttachmentType<Offer> OFFER=AttachmentRegistry.create(Wildercord.id("reed_offer"),b->{});
        static final AttachmentType<Trip> OUT=AttachmentRegistry.create(Wildercord.id("reed_passage"),b->{});
        static final AttachmentType<Long> LAUNCH=AttachmentRegistry.create(Wildercord.id("reed_sail"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<CompletableFuture<ChunkResult<ChunkAccess>>> PIER=
            AttachmentRegistry.create(Wildercord.id("reed_pier"),b->{});
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var route=p.getAttached(Data.OUT);
                if(route!=null)cross(p,route);
            }
        });
    }
    public static long launched(Player p){return p.getAttachedOrElse(Data.LAUNCH,-10000L);}
    public static boolean sailing(ServerPlayer p){return p.hasAttached(Data.OUT);}
    public static BlockPos quay(ServerPlayer p){
        var ticket=p.getAttached(Data.BACK);
        return ticket==null?null:ticket.quay;
    }
    private static boolean ready(ServerPlayer p){
        int hurt=max(p.getLastHurtMobTimestamp(),p.getLastHurtByMobTimestamp());
        return SeventhPane.valid(p) && WatchCall.eligible(p) && !p.isPassenger() && !p.isVehicle() &&
            p.onGround() && !p.isInWater() && !p.isOnFire() && !p.isFallFlying() &&
            p.hurtTime<=0 && (hurt<=0 || p.tickCount-hurt>=180) && !FifthBell.waiting(p) &&
            !LetterRun.flying(p) && !GlassHome.travelling(p);
    }
    private static boolean charter(ServerPlayer p){
        return MusterBook.knots(MusterBook.read(p),WAKE)>0 && LILY.started(FifthBell.score(p));
    }
    private static boolean atDesk(ServerPlayer p,BlockPos city){
        var here=city.offset(WAKE.desk());
        return here.closerToCenterThan(p.position(),5.4) && city.equals(WingForge.city(p)) &&
            p.level().getBlockState(here).is(CHISELED_COPPER.waxed().unaffected());
    }
    static void status(ServerPlayer p){
        var pos=quay(p);
        if(pos!=null)say(p,"Your boat waits at the Last Crossing   ·   "+pos.toShortString()+
            "   ·   /adventurer crews return on the deck.");
    }
    static void board(ServerPlayer p,BlockPos city){
        if(sailing(p) || !atDesk(p,city))return;
        if(!charter(p)){
            say(p,"The pilot needs a wax impression from the Lily under the southeast palace stair.   /adventurer bells lily");
            return;
        }
        var l=p.level();
        var old=p.getAttached(Data.BACK);
        if(old!=null && !old.home.equals(city)){
            status(p);
            say(p,"Your booked boat sails from "+old.home.offset(WAKE.desk()).toShortString()+".");
            return;
        }
        var at=old==null?FindTheBell.crossing(p):old.quay;
        if(at==null){
            if(LILY.active(FifthBell.score(p)) || LILY.proof.earned(dev.wildercord.lore.Postbag.record(p)))
                say(p,"You already have the Ferryman's sound.   /adventurer bells lily");
            else say(p,"Show the pilot a fresh bearing first.   /adventurer bells lily");
            return;
        }
        long now=l.getGameTime();
        var offer=p.getAttached(Data.OFFER);
        if(offer==null || !offer.city.equals(city) || !offer.start.equals(at) || now<offer.time || now-offer.time>220){
            p.setAttached(Data.OFFER,new Offer(city,at,now));
            say(p,"Senna   ·   Last Crossing, "+at.getX()+", "+at.getZ()+". Touch the copper again within eleven seconds to sail. I'll wait to bring you back.");
            return;
        }
        p.removeAttached(Data.OFFER);
        if(!ready(p)){rest(p);return;}
        if(old!=null){begin(p,new Trip(old,false,p.position(),null,now));return;}
        var ticket=landing(l,city,at);
        if(ticket==null){
            say(p,"That bell no longer has a landing. Take a fresh bearing from another shore.");
            return;
        }
        begin(p,new Trip(ticket, false,p.position(),at,now));
    }
    private static Ticket landing(ServerLevel l,BlockPos city,BlockPos at){
        if(!l.getWorldBorder().isWithinBounds(at))return null;
        var key=ResourceKey.create(Registries.STRUCTURE,Wildercord.id(LILY.lair));
        var entry=l.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(key).orElse(null);
        if(entry==null)return null;
        var c=l.getChunk(at.getX()>>4,at.getZ()>>4,ChunkStatus.STRUCTURE_STARTS,true);
        var start=c==null?null:c.getStartForStructure(entry.value());
        if(start==null || !start.isValid())return null;
        for(var part:start.getPieces())if(part instanceof LastCrossingPiece basin){
            var pier=basin.localPosition(17,LastCrossingPiece.DECK+1,9);
            if(l.getWorldBorder().isWithinBounds(pier))return new Ticket(city,pier,basin.bellPosition());
        }
        return null;
    }
    private static void rest(ServerPlayer p){
        say(p,"Stand on dry boards, clear of combat and the watch, for nine seconds before you sail.");
    }
    static int returnTrip(ServerPlayer p){
        var ticket=p.getAttached(Data.BACK);
        if(ticket==null){say(p,"No boat is waiting for you. Ask Reedwake behind the guild.");return 0;}
        if(sailing(p))return 0;
        if(!ready(p)){rest(p);return 0;}
        if(!near(p,ticket)){status(p);return 0;}
        begin(p,new Trip(ticket,true,p.position(),null,p.level().getGameTime()));
        return 1;
    }
    private static boolean near(ServerPlayer p,Ticket q){
        var pos=q.quay;
        return abs(p.getY()-pos.getY())<4 && pos.closerToCenterThan(p.position(),32);
    }
    private static void begin(ServerPlayer p,Trip trip){
        p.setAttached(Data.OUT,trip);
        p.setAttached(Data.LAUNCH,trip.since);
        say(p,"Hold still for the crossing. Move to cancel.   /adventurer bells clear");
        p.level().playSound(null,p.blockPosition(),SoundEvents.BOAT_PADDLE_WATER,SoundSource.PLAYERS,.8F,.67F);
    }
    static void cancel(ServerPlayer p){
        p.removeAttached(Data.OFFER);
        p.removeAttached(Data.OUT);
        p.removeAttached(Data.LAUNCH);
        p.removeAttached(Data.PIER);
    }
    private static void refuse(ServerPlayer p,String reason){
        cancel(p);
        if(p.isAlive())say(p,reason);
    }
    private static boolean open(ServerPlayer p,BlockPos pos,boolean back){
        var l=p.level();
        if(!l.getWorldBorder().isWithinBounds(pos) || !l.hasChunkAt(pos))return false;
        var tile=l.getBlockState(pos.below());
        var v=Vec3.atBottomCenterOf(pos);
        boolean floor=back?tile.is(CHISELED_COPPER.waxed().unaffected()) || tile.is(CHISELED_TUFF_BRICKS) ||
            tile.is(STONE_BRICKS):tile.is(SPRUCE_PLANKS);
        return floor && l.getBlockState(pos).isAir() && l.getBlockState(pos.above()).isAir() &&
            l.noCollision(p,p.getBoundingBox().move(v.subtract(p.position())));
    }
    private static BlockPos berth(ServerPlayer p,BlockPos centre,boolean back){
        // Nine inlaid squares on the city side, three boards across on
        // the pier. Stay within the ticketed chunk even on a boundary.
        for(int i=0;i<9;i++){
            int x=switch(i){case 1,5,6->1;case 2,7,8->-1;default->0;};
            int z=switch(i){case 3,5,7->1;case 4,6,8->-1;default->0;};
            var q=centre.offset(x,0,z);
            if((q.getX()>>4)!=(centre.getX()>>4) || (q.getZ()>>4)!=(centre.getZ()>>4))continue;
            if(open(p,q,back))return q;
        }
        return null;
    }
    private static void cross(ServerPlayer p,Trip trip){
        var l=p.level();
        long age=l.getGameTime()-trip.since;
        var ticket=trip.ticket;
        if(age<0 || age>WAIT+600 || !ready(p) || p.position().distanceToSqr(trip.from)>.36 ||
                (trip.back?!ticket.equals(p.getAttached(Data.BACK)) || !near(p,ticket):
                    !charter(p) || !atDesk(p,ticket.home) || (trip.bell!=null && !trip.bell.equals(FindTheBell.crossing(p))))){
            refuse(p,"The boat is back at the ropes. Your place is still yours.");return;
        }
        if(age%16==0){
            p.sendOverlayMessage(Component.literal((trip.back?"Muster Yard":"The Last Crossing")+"   ·   "+
                (age<WAIT?((WAIT-age+19)/20)+"s":"Coming alongside")));
            l.playSound(null,p.blockPosition(),age%32==0?SoundEvents.BOAT_PADDLE_WATER:SoundEvents.FISHING_BOBBER_SPLASH,
                SoundSource.PLAYERS,.24F,.84F);
        }
        if(age%2==0){
            double a=age*.092;
            l.sendParticles(ParticleTypes.SPLASH,p.getX()+1.082*cos(a),p.getY()+.32,p.getZ()+1.082*sin(a),
                5,.257,.116,.216,.018);
        }
        if(age<WAIT)return;
        var goal=trip.goal();
        if(!l.getWorldBorder().isWithinBounds(goal)){refuse(p,"The far shore lies beyond the border.");return;}
        // Postpone all destination chunk work until the player has
        // actually boarded. The future only runs loading, never gameplay.
        var channel=p.getAttached(Data.PIER);
        if(channel==null){
            var pos=ChunkPos.containing(goal);
            p.setAttached(Data.PIER,l.getChunkSource().getChunkFuture(pos.x(),pos.z(),ChunkStatus.FULL,true));
            return;
        }
        if(!channel.isDone())return;
        if(channel.isCompletedExceptionally() || !channel.getNow(null).isSuccess()){
            refuse(p,"The landing is out of reach. Try again when the mist clears.");return;
        }
        var home=OathholdLaw.chart(l,trip.back?goal:ticket.home).orElse(null);
        var pad=berth(p,goal,trip.back);
        if(home==null || home.originX()!=ticket.home.getX() || home.originZ()!=ticket.home.getZ() ||
                home.baseY()!=ticket.home.getY() || pad==null){
            refuse(p,"Someone or something is in the landing place. Clear it and try again.");return;
        }
        Vec3 spot=Vec3.atBottomCenterOf(pad);
        float yaw=0;
        if(!trip.back){
            var at=ticket.bell;
            if(!l.hasChunkAt(at) || !l.getBlockState(at).is(FerrymanContent.BELL)){
                refuse(p,"The Crossing Bell has gone. The crew won't risk the landing.");return;
            }
            yaw=(float)toDegrees(atan2(pad.getX()-at.getX(),at.getZ()-pad.getZ()));
        }
        if(!p.teleportTo(l,spot.x,spot.y,spot.z,Set.of(),yaw,0,false)){
            refuse(p,"The crew has called off the crossing.");return;
        }
        cancel(p);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        l.sendParticles(ParticleTypes.END_ROD,spot.x,spot.y+.56,spot.z,26,.582,.33,.446,.047);
        if(trip.back){
            p.removeAttached(Data.BACK);
            say(p,"Senna   ·   There's your blue roof. Take care on the steps.");
            if(LILY.ready(FifthBell.score(p),dev.wildercord.lore.Postbag.record(p)))FindTheBell.guide(p,LILY,true);
        }else{
            p.setAttached(Data.BACK,ticket);
            say(p,"Senna   ·   Ring the bell ahead when you're ready. I'll keep a place for you.");
            status(p);
        }
    }
}
