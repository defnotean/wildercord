package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Lane;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Carving.*;

/** A shallow scalloped valance instead of a solid block in the sight
 * line. A swinging shop sign hangs under the ridge of open workshops. */
final class RoofPennant {
    private RoofPennant(){}
    private static final int IVORY=0xffefcd;
    private static final int[] ENDS={-1,1};
    static void tent(FairPaint d,Lane lane,double t){
        int dye=switch(lane.trade()){
            case ANVILS,BAKERS,NETS -> 0xbb1330;
            case COOPERS,SPICES,SALMON -> 0xf36715;
            case LOCKS,DRAUGHTS,RUGS -> 0x7410a1;
            case HERBS,COPPERSMITHS,STEVEDORES -> 0x47701b;
            case SILKS,BOOKBINDERS -> 0xde3662;
            default -> 0x068294;
        };
        int kind=lane.trade().ordinal()%4;
        double z=kind==0 || kind==3?1.528:-1.461;
        int n=kind==0?11:kind==3?9:7;
        double w=3.03/n;
        for(int i=0;i<n;i++){
            int fill=i%2==0?dye:IVORY;
            double x=w*(i-(n-1)*.5),a=.092*sin(.102*t+i*.859);
            d.push(x,2.376,z).tip(a);
            d.box(0,-.217,0,w+.004,.451,.086,fill);
            d.box(0,-.474,.016,w*.788,.092,.063,fill);
            d.box(0,-.535,.024,w*.539,.054,.057,fill);
            d.box(0,-.405,.051,w,.04,.026,GOLD);
            if(i%2==0){
                d.push(0,-.23,.056).lean(PI*.25);
                d.box(0,0,0,.127,.127,.025,CANDLE);
                d.box(0,0,.018,.066,.066,.026,OXIDE);
                d.pop();
            }
            d.pop();
        }
        d.box(0,2.362,z,3.27,.122,.132,DARK);
        for(int s:ENDS){
            d.push(1.58*s,2.353,z);
            oval(d,GOLD,0,0,0,.109,.135,.111,7);
            tassel(d,dye,0,-.084,0,.448,.19*sin(t*.108+s));
            d.pop();
        }
        if(z<0){
            d.push(0,1.68,z+.104).tip(.135*sin(.064*t));
            for(int s:ENDS)d.line(.315*s,.09,0,.269*s,-.24,0,.023,GOLD);
            d.push(0,-.437,0);
            LaneStock.hoop(d,0,0,0,.432,.052,GOLD);
            d.push(0,0,0).tip(PI*.5);
            turn(d,14,DARK,-.019,0,-.019,.392,.026,.392,.026,0);
            d.pop();
            d.push(0,-.251,.052).scale(.564);
            switch(lane.trade()){
                case COOPERS->LaneStock.pail(d,true);
                case COPPERSMITHS->LaneStock.pot(d,COPPER,false);
                case HERBS->LaneStock.sprig(d,.92,0xff5e9b);
                case GLOBES->{
                    oval(d,0x10aaba,0,.42,0,.399,.381,.374,9);
                    rim(d,.433,.417,.055,.019,CANDLE,9);
                    d.line(0,.052,0,0,.973,0,.042,GOLD);
                }
                case SPICES->LaneStock.pot(d,0xf54c15,true);
                case BAKERS->LaneStock.pie(d);
                case TACKLE->LaneStock.buoy(d,dye);
                case SALMON->LaneStock.salmon(d,0xff925e);
                default->{}
            }
            d.pop();
            d.pop();
            d.pop();
        }
    }
}
