package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static java.lang.Math.*;

/** Give a named carrier a little free time. The player keeps a single
 * errand without a deadline. The break is shared by the whole street,
 * the memory and the reward belong to the person who delivered. */
public record WalkersBook(int parcel,List<Integer> helped) {
    static final WalkersBook EMPTY=new WalkersBook(0,List.of());
    static final Codec<WalkersBook> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.INT.fieldOf("porter").forGetter(WalkersBook::parcel),
        Codec.INT.listOf().fieldOf("helped").forGetter(WalkersBook::helped)).apply(i,WalkersBook::new));
    public WalkersBook{
        var set=new BitSet();
        for(int id:helped)if(Roundsman.get(id)!=null)set.set(id);
        if(Roundsman.get(parcel)==null || set.get(parcel))parcel=0;
        helped=set.stream().boxed().toList();
    }
    private static final class Data{
        static final AttachmentType<WalkersBook> STEPS=AttachmentRegistry.create(Wildercord.id("one_free_hour"),
            b->b.persistent(CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(s->{
            if(s.getTickCount()%17!=0)return;
            for(var p:s.getPlayerList().getPlayers()){
                if(!p.isShiftKeyDown() || !p.getMainHandItem().isEmpty())continue;
                var f=read(p).carrier();
                if(f==null || !SeventhPane.valid(p))continue;
                var place=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
                if(place==null)continue;
                var goal=GuildHand.assigned(f.nearest(),1);
                var at=goal.post();
                String guide=way(at.lx()+place.originX()-p.getBlockX(),at.lz()+place.originZ()-p.getBlockZ());
                p.sendOverlayMessage(Component.literal(goal.name()+"   ·   "+goal.square().name()+"   ·   "+guide)
                    .withStyle(ChatFormatting.YELLOW));
            }
        });
    }
    static String way(int dx,int dz){
        if(abs(dx)+abs(dz)<=7)return "North bench";
        return (dx==0?"":abs(dx)+(dx>0?" east":" west"))+(dx!=0 && dz!=0?"  ":"")+
            (dz==0?"":abs(dz)+(dz>0?" south":" north"));
    }
    public static WalkersBook read(ServerPlayer player){return player.getAttachedOrElse(Data.STEPS,EMPTY);}
    public Roundsman carrier(){return Roundsman.get(parcel);}
    public boolean knows(Roundsman f){return java.util.Collections.binarySearch(helped,f.id())>=0;}
    public int trades(){
        int bits=0;
        for(int i:helped)bits|=1<<Roundsman.get(i).load().ordinal();
        return Integer.bitCount(bits);
    }
    WalkersBook take(Roundsman f){
        return parcel!=0 || knows(f)?this:new WalkersBook(f.id(),helped);
    }
    WalkersBook giveBack(){return parcel==0?this:new WalkersBook(0,helped);}
    boolean due(GuildHand g){return parcel!=0 && g.duty()==1 && g.square()==carrier().nearest();}
    WalkersBook deliver(GuildHand g){
        if(!due(g))return this;
        var addresses=new ArrayList<>(helped);
        addresses.add(parcel);
        return new WalkersBook(0,addresses);
    }
    static boolean onStreet(ServerPlayer p,OathholdCitizen actor){
        var f=actor.delivery();
        if(f==null || !SeventhPane.valid(p) || !actor.willing(p) || actor.level()!=p.level()
                || p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))return false;
        var at=OathholdLaw.chart(p.level(),actor.workplace()).orElse(null);
        var a=f.post();
        return at!=null && actor.workplace().equals(new BlockPos(at.originX()+a.lx(),at.baseY()+a.ly(),at.originZ()+a.lz()));
    }
    static WalkersBook meet(ServerPlayer p,OathholdCitizen a,int reply){
        var before=read(p);
        if(!onStreet(p,a))return before;
        var after=reply==RunnersCall.RETURN?before.giveBack():
            reply==RunnersCall.OFFER && !a.offDuty()?before.take(a.delivery()):before;
        if(after!=before){
            p.setAttached(Data.STEPS,after);
            if(after.parcel!=0){
                a.restUntil(p.level().getGameTime()+1200);
                var to=GuildHand.assigned(after.carrier().nearest(),1);
                var office=to.post();
                var home=a.delivery().post();
                var at=a.workplace().offset(office.lx()-home.lx(),1,office.lz()-home.lz());
                p.sendSystemMessage(Component.literal("A free hour   ·   "+to.name()+"   ·   "+to.square().name()+
                    "   ·   North bench at "+at.getX()+", "+at.getY()+", "+at.getZ()+
                    "   ·   Crouch empty-handed for directions.").withStyle(ChatFormatting.GOLD));
            }
        }
        return after;
    }
    static Roundsman handOver(ServerPlayer p,OathholdCitizen a){
        if(!GuildLetters.working(p,a))return null;
        var before=read(p);
        var after=before.deliver(a.guildHand());
        if(after==before)return null;
        p.setAttached(Data.STEPS,after);
        int count=after.trades();
        boolean first=before.trades()!=count;
        int xp=first?(count==16?184:32):8;
        p.giveExperiencePoints(xp);
        if(first){
            // A portion for a friend as well as for the runner.
            var food=switch(before.carrier().load().quarter()){
                case 0 -> Items.BAKED_POTATO;
                case 1 -> Items.APPLE;
                case 2 -> Items.BREAD;
                default -> Items.COOKED_SALMON;
            };
            McEntities.placeItemBackInInventory(p,new ItemStack(food,2));
            if(count%4==0)McEntities.placeItemBackInInventory(p,new ItemStack(count==16?Items.GOLDEN_APPLE:Items.GOLDEN_CARROT,2));
        }
        p.sendSystemMessage(Component.literal("A free hour   ·   "+count+" of 16 trades   ·   "+xp+" XP"+
            (first?"   ·   Supper for two":"")).withStyle(ChatFormatting.GOLD));
        return before.carrier();
    }
}
