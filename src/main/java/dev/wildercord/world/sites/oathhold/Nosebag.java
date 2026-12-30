package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Variant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Every rider has a separate book. The lowest eight bits are the bags
 * prepared for the next start. Bits 8..10 count consecutive wheel pins.
 * The two winner flags are mutually exclusive and survive death. */
public final class Nosebag {
    private Nosebag(){}
    private static final class Data {
        static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(Wildercord.id("oathhold_racing"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> TURN=AttachmentRegistry.create(Wildercord.id("coach_axle"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    private static final int WHITE=2048,INK=4096;
    private static final String[] CARPETS={"red","green","white","blue"};
    private static final String[] WORDS={
        "Inkblot will throw his head if you touch the white patch. Our last groom used to hide a sugar lump there.",
        "Button will follow you anywhere in a hat. We have lost three.",
        "The finish rope used to frighten her. Yesterday she waited for the others on the far side.",
        "Look under the straw and you will find every brass spoon in the court.",
        "When we opened the doors she went straight back to the dock. A ferryman had her sister on the other bank.",
        "Don't let the name fool you. He once led a boat for five miles along the towpath.",
        "She came back carrying the bell girl's coat. There was a meal ticket in the lining. We still owe her that lunch.",
        "He was the only one to turn downhill. Six children made the trip back hanging onto his tail."};
    static void init(){Data.init();}
    public static int book(Player p){return p.getAttachedOrElse(Data.BOOK,0);}
    public static int count(int record){return Integer.bitCount(record&255);}
    public static int wheels(int record){return Math.min(record>>8&7,4);}
    public static boolean full(int record){return (record&255)==255 && wheels(record)==4;}
    public static String winner(int record){return (record&WHITE)!=0?"Rushlight":(record&INK)!=0?"Ink":"";}
    public static long turn(Player p){return p.getAttachedOrElse(Data.TURN,0L);}

    public static String runner(int i){return RedStables.NAMES[i];}

    public static Item ration(int i){
        return switch(i){case 1,6->Items.APPLE;case 0,3->Items.SUGAR;case 4->Items.GOLDEN_CARROT;default->Items.WHEAT;};
    }
    static int next(int old,int pin){
        int n=wheels(old);
        if(n==4)return old;
        return old&~1792 | (pin==n?n+1:pin==0?1:0)<<8;
    }
    static int pin(int x,int z){
        if(Math.abs(x+696)!=3 || Math.abs(z-65)!=2)return -1;
        return x< -696?z<65?0:2:z<65?3:1;
    }

    static void notes(OathholdCanvas c){
        c.lecternBook(-648,1,-82,Direction.SOUTH,"Eight Nosebags","Garrick, stablemaster",List.of(
            "Fill a bag for every runner. Tap the orange brick to the left of each pair of gates to hear the order. Come back with the food in hand and tap again.",
            "My whole list is two apples, two lumps of sugar, three wheat and one golden carrot. A baker will give you the carrot for winning the first round. Crouch to ask with an empty hand.",
            "When every bag is full I have a saddle for you. Tulip needs a hand with the wheels of the cup coach across the avenue. Look for the blue tents."));
        c.lecternBook(-714,1,-79,Direction.SOUTH,"By the Gate","Pip, second groom",List.of(
            "I sit by the gates to keep the runners company. If they hear one whinny they all think the others are being fed.",
            "When you meet the black one by the last silk, ask him why there is flour on the far side of the mill wall. His face is a picture."));
        c.lecternBook(-675,8,-85,Direction.NORTH,"Three Small Saddles","Captain Ida",List.of(
            "The girls who raced last summer are big enough to ride the long course now. I've sent them to live with the sword schools. They have been doing their cuts on horseback.",
            "In the straw they left a drawing of the city from the top of the aqueduct. Three boats on one side of the bridge, three on the other and the coach right in the middle."));
        c.lecternBook(-703,1,-66,Direction.EAST,"The Copper Shoe","Ro, farrier",List.of(
            "My brother heard hammering on the windows. The water was nearly up to my chin and there wasn't a piece of iron in reach.",
            "It was Button. The new copper shoe slid clean through the pane. I have worn one of those nails in my coat ever since."));
    }

    static boolean control(BlockState b){
        return b.is(Blocks.CHISELED_RESIN_BRICKS) || b.is(Blocks.GOLD_BLOCK) || b.is(Blocks.BELL);
    }
    static InteractionResult use(ServerPlayer p,BlockPos pos,BlockState state){
        var level=p.level();
        if(!p.isAlive() || p.isSpectator() || !pos.closerToCenterThan(p.position(),5.6)
            || !level.getBlockState(pos.below()).is(Blocks.GILDED_BLACKSTONE))return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(city==null)return InteractionResult.PASS;
        int x=pos.getX()-city.originX(),y=pos.getY()-city.baseY(),z=pos.getZ()-city.originZ();
        if(y==1 && z==-82 && state.is(Blocks.CHISELED_RESIN_BRICKS)){
            for(int i=0;i<8;i++)if(x==RedStables.stall(i)-2){
                feed(p,pos,i);
                return InteractionResult.SUCCESS;
            }
        }
        if(y!=2 || !p.getMainHandItem().isEmpty())return InteractionResult.PASS;
        int i=pin(x,z);
        if(i>=0 && state.is(Blocks.GOLD_BLOCK)){
            strike(p,pos,i);
            return InteractionResult.SUCCESS;
        }
        if(z==80 && (x==-669 || x==-655) && state.is(Blocks.BELL)){
            offer(p,pos,x==-669);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static void hint(ServerPlayer p,String words){
        p.sendOverlayMessage(Component.literal(words).withStyle(ChatFormatting.GOLD));
    }

    private static void feed(ServerPlayer p,BlockPos pos,int i){
        int old=book(p);
        String name=runner(i);
        if((old&1<<i)!=0){
            hint(p,name+"   ·   Ready to start   "+count(old)+"/8");
            return;
        }
        ItemStack hand=p.getMainHandItem();
        var expected=new ItemStack(ration(i));
        if(hand.isEmpty() || !ItemStack.isSameItemSameComponents(hand,expected)){
            hint(p,name+"   ·   "+expected.getHoverName().getString()+"   ·   "+count(old)+"/8");
            return;
        }
        hand.consume(1,p);
        int record=old|1<<i;
        p.setAttached(Data.BOOK,record);
        p.giveExperiencePoints(8);
        p.sendSystemMessage(Component.literal(name+"   ·   "+WORDS[i]).withStyle(ChatFormatting.AQUA));
        p.level().playSound(null,pos,SoundEvents.HORSE_EAT,SoundSource.NEUTRAL,.82F,.9F+i*.046F);
        var stalls=new AABB(pos).expandTowards(5,3,-9);
        for(var m:p.level().getEntitiesOfClass(Horse.class,stalls,h->h.hasCustomName() && h.getName().getString().equals(name))){
            m.getLookControl().setLookAt(p,45,28);
            m.setEating(true);
            p.level().sendParticles(ParticleTypes.HEART,m.getX(),m.getEyeY()+.37,m.getZ(),5,.28,.21,.33,.022);
        }
        if(count(record)==8){
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.SADDLE));
            p.sendSystemMessage(Component.literal("Garrick   ·   Keep that saddle. See Tulip by the cup coach, south of the avenue.")
                .withStyle(ChatFormatting.GOLD));
        }
        hint(p,count(record)+"/8   ·   "+name+" is ready.");
    }
    private static void strike(ServerPlayer p,BlockPos pos,int i){
        int old=book(p),record=next(old,i);
        int n=wheels(record);
        p.setAttached(Data.TURN,(p.level().getGameTime()<<3)|i+1);
        p.level().playSound(null,pos,SoundEvents.ANVIL_LAND,SoundSource.BLOCKS,.29F,.62F+n*.31F);
        if(old!=record)p.setAttached(Data.BOOK,record);
        if(n<4){
            hint(p,(n==0?"That one came loose. Start on red.":n==1?"First pin   ·   Cross diagonally.":
                n==2?"Second pin   ·   Stay on this side.":"Third pin   ·   Cross diagonally again."));
            return;
        }
        hint(p,"The coach runs true.   ·   "+CARPETS[i]+"   ·   4/4");
        if(wheels(old)<4){
            p.giveExperiencePoints(96);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.DIAMOND_HORSE_ARMOR));
            p.sendSystemMessage(Component.literal("Tulip   ·   Wear these colors. Once you earn all five laurels and feed the runners, " +
                "come to the two gold bells east of the coach.").withStyle(ChatFormatting.GOLD));
            p.level().sendParticles(ParticleTypes.END_ROD,pos.getX()+.5,pos.getY()+1.4,pos.getZ()+.5,
                32,.31,.44,.39,.071);
        }
    }

    private static void offer(ServerPlayer p,BlockPos bell,boolean white){
        int record=book(p);
        int n=Integer.bitCount(TournamentPrizes.tally(p).won()&31);
        String name=white?"Rushlight":"Ink";
        if(!winner(record).isEmpty()){
            hint(p,winner(record)+" has already joined you.");
            return;
        }
        if(n!=5 || !full(record)){
            hint(p,name+"   ·   "+n+"/5 laurels   "+count(record)+"/8 nosebags   "+wheels(record)+"/4 pins");
            return;
        }
        if(!p.isSecondaryUseActive()){
            p.sendSystemMessage(Component.literal(name+(white?"   ·   Fleet on a long road.":"   ·   Clears the highest hedges.")+
                " Crouch and ring to take this horse. The other stays here.").withStyle(ChatFormatting.GOLD));
            return;
        }
        var level=p.level();
        var horse=EntityTypes.HORSE.create(level,EntitySpawnReason.MOB_SUMMONED);
        if(horse==null)return;
        BlockPos pos=bell.offset(0,-1,5);
        horse.snapTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,180,0);
        if(!level.getBlockState(pos.below()).is(white?Blocks.WOOL.red():Blocks.WOOL.blue())
                || !level.noCollision(horse) || !level.getEntities(horse,horse.getBoundingBox(),
                    e->e.isAlive() && !e.isSpectator() && e instanceof net.minecraft.world.entity.LivingEntity).isEmpty()){
            hint(p,"Clear a space in the middle of the silk stall.");
            return;
        }
        horse.finalizeSpawn(level,level.getCurrentDifficultyAt(pos),EntitySpawnReason.MOB_SUMMONED,null);
        horse.setComponent(DataComponents.HORSE_VARIANT,white?Variant.WHITE:Variant.BLACK);
        horse.setCustomName(Component.literal(name));
        horse.setPersistenceRequired();
        horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(white?.364:.304);
        horse.getAttribute(Attributes.MAX_HEALTH).setBaseValue(white?32:38);
        horse.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(white?.87:1.13);
        horse.setHealth(horse.getMaxHealth());
        horse.tameWithName(p);
        horse.setItemSlot(EquipmentSlot.SADDLE,new ItemStack(Items.SADDLE));
        if(!level.addFreshEntity(horse))return;
        p.setAttached(Data.BOOK,record|(white?WHITE:INK));
        level.playSound(null,pos,SoundEvents.HORSE_SADDLE.value(),SoundSource.NEUTRAL,1,.87F);
        p.sendSystemMessage(Component.literal("Ida   ·   "+name+" is yours. Take the open gate. Ride home by the water.")
            .withStyle(ChatFormatting.GOLD));
    }

    static String status(ServerPlayer p){
        int record=book(p);
        if(record==0 && TournamentPrizes.tally(p).won()==0)return "";
        if(!winner(record).isEmpty())return "\nChampion's mount · "+winner(record);
        return "\nWest stables · "+count(record)+"/8 nosebags under the red eaves · "+wheels(record)+
            "/4 coach pins under blue. Bring all five laurels to the two bells for your mount.";
    }
}
