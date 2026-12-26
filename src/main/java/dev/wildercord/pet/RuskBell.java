package dev.wildercord.pet;

import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.world.sites.oathhold.Daybreak;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Each call is tied to the owner who settled the hearing. The player
 * remembers Rusk on logout. No chunk holds a second copy of him. */
public final class RuskBell extends Item {
    private static final ResourceKey<Item> KEY=ResourceKey.create(Registries.ITEM,Wildercord.id("rusks_bell"));
    public static final RuskBell BELL=Registry.register(BuiltInRegistries.ITEM,KEY,
        new RuskBell(new Item.Properties().setId(KEY).stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    private static final ResourceKey<EntityType<?>> NAME=ResourceKey.create(Registries.ENTITY_TYPE,Wildercord.id("rusk"));
    public static final EntityType<RuskHound> HOUND=Registry.register(BuiltInRegistries.ENTITY_TYPE,NAME,
        EntityType.Builder.<RuskHound>of(RuskHound::new,MobCategory.CREATURE)
            .sized(.626F,.912F).eyeHeight(.717F).clientTrackingRange(7)
            .noSave().noSummon().fireImmune().build(NAME));
    private RuskBell(Properties properties){super(properties);}

    public static void init(){
        RuskBond.init();
        FabricDefaultAttributeRegistry.register(HOUND,RuskHound.attributes());
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(server.getTickCount()%16==0)for(var p:server.getPlayerList().getPlayers())escort(p);
        });
        dev.wildercord.net.ServerDisconnects.register((handler,server)->{
            var user=handler.player;
            if(server.isSameThread())remove(user);
            else server.execute(()->remove(user));
        });
        net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AFTER_RESPAWN.register(
            dev.wildercord.aura.Aura.AFTER_COPY,(old,fresh,alive)->{
                remove(old);
                RuskBond.show(fresh);
                if(!alive && RuskBond.of(fresh).walking())RuskBond.findAfterDeath(fresh);
            });
    }

    public static void award(ServerPlayer p){
        if(p.getInventory().countItem(BELL)==0)
            McEntities.placeItemBackInInventory(p,new ItemStack(BELL));
        tell(p,"Rusk's Bell   ·   Ring to call him. Ring again to find a trail. Crouch and ring to send him home.");
    }

    public static String replace(ServerPlayer p){
        if((Daybreak.pages(p)&Daybreak.PAID)==0)return "Let's finish this first.";
        if(p.getInventory().countItem(BELL)>0)return "I hear it in your pack. I should know. I've listened to that thing for two years.";
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            var stack=p.getInventory().getItem(i);
            if(!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack,new ItemStack(Items.COPPER_INGOT))){
                stack.shrink(1);
                p.getInventory().setChanged();
                award(p);
                return "One copper ingot, one new bell. The dent in the side is so he knows it's us.";
            }
        }
        return "Bring a plain copper ingot. There's a spare clapper in the box under the stairs.";
    }

    public static void story(ServerPlayer p){
        var bond=RuskBond.of(p);
        String count=bond.rescues()==0?"No rescues yet.":bond.rescues()==1?"One rescue.":bond.rescues()+" rescues.";
        tell(p,"Rusk   ·   "+bond.trust()+"/7   ·   "+count+" "+(bond.walking()?
            "Pat him to check on him. Crouch and pat to send him home.":"Ring his bell to call him. Lost it? Take one copper ingot to Nessa."));
    }

    static void tell(ServerPlayer owner,String text){
        owner.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.GOLD));
    }

    static void remove(ServerPlayer p){
        var dog=RuskBond.live(p);
        RuskBond.forget(p);
        if(dog!=null && !dog.isRemoved())dog.discard();
    }

    private static boolean arrive(ServerPlayer p,RuskHound dog,boolean move){
        ServerLevel level=p.level();
        var center=p.blockPosition();
        for(int r=1;r<=3;r++)for(int i=0;i<8;i++){
            double theta=Math.toRadians(p.getYRot())+(i<=4?i:i-8)*Math.PI/4;
            int x=center.getX()-(int)Math.round(Math.sin(theta)*r);
            int z=center.getZ()+(int)Math.round(Math.cos(theta)*r);
            for(int dy:new int[]{0,1,-1,2,-2}){
                var at=new BlockPos(x,center.getY()+dy,z);
                if(!level.hasChunkAt(at) || !level.getWorldBorder().isWithinBounds(at)
                        || !safe(level,at))continue;
                var target=Vec3.atBottomCenterOf(at);
                var box=dog.getBoundingBox().move(target.subtract(dog.position()));
                if(!level.noCollision(dog,box) || box.intersects(p.getBoundingBox()))continue;
                dog.getNavigation().stop();
                dog.setDeltaMovement(Vec3.ZERO);
                if(move){
                    dog.teleportTo(target.x,target.y,target.z);
                    dog.setYRot(p.getYRot()+180);
                    dog.resetFallDistance();
                }else dog.snapTo(target,p.getYRot()+180,0);
                dog.setYBodyRot(p.getYRot()+180);
                dog.setYHeadRot(p.getYRot()+180);
                return true;
            }
        }
        return false;
    }

    static boolean safe(ServerLevel level,BlockPos p){
        if(level.isOutsideBuildHeight(p) || !level.hasChunkAt(p))return false;
        var base=p.below();
        var floor=level.getBlockState(base);
        if(level.getBlockState(p.above()).is(Blocks.POWDER_SNOW)
                || level.getFluidState(p.above()).is(FluidTags.LAVA)
                || floor.is(Blocks.CACTUS) || floor.is(Blocks.POWDER_SNOW)
                || floor.is(Blocks.MAGMA_BLOCK) || floor.is(Blocks.CAMPFIRE)
                || floor.is(Blocks.SOUL_CAMPFIRE))return false;
        if(level.getFluidState(p).is(FluidTags.WATER))return level.getBlockState(p).getCollisionShape(level,p).isEmpty();
        return level.getBlockState(p).isAir() && level.getFluidState(p).isEmpty()
            && floor.isFaceSturdy(level,base,Direction.UP);
    }

    private static boolean summon(ServerPlayer p){
        var dog=new RuskHound(HOUND,p.level());
        dog.befriend(p);
        if(!arrive(p,dog,false) || !p.level().addFreshEntity(dog))return false;
        RuskBond.attach(p,dog);
        if(RuskBond.needsSearch(p))dog.trackGrave(p);
        return true;
    }

    private static void escort(ServerPlayer p){
        var bond=RuskBond.of(p);
        if(!bond.walking())return;
        RuskBond.show(p);
        if(!p.isAlive() || p.isSpectator() || p.isRemoved()){
            remove(p);
            return;
        }
        var dog=RuskBond.live(p);
        if(dog==null || !dog.isAlive() || dog.level()!=p.level()){
            remove(p);
            summon(p);
            return;
        }
        if(dog.distanceToSqr(p)>20*20 && !arrive(p,dog,true))remove(p);
    }

    static void sendHome(ServerPlayer p){
        RuskBond.of(p).walk(false).keep(p);
        RuskBond.cancelSearch(p);
        remove(p);
        tell(p,"Rusk heads back to Jo's cushion. He'll hear the bell from there.");
    }

    @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
        if(!(player instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(!p.getItemInHand(hand).is(this) || p.isSpectator() || !p.isAlive())return InteractionResult.PASS;
        if(!RuskBond.canRing(p,level.getGameTime()))return InteractionResult.SUCCESS;
        if((Daybreak.pages(p)&Daybreak.PAID)==0 && !p.isCreative()){
            tell(p,"Seven paper boats   ·   Help Jo's dog on the east pier. Follow the story with /adventurer morning.");
            return InteractionResult.SUCCESS;
        }
        p.level().playSound(null,p.blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.PLAYERS,.431F,1.81F);
        if(p.isShiftKeyDown()){
            if(RuskBond.of(p).walking())sendHome(p);
            else tell(p,"Rusk is asleep on the pier. Ring standing up to call him.");
            return InteractionResult.SUCCESS;
        }
        var dog=RuskBond.live(p);
        if(dog!=null && dog.isAlive() && dog.level()==level){
            if(dog.distanceToSqr(p)>15*15)arrive(p,dog,true);
            dog.ring(p);
            return InteractionResult.SUCCESS;
        }
        remove(p);
        if(summon(p)){
            RuskBond.of(p).walk(true).keep(p);
            tell(p,"Rusk   ·   Give him a fish, hold out a compass for home or ring again to find a trail.");
        }else tell(p,"He can hear you. Give him a little space to land.");
        return InteractionResult.SUCCESS;
    }
}
