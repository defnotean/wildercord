package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.compat.McEntities;
import java.util.Comparator;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.RedRam.*;
import static net.minecraft.world.InteractionResult.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Four rows of four. One shared oven can have several visitors. The
 * server checks the counter, the lift and each handoff independently.
 * Low three bits are the recipe, then four deliveries and four choices.
 * Bits 11 and 12 remember the lesson and the last oven used. */
public final class HotRolls {
    private HotRolls(){}
    private static final int RETURN=1<<11;
    private static final class Data {
        static final AttachmentType<Integer> TRAY=AttachmentRegistry.create(Wildercord.id("red_ram"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> TABLE=AttachmentRegistry.create(Wildercord.id("break_bread"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static void load(){}
    }
    static void init(){Data.load();}
    public static int tray(Player p){return p.getAttachedOrElse(Data.TRAY,0);}
    public static int stage(int n){return n&7;}
    public static int eaten(int n){return Integer.bitCount(n>>>3&15)*4;}
    public static boolean served(int n,int i){return i>=0 && i<4 && (n&8<<i)!=0;}
    public static boolean paid(int n){return stage(n)==4 && eaten(n)==16;}
    public static boolean taught(int n){return paid(n) && (n&RETURN)!=0;}
    public static int chosen(int n,int i){return served(n,i)?9+i*2+(n>>>(7+i)&1):0;}
    public static BlockPos pad(int side,int i){return new BlockPos(X+side*20-3+i*2,Y+1,Z+3);}
    public static boolean ready(int step,long t){
        return step==0 || Math.floorMod(t+step*31,72)<32;
    }
    static int cook(int n,int pad,long now){
        if(pad<0 || pad>=4 || stage(n)!=pad || !ready(pad,now))return n;
        return n+1;
    }
    static int serve(int n,RamHand hand){
        int i=hand.order();
        if(i<0 || stage(n)!=4 || served(n,i))return n;
        return n|(8<<i)|((hand.id()+1&1)<<(7+i));
    }
    static int settle(int n,RamHand hand){
        return hand.id()==5 && paid(n)?n|RETURN:n;
    }
    static String hint(int n){
        if(taught(n))return "Crouch and use plain bread on a lit campfire. A loaf serves four, including you, nearby crouching friends and disciples who know you.";
        if(paid(n))return "Find Perrin in red by the rail under the ram. He's waiting to hear where the rolls went.";
        return switch(stage(n)){
            case 0->"Touch the blue tile at either oven with an empty hand. Watch the dough rise on the next tile.";
            case 1->"Press the dough on white when the light turns gold.";
            case 2->"Fold it on red at the next gold flash.";
            case 3->"Lift the tray on the gold tile when the light shines.";
            default->{
                int i=Integer.numberOfTrailingZeros(~(n>>>3)&15);
                var a=RamHand.get(9+i*2);
                yield eaten(n)+" of 16 served. West lane, "+a.job()+". Give four to "+a.name()+" or "+RamHand.get(10+i*2).name()+".";
            }
        };
    }
    static boolean give(ServerPlayer p,RamHand hand){
        if(!p.isAlive() || p.isSpectator())return false;
        int n=tray(p);
        int next=hand.id()==5?settle(n,hand):serve(n,hand);
        if(n==next)return false;
        p.setAttached(Data.TRAY,next);
        p.level().playSound(null,p.blockPosition(),SoundEvents.EXPERIENCE_ORB_PICKUP,SoundSource.PLAYERS,.72F,taught(next)?1.68F:1.03F);
        if(taught(next)){
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.BREAD,4));
            p.giveExperiencePoints(96);
        }
        return true;
    }

    static InteractionResult use(ServerPlayer p,BlockPos at,BlockState state){
        if(!p.isAlive() || p.isSpectator())return PASS;
        var held=p.getMainHandItem();
        if(!held.isEmpty()){
            if(!p.isShiftKeyDown() || !held.is(Items.BREAD) || held.has(DataComponents.CUSTOM_NAME)
                    || !(state.is(CAMPFIRE) || state.is(SOUL_CAMPFIRE)) || !state.getValue(BlockStateProperties.LIT)
                    || !at.closerToCenterThan(p.position(),5.5) || !taught(tray(p)))return PASS;
            return table(p,at,held);
        }
        if(!state.is(LAPIS_BLOCK) && !state.is(CHISELED_QUARTZ_BLOCK) && !state.is(CONCRETE.red()) && !state.is(GOLD_BLOCK))
            return PASS;
        if(!at.closerToCenterThan(p.position(),5.5) || !p.level().getBlockState(at.below()).is(GILDED_BLACKSTONE))return PASS;
        var city=OathholdLaw.findContainingCity(p.level(),at).orElse(null);
        if(city==null || at.getZ()!=city.originZ()+Z+3 || at.getY()!=city.baseY()+Y+1)return PASS;
        int x=at.getX()-city.originX()-X;
        int u=x-(x<0?-20:20)+3;
        if(u<0 || u>6 || u%2!=0 || !state.is(board(u/2)))return PASS;
        int n=tray(p);
        int next=cook(n,u/2,p.level().getGameTime());
        if(n!=next){
            next=x>0?next|4096:next&~4096;
            p.setAttached(Data.TRAY,next);
            p.level().sendParticles(ParticleTypes.CLOUD,at.getX()+.5,at.getY()+1.21,at.getZ()+.5,9,.13,.087,.12,.016);
            p.level().playSound(null,at,SoundEvents.NOTE_BLOCK_CHIME.value(),SoundSource.BLOCKS,.72F,.69F+.199F*stage(next));
        }
        boolean early=n==next && stage(n)==u/2;
        String text=early?"Still rising. Try when it shines.":hint(next);
        p.sendOverlayMessage(Component.literal(text).withStyle(early?ChatFormatting.AQUA:ChatFormatting.GOLD));
        if(stage(next)==4)p.sendSystemMessage(Component.literal("The Red Ram   ·   "+text).withStyle(ChatFormatting.GOLD));
        return SUCCESS;
    }

    private static boolean hungry(ServerPlayer p){
        return p.isAlive() && !p.isSpectator() && !p.getAbilities().invulnerable && p.getFoodData().needsFood();
    }
    private static void feed(ServerPlayer p){
        p.getFoodData().eat(5,.6F);
        p.sendOverlayMessage(Component.literal("A roll from the Red Ram").withStyle(ChatFormatting.GOLD));
    }
    static long rest(long now,long last){return last>now || last<0?0:Math.max(0,1200-(now-last));}
    private static InteractionResult table(ServerPlayer p,BlockPos fire,ItemStack bread){
        long t=p.level().getGameTime(),wait=rest(t,p.getAttachedOrElse(Data.TABLE,-1L));
        if(wait>0){
            p.sendOverlayMessage(Component.literal("Rest by the fire   ·   "+((wait+19)/20)+" s"));
            return SUCCESS;
        }
        int plates=0;
        if(hungry(p)){feed(p);plates++;}
        var zone=new AABB(fire).inflate(5);
        var pupils=p.level().getEntitiesOfClass(SectMember.class,zone,
            m->fire.closerToCenterThan(m.position(),5) && p.hasLineOfSight(m));
        pupils.sort(Comparator.comparingInt(SectMember::food));
        for(var m:pupils){
            if(plates==4)break;
            if(m.takeRoll(p))plates++;
        }
        for(var friend:p.level().getEntitiesOfClass(ServerPlayer.class,zone,
                q->q!=p && hungry(q) && q.isShiftKeyDown() && fire.closerToCenterThan(q.position(),5) && p.hasLineOfSight(q))){
            if(plates==4)break;
            feed(friend);
            plates++;
        }
        if(plates==0){
            p.sendOverlayMessage(Component.literal("Nobody hungry. Keep the loaf for the road."));
            return SUCCESS;
        }
        bread.consume(1,p);
        p.setAttached(Data.TABLE,t);
        p.level().sendParticles(ParticleTypes.HAPPY_VILLAGER,fire.getX()+.5,fire.getY()+1,fire.getZ()+.5,18,.47,.3,.47,.015);
        p.level().playSound(null,fire,SoundEvents.GENERIC_EAT.value(),SoundSource.PLAYERS,.75F,1.08F);
        p.sendOverlayMessage(Component.literal("The Red Ram   ·   "+plates+(plates==1?" place":" places")+" at the fire").withStyle(ChatFormatting.GOLD));
        return SUCCESS;
    }
}
