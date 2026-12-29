package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;
import static dev.wildercord.client.oathhold.ShopBench.*;

/** Four trades preparing the royal procession. */
final class RoyalNeedle {
    private RoyalNeedle(){}
    static void stall(FairPaint d,int trade,int silk,double t,int k){
        switch(trade){
            case 0 -> dress(d,silk,t,k);
            case 1 -> gems(d,k);
            case 2 -> boots(d,k);
            default -> hats(d,silk,t,k);
        }
    }
    private static void dress(FairPaint d,int silk,double t,int k){
        int n=k==0?8:14;
        d.push(-.674,.012,-.037).yaw(.19*sin(t*.025)).scale(1,.934,.791);
        turn(d,n,SILK,0,.597,.061,.649,.831,.182);
        turn(d,n,silk,.078,.684,.359,.627,.846,.217,1.257,.312,1.433,.291,1.572,.126);
        turn(d,n,SILK,1.311,.241,1.539,.139,1.689,.102,1.689,0);
        rim(d,1.658,.124,.067,.018,GOLD,n);
        rim(d,.864,.246,.078,.027,GOLD,n);
        if(k>0)for(int j=0;j<13;j++){
            d.push(0,0,0).yaw(PI*2*(j+.58)/13);
            plume(d,j%2==0?CLARET:silk,GOLD,0,.908,.212,0,.062,.751,.431,.306,false);
            d.pop();
        }
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            oval(d,silk,.352,1.318,.011,.179,.198,.231,8);
            rod(d,SILK,.127,.396,1.279,0,.494,1.074,.051);
            rod(d,GOLD,.231,.405,1.236,0,.46,1.161,.038);
            bend(d,GOLD,.043,0,1.272,.342,.161,1.379,.253,.321,1.442,.159,.478,1.371,.111);
            bend(d,BRIGHT,.038,0,.792,.283,.216,1.002,.182,.315,1.373,.162);
            bend(d,GOLD,.052,.016,.804,.273,.238,.402,.631,.484,.151,.553,.706,.129,.084);
            d.pop();
        }
        rod(d,GOLD,.024,0,1.26,.328,0,.841,.257);
        jewel(d,0,1.448,.216,.061,.081,AZURE,ROYAL);
        jewel(d,0,.843,.302,.063,.076,BRIGHT,GOLD);
        d.pop();
        int[] tones={AZURE,ROYAL,SILK,silk};
        for(int j=0;j<4;j++){
            d.push(.209+.313*j,.026,-.169).lean(-.151+j*.065);
            double h=1.32-.093*(j%2);
            turn(d,7,tones[j],0,.147,h,.159,h,0);
            rim(d,h,.141,.087,.014,GOLD,7);
            if(k>1)d.box(.025,h*.47,.159,.038,h*.857,.021,BRIGHT);
            d.pop();
        }
        for(int j=0;j<3;j++)spool(d,.667+.28*j,.327,j%2==0?GOLD:silk,j==1?.227:.414,k);
        if(k>0)for(int s:PAIR){
            d.push(.331,.287,.371).lean(s*.316-.26);
            rod(d,SILVER,.046,0,-.281,0,0,.236,0);
            d.push(0,.311,0).scale(.786,1,1);
            halo(d,.097,.028,8);
            d.pop();d.pop();
        }
    }
    private static void spool(FairPaint d,double x,double z,int color,double h,int k){
        d.push(x,0,z);
        turn(d,8,color,0,.124,h,.116,h,0);
        for(int j=0;j<=4;j++){
            if(j%4!=0 && k<2)continue;
            rim(d,h*j*.25+.023,j%4==0?.146:.131,j%4==0?.042:.014,.011,j%4==0?GOLD:brighten(color,38),8);
        }
        d.pop();
    }
    private static void gems(FairPaint d,int k){
        int n=k==0?7:11;
        for(int s=-1;s<=1;s++){
            d.push(1.008*s,0,-.065).yaw(-.24*s).scale(s==0?.984:.737);
            d.box(0,.079,0,.768,.151,.531,SLATE);
            d.push(0,.149,0).scale(1,1,.663);
            turn(d,n,0x192553,0,.371,.762,.639,.948,.576,1.207,.301,1.411,.309,1.411,0);
            int count=s==0?4:3;
            for(int j=-count;j<=count;j++){
                double u=j*.584/count;
                double h=.807+abs(u)*.624;
                double z=.704-.965*u*u;
                if(j<count){
                    double v=(j+1)*.584/count;
                    rod(d,BRIGHT,.036,u,h,z,v,.807+abs(v)*.624,.704-.965*v*v);
                }
                if(j%2==0){
                    jewel(d,u,h-.059,z+.023,j==0?.127:.087,j==0?.172:.113,BLUE,0x170181);
                    if(k>1)glint(d,u-.049,h-.049,z+.091,.047,SNOWCAP);
                }
            }
            jewel(d,0,.479,.651,.079,.104,BLUE,ROYAL);
            d.pop();d.pop();
        }
        if(k>0)for(int j=-1;j<=1;j++){
            d.push(j*.421,.038,.433);
            d.box(0,.079,0,.341,.163,.266,CLARET);
            d.box(0,.283,-.129,.327,.271,.079,WOOD);
            d.box(0,.132,.047,.273,.069,.224,SILK);
            d.push(0,.23,.064);halo(d,.097,.024,8);d.pop();
            jewel(d,0,.21,.144,.063,.071,BLUE,ROYAL);
            d.pop();
        }
    }
    private static void boots(FairPaint d,int k){
        for(int s:PAIR){
            d.push(-.761+.302*s,0,.01).yaw(-.563+.087*s);
            int leather=s<0?0x632725:0x903d23;
            oval(d,INK,0,.13,.065,.273,.128,.489,8);
            oval(d,leather,0,.246,.152,.272,.196,.398,8);
            d.push(0,0,-.099);
            turn(d,8,leather,.171,.249,.562,.203,1.163,.258,1.447,.278,1.447,.201,1.296,.203);
            turn(d,8,DARK,1.296,.201,1.297,0);
            rim(d,1.332,.292,.209,.026,TRIM,8);
            for(double y:new double[]{.487,1.098}){
                rim(d,y,y>1?.262:.245,.112,.021,OXIDE,8);
                buckle(d,.064,y,.268,.153,.156);
            }
            d.pop();d.pop();
        }
        d.box(.786,.303,-.115,1.094,.603,.669,TRIM);
        for(int j=0;j<3;j++){
            d.push(.743,.786+j*.261,-.123).lean(-PI/2);
            int c=j==0?WOOD:j==1?0xab4461:OXIDE;
            turn(d,8,c,-.559,.176,.492,.151,.492,.081,.401,.071);
            rim(d,.05,.169,.093,.012,COPPER,8);
            d.pop();
        }
        rod(d,WOOD,.083,.721,.206,.404,1.253,.049,.298);
        d.box(.639,.159,.404,.271,.256,.266,IRON);
        d.box(.584,.203,.409,.168,.22,.293,SILVER);
        if(k>0)for(int i=0;i<5;i++)d.box(.336+.219*i,.344,.231,.039,.539,.032,GOLD);
    }
    private static void hats(FairPaint d,int silk,double t,int k){
        for(int s=-1;s<=1;s++){
            int dye=s<0?AZURE:s==0?SLATE:CLARET;
            d.push(.909*s,.003,-.113);
            double h=s==0?1.02:.874;
            turn(d,8,TRIM,0,.261,.05,.267,.141,.069,h,.042);
            d.push(0,h,0).lean(.117*s).scale(.83,.83,.793);
            turn(d,10,dye,-.034,0,0,.566,.101,.537,.101,.341,s==0?.756:.506,.392,s==0?.756:.506,0);
            rim(d,.221,.376,.111,.021,GOLD,9);
            if(s!=0){
                plume(d,s<0?SILK:0xffe8b8,BRIGHT,.054,.19,.394,-.483*s,.921+.074*sin(t*.084+s),.298,.356,.739,k>1);
                plume(d,s<0?BLUE:silk,GOLD,.061,.189,.387,.337*s,.788,.317,.302,-.43,k>1);
            }
            jewel(d,.034,.211,.413,.099,.126,BLUE,ROYAL);
            d.pop();
            d.box(0,.264,.394,.639,.462,.338,dye);
            d.box(0,.402,.513,.637,.248,.167,brighten(dye,27));
            bend(d,GOLD,.033,-.313,.466,.607,0,.263,.609,.303,.484,.607);
            jewel(d,0,.237,.604,.072,.091,GOLD,COPPER);
            if(k>0)tassel(d,HEM,.263,.369,.619,.256,.097*sin(t*.06));
            d.pop();
        }
    }
}
