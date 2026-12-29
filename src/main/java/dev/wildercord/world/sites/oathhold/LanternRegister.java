package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.LampBook.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;

/** Private pins and pages. The only thing shared is the paper lantern
 * somebody has just released from the foot of the Lamp Bearer. */
public final class LanternRegister {
    private LanternRegister(){}

    public record Entry(BlockPos at,String clue,int kind){
        static final StreamCodec<RegistryFriendlyByteBuf,Entry> CODEC=StreamCodec.composite(
            BlockPos.STREAM_CODEC,Entry::at,ByteBufCodecs.stringUtf8(384),Entry::clue,
            ByteBufCodecs.VAR_INT,Entry::kind,Entry::new);
        public boolean started(){return (kind&1)!=0;}
        public boolean ready(){return (kind&2)!=0;}
        public boolean other(){return (kind&4)!=0;}
    }

    public record Page(List<Entry> entries,int book,int selected,boolean here) implements CustomPacketPayload {
        public static final Type<Page> TYPE=new Type<>(Wildercord.id("register_spread"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Page> CODEC=StreamCodec.composite(
            Entry.CODEC.apply(ByteBufCodecs.list(COUNT)),Page::entries,ByteBufCodecs.VAR_INT,Page::book,
            ByteBufCodecs.VAR_INT,Page::selected,ByteBufCodecs.BOOL,Page::here,Page::new);
        @Override public Type<Page> type(){return TYPE;}
    }
    public record Bird(int story,BlockPos at){}
    public record Flight(int story,long time,BlockPos root){}
    private static final class Data {
        static final AttachmentType<Integer> LETTERS=AttachmentRegistry.create(Wildercord.id("lantern_letters"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Bird> GUIDE=AttachmentRegistry.create(Wildercord.id("lantern_bird"),
            b->b.syncWith(StreamCodec.composite(ByteBufCodecs.VAR_INT,Bird::story,BlockPos.STREAM_CODEC,Bird::at,
                Bird::new),AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Flight> AIR=AttachmentRegistry.create(Wildercord.id("lantern_ascent"),
            b->b.syncWith(StreamCodec.composite(ByteBufCodecs.VAR_INT,Flight::story,ByteBufCodecs.VAR_LONG,Flight::time,
                BlockPos.STREAM_CODEC,Flight::root,Flight::new),AttachmentSyncPredicate.all()));
        static void init(){}
    }
    public static int letters(Player p){return p.getAttachedOrElse(Data.LETTERS,0);}
    public static Bird guide(Player p){return p.getAttached(Data.GUIDE);}
    public static Flight air(Player p){return p.getAttached(Data.AIR);}

    static void init(){
        Data.init();
        GroundEnd.init();
        PayloadTypeRegistry.clientboundPlay().register(Page.TYPE,Page.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MarinerChart.TYPE,MarinerChart.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers())if((server.getTickCount()+p.getId())%10==0)tick(p);
        });
    }

    private static BlockPos home(ServerPlayer p){
        var city=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        return city==null?null:new BlockPos(city.originX(),city.baseY(),city.originZ());
    }
    public static Component invite(){
        return Component.literal("Open the Lantern Register").withStyle(ChatFormatting.GOLD)
            .withStyle(s->s.withUnderlined(true).withClickEvent(new ClickEvent.RunCommand("/adventurer register")));
    }

    private static Entry entry(ServerPlayer p,BlockPos h,int bits,LanternStory s){
        int page=s.page(p);
        boolean ready=s.finished(page);
        int kind=(page!=0?1:0)|(ready?2:0)|(s.other(page)?4:0);
        if(ready && !s.in(bits))return new Entry(h.offset(DESK),
            "A letter for you. Touch the gold desk on the south rim of the Lamp Bearer's fountain with an empty hand. Mark this page to send it first.",kind);
        var pos=p.blockPosition().subtract(h);
        var note=s.note(page,TideKeys.night(p.getUUID()),pos.getX(),pos.getY(),pos.getZ());
        return new Entry(note.at(h),note.line(),kind);
    }
    private static int finished(ServerPlayer p){
        int mask=0;
        for(var s:LanternStory.ALL)if(s.finished(s.page(p)))mask|=s.bit();
        return mask;
    }

    static int open(ServerPlayer p,int preferred){
        var here=home(p);
        var pos=here==null?BlockPos.ZERO:here;
        int bits=letters(p);
        var list=new ArrayList<Entry>(COUNT);
        double d=Double.MAX_VALUE;
        int nearest=0;
        for(var s:LanternStory.ALL){
            var e=entry(p,pos,bits,s);
            list.add(e);
            double test=e.at.distToCenterSqr(p.position());
            if(!s.in(bits) && test<d){nearest=s.ordinal();d=test;}
        }
        int start=valid(preferred)?preferred:focus(bits)>=0?focus(bits):here==null?0:nearest;
        if(here!=null && (bits&SEEN)==0){
            bits|=SEEN;
            p.setAttached(Data.LETTERS,bits);
        }
        if(ServerPlayNetworking.canSend(p,Page.TYPE)){
            ServerPlayNetworking.send(p,new Page(List.copyOf(list),bits,start,here!=null));
        }else{
            var s=LanternStory.ALL.get(start);
            say(p,s.title+"   ·   "+list.get(start).clue+"   ·   /adventurer "+s.key);
        }
        return 1;
    }

    static int chart(ServerPlayer p){
        var h=home(p);
        if(!ServerPlayNetworking.canSend(p,MarinerChart.TYPE)){
            say(p,"Oathhold map   ·   /adventurer register map followed by a route name.");
            say(p,String.join(", ",MarinerRoute.ALL.stream().map(r->r.key).toList()));
            return 1;
        }
        var list=MarinerRoute.ALL.stream().map(r->r.ink(p,h)).toList();
        ServerPlayNetworking.send(p,new MarinerChart(h==null?BlockPos.ZERO:h,h!=null,letters(p),list));
        return 1;
    }

    static int point(ServerPlayer p,MarinerChart.Pin pin){
        var h=home(p);
        long ink=pin.route().ink(p,h);
        var e=pin.route()==MarinerRoute.SUPPER?KitchenMap.place(p,h,pin.index(ink),ink):pin.place(ink);
        var at=switch(pin.route()){
            case COURT -> CourtMap.destination(p,pin,h);
            case WINDOWS -> CranePassage.destination(p,pin,h);
            case SUPPER -> KitchenMap.destination(p,pin,h,ink);
            default -> h==null?null:h.offset(e.local());
        };
        if(pin.school() && at==null){
            say(p,"Get to know someone at that school first. At 8 bond the swallow can remember the way.");
            return 0;
        }
        p.setAttached(Data.LETTERS,pin.push(letters(p)));
        if(pin.school()){
            var friend=CourtMap.read(p).address(CourtRoll.of(p),pin.stop());
            say(p,e.name()+"   ·   Find "+friend.name()+" at "+Petition.ALL.get(pin.stop()).road.title+".");
        }else say(p,pin.route().title+"   ·   "+e.name()+"   ·   "+e.hint());
        say(p,(at==null?"The swallow will meet you in Oathhold.":at.toShortString())+
            "   ·   /adventurer register map   ·   /adventurer register clear");
        set(p,at==null || p.level().dimension()!=Level.OVERWORLD?null:new Bird(pin.bird(),at));
        return 1;
    }

    static int follow(ServerPlayer p,int i){
        if(!valid(i) && i!=-1)return 0;
        int bits=letters(p);
        p.setAttached(Data.LETTERS,mark(bits,i));
        if(i<0){
            say(p,"The swallow folds its wings. Your letters are safe.");
            set(p,null);
        }else{
            var s=LanternStory.ALL.get(i);
            var h=home(p);
            var e=entry(p,h==null?BlockPos.ZERO:h,bits,s);
            say(p,s.title+"   ·   "+e.clue);
            say(p,(h==null?"The swallow will meet you in Oathhold.":e.at.toShortString())+
                "   ·   /adventurer register   ·   /adventurer register clear");
            set(p,h==null?null:new Bird(i,e.at));
        }
        return 1;
    }
    static int breeze(ServerPlayer p){
        int b=letters(p);
        if(wind(b)==0){say(p,"Send up three lanterns to earn the fair wind.");return 0;}
        p.setAttached(Data.LETTERS,turn(b));
        say(p,quiet(b)?"Fair wind on. Follow a marked page to walk faster in Oathhold.":"Fair wind off.");
        return 1;
    }
    private static void set(ServerPlayer p,Bird next){
        var now=guide(p);
        if(next==null){
            if(now!=null)p.removeAttached(Data.GUIDE);
        }else if(!next.equals(now))p.setAttached(Data.GUIDE,next);
    }

    private static void tick(ServerPlayer p){
        var f=air(p);
        if(f!=null && (p.level().dimension()!=Level.OVERWORLD || delay(p.level().getGameTime(),f.time)==0))
            p.removeAttached(Data.AIR);
        int b=letters(p);
        int i=focus(b);
        var chart=MarinerChart.pin(b);
        if(i<0 && chart==null && (b&SEEN)!=0)return;
        if(p.level().dimension()!=Level.OVERWORLD || p.isSpectator() || !p.isAlive()){
            set(p,null);return;
        }
        var v=Playbill.watching(p);
        if(v==null){
            // A personal address can be followed across the Overworld.
            // The city's fair wind stays within its usual bounds.
            var gate=chart==null?null:switch(chart.route()){
                case COURT -> CourtMap.destination(p,chart,null);
                case WINDOWS -> CranePassage.destination(p,chart,null);
                case SUPPER -> KitchenMap.destination(p,chart,null,KitchenMap.ink(p));
                default -> null;
            };
            set(p,gate==null?null:new Bird(chart.bird(),gate));
            return;
        }
        var h=v.origin();
        if((b&SEEN)==0 && p.tickCount>=35 && p.getY()>=h.getY()-8){
            b|=SEEN;
            p.setAttached(Data.LETTERS,b);
            p.sendSystemMessage(Component.literal("Welcome to Oathhold. Ten windows, ten people waiting for an answer. ")
                .withStyle(ChatFormatting.YELLOW).append(invite()).append("   /adventurer register"));
        }
        if(chart!=null && chart.route()==MarinerRoute.COURT){
            var dest=CourtMap.destination(p,chart,h);
            set(p,dest==null?null:new Bird(chart.bird(),dest));
        }else if(chart!=null && chart.route()==MarinerRoute.WINDOWS){
            var dest=CranePassage.destination(p,chart,h);
            set(p,dest==null?null:new Bird(chart.bird(),dest));
        }else if(chart!=null && chart.route()==MarinerRoute.SUPPER){
            var dest=KitchenMap.destination(p,chart,h,KitchenMap.ink(p));
            set(p,dest==null?null:new Bird(chart.bird(),dest));
        }else if(chart!=null){
            var next=chart.place(chart.route().ink(p,h));
            set(p,new Bird(chart.bird(),h.offset(next.local())));
        }else{
            if(i<0)return;
            var next=entry(p,h,b,LanternStory.ALL.get(i));
            set(p,new Bird(i,next.at));
        }
        int rank=wind(b);
        if(rank>0 && !quiet(b) && !p.isPassenger() && !p.getAbilities().flying && SeventhPane.valid(p)){
            var current=p.getEffect(MobEffects.SPEED);
            if(current==null || current.getAmplifier()<rank-1 ||
                    current.getAmplifier()==rank-1 && current.getDuration()<=13)
                p.addEffect(new MobEffectInstance(MobEffects.SPEED,50,rank-1,true,false,false));
        }
    }

    static InteractionResult desk(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || !pos.closerToCenterThan(p.position(),5.25) ||
                !SeventhPane.valid(p))return InteractionResult.PASS;
        var h=home(p);
        if(h==null || !h.offset(DESK).equals(pos) || !p.level().getBlockState(pos).is(Blocks.GOLD_BLOCK) ||
                !p.level().getBlockState(pos.below()).is(Blocks.SEA_LANTERN))return InteractionResult.PASS;
        int bits=letters(p),done=finished(p);
        int i=sendable(bits,done);
        if(p.isShiftKeyDown() || i<0){
            open(p,-1);
            return InteractionResult.SUCCESS;
        }
        long t=p.level().getGameTime();
        var f=air(p);
        if(f!=null && delay(t,f.time)>0){
            say(p,"Wait for the last lantern to reach the sky.");
            return InteractionResult.SUCCESS;
        }
        var story=LanternStory.ALL.get(i);
        int after=seal(bits,i,done)|SEEN;
        p.setAttached(Data.LETTERS,after);
        if(focus(after)<0 && MarinerChart.pin(after)==null)set(p,null);
        p.setAttached(Data.AIR,new Flight(i,t,h));
        p.level().playSound(null,pos,SoundEvents.AMETHYST_CLUSTER_BREAK,SoundSource.PLAYERS,.74F,1.16F);
        p.level().playSound(null,pos,SoundEvents.BELL_BLOCK,SoundSource.PLAYERS,.61F,.76F+.04F*i);
        say(p,story.writer+"   ·   "+story.reply(story.other(story.page(p))));
        say(p,number(after)+" of ten lights in the Lantern Register. Look up.");
        if(wind(bits)!=wind(after))say(p,"Fair wind "+wind(after)+"   ·   Walk faster on a marked route. /adventurer register wind to switch.");
        return InteractionResult.SUCCESS;
    }
}
