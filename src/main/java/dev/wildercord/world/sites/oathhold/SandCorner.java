package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** The player is a second. A choice is carried from one drawing of
 * the lots to the next. Only those who advised this actual pass and
 * stayed to see it decided can sign the result. */
public record SandCorner(long value){
    private static final class Data {
        static final AttachmentType<Long> BOOK=AttachmentRegistry.create(Wildercord.id("sand_seconds"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Long> CALL=AttachmentRegistry.create(Wildercord.id("seconds_signal"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    public static SandCorner read(ServerPlayer p){return new SandCorner(p.getAttachedOrElse(Data.BOOK,0L));}
    private static final long DUTY=63L<<32;
    public SandFighter coach(){return SandFighter.named((int)(value>>>32&31)-1);}
    public int wish(){return coach()==null?0:(value&(32L<<32))==0?SandCard.LEAD:SandCard.WAIT;}
    public int total(){return Integer.bitCount((int)(value>>>16)&65535);}
    public boolean seen(SandFighter f){return (value&(1L<<(38+f.ordinal())))!=0;}
    public boolean earned(SandFighter f){return (value&(1L<<f.ordinal()))!=0;}
    public boolean taken(SandFighter f){return (value&(1L<<(16+f.ordinal())))!=0;}
    public boolean favours(SandFighter f){return (wish()==SandCard.LEAD)==f.attack;}
    SandCorner choose(SandFighter f,int tip){
        int mark=f==null?0:(f.ordinal()+1)|(tip==SandCard.WAIT?32:0);
        return new SandCorner((value&~DUTY)|((long)mark<<32));
    }
    SandCorner result(SandFighter f,boolean won){
        if(coach()!=f)return this;
        long watched=value|(1L<<(38+f.ordinal()));
        return new SandCorner(won?watched|(1L<<f.ordinal()):watched);
    }
    SandCorner receive(SandFighter f){
        if(!earned(f) || taken(f))return this;
        return new SandCorner(value|(1L<<(16+f.ordinal())));
    }
    void save(ServerPlayer p){p.setAttached(Data.BOOK,value);}
    boolean award(ServerPlayer p,SandFighter f){
        var next=receive(f);
        if(this==next)return false;
        var flag=CornerFlag.gift(p.level(),f);
        next.save(p);
        McEntities.placeItemBackInInventory(p,flag);
        p.giveExperiencePoints(next.total()==16?512:80);
        p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_LEVELUP,SoundSource.PLAYERS,.65F,1.22F);
        p.sendSystemMessage(Component.literal(f.banner()+" colours  ·  "+next.total()+" of 16. Fly them at home or copy them onto a shield.")
            .withStyle(ChatFormatting.GOLD));
        return true;
    }

    public static long signalTime(ServerPlayer player){return player.getAttachedOrElse(Data.CALL,-1L);}

    static boolean present(ServerPlayer p,BlockPos mid){
        return p.isAlive() && !p.isSpectator() && !OathholdLaw.isWanted(p) && !OathholdJustice.isPersecuted(p)
            && mid.closerToCenterThan(p.position(),58) && p.getY()>mid.getY() && p.getY()<mid.getY()+35;
    }
    record Advice(SandFighter who,int call,int bonus,List<UUID> seconds){
        static Advice listen(ServerLevel level,BlockPos mid,SandFighter who){
            int votes=0,best=0;
            var people=new ArrayList<UUID>();
            for(var p:level.players()){
                if(!present(p,mid))continue;
                var book=read(p);
                if(book.coach()!=who)continue;
                votes+=book.wish();
                int help=book.favours(who)?14:7;
                if(TwinBook.read(p).friend(who.ordinal())!=null)help+=6;
                if(TerraceVoice.count(dev.wildercord.folk.FolkTalk.book(p),who)==6)help+=4;
                best=Math.max(best,help);
                people.add(p.getUUID());
            }
            return new Advice(who,Integer.signum(votes),best,List.copyOf(people));
        }
        void heard(ServerLevel level,UUID by,boolean opposed){
            var caller=level.getPlayerByUUID(by);
            if(!(caller instanceof ServerPlayer p))return;
            p.setAttached(Data.CALL,level.getGameTime());
            String words=opposed?"Both corners called. The draw stands.":who.name+" has seen your bow!";
            p.sendOverlayMessage(Component.literal(words).withStyle(ChatFormatting.GOLD));
        }
        void finish(ServerLevel level,BlockPos mid,boolean win){
            if(seconds.isEmpty())return;
            for(var p:level.players()){
                if(!seconds.contains(p.getUUID()) || !present(p,mid))continue;
                var old=read(p);
                if(old.coach()!=who)continue;
                old.result(who,win).save(p);
                String reply=win?old.taken(who)?"Another for us!":"My colours are yours. Come find me after the bow.":
                    "They had me. Will you stay for my next draw?";
                p.sendSystemMessage(Component.literal(who.name+"   ·   "+reply).withStyle(win?ChatFormatting.GOLD:ChatFormatting.AQUA));
            }
        }
    }
}
