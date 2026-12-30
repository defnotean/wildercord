package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.GuildSquare.Trade;
import static java.lang.Math.*;

/** Working bench samples, built in the hands. Each design changes a
 * moving or load-bearing part of the model. One scene at a time per
 * square, with small hardware omitted at distance. */
final class ProofModel {
    private ProofModel(){}
    private static final int ASH=0x743937,WOOD=0xb57746,BRASS=0xf8b955,LIGHT=0xffefca;
    private static final int INK=0x25345d,STEEL=0x96b6cd,SILK=0x3d8998,GLASS=0x8ee8e7;
    private static final int FIRE=0xea602d,LEAF=0x6cc86e,VIOLET=0x85598d,RED=0xc83c53;
    private static final int[] SIDES={-1,1};
    private static void ring(FairPaint d,double x,double y,double z,double radius,int c){
        for(int i=0;i<8;i++){
            double a=i*PI/4;
            d.push(x,y,z).lean(a);
            d.box(0,radius,0,.931*radius,.292,.304,c);
            d.pop();
        }
    }
    private static void water(FairPaint d){d.box(0,.218,0,5.43,.37,2.327,SILK);}
    private static void drop(FairPaint d,double x,double y,int c){
        d.box(x,y,0,.418,.491,.425,c);d.box(x,y+.292,0,.22,.19,.22,c);
    }
    private static void wheel(FairPaint d,double angle,int trim){
        d.box(0,.963,.33,.572,1.962,.472,ASH);
        d.push(0,1.838,0).lean(angle);
        ring(d,0,0,0,1.522,WOOD);
        for(int i=0;i<4;i++){
            d.push(0,0,0).lean(i*PI/4);
            d.box(0,0,0,3.772,.166,.247,i==0?trim:BRASS);
            d.pop();
        }
        d.box(0,0,0,.667,.666,.726,trim);
        d.pop();
    }
    static void draw(FairPaint d,Trade trade,boolean b,double age,int lod){
        double t=age*.147;
        double wiggle=sin(t);
        double down=pow(max(0,cos((age-45)*.22)),4);
        double test=.5+.5*wiggle;
        int trim=b?SILK:RED;
        switch(trade){
            case DROP->{
                d.box(0,1.574,0,2.573,3.141,.448,WOOD);
                d.box(0,2.442,-.369,.838,.471,.637,BRASS);
                d.push(0,2.391,b?.661:-.661).tip((b?.931:-.931)*(1-down));
                d.box(0,-.691,0,.273,1.510,.299,INK);
                d.box(0,-1.313,0,1.561,.583,.594,b?STEEL:BRASS);
                d.pop();
                if(b)d.box(-1.293,1.56,0,.327,.381,2.082,STEEL);
            }
            case WYRM->{
                for(int i=-1;i<=1;i++){
                    d.box(i*1.571,.591,0,1.146,1.139,1.45,FIRE);
                    d.box(i*1.571,1.192,0,1.361,.35,1.584,test>.59?INK:SILK);
                }
                if(b){
                    d.push(0,2.278,.134).tip(wiggle*.23);
                    d.box(0,0,0,5.227,.392,2.411,ASH);
                    d.box(0,-.426,.997,5.22,1.11,.24,WOOD);
                    d.pop();
                }else{
                    d.box(0,.303,-1.207,2.448,.488,.323,test>.471?INK:GLASS);
                    d.box(.837*wiggle,.516,-1.389,.281,.174,.139,LIGHT);
                }
            }
            case WATCH->{
                d.box(0,1.262,0,2.631,2.505,.897,WOOD);
                d.box(0,1.366,-.485,2.158,2.112,.232,LIGHT);
                ring(d,0,1.339,-.632,1.093,BRASS);
                d.push(0,1.34,-.86).lean(t);
                d.box(0,.398,0,.191,.941,.191,INK);d.pop();
                d.push(1.122,2.428,0).lean(-.447-.898*down);
                d.box(0,.495,0,.224,1.196,.197,STEEL);
                d.box(0,.996,0,.681,.412,.569,b?WOOD:RED);d.pop();
                if(b)d.stroke(1.826,2.75,0,2.539,.39+.42*down,-1.114,.156,SILK);
                else d.box(.451,2.898,0,1.063,.727,.859,BRASS);
            }
            case LANTERN->{
                d.push(0,b?3.891:.414,0).lean(wiggle*(b?.286:.075));
                if(b){ring(d,0,-.358,0,.495,STEEL);d.push(0,-3.409,0);}
                d.box(0,1.361,0,1.733,1.861,1.628,GLASS);
                d.box(0,1.192,-.864,.606,1.071+.29*down,.242,BRASS);
                for(int s:SIDES)d.box(0,1.362+s*.954,0,2.116,.306,1.997,INK);
                if(b)d.pop();
                else for(int i=0;i<3;i++){
                    double a=i*PI*2/3.;
                    d.stroke(0,.56,0,1.443*cos(a),-.371,1.24*sin(a),.359,BRASS);
                }
                d.pop();
            }
            case HELM->{
                d.box(0,1.493,0,3.348,2.977,2.193,STEEL);
                d.box(0,2.957,0,2.346,.531,1.643,INK);
                d.box(0,1.633,-1.176,3.033,.348,.253,INK);
                for(int s:SIDES){
                    d.push(s*1.676,1.251,0).lean(s*(.323+.139*wiggle));
                    if(b){d.box(.537*s,0,0,1.301,.531,.561,BRASS);d.box(1.026*s,-.326,0,.509,.843,.562,BRASS);}
                    else d.box(.583*s,0,0,1.497,1.832,1.141,BRASS);
                    d.pop();
                }
            }
            case KEYS->{
                d.box(1.971,1.674,.296,.594,3.395,.712,WOOD);
                d.box(-.31,1.642,.342,3.772,3.226,.399,ASH);
                d.box(.578+test*.927,1.721,-.154,2.074,.541,.503,STEEL);
                d.box(.526+test*.927,1.755,-.474,.428,.953,.518,BRASS);
                if(b)d.stroke(1.477,3.624,-.62,1.477,.124,-.62,.121,SILK);
                else d.box(1.682,2.073,-.418,.862,.203,.309,LIGHT);
            }
            case DIRIGIBLE->{
                d.box(0,2.704,.47,5.542,.268,.421,WOOD);
                for(int i=-1;i<=1;i++){
                    d.push(i*1.72,2.712,.478).tip(.327*sin(t+i));
                    d.box(0,-1.061,-.24,1.429,1.522,.29,LIGHT);
                    d.box(0,-.948,-.436,.654,.326,.236,RED);
                    if(b)ring(d,0,-.137,0,.436,SILK);
                    else d.box(0,-.081,0,1.424,.748,.496,BRASS);
                    d.pop();
                }
            }
            case ENGINE->{
                d.box(0,1.248,0,4.627,.466,1.693,WOOD);
                d.box(0,2.437,.747,4.611,1.855,.317,WOOD);
                for(int s:SIDES)d.box(s*1.827,.663,0,.452,1.32,1.41,ASH);
                double y=b?2.32:.443,z=b?.393:-.876;
                d.box(0,y,z,4.726,.481,.49,FIRE);
                d.box(wiggle*1.76,y,z,.916,.516,.55,BRASS);
                d.box(.176,b?2.597:.682,z-.273,1.583,b?1.623:.94,.352,LIGHT);
            }
            case ORBIT->{
                double angle=t*.57;
                d.box(0,1.686,.729,.316,3.327,.372,WOOD);
                ring(d,0,1.838,0,1.707,b?INK:BRASS);
                d.box(0,1.835,-.272,.894,.844,.917,FIRE);
                d.push(0,1.838,-.292).lean(angle);
                if(b)d.box(0,.843,0,.206,1.831,.219,BRASS);
                d.box(0,1.688,0,.563,.578,.573,LIGHT);
                d.pop();
            }
            case OWL->{
                d.box(0,1.191,.027,3.261,2.382,1.072,INK);
                d.box(0,1.217,-.563,2.772,1.981,.22,LIGHT);
                d.box(-1.476,1.15,-.471,.357,2.279,.469,BRASS);
                d.box(.171,1.646,-.746,1.388,.223,.193,RED);
                if(b){
                    d.stroke(1.174,1.517,0,2.238,2.794+.295*wiggle,0,.422,SILK);
                    for(int i=0;i<3;i++)d.box(1.491+i*.247,2.226+i*.267+.21*wiggle,0,.797,.269,.395,GLASS);
                }
                else for(int s:SIDES){
                    d.box(.627*s,2.56,0,1.19,1.22,.606,BRASS);
                    d.box(.627*s,2.573,-.401,.57,.612-.49*down,.301,INK);
                }
            }
            case TONIC->{
                d.box(0,.893,0,2.31,1.789,2.101,GLASS);
                ring(d,1.488,1.072,.172,.628,BRASS);
                d.box(0,1.856,0,2.491,.271,2.247,LIGHT);
                if(b){
                    d.box(-1.417,1.864,0,.921,.468,.633,LEAF);
                    drop(d,-1.79,2.361+test*.573,LEAF);
                }
                else d.box(.721*wiggle,.913,-1.18,.661,.64,.41,LEAF);
            }
            case LENS->{
                d.box(0,.91,.576,.366,1.821,.353,WOOD);
                ring(d,0,1.888,0,1.616,BRASS);
                d.stroke(-2.714,1.95+wiggle*.15,-.071,1.483,1.884,-.071,.172,RED);
                d.stroke(.667,.538,0,.694,2.727,0,.183,STEEL);
                if(b)for(int s:SIDES)d.box(.682+s*.471,1.946,-.257,.162,.961,.247,SILK);
                else d.box(.682,1.946,-.257,1.286,.143,.247,INK);
            }
            case QUILL->{
                d.box(0,.312,0,4.611,.32,2.772,LIGHT);
                for(int i=-1;i<=1;i++)d.box(-.283,.516,.709*i,3.027,.099,.168,INK);
                if(b)d.box(1.257*wiggle,.645,0,1.22,.17,2.663,SILK);
                else{
                    d.box(0,1.512,wiggle,4.76,.311,.607,WOOD);
                    for(int s:SIDES)d.box(2.171*s,.947,wiggle,.395,1.162,.594,WOOD);
                }
            }
            case SUMS->{
                for(int s:SIDES)d.box(2.316*s,1.156,0,.481,2.313,.434,WOOD);
                for(int i=0;i<(b?2:1);i++){
                    double y=.884+.884*i;
                    d.box(0,y,0,4.598,.153,.18,BRASS);
                    for(int j=-1;j<=1;j++)d.box(1.041*j+.51*wiggle,y,0,.625,.73,.61,i==0&&j==1?INK:RED);
                }
            }
            case BLOOM->{
                d.box(0,.397,0,4.511,.717,2.488,ASH);
                for(int s:SIDES)d.box(s*1.597,.926,0,1.469,.415,2.426,STEEL);
                d.box(0,.819,0,b?1.953:1.136,b?.739:.618,1.106,b?LEAF:FIRE);
                for(int s:SIDES)d.stroke(0,1.127,0,s*.761,1.649+test*.76,.139,.453,LEAF);
            }
            case MOON->{
                d.box(0,1.167,.627,3.239,1.622,.47,ASH);
                d.push(0,.87,-.514).lean(wiggle*(b?.174:.721));
                d.box(0,0,0,1.233,1.227,.418,down>.28?LIGHT:STEEL);
                if(b)d.box(.032,1.303,0,.327,2.353,.341,WOOD);
                else d.box(-.22,-.593,0,1.735,.274,.552,BRASS);
                d.pop();
            }
            case SILK->{
                d.push(wiggle*(b?.177:.641),1.333,0).lean(wiggle*(b?.25:.68));
                d.box(0,0,0,1.976,1.756,1.733,RED);
                for(int s:SIDES)d.box(s*1.124,0,0,.452,2.217,2.211,WOOD);
                d.pop();
                if(b)for(int s:SIDES)d.stroke(0,.174,0,1.827*s,1.348,0,.572,SILK);
                else d.box(.418,.223,0,2.784,.263,1.427,BRASS);
            }
            case CITRON->{
                d.box(0,1.235,0,2.339,2.346,2.272,BRASS);
                d.box(-.315,2.515,0,1.266,.437,.846,LEAF);
                for(int i=0;i<8;i++){
                    double q=i*.417+t*.34;
                    d.box(cos(q)*1.585,1.93-.173*i,sin(q)*1.374,.816,b?.436:.239,.57,b?LIGHT:FIRE);
                }
            }
            case NOODLES->{
                for(int s:SIDES)d.box(s*.969,.441,0,.416,.914,1.381,b?ASH:BRASS);
                d.box(0,1.122,0,2.871,1.029,1.982,LIGHT);
                d.box(0,1.688,0,3.352,.437,2.325,RED);
                if(b){
                    d.push(-1.286,1.916,0).lean(.331+.349*wiggle);
                    d.box(1.371,0,0,3.154,.311,1.863,WOOD);
                    d.box(2.063,.393,0,2.463,.311,.45,BRASS);d.pop();
                }else for(int i=-1;i<=1;i++)d.box(.684*i,.487+.186*test,-.57,.194,.692,.211,GLASS);
            }
            case TIGER->{
                d.box(0,2.16,.118,3.377,2.226,1.377,FIRE);
                for(int s:SIDES){
                    d.box(s*1.226,3.286,.087,.643,.654,.909,ASH);
                    d.box(s*.861,2.331,-.667,.691,.311,.362,INK);
                    d.push(s*.899,1.421,-.514).lean(s*(b?.47*wiggle:.078)).tip(b?.143:.224*wiggle);
                    d.box(0,-.516,0,.527,1.149,.519,LIGHT);
                    d.box(0,-1.097,0,.302,.326,.311,LIGHT);
                    if(b)d.box(.253*s,.216,0,.192,1.461,.186,SILK);
                    else d.box(0,.044,-.281,.348,.304,.374,WOOD);
                    d.pop();
                }
            }
            case CARPET->{
                d.box(0,.374,0,5.109,.584,2.646,VIOLET);
                d.box(1.583,b?.681:.417,-.04,1.991,b?.332:.227,2.633,b?WOOD:GLASS);
                d.push(-1.711,.937,.52).yaw(wiggle*.481);
                d.box(1.802,1.181,0,3.75,2.33,.311,ASH);
                d.box(3.161,1.014,-.242,.546,.426,.326,BRASS);
                d.pop();
            }
            case FAN->{
                for(int s:SIDES){
                    d.push(.614*s,.311,0).lean(-s*(b?.207:.474));
                    for(int i=-2;i<=2;i++){
                        d.push(0,0,0).lean(i*(.193+.141*test));
                        d.box(0,1.044,0,.136,2.224,.182,BRASS);
                        d.box(0,1.947,0,.791,1.167,.257,i%2==0?RED:LIGHT);
                        d.pop();
                    }
                    d.pop();
                }
                if(b)d.box(0,.288,0,2.741,.27,.338,SILK);
            }
            case SWEETS->{
                if(b)for(int i=-1;i<=1;i++){
                    d.box(i*1.55,.617,0,1.192,1.208,1.272,i==0?SILK:VIOLET);
                    drop(d,i*1.55,1.433+.117*cos(t+i),RED);
                }else{
                    d.push(.12,1.56,0).lean(wiggle*.474);
                    d.box(-.949,0,0,2.957,.344,.432,STEEL);
                    d.box(1.019,0,0,1.862,.638,1.59,STEEL);
                    d.box(1.175,-.51,0,1.046,.577,.943,BRASS);
                    drop(d,1.029,.49,RED);d.pop();
                }
            }
            case HARP->{
                for(int s:SIDES)d.box(1.933*s,1.515,.216,.467,3.024,.58,WOOD);
                d.box(0,2.948,.216,4.098,.423,.62,BRASS);
                for(int i=-1;i<=1;i++)d.stroke(i*1.043,0,0,1.043*i+.069*sin(t*5+i),2.976,0,.124,LIGHT);
                if(b)ring(d,wiggle*1.047,1.617,-.346,.412,SILK);
                else d.box(wiggle*1.047,1.617,-.346,1.023,.752,.467,RED);
            }
            case KEEL->{
                water(d);
                d.push(0,.896,0).lean(.167*wiggle);
                d.box(0,0,0,4.625,.937,1.882,WOOD);
                d.box(0,.571,0,3.311,.292,2.26,ASH);
                d.box(0,b?-.117:1.026,-1.126,1.752,.728,.313,b?LIGHT:BRASS);
                if(!b)for(int s:SIDES)d.box(.953*s,1.116,-1.184,.233,.954,.326,INK);
                d.pop();
            }
            case MILL->{
                d.box(0,1.316,0,.583,2.619,.54,ASH);
                d.push(0,1.939,-.433).lean(t*.91);
                for(int i=0;i<4;i++){
                    d.push(0,0,0).lean(i*PI*.5);
                    d.box(0,.87,0,.173,1.831,.187,BRASS);
                    d.box(.283,b?.701:1.324,0,.593,.947,.236,b?SILK:LIGHT);
                    d.pop();
                }
                d.pop();
            }
            case WAVE->{
                d.push(0,1.543,0).lean(.34*wiggle);
                d.box(0,-.121,0,2.366,1.969,1.119,SILK);
                for(int i=-1;i<=1;i++)d.box(i*.836,1.156,0,.617,1.235,.987,SILK);
                if(b)ring(d,.476,1.128,-.633,.52,BRASS);
                else d.box(0,-.843,-.566,2.651,.511,.543,RED);
                d.box(b?.477:0,b?1.117:-.82,-.949,.626,.631,.616,LIGHT);
                d.pop();
            }
            case WHALE->{
                water(d);
                d.box(.22,.642+.372*test,.146,3.395,.816,1.206,INK);
                d.box(-1.594,1.151+.37*test,.173,.758,.511,1.517,STEEL);
                d.box(1.031,.835+.38*test,-.511,.221,.221,.293,LIGHT);
                if(b)d.box(0,.438,-1.099,5.263,.36,.245,test>.51?INK:GLASS);
                else{
                    d.push(-.59,1.046+.37*test,-.764).lean(.212+.921*test);
                    d.box(0,.635,0,.775,1.346,.296,FIRE);
                    d.pop();
                }
            }
            case LOBSTER->{
                d.box(0,.716,0,3.397,1.388,1.962,WOOD);
                for(int i=-1;i<=1;i++)d.box(i*.91,.729,-1.026,.185,1.351,.173,BRASS);
                d.push(-1.661,1.472,0).lean(.628*test);
                d.box(1.669,0,0,3.463,.302,2.013,ASH);
                if(b)ring(d,3.019,.736,0,.586,RED);
                else d.stroke(3.056,0,0,3.927,1.39,0,.379,BRASS);
                d.pop();
            }
            case HELM_WHEEL->{
                wheel(d,wiggle*.818,BRASS);
                if(b)d.box(.591*wiggle,.547,-.283,.743,.674,.478,STEEL);
                else d.box(1.584,1.771,-.161,.464,1.166,.461,ASH);
            }
            case LIGHT->{
                d.box(0,1.435,.33,3.289,2.829,.833,INK);
                d.box(0,1.476,-.196,2.792,2.242,.457,GLASS);
                d.box(0,1.51,-.487,1.715,.546+test,.175,BRASS);
                if(b)ring(d,0,1.441,-.596,1.317,FIRE);
                else d.box(0,.393,-.607,1.595,.294+.31*wiggle*wiggle,.371,STEEL);
            }
            case NET->{
                d.box(0,.33,0,3.211,.472,.477,WOOD);
                for(int s:SIDES){
                    d.push(0,.434,0).lean(s*(.483+.431*test));
                    d.box(0,1.392,0,.274,2.841,.323,b?SILK:BRASS);
                    d.pop();
                }
                for(int i=1;i<=3;i++)d.box(0,.421+i*.591,0,i*(.929+.399*test),.154,.156,STEEL);
                if(b)d.stroke(0,.377,0,2.879,.851+test,0,.211,RED);
                else d.box(0,.643,0,.674,.677,.687,BRASS);
            }
        }
        if(lod==2)d.box(2.887,.088,-1.446,.828,.171,.432,trim);
    }
}
