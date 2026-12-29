package dev.wildercord.content;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Utterance;
import dev.wildercord.folk.RoadHand;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Two routes to the same miracle. The bedside state and unpaid helpers
 * belong to this pen. The costly vow belongs to one living visitor only. */
public final class SacredPigQuest {
    public static final String PRIEST_TAG="wildercord_sacred_pig_priest";
    public static final String PIG_TAG="wildercord_sacred_pig";
    public static final String DONE_TAG="wildercord_sacred_pig_done";
    public static final int PRIEST=4;
    private static final String HOME="wildercord.pen.",HELP="wildercord.tended.";
    private static final AttachmentType<Integer> COSTUME=AttachmentRegistry.create(
        Wildercord.id("sacred_house"),b->b.syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
    private static final AttachmentType<Buttercup.Promise> VOW=AttachmentRegistry.create(
        Wildercord.id("sacred_promise"),b->{});
    private static final Map<Villager,List<BlockPos>> WORK=new WeakHashMap<>();
    private SacredPigQuest(){}

    public static net.minecraft.network.chat.MutableComponent text(String key,Object... args){return Component.translatable("message.wildercord.sacred_pig."+key,args);}
    public static int look(LivingEntity subject){
        return subject instanceof Villager || subject instanceof Pig ? subject.getAttachedOrElse(COSTUME,-1):-1;
    }

    public static void init(){
        ServerEntityEvents.ENTITY_LOAD.register((e,level)->{
            if(e instanceof Villager priest && e.entityTags().contains(PRIEST_TAG)){
                priest.setAttached(COSTUME,PRIEST);
                WORK.put(priest,List.of());
                var pen=anchor(priest);
                if(!pen.isEmpty()){
                    var stops=new java.util.ArrayList<BlockPos>();
                    for(var s:pen.substring(HOME.length()).split("_")){
                        try{stops.add(BlockPos.of(Long.parseLong(s)));}
                        catch(NumberFormatException invalid){return;}
                    }
                    if(stops.size()==5)WORK.put(priest,List.copyOf(stops));
                }
            }else if(e instanceof Pig patient && e.entityTags().contains(PIG_TAG)){
                patient.setAttached(COSTUME,Buttercup.read(e.entityTags()).ordinal());
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((e,level)->{
            if(e instanceof Villager v && WORK.remove(v)!=null)Utterance.stop(v);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(WORK.isEmpty())return;
            WORK.forEach((keeper,stops)->{
                if(!(keeper.level() instanceof ServerLevel level) || level.getServer()!=server)return;
                Utterance.tick(keeper);
                if(server.getTickCount()%20!=0 || keeper.isRemoved() || !keeper.isAlive()
                        || keeper.isSleeping() || stops.isEmpty() || keeper.hurtTime>0)return;
                if(Utterance.speaking(keeper) || level.players().stream().anyMatch(p->
                        p.isAlive() && p.distanceToSqr(keeper)<=36 && FolkTalk.listening(p,keeper) && FolkTalk.inConversation(p))){
                    keeper.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                    keeper.getNavigation().stop();
                    return;
                }
                // Stay on the pen side of the fence during treatment.
                // When well, visit the garden, the gate and the trough.
                long clock=level.getGameTime();
                boolean well=keeper.entityTags().contains(DONE_TAG);
                int n=well?1+(int)((clock/295)%4):clock%420<320?1:2;
                var next=stops.get(n);
                if(!keeper.blockPosition().closerThan(next,1.7)){
                    keeper.getBrain().setMemory(MemoryModuleType.WALK_TARGET,new WalkTarget(next,.53F,0));
                }else if(!well){
                    keeper.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                    keeper.getNavigation().stop();
                    keeper.getLookControl().setLookAt(stops.getFirst().getX()+.5,stops.getFirst().getY()+.5,stops.getFirst().getZ()+.5);
                    // A quiet word to the sick animal is the only public line.
                    // Space it over several bedside rounds and never call across the garden.
                    if(Math.floorMod(clock/20+keeper.getUUID().hashCode(),181)==0){
                        var pig=patient(keeper);
                        if(pig!=null && pig.distanceToSqr(keeper)<=25 && keeper.hasLineOfSight(pig)
                                && stage(keeper,pig)!=Buttercup.WELL)
                            Utterance.begin(keeper,pig,null,"pella/together",Utterance.QUIET);
                    }
                }
            });
        });
        UseEntityCallback.EVENT.register((player,level,hand,target,hit)->{
            if(hand!=InteractionHand.MAIN_HAND || player.isSpectator() || !(target instanceof LivingEntity person))
                return InteractionResult.PASS;
            int role=look(person);
            if(role<0)return InteractionResult.PASS;
            if(role!=PRIEST && role==Buttercup.WELL.ordinal())return InteractionResult.PASS;
            if(level.isClientSide())return InteractionResult.SUCCESS;
            if(!(player instanceof ServerPlayer p) || !p.isAlive() || !person.isAlive()
                    || p.distanceToSqr(person)>36 || !p.hasLineOfSight(person))return InteractionResult.FAIL;
            if(person instanceof Pig){
                p.sendSystemMessage(text("bed."+Buttercup.read(person.entityTags()).key).withColor(0xffbe9e));
                return InteractionResult.SUCCESS;
            }
            if(!(person instanceof Villager priest))return InteractionResult.PASS;
            var promise=p.getAttached(VOW);
            p.removeAttached(VOW);
            if(promise!=null && p.isShiftKeyDown()){
                if(!offerEverything(p,priest,promise))p.sendSystemMessage(text("cancel").withStyle(ChatFormatting.YELLOW));
                return InteractionResult.SUCCESS;
            }
            // Clients without the conversation channel can still tend
            // the patient one ingredient at a time, with no inventory vow.
            if(!ServerPlayNetworking.canSend(p,FolkTalk.Say.TYPE)){
                var pig=patient(priest);
                var step=stage(priest,pig);
                if(step==Buttercup.WELL)claim(p,priest);
                else if(pig!=null && p.isShiftKeyDown() && p.getMainHandItem().is(ingredient(step))){
                    if(tend(p,priest,step.offer()))step=stage(priest,pig);
                }
                p.sendSystemMessage(text(step==Buttercup.WELL?"done":pig==null?"absent":step.key));
                if(step!=Buttercup.WELL && pig!=null)p.sendSystemMessage(text("bridge"));
            }else FolkTalk.greet(p,priest);
            return InteractionResult.SUCCESS;
        });
    }

    private static String anchor(LivingEntity e){
        for(var tag:e.entityTags())if(tag.startsWith(HOME))return tag;
        return "";
    }

    public static Pig patient(Villager keeper){
        var pen=anchor(keeper);
        return keeper.level().getEntitiesOfClass(Pig.class,keeper.getBoundingBox().inflate(14),
                pig->pig.isAlive() && pig.entityTags().contains(PIG_TAG) && pen.equals(anchor(pig)))
            .stream().min(Comparator.comparingDouble(pig->pig.distanceToSqr(keeper))).orElse(null);
    }

    /** A paid priest from an older save can finally wake their patient.
     * An old completion must never create a second payout. */
    public static Buttercup stage(Villager keeper,Pig patient){
        if(keeper.entityTags().contains(DONE_TAG)){
            if(patient!=null && !patient.entityTags().contains(DONE_TAG))wake(patient,Buttercup.WELL);
            return Buttercup.WELL;
        }
        return patient==null?Buttercup.COLD:Buttercup.read(patient.entityTags());
    }

    public static boolean vow(ServerPlayer p,Villager keeper,int offered){
        Pig pig=patient(keeper);
        p.removeAttached(VOW);
        if(pig==null || p.isCreative() || p.isSpectator() || p.containerMenu!=p.inventoryMenu || p.getInventory().isEmpty())return false;
        var step=stage(keeper,pig);
        if(!step.matches(offered))return false;
        p.setAttached(VOW,new Buttercup.Promise(keeper.getUUID(),pig.getUUID(),step,p.level().getGameTime()));
        p.sendSystemMessage(text("line3").withStyle(ChatFormatting.RED));
        p.sendSystemMessage(text("confirm").withStyle(ChatFormatting.YELLOW));
        return true;
    }

    private static boolean offerEverything(ServerPlayer p,Villager keeper,Buttercup.Promise promise){
        var pig=patient(keeper);
        if(pig==null || p.isCreative() || p.isSpectator() || p.containerMenu!=p.inventoryMenu || p.getInventory().isEmpty()
                || !promise.valid(keeper.getUUID(),pig.getUUID(),stage(keeper,pig),p.level().getGameTime()))return false;
        p.getInventory().clearContent();
        p.containerMenu.setCarried(ItemStack.EMPTY);
        p.inventoryMenu.broadcastFullState();
        p.sendSystemMessage(text("complete1").withStyle(ChatFormatting.GOLD));
        finish(p,keeper,pig);
        return true;
    }

    public static Item ingredient(Buttercup step){
        return switch(step){
            case COLD -> Items.CARROT;
            case AWAKE -> Items.HONEY_BOTTLE;
            case STANDING -> Items.GOLDEN_CARROT;
            case WELL -> Items.AIR;
        };
    }

    public static boolean tend(ServerPlayer p,Villager keeper,int offered){
        p.removeAttached(VOW);
        Pig pig=patient(keeper);
        if(pig==null || p.isSpectator() || p.containerMenu!=p.inventoryMenu)return false;
        Buttercup step=stage(keeper,pig);
        if(!step.matches(offered))return false;
        var want=ingredient(step);
        var inventory=p.getInventory().getNonEquipmentItems();
        int left=step.quantity;
        if(inventory.stream().filter(s->s.is(want)).mapToInt(ItemStack::getCount).sum()<left)return false;
        if(!p.isCreative()){
            for(var stack:inventory){
                if(!stack.is(want))continue;
                int n=Math.min(stack.getCount(),left);
                stack.shrink(n);
                left-=n;
                if(left==0)break;
            }
            if(step==Buttercup.AWAKE)give(p,new ItemStack(Items.GLASS_BOTTLE));
            p.getInventory().setChanged();
            p.inventoryMenu.broadcastChanges();
        }
        keeper.addTag(HELP+p.getUUID());
        if(step.next()==Buttercup.WELL)finish(p,keeper,pig);
        else wake(pig,step.next());
        return true;
    }

    private static void give(ServerPlayer p,ItemStack item){
        if(!p.getInventory().add(item))dev.wildercord.compat.McEntities.drop(p,item,false);
    }

    private static void finish(ServerPlayer p,Villager keeper,Pig pig){
        keeper.addTag(DONE_TAG);
        keeper.addTag(HELP+p.getUUID());
        wake(pig,Buttercup.WELL);
        claim(p,keeper);
        p.level().playSound(null,pig.getX(),pig.getY(),pig.getZ(),SoundEvents.BELL_BLOCK,SoundSource.NEUTRAL,.9F,1.45F);
    }

    public static boolean unpaid(ServerPlayer player,Villager keeper){
        return keeper.entityTags().contains(DONE_TAG) && keeper.entityTags().contains(HELP+player.getUUID());
    }

    public static boolean claim(ServerPlayer p,Villager keeper){
        if(!unpaid(p,keeper) || !keeper.removeTag(HELP+p.getUUID()))return false;
        give(p,new ItemStack(WildercordItems.SACRED_PIG_LEFT_NIPPLE));
        p.sendSystemMessage(text("complete2").withColor(0xeac46a));
        p.level().playSound(null,p.getX(),p.getY(),p.getZ(),SoundEvents.PLAYER_LEVELUP,SoundSource.PLAYERS,.5F,1.6F);
        return true;
    }

    private static void wake(Pig pig,Buttercup step){
        pig.addTag(step.mark());
        pig.setAttached(COSTUME,step.ordinal());
        if(step==Buttercup.WELL){
            pig.addTag(DONE_TAG);
            pig.setNoAi(false);
            pig.setHealth(pig.getMaxHealth());
            pig.setCustomName(text("name.well").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if(pig.level() instanceof ServerLevel level){
            level.sendParticles(step==Buttercup.WELL?ParticleTypes.HEART:ParticleTypes.HAPPY_VILLAGER,
                pig.getX(),pig.getY()+.86,pig.getZ(),9,.4,.16,.4,.016);
            pig.playAmbientSound();
        }
    }

    public static void place(WorldGenLevel level,BoundingBox clip,BlockPos bed,BlockPos keeper,
                             BlockPos gate,BlockPos garden,BlockPos trough){
        var id=HOME+bed.asLong()+"_"+keeper.asLong()+"_"+gate.asLong()+"_"+garden.asLong()+"_"+trough.asLong();
        if(clip.isInside(bed)){
            var pig=EntityTypes.PIG.create(level.getLevel(),EntitySpawnReason.STRUCTURE);
            if(pig!=null){
                pig.snapTo(bed.getX()+.5,RoadHand.feet(level,bed),bed.getZ()+.5,180,0);
                pig.finalizeSpawn(level,level.getCurrentDifficultyAt(bed),EntitySpawnReason.STRUCTURE,null);
                pig.setAge(0);
                pig.setCustomName(text("name.cold").withStyle(ChatFormatting.LIGHT_PURPLE));
                pig.addTag(PIG_TAG);
                pig.addTag(id);
                pig.setPersistenceRequired();
                pig.setNoAi(true);
                level.addFreshEntityWithPassengers(pig);
            }
        }
        if(!clip.isInside(keeper))return;
        var v=EntityTypes.VILLAGER.create(level.getLevel(),EntitySpawnReason.STRUCTURE);
        if(v==null)return;
        float yaw=(float)Math.toDegrees(Math.atan2(keeper.getX()-bed.getX(),bed.getZ()-keeper.getZ()));
        v.snapTo(keeper.getX()+.5,RoadHand.feet(level,keeper),keeper.getZ()+.5,yaw,0);
        v.finalizeSpawn(level,level.getCurrentDifficultyAt(keeper),EntitySpawnReason.STRUCTURE,null);
        v.setAge(0);
        v.setCustomName(text("name.pella").withStyle(ChatFormatting.GOLD));
        v.addTag(PRIEST_TAG);
        v.addTag(id);
        v.setHomeTo(keeper.immutable(),7);
        v.setPersistenceRequired();
        level.addFreshEntityWithPassengers(v);
    }
}
