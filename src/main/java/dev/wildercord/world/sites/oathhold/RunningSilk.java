package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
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
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SilkRoad.*;
import static java.lang.Math.*;

/** Other players see only the little dragon and its reaction. Each
 * visitor has a private route and their own answer at the organ. */
public final class RunningSilk {
    private RunningSilk(){}
    private static final class Data {
        static final AttachmentType<Integer> PAGES=AttachmentRegistry.create(Wildercord.id("masque_card"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Integer> SCARF=AttachmentRegistry.create(Wildercord.id("silk_dragon"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<Long> HEART=AttachmentRegistry.create(Wildercord.id("silk_guard"),
            b->b.persistent(Codec.LONG).copyOnDeath().syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    public static int page(Player p){return p.getAttachedOrElse(Data.PAGES,0);}
    public static int pet(Player p){return p.getAttachedOrElse(Data.SCARF,0);}
    public static long last(Player p){return p.getAttachedOrElse(Data.HEART,-REST);}
    private static void write(ServerPlayer p,int before,int bits){
        if(before!=bits)p.setAttached(Data.PAGES,bits);
        if(awake(bits)!=pet(p))p.setAttached(Data.SCARF,awake(bits));
    }

    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var player:server.getPlayerList().getPlayers()){
                int bits=page(player);
                if(bits!=0 && !joined(bits) && player.tickCount%2==0)along(player,bits);
            }
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,base,taken,blocked)->{
            if(!(entity instanceof ServerPlayer p) || blocked || taken<=0 || !p.isAlive() ||
                    p.isCreative() || p.isSpectator() || p.getHealth()>.5F*p.getMaxHealth() ||
                    !(source.getEntity() instanceof Enemy))return;
            int colour=awake(page(p));
            if(colour==0)return;
            long now=p.level().getGameTime();
            if(!ready(now,last(p)))return;
            p.setAttached(Data.HEART,now);
            if(colour<0){
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,200,0,false,false,true));
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,200,0,false,false,true));
            }else{
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,164,0,false,false,true));
                p.addEffect(new MobEffectInstance(MobEffects.SPEED,164,0,false,false,true));
            }
            chime(p,p.blockPosition(),colour,true);
            p.sendOverlayMessage(Component.literal(colour<0?"Marigold catches the blow":"Raincoat finds you a way out"));
        });
    }

    private static BlockPos city(ServerPlayer p){
        if(p.level().dimension()!=Level.OVERWORLD)return null;
        var a=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        return a==null?null:new BlockPos(a.originX(),a.baseY(),a.originZ());
    }
    private static void chime(ServerPlayer p,BlockPos key,int colour,boolean all){
        var l=p.level();
        l.playSound(null,key,all?SoundEvents.PLAYER_LEVELUP:SoundEvents.AMETHYST_BLOCK_CHIME,
            SoundSource.PLAYERS,.7F,colour==0?1.14F:colour>0?1.42F:.89F);
        l.sendParticles(colour>0?ParticleTypes.END_ROD:ParticleTypes.CHERRY_LEAVES,
            key.getX()+.5,key.getY()+1.425,key.getZ()+.5,all?33:16,.6,.378,.65,.075);
    }
    static int offer(ServerPlayer p,Mummer f){
        int old=page(p);
        var h=city(p);
        if(!SeventhPane.valid(p) || h==null ||
            !h.offset(f.home().lx(),1,f.home().lz()).closerToCenterThan(p.position(),12))return old;
        int bits=invite(old,f.side());
        if(bits!=old){
            write(p,old,bits);
            chime(p,p.blockPosition(),f.side(),false);
            if(!f.choir())say(p,"Carry the silk   ·   Walk over the five lights. Your first step is at "+
                mark(h,f.side(),0).above().toShortString()+". /adventurer masque");
        }
        return bits;
    }
    private static void along(ServerPlayer p,int bits){
        if(!p.onGround() || !SeventhPane.valid(p) || p.isPassenger() || p.isSleeping() ||
                p.getAbilities().flying || p.hurtTime>0)return;
        var here=p.blockPosition().below();
        var l=p.level();
        if(!l.getBlockState(here).is(Blocks.SEA_LANTERN) && !l.getBlockState(here).is(Blocks.GOLD_BLOCK))return;
        var h=city(p);
        if(h==null)return;
        int s=here.getX()<h.getX()?-1:1;
        int i=steps(bits,s);
        if(!invited(bits,s) || i>=LENGTH)return;
        var point=mark(h,s,i);
        if(point.getY()!=here.getY() || here.distManhattan(point)>1 || !l.hasChunkAt(point) ||
                !l.getBlockState(point).is(Blocks.SEA_LANTERN))return;
        int after=cross(bits,s,i);
        boolean win=i==4;
        write(p,bits,after);
        chime(p,point,s,win);
        if(win){
            p.giveExperiencePoints(120);
            say(p,(s<0?"Marigold":"Raincoat")+"   ·   120 XP   ·   "+
                (joined(after)?"Find the singers on the steps behind the north abbey.":
                    "One strip of silk. Take the other dragon home too."));
        }else p.sendOverlayMessage(Component.literal((i+1)+" / 5     Next lantern   "+mark(h,s,i+1).above().toShortString()));
    }

    static InteractionResult key(ServerPlayer p,BlockPos key){
        if(!p.getMainHandItem().isEmpty() || !SeventhPane.valid(p) || !key.closerToCenterThan(p.position(),5.23))
            return InteractionResult.PASS;
        var h=city(p);
        if(h==null)return InteractionResult.PASS;
        int x=key.getX()-h.getX();
        if(abs(x)>3 || x%3!=0 || !key.equals(h.offset(x,1,-671)))return InteractionResult.PASS;
        int s=x/3,bits=page(p);
        var l=p.level();
        if(!l.getBlockState(key).is(s<0?Blocks.REDSTONE_BLOCK:s>0?Blocks.LAPIS_BLOCK:Blocks.GOLD_BLOCK)
            || !l.getBlockState(h.offset(0,4,MasqueStreet.ORGAN)).is(Blocks.SEA_LANTERN))return InteractionResult.PASS;
        if(!stage(bits)){
            say(p,"Ask a singer for the thirteenth place. Bring both ends of the dance from the Exchange.");
        }else if(dragon(bits)!=0){
            say(p,"The name is cut in brass. /adventurer masque call to send the dragon out or call it home.");
        }else{
            int next=play(bits,s);
            write(p,bits,next);
            chime(p,key,s,dragon(next)!=0);
            if(dragon(next)!=0){
                p.giveExperiencePoints(360);
                say(p,"The Thirteenth Place   ·   360 XP. A stitch of the dragon has taken flight. "+gift(next));
                say(p,"It rests for two minutes after helping. /adventurer masque call to tuck it away or call it out.");
            }else say(p,lesson(next));
        }
        return InteractionResult.SUCCESS;
    }
    static String gift(int n){
        return dragon(n)<0?"Marigold gives you two gold hearts and fire resistance after a monster leaves you at half health or less.":
            "Raincoat gives you regeneration and speed after a monster leaves you at half health or less.";
    }
    static String lesson(int bits){
        if(first(bits)==0)return "Touch red for Marigold's shield or blue for Raincoat's healing. Then gold, then the other colour.";
        return (first(bits)<0?"Marigold":"Raincoat")+" is listening. "+(!knot(bits)?"Touch the gold stop in the middle.":
            first(bits)<0?"Finish on blue.":"Finish on red.");
    }
    static int call(ServerPlayer p){
        int bits=page(p);
        if(dragon(bits)==0)return guide(p);
        int next=toggle(bits);
        write(p,bits,next);
        say(p,(dragon(bits)<0?"Marigold":"Raincoat")+(awake(next)==0?" is asleep in your collar. The guard is off.":" flies beside you."));
        return 1;
    }
    static int guide(ServerPlayer p){
        int bits=page(p);
        say(p,"The Thirteenth Place   ·   Marigold "+steps(bits,-1)+"/5   ·   Raincoat "+steps(bits,1)+"/5");
        var h=city(p);
        if(dragon(bits)!=0){
            say(p,gift(bits));
            long wait=max(0,REST-(p.level().getGameTime()-last(p)));
            say(p,(awake(bits)==0?"Tucked away":wait==0?"Standing guard":"Resting another "+((wait+19)/20)+" seconds")+
                "   ·   /adventurer masque call");
        }else if(joined(bits)){
            say(p,"Behind the north abbey"+(h==null?".":" at "+h.offset(0,1,Mummer.ABBEY).toShortString()+".")+
                (stage(bits)?" Empty hand on the organ. "+lesson(bits):" Ask a singer for a place."));
        }else for(int s:new int[]{-1,1}){
            int i=steps(bits,s);
            if(i>=LENGTH)continue;
            String side=s<0?"West of the Exchange fountain":"East of the Exchange fountain";
            say(p,side+(invited(bits,s)?". Walk the next light":". Ask a dancer to join")+
                (h==null?".":" near "+mark(h,s,i).above().toShortString()+"."));
        }
        return 1;
    }
}
