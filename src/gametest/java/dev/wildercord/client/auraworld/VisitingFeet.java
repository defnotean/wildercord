package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.SwordMaster;
import net.minecraft.client.Minecraft;
import org.joml.Vector3f;

/** Measure a foot on the same interpolated frame used for the film.
 * Do not substitute the server's route or its requested speed. */
public final class VisitingFeet {
    private final Vector3f[] down=new Vector3f[2],toes=new Vector3f[2];
    private final Vector3f sole=new Vector3f();
    private int walking,greeting,planted,drawn,rests,held;
    private float slide,twist;
    private double last=-1;

    public void see(Minecraft mc,int id,String school){
        if(!(mc.level.getEntity(id) instanceof SwordMaster master))return;
        Object renderer=mc.getEntityRenderDispatcher().getRenderer(master);
        if(!(renderer instanceof MasterRenderer actual))throw new AssertionError("missing renderer");
        var view=actual.createRenderState();
        actual.extractRenderState(master,view,1);
        var frame=view.getData(MasterMotion.RIG);
        if(frame==null || !view.method.equals(school))throw new AssertionError(school+" frame "+view.method);
        var step=frame.visit();
        var rig=MasterRig.get();
        var at=rig.matrices(frame.pose());
        if(step==null){
            if(Math.abs(at[rig.sword].determinant3x3())>.5f)drawn++;
            return;
        }
        var draw=frame.draw();
        if(draw==null)throw new AssertionError("missing arrival");
        var clothes=MasterDress.of(rig,school);
        clothes.dress(at,clothes.figure,step,draw);
        if(draw.blade().lowest(at[rig.sword])<-.01f ||
                Math.abs(at[rig.sword].determinant3x3()-1)>.001 ||
                Math.abs(at[rig.sheathHilt].determinant3x3())>.001)
            throw new AssertionError(school+" at "+draw.phase()+" short, duplicate or grounded blade");
        if(draw.phase()>0){
            if(draw.phase()>=.21f){
                boolean primary=draw.hand(-1)>.9999f;
                var wrist=at[rig.index(primary?"hand_r":"hand_l")].transformPosition(0,-1,0,new Vector3f());
                var grip=at[rig.sword].transformPosition(0,0,primary?0:draw.wrap(),new Vector3f());
                if(wrist.distance(grip)>.01f)throw new AssertionError("dropped steel at "+draw.phase());
                held++;
            }
            return;
        }
        if(step.travel()>=.999f)walking++;
        if(step.greeting()>.65f)greeting++;
        if(step.travel()==0 && step.greeting()==0)rests++;
        double yaw=Math.toRadians(view.bodyRot),c=Math.cos(yaw),s=Math.sin(yaw);
        for(int k=0;k<2;k++){
            var foot=k==0?step.right():step.left();
            if(!foot.planted()){
                down[k]=toes[k]=null;
                continue;
            }
            var matrix=at[rig.index(k==0?"foot_r":"foot_l")];
            matrix.transformPosition(0,-2,0,sole);
            var u=view.scale/16;
            double across=sole.x*(frame.left()?-1:1);
            var contact=new Vector3f((float)(view.x+u*(c*across+s*sole.z)),
                    (float)view.y+u*sole.y,(float)(view.z+u*(s*across-c*sole.z)));
            matrix.transformPosition(0,-2,-2.13f,sole);
            across=sole.x*(frame.left()?-1:1);
            var toe=new Vector3f((float)(view.x+u*(c*across+s*sole.z)),
                    (float)view.y+u*sole.y,(float)(view.z+u*(s*across-c*sole.z)));
            if(down[k]!=null && view.ageInTicks-last<=1.5 && view.ageInTicks>last){
                planted++;
                slide=Math.max(slide,down[k].distance(contact));
                twist=Math.max(twist,toes[k].distance(toe));
            }
            down[k]=contact;
            toes[k]=toe;
        }
        last=view.ageInTicks;
    }

    public boolean greeted(){return greeting>=12;}
    public void check(String school){
        String detail=school+" striding "+walking+" salute "+greeting+" rest "+rests+
                " planted "+planted+" slip "+slide+" toe "+twist+" transfer "+held+" drawn "+drawn;
        System.out.println("VISIT frame "+detail);
        if(walking<5 || greeting<3 || planted<3 || slide>.006f || twist>.006f || rests==0 || held<4 || drawn<2)
            throw new AssertionError(detail);
    }
}
