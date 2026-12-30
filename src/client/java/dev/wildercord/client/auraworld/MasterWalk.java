package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MasterApproach;
import dev.wildercord.aura.world.SwordMaster;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** One set of footprints per visible visitor. Use the distance the server
 * actually moved the master, including stops. Only sheathed introductions
 * own this gait. A committed attack still owns both feet and the sword. */
final class MasterWalk {
    private static final float RAD=(float)Math.PI/180;
    private static final double TURN=Math.PI*2;
    private static final double CONTACT=.521;

    interface Ground {
        double surface(double x,double y,double z);
    }

    record Foot(float x,float y,float z,float turn,float pitch,boolean planted) {}
    record Step(String school,MasterApproach way,float travel,float cycle,float greeting,
                Foot right,Foot left) {
        void place(Matrix4f ankle,int side,float open,float lead){
            Foot target=side<0?right:left;
            var rest=MasterCourtesy.ease(school);
            float spread=rest.spread()*RAD;
            var normal=new Vector3f(side*(2+10*(float)Math.sin(spread)+open),2,side*lead)
                    .rotateY(rest.open()*RAD);
            float restYaw=rest.open()*RAD-side*(.087f+spread*.73f);
            float w=travel;
            ankle.identity().translate(normal.x+(target.x-normal.x)*w,2+(target.y-2)*w,
                    normal.z+(target.z-normal.z)*w)
                .rotateY(restYaw+(target.turn-restYaw)*w).rotateX(w*target.pitch);
        }
    }

    private static final class Sole {
        private boolean down,anchored;
        private double x,y,z,face,biasX,biasZ,lap;

        Foot at(MasterApproach way,int side,double phase,double bodyX,double bodyY,double bodyZ,
                double co,double si,int hand,double unit,double dx,double dz,float weight,Ground ground){
            double cycle=Math.floor(phase),beat=phase-cycle;
            double swing=Math.clamp((beat-CONTACT)/(1-CONTACT),0,1);
            double pass=Math.sin(Math.PI*swing);
            // A grounded boot covers exactly the inverse of the body's
            // displacement. The cubic return has the same end velocity.
            double reach=(CONTACT*.5-beat+ease(swing))*length(way);
            double out=side*(way.tread()+.31*pass);
            double wx=bodyX+unit*(dx*reach+hand*out*co);
            double wz=bodyZ+unit*(dz*reach+hand*out*si);
            boolean plant=beat<=CONTACT && weight>=.99999f;
            if(plant && (!down || cycle!=lap)){
                x=wx;z=wz;
                face=Math.atan2(si,co);
                lap=cycle;
                anchored=true;
                double surface=ground.surface(wx,bodyY,wz);
                y=Math.abs(surface-bodyY)<=.6?surface:bodyY;
            }
            down=plant;
            double rise=way.lift()*pass*pass;
            float turn=-side*(.055f+way.tread()*.041f);
            if(anchored && lap==cycle){
                // Turn the hips over the sole. Even Hollow's sidestep
                // must wait for toe-off before moving this footprint.
                double spare=1-ease(swing);
                double delta=face-Math.atan2(si,co);
                turn+=hand*Math.IEEEremainder(delta,TURN)*spare;
                if(beat<=CONTACT){
                    biasX=x-wx;
                    biasZ=z-wz;
                }
                wx+=biasX*spare;
                wz+=biasZ*spare;
                rise+=Math.clamp((y-bodyY)/unit,-5.5,5.5)*spare;
            }
            double ax=(wx-bodyX)/unit,az=(wz-bodyZ)/unit;
            return new Foot((float)(hand*(co*ax+si*az)),(float)(2+rise),
                    (float)(si*ax-co*az),turn,
                    (float)(-way.roll()*RAD*pass*Math.sin(swing*TURN)),plant);
        }
    }

    private static float length(MasterApproach way){return way.stride()*1.433f;}
    private static double ease(double w){
        w=Math.clamp(w,0,1);
        return w*w*(3-2*w);
    }

    private final Sole right=new Sole(),left=new Sole();
    private double x,y,z,last=Double.NaN,lastMove,arrival,covered,dx,dz;
    private float weight;
    private Step prior;

    void leave(){
        last=Double.NaN;
        prior=null;
        right.down=left.down=right.anchored=left.anchored=false;
    }

    Step sample(String school,double now,double px,double py,double pz,float yaw,float scale,
                boolean leftHanded,Ground ground){
        double dt=now-last;
        boolean same=prior!=null && prior.school.equals(school);
        if(same && dt==0 && px==x && py==y && pz==z)return prior;
        var way=same?prior.way:MasterApproach.of(school);
        double unit=Math.max(.1,scale)/16;
        double co=Math.cos(yaw*RAD),si=Math.sin(yaw*RAD);
        double distance=Math.hypot(px-x,pz-z);
        if(!same || !Double.isFinite(dt) || dt<=0 || dt>5 || distance>1.75 || Math.abs(py-y)>1.2){
            leave();
            // First planted foot varies by school. Teleports cannot
            // stretch the old footprint across the new location.
            covered=way.side()<0?.5:0;
            weight=0;
            dx=-si;dz=co;
            lastMove=now;
            arrival=now;
        }else{
            if(distance>1.e-5){
                dx=(px-x)/distance;dz=(pz-z)/distance;
                lastMove=now;
                covered+=distance/(unit*length(way));
                // A visit has a definite stop. The hand response follows
                // the landing instead of waving while crossing the yard.
                arrival=now;
            }
            float ramp=(float)(dt*.243);
            weight=Math.clamp(weight+(now-lastMove<.61 && (distance>1.e-5 || weight>0)?ramp:-ramp),0f,1f);
        }
        x=px;y=py;z=pz;last=now;
        float w=(float)ease(weight);
        double beat=covered-Math.floor(covered);
        int hand=leftHanded?-1:1;
        Foot a=right.at(way,-1,covered,px,py,pz,co,si,hand,unit,dx,dz,w,ground);
        Foot b=left.at(way,1,covered+.5,px,py,pz,co,si,hand,unit,dx,dz,w,ground);
        double ago=now-arrival;
        float signal=(float)(ease((ago-14)/10)*(1-ease((ago-31)/17)));
        prior=new Step(school,way,w,(float)beat,signal,a,b);
        return prior;
    }

    Step sample(SwordMaster actor,AuraFighterRenderState state,double now,boolean mirrored){
        return sample(state.method,now,state.x,state.y,state.z,state.bodyRot,state.scale,mirrored,(x,y,z)->{
            if(!actor.onGround())return y;
            var hit=actor.level().clip(new ClipContext(new Vec3(x,y+.63,z),new Vec3(x,y-.68,z),
                    ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,actor));
            return hit.getType()==HitResult.Type.BLOCK?hit.getLocation().y:y;
        });
    }

    private static void turn(MasterRig.Pose pose,int bone,float pitch,float yaw,float roll){
        if(pitch==0 && yaw==0 && roll==0)return;
        pose.preRotate(bone,new Quaternionf().rotationYXZ(yaw*RAD,pitch*RAD,roll*RAD));
    }

    static void perform(MasterRig rig,MasterRig.Pose pose,Step step,float age){
        String school=step.school;
        MasterCourtesy.rest(rig,pose,school);
        var rest=MasterCourtesy.ease(school);
        int hips=rig.index("hips"),chest=rig.index("chest");
        int a=rig.index("arm_r"),b=rig.index("arm_l");
        int r=rig.index("forearm_r"),l=rig.index("forearm_l");
        int palm=rig.index("hand_r"),other=rig.index("hand_l");
        float w=step.travel,g=step.greeting;
        double clock=step.cycle*TURN;
        float pass=(float)Math.sin(clock)*w;
        float reach=(float)Math.cos(clock)*w;
        float stride=step.way.stride();
        float wave=(float)Math.sin(age*TURN/(67+stride*1.57f)+step.way.side())*(1-w);
        float drop=(float)(.34+.082*stride*Math.pow(Math.cos(clock),2))*w;
        float wind=(float)Math.cos(clock-.46)*w;
        float sweep=(float)Math.cos(clock+.32)*w;
        pose.p[3*hips+1]-=drop;
        pose.p[3*hips]-=pass*.271f;
        // Reduce the bladed stance towards the direction of travel.
        // The opposing shoulder and the belt pass at different times.
        turn(pose,hips,0,-rest.open()*.825f*w+5*reach,pass*1.85f);
        turn(pose,rig.torso,-3*w,-7*wind,-pass*2.5f);
        turn(pose,chest,0,-3*reach,0);
        turn(pose,rig.head,1.3f*w,rest.open()*(school.equals("ember")?.31f:.79f)*w+4*wind,0);
        turn(pose,rig.index("coat_r"),-pass*5,1.4f*reach,0);
        turn(pose,rig.index("coat_l"),pass*5,-1.4f*reach,0);
        turn(pose,rig.index("ribbons"),4*w+1.6f*pass,0,-4*wind);
        switch(school){
            case "ember" -> {
                // Roll the uncovered shoulder, then beckon once.
                turn(pose,a,-24*wind+11*g,6*g,-5*pass-12*g);
                turn(pose,b,9*reach,-3*pass,0);
                turn(pose,r,11*w+48*g,-13*g,8*g);
                turn(pose,palm,-17*g,47*g+3*wave,-18*g);
                turn(pose,rig.head,-5*g,-2*wave,4*g);
            }
            case "gale" -> {
                // Let the feathered cuff slip astern while the bare
                // hand rises into the wind and turns edge-on.
                turn(pose,rig.torso,-5*w,3*reach,-3*pass);
                turn(pose,a,-13*wind-9*w,-4*w,-6*w);
                turn(pose,r,7*sweep,-6*g,4*wave);
                turn(pose,b,16*sweep+12*g,0,17*g);
                turn(pose,l,41*g+4*wave,-9*g,-8*g);
                turn(pose,other,9*g,41*g,21*g);
            }
            case "stone" -> {
                // Short, loaded steps. The shoulders come to rest
                // before the little nod behind the iron mask.
                turn(pose,a,-8*reach,0,-4*w);turn(pose,b,7*reach,0,3*w);
                turn(pose,chest,-3*w,4*wind,2*pass);
                turn(pose,rig.head,-11*g+wave,2*pass,0);
                turn(pose,r,13*g,0,8*g);turn(pose,l,13*g,0,-8*g);
            }
            case "rime" -> {
                turn(pose,rig.head,4*w,-8*g,-3*g);
                turn(pose,a,-8*sweep,4*pass,-2*wave);
                turn(pose,b,11*wind,-7*g,3*pass);
                turn(pose,r,8*w+81*g,-24*g,23*g);
                turn(pose,palm,18*g,24*g,-12*g);
                turn(pose,chest,2*pass,6*g,0);
            }
            case "thunder" -> {
                turn(pose,rig.torso,-7*w,-2*reach,0);
                turn(pose,a,-24*sweep,0,-4*w);turn(pose,b,21*sweep,0,2*pass);
                turn(pose,r,27*w+57*g,-17*g,6*g);
                turn(pose,l,23*w+12*g,4*g,-21*g);
                turn(pose,rig.head,6*g,3*wave,4*pass);
            }
            case "verdant" -> {
                // Keep the open palms level while the trailing silk moves.
                turn(pose,a,-9*wind+6*g,4*wave,-19*g);
                turn(pose,b,7*wind+3*g,3*pass,17*g);
                turn(pose,r,5*sweep-16*w-7*g,0,0);
                turn(pose,l,-6*sweep-14*w+6*g,0,0);
                turn(pose,palm,13*g,-11*g,0);
                turn(pose,rig.head,-6*g,0,7*g);
            }
            case "hollow" -> {
                // The wrists lead. The hood follows the last footfall.
                turn(pose,a,-5*reach-3*w,9*g,-7*wave);
                turn(pose,b,5*reach-3*w,-7*g,6*wave);
                turn(pose,r,31*g,7*w,-12*g);turn(pose,l,28*g,-7*w,11*g);
                turn(pose,palm,17*g,0,0);turn(pose,other,21*g,0,0);
                turn(pose,rig.head,-5*w,7*g,14*g);
                pose.p[3*hips+1]+=drop*.63f;
            }
            case "starlit" -> {
                turn(pose,a,-14*wind,0,-3*w);
                turn(pose,b,7*sweep,0,8*g);
                turn(pose,l,-28*w-10*g,8*wave,4*g);
                turn(pose,other,11*g,18*g+7*wave,-14*g);
                turn(pose,rig.head,7*g,-12*g,-3*wave);
            }
            case "hourglass" -> {
                // Measure a beat at the wrist opposite the wheel.
                turn(pose,a,-6*reach+16*g,4*pass,8*g);
                turn(pose,b,14*wind+12*g,-9*g,-12*g);
                turn(pose,l,49*g,27*g,-11*g);turn(pose,r,43*g,-21*g,14*g);
                turn(pose,rig.head,-15*g,-7*g,3*wave);
            }
            case "crimson" -> {
                turn(pose,a,-25*wind-4*g,-9*sweep,-17*g);
                turn(pose,palm,12*pass,19*g,21*g);
                turn(pose,b,6*reach,-3*g,0);turn(pose,l,25*w+3*wave,0,-9*w);
                turn(pose,chest,0,13*g,4*pass);
                turn(pose,rig.head,5*g,-9*g,2*g);
            }
            case "tide" -> {
                turn(pose,rig.torso,2*pass,5*pass,-5*wind);
                turn(pose,a,-21*wind+17*g,6*g,-11*g);
                turn(pose,r,12*w+29*g,4*wave,0);
                turn(pose,b,12*sweep,0,6*pass);
                turn(pose,palm,0,33*g,-18*g);
                turn(pose,rig.head,-6*g,0,-5*g);
            }
            case "iron" -> {
                turn(pose,a,-4*sweep,0,-8*w);
                turn(pose,b,16*wind,4*g,0);
                turn(pose,l,76*g+6*w,28*g,-19*g);
                turn(pose,other,-8*g,-12*g,-15*g);
                turn(pose,rig.head,-7*g,6*reach,0);
            }
            case "dune" -> {
                turn(pose,a,-8*wind+11*g,0,-4*w);
                turn(pose,b,17*reach,0,3*pass);
                turn(pose,l,12*w+2*wave,0,-6*g);
                turn(pose,r,112*g,-19*g,23*g);
                turn(pose,palm,13*g,12*g,-11*g);
                turn(pose,rig.head,-9*g,-5*g,0);
            }
            case "echo" -> {
                turn(pose,rig.torso,1.8f*pass,3*wind,-5*sweep);
                turn(pose,a,-19*sweep,0,-11*g-3*wave);
                turn(pose,b,20*wind,0,16*g+3*wave);
                turn(pose,r,13*w+22*g,0,-7*g);
                turn(pose,l,9*w+31*g,6*g,8*g);
                turn(pose,other,-8*g,32*g,-19*g);
                turn(pose,rig.head,-4*g,-6*g,9*g);
            }
            case "dawn" -> {
                // Let the long pleated train billow behind the heels.
                // A leading knee needs the deepest fold at heel strike.
                float pleat=-(12*w+6*Math.abs(reach));
                turn(pose,rig.index("coat_r"),pleat-2*reach,0,0);
                turn(pose,rig.index("coat_l"),pleat+2*reach,0,0);
                turn(pose,a,-9*wind,0,-12*g);
                turn(pose,b,9*wind,0,12*g);
                turn(pose,r,-24*w+13*g,0,7*g);
                turn(pose,l,-24*w+13*g,0,-7*g);
                turn(pose,chest,-5*g,3*pass,0);
                turn(pose,rig.head,-7*g,0,0);
            }
            case "venom" -> {
                turn(pose,a,-5*reach-7*w,14*g,-4*g);
                turn(pose,r,23*w+63*g,-22*g,13*g);
                turn(pose,palm,22*g,27*g,-27*g);
                turn(pose,b,9*sweep,-5*pass,6*wave);
                turn(pose,rig.head,-3*w,-11*g,11*g);
                turn(pose,chest,0,8*g,-4*wind);
            }
            default -> throw new IllegalArgumentException(school);
        }
    }
}
