package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.pet.RuskHound;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LaneStock.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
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
        float body,head,step,speed,t,sit,hunt;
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
        s.head=(float)-toRadians(Mth.clamp(Mth.wrapDegrees(turn-yaw),-52,52));
        s.t=dog.elapsed(part);
        s.sit=dog.seatedAmount(part);
        s.hunt=dog.huntingAmount(part);
    }

    @Override public void submit(State s,PoseStack stack,SubmitNodeCollector draw,CameraRenderState camera){
        if(!s.isInvisible)draw.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,ink)->{
            var d=new FairPaint(pose,ink);
            d.lit(s.lightCoords);
            d.push(0,.012,0).yaw(s.body).scale(.801);
            moving(d,s);
            d.pop();
        });
        super.submit(s,stack,draw,camera);
    }

    static void moving(FairPaint d,State s){
        double t=s.ageInTicks;
        boolean swim=s.act==SWIM;
        double sit=s.sit*s.sit*(3-2*s.sit);
        double paw=s.act==PAW?span(s.t,17,31,41,54):0;
        double running=swim?0:s.speed*(1-sit);
        double chew=s.act==MEAL?span(s.t,0,8,31,44):0;
        double shake=s.act==SHAKE?sin(s.t*1.526)*span(s.t,0,3,17,23):0;
        double sniff=s.hunt*(.925+.075*sin(.42*t));
        boolean loaded=s.act==CARRY || s.act==PRESENT;
        double present=s.act==PRESENT?min(1,s.t/7.):0;
        double interested=s.act==ALERT?1:loaded?.158+.814*present:paw;
        double stride=swim?.516*t:s.step*1.073;
        double down=max(chew,sniff);
        double bounce=swim?.036*sin(.37*t):(.033*cos(2*stride))*running+.011*sin(.119*t);
        double hips=.559+bounce+.045*down-.251*sit;
        double chest=.618+bounce-.135*down+(swim?.11:0)+.062*sit;
        double sway=running*sin(stride)*.044+.11*shake+.059*paw;
        double slope=atan2(hips-chest,.729-.462*sit);
        d.push(0,(hips+chest)*.5+.026*sit,-.062*sit).tip(slope).lean(sway);
        d.box(0,.021,-.09,.461,.427,.841-.209*sit,COAT);
        d.box(0,.214,-.15,.359,.091,.745-.193*sit,HAIR);
        d.box(0,-.144,.01,.369,.137,.651,TAN);
        d.box(0,.025,.291,.518,.522,.413,COAT);
        d.box(0,-.012,.486,.251,.368,.097,CREAM);
        d.box(0,-.101,.483,.373,.088,.063,WAX);
        for(int i:BOTH){
            d.box(i*.224,.015,-.211,.056,.169,.316,HAIR);
            d.box(i*.233,-.09,-.154,.061,.084,.218,TAN);
        }
        d.pop();
        d.push(0,hips+.139-.114*sit,-.468+.179*sit)
            .yaw(.381*sin(.33*t)+.19*shake-.934*sit).tip(swim?.213:.594-.526*sit);
        for(int i=0;i<7;i++){
            double a=.37*t-.481*i;
            d.yaw((.121+.149*paw)*sin(a)+.074*sin(.07*t)+.224*sit).tip((swim?.045:.196-.123*sit)+.113*cos(a));
            d.box(0,0,-.054,.138-.007*i,.141-.006*i,.159,i==6?CREAM:i%3==1?HAIR:COAT);
            d.push(0,0,-.104);
        }
        for(int i=0;i<8;i++)d.pop();

        for(int sign:BOTH){
            limb(d,sign,1,chest,running,stride,swim,sit,sign>0?paw:0);
            limb(d,sign,-1,hips,running,stride,swim,sit,0);
        }

        d.push(.047*shake-.039*paw,chest+.045,.342-.211*sit).tip(.289+.896*down-.136*interested-.124*sit).lean(.17*shake+.056*paw);
        d.box(0,.121,.031,.433,.387,.374,COAT);
        d.box(0,.089,.219,.253,.285,.092,CREAM);
        d.push(0,.193,.021);
        collar(d,s.beads,sway*2);
        d.pop();
        d.push(.088*sniff*sin(t*.224),.291,.083)
            .yaw(s.head*(1-.71*down)+.309*shake+.22*sniff*sin(.25*t))
            .tip(-.433-.079*down+.091*chew*sin(.83*t)-.083*interested+.049*sin(t*.131))
            .lean(.28*shake+(.057+.083*sit)*sin(t*.109)+.197*interested);
        face(d,t,.549*chew+.44*interested,false);
        if(loaded){
            d.push(0,-.137,.574+.076*present).lean(.074*sin(.45*t)).tip(.35*present);
            BasketRope.bun(d,0,0,0,.323,2);
            d.pop();
        }
        if(chew>.026){
            d.push(-.02,-.113,.471).lean(.11*sin(.78*t)).scale(.271+.72*span(s.t,1,6,20,33));
            d.box(0,0,0,.426,.133,.126,0xd97746);
            d.box(0,.042,.012,.483,.086,.108,0x4289a1);
            d.box(.177,.034,.064,.041,.041,.038,NOSE);
            d.box(-.249,0,0,.096,.186,.069,0x468da3);
            d.pop();
        }
        d.pop();d.pop();
    }

    private static void limb(FairPaint d,int side,int fore,double top,double run,double angle,boolean swimming,double sit,double paw){
        double a=angle+(side*fore<0?PI:0);
        double z0=fore*.326+(fore<0?.118:-.097)*sit,x=side*(.179+(fore<0?.079:.019)*sit);
        double up=sin(a);
        double rise=swimming?.113+.111*cos(a+fore*.9):.181*max(0,up)*run;
        double foot=.059+rise+.369*paw;
        double toe=z0+(fore>0?.053:-.057)+(fore>0?0:.234)*sit+.387*paw+(swimming?.273*sin(a+fore*1.231):-.239*run*cos(a));
        double dz=toe-z0,dy=foot-top;
        double reach=max(.001,hypot(dy,dz));
        double bend=fore*min(.177,sqrt(max(.004,.321*.321-.25*reach*reach)));
        double kneeY=top+dy*.478-dz/reach*bend;
        double kneeZ=z0+dz*.478+dy/reach*bend;
        double width=fore<0?.192:.152;
        shank(d,x,top,z0,kneeY,kneeZ,width,fore<0?.249:.177,fore<0?HAIR:COAT,false);
        shank(d,x,kneeY,kneeZ,foot,toe,.124,.137,TAN,side==1 && fore==1);
        d.push(x,foot,toe).tip(swimming?-.41+.493*sin(a+fore):-.237*rise-.597*paw);
        d.box(0,.006,.036,.141,.117,.199,CREAM);
        d.box(0,.002,.142,.112,.047,.032,WAX);
        d.pop();
    }
    private static void shank(FairPaint d,double x,double y,double z,double ty,double tz,double w,double depth,int coat,boolean wrap){
        double l=hypot(ty-y,tz-z);
        d.push(x,y,z).tip(atan2(z-tz,y-ty));
        d.box(0,-l*.5,0,w,l+.066,depth,coat);
        if(wrap){
            d.box(0,-l*.641,.004,w+.019,.101,depth+.016,0xcd4545);
            d.box(.062,-l*.594,.066,.079,.068,.076,RED);
        }
        d.pop();
    }
}
