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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.FestivalStage.*;
import static net.minecraft.commands.Commands.literal;
import static java.lang.Math.*;

/** Two free street games. Bystanders see the same dance and shuttle
 * even when several people take part. Judge a rising edge, not held
 * crouch. A partner interrupted in conversation costs no points. */
public final class FeatherGame {
    private FeatherGame(){}
    private static final int SUN=32;
    private static final class Data {
        static final AttachmentType<Integer> TIES=AttachmentRegistry.create(Wildercord.id("feather_troupe"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> STEP=AttachmentRegistry.create(Wildercord.id("lion_step"),
            b->b.persistent(Codec.LONG).copyOnDeath().syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Run> PLAY=AttachmentRegistry.create(Wildercord.id("borrowed_legs"),b->{});
        static void init(){}
    }
    private static final class Run {
        final BlockPos city;
        final boolean west;
        final long since;
        Cue cue;
        int points,done;
        boolean last,hit,tapped,retry;
        Run(BlockPos city,boolean west,long now,boolean down){
            this.city=city;this.west=west;since=now;last=down;
            cue=next(west,now+38);
        }
        void advance(){
            cue=next(west,cue.time()+1);
            hit=tapped=retry=false;
        }
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(s->{
            for(var p:s.getPlayerList().getPlayers()){
                var game=p.getAttached(Data.PLAY);
                if(game!=null)tick(p,game);
            }
        });
    }
    public static int flags(Player p){return p.getAttachedOrElse(Data.TIES,0);}
    public static boolean active(ServerPlayer p){return p.hasAttached(Data.PLAY);}
    public static Cue playing(ServerPlayer p){
        var game=p.getAttached(Data.PLAY);
        return game==null?null:game.cue;
    }
    public static int attempts(ServerPlayer p){
        var game=p.getAttached(Data.PLAY);
        return game==null?0:game.done;
    }
    public static boolean sun(int bits){return (bits&SUN)!=0;}
    public static long step(Player p){return p.getAttachedOrElse(Data.STEP,-5000L);}
    private static boolean ready(ServerPlayer p){
        return WatchCall.eligible(p) && SeventhPane.valid(p) && !p.isPassenger() && !p.isFallFlying() &&
            !ReedPassage.sailing(p) && !LetterRun.flying(p) && !GlassHome.travelling(p);
    }
    private static boolean company(ServerPlayer p,Run run){
        var box=new AABB(run.city.offset(run.west?-40:40,2,268)).inflate(5.971,2,6.73);
        int mask=0;
        for(var a:p.level().getEntitiesOfClass(OathholdCitizen.class,box,q->q.performer()!=null)){
            if(!a.lighting() || !a.isAlive() || a.isInvisible())continue;
            int id=a.performer().id();
            if(id==actor(run.west,0))mask|=1;
            if(id==actor(run.west,1))mask|=2;
        }
        return mask==3;
    }
    static InteractionResult touch(ServerPlayer p,BlockPos at){
        if(!p.getMainHandItem().isEmpty() || !at.closerToCenterThan(p.position(),5))return InteractionResult.PASS;
        var home=WingForge.city(p);
        if(home==null)return InteractionResult.PASS;
        int side=lane(at.subtract(home));
        if(side==0)return InteractionResult.PASS;
        if(!ready(p))return InteractionResult.FAIL;
        if(active(p))return InteractionResult.SUCCESS_SERVER;
        var run=new Run(home,side<0,p.level().getGameTime(),p.isShiftKeyDown());
        if(!company(p,run)){
            say(p,run.west?"Give the lion room to dress. Try again in a moment.":"Wait for Suri and Tavi to get back into position.");
            return InteractionResult.SUCCESS_SERVER;
        }
        p.setAttached(Data.PLAY,run);
        say(p,run.west?
            "Borrowed Legs   ·   Face the lion. Stand on the bright tile and tap crouch on the drum. Four in six.":
            "Borrowed Legs   ·   Face the fountain. Step to the bright tile and tap crouch when the feathers land. Five in eight.");
        return InteractionResult.SUCCESS_SERVER;
    }
    static boolean atFeet(double x,double y,double z){
        return x*x+z*z<=.938*.938 && y>=-.134 && y<.29;
    }
    private static void tick(ServerPlayer p,Run run){
        var level=p.level();
        long now=level.getGameTime();
        boolean west=run.west;
        var centre=run.city.offset(copper(west,0));
        if(now-run.since>1800 || now<run.since || !centre.closerToCenterThan(p.position(),7.51)
            || !ready(p) || !run.city.equals(WingForge.city(p))){
            drop(p);return;
        }
        var cue=run.cue;
        int size=rounds(west);
        var at=run.city.offset(copper(west,cue.row()));
        double x=at.getX()+.5,y=at.getY()+1.042,z=at.getZ()+.5;
        long lead=cue.time()-now;
        boolean down=p.isShiftKeyDown(),tap=down && !run.last;
        run.last=down;
        if(cue.inTime(now) && !run.retry && (lead==EARLY || lead==0 || tap) && !company(p,run))run.retry=true;
        if(tap && cue.inTime(now) && !run.tapped){
            run.tapped=true;
            run.hit=p.onGround() && atFeet(p.getX()-x,p.getY()-y,p.getZ()-z) &&
                level.getBlockState(at).is(net.minecraft.world.level.block.Blocks.CHISELED_COPPER.waxed().unaffected());
        }
        if(lead>=-LATE){
            if(lead==EARLY || lead==0){
                level.playSound(null,at,west?SoundEvents.NOTE_BLOCK_BASEDRUM.value():SoundEvents.NOTE_BLOCK_CHIME.value(),
                    SoundSource.PLAYERS,lead==0?.66F:.36F,lead==0?1.45F:.84F);
            }
            if(now%3==0 || lead==0){
                double a=max(0,min(1,lead/27.));
                for(int j=0;j<4;j++){
                    double theta=j*PI*.5+now*.113;
                    p.level().sendParticles(p,run.hit?ParticleTypes.HAPPY_VILLAGER:ParticleTypes.END_ROD,false,false,
                        x+(.356+.281*a)*cos(theta),y+.036,z+(.356+.281*a)*sin(theta),1,.03,.05,.03,0);
                }
            }
            if(now%4==0 || lead==0 || tap){
                String guide=run.hit?"Good!":run.tapped?"Missed the stone":cue.place(west)+(lead<=EARLY?"   ·   Crouch!":"");
                p.sendOverlayMessage(Component.literal((west?"Drums":"Feathers")+"   "+(run.done+1)+"/"+size+
                    "    ·    "+guide+"    ·    "+run.points+" good"));
            }
            return;
        }
        if(run.retry || !company(p,run)){
            p.sendOverlayMessage(Component.literal("Waiting for our pair. We'll take that one again."));
            run.advance();
            return;
        }
        if(run.hit){
            run.points++;
            level.sendParticles(ParticleTypes.WAX_ON,x,y+.474,z,9,.315,.382,.259,.034);
            level.playSound(null,at,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.72F,1.2F+run.points*.062F);
        }else level.playSound(null,at,SoundEvents.BAMBOO_WOOD_HIT,SoundSource.PLAYERS,.72F,.613F);
        run.done++;
        if(run.done<size){run.advance();return;}
        finish(p,run);
    }
    private static void finish(ServerPlayer p,Run run){
        p.removeAttached(Data.PLAY);
        int before=flags(p);
        int after=prizes(before,run.west,run.points);
        int pts=65*Integer.bitCount((before^after)&(LION|GAME))+85*Integer.bitCount((before^after)&(MOON|STAR));
        String result=(run.west?"Orren":"Vilas")+"   ·   "+run.points+" of "+rounds(run.west)+". ";
        if(pts>0){
            p.setAttached(Data.TIES,after);
            p.giveExperiencePoints(pts);
            say(p,result+(run.west?"You woke the lion.":"Your feather's on our rail.")+"   +"+pts+" XP");
            if(complete(after))say(p,gold(after)?(after&TOLD)==0?"Two perfect games. Tell Ivy or Ash which bells you want.   /adventurer feather":"Two perfect games. Your leap now lasts twice as long.   /adventurer feather":
                "Tell Ivy which colours to put on your ankle bells. She's inside the lion.   /adventurer feather");
            else say(p,run.west?"Try the shuttle on the other side of Clock Road.":"Across Clock Road the lion is waiting for you.");
        }else say(p,result+(run.points<needed(run.west)?"Release crouch between touches. Want another go?":"I could watch you all day."));
    }
    static String sew(ServerPlayer p,boolean scarlet){
        int n=flags(p);
        if(!complete(n) || !ready(p))return "Come see me after you've tried both games.";
        boolean first=(n&TOLD)==0;
        p.setAttached(Data.TIES,scarlet?n|TOLD|SUN:(n|TOLD)&~SUN);
        if(first)p.giveExperiencePoints(120);
        return (scarlet?"Orren's scarlet, for the drum.":"Suri's blue, for the sky.")+
            " You've got a pair of our ankle bells now. Use /adventurer feather leap wherever you need a higher step."+(first?"   +120 XP":"");
    }
    private static int leap(ServerPlayer p){
        int n=flags(p);
        if((n&TOLD)==0)return guide(p);
        if(!ready(p) || !p.onGround())return 0;
        long t=p.level().getGameTime(),elapsed=t-step(p);
        if(elapsed>=0 && elapsed<2400){
            say(p,"The bells will wake again in "+((2419-elapsed)/20)+" seconds.");
            return 0;
        }
        p.setAttached(Data.STEP,t);
        int duration=gold(n)?1200:600;
        p.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST,duration,2,false,false));
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,duration+120,0,false,false));
        p.level().playSound(null,p.blockPosition(),SoundEvents.NOTE_BLOCK_CHIME.value(),SoundSource.PLAYERS,.63F,1.289F);
        say(p,"Borrowed Legs   ·   Jump high for "+(duration/20)+" seconds. Six more seconds of soft landings.");
        return 1;
    }
    private static int guide(ServerPlayer p){
        int n=flags(p);
        var h=WingForge.city(p);
        say(p,"Borrowed Legs   ·   Outside Sovereign Sun. Touch a copper floor tile by a fountain with your hand empty.");
        if((n&GAME)==0 || (n&STAR)==0)say(p,"East   ·   The shuttle"+((n&GAME)!=0?"   ·   Won":"")+
            (h==null?"":"   ·   "+h.offset(copper(false,0)).toShortString()));
        if((n&LION)==0 || (n&MOON)==0)say(p,"West   ·   The lion"+((n&LION)!=0?"   ·   Won":"")+
            (h==null?"":"   ·   "+h.offset(copper(true,0)).toShortString()));
        if(complete(n))say(p,(n&TOLD)!=0?"Your ankle bells   ·   /adventurer feather leap   ·   "+
            (gold(n)?"Both perfect.":"Two perfect games double your time."):"Speak to Ivy or Ash inside the lion for your ankle bells.");
        return 1;
    }
    private static int drop(ServerPlayer p){
        if(!active(p))return 0;
        p.removeAttached(Data.PLAY);
        say(p,"Out of the ring. You can join again when you're ready.");
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("feather").executes(c->guide(c.getSource().getPlayerOrException()))
            .then(literal("leap").executes(c->leap(c.getSource().getPlayerOrException())))
            .then(literal("leave").executes(c->drop(c.getSource().getPlayerOrException())));
    }
}
