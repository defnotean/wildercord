package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.PupTrot;

/** Small trainees, in blocks. Each foot is planted independently. The
 * shoulder and hock follow the foot, then the ears and tail follow the
 * trunk. The red rescue line hangs from the muzzle, not the collar. */
final class HarbourPups {
    private HarbourPups(){}
    private static final int NEAR=0x201824,BLACK=0x110d18,MILK=0xfff1d6,BISCUIT=0xffd490,
        GINGER=0xdb7236,RED=0xc92126,LIP=0x501b27,PINK=0xff5967,SEA=0x0a948b;
    private record Coat(int dark,int fur,int light,int ear,int socks,int scarf){}
    private static final Coat LINE=new Coat(0xa4411e,0xf29026,0xffc959,0xc05b21,MILK,SEA);
    private static final Coat BAKER=new Coat(0x191522,0x2d2836,0x4b4357,0x231f2e,0xffac4c,RED);
    private static final Coat BED=new Coat(0x6f4231,0x794433,0xa75e3c,0x4a2731,BISCUIT,0x266abd);

    static void at(FairPaint d,PupTrot dog,double t,int k){
        var q=dog.at(t);
        boolean roll=dog==PupTrot.TEACAKE;
        boolean bed=dog==PupTrot.PECAN;
        double scale=roll?.975:bed?.913:1.101;
        double nap=bed?q.sit():0;
        double sit=bed?0:q.sit();
        double stride=q.gait();
        double bounce=.051*abs(sin(stride))*q.speed();
        double swing=q.shake()*sin(t*.941);
        double breath=.009*sin(t*.156+dog.ordinal());
        var c=roll?BAKER:bed?BED:LINE;
        d.push(q.x()-(roll?577:16),bed?2:1,q.z()-(roll?-274:-27)).yaw(q.yaw()).scale(scale);
        double high=.48+bounce;
        double hip=high-.22*sit-.251*nap+breath*.63;
        double chest=high+.041-.282*nap+breath-.073*q.sniff()*(1-nap)+sit*.04;
        // From rump to withers. Bring the breast up when sitting.
        d.push(0,(hip+chest)*.5,0).tip(-atan2(chest-hip,.478)).lean(swing*.185);
        d.box(0,-.037,-.021,.379,.311,.639,c.dark);
        d.box(0,.029,0,.421,.313,.682,c.fur);
        d.box(.016,.176,.022,.323,.073,.54,c.light);
        d.box(0,-.049,.245,.433,.315,.286,c.socks);
        d.box(0,-.031,.367,.302,.337,.193,MILK);
        d.box(0,.117,-.316,.359,.11,.131,c.fur);
        if(k>0)for(int s:SIDE){
            d.box(s*.198,-.094,-.014,.047,.089,.39,c.dark);
            d.box(s*.163,.131,.119,.081,.108,.177,c.fur);
            if(roll)d.box(s*.163,-.051,.256,.144,.203,.175,GINGER);
        }
        d.pop();
        for(int s:SIDE){
            step(d,q,c,s,true,hip,nap,sit,k);
            step(d,q,c,s,false,chest,nap,sit,k);
        }
        double wag=.574*sin(t*(roll?.399:.339)+dog.ordinal())+.289*swing;
        d.push(0,hip+.087,-.26).yaw(wag*(1-.85*nap)).tip((.35+.216*cos(t*.217)+.155*sit)*(1-nap)-.233*nap);
        d.box(0,0,-.117,.124,.143,.299,c.dark);
        d.push(0,.009,-.224).yaw(-1.148*nap).tip((.588+.281*sin(t*.144))*(1-nap));
        d.box(0,0,-.12,.126,.143,.288,c.fur);
        d.box(0,.043,-.219,.114,.091,.129,c.light);
        d.push(0,.02,-.208).yaw(-1.071*nap).tip((.411+.387*sin(t*.232-.78))*(1-nap));
        d.box(0,0,-.074,.106,.107,.202,MILK);
        d.box(0,.011,-.167,.071,.088,.101,BISCUIT);
        d.pop();d.pop();d.pop();
        double head=chest+.239-.147*q.sniff()*(1-nap)-.146*nap+.082*q.carry()+.013*cos(t*.18);
        double z=.339+.11*q.sniff()-.065*sit;
        d.push(0,chest+.116-.099*nap,.251).tip(-.441+.312*q.sniff()).lean(swing*.14);
        d.box(0,.031,0,.341,.254,.286,c.fur);
        d.box(0,-.04,0,.455,.096,.396,c.scarf);
        d.box(0,-.041,.211,.373,.091,.032,c.scarf);
        d.box(0,-.109,.218,.223,.094,.028,c.scarf);
        d.box(0,-.165,.22,.098,.082,.026,c.scarf);
        if(k>0){
            d.push(0,-.094,.245).lean(t*.009);
            d.box(0,0,0,.034,.126,.023,GOLD);
            d.box(0,0,0,.129,.034,.023,GOLD);
            d.box(0,0,0,.087,.083,.032,HONEY);d.pop();
            for(int s:SIDE){
                d.push(s*.152,-.048,-.138).yaw(-s*.422).tip(.122+sin(t*.407+s)*.16+.237*q.speed());
                d.box(0,0,-.116,.079,.052,.294,c.scarf);
                d.box(0,0,-.229,.087,.057,.029,HONEY);d.pop();
            }
        }
        d.pop();
        d.push(0,head,z).yaw(.121*sin(t*.126)+swing*.449).lean(.309*q.cock()+swing*.356-.033*cos(stride))
            .tip(.238*q.sniff()*(1-nap)-.098*sit+.08*q.carry()+.059*q.speed()*sin(stride+.89));
        head(d,t,q,c,k,roll,nap,swing);
        d.pop();d.pop();
    }

    private static void step(FairPaint d,PupTrot.Pose q,Coat c,int s,boolean rear,double at,double nap,double sit,int k){
        double phase=q.gait()+(rear==(s>0)?PI:0);
        double step=q.speed()*sin(phase)*.214;
        double rise=q.speed()*.133*max(0,cos(phase));
        double x=s*(rear?.154:.137),z=rear?-.221:.226;
        double paw=z+step+.041+(rear?.24*sit-.041*nap:.044*sit+.288*nap);
        double hock=z+(rear?-.081-sit*.06: .036+.171*nap)+step*.42;
        double knee=max(.132,at*.535+rise*.45-.019*sit);
        double h=rise+.058;
        d.box(x,at-.041,z,.161,.253-.087*nap,.182,rear?c.fur:c.socks);
        if(sit>.025 && rear)d.box(x,.173,z,.197,.217,.266,c.fur);
        beam(d,rear?c.dark:c.fur,.137,.129,x,at,z,x,knee,hock);
        beam(d,c.socks,.102,.096,x,knee+.023,hock,x,h,paw);
        d.box(x,h,paw,.139,.114,.166,c.socks);
        d.box(x,h-.014,paw+.05,.148,.083,.157,MILK);
        if(k>1)for(int i=-1;i<=1;i++)d.box(x+i*.046,h-.019,paw+.126,.041,.059,.023,i==0?MILK:BISCUIT);
    }

    private static void head(FairPaint d,double t,PupTrot.Pose q,Coat c,int k,boolean roll,double nap,double shake){
        d.box(0,.012,-.024,.457,.398,.411,c.dark);
        d.box(0,.035,.049,.441,.348,.357,c.fur);
        d.box(0,.191,.013,.354,.097,.317,c.fur);
        d.box(.021,.229,.016,.257,.044,.243,c.light);
        d.box(0,.131,.174,.066,.228,.142,MILK);
        d.box(.009,.223,.108,.087,.04,.212,BISCUIT);
        double lids=max(nap,span((t+(roll?0:39))%109,91,93,94,97));
        for(int s:SIDE){
            d.box(s*.182,-.061,.108,.127,.182,.22,c.socks);
            d.box(s*.133,-.085,.187,.156,.144,.151,MILK);
            d.push(s*.122,.043,.225).yaw(s*.153);
            d.box(0,.057,-.005,.134,.094,.042,c.dark);
            d.push(-s*.008,.102+.031*q.cock(),.014).lean(-.247*s);
            d.box(0,0,0,.095,.044,.042,roll?0xf29c36:BISCUIT);
            d.pop();
            d.box(0,-.014,.026,.097,.089-.068*lids,.035,BLACK);
            if(lids<.801){
                d.box(.012*s,-.044,.044,.06,.031,.016,0x854125);
                d.box(-.019,.002,.047,.029,.031,.012,0xfffcf4);
                if(k>1)d.box(.018,-.03,.053,.012,.013,.006,BISCUIT);
            }
            d.pop();
            double flop=.201*q.speed()*cos(q.gait()*2+s*.64)+.514*shake;
            d.push(.205*s,.143,-.026).yaw(.184*s).lean(s*(.126+.399*q.cock()+.134*q.speed())+flop)
                .tip(-.339*q.speed()-.081+flop*.397);
            d.box(s*.041,-.101,0,.136,.272,.271,c.ear);
            d.box(s*.058,-.211,-.03,.144,.201,.229,c.ear);
            d.box(s*.061,-.306,-.029,.089,.073,.133,c.dark);
            d.box(s*.087,-.071,.055,.076,.213,.181,c.fur);
            if(k>0){
                d.box(s*.122,-.073,.041,.044,.187,.134,c.light);
                d.box(s*.034,-.224,.093,.043,.124,.022,LIP);
            }
            d.pop();
        }
        double smile=.012+.013*sin(t*.472)+.044*q.carry();
        d.box(0,-.145,.269,.207,.041,.157,LIP);
        d.box(0,-.149-smile,.272,.192,.064,.201,BISCUIT);
        if(nap<.3 && q.carry()<.14){
            d.push(.013,-.158-smile,.379).tip(-.282+.139*sin(t*.333));
            d.box(0,0,0,.083,.035,.096,PINK);
            d.box(0,-.015,.031,.058,.048,.062,PINK);
            d.pop();
        }
        d.box(0,-.054,.251,.208,.141,.185,BISCUIT);
        for(int s:SIDE)d.box(s*.063,-.097,.302,.13,.103,.152,MILK);
        d.box(.007,-.031,.358,.141,.071,.079,NEAR);
        d.box(.006,-.058,.378,.078,.068,.059,BLACK);
        d.box(-.018,.004,.371,.063,.017,.037,c.light);
        if(q.carry()>.01){
            d.push(0,-.191,.452).lean(.067*sin(t*.32)).scale(q.carry());
            if(roll)BasketRope.bun(d,0,-.019,.041,.172,k);
            else{
                d.box(0,.018,0,.531,.072,.066,RED);
                for(int s:SIDE){
                    d.box(s*.242,.019,0,.044,.075,.077,MILK);
                    d.push(s*.273,.021,0).lean(s*(.44+.177*cos(t*.301))).tip(.252*q.speed());
                    d.box(0,-.124,0,.067,.296,.063,RED);
                    d.box(0,-.233,0,.112,.103,.107,HONEY);
                    d.box(0,-.27,0,.117,.036,.11,RED);
                    d.pop();
                }
            }
            d.pop();
        }
    }
}
