package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.aura.world.DiscipleForm;
import dev.wildercord.aura.world.FencingPass;
import dev.wildercord.aura.world.FencingCloth;
import dev.wildercord.aura.world.FencingGround;
import dev.wildercord.aura.world.FighterRig;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.PracticeBreak;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectSparring;
import dev.wildercord.aura.world.SwordMesh;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.fx.MagicQuality;
import dev.wildercord.client.trials.BedrockGeoRig;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Render the actual two server-driven students on one fractional tick.
 * Interpolation may deliver their positions at different times. Resolve
 * only the short visual remainder back to the shared floor inlays. */
public record SparringView(FencingPass pass,FencingPass.Motion motion,boolean lead,
                           Vec3 correction,float bearing,float height,int school,int grade,float power,FencingGround floor,
                           Return returning){
    public record Return(String clip,float seconds,float elapsed){}
    private record Seen(FencingPass pass,int code,long start,long tick,BlockPos mark,FencingGround floor){}
    private static final WeakHashMap<SectMember,Seen> LAST=new WeakHashMap<>();

    public SparringView(FencingPass pass,FencingPass.Motion motion,boolean lead,Vec3 correction,
                        float bearing,float height,int school,int grade,float power,FencingGround floor){
        this(pass,motion,lead,correction,bearing,height,school,grade,power,floor,null);
    }
    public SparringView(FencingPass pass,FencingPass.Motion motion,boolean lead,Vec3 correction,
                        float bearing,float height,int school,int grade,float power){
        this(pass,motion,lead,correction,bearing,height,school,grade,power,FencingGround.FLAT);
    }
    private static final MasterBlade[][] SWORDS=new MasterBlade[MastersRules.SCHOOLS][4];

    /** Only a just-observed practice exchange can enter WATCH this
     * way. No delayed replay for a late observer, a new match or a
     * departing pupil. CHANGED is common to both students and clients. */
    private static SparringView stop(SectMember m,LivingEntityRenderState state,float partial){
        var seen=LAST.get(m);
        if(seen==null)return null;
        long age=m.level().getGameTime()-m.changed();
        float elapsed=age+partial;
        long tick=m.changed()-seen.start();
        if(m.matchStart()!=0 || m.duty()!=SectDuty.WATCH || !m.isAlive() || m.hurtTime>0 ||
                !PracticeBreak.retains(age) || tick<1 || tick>seen.pass().duration() ||
                Math.abs(m.changed()-seen.tick())>3){
            LAST.remove(m);
            return null;
        }
        if(elapsed<0 || elapsed>=PracticeBreak.END)return null;
        boolean lead=m.seat()==seen.pass().leader();
        var last=seen.pass().sample(tick-1);
        var at=SectSparring.world(seen.mark(),seen.code(),last.x(lead),0,last.z(lead));
        var correction=at.subtract(state.x,state.y,state.z);
        if(correction.lengthSqr()>1.44){
            LAST.remove(m);
            return null;
        }
        var person=m.person();
        var form=DiscipleForm.of(person);
        float turn=Mth.rotLerp(PracticeBreak.settle(elapsed),SectSparring.bearing(seen.code()),state.bodyRot);
        String rig=m.rank()==person.rank?person.rig():m.rank().id();
        var exit=new Return("animation."+rig+".watch",(state.ageInTicks+m.seat()*15.3F)/20,elapsed);
        return new SparringView(seen.pass(),last,lead,correction.scale(1-PracticeBreak.plant(elapsed)),turn,
            person.height,m.school(),form.grade(m.strength()),0,seen.floor(),exit);
    }

    public static SparringView sample(SectMember m,LivingEntityRenderState state,float partial){
        var pass=m.sparring().observed(m);
        if(pass==null || m.duty()!=SectDuty.DRILL)return stop(m,state,partial);
        float t=m.level().getGameTime()-m.matchStart()-1+partial;
        if(t>pass.duration()+8)return null;
        boolean lead=m.seat()==pass.leader();
        var motion=pass.sample(t);
        var p=SectSparring.world(m.matchMark(),m.matchCode(),motion.x(lead),0,motion.z(lead));
        var delta=p.subtract(state.x,state.y,state.z);
        if(delta.lengthSqr()>2.5*2.5)return null;
        var form=DiscipleForm.of(m.person());
        long now=m.level().getGameTime();
        var floor=m.sparring().ground(m);
        var prior=LAST.get(m);
        if(prior==null || prior.tick()!=now || prior.pass()!=pass || prior.start()!=m.matchStart())
            LAST.put(m,new Seen(pass,m.matchCode(),m.matchStart(),now,m.matchMark(),floor));
        return new SparringView(pass,motion,lead,delta,SectSparring.bearing(m.matchCode()),m.person().height,
            m.school(),form.grade(m.strength()),form.progress(m.strength())*(m.power()+1)/(m.strength()+1),floor);
    }

    public void submit(BedrockGeoRig mesh,Identifier skin,PoseStack stack,SubmitNodeCollector collector,
                       LivingEntityRenderState v,int light,int overlay){
        var blade=SWORDS[school][grade];
        if(blade==null)SWORDS[school][grade]=blade=MasterBlade.bake(SwordMesh.practice(school,grade));
        var posed=FighterRig.pose(motion,lead,height,blade.mesh(),true,floor);
        var pose=returning==null?posed:PracticeBreak.check(posed,blade.mesh(),returning.elapsed());
        float blend=returning==null?0:PracticeBreak.settle(returning.elapsed());
        int alpha=returning==null?255:Math.round(255*(1-PracticeBreak.sheathe(returning.elapsed())));
        stack.pushPose();
        try{
            stack.translate(correction.x,correction.y,correction.z);
            RenderCompat.rotateDegrees(stack,Axis.YP,180-bearing);
            float unit=height/16;
            stack.scale(unit,unit,unit);
            blade.submit(stack,collector,pose.weapon(),0,alpha<<24|0xffffff,light,overlay);
            if(returning==null && v.distanceToCameraSq<32*32){
                blade.submit(stack,collector,pose.weapon(),1,(int)((.31F+.61F*power)*255)<<24|0xffffff,light,overlay);
                if(v.distanceToCameraSq<22*22 && MagicQuality.bladeTrails!=MagicQuality.Trails.OFF)
                    effects(stack,collector,blade,pose.weapon());
            }
            stack.translate(0,pose.lift()*(1-blend),0);
            var robe=new FencingCloth(lead?pass.leader():pass.leader()^1,pose.lift(),height,motion,lead,floor);
            BedrockGeoRig.Drape drape=(fitted,name,axis)->{
                var fold=robe.gather(fitted,name);
                if(fold==null)return;
                // The rig's rotation follows this callback. Scale
                // only along the hanging panel's own axes.
                RenderCompat.rotate(axis,fold.local());
                axis.scale(Mth.lerp(blend,fold.width(),1),Mth.lerp(blend,fold.length(),1),Mth.lerp(blend,fold.depth(),1));
                RenderCompat.rotate(axis,new org.joml.Quaternionf(fold.local()).conjugate());
            };
            collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),(root,buffer)->{
                if(blend>0)mesh.settleSchool(pose.joints(),returning.clip(),returning.seconds(),blend,
                    root,buffer,light,overlay,drape);
                else mesh.articulated(pose.joints(),"kit_steel",0,root,buffer,light,overlay,-1,drape);
            });
        }finally{stack.popPose();}
    }

    private Matrix4f at(float t,MasterBlade blade){
        var past=pass.sample(t);
        var grip=FighterRig.pose(past,lead,height,blade.mesh(),false,floor).weapon();
        return grip.translateLocal((past.x(lead)-motion.x(lead))/height,0,(past.z(lead)-motion.z(lead))/height);
    }

    private void effects(PoseStack stack,SubmitNodeCollector collector,MasterBlade blade,Matrix4f tip){
        var before=motion.from();
        var after=motion.to();
        float t=motion.time();
        if(lead){
            for(int age=0;age<=6;age++){
                var contact=pass.cue((int)t-age);
                if(contact==null || contact.cue()!=FencingPass.Cue.CROSS)continue;
                var at=FighterRig.crossing(contact.meet(),motion,true,height);
                MasterFlourish.cross(stack,collector,at,t-contact.tick(),school,power,contact.tick());
                break;
            }
        }
        boolean delivering=motion.initiator()==lead;
        boolean wind=after.cue()==FencingPass.Cue.CROSS || after.cue()==FencingPass.Cue.MISS && delivering;
        boolean tail=before.cue()==FencingPass.Cue.CROSS || before.cue()==FencingPass.Cue.MISS
            && pass.sample(before.tick()-1).initiator()==lead;
        if(!wind && !tail)return;
        float dt=wind?-motion.until():motion.since();
        if(dt< -5.5F || dt>2.65F)return;
        if(dt< -2 && t<motion.intentTime() && delivering && !MagicQuality.reducedFlash && MagicQuality.others!=MagicQuality.Level.MINIMAL
                && MagicQuality.bladeTrails!=MagicQuality.Trails.SUBTLE){
            float ghost=(dt+5.5F)*(-dt-2)*.073F;
            blade.intent(stack,collector,at(motion.intentTime(),blade),0x76b6c3,0xe6ffef,ghost,
                new Matrix4f(stack.last().pose()).invert().transformPosition(new Vector3f()));
        }
        int count=MagicQuality.others==MagicQuality.Level.MINIMAL?3:7;
        var previous=new ArrayList<Matrix4f>(count);
        float span=1.5F+power*1.2F;
        if(dt> -4)for(int i=count;i>0;i--)previous.add(at(t-span*i/count,blade));
        float load=dt<0?Math.max(0,(dt+5.5F)/5.5F)*.48F:0;
        // Misses get motion, never a contact flash.
        float hit=tail && before.meet()!=null?Math.max(0,1-dt/2.65F)*.34F:0;
        var trace=new MasterFlourish.Trace(load,dt,hit,List.copyOf(previous));
        MasterFlourish.practice(stack,collector,tip,school,blade.reach(),trace,t,power);
    }
}
