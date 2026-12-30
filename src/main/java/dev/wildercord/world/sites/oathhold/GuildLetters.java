package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** One circulating letter per trade. Keep the first writer's address
 * and answer even if the player has met more people than fit in the
 * conversation history. Another branch may deliver the result. */
public record GuildLetters(List<Integer> entries){
    private static final int ADDRESS=255,SECOND=256,DELIVERED=512;
    private static final GuildSquare.Trade[] TRADES=GuildSquare.Trade.values();
    public static final GuildLetters EMPTY=new GuildLetters(List.of());
    static final Codec<GuildLetters> CODEC=Codec.INT.listOf().xmap(GuildLetters::new,GuildLetters::entries);
    private static final class Data{
        static final AttachmentType<GuildLetters> POST=AttachmentRegistry.create(Wildercord.id("guild_letters"),
            b->b.persistent(CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();ProofBook.init();}
    public static GuildLetters read(Player p){return p.getAttachedOrElse(Data.POST,EMPTY);}
    public GuildLetters{
        var rows=new ArrayList<Integer>(TRADES.length);
        for(int i=0;i<TRADES.length;i++){
            int value=i<entries.size()?entries.get(i):0;
            var origin=GuildSquare.get(value&ADDRESS);
            rows.add(origin!=null && origin.trade()==TRADES[i]?value&(ADDRESS|SECOND|DELIVERED):0);
        }
        entries=List.copyOf(rows);
    }
    private int mark(GuildSquare a){return entries.get(a.trade().ordinal());}
    public GuildSquare origin(GuildSquare a){return GuildSquare.get(mark(a)&ADDRESS);}
    public boolean answered(GuildSquare a){return mark(a)!=0;}
    public boolean second(GuildSquare a){return (mark(a)&SECOND)!=0;}
    public boolean sealed(GuildSquare a){return (mark(a)&DELIVERED)!=0;}
    public int seals(){
        int n=0;
        for(int k:entries)if((k&DELIVERED)!=0)n++;
        return n;
    }
    public GuildLetters visit(GuildHand f,int page){
        var a=f.square();
        int value;
        if(f.duty()==1 && !answered(a) && (page==2 || page==3))
            value=a.number()|(page==3?SECOND:0);
        else if(f.duty()==0 && answered(a) && !sealed(a) && page==4)
            value=mark(a)|DELIVERED;
        else return this;
        var next=new ArrayList<>(entries);
        next.set(a.trade().ordinal(),value);
        return new GuildLetters(next);
    }
    static boolean working(ServerPlayer p,OathholdCitizen actor){
        var f=actor.guildHand();
        if(f==null || !SeventhPane.valid(p) || !actor.willing(p) || actor.level()!=p.level()
                || p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))return false;
        var at=OathholdLaw.chart(p.level(),actor.workplace()).orElse(null);
        var post=f.post();
        return at!=null && actor.workplace().equals(new BlockPos(at.originX()+post.lx(),
            at.baseY()+post.ly(),at.originZ()+post.lz()));
    }
    static GuildLetters hear(ServerPlayer p,OathholdCitizen actor,int page){
        var before=read(p);
        var after=before.visit(actor.guildHand(),page);
        if(after==before)return before;
        p.setAttached(Data.POST,after);
        if(page==4){
            int count=after.seals(),xp=count==TRADES.length?160:28;
            p.giveExperiencePoints(xp);
            p.sendSystemMessage(Component.literal(actor.guildHand().square().name()+"   ·   "+
                count+" of "+TRADES.length+" trades   ·   "+xp+" XP").withStyle(ChatFormatting.GOLD));
        }
        return after;
    }
}
