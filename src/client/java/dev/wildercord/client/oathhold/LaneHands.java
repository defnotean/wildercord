package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.world.sites.oathhold.LaneTrip;
import dev.wildercord.world.sites.oathhold.BreadPass;
import dev.wildercord.world.sites.oathhold.LowBank;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.Act.*;
import static dev.wildercord.client.oathhold.LaneStock.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** One wrist carries the weight of a kettle or a lamp. The goods pass
 * between two palms. Measure both hands in the same sample as the mesh. */
public record LaneHands(Act pose,String motion,float sec,float mix,int tone,ParcelPass pass) {
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private static final RenderStateDataKey<LaneHands> KIT=RenderStateDataKey.create(()->"wildercord:street_goods");

    private static final int BREAKFAST=-1;
    private static LaneHands doorstep(OathholdCitizen actor,LivingEntityRenderState v,float p,long cue){
        if(!(actor.level().getEntity(BreadPass.other(cue)) instanceof OathholdCitizen peer)
            || !BreadPass.matched(cue,peer.doorstep(),actor.getId(),peer.getId())
            || peer.distanceToSqr(actor)>15)return null;
        float t=BreadPass.age(cue,actor.level().getGameTime())+p;
        var role=BreadPass.turn(cue);
        if(!BreadPass.passing(cue)){
            int picture=LowBank.paper(actor);
            if(picture>0){
                var hands=new LaneHands(READ,"study_standing",t/20%6.21F,1,-picture-1,null);
                v.setData(KIT,hands);
                return hands;
            }
            boolean voice=role==BreadPass.Turn.SPEAK && t<61;
            return new LaneHands(REST,voice?"answer":"attend",voice?t/20:t/20%3.2F,
                clamp(t/5,0,1)*(voice?1:.804F),0,null);
        }
        if(t>=BreadPass.END)return null;
        float sec=t/20,blend=clamp(min(t,BreadPass.END-t)/6,0,1);
        var offset=peer.getPosition(p).subtract(actor.getPosition(p));
        var pass=ParcelPass.meet(offset.x,offset.y,offset.z,v.bodyRot,sec);
        boolean offer=role==BreadPass.Turn.OFFER;
        var f=new LaneHands(offer?HANDOFF:COLLECT,offer?"give":"take",sec,blend,BREAKFAST,pass);
        v.setData(KIT,f);
        return f;
    }

    public static LaneHands between(OathholdCitizen actor,LivingEntityRenderState v,float p){
        if(actor.doorstep()!=0){
            var meeting=doorstep(actor,v,p,actor.doorstep());
            if(meeting!=null)return meeting;
        }
        if(LowBank.atWork(actor)){
            int mark=LowBank.paper(actor);
            float t=LowBank.elapsed(mark,actor.level().getGameTime())+p;
            var h=new LaneHands(READ,"rubbing",t*.05F,1,(mark&7)==4?-5:-4,null);
            v.setData(KIT,h);
            return h;
        }
        var duty=actor.activity();
        float t=max(0,actor.level().getGameTime()-(actor.outing()>>>6)+p);
        float seconds=t/20;
        Act prop=REST;
        float mix=clamp(t/6,0,1);
        String move=null;
        switch(duty){
            case WASH->{prop=SIP;move="drink_standing";seconds*=1.22F;}
            case BREAKFAST,DINNER,SUPPER->{prop=BREAK;move="lunch_standing";}
            case READ->{prop=READ;move="study_standing";seconds%=6.21F;}
            case MAKE,INSPECT,SHOP->{move="arrange";seconds%=4.56F;}
            case TALK->{move="talk";seconds%=2.35F;}
            case RELIEF,WATCH->{move="attend";seconds%=3.2F;}
            case DRESS,RECOVER,SHELTER->{move="consider";seconds%=5.21F;mix*=.624F;}
            case LANTERN->{
                move="guide";prop=LIGHT;
                // Keep the lamp alive on the spot without letting the
                // feet walk. On the road, the swing follows the stride.
                seconds=v.walkAnimationPos*.16F+.017F*t;
            }
            case GO_HOME->{
                if(!actor.level().isBrightOutside() && (actor.style()&3)!=0){
                    move="guide";prop=LIGHT;seconds=v.walkAnimationPos*.16F;
                }
            }
            default->{}
        }
        if(move==null)return null;
        var h=new LaneHands(prop,move,seconds,mix,actor.style()&7,null);
        if(prop!=REST)v.setData(KIT,h);
        return h;
    }

    public static LaneHands pose(OathholdCitizen person,LivingEntityRenderState state,float part){
        long data=person.walkAbout();
        if(data==0 || person.waveTick()>0 || state.distanceToCameraSq>52*52)return null;
        var key=act(data);
        if(key==REST)return null;
        float t=person.level().getGameTime()-begin(data)+part;
        float seconds=t/20;
        float weight=Math.clamp(t*.163F,.12F,1);
        if(key==CHAT && storyId(data)==3){
            if(t<0 || t>=CHANGE*TURNS)return null;
            float u=t%CHANGE;
            float w=(float)Math.clamp(Math.min(u,CHANGE-u)/6,0,1);
            boolean speaks=speaking(data,(int)t);
            // Keep the pair empty handed while the square is on break.
            // A neighbour nods once as the speaker finishes the thought.
            if(!speaks)w*=.34F;
            return new LaneHands(key,"talk",u/20,w,0,null);
        }
        if(key==RISE){
            weight=(float)(1-step(t,0,17));
            seconds=4.714F+t/20;
        }
        if(key==CHAT){
            if(t<0 || t>=CHANGE*TURNS+48)return null;
            if(t>=CHANGE*TURNS){
                key=seller(data)?HANDOFF:COLLECT;
                seconds=(t-CHANGE*TURNS)/20;
            }else{
                seconds=t%CHANGE/20;
            }
        }
        String clip=switch(key){
            case RISE->switch(craft(data).ward()){
                case 1->"study";case 2->"lunch";default->"drink";
            };
            case WATER->"handle";
            case LIGHT->"guide";
            case LOAF,PARCEL->"trug";
            case READ->"study";
            case SIP->"drink";
            case BREAK->"lunch";
            case HANDOFF->"give";
            case COLLECT->"take";
            case COUNTER->"arrange";
            case CHAT->speaking(data,(int)t)?"answer":"attend";
            case SWEEP->"work";
            default->"consider";
        };
        if(key==WATER || key==LIGHT || key==LOAF || key==PARCEL){
            // Preserve the underlying walk at every point in the gait.
            seconds=state.walkAnimationPos*.16F;
            weight=min(.985F,weight);
        }
        ParcelPass pass=null;
        if((key==HANDOFF || key==COLLECT) && state.distanceToCameraSq<32*32){
            var others=person.level().getEntitiesOfClass(OathholdCitizen.class,person.getBoundingBox().inflate(3));
            for(var other:others){
                long cue=other.walkAbout();
                if(other==person || act(cue)!=CHAT || seller(data)==seller(cue) || begin(data)!=begin(cue)
                      || craft(data)!=craft(cue) || other.distanceToSqr(person)>8.7)continue;
                var offset=other.getPosition(part).subtract(person.getPosition(part));
                pass=ParcelPass.meet(offset.x,offset.y,offset.z,state.bodyRot,seconds);
                break;
            }
        }
        var f=new LaneHands(key,clip,seconds,weight,craft(data).ordinal(),pass);
        state.setData(KIT,f);
        return f;
    }

    public static java.util.Map<String,org.joml.Quaternionf> carrying(LivingEntityRenderState view,
            BedrockGeoRig mesh,String base,float age,String action,float seconds,float weight,float scale){
        var f=view.getData(KIT);
        if(f==null || f.tone!=BREAKFAST || f.pass==null || view.distanceToCameraSq>30*30)return null;
        return ParcelReach.fit(mesh,base,age,action,seconds,weight,scale,f.pass.right(),
            f.pass.forward(),f.pass.height(),f.pose==HANDOFF);
    }

    public static void draw(java.util.Map<String,org.joml.Quaternionf> carrying,LivingEntityRenderState view,PoseStack stack,SubmitNodeCollector out,
                            BedrockGeoRig mesh,String base,float time,String action,float sec,float weight,float bodyScale){
        var f=view.getData(KIT);
        if(f==null || view.distanceToCameraSq>30*30)return;
        if(switch(f.pose){
            case WATER,LIGHT,LOAF,PARCEL,READ,SIP,BREAK,HANDOFF,COLLECT->false;
            default->true;
        })return;
        Matrix4f a=mesh.posedSocket("grip_right",carrying,base,time,action,sec,weight);
        if(f.pose==READ && f.tone<=-4){
            f.pencil(view,stack,out,a,mesh.posedSocket("grip_left",carrying,base,time,action,sec,weight));
            return;
        }
        double x=a.m30(),y=a.m31(),z=a.m32(),bank=0,turn=0;
        if(f.pose==LOAF || f.pose==PARCEL || f.pose==READ || f.pose==HANDOFF || f.pose==COLLECT){
            Matrix4f b=mesh.posedSocket("grip_left",carrying,base,time,action,sec,weight);
            bank=atan2(y-b.m31(),hypot(x-b.m30(),z-b.m32()));
            turn=atan2(b.m32()-z,x-b.m30());
            x=.5*(x+b.m30());y=.5*(y+b.m31());z=.5*(z+b.m32());
        }
        double unit=bodyScale/16.,size=16,level=0;
        if(f.pass!=null){
            var pass=f.pass;
            double lean=carrying==null?pass.lean(y*unit,z*unit):0;
            level=lean*pass.weight();
            stack.mulPose(new Matrix4f().rotationX((float)-lean));
            // Ease into both palms. Express the common endpoint in the
            // leaning frame of each actor, cancelling differences in
            // body scale, arm length and facing through the transfer.
            x=pass.pull(x,pass.right()/unit);
            y=pass.pull(y,(pass.height()*cos(lean)+pass.forward()*sin(lean)-.057)/unit);
            z=pass.pull(z,(pass.height()*sin(lean)-pass.forward()*cos(lean)+.113)/unit);
            turn*=1-pass.weight();
            bank*=1-pass.weight();
            size=pass.pull(16,1/unit);
            if((f.pose==HANDOFF)==(f.sec>=1.2F))return;
        }else if(f.pose==HANDOFF && f.sec>=1.2F || f.pose==COLLECT && f.sec<1.2F)return;
        stack.pushPose();
        stack.translate(x,y,z);
        stack.scale((float)size,(float)size,(float)size);
        // Keep the parcel level over its centre even as the two bodies
        // lean in opposite directions to meet. Its knot stays on top.
        if(level!=0){
            stack.translate(0,.057,-.113);
            stack.mulPose(new Matrix4f().rotationX((float)level));
            stack.translate(0,-.057,.113);
        }
        stack.mulPose(new Matrix4f().rotationY((float)turn).rotateZ((float)bank));
        double swing=view.walkAnimationSpeed*sin(view.walkAnimationPos*.98);
        int light=view.lightCoords;
        out.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,ink)->{
            var d=new FairPaint(pose,ink);
            d.lit(light);
            f.prop(d,swing);
        });
        stack.popPose();
    }

    private static void bread(FairPaint d){
        // Wheat loaf with a floured, scored crust in a checked napkin.
        d.push(0,.057,-.113);
        d.box(0,-.094,0,.459,.037,.312,0xd7bd97);
        d.box(0,-.069,0,.392,.043,.231,0x8b4222);
        for(int i=-4;i<=4;i++){
            int n=abs(i);
            double x=i*.048,h=.173-n*n*.0049,w=.264-n*n*.0064;
            d.box(x,h/2-.069,0,.049,h,w,n==4?0x964824:n<3?0xbf6426:0xa85228);
            d.box(x,h-.061,-.009,.05,.032,w*.81,n<3?0xdc8735:0xc56b28);
            if(n<4 && n%2==1){
                d.push(x,h-.04,-.014).tip(-.094).lean(.126);
                d.box(0,0,0,.028,.019,.168,0x8f411c);
                d.box(-.012,.007,-.002,.012,.014,.154,0xf3c576);
                d.pop();
            }
        }
        for(int i=-1;i<=1;i+=2){
            d.box(i*.186,-.071,0,.024,.018,.317,0xad3134);
            d.box(i*.218,-.039,0,.032,.12,.315,0xe5d1b4);
            d.box(i*.218,-.035,-.079,.037,.134,.028,0xad3134);
            d.box(0,-.091,i*.149,.462,.044,.019,0xb44c43);
        }
        d.pop();
    }
    private void pencil(LivingEntityRenderState view,PoseStack stack,SubmitNodeCollector out,
                        Matrix4f writing,Matrix4f holding){
        // Follow both sampled wrists. The page is pinned under the left
        // thumb. Convert the moving right grip to the page's own axes.
        double tilt=.319;
        double x=(writing.m30()-holding.m30())/16.-.137;
        double h=(writing.m31()-holding.m31())/16.+.011;
        double u=(writing.m32()-holding.m32())/16.+.042;
        double y=h*cos(tilt)+u*sin(tilt),z=u*cos(tilt)-h*sin(tilt);
        double lift=.044*max(0,1-abs(sec-1.929)/.31)+.057*max(0,1-abs(sec-3.98)/.54);
        double px=clamp(x-.079,-.181,.139),py=.026+lift,pz=clamp(z-.057,-.135,.117);
        double tx=x+.083,ty=y+.077,tz=z+.084;
        int light=view.lightCoords;
        stack.pushPose();
        stack.translate(holding.m30(),holding.m31(),holding.m32());
        stack.scale(16,16,16);
        out.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,ink)->{
            var d=new FairPaint(pose,ink);
            d.lit(light);
            d.push(.137,-.011,-.042).tip(tilt);
            drawing(d,tone==-5);
            d.stroke(px,py,pz,x,y,z,.016,0x553a23);
            d.stroke(px,py,pz,px+(x-px)*.19,py+(y-py)*.19,pz+(z-pz)*.19,.009,0x2d2430);
            d.stroke(x,y,z,tx,ty,tz,.016,0xd98932);
            d.box(tx,ty,tz,.023,.021,.022,0xf8cb65);
            d.pop();
        });
        stack.popPose();
    }
    private static void rubbing(FairPaint d,boolean hinge){
        d.push(0,.023,-.082).tip(.733);
        drawing(d,hinge);
        d.pop();
    }
    private static void drawing(FairPaint d,boolean hinge){
        d.box(0,0,0,.483,.014,.393,0xe3bf88);
        d.box(.012,.007,-.009,.454,.009,.368,0xffe2a8);
        d.box(-.059,.014,-.057,.053,.006,.218,0xd18541);
        d.box(0,.021,-.039,.419,.007,.049,0x9b5229);
        for(int i=0;i<3;i++)d.box(-.057,.021,-.088-i*.024,.021,.006,.009,0x612913);
        d.box(-.106,.017,.118,.155,.006,.02,0x703422);
        d.box(-.097,.017,.089,.097,.006,.034,0xdb8c3b);
        if(hinge){
            d.box(.115,.014,.091,.142,.011,.108,0xa95c28);
            d.box(.115,.021,.069,.141,.006,.012,0x5f2e24);
            d.box(.114,.025,.082,.025,.006,.037,0xffc54b);
        }else{
            d.push(.112,.016,.087).yaw(.58).box(0,0,0,.131,.007,.019,0x653322);
            d.pop();
        }
    }
    private void prop(FairPaint d,double sway){
        if(pose==READ && tone<BREAKFAST){rubbing(d,tone==-3);return;}
        if(tone==BREAKFAST && (pose==HANDOFF || pose==COLLECT)){bread(d);return;}
        switch(pose){
            case LOAF->{
                d.push(0,-.177,-.039).scale(.796);
                basket(d);
                if(tone%4==0 || tone==9)apples(d,tone==9?0xf06b20:RED);
                else for(int i=-1;i<=1;i++){
                    d.push(i*.153,.35,.044).tip(.379).lean(.26*i);
                    turn(d,9,i==0?ASH:COPPER,-.059,.089,.013,.11,.371,.081,.416,.044,.443,0);
                    for(int k=0;k<3;k++)d.box(0,.133+.086*k,-.083,.109,.034,.021,WAX);
                    d.pop();
                }
                d.pop();
            }
            case HANDOFF,COLLECT,PARCEL->{
                d.push(0,-.082,-.113);
                int dye=tone%2==0?0xad1532:TEAL;
                d.box(0,.129,0,.457,.279,.336,GOLD);
                d.box(0,.261,0,.464,.057,.334,WAX);
                d.box(0,.139,0,.079,.331,.371,dye);
                d.box(0,.139,0,.479,.328,.061,dye);
                for(int s:new int[]{-1,1}){
                    d.push(s*.047,.331,0).lean(-s*.386);
                    hoop(d,0,0,0,.063,.018,GOLD);
                    d.pop();
                }
                d.pop();
            }
            case LIGHT->{
                d.push(.026,-.063,-.022).tip(.376*sway);
                hoop(d,0,-.097,0,.106,.027,BLACK);
                d.box(0,-.213,0,.163,.131,.128,GOLD);
                d.box(0,-.44,0,.197,.321,.218,BLACK);
                d.box(0,-.427,0,.237,.231,.257,CANDLE);
                d.box(0,-.297,0,.31,.046,.307,COPPER);
                d.box(0,-.565,0,.31,.05,.307,COPPER);
                for(int s:new int[]{-1,1})for(int t:new int[]{-1,1})
                    d.box(s*.113,-.438,t*.122,.037,.241,.037,BLACK);
                d.pop();
            }
            case WATER->{
                d.push(0,0,-.039).tip(.264*sway).scale(.595);d.push(0,-.981,0);
                pail(d,true);d.pop();d.pop();
            }
            case READ->{
                d.push(0,.026,-.087).tip(.702).scale(.713);
                volume(d,DYES[tone%6],.233);
                d.pop();
            }
            case SIP->{
                double tilt=span(sec,1.75,2.763,3.27,4.21);
                d.push(-.078,-.013,-.109).lean(.34*tilt).tip(.128+.753*tilt);
                turn(d,11,SILVER,-.088,.078,-.081,.107,.143,.11,.156,.116,.157,.088);
                rim(d,.149,.121,.038,.006,GOLD,11);
                turn(d,10,OAK,.132,.094,.132,0);
                hoop(d,.114,.027,0,.082,.023,OXIDE);d.pop();
            }
            case BREAK->{
                d.push(-.091,.052,-.09).scale(.454).tip(.288);
                pie(d);d.pop();
            }
            default->{}
        }
    }
}
