package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.RiverHand.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.literal;
import static java.lang.Math.*;

/** One Sail Up. Four pennants, the old boatman's daughter and one
 * more search for someone the tide book never counted as a passenger.
 * Road records and choice of ending travel between cities. A cast,
 * like the fish itself, belongs to this particular bend. */
public final class SailBook {
    private SailBook(){}
    public static final int READY=240, HIGH=256, LOOSE=512, FINISH=HIGH|LOOSE, SLEEP=1024;
    public static final int LOTA=43;
    public static final int ARRIVE=62;
    public record Cast(BlockPos home,int bend,int step,long start){
        public int mark(){return Towline.post(bend,step);}
        public int last(){return Towline.post(bend,step-1);}
        public boolean over(){return step>=Towline.length(bend);}
        public BlockPos next(){return Towline.place(home,bend,mark());}
    }
    private static final class Data {
        static final AttachmentType<Integer> FLAGS=AttachmentRegistry.create(Wildercord.id("one_sail"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Cast> RUN=AttachmentRegistry.create(Wildercord.id("river_cast"),
            b->b.syncWith(StreamCodec.composite(BlockPos.STREAM_CODEC,Cast::home,ByteBufCodecs.VAR_INT,Cast::bend,
                ByteBufCodecs.VAR_INT,Cast::step,ByteBufCodecs.VAR_LONG,Cast::start,Cast::new),AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> LAST=AttachmentRegistry.create(Wildercord.id("shoal_day"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Long> SWIM=AttachmentRegistry.create(Wildercord.id("river_rescue"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    public static int flags(Player p){return p.getAttachedOrElse(Data.FLAGS,0);}
    public static long rescue(Player p){return p.getAttachedOrElse(Data.SWIM,0L);}
    public static Cast cast(Player p){return p.getAttached(Data.RUN);}
    public static boolean watched(int flags,int k){return (flags&(16<<k))!=0;}
    static boolean all(int flags){return (flags&READY)==READY;}
    public static int raised(int flags){return Integer.bitCount(flags&READY);}
    static int accept(int flags,RiverHand f,int answer){
        if(answer==6)return flags|(1<<f.bend());
        if(f.id()!=LOTA || !all(flags) || (flags&FINISH)!=0)return flags;
        if(answer==8 || answer==9)return flags|(answer==8?HIGH:LOOSE);
        return flags;
    }
    static int hear(ServerPlayer p,RiverHand f,int answer){
        int before=flags(p),now=accept(before,f,answer);
        if(before!=now){
            p.setAttached(Data.FLAGS,now);
            if((now&FINISH)!=0 && (before&FINISH)==0){
                p.giveExperiencePoints(200);
                ring(p,p.blockPosition(),true);
                status(p);
            }
        }
        if(answer==6)explain(p,f.bend());
        return now;
    }
    private static void ring(ServerPlayer p,BlockPos at,boolean end){
        var l=p.level();
        l.playSound(null,at,end?SoundEvents.BELL_RESONATE:SoundEvents.FISHING_BOBBER_SPLASH,
            SoundSource.PLAYERS,.852F,end?.892F:1.216F);
        l.sendParticles(ParticleTypes.GLOW,at.getX()+.5,at.getY()+1.27,at.getZ()+.5,21,.63,.483,.63,.078);
    }
    private static void explain(ServerPlayer p,int k){
        var scene=Playbill.watching(p);
        if(scene==null)return;
        var where=Towline.place(scene.origin(),k,0);
        say(p,"Bell of "+BELLS[k]+"   ·   Outside corner of the canal, "+where.toShortString()+
            ". Touch the pearl with your bare hand. Follow "+FISH[k]+" to the flags.   ·   /adventurer sail");
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("sail").executes(c->status(c.getSource().getPlayerOrException()))
            .then(literal("watch").executes(c->rest(c.getSource().getPlayerOrException(),false)))
            .then(literal("rest").executes(c->rest(c.getSource().getPlayerOrException(),true)));
    }
    private static int rest(ServerPlayer p,boolean pause){
        int f=flags(p);
        if((f&FINISH)!=0)p.setAttached(Data.FLAGS,pause?f|SLEEP:f&~SLEEP);
        return status(p);
    }
    static int status(ServerPlayer p){
        var scene=Playbill.watching(p);
        int f=flags(p);
        String title="One Sail Up   ·   "+raised(f)+" of 4";
        if((f&FINISH)!=0){
            boolean crew=(f&LOOSE)!=0;
            say(p,title+"   ·   "+((f&SLEEP)!=0?"Resting   ·   /adventurer sail watch":available(p)?
                "Watching   ·   /adventurer sail rest":"Back at dawn   ·   /adventurer sail rest")+
                "\nOnce a day when you run low on air, the shoal brings breath, night sight and swift swimming "+
                (crew?"to you and nearby friends for 55s.":"for 90s, with haste for deep work."));
            return 1;
        }
        if(all(f)){
            var q=RiverHand.get(LOTA).post();
            say(p,title+"   ·   Find Lota Coil by the western warehouses at the Bell of Salt."+
                (scene==null?"":" "+scene.origin().offset(q.lx(),q.ly(),q.lz()).toShortString()));
            return 1;
        }
        if(scene==null){say(p,title+"   ·   Ask at one of the four watch bells around the ring canal in Oathhold.");return 1;}
        var r=cast(p);
        if(r!=null && !r.over() && r.home.equals(scene.origin())){clue(p,r);return 1;}
        double best=Double.POSITIVE_INFINITY;
        int chosen=0;
        for(int k=0;k<4;k++)if(!watched(f,k)){
            var pos=Towline.place(scene.origin(),k,0);
            double d=pos.distSqr(p.blockPosition());
            if(d<best){best=d;chosen=k;}
        }
        if((f&(1<<chosen))!=0)explain(p,chosen);
        else say(p,title+"   ·   Talk to any of the river hands near the Bell of "+BELLS[chosen]+
            " at "+offset(scene.origin(),chosen,0,1,0).toShortString()+". Ask about the sail.");
        return 1;
    }

    static boolean accepts(Cast a,BlockPos h,int k,int post,long clock){
        return a!=null && !a.over() && a.bend==k && a.home.equals(h) && post==a.mark() && clock-a.start>=ARRIVE;
    }
    private static void clue(ServerPlayer p,Cast r){
        var next=r.next();
        var d=next.subtract(p.blockPosition());
        String side=abs(d.getX())>abs(d.getZ())?d.getX()>0?"east":"west":d.getZ()>0?"south":"north";
        say(p,FISH[r.bend]+"   ·   "+(r.step+1)+" / "+Towline.length(r.bend)+
            "   ·   Follow the towpath "+side+". Touch the glowing flag post at "+next.toShortString()+".");
    }
    private static boolean fishing(ServerPlayer p){
        return GardenShade.eligible(p) && !p.isPassenger() && !p.isInWater() && !p.getAbilities().flying;
    }

    static InteractionResult touch(ServerPlayer p,BlockPos at){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isWithinBlockInteractionRange(at,0))
            return InteractionResult.PASS;
        var scene=Playbill.watching(p);
        if(scene==null)return InteractionResult.PASS;
        var h=scene.origin();
        int k=Towline.bend(at.getX()-h.getX(),at.getZ()-h.getZ());
        int post=Towline.station(h,k,at);
        if(post==9 || !p.level().getBlockState(at).is(Blocks.SEA_LANTERN))return InteractionResult.PASS;
        var court=OathholdLaw.chart(p.level(),at).orElse(null);
        if(court==null || court.originX()!=h.getX() || court.baseY()!=h.getY() || court.originZ()!=h.getZ())
            return InteractionResult.PASS;
        if(!fishing(p) || !p.onGround() || abs(p.getY()-h.getY()-1)>.571){
            say(p,"Come up onto the towpath with a hand free.");
            return InteractionResult.FAIL;
        }
        int f=flags(p);
        if((f&(1<<k))==0){
            say(p,"A bit of cloth is caught inside. Ask a river hand at the Bell of "+BELLS[k]+" what happened.");
            return InteractionResult.SUCCESS_SERVER;
        }
        Cast r=cast(p);
        long now=p.level().getGameTime();
        if(post!=0 && !accepts(r,h,k,post,now)){
            if(r!=null && r.bend==k && !r.over() && r.home.equals(h)){
                if(r.mark()==post)say(p,"Wait for "+FISH[k]+" to reach the pole.");
                else clue(p,r);
            }else if(r!=null && r.bend==k && r.home.equals(h) && r.over()){
                say(p,FISH[k]+" has gone back for the little one.");
                status(p);
            }else explain(p,k);
            return InteractionResult.SUCCESS_SERVER;
        }
        var next=new Cast(h,k,post==0?0:r.step+1,now);
        p.setAttached(Data.RUN,next);
        ring(p,at,next.over());
        if(!next.over())clue(p,next);
        else if(!watched(f,k)){
            p.setAttached(Data.FLAGS,f|(16<<k));
            p.giveExperiencePoints(50);
            say(p,FISH[k]+"   ·   "+FOUND[k]+"   ·   50 XP");
            status(p);
        }else say(p,"The knot is still safe. "+FISH[k]+" has come back to see you.");
        return InteractionResult.SUCCESS_SERVER;
    }
    private static final String[] FOUND={
        "A piece of tin. Two small fish are scratched into it, swimming together.",
        "A white thread from Lota's sail. Something has been chewing the loose end.",
        "A loop of black wool. Just the right size for a very small fin.",
        "From the lining of a glove, a sketch of a boat and two fish. One has a black bow."
    };
    static void init(){
        Data.init();
        FlyBook.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                long now=p.level().getGameTime();
                var r=cast(p);
                if(r!=null){
                    var scene=Playbill.watching(p);
                    var pos=Towline.place(r.home,r.bend,0);
                    long age=now-r.start;
                    if(age<0 || (r.over() && age>228) || scene==null || !scene.origin().equals(r.home)
                        || !p.isAlive() || p.distanceToSqr(pos.getX(),pos.getY(),pos.getZ())>106*106){
                        p.removeAttached(Data.RUN);
                    }else if(!r.over() && age==ARRIVE){
                        var at=r.next();
                        if(p.level().getChunkSource().getChunkNow(at.getX()>>4,at.getZ()>>4)!=null)ring(p,at,true);
                        p.sendOverlayMessage(Component.literal(FISH[r.bend]+" is waiting by the flag."));
                    }
                }
                if(p.tickCount%5==0 && (flags(p)&FINISH)!=0)listen(p,now);
            }
        });
    }

    private static boolean available(ServerPlayer p){
        return p.getAttachedOrElse(Data.LAST,Long.MIN_VALUE)<TournamentPrizes.day(p);
    }
    static boolean help(int flags,int air,boolean ready){
        return (flags&FINISH)!=0 && (flags&SLEEP)==0 && air<=42 && ready;
    }
    private static void listen(ServerPlayer p,long now){
        long aim=rescue(p);
        if(aim!=0 && (now>aim || !p.isAlive()))p.removeAttached(Data.SWIM);
        int f=flags(p);
        if(!p.isUnderWater() || !help(f,p.getAirSupply(),available(p)) || !GardenShade.eligible(p))return;
        boolean wide=(f&LOOSE)!=0;
        p.setAttached(Data.LAST,TournamentPrizes.day(p));
        p.setAttached(Data.SWIM,now+(wide?55:90)*20);
        air(p,wide);
        if(wide){
            for(var friend:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(10))){
                if(friend==p || !friend.isAlive() || !friend.isUnderWater() || p.distanceToSqr(friend)>100
                    || !p.hasLineOfSight(friend) || !GardenShade.friend(p,friend))continue;
                air(friend,true);
            }
        }
        ring(p,p.blockPosition(),false);
        p.sendOverlayMessage(Component.literal(wide?"The loose sail   ·   Air for the crew":"The high sail   ·   Air for the dive"));
    }
    private static void air(LivingEntity p,boolean wide){
        p.setAirSupply(p.getMaxAirSupply());
        int ticks=(wide?55:90)*20;
        p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,ticks,0,false,false,true));
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,ticks,0,false,false,true));
        p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE,ticks,0,false,false,true));
        if(!wide)p.addEffect(new MobEffectInstance(MobEffects.HASTE,ticks,1,false,false,true));
    }
}
