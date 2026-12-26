package dev.wildercord.world.sites.oathhold;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import dev.wildercord.ServerState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.RoseWalk.*;

/** Local to one visitor and one observatory. Other readers can start at
 * the north glass while someone is lighting a different part of the dial. */
final class StarDial {
    private StarDial(){}
    private record Reader(BlockPos hub,int count,long tick){}
    private static final Map<UUID,Reader> READERS=new HashMap<>();
    private static final String[] POINT={"north","northeast","east","southeast","south","southwest","west","northwest"};
    private static final int[] INK={0xbaffff,0xffcf76,0xffa532,0xff6740,0xffc3ec,0xac83ff,0x9ffea5,0x56d8ca};

    static void init(){
        ServerState.forgetOnDisconnect(READERS);
        ServerState.resetOnStop(READERS);
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(READERS.isEmpty())return;
            var level=server.overworld();
            long now=level.getGameTime();
            var it=READERS.entrySet().iterator();
            while(it.hasNext()){
                var entry=it.next();
                var p=server.getPlayerList().getPlayer(entry.getKey());
                var r=entry.getValue();
                long t=now-r.tick;
                if(p==null || p.level()!=level || p.isSpectator() || !r.hub.closerToCenterThan(p.position(),39)
                    || t<0 || t>(r.count==8?104:1800)){
                    it.remove();
                }else if((t&1)==0)illuminate(level,p,r,(int)t);
            }
        });
    }

    static int next(int old,int lamp){
        if(old==lamp)return old+1;
        if(lamp==old-1)return old;
        return lamp==0?1:0;
    }

    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(p.isSpectator() || !p.isAlive() || !pos.closerToCenterThan(p.position(),6))return InteractionResult.PASS;
        var level=p.level();
        var place=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(place==null || pos.getY()!=place.baseY()+Y+2)return InteractionResult.PASS;
        BlockPos hub=new BlockPos(place.originX()+X,pos.getY(),place.originZ()+Z);
        for(int i=0;i<8;i++){
            if(!pos.equals(hub.offset(U[i],0,V[i])))continue;
            if(!level.getBlockState(pos).is(StarGarden.lens(i))
                || !level.getBlockState(pos.below()).is(Blocks.QUARTZ_PILLAR)
                || !level.getBlockState(pos.below(2)).is(Blocks.GOLD_BLOCK))return InteractionResult.PASS;
            long now=level.getGameTime();
            var id=p.getUUID();
            var r=READERS.get(id);
            if(r!=null && (now-r.tick>1800 || !hub.equals(r.hub)))r=null;
            if(r!=null && (r.count==8 || now-r.tick<4))return InteractionResult.SUCCESS;
            int old=r==null?0:r.count;
            int n=next(old,i);
            if(n==0){
                READERS.remove(id);
                p.sendOverlayMessage(Component.literal("The shutters close. Find the north glass and turn clockwise.").withStyle(ChatFormatting.GRAY));
                level.playSound(null,pos,SoundEvents.WOODEN_TRAPDOOR_CLOSE,SoundSource.BLOCKS,.34F,.82F);
            }else if(n>old || n==1 && old>1){
                READERS.put(id,new Reader(hub,n,now));
                level.playSound(null,pos,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,1F,.7F+i*.14F);
                if(n==8){
                    EarlyBell.solve(p);
                    level.playSound(null,hub,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,1F,.72F);
                }else{
                    p.sendOverlayMessage(Component.literal(n+" of 8   ·   The light spills "+POINT[n]+".").withStyle(ChatFormatting.AQUA));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static void illuminate(ServerLevel level,ServerPlayer p,Reader r,int t){
        double x=r.hub.getX()+.5,y=r.hub.getY()+1.12,z=r.hub.getZ()+.5;
        for(int i=0;i<r.count;i++){
            double a=Math.PI*i/4+t*.08;
            level.sendParticles(p,new DustParticleOptions(INK[i],1.38F),false,false,
                x+U[i]+Math.cos(a)*.43,y+.38+Math.sin(a)*.29,z+V[i]+Math.sin(a)*.43,2,.02,.05,.02,.01);
        }
        boolean done=r.count==8;
        if(!done && t>57 && t%100>34)return;
        for(int i=done?0:r.count-1;i<r.count;i++){
            int j=(i+1)%8;
            double f=(t%100)/36.0;
            if(done)f=t/100.0;
            if(f>1)continue;
            double u=U[i]*(1-f)+(done?0:U[j]*f);
            double v=V[i]*(1-f)+(done?0:V[j]*f);
            double h=done?f*10:Math.sin(f*Math.PI)*2;
            level.sendParticles(p,ParticleTypes.END_ROD,false,false,x+u,y+.31+h,z+v,done?2:4,.07,.07,.07,.009);
            if(done && t>51){
                double a=i*Math.PI*.25+t*.033;
                double radius=Math.sin((t-51)*Math.PI/102)*4.8;
                level.sendParticles(p,new DustParticleOptions(INK[i],1.86F),false,false,
                    x+Math.cos(a)*radius,y+10.6,z+Math.sin(a)*radius,3,.16,.11,.16,.025);
            }
        }
    }
}
