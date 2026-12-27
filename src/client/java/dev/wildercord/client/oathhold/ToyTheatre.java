package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.SupperWare.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.LittleFleet;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.FamilySupper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.ClockworkHouse.*;

/** Every box has an opening scene, a masked change behind the curtain
 * and a second scene set by the player's answer. Wind it by touching
 * the key under the stage. Performances across the street are staggered. */
final class ToyTheatre {
    private ToyTheatre(){}
    private static final int[] HAIR={0x392033,0x65323c,0x342542,0xba3226,0x24253b,0xce7932};
    private static final int[] SKIN={0xc47953,0xffc88b,0x9b5242,0xffae7e,0xcd8259,0x874337};
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double x=eye.pos.x-home.getX(),z=eye.pos.z-home.getZ();
        if(abs(x-WALK)>79 || abs(z+56)>112)return;
        var world=mc.level;
        boolean night=Playbill.night(world.getOverworldClockTime());
        double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int meal=FamilySupper.page(mc.player);
        long winding=LittleFleet.winding(mc.player);
        for(int j=0;j<6;j++){
            int i=j;
            var origin=home.offset(x(i),y(i),z(i));
            double cx=origin.getX()+.5,cy=origin.getY(),cz=origin.getZ()+.5;
            double dist=eye.pos.distanceToSqr(cx,cy+3,cz);
            if(dist>71*71 || !eye.cullFrustum.isVisible(new AABB(cx-4,cy,cz-4,cx+4,cy+13,cz+4)))continue;
            var key=origin.offset(-side(i),1,0);
            var chunks=world.getChunkSource();
            if(!chunks.hasChunk(origin.getX()>>4,origin.getZ()>>4) ||
               !chunks.hasChunk(key.getX()>>4,key.getZ()>>4) ||
               !world.getBlockState(origin.above(5)).is(Blocks.SEA_LANTERN) ||
               !world.getBlockState(key).is(Blocks.GOLD_BLOCK))continue;
            boolean fine=dist<21*21;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(cx-eye.pos.x,cy-eye.pos.y,cz-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                d.push(0,2,0).yaw(-side(i)*PI/2);
                show(d,i,t,winding,ending(meal,i),fine,dist<41*41,night);
                d.pop();
            });
            stack.popPose();
        }
    }

    static double phase(int i,double t,long wind){
        double age=t-(wind>>>3);
        if((wind&7)==i+1 && age>=0 && age<240)return age;
        double pulse=t+49*i;
        return pulse-240*floor(pulse/240);
    }

    static void show(FairPaint d,int i,double t,long wind,int ending,boolean fine,boolean near,boolean night){
        double u=phase(i,t,wind);
        double v=u%120;
        boolean story=u>=120;
        double open=span(v,1,15,107,119);
        double turn=wind!=0 && (wind&7)==i+1?span(t-(wind>>>3),0,6,19,33):0;
        int cloth=livery(i);
        // A brass scroll on the street face, a high cutout crest and
        // two gilded fans to catch the light at the turn into the roses.
        d.box(0,1.451,-.445,2.993,2.924,.085,INDIGO);
        d.box(0,2.988,1.551,4.982,.328,.167,DARK);
        d.box(0,2.839,1.566,4.681,.104,.204,BRASS);
        d.box(0,-.831,1.562,4.966,.129,.092,BRASS);
        for(int s:SIDE){
            d.box(s*2.076,1.338,1.542,.49,3.047,.092,PEACOCK);
            d.box(s*2.076,1.48,1.592,.273,2.814,.071,cloth);
            for(int k=0;k<4;k++){
                d.push(s*2.073,.282+.68*k,1.668).lean(PI/4);
                d.box(0,0,0,.266,.266,.087,k%2==0?GOLD:LIGHT);
                d.pop();
            }
            if(near){
                d.push(1.824*s,3.822,1.274).lean(s*-.703);
                stem(d,HONEY,.884,5,0,0,0,.101,.581*s,.05,0,.094,.973*s,.417,0,.068,1.149*s,.975,0,.008);
                d.pop();
                tassel(d,cloth,s*2.476,3.821,2.614,1.233,.136*sin(t*.082+i));
            }
            // Festoons can be seen end-on from the procession.
            d.push(s*2.768,3.876,0).yaw(s*PI/2).scale(.691);
            standard(d,cloth,t+i*9,i==5 || i==1,fine);
            d.pop();
        }
        d.push(0,5.899,1.613);
        d.box(0,0,0,1.83,1.171,.043,INDIGO);
        for(int s:SIDE)d.box(0,s*.586,0,1.89,.089,.106,GOLD);
        for(int j=0;j<i%3+1;j++)d.box((j-(i%3)*.5)*.323,0,.058,.154,.733,.106,LIGHT);
        d.pop();

        // Two outriggers and a pivot under the keel carry the boat.
        for(int s:SIDE){
            rod(d,BRASS,.067,.455*s,3.044,1.47,.455*s,3.303,2.863);
            rod(d,DARK,.053,.455*s,2.793,1.491,.455*s,3.198,2.521);
        }
        d.box(0,3.289,2.803,1.118,.103,.227,BRASS);
        d.box(0,3.334,2.838,.366,.081,.249,HONEY);
        d.push(0,3.336,2.861).lean(.073*sin(t*.079+i)).yaw(.18*cos(t*.047));
        d.scale(.873);
        LittleHull.ship(d,i,t,fine,false);
        d.pop();

        if(!near){
            d.box(0,1.481,1.39,2.953,2.94,.053,CLARET);
            d.box(0,1.481,1.44,.091,2.94,.053,HONEY);
            return;
        }
        d.push(0,-.466,1.608).lean(-PI*2*step(turn,0,1)-.111*sin(.047*t));
        d.box(0,0,0,1.136,.362,.112,LEAD);
        d.box(0,0,.083,.641,.096,.091,LIGHT);
        for(int s:SIDE){
            d.push(.358*s,0,.096).tip(PI/2);
            rim(d,-.031,.196,.062,.013,HONEY,9);
            d.pop();
        }
        d.pop();
        d.push(0,0,.083);
        if(open>.008){
            if(story)play(d,i,v,ending,fine);
            else arrival(d,i,v,fine);
        }
        d.pop();
        if(night)glow(d);
        // Both velvet curtains actually close before the actors change.
        for(int s:SIDE){
            int count=fine?9:5;
            double w=1.543-open*1.386;
            for(int k=0;k<count;k++){
                double a=1.505-w*(k+.5)/count;
                d.box(a*s,1.491,1.392+.043*(k%2),w/count+.017,2.967,.074,k%2==0?CLARET:tone(cloth,176));
                d.box(a*s,.101,1.433+.043*(k%2),w/count+.017,.099,.087,GOLD);
            }
            d.box((1.516-w)*s,1.5,1.478,.045,2.952,.031,GOLD);
            if(fine)tassel(d,HONEY,s*1.441,2.86,1.587,.781,.088*cos(.136*t+i));
        }
    }

    static void doll(FairPaint d,double t,int i,int coat,double reach,boolean fine){
        double hop=.022*abs(sin(t*.113+i));
        d.push(0,hop,0).lean(.071*cos(t*.117+i));
        int face=SKIN[i],hair=HAIR[i];
        for(int s:SIDE){
            d.box(.082*s,.095,0,.099,.181,.101,LEAD);
            d.box(.086*s,.041,.03,.144,.082,.17,RIM);
        }
        d.box(0,.302,0,.305,.324,.221,coat);
        d.box(0,.193,0,.343,.083,.232,BRASS);
        d.box(0,.45,0,.319,.081,.264,LIGHT);
        d.push(0,.631,0).lean(.103*sin(.129*t+i));
        d.box(0,0,0,.384,.342,.316,face);
        d.box(0,.171,-.022,.414,.149,.377,hair);
        d.box(-.05,.116,.121,.312,.096,.104,hair);
        if(i==3 || i==0){
            d.box(0,.223,0,.226,.138,.223,clothCap(i));
            d.box(.168,.224,0,.138,.062,.146,LIGHT);
        }else d.box(0,.231,0,.286,.082,.289,coat);
        for(int s:SIDE){
            d.box(s*.089,.019,.162,.046,.071,.031,LEAD);
            if(fine){
                d.box(s*.109,-.05,.164,.064,.027,.021,ROOT);
                d.box(.194*s,.107,0,.055,.176,.223,hair);
            }
        }
        d.pop();
        for(int s:SIDE){
            double a=s<0?.326+.123*cos(t*.147):.34+reach*2.31;
            d.push(s*.181,.419,0).lean(s*a);
            d.box(0,-.091,0,.105,.231,.139,coat);
            d.box(0,-.221,.027,.091,.112,.121,face);
            d.pop();
        }
        d.pop();
    }
    private static int clothCap(int i){return i==3?CORAL:BLUE;}

    private static void water(FairPaint d,double time,double y,int bands){
        for(int k=0;k<bands;k++){
            double x=-1.435+(k+.5)*2.87/bands;
            double h=max(.034,y+.052*cos(k*.73-time*.168));
            d.box(x,h*.5,1.159,2.87/bands+.002,h,.071,k%2==0?PEACOCK:BLUE);
            d.box(x,h,1.174,2.87/bands+.002,.049,.099,k%3==0?SILK:JADE);
        }
    }

    private static void arrival(FairPaint d,int i,double t,boolean fine){
        double lift=span(t,16,66,88,117);
        double x=-.244+.635*step(t,10,85);
        d.push(x,.31+.13*lift+.043*sin(t*.222),.546).scale(.889)
            .lean(.099*sin(t*.153));
        LittleHull.ship(d,i,t,fine,false);
        d.pop();
        // The person nearest the bow is brought up out of the flood.
        d.push(1.136-.24*lift,.123+.542*lift,.921).scale(.63);
        doll(d,t,i,i==5?GOLD:SILK,.529+.369*cos(t*.289),fine);
        d.pop();
        water(d,t,.341+.13*lift,fine?20:10);
        if(fine){
            for(int k=1;k<12;k++){
                double z=t*.087+k*.719;
                double v=z-floor(z);
                d.box(-1.366+.224*k,2.82-v*2.48,-.178,.027,.211,.021,SKY);
            }
        }
    }

    private static void play(FairPaint d,int i,double t,int end,boolean fine){
        double f=step(t,21,71);
        d.box(0,.087,.376,2.916,.174,1.517,RIM);
        d.box(0,.158,.397,2.89,.068,1.521,GOLD);
        for(int s:SIDE){
            wheel(d,s*1.223,2.556,-.286,.226,s*t*.033,7);
            if(fine)wheel(d,s*.873,2.288,-.263,.166,-s*t*.047,5);
        }
        switch(i){
            case 0->roof(d,t,f,end,fine);
            case 1->lantern(d,t,f,end,fine);
            case 2->chart(d,t,f,end,fine);
            case 3->answer(d,t,f,end,fine);
            case 4->stars(d,t,f,end,fine);
            default->key(d,t,f,end,fine);
        }
    }
    static void wheel(FairPaint d,double x,double y,double z,double r,double angle,int teeth){
        d.push(x,y,z).lean(angle).scale(r);
        d.box(0,0,0,.339,.339,.353,GOLD);
        for(int i=0;i<teeth;i++){
            d.lean(PI*2/teeth);
            if(i%2==0)d.box(0,.438,0,.132,.861,.204,BRASS);
            d.box(0,.784,0,5.22/teeth,.156,.214,HONEY);
            d.box(0,.898,0,2.461/teeth,.25,.184,BRASS);
        }
        d.pop();
    }
    private static void player(FairPaint d,int role,double x,double y,double z,double size,double t,int ink,double u,boolean fine){
        d.push(x,y,z).scale(size);
        doll(d,t,role,ink,u,fine);
        d.pop();
    }

    private static void roof(FairPaint d,double t,double f,int end,boolean fine){
        double hole=end==0?.046*pow(.5+.5*cos(t*.33),6):f;
        d.box(.314,.721,-.063,1.307,1.034,.712,RYE);
        d.box(.314,.748,.309,.706,.669,.087,INDIGO);
        d.box(.314,.748,.377,.539,.52,.078,LIGHT);
        for(int s:SIDE){
            d.push(.314+.918*s,1.174,.04).lean(-s*(.581+.742*hole));
            d.box(-.551*s,0,0,1.27,.187,.998,CLARET);
            d.box(-.499*s,.116,0,1.116,.061,.99,CORAL);
            d.pop();
        }
        player(d,0,-.942,.211,.487,1.172,t,BLUE,.426+.36*sin(t*.211),fine);
        water(d,t,.292,14);
        if(end==1){
            d.push(.12,.283,.79);
            turn(d,9,RIM,0,.462,.263,.654,.301,.63);
            turn(d,9,CRUMB,.289,.666,.375,.539,.401,0);
            d.pop();
            for(int j=-1;j<=1;j++){
                double a=step(t,21+13*(j+1),53+12*(j+1));
                double u=clamp((t-23-13*(j+1))/61,0,1);
                double y=.898+u*.187+sin(u*PI)*1.399;
                if(a<.004)continue;
                d.push(.327+.44*j*u,y,.259+a*.541).lean(sin(t*.43+j)*.274).scale(.424+.68*a);
                d.box(0,0,0,.309,.237,.184,SNOWCAP);
                d.box(.082,.124,0,.172,.173,.177,SILK);
                d.box(.109,.147,.096,.031,.04,.018,LEAD);
                d.box(.187,.096,0,.111,.052,.077,GOLD);
                d.box(.062,.244,0,.084,.078,.053,CORAL);
                d.pop();
            }
        }
        if(end==2)for(int s:SIDE){
            d.push(-.566+.814*f+.187*s,.742+.91*sin(PI*f)+.048*cos(t*.328+s),.711).lean(.427*sin(t*.167+s));
            d.box(0,0,0,.261,.552,.224,BURNT);
            d.box(-.097,-.236,0,.431,.198,.251,DARK);
            d.box(0,.254,0,.296,.113,.255,GOLD);
            d.pop();
        }
    }
    private static void lamp(FairPaint d,double t,double size){
        d.push(0,0,0).scale(size).lean(.156*sin(.151*t));
        d.box(0,0,0,.479,.646,.298,CANDLE);
        for(int s:SIDE){
            d.box(.252*s,0,0,.078,.742,.392,BRASS);
            d.box(0,.354*s,0,.729,.104,.411,HONEY);
        }
        d.box(0,.486,0,.41,.154,.398,CLARET);
        glint(d,.027,.076,.273,.218,LIGHT);
        d.pop();
    }
    private static void lantern(FairPaint d,double t,double f,int end,boolean fine){
        d.box(-.562,.97,-.105,1.066,1.592,.487,RIM);
        d.box(-.562,1.812,-.066,1.312,.182,.649,CLARET);
        d.box(-.628,2.062,-.032,.897,.354,.464,CORAL);
        d.box(-.383,2.222,0,.169,.484,.148,DARK);
        for(int k=0;k<=1;k++)for(int s:SIDE){
            d.box(-.576+s*.234,.573+.713*k,.177,.321,.471,.117,INDIGO);
            d.box(-.576+s*.234,.573+.713*k,.241,.222,.333,.041,end==1 && f>.71?CANDLE:SKY);
        }
        player(d,1,.972,.268,.463,1.11,t,CLARET,f,fine);
        double x=.193-.771*(end==1?f:end==2?-f:0),y=.708+(end==1?1.15*f:.281*sin(t*.158));
        d.push(x,y,.672);lamp(d,t,.898);d.pop();
        if(end==2)for(int k=0;k<12;k++){
            double a=t/67+k/12.;
            a-=floor(a);
            glint(d,-.457+sin(.741*k)*a,2.474+.226*sin(a*PI)-a*2.283,.918,
                .14*span(a,0,.091,.746,1),k%2==0?LIGHT:GOLD);
        }
    }

    private static void chart(FairPaint d,double t,double f,int end,boolean fine){
        d.box(.073,1.336,-.128,2.333,1.926,.203,DARK);
        d.box(.073,1.333,.012,2.172,1.777,.102,SILK);
        double x=-.829,y=.58;
        for(int j=1;j<=19;j++){
            double u=-.829+j*.1,h=.58+j*.078+.208*sin(j*.636);
            rod(d,SKY,.054,x,y,.096,u,h,.096);
            if(end==1 && f*20>=j)rod(d,CLARET,.037,x-.106,y+.076,.162,u-.106,h+.076,.162);
            x=u;y=h;
        }
        player(d,2,-.978,.193,.622,.886,t,PEACOCK,.5+.43*cos(t*.227),fine);
        d.push(.476,1.487,.273);
        d.box(0,0,0,.943,1.006,.132,LEAD);
        d.box(0,0,.084,.804,.842,.067,SKY);
        for(int s:SIDE){
            double a=end==2?f:0;
            d.box(.213*s,0,.152,.027,.833,.045,INDIGO);
            d.box(0,0,.165,.891,.044,.037,INDIGO);
            d.push(s*.491,0,.136).yaw(1.922*s*a);
            d.box(-.232*s,0,.057,.473,.991,.094,end==2?HONEY:RYE);
            for(int j=0;j<5;j++)d.box(-.23*s,(j-2)*.165,.121,.437,.073,.067,end==2?LIGHT:RIM);
            d.pop();
        }
        d.pop();
        if(end==2 && f>.56)player(d,1,.46,.924,.438,.74,t,SNOWCAP,.561+.377*sin(t*.231),fine);
    }

    private static void answer(FairPaint d,double t,double f,int end,boolean fine){
        // Two slow strikes then a quick rattle on the pan. The girl
        // can count three equal strokes on the ship's bell instead.
        double beat=pow(.5+.5*cos(PI*t/14),5);
        double reply=pow(.5+.5*cos(PI*t/4.5),3)*span(t,43,51,71,79);
        d.box(.672,1.16,-.058,1.198,1.963,.342,PEACOCK);
        for(int k=-1;k<=1;k++)for(int s:SIDE){
            double x=.674+s*.274,y=1.176+k*.589;
            d.box(x,y,.141,.458,.478,.087,INDIGO);
            double when=end==2?step(t,34+11*k,51+11*k):0;
            d.box(x,y-.172*(1-when),.192,.293,.076+.275*when,.048,when>.1?LIGHT:BLUE);
        }
        player(d,3,-.741,.184,.583,1.175,t,CORAL,beat,fine);
        d.push(-.136,.864,.971).lean(1.525*beat);
        d.box(0,.251,0,.057,.638,.048,COPPER);
        oval(d,STEEL,0,.639,0,.107,.159,.044,6);
        d.pop();
        if(end==1){
            rod(d,DARK,.049,-.121,2.549,.31,1.194,2.549,.31);
            d.push(.626,2.551,.42).lean(.523*sin(t*PI/14));
            LittleHull.bell(d,.868);
            d.pop();
        }else{
            d.push(.548,.793,.721).lean(.158*beat+.437*reply);
            d.box(.427,.241,0,.131,.76,.111,DARK);
            d.tip(PI/2);
            turn(d,12,STEEL,-.143,0,-.119,.411,-.028,.523,.082,.521,.082,.457,.003,.4,0,0);
            rim(d,.063,.535,.058,.04,HONEY,12);
            d.pop();
        }
        if(end!=0)for(int k=0;k<3;k++){
            double u=end==2?reply+beat*.61:beat;
            glint(d,.353+.361*k,1.294+.374*k+.268*u,.723,.144*u,CANDLE);
        }
    }

    private static void stars(FairPaint d,double t,double f,int end,boolean fine){
        double y=2.056+.052*sin(t*.109);
        d.push(.338,y,.062).lean(.166*sin(t*.098));
        if(end==2)sun(d,.561,8);
        else oval(d,LIGHT,0,0,0,.271,.271,.121,9);
        d.pop();
        for(int k=0;k<5;k++)glint(d,-1.034+k*.544,1.898+.312*cos(k*2.52),-.073,
            .062+.034*cos(.147*t+k),k==1?GOLD:SILK);
        player(d,4,-.862,.181,.581,1.18,t,PLUM,f,fine);
        if(end==2){
            for(int s:SIDE)rod(d,BRASS,.051,.118,.218,.84,.118+s*.321,1.303,.84);
            d.push(.119,1.246,.891).lean(.627*f);
            d.box(.042,0,0,1.342,.189,.186,PEACOCK);
            d.box(.552,0,0,.452,.324,.327,GOLD);
            d.box(.783,0,0,.086,.354,.355,JADE);
            d.box(-.604,0,0,.201,.127,.124,INDIGO);
            d.pop();
        }else{
            double wobble=end==1?span(t,41,47,88,100):0;
            d.push(.39,.186,.524).tip(.449);
            turn(d,10,PEACOCK,.01,.196,.061,.371,.312,.653,.439,.666);
            rim(d,.402,.693,.081,.033,GOLD,10);
            turn(d,10,SKY,.41,.67,.42,0);
            d.pop();
            d.push(.383+.164*wobble*sin(t*.444),.676+.045*sin(.315*t),.654);
            d.scale(1+.291*wobble*cos(t*.427),1+.254*wobble*sin(t*.457),1);
            oval(d,CANDLE,0,0,0,.237,.168,.154,8);
            d.pop();
            if(end==1){
                rod(d,HONEY,.033,-.507,1.029,.773,-.244,.504+.081*sin(t*.407),.659);
                for(int s:SIDE)glint(d,.43+s*.441,.633+.141*wobble,.696,.125*wobble,LIGHT);
            }
        }
    }
    private static void key(FairPaint d,double t,double f,int end,boolean fine){
        for(int s:SIDE)d.box(.354+s*.611,1.123,-.079,.181,1.963,.213,RIM);
        d.box(.354,2.151,-.043,1.503,.204,.309,BRASS);
        d.box(.354,1.154,-.247,1.014,1.996,.091,INDIGO);
        if(end==1)player(d,0,.345,.261,.166,1.227,t,CORAL,.481+.421*sin(t*.176),fine);
        d.push(.877,.188,.084).yaw(1.314*(end==1?f:0));
        for(int k=0;k<5;k++){
            d.box(-.111-.209*k,.938,0,.209,1.857,.126,k%2==0?PEACOCK:MOSS);
        }
        d.box(-.84,.791,.097,.167,.167,.113,GOLD);
        glint(d,-.738,1.199,.134,.146,LIGHT);
        d.pop();
        double progress=end==0?.164*sin(t*.097):f;
        double dx=end==2?.881:-.1;
        d.push(-.892+(.892+dx)*progress,1.222+(end==2?-.91*progress:-.16*progress),.791);
        d.lean(PI*.394+progress*.451);
        halo(d,.161,.073,9);
        d.box(0,-.394,0,.071,.538,.091,HONEY);
        d.box(.064,-.611,0,.18,.084,.088,GOLD);
        d.box(.058,-.471,0,.141,.048,.061,GOLD);
        d.pop();
        if(end==1){
            d.push(.554-.927*f,.196,.676);
            d.box(0,.156,0,.49,.292,.192,DARK);
            d.box(-.22,.328,0,.289,.262,.203,LEAD);
            for(int s:SIDE){
                d.box(-.22+s*.086,.483,0,.088,.115,.098,DARK);
                d.box(-.22+s*.071,.361,.107,.041,.041,.021,LIME);
            }
            rod(d,DARK,.042,.22,.193,0,.459,.422+.111*cos(.17*t),0);
            d.pop();
        }
        if(end==2){
            d.box(.644,.297+.452*f,.383,.682,.18,.423,RYE);
            loaf(d,-.716,.213,.674,.925,.23,fine);
            loaf(d,-.212,.213,.674,.928,-.311,fine);
        }
    }
}
