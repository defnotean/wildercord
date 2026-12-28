package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FiveCalls;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** A little double-sided painted carving. Two screws into each rail,
 * above the wave wheels and just low enough to see from the wharf. */
final class FirstAboard {
    private FirstAboard(){}
    private static final int OAK=0x612326,INK=0x160e24,SURF=0x48c7b7,SEA=0x084561,
        CLOTH=0x234492,SKIN=0xbd6948,LIGHT=0xf7ac67,WHITE=0xfff3d4,RED=0xdf182a;
    static void show(FairPaint d,int choice,int k){
        if(choice!=FiveCalls.HOUND && choice!=FiveCalls.BOY)return;
        for(int side=1;side>=-1;side-=2){
            d.push(2.548*side,4.918,0).yaw(side*PI*.5);
            for(int a:SIDE){
                d.box(a*.434,-.641,-.061,.144,.671,.138,OAK);
                d.box(a*.434,-.798,.086,.076,.089,.051,GOLD);
            }
            // Stepped lip, with a sliver of water and a rivet at the compass points.
            for(int n=0;n<4;n++){
                double r=.947-n*.072;
                int c=switch(n){case 0->OAK;case 1->GOLD;case 2->BRASS;default->SEA;};
                for(int i=-3;i<=3;i++){
                    double w=sqrt(1.-i*i/12.25);
                    d.box(0,i*2*r/7,n*.042,2*r*w,2*r/7+.008,.108,c);
                }
            }
            if(k>0)for(int i=0;i<16;i++){
                d.push(0,0,.139).lean(i*PI/8.);
                d.box(0,.823,0,.076,.065,.053,i%4==0?WHITE:HONEY);
                d.pop();
            }
            if(k>0)for(int a:SIDE)for(int y=-1;y<2;y++)
                d.box(a*.602,y*.223,.195,.135,.051,.023,y==0?SURF:BRASS);
            if(choice==FiveCalls.HOUND){
                d.push(0,-.122,.224).scale(1.11,1.11,.68);
                dog(d,k,true);
                d.pop();
            }else boy(d,k);
            d.pop();
        }
    }
    private static void boy(FairPaint d,int k){
        d.box(0,-.337,.239,.687,.582,.162,CLOTH);
        d.box(.049,-.328,.327,.063,.573,.062,SEA);
        d.box(-.051,.204,.236,.564,.542,.144,SKIN);
        d.box(-.031,.196,.293,.481,.463,.109,LIGHT);
        d.box(-.042,.465,.288,.637,.182,.174,INK);
        d.box(-.011,.584,.273,.456,.133,.136,INK);
        for(int a:SIDE){
            d.box(-.057+a*.285,.326,.341,.11,.23,.088,INK);
            d.box(-.054+a*.127,.219,.361,.073,.106,.041,INK);
            if(k>0)d.box(-.072+a*.123,.248,.391,.026,.036,.023,WHITE);
            d.box(-.051+a*.169,.135,.353,.083,.056,.027,SKIN);
            d.push(a*.278,-.254,.312).lean(-a*.638);
            d.box(0,0,0,.21,.527,.155,CLOTH);
            d.box(0,-.143,.086,.196,.078,.052,HONEY);
            d.box(0,-.248,.077,.186,.147,.102,LIGHT);
            d.pop();
        }
        d.box(.013,.407,.379,.199,.142,.067,INK);
        d.box(-.064,.066,.363,.087,.033,.031,OAK);
        d.box(-.107,-.024,.374,.497,.102,.052,RED);
        d.box(-.281,-.128,.394,.089,.253,.066,RED);
        d.push(.077,-.266,.432).scale(.601,.614,.334);
        dog(d,k,false);
        d.pop();
        d.box(.046,-.47,.556,.393,.113,.082,CLOTH);
        d.box(.049,-.538,.566,.086,.079,.097,GOLD);
    }
    private static void dog(FairPaint d,int k,boolean grown){
        // The pup in the coat has two folded ears. Only one ever came up.
        for(int a:SIDE){
            boolean up=grown && a==1;
            d.push(a*.339,up?.471:.149,0).lean(a*(up?-.221:.352));
            d.box(0,0,0,.217,up?.381:.461,.15,INK);
            d.box(0,-.034,.084,.111,.232,.068,up?Rusk.EAR:Rusk.HAIR);
            d.pop();
        }
        d.box(0,.14,.043,.72,.691,.173,Rusk.COAT);
        d.box(.017,.445,.103,.495,.169,.121,Rusk.HAIR);
        d.box(0,.365,.162,.114,.298,.064,Rusk.CREAM);
        for(int a:SIDE){
            d.box(a*.194,.322,.173,.109,.072,.059,LIGHT);
            d.box(a*.177,.182,.161,.151,.174,.088,INK);
            d.box(a*.181,.174,.216,.084,.108,.042,a<0?BRASS:Rusk.TAN);
            if(k>0)d.box(a*.181-.031,.209,.244,.052,.061,.02,WHITE);
            d.box(a*.216,.016,.146,.218,.12,.093,Rusk.TAN);
        }
        d.box(0,-.006,.224,.437,.22,.17,Rusk.CREAM);
        d.box(0,.077,.315,.193,.105,.071,INK);
        d.box(0,-.237,.175,.367,.094,.111,Rusk.CREAM);
        if(!grown)return;
        d.box(0,-.158,.217,.77,.098,.079,RED);
        for(int a:SIDE){
            d.push(a*.414,-.166,.193).lean(a*.30);
            d.box(0,-.106,0,.097,.285,.099,RED);
            d.box(0,-.211,0,.134,.121,.138,BRASS);
            if(k>0)d.box(0,-.193,.071,.11,.029,.036,HONEY);
            d.pop();
        }
    }
}
