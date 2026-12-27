package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.SupperWare.*;
import dev.wildercord.world.sites.oathhold.BarrowFolk;

/** Sixteen loads. The big sample on the outer rim is the first offer
 * of this shop. Folded cloth and paper, live embers and the little
 * brass clock keep moving even while the keeper waits at the curb. */
final class Goods {
    private Goods(){}
    static void sell(FairPaint d,BarrowFolk r,double t,boolean fine){
        d.push(0,.993,0);
        int ink=Handcart.cloth(r);
        int h=r.hand();
        double height=switch(r.cargo()){
            case 4,5,6,7->1.063;
            case 10,11,14->1.224;
            default->1;
        };
        for(int k=0;k<3;k++){
            double x=k==0?-.354:k==1?.388:0;
            double z=k==2?-.364:.238;
            d.push(x,.004,z).yaw(h*(k==0?.241:k==1?-.223:0));
            if(k==2)d.scale(1.138,1.206*height,1.087);
            else d.scale(.899,.791*height,.894);
            sample(d,r.cargo(),ink,t,k,fine);
            d.pop();
        }
        d.pop();
    }

    private static void sample(FairPaint d,int cargo,int ink,double t,int k,boolean fine){
        int n=fine?10:7;
        switch(cargo){
            case 0->{
                if(k==2){
                    d.box(0,.433,0,.511,.556,.169,ink);
                    for(int s:SIDE){
                        d.push(.257*s,.662,0).lean(s*.39);
                        d.box(0,-.122,0,.179,.379,.213,PLUM);
                        d.box(0,-.262,0,.191,.076,.227,HONEY);
                        d.pop();
                        rod(d,BRASS,.032,.173*s,.696,-.114,0,.557,-.107);
                        d.box(0,.265,.09*s,.524,.052,.027,HONEY);
                    }
                    d.box(0,.392,0,.043,.387,.227,BRASS);
                    d.box(0,.119,0,.53,.212,.223,PLUM);
                }else for(int j=-1;j<=1;j++){
                    int dye=j==0?MOSS:j==-1?ROOT:HONEY;
                    d.push(.189*j,.133,-.013).tip(PI/2);
                    turn(d,n,dye,-.207,0,-.207,.115,.216,.115,.216,0);
                    turn(d,n,SILK,-.226,.037,.234,.041,.234,0);
                    d.pop();
                }
            }
            case 1->{
                turn(d,n,RYE,.006,.211,.167,.282,.233,.246,.251,0);
                rim(d,.156,.291,.057,.026,CRUMB,n);
                turn(d,n,k==2?CRUMB:ROOT,.246,.231,.286,.217,.303,0);
                for(int j=-1;j<=1;j++){
                    d.push(j*.106,.311,0).tip(PI*.5);
                    d.box(0,0,0,.052,j==0?.414:.349,.034,PARCHMENT);
                    d.pop();
                }
                if(fine && k==2){
                    d.push(.02,.284,.038);
                    still(d,t,.182,.372);
                    d.pop();
                }
            }
            case 2,13->{
                boolean clock=cargo==2;
                int edge=clock?GOLD:COPPER;
                d.box(0,.071,0,.515,.141,.352,OXIDE);
                d.push(0,.316,0).tip(-.229);
                d.push(0,0,0).tip(PI/2);
                turn(d,n,edge,-.094,0,-.091,.253,.086,.256,.11,.186,.11,0);
                turn(d,n,clock?INDIGO:MOSS,.101,.217,.116,.203,.116,0);
                d.pop();
                for(int j=0;j<8;j++){
                    d.lean(PI/4);
                    d.box(0,.171,.129,.023,.051,.022,HONEY);
                }
                if(clock){
                    d.lean(-t*.016+k);
                    d.box(0,.079,.141,.019,.164,.018,SILK);
                    d.lean(.57+t*.013);
                    d.box(0,.053,.163,.03,.121,.022,BRASS);
                }else{
                    d.lean(k*2.09+sin(t*.093)*.387);
                    shard(d,CORAL,HONEY,0,-.043,.132,0,.216,.142,.126,.03,false);
                    shard(d,SNOWCAP,HONEY,0,.043,.122,0,-.216,.133,.126,.03,false);
                }
                d.pop();
            }
            case 3,9,10->{
                int color=cargo==3?(k==2?0xef43eb:k==0?PLUM:SKY):
                    cargo==9?(k==0?COPPER:HONEY):(k==2?LIME:JADE);
                int cap=cargo==3?INDIGO:cargo==9?RIM:PLUM;
                turn(d,n,color,.003,.11,.084,.218,.292,.203,.383,.105,.437,.114,.447,0);
                rim(d,.114,.223,.05,.018,cap,n);
                rim(d,.39,.128,.059,.009,GOLD,n);
                turn(d,n,cap,.433,.123,.505,.138,.505,0);
                d.box(-.105,.27,-.161,.031,.119,.046,SILK);
                if(cargo==10){
                    d.push(0,.492,0);
                    shard(d,JADE,GOLD,0,.02,0,-.07,.253,.053,.163,.131,false);
                    if(k==2)still(d,t,.131,.31);
                    d.pop();
                }
            }
            case 4->{
                d.box(0,.083,0,.511,.164,.472,STEEL);
                d.push(.036,.11,0).lean(.19*(k-1));
                d.box(0,.231,0,.072,.374,.078,OXIDE);
                d.box(0,.321,0,.359,.067,.073,GOLD);
                shard(d,ASH,PEACOCK,0,.305,0,0,.967,0,.191,.082,fine);
                d.box(-.042,.611,0,.021,.413,.066,LIGHT);
                d.pop();
            }
            case 5->{
                d.box(0,.236,0,.494,.436,.276,ASH);
                d.box(0,.458,0,.483,.127,.298,STEEL);
                for(int s:SIDE){
                    d.box(s*.278,.397,0,.193,.227,.373,ASH);
                    d.box(s*.295,.321,0,.181,.064,.382,GOLD);
                    d.box(s*.288,.203,0,.089,.299,.292,STEEL);
                    d.box(0,.219,.174*s,.276,.226,.076,CLARET);
                    d.box(0,.216,.227*s,.082,.263,.038,HONEY);
                }
            }
            case 6->{
                d.box(0,.073,0,.58,.135,.387,RIM);
                d.push(.109,.112,0).lean(.192);
                bend(d,RYE,.039,0,0,0,-.181,.239,0,-.213,.437,0,-.166,.674,0,0,.854,0);
                rod(d,SILK,.009,0,0,0,0,.854,0);
                rod(d,GOLD,.032,-.21,.354,0,-.219,.522,0);
                d.pop();
            }
            case 7->{
                d.box(0,.128,0,.569,.256,.533,OXIDE);
                d.box(0,.269,0,.369,.133,.432,RYE);
                for(int s:SIDE){
                    d.box(.165*s,.328,0,.138,s>0?.212:.28,.479,RIM);
                    d.box(.27*s,.174,0,.097,.278,.113,DARK);
                    d.push(.316*s,.041,0).yaw(PI/2);
                    halo(d,.093,.027,8);
                    d.pop();
                }
            }
            case 8->{
                for(int s:SIDE){
                    d.push(.141*s,.145,.031).lean(-s*.179);
                    d.box(0,0,0,.273,.144,.426,k==0?ROOT:PEACOCK);
                    d.box(0,.047,-.012,.25,.102,.418,SILK);
                    d.box(0,.126,-.022,.014,.044,.333,OXIDE);
                    d.pop();
                }
                d.box(0,.073,0,.59,.147,.441,INDIGO);
                if(k==2){
                    d.push(.089,.233,.107).lean(-.403+.057*sin(t*.179));
                    rod(d,DARK,.024,0,0,0,0,.535,0);
                    shard(d,MOSS,BRASS,0,.15,0,0,.587,0,.196,.061,false);
                    d.pop();
                }
            }
            case 11->{
                d.box(0,.054,0,.529,.109,.494,PEACOCK);
                for(int j=-1;j<=1;j++){
                    int glass=j==0?JADE:k==2?PLUM:SKY;
                    double y=j==0?.671:.432;
                    shard(d,glass,LIGHT,j*.1,.113,0,j*.277,y,0,.222,.193,fine);
                }
                if(fine)glint(d,.106,.613,.085,.047+.04*sin(t*.074+k),SNOWCAP);
            }
            case 12->{
                d.box(0,.066,0,.671,.137,.423,PEACOCK);
                d.box(0,.144,0,.622,.065,.418,PARCHMENT);
                d.push(0,.232,0).lean(.034*sin(t*.116));
                oval(d,RYE,.068,0,0,.237,.136,.105,6);
                d.box(.21,.033,0,.168,.169,.216,CRUMB);
                for(int s:SIDE){
                    d.box(.233,.056,.112*s,.036,.036,.022,LEAD);
                    d.push(-.206,.057*s,0).lean(-.531*s);
                    d.box(0,0,0,.244,.109,.078,COPPER);
                    d.pop();
                    if(fine)d.box(.034,.031,.101*s,.124,.057,.022,HONEY);
                }
                d.pop();
                if(k==2)still(d,t,.157,.377);
            }
            case 14->{
                d.box(0,.114,0,.557,.228,.544,RYE);
                for(int s:SIDE)d.box(.184*s,.139,.006,.049,.281,.555,HONEY);
                d.push(0,.33,0).tip(-.32);
                for(int j=0;j<4;j++)rim(d,j*.05,.238-.014*j,.061,.017,j%2==0?SILK:CRUMB,n);
                d.pop();
                if(fine)bend(d,RIM,.041,0,.49,.04,-.23,.47,.194,-.266,.3,.231,-.24,.089,.296,0,.054,.311);
            }
            default->{
                loaf(d,0,0,0,1.22,-.056,fine);
                loaf(d,0,.186,.049,1.11,.238,fine);
                if(k==2)loaf(d,0,.363,.026,.891,-.52,fine);
            }
        }
    }
}
