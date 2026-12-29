package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.LifeHistory;
import java.util.HashMap;
import java.util.UUID;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import static net.minecraft.commands.Commands.literal;

/** Walking up to ask is separate from consent. One caller gets the
 * pavement near each player. An unacknowledged offer never opens a
 * screen, and rejoining a server cannot empty a queue of requests. */
public final class Knock {
    private Knock(){}
    static final int NEVER=0, OCCASIONAL=1, NEIGHBOURS=2, OFTEN=3;
    record Space(int frequency,long quiet,UUID companion,long until){
        static final Space CLEAR=new Space(NEIGHBOURS,-1,LifeHistory.NONE,-1);
        static final Codec<Space> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.intRange(NEVER,OFTEN).fieldOf("calls").forGetter(Space::frequency),
            Codec.LONG.fieldOf("quiet").forGetter(Space::quiet),
            UUIDUtil.CODEC.fieldOf("with").forGetter(Space::companion),
            Codec.LONG.fieldOf("until").forGetter(Space::until)
        ).apply(i,Space::new));
        boolean free(long clock,UUID caller){
            return clock>=until || companion.equals(caller);
        }
        boolean welcomes(long clock){return frequency>0 && clock>=quiet && clock>=until;}
        Space reserving(long clock,UUID visitor,long ticks){
            long rest=switch(frequency){case OCCASIONAL->21200;case OFTEN->900;default->4800;};
            return new Space(frequency,Math.max(clock+rest,quiet),visitor,clock+ticks);
        }
    }
    private static final AttachmentType<Space> ROOM=AttachmentRegistry.create(
        Wildercord.id("company"),b->b.persistent(Space.CODEC).copyOnDeath());
    private static final WeakHashMap<MinecraftServer,HashMap<UUID,Long>> visitors=new WeakHashMap<>();
    static Space space(ServerPlayer p){return p.getAttachedOrElse(ROOM,Space.CLEAR);}
    public static boolean peaceful(LivingEntity e){
        if(!e.isAlive() || e.isSpectator() || e.isSleeping() || e.hurtTime>0 ||
            e.isPassenger() && !(e.getVehicle() instanceof StreetSeat))return false;
        int stamp=Math.max(e.getLastHurtByMobTimestamp(),e.getLastHurtMobTimestamp());
        return stamp<=0 || e.tickCount-stamp>=106;
    }
    public static boolean free(ServerPlayer p,LivingEntity host){
        return space(p).free(p.level().getGameTime(),host.getUUID());
    }
    public static boolean begin(ServerPlayer p,LivingEntity host){
        long now=p.level().getGameTime();
        if(!space(p).welcomes(now) || p.tickCount<132 || !peaceful(p) || !peaceful(host)
            || host.level()!=p.level() || dev.wildercord.folk.Utterance.listening(p)
            || dev.wildercord.folk.FolkTalk.inConversation(p) || p.isUsingItem() || p.containerMenu!=p.inventoryMenu ||
            p.distanceToSqr(host)>17*17 || !host.hasLineOfSight(p) || OathholdLaw.isWanted(p)
            || OathholdJustice.isPersecuted(p) || p.isInvisible())return false;
        var calls=visitors.computeIfAbsent(p.level().getServer(),s->new HashMap<>());
        calls.values().removeIf(t->t<=now);
        if(calls.size()>=4 || calls.containsKey(p.getUUID()))return false;
        calls.put(p.getUUID(),now+329);
        reserve(p,host,680);
        return true;
    }
    public static boolean reserve(ServerPlayer p,LivingEntity host,long ticks){
        if(!free(p,host))return false;
        p.setAttached(ROOM,space(p).reserving(p.level().getGameTime(),host.getUUID(),ticks));
        return true;
    }
    public static void finish(ServerPlayer p,LivingEntity host){
        var s=space(p);
        if(!s.companion.equals(host.getUUID()))return;
        p.setAttached(ROOM,new Space(s.frequency,s.quiet,LifeHistory.NONE,-1));
    }
    static void frequency(ServerPlayer p,int rate){
        var s=space(p);
        p.setAttached(ROOM,new Space(rate,rate==0?0:s.quiet,s.companion,s.until));
    }
    private static final String[] RATES={"off","rare","normal","often"};
    private static int show(ServerPlayer p,int rate){
        if(rate>=0)frequency(p,rate);
        p.sendSystemMessage(Component.literal("Neighbours coming to find you  ·  "+RATES[space(p).frequency]
            +"   /adventurer gifts visits off | rare | normal | often"));
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var root=literal("visits").executes(c->show(c.getSource().getPlayerOrException(),-1));
        for(int i=0;i<RATES.length;i++){
            int choice=i;
            root.then(literal(RATES[i]).executes(c->show(c.getSource().getPlayerOrException(),choice)));
        }
        return root;
    }
}
