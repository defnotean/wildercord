package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.LostMail.*;

/** The first sixteen bits record letters copied by the reader, the next
 * four record replies. A route can begin in any ward, in any order. */
public final class HighLetters {
    private HighLetters(){}
    private static final class Data {
        static final AttachmentType<Integer> ROUTE=AttachmentRegistry.create(Wildercord.id("high_letters"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> FLIGHT=AttachmentRegistry.create(Wildercord.id("pigeon_clock"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static int letters(Player p){return p.getAttachedOrElse(Data.ROUTE,0);}
    public static long flight(Player p){return p.getAttachedOrElse(Data.FLIGHT,0L);}
    public static boolean delivered(int card,int ward){return (card&1<<(16+ward))!=0;}
    public static int read(int card,int ward){return Integer.bitCount(card>>4*ward&15);}
    public static boolean complete(int card){return (card&0xfffff)==0xfffff;}

    static int receive(int card,int office,boolean reply){
        if(!reply)return card|1<<office;
        int ward=office/4;
        if(read(card,ward)!=4 || PUZZLES.get(ward).recipient()!=office%4)return card;
        return card|1<<(16+ward);
    }
    /** Ironworks, scholars, pilots, drapers, ironworks. */
    static int destination(int office){
        int next=switch(office/4){case 0->1;case 1->3;case 3->2;default->0;};
        return next*4+office%4;
    }

    private static String route(Loft h,ServerPlayer p,OathholdOrigin.Origin city){
        int x=h.x()+city.originX(),z=h.z()+city.originZ();
        int dx=x-p.getBlockX(),dz=z-p.getBlockZ();
        String way=(Math.abs(dz)>8?dz<0?"north":"south":"")+(Math.abs(dx)>8?dx<0?"west":"east":"");
        return h.sign()+" · "+h.writer()+"  "+(way.isEmpty()?"above this shop":way)+
            "  ("+x+", "+(city.baseY()+h.boxY()-1)+", "+z+")";
    }
    static String status(ServerPlayer p){
        int k=letters(p);
        if(complete(k))return "\nRoof post · Hold a feather at a brass box for a passage clockwise.";
        if(k==0)return "\nRoof post · Look for a white envelope on a shop. Try /adventurer post.";
        return "\nRoof post · "+Integer.bitCount(k&65535)+"/16 copied · "+Integer.bitCount(k>>16)+
            "/4 replied · /adventurer post";
    }

    static int directions(ServerPlayer p){
        var city=OathholdLaw.findContainingCity(p.level(),p.blockPosition()).orElse(null);
        if(city==null){
            tell(p,"Visit the roof post in Oathhold. Each shop hangs a white envelope outside, to the left of the trade sign.");
            return 0;
        }
        int card=letters(p);
        int ward=(p.getX()>city.originX()?1:0)+(p.getZ()>city.originZ()?2:0);
        if(!complete(card))for(int i=0;i<3 && delivered(card,ward);i++)ward=destination(ward*4)/4;
        var q=PUZZLES.get(ward);
        tell(p,"Roof post   ·   "+q.ward()+"   ·   "+q.title()+"\n"+
            (complete(card)?"Hold a feather at a perch. Crouch to take passage.":read(card,ward)==4?
            q.question()+" Crouch and tap their box.":"Look for a white envelope on the shop. Take the stairs beside the door all the way up. Tap the brown box with a bare hand."));
        for(int i=4*ward;i<4*ward+4;i++){
            var h=OFFICES.get(i);
            boolean got=(card&1<<i)!=0;
            p.sendSystemMessage(Component.literal((got?"◆  ":"◇  ")+route(h,p,city)).withStyle(got?ChatFormatting.AQUA:ChatFormatting.GOLD));
        }
        return 1;
    }
    private static void tell(ServerPlayer p,String message){
        p.sendSystemMessage(Component.literal(message).withStyle(ChatFormatting.GOLD));
    }

    private static void answer(ServerPlayer p,int ward,int next){
        var q=PUZZLES.get(ward);
        tell(p,q.title()+"   ·   "+q.reply());
        McEntities.placeItemBackInInventory(p,new ItemStack(Items.FEATHER,4));
        var gift=switch(ward){
            case 0 -> new ItemStack(Items.DIAMOND,4);
            case 1 -> new ItemStack(Items.EXPERIENCE_BOTTLE,24);
            case 2 -> new ItemStack(Items.EMERALD,24);
            default -> new ItemStack(Items.NAUTILUS_SHELL,8);
        };
        McEntities.placeItemBackInInventory(p,gift);
        p.giveExperiencePoints(70);
        if(!complete(next)){
            tell(p,"The next quarter has mail for you. See /adventurer post.");
            return;
        }
        var boot=new ItemStack(Items.DIAMOND_BOOTS);
        boot.set(DataComponents.CUSTOM_NAME,Component.literal("Across the Tiles").withStyle(ChatFormatting.GOLD));
        var enchants=p.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        boot.enchant(enchants.getOrThrow(Enchantments.FEATHER_FALLING),4);
        boot.enchant(enchants.getOrThrow(Enchantments.DEPTH_STRIDER),3);
        boot.enchant(enchants.getOrThrow(Enchantments.UNBREAKING),3);
        boot.enchant(enchants.getOrThrow(Enchantments.MENDING),1);
        McEntities.placeItemBackInInventory(p,boot);
        p.giveExperiencePoints(140);
        tell(p,"Sixteen letters   ·   Lou sends you Len's old walking boots. The brass boxes will carry you now. Hold a feather at any of them. Crouch to ride the next wind.");
    }

    private static boolean box(ServerPlayer p,BlockPos slab){
        return p.level().getBlockState(slab).is(DARK_OAK_SLAB)
            && p.level().getBlockState(slab.below()).is(GILDED_BLACKSTONE);
    }

    private static void ride(ServerPlayer p,OathholdOrigin.Origin city,int i){
        if(!complete(letters(p))){
            tell(p,"Four replies open the wind road. Tap with a bare hand for the post.");
            return;
        }
        int next=destination(i);
        var h=OFFICES.get(next);
        if(!p.isSecondaryUseActive()){
            tell(p,"Passage to "+route(h,p,city)+". Crouch and tap with the feather to travel.");
            return;
        }
        if(p.isPassenger() || p.isVehicle() || p.isSleeping() || OathholdLaw.isWanted(p)){
            tell(p,"Travel on your own two feet, with a clear name.");
            return;
        }
        var level=p.level();
        var target=new BlockPos(city.originX()+h.x(),city.baseY()+h.boxY()-1,city.originZ()+h.z());
        var marker=target.offset(4*h.turn(),1,h.turn());
        if(!level.getWorldBorder().isWithinBounds(target) || !box(p,marker)
                || !level.getBlockState(target.below()).isFaceSturdy(level,target.below(),Direction.UP)
                || !level.getBlockState(target).isAir() || !level.getBlockState(target.above()).isAir()
                || !level.noCollision(p,p.getBoundingBox().move(target.getX()+.5-p.getX(),target.getY()-p.getY(),target.getZ()+.5-p.getZ()))){
            tell(p,"No safe landing at "+h.sign()+".");
            return;
        }
        if(!p.teleportTo(level,target.getX()+.5,target.getY(),target.getZ()+.5,Set.of(),
            h.turn()>0?-76:104,0,false))return;
        p.resetFallDistance();
        level.playSound(null,target,SoundEvents.ELYTRA_FLYING,SoundSource.PLAYERS,.55F,1.07F);
        level.sendParticles(ParticleTypes.END_ROD,target.getX()+.5,target.getY()+1,target.getZ()+.5,14,.5,.6,.5,.02);
        tell(p,h.sign()+"   ·   "+h.bird()+" is waiting.");
    }

    static InteractionResult tap(ServerPlayer p,BlockPos at){
        var held=p.getMainHandItem();
        if(!p.isAlive() || p.isSpectator() || !at.closerToCenterThan(p.position(),5.75)
            || (!held.isEmpty() && !held.is(Items.FEATHER)))return InteractionResult.PASS;
        var level=p.level();
        var city=OathholdLaw.findContainingCity(level,at).orElse(null);
        if(city==null)return InteractionResult.PASS;
        var marker=level.getBlockState(at).is(GILDED_BLACKSTONE)?at.above():at;
        for(int i=0;i<OFFICES.size();i++){
            Loft h=OFFICES.get(i);
            if(city.originX()+h.boxX()!=marker.getX() || city.originZ()+h.boxZ()!=marker.getZ()
                || city.baseY()+h.boxY()!=marker.getY() || !box(p,marker))continue;
            if(held.is(Items.FEATHER)){
                ride(p,city,i);
                return InteractionResult.SUCCESS;
            }
            int ward=i/4,old=letters(p);
            var story=PUZZLES.get(ward);
            boolean reply=p.isSecondaryUseActive();
            int next=receive(old,i,reply);
            if(next!=old){
                p.setAttached(Data.ROUTE,next);
                p.setAttached(Data.FLIGHT,level.getGameTime()<<5|i+1);
                level.playSound(null,marker,SoundEvents.PARROT_FLY,SoundSource.NEUTRAL,.8F,1.25F);
                if(reply)answer(p,ward,next);
                else p.giveExperiencePoints(12);
            }
            if(!reply){
                tell(p,h.bird()+"   ·   "+h.writer()+" writes\n"+h.page());
                level.playSound(null,marker,SoundEvents.BOOK_PAGE_TURN,SoundSource.BLOCKS,.75F,1.2F);
            }
            if(delivered(next,ward)){
                if(old==next)tell(p,complete(next)?"Bring a feather here for passage to "+OFFICES.get(destination(i)).sign()+".":
                    "This reply went to "+OFFICES.get(4*ward+story.recipient()).writer()+". See /adventurer post.");
            }else if(read(next,ward)==4){
                tell(p,(reply?h.bird()+" nudges your envelope back. ":"")+story.question()+" Crouch and tap that box. /adventurer post lists the four addresses.");
            }else tell(p,story.ward()+"   ·   "+read(next,ward)+"/4 copied. Tap with a bare hand while standing. See /adventurer post for addresses.");
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
