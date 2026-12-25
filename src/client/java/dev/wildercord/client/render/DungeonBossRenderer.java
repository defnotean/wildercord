package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.cast.DungeonBoss;
import dev.wildercord.cast.KeeperDance;
import dev.wildercord.client.compat.CullableEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Dungeon actors retain their own cast, shield, altar and vulnerability
 * state. Geometry and animation tracks are local to each species. */
public abstract class DungeonBossRenderer<T extends DungeonBoss> extends CullableEntityRenderer<T,DungeonBossRenderState> {
    private final BeastRig rig;
    private final float size;
    private final int last;
    private final String keeper;

    protected DungeonBossRenderer(EntityRendererProvider.Context context,String stem,float scale,float shadow,int lastAttack) {
        super(context);
        rig=new BeastRig(stem);
        size=scale;
        shadowRadius=shadow;
        last=lastAttack;
        keeper=stem;
    }

    @Override protected AABB cullingBounds(T e,float partial) {
        return super.cullingBounds(e,partial).inflate(1.94,1.3,1.94);
    }

    @Override public DungeonBossRenderState createRenderState() { return new DungeonBossRenderState(); }

    @Override public void extractRenderState(T boss,DungeonBossRenderState state,float partial) {
        super.extractRenderState(boss,state,partial);
        state.bodyYaw=Mth.rotLerp(partial,boss.yBodyRotO,boss.yBodyRot);
        state.hurtFlash=Math.max(0,boss.hurtTime-partial);
        state.deathTime=boss.deathTime>0?boss.deathTime+partial:0;
        state.walkAnimationSpeed=boss.walkAnimation.speed(partial);
        state.casting = boss.castPose(partial);
        state.shifting = boss.shiftPose(partial);
        state.guarded = boss.guardPose(partial);
        state.exposed = boss.exposedPose(partial);
        state.slamming = boss.slamPose(partial);
        state.phase = boss.phase();
        state.rootBindings = boss instanceof dev.wildercord.cast.RootGuardian root ? root.bindings() : 3;
        state.move = boss.currentMove();
        state.since = boss.moveSince(partial);
        state.tell = boss.moveTell();
        for (int i = 1; i < DungeonBoss.MOVES; i++) {
            state.moves[i] = boss.moveBlend(i, partial);
        }
        for (int i = 0; i < DungeonBoss.EXTRA; i++) {
            state.extra[i] = boss.extra(i, partial);
        }
    }

    protected float light(DungeonBossRenderState s) { return .71F+.27F*s.casting; }
    protected float eyes(DungeonBossRenderState s) { return .86F+.14F*s.casting; }

    protected BeastRig.Action pose(DungeonBossRenderState s) {
        if(s.deathTime>0) return new BeastRig.Action("die",Math.min(.81F,s.deathTime/40),Math.min(1,s.deathTime/8));
        var pattern=KeeperDance.of(keeper,s.move);
        if(pattern!=null) return BeastRig.beat(pattern,s.since);
        if(s.move>last || s.exposed>.03F && s.move==0 && s.casting<.12F)
            return new BeastRig.Action("open",.54F+.11F*Mth.sin(s.ageInTicks*.21F),s.move>last?1:s.exposed);
        if(s.move>0) return BeastRig.move(s.move,s.since,s.tell);
        float charge=Math.max(s.shifting,s.casting);
        return charge>.01F?new BeastRig.Action("cast",.71F+.16F*Mth.sin(s.ageInTicks*.32F),charge):null;
    }

    @Override public void submit(DungeonBossRenderState s,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera) {
        super.submit(s,stack,collector,camera);
        if(s.isInvisible) return;
        float alive=Mth.clamp(1-s.deathTime/DungeonBoss.DEATH_TICKS,0,1);
        stack.pushPose();
        if(s.deathTime>0) {
            stack.translate(0,-.52*(1-alive),0);
            float death=1-(1-alive)*(1-alive)*.61F;
            stack.scale(death,death,death);
        }
        rig.submit(stack,collector,s.lightCoords,s.bodyYaw,size,s.hurtFlash>0,s.walkAnimationSpeed>.07F,
            s.ageInTicks,pose(s),alive*light(s),alive*eyes(s));
        stack.popPose();
    }
}
