package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.oathhold.MasquePose;
import dev.wildercord.world.sites.CrewWalkTest;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;

/** Keep the same paving and dancer registration for both moving pairs. */
abstract class DragonShift extends CrewWalkTest {
    protected void square(){
        place("marigold",-67,607,-19,649,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
    }
    protected OathholdCitizen cast(Mummer role){
        var home=role.home();
        var post=BlockPos.containing(pos(home.lx(),home.ly(),home.lz()));
        var m=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        m.configure(home.archetype(),home.lx(),home.ly(),home.lz(),post,home.tether());
        m.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,home.yaw(),0);
        m.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(m.mask()==role && level.addFreshEntity(m),"missing performer "+role.title());
        return m;
    }
    protected static float stride(OathholdCitizen actor){
        var state=new LivingEntityRenderState();
        MasquePose.capture(actor,state,.5F);
        var pose=MasquePose.read(state);
        return pose==null?-1:pose.stride();
    }
}
