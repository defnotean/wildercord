package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.Waypost;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LaneStock.*;

/** One suspended sign for each trade district. Landmarks are visible
 * at the far end of the street. The fine work is local to a corner. */
public final class CornerView {
    private CornerView(){}
    private static final int[] TWO={-1,1};
    private static final int[] SILK={0xb41a39,0xed5621,0x921558,0xfba91f};
    private static final Identifier BLANK=Wildercord.id("textures/entity/aura/haze.png");

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null || level.dimension()!=Level.OVERWORLD)return;
        var bill=Playbill.watching(mc.player);
        if(bill==null)return;
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        var o=bill.origin();
        int cx=Waypost.nearest((int)floor(eye.x)-o.getX());
        int cz=Waypost.nearest((int)floor(eye.z)-o.getZ());
        double t=level.getGameTime()%95200+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        long day=level.getOverworldClockTime();
        boolean night=Playbill.night(day);
        YardBadge.submit(context,level,o,BLANK,night);
        for(int u=cx-48;u<=cx+48;u+=48)for(int v=cz-48;v<=cz+48;v+=48){
            var site=Waypost.at(u,v);
            if(site==null)continue;
            var mark=o.offset(u,10,v);
            double x=mark.getX()+.5,y=o.getY(),z=mark.getZ()+.5;
            double r=eye.distanceToSqr(x,y+7,z);
            if(r>69*69 || !camera.cullFrustum.isVisible(new AABB(x-6,y+2,z-6,x+6,y+16,z+6))
                    || !level.hasChunkAt(mark) || !level.getBlockState(mark).is(Blocks.SEA_LANTERN))continue;
            boolean near=r<900;
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            double dx=eye.x-x,dz=eye.z-z;
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(BLANK),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                for(int f=0;f<4;f++){
                    double depth=switch(f){case 0->dz;case 1->dx;case 2->-dz;default->-dx;};
                    if(depth<1.81 && !near)continue;
                    d.push(0,0,0).yaw(f*PI/2);
                    if(depth>1.81 || near && site.ward()!=0){
                        d.push(0,0,3.566);
                        switch(site.ward()){
                            case 0 -> dial(d,day,t,near);
                            case 1 -> blossoms(d,t+f*83,near,site.cut());
                            case 2 -> silk(d,t+f*97,near,site.cut());
                            case 3 -> wheel(d,t+f*19,near);
                        }
                        d.pop();
                    }
                    if(near)for(int s:TWO)plaque(d,s,site.ward());
                    d.pop();
                }
            });
            stack.popPose();
        }
    }

    private static void plaque(FairPaint d,int s,int ward){
        d.push(s*3,3.5,3);
        int ink=switch(ward){case 0->BLACK;case 1->BLUE;case 2->RED;default->TEAL;};
        for(int k:TWO){
            d.box(0,0,k*.505,.956,.68,.037,DARK);
            d.box(0,0,k*.518,.901,.606,.041,GOLD);
            d.box(0,0,k*.537,.838,.52,.039,ink);
            d.push(0,0,k*.579).yaw(s>0?0:PI);
            d.box(.064,0,0,.454,.069,.054,WAX);
            for(int j:TWO){
                d.push(-.17,.057*j,0).lean(.589*j);
                d.box(0,0,0,.172,.065,.057,WAX);
                d.pop();
            }
            d.box(.262,0,0,.034,.208,.046,GOLD);
            d.pop();
        }
        d.pop();
    }

    private static void spoke(FairPaint d,double t,double length,double w,double z){
        d.push(0,0,z).lean(-t);
        d.box(0,length*.373,0,w,length*1.195,.097,DEEP);
        d.box(0,length*.416,.05,w*.396,length*1.003,.039,COPPER);
        d.push(0,length*.85,.062).lean(PI/4);
        d.box(0,0,0,w*1.192,w*1.192,.079,BLACK);
        d.pop();d.pop();
    }

    private static void gear(FairPaint d,double x,double y,double r,double turn,int n){
        d.push(x,y,.012).lean(turn).scale(r);
        hoop(d,0,0,0,.821,.139,COPPER);
        for(int i=0;i<n;i++){
            d.push(0,0,0).lean(2*PI*i/n);
            d.box(0,.86,0,.152,.229,.177,GOLD);
            if(i%3==0)d.box(0,.386,0,.113,.729,.116,OXIDE);
            d.pop();
        }
        d.box(0,0,0,.314,.31,.219,GOLD);
        d.pop();
    }
    private static void dial(FairPaint d,long clock,double time,boolean near){
        d.push(0,9.196,.127);
        double hour=floorMod(clock,24000)/1000.+6;
        d.push(0,0,0).tip(PI/2);
        turn(d,24,OXIDE,-.279,0,-.271,2.113,.039,2.147,.111,2.081);
        turn(d,24,GOLD,.111,2.082,.179,1.914,.183,1.813);
        turn(d,24,WAX,.184,1.813,.197,0);
        d.pop();
        hoop(d,0,0,.217,1.891,.096,BLACK);
        if(near){
            for(int s:TWO){
                gear(d,2.024*s,.731,.623,time*.013*s,12);
                gear(d,2.147*s,-.331,.526,-time*.015*s,12);
                d.box(2.319*s,1.779,-.043,.143,.729,.243,COPPER);
                d.box(1.523*s,2.084,-.046,1.761,.139,.246,COPPER);
                d.box(2.328*s,2.067,0,.264,.246,.338,GOLD);
            }
        }
        for(int i=0;i<12;i++){
            d.push(0,0,.238).lean(i*PI/6);
            d.box(0,1.514,0,i%3==0?.127:.069,i%3==0?.422:.223,.087,DARK);
            d.box(0,1.975,.012,.083,.082,.076,CANDLE);
            if(near)for(int j=1;j<=4;j++){
                d.push(0,0,.014).lean(j*PI/30);
                d.box(0,1.716,0,.031,.116,.032,OXIDE);
                d.pop();
            }
            d.pop();
        }
        spoke(d,hour*PI/6,1.071,.157,.364);
        spoke(d,hour*2*PI,1.487,.093,.472);
        d.push(0,0,.534).tip(PI/2);
        turn(d,10,GOLD,0,.189,.152,.162,.211,0);d.pop();
        d.push(0,-1.934,-.053).lean(.344*sin(time*PI/25));
        d.box(0,-.615,0,.074,1.26,.087,COPPER);
        hoop(d,0,-1.271,0,.27,.099,GOLD);
        d.box(0,-1.275,0,.194,.197,.165,CANDLE);
        d.pop();d.pop();
    }

    private static void blossoms(FairPaint d,double t,boolean near,int cut){
        d.push(0,10.79,.073);
        d.box(0,-.491,0,.079,1.179,.084,BLACK);
        for(int s:TWO){
            d.line(2.891*s,.38,0,.901*s,-1.31,0,.036,OXIDE);
            if(near){
                for(int k=0;k<4;k++){
                    d.push(2.655*s-.487*s*k,.177-k*.415,0);
                    hoop(d,0,0,0,.103,.039,GOLD);d.pop();
                }
            }
        }
        d.push(0,-2.377,0).lean(.138*sin(t*.021));
        hoop(d,0,0,0,1.428,.084,COPPER);
        for(int j=0;j<8;j++){
            double h=(j&1)==0?1.644:1.014;
            d.push(0,0,0).lean(j*PI/4);
            d.panel(d.pos(0,h,0),d.pos(-.207,.274,0),d.pos(0,.047,.187),d.pos(0,.571,.174),GOLD);
            d.panel(d.pos(0,.571,.174),d.pos(0,.047,.187),d.pos(.207,.274,0),d.pos(0,h,0),CANDLE);
            d.pop();
        }
        d.push(0,0,.142).tip(PI/2);
        turn(d,10,GOLD,-.06,.332,.123,.294,.19,0);
        d.pop();
        d.pop();d.pop();
        for(int s:TWO){
            for(int j=0;j<(near?7:3);j++){
                double x=(1.287+j*.381)*s,h=1.49+.639*cos(j*1.79+cut+s)+j*.34;
                d.push(x,11.923+cos(j*2.401)*.384,j%3==0?.637:1.028).lean(.084*sin(t*.044+3*j));
                d.box(0,.387,-.486,.269,1.491,.807,0x295b21);
                d.box(0,-h*.5,.09,.057,h,.073,0x577329);
                for(int k=0;k<(near?9:5);k++){
                    double ratio=k/(near?8.:4.);
                    double w=.482-.259*ratio;
                    int color=ratio<.31?k==0?0x417829:0x81912c:k==8?0xffd2fe:k%2==0?0xd896fc:0x853da5;
                    d.push(.121*sin(k*4.372),-h*ratio,.238+.112*cos(k)).lean(k*.579);
                    d.box(0,0,0,w,w,w*.934,color);
                    if(near && ratio>.31)d.box(-w*.25,-w*.27,w*.372,w*.621,w*.61,w*.426,brighten(color,73));
                    d.pop();
                }
                d.pop();
            }
        }
    }

    private static double bow(double u){return 10.644-1.627*(1-u*u);}
    private static void silk(FairPaint d,double t,boolean near,int cut){
        int c=SILK[cut];
        int segments=near?36:18;
        for(int j=0;j<segments;j++){
            double step=2./segments;
            double u=j*step-1,v=u+step,mid=(u+v)*.5;
            double y=bow(u),z=bow(v);
            double wind=.095*sin(u*6+t*.064)+.107;
            double bent=.095*sin(v*6+t*.064)+.107;
            int shade=tone(c,(int)(220+32*cos(mid*21)));
            for(int i=0;i<6;i++){
                double a=i==0?0:i==1?.144:i==2?.263:i==3?1.223:i==4?1.346:1.528;
                double b=i==0?.144:i==1?.263:i==2?1.223:i==3?1.346:i==4?1.528:1.626;
                int ink=i==0 || i==5?GOLD:i==3?COPPER:i==2?shade:tone(c,161);
                var p=d.pos(u*3,y-a,.027+a*wind);
                var q=d.pos(u*3,y-b,.027+b*wind);
                var r=d.pos(v*3,z-b,.027+b*bent);
                var s=d.pos(v*3,z-a,.027+a*bent);
                d.panel(p,q,r,s,ink);
                d.panel(s,r,q,p,tone(ink,162));
            }
            if(j%2==0 || !near){
                d.push(u*3,y-1.63,.035+1.62*wind).tip(-.109+wind);
                d.box(0,-.14,0,.058,.282,.057,ASH);
                d.box(0,-.312,0,.094,.132,.081,GOLD);
                d.pop();
            }
            if(near && j%3==1){
                double h=bow(mid)-.745;
                d.push(mid*3,h,.118+wind*.756).lean(PI/4);
                d.box(0,0,0,.299,.299,.052,GOLD);
                d.box(0,0,.04,.183,.183,.052,OXIDE);
                d.box(0,0,.076,.092,.092,.037,CANDLE);
                d.pop();
            }
        }
        for(int s:TWO){
            d.push(s*3,8.46,.908);
            d.box(0,0,0,.639,.126,.642,GOLD);
            d.line(0,0,0,-.017*s,2.16,-.78,.053,ASH);
            d.box(0,-.621,0,.081,1.231,.061,BLACK);
            d.push(0,-1.614,0);
            d.box(0,0,0,.448,.649,.414,CANDLE);
            for(int k:TWO)d.box(0,.348*k,0,.547,.122,.537,OXIDE);
            d.pop();d.pop();
        }
    }

    private static void wheel(FairPaint d,double t,boolean near){
        for(int s:TWO){
            d.line(s*3,14.68,0,s*.576,9.48,0,.052,ASH);
            d.line(s*3,14.692,0,-s*.92,9.49,.35,.032,OAK);
            d.push(3*s,10.419,0);
            for(int i=0;i<5;i++)d.box(0,.092*i,-.508,1.085,.077,1.094,i%2==0?ASH:COPPER);
            d.pop();
        }
        d.push(0,9.534,.473).lean(sin(t*.025)*.246);
        hoop(d,0,0,0,1.802,.302,OAK);
        hoop(d,0,0,.181,1.741,.074,GOLD);
        for(int i=0;i<8;i++){
            d.push(0,0,0).lean(i*PI/4);
            d.box(0,1.217,0,.132,2.373,.151,OAK);
            d.box(0,2.082,0,.194,.489,.21,ASH);
            d.box(0,2.356,0,.246,.184,.244,OXIDE);
            d.box(0,1.66,0,.292,.398,.471,COPPER);
            d.box(0,1.66,.25,.103,.113,.088,CANDLE);
            if(near)for(int s:TWO){
                d.box(0,.953+.299*s,0,.204,.3,.184,ASH);
                d.box(0,1.642+s*.223,0,.214,.084,.215,GOLD);
            }
            d.pop();
        }
        d.push(0,0,0).tip(PI/2);
        turn(d,14,OAK,-.137,.392,.151,.426,.265,.35);
        turn(d,14,GOLD,.265,.35,.288,.26,.363,.211,.367,0);
        d.pop();d.pop();
        d.push(1.698,7.015,.039).lean(.121*sin(t*.052));
        d.box(0,1.026,0,.066,2.133,.067,BLACK);
        turn(d,12,GOLD,0,0,0,.18,-.17,.251,-.493,.267,-.677,.409,-.79,.487,-.812,.449);
        rim(d,-.733,.489,.074,.033,COPPER,12);
        d.box(0,-.793,0,.123,.271,.118,OXIDE);d.pop();
    }
}
