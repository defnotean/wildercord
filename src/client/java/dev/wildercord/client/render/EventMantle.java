package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.client.combat.ArticulatedCombat;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.cast.events.EventLeader;
import dev.wildercord.player.WildercordAttachments;
import java.util.EnumMap;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Per-renderer geometry and per-frame immutable data for event leaders.
 * The rival still carries the original equipment and copied spell. The
 * small reflected item belongs to a moving shard on the new body. */
public final class EventMantle {
    private static final EventLeader[] ROLES=EventLeader.values();
    static final String SHARD="left_glass0";
    private record Frame(EventLeader role,int move,float yaw,float age,double stride,
                         @Nullable ItemStackRenderState reflection) {}
    private static final RenderStateDataKey<Frame> KEY=RenderStateDataKey.create(()->"wildercord:leader");
    private final EnumMap<EventLeader,BeastRig> rigs=new EnumMap<>(EventLeader.class);

    public static void extract(LivingEntity entity,LivingEntityRenderState state,float partial){
        if(state.getData(KEY)!=null)state.setData(KEY,null);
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
        ItemStackRenderState reflection=null;
        if(role==EventLeader.SHADOW && state instanceof ZombieRenderState && !state.isInvisible) {
            ItemStack held=mob.getMainHandItem();
            if(reflects(held)){
                var item=new ItemStackRenderState();
                Minecraft.getInstance().getItemModelResolver().updateForLiving(item,held,ItemDisplayContext.NONE,mob);
                if(!item.isEmpty())reflection=item;
            }
        }
        state.setData(KEY,new Frame(role,id,yaw,t,stride,reflection));
    }

    /** The game supplies an iron sword when the player has no held item.
     * Never resolve a skull or a dynamic profile for the tiny reflection.
     * The shard has its own painted surface when the item is absent. */
    public static boolean reflects(ItemStack held){
        return !held.isEmpty() && reflects(held.getItem(),held.has(DataComponents.PROFILE));
    }

    static boolean reflects(net.minecraft.world.item.Item item,boolean hasProfile){
        return !hasProfile && item!=Items.PLAYER_HEAD && item!=Items.AIR;
    }

    static boolean ownsReflection(boolean zombie,@Nullable Boolean knownLayers){
        return zombie && !Boolean.FALSE.equals(knownLayers);
    }

    private static float future(EventLeader.Move move,float t){
        return move.warning()+move.active()*(.11F+.73F*t/move.warning());
    }

    public static boolean replace(LivingEntityRenderState state){
        Frame s=state.getData(KEY);
        return s!=null && (s.role!=EventLeader.SHADOW || ownsReflection(state instanceof ZombieRenderState,
            state.getData(ArticulatedCombat.KNOWN_LAYERS)));
    }

    public static boolean rival(LivingEntityRenderState state){
        Frame s=state.getData(KEY);
        return s!=null && s.role==EventLeader.SHADOW && !replace(state);
    }

    /** Compatibility for a rival with unrecognised renderer layers.
     * Keep vanilla head, hands, equipment and armour layers on their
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
        return replace(state);
    }

    public void submit(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector collector){
        Frame s=v.getData(KEY);
        if(s==null || v.isInvisibleToPlayer || !replace(v))return;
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
        float opacity=v.isInvisible?.17F:1;
        rig.submit(stack,collector,v.lightCoords,s.yaw,v.scale,v.hasRedOverlay,v.walkAnimationSpeed>.06F,
            v.ageInTicks,motion,light,1,opacity);
        if(s.reflection!=null && !v.isInvisible && v.deathTime<=0) {
            var socket=rig.socket(SHARD,v.walkAnimationSpeed>.06F,v.ageInTicks,motion);
            stack.pushPose();
            try {
                RenderCompat.rotateDegrees(stack,Axis.YP,180-s.yaw);
                float unit=v.scale/16;
                stack.scale(unit,unit,unit);
                stack.mulPose(socket);
                stack.translate(0,0,-1.13);
                RenderCompat.rotateDegrees(stack,Axis.ZP,32);
                stack.scale(2.48F,2.48F,.19F);
                s.reflection.submit(stack,collector,v.lightCoords,OverlayTexture.NO_OVERLAY,0);
            } finally {
                stack.popPose();
            }
        }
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
