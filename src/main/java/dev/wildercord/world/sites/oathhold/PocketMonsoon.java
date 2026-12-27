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
import dev.wildercord.cast.Casters;
import dev.wildercord.cast.Effects;
import dev.wildercord.world.dungeons.DungeonWards;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Talla's copper watering can. Both calls share a short rest. Its
 * flight is for exploration, its rain only for established fields. */
public final class PocketMonsoon extends Item {
    private static final ResourceKey<Item> KEY=ResourceKey.create(Registries.ITEM,Wildercord.id("pocket_monsoon"));
    public static final PocketMonsoon CAN=Registry.register(BuiltInRegistries.ITEM,KEY,
        new PocketMonsoon(new Item.Properties().setId(KEY).stacksTo(1).rarity(Rarity.EPIC)));
    private PocketMonsoon(Properties p){super(p);}
    static void init(){Rainfish.init();}
    static void award(ServerPlayer p){McEntities.placeItemBackInInventory(p,new ItemStack(CAN));}
    private static boolean earned(ServerPlayer p){return (FirstRain.pages(p)&RainLog.CAN)!=0;}
    private static boolean ready(ServerPlayer p,ItemStack stack){
        if(!stack.is(CAN) || !EchoWhale.ready(p) || p.getCooldowns().isOnCooldown(stack))return false;
        if(!p.isCreative() && !earned(p)){
            Daybreak.say(p,"Ask Min at the Windward Shell for a chart.  /adventurer rain");
            return false;
        }
        return true;
    }
    static String replace(ServerPlayer p){
        if(!earned(p))return "Let me see what I can do.";
        if(p.isPassenger() || p.getCooldowns().isOnCooldown(new ItemStack(CAN)))return "Give her a moment to settle.";
        var bag=p.getInventory();
        if(bag.countItem(CAN)>0)return "That little blue tail? She's still in your pack.";
        var bucket=new ItemStack(Items.BUCKET);
        for(int i=0;i<bag.getContainerSize();i++){
            var old=bag.getItem(i);
            if(!ItemStack.isSameItemSameComponents(bucket,old))continue;
            old.shrink(1);
            bag.setChanged();
            award(p);
            return "There. You'll want to give her room to open those fins.";
        }
        return "I need a plain empty bucket. No names and nothing living in it.";
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,TooltipDisplay display,
            Consumer<Component> out,TooltipFlag flag){
        out.accept(Component.translatable("item.wildercord.pocket_monsoon.desc").withStyle(ChatFormatting.AQUA));
        out.accept(Component.translatable("item.wildercord.pocket_monsoon.wind").withStyle(ChatFormatting.GOLD));
        out.accept(Component.translatable("item.wildercord.pocket_monsoon.dive").withStyle(ChatFormatting.GRAY));
    }
    @Override public InteractionResult use(Level l,Player who,InteractionHand hand){
        if(!(who instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        ItemStack stack=p.getItemInHand(hand);
        if(!ready(p,stack))return InteractionResult.FAIL;
        boolean storm=Keepsake.RODS.earned(Postbag.record(p));
        if(!Rainfish.launch(p,storm))return InteractionResult.FAIL;
        p.getCooldowns().addCooldown(stack,RainCourse.range(storm)+680);
        return InteractionResult.SUCCESS;
    }

    private static boolean row(BlockState s){
        return s.is(Blocks.WHEAT) || s.is(Blocks.CARROTS) || s.is(Blocks.POTATOES) || s.is(Blocks.BEETROOTS);
    }
    private static boolean allowed(ServerPlayer p,BlockPos at,BlockState before,ItemStack stack){
        var level=p.level();
        return level.getWorldBorder().isWithinBounds(at) && !OathholdLaw.isInsideCityFootprint(level,at) &&
            level.mayInteract(p,at) && p.mayUseItemAt(at,Direction.UP,stack) &&
            !DungeonWards.warded(level,at) && !Effects.isTemporary(level,at) &&
            Casters.probeBreak(level,p,at,before,null) && before.equals(level.getBlockState(at));
    }
    private static boolean water(ServerPlayer p,BlockPos at,int amount,ItemStack stack){
        var level=p.level();
        if(!level.hasChunkAt(at))return false;
        var soil=level.getBlockState(at);
        if(!soil.is(Blocks.FARMLAND))return false;
        var bud=at.above();
        var old=level.getBlockState(bud);
        boolean growing=row(old) && old.getBlock() instanceof CropBlock crop && !crop.isMaxAge(old);
        boolean dry=soil.getValue(BlockStateProperties.MOISTURE)<7;
        if(!growing && !dry || !allowed(p,at,soil,stack) || growing && !allowed(p,bud,old,stack))return false;
        boolean changed=dry && level.setBlockAndUpdate(at,soil.setValue(BlockStateProperties.MOISTURE,7));
        if(growing && level.getBlockState(bud).equals(old)){
            var crop=(CropBlock)old.getBlock();
            int age=Math.min(crop.getMaxAge(),crop.getAge(old)+amount);
            changed|=level.setBlockAndUpdate(bud,crop.getStateForAge(age));
        }
        if(changed)level.sendParticles(ParticleTypes.HAPPY_VILLAGER,at.getX()+.5,at.getY()+1.71,at.getZ()+.5,1,.23,.14,.23,.02);
        return changed;
    }
    @Override public InteractionResult useOn(UseOnContext context){
        var l=context.getLevel();
        var at=context.getClickedPos();
        var crop=l.getBlockState(at);
        if(row(crop))at=at.below();
        if(!l.getBlockState(at).is(Blocks.FARMLAND)){
            // Avoid an accidental takeoff while opening a door or
            // aiming at the wall of a greenhouse.
            if(l.isClientSide())return InteractionResult.SUCCESS;
            if(context.getPlayer() instanceof ServerPlayer owner)Daybreak.say(owner,"Point at tilled soil to water it. Aim into the air to fly.");
            return InteractionResult.SUCCESS;
        }
        if(!(context.getPlayer() instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        ItemStack stack=p.getItemInHand(context.getHand());
        if(!ready(p,stack) || !Casters.mayBuild(p) || !at.closerToCenterThan(p.position(),6.6))return InteractionResult.FAIL;
        boolean roots=Keepsake.CANTEEN.earned(Postbag.record(p));
        int radius=roots?4:3;
        int count=0;
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
            if(water(p,at.offset(x,0,z),roots?2:1,stack))count++;
        }
        if(count==0){
            Daybreak.say(p,"No dry soil or young crops in reach. Try a field of your own.");
            return InteractionResult.FAIL;
        }
        p.getCooldowns().addCooldown(stack,320);
        p.level().playSound(null,at,SoundEvents.BUCKET_EMPTY,SoundSource.PLAYERS,.93F,1.416F);
        p.level().sendParticles(ParticleTypes.RAIN,at.getX()+.5,at.getY()+3.02,at.getZ()+.5,102,radius*.62,.544,radius*.62,.094);
        p.sendOverlayMessage(Component.literal((roots?"Root Guardian   ·   ":"First Rain   ·   ")+count+
            (count==1?" garden bed watered":" garden beds watered")).withStyle(ChatFormatting.AQUA));
        return InteractionResult.SUCCESS;
    }
}
