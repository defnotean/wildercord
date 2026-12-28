package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.LecternBlockEntity;

/** The personal book holds six log openings and twelve accounts.
 * Only the lamps themselves can be seen by another player. Where
 * the helmsman slept or died never goes to other clients. */
public final class WatchLights {
    private WatchLights(){}
    public static final int ALL=63;
    private static final int STOWED=1<<18;
    private static final class Data {
        static final AttachmentType<Integer> RECORD=AttachmentRegistry.create(Wildercord.id("other_half"),
            b->b.persistent(Codec.intRange(0,2*STOWED-1)).copyOnDeath()
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Integer> WAKE=AttachmentRegistry.create(Wildercord.id("watch_lamps"),
            b->b.syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<BlockPos> PORT=AttachmentRegistry.create(Wildercord.id("watch_port"),
            b->b.persistent(BlockPos.CODEC).copyOnDeath());
        static final AttachmentType<BlockPos> LEAD=AttachmentRegistry.create(Wildercord.id("watch_light"),
            b->b.syncWith(BlockPos.STREAM_CODEC,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(s->{
            if(s.getTickCount()%6!=0)return;
            for(var p:s.getPlayerList().getPlayers())course(p);
        });
    }
    public static int record(Player p){return p.getAttachedOrElse(Data.RECORD,0);}
    public static int wake(Player p){return p.getAttachedOrElse(Data.WAKE,0);}
    public static BlockPos lead(Player p){return p.getAttached(Data.LEAD);}
    public static int lit(int n){return n&(n>>>6|n>>>12)&ALL;}
    public static boolean hidden(int n){return (n&STOWED)!=0;}
    public static boolean met(int n,int id){return id>=1 && id<=12 && (n&1<<id+5)!=0;}
    public static boolean read(int n,int boat){return boat>=0 && boat<6 && (n&1<<boat)!=0;}
    static int write(int n,int id){return id>=1 && id<=12?n|1<<id+5:n;}
    static int toggle(int n){return lit(n)!=0?n^STOWED:n;}
    static int reward(int n,int next){
        int was=lit(n),now=lit(next);
        return Integer.bitCount(now&~was)*45+(was!=ALL && now==ALL?210:0);
    }

    public static BlockPos logAt(BlockPos home,int boat){
        var b=CanalCrew.values()[boat];
        return home.offset(b.side*4,1,b.z+b.side*2);
    }
    static void log(ServerPlayer p,BlockPos pos){
        if(!pos.closerToCenterThan(p.getEyePosition(),5.5) || !SeventhPane.valid(p)
                || !(p.level().getBlockEntity(pos) instanceof LecternBlockEntity desk))return;
        var book=desk.getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        if(book==null || !"Canal Log".equals(book.author()))return;
        var city=OathholdLaw.chart(p.level(),pos).orElse(null);
        if(city==null)return;
        var home=new BlockPos(city.originX(),city.baseY(),city.originZ());
        for(var b:CanalCrew.values()){
            int i=b.ordinal();
            if(!logAt(home,i).equals(pos) || !b.name.equals(book.title().raw()) || book.pages().size()!=b.log.size())continue;
            for(int j=0;j<b.log.size();j++)if(!b.log.get(j).equals(book.pages().get(j).raw().getString()))return;
            if(!home.equals(p.getAttached(Data.PORT)))p.setAttached(Data.PORT,home);
            int n=record(p);
            if(!read(n,i)){
                int after=n|1<<i;
                update(p,after,i);
                if((lit(after)&1<<i)==0)p.sendSystemMessage(Component.literal(b.name+"   ·   Find "+
                    RailWatch.get(i+1).name()+" or "+RailWatch.get(i+7).name()+" at the north bunks in the west barracks."));
            }
            return;
        }
    }

    static void update(ServerPlayer p,int after,int boat){
        int n=record(p);
        if(n==after)return;
        p.setAttached(Data.RECORD,after);
        int xp=reward(n,after);
        if(xp==0)return;
        p.giveExperiencePoints(xp);
        int k=Integer.bitCount(lit(after));
        String hint=switch(k){
            case 1->"Take a boat and hold a clock for the city.";
            case 3->"Hold a compass at the oars for home.";
            case 6->"Hold a recovery compass for your last death.";
            default->"Take the oars to see your lights.";
        };
        p.sendSystemMessage(Component.literal(CanalCrew.values()[boat].name+"   ·   "+k+" of 6 lit   ·   "+xp+" XP. "+hint));
        p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.61F,.72F+.133F*k);
    }

    private static BlockPos destination(ServerPlayer p,int lamps){
        if(p.isHolding(Items.RECOVERY_COMPASS) && lamps==ALL){
            var grave=p.getLastDeathLocation().orElse(null);
            if(grave!=null && grave.dimension()==p.level().dimension())return grave.pos();
        }else if(p.isHolding(Items.COMPASS) && Integer.bitCount(lamps)>=3){
            var point=p.getRespawnConfig();
            if(point!=null && point.respawnData().dimension()==p.level().dimension())return point.respawnData().pos();
            if(point==null && p.level().dimension()==Level.OVERWORLD)return p.level().getRespawnData().pos();
        }else if(p.isHolding(Items.CLOCK) && p.level().dimension()==Level.OVERWORLD)return p.getAttached(Data.PORT);
        return null;
    }
    static void course(ServerPlayer p){
        int n=record(p);
        if(n==0 && wake(p)==0 && lead(p)==null)return;
        int lamps=!hidden(n) && p.isAlive() && !p.isSpectator() && !p.isInvisible() &&
                p.getVehicle() instanceof AbstractBoat boat && boat.getControllingPassenger()==p && boat.isInWater()?lit(n):0;
        if(wake(p)!=lamps){
            if(lamps!=0)p.setAttached(Data.WAKE,lamps);
            else p.removeAttached(Data.WAKE);
        }
        var target=lamps==0?null:destination(p,lamps);
        if(java.util.Objects.equals(target,lead(p)))return;
        if(target==null)p.removeAttached(Data.LEAD);
        else p.setAttached(Data.LEAD,target);
    }
}
