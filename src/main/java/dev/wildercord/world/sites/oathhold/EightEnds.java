package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import java.util.UUID;

/** Each arrow has to start at a line. The player may move after
 * release. Only a first impact on its own straw face can score. */
public final class EightEnds {
    private EightEnds(){}
    private record Flight(BlockPos center,UUID archer,int lane,long now){}
    private static final int Y=OathholdOrigin.ACROPOLIS_Y;
    public static final int GOAL=80;
    private static final class Data {
        static final AttachmentType<Flight> SHOT=AttachmentRegistry.create(Wildercord.id("marked_flight"));
        static final AttachmentType<Integer> MARKS=AttachmentRegistry.create(Wildercord.id("eight_ends"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Boolean> CASE=AttachmentRegistry.create(Wildercord.id("loan_bow"),
            b->b.persistent(Codec.BOOL).copyOnDeath());
        static void load(){}
    }
    static void init(){
        Data.load();
        ServerEntityEvents.ENTITY_LOAD.register((e,level)->{
            if(e instanceof AbstractArrow a && !(e instanceof ThrownTrident)
                && e.tickCount==0 && a.getOwner() instanceof ServerPlayer archer)launch(level,archer,a);
        });
    }

    public static int scores(Player p){return p.getAttachedOrElse(Data.MARKS,0);}
    public static int best(int card,int end){return card>>>(end*4)&15;}
    public static int touched(int card){
        int count=0;
        for(int i=0;i<8;i++)if(best(card,i)>0)count++;
        return count;
    }
    public static int total(int card){
        int n=0;
        for(int i=0;i<8;i++)n+=best(card,i);
        return n;
    }
    public static boolean earned(int card){return touched(card)==8 && total(card)>=GOAL;}
    static int improve(int card,int end,int mark){
        if(end<0 || end>=8 || mark>15 || mark<=best(card,end))return card;
        return (card&~(15<<end*4))|(mark<<end*4);
    }
    public static int laneX(int lane){return -85+8*lane;}
    static int station(int x,int y,int z){
        if(y!=Y+1 || z< -164 || z> -161)return -1;
        for(int i=0;i<4;i++)if(Math.abs(x-laneX(i))<=3)return i;
        return -1;
    }

    private static void launch(ServerLevel level,ServerPlayer p,AbstractArrow a){
        if(p.isSpectator() || !p.isAlive() || p.level()!=level || a.distanceToSqr(p)>9)return;
        BlockPos at=p.blockPosition();
        var city=OathholdLaw.findContainingCity(level,at).orElse(null);
        if(city==null)return;
        int lane=station(at.getX()-city.originX(),at.getY()-city.baseY(),at.getZ()-city.originZ());
        if(lane<0)return;
        var center=new BlockPos(city.originX()+laneX(lane),city.baseY()+Y+2,city.originZ()-184);
        if(!level.getBlockState(center.offset(0,-2,20)).is(Blocks.GOLD_BLOCK))return;
        if(!level.getBlockState(center.offset(2,-2,26)).is(Blocks.GILDED_BLACKSTONE))return;
        a.setAttached(Data.SHOT,new Flight(center,p.getUUID(),lane,level.getGameTime()));
    }

    static int points(double x,double y){
        double edge=Math.max(Math.abs(x),Math.abs(y));
        return Math.clamp((int)Math.ceil((1-edge*2)*15),1,15);
    }
    public static void land(ServerLevel level,Projectile arrow,BlockHitResult hit){
        if(!(arrow instanceof AbstractArrow))return;
        var flight=arrow.getAttached(Data.SHOT);
        if(flight==null)return;
        arrow.removeAttached(Data.SHOT);
        if(!(arrow.getOwner() instanceof ServerPlayer p) || !flight.archer.equals(p.getUUID()) ||
            p.level()!=level || !p.isAlive() || p.isSpectator() || level.getGameTime()-flight.now>60)return;
        var face=hit.getBlockPos();
        var offset=face.subtract(flight.center);
        if(hit.getDirection()!=Direction.SOUTH || offset.getZ()!=0 || offset.getY()!=0
            || Math.abs(offset.getX())!=1 || !level.getBlockState(face).is(Blocks.TARGET))return;
        int index=flight.lane*2+(offset.getX()>0?1:0);
        var v=hit.getLocation();
        int mark=points(v.x-face.getX()-.5,v.y-face.getY()-.5);
        int card=scores(p);
        int next=improve(card,index,mark);
        if(card!=next)p.setAttached(Data.MARKS,next);
        String status="Target "+(index+1)+"   ·   "+mark+" / 15   ·   Best "+best(next,index);
        String line="   ·   "+touched(next)+" of 8   ·   "+total(next)+" / 120";
        p.sendOverlayMessage(Component.literal(status+line).withStyle(mark==15?ChatFormatting.GOLD:ChatFormatting.AQUA));
        level.sendParticles(ParticleTypes.END_ROD,v.x,v.y,v.z+.1,3+mark,.11,.09,.1,mark*.004);
        level.playSound(null,face,SoundEvents.NOTE_BLOCK_CHIME.value(),SoundSource.BLOCKS,2,.67F+mark*.085F);
        if(mark==15 || earned(next) && !earned(card)){
            var counter=net.minecraft.world.phys.AABB.encapsulatingFullBlocks(flight.center.offset(-5,-1,23),
                flight.center.offset(6,3,32));
            for(var witness:level.getEntitiesOfClass(OathholdCitizen.class,counter)){
                witness.watchBout(p.position().add(0,1.4,0),3);
            }
        }
        if(earned(next) && !earned(card)){
            var bow=new ItemStack(Items.BOW);
            bow.set(DataComponents.CUSTOM_NAME,Component.literal("The Laundry Line").withStyle(ChatFormatting.GOLD));
            var book=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            bow.enchant(book.getOrThrow(Enchantments.POWER),4);
            bow.enchant(book.getOrThrow(Enchantments.UNBREAKING),3);
            bow.enchant(book.getOrThrow(Enchantments.INFINITY),1);
            McEntities.placeItemBackInInventory(p,bow);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.ARROW,1));
            p.giveExperiencePoints(120);
            p.sendSystemMessage(Component.literal("Lee   ·   Kit said I should give it to someone who could make that shot in the dark. You will do.").withStyle(ChatFormatting.AQUA));
        }
        if(next==-1 && card!=-1){
            p.giveExperiencePoints(100);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
            p.sendSystemMessage(Component.literal("Eight centers   ·   The audience are on their feet.").withStyle(ChatFormatting.GOLD));
        }
    }

    static InteractionResult table(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isAlive() ||
            !pos.closerToCenterThan(p.position(),5.6) || !p.level().getBlockState(pos.below()).is(Blocks.GILDED_BLACKSTONE))
            return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(p.level(),pos).orElse(null);
        if(city==null || city.originZ()-158!=pos.getZ() || city.baseY()+Y+1!=pos.getY())return InteractionResult.PASS;
        int index=pos.getX()-city.originX()+83;
        if(index<0 || index>24 || index%8!=0)return InteractionResult.PASS;
        if(!p.getAttachedOrElse(Data.CASE,false)){
            p.setAttached(Data.CASE,true);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.BOW));
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.ARROW,32));
            p.sendSystemMessage(Component.literal("Lee   ·   Stand on the gold line facing the targets. Try all eight. I keep the best mark on each.").withStyle(ChatFormatting.AQUA));
        }
        int card=scores(p);
        StringBuilder list=new StringBuilder();
        for(int i=0;i<8;i++){
            if(i>0)list.append(i%2==0?"    |    ":"  ");
            list.append(best(card,i)==0?"–":Integer.toString(best(card,i)));
        }
        p.sendSystemMessage(Component.literal("Eight Ends   ·   "+list+"    ·    "+total(card)+" / 120").withStyle(ChatFormatting.GOLD));
        p.sendOverlayMessage(Component.literal(card==-1?"Eight centers   ·   Lee has hung up your card.":earned(card)?"A perfect card earns one last prize.":"Mark all eight and reach eighty for Kit's bow.").withStyle(ChatFormatting.GOLD));
        return InteractionResult.SUCCESS;
    }
}
