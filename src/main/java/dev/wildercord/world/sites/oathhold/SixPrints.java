package dev.wildercord.world.sites.oathhold;

import java.util.UUID;
import dev.wildercord.Wildercord;
import dev.wildercord.wildlife.*;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.cast.Targets;
import net.minecraft.world.level.block.CampfireBlock;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.commands.Commands.literal;
import static java.lang.Math.*;

/** The pictures on the caravan walls were made from life. To mend
 * one, go into the country and sit with a living example. A rubbing
 * keeps the first location, even after the original has wandered off. */
public final class SixPrints {
    private SixPrints(){}
    public static final int VISIT=608;
    /** In a shared portrait, remember where the friend and visitor
     * were standing. Moving the camera cannot move their little guest. */
    public record Fire(BlockPos at,int company,int choice,long began,int seats){
        public Fire(BlockPos at,int company,int choice,long began){this(at,company,choice,began,0);}
        static int turn(BlockPos fire,Vec3 p){
            return (int)round(atan2(p.x-fire.getX()-.5,p.z-fire.getZ()-.5)*512/PI)&1023;
        }
        public static int pair(BlockPos fire,Vec3 viewer,Vec3 friend){
            return 1<<20|turn(fire,viewer)<<10|turn(fire,friend);
        }
        public double friend(){return (seats&1023)*PI/512;}
        public double viewer(){return (seats>>10&1023)*PI/512;}
    }
    private static final class Data{
        static final AttachmentType<CampBook> PAGES=AttachmentRegistry.create(Wildercord.id("field_sketches"),
            b->b.persistent(CampBook.SAVE).copyOnDeath().syncWith(CampBook.WIRE,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Sitting> LAP=AttachmentRegistry.create(Wildercord.id("study_wildlife"),b->{});
        static final AttachmentType<Fire> FIRESIDE=AttachmentRegistry.create(Wildercord.id("hearth_animals"),
            b->b.syncWith(StreamCodec.composite(BlockPos.STREAM_CODEC,Fire::at,ByteBufCodecs.VAR_INT,Fire::company,
                ByteBufCodecs.VAR_INT,Fire::choice,ByteBufCodecs.VAR_LONG,Fire::began,ByteBufCodecs.VAR_INT,Fire::seats,Fire::new),AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var f=fire(p);
                long t=p.level().getGameTime();
                if(f!=null && (t-f.began()>=VISIT || t<f.began() || !p.isAlive() || p.level().dimension()!=Level.OVERWORLD ||
                    !f.at().closerToCenterThan(p.position(),38) || t%6==0 && !lit(p.level().getBlockState(f.at()))))
                    p.removeAttached(Data.FIRESIDE);
                if(t%4!=0)continue;
                var b=read(p);
                if(b.open() && b.pages().size()<6 && p.isShiftKeyDown() && !p.isSprinting() && valid(p)){
                    follow(p,b);
                }else if(p.getAttached(Data.LAP)!=null)p.removeAttached(Data.LAP);
            }
        });
    }
    public static CampBook read(Player p){return p==null?CampBook.NEW:p.getAttachedOrElse(Data.PAGES,CampBook.NEW);}
    public static Fire fire(Player p){return p==null?null:p.getAttached(Data.FIRESIDE);}
    public static boolean lit(BlockState b){return b.getBlock() instanceof CampfireBlock && b.getValue(CampfireBlock.LIT);}
    static WildCamp kind(LivingEntity a){
        if(a instanceof LumenStag)return WildCamp.STAG;
        if(a instanceof Rimehare)return WildCamp.HARE;
        if(a instanceof ThistleHedgehog)return WildCamp.HEDGE;
        if(a instanceof Glimmerwing)return WildCamp.MOTH;
        if(a instanceof Cinderfox)return WildCamp.FOX;
        if(a instanceof MossbackTortoise)return WildCamp.MOSS;
        return null;
    }
    static boolean held(WildCamp c,Item item,boolean fish){
        return switch(c){
            case STAG -> item==Items.AIR;
            case HARE,HEDGE -> item==Items.SWEET_BERRIES;
            case MOTH -> item==Items.TORCH || item==Items.SOUL_TORCH || item==Items.LANTERN || item==Items.SOUL_LANTERN;
            case FOX -> item==Items.RABBIT || item==Items.COOKED_RABBIT || fish;
            case MOSS -> item==Items.RED_MUSHROOM || item==Items.BROWN_MUSHROOM || item==Items.BLUE_ORCHID;
        };
    }
    static boolean ready(LivingEntity a){
        if(a instanceof LumenStag d)return !d.frightened() && (d.pose()==LumenStag.WATCHING || d.pose()==LumenStag.BOWING);
        if(a instanceof ThistleHedgehog d)return !d.curled();
        if(a instanceof MossbackTortoise d)return !d.hidden();
        return a instanceof Rimehare || a instanceof Glimmerwing || a instanceof Cinderfox;
    }
    static final class Sitting {
        final UUID who;
        int lines;
        long last;
        Sitting(UUID who){this.who=who;}
        int advance(long t,boolean draw){
            if(t<last || t-last>12)lines=0;
            if(draw){
                lines=min(6,lines+1);
                last=t;
            }
            return lines;
        }
    }
    static boolean aimed(Vec3 eye,Vec3 look,Vec3 point,double girth,boolean moth){
        var span=point.subtract(eye);
        double depth=span.dot(look);
        double tolerance=max(.44,girth*.53)+(moth?.531:.078);
        return depth>0 && depth<=11 && span.lengthSqr()-depth*depth<tolerance*tolerance;
    }
    private static void overlay(ServerPlayer p,String text,int c){
        p.sendOverlayMessage(Component.literal(text).withColor(c));
    }
    private static void follow(ServerPlayer p,CampBook book){
        var l=p.level();
        var last=p.getAttached(Data.LAP);
        if(WingForge.city(p)!=null){
            if(last!=null)p.removeAttached(Data.LAP);
            return;
        }
        var eye=p.getEyePosition();
        var look=p.getLookAngle();
        LivingEntity pick=null;
        double nearest=121;
        for(var a:l.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(11),e->kind(e)!=null)){
            var c=kind(a);
            if(book.get(c)!=null || a.isInvisible() || !a.isAlive())continue;
            var point=a.getBoundingBox().getCenter();
            double dist=eye.distanceToSqr(point);
            if(dist>=nearest || !aimed(eye,look,point,a.getBbWidth(),c==WildCamp.MOTH) ||
                !p.hasLineOfSight(a) || OathholdLaw.chart(l,a.blockPosition()).isPresent())continue;
            nearest=dist;pick=a;
        }
        if(pick==null){
            if(last!=null && l.getGameTime()-last.last>12)p.removeAttached(Data.LAP);
            return;
        }
        var c=kind(pick);
        var ink=p.getMainHandItem();
        if(!held(c,ink.getItem(),c==WildCamp.FOX && FoxCompanions.fish(ink))){
            overlay(p,c.kind+"   ·   Show "+c.item()+".",0xffdc88);return;
        }
        if(c==WildCamp.HARE && p.distanceToSqr(pick)>36){
            overlay(p,"Let the hare come closer.",0xffdc88);return;
        }
        if(!ready(pick)){
            overlay(p,c.kind+"   ·   Wait for the eyes.",0xffdc88);return;
        }
        if(last==null || !last.who.equals(pick.getUUID())){
            last=new Sitting(pick.getUUID());p.setAttached(Data.LAP,last);
        }
        int n=last.advance(l.getGameTime(),true);
        if(n<6){
            overlay(p,c.kind+"   ·   "+"◆".repeat(n)+"◇".repeat(6-n),0xa3ffed);return;
        }
        var pos=pick.blockPosition();
        var key=l.getBiome(pos).unwrapKey();
        if(key.isEmpty())return;
        p.removeAttached(Data.LAP);
        p.setAttached(Data.PAGES,book.trace(c,pos,key.get().identifier()));
        page(p,1.37F);
        overlay(p,c.kind+"   ·   A moving picture",0xffea7e);
        say(p,"Under the Stars   ·   "+c.kind+" at "+pos.toShortString()+". Bring the sketch to "+
            FieldHand.guide(c).name()+" by the "+c.gate()+" gate.");
    }
    private static void page(ServerPlayer p,float pitch){
        p.level().playSound(null,p.blockPosition(),SoundEvents.BOOK_PAGE_TURN,SoundSource.PLAYERS,.89F,pitch);
    }
    private static boolean near(ServerPlayer p,OathholdCitizen actor){
        var f=actor.fieldHand();
        if(f==null || !valid(p) || !actor.isAlive() || actor.level()!=p.level() || !actor.willing(p) ||
           !p.hasLineOfSight(actor) || actor.distanceToSqr(p)>36 || !actor.workplace().closerToCenterThan(actor.position(),5))return false;
        var h=WingForge.city(p);
        var b=f.post();
        return h!=null && h.offset(b.lx(),b.ly(),b.lz()).equals(actor.workplace());
    }
    static boolean take(ServerPlayer p,OathholdCitizen a){
        if(!near(p,a) || read(p).started())return false;
        p.setAttached(Data.PAGES,read(p).visit(a.fieldHand().camp()));
        page(p,1.12F);
        say(p,"Under the Stars   ·   Crouch and watch a wild animal outside the city. /adventurer prints gives the six studies.");
        return true;
    }
    static boolean bind(ServerPlayer p,OathholdCitizen a){
        if(!near(p,a) || a.fieldHand().job()!=FieldHand.Job.KEEPER)return false;
        var c=a.fieldHand().camp();
        var b=read(p);var after=b.print(c);
        if(after==b)return false;
        p.setAttached(Data.PAGES,after);
        int xp=after.finished()==6?400:100;
        p.giveExperiencePoints(xp);
        page(p,1.718F);
        say(p,c.kind+"   ·   "+xp+" XP   ·   Watch the garden. "+after.finished()+" of six prints are moving again.");
        say(p,"Crouch and touch a lit campfire empty-handed for "+c.gift+". The others will gather to eat.");
        return true;
    }
    static boolean favourite(ServerPlayer p,OathholdCitizen actor){
        return near(p,actor) && choose(p,actor.fieldHand().camp());
    }
    public static boolean choose(ServerPlayer p,WildCamp c){
        var b=read(p);
        if(!b.done(c))return false;
        p.setAttached(Data.PAGES,b.choose(c));
        page(p,1.43F);return true;
    }
    static Holder<MobEffect> gift(WildCamp c){
        return switch(c){
            case STAG->MobEffects.NIGHT_VISION;
            case HARE->MobEffects.SPEED;
            case HEDGE->MobEffects.ABSORPTION;
            case MOTH->MobEffects.SLOW_FALLING;
            case FOX->MobEffects.FIRE_RESISTANCE;
            case MOSS->MobEffects.WATER_BREATHING;
        };
    }
    static int duration(int count){return min(6,max(1,count))*600+1200;}
    private static boolean company(ServerPlayer p,LivingEntity other){
        if(other==p || !other.isAlive() || other.isSpectator() || other.distanceToSqr(p)>64 || !p.hasLineOfSight(other))return false;
        if(other instanceof SectMember f)return f.company().walking() && f.company().with(p);
        return Targets.isAlly(p,other);
    }
    private static void supper(LivingEntity friend,int count){
        friend.heal(count+2);
        if(friend instanceof ServerPlayer a)a.getFoodData().eat(2+count,.51F);
    }
    static InteractionResult touch(ServerPlayer p,BlockPos at){
        var b=read(p);
        if(!b.open() || b.finished()==0 || !valid(p) || !p.isShiftKeyDown() || !p.getMainHandItem().isEmpty() ||
            !at.closerToCenterThan(p.position(),5) || !lit(p.level().getBlockState(at)))return InteractionResult.PASS;
        long t=p.level().getGameTime();
        var after=b.share(t);
        if(b==after){
            overlay(p,"Next supper in "+((b.dinner()-t+19)/20)+" seconds.",0xffdc88);
            return InteractionResult.SUCCESS_SERVER;
        }
        p.setAttached(Data.PAGES,after);
        var c=b.choice();
        var guests=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(8),e->company(p,e));
        int pair=0;
        for(var other:guests){
            if(other instanceof SectMember pupil && at.closerToCenterThan(other.position(),8)){
                pair=Fire.pair(at,p.position(),pupil.position());
                if(pupil.favouriteAnimal()==c)break;
            }
        }
        p.setAttached(Data.FIRESIDE,new Fire(at.immutable(),b.flags()&63,c.slot(),t,pair));
        int n=b.finished();
        p.addEffect(new MobEffectInstance(gift(c),duration(n),0,false,false,true));
        supper(p,n);
        for(var other:guests){
            supper(other,n);
            if(other instanceof SectMember pupil)pupil.watchFire(p);
        }
        p.level().sendParticles(ParticleTypes.GLOW,at.getX()+.5,at.getY()+.669,at.getZ()+.5,24,.61,.21,.61,.017);
        page(p,.72F);
        say(p,"Under the Stars   ·   "+c.kind+" brings "+c.gift+" for "+(duration(n)/20)+" seconds.");
        return InteractionResult.SUCCESS_SERVER;
    }
    private static int show(ServerPlayer p,int mode){
        var b=read(p);
        if(mode<0 && b.started())b=b.fold(mode== -1);
        if(mode>0){
            var c=WildCamp.ALL.get(mode-1);
            if(!b.done(c)){
                say(p,"Bring the "+c.kind.toLowerCase(java.util.Locale.ROOT)+" sketch to "+FieldHand.guide(c).name()+" first.");
                return 0;
            }
            b=b.choose(c);
        }
        if(!b.equals(read(p)))p.setAttached(Data.PAGES,b);
        String title="Under the Stars   ·   "+b.pages().size()+" seen   ·   "+b.finished()+" back at the wagon";
        say(p,title);
        if(!b.started())say(p,"Ask a naturalist for a sketchbook beside any outer land gate.");
        else if(!b.open())say(p,"Your book is closed. /adventurer prints open.");
        else say(p,"Hold the bait, crouch and watch beyond the walls. The page remembers six sightings.");
        var h=WingForge.city(p);
        for(var c:WildCamp.ALL){
            var q=b.get(c);
            String name=c.name().toLowerCase(java.util.Locale.ROOT);
            var guide=FieldHand.guide(c);
            var at=guide.post();
            String where=h==null?c.gate()+" gate":h.offset(at.lx(),at.ly(),at.lz()).toShortString();
            say(p,c.kind+"   ·   "+(q==null?c.study():q.place()+"   ·   "+q.where().toShortString()));
            if(!b.started() || q!=null && !b.done(c))say(p,guide.name()+"   ·   "+where);
            if(b.done(c))say(p,(b.choice()==c?"◆ ":"")+" /adventurer prints "+name+"   ·   "+c.gift);
        }
        if(b.finished()>0)say(p,"Crouch and touch a lit campfire with an empty hand. /adventurer prints close folds the book.");
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var node=literal("prints").executes(s->show(s.getSource().getPlayerOrException(),0))
            .then(literal("open").executes(s->show(s.getSource().getPlayerOrException(),-2)))
            .then(literal("close").executes(s->show(s.getSource().getPlayerOrException(),-1)));
        for(var c:WildCamp.ALL)node.then(literal(c.name().toLowerCase(java.util.Locale.ROOT))
            .executes(s->show(s.getSource().getPlayerOrException(),c.slot()+1)));
        return node;
    }
}
