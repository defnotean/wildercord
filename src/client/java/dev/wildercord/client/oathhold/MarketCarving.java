package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static java.lang.Math.*;

/** Work shared by the street counter, the auctioneers, and the
 * hamper on the flying boat. Keep the silhouettes at distance. */
final class MarketCarving {
    private MarketCarving(){}
    static final int PAPRIKA=0xe62926,CHERRY=0x981323,DEEP=0x151437,AZURE=0x1336ce,REED=0xea9434,
        LINEN=0xfff1bd,MARINE=0x074160,CELADON=0x079489,CREST=0x5af5d3,PEARL=0xfff9f2;
    private static final double[] X={-1,-.885,-.673,-.392,-.062,.241,.467,.636,.684};
    private static final double[] TOP={.082,.176,.279,.314,.291,.226,.144,.105,.094};
    private static final double[] BELLY={.015,-.104,-.252,-.285,-.247,-.149,-.068,-.032,-.022};
    private static final int[] SILVER={0x142f6c,0x3855ac,0x8398cb,0xc7d8ed,0xfff8e1,0xffdda0,0xf6ddc8,0x94a6d2,0x586fbd,0x304d92};
    private static final int[] RUBY={0x7a1125,0xb81527,0xdf2a23,0xff623e,0xffb986,0xffe3b5,0xffcfa7,0xfd6542,0xd52b25,0x9d1429};
    private static Vector3f rib(FairPaint d,int i,int j,int n){
        double z=sin(2*PI*j/n);
        double h=(TOP[i]+BELLY[i])*.5,r=(TOP[i]-BELLY[i])*.5;
        return d.pos(X[i],h+r*cos(2*PI*j/n),z*r*.697);
    }
    static void fish(FairPaint d,boolean red,boolean gilded,int detail){
        int[] skin=red?RUBY:SILVER;
        int lip=gilded?GOLD:red?0xff8c55:LINEN;
        int tail=gilded?GOLD:red?0xfc301b:0x244abc;
        boolean fine=detail>1;
        int n=detail==0?6:10;
        for(int i=0;i<X.length-1;i++){
            var a=rib(d,i,0,n);
            var b=rib(d,i+1,0,n);
            for(int j=0;j<n;j++){
                var c=rib(d,i+1,j+1,n);var e=rib(d,i,j+1,n);
                d.panel(a,e,c,b,skin[j*10/n]);
                b=c;a=e;
            }
        }
        for(int s:SIDE){
            double end=s>0?.361:-.308;
            plume(d,tail,lip,.46,.038,0,.974,end,0,.174,.08,fine);
            if(detail>0)rod(d,lip,.044,.59,.037,0,1,end,0);
            d.push(-.68,.116,s*.176).tip(s*PI/2);
            turn(d,n,DEEP,-.032,.095,.028,.093);
            turn(d,n,GOLD,.026,.086,.047,.071);
            turn(d,n,DEEP,.049,.058,.051,0);
            if(detail>0)d.box(-.018,.061,-s*.023,.036,.014,.034,PEARL);
            d.pop();
            if(detail>0){
                bend(d,lip,.051,-1,.08,s*.01,-.891,.11,s*.062,-.742,-.095,s*.147,-.831,-.125,s*.081,-.993,-.066,s*.01);
                bend(d,gilded?COPPER:skin[1],.029,-.502,.159,s*.174,-.421,.017,s*.219,-.497,-.166,s*.163,-.616,-.201,s*.108);
                plume(d,tail,lip,-.355,-.12,s*.189,.041,-.065,s*.359,.119,.198,fine);
            }
            if(fine){
                for(int i=0;i<6;i++){
                    double x=-.275+i*.123,z=s*(.214-max(0,x)*.24),y=.136-max(0,x)*.24;
                    bend(d,skin[2],.017,x,y,z*.811,x+.047,y-.068,z*.961,x-.012,y-.12,z);
                    rod(d,skin[4],.019,x+.02,y-.08,z*.966,x-.012,y-.12,z*1.037);
                }
                rod(d,lip,.024,-.731,.237,s*.021,-.346,.314,s*.036);
                d.box(-.283,.072,s*.21,.046,.042,.021,DEEP);
            }
        }
        plume(d,tail,lip,-.381,.212,0,.009,.463,0,.154,.146,fine);
        if(detail>0)plume(d,tail,lip,-.22,.22,0,.208,.383,0,.113,.13,fine);
    }

    // An open willow vessel, with a continuous inner lip. The
    // handles stay on the east and west ends as the load swings.
    static void willow(FairPaint d,int detail){
        int seg=detail>1?20:detail==1?12:8;
        turn(d,seg,OXIDE,0,0,0,.733,.827,.989,.893,.888,.821,0);
        for(int j=0;j<4;j++){
            double y=.004+j*.205,r=.741+.061*j;
            band(d,y,r,y+.171,r+.056,j%2==0?REED:GOLD,seg);
            if(detail<2)continue;
            for(int i=0;i<11;i++){
                d.push(0,0,0).yaw((i+(j%2)*.5)*2*PI/11);
                d.box(0,y+.08,r+.024,.047,.187,.041,RUSSET);
                d.box(.083,y+.139,r+.052,.111,.029,.017,CANDLE);
                d.pop();
            }
        }
        rim(d,.85,1.032,.145,.071,GOLD,seg);
        if(detail<1)return;
        for(int h:SIDE){
            bend(d,REED,.143,h*.94,.62,0,h*1.208,.697,0,h*1.207,.884,0,h*1.02,.926,0,h*.91,.78,0);
            rod(d,CANDLE,.058,h*1.189,.931,.018,h*1.02,.974,.018);
        }
        if(detail>1)for(int i=0;i<17;i++){
            d.push(0,0,0).yaw(i*2*PI/17);
            rod(d,RUSSET,.043,-.063,.778,1.021,.044,.94,1.005);
            rod(d,LINEN,.058,-.116,.831,1.018,-.043,.931,.995);
            d.pop();
        }
    }

    static void herb(FairPaint d,int detail){
        for(int j=0;j<(detail>0?7:4);j++){
            double a=2.4*j;
            d.push(0,0,0).yaw(a);
            plume(d,j%2==0?0x638b16:0x68be16,0xe0f645,0,.03,0,.31,.46+sin(j*1.4)*.182,0,.132,.27,detail>1);
            d.pop();
        }
    }

    /** Scale sample roughly two units wide and one high, bottom
     * resting on zero. The same lots pass from tray to new owner. */
    static void goods(FairPaint d,int lot,int detail){
        switch(lot){
            case 0 -> {
                d.push(0,.512,0).lean(.162);
                d.box(0,0,0,1.366,1.039,1.039,0xffbb1d);
                if(detail>0)for(int s:SIDE)for(int i=0;i<8;i++){
                    double x=.526*sin(i*2.1),y=.371*cos(i*2.884);
                    d.box(x,y,.526*s,.116+.073*sin(i),.126,.024,i%2==0?0xba5e0b:0xffec7b);
                }
                d.pop();
            }
            case 1 -> {
                d.push(-.626,.479,0).lean(-PI*.5);
                turn(d,10,0xd05c2e,0,.479,1.238,.476,1.251,.403,0,.402,0,.479);
                rim(d,.274,.5,.172,.014,0x18b893,10);
                rim(d,.952,.5,.172,.014,0x18b893,10);
                d.box(0,.629,.649,.039,1.247,.687,COPPER);
                d.pop();
            }
            case 2 -> {
                for(int i=0;i<4;i++){
                    d.push(.452*cos(i*2.094),i==3?.879:.317,.451*sin(i*2.094)).yaw(i).lean(.342);
                    d.box(0,0,0,.596,.601,.612,0x96e7ff);
                    d.box(0,.262,.312,.539,.073,.016,PEARL);d.pop();
                }
                if(detail>0)glint(d,.536,1.065,.199,.191,PEARL);
            }
            case 3,9 -> {
                boolean green=lot==9;
                oval(d,green?0x4d9514:0xf9ad69,0,.571,0,.814,.624,.648,9);
                for(int j=0;j<8;j++){
                    d.push(0,0,0).yaw(j*PI/4);
                    bend(d,green?0xb7dc26:0xfff5bd,.107,.153,.028,0,.674,.286,0,.751,.582,0,.593,.987,0,.097,1.202,0);
                    d.pop();
                }
                rod(d,0x4f7813,.118,0,1.126,0,.181,1.428,0);
            }
            case 4 -> {
                d.push(0,.676,0).tip(PI/2);
                turn(d,14,0x535976,-.144,.528,-.144,.716,.12,.718,.133,.519,-.144,.526);
                rim(d,.07,.759,.054,.027,0xbbc7dc,14);d.pop();
                d.box(.422,1.115,0,.27,.273,.366,COPPER);
            }
            case 5,11 -> {
                d.push(0,.309,0).lean(-.165).scale(1.128);
                fish(d,lot==11,false,detail);d.pop();
            }
            case 6 -> {
                for(int i=0;i<6;i++){
                    d.push(0,.072,0).yaw(2.39*i);
                    plume(d,i%2==0?0x185f25:0x5abf22,0xb8db18,.077,0,0,.556,.79+.396*sin(i),0,.291,.38,detail>0);
                    d.pop();
                }
                rim(d,.294,.428,.17,.031,REED,9);
            }
            case 7 -> {
                for(int j=0;j<5;j++){
                    d.push(0,.081+j*.092,0).yaw(j*.148);
                    d.box(0,0,0,1.24,.106,.945,j%2==0?CANDLE:GOLD);d.pop();
                }
                d.box(0,.379,0,.267,.154,1.411,PAPRIKA);
                glint(d,.376,.68,0,.231,PEARL);
            }
            case 8 -> {
                oval(d,0x45f5ee,0,.661,0,.521,.571,.527,9);
                for(int j=0;j<4;j++){
                    d.push(0,0,0).yaw(j*PI/2);
                    d.box(.344,.68,.344,.066,1.02,.068,GOLD);d.pop();
                }
                for(int i:SIDE)rim(d,.645+i*.446,.569,.193,.041,COPPER,8);
                glint(d,-.178,.776,.561,.183,PEARL);
                d.box(0,1.212,0,.301,.182,.254,GOLD);
            }
            case 10 -> {
                d.box(0,.413,0,1.57,.821,.919,0xf3b225);
                for(int i:SIDE){
                    if(detail>0)for(int j=0;j<5;j++)
                        rod(d,CANDLE,.053,i*.429,.686,0,i*(.802+.136*sin(j)),.511+j*.096,.342*cos(j*2.532));
                    d.box(.437*i,.409,0,.189,.891,.964,0xb82118);
                }
            }
            default -> throw new IllegalArgumentException("unknown lot "+lot);
        }
    }

    static void catchOfDay(FairPaint d,boolean red,int detail){
        willow(d,detail);
        if(detail>0)for(int j=0;j<5;j++){
            d.push(.674*sin(j*1.44),.91,.546*cos(j*1.44)).lean(j*.4);
            d.box(0,0,0,.311,.315,.32,j%2==0?PEARL:0x9ae6fc);d.pop();
        }
        d.push(0,1.113,.139).lean(-.231).scale(1.059);
        fish(d,red,false,detail==2?1:0);d.pop();
        if(detail!=0){
            d.push(.026,1.323,-.342).yaw(PI-.208).lean(-.407).scale(.906);
            fish(d,false,false,0);d.pop();
            d.push(.696,1.021,.545);
            herb(d,1);d.pop();
        }
    }

    static void bell(FairPaint d,double sway,int detail){
        // The wood is gripped at zero. The clapper hangs inside
        // the flare and keeps swinging after the wrist reverses.
        int n=detail==0?6:10;
        turn(d,n,OXIDE,-1.667,.591,-.53,.338,.39,.571,1.104,.217);
        turn(d,n,GOLD,-2.214,.708,-1.584,.554,-1.372,.619,-1.21,.332);
        turn(d,n,GOLD,-5.01,2.453,-4.613,2.106,-2.731,1.433,-2.045,.629);
        turn(d,n,DARK,-4.117,.351,-5.042,2.389);
        rim(d,-4.951,2.421,.221,.09,CANDLE,n);
        d.push(0,-3.278,0).lean(sway);
        rod(d,OXIDE,.213,0,0,0,0,-1.801,0);
        oval(d,GOLD,0,-1.882,0,.491,.491,.491,7);d.pop();
        if(detail>0){
            rim(d,-3.603,1.828,.179,.099,COPPER,n);
            rim(d,-2.959,1.592,.177,.081,CANDLE,n);
            rim(d,1.01,.475,.341,.1,GOLD,n);
        }
    }

    static void paddle(FairPaint d,int side,int detail){
        boolean red=side==1;
        int ink=red?PAPRIKA:AZURE;
        d.box(0,1.31,0,.91,5.067,.961,DEEP);
        for(int h:SIDE)rim(d,1.057+2.13*h,.74,.52,.127,GOLD,7);
        d.push(0,6.78,0);
        if(red){
            d.push(0,0,0).tip(PI/2);
            turn(d,detail==0?10:20,GOLD,-.342,0,-.34,3.121,-.178,3.361,.181,3.361,.34,3.121,.342,0);
            turn(d,detail==0?10:20,CHERRY,-.404,2.995,.404,2.995);d.pop();
        }else{
            d.push(0,0,0).lean(PI/4);
            d.box(0,0,0,5.138,5.138,.671,GOLD);
            d.box(0,0,0,4.739,4.739,.841,MARINE);d.pop();
        }
        for(int h:SIDE){
            d.push(0,0,0).yaw(h<0?PI:0);
            if(red){
                d.push(0,0,.411).tip(PI/2);
                turn(d,14,ink,0,2.804,.037,0);d.pop();
                d.box(0,-.799,.511,4.023,.272,.067,PEARL);
                // Upper half of a disc above the horizon.
                for(int j=0;j<7;j++){
                    double x=(j-3)*.302;
                    double length=sqrt(1.042-x*x);
                    d.box(x,-.693+length*.5,.518,.309,length,.071,LINEN);
                    double a=(j-3)*.405;
                    rod(d,PEARL,.173,1.412*sin(a),-.658+1.412*cos(a),.519,2.213*sin(a),-.658+2.213*cos(a),.519);
                }
            }else{
                d.push(0,0,.431).lean(PI/4);d.box(0,0,0,4.421,4.421,.052,ink);d.pop();
                d.push(-.026,.107,.511).tip(PI/2);
                turn(d,14,LINEN,0,1.491,.039,0);d.pop();
                d.push(.534,.526,.591).tip(PI/2);
                turn(d,14,ink,0,1.28,.036,0);d.pop();
                if(detail>0)glint(d,1.527,-.26,.647,.373,PEARL);
            }
            if(detail>1)glint(d,-2.061,1.82,.437,.44,PEARL);
            d.pop();
        }
        d.pop();
    }
}
