package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.ClockworkHouse.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.FamilySupper.*;

/** A wind-up fleet. The visitor sees their own endings. Only the
 * little hull they have launched and its wake are public. Nothing
 * spawns, takes up an inventory slot or keeps distant chunks awake. */
public final class LittleFleet {
    private LittleFleet(){}
    private static final class Data {
        static final AttachmentType<Integer> HULL=AttachmentRegistry.create(Wildercord.id("little_fleet"),
            b->b.persistent(Codec.intRange(-6,6)).copyOnDeath()
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<Long> WIND=AttachmentRegistry.create(Wildercord.id("winding_key"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> LAST=AttachmentRegistry.create(Wildercord.id("little_rescue"),
            b->b.persistent(Codec.LONG).copyOnDeath().syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> WAKE=AttachmentRegistry.create(Wildercord.id("rescue_wake"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(s->{
            if((s.getTickCount()&3)!=0)return;
            for(var who:s.getPlayerList().getPlayers())checkAir(who);
        });
    }

    /** Positive hulls sail, negative hulls are stowed. */
    public static int hull(Player p){return p.getAttachedOrElse(Data.HULL,0);}
    public static long winding(Player p){return p.getAttachedOrElse(Data.WIND,0L);}
    public static long wake(Player p){return p.getAttachedOrElse(Data.WAKE,-1000L);}
    static long last(ServerPlayer p){return p.getAttachedOrElse(Data.LAST,Long.MIN_VALUE);}
    static String title(int i){return CrewSeat.get(i+1).ship();}
    static int launch(int active,int meal,int ship){
        if(ship<0 || ship>=6 || ending(meal,ship)==0)return active;
        return ship+1;
    }
    static void choose(ServerPlayer p,int i){
        int ship=launch(hull(p),page(p),i);
        if(ship!=i+1)return;
        p.setAttached(Data.HULL,ship);
        var m=p.level();
        m.playSound(null,p.blockPosition(),SoundEvents.BOAT_PADDLE_WATER,SoundSource.PLAYERS,.7F,1.19F);
        say(p,"The little "+title(i)+"   ·   Look beside your feet. /adventurer supper boats stow");
        if(served(page(p))==ALL)say(p,"All hands aboard. "+(last(p)<TournamentPrizes.day(p)?
            "Once before dawn, the crew can give you air underwater.":"Next rescue at dawn."));
    }
    static int travel(ServerPlayer p,boolean sail){
        int before=hull(p),i=Math.abs(before)-1;
        if(i<0 || i>=6 || ending(page(p),i)==0){
            say(p,"Talk to the puppeteers at the west stair after serving a guest. /adventurer supper boats");
            return 0;
        }
        p.setAttached(Data.HULL,(sail?1:-1)*(i+1));
        say(p,"The little "+title(i)+(sail?" takes to the waves. /adventurer supper boats stow":
            " is safely packed away. /adventurer supper boats launch"));
        return 1;
    }
    static void trail(ServerPlayer p){
        if(hull(p)!=0){
            int i=Math.abs(hull(p))-1;
            String air=served(page(p))==ALL?(last(p)<TournamentPrizes.day(p)?"Air ready. ":"Next rescue at dawn. "):
                "Serve all six to get a breath of air once a day. ";
            say(p,"Little "+title(i)+"   ·   "+(hull(p)>0?air+"/adventurer supper boats stow":
                "Packed away. /adventurer supper boats launch"));
        }else if(served(page(p))!=0){
            int i=Integer.numberOfTrailingZeros(served(page(p)));
            var r=CrewSeat.get(i+29);
            var c=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
            var a=r.post();
            String where=c==null?"":"   ·   "+new BlockPos(c.originX()+a.lx(),c.baseY()+a.ly(),c.originZ()+a.lz()).toShortString();
            say(p,"The west stair   ·   "+r.name()+" has a little "+title(i)+" for you."+where);
        }
    }

    static boolean ready(int boat,int dinners,int air,long last,long day){
        return boat>0 && boat<=6 && served(dinners)==ALL && air<=32 && last<day;
    }
    private static void checkAir(ServerPlayer p){
        if(p.getAirSupply()>32 || !p.isAlive() || p.isSpectator() || p.isCreative() || !p.isUnderWater()
                || p.hasEffect(MobEffects.WATER_BREATHING) || p.hasEffect(MobEffects.CONDUIT_POWER))return;
        long day=TournamentPrizes.day(p);
        if(!ready(hull(p),page(p),p.getAirSupply(),last(p),day))return;
        p.setAttached(Data.LAST,day);
        p.setAttached(Data.WAKE,p.level().getGameTime());
        p.setAirSupply(p.getMaxAirSupply());
        p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,400,0));
        p.level().sendParticles(ParticleTypes.BUBBLE,p.getX(),p.getEyeY(),p.getZ(),14,.27,.34,.27,.12);
        p.level().playSound(null,p.blockPosition(),SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE,SoundSource.PLAYERS,.7F,1.16F);
        say(p,"The little "+title(hull(p)-1)+"   ·   A pocket of air for twenty seconds. The crew will be ready again at dawn.");
    }

    /** A press on the gold apron rewinds this one visitor's show. */
    static InteractionResult wind(ServerPlayer p,BlockPos at,BlockPos home){
        if(!p.getMainHandItem().isEmpty() || !at.closerToCenterThan(p.position(),5.5) || !SeventhPane.valid(p))
            return InteractionResult.PASS;
        for(int i=0;i<6;i++){
            if(!home.offset(x(i)-side(i),y(i)+1,z(i)).equals(at))continue;
            if(!intact(p,home,i))return InteractionResult.PASS;
            long now=p.level().getGameTime(),old=winding(p);
            if(old!=0 && now>=old>>>3 && now-(old>>>3)<14)return InteractionResult.SUCCESS;
            p.setAttached(Data.WIND,(now<<3)|(i+1));
            p.level().playSound(null,at,SoundEvents.TRIPWIRE_CLICK_ON,SoundSource.BLOCKS,.83F,.91F);
            p.level().sendParticles(ParticleTypes.WAX_ON,at.getX()+.5-side(i)*.59,at.getY()+.5,at.getZ()+.5,7,.05,.27,.34,.187);
            var r=CrewSeat.get(i+29);
            var v=StageStory.tale(i);
            int end=ending(page(p),i);
            say(p,title(i)+"   ·   "+v.line(end)+(end==0?" Ask "+r.name()+" about the ending.":""));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    static boolean intact(ServerPlayer p,BlockPos home,int i){
        var l=p.level();
        var a=home.offset(x(i),y(i)+5,z(i));
        var b=home.offset(x(i)-side(i),y(i)+1,z(i));
        var world=l.getChunkSource();
        return world.hasChunk(a.getX()>>4,a.getZ()>>4) && world.hasChunk(b.getX()>>4,b.getZ()>>4)
            && l.getBlockState(a).is(Blocks.SEA_LANTERN) && l.getBlockState(b).is(Blocks.GOLD_BLOCK);
    }
}
