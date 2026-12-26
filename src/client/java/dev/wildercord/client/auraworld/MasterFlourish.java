package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.SwordGrip;
import dev.wildercord.aura.world.SchoolStroke;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SchoolCadence;
import dev.wildercord.aura.world.SwordMaster;
import dev.wildercord.client.fx.MagicQuality;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** Each guard has a moving detail on the steel. The same motif gathers
 * before a release and breaks outward at contact. All coordinates for
 * these effects come from the actual sword joint. */
final class MasterFlourish {
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private static final float TAU=2*Mth.PI;
    private static final int LIGHT=LightCoordsUtil.FULL_BRIGHT;
    record Trace(float load,float impact,float force,List<Matrix4f> history) {}

    /** Sample the last two or three ticks of the accepted animation,
     * independent of render FPS. Keep the live placement as the leading
     * edge. Never leave stale trails when a hit cancels or a dash starts. */
    static @Nullable Trace sample(MasterRig rig,MasterBlade blade,SwordGrip.Ready guard,
                                   SchoolStroke.@Nullable Action stroke,SwordMaster master,
                                   AuraFighterRenderState state,MasterRig.Pose base,float partial) {
        if(MagicQuality.bladeTrails==MagicQuality.Trails.OFF || state.deathTime>0 || state.dash>.5F) return null;
        if(stroke==null) return new Trace(state.windup,-100,0,List.of());
        float offset=stroke.relative();
        var pace=SchoolCadence.of(state.method);
        float window=pace==SchoolCadence.ECHO?4.6F:2.8F+.81F*pace.stop;
        // After the hit, retain the arc while it dissipates. Basing the
        // tail solely on time since the last movement would make a held
        // heavy strike leave the faintest trail of all.
        float end=Math.min(offset,0);
        float start=-pace.cut;
        if(offset<start || offset>window || state.distanceToCameraSq>900)
            return new Trace(stroke.charge(),offset,stroke.force(),List.of());
        int steps=MagicQuality.others==MagicQuality.Level.MINIMAL?4:Math.min(13,(int)Math.ceil((end-start)*3.75F));
        var edges=new ArrayList<Matrix4f>(steps);
        int code=master.attackAnimation(),id=master.technique();
        float age=master.attackElapsed(partial);
        for(int i=0;i<steps;i++) {
            float before=age-offset+Mth.lerp(i/(float)steps,start,end);
            var previous=SchoolStroke.sample(state.method,guard,code,id,before,master.attackTellTicks(),
                master.attackActiveTicks()+master.attackRecoveryTicks(),master.attackAimPitch());
            if(previous==null || stroke.beat()!=previous.beat()) continue;
            var out=SchoolFootwork.sample(rig,base,code,id,before,previous);
            if(out==base) out=base.copy();
            SchoolGuard.wield(rig,out,blade,previous.hands(),previous.body().rootYaw());
            var placement=rig.matrices(out)[rig.sword];
            edges.add(blade.contact(placement));
        }
        return new Trace(stroke.charge(),offset,stroke.force(),List.copyOf(edges));
    }

    static void submit(AuraFighterRenderState state,PoseStack stack,SubmitNodeCollector collector,Matrix4f grip,
                       MasterBlade blade,Trace trace,float alpha) {
        if(state.distanceToCameraSq>1600 || alpha<.05F) return;
        boolean quiet=MagicQuality.bladeTrails==MagicQuality.Trails.SUBTLE || MagicQuality.others==MagicQuality.Level.MINIMAL;
        if(quiet && trace.load<.02F && trace.history.isEmpty()) return;
        var style=SchoolCadence.of(state.method);
        float opacity=(quiet?.5F:1)*alpha*(MagicQuality.reducedFlash?.65F:1);
        float time=state.ageInTicks;
        collector.order(3).submitCustomGeometry(stack,RenderTypes.eyes(WHITE),
            (pose,buffer)->{
                var effects=new MasterFlourish(pose,buffer,grip,blade.reach(),opacity);
                effects.draw(style,trace,time,quiet);
                if(!quiet && state.guard>.03F) effects.parry(style,time,state.guard);
            });
    }

    /** A student's edge grows from a glint to a complete expression of
     * the school. The same quiet, reduced flash and trail preferences as
     * the master apply, with a smaller footprint in a full courtyard. */
    private static final int[] SILK={0xff6b1e,0x29cda7,0xf88039,0x63c7fc,
        0xffd045,0x73d538,0xad35ef,0x8b82ff,0xffbd67,0xe81f4a,0x009eec,
        0xbdadc0,0xff9d35,0x31cbc4,0xffc454,0x99dd21};

    static void practice(PoseStack stack,SubmitNodeCollector collector,Matrix4f grip,
                         int school,float reach,Trace trace,float age,float power) {
        if(MagicQuality.bladeTrails==MagicQuality.Trails.OFF)return;
        boolean minimal=MagicQuality.others==MagicQuality.Level.MINIMAL;
        boolean quiet=MagicQuality.bladeTrails==MagicQuality.Trails.SUBTLE || minimal;
        var style=SchoolCadence.of(dev.wildercord.aura.world.MastersRules.schoolId(school));
        float opacity=(.15F+.75F*power)*(quiet?.53F:1)*(MagicQuality.reducedFlash?.56F:1);
        int hue=SILK[style.ordinal()];
        int silver=0xffffff-((0xfefefe-(hue&0xfefefe))>>1 & 0x7f7f7f);
        float flash=Math.max(0,Math.min(1,trace.load+trace.force));
        var tip=grip.transformPosition(new Vector3f(0,0,-reach));
        collector.order(3).submitCustomGeometry(stack,RenderTypes.eyes(WHITE),(pose,buffer)->{
            var fx=new MasterFlourish(pose,buffer,grip,reach,opacity);
            if(power<.32F) {
                fx.wake(trace,0xd89c55,0xffecd7,1.6F+power*11,1);
                if(flash>.1F)fx.jewel(tip,.22F+flash*.48F,.9F,0xffecc5,flash*.89F);
            }else if(power<.52F || minimal) {
                fx.wake(trace,hue,silver,3+power*9,1);
                if(flash>.18F)fx.halo(reach*.79F,1+flash*2,age*.22F,4,.19F,silver,flash,7);
            }else{
                // School motifs are written about a 42 pixel master
                // blade. Scale their coordinates to this trainee's steel.
                fx.motifScale=reach/42;
                fx.draw(style,trace,age,quiet);
            }
        });
    }

    /** One contact belongs to the pair. A few hot filings shear away
     * from the intersection, then cool and drop under their own weight. */
    static void cross(PoseStack poses,SubmitNodeCollector sink,Vector3f p,float t,
                      int school,float power,int turn){
        if(t<0 || t>6 || MagicQuality.bladeTrails==MagicQuality.Trails.OFF)return;
        boolean quiet=MagicQuality.reducedFlash || MagicQuality.others==MagicQuality.Level.MINIMAL
            || MagicQuality.bladeTrails==MagicQuality.Trails.SUBTLE;
        int color=SILK[SchoolCadence.of(dev.wildercord.aura.world.MastersRules.schoolId(school)).ordinal()];
        sink.order(4).submitCustomGeometry(poses,RenderTypes.eyes(WHITE),(eye,buffer)->{
            var fx=new MasterFlourish(eye,buffer,new Matrix4f(),1,quiet?.45F:.92F);
            float first=Math.max(0,1-t*.39F);
            float fade=1-t/6;
            if(first>0){
                fx.jewel(p,2.5F*first,6.2F*first,0xffffd5,first);
                fx.streak(new Vector3f(p).add(-1,-.72F,-8),p,.01F,1.32F*first,0xffffff,first);
                fx.streak(p,new Vector3f(p).add(1,.72F,8),1.32F*first,.01F,0xffffff,first);
                fx.streak(new Vector3f(p).add(-5,-1,-3),p,.01F,.37F,color,first);
                fx.streak(p,new Vector3f(p).add(5,1,3),.37F,.01F,color,first);
            }
            int count=quiet?4:8+Math.round(5*power);
            for(int i=0;i<count;i++){
                float angle=i*2.399963F+turn*.618F;
                float speed=1.14F+((i*3)%7)*.43F+power*.76F;
                var v=new Vector3f(Mth.sin(angle)*speed,(i%3-1)*2.37F+.88F,Mth.cos(angle)*speed);
                var head=new Vector3f(p).fma(t+.81F,v).add(0,-.17F*t*t,0);
                var tail=new Vector3f(head).fma(-fade*1.71F,v);
                fx.streak(head,tail,(.30F+.22F*power)*fade,.01F,
                    i%3==0?0xffc26c:i%3==1?color:0xfffbe7,fade);
                if(!quiet && i%2==0)fx.jewel(head,.46F*fade,.61F*fade,0xfffedd,fade);
            }
        });
    }

    static void foreshadow(AuraFighterRenderState state,PoseStack stack,SubmitNodeCollector collector,
                           SwordIntent intent,float reach,float fade,boolean quiet,Vector3f observer) {
        var style=SchoolCadence.of(state.method);
        float time=state.ageInTicks;
        var end=intent.preview().samples().getLast();
        collector.order(3).submitCustomGeometry(stack,RenderTypes.eyes(WHITE),
            (pose,buffer)->{
                var effects=new MasterFlourish(pose,buffer,end,reach,fade);
                effects.observer=observer;
                effects.before(style,intent,time,quiet);
            });
    }

    private void before(SchoolCadence style,SwordIntent future,float time,boolean quiet) {
        var ghosts=future.preview().samples();
        int end=ghosts.size()-1;
        float loading=future.fraction();
        int color=future.hue(),silver=future.silver();
        if(!quiet && future.preview().wide()) {
            for(int i=1;i<=end;i++) {
                float t=i/(float)end;
                float lit=.13F+.41F*Math.max(0,1-3*Math.abs(t-loading));
                var start=ghosts.get(i-1);
                var stop=ghosts.get(i);
                float width=reach*(.22F+.32F*t);
                quad(along(start,reach),along(start,reach-width),along(stop,reach-width),along(stop,reach),color,lit*.29F,lit*.26F);
                quad(along(start,reach),along(start,reach-.74F),along(stop,reach-.74F),along(stop,reach),silver,lit,lit);
            }
        }
        // Sparks run up the blade just ahead of the real cut.
        float n=loading*loading;
        var point=at(4+(reach-4)*n,0,0);
        jewel(point,.52F+loading,.79F+loading,silver,quiet?.43F:.84F);
        if(future.projectile()) {
            for(double volley:future.volleys()) {
                float a=(float)volley*Mth.DEG_TO_RAD*(future.left()?-1:1);
                float b=-future.pitch()*Mth.DEG_TO_RAD;
                var axis=new Vector3f(-Mth.sin(a)*Mth.cos(b),Mth.sin(b),-Mth.cos(a)*Mth.cos(b));
                var side=new Vector3f(Mth.cos(a),0,-Mth.sin(a));
                // Actual incoming crescent fronts, including party spread.
                for(int i=0;i<(quiet?2:4);i++) {
                    var core=new Vector3f(0,future.eye(),0).fma(40+37*i+11*loading,axis);
                    Vector3f last=null,lastInner=null;
                    for(int j=-6;j<=6;j++) {
                        float f=j/6F;
                        var here=new Vector3f(core).fma(11*f,side).fma(-6*f*f,axis);
                        var inner=new Vector3f(here).fma(-3*(1-f*f),axis).add(0,3*(1-f*f),0);
                        if(last!=null) {
                            quad(last,here,inner,lastInner,silver,.72F,.11F);
                            streak(last,here,.42F,.42F,color,.74F);
                        }
                        last=here;
                        lastInner=inner;
                    }
                }
            }
        }
        if(quiet) return;
        int index=0;
        for(var ground:future.preview().earth()) {
            int i=index++;
            float f=loop(i*.618F+time*.046F);
            float c=Mth.cos(2.4F*i),s=Mth.sin(2.4F*i);
            float lift=1.7F+7*n;
            float alpha=.38F+.39F*loading;
            var p=new Vector3f(ground);
            switch(style) {
                case EMBER -> {
                    // Ash boils and already-charred cinders lift off the surface.
                    var coal=p.add(0,.38F,0);
                    var flame=new Vector3f(coal).add(s*.81F,lift*(.72F+.28F*c),c*.7F);
                    streak(coal,flame,1.34F,.04F,0xff5816,alpha);
                    jewel(new Vector3f(flame).add(f*c,f*5,f*s),.58F,.96F,0xffcb57,alpha);
                }
                case GALE -> {
                    // Wind turns suspended leaves edge-on as the foot lands.
                    var leaf=p.add(3*s,lift*f*1.5F,3*c);
                    var u=new Vector3f(c*2.4F,1.1F,s*2.4F);
                    var v=new Vector3f(-s*.71F,Mth.cos(f*TAU),c*.71F);
                    quad(new Vector3f(leaf).sub(u),new Vector3f(leaf).add(v),
                        new Vector3f(leaf).add(u),new Vector3f(leaf).sub(v),silver,alpha,.2F);
                }
                case STONE -> {
                    p.y+=.47F+f*f*lift*.56F;
                    shard(p,new Vector3f(c*.74F,1.4F+f,s),1.25F,0x8a5034,0xffca85,alpha);
                }
                case RIME -> {
                    var spine=new Vector3f(s*1.9F,lift*f+1.8F,c*1.42F);
                    shard(p,spine,.9F+f,0x49c4ff,0xd5fbff,alpha);
                }
                case THUNDER -> {
                    if(i%3==0) {
                        var arc=new Vector3f(p).add(1.6F*s,lift*.47F,1.6F*c);
                        bolt(p,arc,alpha);
                        bolt(arc,new Vector3f(p).add(-s,lift+2,-c),alpha);
                    }
                }
                case VERDANT -> {
                    var shoot=new Vector3f(p).add(1.38F*c,lift*(.62F+.31F*s),s);
                    streak(p,shoot,.72F,.21F,0x6acb25,alpha);
                    var leaf=new Vector3f(shoot).add(-3*c,1.37F,-3*s);
                    streak(shoot,leaf,1.16F,.06F,0xcaff51,alpha);
                    if(i%3==1) jewel(shoot,.86F,1.12F,0xff7796,alpha);
                }
                case HOLLOW -> {
                    // Upright shards descend and disappear into the floor.
                    p.y+=(1-f)*lift*1.63F;
                    shard(p,new Vector3f(c*1.4F,-2.6F,s),.87F,0x7027b6,0xcd76ff,alpha);
                }
                case STARLIT -> {
                    var star=p.add(c,lift*(1+f),s);
                    jewel(star,.44F,2.8F,silver,alpha);
                    streak(new Vector3f(star).add(-2,0,0),new Vector3f(star).add(2,0,0),.32F,.1F,0xd49eff,alpha);
                }
                case HOURGLASS -> {
                    // Two streams of sand meet at a motionless pinch.
                    for(int side:new int[]{-1,1}) {
                        float drop=(f-.5F)*lift;
                        jewel(new Vector3f(p).add(side*c*drop*.48F,lift*.5F-drop,side*s*drop*.48F),.49F,.72F,silver,alpha);
                    }
                }
                case CRIMSON -> {
                    var tooth=new Vector3f(p).add(3*c,lift*(1-f*.57F),3*s);
                    streak(p,tooth,1.3F,.07F,0xfd1543,alpha);
                    streak(tooth,new Vector3f(tooth).add(-c,1,-s),.47F,.06F,0xffafa3,alpha);
                }
                case TIDE -> {
                    if(i%3!=0) break;
                    float r=1.2F+4*f;
                    for(int k=0;k<9;k++) {
                        float a=TAU*k/9,b=TAU*(k+1)/9;
                        var u=new Vector3f(p).add(r*Mth.cos(a),.14F,r*Mth.sin(a));
                        var v=new Vector3f(p).add(r*Mth.cos(b),.14F,r*Mth.sin(b));
                        streak(u,v,.33F,.3F,0x53dbff,alpha*(1-f));
                    }
                    jewel(p.add(c,lift*f,s),.69F,1.53F,silver,alpha);
                }
                case IRON -> {
                    // Magnetic filings stand on end before the blow.
                    float h=lift*(.53F+.38F*f);
                    streak(p,new Vector3f(p).add(c,h,s),.74F,.54F,0x9eaabc,alpha);
                    jewel(p.add(c,h,s),.64F,.48F,0xffce7c,alpha);
                }
                case DUNE -> {
                    for(int j=0;j<3;j++) {
                        float a=f*TAU+j*2.09F;
                        jewel(new Vector3f(p).add(Mth.cos(a)*3,f*lift*.56F,Mth.sin(a)*3),.63F,.43F,
                            j==1?0xff7b37:0xffd469,alpha);
                    }
                }
                case ECHO -> {
                    for(int d:new int[]{-1,1}) {
                        var fork=p;
                        float angle=lift*f;
                        streak(new Vector3f(fork).add(1.2F*d,0,0),new Vector3f(fork).add(1.47F*d,angle,0),.4F,.18F,0x75ffea,alpha);
                    }
                }
                case DAWN -> {
                    float beam=lift*1.31F*(.67F+.32F*s);
                    streak(p,new Vector3f(p).add(0,beam,0),1.06F,.06F,0xffb841,alpha*.74F);
                    jewel(p.add(0,.64F,0),.82F,1.28F,silver,alpha);
                }
                case VENOM -> {
                    var bead=p.add(c*1.72F,lift*f*.62F,s*1.72F);
                    jewel(bead,(1-f)*1.44F,1.32F-f,i%3==1?0xb05ef9:0xc2ff57,alpha);
                }
            }
        }
    }

    private final PoseStack.Pose pose;
    private final VertexConsumer buffer;
    private final Matrix4f sword;
    private final float reach,opacity;
    private MasterFlourish(PoseStack.Pose pose,VertexConsumer buffer,Matrix4f sword,float reach,float opacity) {
        this.pose=pose;
        this.buffer=buffer;
        this.sword=sword;
        this.reach=reach;
        this.opacity=opacity;
    }

    private @Nullable Vector3f observer;

    private void vertex(Vector3f p,int color,float alpha) {
        if(observer!=null) alpha*=MasterBlade.veil(p,observer);
        int a=Math.clamp(Math.round(255*alpha*opacity),0,255);
        buffer.addVertex(pose,p.x,p.y,p.z).setColor((a<<24)|(color&0xFFFFFF)).setUv(.5F,.5F)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LIGHT).setNormal(pose,0,1,0);
    }

    private void quad(Vector3f a,Vector3f b,Vector3f c,Vector3f d,int color,float start,float end) {
        vertex(a,color,start);
        vertex(b,color,start);
        vertex(c,color,end);
        vertex(d,color,end);
    }

    private float motifScale=1;
    private Vector3f at(float distance,float across,float out) {
        return sword.transformPosition(new Vector3f(out*motifScale,-across*motifScale,-distance*motifScale));
    }

    /** Two intersecting tapered strips stay visible from the side. */
    private void streak(Vector3f a,Vector3f b,float w,float tip,int color,float alpha) {
        Vector3f dir=new Vector3f(b).sub(a);
        if(dir.lengthSquared()<1.e-5F) return;
        dir.normalize();
        Vector3f x=new Vector3f(dir).cross(0,1,0);
        if(x.lengthSquared()<.01F) x.set(1,0,0);
        x.normalize();
        var y=new Vector3f(dir).cross(x).normalize();
        strip(a,b,w,tip,x,color,alpha);
        strip(a,b,w,tip,y,color,alpha);
    }

    private void strip(Vector3f a,Vector3f b,float w,float tip,Vector3f axis,int color,float alpha) {
        quad(new Vector3f(a).fma(-w,axis),new Vector3f(a).fma(w,axis),
             new Vector3f(b).fma(tip,axis),new Vector3f(b).fma(-tip,axis),color,alpha,alpha*.84F);
    }

    private void jewel(Vector3f p,float w,float h,int color,float alpha) {
        var top=new Vector3f(p).add(0,h,0);
        var base=new Vector3f(p).sub(0,h,0);
        streak(top,p,.01F,w,color,alpha);
        streak(p,base,w,.01F,color,alpha);
    }

    private void halo(float center,float radius,float angle,float sweep,float width,int color,float alpha,int steps) {
        Vector3f last=at(center,radius*Mth.cos(angle),radius*Mth.sin(angle));
        for(int i=1;i<=steps;i++) {
            float t=angle+sweep*i/steps;
            var next=at(center,radius*Mth.cos(t),radius*Mth.sin(t));
            streak(last,next,width,width,color,alpha);
            last=next;
        }
    }

    private static Vector3f along(Matrix4f grip,float at) {
        return grip.transformPosition(new Vector3f(0,0,-at));
    }

    /** Layer the cutting line and the heel of the sweep separately. A
     * thrust with little rotation leaves a bright, narrow trace. */
    private void wake(Trace trace,int tint,int hot,float breadth,float edge) {
        var frames=trace.history;
        for(int i=0;i<frames.size();i++) {
            float a=(float)i/frames.size(),b=(float)(i+1)/frames.size();
            Matrix4f last=frames.get(i),now=i+1==frames.size()?sword:frames.get(i+1);
            float outside=reach*edge;
            var tip=along(last,outside);
            var point=along(now,outside);
            if(tip.distanceSquared(point)<.01F) continue;
            float fade=1-Mth.clamp((trace.impact-.82F)/3.35F,0,1);
            float width=Math.min(breadth,reach*.83F);
            quad(tip,along(last,outside-width*(.18F+.82F*a)),along(now,outside-width*(.18F+.82F*b)),point,
                tint,.36F*a*fade,.36F*b*fade);
            quad(tip,along(last,outside-width*.48F*a),along(now,outside-width*.48F*b),point,
                tint,.27F*a*fade,.27F*b*fade);
            quad(along(last,outside+.57F),along(last,outside-a*1.61F),
                 along(now,outside-b*1.61F),along(now,outside+.57F),hot,a*.76F*fade,b*.76F*fade);
            streak(tip,point,.44F*a,.47F*b,hot,.67F*b*fade);
        }
    }

    /** Carve the arc as the blade crosses it. Inputs are sockets from
     * the solved stroke, so even a low sweeping thrust can leave tracks.
     * The mark belongs to the movement, not a billboard in front of it. */
    private void engrave(SchoolCadence style,Trace trace,float time) {
        var frames=trace.history;
        if(frames.isEmpty()) return;
        float age=Math.max(0,trace.impact);
        float fade=1-Mth.clamp((age-.63F)/3.1F,0,1);
        if(fade<=0) return;
        for(int i=0;i<frames.size();i++) {
            float a=(i+.5F)/frames.size();
            float light=fade*(.14F+.81F*a);
            Matrix4f from=frames.get(i),to=i+1<frames.size()?frames.get(i+1):sword;
            Vector3f u=along(from,reach),v=along(to,reach);
            if(u.distanceSquared(v)<.06F) continue;
            var mid=new Vector3f(u).lerp(v,.5F);
            float r=i*2.399963F;
            float s=Mth.sin(r),c=Mth.cos(r);
            switch(style) {
                case EMBER -> {
                    // A saw-toothed bank of flame streaming upwards.
                    float h=6+9*a+4*s;
                    var curl=new Vector3f(mid).add(2*c,h*.57F+age,.86F*s);
                    var end=new Vector3f(mid).add(5*s,h+age*2,2*c);
                    quad(u,v,curl,curl,0xff4c12,light*.92F,light*.51F);
                    streak(mid,curl,1.96F*a,1.1F*a,0xff9724,light);
                    streak(curl,end,1.3F*a,.03F,0xff4411,light*.75F);
                    jewel(new Vector3f(end).add(c,2.57F,s),.47F,.91F,0xffc640,light);
                }
                case GALE -> {
                    // Paired air currents cross above and below the edge.
                    for(int sign:new int[]{-1,1}) {
                        float p=sign*5+age*sign*2;
                        float t=5.4F*i/frames.size(),next=5.4F*(i+1)/frames.size();
                        var left=along(from,reach+Mth.sin(t)*p).add(0,Mth.cos(t)*p,0);
                        var right=along(to,reach+Mth.sin(next)*p).add(0,Mth.cos(next)*p,0);
                        streak(left,right,.45F*a,.55F*a,0x90ffe5,light);
                        if(i%3==1) streak(left,along(to,reach-6),.77F*a,.05F,0xbbffef,light*.64F);
                    }
                }
                case STONE -> {
                    // Short separated slabs. Chips break away at the joint.
                    var p=new Vector3f(u).lerp(v,.12F);
                    var q=new Vector3f(v).lerp(u,.13F);
                    float depth=9+11*a+6*s;
                    var b=along(from,reach-depth);
                    var d=along(to,reach-depth+3*c);
                    quad(p,q,d,b,0xb7532a,.73F*light,.21F*light);
                    streak(p,q,1.16F,.86F,0xffbd67,light);
                    streak(p,b,.49F,.04F,0xf6a952,light);
                    float k=1.5F+age*2.2F;
                    var flint=new Vector3f(mid).add(k*c,3+k*1.5F,5*s);
                    shard(flint,new Vector3f(c*2,3.1F+1.74F*s,1),1.1F+a,0xa35028,0xf69744,light);
                }
                case RIME -> {
                    if(i%2==0) {
                        float angle=i*TAU/frames.size();
                        var axis=new Vector3f(Mth.cos(angle)*6,7+5*s,Mth.sin(angle)*6);
                        shard(along(from,reach-7+age*2),axis,1.34F,0x147cda,0xcdfdff,light);
                    }
                    streak(u,v,.31F,.57F,0xefedff,light*.79F);
                }
                case THUNDER -> {
                    var kink=new Vector3f(mid).add(4*s,6*c,5*s);
                    bolt(u,kink,light);
                    bolt(kink,v,light);
                    if(i%2==0) {
                        var fork=new Vector3f(kink).add(7*c,8*s,5);
                        bolt(kink,fork,light*.81F);
                        bolt(fork,new Vector3f(fork).add(2*c,4,-5),light*.49F);
                    }
                }
                case VERDANT -> {
                    var stem=along(from,reach-9);
                    streak(stem,along(to,reach-9),.74F,.64F,0x54ac39,light);
                    var petal=new Vector3f(mid).add(3*c,age*1.2F+2*s,4*s);
                    var tip=new Vector3f(petal).add(6*c,6+age*2,4*s);
                    streak(stem,petal,.04F,1.87F,i%2==0?0x77d437:0x318554,light);
                    streak(petal,tip,1.87F,.05F,0xb7f454,light);
                    streak(petal,new Vector3f(tip).add(2*s,2,c),.25F,.04F,0xfaff97,light);
                }
                case HOLLOW -> {
                    if(i%3==0) {
                        // Floating empty diamonds cut across the void.
                        var low=along(from,reach-16);
                        var far=new Vector3f(mid).add(c*6,3+s*6,3*c);
                        var near=new Vector3f(mid).sub(c*6,3+s*6,3*c);
                        var peak=along(to,reach+4);
                        streak(near,low,.6F,.04F,0xe27cff,light);
                        streak(far,low,.6F,.04F,0x7232f9,light);
                        streak(near,peak,.6F,.1F,0x9526e7,light);
                        streak(far,peak,.6F,.1F,0xff8ff6,light);
                    }
                }
                case STARLIT -> {
                    float f=reach+age*1.6F;
                    var here=along(from,f+5*s);
                    var next=along(to,f+5*Mth.sin(r+2.399963F));
                    streak(here,next,.19F,.23F,0xb49cff,light);
                    if(i%2==1) {
                        jewel(here,.91F,4.2F,0xfff7be,light);
                        var ray=new Vector3f(3,0,2*s);
                        streak(new Vector3f(here).sub(ray),new Vector3f(here).add(ray),.35F,.21F,0xffd396,light);
                    }
                }
                case HOURGLASS -> {
                    // Like the marks around a pocket watch, with repeated
                    // images of the sword hand counting the quarter hours.
                    boolean quarter=i%3==0;
                    streak(along(from,reach+2),along(from,quarter?8:reach-4),
                        quarter?.82F:.51F,.18F,quarter?0xffeaa9:0xffae42,light);
                    if(quarter) jewel(u,1.13F,1.67F,0xffc466,light);
                    streak(u,v,.26F,.26F,0xb3834b,light);
                }
                case CRIMSON -> {
                    // Three torn streamers. Barbs point against the cut.
                    if(i%2==1) {
                        var barb=along(from,reach-15);
                        streak(v,barb,1.35F,.06F,0xff102d,light);
                        var end=along(from,reach+5);
                        streak(v,end,1,.03F,0xfb2337,light);
                        jewel(end.sub(s,1+age*age*1.5F,2*c),.7F,1.35F,0xff0734,light);
                    }
                }
                case TIDE -> {
                    var foam=new Vector3f(mid).add(3*s,3+4*c+age*1.7F,2*c);
                    streak(u,foam,1.28F,.78F,0x49cdff,light);
                    streak(foam,v,.76F,.52F,0xdefeff,light);
                    if(i%3==1) {
                        var crest=new Vector3f(foam).add(c*7,4+age,5*s);
                        var hook=new Vector3f(crest).add(s*4,-2.2F,c*3);
                        streak(foam,crest,1.65F,.72F,0x0a8bff,light);
                        streak(crest,hook,.73F,.13F,0x9affff,light);
                        jewel(hook.add(1,3,c),.83F,.83F,0xb9fffd,light);
                    }
                }
                case IRON -> {
                    // One hard white bevel and twin engraved fuller lines.
                    streak(u,v,.96F,.88F,0xffefdc,light);
                    for(int j=1;j<=2;j++)
                        streak(along(from,reach-4*j),along(to,reach-4*j),.27F,.24F,0xb5c1df,light);
                    var end=new Vector3f(mid).add(12*c,6+5*s+age,8*s);
                    streak(mid,end,.56F,.02F,i%2==0?0xfd8023:0xffce72,light);
                }
                case DUNE -> {
                    for(int j=0;j<5;j++) {
                        var sand=along(from,reach+6-3*j);
                        sand.add(2*s*j+age*2,c*j-1.35F*age*age,2*c*j);
                        var wind=new Vector3f(sand).add(-3-j,s*1.15F,c*4);
                        streak(sand,wind,.59F,.11F,j%2==0?0xffcb80:0xd98734,light);
                    }
                }
                case ECHO -> {
                    if(i%4==1) {
                        var axis=new Vector3f(mid).sub(along(from,0)).normalize();
                        var x=new Vector3f(axis).cross(0,1,0);
                        if(x.lengthSquared()<.01F) x.set(1,0,0);
                        x.normalize();
                        var y=new Vector3f(axis).cross(x);
                        var center=along(from,reach-4+age*2);
                        float size=10+age*5-4*a;
                        var last=new Vector3f(center).fma(size,x);
                        for(int j=1;j<=18;j++) {
                            var next=new Vector3f(center).fma(size*Mth.cos(j*TAU/18),x).fma(size*Mth.sin(j*TAU/18),y);
                            streak(last,next,.56F,.39F,0x55f9dc,light);
                            last=next;
                        }
                    }
                }
                case DAWN -> {
                    var ray=along(from,reach+(i%2==1?12:5)+age*2);
                    streak(along(from,reach-8),ray,1.42F,.04F,0xffcb4d,light);
                    if(i%2==1) {
                        streak(u,ray,.74F,.01F,0xfffeed,light);
                        jewel(ray,.6F,1.59F,0xf3ebbe,light);
                    }
                }
                case VENOM -> {
                    for(int sign:new int[]{-1,1}) {
                        float t=i*.96F+age*.72F+time*.09F;
                        var near=along(from,reach-7+sign*7*Mth.sin(t)).add(0,sign*5*Mth.cos(t),0);
                        var far=along(to,reach-7+sign*7*Mth.sin(t+.96F)).add(0,sign*5*Mth.cos(t+.96F),0);
                        int color=sign<0?0xbe4eeb:0xbcfa3a;
                        streak(near,far,.86F,.81F,color,light);
                        if(i%3==2) jewel(near.sub(0,1+age*age,0),.97F,1.61F,color,light);
                    }
                }
            }
        }
    }

    private void bolt(Vector3f a,Vector3f b,float alpha) {
        streak(a,b,1.12F,.82F,0xffaa16,alpha*.72F);
        streak(a,b,.52F,.28F,0xfffbd3,alpha);
    }

    private void shard(Vector3f center,Vector3f axis,float width,int dark,int light,float alpha) {
        var top=new Vector3f(center).add(axis);
        var base=new Vector3f(center).fma(-.61F,axis);
        var p=new Vector3f(center).add(width,0,0);
        var q=new Vector3f(center).sub(width,0,0);
        var r=new Vector3f(center).add(0,0,width);
        var s=new Vector3f(center).sub(0,0,width);
        quad(top,p,base,r,dark,alpha,alpha*.62F);
        quad(top,r,base,q,light,alpha,alpha*.74F);
        quad(top,q,base,s,dark,alpha,alpha*.41F);
        quad(top,s,base,p,light,alpha,alpha*.46F);
    }

    private static float loop(float phase) { return phase-(float)Math.floor(phase); }

    /** A block borrows the geometry of its school. All points are
     * attached to the actual moving grip, including the decorated tip. */
    private void parry(SchoolCadence school,float time,float strength) {
        float t=time*.086F;
        for(int i=0;i<8;i++) {
            float p=i/7F;
            float d=6+(reach-8)*p;
            float s=Mth.sin(t*2+i*1.2F),c=Mth.cos(t*2+i*1.2F);
            float alpha=(.64F+.14F*c)*strength;
            float mid=1-Math.abs(p*2-1);
            int sign=(i&1)==0?-1:1;
            switch(school) {
                case EMBER -> {
                    // Plumes open like the draught of a furnace.
                    var foot=at(d,2,0);
                    var coal=at(d-2,4+mid*4,s*2);
                    var flame=new Vector3f(coal).add(c*2,5+3*mid+2*s,sign);
                    streak(foot,coal,1.3F,.91F,0xff4622,alpha);
                    streak(coal,flame,1,.04F,0xffae2a,alpha);
                    jewel(new Vector3f(flame).add(c,1.8F+s,0),.46F,.87F,0xffda90,alpha);
                }
                case GALE -> {
                    // The wind peels apart into vanes.
                    var from=at(d,-1,0);
                    var to=at(d-6,-5-5*mid,2*c);
                    var far=at(d-11,-7-mid*6,3*c);
                    streak(from,to,.51F,1.16F,0x78eade,alpha);
                    streak(to,far,1.16F,.02F,0xeafffa,alpha);
                }
                case STONE -> {
                    // Interlocking scales of freely suspended rock.
                    var slab=at(d,sign*(4+1.3F*mid),s*.77F);
                    shard(slab,at(d+3.5F,sign*7,0).sub(slab),2.67F,0x804722,0xffbf6a,alpha);
                }
                case RIME -> {
                    for(int hand:new int[]{1,-1}) {
                        var ice=at(d,hand*4,c);
                        var tip=at(d+2,hand*(6+7*mid),s);
                        shard(ice,tip.sub(ice),1.24F,0x208bdd,0xe9ffff,alpha);
                    }
                }
                case THUNDER -> {
                    // Lightning jumps between the forks of a lightning rod.
                    var a=at(d,-3,0);
                    var spike=at(d+1,-5-mid*4-2*s,3*c);
                    bolt(a,spike,alpha);
                    if(i<7) bolt(spike,at(d+5,-3,0),alpha*.86F);
                }
                case VERDANT -> {
                    var stem=at(d,3,0);
                    var leaf=at(d+3,sign*(6+3*mid),2*s);
                    var tip=at(d+7,sign*(7+4*mid),2*c);
                    streak(stem,leaf,.37F,1.93F,0x4ee838,alpha);
                    streak(leaf,tip,1.93F,.02F,0xc0fe4a,alpha);
                    if(i%3==1) jewel(leaf,.88F,1.57F,0xff739e,alpha);
                }
                case HOLLOW -> {
                    var chip=at(d,sign*(9-3*c),s*2);
                    shard(chip,at(d+2,sign*4,0).sub(chip),1.16F,0x4e258c,0xb65ef7,alpha);
                }
                case STARLIT -> {
                    var a=at(d,sign*(3+4*mid),s);
                    jewel(a,.67F,2.37F,0xfff7fe,alpha);
                    streak(new Vector3f(a).add(1.96F,0,0),new Vector3f(a).sub(1.96F,0,0),.35F,.2F,0xbabaff,alpha);
                    if(i<7) streak(a,at(d+5,-sign*(3+4*mid),s),.17F,.17F,0xaa80fe,alpha);
                }
                case HOURGLASS -> {
                    float r=1.8F+7*(1-mid);
                    halo(d,r,t,TAU*.63F,.3F,0xffc754,alpha,12);
                    jewel(at(d,r*c,r*s),.86F,1.02F,0xffecb7,alpha);
                }
                case CRIMSON -> {
                    var point=at(d-3,4+mid*5+c,2*s);
                    streak(at(d+1,1,0),point,1.72F,.51F,0xff091a,alpha);
                    streak(point,at(d-6,3+mid*4+c,2*s),.56F,.02F,0xff9381,alpha);
                }
                case TIDE -> {
                    if((i&1)==0) {
                        float surge=loop(t*.56F+i*.39F);
                        float at=d+surge*8;
                        halo(at,5+4*surge,-t+i,TAU*.73F,.63F,0x5cdeff,alpha*(1-surge),16);
                        jewel(at(at,5*c,5*s),.59F,1.28F,0xc2fbff,alpha);
                    }
                }
                case IRON -> {
                    // Bolted plates fan out like a portcullis.
                    var plate=at(d,-6-mid*3,0);
                    streak(at(d,3,0),plate,2.12F,1.89F,0x7387a2,alpha*.78F);
                    streak(plate,at(d+2,-6-mid*3,0),.42F,.32F,0xffccb2,alpha);
                    jewel(at(d,-4,0),.64F,.73F,0xff8736,alpha);
                }
                case DUNE -> {
                    for(int j=0;j<3;j++) {
                        float x=loop(p+t*.23F+j*.26F),k=7+x*(reach-10);
                        float height=3+Mth.sin(x*Mth.PI)*5+j*1.69F;
                        streak(at(k,height,c),at(k-3,height-s,0),.83F,.09F,j==2?0xffd67b:0xdb6b2a,alpha);
                    }
                }
                case ECHO -> {
                    // Dissipating duplicate edges between the two prongs.
                    if(i<3) {
                        float delay=loop(t*.32F+p*2.7F);
                        for(int side:new int[]{-1,1})
                            streak(at(7,side*(2+delay*7),0),at(reach,side*(2+delay*10),0),
                                .68F,.29F,side>0?0x63ffdf:0xac92fb,alpha*(1-delay));
                    }
                }
                case DAWN -> {
                    var sun=at(11,0,0);
                    var ray=at(11+(p-.5F)*24,-9-mid*7,0);
                    streak(sun,ray,1.54F,.06F,0xffbf35,alpha);
                    jewel(ray,.63F,1.29F,0xfff1ae,alpha);
                }
                case VENOM -> {
                    for(int j:new int[]{1,-1}) {
                        float a=t+i*.91F,b=a+.91F;
                        var head=at(d,6*Mth.cos(a)*j,6*Mth.sin(a)*j);
                        var tail=at(d+4.5F,6*Mth.cos(b)*j,6*Mth.sin(b)*j);
                        streak(head,tail,1.23F,.56F,j<0?0xc452ef:0xb6ed21,alpha);
                        if(i==0) jewel(head,1.47F,1.83F,0xebff52,alpha);
                    }
                }
            }
        }
    }

    private void draw(SchoolCadence style,Trace trace,float time,boolean quiet) {
        float power=Math.min(1,trace.load+trace.force);
        float bright=.45F+.44F*power;
        float p=time*.076F;
        int count=quiet?2:power>.48F?9:5;
        if(!quiet && !MagicQuality.reducedFlash) engrave(style,trace,time);
        switch(style) {
            case EMBER -> {
                wake(trace,0xe44413,0xffe671,16,.97F);
                // Coals shed from the outside bends and climb vertically.
                for(int i=0;i<count;i++) {
                    float life=loop(time*.054F+i*.382F);
                    var point=at(8+loop(.314F*i)*33,-3.1F,2*Mth.sin(p+i)).add(1-life,life*(7+7*power),0);
                    jewel(point,(1-life)*.84F,1.34F-life,life<.34F?0xffdf55:0xff5824,bright*(1-life*.69F));
                }
            }
            case GALE -> {
                wake(trace,0x27c094,0xacffeb,10,1.07F);
                wake(trace,0x4ad6b5,0xe3fff0,4,.72F);
                for(int s : new int[]{1,-1}) {
                    Vector3f last=null;
                    for(int j=0;j<=10;j++) {
                        float t=j/10F;
                        var next=at(6+t*35,s*(3.7F+2*Mth.sin(t*5+p)),3*Mth.sin(5*t+p+s));
                        if(last!=null) streak(last,next,.13F+.19F*power,.23F*(1-t),0x9effeb,bright*.83F);
                        last=next;
                    }
                }
            }
            case STONE -> {
                if(quiet || MagicQuality.reducedFlash) wake(trace,0xb16b43,0xffc062,13,1);
                for(int i=0;i<count;i++) {
                    float angle=.92F*i+p*.54F;
                    var at=at(8+loop(.36F*i)*31,Mth.sin(angle)*6,Mth.cos(angle)*4);
                    at.y+=.67F*Mth.sin(angle*1.7F);
                    jewel(at,.83F+power*.39F,1.23F,0xbb7741,bright);
                    jewel(new Vector3f(at).add(0,.67F,0),.41F,.5F,0xffbb52,bright*.85F);
                }
                if(trace.force>.02F) {
                    var hit=at(reach,0,0);
                    for(int n=0;n<9;n++) {
                        float a=n*2.39996F,h=5+trace.impact*4;
                        var end=new Vector3f(hit).add(h*Mth.sin(a),trace.force*(2+n%4),h*Mth.cos(a));
                        streak(hit,end,.57F,.18F,0xff8a34,trace.force*.71F);
                    }
                }
            }
            case RIME -> {
                wake(trace,0x61baff,0xf3ffff,7,.76F);
                // A six-spoked snowflake turns perpendicular to the needle.
                for(int j=0;j<6;j++) {
                    float a=p*.39F+j*TAU/6;
                    float x=Mth.cos(a),y=Mth.sin(a);
                    float radius=3.19F+3.4F*power;
                    streak(at(35,x,y),at(35,x*radius,y*radius),.25F,.07F,0xceffff,bright);
                    for(int side : new int[]{1,-1})
                        streak(at(35,.55F*x*radius,.55F*y*radius),
                            at(35,.79F*x*radius+side*y,.79F*y*radius-side*x),.16F,.07F,0x57ddff,bright);
                }
                halo(35,2.5F+1.7F*power,p*.39F,TAU,.12F,0x87dbff,.65F,6);
            }
            case THUNDER -> {
                wake(trace,0x9666e7,0xffcb46,4,.84F);
                for(int s : new int[]{1,-1}) {
                    var last=at(3,s*3,0);
                    float jitter=(float)Math.floor(time/2)*2.4F;
                    for(int i=1;i<11;i++) {
                        var end=at(i*4+3,s*(2.5F+(1.6F+power*2.71F)*Mth.sin(i*31.4F+i*3+jitter)),2.87F*Mth.cos(jitter+i));
                        streak(last,end,.33F,.16F,0xffc326,bright);
                        streak(last,end,.14F,.13F,0xfffede,bright);
                        if(i%3==2 && power>.23F)
                            streak(end,new Vector3f(end).add(3*s,3,1),.23F,.014F,0xfff39b,power);
                        last=end;
                    }
                }
            }
            case VERDANT -> {
                wake(trace,0x479d2e,0xeaff82,14,.96F);
                for(int j=0;j<count;j++) {
                    float life=loop(j*.22F+time*.012F), u=life*10+p;
                    var start=at(6+life*34,4.2F*Mth.sin(u),3.2F*Mth.cos(u));
                    var end=at(8+life*34,6.8F*Mth.sin(u),4.9F*Mth.cos(u));
                    var bud=new Vector3f(start).lerp(end,.47F);
                    streak(start,bud,.09F,.72F,0x69cc4d,bright);
                    streak(bud,end,.72F,.05F,0xdbff72,bright);
                }
            }
            case HOLLOW -> {
                // The empty sections in the sword persist in the wake.
                for(int k=0;k<4;k++) {
                    wake(trace,0x6e27ad,0xe989ff,6,.96F-k*.207F);
                    float a=p*1.13F+k*1.62F;
                    var shard=at(11+8*k,5.1F*Mth.cos(a),4.1F*Mth.sin(a));
                    jewel(shard,.94F,2,0x371550,.86F);
                    streak(shard,new Vector3f(shard).add(.28F,1.86F,.34F),.32F,.02F,0xfe8cff,bright);
                }
            }
            case STARLIT -> {
                wake(trace,0x5f4bdd,0xffdd95,14,1);
                Vector3f last=null;
                for(int j=0;j<6;j++) {
                    float a=p*.39F+j*2.76F;
                    var star=at(8+j*6.57F,5.27F*Mth.cos(a),4*Mth.sin(a));
                    float tick=1+power+.68F*Mth.cos(4*a);
                    if(last!=null) streak(last,star,.08F,.11F,0x93a3ff,bright*.84F);
                    streak(new Vector3f(star).sub(tick,0,0),new Vector3f(star).add(tick,0,0),.18F,.17F,0xffd590,.93F);
                    jewel(star,.51F,tick,0xfff7c6,.94F);
                    last=star;
                }
            }

            case HOURGLASS -> {
                wake(trace,0xe19539,0xffecab,8,.76F);
                // A face parallel to the flat, with two ticking hands.
                for(int side : new int[]{1,-1}) {
                    for(int i=0;i<12;i++) {
                        float a=i*TAU/12, x=Mth.sin(a), y=Mth.cos(a);
                        streak(at(5+x*5.11F,y*5.11F,side*1.91F),
                            at(5+x*(i%3==0?6.67F:5.81F),y*(i%3==0?6.67F:5.81F),side*1.91F),
                            .19F,.14F,0xffc871,bright);
                    }
                    float a=(float)Math.floor(time/5)*TAU/12;
                    streak(at(5,0,side*2),at(5+Mth.sin(a)*4.7F,Mth.cos(a)*4.7F,side*2),
                        .28F,.12F,0xfff8cb,bright);
                }
            }
            case CRIMSON -> {
                for(int i=0;i<3;i++)
                    wake(trace,0xc0092f,i==0?0xffcdad:0xff3860,8-i*1.7F,1.04F-.17F*i);
                for(int i=0;i<count;i++) {
                    float t=loop(time*.058F+i*.29F);
                    var pt=at(10+i*3.48F,3*Mth.sin(p+i*2),2.05F*Mth.cos(.61F*p+i)).sub(0,t*t*7,0);
                    jewel(pt,1.03F-t,1.3F-t,0xff2241,bright);
                }
            }
            case TIDE -> {
                wake(trace,0x0874de,0xc5ffff,21,1);
                wake(trace,0x13bcde,0x68e6ff,6,.65F);
                for(int j=0;j<3;j++) {
                    float t=loop(time*.03F+j*.33F);
                    halo(6+t*32,3.1F+2.81F*t,p+j*1.58F,3.94F,.18F+power*.17F,0x41e5ff,bright,10);
                    jewel(at(6+t*32,4*Mth.cos(p+j*1.58F),4*Mth.sin(p+j*1.58F)),.52F,.68F,0xd8ffff,bright);
                }
            }
            case IRON -> {
                wake(trace,0x63717b,0xfde1bc,9,.81F);
                // Opposed cutting glints, then two sprays of sparks from the edge.
                for(int s : new int[]{1,-1}) {
                    float t=loop(time*.018F+s*.23F);
                    streak(at(8+28*t,s*3.5F,0),at(13+28*t,s*3.5F,0),.48F,.04F,0xffffed,.78F);
                    if(trace.force>.03F) for(int j=0;j<7;j++) {
                        var hot=at(31+(j%3)*4,s*3,0);
                        var cool=new Vector3f(hot).add(s*(j+2)*1.34F,
                            j*trace.force+2,(j%3-1)*5);
                        streak(hot,cool,.48F,.03F,j%2==0?0xffb149:0xe3eaff,trace.force*.76F);
                    }
                }
            }
            case DUNE -> {
                wake(trace,0xe98439,0xffdfa6,5,.71F);
                for(int i=0;i<count+4;i++) {
                    float t=loop(i*.29F+time*.021F);
                    float a=p+.8F*i;
                    var u=at(6+31*t,4+2*Mth.cos(a),4*Mth.sin(a));
                    u.add(2*Mth.sin(i),-4*t*t,3*t);
                    streak(u,new Vector3f(u).add(1.08F*t,-.43F,2.9F*t),.37F,.06F,0xffc674,bright);
                }
            }
            case ECHO -> {
                wake(trace,0x1b7f93,0xa5fff7,4,.98F);
                wake(trace,0x238e87,0x6affee,4,.83F);
                for(int i=0;i<3;i++) {
                    float t=loop(time*.034F+i/3F);
                    halo(10+t*32,3.43F+(4+4*power)*t,0,TAU,.28F,0x55ffee,bright*(1-t),17);
                }
            }
            case DAWN -> {
                wake(trace,0xffad1f,0xfffecc,20,1.02F);
                for(int i=0;i<12;i++) {
                    float a=p*.16F+i*TAU/12;
                    float r=7+2*Mth.sin(a*6)+power*4;
                    float u=Mth.sin(a),v=Mth.cos(a);
                    for(int s : new int[]{-1,1})
                        streak(at(4+u*3,v*3,2*s),at(4+u*r,v*r,2*s),.43F,.019F,0xffd052,bright);
                }
            }
            case VENOM -> {
                wake(trace,0x7036ad,0xcbff46,4,.58F);
                for(int s : new int[]{1,-1}) {
                    Vector3f prev=null;
                    float t=loop(time*.023F+s*.25F);
                    for(int i=0;i<=14;i++) {
                        float a=p*1.72F+i*.59F;
                        var here=at(8+2.39F*i,s*4*Mth.sin(a),s*2.58F*Mth.cos(a));
                        if(prev!=null) {
                            float k=1-Math.min(1,Math.abs(i/14F-t)*6);
                            streak(prev,here,.14F+.47F*k,.17F+.47F*k,s==1?0xcdff41:0xb960de,bright*.78F);
                        }
                        prev=here;
                    }
                }
            }
        }
        // A tell has one readable start and end. Light travels out towards
        // the tip and stays there through the final held portion.
        if(trace.load>.03F) {
            float distance=6+(reach-6)*trace.load;
            halo(distance,1.91F+1.23F*(1-trace.load),p,TAU,.21F,0xfff8da,.72F,8);
        }
    }
}
