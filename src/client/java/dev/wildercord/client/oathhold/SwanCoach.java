package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SwanLine;
import dev.wildercord.world.sites.oathhold.CrossingBook;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** The hull and the roof have independent frames, joined by the window
 * columns. The bench location, the swing of the two gates and the
 * bearing of the running gear all follow the public clock. */
final class SwanCoach {
    private SwanCoach(){}
    static final int JADE=0x198e88, DARKSEA=0x0c4255, PALE=0x64c6ab, INK=0x171e35,
        SILK=0xfff6d9, SNOW=0xfffdfa, CLOUD=0xb4c3c6, OAK=0x7c3e27, EDGE=0x542636;
    static final int[] SIDE={-1,1};
    private static final int[] SADDLE={0x27596e,0x9c3831,0x387656,0x422961,0x882c47,0x946129};
    private static final double[] RIB={-4.96,-4.31,-3.41,-2.05,2.03,3.44,4.37,5.15};
    private static final double[] WIDTHS={.36,1.36,1.872,2.02,2.02,1.87,1.24,.24};
    private static final double[] SHEER={.89,.25,.036,0,0,.057,.394,1.297};
    private static final double[] DECK={-1.57,-1.27,-.94,-.59,-.32,-.11,0,.16};
    private static final double[] PLANK={.194,.528,.771,.939,.981,1,1,1};
    private static final int[] WOODS={0x713528,0x9e4f28,0xbf672b,0x974125,0x733424,GOLD,0x612532};
    private static void hull(FairPaint d,boolean fine){
        d.box(0,-.22,0,3.82,.394,6.91,OAK);
        for(int j=0;j<(fine?9:1);j++)d.box(fine?(j-4)*.409:0,-.042,0,
            fine?.402:3.71,.082,7.51,j%3==0?0xce8046:0xb16b3b);
        for(int i=1;i<RIB.length;i++){
            double a=RIB[i-1],b=RIB[i],ay=SHEER[i-1],by=SHEER[i],u=WIDTHS[i-1],v=WIDTHS[i];
            for(int s:SIDE){
                for(int j=1;j<PLANK.length;j++){
                    double x0=s*PLANK[j-1],x1=s*PLANK[j];
                    var p=d.pos(x0*u,DECK[j-1]+ay,a);
                    var q=d.pos(x1*u,DECK[j]+ay,a);
                    var r=d.pos(x1*v,DECK[j]+by,b);
                    var w=d.pos(x0*v,DECK[j-1]+by,b);
                    int wood=tone(WOODS[j-1],210+floorMod(i*23+j*7,42));
                    if(s==1)d.panel(p,q,r,w,wood);else d.panel(w,r,q,p,wood);
                    if(fine && j<6)rod(d,EDGE,.046,x1*u,DECK[j]+ay,a,x1*v,DECK[j]+by,b);
                }
                beam(d,GOLD,.191,.104,s*u,ay+.154,a,s*v,by+.154,b);
                beam(d,OXIDE,.212,.677,s*u,ay+.504,a,s*v,by+.504,b);
                beam(d,COPPER,.236,.093,s*u,ay+.694,a,s*v,by+.694,b);
                beam(d,CANDLE,.265,.134,s*u,ay+.913,a,s*v,by+.913,b);
                if(fine){
                    rod(d,GOLD,.054,s*(u+.122),ay+.411,a,s*(v+.122),by+.411,b);
                    if(i==3 || i==4){
                        double mid=(a+b)*.5;
                        for(int j=1;j<DECK.length;j++){
                            double t=(u+v)*.5+.044,h=(ay+by)*.5;
                            rod(d,COPPER,.126,s*t*PLANK[j-1],h+DECK[j-1],mid,s*t*PLANK[j],h+DECK[j],mid);
                        }
                    }
                }
            }
            beam(d,EDGE,.759,.176,0,ay-1.566,a,0,by-1.566,b);
            if(i<4 || i>5)beam(d,OAK,(u+v)*.866,.423,0,ay-.233,a,0,by-.233,b);
        }
        for(int s:SIDE){
            d.box(0,1.083,s*4.129,2.632,.692,.193,OXIDE);
            d.box(0,1.471,s*4.129,2.767,.121,.24,GOLD);
            d.box(0,.272,s*4.54,1.273,1.99,.891,OAK);
            for(int i=0;i<7;i++){
                double z=3.28-i*.874;
                d.box(2.061*s,.458,z,.198,.187,.198,i%2==0?GOLD:COPPER);
                if(fine)d.box(2.15*s,.482,z,.064,.078,.079,CANDLE);
            }
            if(fine){
                // The carving you only see from the street.
                d.push(s*.722,-1.386,-2.675).lean(s*.396).tip(.34);
                d.box(0,0,0,.641,.149,.527,COPPER);
                for(int f=-1;f<=1;f++){
                    d.push(f*.25,-.043,.307).yaw(f*.386);
                    d.box(0,0,.109,.226,.105,.553,0xf9a235);
                    d.box(0,-.012,.31,.148,.126,.212,GOLD);
                    d.pop();
                }
                d.pop();
            }
        }
    }

    private static void figure(FairPaint d,boolean fine){
        // A double bend. The head looks ahead of the crown and the
        // throat joins the forward coaming between two swept wings.
        d.push(0,1.35,4.557);
        oval(d,SILK,0,.29,.189,.742,.893,.778,9);
        beam(d,CLOUD,1.109,.826,0,.209,.26,0,1.082,.891);
        beam(d,SILK,1.112,.744,0,.35,.236,0,1.224,.774);
        beam(d,SNOW,.848,.814,0,1.016,.85,0,2.14,.408);
        beam(d,SILK,.758,.778,0,1.944,.482,0,3.163,.671);
        beam(d,SNOW,.791,.821,0,2.993,.658,0,3.674,1.17);
        oval(d,SNOW,0,3.597,1.267,.641,.603,.85,fine?12:7);
        d.box(0,3.51,1.879,1.055,.389,.458,INK);
        d.push(0,3.481,2.34).tip(.077);
        d.box(0,0,0,.946,.216,.871,0xe98015);
        d.box(0,.094,-.035,.74,.14,.913,GOLD);
        d.box(0,-.131,.043,.863,.071,.782,EDGE);
        d.box(0,-.209,-.014,.773,.118,.794,COPPER);
        d.box(0,-.035,.42,.734,.218,.187,INK);
        d.pop();
        for(int s:SIDE){
            d.box(s*.529,3.696,1.551,.205,.268,.421,INK);
            d.box(s*.605,3.67,1.778,.155,.224,.452,INK);
            d.box(s*.646,3.723,1.541,.068,.118,.128,CANDLE);
            if(fine){
                d.box(s*.696,3.712,1.558,.044,.068,.06,INK);
                rod(d,GOLD,.112,s*.533,3.81,1.826,s*.59,3.975,1.032);
                d.box(.316*s,3.587,2.396,.084,.073,.181,OXIDE);
                for(int j=0;j<3;j++)beam(d,j==0?SNOW:CLOUD,.146,.176,s*.44,3.731-j*.164,1.139,
                    s*.324,3.959-j*.373,.164+j*.048);
                bend(d,GOLD,.083,s*.511,.414,.754,s*.469,1.165,1.011,s*.376,2.069,.663);
            }
        }
        d.push(0,4.042,1.154);
        turn(d,9,OXIDE,-.12,.512,.19,.566,.273,.625);
        turn(d,9,GOLD,.042,.584,.199,.59,.271,.627,.205,.52);
        for(int j=0;j<7;j++){
            d.push(0,0,0).yaw(2*PI*j/7);
            beam(d,GOLD,.152,.112,0,.18,.542,0,.581,.73);
            d.box(0,.634,.758,.171,.159,.164,CANDLE);
            if(fine)d.box(0,.187,.588,.126,.126,.066,j%2==0?JADE:0xca3028);
            d.pop();
        }
        d.pop();
        d.pop();
        for(int s:SIDE){
            for(int j=0;j<(fine?8:5);j++){
                double a=fine?j/7.:j/4.;
                double z=4.77-.941*a,h=1.608-.86*a;
                double ex=1.94+a*.179,ey=1.96-2.069*a,ez=2.48-.837*sin(PI*a);
                double mx=1.668+a*.13,my=h-.083;
                double w=fine?.254:.345;
                int light=j%2==0?SNOW:SILK;
                beam(d,CLOUD,.394,w+.058,s*(.555+.44*a),h-.091,z,s*mx,my-.112,3.38);
                beam(d,light,.418,w,s*(.555+.44*a),h,z,s*mx,my,3.38);
                beam(d,CLOUD,.318,w+.024,s*mx,my-.054,3.38,s*ex,ey-.067,ez);
                beam(d,light,.342,w,s*mx,my,3.38,s*ex,ey,ez);
                if(fine)rod(d,GOLD,.059,s*(ex+.149),ey,ez+.379,s*(ex+.031),ey+.061,ez-.114);
            }
            bend(d,GOLD,.133,s*.56,1.726,4.71,s*1.719,1.671,3.381,s*2.016,2.092,2.434);
            for(int j=0;j<4;j++){
                beam(d,j%2==0?CLOUD:SILK,.363,.282,s*1.812,1.011-.218*j,-2.846,
                    s*(1.094+.224*j),1.981-.163*j,-4.897+.233*j);
            }
        }
    }

    private static void chamber(FairPaint d,int car,double open,boolean fine,int decision){
        int cloth=SADDLE[car];
        for(int i=0;i<3;i++){
            double z=i==0?1.895:i==1?-.508:-2.817;
            for(int s:SIDE){
                d.box(s*.942,.238,z,1.352,.462,.944,OAK);
                d.box(s*.942,.486,z,1.419,.14,.977,cloth);
                d.push(s*.942,.864,z-.421).tip(-.113);
                d.box(0,0,0,1.421,1.127,.194,EDGE);
                d.box(0,.119,.083,1.29,.741,.132,cloth);
                d.box(0,.555,0,1.446,.078,.239,COPPER);
                if(fine){
                    d.box(0,.593,.057,1.374,.036,.127,GOLD);
                    for(int b:SIDE)d.box(b*.547,.148,.159,.078,.599,.044,brighten(cloth,69));
                }
                d.pop();
            }
        }
        // The painted barrel roof. Stepped eaves above an open loggia.
        for(int s:SIDE){
            for(int i=0;i<5;i++){
                double h=3.35+sqrt(1-(i*.218)*(i*.218))*.991;
                int tile=i==4?DARKSEA:i==3?JADE:0x18817e;
                d.box(s*(.241+.437*i),h,0,.481,.28,8.676-i*.136,tile);
                if(fine){
                    d.box(s*(.42+.437*i),h+.161,0,.081,.071,8.635-i*.136,PALE);
                    for(int z=-3;z<=3;z+=2)
                        d.box(s*(.219+.437*i),h+.154,z,.489,.078,.081,GOLD);
                }
            }
            d.box(1.996*s,3.611,0,.566,.38,8.031,DARKSEA);
            d.box(2.153*s,3.691,0,.26,.136,8.167,GOLD);
            d.box(2.126*s,3.466,0,.261,.114,8.133,SILK);
            for(int j=-4;j<=4;j+=2){
                double z=j*.944;
                d.box(1.857*s,2.238,z,.162,2.663,.169,OXIDE);
                d.box(1.911*s,2.228,z,.122,2.326,.098,COPPER);
                for(double y:new double[]{1.134,3.211})d.box(1.876*s,y,z,.274,.298,.263,GOLD);
                for(int k:SIDE)if(abs(j+k)<5){
                    rod(d,SILK,.126,s*1.902,2.993,z,s*1.902,3.498,z+k*.61);
                    if(fine){
                        rod(d,GOLD,.081,s*1.941,2.858,z,s*1.941,3.31,z+k*.456);
                        d.box(2.15*s,3.354,z+k*.447,.198,.228,.522,j%4==0?cloth:JADE);
                        d.box(2.15*s,3.248,z+k*.447,.183,.06,.531,CANDLE);
                    }
                }
                if(fine){
                    for(int k:SIDE)d.box(1.861*s,2.162,z+k*.081,.108,1.867,.054,GOLD);
                    d.box(2.146*s,3.374,z,.24,.393,.275,SILK);
                    d.box(2.25*s,3.279,z,.127,.162,.128,GOLD);
                }
            }
            // Sliding teak top of the centre door. A brass hand grab
            // moves with it while the fixed foot rail remains in place.
            d.push(0,0,open*1.793);
            d.box(1.968*s,1.174,-.941,.105,.111,1.65,GOLD);
            for(int j=0;j<4;j++)d.box(1.967*s,.901,-1.656+j*.463,.085,.557,.088,COPPER);
            d.pop();
            if(fine){
                d.push(2.247*s,3.678,-.939).yaw(s*PI/2);
                d.box(0,0,0,1.798,.414,.121,OXIDE);
                d.box(0,0,.057,1.722,.357,.068,DARKSEA);
                for(int j=-1;j<=1;j++)d.box(j*.491,0,.117,.216,.148,.044,GOLD);
                d.pop();
                if(decision!=0){
                    d.push(2.193*s,3.621,-.941).yaw(s*PI/2);
                    inscription(d,decision,car);
                    d.pop();
                }
            }
            double z=4.049*s;
            d.box(0,3.639,z,4.298,.212,.272,SILK);
            d.box(0,3.785,z,4.464,.105,.231,GOLD);
            d.box(0,3.849,z,3.557,.681,.204,DARKSEA);
            for(int k:SIDE){
                beam(d,GOLD,.151,.16,0,4.481,z+.12*s,1.991*k,3.77,z+.12*s);
                rod(d,SILK,.133,1.862*k,2.969,z,1.113*k,3.622,z);
            }
            d.box(0,4.284,z,1.908,.386,.21,JADE);
            if(fine){
                d.push(0,4.034,z+.219*s).yaw(s<0?PI:0);
                sun(d,.459,8);
                d.pop();
            }
            if(s==-1 || fine){
                d.box(0,3.409,z,.064,.389,.062,INK);
                d.box(0,3.113,z,.279,.317,.291,0xffe194);
                for(int k:SIDE)d.box(0,3.109+k*.198,z,.331,.086,.343,OXIDE);
            }
        }
        d.box(0,4.517,0,.197,.133,8.516,GOLD);
    }

    // One small name over each of six cars. A private ledger gets
    // six silver knots in the same place. No world-global result.
    private static final String[] DEDICATION={"ORIN","MARA","TOVE","KIT","LIN","EIRA"};
    private static int glyph(char c){
        return switch(c){
            case 'A'->0b010_101_111_101_101;
            case 'E'->0b111_100_110_100_111;
            case 'I'->0b111_010_010_010_111;
            case 'K'->0b101_101_110_101_101;
            case 'L'->0b100_100_100_100_111;
            case 'M'->0b101_111_111_101_101;
            case 'N'->0b101_111_111_111_101;
            case 'O'->0b111_101_101_101_111;
            case 'R'->0b110_101_110_101_101;
            case 'T'->0b111_010_010_010_010;
            case 'V'->0b101_101_101_101_010;
            default->0;
        };
    }
    private static void inscription(FairPaint d,int choice,int car){
        d.box(0,0,.236,1.864,.791,.103,GOLD);
        d.box(0,0,.29,1.798,.725,.05,INK);
        if((choice&CrossingBook.NAMED)!=0){
            String who=DEDICATION[car];
            for(int i=0;i<who.length();i++){
                int bits=glyph(who.charAt(i));
                for(int j=0;j<15;j++)if((bits&(1<<j))!=0){
                    int u=2-j%3;
                    d.box((u+4*i+.974-who.length()*2)*.108,(j/3-2)*.107,.326,.1083,.1073,.042,CANDLE);
                }
            }
        }else{
            d.box(0,0,.328,1.675,.033,.042,CLOUD);
            for(int i=0;i<6;i++){
                d.push((i-2.5)*.28,0,.354).lean(PI/4);
                for(int s:SIDE){
                    d.box(.081*s,0,0,.049,.203,.062,SNOW);
                    d.box(0,.082*s,0,.196,.04,.05,CLOUD);
                }
                d.pop();
            }
        }
    }

    private static void hang(FairPaint d,int s,double spin,boolean fine){
        d.push(0,0,s*2.824);
        for(int k:SIDE){
            double x=k*.621;
            beam(d,INK,.103,.146,k*1.271,4.107,0,x,5.219,0);
            d.box(x,5.736,0,.089,1.211,.128,INK);
            for(int i:SIDE){
                rod(d,GOLD,.124,x,6.119,0,x,6.691,i*.701);
                d.box(x,6.775,i*.697,.123,.215,.121,OXIDE);
            }
            d.box(x,6.068,0,.281,.314,.36,COPPER);
            d.box(x,6.669,0,.136,.176,1.969,OXIDE);
            d.box(x,4.878,0,.211,.202,.198,GOLD);
            for(int sign:SIDE){
                d.box(k*.827,6.611,sign*.684,1.101,.113,.141,STEEL);
                d.push(k*1.084,6.607,.686*sign).yaw(k*PI*.5).lean(spin*k);
                if(fine){
                    d.push(0,0,0).tip(PI/2);
                    rim(d,0,.394,.365,.056,INK,12);
                    rim(d,.181,.397,.065,.033,GOLD,12);
                    rim(d,-.172,.364,.047,.05,OXIDE,9);
                    d.pop();
                    for(int i=0;i<4;i++){
                        d.push(0,0,0).lean(i*PI/4);
                        d.box(0,0,0,.721,.047,.071,COPPER);
                        d.pop();
                    }
                    d.box(0,0,.169,.214,.216,.174,GOLD);
                }else d.box(0,0,0,.669,.675,.364,STEEL);
                d.pop();
            }
        }
        d.box(0,4.575,0,1.719,.158,.212,COPPER);
        d.box(0,6.096,0,1.634,.128,.211,GOLD);
        d.pop();
    }
    static void draw(FairPaint d,int car,Car frame,double phase,boolean fine,int decision){
        double gate=span(phase,0,9,HOLD-17,HOLD-3);
        hull(d,fine);
        figure(d,fine);
        chamber(d,car,gate,fine,decision);
        double travelled=(frame.from()<6?stop(frame.from()).z+END:3*END-stop(frame.from()).z+WIDTH*PI)+frame.run();
        for(int s:SIDE)hang(d,s,-travelled/.394,fine);
    }
}
