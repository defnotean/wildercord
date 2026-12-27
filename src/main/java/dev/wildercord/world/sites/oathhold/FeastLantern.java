package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import com.mojang.serialization.Codec;
import dev.wildercord.folk.FolkTalk;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.context.UseOnContext;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;

/** Light a table without placing blocks or moving a resident from town.
 * Nearby travelers see the same lantern guest and can join the meal.
 * Only their host writes in the travel album. */
public final class FeastLantern extends Item {
    public record Visit(BlockPos fire,long time,int seat,int quarter){
        public Company guest(){return Company.find(seat);}
    }
    public static final int EAT=142,FADE=366,REST=2100;
    public static final FeastLantern LAMP=register();
    private static final AttachmentType<Visit> VISIT=AttachmentRegistry.create(Wildercord.id("guest_light"),
        b->b.syncWith(StreamCodec.composite(BlockPos.STREAM_CODEC,Visit::fire,ByteBufCodecs.VAR_LONG,Visit::time,
            ByteBufCodecs.VAR_INT,Visit::seat,ByteBufCodecs.VAR_INT,Visit::quarter,Visit::new),AttachmentSyncPredicate.all()));
    private static final AttachmentType<Integer> ALBUM=saved("guest_album");
    private static final AttachmentType<Integer> INVITE=saved("guest_pick");
    private static final AttachmentType<Integer> HOME=saved("guest_thanks");
    private static final AttachmentType<Long> BREAK=AttachmentRegistry.create(Wildercord.id("guest_meal"),
        b->b.persistent(Codec.LONG).copyOnDeath());
    private static AttachmentType<Integer> saved(String id){
        return AttachmentRegistry.create(Wildercord.id(id),b->b.persistent(Codec.INT).copyOnDeath()
            .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
    }
    private FeastLantern(Properties p){super(p);}
    private static FeastLantern register(){
        var key=ResourceKey.create(Registries.ITEM,Wildercord.id("feast_lantern"));
        return Registry.register(BuiltInRegistries.ITEM,key,new FeastLantern(new Properties().setId(key).stacksTo(1).rarity(Rarity.EPIC)));
    }
    static void init(){
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var v=visit(p);
                if(v!=null)serve(p,v);
            }
        });
    }
    static void award(ServerPlayer p){McEntities.placeItemBackInInventory(p,new ItemStack(LAMP));}
    static String replace(ServerPlayer p){
        if((BlueThread.pages(p)&SevenStreets.KEEPSAKE)==0)return "I left it in a parcel downstairs.";
        var pack=p.getInventory();
        if(pack.countItem(LAMP)>0)return "Feel in your bag. I can see a bit of the tassel sticking out.";
        var plain=new ItemStack(Items.LANTERN);
        for(int i=0;i<pack.getContainerSize();i++){
            var stack=pack.getItem(i);
            if(stack.isEmpty() || !ItemStack.isSameItemSameComponents(stack,plain))continue;
            stack.shrink(1);
            pack.setChanged();
            award(p);
            return "I found another length of the ribbon. Your old invitations are still good.";
        }
        return "Bring me a plain lantern without a name or enchantment. I can do the rest.";
    }
    public static Visit visit(Player p){return p.getAttached(VISIT);}
    public static int album(Player p){return p.getAttachedOrElse(ALBUM,0);}
    public static Company choice(Player p){return Company.find(p.getAttachedOrElse(INVITE,0));}
    private static int friends(ServerPlayer p){
        var known=FolkTalk.book(p);
        var letters=SevenStreets.guests(BlueThread.seats(p));
        int mask=Company.VERA.bit()|Company.PERRIN.bit()|Company.IVO.bit()|album(p);
        for(int i=0;i<Company.count();i++){
            var guest=Company.find(i);
            if(known.find("dawn/"+guest.name())==3 || letters.contains(guest.friend))mask|=guest.bit();
        }
        return mask;
    }
    static String home(ServerPlayer p,DawnWitness who){
        var c=Company.of(who);
        int thank=p.getAttachedOrElse(HOME,0);
        if(c==null || (album(p)&~thank&c.bit())==0)return null;
        p.setAttached(HOME,thank|c.bit());
        return c.home;
    }
    static int trips(ServerPlayer p){
        if((BlueThread.pages(p)&SevenStreets.KEEPSAKE)==0)return BlueThread.trail(p);
        int open=friends(p);
        int done=album(p);
        var waiting=new java.util.ArrayList<String>();
        for(int i=0;i<Company.count();i++){
            var guest=Company.find(i);
            if((open&~done&guest.bit())!=0)waiting.add(guest.friend.name);
        }
        say(p,"Seven Streets   ·   "+Integer.bitCount(done)+" of "+Company.count()+" journeys. "+
            "Crouch and use to change guests. Hear both of a resident's stories to invite them.");
        say(p,"Next   ·   "+choice(p).label());
        if(!waiting.isEmpty())say(p,"Still to visit   ·   "+String.join(", ",waiting));
        return 1;
    }
    private static void change(ServerPlayer p){
        int mask=friends(p);
        for(int i=1;i<=Company.count();i++){
            int k=(choice(p).ordinal()+i)%Company.count();
            if((mask&(1<<k))==0)continue;
            p.setAttached(INVITE,k);
            String line=((album(p)&(1<<k))==0?"Invite   ·   ":"Revisit   ·   ")+Company.find(k).label();
            p.sendOverlayMessage(Component.literal(line).withStyle(ChatFormatting.GOLD));
            return;
        }
    }
    private static boolean space(ServerPlayer p,BlockPos at){
        var level=p.level();
        if(!at.closerToCenterThan(p.position(),5.6))return false;
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
            var floor=at.offset(x,-1,z);
            if(!level.hasChunkAt(floor) || !level.getWorldBorder().isWithinBounds(floor) ||
                !level.getBlockState(floor).isFaceSturdy(level,floor,Direction.UP))return false;
            for(int y=1;y<=3;y++){
                var pos=floor.above(y);
                var state=level.getBlockState(pos);
                if(!state.getFluidState().isEmpty() || !state.getCollisionShape(level,pos).isEmpty())return false;
            }
        }
        return true;
    }

    private static void serve(ServerPlayer p,Visit v){
        var level=p.level();
        long t=level.getGameTime()-v.time;
        if(t<0 || t>=FADE || !p.isAlive() || level.dimension()!=Level.OVERWORLD || !v.fire.closerToCenterThan(p.position(),7)){
            p.removeAttached(VISIT);
            return;
        }
        Company c=v.guest();
        if(t==34)say(p,c.friend.name+"   ·   "+c.begin);
        if(t==EAT){
            if(!EchoWhale.ready(p) || !space(p,v.fire)){
                p.removeAttached(VISIT);
                say(p,"Come a little closer. Find flat ground with space for supper.");
                return;
            }
            boolean favorite=c.outing.there(level,v.fire);
            int old=album(p);
            if(favorite && (old&c.bit())==0){
                p.setAttached(ALBUM,old|c.bit());
                p.giveExperiencePoints(45);
            }
            level.playSound(null,v.fire,SoundEvents.GENERIC_EAT.value(),SoundSource.PLAYERS,.57F,.87F);
            for(var other:level.players()){
                if(!v.fire.closerToCenterThan(other.position(),5.5) || !EchoWhale.ready(other)
                        || level.getGameTime()<other.getAttachedOrElse(BREAK,0L))continue;
                other.setAttached(BREAK,level.getGameTime()+REST);
                other.getFoodData().eat(6,.62F);
                other.addEffect(new MobEffectInstance(c.outing.gift,favorite?3600:1200,0));
                other.sendOverlayMessage(Component.literal(c.meal+"   ·   "+c.outing.boon+" for "+(favorite?"3 minutes":"1 minute"))
                    .withStyle(ChatFormatting.GOLD));
            }
            say(p,c.friend.name+"   ·   "+(favorite?c.memory:"Would you take me somewhere "+c.outing.place+" next time?"));
            if(favorite && (old&c.bit())==0)
                say(p,"A day to remember   ·   "+Integer.bitCount(album(p))+" of "+Company.count()+"   ·   45 XP. Ask again back in town. /adventurer picnic");
        }
        if(t==272)say(p,c.friend.name+"   ·   "+((album(p)&c.bit())!=0?"I'll keep this one. Come and see me at "+c.friend.house+".":
            "The next time you stop, leave a place for me. Somewhere "+c.outing.place+"."));
    }

    private InteractionResult light(Player who,InteractionHand hand,BlockPos fire){
        if(!(who instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(!p.getItemInHand(hand).is(this) || !EchoWhale.ready(p))return InteractionResult.PASS;
        if((BlueThread.pages(p)&SevenStreets.KEEPSAKE)==0 && !p.isCreative()){
            say(p,"A spool of blue thread. A wedding invitation. /adventurer wedding");
        }else if(p.isShiftKeyDown())change(p);
        else if(visit(p)!=null)say(p,"Supper is already laid. Stay near the light.");
        else if(fire==null)say(p,choice(p).label()+". Use on flat ground. /adventurer picnic");
        else if(p.level().dimension()!=Level.OVERWORLD || !space(p,fire))
            say(p,"Find a flat three by three space with three blocks of headroom in the Overworld.");
        else{
            long now=p.level().getGameTime();
            long later=p.getAttachedOrElse(BREAK,0L);
            var c=choice(p);
            int q=(Math.round(p.getYRot()/90F)+2)&3;
            p.setAttached(VISIT,new Visit(fire.immutable(),now,c.ordinal(),q));
            p.level().playSound(null,fire,SoundEvents.LANTERN_PLACE,SoundSource.BLOCKS,.793F,1.13F);
            say(p,c.label()+". "+(later>now+EAT?"Just company for now. Hungry again in "+((later-now+19)/20)+"s.":
                "Stay by the light for supper."));
        }
        return InteractionResult.SUCCESS;
    }
    @Override public InteractionResult useOn(UseOnContext ctx){
        if(ctx.getPlayer()==null)return InteractionResult.PASS;
        return light(ctx.getPlayer(),ctx.getHand(),ctx.getClickedFace()==Direction.UP?ctx.getClickedPos().above():null);
    }
    @Override public InteractionResult use(Level level,Player who,InteractionHand hand){
        return light(who,hand,null);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,TooltipDisplay display,
            Consumer<Component> out,TooltipFlag flag){
        out.accept(Component.translatable("item.wildercord.feast_lantern.desc").withStyle(ChatFormatting.GOLD));
        out.accept(Component.translatable("item.wildercord.feast_lantern.guest").withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable("item.wildercord.feast_lantern.fire").withStyle(ChatFormatting.GRAY));
    }
}
