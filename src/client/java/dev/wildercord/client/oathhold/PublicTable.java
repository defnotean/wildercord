package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.Daybreak;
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


/** A service of seven different dishes on either side of the high
 * road. The table belongs to the world. Nothing placed by a player
 * should share a plate, and taking away the cloth clears the setting. */
public final class PublicTable {
    private PublicTable(){}
    private static final int[] SIDES={-1,1};
    private static final int WHITE=0xfff6df,CELERY=0x8ecf32,CRUST=0xd66c23,PORT=0x881642;
    private static final Identifier TEXTURE=Wildercord.id("textures/entity/aura/haze.png");

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(level==null || mc.player==null || level.dimension()!=Level.OVERWORLD)return;
        var bill=Playbill.watching(mc.player);
        if(bill==null)return;
        var root=bill.origin().offset(0,0,668);
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        var bounds=new AABB(root).inflate(22,25,33);
        if(!camera.cullFrustum.isVisible(bounds) || !level.hasChunkAt(root)
            || !level.getBlockState(root.above(5)).is(Blocks.SEA_LANTERN))return;
        double x=eye.x-root.getX()-.5,y=eye.y-root.getY(),z=eye.z-root.getZ()-.5;
        if(abs(z-12)>73 || abs(x)>62 || abs(y-6)>48)return;
        double t=level.getGameTime()%36000+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean late=Playbill.night(level.getOverworldClockTime());
        int pages=Daybreak.pages(mc.player);
        int settings=0;
        for(int s:SIDES)for(int k=-7;k<=7;k++)if(k!=0){
            var table=root.offset(10*s,2,20+k);
            if(level.hasChunkAt(table) && level.getBlockState(table.above()).isAir()
                && (level.getBlockState(table).is(Blocks.WOOL.red())
                   || level.getBlockState(table).is(Blocks.DYED_TERRACOTTA.red())))
                settings|=1<<(k+7+(s>0?15:0));
        }
        int cloth=settings;
        var stack=context.poseStack();
        stack.pushPose();
        stack.translate(-x,-y,-z);
        context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(TEXTURE),(pose,ink)->{
            var d=new FairPaint(pose,ink);
            d.stallLight(late);
            if(abs(z)<48 && abs(x)<43)rostrum(d,t,pages);
            for(int s:SIDES){
                double du=abs(x-10*s);
                if(du>39 || abs(z-20)>42 || y>27)continue;
                ribbons(d,s,t);
                for(int k=-7;k<=7;k++){
                    if((cloth&1<<(k+7+(s>0?15:0)))==0)continue;
                    double distance=hypot(du,z-k-20);
                    d.push(s*10,3,20+k).yaw(s==1?PI/2:-PI/2);
                    setting(d,floorMod(k+(s==1?2:0),7),distance<13.5 && y<13,t+k*29,late);
                    d.pop();
                }
            }
        });
        stack.popPose();
    }

    private static void setting(FairPaint d,int course,boolean close,double t,boolean late){
        d.box(0,.006,0,.999,.015,.776,PORT);
        for(int s:SIDES){
            d.box(0,.017,s*.36,.998,.021,.051,COPPER);
            d.box(0,.018,s*.314,.997,.022,.017,GOLD);
            d.box(0,-.238,s*.505,1.002,.506,.043,PORT);
            d.box(0,-.488,s*.516,.999,.066,.051,GOLD);
        }
        if(!close){
            d.box(0,.058,0,.602,.074,.582,GOLD);
            d.box(0,.173,0,.508,.186,.427,course==4?CELERY:CRUST);
            d.box(-.348,.178,.211,.153,.322,.168,COPPER);
            if(course==5 || course==2)candle(d,t,late);
            return;
        }
        d.push(0,.031,-.027);
        switch(course){
            case 0->catchOfTheDay(d);
            case 1->bread(d,t);
            case 2->{pie(d);candle(d,t,late);}
            case 3->fowl(d,t);
            case 4->{
                d.push(0,0,-.028).scale(.789);
                basket(d);
                apples(d,0xe0332b);
                d.pop();
            }
            case 5->{tureen(d,t);candle(d,t,late);}
            default->platter(d);
        }
        d.pop();
        d.push(-.368,.025,.292).yaw(.392);
        mug(d,course%2==0);
        d.pop();
        if(course!=2 && course!=5){
            d.push(.374,.028,-.343).yaw(3.9);
            mug(d,false);
            d.pop();
        }
        d.push(.201,.047,.401).yaw(.071);
        d.box(0,0,0,.312,.023,.114,WHITE);
        d.box(0,.025,0,.322,.027,.024,SILVER);
        d.box(-.138,.028,0,.127,.035,.055,DARK);
        d.pop();
    }

    private static void mug(FairPaint d,boolean wine){
        turn(d,8,COPPER,0,.098,.043,.093,.057,.044,.105,.044,.139,.128,.278,.119);
        rim(d,.151,.135,.039,.006,GOLD,8);
        rim(d,.278,.131,.033,.007,WAX,8);
        turn(d,8,wine?0x9b142f:0xffbc3e,.265,.12,.258,0);
        d.box(.043,.271,.048,.027,.005,.053,wine?0xec8182:WHITE);
        d.box(.14,.217,0,.11,.034,.044,RUSSET);
        d.box(.188,.176,0,.034,.11,.04,GOLD);
        d.box(.137,.13,0,.105,.032,.042,COPPER);
    }

    private static void candle(FairPaint d,double t,boolean late){
        d.push(.367,0,-.28);
        turn(d,8,GOLD,.02,.113,.056,.131,.08,.052,.272,.04,.293,.096,.331,.091);
        d.box(0,.431,0,.116,.261,.116,WAX);
        d.box(0,.563,0,.017,.063,.017,BLACK);
        if(late){
            d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
            d.push(0,.614,0).lean(.179*cos(t*.147));
            d.box(0,0,0,.07,.113,.074,0xff9821);
            d.box(0,.059,0,.053,.121+.039*sin(t*.314),.047,CANDLE);
            d.pop();
            d.stallLight(true);
        }
        d.pop();
    }

    private static void plate(FairPaint d){
        turn(d,10,BLUE,.014,.231,.036,.336,.094,.391);
        turn(d,10,WHITE,.094,.391,.093,.347,.057,.282,.056,0);
        rim(d,.091,.388,.028,.006,GOLD,10);
    }

    private static void herbs(FairPaint d){
        for(int k=0;k<9;k++){
            d.push(.279*sin(k*.698),.128,.278*cos(k*.698)).yaw(k*.698).lean(.317);
            d.box(0,0,0,.121,.102,.125,k%2==0?0x607017:CELERY);
            d.box(.033,.052,0,.068,.045,.097,0xb3de3e);
            d.pop();
        }
    }

    private static void catchOfTheDay(FairPaint d){
        plate(d);
        herbs(d);
        d.push(.026,.232,-.011).yaw(-.374);
        int skin=0x247878;
        d.box(.038,0,0,.545,.214,.322,skin);
        d.box(.061,.105,.003,.442,.101,.267,0x5c9795);
        d.box(.044,.122,.025,.327,.091,.234,0xff9851);
        d.box(.301,.021,0,.167,.187,.266,0x254355);
        for(int s:SIDES){
            d.box(.32,.078,s*.122,.071,.071,.044,WAX);
            d.box(.327,.084,s*.146,.039,.04,.02,BLACK);
            d.push(-.318,-.031,s*.058).yaw(s*.64);
            d.box(0,0,0,.218,.124,.117,0x21615d);
            d.pop();
            d.box(.328,-.026,s*.105,.128,.016,.048,BLACK);
        }
        for(int k=-1;k<=1;k++){
            d.push(k*.114,.164,0).yaw(.378);
            d.box(0,0,0,.037,.017,.247,WAX);
            d.pop();
        }
        d.pop();
    }

    private static void steam(FairPaint d,double t){
        for(int j=0;j<3;j++){
            double u=(t+183+j*41)%99/99;
            double x=.073*sin(u*7+j*3)+.094*(j-1);
            double w=.058*sin(PI*u);
            d.push(x,.409+u*.46,.031*cos(t*.112)).lean(cos(t*.11+j)*.494);
            d.box(0,0,0,w,w*1.764,w,WHITE);
            d.pop();
        }
    }

    private static void bread(FairPaint d,double t){
        plate(d);
        for(int j=0;j<3;j++){
            d.push(0,.157+(j==2?.119:0),j==2?0:j==0?-.117:.117).yaw(.25-.31*j);
            d.box(0,0,0,.46,.174,.19,CRUST);
            d.box(0,.079,0,.424,.087,.169,GOLD);
            for(int s:SIDES){
                d.box(s*.239,0,0,.072,.127,.157,COPPER);
                d.push(s*.104,.119,0).yaw(.47);
                d.box(0,0,0,.052,.023,.153,WAX);
                d.pop();
            }
            d.pop();
        }
        steam(d,t);
    }

    private static void fowl(FairPaint d,double t){
        plate(d);
        herbs(d);
        d.box(-.04,.225,0,.396,.248,.381,0xc55213);
        d.box(-.067,.352,0,.315,.108,.314,CRUST);
        d.box(-.067,.404,0,.158,.046,.242,0xf8861a);
        for(int s:SIDES){
            d.push(.124,.222,s*.139).lean(.452);
            d.box(0,0,0,.269,.191,.161,RUSSET);
            d.box(.062,.054,.01,.177,.127,.159,CRUST);
            d.box(.183,.009,0,.153,.087,.083,WAX);
            d.box(.261,.01,0,.059,.112,.113,WHITE);
            d.pop();
        }
        steam(d,t+33);
    }

    private static void tureen(FairPaint d,double t){
        turn(d,12,TEAL,.02,.16,.073,.213,.223,.269,.319,.248);
        rim(d,.29,.277,.043,.013,GOLD,12);
        turn(d,12,0xffac24,.312,.25,.308,0);
        for(int j=0;j<6;j++)d.box(.163*cos(j*2.627),.323,.158*sin(j*2.627),
            .079,.036,.073,j%2==1?CELERY:WAX);
        for(int s:SIDES)d.box(s*.282,.229,0,.134,.068,.148,COPPER);
        d.line(-.029,.307,0,-.296,.542,-.059,.021,OAK);
        d.push(.216,.421,0).lean(-.944);
        turn(d,10,TEAL,0,.253,.088,.189,.133,.039);
        rim(d,.013,.267,.047,.007,GOLD,10);
        d.box(0,.146,0,.112,.084,.112,GOLD);
        d.pop();
        steam(d,t+14);
    }

    private static void platter(FairPaint d){
        plate(d);
        d.push(-.087,.14,-.08).yaw(-.21);
        d.box(-.028,0,.087,.331,.146,.127,GOLD);
        d.box(.034,0,-.038,.231,.146,.127,GOLD);
        d.box(.089,0,-.111,.111,.146,.092,GOLD);
        d.box(-.033,.074,.071,.114,.012,.061,COPPER);
        d.box(.087,.074,-.034,.077,.017,.061,COPPER);
        d.pop();
        for(int j=0;j<10;j++){
            d.box(.059+.157*cos(j*2.118),.16+.098*sin(j*5.114),.13+.123*sin(j*2.118),
                .116,.118,.112,j%2==1?0xa13877:0x653d9a);
        }
        d.line(.064,.234,.08,.151,.394,.208,.017,OAK);
        d.box(.113,.31,.157,.149,.056,.097,CELERY);
    }

    private static void ribbons(FairPaint d,int s,double t){
        for(int z=680;z<696;z+=8){
            // Golden keys run down the inward face of each scallop.
            d.push(5.456*s,7.38,z-668).yaw(-s*PI/2);
            for(int j=0;j<16;j++){
                double u=.5*j+.25;
                double top=1.145+.95*cos(PI*u/4);
                double lo=-.71+.79*cos(PI*u/4);
                if(j==0 || j==15)lo-=.413;
                d.box(u,(top+lo)*.5,0,.518,top-lo,.095,j%2==0?RED:0xa0142f);
                d.box(u,lo,.034,.527,.213,.121,GOLD);
                d.box(u,lo-.171,.024,.535,.133,.105,COPPER);
                if(j%4==1){
                    d.push(u,lo-.28,.046).tip(.15*sin(t*.073+s*u)).lean(.076*cos(t*.046));
                    d.box(0,-.22,0,.092,.514,.118,GOLD);
                    d.box(0,-.53,0,.193,.217,.192,CANDLE);
                    d.pop();
                }
            }
            for(int j=0;j<8;j++){
                double u=j+.5;
                double h=.217+.789*cos(PI*u/4);
                d.push(u,h,.065).lean(-.529*sin(PI*u/4));
                d.line(0,-.371,0,0,.211,0,.064,GOLD);
                d.box(.134,-.228,0,.27,.121,.105,CANDLE);
                d.push(0,.237,0).lean(PI*.25);
                d.box(0,0,0,.429,.428,.086,GOLD);
                d.box(0,0,.035,.214,.212,.091,PORT);
                d.pop();
                d.pop();
            }
            d.pop();
        }
        d.push(6*s,7,28.55);
        d.box(0,0,0,1.11,2.899,.173,RED);
        d.box(0,-1.311,0,1.208,.212,.246,GOLD);
        d.push(0,0,.127);
        sun(d,.474,8);
        d.pop();
        d.pop();
    }

    private static void reckoning(FairPaint d,double t,boolean open){
        // The cloth is turned inside out for the quiet reading.
        // Only the silhouettes of seven boats show through.
        for(int side:SIDES){
            d.push(side*12,12.32,-.421);
            for(int i=-1;i<=1;i++){
                double x=i*.915;
                d.box(x,0,0,.935,4.057-.396*abs(i),.079,
                    i==0?(open?0x087052:BLUE):open?0x074b42:DEEP);
                d.box(x,-2.022+.173*abs(i),.054,.95,.175,.102,GOLD);
            }
            if(open){
                d.push(0,.076,.108).lean(.631);
                d.box(0,0,0,.317,3.316,.094,WAX);
                d.pop();
                d.push(0,.321,.144).lean(-.631);
                d.box(0,0,0,.316,3.13,.085,WAX);
                d.pop();
                d.push(0,.284,.217);
                sun(d,.864,8);
                d.pop();
            }else{
                d.box(0,.462,.13,.093,2.874,.113,GOLD);
                d.box(0,-.99,.135,1.927,.188,.089,GOLD);
                d.box(0,-1.214,.123,1.492,.318,.097,COPPER);
                for(int i=0;i<5;i++){
                    double w=.873-.147*i;
                    d.box(.063+.5*w,-.621+.435*i,.094,w,.442,.089,WAX);
                    d.box(-.089-.439*w,-.661+.345*i,.12,w*.877,.352,.087,GOLD);
                }
            }
            d.pop();
        }
        if(open){
            for(int s:SIDES){
                d.push(s*4.764,6.724,4.959).lean(.067*sin(.093*t+s));
                for(int i:SIDES){
                    d.push(0,.004,0).lean(i*.574);
                    d.box(0,.264,.043,.248,.415,.073,0x19a86e);
                    d.box(0,.443,.063,.248,.067,.077,0x83df83);
                    d.pop();
                    d.push(i*.067,-.057,.071).lean(i*.241+.053*cos(.175*t-i));
                    d.box(0,-.585,0,.173,1.179,.085,0x087052);
                    d.box(.039,-1.197,0,.096,.105,.097,0x19a86e);
                    d.box(0,-1.044,.056,.169,.061,.037,WAX);
                    d.pop();
                }
                d.push(0,.023,.183).lean(PI/4);
                d.box(0,0,0,.303,.307,.139,0x64d867);
                d.box(0,0,.082,.142,.146,.074,GOLD);
                d.pop();d.pop();
            }
        }
        for(int k=-3;k<=3;k++){
            d.push(k*1.153,6.342,4.817).lean(.037*sin(t*.082+k*.617));
            d.box(0,0,0,.838,.114,.123,open?0x238263:0x3747ba);
            d.box(0,-.096,0,.604,.111,.137,GOLD);
            d.box(-.017,.286,0,.038,.491,.104,OXIDE);
            for(int i=0;i<4;i++){
                double w=.287-i*.061;
                d.box(w*.55,.119+.113*i,0,w,.119,.102,WAX);
                d.box(-w*.54-.044,.123+.094*i,.018,w*.831,.103,.103,GOLD);
            }
            d.pop();
        }
    }

    private static void rostrum(FairPaint d,double t,int pages){
        d.push(0,9.211,-.432);
        for(int i=0;i<=32;i++){
            double a=PI*i/32;
            d.push(0,0,0).lean(PI*.5-a);
            d.box(0,6.18,0,.103,3.871,.12,i%2==0?GOLD:CANDLE);
            d.box(0,7.54,.023,.209,.573,.109,CANDLE);
            if(i%2==0){
                d.push(0,8.013,.026).lean(PI/4);
                d.box(0,0,0,.319,.318,.163,GOLD);
                d.pop();
            }
            d.pop();
        }
        for(int j=0;j<36;j++){
            double a=j*PI/36,b=a+PI/36;
            for(double r:new double[]{3.79,4.018,7.227}){
                d.line(r*cos(a),r*sin(a),.128,r*cos(b),r*sin(b),.128,r==3.79?.079:.053,r==3.79?GOLD:CANDLE);
            }
        }
        d.box(0,-.164,0,16.35,.406,.151,OXIDE);
        // Raised gold buttons and pleated velvet run behind the reader.
        for(int k=-23;k<=23;k++){
            d.push(k*.348,-.73,.018);
            d.box(0,0,.018,.352,1.312,.104,k%2==0?PORT:RED);
            d.box(0,.055,.069,.261,.054,.069,WAX);
            d.box(0,.055,.074,.061,.224,.059,GOLD);
            d.pop();
        }
        d.box(0,-.016,.061,16.59,.142,.136,GOLD);
        d.pop();
        for(int i=-15;i<=15;i++){
            d.push(i,6.832,4.571);
            for(int j=0;j<3;j++){
                double u=j*.326;
                int flower=(i+j+15)%3==0?WAX:WHITE;
                double v=.144*sin((i+u)*4.65);
                d.push(u,v,.084);
                d.box(.039,0,0,.367,.261,.193,j%2==1?0x588622:0x87a52a);
                d.push(-.04,.022,.107).lean(i+.63*j);
                d.box(0,0,0,.111,.311,.081,flower);
                d.box(0,0,0,.297,.104,.082,flower);
                d.box(0,0,.041,.092,.092,.091,GOLD);
                d.pop();
                d.pop();
            }
            if(i%4==0){
                d.push(0,-.152,0).tip(.087*sin(t*.046+i));
                for(int j=0;j<6;j++){
                    d.line(.067*cos(j),-.19*j,.085,.07*cos(j+1),-.19*(j+1),.084,.041,0x517022);
                    d.box(.143*(j%2==0?1:-1),-.19*j,.089,.237,.189,.158,j%2==0?0x729126:CELERY);
                }
                d.box(0,-1.119,.115,.169,.276,.144,WHITE);
                d.pop();
            }
            d.pop();
        }
        if((pages&Daybreak.PAID)!=0){
            reckoning(d,t,(pages&Daybreak.OPEN)!=0);
            // Six little paid hours, one for each hour lost in the ledger.
            for(int k=0;k<6;k++){
                d.push((k-2.5)*1.448,7.442,3.619).yaw(.221*sin(t*.046+k));
                sun(d,.379,10);
                d.pop();
            }
        }
    }
}
