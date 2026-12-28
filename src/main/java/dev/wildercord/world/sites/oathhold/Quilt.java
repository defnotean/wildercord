package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.Ward.*;
import static java.lang.Long.bitCount;

/** The answer to each story is a piece of cloth. Turn it over or
 * move it to the front as often as desired. The first knot pays once.
 * No physical keepsake can be traded to unlock someone else's story. */
public record Quilt(long heard,long sewn,long reverse,int visits,int lead){
    public static final long MASK=Keepsake.GIFTS & ~(Keepsake.FIREFLIES.bit|Keepsake.MILEPOST.bit);
    public static final Quilt NONE=new Quilt(0,0,0,0,-1);
    public Quilt{
        heard&=MASK;
        sewn&=heard;
        reverse&=sewn;
        visits&=3;
        if(lead<0 || lead>=48 || (sewn & 1L<<lead)==0)
            lead=sewn==0?-1:Long.numberOfTrailingZeros(sewn);
    }
    static final Codec<Quilt> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.LONG.fieldOf("heard").forGetter(Quilt::heard),
        Codec.LONG.fieldOf("sewn").forGetter(Quilt::sewn),
        Codec.LONG.fieldOf("back").forGetter(Quilt::reverse),
        Codec.INT.fieldOf("doors").forGetter(Quilt::visits),
        Codec.INT.fieldOf("lead").forGetter(Quilt::lead)
    ).apply(i,Quilt::new));
    private static final class Data{
        static final AttachmentType<Quilt> CLOTH=AttachmentRegistry.create(Wildercord.id("road_quilt"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(StreamCodec.composite(
                ByteBufCodecs.VAR_LONG,Quilt::heard,ByteBufCodecs.VAR_LONG,Quilt::sewn,
                ByteBufCodecs.VAR_LONG,Quilt::reverse,ByteBufCodecs.VAR_INT,Quilt::visits,
                ByteBufCodecs.VAR_INT,Quilt::lead,Quilt::new),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static Quilt read(Player p){return p.getAttachedOrElse(Data.CLOTH,NONE);}
    public boolean knows(Keepsake k){return (heard&k.bit)!=0;}
    public boolean done(Keepsake k){return (sewn&k.bit)!=0;}
    public boolean turned(Keepsake k){return (reverse&k.bit)!=0;}
    public int size(){return bitCount(sewn);}
    public boolean wind(){return lead>=0 && (reverse & 1L<<lead)!=0;}
    public String side(){return wind()?"Wind":"Warmth";}
    public String title(){
        if(lead<0)return "An empty quilt";
        var part=FourPillows.find(Keepsake.at(lead));
        return part.patch(wind());
    }
    public int houses(){
        int n=0;
        for(var w:Ward.ALL)if((sewn&w.patches())==w.patches())n++;
        return n;
    }
    public int strength(){return size()==0?0:1+(size()>=4?1:0)+(size()>=12?1:0)+(size()>=24?1:0)+(size()==45?1:0);}
    public int seconds(){return 30+size()*2+houses()*6;}
    Quilt meet(int place){
        if(place<0 || place>1 || (visits & 1<<place)!=0)return this;
        return new Quilt(heard,sewn,reverse,visits|1<<place,lead);
    }
    Quilt tell(Keepsake k){
        if(knows(k) || (k.bit&MASK)==0)return this;
        return new Quilt(heard|k.bit,sewn,reverse,visits,lead);
    }
    Quilt sew(Keepsake k,long proof,boolean over){
        if(!knows(k) || !k.earned(proof))return this;
        if(lead==k.slot && turned(k)==over)return this;
        return new Quilt(heard,sewn|k.bit,over?reverse|k.bit:reverse&~k.bit,visits,k.slot);
    }

    static boolean canSit(ServerPlayer p,OathholdCitizen actor,WardFolk f){
        if(!SeventhPane.valid(p) || !actor.willing(p) || actor.ward()!=f || p.level()!=actor.level()
                || p.distanceToSqr(actor)>49 || !p.hasLineOfSight(actor))return false;
        var at=OathholdLaw.chart(p.level(),actor.workplace()).orElse(null);
        var post=f.post();
        return at!=null && actor.workplace().equals(new BlockPos(at.originX()+post.lx(),
            at.baseY()+post.ly(),at.originZ()+post.lz()));
    }
    static Quilt visit(ServerPlayer p,WardFolk f,int route){
        var before=read(p);
        var after=before.meet(f.place());
        var line=f.story();
        if(line!=null){
            if(route==1)after=after.tell(line.gift());
            if(route==2 || route==3)after=after.sew(line.gift(),Postbag.record(p),route==3);
        }
        if(after.equals(before))return before;
        p.setAttached(Data.CLOTH,after);
        if(after.size()>before.size()){
            int xp=after.houses()>before.houses()?160:46;
            p.giveExperiencePoints(xp);
            if(after.size()==1){
                if(Postbag.find(p).isEmpty())McEntities.placeItemBackInInventory(p,new ItemStack(Postbag.CASE));
                McEntities.placeItemBackInInventory(p,new ItemStack(Items.CAMPFIRE));
            }
            p.sendSystemMessage(Component.literal(after.title()+"   ·   "+after.size()+" of 45   ·   "+
                after.side()+"   ·   "+xp+" XP").withStyle(ChatFormatting.GOLD));
        }
        return after;
    }
}
