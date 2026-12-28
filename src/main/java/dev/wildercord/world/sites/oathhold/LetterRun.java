package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.world.level.block.Blocks.*;

/** Pennyweight Post. A stamp is an actual visit to a specific city.
 * A route may be pinned before that. A passage needs a reading lamp,
 * two valid stops, an open doorstep and either a fare or Ari's favour.
 * Save only the stamp book. An open menu and a trip end on logout. */
public final class LetterRun {
    private LetterRun(){}
    private static final FairDay[] STOPS=FairDay.values();
    public static final int WAIT=48;
    public record MapPage(BlockPos town,long offer,int source,int stamps,boolean free,boolean paper)
            implements CustomPacketPayload {
        public static final Type<MapPage> TYPE=new Type<>(Wildercord.id("pennyweight_map"));
        public static final StreamCodec<RegistryFriendlyByteBuf,MapPage> CODEC=StreamCodec.composite(
            BlockPos.STREAM_CODEC,MapPage::town,ByteBufCodecs.LONG,MapPage::offer,ByteBufCodecs.VAR_INT,MapPage::source,
            ByteBufCodecs.VAR_INT,MapPage::stamps,ByteBufCodecs.BOOL,MapPage::free,ByteBufCodecs.BOOL,MapPage::paper,MapPage::new);
        public boolean visited(int destination){return valid(destination) && (stamps&1<<destination)!=0;}
        public boolean canRide(int to){return trip(source,to,stamps) && (paper || free);}
        @Override public Type<MapPage> type(){return TYPE;}
    }
    public record Address(long offer,int index,boolean post) implements CustomPacketPayload {
        public static final Type<Address> TYPE=new Type<>(Wildercord.id("write_address"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Address> CODEC=StreamCodec.composite(
            ByteBufCodecs.LONG,Address::offer,ByteBufCodecs.VAR_INT,Address::index,ByteBufCodecs.BOOL,Address::post,Address::new);
        @Override public Type<Address> type(){return TYPE;}
    }
    record Slip(MapPage map,long until){}
    record Mail(BlockPos town,int from,int to,long leave,Vec3 start){}
    record Pin(BlockPos town,int to){}
    private static final class Data {
        static final AttachmentType<Map<String,Integer>> STAMPS=AttachmentRegistry.create(Wildercord.id("pennyweight_stamps"),
            b->b.persistent(Codec.unboundedMap(Codec.STRING,Codec.INT)).copyOnDeath());
        static final AttachmentType<Slip> VIEW=AttachmentRegistry.create(Wildercord.id("post_slip"),b->{});
        static final AttachmentType<Mail> OUT=AttachmentRegistry.create(Wildercord.id("outgoing_post"),b->{});
        static final AttachmentType<Pin> WAY=AttachmentRegistry.create(Wildercord.id("post_road"),b->{});
        static final AttachmentType<Long> LAUNCH=AttachmentRegistry.create(Wildercord.id("post_flight"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }

    static void init(){
        Data.init();
        PayloadTypeRegistry.clientboundPlay().register(MapPage.TYPE,MapPage.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Address.TYPE,Address.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Address.TYPE,(msg,ctx)->answer(ctx.player(),msg));
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var letter=p.getAttached(Data.OUT);
                if(letter!=null)carry(p,letter);
                if((server.getTickCount()+p.getId())%17==0)walk(p);
            }
        });
    }

    static boolean valid(int to){return to>=0 && to<STOPS.length;}
    static boolean trip(int from,int to,int bits){
        return from!=to && valid(from) && valid(to) && (bits&1<<from)!=0 && (bits&1<<to)!=0;
    }
    public static BlockPos lamp(BlockPos city,FairDay s){return city.offset(s.x-8,3,s.z+15);}
    public static BlockPos door(BlockPos city,FairDay s){return city.offset(s.x-7,2,s.z+16);}
    static int inside(int x,int z){
        for(int i=0;i<STOPS.length;i++)if(Math.abs(STOPS[i].x-x)<=21 && Math.abs(STOPS[i].z-z)<=21)return i;
        return -1;
    }
    static int nearest(int x,int z){
        double best=Double.MAX_VALUE;
        int stop=0;
        for(int j=0;j<STOPS.length;j++){
            double dist=Math.hypot(STOPS[j].x-x-8,STOPS[j].z-z+15);
            if(dist<best){best=dist;stop=j;}
        }
        return stop;
    }
    private static String key(BlockPos city){return city.getX()+","+city.getZ();}
    public static int stamps(Player p,BlockPos city){return p.getAttachedOrElse(Data.STAMPS,Map.of()).getOrDefault(key(city),0);}
    public static long start(Player p){return p.getAttachedOrElse(Data.LAUNCH,-10000L);}
    public static boolean flying(Player p){return p.getAttached(Data.OUT)!=null;}
    public static int pin(Player p){
        var mark=p.getAttached(Data.WAY);
        return mark==null?-1:mark.to;
    }
    private static boolean there(ServerPlayer p,BlockPos center,int id){
        var level=p.level();
        var f=STOPS[id];
        var sign=center.offset(f.x,f.markerHeight(),f.z+f.markerSouth());
        var lamp=lamp(center,f);
        return level.hasChunkAt(sign) && level.hasChunkAt(lamp) &&
            level.getBlockState(sign).is(f.markerBlock()) && level.getBlockState(lamp).is(LANTERN) &&
            level.getBlockState(lamp.offset(1,-1,0)).is(LECTERN);
    }
    private static void stamp(ServerPlayer p,BlockPos city,int here){
        int bits=stamps(p,city);
        if((bits&1<<here)!=0 || !there(p,city,here))return;
        var book=new HashMap<>(p.getAttachedOrElse(Data.STAMPS,Map.of()));
        book.put(key(city),bits|1<<here);
        p.setAttached(Data.STAMPS,Map.copyOf(book));
        say(p,"Postmark   ·   "+STOPS[here].name+"   ·   "+(Integer.bitCount(bits)+1)+" of "+STOPS.length+
            (bits==0?". Touch the lamp by the striped book stand to travel. See the map with /adventurer city.":""));
        p.level().playSound(null,p.blockPosition(),SoundEvents.BOOK_PAGE_TURN,SoundSource.PLAYERS,.61F,.76F);
    }

    private static void walk(ServerPlayer p){
        if(!p.isAlive() || p.isSpectator() || p.level().dimension()!=Level.OVERWORLD)return;
        var around=Playbill.watching(p);
        if(around==null)return;
        var city=around.origin();
        int x=p.getBlockX()-city.getX(),z=p.getBlockZ()-city.getZ();
        int i=inside(x,z);
        if(i>=0 && Math.abs(p.getY()-city.getY()-8)<12)stamp(p,city,i);
        var mark=p.getAttached(Data.WAY);
        if(mark==null || !city.equals(mark.town) || flying(p))return;
        if(i==mark.to && (stamps(p,city)&1<<i)!=0){
            p.removeAttached(Data.WAY);
            return;
        }
        var goal=lamp(city,STOPS[mark.to]);
        int dx=goal.getX()-p.getBlockX(),dz=goal.getZ()-p.getBlockZ();
        p.sendOverlayMessage(Component.literal(STOPS[mark.to].name+"   ·   "+(int)Math.ceil(Math.hypot(dx,dz))+
            " m "+Whereabouts.heading(dx,dz)));
    }

    private static boolean free(Player p){return (PennyPost.pages(p)&PennyPost.PAID)!=0;}
    private static ItemStack sheet(Player p){
        var paper=new ItemStack(Items.PAPER);
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){
            var item=inv.getItem(i);
            if(!item.isEmpty() && ItemStack.isSameItemSameComponents(item,paper))return item;
        }
        return ItemStack.EMPTY;
    }
    private static boolean open(ServerPlayer p,BlockPos city,int source){
        if(!ServerPlayNetworking.canSend(p,MapPage.TYPE)){
            var stop=STOPS[nearest(p.getBlockX()-city.getX(),p.getBlockZ()-city.getZ())];
            say(p,"Pennyweight Post   ·   "+stop.name+" at "+lamp(city,stop).toShortString());
            return false;
        }
        if(flying(p))return false;
        long offer=p.getRandom().nextLong();
        var map=new MapPage(city,offer,source,stamps(p,city),free(p),!sheet(p).isEmpty());
        p.setAttached(Data.VIEW,new Slip(map,p.level().getGameTime()+2400));
        ServerPlayNetworking.send(p,map);
        return true;
    }
    private static BlockPos center(OathholdOrigin.Origin city){
        return new BlockPos(city.originX(),city.baseY(),city.originZ());
    }
    static int guide(ServerPlayer p){
        var city=OathholdLaw.findContainingCity(p.level(),p.blockPosition()).orElse(null);
        if(city==null || p.level().dimension()!=Level.OVERWORLD){
            say(p,"The postal map covers Oathhold inside the outer wall.");return 0;
        }
        return open(p,center(city),-1)?1:0;
    }
    static InteractionResult ask(ServerPlayer p,BlockPos sign){
        if(p.isSpectator() || p.level().dimension()!=Level.OVERWORLD || !sign.closerToCenterThan(p.position(),5.3))
            return InteractionResult.PASS;
        var match=OathholdLaw.findContainingCity(p.level(),sign).orElse(null);
        if(match==null)return InteractionResult.PASS;
        var town=center(match);
        int i=inside(sign.getX()-town.getX(),sign.getZ()-town.getZ());
        if(i<0 || !lamp(town,STOPS[i]).equals(sign) || !there(p,town,i))return InteractionResult.PASS;
        stamp(p,town,i);
        open(p,town,i);
        return InteractionResult.SUCCESS;
    }

    private static boolean waiting(ServerPlayer p,BlockPos town,int from){
        return !ReedPassage.sailing(p) && p.isAlive() && !p.isSpectator() && !p.isSleeping() && !p.isPassenger() && !p.isVehicle() && !p.isFallFlying()
            && p.level().dimension()==Level.OVERWORLD && !OathholdJustice.isImprisoned(p) && !OathholdLaw.isWanted(p)
            && !OathholdJustice.isPersecuted(p) && valid(from) && lamp(town,STOPS[from]).closerToCenterThan(p.position(),5.3)
            && there(p,town,from);
    }
    private static void answer(ServerPlayer p,Address letter){
        var slip=p.getAttached(Data.VIEW);
        var l=p.level();
        if(slip==null || slip.map.offer!=letter.offer || flying(p))return;
        p.removeAttached(Data.VIEW);
        if(slip.until<l.getGameTime() || !p.isAlive() || p.isSpectator() || l.dimension()!=Level.OVERWORLD)return;
        var city=OathholdLaw.findContainingCity(l,p.blockPosition()).orElse(null);
        if(city==null || !slip.map.town.equals(center(city)))return;
        var town=slip.map.town;
        int from=slip.map.source,to=letter.index;
        if(!letter.post && to==-1){p.removeAttached(Data.WAY);return;}
        if(!valid(to))return;
        if(!letter.post){
            p.setAttached(Data.WAY,new Pin(town,to));
            say(p,"Walk to "+STOPS[to].name+"   ·   "+lamp(town,STOPS[to]).toShortString()+". Clear the route in /adventurer city.");
            return;
        }
        if(!slip.map.canRide(to) || !trip(from,to,stamps(p,town)) || !waiting(p,town,from)){
            say(p,"Return to the lamp and open a fresh page.");return;
        }
        if(!free(p) && sheet(p).isEmpty()){
            say(p,"A sheet of plain paper for the journey.");return;
        }
        p.setAttached(Data.OUT,new Mail(town,from,to,l.getGameTime()+WAIT,p.position()));
        p.setAttached(Data.LAUNCH,l.getGameTime());
        p.removeAttached(Data.WAY);
        l.playSound(null,p.blockPosition(),SoundEvents.BOOK_PAGE_TURN,SoundSource.PLAYERS,.87F,.83F);
        p.sendOverlayMessage(Component.literal("Bound for "+STOPS[to].name+"   ·   Move to cancel"));
    }
    private static void cancel(ServerPlayer p,String message){
        p.removeAttached(Data.OUT);p.removeAttached(Data.LAUNCH);
        if(p.isAlive())p.sendOverlayMessage(Component.literal(message));
    }
    private static void carry(ServerPlayer p,Mail road){
        var town=road.town;
        var l=p.level();
        long remaining=road.leave-l.getGameTime();
        if(remaining>WAIT || remaining<0 || !waiting(p,town,road.from) ||
            p.position().distanceToSqr(road.start)>.96 || p.hurtTime>0){
            cancel(p,"Delivery cancelled. You keep your fare.");return;
        }
        if(remaining>0){
            if(remaining%3==0){
                double a=remaining*.438,r=1.2+.26*Math.cos(a*1.4);
                l.sendParticles(ParticleTypes.END_ROD,p.getX()+Math.sin(a)*r,p.getY()+2.1-remaining*.04,
                    p.getZ()+Math.cos(a)*r,3,.051,.063,.043,.008);
            }
            return;
        }
        var cost=sheet(p);
        if(!free(p) && cost.isEmpty()){cancel(p,"No plain paper in the bag.");return;}
        var stop=STOPS[road.to];
        BlockPos goal=door(town,stop);
        // The desk can straddle a chunk edge. Only load the previously
        // stamped locations on arrival, never on selection or pinning.
        l.getChunkAt(goal);
        l.getChunkAt(lamp(town,stop));
        l.getChunkAt(town.offset(stop.x,0,stop.z+stop.markerSouth()));
        var floor=goal.below();
        var v=Vec3.atBottomCenterOf(goal);
        var space=p.getBoundingBox().move(v.subtract(p.position()));
        if(!trip(road.from,road.to,stamps(p,town)) || !there(p,town,road.to)
                || !l.getBlockState(floor).is(SPRUCE_PLANKS) || !l.getBlockState(floor).isFaceSturdy(l,floor,Direction.UP)
                || !l.getWorldBorder().isWithinBounds(goal) || !l.getBlockState(goal).isAir()
                || !l.getBlockState(goal.above()).isAir() || !l.noCollision(p,space)){
            cancel(p,"The landing is blocked. You keep your fare.");return;
        }
        p.removeAttached(Data.OUT);p.removeAttached(Data.LAUNCH);
        if(!p.teleportTo(l,v.x,v.y,v.z,Set.of(),0,0,false)){
            say(p,"The post cannot get through. Keep your fare.");return;
        }
        if(!free(p))cost.shrink(1);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        l.playSound(null,goal,SoundEvents.PARROT_FLY,SoundSource.PLAYERS,1,1.28F);
        l.sendParticles(ParticleTypes.END_ROD,v.x,v.y+.5,v.z,27,.31,.371,.33,.085);
        p.sendOverlayMessage(Component.literal(stop.name+"   ·   "+(free(p)?"With Ari's compliments":"One sheet posted")));
    }
}
