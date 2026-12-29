package dev.wildercord.aura.world;

import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Gather long silk at its existing join when the knees bend. A fighting
 * stance pulls the lower folds back behind the leading knee. A raised
 * carpet changes how much fabric can hang freely. Neither the weapon
 * motion nor the paired foot placements are altered to clear a train.
 */
public final class FencingCloth {
    private final int seat;
    private final float lift,ground,dip,yaw;

    // Shapes relative to the authored pivot, including the raised edge
    // on each cut, the long blue train and the left sleeve's inner cuff.
    record Panel(float span,float drop,float front,float back){}
    private static final Panel PLEAT=new Panel(13.73F,17.16F,5.86F,7.28F);
    private static final Panel APRON=new Panel(14.32F,12.32F,3.49F,5.16F);
    private static final Panel TABARD=new Panel(2.83F,12.46F,4.52F,0);
    private static final Panel TRAIN=new Panel(9.84F,22.01F,1.09F,4.43F);
    private static final Panel COAT=new Panel(7.11F,18.21F,1.02F,2.58F);
    private static final Panel SLEEVE=new Panel(9.97F,14.86F,2.2F,4.44F);
    private static final Panel LINING=new Panel(4.03F,11.51F,1.58F,4.77F);
    private static final Panel STREAM=new Panel(9.63F,13.13F,1,1.92F);
    private static final Panel KNOT=new Panel(.8F,6.90F,.71F,.68F);

    public FencingCloth(int seat,float lift,float scale,FencingPass.Motion pass,boolean lead,FencingGround floor){
        this.seat=seat;
        this.lift=lift;
        float top=0;
        if(floor!=FencingGround.FLAT){
            // The robe spreads just beyond one boot on each side.
            float x=pass.x(lead),z=pass.z(lead);
            for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
                float under=floor.height(x+i*8,z+j*8);
                if(Float.isFinite(under))top=Math.max(top,under/scale);
            }
        }
        ground=top;
        dip=Math.clamp((ground-lift)*.15F,0,1);
        yaw=FencingPass.Motion.mix(pass.start(lead).pose().turn(),pass.end(lead).pose().turn(),
            pass.twist(lead))*FighterRig.RAD;
    }

    public record Fold(Quaternionf local,float width,float length,float depth,float clearance){}

    public Fold gather(FencerFit.Pose pose,String part){
        var body=pose.angles().get("body");
        if(body==null || seat<12 || seat>15)return null;
        if(part.equals("hem")){
            float height=lift+14.18F+3.34F*body.transformUnitPositiveY(new Vector3f()).y;
            boolean longSkirt=seat==13;
            var panel=longSkirt?PLEAT:seat==12?APRON:TABARD;
            // Lift the front placket enough for both boots to show.
            return fold(pose,part,body,height,panel,.38F*yaw,-.085F-.29F*dip,0,
                longSkirt?1.56F+1.78F*dip:.58F+.83F*dip,1-.14F*dip,1-.23F*dip);
        }
        if(part.equals("cape") && seat!=12){
            float height=lift+14.18F+body.transform(new Vector3f(0,9.22F,2.27F)).y;
            return fold(pose,part,body,height,seat==13?TRAIN:COAT,.62F*yaw,-.186F-.42F*dip,0,
                1.49F+1.82F*dip,1,1);
        }
        if(seat!=13)return null;
        if(part.equals("belt_ribbon") || part.equals("silk_knot")){
            boolean knot=part.equals("silk_knot");
            var pivot=knot?new Vector3f(-.711F,-1.286F,-4.399F):new Vector3f(-2.342F,3.907F,-1.991F);
            float height=lift+14.18F+pivot.rotate(body).y;
            return fold(pose,part,body,height,knot?KNOT:STREAM,.64F*yaw,-.081F-.21F*dip,0,.69F,1,1);
        }
        boolean cuff=part.equals("linen_cuff_l");
        if(!cuff && !part.equals("hanging_1") && !part.equals("hanging_-1"))return null;
        int s=part.equals("hanging_1")?1:-1;
        String side=s>0?"right":"left";
        var upper=pose.angles().get("arm_"+side);
        if(upper==null)return null;
        var shoulder=new Vector3f(s*4.03F,9.26F,.12F);
        var shift=pose.shifts().get("arm_"+side);
        if(shift!=null)shoulder.add(shift);
        float height=lift+14.18F+shoulder.rotate(body).y;
        var parent=new Quaternionf(body).mul(upper);
        if(cuff){
            height+=parent.transform(new Vector3f(0,-5.03F,-.12F)).y;
            parent.mul(pose.angles().get("fore_left"));
            height+=parent.transform(new Vector3f(0,-3.149F,-.178F)).y;
        }else height+=parent.transform(new Vector3f(0,-2.513F,.528F)).y;
        return fold(pose,part,parent,height,cuff?LINING:SLEEVE,yaw*.29F,-.15F-.29F*dip,
            (.05F+.07F*dip)*s,1.25F+.8F*dip,1,1);
    }

    private Fold fold(FencerFit.Pose pose,String part,Quaternionf parent,float height,Panel panel,
                      float bearing,float pitch,float roll,float reserve,float width,float depth){
        var absolute=new Quaternionf().rotationYXZ(bearing,pitch,roll);
        float y=absolute.transformUnitPositiveY(new Vector3f()).y;
        float x=absolute.transformUnitPositiveX(new Vector3f()).y;
        float z=absolute.transformUnitPositiveZ(new Vector3f()).y;
        float rim=Math.abs(x)*panel.span*width+Math.max(z*panel.front,-z*panel.back)*depth;
        // In a three-point recovery the off hand comes right down to
        // the floor. Gather the cuff inward as well as upward. Leaving
        // the old spread can drive the low outer corner through a rug.
        float room=height-ground;
        float packed=rim+.135F*panel.drop*y;
        float gather=Math.clamp((room-.08F)/packed,.02F,1);
        width*=gather;
        depth*=gather;
        rim*=gather;
        float drop=(room-reserve-rim)/(panel.drop*y);
        float length=Math.clamp(drop,.13F*gather,1);
        var local=new Quaternionf(parent).conjugate().mul(absolute);
        pose.angles().put(part,local);
        return new Fold(local,width,length,depth,height-ground-rim-length*panel.drop*y);
    }
}
