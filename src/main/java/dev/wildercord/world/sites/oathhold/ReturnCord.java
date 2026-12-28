package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Record an actual swim from air, including bends. Follow the wet cells
 * in reverse order. Keep the notes on the server for this dive alone.
 * Only the next length of cord goes to the swimmer. */
public final class ReturnCord {
    private ReturnCord(){}
    static final int LENGTH=384,SHOW=18;
    public record Light(List<BlockPos> turns,boolean shore){
        public Light{turns=List.copyOf(turns);}
    }
    private static final class Data {
        static final AttachmentType<Path> DIVE=AttachmentRegistry.create(Wildercord.id("knot_dive"),b->{});
        static final AttachmentType<Light> TURN=AttachmentRegistry.create(Wildercord.id("return_knots"),
            b->b.syncWith(StreamCodec.composite(
                BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list(SHOW)),Light::turns,
                ByteBufCodecs.BOOL,Light::shore,Light::new),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers())check(p);
        });
    }
    public static Light see(Player p){return p==null?null:p.getAttached(Data.TURN);}

    static final class Path {
        private final ArrayList<BlockPos> knots=new ArrayList<>();
        private boolean spent,cut;
        private int high;
        void clear(){
            knots.clear();
            high=0;
            cut=true;
        }
        void surface(BlockPos at,boolean rested){
            clear();
            knots.add(at.immutable());
            cut=false;
            if(rested)spent=false;
        }
        boolean swim(BlockPos at){
            if(knots.isEmpty() || knots.getLast().equals(at))return false;
            if(knots.getLast().distSqr(at)>12){
                clear();
                return true;
            }
            int old=knots.lastIndexOf(at);
            if(old>=0){
                knots.subList(old+1,knots.size()).clear();
            }else{
                if(knots.size()>=LENGTH){
                    // Never bridge a missing length or call its end air.
                    knots.removeFirst();
                    cut=true;
                    high=Math.max(0,high-1);
                }
                knots.add(at.immutable());
                high=Math.max(high,knots.size());
            }
            return true;
        }
        boolean breathe(int air){return breathe(air,0);}
        boolean breathe(int air,int gift){
            if(spent || air>=100 || knots.size()<2 || high-knots.size()<(gift==1?2:4))return false;
            spent=true;
            return true;
        }
        Light light(){
            int n=knots.size();
            if(n<2)return null;
            return new Light(knots.subList(Math.max(0,n-SHOW),n),!cut && n<=SHOW);
        }
    }
    static void share(ServerPlayer p){
        for(var friend:p.level().players()){
            if(friend==p || !friend.isAlive() || friend.isSpectator() || friend.isCreative() ||
               !friend.isUnderWater() || friend.distanceToSqr(p)>36 || !p.hasLineOfSight(friend))continue;
            if(friend.getAirSupply()>=friend.getMaxAirSupply())continue;
            friend.setAirSupply(Math.min(friend.getMaxAirSupply(),friend.getAirSupply()+120));
            friend.sendOverlayMessage(Component.literal("A breath from "+p.getName().getString()+"’s ferry"));
        }
    }
    private static void check(ServerPlayer p){
        int n=KnotBook.read(p);
        Path path=p.getAttached(Data.DIVE);
        var l=p.level();
        if(!KnotBook.lit(n) || !p.isAlive() || p.isSpectator() || l.dimension()!=Level.OVERWORLD){
            if(path!=null)p.removeAttached(Data.DIVE);
            if(see(p)!=null)p.removeAttached(Data.TURN);
            return;
        }
        if(path==null){
            path=new Path();
            p.setAttached(Data.DIVE,path);
        }
        var eye=BlockPos.containing(p.getEyePosition());
        if(!p.isUnderWater()){
            if(l.getBlockState(eye).isAir())path.surface(eye,p.getAirSupply()>=p.getMaxAirSupply());
            else if(!p.isInWater())path.clear();
            if(see(p)!=null)p.removeAttached(Data.TURN);
            return;
        }
        if(path.swim(eye)){
            var view=path.light();
            if(view!=null)p.setAttached(Data.TURN,view);
            else if(see(p)!=null)p.removeAttached(Data.TURN);
        }
        if(!KnotBook.both(n))return;
        int gift=BlankFare.sign(BlankFare.read(p));
        if(path.breathe(p.getAirSupply(),gift)){
            p.setAirSupply(Math.min(p.getMaxAirSupply(),p.getAirSupply()+120));
            l.playSound(null,p.blockPosition(),SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE,SoundSource.PLAYERS,.72F,1.24F);
            p.sendOverlayMessage(Component.literal("A breath for the journey home"));
            if(gift==2)share(p);
        }
    }
}
