package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.cast.events.EventLeader;
import dev.wildercord.player.WildercordAttachments;
import java.util.EnumMap;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Per-renderer geometry and per-frame immutable data for event leaders.
 * The rival keeps the original player profile, armour and held items. */
public final class EventMantle {
    private static final EventLeader[] ROLES=EventLeader.values();
    private record Frame(EventLeader role,int move,float yaw,float age,double stride) {}
    private static final RenderStateDataKey<Frame> KEY=RenderStateDataKey.create(()->"wildercord:leader");
    private final EnumMap<EventLeader,BeastRig> rigs=new EnumMap<>(EventLeader.class);

    public static void extract(LivingEntity entity,LivingEntityRenderState state,float partial){
        var pose=entity.getAttached(WildercordAttachments.LEADER_POSE);
        if(pose==null || !(entity instanceof Mob mob) || pose.role()<0 || pose.role()>=ROLES.length)return;
        EventLeader role=ROLES[pose.role()];
        int id=pose.move();
        if(id<0 || id>role.count())return;
        if(state.nameTagAttachment!=null) {
            double lift=switch(role){case CAPTAIN -> .61;case HERALD -> 1.02;case RIFTCALLER -> 1.04;case SHADOW -> .68;};
            state.nameTagAttachment=state.nameTagAttachment.add(0,lift,0);
        }
        float t=Math.max(0,entity.level().getGameTime()-pose.started()+partial);
        float yaw=id==0?state.bodyRot:pose.yaw();
        double stride=0;
        if(id>0){
            var move=role.move(id);
            if(t>move.duration())id=0;
            else if(move.steel() && t<move.warning())
                stride=OathForm.direction(yaw).clear(mob,move.distance(future(move,t)));
        }
        if(role==EventLeader.SHADOW && id>0)state.bodyRot=yaw;
        state.setData(KEY,new Frame(role,id,yaw,t,stride));
    }

    private static float future(EventLeader.Move move,float t){
        return move.warning()+move.active()*(.11F+.73F*t/move.warning());
    }

    public static boolean replace(LivingEntityRenderState state){
        Frame s=state.getData(KEY);
        return s!=null && s.role!=EventLeader.SHADOW;
    }

    public static boolean rival(LivingEntityRenderState state){
        Frame s=state.getData(KEY);
        return s!=null && s.role==EventLeader.SHADOW;
    }

    /** Keep vanilla head, hands, equipment and armour layers on their
     * original skeleton. Replace the two outstretched zombie arms with
     * a low guard and a free hand that directs the reflected spell. */
    public static void conduct(net.minecraft.client.model.monster.zombie.ZombieModel<?> model,
                               net.minecraft.client.renderer.entity.state.ZombieRenderState v){
        Frame s=v.getData(KEY);
        if(s==null)return;
        boolean right=v.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT;
        var sword=model.getArm(v.mainArm);
        var palm=model.getArm(right?net.minecraft.world.entity.HumanoidArm.LEFT:net.minecraft.world.entity.HumanoidArm.RIGHT);
        float breath=Mth.sin(v.ageInTicks*.109F);
        float gait=Mth.sin(v.walkAnimationPos*.7F)*v.walkAnimationSpeed;
        float load=0,send=0,lean=0;
        if(s.move>0) {
            var move=s.role.move(s.move);
            float age=s.age;
            float time=move.field()!=null?move.field().clipTime(age):move.time(age);
            float weight=move.field()!=null?move.field().weight(age)
                :Mth.clamp(Math.min(age/3,(move.duration()-age)/4),0,1);
            load=weight*Mth.clamp(Math.min(time/.66F,(1-time)/.21F),0,1);
            send=weight*Mth.clamp(Math.min((time-.76F)/.23F,(1.48F-time)/.43F),0,1);
            lean=switch(s.move){
                case 1,2 -> move.field().current(age)%2==0?-.67F:.67F;
                case 3 -> -.44F;
                case 4 -> .91F;
                case 5 -> .37F;
                default -> -.13F;
            };
        }
        sword.xRot=-.27F+.07F*breath+gait*.61F+.63F*load-.28F*send;
        sword.yRot=-.44F+lean*(load-send)*.54F;
        sword.zRot=.31F+.03F*breath+.36F*load+.27F*send;
        palm.xRot=-.49F-.06F*breath-gait*.77F-1.41F*load-1.21F*send;
        palm.yRot=.44F+lean*(load*.74F-send*.53F);
        palm.zRot=-.41F-.75F*load+.31F*send;
        if(!right){sword.zRot*=-1;sword.yRot*=-1;palm.zRot*=-1;palm.yRot*=-1;}
    }

    public static boolean present(LivingEntityRenderState state){
        return state.getData(KEY)!=null;
    }

    public void submit(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector collector){
        Frame s=v.getData(KEY);
        if(s==null || v.isInvisibleToPlayer)return;
        BeastRig rig=rigs.computeIfAbsent(s.role,role->new BeastRig(role.model));
        var move=s.move==0?null:s.role.move(s.move);
        float age=s.age;
        float light=.51F+.13F*Mth.sin(v.ageInTicks*.17F);
        BeastRig.Action motion=null;
        if(v.deathTime>0) {
            motion=new BeastRig.Action("die",Math.min(1.18F,v.deathTime/17),Mth.clamp(v.deathTime/4,0,1));
        }else if(move!=null){
            float ramp=Mth.clamp(Math.min(age/3,(move.duration()-age)/4),0,1);
            motion=move.field()==null?new BeastRig.Action("m"+s.move,move.time(age),ramp):BeastRig.beat(move.field(),age);
            int hit=move.field()==null?move.warning():move.field().contact(move.field().current(age));
            light+=.44F*Mth.clamp(1-Math.abs(hit-age)/14,0,1);
        }
        float opacity=v.isInvisible?.17F:s.role==EventLeader.SHADOW?.83F:1;
        rig.submit(stack,collector,v.lightCoords,s.yaw,v.scale,v.hasRedOverlay,v.walkAnimationSpeed>.06F,
            v.ageInTicks,motion,light,1,opacity);
        if(move==null || !move.steel() || age>=move.warning() || v.deathTime>0 || v.isInvisible)return;
        float u=age/move.warning();
        int alpha=(int)(57*Mth.clamp(u*4,0,1)*Mth.clamp((1-u)*7,0,1));
        double turn=s.yaw*Math.PI/180;
        stack.pushPose();
        stack.translate(-Math.sin(turn)*s.stride,.018,Math.cos(turn)*s.stride);
        rig.echo(stack,collector,s.yaw,v.scale,"m"+s.move,move.time(future(move,age)),
            (alpha<<24)|s.role.color,"axe_edge",((alpha*3)<<24)|0xffdf76);
        stack.popPose();
    }
}
