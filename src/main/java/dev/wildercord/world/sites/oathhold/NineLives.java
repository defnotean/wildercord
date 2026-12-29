package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.literal;

/** Supper, trust, walks and learned habits are private. Only the
 * passenger and the time of a visible gesture are shared. */
public final class NineLives {
    private NineLives(){}
    private record Night(CatInTheBasket cat,long day,long begin){}
    private static final class Data {
        static final AttachmentType<Integer> TRUST=AttachmentRegistry.create(Wildercord.id("washing_baskets"),
            b->b.persistent(Codec.intRange(0,65535)).copyOnDeath()
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Integer> CAT=AttachmentRegistry.create(Wildercord.id("canal_cat"),
            b->b.persistent(Codec.intRange(1,8)).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<Long> SUN=AttachmentRegistry.create(Wildercord.id("cat_at_dawn"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Night> BED=AttachmentRegistry.create(Wildercord.id("cat_napping"),b->{});
        static void init(){}
    }
    static void init(){
        Data.init();
        CatErrands.init();
        EntitySleepEvents.START_SLEEPING.register((entity,bed)->{
            if(!(entity instanceof ServerPlayer p) || p.level().dimension()!=Level.OVERWORLD)return;
            p.removeAttached(Data.BED);
            CatErrands.reset(p);
            var cat=pet(p);
            if(cat!=null && knows(trust(p),cat))p.setAttached(Data.BED,
                new Night(cat,TournamentPrizes.day(p),p.level().getGameTime()));
        });
        EntitySleepEvents.STOP_SLEEPING.register((entity,bed)->{
            if(!(entity instanceof ServerPlayer p))return;
            var n=p.getAttached(Data.BED);
            if(n==null)return;
            p.removeAttached(Data.BED);
            if(!p.isAlive() || p.isSpectator() || p.level().dimension()!=Level.OVERWORLD ||
                pet(p)!=n.cat || !knows(trust(p),n.cat))return;
            long now=TournamentPrizes.day(p);
            if(!rested(n.day,now,p.level().getGameTime()-n.begin,giftDay(p)))return;
            p.setAttached(Data.SUN,now);
            McEntities.placeItemBackInInventory(p,new ItemStack(found(n.cat)));
            say(p,CatErrands.morning(p,n.cat,now)+" In the morning light, "+n.cat.present);
            p.level().playSound(null,p.blockPosition(),SoundEvents.CAT_PURREOW_BABY.value(),
                SoundSource.PLAYERS,.58F,.76F+.041F*n.cat.ordinal());
        });
    }
    static boolean rested(long start,long now,long duration,long last){
        return now>start && now>last && duration>=77;
    }
    public static long giftDay(ServerPlayer p){return p.getAttachedOrElse(Data.SUN,Long.MIN_VALUE);}
    public static Item found(CatInTheBasket cat){
        return switch(cat){
            case BOBBIN,SKIP->Items.STRING;case PITH->Items.HONEYCOMB;case SPARK->Items.COPPER_NUGGET;
            case PLUM->Items.ALLIUM;case MARGIN->Items.PAPER;case KNOT->Items.FEATHER;case SORREL->Items.GLOW_BERRIES;
        };
    }
    public static CatInTheBasket pet(Player p){return CatInTheBasket.at(p.getAttachedOrElse(Data.CAT,0)-1);}
    public static int trust(Player p){return p.getAttachedOrElse(Data.TRUST,0);}
    public static boolean knows(int m,CatInTheBasket a){return (m&a.bit())!=0;}
    public static boolean meal(int m,CatInTheBasket a){return (m&(a.bit()<<8))!=0;}
    static int ask(int m,CatInTheBasket a){return knows(m,a)?m:m|(a.bit()<<8);}
    static int supper(int m,CatInTheBasket a,long t){
        if(!meal(m,a) || knows(m,a) || !a.low(t))return m;
        return m&~(a.bit()<<8)|a.bit();
    }
    static void parcel(ServerPlayer p,CatInTheBasket a){
        int m=trust(p);
        int next=ask(m,a);
        if(next!=m)p.setAttached(Data.TRUST,next);
    }

    static InteractionResult bowl(ServerPlayer p,BlockPos hit){
        if(!p.getMainHandItem().isEmpty() || p.level().dimension()!=Level.OVERWORLD ||
           !hit.closerToCenterThan(p.position(),5.4))return InteractionResult.PASS;
        var town=WingForge.city(p);
        if(town==null)return InteractionResult.PASS;
        var q=hit.subtract(town);
        for(var a:CatInTheBasket.ALL)if(q.equals(a.lane().bowl())){
            if(!SeventhPane.valid(p) || !p.level().getBlockState(hit.below()).is(Blocks.GOLD_BLOCK))
                return InteractionResult.FAIL;
            int m=trust(p);
            long t=p.level().getGameTime();
            if(knows(m,a)){
                call(p,pet(p)==a?null:a);
            }else if(!meal(m,a)){
                say(p,"Ask "+WashDay.ALL.get(a.lane().id()).name()+" here in the lane about supper for "+a.name+".");
            }else if(!a.low(t)){
                say(p,"Wait for "+a.name+"'s basket to settle by the bowl. Touch the yellow tile when the paw lights up.");
            }else{
                int next=supper(m,a,t);
                if(next==m)return InteractionResult.FAIL;
                p.setAttached(Data.TRUST,next);
                call(p,a);
                p.giveExperiencePoints((next&255)==255?125:25);
                p.level().sendParticles(ParticleTypes.HEART,hit.getX()+.5,hit.getY()+1.621,hit.getZ()+.5,
                    8,.236,.187,.241,.113);
                say(p,"Ask how "+a.name+" is settling in. Try sleeping with your new friend nearby.");
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }
    private static int call(ServerPlayer p,CatInTheBasket a){
        if(p.isSleeping())return 0;
        if(a==null){
            if(pet(p)!=null)say(p,pet(p).name+" heads home to the washing line. Call again with /adventurer cats "+pet(p).key()+".");
            CatErrands.reset(p);
            p.removeAttached(Data.CAT);
            return 1;
        }
        if(!knows(trust(p),a)){
            hint(p,a);
            return 0;
        }
        if(pet(p)!=a){
            p.setAttached(Data.CAT,a.ordinal()+1);
            CatErrands.along(p,a);
            p.level().playSound(null,p.blockPosition(),SoundEvents.CAT_PURR_BABY.value(),
                SoundSource.PLAYERS,.61F,.73F+.051F*a.ordinal());
        }
        say(p,a.name+" comes along. "+CatErrands.invitation(p,a)+" Use /adventurer cats home to send the cat back.");
        return 1;
    }
    static void hint(ServerPlayer p,CatInTheBasket a){
        var h=WingForge.city(p);
        if(h==null){
            say(p,"Look for lines of laundry by Oathhold's outer canal.");
            return;
        }
        var lane=a.lane();
        String food=meal(trust(p),a)?"Wait by the yellow bowl.":"Ask "+WashDay.ALL.get(lane.id()).name()+" for supper.";
        say(p,a.name+"   ·   "+lane.district().name+"   ·   "+h.offset(lane.bowl()).toShortString()+"   ·   "+food);
    }
    private static int guide(ServerPlayer p){
        var h=WingForge.city(p);
        var m=trust(p);
        var names=new java.util.StringJoiner(", ");
        CatInTheBasket near=null;
        double best=Double.MAX_VALUE;
        for(var a:CatInTheBasket.ALL){
            if(knows(m,a)){names.add(a.key());continue;}
            double dist=h==null?a.ordinal():h.offset(a.lane().bowl()).distSqr(p.blockPosition());
            if(dist<best){best=dist;near=a;}
        }
        say(p,"The washing lines   ·   "+Integer.bitCount(m&255)+"/8"+
            (pet(p)==null?"":"   ·   Travelling with "+pet(p).name));
        if((m&255)!=0)say(p,"/adventurer cats followed by a name or home   ·   "+names);
        if(pet(p)!=null && knows(m,pet(p)))say(p,CatErrands.invitation(p,pet(p)));
        if(near!=null)hint(p,near);
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var b=literal("cats").executes(c->guide(c.getSource().getPlayerOrException()))
            .then(literal("home").executes(c->call(c.getSource().getPlayerOrException(),null)));
        for(var a:CatInTheBasket.ALL)b.then(literal(a.key()).executes(c->call(c.getSource().getPlayerOrException(),a)));
        return b;
    }
}
