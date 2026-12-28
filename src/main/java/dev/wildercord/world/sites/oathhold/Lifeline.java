package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.compat.McEntities;
import dev.wildercord.pet.RuskHound;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;
import static java.lang.Math.*;

/** A real hook and the current tide determine which of the three cork
 * belts the angler can pull in. The rod always runs its usual logic.
 * Cast a lifeline in the field by crouching on the return stroke. */
public final class Lifeline {
    private Lifeline(){}
    public static final BlockPos BOX=new BlockPos(924,2,165);
    private static final int ROD=8,REST=1800;
    // "lifeline_rest" belongs to the older spell and stores a deadline.
    // The fishing rod records a past game tick, in its own save slot.
    static final String RESCUE_TIME="oathhold_last_rescue";
    private static final String[] PLACES={"Kitchen","Watch","Carpentry"};
    private static final class Data {
        static final AttachmentType<Integer> TALLY=AttachmentRegistry.create(Wildercord.id("three_throws"),
            b->b.persistent(Codec.intRange(0,15)).copyOnDeath()
              .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> LAST=AttachmentRegistry.create(Wildercord.id(RESCUE_TIME),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Long> HAUL=AttachmentRegistry.create(Wildercord.id("last_throw"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Catch> HOOK=AttachmentRegistry.create(Wildercord.id("cork_hook"),b->{});
        static void init(){}
    }
    private record Catch(int id,int station,long when){}
    public static int record(Player p){return p.getAttachedOrElse(Data.TALLY,0);}
    public static long lastRescue(Player p){return p.getAttachedOrElse(Data.LAST,-1L);}
    public static long haul(Player p){return p.getAttachedOrElse(Data.HAUL,-512L);}
    public static boolean qualified(int bits){return (bits&7)==7;}
    public static int station(int i){return 153+18*i;}
    static int caught(int bits,int i){return i>=0 && i<3?bits|(1<<i):bits;}
    static int next(int bits){for(int i=0;i<3;i++)if((bits&(1<<i))==0)return i;return -1;}
    static int waitFor(long now,long last){return last<0 || now<last?0:(int)max(0,REST-(now-last));}
    public static Vec3 cork(int i,double tick){
        double a=(tick+74*i)*2*PI/(252+i*33);
        return new Vec3(912.45+.526*cos(a),.051+.135*sin(3*a),
            station(i)+.5+1.437*sin(a));
    }
    /** The rim and a little splash room. Sixteen ticks of grace keep
     * a correct cast valid as the belt drifts under the moving float. */
    public static int inside(Vec3 angler,Vec3 hook,double tick){
        if(angler.x<919.9 || angler.x>=925.6 || angler.y<1.93 || angler.y>3.7 ||
            hook.y< -1.4 || hook.y>.684)return -1;
        for(int i=0;i<3;i++){
            if(abs(angler.z-station(i)-.5)>3.53)continue;
            Vec3 target=cork(i,tick);
            if(hypot(target.x-hook.x,target.z-hook.z)<=2.86)return i;
        }
        return -1;
    }
    static boolean present(ServerPlayer p,BlockPos city){
        var at=city.offset(BOX);
        var level=p.level();
        return level.hasChunkAt(at) && level.getBlockState(at).is(Blocks.GLAZED_TERRACOTTA.orange()) &&
            level.getBlockState(at.below()).is(Blocks.GOLD_BLOCK) &&
            level.getBlockState(at.offset(1,-1,0)).is(Blocks.SEA_LANTERN);
    }
    static InteractionResult box(ServerPlayer p,BlockPos at){
        if(!valid(p) || !p.getMainHandItem().isEmpty() || !at.closerToCenterThan(p.position(),6))
            return InteractionResult.PASS;
        var h=WingForge.city(p);
        if(h==null || !h.offset(BOX).equals(at) || !present(p,h))return InteractionResult.PASS;
        int n=record(p);
        if((n&ROD)==0){
            p.setAttached(Data.TALLY,n|ROD);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.FISHING_ROD));
            say(p,"Wren gives you a rod. ‘Mind how you swing that. The last one cost me a hat.’");
        }
        guide(p);
        return InteractionResult.SUCCESS_SERVER;
    }
    public static int guide(ServerPlayer p){
        int n=record(p),i=next(n);
        if(i<0){
            int ticks=waitFor(p.level().getGameTime(),lastRescue(p));
            say(p,"Lifeline   ·   Cast into water and crouch as you reel. Swimmers near the hook get air. "+
                (ticks==0?"Ready.":"Ready in "+((ticks+19)/20)+" seconds."));
        }else{
            var h=WingForge.city(p);
            if((n&ROD)==0){
                say(p,"Kingfisher House   ·   Walk east along the south quay to the orange arch by the sea gate.");
                say(p,"Use an empty hand on the orange tile to borrow a rod."+(h==null?"":"   ·   "+h.offset(BOX).toShortString()));
            }
            say(p,"By a Sleeve   ·   "+Integer.bitCount(n&7)+"/3   ·   "+PLACES[i]+" pier"+
                (h==null?"":"   ·   "+h.offset(921,2,station(i)).toShortString()));
            say(p,"Cast west from the gold stripe into the floating ring. Reel when the rim shines. Any rod will do.");
        }
        return 1;
    }

    private static boolean wet(ServerPlayer p,FishingHook hook){
        if(hook==null || !hook.isAlive() || hook.getPlayerOwner()!=p || hook.level()!=p.level() ||
                hook.distanceToSqr(p)>32*32 || hook.getHookedIn()!=null)return false;
        var pos=hook.blockPosition();
        return p.level().hasChunkAt(pos) && (p.level().getFluidState(pos).is(FluidTags.WATER) ||
                hook.getY()<pos.getY()+.48 && p.level().getFluidState(pos.below()).is(FluidTags.WATER));
    }
    private static int active(ServerPlayer p,FishingHook hook,long now){
        var h=WingForge.city(p);
        if(h==null)return -1;
        Vec3 home=Vec3.atLowerCornerOf(h);
        var pos=p.position().subtract(home);
        if(pos.x<919.9 || pos.x>=925.6 || pos.z<149 || pos.z>=194 || !present(p,h))return -1;
        int ring=inside(pos,hook.position().subtract(home),now);
        if(ring>=0)return ring;
        var last=p.getAttached(Data.HOOK);
        if(last==null || last.id!=hook.getId() || now<last.when || now-last.when>16 ||
            abs(pos.z-station(last.station)-.5)>3.53 ||
            hook.position().subtract(home).distanceToSqr(cork(last.station,now))>21)return -1;
        return last.station;
    }
    private static void mark(ServerPlayer p,FishingHook hook,long now){
        if(!wet(p,hook) || !valid(p))return;
        var town=WingForge.city(p);
        if(town==null)return;
        var at=Vec3.atLowerCornerOf(town);
        int ring=inside(p.position().subtract(at),hook.position().subtract(at),now);
        if(ring<0 || !present(p,town))return;
        var last=p.getAttached(Data.HOOK);
        if(last==null || last.id!=hook.getId() || last.station!=ring || now-last.when>16){
            p.level().playSound(null,hook.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.81F,1.23F);
        }
        if(now%10==0)p.sendOverlayMessage(Component.literal(PLACES[ring]+"   ·   Reel in!"));
        p.setAttached(Data.HOOK,new Catch(hook.getId(),ring,now));
    }
    private static void pull(ServerPlayer p,FishingHook hook,int ring,long now){
        p.removeAttached(Data.HOOK);
        int before=record(p),n=caught(before,ring);
        if(before==n){
            say(p,"You've got that one. Try the "+PLACES[next(n)]+" pier.");
            return;
        }
        p.setAttached(Data.TALLY,n);
        p.setAttached(Data.HAUL,now*4+ring);
        p.level().sendParticles(ParticleTypes.SPLASH,hook.getX(),hook.getY(),hook.getZ(),29,.56,.13,.56,.081);
        p.level().playSound(null,p.blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.73F,.649F+ring*.295F);
        say(p,switch(ring){
            case 0->"A soup spoon is tucked under the cork. ‘I promised I'd give it back if I ever saw her again.’";
            case 1->"On the cord, a button made of shell. You can still see the red thread in the holes.";
            default->"Under four coats of paint, two little teeth marks. ‘She had both hands on the man in the water.’";
        });
        if(qualified(n)){
            p.giveExperiencePoints(160);
            say(p,"By a Sleeve   ·   160 XP   ·   The crew have taught you the Lifeline.");
            say(p,"Cast a rod into water, then crouch and reel to share your breath with swimmers near the hook.");
            say(p,SoundingBook.free(SoundingBook.log(p))?
                "Linn shows you the gap between her teeth. ‘Aye. That's my spoon.’ Your line gives 45 seconds of air.":
                "Who was wearing red? Ask the divers either side of the middle pier.");
        }
        guide(p);
    }
    static int seconds(boolean both){return both?45:25;}
    private static boolean swimmer(LivingEntity e){
        return e.isAlive() && !e.isSpectator() && e.isInWater() && (e instanceof Player ||
            e instanceof SectMember || e instanceof RuskHound || e instanceof TamableAnimal pet && pet.isTame());
    }
    private static void share(ServerPlayer p,FishingHook hook,long now){
        var level=p.level();
        int left=waitFor(now,lastRescue(p));
        if(left>0){
            p.sendOverlayMessage(Component.literal("Lifeline   ·   "+((left+19)/20)+" seconds"));
            return;
        }
        var at=hook.position();
        boolean both=SoundingBook.free(SoundingBook.log(p));
        var group=level.getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(8),
            a->swimmer(a) && a.distanceToSqr(at)<=64);
        if(group.isEmpty()){
            p.sendOverlayMessage(Component.literal("Lifeline   ·   Cast within eight blocks of a swimmer."));
            return;
        }
        int ticks=20*seconds(both);
        for(var a:group){
            a.setAirSupply(a.getMaxAirSupply());
            a.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,ticks,0,false,true,true));
            var eye=a.getEyePosition();
            for(int i=0;i<24;i++){
                var w=at.lerp(eye,i/23.);
                level.sendParticles(ParticleTypes.BUBBLE,w.x,w.y,w.z,2,.085,.085,.085,.013);
            }
        }
        p.setAttached(Data.LAST,now);
        level.playSound(null,hook.blockPosition(),SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE,SoundSource.PLAYERS,.71F,1.047F);
        p.sendOverlayMessage(Component.literal("Lifeline   ·   "+group.size()+(group.size()==1?" swimmer":" swimmers")+
            "   ·   "+seconds(both)+" seconds of air"));
    }

    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                if(p.fishing==null){
                    if(p.getAttached(Data.HOOK)!=null)p.removeAttached(Data.HOOK);
                    continue;
                }
                if(!qualified(record(p)))mark(p,p.fishing,p.level().getGameTime());
            }
        });
        UseItemCallback.EVENT.register((player,world,hand)->{
            if(!(player instanceof ServerPlayer p) || !p.getItemInHand(hand).is(Items.FISHING_ROD) ||
                !valid(p) || !wet(p,p.fishing))return InteractionResult.PASS;
            long now=world.getGameTime();
            if(qualified(record(p))){
                if(p.isShiftKeyDown())share(p,p.fishing,now);
            }else{
                int ring=active(p,p.fishing,now);
                if(ring>=0)pull(p,p.fishing,ring,now);
            }
            return InteractionResult.PASS;
        });
    }
}
