package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.CourtRoll;
import dev.wildercord.world.sites.oathhold.Petition;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** The ink, sealing and copy benches. Seats, plate positions and
 * lanterns are regular blocks. One block is about two folio widths. */
final class DeskWork {
    private static final int WAX=0xd21435,LAPIS=0x2938b1,RIND=0x941139,WOOD=0x582234,
        LEAF=0x008672,PARCHMENT=0xffdfae,IVORY=0xfff2d9,INK=0x121431,EDGE=0xc4865a;
    private static final int[] SIDES={-1,1};
    private static final int[] LINEN={LAPIS,0x802150,0x037579,0x601c94,0x194495,0x982630};
    private static final int[] BOOKS={RIND,LEAF,0x41398e,0xb23513,LAPIS,0x125363};
    private DeskWork(){}

    static void fill(FairPaint d,int station,CourtRoll roll,double t,int detail){
        int cloth=LINEN[station],dye=BOOKS[station];
        double tick=t+109*station;
        d.box(0,.074,.836,10.88,.065,1.153,cloth);
        d.box(0,.036,-.583,8.93,.072,1.581,tone(cloth,153));
        d.box(0,.097,1.369,10.917,.024,.062,GOLD);
        d.box(0,.087,.354,10.866,.056,.029,COPPER);
        for(int s:SIDES){
            d.box(s*5.043,-.193,1.44,.783,.577,.174,cloth);
            d.box(s*5.043,-.446,1.45,.79,.092,.199,GOLD);
        }
        if(detail==0){
            d.box(-3.451,.502,.311,1.373,.854,.811,dye);
            d.box(-1.53,.284,.918,1.57,.36,.854,IVORY);
            d.box(1.709,.451,.864,1.081,.69,.836,LEAF);
            d.box(3.518,.65,.36,1.83,1.248,.806,WOOD);
            return;
        }
        if(detail==2){
            for(int k=-5;k<=5;k++){
                d.push(k,.087,1.183).tip(PI*.5).lean(PI*.25);
                d.box(0,0,-.024,.095,.095,.015,GOLD);
                d.pop();
            }
            for(int s:SIDES){
                for(int i=-2;i<=2;i++)d.box(s*5.043+i*.14,-.557,1.44,.081,.166,.069,CANDLE);
                d.push(s*5.043,-.206,1.549).lean(PI*.25);
                d.box(0,0,0,.18,.18,.026,GOLD);
                d.box(0,0,.012,.079,.079,.032,cloth);
                d.pop();
                for(int j:new int[]{-2,2}){
                    // The blue square on the back of each chair is a
                    // full block. Put the brass plate on its outer face.
                    double z=s*3.506;
                    d.box(j,.51,z,.78,.823,.019,WOOD);
                    d.push(j,.497,z).lean(PI*.25);
                    d.box(0,0,0,.271,.271,.054,GOLD);
                    d.box(0,0,0,.136,.136,.061,dye);
                    d.pop();
                    d.box(j,.092,z,.782,.065,.057,GOLD);
                    for(int a:SIDES)d.box(j+.33*a,.867,z,.147,.122,.061,COPPER);
                }
            }
        }
        // The front rail is covered with a knot for every sealed grant.
        for(var q:Petition.ALL){
            double x=(q.road.slot-3.5)*1.034;
            boolean paid=roll.filed(q);
            d.box(x,-.184,1.504,.276,.361,.018,paid?q.road.colour:cloth);
            d.push(x,-.232,1.535).lean(PI*.25);
            d.box(0,0,0,.174,.174,.041,paid?CANDLE:COPPER);
            d.pop();
            if(paid)d.box(x,-.236,1.568,.064,.068,.032,WAX);
        }
        // The brass hardware faces the centre aisle on both sides.
        d.push(-1.662,.127,.755).yaw(.066).scale(1.223);
        register(d,dye,tick,detail);
        d.pop();
        d.push(-.404,.138,.704).scale(.715);
        ink(d,tick,detail);
        d.pop();
        d.push(.477,.137,.864).yaw(-.12);
        scrolls(d,detail);
        d.pop();
        d.push(1.36,.139,1.014).scale(.699);
        wax(d,tick,detail);
        d.pop();
        d.push(2.116,.139,.926).yaw(-.068);
        pile(d,station,detail);
        d.pop();
        int side=station%2==0?1:-1;
        d.push(side*3.596,.109,.367).yaw(-side*.084);
        sort(d,cloth,detail);
        d.pop();
        d.push(-side*3.47,.124,.219);
        if(station<2)library(d,station,detail);
        else if(station<4)ribbons(d,dye,detail);
        else{
            d.push(-.338,0,-.307).yaw(.129);pile(d,station+2,detail);d.pop();
            d.push(.469,0,.213).scale(1.14);scrolls(d,detail);d.pop();
        }
        d.pop();
    }

    private static void register(FairPaint d,int dye,double t,int detail){
        d.tip(.191);
        d.box(0,.08,0,1.514,.165,.982,WOOD);
        d.box(0,.168,0,1.601,.074,1.052,dye);
        d.box(0,.21,.414,.088,.036,.549,WAX);
        for(int s:SIDES){
            d.push(0,.251,0).lean(s*.166);
            d.box(s*.347,0,0,.712,.152,.936,EDGE);
            d.box(s*.349,.039,0,.69,.109,.918,PARCHMENT);
            d.box(s*.339,.111,0,.682,.039,.911,IVORY);
            d.box(s*.351,.135,0,.509,.014,.755,COPPER);
            d.box(s*.351,.144,0,.464,.015,.709,IVORY);
            if(detail==2){
                for(int b:SIDES){
                    d.box(.699*s,.013,.433*b,.114,.129,.136,GOLD);
                    for(int i=0;i<3;i++)
                        d.box(.348*s,.159,b*(.211+i*.055),.37-.116*abs(i-1),.014,.024,INK);
                }
                d.push(.359*s,.171,0).tip(PI*.5).lean(PI*.25);
                d.box(0,0,0,.179,.179,.023,dye);
                for(int b:SIDES){
                    d.box(.122*b,0,0,.057,.068,.029,WAX);
                    d.box(0,.122*b,0,.068,.057,.029,WAX);
                }
                d.box(0,0,0,.078,.078,.04,GOLD);
                d.pop();
                d.box(.333*s,.019,.478,.594,.019,.028,EDGE);
            }
            d.pop();
        }
        d.push(0,.263,.488).tip(.782+.058*sin(.061*t));
        d.box(0,0,.201,.114,.028,.52,WAX);
        d.box(0,.008,.369,.121,.042,.044,GOLD);
        d.pop();
    }

    private static void ink(FairPaint d,double t,int detail){
        d.box(0,.078,0,.592,.134,.588,GOLD);
        d.box(0,.332,0,.541,.464,.539,LAPIS);
        d.box(0,.606,0,.408,.145,.412,INK);
        d.box(0,.679,0,.457,.068,.458,COPPER);
        d.box(0,.713,0,.316,.02,.31,INK);
        // A feather with separate barbs. The brass nib stays submerged.
        d.push(0,.651,0).lean(-.445+.052*sin(t*.053)).tip(-.157);
        d.box(0,.91,0,.036,2,.039,GOLD);
        for(int j=0;j<6;j++){
            double w=.127+.135*sin(PI*(j+.676)/6.7);
            for(int s:SIDES){
                d.push(0,.377+.219*j,.015).lean(-.721*s);
                d.box(0,w,0,.161,w*2,.074,j==3 && s==1?PARCHMENT:IVORY);
                d.pop();
            }
        }
        d.box(0,1.046,.063,.033,1.31,.032,EDGE);
        if(detail==2)d.box(0,1.796,0,.098,.264,.077,IVORY);
        d.pop();
    }

    private static void wax(FairPaint d,double t,int detail){
        d.box(0,.08,0,.646,.143,.624,GOLD);
        d.box(0,.335,0,.506,.426,.496,RIND);
        d.box(0,.53,0,.581,.079,.588,WAX);
        if(detail==2){
            d.box(0,.58,0,.426,.046,.417,0xfe5741);
            d.push(0,.569,0).lean(-.298+.066*cos(.084*t));
            d.box(0,.267,0,.076,.658,.085,COPPER);
            d.box(0,.549,0,.126,.269,.147,CANDLE);
            d.pop();
        }
    }

    private static void scrolls(FairPaint d,int detail){
        for(int k=0;k<3;k++){
            d.push((k-1)*.285,k==1?.447:.171,0).tip(PI*.5);
            if(detail>1){
                turn(d,8,PARCHMENT,-.421,0,-.421,.153,.443,.153,.445,0);
                rim(d,-.053,.169,.125,.018,WAX,8);
                rim(d,.449,.113,.034,.014,EDGE,8);
            }else{
                d.box(0,0,0,.246,.856,.246,IVORY);
                d.box(0,0,0,.27,.152,.27,WAX);
            }
            d.pop();
        }
    }

    private static void pile(FairPaint d,int station,int detail){
        for(int k=0;k<3;k++){
            int hue=BOOKS[(station+k)%BOOKS.length];
            d.push(0,.084+k*.177,0).yaw(.123*sin(1.711*station+k));
            d.box(0,0,0,.845,.171,.689,hue);
            d.box(0,0,.078,.768,.094,.566,IVORY);
            if(detail>1)for(int s:SIDES)d.box(.316*s,0,.31,.072,.174,.128,GOLD);
            d.pop();
        }
        d.push(0,.541,0).tip(PI*.5).lean(.785);
        d.box(0,0,0,.172,.172,.022,CANDLE);
        d.pop();
    }

    private static void library(FairPaint d,int station,int detail){
        for(int i=0;i<5;i++){
            int ink=BOOKS[(station+i)%BOOKS.length];
            double h=1.043+.108*cos(i*2.041);
            d.push(-.557+i*.269,0,0);
            d.box(0,h*.5,0,.241,h,.813,ink);
            d.box(0,h,-.021,.176,.026,.697,PARCHMENT);
            for(int s:SIDES)d.box(0,h*.5+s*h*.341,.41,.251,.048,.041,GOLD);
            if(detail==2){
                d.push(0,h*.5,.412).lean(.784);
                d.box(0,0,0,.104,.104,.047,GOLD);
                d.pop();
            }
            d.pop();
        }
    }

    private static void ribbons(FairPaint d,int dye,int detail){
        for(int i=0;i<3;i++){
            d.push(-.521+.521*i,0,-.097);
            double h=i==1?.843:.638;
            d.box(0,h*.5,0,.385,h,.388,i==1?GOLD:dye);
            d.box(0,h+.057,0,.495,.123,.495,WOOD);
            d.box(0,h+.232,0,.14,.237,.158,COPPER);
            if(detail==2){
                d.box(0,.053,0,.483,.098,.486,WOOD);
                for(int j=1;j<=3;j++)d.box(0,j*h*.233,0,.391,.026,.411,i==1?CANDLE:COPPER);
            }
            d.pop();
        }
    }

    private static void sort(FairPaint d,int cloth,int detail){
        d.box(0,.515,-.358,1.752,1.021,.131,WOOD);
        for(int k=0;k<4;k++)d.box(.556*(k-1.5),.504,0,.096,.957,.789,OXIDE);
        for(int j=0;j<3;j++){
            double y=.078+.428*j;
            d.box(0,y,0,1.842,.109,.819,WOOD);
            d.box(0,y,.403,1.85,.057,.069,j==1?COPPER:GOLD);
        }
        for(int x=-1;x<=1;x++)for(int j=0;j<2;j++){
            int n=(x+1+2*j)%3;
            double y=.216+.428*j+.026*n;
            d.box(.556*x,y,.037,.403,.141+.052*n,.56,PARCHMENT);
            if((x+j)%2!=0)d.box(.556*x,y,.044,.052,.158+.058*n,.58,WAX);
            if(detail==2)d.box(.556*x,y+.035,.32,.39,.017,.026,EDGE);
        }
        d.push(0,1.078,0).lean(PI*.25);
        d.box(0,0,0,.377,.377,.254,GOLD);
        d.box(0,0,.127,.236,.236,.096,cloth);
        d.pop();
    }
}
