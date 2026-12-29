package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.SaucerTray;
import dev.wildercord.folk.SaucerTray.Frame;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** The light and pose are sampled once for everyone looking at a tray.
 * Beads of steam, ear impressions, pleats and shutters change on the
 * same accepted beats as the host's movements. No inventory renderer. */
final class SaucerPaint {
    private SaucerPaint(){}
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private static final int DARK=0x241930,WOOD=0x783338,LEAF=0x3d8078,GOLD=0xf7b658,
        BONE=0xffedcc,PEARL=0xe3f6ff,MILK=0xffefc6,HONEY=0xfeae50,RYE=0xbf622f,
        BROWN=0x682b1e,BLUE=0x243567,SKY=0x5897ba,ROSE=0xe15c72,LILAC=0xa375df;
    private static final int[] BOTH={-1,1},CLOTH={0x204964,0x984523,0x872c4c,0x39305c};
    private static final int[] DISH={0x802d43,0xedd8a3,0xf48c27,0xbe2b42,0xf2bb67,0xb64124,0xfed555,0xf2bba2};

    static void submit(LevelRenderContext context,Player host){
        var tray=SaucerTray.frame(host);
        if(tray==null)return;
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(level==null || tray.patch().dimension()!=level.dimension() || !tray.active(level.getGameTime()))return;
        var view=context.levelState().cameraRenderState;
        var eye=view.pos;
        var at=tray.patch().pos();
        double x=at.getX()+.5,y=at.getY()+tray.lift(),z=at.getZ()+.5,dist=eye.distanceToSqr(x,y,z);
        if(dist>22*22 || !view.cullFrustum.isVisible(new AABB(at)) || SaucerTray.floor(level,at)!=tray.lift())return;
        int light=LightCoordsUtil.pack(max(5,level.getBrightness(LightLayer.BLOCK,at)),level.getBrightness(LightLayer.SKY,at));
        double time=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var stack=context.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->{
            var d=new FairPaint(pose,out,true);
            d.lit(light);
            draw(d,tray,time,dist<10*10,light);
        });
        stack.popPose();
    }

    private static void draw(FairPaint d,Frame f,double time,boolean near,int light){
        double age=time-f.start(),beat=time-f.pulse(),a=step(beat,0,5);
        double open=step(age,0,6)*(f.end()<0?1:1-step(time-f.end(),42,54));
        if(open<.01)return;
        d.yaw(PI*.5*f.side()).scale(open);
        board(d,f.kind(),near);
        if(f.end()>=0 && f.serving()){
            double n=.70+.30*a;
            if(f.pair())for(int s:BOTH){
                d.push(.21*s,.061,0).scale(.82*n);meal(d,f,near,age);d.pop();
            }else{
                d.push(0,.061,0).scale(n);meal(d,f,near,age);d.pop();
            }
            return;
        }
        d.push(0,.061,0);
        int i=f.phase();
        switch(f.kind()){
            case 0->tea(d,f,near,age,a);
            case 1->loaf(d,i,a,near);
            case 2->fan(d,max(0,i-1)+a,i,near);
            default->lamp(d,i,a,age,near,light);
        }
        d.pop();
    }

    private static void board(FairPaint d,int k,boolean near){
        d.box(0,.021,0,.78,.033,.546,WOOD);
        d.box(0,.044,0,.813,.019,.594,DARK);
        d.patch(0,.055,0,.761,.544,GOLD);
        d.patch(0,.057,0,.739,.522,CLOTH[k]);
        for(int s:BOTH){
            d.box(0,.052,s*.294,.802,.042,.021,WOOD);
            d.box(s*.402,.055,0,.023,.05,.57,WOOD);
            d.box(s*.431,.067,0,.043,.024,.185,GOLD);
            if(!near)continue;
            d.patch(0,.074,s*.294,.717,.007,GOLD);
            for(int t:BOTH){
                d.box(s*.365,.073,t*.266,.066,.016,.055,GOLD);
                d.box(s*.365,.081,t*.266,.018,.011,.018,LEAF);
            }
        }
    }

    /** Faceted, flared bowl with separate outside, rim and liquid. */
    private static void bowl(FairPaint d,double r,double h,int glaze,int soup,boolean near){
        int count=near?16:8;
        for(int i=0;i<count;i++){
            double a=2*PI*i/count,b=2*PI*(i+1)/count;
            double x=sin(a)*r,z=cos(a)*r,u=sin(b)*r,v=cos(b)*r;
            int shade=tone(glaze,(int)(207+40*cos(a+.72)));
            var left=d.pos(x,h,z);var right=d.pos(u,h,v);
            d.panel(d.pos(x*.50,0,z*.50),d.pos(u*.50,0,v*.50),right,left,shade);
            var inside=d.pos(x*.87,h*.95,z*.87);var other=d.pos(u*.87,h*.95,v*.87);
            d.panel(left,right,other,inside,i%5==0?BONE:GOLD);
            var middle=d.pos(0,h*.95,0);
            d.panel(inside,other,middle,middle,soup);
        }
        if(near)d.patch(-r*.44,h*.954,r*.20,.05,.012,brighten(soup,110));
    }

    private static void vapour(FairPaint d,double age,double y){
        for(int i=0;i<4;i++){
            double a=(age*.019+.25*i)%1;
            double x=(i%2==0?-.036:.048)+sin(a*6+i)*.025,w=.018*(1-a)+.004;
            d.box(x,y+a*.165,sin(i)*.035,w,.021*(1-a)+.003,w,0xffedda);
        }
    }
    private static void tea(FairPaint d,Frame f,boolean near,double age,double turn){
        double r=f.second()?.213:.174;
        d.box(0,.012,0,.352,.024,.354,PEARL);
        d.push(0,.026,0).yaw(f.phase()==0?0:PI*(f.phase()>1?1:turn));
        bowl(d,r,.126,BLUE,0x643124,near);
        d.box(0,.065,r*.771,.054,.062,.025,PEARL);
        d.box(.021,.074,r*.846,.038,.034,.009,BLUE);
        if(near){
            d.patch(.037,.121,0,.075,.061,PEARL);
            d.patch(.053,.123,-.009,.064,.043,0x643124);
            d.line(-.013,.039,r*.641,-.064,.118,r*.921,.005,GOLD);
            if(f.phase()==0)vapour(d,age,.134);
        }
        d.pop();
        d.push(-.285,.013,0).yaw(-.15);
        d.box(0,0,0,.017,.016,.315,GOLD);
        d.box(0,.005,.136,.059,.014,.066,SKY);
        d.pop();
    }

    private static void loaf(FairPaint d,int phase,double a,boolean near){
        d.box(0,.046,.04,.48,.092,.258,RYE);
        d.box(0,.097,.033,.419,.042,.212,HONEY);
        for(int s:BOTH){
            int turn=s<0?1:2;
            double bend=phase<turn?0:phase==turn?a:1;
            d.push(.21*s,.010,-.077).yaw(-s*.38).tip(.32*(1-bend));
            d.box(0,.041,0,.157,.082,.213,RYE);
            d.box(0,.091,0,.129,.042,.165,phase==turn-1?BONE:HONEY);
            d.box(0,.085,-.084,.095,.043,.071,BROWN);
            if(bend>0)d.box(0,.114,0,.055*bend,.011,.047*bend,BROWN);
            d.pop();
            if(phase>=3)d.box(s*.061,.119,.062,.041,.007,.048,BROWN);
            if(near)for(int j=0;j<3;j++)
                d.patch(s*(.115+.023*j),.12,.035*j,.011,.025,MILK);
        }
    }
    private static void fan(FairPaint d,double t,int phase,boolean near){
        double progress=phase==0?0:min(3,t);
        double rise=progress<=1?progress:progress<=2?2-progress:progress-2;
        double width=.38+.237*progress;
        int strips=near?16:8;
        d.push(0,.012,.201).tip(.12+.49*rise);
        for(int i=0;i<strips;i++){
            double a=-width+width*2*i/strips,b=a+width*2/strips;
            double x=sin(a),z=-cos(a),u=sin(b),v=-cos(b);
            double y=(i&1)==1?.022:.008,q=.030-y;
            d.panel(d.pos(x*.089,y,z*.089),d.pos(u*.089,q,v*.089),d.pos(u*.413,q,v*.413),d.pos(x*.413,y,z*.413),
                (i&1)==1?ROSE:0xf3a798);
            d.line(x*.382,y+.003,z*.382,u*.382,q+.003,v*.382,.014,GOLD);
            if(near){
                d.line(0,0,0,x*.391,y+.005,z*.391,.005,BONE);
                if((i&3)==2)d.box(x*.318,y+.008,z*.318,.032,.014,.031,PEARL);
            }
        }
        d.box(0,.01,0,.071,.034,.077,GOLD);
        d.box(0,.031,0,.029,.012,.029,LEAF);
        d.pop();
    }
    private static void lamp(FairPaint d,int phase,double a,double age,boolean near,int light){
        double travel=phase==0?0:phase==1?-a:phase==2?-1+2*a:1;
        d.box(0,.021,0,.30,.042,.244,DARK);
        d.lit(LightCoordsUtil.FULL_BRIGHT);
        d.box(0,.142,0,.22,.206,.18,0xffc45e);
        d.box(0,.149,.094,.117,.147,.014,BONE);
        d.lit(light);
        for(int s:BOTH)d.box(.119*s,.152,0,.02,.229,.205,WOOD);
        d.box(0,.26,0,.298,.029,.251,DARK);
        d.box(0,.287,0,.224,.032,.209,LILAC);
        d.box(0,.315,0,.061,.034,.066,GOLD);
        d.push(.077*travel,.142,.124).yaw(-.22*travel);
        d.box(0,0,0,.162,.207,.016,BLUE);
        d.box(-.058,.107,0,.037,.044,.016,DARK);
        d.box(.056,.103,0,.045,.035,.016,DARK);
        if(near){
            double blink=.015*(.19+.81*min(1,abs(sin(age*.035))*6));
            d.lit(LightCoordsUtil.FULL_BRIGHT);
            for(int s:BOTH)d.box(.031*s,.029,.012,.022,blink,.01,MILK);
            d.lit(light);
            d.box(.056,.112,.009,.011,.019,.011,WOOD);
        }
        d.pop();
    }
    private static void meal(FairPaint d,Frame f,boolean near,double age){
        int index=f.kind()*2+(f.second()?1:0);
        bowl(d,.185,.123,CLOTH[f.kind()],DISH[index],near);
        if(near){
            for(int i=0;i<5;i++){
                double a=2*PI*i/5;
                d.box(sin(a)*.102,.121,cos(a)*.102,.034,.014,.031,i%2==1?LEAF:PEARL);
            }
            vapour(d,age,.139);
        }
    }
}
