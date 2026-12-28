package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

/** Start a private relay with any runner. Only the next stripe can
 * sign for a parcel. The watch records a time even if the player
 * takes the whole afternoon. The seven firsts are paid once. */
public final class LongRound {
    private LongRound(){}
    private static final int RUN=3;
    record Ledger(List<Integer> homes,int best,int flags){
        static final Ledger EMPTY=new Ledger(List.of(),0);
        static final Codec<Ledger> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.INT.listOf().fieldOf("visits").forGetter(Ledger::homes),
            Codec.INT.fieldOf("best").forGetter(Ledger::best)
        ).apply(i,Ledger::new));
        Ledger(List<Integer> homes,int best){this(List.copyOf(homes),best,marks(homes));}
        private static int marks(List<Integer> homes){
            int n=0;
            for(int id:homes){
                var f=RingRunner.get(id);
                if(f!=null)n|=f.sign().flag();
            }
            return n;
        }
        int count(){return Integer.bitCount(flags);}
        boolean delivered(RingRunner f){return homes.contains(f.id());}
        Ledger post(RingRunner f,int ticks){
            var list=homes;
            if(!delivered(f)){
                list=new ArrayList<>(homes);
                list.add(f.id());
            }
            int record=ticks>0 && (best<=0 || ticks<best)?ticks:best;
            return new Ledger(list,record);
        }
        int gain(Ledger after){
            if(count()==after.count())return 0;
            return after.count()==7?220:45;
        }
    }

    record Course(BlockPos city,int origin,int way,int visited,long start){
        static final Codec<Course> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("city").forGetter(Course::city),
            Codec.INT.fieldOf("origin").forGetter(Course::origin),
            Codec.INT.fieldOf("way").forGetter(Course::way),
            Codec.INT.fieldOf("visited").forGetter(Course::visited),
            Codec.LONG.fieldOf("start").forGetter(Course::start)
        ).apply(i,Course::new));
        RingRunner next(){
            var a=RingRunner.get(origin);
            if(a==null || way!=1 && way!=-1 || visited<0 || visited>RUN || a.ahead(way*RUN)==null)return null;
            return a.ahead(way*visited);
        }
        Course cross(long time){return new Course(city,origin,way,visited+1,visited==0?time:start);}
        BlockPos mark(){return city.offset(next().arch());}
        String news(){
            var first=RingRunner.get(origin);
            var last=first.ahead(way*RUN);
            return visited==0?"Walk under the "+first.sign().mark+" by my stall. Head "+first.direction(way).toLowerCase(Locale.ROOT)+
                " through three more arches. "+last.name()+" needs "+last.sign().parcel+".":
                first.direction(way)+" to the "+next().sign().mark+"   ·   "+visited+" of 4   ·   For "+last.name();
        }
        boolean onStripe(Vec3 pos){
            var gate=mark();
            double x=Math.abs(pos.x-gate.getX()-.5),z=Math.abs(pos.z-gate.getZ()-.5),y=pos.y-gate.getY();
            return y>=.9 && y<3.13 && (next().eastWest()?x<1.26 && z<3.375:z<1.26 && x<3.375);
        }
    }
    // A save, a ride or a transfer between arches keeps the parcel
    // but ends this attempt at a personal best. Standing still is fine.
    static final class Stopwatch {
        private Vec3 previous;
        Stopwatch(Vec3 position){previous=position;}
        boolean keep(Vec3 position,boolean onFoot){
            if(!onFoot || previous.subtract(position).horizontalDistanceSqr()>4)return false;
            previous=position;
            return true;
        }
    }
    private static final class Data {
        static final AttachmentType<Stopwatch> TIME=AttachmentRegistry.create(Wildercord.id("relay_watch"),a->{});
        static final AttachmentType<Ledger> BOOK=AttachmentRegistry.create(Wildercord.id("ring_stamps"),
            a->a.persistent(Ledger.CODEC).copyOnDeath());
        static final AttachmentType<Course> RACE=AttachmentRegistry.create(Wildercord.id("ring_parcel"),
            a->a.persistent(Course.CODEC));
        static final AttachmentType<BlockPos> GOAL=AttachmentRegistry.create(Wildercord.id("ring_light"),
            a->a.syncWith(BlockPos.STREAM_CODEC,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        Wayfarer.init();
        ServerTickEvents.END_SERVER_TICK.register(s->{
            for(var p:s.getPlayerList().getPlayers()){
                var race=current(p);
                if(race!=null)step(p,race);
                if((s.getTickCount()+p.getId())%4==0)Wayfarer.walk(p,signs(p));
            }
        });
    }
    static Ledger book(ServerPlayer p){return p.getAttachedOrElse(Data.BOOK,Ledger.EMPTY);}
    public static int best(ServerPlayer p){return book(p).best();}
    public static int signs(ServerPlayer p){return book(p).count();}
    public static boolean visited(ServerPlayer p,int id){return book(p).homes().contains(id);}
    public static BlockPos goal(Player p){return p.getAttached(Data.GOAL);}
    static Course current(ServerPlayer p){return p.getAttached(Data.RACE);}
    private static void show(ServerPlayer p,BlockPos pos){
        if(Objects.equals(goal(p),pos))return;
        if(pos==null)p.removeAttached(Data.GOAL);
        else p.setAttached(Data.GOAL,pos);
    }
    static void cancel(ServerPlayer p){
        p.removeAttached(Data.RACE);
        p.removeAttached(Data.TIME);
        show(p,null);
    }
    static boolean take(ServerPlayer p,OathholdCitizen actor,int way){
        var a=actor.ringRunner();
        if(a==null || !SeventhPane.valid(p) || !actor.willing(p) || current(p)!=null)return false;
        var at=OathholdLaw.chart(p.level(),actor.workplace()).orElse(null);
        if(at==null)return false;
        var h=new BlockPos(at.originX(),at.baseY(),at.originZ());
        var seat=a.post();
        if(!h.offset(seat.lx(),seat.ly(),seat.lz()).equals(actor.workplace()))return false;
        var c=new Course(h,a.id(),way,0,0);
        if(c.next()==null)return false;
        p.setAttached(Data.RACE,c);
        show(p,c.mark());
        return true;
    }
    private static void step(ServerPlayer p,Course c){
        if(c.next()==null || !p.isAlive()){cancel(p);return;}
        if(p.level().dimension()!=Level.OVERWORLD || p.isSpectator()){
            p.removeAttached(Data.TIME);
            show(p,null);
            return;
        }
        if(goal(p)==null)show(p,c.mark());
        boolean free=!p.isPassenger() && !p.isFallFlying() && !p.getAbilities().flying;
        var clock=p.getAttached(Data.TIME);
        if(clock!=null && !clock.keep(p.position(),free))p.removeAttached(Data.TIME);
        if(!free || !c.onStripe(p.position()) || !SeventhPane.valid(p))return;
        BlockPos at=c.mark();
        var level=p.level();
        if(!level.getBlockState(at).is(CHISELED_QUARTZ_BLOCK))return;
        boolean across=c.next().eastWest();
        for(int side:new int[]{-3,3}){
            var lamp=at.offset(across?0:side,0,across?side:0);
            if(!level.hasChunkAt(lamp) || !level.getBlockState(lamp).is(OCHRE_FROGLIGHT))return;
        }
        level.playSound(null,at,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.8F,.68F+c.visited*.271F);
        long now=level.getGameTime();
        if(c.visited==RUN){
            int elapsed=p.getAttached(Data.TIME)==null?0:(int)Math.clamp(now-c.start,1L,(long)Integer.MAX_VALUE);
            finish(p,c.next(),elapsed);
        }else{
            if(c.visited==0)p.setAttached(Data.TIME,new Stopwatch(p.position()));
            var leg=c.cross(now);
            p.setAttached(Data.RACE,leg);
            show(p,leg.mark());
            p.sendOverlayMessage(Component.literal(leg.news()).withStyle(ChatFormatting.GOLD));
        }
    }

    static String time(int ticks){return String.format(Locale.ROOT,"%.2f s",ticks/20.0);}
    private static void finish(ServerPlayer p,RingRunner f,int ticks){
        cancel(p);
        var before=book(p);
        var after=before.post(f,ticks);
        int xp=before.gain(after);
        p.setAttached(Data.BOOK,after);
        String stamp=ticks==0?"Delivered":time(ticks)+
            (ticks==after.best?"   ·   Personal best":"   ·   Best "+time(after.best));
        p.sendSystemMessage(Component.literal(f.name()+"   ·   "+f.sign().mark+"   ·   "+stamp+
            "   ·   "+after.count()+" of 7 signs").withStyle(ChatFormatting.GOLD));
        p.sendSystemMessage(Component.literal(f.story().opening()).withStyle(ChatFormatting.GRAY));
        p.sendSystemMessage(Component.literal(f.story().reply()).withStyle(ChatFormatting.AQUA));
        if(xp==0)return;
        p.giveExperiencePoints(xp);
        if(after.count()==1)McEntities.placeItemBackInInventory(p,new ItemStack(Items.STRING));
        p.sendSystemMessage(Component.literal(xp+" XP   ·   "+Wayfarer.note(after.count())).withStyle(ChatFormatting.GREEN));
    }
}
