package dev.wildercord.aura.world;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.aura.world.GuardPose.*;

/** The defender reads the loaded shoulder, takes a step off line and
 * lets the edge go by. The sword is committed to the old position.
 * This changes neither the score nor the clock of the next contact. */
final class SlipLine {
    private SlipLine(){}
    static final GuardPose OUTSIDE=SLIP.body(14,-17,-23,-2.9F,1.2F,0).free(1,-4,-3);
    static final GuardPose INSIDE=SLIP.body(11,24,27,-3.4F,-1.2F,0).lead(1,-4,1,100,32,63);
    static final GuardPose UNDER=DUCK.body(-42,5,-16,-4.7F,.9F,0).lead(3,-4,1,103,9,74);
    static final GuardPose PASS=FOLLOW.body(-13,51,-5,-2.3F,2,0).lead(-6,-1,-2,-101,108,61);
    static final GuardPose EMPTY=LEFT.body(7,31,-22,-2.1F,2,0).lead(1,2,-2,93,58,77);
    static final GuardPose SWEEP=SWING.lead(-3,-1,-7,-1,12,72);
    static final GuardPose LATE=LUNGE.lead(-1,-1,-8,-14,2,27);
    static final GuardPose RETURN=DOWN.lead(-3,-3,-6,12,-15,11);
    static final GuardPose FEINT=SWING.lead(1,1,-5,44,40,71);
    static final GuardPose LOADED=WIDE.body(-3,-51,-13,-2,-2,0);
    static final GuardPose WATCH=SLIP.body(3,-14,-4,-1.2F,2,0).lead(2,-4,-3,83,32,55);
    static final GuardPose LEFT_POINT=COIL.body(-12,-13,11,-2.4F,2,0).lead(0,-1,3,-29,-3,61);
    static final GuardPose READY_POINT=COIL.body(-12,-13,11,-2.4F,2,0);
    static final GuardPose OPEN_GUARD=OPEN.body(15,-34,14,-1.8F,-2,0);

    static boolean evade(GuardPose guard){
        return guard==OUTSIDE || guard==INSIDE || guard==UNDER || guard==EMPTY;
    }

    static float step(FencingPass.Motion m,boolean lead,float u){
        float read=m.control(lead);
        float ahead=lead==m.initiator()?-.2F+.14F*read:.35F+.36F*read;
        return u+ahead*u*(1-u);
    }

    /** A hasty recovery can run the hips past a stationary boot before
     * the other sole lands. At the weight transfer use the same root
     * curve as the pass. Prefer a normal lead when both legs can reach. */
    static float firstFoot(FencingPass.Motion m,GuardPose a,GuardPose b,float dx,float dz,float preferred){
        if(!m.paired())return preferred;
        if(m.to().lead().pose()==FEINT && a.raised()>0)return Math.signum(a.step());
        if(m.from().cue()!=FencingPass.Cue.MISS)return preferred;
        if(b.raised()>0)return -Math.signum(b.step());
        float at=m.transfer();
        int s=preferred>0?1:-1;
        float normal=reach(a,b,dx,dz,s,at);
        if(normal>10.065F*10.065F-19 && reach(a,b,dx,dz,-s,at)<normal)return -s;
        return preferred;
    }

    /** Start bending before both soles take weight. Otherwise the
     * straight-leg limit drops the shoulders in a single frame. */
    static float load(FencingPass.Motion m,boolean lead,GuardPose a,GuardPose b,float scale){
        if(!m.paired() || !m.slipping() && m.from().cue()!=FencingPass.Cue.MISS)return 0;
        float dx=(m.end(lead).x()-m.start(lead).x())/scale;
        float dz=(m.end(lead).z()-m.start(lead).z())/scale;
        float at=m.transfer(),u=m.stride(lead);
        int first=FighterRig.first(m,a,b,dx,dz)>0?1:-1;
        float length=reach(a,b,dx,dz,first,at);
        float neutral=FencingPass.Motion.mix(a.lift(),b.lift(),at);
        float load=FighterRig.hip(1.62F,length)-neutral;
        return Math.min(0,load)*4*u*(1-u);
    }

    private static float reach(GuardPose a,GuardPose b,float dx,float dz,int s,float at){
        float x=FighterRig.span(a.lift())-2.07F+s*dx*at;
        float z=a.step()-s*dz*at;
        float u=FighterRig.span(b.lift())-2.07F+s*dx*(1-at);
        float v=b.step()-s*dz*(1-at);
        return Math.max(x*x+z*z,u*u+v*v);
    }

    static float release(FencingPass.Motion m){
        boolean lead=m.initiator();
        var cut=m.end(lead).pose();
        float late=cut==LUNGE || cut==LATE?.81F:cut==PASS?.665F:.72F;
        return late-.042F*m.control(lead);
    }

    /** Withdraw the hand on a spent beat before turning the point.
     * Sweeping it back at full extension catches the escaping partner. */
    static float tuck(FencingPass.Motion m,GuardPose a,GuardPose b,float t){
        if(!m.paired())return 0;
        float room=a==RETURN?7:m.from().meet()==null?0:b==LEFT_POINT?6:b==WATCH?3:0;
        return room*4*t*(1-t);
    }

    static float withdraw(FencingPass.Motion m,GuardPose a,GuardPose b,float u){
        if(!m.paired())return u;
        if(a==RETURN && m.from().cue()==FencingPass.Cue.MISS)return u*u;
        if(m.from().meet()!=null && (b==LOADED || b==WATCH || b==LEFT_POINT || b==OPEN_GUARD))
            return u*u*u;
        return u;
    }

    static Quaternionf cut(FencingPass.Motion m,boolean lead,float height,Vector3f palm,
                           SwordMesh blade,Quaternionf from,Quaternionf to){
        var old=m.start(!lead);
        var cut=m.end(lead).pose();
        // Pick a shoulder from the attacker's guard before either pupil steps.
        float side=m.start(lead).pose()==LEFT_POINT?-1:1;
        float y=cut==PASS?26F:cut==SWEEP?19:cut==DOWN?14:cut==RETURN?18:16;
        float edge=cut==PASS || cut==SWEEP?77:cut.edge();
        float sign=lead?1:-1;
        var target=new FencingPass.Anchor(sign*((cut==DOWN?-.75F:side*2.5F)-old.x()),y,-sign*old.z());
        var across=FighterRig.aim(target,m,lead,height,palm,blade,edge);
        float hit=release(m);
        float u=m.since()/(m.to().tick()-m.from().tick());
        if(u<hit){
            float r=u/hit;
            return from.slerp(across,r*r*(1.52F-.52F*r));
        }
        float r=(u-hit)/(1-hit);
        return across.slerp(to,r*(1.48F-.48F*r));
    }
}
