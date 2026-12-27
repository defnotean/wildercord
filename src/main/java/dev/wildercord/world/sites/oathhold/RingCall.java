package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;

/** A flag is earned by catching a real exchange in front of this bell.
 * Each watcher gets a separate chance and keeps their own two colours. */
public final class RingCall {
    private RingCall(){}
    private static final AttachmentType<Integer> CALLS=AttachmentRegistry.create(Wildercord.id("called_touches"),
        b->b.persistent(Codec.INT).copyOnDeath());
    private static final AttachmentType<Long> LUNCH=AttachmentRegistry.create(Wildercord.id("games_lunch"),
        b->b.persistent(Codec.LONG).copyOnDeath());
    private static final AttachmentType<Long> QUIET=AttachmentRegistry.create(Wildercord.id("games_quiet"),b->{});
    static void init(){}
    public static int calls(ServerPlayer p){return p.getAttachedOrElse(CALLS,0);}
    public static boolean ate(ServerPlayer p){
        return p.getAttachedOrElse(LUNCH,Long.MIN_VALUE)>=TournamentPrizes.day(p);
    }

    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isAlive() ||
            !pos.closerToCenterThan(p.position(),5.4) || p.level().dimension()!=Level.OVERWORLD)return InteractionResult.PASS;
        var level=p.level();
        var a=OathholdLaw.chart(level,pos).orElse(null);
        if(a==null)return InteractionResult.PASS;
        int x=pos.getX()-a.originX(),y=pos.getY()-a.baseY(),z=pos.getZ()-a.originZ();
        var road=GamesRoad.near(x,z);
        if(road==null || x!=road.x(GamesRoad.STAGE) || z!=road.z(-3) || y<1 || y>3)return InteractionResult.PASS;
        var post=pos.below(y-1);
        var mat=post.offset(0,0,-4*road.side);
        if(!level.hasChunkAt(mat) || !level.getBlockState(mat).is(Blocks.SEA_LANTERN)
            || !level.getBlockState(post).is(Blocks.GILDED_BLACKSTONE)
            || !level.getBlockState(post.above()).is(Blocks.GOLD_BLOCK)
            || !level.getBlockState(post.above(2)).is(Blocks.BELL))return InteractionResult.PASS;
        if(OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return InteractionResult.FAIL;
        long now=level.getGameTime();
        if(now<p.getAttachedOrElse(QUIET,0L))return InteractionResult.SUCCESS;
        var feature=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mat).inflate(5,3,3),
            c->c.games!=null && c.games.road==road && c.games.slot==0 &&
                c.workplace().equals(TrialPair.mark(mat,0)));
        if(feature.size()!=1 || TrialPair.start(feature.getFirst().game())==0){
            say(p,"Give them a moment to find their marks.");
            p.setAttached(QUIET,now+9);
            return InteractionResult.SUCCESS;
        }
        p.setAttached(QUIET,now+20);
        if(!feature.getFirst().games.crossing(now)){
            say(p,"No touch. Let the first swing go by. Ring when the blades spark.");
            return InteractionResult.SUCCESS;
        }
        var points=post.above(2);
        level.playSound(null,points,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.85F,road.day()?1.2F:.83F);
        level.sendParticles(ParticleTypes.FIREWORK,points.getX()+.5,points.getY()+1,points.getZ()+.5,
            18,.33,.21,.33,.083);
        int old=calls(p),next=old|(1<<road.ordinal());
        String colour=road.day()?"Red":"Blue";
        if(old==next){
            say(p,colour+" salutes you again. A clean touch.");
        }else{
            p.setAttached(CALLS,next);
            p.giveExperiencePoints(next==3?150:50);
            say(p,next==3?"Both colours! Lunch with the teams each dawn. A second will tend your wounds after every win on the sand.":
                colour+" salutes you. Call one more under the "+(road.day()?"blue banners to the south.":"red banners to the north."));
        }
        return InteractionResult.SUCCESS;
    }
    static String lunch(ServerPlayer p,GamesRoad.Trade trade){
        if(calls(p)!=3)return "Every second must know both colours. Try the gold bell posts.";
        if(ate(p))return "They ticked you off on my sleeve already. Come again at dawn.";
        p.setAttached(LUNCH,TournamentPrizes.day(p));
        p.getFoodData().eat(7,.77F);
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,160,0));
        return switch(trade){
            case TEA->"Hands round the cup. Get that plum out with the spoon. I've put an extra spoonful of honey in yours.";
            case FISH->"I saved you the crisp bit at the edge. Only the two of us know that's the best part.";
            default->"Two apples and a little bone broth under the crust. Go on, break off a corner with your thumb.";
        };
    }
    static void seconds(ServerPlayer p){
        if(calls(p)==3 && p.getHealth()<p.getMaxHealth()){
            p.heal(4);
            say(p,"You feel a cool towel on your neck. Both teams have come down onto the sand.");
        }
    }
}
