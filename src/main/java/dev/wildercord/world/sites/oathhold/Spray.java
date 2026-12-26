package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;

/** Low spray at the exact impact points. Avoid ticking the landscape
 * itself or sending particle packets when the water is out of sight. */
final class Spray {
    private Spray(){}
    static void tick(MinecraftServer server){
        if(server.getTickCount()%5!=0)return;
        var level=server.overworld();
        for(var eye:level.players()){
            var origin=OathholdLaw.findContainingCity(level,eye.blockPosition()).orElse(null);
            if(origin==null)continue;
            int dx=eye.getBlockX()-origin.originX();
            if(Math.abs(Math.abs(dx)-197)>36 || Math.abs(eye.getBlockZ()-origin.originZ()+128)>42)continue;
            var side=dx<0?WaterStair.BASALT:WaterStair.LIMESTONE;
            if(eye.getY()<origin.baseY() || eye.getY()>origin.baseY()+38)continue;
            double t=level.getGameTime()*.14;
            for(int sign:RoyalMasonry.SIDES){
                for(int i=0;i<3;i++){
                    int y=origin.baseY()+6-3*i;
                    int v=i==0?10:i==1?14:17;
                    int stream=(i==0?5:i==1?2:6)*sign;
                    int x=origin.originX()+side.x(v);
                    int z=origin.originZ()+side.z(stream);
                    var at=new BlockPos(x,y,z);
                    if(!at.closerToCenterThan(eye.position(),37) || !level.hasChunkAt(at)
                        || !level.getBlockState(at.above()).is(Blocks.WATER)
                        || !level.getBlockState(at).is(Blocks.WATER))continue;
                    double a=x+.5+side.side*.83,b=z+.5+Math.sin(t+sign+i)*.85;
                    level.sendParticles(eye,ParticleTypes.SPLASH,false,false,a,y+1.13,b,8,.21,.08,1.27,.08);
                    if(i==0)level.sendParticles(eye,ParticleTypes.CLOUD,false,false,
                        a,y+1.21,b,2,.29,.17,1.4,.012);
                }
            }
        }
    }
}
