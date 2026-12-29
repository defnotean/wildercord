package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.BenchHand;
import dev.wildercord.world.sites.oathhold.GuildLight;
import dev.wildercord.world.sites.oathhold.GuildOrders;
import dev.wildercord.world.sites.oathhold.LanternRoute;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Playbill;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** A companion rather than a passenger. It leaves the owner's hands and
 * the crosshair clear. Other travellers see the lamp and its gestures,
 * but only its owner sees which neighbour it is leading them towards. */
final class LanternFlight {
    private LanternFlight(){}
    private static final WeakHashMap<Player,Travel> FLIGHT=new WeakHashMap<>();

    /** Work in world time so the arcs agree at different frame rates,
     * including a paused game. Snap on arrival through a portal. */
    static final class Travel {
        private double time,bank;
        double turn;
        Vec3 point;
        private BenchHand guide;
        private int stage;
        static double arc(double x){return atan2(sin(x),cos(x));}
        void follow(int mode,Vec3 goal,double yaw,double t){
            double step=t-time;
            if(stage!=mode || point==null || step<0 || step>8 || point.distanceToSqr(goal)>26){
                stage=mode;point=goal;bank=0;turn=yaw;
            }else if(step>0){
                double delta=arc(yaw-turn);
                double rot=delta*(1-exp(-.278*step));
                bank+=(clamp(-.19*delta,-.417,.417)-bank)*(1-exp(-.341*step));
                turn=arc(turn+rot);
                point=point.lerp(goal,1-exp(-.391*step));
            }
            time=t;
        }
    }
    private static Vec3 clear(Player wearer,Vec3 eye,Vec3 target){
        var hit=wearer.level().clip(new ClipContext(eye,target,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,wearer));
        if(hit.getType()==HitResult.Type.MISS)return target;
        double d=eye.distanceTo(hit.getLocation());
        return d<.42?eye:eye.lerp(hit.getLocation(),1-.416/d);
    }
    private static Vec3 contact(Player who,Vec3 post,BenchHand f,float partial){
        // A runner stops in the middle of a trip to talk to another
        // player. Follow the person when close enough to see them.
        var box=new AABB(post,post).inflate(f.runner()?16:1.1,2.2,f.runner()?16:1.1);
        for(var actor:who.level().getEntitiesOfClass(OathholdCitizen.class,box,
            p->p.atBench()==f && p.isAlive() && !p.isInvisible())){
            return actor.getPosition(partial).add(0,actor.getBbHeight()+.518,0);
        }
        return post;
    }
    static void submit(LevelRenderContext context,Minecraft mc,Identifier mat){
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=mc.level.getGameTime()+(double)f;
        for(var who:mc.level.players()){
            int mark=GuildLight.lit(who);
            if(mark==0 || who.isSpectator() || who.isInvisible() || !who.isAlive() || who.isSleeping())continue;
            var origin=who.getPosition(f).add(0,who.getEyeHeight(),0);
            double dist=origin.distanceToSqr(eye);
            if(dist>38*38)continue;
            boolean owner=mc.player==who;
            boolean first=mc.getCameraEntity()==who && camera.isFirstPerson;
            boolean compass=who.isHolding(Items.COMPASS);
            boolean recall=compass && who.isShiftKeyDown();
            boolean ask=compass || (who.isShiftKeyDown() &&
                who.getMainHandItem().isEmpty() && who.getOffhandItem().isEmpty());
            double age=GuildLight.age(who,t);
            boolean active=age>=0 && age<43;
            if(first && !ask && !active)continue;
            if(!first && !camera.cullFrustum.isVisible(who.getBoundingBox().inflate(3.5)))continue;

            int model=(mark&7)-1,rank=mark>>3;
            double move=t+who.getId()*17.;
            double y=toRadians(-Mth.rotLerp(f,who.yRotO,who.getYRot()));
            double yaw=y;
            double sway=.112*sin(.129*move)+.047*cos(move*.077);
            var travel=FLIGHT.computeIfAbsent(who,p->new Travel());
            var home=owner && ask && !recall?Playbill.watching(who):null;
            var route=home==null?null:LanternRoute.next(GuildOrders.book(who),origin.x-home.origin().getX(),
                origin.z-home.origin().getZ(),t,travel.guide);
            travel.guide=route==null?null:route.contact();
            double pop=active?pow(sin(PI*age/43.),2):0;
            double look=0;
            boolean reached=false;
            Vec3 goal;
            if(ask || first){
                var forward=new Vec3(sin(y),0,cos(y));
                var left=new Vec3(cos(y),0,-sin(y));
                Vec3 offset;
                if(route==null){
                    // Stand still to inspect it, turn to see its wings.
                    offset=left.scale(.967+.169*sin(move*.056)).add(forward.scale(2.091+.131*cos(move*.092)));
                    yaw=y+PI+.367+.513*sin(move*.051);
                    look=1;
                }else{
                    var p=home.origin();
                    var at=new Vec3(p.getX()+route.x(),p.getY()+3.354,p.getZ()+route.z());
                    if(route.atBench())at=contact(who,at,route.contact(),f);
                    var delta=at.subtract(origin);
                    double gap=delta.horizontalDistance();
                    yaw=atan2(delta.x,delta.z);
                    var course=new Vec3(sin(yaw),0,cos(yaw));
                    double along=course.dot(forward);
                    double side=course.dot(left);
                    reached=route.atBench() && gap<3.78;
                    if(reached && along>.611){
                        // Wait just over their head without hiding a face.
                        offset=delta.add(0,.117,0);
                        yaw+=PI;
                        look=1;
                    }else if(first){
                        // As the owner turns, bank out of the centre and
                        // lead along the bearing, even when it is behind us.
                        offset=forward.scale(2.413+.611*along).add(left.scale(.949+.239*side));
                    }else{
                        offset=course.scale(2.305).add(0,.182,0);
                    }
                }
                double rise=(first && !reached?clamp(-.024*who.getXRot(),-.562,.577):0)+.104;
                goal=origin.add(offset).add(0,rise+sway+.208*pop,0);
            }else{
                double speed=clamp(who.getDeltaMovement().horizontalDistance()*.94,0.,.872);
                double x=1.168+.246*cos(move*.049);
                double z=-.924-speed+.257*sin(move*.068);
                double u=active?2*PI*age/43.:0;
                goal=origin.add(new Vec3(x,.339+sway+.354*pop,z).yRot((float)(y+u)));
                yaw+=.241*cos(move*.061)+u;
            }
            int mode=first?1:ask?2:3;
            travel.follow(mode,goal,yaw,t);
            // A sudden turn must never carry the light across the reticle.
            Vec3 point=travel.point;
            if(first && (point.x-origin.x)*cos(y)-(point.z-origin.z)*sin(y)<.623 && !reached)
                point=travel.point=goal;
            point=clear(who,origin,point);
            double range=point.distanceTo(eye);
            if(range<.599 || !camera.cullFrustum.isVisible(new AABB(point,point).inflate(.886)))continue;
            double size=(.233+(first && route==null?(recall?.129:.064):0)+.029*pop)*clamp((range-.59)/1.105,0.,1.);
            double turn=travel.turn,lean=travel.bank+.056*sin(move*.098),face=look;
            int k=range<7.4?2:range<14?1:0;
            boolean show=route!=null && !reached;
            var stack=context.poseStack();
            stack.pushPose();stack.translate(point.x-eye.x,point.y-eye.y,point.z-eye.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
                var d=new FairPaint(pose,out,true);
                d.preserveFaces();
                d.push(0,0,0).yaw(turn).scale(size);
                LanternPets.draw(d,model,move,k,lean,face,rank);
                if(show || pop>.02)flecks(d,t,model,show,pop);
                d.pop();
            });
            stack.popPose();
        }
    }
    static void flecks(FairPaint d,double t,int model,boolean follow,double pop){
        int tint=switch(model){case 0->0xff3462;case 1->0xff9710;case 2->0xc48dff;default->0x19f4de;};
        if(follow)for(int i=0;i<3;i++){
            double a=t*.057+i/3.;
            double u=a-floor(a),v=sin(u*PI);
            double w=.037+.071*v;
            d.push(.329*sin(7*u),.223*v,1.11+1.719*u).lean(.18*t+i).yaw(t*.23);
            d.box(0,0,0,w,2.315*w,w,tint);
            d.box(0,0,0,w*1.536,.817*w,1.092*w,LanternPets.LIT);
            d.pop();
        }
        if(pop>.02)for(int i=0;i<12;i++){
            double v=PI*i/6+t*.116;
            double r=1.271+pop*.93;
            d.push(r*sin(v),.666*sin(3*v-t*.291),r*cos(v)).scale(sqrt(pop)).lean(v);
            d.box(0,0,0,.073,.317,.083,tint);
            d.box(0,0,0,.228,.077,.091,LanternPets.LIT);
            d.pop();
        }
    }
}
