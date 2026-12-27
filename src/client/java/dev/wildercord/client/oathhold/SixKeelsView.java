package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.SupperWare.*;
import static dev.wildercord.world.sites.oathhold.CrewSeat.*;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.FamilySupper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** The low street and high street face each other. Garlands end above
 * either side entrance, so the cross street is visible under the ropes.
 * No extra block entities, even in a loaded but unwatched festival. */
final class SixKeelsView {
    private SixKeelsView(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var cam=c.levelState().cameraRenderState;
        var eye=cam.pos;
        if(abs(eye.x-home.getX()+38)>277 || abs(eye.z-home.getZ()-16)>235)return;
        var level=mc.level;
        boolean night=Playbill.night(level.getOverworldClockTime());
        double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        RamBread.submit(c,mc,home,mat,t,night);
        CourtSilk.submit(c,mc,home,mat,t,night);
        int record=FamilySupper.page(mc.player);
        int call=(FamilySupper.next(record)+1)|(FamilySupper.served(record)<<6);
        for(int k=0;k<3;k++){
            boolean hall=k==1,oven=k==2;
            var origin=oven?home.offset(OVEN_X,0,OVEN_Z):hall?home.offset(HALL_X,16,HALL_Z):home.offset(KITCHEN_X,0,KITCHEN_Z);
            double x=origin.getX()+.5,y=origin.getY(),z=origin.getZ()+.5;
            double w=oven?5:10,l=oven?6:16;
            double dist=eye.distanceToSqr(x,y+5,z);
            if(dist>(oven?76*76:124*124) || !cam.cullFrustum.isVisible(new AABB(x-w,y,z-l,x+w,y+16,z+l)))continue;
            var marker=oven?origin.offset(-2,6,0):origin.offset(0,9,eye.z<z?-13:13);
            if(!level.getChunkSource().hasChunk(marker.getX()>>4,marker.getZ()>>4)
                    || !level.getBlockState(marker).is(Blocks.SEA_LANTERN))continue;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                if(oven)bakery(d,t,dist<29*29,night);
                else street(d,t,hall,dist<32*32,night,call);
            });
            stack.popPose();
        }
    }

    static void street(FairPaint d,double t,boolean hall,boolean fine,boolean night,int call){
        for(int s:SIDE){
            d.push(0,8.47,13*s).yaw(s>0?0:PI);
            gate(d,t+11*s,hall,fine,night);
            d.pop();
            // An apron at each working counter, with a scalloped
            // edge and a line of six differently coloured streamers.
            int j=s>0?3:0;
            for(int z=-12;z<=11;z++){
                if(abs(z)<3)continue;
                int boat=j+(z<=-8?0:z<0?1:2),ink=livery(boat);
                double b=hall?6:5;
                double drop=.49+.184*cos(z*PI*.5)+.041*sin(t*.125+z);
                d.box(3.461*s,b-.492*drop,z,.089,drop+.032,1.001,ink);
                d.box(3.438*s,b-drop,z,.12,.066,1,HONEY);
                if(fine){
                    d.push(3.37*s,b-.185,z).yaw(PI/2).lean(PI/4);
                    d.box(0,0,0,.222,.222,.041,INDIGO);
                    d.box(0,0,.024*s,.101,.101,.038,CANDLE);
                    d.pop();
                    if(z%2==0)tassel(d,ink,3.477*s,b-drop, z,.579,.161*sin(t*.096+z));
                }
            }

            for(int i=0;i<3;i++){
                int n=j+i;
                double v=row(i);
                d.push(6*s,2,v).yaw(-s*PI/2);
                badge(d,0,hall?2.91:2.13,.122,n,t,fine);
                if(hall)table(d,t+13*n,n,fine,call);
                else station(d,t+13*n,i,fine,night,(call&7)==i+1,s);
                d.pop();
            }
            for(int v:SIDE){
                if(hall)boat(d,s,v,fine);
                garland(d,t,s,v,hall,fine);
            }
            if(!hall){
                d.push(6*s,2,9).yaw(-s*PI/2);
                kettle(d,t+5*s,fine,night,(call&7)==4);
                d.pop();
            }else{
                d.push(6*s,2,9).yaw(-s*PI/2);
                for(int i=-1;i<=1;i++){
                    d.push(i*.731,0,.03);
                    wicker(d,t,fine,i==0,i+2);
                    d.pop();
                }
                d.pop();
            }
        }
    }

    /** A pair of gilded signs. Each is double sided, with the bowl
     * or the wheel suspended below the lintel at its true thickness. */
    private static void gate(FairPaint d,double t,boolean hall,boolean fine,boolean night){
        for(int sign:SIDE){
            for(int q:SIDE){
                d.push(0,0,.595*sign);
                bend(d,RIM,.269,0,1.177,0,3.542*q,-.167,0,5.77*q,-1.967,0,6.913*q,-1.972,0);
                bend(d,HONEY,.101,0,1.268,.106*sign,3.542*q,-.059,.106*sign,5.77*q,-1.873,.106*sign);
                for(int i=0;i<4;i++){
                    double x=(2.8+i*.864)*q,y=.131-.552*i;
                    plume(d,hall?CLARET:PEACOCK,GOLD,x,y,0,x+q*.87,y+.996,0,.681,.27*q,fine);
                }
                d.pop();
            }
            double h=.176*sin(t*.057+sign);
            d.push(5.681*sign,-1.261,0).lean(h);
            rod(d,BRASS,.105,0,0,0,0,-1.172,0);
            glow(d);
            oval(d,hall?CORAL:CRUMB,0,-1.582,0,.329,.632,.329,8);
            d.stallLight(night);
            rim(d,-1.17,.288,.124,.037,GOLD,8);
            rim(d,-2,.281,.128,.05,GOLD,8);
            if(fine)tassel(d,hall?CLARET:JADE,0,-2.016,0,.971,h*.3);
            d.pop();
        }

        if(hall){
            for(int s:SIDE){
                d.push(0,1.16,.856+.093*s).lean(s*.957);
                rod(d,RUSSET,.224,0,-4.71,0,0,3.263,0);
                d.box(0,-4.278,0,.3,.966,.326,GOLD);
                shard(d,CLARET,BRASS,0,2.33,0,0,5.386,0,1.041,.347,true);
                d.box(0,4.06,.227,.116,1.971,.088,HONEY);
                d.pop();
            }
            d.push(0,1.097,1.374).lean(.226*sin(t*.044));
            for(int j=0;j<10;j++){
                d.lean(PI/5);
                d.box(0,1.417,0,.179,2.75,.268,RUSSET);
                d.box(0,1.176,.142,.069,1.843,.036,COPPER);
                oval(d,CRUMB,0,2.577,0,.162,.356,.162,6);
            }
            halo(d,2.061,.352,24);
            halo(d,1.693,.078,24);
            d.push(0,0,.164);
            sun(d,1.036,10);
            d.pop();
            d.pop();
        }else{
            // Rounded base of the pot is clear of the road by six blocks.
            d.push(0,-2.126,0);
            turn(d,18,CAST,.027,0,.101,.81,.333,1.111);
            turn(d,18,RUSSET,.217,1,.521,1.447,1.413,1.729,1.994,1.601);
            rim(d,1.874,1.748,.31,.12,GOLD,18);
            rim(d,.511,1.479,.192,.069,BRASS,18);
            for(int s:SIDE){
                d.push(s*1.971,1.494,0).lean(s*.69);
                halo(d,.558,.167,12);
                d.pop();
                d.push(0,1.263,1.662*s).yaw(s<0?PI:0);
                sun(d,.683,9);
                d.pop();
            }
            d.push(0,1.924,.851);
            d.push(.641,.044,0).lean(-.542+.067*cos(t*.035));
            d.box(0,1.866,0,.269,3.821,.257,RUSSET);
            d.box(0,3.292,0,.329,.582,.311,GOLD);
            oval(d,PEACOCK,0,4.18,0,.496,.883,.234,9);
            oval(d,JADE,0,4.241,.167,.311,.594,.134,9);
            d.pop();
            glow(d);
            for(int i=-1;i<=1;i++){
                double a=t*.065+2*i;
                double x=i*.677-.407;
                stem(d,i<0?SILK:SNOWCAP,1,5,x,.03,0,.039,
                    x+.167*sin(a),.651,.014,.126,
                    x-.184*cos(a),1.295,-.021,.104,
                    x+.286*cos(a),2.017+.329*i,.051,.087,
                    x-.273,2.615+.293*i+.271*sin(a),.111,.017);
            }
            d.stallLight(night);
            d.pop();
            d.pop();
        }
    }

    private static void garland(FairPaint d,double t,int side,int end,boolean hall,boolean fine){
        double y=hall?9.08:8.176;
        rod(d,RUSSET,.167,6*side,y-2.343,2.94*end,6*side,y+.078,2.94*end);
        rod(d,BRASS,.14,6*side,y-2.216,12.47*end,6*side,y+2.257,12.47*end);
        oval(d,HONEY,6*side,y+2.276,12.47*end,.154,.274,.154,7);
        for(int j=0;j<10;j++){
            double a=j*.1,b=a+.1,f=a+.05;
            double m=sin(PI*f);
            double x=6*side,v=(2.9+f*9.6)*end;
            rod(d,RYE,.078,x,y+2.239*a-1.544*sin(a*PI),(2.9+a*9.6)*end,
                x,y+2.239*b-1.544*sin(PI*b),(2.9+b*9.6)*end);
            d.push(x,y+2.239*f-1.544*m,v).yaw(PI/2).tip(m*.21*sin(t*.083+j));
            // Triangular pennants flutter above the roof line.
            int color=livery((side>0?3:0)+(end>0?2:j<5?1:0));
            var l=d.pos(-.483,0,0);var r=d.pos(.483,0,0);
            var p=d.pos(-.364,-.668,.034);var q=d.pos(.364,-.668,.034);
            var point=d.pos(.05,-1.334,.171+.129*sin(t*.073+j));
            d.panel(l,p,q,r,color);d.panel(r,q,p,l,color);
            d.panel(p,point,q,p,color);d.panel(q,point,p,q,color);
            if(fine){
                d.thread(l,p,.027,LIGHT);
                d.thread(p,point,.024,LIGHT);
                d.thread(q,point,.024,LIGHT);
                d.thread(r,q,.027,LIGHT);
            }
            d.pop();
        }
    }

    private static void badge(FairPaint d,double x,double y,double z,int n,double t,boolean fine){
        int color=livery(n);
        // Punched bunting numbers show the seating order from either side.
        d.push(x,y,z).lean(.046*sin(t*.078+n));
        d.box(0,.431,0,.068,.917,.069,GOLD);
        d.box(0,-.141,0,1.267,1.082,.093,INDIGO);
        d.box(0,-.141,0,1.116,.984,.118,color);
        d.box(0,-.691,0,1.277,.079,.096,GOLD);
        int count=n%3+1;
        for(int i=0;i<count;i++){
            double u=.292*(i-(count-1)*.5);
            d.box(u,-.133,0,.123,.59,.166,LIGHT);
        }
        if(fine){
            for(int s:SIDE)tassel(d,color,.53*s,-.691,0,.421,.11*cos(t*.158+s));
        }
        d.pop();
    }

    private static void boat(FairPaint d,int side,int end,boolean fine){
        int count=end<0?9:8;
        for(int i=0;i<count;i++){
            double u=i*1./count,v=(i+1.)/count;
            double h=.588*pow(2*u-1,4),b=.588*pow(2*v-1,4);
            double a=(3+i)*end,z=a+end;
            double x=(5.866+.738*h)*side,w=(5.866+.738*b)*side;
            // Strakes run through the table and turn upwards at the prow.
            for(int j=0;j<3;j++){
                double y=1.284+j*.291;
                beam(d,j==2?GOLD:j==1?RYE:CLARET,.143,.291,x-.415*side,y+h,a,w-.415*side,y+b,z);
                if(fine && j==2){
                    rod(d,HONEY,.086,x-.515*side,y+h+.124,a,w-.515*side,y+b+.124,z);
                    d.box(x-.491*side,y+h-.057,a,.147,.093,.093,CANDLE);
                }
            }
        }
        for(int j:new int[]{3,3+count}){
            d.push(side*6,2.622,j*end).yaw(PI*.5);
            halo(d,.386,.104,10);
            if(fine){
                d.lean(.347);
                d.box(0,0,0,.353,.353,.146,JADE);
            }
            d.pop();
        }
    }

    private static void table(FairPaint d,double t,int n,boolean fine,int call){
        int ink=livery(n);
        d.box(0,.018,0,1.364,.035,1.13,ink);
        for(int side:SIDE){
            d.box(side*.613,.046,0,.06,.047,1.141,SILK);
            d.push(0,.038,.323*side);
            turn(d,10,SNOWCAP,0,.127,.054,.211,.068,.22,.071,.167,.047,.151,.046,0);
            if(fine){
                rim(d,.065,.219,.015,.006,BLUE,10);
                d.box(-.297,.037,0,.021,.033,.304,CAST);
                d.box(-.258,.037,0,.021,.033,.314,RYE);
                d.push(.33,.014,-.042);
                turn(d,7,PEACOCK,0,.06,.151,.088,.165,.064,.136,.064,.135,0);
                rim(d,.153,.091,.021,.008,CRUMB,7);
                d.pop();
            }
            d.pop();
            d.push(.958*side,.011,0);
            turn(d,7,GOLD,0,.127,.069,.059,.109,.033,.36,.051,.399,.127);
            d.box(0,.487,0,.124,.241,.127,SILK);
            d.push(0,.647,0).lean(.114*sin(t*.409+side));
            oval(d,LIGHT,0,0,0,.068,.138+.022*sin(t*.193),.071,6);
            d.pop();
            d.pop();
        }
        d.push(0,.053,0);
        if((call&(1<<(n+6)))!=0)bowl(d,ink,fine);
        else loaf(d,0,.016,0,.96,0,fine);
        d.pop();
    }

    private static void station(FairPaint d,double t,int i,boolean fine,boolean night,boolean next,int hand){
        // Leave the face and most of the top of each coloured tile visible.
        int color=crop(i);
        d.box(0,-.453,.509,.76,.657,.048,color);
        d.box(0,-.863,.519,.917,.111,.061,GOLD);
        d.box(0,-.121,.519,.917,.073,.063,GOLD);
        d.push(0,-.475,.566).tip(PI*.5);
        vegetable(d,i,0,0,0,1.371,fine);
        d.pop();
        d.push(0,.014,0);
        turn(d,10,CAST,0,.311,.118,.464,.148,.474,.181,.432,.126,.39,.097,0);
        rim(d,.154,.475,.043,.017,BRASS,10);
        for(int j=-1;j<=1;j++)vegetable(d,i,.202*j,.217+(j==0?.121:0),.082*j,1.189,fine);
        // Positive local z at either stove is toward the cook. The
        // counter on the south side is a board for their pan.
        d.push(-hand*1.027,.031,.017);
        wicker(d,t,fine,false,(i+2)%3);
        d.pop();
        d.push(hand*1.135,.016,.05);
        d.box(0,0,0,1.121,.049,.783,RYE);
        d.box(0,.026,.041,1.057,.029,.578,CRUMB);
        if(fine){
            for(int k=0;k<4;k++){
                d.push(k*.168-.29,.068,-.16+.091*sin(k)).yaw(.744*k);
                d.box(0,0,0,.132,.063,.093,crop((k+i)%3));
                d.pop();
            }
        }
        d.pop();
        d.pop();
        if(next){
            guide(d,t,color,night,.596);
            glow(d);
            d.push(0,1.304+.069*cos(.164*t),.443);
            for(int k:SIDE)rod(d,LIGHT,.069,.156*k,.21,0,0,.031,0);
            d.pop();
            d.stallLight(night);
        }
    }

    private static void guide(FairPaint d,double t,int color,boolean night,double y){
        glow(d);
        for(int q:SIDE){
            d.push(q*.416,y+.173+.092*sin(t*.167),.389).lean(q*.679);
            d.box(0,0,0,.13,.316,.128,LIGHT);
            d.box(0,.047,0,.076,.321,.153,color);
            d.pop();
        }
        for(int j=0;j<6;j++){
            double a=t*.115+j*PI/3;
            glint(d,.54*cos(a),y+.114+.107*sin(2*a),.56*sin(a),.046+.03*cos(a*3),color);
        }
        d.stallLight(night);
    }

    private static void kettle(FairPaint d,double t,boolean fine,boolean night,boolean next){
        d.push(0,.176,0).scale(1.443);
        tureen(d,0x903822,t,fine);
        d.pop();
        for(int s:SIDE){
            d.box(.847*s,.185,0,.097,.362,.816,STEEL);
            rod(d,OXIDE,.065,s*.633,.61,0,s*.337,2.984,0);
        }
        glow(d);
        for(int j=0;j<9;j++){
            double a=2*PI*j/9,h=sin(t*.286+5*j);
            d.push(.367*cos(a),.115,.367*sin(a)).lean(.136*h);
            d.box(0,0,0,.122,.196+.067*h,.134,j%2==0?HONEY:FIRE);
            d.pop();
        }
        d.stallLight(night);
        if(next)guide(d,t,CRUMB,night,.731);
    }

    static void bakery(FairPaint d,double t,boolean fine,boolean night){
        d.push(-1.451,2,0).yaw(PI/2);
        d.box(0,.63,0,1.562,1.298,.17,OXIDE);
        d.box(0,.451,.092,1.243,.929,.109,BURNT);
        d.box(0,.349,.151,1.037,.711,.097,CAST);
        for(int i=0;i<11;i++){
            d.push(0,.572,0).lean((i-5)*PI/10);
            d.box(0,.703,.114,.224,.296,.221,(i&1)==0?RYE:RUSSET);
            d.pop();
        }
        for(int s:SIDE)d.box(.697*s,.241,.12,.261,.63,.206,RYE);
        glow(d);
        for(int j=0;j<9;j++){
            double h=.24+.39*(1-abs(j*.25-1))+.145*sin(t*.391+j);
            d.push((j-4)*.104,.061,.219).lean(.129*sin(t*.196+j));
            shard(d,FIRE,CRUMB,0,.018,0,0,h,0,.207,.102,false);
            d.box(0,h*.194,.039,.084,h*.436,.09,LIGHT);
            d.pop();
        }
        d.stallLight(night);
        d.push(0,2.581,0);
        d.box(0,1.009,0,.109,1.076,.109,GOLD);
        halo(d,.781,.139,17);
        d.push(0,-.253,.093).lean(.287);
        loaf(d,0,0,0,2.846,0,true);
        d.pop();
        for(int s:SIDE)plume(d,HONEY,LIGHT,s*.576,-.433,0,s*.99,.666,0,.206,.275*s,fine);
        d.pop();
        d.pop();
        d.push(-2,2,0).yaw(PI/2);
        for(int s:SIDE){
            for(int j=0;j<3;j++){
                loaf(d,s*(2.68+j*.441),0,.081*(j-1),1.199,s*(1.02-.146*j),fine);
                if(j!=2)loaf(d,s*(2.819+j*.391),.183,.072*j,1.088,s*.441,fine);
            }
            d.push(s*1.16,.036,0);
            wicker(d,t,fine,true,0);
            d.pop();
            d.box(s*1.98,.026,.159,1.001,.052,.749,PARCHMENT);
            for(int i=0;i<3;i++)oval(d,CRUMB,s*1.98+.268*(i-1),.113,.164,.133,.079,.136,7);
        }
        d.pop();
        d.push(-3,7.031,0);
        turn(d,9,OXIDE,0,.47,.922,.429,1.127,.573);
        rim(d,1.121,.589,.172,.058,COPPER,9);
        still(d,t*.657,1.211,2.763);
        d.pop();
    }
}
