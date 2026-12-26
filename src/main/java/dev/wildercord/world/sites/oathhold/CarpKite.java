package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.arts.ArtKit;
import dev.wildercord.compat.McEntities;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.FirstLaugh.*;

/** One line, two cuts. A second reel cannot refresh the wind. The
 * impulse goes through the same movement path as a sword school leap. */
public final class CarpKite extends Item {
    public static final CarpKite SUN=register("sun_carp",false);
    public static final CarpKite RIVER=register("river_carp",true);
    static final int RECOVER=480;
    private final boolean river;

    private CarpKite(Properties p,boolean river){
        super(p);
        this.river=river;
    }

    private static CarpKite register(String name,boolean river){
        var key=ResourceKey.create(Registries.ITEM,Wildercord.id(name));
        return Registry.register(BuiltInRegistries.ITEM,key,
            new CarpKite(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE),river));
    }

    static void init(){}
    static CarpKite choice(int book){return (book&WAVE)!=0?RIVER:SUN;}

    static void award(ServerPlayer p){
        McEntities.placeItemBackInInventory(p,new ItemStack(choice(pages(p))));
    }

    private static ItemStack plain(ServerPlayer p,Item item){
        var bag=p.getInventory();
        var target=new ItemStack(item);
        for(int i=0;i<bag.getContainerSize();i++){
            var stack=bag.getItem(i);
            if(!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack,target))return stack;
        }
        return ItemStack.EMPTY;
    }

    static String stitch(ServerPlayer p,boolean exchange){
        int state=pages(p);
        if((state&GIFT)==0)return "Go and see Tob first.";
        Item old=choice(state);
        if(exchange){
            var spare=plain(p,old);
            if(spare.isEmpty())return "Bring me your plain "+((state&WAVE)==0?"Sun":"River")+" Carp. I'd hate to spoil a name or an enchantment.";
            if(p.getCooldowns().isOnCooldown(spare))return "Feel the pull? Give it a moment to settle.";
            spare.shrink(1);
            write(p,state^WAVE);
        }else{
            if(p.getInventory().countItem(RIVER)>0 || p.getInventory().countItem(SUN)>0)
                return "It's still in your pack. I can wind you the other sort if you like.";
            var silk=plain(p,Items.PAPER);
            var string=plain(p,Items.STRING);
            if(silk.isEmpty() || string.isEmpty())return "Bring one plain sheet of paper and one length of plain string. I'll lend you my awl.";
            silk.shrink(1);
            string.shrink(1);
        }
        p.getInventory().setChanged();
        award(p);
        return (pages(p)&WAVE)!=0?"There you go. Hold the blue line facing the far shore and give it a tug.":"Here. Pull the orange line when you need to get up a roof.";
    }

    static Vec3 breeze(Vec3 forward,boolean river){
        var across=new Vec3(forward.x,0,forward.z);
        var unit=across.horizontalDistanceSqr()<.0001?Vec3.ZERO:across.normalize();
        return unit.scale(river?2.437:.487).add(0,river?.784:1.769,0);
    }

    @Override public void appendHoverText(ItemStack stack,TooltipContext context,TooltipDisplay display,
            Consumer<Component> out,TooltipFlag flag){
        out.accept(Component.translatable(river?"item.wildercord.river_carp.wind":"item.wildercord.sun_carp.wind")
            .withStyle(river?ChatFormatting.AQUA:ChatFormatting.GOLD));
        out.accept(Component.translatable("item.wildercord.carp.reel").withStyle(ChatFormatting.GRAY));
    }

    @Override public InteractionResult use(Level level,Player who,InteractionHand hand){
        if(!(who instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        var stack=p.getItemInHand(hand);
        if(!stack.is(this) || !p.isAlive() || p.isSpectator())return InteractionResult.PASS;
        if((pages(p)&GIFT)==0 && !p.isCreative()){
            Daybreak.say(p,"Take the drawing to Tob to learn the knot.  /adventurer kite");
            return InteractionResult.SUCCESS;
        }
        if(p.isPassenger() || p.isSleeping() || p.isFallFlying() || OathholdJustice.isImprisoned(p) ||
            p.getCooldowns().isOnCooldown(new ItemStack(SUN)) || p.getCooldowns().isOnCooldown(new ItemStack(RIVER)))
            return InteractionResult.FAIL;
        if(!level.noCollision(p,p.getBoundingBox().expandTowards(0,2.35,0))){
            Daybreak.say(p,"Give the kite some room overhead.");
            return InteractionResult.FAIL;
        }
        // The yaw remains useful when the player is looking straight down.
        var forward=Vec3.directionFromRotation(0,p.getYRot());
        ArtKit.launch(p,breeze(forward,river));
        p.resetFallDistance();
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,320,0,false,false,true));
        p.getCooldowns().addCooldown(new ItemStack(SUN),RECOVER);
        p.getCooldowns().addCooldown(new ItemStack(RIVER),RECOVER);
        FirstLaugh.fly(p,river);
        p.level().playSound(null,p.blockPosition(),SoundEvents.FISHING_BOBBER_THROW,SoundSource.PLAYERS,.79F,river?1.34F:.78F);
        p.level().sendParticles(ParticleTypes.SMALL_GUST,p.getX(),p.getY()+.28,p.getZ(),9,.59,.207,.59,.042);
        return InteractionResult.SUCCESS;
    }
}
