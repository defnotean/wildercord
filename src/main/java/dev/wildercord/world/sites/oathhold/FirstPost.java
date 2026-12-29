package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.compat.McEntities;
import dev.wildercord.cooking.SchoolDish;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.RelayLetters.*;

/** Each desk has a private proof. Bits 0 and 1 record the two
 * interviews, 2 and 3 the wax colour and 4 a finished page. A proof
 * may be changed. A printed page can only be copied. */
public record FirstPost(int ink,List<Long> readers){
    public static final FirstPost EMPTY=new FirstPost(0,List.of());
    static final Codec<FirstPost> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.INT.fieldOf("proofs").forGetter(FirstPost::ink),
        Codec.LONG.listOf().optionalFieldOf("readers",List.of()).forGetter(FirstPost::readers)
    ).apply(i,FirstPost::new));
    private static final class Data {
        static final AttachmentType<FirstPost> SHEET=AttachmentRegistry.create(Wildercord.id("first_post"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodec(CODEC),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();BridgeBook.init();}
    public static FirstPost read(Player p){return p==null?EMPTY:p.getAttachedOrElse(Data.SHEET,EMPTY);}
    public FirstPost{
        int clean=0,done=0;
        for(int j=0;j<4;j++){
            int n=(ink>>>(5*j))&31;
            if((n&3)!=3 || (n&12)==12 || (n&12)==0)n&=3;
            clean|=n<<(5*j);
            done+=n>>>4;
        }
        ink=clean;
        var notes=new ArrayList<Long>();
        if(done==4){
            for(int i=0;i<Math.min(16,readers.size());i++){
                long who=readers.get(i);
                int seat=(int)who;
                notes.add(seat>0 && seat<=SectCast.ROLL.size()?who:0L);
            }
        }
        readers=List.copyOf(notes);
    }
    private int row(PostHouse h){return (ink>>>(5*h.ordinal()))&31;}
    public boolean heard(RelayHand f){return (row(f.house())&(f.clerk()?1:2))!=0;}
    public boolean ready(PostHouse h){return (row(h)&3)==3;}
    public boolean printed(PostHouse h){return (row(h)&16)!=0;}
    public int proof(PostHouse h){return (row(h)>>>2)&3;}
    public int count(){return Integer.bitCount(ink&0x84210);}
    private FirstPost with(PostHouse h,int n){
        int k=5*h.ordinal();
        return n==row(h)?this:new FirstPost((ink&~(31<<k))|(n<<k),readers);
    }
    FirstPost hear(RelayHand f){return with(f.house(),row(f.house())|(f.clerk()?1:2));}
    FirstPost set(PostHouse h,int side){
        return side<1 || side>2 || printed(h) || !ready(h)?this:with(h,3|(side<<2));
    }
    FirstPost print(PostHouse h){
        return proof(h)==0?this:with(h,row(h)|16);
    }
    static FirstPost listen(ServerPlayer p,RelayHand f){
        var b=read(p);
        var next=b.hear(f);
        if(next!=b)p.setAttached(Data.SHEET,next);
        return next;
    }
    long who(int i){return i<0 || i>=readers.size()?0:readers.get(i);}
    public int notes(){return (int)readers.stream().filter(n->n!=0).count();}
    public String reader(int i){
        long who=who(i);
        return who==0?"":SectCast.at((int)who-1).nameIn((int)(who>>>32));
    }
    FirstPost note(int school,int seat,int campus){
        if(count()!=4 || school<0 || school>=16 || seat<0 || seat>=SectCast.ROLL.size() || who(school)!=0)return this;
        var list=new ArrayList<>(readers);
        while(list.size()<=school)list.add(0L);
        list.set(school,((long)campus<<32)|(seat+1));
        return new FirstPost(ink,list);
    }
    public static boolean addNote(ServerPlayer p,SectMember who){
        var b=read(p);
        var next=b.note(who.school(),who.seat(),who.campus());
        if(next==b)return false;
        p.setAttached(Data.SHEET,next);
        return true;
    }
    public static void receipt(ServerPlayer p,SectMember who){
        var b=read(p);
        if(b.who(who.school())==0)return;
        tell(p,b.reader(who.school())+"   ·   "+SchoolDish.of(who.school()).hall()+
            "   ·   "+b.notes()+" of 16 replies. Bring a plain book to the press to add them.");
    }
    private static void tell(ServerPlayer p,String s){
        p.sendSystemMessage(Component.literal(s).withStyle(ChatFormatting.GOLD));
    }
    static int suggest(long ink){
        var b=new FirstPost((int)ink,List.of());
        // Prefer a desk with two accounts. Otherwise find the other
        // witness before inviting the player to start a new interview.
        for(int i=2;i>=0;i--)for(var h:PostHouse.ALL){
            if(b.printed(h) || Integer.bitCount(b.row(h)&3)<i)continue;
            return hand(h,b.ready(h) || !b.heard(hand(h,true))).id()-1;
        }
        return 0;
    }
    static MarinerRoute.Stop stop(int i,long ink){
        var b=new FirstPost((int)ink,List.of());
        var f=RelayHand.get(i+1);
        var h=f.house();
        var a=f.post();
        boolean finished=b.printed(h);
        String hint;
        if(finished){
            hint=lead(h,b.proof(h)).headline()+". "+(b.count()==4?"Take a plain book to any press for a copy. Read it with a school friend.":
                "The story hangs above the counter. Ask "+f.name()+" how it went.");
        }else if(!b.heard(f))hint=(f.clerk()?"Look for the red post counter. ":"Look for "+h.horse+" at the trough. ")+
            "Ask "+f.name()+" what happened when the river rose.";
        else if(!b.ready(h))hint="Cross the road. Ask "+f.other().name()+" for the other half of this story.";
        else hint=b.proof(h)==0?"At the letter desk, touch the red seal for the clerk or blue for the groom. Check the headline, then touch the white envelope.":
            "Touch the envelope in the middle to print "+lead(h,b.proof(h)).headline()+". A different seal changes the proof.";
        return new MarinerRoute.Stop(new BlockPos(a.lx(),a.ly(),a.lz()),f.name()+"   ·   "+h.sign,hint,finished);
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        var watch=Playbill.watching(p);
        var held=p.getMainHandItem();
        if(watch==null || !p.isAlive() || p.isSpectator() || !pos.closerToCenterThan(p.position(),6)
                || !held.isEmpty() && !held.is(Items.BOOK))return InteractionResult.PASS;
        var city=watch.origin();
        for(var h:PostHouse.ALL)for(int side=0;side<=2;side++){
            int u=side==0?14:side==1?15:13;
            if(!pos.equals(city.offset(h.local(u,1,-2))))continue;
            var light=city.offset(h.local(14,6,0));
            var level=p.level();
            if(!level.hasChunkAt(light) || !level.getBlockState(light).is(Blocks.OCHRE_FROGLIGHT) ||
                !level.getBlockState(pos).is(side==0?Blocks.CARTOGRAPHY_TABLE:Blocks.STRIPPED_DARK_OAK_WOOD))
                return InteractionResult.PASS;
            var b=read(p);
            if(!held.isEmpty()){
                if(side!=0 || b.count()!=4)return InteractionResult.PASS;
                if(!p.getAbilities().instabuild)held.shrink(1);
                McEntities.placeItemBackInInventory(p,MorningEdition.bind(b));
                tell(p,"First Post   ·   A fresh copy with "+b.notes()+" school replies.");
            }else if(b.printed(h)){
                tell(p,lead(h,b.proof(h)).headline()+"   ·   "+(b.count()==4?
                    "Use a plain book on the white envelope to bind another copy.":"Printed   ·   "+b.count()+" of 4 pages"));
            }else if(!b.ready(h)){
                var who=hand(h,!b.heard(hand(h,true)));
                tell(p,"Hear "+who.name()+" at the "+(who.clerk()?"desk":"trough")+" before you set the type.");
            }else if(side>0){
                var next=b.set(h,side);
                if(next!=b)p.setAttached(Data.SHEET,next);
                var title=lead(h,side).headline();
                tell(p,title+"   ·   Touch the white envelope to print for good, or try the other seal.");
                p.sendOverlayMessage(Component.literal(title).withStyle(ChatFormatting.GOLD));
                level.playSound(null,pos,SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.PLAYERS,.55F,side==1?.894F:1.2F);
            }else if(b.proof(h)==0){
                tell(p,"Choose a lead. Touch red for "+hand(h,true).name()+" or blue for "+hand(h,false).name()+".");
            }else{
                var next=b.print(h);
                p.setAttached(Data.SHEET,next);
                int xp=next.count()==4?180:55;
                p.giveExperiencePoints(xp);
                tell(p,lead(h,next.proof(h)).headline()+"   ·   "+next.count()+" of 4 pages   ·   "+xp+" XP");
                if(next.count()==4){
                    McEntities.placeItemBackInInventory(p,MorningEdition.bind(next));
                    tell(p,"Read First Post with a friend at school. Use a plain book here for a new copy with their reply.");
                }
                level.playSound(null,pos,SoundEvents.NOTE_BLOCK_CHIME.value(),SoundSource.PLAYERS,.84F,.64F+.127F*next.count());
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
