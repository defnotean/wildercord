package dev.wildercord.folk;

import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.NumberNine.words;
import static dev.wildercord.folk.NumberNineMap.*;
import static dev.wildercord.folk.RoadTrip.id;

/** A normal lodestone needle. The saved survey grants access to
 * additional bearings. An item on its own grants no progress. */
final class NumberNineCompass {
    private NumberNineCompass(){}
    private static final String TAG="wildercord:number_nine";
    private static final InteractionHand RIGHT=InteractionHand.MAIN_HAND;
    static void init(){
        UseBlockCallback.EVENT.register((who,level,hand,hit)->{
            if(hand!=RIGHT || !marked(who.getMainHandItem()) || who.isSpectator())return InteractionResult.PASS;
            if(!who.isSecondaryUseActive()){
                // The vanilla lodestone binding would erase a commissioned destination.
                if(!level.isLoaded(hit.getBlockPos()) || !level.getBlockState(hit.getBlockPos()).is(Blocks.LODESTONE))
                    return InteractionResult.PASS;
                if(who instanceof ServerPlayer p)p.sendOverlayMessage(words("lodestone"));
            }else if(who instanceof ServerPlayer p)press(p,hit);
            return InteractionResult.SUCCESS;
        });
        UseItemCallback.EVENT.register((who,level,hand)->{
            if(hand!=RIGHT || !marked(who.getMainHandItem()) || who.isSpectator())return InteractionResult.PASS;
            if(who instanceof ServerPlayer p)turn(p);
            return InteractionResult.SUCCESS;
        });
    }

    static boolean marked(ItemStack s){
        if(!s.is(Items.COMPASS) || s.isEmpty())return false;
        var data=s.get(DataComponents.CUSTOM_MODEL_DATA);
        return data!=null && data.strings().size()==3 && TAG.equals(data.strings().getFirst());
    }
    static boolean matches(NumberNineMap map,ItemStack s){
        return map.surveyor().isPresent() && marked(s) && s.getCount()==1 &&
            Long.toString(map.hut().issue()).equals(s.get(DataComponents.CUSTOM_MODEL_DATA).strings().get(1));
    }
    static ItemStack find(ServerPlayer p,NumberNineMap map){
        for(var stack:p.getInventory().getNonEquipmentItems())if(matches(map,stack))return stack;
        if(matches(map,p.getOffhandItem()))return p.getOffhandItem();
        return ItemStack.EMPTY;
    }
    private static Bearing side(ItemStack s){
        var label=s.get(DataComponents.CUSTOM_MODEL_DATA).strings().get(2);
        for(var b:Bearing.values())if(id(b).equals(label))return b;
        return Bearing.HUT;
    }
    static void point(NumberNineMap map,ItemStack stack,Bearing side){
        var address=map.address(side).orElseThrow();
        var colour=map.numeral()?0xffd29a:0x8de1fc;
        var name=words(map.numeral()?"needle.nine":"needle.door",words("to."+id(side)));
        stack.set(DataComponents.ITEM_NAME,name.copy().withColor(colour));
        stack.set(DataComponents.CUSTOM_MODEL_DATA,new CustomModelData(List.of(),List.of(),
            List.of(TAG,Long.toString(map.hut().issue()),id(side)),List.of()));
        stack.set(DataComponents.LODESTONE_TRACKER,
            new LodestoneTracker(Optional.of(GlobalPos.of(Level.OVERWORLD,address)),false));
        // Keep the original signed lore if they made this compass together.
        if(!stack.has(DataComponents.LORE))
            stack.set(DataComponents.LORE,new ItemLore(List.of(words("turn"),words("hint"))));
        stack.set(DataComponents.MAX_STACK_SIZE,1);
    }
    static void update(ServerPlayer p,NumberNineMap map,ItemStack stack,Bearing side){
        point(map,stack,side);
        p.getInventory().setChanged();
        p.inventoryMenu.broadcastChanges();
    }

    static int blank(ServerPlayer p,@Nullable ItemStack signed){
        var pack=p.getInventory();
        for(int i=0;i<Math.min(36,pack.getContainerSize());i++){
            var stack=pack.getItem(i);
            if(stack.isEmpty() || !stack.is(Items.COMPASS))continue;
            if(signed==null?stack.getComponentsPatch().isEmpty():ItemStack.isSameItemSameComponents(stack,signed))
                return i;
        }
        return -1;
    }
    /** Replace a single needle in its own slot. For a stack we need
     * one free slot before we take anything. */
    static boolean fit(ServerPlayer p,int slot,NumberNineMap next,Bearing side){
        if(slot<0 || slot>=36)return false;
        var bag=p.getInventory();
        var source=bag.getItem(slot);
        int destination=source.getCount()>1?bag.getFreeSlot():slot;
        if(destination<0 || destination>=36 || source.isEmpty() || !source.is(Items.COMPASS))return false;
        var needle=source.copyWithCount(1);
        point(next,needle,side);
        if(slot!=destination)bag.removeItem(slot,1);
        bag.setItem(destination,needle);
        bag.setChanged();
        p.inventoryMenu.broadcastChanges();
        return true;
    }

    private static @Nullable NumberNineMap held(ServerPlayer p){
        var map=NumberNine.survey(p);
        if(map==null || !matches(map,p.getMainHandItem())){
            p.sendOverlayMessage(words("stray"));
            return null;
        }
        if(!NumberNine.ready(p))return null;
        return map;
    }
    static void turn(ServerPlayer p){
        var map=held(p);
        if(map==null)return;
        var needle=p.getMainHandItem();
        if(!p.isSecondaryUseActive()){
            NumberNine.guide(p,map);
            return;
        }
        var next=map.next(side(needle));
        update(p,map,needle,next);
        var at=map.address(next).orElseThrow();
        p.sendOverlayMessage(words("bearing",words("to."+id(next)),at.getX(),at.getY(),at.getZ()));
        p.level().playSound(null,p.blockPosition(),SoundEvents.BOOK_PUT,SoundSource.PLAYERS,.28F,1.55F);
    }
    static boolean reachable(ServerPlayer p,BlockHitResult hit){
        var at=hit.getBlockPos();
        if(hit.getType()!=HitResult.Type.BLOCK || !p.level().isLoaded(at) ||
            !p.level().getWorldBorder().isWithinBounds(at) || !p.isWithinBlockInteractionRange(at,0))return false;
        var start=p.getEyePosition();
        var end=hit.getLocation();
        if(!Double.isFinite(end.distanceToSqr(start)) || end.distanceToSqr(start)>Math.pow(p.blockInteractionRange()+.2,2)
            || Math.abs(end.x-at.getX()-.5)>.501 || Math.abs(end.y-at.getY()-.5)>.501 ||
            Math.abs(end.z-at.getZ()-.5)>.501)return false;
        var ray=p.level().clip(new ClipContext(start,end.add(end.subtract(start).normalize().scale(.035)),
            ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
        return ray.getType()==HitResult.Type.BLOCK && at.equals(ray.getBlockPos());
    }
    private static boolean sandy(ServerLevel l,BlockPos at){
        for(var spot:BlockPos.betweenClosed(at.offset(-2,-1,-2),at.offset(2,0,2))){
            if(!l.isLoaded(spot))continue;
            var b=l.getBlockState(spot);
            if(b.is(Blocks.SAND) || b.is(Blocks.RED_SAND))return true;
        }
        return false;
    }
    /** The two jambs of a Dune Temple each carry a chiseled cap
     * four courses up and a stepped hood to one side. */
    private static boolean portal(ServerLevel l,BlockPos foot){
        for(int y=0;y<4;y++)if(!l.getBlockState(foot.above(y)).is(Blocks.CUT_SANDSTONE))return false;
        if(!l.getBlockState(foot.above(4)).is(Blocks.CHISELED_SANDSTONE))return false;
        for(var face:Direction.Plane.HORIZONTAL){
            var next=foot.above(3).relative(face);
            if(l.isLoaded(next) && l.getBlockState(next).is(Blocks.SMOOTH_SANDSTONE_STAIRS))return true;
        }
        return false;
    }
    private static boolean stone(BlockState b){
        return b.is(Blocks.CUT_SANDSTONE) || b.is(Blocks.CHISELED_SANDSTONE)
            || b.is(Blocks.SANDSTONE_STAIRS) || b.is(Blocks.SMOOTH_SANDSTONE_STAIRS)
            || b.is(Blocks.CUT_RED_SANDSTONE) || b.is(Blocks.CHISELED_RED_SANDSTONE)
            || b.is(Blocks.RED_SANDSTONE_STAIRS) || b.is(Blocks.SMOOTH_RED_SANDSTONE_STAIRS);
    }
    static @Nullable Sign impression(ServerLevel l,BlockPos at){
        if(!l.isLoaded(at))return null;
        var b=l.getBlockState(at);
        if(b.is(Blocks.BELL))return Sign.BELL;
        if(b.is(Blocks.FLOWERING_AZALEA) || b.is(Blocks.FLOWERING_AZALEA_LEAVES))return Sign.BLOSSOM;
        if(b.is(Blocks.BEEHIVE) || b.is(Blocks.BEE_NEST))return Sign.HIVE;
        if(b.is(Blocks.CAMPFIRE) && b.getValue(CampfireBlock.LIT))return Sign.FIRE;
        if(!stone(b) || !sandy(l,at))return null;
        if(portal(l,at))return Sign.TEMPLE;
        var biome=l.getBiome(at);
        return biome.is(Biomes.DESERT) || biome.is(Biomes.BADLANDS) || biome.is(Biomes.ERODED_BADLANDS)
            || biome.is(Biomes.WOODED_BADLANDS)?Sign.STEP:null;
    }
    static void press(ServerPlayer p,BlockHitResult hit){
        if(!p.isSecondaryUseActive() || !reachable(p,hit))return;
        var map=held(p);
        if(map==null)return;
        var at=hit.getBlockPos();
        var sheet=p.getOffhandItem();
        if(map.step()==Step.READ && sheet.isEmpty()){
            if(p.level().getBlockState(at).getCollisionShape(p.level(),at).isEmpty()){
                p.sendOverlayMessage(words("solid"));return;
            }
            var next=map.mark(at);
            NumberNine.save(p,next);
            update(p,next,p.getMainHandItem(),Bearing.PIN);
            p.sendOverlayMessage(words("pin",at.getX(),at.getY(),at.getZ()));
            p.level().playSound(null,at,SoundEvents.BOOK_PUT,SoundSource.PLAYERS,.34F,1.3F);
            return;
        }
        if(map.step()!=Step.FIELD && (map.requested().isEmpty() || map.copy().isPresent())){
            NumberNine.guide(p,map);return;
        }
        if(!sheet.is(Items.PAPER) || sheet.isEmpty() || !sheet.getComponentsPatch().isEmpty()){
            p.sendOverlayMessage(words("paper"));return;
        }
        if(!map.far(at)){p.sendOverlayMessage(words("far"));return;}
        var sign=impression(p.level(),at);
        var next=sign==null?map:map.trace(sign,at,RoadTale.day(p),p.level().getGameTime());
        if(next==map){
            p.sendOverlayMessage(map.requested().isEmpty()?words("wrong"):words("wrong_card",
                words("sign."+id(map.requested().get()))));return;
        }
        sheet.shrink(1);
        NumberNine.save(p,next);
        update(p,next,p.getMainHandItem(),next.step()==Step.READ?Bearing.PILLOW:Bearing.HUT);
        p.sendSystemMessage(words("press."+id(sign),at.getX(),at.getZ()));
        p.level().playSound(null,at,SoundEvents.BOOK_PAGE_TURN,SoundSource.PLAYERS,.55F,.79F);
    }
}
