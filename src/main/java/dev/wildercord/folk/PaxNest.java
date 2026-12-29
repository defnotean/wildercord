package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.duel.Duels;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.Quilt;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.PaxLedger.Kind;
import static dev.wildercord.folk.PaxSteps.*;

/** An embroidered boot comes to life on the host's quilt. Only
 * the stage and cue are public. No added entity, timer or chunk. */
public final class PaxNest {
    private PaxNest(){}
    public record Frame(long start,BlockPos stage,int cloth,int caller,long feed){}
    private static final class Data {
        static final AttachmentType<Frame> PLAY=AttachmentRegistry.create(Wildercord.id("pax_hearth"),
            b->b.syncWith(StreamCodec.composite(ByteBufCodecs.VAR_LONG,Frame::start,BlockPos.STREAM_CODEC,Frame::stage,
                ByteBufCodecs.VAR_INT,Frame::cloth,ByteBufCodecs.VAR_INT,Frame::caller,ByteBufCodecs.VAR_LONG,Frame::feed,
                Frame::new),AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){
        Data.init();
        UseBlockCallback.EVENT.register((who,level,hand,hit)->{
            if(hand!=InteractionHand.MAIN_HAND || !who.isSecondaryUseActive() || who.isSpectator()
                    || !who.getMainHandItem().is(Items.WHEAT_SEEDS))return InteractionResult.PASS;
            var cloth=QuiltFire.at(who);
            var act=frame(who);
            if(cloth==null || act==null || cloth.start()!=act.start() || cloth.hearth().dimension()!=level.dimension()
                    || !cloth.hearth().pos().equals(hit.getBlockPos()))return InteractionResult.PASS;
            if(who instanceof ServerPlayer p)feed(p,cloth,act,hit);
            return InteractionResult.SUCCESS;
        });
    }
    public static @Nullable Frame frame(Player player){return player.getAttached(Data.PLAY);}
    public static void douse(ServerPlayer p){if(p.hasAttached(Data.PLAY))p.removeAttached(Data.PLAY);}

    /** Prefer a free square behind one of the wings. Keep the
     * path from visitor to fire open. Never draw above water or a wall. */
    private static @Nullable BlockPos stand(ServerPlayer p,QuiltFire.Spread spread){
        var facing=switch(spread.side()){
            case 1 -> Direction.EAST;
            case 2 -> Direction.NORTH;
            case 3 -> Direction.WEST;
            default -> Direction.SOUTH;
        };
        for(int forward:new int[]{0,-1,1})for(int side:new int[]{1,-1,2,-2}){
            var at=spread.hearth().pos().relative(facing,forward).relative(facing.getClockWise(),side);
            if(!at.closerToCenterThan(p.position(),6) || at.closerToCenterThan(p.position(),.81)
                || !QuiltFire.floor(p.level(),at) || p.level().isRainingAt(at))continue;
            var ray=p.level().clip(new ClipContext(p.getEyePosition(),Vec3.atCenterOf(at),
                ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            if(ray.getType()==HitResult.Type.MISS)return at;
        }
        return null;
    }
    static Kind caller(int mask,long seed){
        int index=Math.floorMod(seed,Integer.bitCount(mask));
        for(var k:Kind.values())if((mask&k.bit)!=0 && index--==0)return k;
        throw new IllegalArgumentException("no occupied rooms");
    }
    public static void light(ServerPlayer p,QuiltFire.Spread fire){
        if(!fire.cloth().done(Keepsake.BOOT) || !earned(p))return;
        var ledger=read(p);
        if(ledger.mask()==0)return;
        var stage=stand(p,fire);
        if(stage==null)return;
        int bits=ledger.mask() | (ledger.quiet()<<4) | (ledger.silver()<<8);
        var visitor=caller(ledger.mask(),RoadTale.day(p));
        p.setAttached(Data.PLAY,new Frame(fire.start(),stage,bits,visitor.bit,-1));
        p.sendSystemMessage(line("fire."+visitor.id()));
    }
    static boolean shoes(ItemStack item){
        var suit=item.get(DataComponents.EQUIPPABLE);
        return item.getCount()==1 && suit!=null && suit.slot()==EquipmentSlot.FEET && item.isDamageableItem();
    }
    private static void feed(ServerPlayer p,QuiltFire.Spread spread,Frame act,BlockHitResult hit){
        long now=p.level().getGameTime();
        var hearth=hit.getBlockPos();
        var hand=p.getMainHandItem();
        if(!spread.active(now) || act!=frame(p) || spread!=QuiltFire.at(p)
            || !earned(p) || !Quilt.read(p).done(Keepsake.BOOT) || !Knock.peaceful(p)
            || Duels.inDuel(p) || Duels.hurtRecently(p) || !p.isSecondaryUseActive()
            || !hand.is(Items.WHEAT_SEEDS) || !NumberNineCompass.reachable(p,hit)
            || !CampfireBlock.isLitCampfire(p.level().getBlockState(hearth))
            || !QuiltFire.floor(p.level(),act.stage()))return;
        if(act.feed()>=0){p.sendOverlayMessage(line("once"));return;}
        if(now-spread.start()<48){p.sendOverlayMessage(line("early"));return;}
        if(now-spread.start()>QuiltFire.ROLL-120){p.sendOverlayMessage(line("late"));return;}
        if(!hand.getComponentsPatch().isEmpty()){p.sendOverlayMessage(line("plain"));return;}
        var boots=p.getOffhandItem();
        var history=read(p);
        var day=RoadTale.day(p);
        int repair=0;
        if(!boots.isEmpty()){
            if(!shoes(boots) || !boots.isDamaged()){p.sendOverlayMessage(line("shoe"));return;}
            if(!history.ready(day,now)){p.sendOverlayMessage(line("dawn"));return;}
            repair=history.repair(boots.getMaxDamage(),boots.getDamageValue());
            if(repair<=0)return;
        }
        if((history.mask()&act.caller())==0)return;
        var kind=caller(act.caller(),0);
        var next=history.share(spread.start(),hearth,kind,repair,day,now);
        if(next==history)return;
        save(p,next);
        p.setAttached(Data.PLAY,new Frame(act.start(),act.stage(),act.cloth(),act.caller(),now));
        hand.shrink(1);
        if(repair!=0)boots.setDamageValue(boots.getDamageValue()-repair);
        p.inventoryMenu.broadcastChanges();
        p.level().playSound(null,act.stage(),SoundEvents.WOOL_PLACE,SoundSource.PLAYERS,.44F,1.29F);
        p.sendOverlayMessage(line(repair==0?"crumb":"pair",repair));
    }
}
