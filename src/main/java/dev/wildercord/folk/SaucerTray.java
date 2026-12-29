package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.duel.Duels;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.SaucerBook.*;
import static dev.wildercord.folk.SaucerTable.*;

/** A temporary tray on the chosen block. No placement, display
 * entity or dropped prop. Only the visible cues go to observers. */
public final class SaucerTray {
    private SaucerTray(){}
    public record Frame(GlobalPos patch,long start,int pattern,int phase,long pulse,long end){
        public int kind(){return pattern&3;}
        public int side(){return pattern>>2&3;}
        public double lift(){return (pattern&128)!=0?1./16:0;}
        public boolean serving(){return (pattern&16)!=0;}
        public boolean second(){return (pattern&32)!=0;}
        public boolean pair(){return (pattern&64)!=0;}
        public boolean active(long tick){return tick>=start && tick-start<=SaucerGame.LIMIT+54 && (end<0 || tick-end<54);}
        Frame advance(int stage,long tick,boolean done){
            return new Frame(patch,start,pattern,stage,tick,done?tick:-1);
        }
    }
    private static final class Play {
        final Seat seat;
        final Visit start;
        final @Nullable SaucerHost guest;
        final SaucerGame game;
        final int bowls;
        final int slot;
        Vec3 last;
        Play(ServerPlayer p,Seat seat,Visit start,@Nullable SaucerHost guest){
            this.seat=seat;this.start=start;this.guest=guest;
            this.game=new SaucerGame(seat,now(p));
            this.bowls=p.getMainHandItem().getCount();
            this.slot=p.getInventory().getSelectedSlot();
            this.last=p.position();
        }
    }
    private static final class Data {
        static final AttachmentType<Frame> DRAW=AttachmentRegistry.create(Wildercord.id("tray_place"),
            b->b.syncWith(StreamCodec.composite(GlobalPos.STREAM_CODEC,Frame::patch,
                ByteBufCodecs.VAR_LONG,Frame::start,ByteBufCodecs.VAR_INT,Frame::pattern,
                ByteBufCodecs.VAR_INT,Frame::phase,ByteBufCodecs.VAR_LONG,Frame::pulse,
                ByteBufCodecs.VAR_LONG,Frame::end,Frame::new),AttachmentSyncPredicate.all()));
        static final AttachmentType<Play> HERE=AttachmentRegistry.create(Wildercord.id("tray_host"),b->{});
        static final AttachmentType<SaucerHost.Consent> CUE=AttachmentRegistry.create(Wildercord.id("tray_invite"),b->{});
        static final AttachmentType<Long> TIP=AttachmentRegistry.create(Wildercord.id("tray_tip"),b->{});
        static void init(){}
    }
    public static @Nullable Frame frame(Player host){return host.getAttached(Data.DRAW);}
    static boolean visiting(ServerPlayer p,UUID face){
        var play=p.getAttached(Data.HERE);
        return play!=null && play.guest!=null && play.guest.body().equals(face);
    }
    static boolean ask(ServerPlayer p,Mob m,Seat seat){
        if(p.hasAttached(Data.HERE))return false;
        p.setAttached(Data.CUE,new SaucerHost.Consent(m.getUUID(),seat,now(p)+1200));
        return true;
    }
    /** Odie's actual kotatsu stands in the centre of a seven-block
     * carpet. Centre on the wool itself and keep the tray off the floor. */
    public static double floor(Level level,BlockPos at){
        if(!level.hasChunkAt(at) || !level.getBlockState(at.above()).isAir())return -1;
        if(QuiltFire.floor(level,at))return 0;
        var base=at.below();
        var carpet=level.getBlockState(at);
        return carpet.getBlock() instanceof CarpetBlock && carpet.getFluidState().isEmpty()
                && level.getBlockState(base).isFaceSturdy(level,base,Direction.UP)?1./16:-1;
    }
    static void init(){
        Data.init();
        UseBlockCallback.EVENT.register((who,level,hand,hit)->{
            if(hand!=InteractionHand.MAIN_HAND || hit.getDirection()!=Direction.UP || !who.isSecondaryUseActive()
                    || who.isSpectator() || who.isCreative() || !who.getMainHandItem().is(Items.BOWL))return InteractionResult.PASS;
            var seat=Seat.forGift(Postbag.held(who.getOffhandItem()));
            if(seat==null || !seat.gift.earned(Postbag.record(who)))return InteractionResult.PASS;
            var base=hit.getBlockPos();
            if(!level.isLoaded(base) || level.getBlockState(base).hasBlockEntity()
                    || !(level.getBlockState(base).getBlock() instanceof CarpetBlock)
                    && !level.getBlockState(base).isFaceSturdy(level,base,Direction.UP))return InteractionResult.PASS;
            if(who instanceof ServerPlayer p && NumberNineCompass.reachable(p,hit))start(p,seat,hit);
            return InteractionResult.SUCCESS;
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var frame=frame(p);
                if(frame!=null)tick(p,frame);
            }
        });
    }
    private static boolean ready(ServerPlayer p,Seat seat,BlockPos at){
        if(!earned(p,seat) || !Knock.peaceful(p) || Duels.inDuel(p) || Duels.hurtRecently(p)
            || p.isPassenger() || p.isUsingItem() || p.containerMenu!=p.inventoryMenu || FolkTalk.inConversation(p)
            || p.isInWater() || !p.onGround() || p.isOnFire() || RoadCompany.booked(p)
            || Postbag.held(p.getOffhandItem())!=seat.gift || !SaucerPantry.plain(p.getMainHandItem(),Items.BOWL)
            || QuiltFire.at(p)!=null || floor(p.level(),at)<0 || p.level().isRainingAt(at)
            || !at.closerToCenterThan(p.position(),4.8) || Math.abs(at.getY()-p.getY())>1.12)return false;
        var hit=p.level().clip(new ClipContext(p.getEyePosition(),Vec3.atBottomCenterOf(at).add(0,.12,0),
            ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        return hit.getType()==HitResult.Type.MISS;
    }
    private static boolean hot(ServerPlayer p,BlockPos at){
        var level=p.level();
        for(var tile:BlockPos.betweenClosed(at.offset(-2,-1,-2),at.offset(2,0,2))){
            if(!level.isLoaded(tile) || !CampfireBlock.isLitCampfire(level.getBlockState(tile)))continue;
            var hit=level.clip(new ClipContext(Vec3.atBottomCenterOf(at).add(0,.2,0),
                Vec3.atCenterOf(tile),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            if(hit.getType()==HitResult.Type.MISS || tile.equals(hit.getBlockPos()))return true;
        }
        return false;
    }
    private static void suggest(ServerPlayer p,Play play){
        String cue=play.game.cue()==SaucerGame.Cue.PRESENT && play.guest==null?"sky":play.game.cue().id();
        p.sendOverlayMessage(words("cue."+cue,play.game.index()+1,play.game.length()));
    }
    private static void start(ServerPlayer p,Seat seat,BlockHitResult hit){
        if(frame(p)!=null || p.hasAttached(Data.HERE) || now(p)<p.getAttachedOrElse(Data.TIP,-1L))return;
        p.setAttached(Data.TIP,now(p)+24);
        var note=read(p).at(seat);
        var hitAt=hit.getBlockPos();
        var at=(p.level().getBlockState(hitAt).getBlock() instanceof CarpetBlock?hitAt:hitAt.above()).immutable();
        if(note==null || !earned(p,seat)){p.sendOverlayMessage(words(key(seat,"find")));return;}
        if(note.step()==Step.SEEN){p.sendOverlayMessage(words(key(seat,"home")));return;}
        if(!ready(p,seat,at)){p.sendOverlayMessage(words("space"));return;}
        int bowls=note.portions(p.getMainHandItem().getCount());
        var permit=p.getAttached(Data.CUE);
        var guest=note.taught()?null:SaucerHost.choose(p,seat,at,permit);
        if(note.taught()){
            if(!note.ready(day(p),now(p))){p.sendOverlayMessage(words("dawn"));return;}
            if(!hot(p,at)){p.sendOverlayMessage(words("heat"));return;}
        }else if(guest==null){p.sendOverlayMessage(words(key(seat,"witness")));return;}
        if(SaucerPantry.price(p,seat,note,bowls)==null){
            p.sendOverlayMessage(note.taught()?lesson(seat,note):
                words("material",SaucerPantry.fee(seat).getDefaultInstance().getHoverName()));
            return;
        }
        if(SaucerHost.crowded(p,at,guest) || !Knock.reserve(p,p,SaucerGame.LIMIT+5)){
            p.sendOverlayMessage(words("taken"));
            return;
        }
        var play=new Play(p,seat,note,guest);
        int pattern=seat.ordinal()|SaucerHost.facing(p,at)<<2|(note.taught()?16:0)|(note.second()?32:0)|(bowls==2?64:0)
            |(floor(p.level(),at)>0?128:0);
        p.setAttached(Data.HERE,play);
        if(guest!=null && guest.kind()==Guest.REHEARSAL && p.level().getEntity(guest.body()) instanceof Mob teacher)
            new SaucerTeacher(teacher,p).attend();
        p.setAttached(Data.DRAW,new Frame(GlobalPos.of(p.level().dimension(),at),now(p),pattern,0,now(p),-1));
        p.level().playSound(null,at,SoundEvents.WOOL_PLACE,SoundSource.PLAYERS,.45F,.87F);
        suggest(p,play);
    }
    private static void tick(ServerPlayer p,Frame frame){
        long tick=now(p);
        boolean visible=frame.active(tick) && frame.patch().dimension()==p.level().dimension();
        if(frame.end()>=0){
            if(!visible)p.removeAttached(Data.DRAW);
            return;
        }
        var play=p.getAttached(Data.HERE);
        var at=frame.patch().pos();
        if(play==null || !visible || floor(p.level(),at)!=frame.lift() || tick-frame.start()>SaucerGame.LIMIT || play.start!=read(p).at(play.seat)
                || !ready(p,play.seat,at) || !Knock.free(p,p) || p.getInventory().getSelectedSlot()!=play.slot
                || p.getMainHandItem().getCount()!=play.bowls){
            cancel(p);return;
        }
        var m=play.guest==null?null:play.guest.actor(p,play.seat,at,p.getAttached(Data.CUE));
        if(play.guest!=null && m==null || play.guest==null && (tick-frame.start())%8==0 && !hot(p,at)){
            cancel(p);return;
        }
        if(m!=null && play.guest.kind()==Guest.REHEARSAL){
            if((tick-frame.start())%84==83)new SaucerTeacher(m,p).attend();
            if(tick%9==0)m.getLookControl().setLookAt(at.getX()+.5,at.getY()+.16,at.getZ()+.5,22,18);
        }
        boolean steady=p.position().distanceToSqr(play.last)<.00024;
        play.last=p.position();
        var look=SaucerHost.look(p,at,frame.side(),m,steady);
        if(!play.game.step(tick,look)){
            if((tick-frame.start())%32==31)suggest(p,play);
            return;
        }
        if(!play.game.done()){
            p.setAttached(Data.DRAW,frame.advance(play.game.index(),tick,false));
            p.level().playSound(null,at,switch(play.seat){
                case YUKI->SoundEvents.DECORATED_POT_STEP;
                case ODIE->SoundEvents.WOOL_HIT;
                case FREYA->SoundEvents.BOOK_PAGE_TURN;
                case KURO->SoundEvents.LANTERN_HIT;
            },SoundSource.PLAYERS,.36F,.83F+play.game.index()*.09F);
            suggest(p,play);
            return;
        }
        if(!finish(p,frame,play,m))cancel(p);
    }
    private static void cancel(ServerPlayer p){
        var play=p.getAttached(Data.HERE);
        if(play!=null){
            SaucerTeacher.leave(p,play.guest);
            Knock.finish(p,p);
        }
        p.removeAttached(Data.HERE);
        p.removeAttached(Data.DRAW);
        p.sendOverlayMessage(words("stop"));
    }
    private static boolean finish(ServerPlayer p,Frame frame,Play play,@Nullable Mob m){
        var before=play.start;
        var who=play.guest;
        var seat=play.seat;
        var place=frame.patch().pos();
        int count=before.portions(play.bowls);
        if(who==null && !hot(p,place) || who!=null && m==null)return false;
        if(who!=null && who.kind()==Guest.REHEARSAL && (new SaucerTeacher(m,p).interrupted()
                || WayLife.inDanger(m,p.level())))return false;
        var next=who==null?before.cook(place,day(p),now(p),play.bowls):
            before.see(new Meeting(who.who(),who.kind(),place,day(p),p.level().isRaining()));
        if(next==before || SaucerHost.crowded(p,place,who))return false;
        var cost=SaucerPantry.price(p,seat,before,count);
        if(cost==null || !cost.commit(p))return false;
        save(p,seat,next);
        SaucerTeacher.leave(p,who);
        p.removeAttached(Data.HERE);
        p.setAttached(Data.DRAW,frame.advance(play.game.index(),now(p),true));
        Knock.finish(p,p);
        if(who!=null){
            p.removeAttached(Data.CUE);
            if(who.kind()==Guest.REHEARSAL)recall(m,p,LifeHistory.Event.TRAINED,key(seat,"rehearsal"));
            else{
                Life.remember(m,p,LifeHistory.Event.SHARED,"bedside."+seat.id());
                Life.remember(p,m,LifeHistory.Event.SHARED,"bedside."+seat.id());
            }
            p.sendSystemMessage(words(key(seat,who.kind()==Guest.REHEARSAL?"rehearsed":"watched")));
            p.sendOverlayMessage(words(key(seat,"home")));
        }else{
            SaucerPantry.give(p,SaucerPantry.dish(seat,before.second()),count);
            p.sendOverlayMessage(words("plated",count,SaucerPantry.name(seat,before.second())));
        }
        p.level().playSound(null,place,SoundEvents.DECORATED_POT_PLACE,SoundSource.PLAYERS,.43F,1.12F);
        return true;
    }
}
