package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.BlankFare;
import dev.wildercord.world.sites.oathhold.ShoreFolk;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Enamel and hammered copper over the old glass. Each person has
 * what they took ashore. Only light and the water move until the
 * visitor has heard the story. The last frame has no human figure. */
final class HighWaterMarks {
    private HighWaterMarks(){}
    private static final int FOAM=0xffeac6,NOON=0x52faf6,INKBLUE=0x171539,TWILIGHT=0x184362,
        RUBY=0x9b193e,PASTEL=0xff9a83,FAWN=0xc07446,SUN=0xf8af47;
    private static final int[] JACKETS={0x00b8a5,0xef3d4a,0x7c47da,0xff7231,0x1572b7,0xf75e85,0x218c73,
        0xe6393c,0x13b2bf,0x404b9e,0x3da77a,0xc5542b,0x9e3397,0x267fad};
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double x=eye.pos.x-home.getX(),z=eye.pos.z-home.getZ();
        if(x<898 || x>955 || abs(abs(z)-185)>92)return;
        var l=mc.level;
        int record=BlankFare.read(mc.player);
        double t=l.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(var f:ShoreFolk.ALL){
            var b=home.offset(BlankFare.plaque(f.id()));
            double a=b.getX()-.041,h=home.getY(),k=b.getZ()+.5;
            double r=eye.pos.distanceToSqr(a,h+5,k);
            if(r>=56*56 || !eye.cullFrustum.isVisible(new AABB(a-1.5,h+1,k-4,a+.06,h+10,k+4)))continue;
            if(!l.getChunkSource().hasChunk(b.getX()>>4,b.getZ()>>4) || !l.getBlockState(b).is(Blocks.CHISELED_TUFF))continue;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(a-eye.pos.x,h-eye.pos.y,k-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(-PI*.5);
                glass(d,f.id(),t,record,r<21*21?2:r<32*32?1:0);
                d.pop();
            });
            stack.popPose();
        }
    }
    private static void ring(FairPaint d,int color,double x,double y,double z,double r,double band,int n){
        d.push(x,y,z).tip(PI*.5);
        turn(d,n,color,-.04,r-band,-.048,r,.028,r,.052,r-.028,.052,r-band);
        d.pop();
    }
    private static void disc(FairPaint d,int color,double x,double y,double z,double r,int n){
        d.push(x,y,z).tip(PI*.5);
        turn(d,n,color,-.026,r,.021,r,.026,0);
        d.pop();
    }
    static void glass(FairPaint d,int id,double t,int record,int k){
        glow(d);d.preserveFaces();
        boolean awake=BlankFare.lit(record,id);
        int trim=awake?LIGHT:GOLD,shade=id<=7?TWILIGHT:CLARET;
        double q=t*.093+id;
        int n=k>0?24:12;
        d.box(0,1.5,.048,.783,.755,.103,INKBLUE);
        d.push(0,1.499,.129).lean(PI*.25);
        d.box(0,0,0,.529,.529,.11,GOLD);
        d.box(0,0,.067,.367,.367,.13,awake?LIGHT:shade);
        d.pop();
        d.push(0,5.68,.066);
        disc(d,INKBLUE,0,0,0,2.436,n);
        ring(d,trim,0,0,.054,2.368,.114,n);
        ring(d,shade,0,0,.078,2.136,.558,n);
        for(int i=0;i<12;i++){
            d.push(0,0,.151).lean(PI*i/6+(id%2==1?PI/12:0));
            shard(d,awake?HONEY:JACKETS[id-1],trim,0,1.495,.01,0,2.224,.01,.174,.05,k>0);
            d.pop();
        }
        if(id==14)fare(d,BlankFare.sign(record),t);
        else{
            d.push(0,.147,.225).scale((id&1)==0?1:-1,1,1);
            figure(d,id,t,awake,k);
            d.pop();
        }
        // A common waterline from one pane to the next.
        for(int j=0;j<3;j++)for(int i=-5;i<5;i++){
            double x=i*.483,y=-1.63-j*.301;
            double w=q*.38+1.76*j;
            double a=.119*cos(4.5*x+w),b=.119*cos(4.5*(x+.483)+w);
            beam(d,j==1?TWILIGHT:awake?NOON:j==0?JADE:SKY,.096,.123,
                x,y+a,.493+.084*j,x+.483,y+b,.493+.084*j);
        }
        d.pop();
    }
    private static void figure(FairPaint d,int id,double t,boolean live,int k){
        int coat=JACKETS[id-1];
        int hair=switch(id%4){case 0->BROWN;case 1->INKBLUE;case 2->CINNAMON;default->ASH;};
        int skin=switch(id%5){case 0->0x9c593e;case 1->0xc9774b;case 2->0xf6ad70;case 3->0x92503d;default->0xe49b6b;};
        double breath=live?.056*sin(t*.109+id):0;
        double small=id==7?.807:1;
        d.push(-.19,-1.794,0).scale(small).lean(breath*.672);
        // Cloak, high collar and lining.
        for(int i=-4;i<5;i++){
            double h=1.811+.303*cos(i*.511);
            d.box(i*.212,h*.5,.039,.226,h,.178,i==-4 || i==4?GOLD:i%2==0?coat:tone(coat,178));
        }
        for(int s:SIDE){
            rod(d,FOAM,.193,s*.843,1.924,.131,.021,1.336,.212);
            rod(d,GOLD,.079,s*.831,1.763,.252,s*.074,1.175,.265);
        }
        disc(d,GOLD,0,1.237,.212,.21,8);
        d.box(0,2.082,0,.58,.49,.164,skin);
        d.push(.019,2.624,.063).lean(.074+breath+((id%3)-1)*.103);
        d.box(.064,0,.033,1.179,1.172,.258,skin);
        d.box(-.546,.149,.055,.265,.986,.338,hair);
        d.box(-.21,.562,.066,.894,.286,.281,hair);
        d.box(.621,-.036,.161,.242,.191,.181,skin);
        d.box(.372,.133,.196,.139,.182,.12,INKBLUE);
        d.box(.379,.181,.268,.071,.061,.02,FOAM);
        d.box(.347,.301,.201,.289,.082,.072,hair);
        d.box(.504,-.263,.177,.213,.072,.074,RUBY);
        d.box(-.444,-.143,.209,.227,.224,.139,GOLD);
        switch(id){
            case 2 -> {
                d.box(.054,.481,.021,1.171,.476,.347,skin);
                d.box(.314,.561,.209,.362,.086,.036,FOAM);
                d.box(-.435,-.559,.142,.675,.354,.214,hair);
            }
            case 3 -> {
                for(int i=-1;i<=1;i++)oval(d,FOAM,.441*i,.748+.117*cos(i*2),.075,.381,.314,.203,7);
                d.box(-.034,.551,.175,1.472,.203,.216,GOLD);
            }
            case 6,8,11,13 -> {
                rod(d,hair,.34,-.457,.526,.091,-.853,-.751,.183);
                d.box(-.811,.329,.031,.363,.872,.183,hair);
                for(int i=-2;i<=2;i++){
                    d.push(i*.282,.649-.041*i*i,.256).lean(i*PI*.126);
                    d.box(0,0,0,.298,.298,.096,id==6?FOAM:CORAL);
                    d.box(0,0,.07,.142,.13,.042,GOLD);
                    d.pop();
                }
            }
            case 4,7,9,10 -> {
                d.box(.069,.571,.162,1.634,.161,.274,INKBLUE);
                d.box(-.045,.777,.096,1.222,.337,.29,coat);
                d.box(0,.724,.254,.32,.26,.094,GOLD);
                if(id==10)shard(d,CORAL,GOLD,-.451,.696,.164,-.884,1.185,.083,.221,.106,true);
            }
            default -> {
                d.box(.143,.498,.145,1.22,.251,.233,hair);
                d.box(.442,.686,.114,.627,.175,.16,hair);
                d.box(-.357,.754,.152,.668,.284,.205,hair);
            }
        }
        d.pop();
        double v=.829+.793*breath;
        beam(d,coat,.402,.249,-.71,1.748,.207,-.894,.847,.257);
        beam(d,coat,.444,.29,-.891,.818,.251,.077,.64,.271);
        beam(d,coat,.431,.249,.782,1.705,.202,1.194,1.184,.274);
        rod(d,FOAM,.228,1.135,1.192,.277,1.298,1.503+v*.17,.238);
        d.box(1.261,1.622+breath,.273,.293,.293,.187,skin);
        d.push(1.341,2.124+breath,.315).lean(-.063+breath);
        emblem(d,id,k);
        d.pop();
        d.pop();
    }
    private static final int CINNAMON=0xae4c25,BROWN=0x4c292c;
    static void emblem(FairPaint d,int id,int k){
        switch(id){
            case 1 -> {
                rod(d,GOLD,.079,.178,-.197,0,.178,.643,0);
                oval(d,GOLD,-.034,-.184,.071,.241,.153,.084,7);
                shard(d,LIGHT,HONEY,.175,.713,.019,.492,.24,.063,.123,.065,k>0);
            }
            case 2 -> {
                ring(d,BRASS,0,.418,0,.245,.079,10);
                d.box(0,.025,0,.497,.763,.137,LIGHT);
                for(int s:SIDE)d.box(s*.234,0,.072,.071,.726,.118,GOLD);
                d.box(0,.331,.104,.623,.148,.126,GOLD);
                d.box(0,-.384,.105,.601,.173,.169,BRASS);
            }
            case 3 -> {
                d.box(0,-.334,.051,.988,.13,.212,CANDLE);
                for(int i=-2;i<=2;i++)d.box(.154*i,-.107+.132*cos(i),.166,.127,.398+.161*cos(i),.176,i%2==0?FAWN:GOLD);
            }
            case 4 -> {
                ring(d,GOLD,0,.43,0,.241,.087,9);
                rod(d,HEMP,.062,0,.453,0,0,-.085,0);
                shard(d,STEEL,MILK,0,-.416,0,0,.113,0,.341,.16,k>0);
            }
            case 5 -> {
                for(int i:SIDE){
                    d.box(i*.25,.022,0,.348,.7,.2,CINNAMON);
                    d.box(i*.25,.351,.041,.432,.163,.191,GOLD);
                    d.box(i*.25+.071,-.298,.061,.517,.187,.192,FAWN);
                }
            }
            case 6 -> {
                for(int i=0;i<5;i++)d.box(-.313+.158*i,.159*cos(i*1.36),0,.181,.604,.185,FOAM);
                rod(d,GOLD,.081,-.42,-.36,.14,.32,-.36,.14);
            }
            case 7,8 -> {
                oval(d,id==7?MOSS:FAWN,-.121,-.104,.056,.356,.234,.148,8);
                oval(d,id==7?JADE:GOLD,.168,.164,.073,.246,.283,.131,7);
                d.box(.388,.142,.161,.231,.118,.152,BRASS);
                d.box(.232,.201,.205,.085,.084,.06,INKBLUE);
                shard(d,CLARET,RUBY,-.234,-.158,.177,-.516,.227,.166,.158,.07,false);
            }
            case 9 -> {
                d.box(0,0,0,.831,.622,.123,FOAM);
                for(int i:SIDE)rod(d,FAWN,.051,.398*i,.26,.104,0,-.013,.104);
                disc(d,CORAL,0,0,.136,.122,7);
            }
            case 10 -> {
                ring(d,CANDLE,0,.33,0,.119,.055,8);
                d.push(0,.356,0).tip(PI).scale(1,1,.482);
                turn(d,9,GOLD,0,.08,.18,.241,.41,.269,.6,.436,.64,0);
                d.pop();d.box(0,-.333,0,.153,.183,.135,BRASS);
            }
            case 11 -> {
                d.box(0,.016,.075,.567,.528,.157,PASTEL);
                for(int i=0;i<3;i++)d.box(-.208+.2*i,.369,.076,.143,.405-.086*i,.153,FOAM);
            }
            case 12 -> {
                ring(d,HEMP,0,.142,.044,.369,.107,10);
                for(int i=0;i<4;i++)d.box(0,-.318+i*.125,.115,.624+.098*i,.119,.213,i%2==0?FAWN:GOLD);
            }
            default -> flowers(d);
        }
    }
    static void flowers(FairPaint d){
        for(int i=0;i<9;i++){
            d.push(0,0,.054).lean(i*PI*2/9);
            d.box(0,.369,0,.225,.252,.183,i%3==0?FOAM:i%3==1?CORAL:JADE);
            d.box(0,.367,.103,.113,.111,.128,GOLD);
            d.pop();
        }
    }
    private static final int HEMP=0xf3c478,MILK=0xffecc4;
    private static void fare(FairPaint d,int sign,double t){
        d.push(0,0,.272).lean(.058*sin(.089*t));
        if(sign==2){
            rod(d,GOLD,.106,0,-.634,0,0,1.417,0);
            for(int i:SIDE){
                shard(d,i<0?CORAL:FOAM,GOLD,.128*i,1.221,.063,1.14*i,-.281,.083,.409,.115,true);
                beam(d,GOLD,.167,.341,.869*i,-1.216,.071,1.718*i,-.477,.071);
            }
            d.box(0,-.966,.044,1.953,.646,.173,CINNAMON);
            d.box(0,-.671,.101,2.519,.162,.151,GOLD);
            for(int i:SIDE)disc(d,NOON,i*.478,-1,.153,.14,8);
        }else if(sign==1){
            d.lean(-PI*.24);
            rod(d,HONEY,.171,0,-1.254,0,0,1.709,0);
            d.box(0,1.723,.025,.623,.197,.113,GOLD);
            shard(d,JADE,GOLD,0,-1.964,0,0,-.391,0,.387,.185,true);
        }else{
            ring(d,CINNAMON,0,0,.164,1.193,.093,20);
            d.scale(1.65);
            flowers(d);
        }
        d.pop();
    }
}
