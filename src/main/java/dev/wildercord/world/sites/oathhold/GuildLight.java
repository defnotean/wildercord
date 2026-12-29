package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.Locale;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.GuildOrders.book;
import static net.minecraft.commands.Commands.literal;

/** Each family of guilds contributes one travelling light. Only the
 * equipped model and its last flash are public. A player has one
 * shared wick, even when changing companions, dying or reconnecting. */
public enum GuildLight {
    BOBBIN("Bobbin","phoenix","Slows a long fall","caught your sleeve",
        "We cut the tail from the last three scraps in the drawer. I left the needle in. If you fall, Bobbin can catch your sleeve."),
    FLINT("Flint","lion","Guards you when you catch fire","took the heat",
        "We quench the mane before we fit the hammer. Each lock is a strip of red iron. If you catch fire, Flint will take the heat."),
    ASTER("Aster","owl","Crouch in darkness for night vision","opened the night book",
        "Aster's book holds a page from every lost atlas in the abbey. Crouch in the dark. When you hear a page turn, look up."),
    KEEL("Keel","seahorse","Helps you breathe when air runs low","brought a pocket of air",
        "We bent a single piece of copper round a shell for that tail. There's a bubble tucked in the last turn. Keel knows when to give it to you.");

    public final String name,shape,help,act,story;
    GuildLight(String name,String shape,String help,String act,String story){
        this.name=name;this.shape=shape;this.help=help;this.act=act;this.story=story;
    }
    public int slot(){return ordinal()+1;}
    private static final GuildLight[] ALL=values();
    public static GuildLight at(int slot){return slot>0 && slot<=4?ALL[slot-1]:null;}
    private static final int REST=90*20;
    private static final class Data {
        static final AttachmentType<Integer> SHOW=AttachmentRegistry.create(Wildercord.id("guild_light"),
            b->b.syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<Long> SPARK=AttachmentRegistry.create(Wildercord.id("shared_wick"),
            b->b.persistent(Codec.LONG).copyOnDeath().syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(s->{
            for(var p:s.getPlayerList().getPlayers()){
                var b=book(p);
                if(b.light()==0)continue;
                if(lit(p)==0)share(p,b);
                if(!p.isAlive() || p.isSpectator() || p.isCreative() || p.isSleeping())continue;
                var pet=at(b.light());
                if(pet!=BOBBIN && p.tickCount%4!=0)continue;
                long now=p.level().getGameTime();
                if(left(p,now)==0 && pet.needed(p))pet.wake(p,now,lit(p)>>3);
            }
        });
    }
    public static int lit(Player p){return p.getAttachedOrElse(Data.SHOW,0);}
    public static double age(Player p,double t){
        long stamp=p.getAttachedOrElse(Data.SPARK,-1L);
        return stamp<0 || (stamp&7)!=(lit(p)&7)?-1:t-(stamp>>3);
    }
    private static long left(Player p,long now){
        long stamp=p.getAttachedOrElse(Data.SPARK,-1L);
        return stamp<0?0:rest(now,stamp>>3);
    }
    static long rest(long now,long start){return Math.clamp(REST-(now-start),0,REST);}
    static void share(ServerPlayer p,GuildBook b){
        int model=b.light()==0?0:b.light() | b.rank(b.light()-1)<<3;
        if(model!=lit(p))p.setAttached(Data.SHOW,model);
    }
    private Holder<MobEffect> gift(){
        return switch(this){
            case BOBBIN->MobEffects.SLOW_FALLING;
            case FLINT->MobEffects.FIRE_RESISTANCE;
            case ASTER->MobEffects.NIGHT_VISION;
            case KEEL->MobEffects.WATER_BREATHING;
        };
    }
    private boolean needed(ServerPlayer p){
        if(p.hasEffect(gift()))return false;
        return switch(this){
            case BOBBIN->p.fallDistance>4 && p.getDeltaMovement().y<0 && !p.onGround() &&
                !p.isFallFlying() && !p.getAbilities().flying && !p.isPassenger();
            case FLINT->p.isOnFire();
            case ASTER->p.isShiftKeyDown() && p.level().getMaxLocalRawBrightness(p.blockPosition())<=5;
            case KEEL->p.isUnderWater() && p.getAirSupply()<80;
        };
    }
    public int seconds(int tier){
        return switch(this){
            case BOBBIN->3+2*tier;
            case FLINT->4+3*tier;
            case ASTER->20+10*tier;
            case KEEL->7+5*tier;
        };
    }
    private void wake(ServerPlayer p,long now,int tier){
        if(!p.addEffect(new MobEffectInstance(gift(),20*seconds(tier),0,false,false,true)))return;
        p.setAttached(Data.SPARK,(now<<3)|slot());
        if(this==BOBBIN)p.resetFallDistance();
        if(this==KEEL)p.setAirSupply(p.getMaxAirSupply());
        if(this==FLINT)p.clearFire();
        FerryKnot.hear(p,SoundEvents.NOTE_BLOCK_BELL.value(),.47F,.891F+ordinal()*.185F);
        p.sendOverlayMessage(Component.literal(name+" "+act+"."));
    }
    static int carry(ServerPlayer p,int slot){
        if(slot<0 || slot>ALL.length)return 0;
        var b=book(p);
        var next=b.carry(slot);
        if(next.light()!=slot){
            say(p,"Settle one order on "+GateRoad.values()[slot-1].road+" first.");
            return 0;
        }
        GuildOrders.write(p,b,next,null);
        return guide(p);
    }
    static int guide(ServerPlayer p){
        var b=book(p);
        long delay=left(p,p.level().getGameTime());
        say(p,"Guild lanterns   ·   "+(delay==0?"Ready":(delay+19)/20+" s until the next spark")+
            "   ·   /adventurer orders light");
        for(var light:ALL){
            int rank=b.rank(light.ordinal());
            if(rank==0)continue;
            say(p,(light.slot()==b.light()?"With you   ·   ":"")+light.name+" the "+light.shape+"   ·   "+
                light.help+" ("+light.seconds(rank)+" s)");
        }
        say(p,"Hold a compass or crouch empty-handed in Oathhold to ask the way. Crouch with a compass to call your light back.");
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var branch=literal("light").executes(c->guide(c.getSource().getPlayerOrException()));
        branch.then(literal("rest").executes(c->carry(c.getSource().getPlayerOrException(),0)));
        for(var pet:ALL)branch.then(literal(pet.name.toLowerCase(Locale.ROOT)).executes(
            c->carry(c.getSource().getPlayerOrException(),pet.slot())));
        return branch;
    }
}
