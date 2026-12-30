package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.pet.RuskHound;
import dev.wildercord.pet.RuskGreeting;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Rusk.*;
import static dev.wildercord.pet.RuskHound.*;

/** Shares the pier portrait, including the lopsided ears and patched paw.
 * Diagonal pairs plant through a trot. In water each paw scoops in a
 * different part of the stroke. */
public final class RuskRenderer extends EntityRenderer<RuskHound,RuskRenderer.State> {
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private static final int[] BOTH={-1,1};
    public static final class State extends EntityRenderState {
        int act,beads;
        float body,head,step,speed,t,sit,hunt,offer,pitch;
    }

    public RuskRenderer(EntityRendererProvider.Context ctx){
        super(ctx);
        shadowRadius=.339F;
    }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(RuskHound dog,State s,float part){
        super.extractRenderState(dog,s,part);
        s.act=dog.act();
        s.beads=dog.trust();
        s.step=dog.walkAnimation.position(part);
        s.speed=Mth.clamp(dog.walkAnimation.speed(part)*1.59F,0,1);
        float yaw=dog.getPreciseBodyRotation(part);
        s.body=(float)-toRadians(yaw);
        float turn=Mth.rotLerp(part,dog.yHeadRotO,dog.yHeadRot);
        s.head=(float)RuskGreeting.turn(yaw,turn);
        s.pitch=(float)toRadians(dog.getViewXRot(part));
        s.offer=dog.greetingAmount(part);
        s.t=dog.elapsed(part);
        s.sit=dog.seatedAmount(part);
        s.hunt=dog.huntingAmount(part);
    }

    @Override public void submit(State s,PoseStack stack,SubmitNodeCollector draw,CameraRenderState camera){
        if(!s.isInvisible)draw.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,ink)->{
            var d=new FairPaint(pose,ink);
            d.lit(s.lightCoords);
            d.push(0,RuskGreeting.FLOOR,0).yaw(s.body).scale(RuskGreeting.SCALE);
            moving(d,s);
            d.pop();
        });
        super.submit(s,stack,draw,camera);
    }

    static void moving(FairPaint d,State s){
        pose(d,s,s.ageInTicks,s.t,false);
    }

    static void atPier(FairPaint d,double t,double elapsed,boolean blanket){
        pose(d,null,t,elapsed,blanket);
    }

    // Before recruitment the pier is scenery. The companion uses the
    // same pose and coat, driven by the hound's own movement and clock.
    private static void pose(FairPaint d,@Nullable State s,double t,double elapsed,boolean blanket){
        RuskCoat coat=new RuskCoat(d);
        int act=s==null?PAW:s.act;
        boolean swim=act==SWIM;
        double sit=s==null?1:s.sit*s.sit*(3-2*s.sit);
        double paw=act==PAW?span(elapsed,17,31,41,54):0;
        double running=swim || s==null?0:s.speed*(1-sit);
        double chew=act==MEAL?span(elapsed,0,8,31,44):0;
        double shake=act==SHAKE?sin(elapsed*1.526)*span(elapsed,0,3,17,23):0;
        double sniff=s==null?0:s.hunt*(.925+.075*sin(.42*t));
        boolean loaded=act==CARRY || act==PRESENT;
        double present=act==PRESENT?min(1,elapsed/7.):0;
        double interested=s==null?span(elapsed,0,8,67,103):act==ALERT?1:loaded?.158+.814*present:paw;
        double stride=swim?.516*t:s==null?0:s.step*1.073;
        double look=s==null?(sin(.036*t)*.444+.068*sin(.13*t))*(1-interested):s.head;
        double greet=s==null?0:s.offer*s.offer*(3-2*s.offer);
        double down=max(chew,sniff);
        double bounce=swim?.036*sin(.37*t):(.033*cos(2*stride))*running+.011*sin(.119*t);
        double hips=.559+bounce+.045*down-.251*sit;
        double chest=.618+bounce-.135*down+(swim?.11:0)+.022*sit;
        chest+=(RuskGreeting.CHEST-chest)*greet;
        double sway=running*sin(stride)*.044+.11*shake+.059*paw;
        double slope=atan2(hips-chest,.729-.462*sit);
        d.push(0,(hips+chest)*.5+.015*sit,-.062*sit).tip(slope).lean(sway);
        coat.torso(sit);
        d.pop();
        d.push(0,hips+.103-.142*sit,-.468+.242*sit);
        coat.tail(t,sit,max(paw,interested),swim,shake);
        d.pop();
        for(int sign:BOTH){
            if(sit>.01){
                d.push(0,(1-sit)*hips,-.099*(1-sit)).scale(sit);
                coat.haunch(sign);
                d.pop();
            }
            limb(d,coat,sign,1,chest,running,stride,swim,sit,sign>0?paw:0);
            limb(d,coat,sign,-1,hips,running,stride,swim,sit,0);
        }

        double neck=.289+.896*down-.136*interested-.124*sit;
        d.push(.047*shake-.039*paw,chest+RuskGreeting.ROOT_Y,RuskGreeting.ROOT_Z-.211*sit)
            .tip(neck+(RuskGreeting.NECK-neck)*greet).lean(.17*shake+.056*paw);
        coat.neck();
        d.push(0,.167,.021);
        coat.collar(s==null?0:s.beads,sway*2);
        d.pop();
        double pitch=-.337+.20*sit-.079*down+.091*chew*sin(.83*t)-.083*interested+.049*sin(t*.131);
        if(s!=null)pitch+=(RuskGreeting.tip(s.pitch)-pitch)*greet;
        d.push(.088*sniff*sin(t*.224),RuskGreeting.HEAD_Y,RuskGreeting.HEAD_Z)
            .yaw(look*(1-.71*down)+.309*shake+.22*sniff*sin(.25*t))
            .tip(pitch)
            .lean((.28*shake+(.057+.033*sit)*sin(t*.109)+.197*interested)*(1-greet));
        coat.face(t,.549*chew+.44*interested,blanket,loaded,chew);
        if(loaded){
            d.push(0,-.096,.534+.056*present).lean(.074*sin(.45*t)).tip(.35*present);
            BasketRope.bun(d,0,0,0,.323,2);
            d.pop();
        }
        if(chew>.026){
            d.push(-.02,-.074,.467).lean(.11*sin(.78*t)).scale(.271+.72*span(elapsed,1,6,20,33));
            d.box(0,0,0,.426,.133,.126,0xd97746);
            d.box(0,.042,.012,.483,.086,.108,0x4289a1);
            d.box(.177,.034,.064,.041,.041,.038,NOSE);
            d.box(-.249,0,0,.096,.186,.069,0x468da3);
            d.pop();
        }
        d.pop();d.pop();
    }

    private static void limb(FairPaint d,RuskCoat coat,int side,int fore,double top,double run,double angle,boolean swimming,double sit,double paw){
        double a=angle+(side*fore<0?PI:0);
        double z0=fore*.326+(fore<0?.191:-.097)*sit,x=side*(.179+(fore<0?.185:-.02)*sit);
        double up=sin(a);
        double rise=swimming?.113+.111*cos(a+fore*.9):.181*max(0,up)*run;
        double foot=.059+rise+.369*paw;
        double toe=z0+(fore>0?.053:-.057)+(fore>0?0:.37)*sit+.387*paw+(swimming?.273*sin(a+fore*1.231):-.239*run*cos(a));
        double dz=toe-z0,dy=foot-top;
        double reach=max(.001,hypot(dy,dz));
        double bend=fore*min(.177,sqrt(max(.004,.321*.321-.25*reach*reach)));
        double kneeY=top+dy*.478-dz/reach*bend;
        double kneeZ=z0+dz*.478+dy/reach*bend;
        double width=fore<0?.23:.157;
        double length=hypot(kneeY-top,kneeZ-z0);
        d.push(x,top,z0).tip(atan2(z0-kneeZ,top-kneeY));
        coat.leg(length,width,fore<0?.287:.19,fore<0?0x352641:COAT,false);
        d.pop();
        d.push(x,kneeY,kneeZ).tip(atan2(kneeZ-toe,kneeY-foot));
        double shin=hypot(foot-kneeY,toe-kneeZ);
        if(fore>0)coat.stocking(shin,side<0);
        else coat.leg(shin,.153,.181,COAT,false);
        d.pop();
        d.push(x,foot,toe).tip(swimming?-.41+.493*sin(a+fore):-.237*rise-.597*paw);
        coat.paw();
        d.pop();
    }
}
