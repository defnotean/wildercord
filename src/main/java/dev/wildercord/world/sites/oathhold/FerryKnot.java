package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;
import static dev.wildercord.world.sites.oathhold.RailLesson.*;
import static java.lang.Math.*;
import static net.minecraft.commands.Commands.literal;

/** Four public strokes. Each visitor must wait for the weight, begin
 * on the flower, clear the actual edge, then return for the next one.
 * Every ribbon is personal, even when two people start together. */
public final class FerryKnot {
    private FerryKnot(){}
    public static final int WAIT=0,ARMED=1,EARLY=2,AWAY=3,CONTACT=4;
    public record Round(BlockPos home,int side,long start,int score,int state){
        Round state(int next){return next==state?this:new Round(home,side,start,score,next);}
        Round tally(){return new Round(home,side,start,score+(state==ARMED?1:0),WAIT);}
        public boolean cleared(long t,int index){
            if(index<0 || index>=4)return false;
            long tick=start+(long)LENGTH*index;
            return t>=tick+frame(side,tick).form().hit+7;
        }
    }
    private static final class Data{
        static final AttachmentType<SecondHand> BOOK=AttachmentRegistry.create(Wildercord.id("ferrymans_glove"),
            b->b.persistent(SecondHand.SAVE).copyOnDeath().syncWith(SecondHand.WIRE,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Round> SCHOOL=AttachmentRegistry.create(Wildercord.id("practice_rail"),
            b->b.syncWith(StreamCodec.composite(BlockPos.STREAM_CODEC,Round::home,ByteBufCodecs.VAR_INT,Round::side,
                ByteBufCodecs.VAR_LONG,Round::start,ByteBufCodecs.VAR_INT,Round::score,
                ByteBufCodecs.VAR_INT,Round::state,Round::new),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        SlippingSteel.init();
        LowBank.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var r=round(p);
                if(r!=null)step(p,r);
            }
        });
    }

    public static SecondHand book(Player p){return p==null?SecondHand.NEW:p.getAttachedOrElse(Data.BOOK,SecondHand.NEW);}
    public static Round round(Player p){return p==null?null:p.getAttached(Data.SCHOOL);}
    static void save(ServerPlayer p,SecondHand next){
        var old=book(p);
        if(next.equals(old))return;
        p.setAttached(Data.BOOK,next);
        if(old.worn()!=next.worn() || old.tie()!=next.tie())SlippingSteel.release(p);
        int award=next.award(old);
        if(award>0){
            p.giveExperiencePoints(award);
            say(p,"The Ferryman’s Gloves   ·   "+award+" XP");
        }
    }
    static boolean tie(ServerPlayer p,OathholdCitizen actor,int color){
        if(!visitor(p,actor) || actor.curio().job()!=CurioHands.Job.FERRY)return false;
        var next=book(p).knot(color);
        if(!next.worn())return false;
        save(p,next);
        chime(p,1.19F);
        return true;
    }
    static boolean letter(ServerPlayer p,OathholdCitizen actor){
        if(!visitor(p,actor) || actor.curio().job()!=CurioHands.Job.FERRY)return false;
        var next=book(p).deliver(WatchLights.record(p));
        if(!next.letter())return false;
        save(p,next);
        return true;
    }
    private static boolean visitor(ServerPlayer p,OathholdCitizen actor){
        if(actor==null || actor.curio()==null || !actor.isAlive() || actor.level()!=p.level() ||
            p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor) || !valid(p))return false;
        var h=WingForge.city(p);
        var post=actor.curio().post();
        return h!=null && actor.workplace().equals(h.offset(post.lx(),post.ly(),post.lz()));
    }
    static void hear(ServerPlayer p,net.minecraft.sounds.SoundEvent event,float volume,float pitch){
        var sound=net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event);
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(
            sound,SoundSource.PLAYERS,p.getX(),p.getEyeY(),p.getZ(),volume,pitch,p.getRandom().nextLong()));
    }
    private static void chime(ServerPlayer p,float pitch){
        FerryKnot.hear(p,SoundEvents.AMETHYST_BLOCK_CHIME,.86F,pitch);
    }
    private static boolean hall(ServerPlayer p,BlockPos mark,int side){
        return p.level().getBlockState(mark).is(RopeYards.PRINT) &&
            p.level().getBlockState(mark.offset(0,0,side)).is(RoyalMasonry.GOLD);
    }
    static InteractionResult touch(ServerPlayer p,BlockPos at){
        if(!p.getMainHandItem().isEmpty() || !valid(p))return InteractionResult.PASS;
        var home=WingForge.city(p);
        if(home==null)return InteractionResult.PASS;
        int side=at.getZ()<home.getZ()?-1:1;
        if(!print(home,side).equals(at) || !hall(p,at,side) || !at.closerToCenterThan(p.position(),5))return InteractionResult.PASS;
        if(!center(p.position().subtract(Vec3.atBottomCenterOf(at.above()))) || !p.onGround()){
            say(p,"Stand in the middle of the copper flower. Look down and touch it with an empty hand.");
            return InteractionResult.SUCCESS_SERVER;
        }
        if(round(p)!=null)return InteractionResult.SUCCESS_SERVER;
        p.setAttached(Data.SCHOOL,new Round(home,side,first(side,p.level().getGameTime()),0,WAIT));
        say(p,(side<0?"North slip   ·   Face north. Duck high cuts. Jump low cuts.":
            "South slip   ·   Face south. Step one block sideways.")+" Return to the flower after every pass. Keep three ribbons.");
        chime(p,.79F);
        return InteractionResult.SUCCESS_SERVER;
    }
    static boolean center(Vec3 delta){
        return abs(delta.x)<=.306 && abs(delta.z)<=.306 && abs(delta.y)<=.083;
    }
    static int judge(int state,RailLesson form,int age,Vec3 center,Vec3 feet,AABB body,boolean ground){
        Vec3 d=feet.subtract(center);
        if(age==form.hit-15)return ground && center(d)?ARMED:EARLY;
        if(state!=ARMED)return state;
        if(abs(d.z)>.311 || abs(d.x)>(form.side<0?.311:2.11) || d.y<-.11 || d.y>1.36)return AWAY;
        return form.touched(age,center,body)?CONTACT:ARMED;
    }
    static String why(int state){
        return switch(state){
            case EARLY->"Start on the flower. Wait for the weight.";
            case AWAY->"Stay on the copper.";
            case CONTACT->"Steel caught the ribbon.";
            default->"Ribbon safe!";
        };
    }
    private static void tell(ServerPlayer p,String text,boolean clear){
        p.sendOverlayMessage(Component.literal(text).withColor(clear?0xffdd72:0xc5f6ff));
    }
    private static void step(ServerPlayer p,Round round){
        int s=round.side;
        var mark=print(round.home,s);
        long now=p.level().getGameTime(),dt=now-round.start;
        if(dt< -LENGTH || dt>=4*LENGTH || !p.isAlive() || p.isSpectator() || p.isPassenger() ||
                p.getAbilities().flying || !mark.closerToCenterThan(p.position(),5) || !valid(p) || !hall(p,mark,s)){
            p.removeAttached(Data.SCHOOL);return;
        }
        if(dt<0){
            if(dt%9==0)tell(p,s<0?"Face north. Watch the boom.":"Face south. Watch the hands.",false);
            return;
        }
        int i=(int)dt/LENGTH;
        var f=frame(s,now);
        var form=f.form();
        int until=f.until();
        String count=(i+1)+" / 4   ·   ";
        if(until>15){
            if(dt%6==0)tell(p,count+form.name+"   ·   Stand on the flower.",false);
            return;
        }
        if(until< -7)return;
        var origin=Vec3.atBottomCenterOf(mark.above());
        var next=round.state(judge(round.state,form,f.age(),origin,p.position(),p.getBoundingBox(),p.onGround()));
        if(until==15){
            tell(p,count+form.name+"   ·   "+form.action.call,true);
            chime(p,s<0?form.action==Cut.DUCK?.623F:1.28F:.869F);
        }
        if(until==6 && next.state==ARMED){
            tell(p,count+form.action.call+"!",true);
            chime(p,1.87F);
        }
        if(next.state==CONTACT && round.state!=CONTACT)
            FerryKnot.hear(p,SoundEvents.PLAYER_ATTACK_SWEEP,1,.69F);
        if(until!=-7){
            if(next!=round)p.setAttached(Data.SCHOOL,next);
            return;
        }
        var saved=next.tally();
        boolean clear=next.state==ARMED;
        chime(p,clear?1.61F:.53F);
        if(clear)p.level().sendParticles(ParticleTypes.END_ROD,p.getX(),p.getY()+1.14,p.getZ(),9,.46,.48,.46,.033);
        tell(p,saved.score+" ribbons   ·   "+why(next.state)+(i<3?"   Back to centre.":""),clear);
        if(i<3){
            p.setAttached(Data.SCHOOL,saved);
            return;
        }
        p.removeAttached(Data.SCHOOL);
        var after=book(p).record(s,saved.score);
        save(p,after);
        say(p,(s<0?"North":"South")+" slip   ·   "+saved.score+" / 4   ·   Best "+after.best(s)+" / 4");
        say(p,saved.score>=3?after.path():"Try again on the flower. "+(s<0?"Jump at the high bell.":"Stay to one side until the ribbon rings."));
    }
    static int guide(ServerPlayer p,int set){
        if(set!=0)save(p,book(p).rest(set<0));
        var b=book(p);
        say(p,"The Ferryman’s Gloves   ·   North "+b.north()+"/4   ·   South "+b.south()+"/4   ·   "+b.path());
        if(b.tie()!=SecondHand.BARE){
            say(p,"Move out of a sword stroke. Strike that opponent within two seconds of the flash. "+
                b.rest()/20+" seconds between counters. /adventurer glove hide or show.");
            if(!b.letter())say(p,"Read the log on the Stone Loach, then ask Gerrit or Pavel at the west barracks. Take the news to Ollie.");
        }
        var town=WingForge.city(p);
        if(town!=null){
            for(int s:RoyalMasonry.SIDES)say(p,(s<0?"North":"South")+" flower   ·   "+print(town,s).above().toShortString());
            say(p,"Ollie   ·   "+town.offset(32,1,84).toShortString());
        }
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("glove").executes(c->guide(c.getSource().getPlayerOrException(),0))
            .then(literal("show").executes(c->guide(c.getSource().getPlayerOrException(),1)))
            .then(literal("hide").executes(c->guide(c.getSource().getPlayerOrException(),-1)));
    }
}