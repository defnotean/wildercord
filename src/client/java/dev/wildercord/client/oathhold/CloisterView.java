package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.Daybreak;
import dev.wildercord.world.sites.oathhold.AbbeyLinen;
import dev.wildercord.world.sites.oathhold.WashCourt;
import dev.wildercord.world.sites.oathhold.FrostPear;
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


/** Split the two long wings into small visible bays. The world owns
 * the walls, desks, wash house, trees and beds. Only the light moving
 * parts and the contents of a visitor's desk are drawn here. */
public final class CloisterView {
    private CloisterView(){}
    private static final Identifier BLANK=Wildercord.id("textures/entity/aura/haze.png");
    private static final int[] BOTH={-1,1};
    static final int MILK=0xfff4dc,TRIM=0xf6c489;
    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null || level.dimension()!=Level.OVERWORLD)return;
        var bill=Playbill.watching(mc.player);
        if(bill==null)return;
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        var o=bill.origin().offset(0,0,-580);
        if(abs(eye.z-o.getZ())>103 || abs(abs(eye.x-o.getX())-85)>77)return;
        double t=level.getGameTime()%36000+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int pages=Daybreak.pages(mc.player);
        boolean night=Playbill.night(level.getOverworldClockTime());
        for(int s:BOTH){
            var mark=o.offset(s*89,6,0);
            if(!level.hasChunkAt(mark) || !level.getBlockState(mark).is(Blocks.SEA_LANTERN))continue;
            double x=o.getX()+s*85+.5,y=o.getY(),z=o.getZ()+.5;
            var box=new AABB(x-11,y,z-40,x+11,y+17,z+40);
            if(!camera.cullFrustum.isVisible(box))continue;
            double u=(eye.z-z)*s,v=(x-eye.x)*s,dy=eye.y-y;
            boolean arcade=s==1 && abs(u-WashCourt.LINE-4)<29 && abs(v-7)<27 && dy<23
                && WashCourt.strung(level,o);
            double pear=eye.distanceToSqr(x-FrostPear.ROW,y+4,z+FrostPear.ROOT);
            int hooks=s==1 && pear<29*29?FrostPear.hooks(level,o):0;
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(BLANK),(pose,ink)->{
                var d=new FairPaint(pose,ink);
                boolean east=s==1;
                d.stallLight(night);
                d.push(0,0,0).yaw(-PI*s/2);
                boolean close=abs(u)<41 && abs(v)<30 && dy<24;
                if(abs(u)<55 && dy<41){
                    apron(d,east,t,close);
                    if(close){
                        if(east)basketOfWool(d,pages,t);
                        else stamps(d,pages);
                        stove(d,east,t);
                    }
                }
                for(int j=0;j<3;j++){
                    int a=j*14-18;
                    if(abs(u-a-4)>37 || abs(v-7)>33 || dy>26)continue;
                    DryingLine.show(d,a,east,t,abs(u-a-4)<20 && abs(v-7)<17);
                }
                if(arcade){
                    DryingLine.show(d,WashCourt.LINE,true,t,abs(u-WashCourt.LINE-4)<18 && abs(v-7)<15);
                    if(abs(u+29)<14 && abs(v-4)<12)rack(d,-29,2,4);
                }
                if(east && u>2 && u<61 && v>-32 && dy<23)DryingLine.honey(d,t,night);
                if(hooks!=0)PearBough.show(d,hooks,t,pear<16*16);
                if(abs(u+30)<30 && dy<23 && abs(v)<30){
                    if(east)wash(d,t,pages);
                    else DryingLine.type(d,t);
                }
                d.pop();
            });
            stack.popPose();
        }
    }
    private static void apron(FairPaint d,boolean east,double t,boolean close){
        for(int i=-15;i<=15;i+=6){
            d.push(i,7.495,-.465);
            d.box(0,.467,0,5.019,.108,.156,ASH);
            d.box(0,-.469,0,5.019,.083,.172,MILK);
            d.box(0,-.658,.024,5.887,.153,.177,OXIDE);
            for(int j=-2;j<=2;j++){
                d.push(j,0,.033);
                d.box(0,0,0,.931,.8,.035,east?BLUE:0x165952);
                for(int s:BOTH){
                    d.line(-.322,0,.042,0,s*.337,.042,.036,TRIM);
                    d.line(0,s*.337,.042,.322,0,.042,.036,MILK);
                }
                if(close){
                    d.box(0,0,.064,.105,.278,.035,GOLD);
                    d.box(0,.021,.073,.29,.087,.032,MILK);
                }
                d.pop();
            }
            d.pop();
            if(!close)continue;
            for(int s:BOTH){
                double x=i+s*2.46;
                d.push(x,10.23,-.45).lean(s*.15);
                for(int k=0;k<4;k++){
                    d.tip(.062*sin(t*.05+k*.68));
                    d.box(0,-.283,0,.056,.61,.072,0x385632);
                    d.push(.127*(k%2==0?1:-1),-.366,.127).lean(k%2==0?-1:1);
                    d.box(0,0,0,.21,.472,.239,0x6d942c);
                    d.box(0,-.086,.151,.136,.328,.064,0xc2ce52);
                    d.pop();
                    d.push(0,-.503,0);
                }
                for(int k=0;k<4;k++){
                    double w=.317-.058*k;
                    d.box(.041*cos(k),-.193*k-.179,.146,w,.233,w,k<2?0xcda4ef:0x8264ce);
                    d.box(.053*s,-.193*k-.112,.114+w*.574,.077,.11,.043,MILK);
                }
                for(int k=0;k<5;k++)d.pop();
            }
            if(abs(i)!=15)continue;
            for(int s:BOTH){
                double x=i+s;
                d.box(x,4.411,-7.354,1.109,.864,.046,MILK);
                d.box(x,4.911,-7.39,1.271,.123,.128,OXIDE);
                d.box(x,4.31,-7.312,.238,.421,.063,east?RED:BLUE);
                d.box(x,4.441,-7.312,.488,.106,.068,east?RED:BLUE);
                d.push(x,4.628,-7.309).lean(PI/4);
                d.box(0,0,0,.174,.174,.052,COPPER);
                d.pop();
            }
        }
    }
    private static void label(FairPaint d,double x,int colour){
        d.box(x,1.539,-1.483,.874,.841,.05,OXIDE);
        d.box(x,1.539,-1.431,.807,.737,.076,GOLD);
        d.box(x,1.539,-1.372,.724,.65,.061,colour);
    }
    private static void rack(FairPaint d,double x,double y,double v){
        d.push(x,y,v);
        basket(d);
        d.push(0,.258,0);
        for(int j=-1;j<=1;j++){
            int c=j==0?MILK:j==-1?RED:WAX;
            d.push(j*.17,0,0).lean(-j*.215).scale(.511);
            bolt(d,c);
            d.pop();
        }
        d.pop();d.pop();
    }
    private static void basketOfWool(FairPaint d,int pages,double t){
        rack(d,4,2,-2);
        label(d,4,BLUE);
        for(int s:BOTH){
            d.line(4-.217*s,1.342,-1.311,4+.171*s,1.741,-1.311,.022,MILK);
            d.box(4+.18*s,1.752,-1.312,.107,.125,.032,GOLD);
        }
        d.box(4,1.521,-1.267,.158,.158,.033,RED);
        for(int i=0;i<3;i++){
            double h=2.083+i*.164;
            d.box(5,h,-2,.891,.169,.726,i==1?0xbedad5:MILK);
            d.box(5.203,h,-1.613,.086,.148,.022,i==1?BLUE:RED);
            d.box(5,h-.052,-1.62,.802,.016,.024,i==1?BLUE:TRIM);
        }
        d.push(2.892,2,-1.959);
        d.box(0,.041,0,.865,.068,.715,MILK);
        if((pages&Daybreak.MEND)==0){
            for(int i=0;i<3;i++){
                d.box((i-1)*.13,.078,-.05+i*.056,.149,.011,.237,OXIDE);
                d.box((i-1)*.13,.084,-.072+i*.056,.117,.011,.11,BLACK);
            }
        }else{
            d.box(-.039,.079,0,.491,.015,.48,RED);
            for(int i=-1;i<=1;i++)for(int s:BOTH)d.box(.128*i-.032,.097,.196*s,.084,.012,.019,MILK);
            d.push(-.026,.089,0).tip(-PI/2);
            sun(d,.136,8);d.pop();
        }
        d.pop();
    }

    private static void stamps(FairPaint d,int pages){
        for(int i=0;i<3;i++){
            int x=3+i;
            boolean set=AbbeyLinen.count(pages)>AbbeyLinen.stamp(i);
            label(d,x,set?0x117a57:DEEP);
            d.push(x,2,-2);
            turn(d,12,RUSSET,0,.356,.102,.322,.155,.168,.252,.125,.286,.165);
            rim(d,.081,.31,.052,.019,GOLD,12);
            d.push(0,set?-.158:.018,0);
            turn(d,10,BLACK,.203,.112,.363,.13,.421,.198,.512,.204,.583,.137,.583,0);
            rim(d,.487,.208,.107,.021,i==0?GOLD:i==1?0x56d2ef:RED,10);
            d.pop();
            d.push(0,-.439,.689);
            switch(i){
                case 0->{
                    d.box(0,-.129,0,.42,.062,.047,WAX);
                    d.box(0,.003,0,.294,.228,.042,GOLD);
                    d.box(0,.142,0,.182,.053,.04,WAX);
                    d.box(0,-.197,0,.065,.074,.04,GOLD);
                }
                case 1->{
                    for(int j=-3;j<=3;j++){
                        double h=.088*sin(j);
                        for(int z=0;z<2;z++)d.box(j*.076,h+.079-z*.157,0,.091,.072,.039,z==0?MILK:0x74e5ff);
                    }
                }
                default->{
                    d.box(0,0,0,.457,.398,.041,RED);
                    for(int s:BOTH)for(int k=-1;k<=1;k++)d.box(.125*k,.142*s,.027,.081,.028,.017,WAX);
                }
            }
            d.pop();d.pop();
        }

    }

    private static void stove(FairPaint d,boolean east,double t){
        d.push(-9,2.033,-3);
        d.box(0,-.546,.52,1.035,.876,.099,BLACK);
        d.box(0,-.592,.578,.923,.427,.041,0x922523);
        for(int i=-3;i<=3;i++){
            double h=.279+.148*cos(t*.367+i*2.81);
            d.box(i*.121,-.781+h*.5,.612,.127,h,.059,0xf45d22);
            d.box(i*.121,-.781+h*.253,.651,.111,h*.471,.038,CANDLE);
        }
        for(int s:BOTH)d.box(0,-.573+s*.234,.694,1.003,.073,.116,STEEL);
        pot(d,east?0x994423:STEEL,false);
        turn(d,12,east?0xc46321:0x345488,.52,.263,.521,0);
        d.line(0,.51,0,.371,.965,-.168,.037,ASH);
        for(int j=0;j<6;j++){
            double age=(t/56+j*.167)%1;
            double w=.027+.059*age;
            d.box(.159*cos(j+age*4),.663+age*.641,.158*sin(j*6+age*4),w,w,w,age<.6?MILK:SILVER);
        }
        d.box(0,2.704,.369,4.76,.096,.147,COPPER);
        for(int i=-2;i<=2;i++){
            d.push(.834*i,1.868,.281).yaw(.237*i);
            double r=.31-.063*(i%2);
            d.box(0,.536,0,.091,.653,.127,OXIDE);
            d.tip(PI/2);
            turn(d,14,i%2==0?0xe6843a:COPPER,-.156,.177,-.092,r,.098,r,.082,0);
            rim(d,.053,r,.097,.016,GOLD,14);
            d.pop();
        }
        d.push(-1,0,0).scale(.796);
        if(east)pie(d);else paper(d);
        d.pop();
        d.push(1,0,0).scale(.818);
        if(east)basket(d);else book(d,TEAL);
        d.pop();
        d.pop();
    }
    private static void wash(FairPaint d,double t,int pages){
        d.push(-25,2,3);
        if((pages&Daybreak.FLEECE)==0){
            d.box(0,.226,0,.711,.43,.661,MILK);
            d.box(0,.23,0,.104,.478,.714,RED);
            d.box(0,.23,0,.731,.466,.093,RED);
        }
        d.pop();
        d.push(-24,2,4);
        pail(d,true);d.pop();
        d.push(-31,2,-8);
        d.box(0,.978,.464,.326,.174,.373,COPPER);
        d.box(0,.697,.33,.154,.418,.139,0x6daada);
        for(int i=0;i<19;i++){
            double phase=t*.142+i*2.171;
            d.box(3.597*cos(i*7.181),.045+.037*cos(phase),2.683+1.372*sin(i*1.747),.188,.02,.061,0xbfe8ff);
        }
        d.pop();
    }
}
