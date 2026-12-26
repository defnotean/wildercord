package dev.wildercord.world.sites.oathhold;

import dev.wildercord.compat.McEntities;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.*;

/** One claim per reader, including on a server where one family
 * wants to be named and the next visitor keeps the list private. */
final class SixWages {
    private SixWages(){}
    private static Choice choose(String text,int page){return new Choice(Component.literal(text),page);}
    private static final Choice MORE=choose("One more question.",0);
    private static Page tell(String words,Choice... options){return new Page(Component.literal(words),0,options);}

    static int sign(int bits){
        return (bits&PROOF)!=0?bits|CLAIM:bits;
    }
    static int release(int bits){
        return (bits&PROOF)!=0?bits|CONSENT:bits;
    }
    static int transfer(int bits,boolean behind){
        return behind && (bits&(PROOF|CLAIM))==(PROOF|CLAIM)?bits|STAMP:bits;
    }
    static int finish(int bits,boolean aloud){
        int needed=PROOF|CLAIM|STAMP|(aloud?CONSENT:0);
        if((bits&PAID)!=0 || (bits&needed)!=needed)return bits;
        return (bits&~OPEN)|PAID|(aloud?OPEN:0);
    }

    static InteractionResult transfer(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isAlive()
                || !pos.closerToCenterThan(p.position(),5.5))return InteractionResult.PASS;
        var level=p.level();
        if(!level.getBlockState(pos).is(GILDED_BLACKSTONE) || !level.getBlockState(pos.below()).is(RoyalMasonry.BRASS))
            return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(city==null || pos.getX()!=city.originX()+87 || pos.getY()!=city.baseY()+1
                || pos.getZ()!=city.originZ()+578)return InteractionResult.PASS;
        int b=pages(p);
        if((b&CLAIM)==0 || (b&STAMP)!=0){
            trail(p);
            return InteractionResult.SUCCESS;
        }
        int corrected=transfer(b,p.getX()>pos.getX()+1.03);
        if(b==corrected){
            say(p,"The six brass markers are on your right. Try reading the account from behind the counter. Touch the stone from the clerk's side.");
            return InteractionResult.SUCCESS;
        }
        write(p,corrected);
        setStrike(p);
        level.playSound(null,pos,SoundEvents.ANVIL_USE,SoundSource.BLOCKS,.61F,1.16F);
        level.sendParticles(ParticleTypes.WAX_ON,pos.getX()+.5,pos.getY()+1.216,pos.getZ()+.5,18,.261,.14,.492,.023);
        say(p,"Six hours in the wrong column. The press falls once. The six marks slide into place on the right. The Exchange owes Nessa a morning.");
        trail(p);
        return InteractionResult.SUCCESS;
    }

    static Page consent(ServerPlayer p){
        int card=pages(p);
        if((card&PROOF)==0)return tell(next(card),MORE);
        if((card&CONSENT)==0){
            write(p,release(card));
            p.giveExperiencePoints(36);
        }
        return tell(HighLetters.delivered(HighLetters.letters(p),2)
            ?"You brought the letter up to Rose Steps. I know you'll be careful with this one. Len signed the green lining himself. Just our names if you speak. Let the rest tell their own stories."
            :"Here, the green lining. Len and I have signed it. You can say our names when you help Nessa. Leave the children's names off. They can tell the story themselves when they're ready.",MORE);
    }

    static Page hearing(ServerPlayer p,int n){
        int card=pages(p);
        if((card&PROOF)==0)return tell(next(card),MORE);
        if((card&PAID)!=0)return tell((card&OPEN)!=0
            ?"Pip's added a turn for Len and Lou. Look for the little green knot on the crossbar. They've got one on the door of their house, too."
            :"They could hear the gulls outside while I counted the boats. When I got to seven someone down there took my brother's hand.",choose("About Rusk's bell.",10),MORE);
        if((card&CLAIM)==0){
            write(p,sign(card));
            return tell("I know that thumbprint! It's Jo's. All seven came back. Will you take my claim to the mint east of the clock? Stand on the clerk's side and touch the gilded stone. Count which side the six hours are on.",MORE);
        }
        if((card&STAMP)==0)return tell(next(card),MORE);
        boolean allowed=(card&CONSENT)!=0;
        if(n==4)return tell("Oh. All six? I can pay for both our lessons. Before I tell them about the bell, what do you think we should do with the name on the coat?",
            choose("Keep the names between us.",5),
            allowed?choose("Show her the signed lining.",6):choose("I'd like to ask Lou first.",7),MORE);
        if(n==7)return tell("The silk house is just west of the clock, across from the mint. She wears a green dress and a blue scarf. Don't worry if she'd rather keep quiet.",MORE);
        if(n==5)return tell("I'll count them home one boat at a time. I won't read any names. Will you stay here beside me while I do it?",
            choose("Yes. Count the boats.",8),choose("Let's think again.",4));
        if(n==6 && allowed)return tell("He's signed it in green so the ink wouldn't show. I'll tell them how Len stopped the list going out. Just Len and Lou. Nobody else.",
            choose("Stand with her as she reads.",9),choose("Let's think again.",4));
        boolean aloud=n==9;
        if(n!=8 && !aloud)return tell(next(card),MORE);
        int result=finish(card,aloud);
        if(result==card)return tell(next(card),MORE);
        write(p,result);
        dev.wildercord.pet.RuskBell.award(p);
        p.giveExperiencePoints(360);
        McEntities.placeItemBackInInventory(p,new ItemStack(Items.EMERALD,6));
        McEntities.placeItemBackInInventory(p,new ItemStack(Items.GOLDEN_APPLE,2));
        p.level().playSound(null,p.blockPosition(),SoundEvents.BELL_RESONATE,SoundSource.PLAYERS,.86F,.942F);
        say(p,"Buy Back the Morning   ·   Six emeralds, two golden apples and the little brass bell off Rusk's collar.");
        return tell(aloud?
            "Lou stands up. Somebody at the far end calls Len's name. Across the water a lamp answers. Nessa folds six coins into the toe of her stocking and takes your hand."
            :"One. Two. Three. At seven you hear a spoon fall. Then everyone calls the names of the boats. Nessa counts her coins twice and puts one away for cheese.",MORE);
    }
}
