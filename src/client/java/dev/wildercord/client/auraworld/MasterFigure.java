package dev.wildercord.client.auraworld;

import com.google.gson.JsonArray;
import java.io.IOException;
import org.jspecify.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Retarget a combat frame onto a school's anatomical landmarks. The
 * soles, facing, steel, its signed reach and its timing belong to the
 * combat simulation. The legs and arms meet these constraints from each
 * master's own hip sockets and shoulder span, including in the intent
 * and the departing silhouette. All coordinates are in model pixels.
 */
final class MasterFigure {
    private record Side(int side,int leg,int shin,int foot,int arm,int elbow,int hand,int coat) {
        static Side of(MasterRig rig,int side){
            String k=side<0?"_r":"_l";
            return new Side(side,rig.index("leg"+k),rig.index("shin"+k),rig.index("foot"+k),
                    rig.index("arm"+k),rig.index("forearm"+k),rig.index("hand"+k),rig.index("coat"+k));
        }
    }

    private final Side[] pair;
    final int right,left;
    private final int hip,torso,chest,head,hair,tails,sash,caseBone,pommel,sword;
    final float pelvis,shoulder,chin,span,socket,upper,lower,belt,caseX;
    private final float step,open;

    MasterFigure(MasterRig rig,JsonArray metrics) throws IOException {
        if(metrics.size()!=11)throw new IOException("Missing Swordmaster landmarks");
        pelvis=scale(metrics,0,12,19);
        shoulder=scale(metrics,1,pelvis+5,26);
        chin=scale(metrics,2,shoulder+.5F,29);
        span=scale(metrics,3,1.5F,5);
        socket=scale(metrics,4,.8F,3);
        upper=scale(metrics,5,3,6);
        lower=scale(metrics,6,3,7);
        belt=scale(metrics,7,pelvis,shoulder-2);
        caseX=scale(metrics,8,0,5);
        step=scale(metrics,9,-3,3);
        open=scale(metrics,10,-4,3);
        pair=new Side[]{Side.of(rig,-1),Side.of(rig,1)};
        right=pair[0].hand;
        left=pair[1].hand;
        hip=rig.index("hips");
        torso=rig.torso;
        chest=rig.index("chest");
        head=rig.head;
        sword=rig.sword;
        hair=rig.index("ponytail");
        tails=rig.index("band_tails");
        sash=rig.index("ribbons");
        caseBone=rig.index("scabbard");
        pommel=rig.sheathHilt;
    }

    private static float scale(JsonArray values,int index,float low,float high) throws IOException {
        float v=values.get(index).getAsFloat();
        if(!(v>=low && v<=high))throw new IOException("Invalid measurement "+index);
        return v;
    }

    /** Called exactly once on a fresh absolute frame, before render submission. */
    int fit(Matrix4f[] m) {
        return fit(m,null);
    }

    int fit(Matrix4f[] m, MasterWalk.@Nullable Step visit) {
        return fit(m,visit,null);
    }

    int fit(Matrix4f[] m, MasterWalk.@Nullable Step visit,@Nullable MasterDraw draw) {
        var h=m[hip];
        var spine=m[torso];
        var ribs=m[chest];
        boolean armed=Math.abs(m[sword].determinant3x3())>.001F;
        // Follow the hips when crouching. Keep the original travel of
        // the chest during breaths and anticipation.
        float shift=pelvis-12;
        var rise=h.transformDirection(0,shift,0,new Vector3f());
        h.setTranslation(h.getTranslation(new Vector3f()).add(rise));
        move(spine,rise);
        var chestRise=spine.transformDirection(0,-2,0,new Vector3f()).add(rise);
        move(ribs,chestRise);
        var neckRise=ribs.transformDirection(0,chin-pelvis-10,0,new Vector3f()).add(chestRise);
        move(m[head],neckRise);
        move(m[hair],neckRise);
        move(m[tails],neckRise);
        m[sash].setTranslation(h.transformPosition(0,belt-pelvis,-2.21F,new Vector3f()));
        // The suspension hangs from the back of the belt. Translate
        // the case and hilt together, keeping the inherited hip swing.
        var location=h.transformPosition(caseX+.49F,belt-pelvis-1.183F,2.19F,new Vector3f());
        location.add(m[caseBone].transformDirection(0,0,5.183F,new Vector3f()));
        move(m[pommel],new Vector3f(location).sub(m[caseBone].getTranslation(new Vector3f())));
        m[caseBone].setTranslation(location);
        if(draw!=null){
            var primary=ribs.transformPosition(-span,shoulder-pelvis-4,0,new Vector3f());
            var assist=ribs.transformPosition(span,shoulder-pelvis-4,0,new Vector3f());
            m[sword]=draw.present(m[caseBone],primary,assist,upper+lower-.05f);
            m[pommel].scale(0);
        }

        int grasp=0;
        for(var side:pair){
            var cap=h.transformPosition(side.side*socket,0,0,new Vector3f());
            var boot=m[side.foot];
            var ankle=boot.getTranslation(new Vector3f());
            if(draw!=null && visit!=null){
                draw.place(visit,boot,side.side,open,step);
                boot.getTranslation(ankle);
            }else if(!armed && visit!=null){
                visit.place(boot,side.side,open,step);
                boot.getTranslation(ankle);
            }else if(!armed){
                // A crossed stance can open into a stride without
                // carrying a standing foot offset into a moving step.
                var thigh=m[side.leg];
                float travel=thigh.m10()*h.m20()+thigh.m11()*h.m21()+thigh.m12()*h.m22();
                float quiet=Math.clamp(1-Math.abs(travel)*4,0,1);
                ankle.add(h.transformDirection(side.side*open*quiet,0,side.side*step*quiet,new Vector3f()));
                boot.setTranslation(ankle);
            }else if(ankle.y>=2 && ankle.y<=2.26F && boot.m11()>.999F){
                ankle.y=2;
                boot.setTranslation(ankle);
            }
            float reach=pelvis-2;
            reach=Math.clamp(ankle.distance(cap),reach*.96F,reach);
            bend(m[side.leg],m[side.shin],cap,ankle,.555F*reach,.445F*reach,
                    h.transformDirection(.25F*side.side,0,-1,new Vector3f()),true);
            m[side.coat].setTranslation(h.transformPosition(side.side*socket,.21F,1.41F,new Vector3f()));
            if(arm(m,side,armed,draw))grasp|=side.side<0?1:2;
        }
        return grasp;
    }

    private static void move(Matrix4f m,Vector3f delta){
        m.setTranslation(m.getTranslation(new Vector3f()).add(delta));
    }

    private boolean arm(Matrix4f[] m,Side side,boolean armed,@Nullable MasterDraw draw){
        var a=m[side.arm];
        var b=m[side.elbow];
        var hand=m[side.hand];
        var root=m[chest].transformPosition(span*side.side,shoulder-pelvis-4,0,new Vector3f());
        float reach=draw==null?0:draw.hand(side.side);
        if(!armed || draw!=null && draw.phase()<.96f){
            var old=new Vector3f(hand.m30(),hand.m31(),hand.m32());
            a.setTranslation(root);
            b.setTranslation(a.transformPosition(0,-upper,0,new Vector3f()));
            var wrist=b.transformPosition(0,1-lower,0,new Vector3f());
            if(draw!=null)wrist.lerp(old,MasterDraw.ease(draw.phase(),.22f,.96f));
            hand.setTranslation(wrist);
            if(!armed && reach==0 || draw!=null && draw.phase()<=.22f && reach==0)return false;
        }

        var grip=m[sword];
        var palm=hand.transformPosition(0,-1,0,new Vector3f());
        float handle=side.side<0?0:draw==null?4.47f:draw.wrap();
        var steel=grip.transformPosition(0,0,handle,new Vector3f());
        boolean held=draw==null?side.side<0 || palm.distanceSquared(steel)<.59F:reach>=.91f;
        if(draw!=null)palm.lerp(steel,reach);
        else if(held)palm.set(steel);
        // Protraction gives a little extra reach over an extended
        // shoulder without translating the fixed blade at the other end.
        float extension=palm.distance(root)-upper-lower;
        if(extension>0)root.fma(Math.min(.55F,extension),new Vector3f(palm).sub(root).normalize());
        var pole=m[chest].transformDirection(.74F*side.side,-1,.84F,new Vector3f());
        bend(a,b,root,palm,upper,lower,pole,false);

        if(held){
            // The shaft passes through both curled hands. Roll around
            // it so the back of each hand leads to its own elbow.
            var elbow=b.getTranslation(new Vector3f()).sub(palm);
            var turn=grip.getNormalizedRotation(new Quaternionf());
            new Quaternionf(turn).conjugate().transform(elbow);
            float roll=(float)Math.atan2(-elbow.x,elbow.y);
            hand.translationRotate(palm,turn.rotateZ(roll)).translate(0,1,0);
        }else{
            hand.translationRotate(palm,b.getNormalizedRotation(new Quaternionf())).translate(0,1,0);
        }
        return held;
    }

    /** Solve two links in world space. The incoming rotations carry
     * the elbow or knee's twist. Correct only the direction of each
     * link, which preserves embroidery orientation through a lunge. */
    private static void bend(Matrix4f a,Matrix4f b,Vector3f start,Vector3f end,
                             float proximal,float distal,Vector3f pole,boolean knee){
        var axis=new Vector3f(end).sub(start);
        float d=axis.length();
        if(d<.0001F){axis.set(0,-1,0);d=.0001F;}
        else axis.div(d);
        float extension=Math.max(1,(d+.001F)/(proximal+distal));
        float first=proximal*extension,second=distal*extension;
        float along=(first*first-second*second+d*d)/(2*d);
        along=Math.clamp(along,-first,first);
        // Follow the original elbow side through high and low guards.
        if(!knee){
            var hint=b.getTranslation(new Vector3f()).sub(start);
            hint.fma(-axis.dot(hint),axis);
            if(hint.lengthSquared()>.25F)pole.add(hint);
        }
        pole.fma(-pole.dot(axis),axis);
        if(pole.lengthSquared()<.0001F)pole.set(0,0,1).cross(axis);
        if(pole.lengthSquared()<.0001F)pole.set(1,0,0);
        var joint=pole.normalize((float)Math.sqrt(Math.max(0,first*first-along*along)))
                .fma(along,axis).add(start);
        aim(a,start,joint,proximal);
        aim(b,joint,end,distal);
    }

    private static void aim(Matrix4f link,Vector3f p,Vector3f q,float length){
        var axis=link.transformDirection(0,-1,0,new Vector3f());
        var goal=new Vector3f(q).sub(p);
        float stretch=goal.length()/length;
        if(stretch<.0001F){link.setTranslation(p);return;}
        var swing=new Quaternionf().rotationTo(axis,goal).mul(link.getNormalizedRotation(new Quaternionf()));
        link.translationRotate(p,swing).scale(1,stretch,1);
    }
}
