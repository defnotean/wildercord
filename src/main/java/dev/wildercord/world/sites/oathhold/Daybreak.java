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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static net.minecraft.world.level.block.Blocks.*;

/** The testimony in the harbour belongs to each listener. The arms are
 * driven by world time. A player may walk away and complete a call later,
 * even in another Oathhold. No timed input is necessary. */
public final class Daybreak {
    private Daybreak(){}
    private static final class Data {
        static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(Wildercord.id("buy_the_morning"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> SCRATCH=AttachmentRegistry.create(Wildercord.id("rusk"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> STRIKE=AttachmentRegistry.create(Wildercord.id("mint_blow"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    public static final int CALL=4,WAKE=8,PATCH=16,FLEECE=32,MEND=64,PROOF=512,PAID=1024;
    public static final int CLAIM=2048,CONSENT=4096,STAMP=8192,OPEN=16384;
    public static final int BEAT=54,PAUSE=87,TURN=BEAT*4+PAUSE;
    private static final int[] SIGNS={0,2,0,1};
    private static final String[] LABEL={"Left","Both","Right"};
    private static final List<String> WITNESSES=List.of(
        "One. We hauled seven people through the skylight. Two of them are still passing a hat for the girl at the bells.",
        "Two. The kettle floated off the stove. There was ice in the cups by the time the boat arrived.",
        "Three. They said the man in grey stole a page from the harbour register. Ask the four ward posts what was written on it.",
        "Seven. I went back because a dog was barking. The rest of her blanket was hanging from a peach tree.",
        "Four. The boy came down through a window with a lamp key in his teeth. Never saw a swimmer go so fast.",
        "Five. The east lamp in the windows of the peach house. It looked as if the sun had come up on the roof.",
        "Six. The tower answered once for each boat that came in. At the end they rang twice. One more boat, one more child."
    );
    static void init(){Data.init();AbbeyLinen.init();}
    public static long wag(Player p){return p.getAttachedOrElse(Data.SCRATCH,-8192L);}
    public static long struck(Player p){return p.getAttachedOrElse(Data.STRIKE,-8192L);}
    static void setStrike(ServerPlayer p){p.setAttached(Data.STRIKE,p.level().getGameTime());}
    public static int pages(Player p){return p.getAttachedOrElse(Data.BOOK,0);}
    static void write(ServerPlayer p,int bits){p.setAttached(Data.BOOK,bits);}
    public static int shown(long time){
        int phase=Math.floorMod(time,TURN);
        return phase<4*BEAT?SIGNS[phase/BEAT]:-1;
    }
    public static boolean arm(long time,int side){
        int k=shown(time);
        return k==1 || k==(side<0?0:2);
    }

    static int press(int pages,int key){
        int i=pages&7;
        if((pages&CALL)!=0 || key<0 || key>2)return pages;
        return (pages&~7)|(key==SIGNS[i]?i+1:0);
    }
    static String next(int book){
        if((book&CALL)==0)return "East pier. Watch the striped arms between the Pearl Hart and Green Bell. Repeat the four lifts on the three stone keys by Kit's book.";
        if((book&WAKE)==0)return "Walk east past the lighthouse. At the seven gold boats, touch the dark stone below the unlit one.";
        if((book&PATCH)==0)return "Across the pier from the lanterns, touch the stone paw beneath the black dog.";
        if((book&MEND)==0)return "Take one white wool to the gold sewing basket at Sen's winter garden, east of the abbey. There's a spare by the wash pool.";
        if((book&PROOF)==0)return "Across the abbey to Brother Cal. Press wave, bell, blanket with an empty hand on the three brass stamps.";
        if((book&PAID)!=0)return (book&OPEN)!=0
            ?"The six hours have been paid. Pip put Len's name in the dance. Catch up with the people who brought the boats home."
            :"The six hours have been paid. Ask Jo what Kit had under his coat. Only the boats have names in the book.";
        if((book&CLAIM)!=0 && (book&STAMP)==0)
            return "East of the Exchange clock. Go behind the mint counter, face west and touch the black stone under the press with an empty hand.";
        if((book&STAMP)!=0){
            if((book&CONSENT)==0)return "The money is ready. Ask Lou at the silk house west of the clock if you can read Len's name, or take the quiet way with Nessa on the balcony.";
            return "Len signed the green silk. Take the six hours to Nessa on the balcony above the supper.";
        }
        return "The Exchange clock, south of the city. Climb either stair beside the supper tables. Show Nessa the proof beneath the gold sun.";
    }
    static StreetNote noteFor(int bits){
        String line=next(bits);
        if((bits&CALL)==0)return new StreetNote(760,2,-4,line);
        if((bits&WAKE)==0)return new StreetNote(920,2,-5,line);
        if((bits&PATCH)==0)return new StreetNote(923,2,4,line);
        if((bits&MEND)==0)return new StreetNote(87,1,-576,line);
        if((bits&PROOF)==0)return new StreetNote(-87,1,-584,line);
        if((bits&PAID)!=0)return (bits&OPEN)!=0?new StreetNote(-2,1,685,line):new StreetNote(915,1,3,line);
        if((bits&CLAIM)!=0 && (bits&STAMP)==0)return new StreetNote(87,1,578,line);
        return new StreetNote(0,8,670,line);
    }
    static int trail(ServerPlayer p){
        var city=OathholdLaw.findContainingCity(p.level(),p.blockPosition()).orElse(null);
        int bits=pages(p);
        var note=noteFor(bits);
        String place="";
        if(city!=null){
            if((bits&STAMP)!=0 && (bits&(CONSENT|PAID))==0){
                place="  Lou ("+(city.originX()-88)+", "+(city.originZ()+584)+")  Nessa";
            }
            place+="  ("+(note.x()+city.originX())+", "+(note.z()+city.originZ())+")";
        }
        say(p,"Buy Back the Morning   ·   "+note.line()+place);
        if((pages(p)&PAID)!=0)dev.wildercord.pet.RuskBell.story(p);
        return 1;
    }
    static void say(ServerPlayer p,String text){
        p.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.GOLD));
    }

    static InteractionResult harbor(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isAlive() ||
                !pos.closerToCenterThan(p.position(),5.5))return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(p.level(),pos).orElse(null);
        if(city==null || pos.getY()!=city.baseY()+2)return InteractionResult.PASS;
        var level=p.level();
        int x=pos.getX()-city.originX(),z=pos.getZ()-city.originZ(),book=pages(p);
        if(x==923 && z==4 && level.getBlockState(pos).is(CHISELED_QUARTZ_BLOCK)
                && level.getBlockState(pos.below()).is(RoyalMasonry.BRASS)){
            if((book&PATCH)!=0 && dev.wildercord.pet.RuskBond.onRoad(p)){
                say(p,"There's still a little dent where Rusk was sitting. Crouch and ring his bell to send him home.");
                return InteractionResult.SUCCESS;
            }
            long now=level.getGameTime();
            if(now-wag(p)>=0 && now-wag(p)<28)return InteractionResult.SUCCESS;
            p.setAttached(Data.SCRATCH,now);
            if((book&WAKE)!=0 && (book&PATCH)==0){
                write(p,book|PATCH);
                say(p,"Rusk puts a damp scrap of blanket on your knee. There's a red stitch in the corner. You press it between the pages of your journal.");
                p.giveExperiencePoints(26);
                level.playSound(null,pos,SoundEvents.ITEM_PICKUP,SoundSource.NEUTRAL,.52F,.78F);
                trail(p);
            }else{
                level.sendParticles(ParticleTypes.HEART,pos.getX()+.5,pos.getY()+2.32,pos.getZ()+.5,2,.19,.034,.21,.021);
                say(p,(book&WAKE)==0?"Rusk leans against you and watches the one dark boat.":"Rusk beats time against the bench with his tail.");
            }
            return InteractionResult.SUCCESS;
        }
        if(z==-4 && x>=759 && x<=761 && level.getBlockState(pos).is(CHISELED_QUARTZ_BLOCK)
                && level.getBlockState(pos.below()).is(RoyalMasonry.BRASS)){
            if((book&CALL)!=0){trail(p);return InteractionResult.SUCCESS;}
            int key=x-759,after=press(book,key);
            int n=after&7;
            write(p,after);
            level.playSound(null,pos,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.53F,n==0?.53F:.827F+key*.155F);
            if(n==4){
                level.sendParticles(ParticleTypes.END_ROD,pos.getX()+.5,pos.getY()+1.2,pos.getZ()+.5,22,.53,.27,.35,.036);
                p.giveExperiencePoints(51);
                McEntities.placeItemBackInInventory(p,new ItemStack(Items.SEA_LANTERN,7));
                say(p,"Kit   ·   Left, right, left, both. That's what I sent. Someone still alive. Bring a boat.");
                trail(p);
            }else if(n>0){
                p.sendOverlayMessage(Component.literal(LABEL[key]+"  ·  "+n+" of 4   ·   "+LABEL[SIGNS[n]]+" next")
                    .withStyle(ChatFormatting.AQUA));
            }else say(p,"Both arms rest between calls. Start on the left. Face the keys from the road. The left stone lifts the left arm, the middle calls both and the right lifts the right arm.");
            return InteractionResult.SUCCESS;
        }
        if(z!=-5 || x<914 || x>926 || x%2!=0 || !level.getBlockState(pos).is(GILDED_BLACKSTONE)
                || !level.getBlockState(pos.above()).is(QUARTZ_BRICKS))return InteractionResult.PASS;
        int n=(x-914)/2;
        boolean missing=x==BoatChapel.X;
        if(!missing || (book&WAKE)!=0){
            say(p,"Paper Boats   ·   "+WITNESSES.get(n));
            if(missing)trail(p);
            return InteractionResult.SUCCESS;
        }
        if((book&CALL)==0){
            say(p,"Jo   ·   They've waited a long time to hear a boy from the signal house call them home.");
            trail(p);
            return InteractionResult.SUCCESS;
        }
        write(p,book|WAKE);
        p.giveExperiencePoints(72);
        McEntities.placeItemBackInInventory(p,new ItemStack(Items.HEART_OF_THE_SEA));
        level.playSound(null,pos,SoundEvents.BELL_RESONATE,SoundSource.BLOCKS,.8F,1.22F);
        level.sendParticles(ParticleTypes.FLAME,pos.getX()+.5,pos.getY()+2.18,pos.getZ()+.5,16,.18,.19,.16,.011);
        say(p,"Jo   ·   "+WITNESSES.get(n)+"\nA black dog lifts his head when he hears the bell.");
        trail(p);
        return InteractionResult.SUCCESS;
    }
}
