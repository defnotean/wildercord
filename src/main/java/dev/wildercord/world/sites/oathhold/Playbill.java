package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.ServerState;
import dev.wildercord.Wildercord;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Each street shares a performance. Transmit just the four changes of
 * scene. Each viewer runs the rigging against the level clock. Players
 * keep their parts across performances, even on another city's stage. */
public record Playbill(BlockPos origin,long boat,long bell,long east,long west){
    public static final int LOOP=520,START=201,END=315;
    public static final int VOYAGE=1,TOWER=2,WISH=4;
    private static final long NONE=-5000;
    private static final long ASCENT=520;
    private static final Map<BlockPos,Playbill> SHOWS=new HashMap<>();

    private static final class Data {
        static final AttachmentType<Integer> PARTS=AttachmentRegistry.create(Wildercord.id("oathhold_troupe"),
            b->b.persistent(Codec.INT).copyOnDeath());
        static final AttachmentType<BlockPos> BRIDGE=AttachmentRegistry.create(Wildercord.id("gate_approach"),
            b->b.syncWith(BlockPos.STREAM_CODEC,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Playbill> STREET=AttachmentRegistry.create(Wildercord.id("fair_pitches"),
            b->b.syncWith(StreamCodec.composite(
                BlockPos.STREAM_CODEC,Playbill::origin,
                ByteBufCodecs.VAR_LONG,Playbill::boat,ByteBufCodecs.VAR_LONG,Playbill::bell,
                ByteBufCodecs.VAR_LONG,Playbill::east,ByteBufCodecs.VAR_LONG,Playbill::west,
                Playbill::new),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }

    static void init(){
        Data.init();
        ServerState.resetOnStop(SHOWS);
        ServerTickEvents.END_SERVER_TICK.register(Playbill::share);
    }

    public static Playbill watching(Player p){return p.getAttached(Data.STREET);}
    public static BlockPos gateView(Player p){
        var inside=watching(p);
        return inside!=null?inside.origin():p.getAttached(Data.BRIDGE);
    }
    public static int parts(Player p){return p.getAttachedOrElse(Data.PARTS,0);}

    static Playbill dark(BlockPos origin){return new Playbill(origin,NONE,NONE,NONE,NONE);}
    public static int phase(boolean boat,long tick){return Math.floorMod(tick+(boat?0:211),LOOP);}
    public static boolean cue(int t){return t>=START && t<=END;}
    public static boolean night(long ticks){
        long day=Math.floorMod(ticks,24000);
        return day>=11800 && day<22900;
    }

    public long since(boolean voyage,long now){
        long at=voyage?boat:bell;
        return now<at || now-at>phase(voyage,now)?-1:now-at;
    }
    public long ascent(boolean right,long now){
        long at=right?east:west;
        return now<at || now-at>=ASCENT?-1:now-at;
    }
    Playbill turn(boolean voyage,long now){
        if(!cue(phase(voyage,now)) || since(voyage,now)>=0)return this;
        return voyage?new Playbill(origin,now,bell,east,west):new Playbill(origin,boat,now,east,west);
    }
    Playbill lift(boolean right,long now){
        if(ascent(right,now)>=0)return this;
        return right?new Playbill(origin,boat,bell,now,west):new Playbill(origin,boat,bell,east,now);
    }
    private static Playbill forPlayer(ServerPlayer p){
        var here=p.blockPosition();
        var city=OathholdLaw.chart(p.level(),here).orElse(null);
        if(city==null)return null;
        int dx=here.getX()-city.originX(),dz=here.getZ()-city.originZ();
        var origin=new BlockPos(city.originX(),city.baseY(),city.originZ());
        if(!byStage(dx,dz))return dark(origin);
        return SHOWS.getOrDefault(origin,dark(origin));
    }

    private static boolean byStage(int dx,int dz){
        return Math.abs(dx)<=360 && dz>= -300 && dz<=362;
    }

    private static void share(MinecraftServer server){
        if(server.getTickCount()%10!=0)return;
        long now=server.overworld().getGameTime();
        if(server.getTickCount()%200==0)SHOWS.values().removeIf(b->b.expired(now));
        for(var p:server.getPlayerList().getPlayers()){
            var old=watching(p);
            var next=forPlayer(p);
            if(next==null){
                if(old!=null)p.removeAttached(Data.STREET);
            }else if(!next.equals(old))p.setAttached(Data.STREET,next);
            var before=p.getAttached(Data.BRIDGE);
            var bridge=next==null?OathholdLaw.viewOfGateway(p.level(),p.blockPosition()).orElse(null):null;
            if(bridge==null){
                if(before!=null)p.removeAttached(Data.BRIDGE);
            }else if(!bridge.equals(before))p.setAttached(Data.BRIDGE,bridge);
        }
    }

    boolean expired(long now){
        return since(true,now)<0 && since(false,now)<0 && ascent(true,now)<0 && ascent(false,now)<0;
    }

    static long answer(BlockPos origin,boolean voyage,long now){
        Playbill play=SHOWS.get(origin);
        return play==null?-1:play.since(voyage,now);
    }

    private void broadcast(ServerPlayer player){
        SHOWS.put(origin,this);
        for(var p:player.level().players()){
            if(p==player || watching(p)!=null && origin.equals(watching(p).origin)
                    && byStage(p.getBlockX()-origin.getX(),p.getBlockZ()-origin.getZ()))p.setAttached(Data.STREET,this);
        }
    }

    static InteractionResult visit(ServerPlayer p,BlockPos at,BlockState state){
        if(!p.isAlive() || p.isSpectator() || !at.closerToCenterThan(p.position(),5.5))return InteractionResult.PASS;
        Playbill play=forPlayer(p);
        if(play==null)return InteractionResult.PASS;
        var q=at.subtract(play.origin);
        var level=p.level();
        if(state.is(Blocks.BELL) && p.getMainHandItem().isEmpty()){
            if(q.getY()!=2 || !level.getBlockState(at.below()).is(Blocks.CHISELED_TUFF_BRICKS))return InteractionResult.PASS;
            for(var stage:FairPitch.ROWS)if(stage.stage() && stage.x(-10,9)==q.getX() && stage.z(-10,9)==q.getZ()){
                var marker=play.origin.offset(stage.x(0,7),2,stage.z(0,7));
                if(level.hasChunkAt(marker) && level.getBlockState(marker).is(Blocks.GILDED_BLACKSTONE)){
                    play.ring(p,at,stage.east());
                    return InteractionResult.SUCCESS;
                }
            }
        }
        if(state.is(Blocks.LANTERN) && q.getY()==3 && q.getZ()==202 && Math.abs(q.getX())==202
            && level.getBlockState(at.below()).is(Blocks.GILDED_BLACKSTONE)){
            play.release(p,at,q.getX()>0);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static void whisper(ServerPlayer p,String text){
        p.sendOverlayMessage(Component.literal(text).withStyle(ChatFormatting.GOLD));
    }

    private static void say(ServerPlayer p,String text){
        p.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.AQUA));
    }

    private static void give(ServerPlayer p,ItemStack gift){
        dev.wildercord.compat.McEntities.placeItemBackInInventory(p,gift);
    }

    private void ring(ServerPlayer p,BlockPos pos,boolean voyage){
        long now=p.level().getGameTime();
        int t=phase(voyage,now);
        if(!cue(t)){
            whisper(p,t<START?"Wait for her to raise the lamp.":"The lamp has gone out. Stay for the next show.");
            return;
        }
        var next=turn(voyage,now);
        if(next!=this){
            ((BellBlock)Blocks.BELL).attemptToRing(p,p.level(),pos,Direction.NORTH);
            next.broadcast(p);
            p.level().sendParticles(ParticleTypes.END_ROD,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,22,.3,.6,.3,.065);
        }
        int old=parts(p),bit=voyage?VOYAGE:TOWER;
        if((old&bit)!=0){
            whisper(p,"The players bow. They remember you.");
            return;
        }
        p.setAttached(Data.PARTS,old|bit);
        p.giveExperiencePoints(42);
        say(p,voyage?"Hob   ·   That was my hat. A child in a bucket towed me back to the pier. We agreed to tell it the other way about.":
            "Kit   ·   I played the boy with the key tonight. I liked the bit where my sister rang for me. Did you see me look up?");
        if((old&(VOYAGE|TOWER))==0){
            say(p,voyage?"Hob   ·   They do his sister's story west of the gate. Give them a hand.":
                "Kit   ·   My friend lent them his hat over on the east stage. Wait till you see it.");
        }else{
            give(p,new ItemStack(Items.PAPER,3));
            say(p,"Kit   ·   Three sheets of lantern paper. After sunset use a sheet on the low lamp at either south corner. Make a wish for a stranger.");
        }
    }

    private void release(ServerPlayer p,BlockPos pos,boolean right){
        var paper=p.getMainHandItem();
        if(!ItemStack.isSameItemSameComponents(paper,new ItemStack(Items.PAPER))){
            whisper(p,"Bring a sheet of plain paper to the low lamp at dusk.");
            return;
        }
        var level=p.level();
        if(!night(level.getOverworldClockTime())){
            whisper(p,"The keepers light the paper lanterns at sundown.");
            return;
        }
        long now=level.getGameTime();
        Playbill next=lift(right,now);
        if(next==this){
            whisper(p,"Wait for the last light to clear the tower.");
            return;
        }
        next.broadcast(p);
        paper.consume(1,p);
        level.playSound(null,pos,SoundEvents.FIRECHARGE_USE,SoundSource.BLOCKS,.85F,1.25F);
        level.sendParticles(ParticleTypes.FLAME,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,18,.18,.12,.18,.04);
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,4800,0,false,false));
        int old=parts(p);
        if((old&3)==3 && (old&WISH)==0){
            p.setAttached(Data.PARTS,old|WISH);
            p.giveExperiencePoints(60);
            give(p,new ItemStack(Items.WIND_CHARGE,16));
            say(p,"Hob   ·   You put wind in our sails twice. Here, a little of it back. Try the highest walk in the city.");
        }
        whisper(p,"Four minutes of slow falling   ·   "+(right?"For those on their way home.":"For those still looking."));
    }
}
