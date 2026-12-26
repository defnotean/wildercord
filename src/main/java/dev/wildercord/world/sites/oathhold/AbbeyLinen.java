package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.Daybreak.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class AbbeyLinen {
    private AbbeyLinen(){}
    private static final class Data {
        static final AttachmentType<Long> LAST=AttachmentRegistry.create(Wildercord.id("abbey_honey"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();}
    private static final int INK=128,STAMPS=3*INK;
    public static int count(int book){return (book&PROOF)!=0?3:(book&STAMPS)/INK;}
    /** Type is reversed. The child remembers a wave, a bell and a blanket. */
    public static int stamp(int i){return i==0?1:i==1?0:2;}
    static int press(int book,int mark){
        if((book&MEND)==0 || (book&PROOF)!=0 || mark<0 || mark>2)return book;
        int step=count(book),clean=book&~STAMPS;
        if(mark!=stamp(step))return clean;
        return clean|(step==2?PROOF:INK*(step+1));
    }
    private static void steam(ServerPlayer p,BlockPos at){
        p.level().sendParticles(ParticleTypes.END_ROD,at.getX()+.5,at.getY()+1.136,at.getZ()+.5,9,.157,.066,.157,.029);
    }
    static InteractionResult use(ServerPlayer p,BlockPos at){
        var level=p.level();
        if(!level.getBlockState(at).is(GILDED_BLACKSTONE) || !level.getBlockState(at.below()).is(RoyalMasonry.BRASS)
                || p.isSpectator() || !p.isAlive() || !at.closerToCenterThan(p.position(),5.5))return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(level,at).orElse(null);
        if(city==null || at.getY()!=city.baseY()+1)return InteractionResult.PASS;
        int x=at.getX()-city.originX(),z=at.getZ()-city.originZ(),b=pages(p);
        var stack=p.getMainHandItem();
        if(x==87 && z==-576){
            if(!stack.isEmpty() && !stack.is(WOOL.white().asItem()))return InteractionResult.PASS;
            if((b&PATCH)==0 || (b&MEND)!=0){trail(p);return InteractionResult.SUCCESS;}
            if(!ItemStack.isSameItemSameComponents(stack,new ItemStack(WOOL.white().asItem()))){
                say(p,"Sen   ·   One plain white wool. Touch the gold stone at the looms, beside the washing pool to the north. Bring the wool here.");
                return InteractionResult.SUCCESS;
            }
            stack.consume(1,p);
            write(p,b|MEND);
            p.giveExperiencePoints(42);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.GOLDEN_CARROT,7));
            level.playSound(null,at,SoundEvents.WOOL_PLACE,SoundSource.BLOCKS,.98F,.78F);
            steam(p,at);
            say(p,"Sen   ·   There's writing under this patch. She drew the flood, then the bell, then the blanket. Look where the ink ran through!");
            trail(p);
            return InteractionResult.SUCCESS;
        }
        if(!stack.isEmpty())return InteractionResult.PASS;
        if(x==82 && z==-605){
            if((b&PATCH)==0 || (b&MEND)!=0)trail(p);
            else if((b&FLEECE)==0){
                write(p,b|FLEECE);
                McEntities.placeItemBackInInventory(p,new ItemStack(WOOL.white().asItem()));
                steam(p,at);
                say(p,"A block of soft white wool from the linen yard. Sen is at the sewing basket just south of here.");
            }else say(p,"The hook is bare. Sen needs one plain block of white wool for the blanket.");
            return InteractionResult.SUCCESS;
        }
        if(x==88 && z==-549){
            long day=Math.floorDiv(level.getOverworldClockTime(),24000);
            if(day>p.getAttachedOrElse(Data.LAST,Long.MIN_VALUE)){
                p.setAttached(Data.LAST,day);
                McEntities.placeItemBackInInventory(p,new ItemStack(Items.HONEY_BOTTLE));
                steam(p,at);
                say(p,"Orris   ·   A spoonful for the night watch and the rest for yourself. Come again tomorrow.");
            }else say(p,"Orris   ·   They're still working. They have to eat too.");
            return InteractionResult.SUCCESS;
        }
        if(x!=-87 || z< -585 || z> -583)return InteractionResult.PASS;
        if((b&MEND)==0 || (b&PROOF)!=0){trail(p);return InteractionResult.SUCCESS;}
        int result=press(b,-583-z),n=count(result);
        write(p,result);
        level.playSound(null,at,SoundEvents.BOOK_PAGE_TURN,SoundSource.BLOCKS,.76F,.74F+n*.243F);
        if(n==3){
            steam(p,at);
            p.giveExperiencePoints(87);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.EXPERIENCE_BOTTLE,7));
            say(p,"Cal   ·   Here. Read the mirror writing. 'Seven boats home. All living.' Underneath, a blue thumbprint. Put this in your journal. Nessa must see it first.");
            trail(p);
        }else if(n==0)say(p,"Cal   ·   I washed the type. Tide first. Look for the blue wave in the middle. Then the bell on the left and the patch on the right.");
        else say(p,n==1?"Water swirls across the sheet.   ·   1 / 3":"You can make out the bell.   ·   2 / 3");
        return InteractionResult.SUCCESS;
    }
}
