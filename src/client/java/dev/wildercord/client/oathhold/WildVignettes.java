package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.WildCamp;

/** The empty frames each hold a different clue to the missing print.
 * The ledges underneath are little landscapes, visible from below
 * and at a distance, with snow, falling leaves and fireflies. */
final class WildVignettes {
    private WildVignettes(){}
    private static void quill(FairPaint d,int accent){
        // An invitation to draw. Quill, nib, slit and shaft.
        d.push(0,0,0).lean(-.64);
        shard(d,GOLD,LIGHT,0,-1.096,.031,0,-.208,0,.44,.096,false);
        for(int s:SIDE)for(int j=0;j<6;j++)
            plume(d,j%2==0?accent:SILK,GOLD,0,-.437+j*.281,.019,s*(.443-.039*j),.197+j*.246,.071,.382,0,false);
        rod(d,GOLD,.094,0,-.429,.079,0,1.437,.109);
        d.pop();
    }
    static void before(FairPaint d,WildCamp c,double t,int k){
        int accent=HearthAnimal.color(c);
        double v=.044*t;
        double w=sin(v);
        switch(c){
            case STAG->{
                // A crown of branch tips, pierced by a crescent.
                d.push(0,.566,.013);
                oval(d,LIGHT,0,0,0,.788,.788,.078,14);
                oval(d,INDIGO,.198,.192,.066,.689,.683,.063,14);
                d.pop();
                for(int s:SIDE){
                    d.push(0,-.328,.039).scale(s,1,1);
                    stem(d,JADE,.573,6,0,-.62,0,.068,.747,-.313,0,.134,1.347,.197,0,.083,1.636,.827,0,0);
                    stem(d,0x73ffd4,.634,6,.656,-.316,0,.102,.781,.126,.028,.068,.756,.437,.028,0);
                    stem(d,0xb6f7ec,.82,6,1.115,.013,0,.081,1.226,.618,0,.054,1.209,1.119,0,0);
                    shard(d,HONEY,LIGHT,.752,-.28,.072,1.31,-.399,.09,.122,.091,false);
                    glint(d,1.26,1.366,.006,.154+.074*sin(v+s),0xb6fff7);
                    d.pop();
                }
                glint(d,.404,.824,.173,.178,LIGHT);
            }
            case HARE->{
                d.push(-.09,.263,.011).lean(.104*sin(v));
                for(int i=0;i<6;i++){
                    d.push(0,0,0).lean(i*PI/3);
                    shard(d,0xd6fdff,BLUE,0,0,0,0,1.514,0,.254,.211,false);
                    for(int s:SIDE){
                        shard(d,0x93cbff,SILK,0,.707,0,s*.468,1.158,0,.179,.133,false);
                        shard(d,SNOWCAP,BLUE,0,.346,0,s*.339,.519,0,.123,.114,false);
                    }
                    d.pop();
                }
                glint(d,0,0,.181,.377,SNOWCAP);
                d.pop();
                for(int j=0;j<3;j++){
                    d.push(-1.371+.484*j,-1.333-.137*j,.116).lean(.471*j);
                    oval(d,CORAL,0,0,0,.268,.293,.19,8);
                    oval(d,SNOWCAP,-.101,.132,.139,.064,.058,.06,5);
                    plume(d,0x39bb70,HONEY,0,.19,0,.346,.537,0,.249,.098,false);
                    d.pop();
                }
            }
            case HEDGE->{
                for(int s:SIDE){
                    d.push(.666*s,.01,.03).lean(s*.512+.116*w);
                    stem(d,HONEY,.719,6,0,-1.327,0,.046,0,1.242,0,.036,.051,1.553,0,0);
                    for(int i=0;i<6;i++)for(int j:SIDE)
                        plume(d,i%2==0?GOLD:COPPER,LIGHT,0,-.796+i*.308,0,j*(.394+.087*sin(i)),
                            -.184+i*.302,.059,.232,0,false);
                    d.pop();
                }
                d.push(.14,.338,.08).lean(-.41+.094*cos(v));
                oval(d,0xf0982a,0,0,0,.473,.654,.16,10);
                oval(d,LIGHT,-.302,.006,.116,.053,.176,.054,5);
                oval(d,0x8a2f1e,0,.416,.119,.557,.317,.134,8);
                for(int i=-2;i<=2;i++)d.box(.169*i,.426,.254,.05,.117,.021,BRASS);
                rod(d,HONEY,.092,0,.648,0,.173,.923,0);
                d.pop();
            }
            case MOTH->{
                // A moth to a flame.
                rod(d,HONEY,.053,0,1.749,0,0,1.227,0);
                d.push(0,1.249,0).lean(.152*w);
                for(int s:SIDE){
                    bend(d,BRASS,.106,0,0,0,.823*s,-.667,0,.508*s,-1.976,0,0,-2.296,0);
                    rod(d,GOLD,.046,s*.402,-.637,.028,s*.245,-1.917,.026);
                }
                rod(d,LIGHT,.114,-.905,-.655,0,.905,-.655,0);
                rod(d,HONEY,.114,-.623,-1.943,0,.623,-1.943,0);
                plume(d,0xff5399,BRASS,0,-1.989,.13,.139*w,-.919,.039,.785,.023,false);
                plume(d,LIGHT,GOLD,0,-1.963,.204,-.082*w,-1.274,.206,.409,.011,false);
                tassel(d,JADE,0,-2.248,.006,.624,-.217*w);
                d.pop();
                for(int s:SIDE){
                    d.push(s*1.289,.183+.496*sin(v+s),.084).lean(s*-.587);
                    for(int j:SIDE){
                        d.push(0,0,0).yaw(j*.817*sin(t*.39));
                        plume(d,JADE,LIGHT,0,0,0,j*.352,.29,0,.337,.127,false);
                        plume(d,accent,LIGHT,0,0,0,j*.232,-.224,0,.271,.073,false);
                        d.pop();
                    }
                    d.pop();
                }
            }
            case FOX->{
                d.push(0,.381,0).lean(v*.17);
                oval(d,0xff6e0b,0,0,0,.758,.758,.083,12);
                oval(d,HONEY,0,0,.042,.547,.547,.077,10);
                for(int j=0;j<14;j++){
                    d.push(0,0,0).lean(j*PI/7);
                    plume(d,j%2==0?HONEY:CORAL,GOLD,0,.526,.052,.168,j%2==0?1.428:1.122,0,.292,.211,false);
                    d.pop();
                }
                d.pop();
                horizon(d,.246);
            }
            case MOSS->{
                for(int j=0;j<3;j++){
                    d.push(.796*(j-1),j==1?.438:-.443,.016).lean(sin(v+j)*.227);
                    plume(d,0x55b159,BRASS,0,-.424,0,-.143,-1.327,0,.354,.114,false);
                    for(int i=0;i<5;i++){
                        d.push(0,0,0).lean(i*PI*.4);
                        oval(d,i%2==0?SKY:0x8268f0,0,.319,0,.238,.382,.076,7);
                        oval(d,0x91f5ff,0,.261,.052,.101,.229,.093,6);
                        d.pop();
                    }
                    oval(d,HONEY,0,0,.079,.162,.163,.112,7);
                    d.pop();
                }
                rod(d,0x53dccc,.061,-1.488,-1.215,.168,.836,-1.215,.168);
                rod(d,JADE,.067,-1.054,-1.478,.146,.353,-1.478,.146);
            }
        }
        d.push(1.318,-1.348,.242).scale(.461);
        quill(d,accent);
        d.pop();
        if(k>0)for(int i=0;i<5;i++)glint(d,-1.717+.79*i,1.486+.192*sin(i*5.17+v),.212,
            .081+.049*cos(i*6.913-v),i%2==0?LIGHT:accent);
    }
    private static void horizon(FairPaint d,double z){
        for(int i=-1;i<=1;i++){
            double x=i*.88;
            d.push(x,-.819+.147*i,z-.064*abs(i));
            d.lean(PI*.25);
            d.box(0,0,0,1.276,1.276,.063,i==0?0xed5c13:0xa83516);
            d.box(.569,0,.041,.134,1.273,.056,BRASS);
            d.pop();
        }
    }

    static void habitat(FairPaint d,WildCamp c,double t,int k){
        int accent=HearthAnimal.color(c);
        for(int s:SIDE){
            d.push(s*3.223,2,-2.938).scale(s,1,1);
            switch(c){
                case STAG->{
                    turn(d,6,0x60331e,0,.173,3.749,.044);
                    for(int i=0;i<5;i++){
                        int color=i%2==0?0x107379:0x0d5057;
                        double y=.336+.722*i,r=1.262-.169*i;
                        turn(d,8,color,y,.419,y+.136,r*.78,y+.287,r,y+1.374,.133);
                        if(k>0)for(int j=0;j<5;j++){
                            double u=1.257*j+.536*i;
                            glint(d,r*sin(u),y+.29+.047*cos(t*.079+j),r*cos(u),.093,j%2==0?HONEY:accent);
                        }
                    }
                }
                case HARE->{
                    for(int i=-2;i<=2;i++){
                        double size=2.563+1.144*cos(i*2.356);
                        shard(d,i%2==0?0x6fabff:0xe6dcff,SNOWCAP,.302*i,-.225,0,.475*i,size,.116*sin(i*4.57),.864,.681,false);
                        if(k>0)glint(d,.481*i,size,.1,.084+.067*sin(t*.131+i),SNOWCAP);
                    }
                }
                case HEDGE->{
                    for(int i=-2;i<=2;i++){
                        d.push(i*.396,0,.162*cos(i*3.313)).lean(-.212*i+.097*sin(.072*t+s*i));
                        double y=1.158+1.441*(.5+.5*sin(i*9.437+2));
                        rod(d,COPPER,.083,0,0,0,0,y,0);
                        for(int j=0;j<6;j++){
                            int r=j%2==0?1:-1;
                            plume(d,j%3==0?HONEY:BRASS,BRASS,0,y-.139*j,0,r*.371,y+.544-.139*j,0,.247,.107,false);
                        }
                        d.pop();
                    }
                }
                case MOTH->{
                    stem(d,BRASS,1,7,0,0,0,.134,0,2.17,0,.11,.508,2.891,0,.083,
                        .682,3.431,0,.086,.377,3.94,0,.077,-.331,3.839,0,.057,-.567,3.55,0,.031);
                    d.push(-.557,3.551,0).lean(.106*sin(t*.074+s));
                    turn(d,8,OXIDE,-.388,0,-.294,.639,-.13,.338,0,.071);
                    turn(d,8,0xff4ba1,-1.579,.104,-1.312,.453,-.766,.638,-.356,.463);
                    for(int j=0;j<4;j++)rim(d,-.5-j*.249,.618-.047*abs(j-1),.036,.066,HONEY,8);
                    tassel(d,JADE,0,-1.566,0,.822,.236*sin(t*.11+s));
                    d.pop();
                }
                case FOX->{
                    double tilt=sin(t*.173+s);
                    for(int i=-1;i<=1;i++){
                        double x=.691*i,y=1.191+.709*cos(i*2.137)+.297*tilt;
                        stem(d,i==0?0xc12d0c:0xf8520a,.698,6,x,.059,0,.09,x-.076,y*.58,0,.4,
                            x+.278,y,0,.238,x-.163+.244*tilt,y+.776,0,0);
                        plume(d,HONEY,FIRE,x,.167,.296,x-.044+.24*tilt,y+.692,.219,.529,.137,false);
                    }
                }
                case MOSS->{
                    d.push(0,.116,0).lean(-s*.176);
                    for(int i=-1;i<=1;i++){
                        d.push(i*.761,0,.338*cos(i*2)).scale(i==0?1:.521);
                        turn(d,7,SILK,-.327,.262,1.546,.161,1.948,.279);
                        turn(d,9,0xd31920,1.528,.041,1.681,.987,2.078,.849,2.473,.446,2.536,0);
                        if(k>0)for(int j=0;j<7;j++){
                            double q=j*2*PI/7;
                            oval(d,SNOWCAP,.832*sin(q),2.052,.832*cos(q),.096,.086,.096,5);
                        }
                        d.pop();
                    }
                    d.pop();
                }
            }
            d.pop();
        }
        if(k>0)for(int i=0;i<16;i++){
            double u=t*.00491+i*.03815;
            u-=floor(u);
            double phase=u*2*PI+i*1.49;
            boolean falling=c==WildCamp.HARE || c==WildCamp.HEDGE;
            double x=4.281*sin(i*5.268)+.536*cos(phase);
            double y=2.198+5.47*(falling?1-u:u);
            double z=-1.773+.486*sin(phase);
            double r=(.103+.058*sin(phase*3))*sin(PI*u);
            if(c==WildCamp.HEDGE){
                d.push(x,y,z).lean(2*phase);
                plume(d,i%2==0?BRASS:FIRE,BRASS,0,-r,0,0,r,.051,r*1.34,0,false);
                d.pop();
            }else glint(d,x,y,z,r,i%3==0?LIGHT:accent);
        }
    }
}
