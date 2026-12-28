package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.LentButton.*;
import static java.lang.Math.*;
import static net.minecraft.world.InteractionResult.*;

/** The old button buys a travelling hat. Announce the flight to
 * witnesses, then check the two hands, the receiver and the throw
 * again at landing. Never spawn a loose item or spend a missed apple. */
public final class FruitFly {
    private FruitFly(){}
    public record Flight(int who,long start,int ticks,int style){
        public Vec3 at(Vec3 a,Vec3 b,double time){
            double u=clamp((time-start)/ticks,0,1);
            return a.lerp(b,u).add(0,4*u*(1-u)*min(2.26,.47+a.distanceTo(b)*.177),0);
        }
    }
    private static final class Data {
        static final AttachmentType<LivingEntity> TO=AttachmentRegistry.create(Wildercord.id("apple_guest"),a->{});
        static final AttachmentType<Flight> ARC=AttachmentRegistry.create(Wildercord.id("travelling_apple"),
            b->b.syncWith(StreamCodec.composite(ByteBufCodecs.VAR_INT,Flight::who,ByteBufCodecs.VAR_LONG,Flight::start,
                ByteBufCodecs.VAR_INT,Flight::ticks,ByteBufCodecs.VAR_INT,Flight::style,Flight::new),AttachmentSyncPredicate.all()));
        static final AttachmentType<Long> WAIT=AttachmentRegistry.create(Wildercord.id("apple_rest"),
            a->a.persistent(Codec.LONG).copyOnDeath());
        static void init(){}
    }
    public static Flight flight(Player p){return p.getAttached(Data.ARC);}
    public static long readyAt(ServerPlayer p){return p.getAttachedOrElse(Data.WAIT,0L);}
    static int range(int style){return style==COAT_GIFT?9:style==HAT_GIFT?18:0;}
    static int amount(int style){return style==COAT_GIFT?6:style==HAT_GIFT?4:0;}
    private static boolean hands(Player p){
        return p.getMainHandItem().is(Items.APPLE) && p.getOffhandItem().is(Items.OAK_BUTTON);
    }
    private static boolean sign(Player p,InteractionHand hand){
        return hand==InteractionHand.MAIN_HAND && p.isShiftKeyDown() && !p.isSpectator() && hands(p) && book(p).gift()!=0;
    }
    private static boolean willing(ServerPlayer p,LivingEntity other,int reach){
        if(p==other || p.level()!=other.level() || !other.isAlive() || other.isRemoved() || other.isSpectator() ||
            other.isSleeping() || p.distanceToSqr(other)>reach*reach || !p.hasLineOfSight(other))return false;
        if(other instanceof SectMember m)return m.readyForSnack(p);
        if(other.getHealth()>=other.getMaxHealth())return false;
        if(other instanceof ServerPlayer friend)return friend.isShiftKeyDown();
        return other instanceof OwnableEntity animal && animal.getOwner()==p;
    }
    static double aim(Vec3 eye,Vec3 direction,Vec3 centre,double width){
        var line=centre.subtract(eye);
        double depth=line.dot(direction);
        if(depth<.15)return Double.POSITIVE_INFINITY;
        double dist=sqrt(max(0,line.lengthSqr()-depth*depth));
        return dist>max(.69,width*.61)+.045*depth?Double.POSITIVE_INFINITY:depth*.013+dist/depth;
    }
    private static LivingEntity choose(ServerPlayer p,int reach){
        LivingEntity guest=null;
        double best=Double.POSITIVE_INFINITY;
        var eye=p.getEyePosition();
        var dir=p.getLookAngle();
        for(var other:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(reach))){
            double score=aim(eye,dir,other.getBoundingBox().getCenter(),other.getBbWidth());
            if(score<best && willing(p,other,reach)){guest=other;best=score;}
        }
        return guest;
    }

    private static InteractionResult visit(Player player,LivingEntity chosen){
        if(!(player instanceof ServerPlayer p))return SUCCESS;
        if(!p.isAlive() || p.isSleeping() || flight(p)!=null || !hands(p))return FAIL;
        int style=book(p).gift(),reach=range(style);
        long now=p.level().getGameTime();
        long left=readyAt(p)-now;
        if(left>0){
            p.sendOverlayMessage(Component.literal("The button needs "+((left+19)/20)+" s"));
            return FAIL;
        }
        var guest=chosen!=null?chosen:choose(p,reach);
        if(guest==null || !willing(p,guest,reach)){
            p.sendOverlayMessage(Component.literal("Aim at a hungry pupil, a hurt pet or a hurt crouching player within "+reach+" blocks."));
            return FAIL;
        }
        int span=9+(int)ceil(p.distanceTo(guest)*.81);
        p.setAttached(Data.TO,guest);
        p.setAttached(Data.ARC,new Flight(guest.getId(),now,span,style));
        p.level().playSound(null,p,SoundEvents.SNOWBALL_THROW,SoundSource.PLAYERS,.436F,.928F);
        return SUCCESS;
    }
    private static void land(ServerPlayer p,Flight visit){
        long now=p.level().getGameTime();
        long age=now-visit.start;
        var guest=p.getAttached(Data.TO);
        boolean valid=guest!=null && !guest.isRemoved() && guest.level()==p.level() && guest.getId()==visit.who &&
            p.isAlive() && !p.isSpectator() && !p.isSleeping() && hands(p) && book(p).gift()==visit.style;
        if(valid && age>=0 && age<visit.ticks)return;
        p.removeAttached(Data.TO);
        p.removeAttached(Data.ARC);
        if(!valid || age!=visit.ticks || !willing(p,guest,range(visit.style))){
            p.sendOverlayMessage(Component.literal("The apple is still yours."));
            return;
        }
        if(guest instanceof SectMember m){
            if(!m.catchApple(p))return;
        }else{
            float before=guest.getHealth();
            guest.heal(amount(visit.style));
            if(guest.getHealth()<=before)return;
            if(guest instanceof ServerPlayer friend)friend.getFoodData().eat(4,.3F);
        }
        p.getMainHandItem().consume(1,p);
        p.setAttached(Data.WAIT,now+600);
        var l=p.level();
        l.playSound(null,guest,SoundEvents.GENERIC_EAT,SoundSource.PLAYERS,.668F,1.127F);
        l.sendParticles(ParticleTypes.HAPPY_VILLAGER,guest.getX(),guest.getEyeY(),guest.getZ(),7,.311,.214,.317,.014);
        p.sendOverlayMessage(Component.literal("Caught by ").append(guest.getName()));
    }
    static void init(){
        Data.init();
        UseItemCallback.EVENT.register((p,l,hand)->sign(p,hand)?visit(p,null):PASS);
        UseEntityCallback.EVENT.register((p,l,hand,entity,hit)->
            sign(p,hand) && entity instanceof LivingEntity guest?visit(p,guest):PASS);
        ServerTickEvents.END_SERVER_TICK.register(s->{
            for(var p:s.getPlayerList().getPlayers()){
                var arc=flight(p);
                if(arc!=null)land(p,arc);
            }
        });
    }

    public static String answer(SectCast f,boolean firstToday){
        if(!firstToday)return switch(f){
            case ORCHARD,HERBALIST,GARDENER->"I'll plant the pips from this one.";
            case ELDER,ARCHIVIST,READER,COPYIST->"Another one? You remembered.";
            case DANCER,INTERMEDIATE,RUNNER,SPRINTER->"Next time try my other hand!";
            case ANGLER,SWEEPER,SLEEPER,INSTRUCTOR->"I saved the first core for the birds.";
            default->"Let me have a turn throwing next time.";
        };
        return switch(f){
            case NOVICE->"I caught it! Did the instructor see?";
            case COPYIST->"There's a red thumbprint in my book now.";
            case ORCHARD->"I know that smell. The first frost.";
            case SPRINTER->"You made me run for that one!";
            case VOTARY->"One bite for the hill, the rest for us.";
            case RUNNER->"I usually carry the parcels.";
            case SLEEPER->"If I shut my eyes will there be another?";
            case DANCER->"Right on the beat. Again!";
            case HERBALIST->"I'll keep the peel for tea.";
            case WANDERER->"I could walk another ridge on this.";
            case ANGLER->"It's usually me doing the casting.";
            case READER->"That deserves a whole page.";
            case INTERMEDIATE->"I had to change feet. Good throw.";
            case INNER->"So that's what my empty hand is for.";
            case RINGER->"Catch it high. Keep the thumb loose.";
            case SENTINEL->"Lunch on watch. You have no idea.";
            case INSTRUCTOR->"Good. Now do it with your eyes shut.";
            case ELDER->"A little sour. My favourite.";
            case ARCHIVIST->"No crumbs on the charts. Promise.";
            case SWEEPER->"One less apple to sweep up.";
            case GARDENER->"Save me a cutting from that tree.";
        };
    }
}
