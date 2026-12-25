package dev.wildercord.aura.world;

import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Steel follows the actual planted hips, shoulder turn and vault. No
 * dependency on a client's idle phase or frame-rate-dependent smoothing. */
public record CutStep(float across,float height,float push,float vault,float yaw,
                      Vector3f right,Vector3f left,float rightKnee,float leftKnee) {
    private record Step(float width,float lead,float sit,float load,float reach,float right,float left,float turn) {}

    private static Step step(SchoolStroke.Action cut) {
        // Width, lead, knee compression, lateral load, forward drive,
        // right and left knee lift, opening of the hips in degrees.
        return switch(cut.gesture()) {
            case STOKE ->      new Step(4.1F, 3.2F, 1.34F,-1.12F,1.26F,1.13F,0,-17);
            case FIREBRAND ->  new Step(4.3F,-4.4F, 1.73F,  .65F,2.08F,0,2.38F,14);
            case PINWHEEL ->   new Step(3.3F, 3.1F,  .43F,-1.48F,1.47F,0,3.24F,-37);
            case KITE ->       new Step(3.2F,-4.3F,  .21F, 1.45F,2.34F,4.68F,1.12F,42);
            case PILE_DRIVER ->new Step(5.9F,  .9F, 2.32F,  .12F, .57F,0,0,0);
            case BUTTRESS ->   new Step(5.2F,-2.5F, 1.82F, 1.47F,1.84F,0,.81F,24);
            case NEEDLE ->     new Step(2.6F, 6.2F,  .41F, -.62F,2.05F,.69F,0,-38);
            case SHATTER ->    new Step(3.7F,-3.1F,  .75F,  .58F,1.04F,0,1.14F,11);
            case QUICKDRAW ->  new Step(3.6F,-5.4F, 2.11F,-1.27F,1.83F,.42F,0,45);
            case ROD ->        new Step(3.7F, 3.6F,  .71F, -.74F,1.21F,2.44F,0,-14);
            case SOW ->        new Step(4.2F,-3.5F, 1.04F, 1.36F,1.57F,0,1.7F,20);
            case BLOOM ->      new Step(4.8F, 1.7F, 1.96F, -.57F, .43F,1.56F,0,-8);
            case UNRAVEL ->    new Step(4.1F,-1.8F,  .56F, 1.53F, .58F,2.51F,0,48);
            case WRAITH ->     new Step(3.6F, 5.3F, 2.08F,-1.77F,2.47F,.16F,0,-38);
            case ZENITH ->     new Step(2.7F,-3.1F,  .32F, 1.19F, .25F,3.29F,0,12);
            case COMET ->      new Step(3.7F, 4.7F,  .96F, -.82F,2.12F,1.56F,3.78F,-29);
            case WIND ->       new Step(2.8F,-1.2F,  .12F,  .67F, .78F,0,1.76F,37);
            case UNWIND ->     new Step(2.8F, 1.2F,  .12F, -.67F, .78F,1.76F,0,-37);
            case FANG ->       new Step(4.4F, 5.4F, 1.73F,-1.28F,2.42F,1.61F,0,-26);
            case SCISSORS ->   new Step(4.2F,-4.5F, 1.58F, 1.36F,2.33F,0,1.77F,28);
            case REEL ->       new Step(4.5F,-3.3F, 1.16F, 1.41F,-1.56F,1.12F,0,18);
            case BREAKER ->    new Step(4.7F, 3.7F, 1.36F,-1.33F,1.94F,2.11F,0,-31);
            case RAM ->        new Step(4.7F,-4.3F, 1.71F,  .61F,2.54F,0,1.43F,17);
            case HAMMER ->     new Step(5.5F, 2.1F, 1.97F, -.43F, .81F,1.94F,0,-15);
            case SANDSKATE ->  new Step(4.4F, 5.3F, 2.34F,-1.89F,1.54F,.35F,0,-46);
            case MIRAGE ->     new Step(2.7F,-4.1F,  .65F, 1.69F,-.89F,2.33F,0,34);
            case CHIME ->      new Step(3.3F, 3.2F,  .65F, -.58F, .76F,.88F,0,-10);
            case RESONATE ->   new Step(4.7F,-1.6F,  .51F,  .85F,-.35F,0,1.44F,31);
            case SALUTE ->     new Step(2.5F, 2.4F,  .58F, -.25F, .44F,2.88F,0,0);
            case DAYBREAK ->   new Step(3.2F,-3.3F,  .66F,  .44F,1.17F,0,1.49F,24);
            case STING ->      new Step(3.2F, 6.3F, 1.86F,-1.46F,2.13F,.1F,0,-38);
            case COIL ->       new Step(4.7F,-4.8F, 2.35F, 1.91F,1.33F,0,.52F,51);
        };
    }

    public static CutStep of(SchoolStroke.Action cut) {
        var s=step(cut);
        float sign=cut.reverse()?-1:1;
        float wind=1-cut.drive();
        float follow=Mth.clamp(cut.relative()*.36F,0,1);
        float drive=cut.drive()*(1-.26F*follow);
        float across=sign*s.load*(1-1.7F*drive);
        float push=s.reach*(-.37F*wind+drive);
        float lead=s.lead*sign*(.81F+.19F*cut.drive());
        float yaw=sign*s.turn*Mth.DEG_TO_RAD*(wind-.47F*drive);
        float y=11.62F-s.sit*(1+.18F*cut.force())-.5F*cut.travel();
        float vault=cut.travel()*switch(cut.gesture()) {
            case KITE -> 8.24F;
            case COMET -> 5.38F;
            case BLOOM, ZENITH, SALUTE -> 2.52F;
            case WRAITH, MIRAGE -> 1.2F;
            default -> 0;
        };
        if(cut.hands().plane()==dev.wildercord.combat.StrikeField.Height.HIGH)
            vault+=cut.hands().planeWeight()*2.6F;
        // Each ankle is a fixed support during a heavy press. Work back
        // from the shorter available leg length to the height of the belt.
        Vector3f a=foot(s.width,lead,across,push,-1,yaw);
        Vector3f b=foot(s.width,lead,across,push,1,yaw);
        float span=Math.max(a.lengthSquared(),b.lengthSquared());
        y=Math.min(y,2.25F+Mth.sqrt(Math.max(11,99.84F-span)));
        return new CutStep(across,y,push,vault,yaw,a,b,
                (cut.reverse()?s.left:s.right)*cut.travel(),(cut.reverse()?s.right:s.left)*cut.travel());
    }

    public Matrix4f chest(MasterAnimationRules.Pose pose) {
        var trunk=pose.body();
        var hips=new Quaternionf().rotateY(yaw).rotateY(pose.rootYaw());
        var torso=new Quaternionf().rotateY(-yaw*.76F).rotateZ(trunk.z()).rotateY(trunk.y()).rotateX(-trunk.x());
        return new Matrix4f().translation(across,height+vault,-push).rotate(hips).rotate(torso).translate(0,6,0);
    }

    private static Vector3f foot(float width,float lead,float x,float z,int side,float yaw) {
        return new Vector3f(width*side-x,0,lead*side+z).rotateY(-yaw).sub(side*2,0,0);
    }
}
