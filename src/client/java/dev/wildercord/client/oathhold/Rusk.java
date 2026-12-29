package dev.wildercord.client.oathhold;


import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LaneStock.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Rusk can be seen from the other side of the pier. His forepaw was
 * injured that winter. He puts the weight on the other one to offer it. */
final class Rusk {
    private Rusk(){}
    static final int COAT=0x272337,HAIR=0x423549,NOSE=0x170e19,CREAM=0xf9dcc0,
        TAN=0xb96f45,EAR=0x743747;

    static void sit(FairPaint d,double t,double age,boolean helped,boolean home){
        d.push(3,3.068,4).yaw(PI);
        d.box(0,.012,0,1.119,.126,.976,RED);
        d.box(0,.04,.49,1.087,.049,.018,GOLD);
        d.box(0,-.59,.542,.872,.783,.092,OXIDE);
        d.box(0,-.59,.597,.796,.695,.023,DEEP);
        d.box(0,-.662,.625,.299,.19,.023,GOLD);
        for(int i=0;i<4;i++)d.box((i-1.5)*.133,-.491+(i==1 || i==2?.087:0),.63,.107,.117,.037,WAX);
        if(home){
            d.push(0,.076,-.072);
            RuskRenderer.atPier(d,t,age,!helped || age<18);
            d.pop();
        }
        else{
            d.box(0,.079,-.086,.719,.022,.556,0x93212b);
            d.box(.203,.083,.158,.149,.023,.23,0x93212b);
            d.box(-.203,.083,.158,.149,.023,.23,0x93212b);
            d.box(-.174,.102,.231,.061,.011,.131,CREAM);
        }
        d.pop();
    }
}
