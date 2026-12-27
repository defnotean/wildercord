package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.RiverHand;
import dev.wildercord.world.sites.oathhold.SailBook;
import dev.wildercord.world.sites.oathhold.Towline;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.glint;
import static dev.wildercord.client.oathhold.Carving.oval;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static dev.wildercord.client.oathhold.RiverFish.*;
import static java.lang.Math.*;

/** One bend of the river can be seen from any of three banks.
 * People at the same bell see the same breach. A player who strikes
 * the pearl can draw the fish to their own side of the water. */
final class RiverWatch {
    private RiverWatch(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var pos=eye.pos;
        double dx=pos.x-home.getX(),dz=pos.z-home.getZ();
        if(abs(abs(dx)-620)>109 || abs(abs(dz)-620)>109)return;
        int k=Towline.bend((int)dx,(int)dz);
        var mark=Towline.place(home,k,0);
        var base=RiverHand.offset(home,k,0,0,0);
        var middle=RiverHand.offset(home,k,13,0,13);
        double range=pos.distanceToSqr(middle.getX(),middle.getY()+4,middle.getZ());
        if(range>111*111 || !eye.cullFrustum.isVisible(AABB.ofSize(net.minecraft.world.phys.Vec3.atCenterOf(middle),90,37,90)))return;
        var level=mc.level;
        if(!level.hasChunkAt(mark) || !level.getBlockState(mark).is(Blocks.SEA_LANTERN))return;
        double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=Playbill.night(level.getOverworldClockTime());
        var cast=SailBook.cast(mc.player);
        var leg=cast!=null && cast.home().equals(home) && cast.bend()==k?cast:null;
        boolean hailed=(SailBook.flags(mc.player)&(1<<k))!=0;
        var move=position(k,t,leg);
        var water=RiverHand.offset(home,k,(int)round(move.x),-1,(int)round(move.z));
        boolean wet=level.hasChunkAt(water) && level.getBlockState(water).is(Blocks.WATER);
        double ds=pos.distanceToSqr(water.getX()+.5,base.getY()+move.height,water.getZ()+.5);
        int detail=ds<23*23?2:ds<43*43?1:0;
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(base.getX()+.5-pos.x,base.getY()-pos.y,base.getZ()+.5-pos.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.push(0,0,0).yaw(-k*PI*.5);
            d.stallLight(night);
            if(wet && range<81*81)bank(d,k,t,range<64*64?1:0);
            if(wet)swim(d,k,move,t,detail,leg!=null && leg.over());
            d.lit(LightCoordsUtil.FULL_BRIGHT);
            if(leg!=null && !leg.over())signal(d,k,t,leg.mark(),t-leg.start());
            else if(hailed || range<68*68)pearl(d,k,t,hailed,leg!=null);
            d.pop();
        });
        stack.popPose();
    }

    record Move(double x,double z,double height,double yaw,double pitch,double bank,double spray){}
    private static double spin(double a,double b,double f){return a+f*atan2(sin(b-a),cos(b-a));}
    private static double laps(int k,double t){return (t+91*k)*(PI*2/(403+41*k));}
    private static double start(int k,double t){return 42.14*sin(laps(k,t));}
    private static double direction(int k,double t){
        return PI*step(-cos(laps(k,t)),-.147,.147);
    }
    private static double facing(int p,int k,int step,double birth){
        if(step<0)return direction(k,birth);
        int a=Towline.post(k,step-1);
        return Towline.lengthwise(a)>Towline.lengthwise(p)?PI:0;
    }
    static Move position(int k,double t,SailBook.Cast leg){
        double s=start(k,t),angle=direction(k,t);
        double lane=1.504*cos(laps(k,t))+.417*sin(t*.068);
        double h=.162+.296*sin(.099*t+k),pitch=.062*cos(t*.099+k);
        double bank=.128*sin(t*.063+k),spray=.37;
        if(leg!=null && t>=leg.start() && (!leg.over() || t-leg.start()<=188)){
            double age=t-leg.start(),depart=step(age,0,15);
            double f=step(age,4,SailBook.ARRIVE),lift=sin(PI*f);
            double from=leg.step()==0?start(k,leg.start()):Towline.lengthwise(leg.last());
            double to=Towline.lengthwise(leg.mark());
            double a=facing(leg.last(),k,leg.step()-1,leg.start());
            angle=spin(a,from>to?PI:0,depart);
            if(leg.step()==0 && age<15){
                var before=position(k,leg.start(),null);
                h+=(before.height-h)*(1-depart);
                pitch+=(before.pitch-pitch)*(1-depart);
                bank+=(before.bank-bank)*(1-depart);
            }else if(leg.step()>0){
                h+=(1.322+.313*sin(t*.115))*(1-depart);
                pitch+=.196*(1-depart);
            }
            s=from+(to-from)*f;
            lane=(leg.step()==0?lane*(1-depart)+1.781*depart:1.781)-.827*lift;
            double up=leg.over()?7.491:min(5.56,1.172+.163*abs(from-to));
            // A short bow by each pole leaves the head clear of the water.
            h+=up*lift+1.322*f+.313*sin(t*.115)*f;
            pitch+=.894*lift*cos(f*PI)+f*.196;
            bank+=sin(2*PI*f)*.359;
            spray+=.822*abs(sin(2*PI*f));
            if(leg.over() && age>84){
                double release=step(age,84,188);
                var free=position(k,t,null);
                s+=(start(k,t)-s)*release;
                lane+=(1.504*cos(laps(k,t))+.417*sin(t*.068)-lane)*release;
                angle=spin(angle,direction(k,t),release);
                h+=(free.height-h)*release;
                pitch+=(free.pitch-pitch)*release;
                bank+=(free.bank-bank)*release;
                spray+=(free.spray-spray)*release;
            }
        }else{
            // A different secondary cut on each return. Both directions
            // break water in front of the sounding post.
            double u=s*(cos(laps(k,t))<0?-1:1);
            double y=1-pow(u/(17.736-.682*k),2);
            double v=(u-27.8)/8.57;
            if(y>0){
                h+=(6.592+k*.24)*y*y;
                pitch-=atan(.093*u)*min(1,y*1.571);
                bank+=y*(k==2?.724:k==1?-.298:.259);
                spray+=abs(sin(y*PI));
            }else if(abs(v)<1){
                h+=1.76*pow(1-v*v,2);
                pitch-=.562*sin(v*PI);
                spray+=.76*(1-v*v);
            }
        }
        var p=Towline.point(s,lane);
        return new Move(p.x(),p.z(),h,p.yaw()+angle,pitch,bank,spray);
    }

    static void swim(FairPaint d,int k,Move q,double t,int detail,boolean end){
        d.push(q.x,0,q.z).yaw(q.yaw);
        d.push(0,q.height,0).tip(-q.pitch).lean(q.bank).scale(k==0?1.116:k==1?1.129:k==2?1.174:1.095);
        draw(d,k,t*(k==3?.842:k==2?1.214:1),detail);
        d.pop();
        d.lit(LightCoordsUtil.FULL_BRIGHT);
        wake(d,k,t,q.spray,detail,q.height);
        // Two young fish answer the last flag. One still wears the
        // black wool the ferryman tied round its tail.
        int n=end?2:detail==0?0:detail==1?3:6;
        for(int i=0;i<n;i++){
            double a=t*.092-i*1.697;
            int side=i%2==0?-1:1;
            double x=(2.261+.374*(i%3))*side+.246*cos(a);
            double up=max(0,sin(a));
            double y=.17+up*up*1.424+.067*i+(end?.517*q.height:0);
            double z=(end?3.637:-.712-1.413*i)+.873*sin(.68*a);
            d.push(x,y,z).tip(-.891*sin(a*2)*up).yaw(.296*cos(a)).scale(end?1.683:.788+.222*cos(i));
            if(end)young(d,k,t+6*i,i==1);
            else fry(d,k,t+6*i,false);
            d.pop();
        }
        d.pop();
    }
    private static void wake(FairPaint d,int k,double t,double spray,int detail,double high){
        for(int side:SIDE){
            for(int j=0;j<(detail>0?3:1);j++){
                var last=d.pos(side*(.719+j*.471),.078,3.872);
                for(int i=1;i<=13;i++){
                    double a=t*.224+i*.664+j;
                    double x=side*(.719+.149*i+.472*j+.191*sin(a));
                    double y=.049+.025*j+(.069+.042*cos(a*.7))*spray;
                    var p=d.pos(x,y,3.872-.784*i);
                    if(cos(a*.711)+.482>0)d.thread(last,p,.026+.043*spray,j==0?0xf0ffff:j==1?accent(k):0x5cddff);
                    last=p;
                }
            }
            for(int i=0;i<(detail==0?6:18);i++){
                double a=(t*.0384+i*.312+side*.273);
                double u=a-floor(a),x=side*(1.12+(1.22+.113*(i%7))*u);
                double y=4*u*(1-u)*(.516+spray*(i%4)*.497+.194*high);
                double z=2.843-(i*3%11)*.762-u*1.573;
                double r=.052*(1+.673*cos(i))*sin(u*PI);
                d.box(x,y,z,2*r,4*r,2*r,i%3==0?0x89cbff:0xefedff);
                if(i%4==0 && detail>0)glint(d,x*.8,y*1.273,z,r*1.84,accent(k));
            }
        }
    }
    private static void fry(FairPaint d,int k,double t,boolean bow){
        double tail=.583*sin(t*.346);
        int paint=bow?IVORY:colour(k);
        oval(d,paint,0,0,0,.127,.174,.364,6);
        for(int s:SIDE){
            d.box(s*.092,.061,.192,.074,.083,.066,INK);
            d.push(s*.096,-.036,.051).yaw(-s*(.926+tail*.261));
            d.box(0,0,-.086,.052,.073,.212,FLASH);
            d.pop();
        }
        d.push(0,0,-.264).yaw(tail);
        for(int s:SIDE){
            d.push(0,0,-.031).tip(s*.625);
            d.box(0,0,-.114,.071,.095,.269,bow?INK:accent(k));
            d.pop();
        }
        if(bow)d.box(0,0,0,.217,.245,.091,INK);
        d.pop();
    }
    private static void young(FairPaint d,int k,double t,boolean bow){
        double breath=sin(t*.29),tail=.537*sin(t*.279);
        int coat=bow?0xffdeb7:colour(k),ink=bow?0x8b432c:tone(coat,121);
        oval(d,coat,0,0,0,.137,.176,.318,10);
        oval(d,IVORY,0,-.078,.017,.116,.111,.219,9);
        oval(d,ink,0,-.028,.304,.048,.038+.008*breath,.025,6);
        for(int s:SIDE){
            d.push(.097*s,.044,.169).yaw(s*1.141);
            oval(d,ink,0,0,0,.077,.081,.032,8);
            oval(d,FLASH,0,0,.011,.068,.074,.032,8);
            oval(d,INK,0,0,.028,.052,.062,.027,8);
            oval(d,IVORY,-s*.014,.023,.047,.022,.024,.011,5);
            d.pop();
            for(int i=0;i<3;i++){
                d.push(s*(.124-.022*i),.014+.017*i,-.004-i*.078).yaw(s*1.57);
                d.box(0,0,0,.032,.207-.032*i,.012,ink);
                d.box(.002*s,.029,0,.043,.129-.019*i,.019,i==1?FLASH:accent(k));
                d.pop();
            }
            d.push(s*.079,-.029,.037).yaw(-s*(1.042+.321*breath)).tip(-.284);
            oval(d,ink,0,.02,-.085,.037,.072,.148,6);
            oval(d,FLASH,0,.027,-.116,.038,.063,.14,6);
            d.pop();
        }
        d.push(0,.137,0).tip(.295);
        oval(d,ink,0,0,-.051,.033,.096,.156,8);
        oval(d,accent(k),0,.026,-.041,.035,.088,.137,8);
        d.pop();
        d.push(0,0,-.219).yaw(tail);
        oval(d,coat,0,0,-.045,.079,.091,.132,6);
        for(int s:SIDE){
            d.push(0,0,-.112).tip(s*(.793+.14*breath));
            oval(d,ink,0,0,-.122,.053,.067,.148,7);
            oval(d,bow?INK:accent(k),0,0,-.134,.054,.054,.142,7);
            d.pop();
        }
        if(bow){
            d.push(0,0,-.087).lean(.474);
            for(int s:SIDE){
                oval(d,INK,.061*s,.082*s,0,.093,.081,.074,6);
                d.box(.063*s,-.063*s,-.054,.079,.119,.051,INK);
            }
            oval(d,FLASH,0,0,.047,.055,.056,.062,6);
            d.pop();
        }
        d.pop();
    }

    private static void pearl(FairPaint d,int k,double t,boolean hailed,boolean end){
        double w=hailed?.847:.714;
        d.push(39,2.497+.107*sin(t*.101),39).scale(w);
        double a=t*.062;
        d.yaw(a);
        young(d,k,t,false);
        if(end){
            d.push(0,.366,-.579).yaw(PI);
            young(d,k,t+5,true);
            d.pop();
        }
        for(int i=0;i<8;i++){
            double r=.046+.028*cos(a*2+i*.76);
            d.yaw(PI*.25);
            d.box(.582,-.173,0,r,r,r,i%3==0?accent(k):FLASH);
        }
        d.pop();
    }
    private static void signal(FairPaint d,int k,double t,int m,double age){
        int u=42-abs(m)*18;
        int c=age>=SailBook.ARRIVE?FLASH:colour(k);
        d.push(m<0?u:38,0,m<0?38:u).yaw(m<0?0:PI*.5);
        // Lantern halo on all four faces. The silk streams out over
        // the water rather than through somebody on the towpath.
        for(int side:SIDE){
            for(int i=-1;i<=1;i+=2){
                d.box(0,2.5+.441*i,.525*side,1.037,.09,.051,c);
                d.box(.525*side,2.5+.441*i,0,.051,.09,1.036,c);
                d.box(.462*i,2.5,.524*side,.083,.794,.052,IVORY);
                d.box(.524*side,2.5,.462*i,.052,.794,.083,IVORY);
            }
        }
        double w=step(age,1,22);
        d.push(0,6.618,0).scale(max(.002,w));
        d.box(0,1.731,0,.163,3.74,.163,0xf09f28);
        for(int i=0;i<23;i++){
            double x=.327*sin(t*.131-i*.427)*i/22.,y=.224*sin(t*.122-i*.32)-.019*i;
            double h=(i<15?1.432:1.443-.146*(i-14));
            d.box(x,2.362+y,-i*.181,.149,h,.232,i%6<2?0xe66d20:c);
            d.box(x,2.362+y+h*.5,-i*.181,.173,.124,.237,IVORY);
            d.box(x,2.362+y-h*.5,-i*.181,.173,.124,.237,INK);
        }
        glint(d,0,3.653,0,.463+.126*sin(t*.248),FLASH);
        d.pop();
        for(int i=0;i<14;i++){
            double q=t*.0294+i*.387;
            double f=q-floor(q);
            double a=f*6.282+i*1.71;
            double r=.137*sin(PI*f);
            d.box(.987*cos(a),2.478+f*4.853,.929*sin(a),r,r,r,i%2==0?c:IVORY);
        }
        d.pop();
    }

    // The little schools never leave both reaches of the river empty.
    // Nets, floats and flowering weeds cling to the foot of the wall.
    static void bank(FairPaint d,int k,double t,int detail){
        for(int a=0;a<2;a++){
            // Parallel to the long bank, +z towards the outside.
            d.push(0,0,0);
            if(a==1)d.yaw(PI/2);
            for(int i=0;i<3;i++){
                double beat=t*.0181+i*2.126+a*1.774;
                double u=(a==1?4.25:-4.25)+25.69*sin(beat);
                double z=31+3.673*cos(beat);
                double face=atan2(25.69*cos(beat),-3.673*sin(beat));
                d.push(u,0,z).yaw(face);
                for(int j=0;j<(detail==0?2:5);j++){
                    double w=t*.126+i*2.33-j*.766;
                    double v=.543+.456*sin(j*1.097);
                    double dx=sin(j*2.68)*1.345+.216*sin(w*.51);
                    double dz=-j*.861-.461*sin(j*3.177);
                    double lift=pow(max(0,cos(w)),3)*v;
                    d.push(dx,.037+lift,dz).tip(1.54*sin(w)*sqrt(lift)).scale(.754+.251*cos(j*2.03));
                    fry(d,(k+(j==4?1:0))%4,t+j*9,false);
                    d.pop();
                    if(detail>0)for(int side:SIDE)
                        d.line(dx,.049,dz,dx+.249*side,.056,dz-.589,.026,0x8ce3ee);
                }
                d.pop();
            }
            for(int i=-21;i<=18;i+=6){
                boolean rack=(i+21)%12==0;
                double w=t*.067+i;
                d.push(i,.103,22.618);
                d.box(0,.745,0,.366,1.387,.171,rack?0xb65f27:0x315a5f);
                d.box(0,1.362,.031,.437,.217,.283,0xffbf39);
                d.box(0,.136,.024,.411,.271,.244,0x522825);
                if(i+6<=21){
                    var p=d.pos(0,.946,.138);
                    for(int j=1;j<=12;j++){
                        double s=j/12.,f=sin(s*PI);
                        var q=d.pos(6*s,.946-f*.783,.138+.213*f);
                        d.thread(p,q,.038,0x9c572f);
                        if(j%3==0 && j<=9){
                            d.box(6*s,.946-f*.783,.138+.213*f,.193,.217,.169,j==6?FLASH:IVORY);
                        }
                        p=q;
                    }
                }
                if(detail>0 && rack){
                    for(int j=0;j<6;j++){
                        double x=1.47+.495*j,z=.719+.417*cos(j*2.79);
                        double y=.023*sin(w+j*2.17)-.019;
                        d.push(x,y,z).yaw(.176*sin(w)+j*2.42).lean(.037*cos(w+j));
                        oval(d,j%2==0?0x358f64:0x307568,0,0,0,.331,.047,.462,6);
                        if(j==3 || j==5){
                            for(int h=0;h<6;h++){
                                d.yaw(PI/3);
                                d.push(.102,.089,0).lean(.415);
                                d.box(.023,0,0,.278,.071,.131,h%2==0?IVORY:accent(k));
                                d.pop();
                            }
                            d.box(0,.124,0,.173,.184,.157,FLASH);
                        }
                        d.pop();
                    }
                }
                d.pop();
            }
            d.pop();
        }
    }

    static void school(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double now=mc.level.getGameTime()+f;
        for(var p:mc.level.players()){
            long end=SailBook.rescue(p);
            if(end<=now || p.isSpectator() || !p.isInWater() || !p.isAlive() || p.isInvisible())continue;
            var pos=p.getPosition(f);
            if(eye.pos.distanceToSqr(pos)>38*38 || !eye.cullFrustum.isVisible(p.getBoundingBox().inflate(3)))continue;
            boolean pilot=mc.getCameraEntity()==p && eye.isFirstPerson;
            boolean wet=p.isSwimming();
            var stack=c.poseStack();
            stack.pushPose();
            var v=pos.subtract(eye.pos);
            stack.translate(v.x,v.y,v.z);
            c.submitNodeCollector().order(2).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                for(int i=0;i<4;i++){
                    double a=now*.054+PI*i*.5;
                    double r=pilot?2.174:1.573;
                    double h=(pilot?-v.y-.457:wet?.319:.866)+.283*sin(a*1.417+1.71*i);
                    d.push(r*sin(a),h,r*cos(a)).yaw(a+PI*.5).tip(-.274*cos(a*1.417+1.71*i))
                        .scale(.851*step(end-now,0,45));
                    if(pilot)young(d,i,now-i*5,i==3);
                    else fry(d,i,now-i*5,i==3);
                    for(int j=0;j<4;j++){
                        double z=-.433-j*.212;
                        double w=.061+.035*sin(now*.183-j);
                        d.box(.127*z*z,.088*sin(z+now*.137),z,w,w,w,accent(i));
                    }
                    d.pop();
                }
            });
            stack.popPose();
        }
    }
}
