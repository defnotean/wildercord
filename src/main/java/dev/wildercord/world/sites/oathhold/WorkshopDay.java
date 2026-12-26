package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.ServerState;
import dev.wildercord.Wildercord;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import dev.wildercord.compat.McEntities;
import dev.wildercord.content.WildercordItems;
import static dev.wildercord.world.sites.oathhold.OuterWorkshop.*;

/** The goods and discoveries belong to the visitor. The sound, motion
 * and load on the great beam are common to that particular street. */
public record WorkshopDay(BlockPos origin,long bell,long blossom,long flour,long weighed,int before,int load){
    private static final long OLD=-4000;
    private static final int RESET=600;
    private static final Map<BlockPos,WorkshopDay> ACTIVE=new HashMap<>();

    private static final class Data {
        static final AttachmentType<Integer> ADMISSION=AttachmentRegistry.create(Wildercord.id("court_access"),
            b->b.persistent(Codec.INT).copyOnDeath());
        static final AttachmentType<WorkshopDay> DAY=AttachmentRegistry.create(Wildercord.id("high_street"),
            b->b.syncWith(StreamCodec.composite(
                BlockPos.STREAM_CODEC,WorkshopDay::origin,ByteBufCodecs.VAR_LONG,WorkshopDay::bell,
                ByteBufCodecs.VAR_LONG,WorkshopDay::blossom,ByteBufCodecs.VAR_LONG,WorkshopDay::flour,
                ByteBufCodecs.VAR_LONG,WorkshopDay::weighed,ByteBufCodecs.VAR_INT,WorkshopDay::before,
                ByteBufCodecs.VAR_INT,WorkshopDay::load,WorkshopDay::new),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }

    static void init(){
        Data.init();
        ServerState.resetOnStop(ACTIVE);
        ServerTickEvents.END_SERVER_TICK.register(WorkshopDay::share);
    }

    public static WorkshopDay current(Player p){return p.getAttached(Data.DAY);}
    public static int done(Player p){return p.getAttachedOrElse(Data.ADMISSION,0);}
    static WorkshopDay idle(BlockPos o){return new WorkshopDay(o,OLD,OLD,OLD,OLD,0,0);}
    private static WorkshopDay at(BlockPos o){
        var active=ACTIVE.get(o);
        return active==null?idle(o):active;
    }
    private static boolean recent(long now,long then,int window){
        return now>=then && now-then<window;
    }
    boolean expired(long now){
        return !recent(now,bell,200) && !recent(now,blossom,175)
            && !recent(now,flour,205) && !recent(now,weighed,RESET);
    }

    private static void share(MinecraftServer server){
        if(server.getTickCount()%10!=0)return;
        long now=server.overworld().getGameTime();
        if(server.getTickCount()%200==0)ACTIVE.values().removeIf(w->w.expired(now));
        for(var p:server.getPlayerList().getPlayers()){
            var old=current(p);
            var here=p.blockPosition();
            var city=OathholdLaw.findContainingCity(p.level(),here).orElse(null);
            if(city==null || Math.abs(here.getX()-city.originX())>222
                || Math.abs(Math.abs(here.getZ()-city.originZ())-693)>151){
                if(old!=null)p.removeAttached(Data.DAY);
                continue;
            }
            var next=at(new BlockPos(city.originX(),city.baseY(),city.originZ()));
            if(!next.equals(old))p.setAttached(Data.DAY,next);
        }
    }

    private void broadcast(ServerPlayer actor){
        ACTIVE.put(origin,this);
        actor.setAttached(Data.DAY,this);
        for(var other:actor.level().players()){
            var day=current(other);
            if(other!=actor && day!=null && origin.equals(day.origin))other.setAttached(Data.DAY,this);
        }
    }

    // One hidden hour on the iron side. Up to four loose weights
    // per pan. A fifth touch tips the loose weights off that side.
    public static int gold(int load){return load%5;}
    public static int iron(int load){return load/5;}
    public static int difference(int weights){return gold(weights)*3-iron(weights)*5-1;}
    public int display(long now){return recent(now,weighed,RESET)?load:0;}
    WorkshopDay place(boolean left,long now){
        int n=display(now);
        if(recent(now,weighed,6) || difference(n)==0 && recent(now,weighed,80))return this;
        int m=difference(n)==0?0:n;
        int g=(gold(m)+(left?1:0))%5;
        int i=(iron(m)+(left?0:1))%5;
        return new WorkshopDay(origin,bell,blossom,flour,now,n,g+5*i);
    }

    static boolean control(BlockState b){
        return b.is(Blocks.BELL) || b.is(Blocks.EMERALD_BLOCK) || b.is(Blocks.HAY_BLOCK)
            || b.is(Blocks.RAW_GOLD_BLOCK) || b.is(Blocks.RAW_IRON_BLOCK);
    }

    static InteractionResult use(ServerPlayer p,BlockPos pos,BlockState state){
        var level=p.level();
        if(!p.isAlive() || p.isSpectator() || !pos.closerToCenterThan(p.position(),5.6)
            || !level.getBlockState(pos.below()).is(Blocks.GILDED_BLACKSTONE))return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(city==null || city.baseY()+2!=pos.getY())return InteractionResult.PASS;
        int dx=pos.getX()-city.originX(),dz=pos.getZ()-city.originZ();
        for(var q:SITES){
            if(q.z(14)!=dz || q.x(4)!=dx && !(q==WEIGHHOUSE && q.x(7)==dx))continue;
            var ref=HighStreet.plan(q).at(dx-q.x(0),2,dz-q.z(0));
            if(ref==null || !state.is(ref.getBlock()))return InteractionResult.PASS;
            var hand=p.getMainHandItem();
            if(!hand.isEmpty()){
                if(q==GLASSHOUSE && !hand.is(Items.POPPY) || q==BREADHOUSE && !hand.is(Items.WHEAT)
                    || q==WEIGHHOUSE || q==BELLHOUSE)return InteractionResult.PASS;
            }
            var day=at(new BlockPos(city.originX(),city.baseY(),city.originZ()));
            switch(q){
                case BELLHOUSE -> day.ring(p,pos);
                case GLASSHOUSE -> day.nurse(p,pos);
                case BREADHOUSE -> day.bake(p,pos);
                case WEIGHHOUSE -> day.balance(p,pos,dx==q.x(4));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static void hint(ServerPlayer p,String words){
        p.sendOverlayMessage(Component.literal(words).withStyle(ChatFormatting.GOLD));
    }

    private static void sign(ServerPlayer p,OuterWorkshop shop,String line){
        int n=done(p),bit=switch(shop){
            case BELLHOUSE -> 1;
            case GLASSHOUSE -> 2;
            case BREADHOUSE -> 4;
            case WEIGHHOUSE -> 8;
        };
        if((n&bit)!=0)return;
        p.setAttached(Data.ADMISSION,n|bit);
        p.giveExperiencePoints(36);
        p.sendSystemMessage(Component.literal(line).withStyle(ChatFormatting.AQUA));
        if((n|bit)==15){
            p.sendSystemMessage(Component.literal("Four seals   ·   The night porters have asked for your help. They say the court can still reverse the charge. Ask at the star garden behind the palace library.").withStyle(ChatFormatting.GOLD));
            McEntities.placeItemBackInInventory(p,new ItemStack(WildercordItems.MANA_CRYSTAL,4));
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.GOLDEN_APPLE,2));
            p.giveExperiencePoints(96);
        }
    }

    private void ring(ServerPlayer p,BlockPos pos){
        long now=p.level().getGameTime();
        if(!recent(now,bell,180)){
            new WorkshopDay(origin,now,blossom,flour,weighed,before,load).broadcast(p);
            ((BellBlock)Blocks.BELL).attemptToRing(p,p.level(),pos,Direction.NORTH);
            p.level().playSound(null,pos.above(6),SoundEvents.BELL_RESONATE,SoundSource.BLOCKS,1.65F,.53F);
            p.level().sendParticles(ParticleTypes.END_ROD,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,24,.28,.42,.28,.06);
        }
        if((done(p)&1)==0){
            sign(p,BELLHOUSE,"Naia   ·   A piece of the old mould! There are two sets of initials. Someone helped the child with that rope. Take my casting as proof.");
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.BELL));
        }
        hint(p,"The two bells answer   ·   Cast at the same fire.");
    }

    private void nurse(ServerPlayer p,BlockPos pos){
        long now=p.level().getGameTime();
        if(!ItemStack.isSameItemSameComponents(p.getMainHandItem(),new ItemStack(Items.POPPY))){
            hint(p,"Bring one ordinary poppy. Take your friends into the garden for the treatment.");
            return;
        }
        if(recent(now,blossom,120)){
            hint(p,"The last cutting is still taking root.");
            return;
        }
        new WorkshopDay(origin,bell,now,flour,weighed,before,load).broadcast(p);
        p.getMainHandItem().consume(1,p);
        int treated=0;
        for(var friend:p.level().players()){
            if(friend.isSpectator() || !friend.isAlive() || !pos.closerToCenterThan(friend.position(),27))continue;
            friend.heal(6);
            friend.addEffect(new MobEffectInstance(MobEffects.REGENERATION,600,0,false,false));
            treated++;
        }
        p.level().sendParticles(ParticleTypes.HAPPY_VILLAGER,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,26,.864,.5,.86,.062);
        p.level().playSound(null,pos,SoundEvents.BONE_MEAL_USE,SoundSource.BLOCKS,1.5F,.93F);
        McEntities.placeItemBackInInventory(p,new ItemStack(Items.PINK_PETALS,2));
        sign(p,GLASSHOUSE,"Sen   ·   They called the boy a thief. A thief who came back into the flood to unlock his neighbors' doors. I wrote down the names.");
        hint(p,"The garden blooms   ·   "+treated+" treated for thirty seconds.");
    }

    private void bake(ServerPlayer p,BlockPos pos){
        long now=p.level().getGameTime();
        var grain=p.getMainHandItem();
        if(grain.getCount()<3 || !ItemStack.isSameItemSameComponents(grain,new ItemStack(Items.WHEAT))){
            hint(p,"Take three plain wheat from your harvest to the mill.");
            return;
        }
        if(recent(now,flour,100)){
            hint(p,"Hill is still taking the last batch out.");
            return;
        }
        new WorkshopDay(origin,bell,blossom,now,weighed,before,load).broadcast(p);
        grain.consume(3,p);
        p.level().playSound(null,pos,SoundEvents.GRINDSTONE_USE,SoundSource.BLOCKS,.81F,.67F);
        p.level().sendParticles(ParticleTypes.CLOUD,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,21,.36,.47,.52,.051);
        McEntities.placeItemBackInInventory(p,new ItemStack(Items.BREAD,4));
        sign(p,BREADHOUSE,"Hill   ·   My daughter could tell the sacks apart by touch. One had a ledger in it. There is a letter for you by the carts at the back of the mill.");
        hint(p,"Four warm loaves   ·   Three for the road and one to share.");
    }

    private void balance(ServerPlayer p,BlockPos pos,boolean left){
        long now=p.level().getGameTime();
        var next=place(left,now);
        int n=next.load;
        if(next!=this){
            next.broadcast(p);
            p.level().playSound(null,pos,SoundEvents.ANVIL_LAND,SoundSource.BLOCKS,.25F,left?1.35F:.83F);
        }
        if(difference(n)!=0){
            hint(p,"Gold   "+(gold(n)*3)+"       Iron   "+(iron(n)*5+1)+"       ·       Touch a rough block to add weight.");
            return;
        }
        if((done(p)&8)==0){
            sign(p,WEIGHHOUSE,"Fen   ·   There is another leaf. Her name is on the wrong side of the book. We owe the bell girl six hours of wages. I shall have to ask the court for a new hearing.");
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.GOLD_INGOT,6));
            p.level().playSound(null,pos,SoundEvents.BEACON_POWER_SELECT,SoundSource.BLOCKS,.98F,1.13F);
            p.level().sendParticles(ParticleTypes.END_ROD,pos.getX()+.5,pos.getY()+1.1,pos.getZ()+.5,42,.709,.59,.62,.093);
        }
        hint(p,"Six against six   ·   The beam is level.");
    }
}
