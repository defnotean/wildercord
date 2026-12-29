package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;

/** The townspeople make their little travelling lights out of the
 * same enamel and brass as the signs above their workshops. All four
 * have a candle inside. Local +Z is the nose, +Y the top. */
final class LanternPets {
    private LanternPets(){}
    static final int EYE=0x221029, WICK=0xff8e14, LIT=0xfff7b6, FLASH=0xfffff9,
        SUGAR=0xffcd8b, TIN=0x452842, WINE=0x6d0932, AMBER=0xffb51e, GILT=0xf58719;
    static void draw(FairPaint d,int road,double t,int k,double lean,double attention,int rank){
        d.push(0,0,0).lean(lean);
        double look=attention*(.87+.13*cos(t*.17));
        if(k==0)across(d,road,t);
        else switch(road){
            case 0->ThreadBird.draw(d,t,k-1,look);
            case 1->ForgeCub.draw(d,t,k-1,look);
            case 2->ReadingOwl.draw(d,t,k-1,look);
            case 3->TidePony.draw(d,t,k-1,look);
            default->throw new IllegalArgumentException("No guild here");
        }
        d.pop();
        if(rank>=4){
            d.push(0,(road==3?1.37:road==2?1.188:1.211)+.049*sin(.109*t),0).yaw(.062*t).scale(.276);
            if(k>0)rim(d,0,.792,.216,.139,GOLD,10);
            for(int m=0;m<5;m++){
                d.yaw(PI*.4);
                d.push(0,.229,.792).lean(PI*.25);
                d.box(0,0,0,.459,.459,.094,AMBER);
                d.box(.049,.037,.062,.272,.272,.087,LIT);
                d.pop();
                if(k>0)gem(d,m%2==0?LIT:WICK,0,.58,.793,.087,.126,.087);
            }
            d.pop();
        }
        if(rank>=2){
            // A second and a third ring of wandering fireflies.
            for(int j=0;j<(rank>=3?5:2);j++){
                double u=t*.047+j*2.513, r=.786+.091*j;
                double y=.769*sin(u*.84+j);
                double a=(.038+.021*cos(t*.19+j))*(j%2==0?1:.69);
                d.push(r*cos(u),y,r*sin(u)).lean(u).yaw(.14*t);
                d.box(0,0,0,a*1.4,a*1.4,a*1.4,j%2==0?LIT:AMBER);
                if(k>0)d.box(0,0,0,.317*a,4.21*a,.344*a,FLASH);
                d.pop();
            }
        }
    }

    /** At fourteen blocks most of the filigree is less than a pixel
     * wide. Keep broad moving plumage, mane, open book or curled tail. */
    private static void across(FairPaint d,int r,double t){
        int coat=switch(r){case 0->0xf52a38;case 1->0xe86615;case 2->0xf7f5ff;default->0x06dfba;};
        int tip=switch(r){case 0->0xff951b;case 1->0x822036;case 2->0x5c4abd;default->0x104c71;};
        double beat=sin(t*(r==0?.253:r==1?.197:r==2?.136:.121));
        double head=r==3?.724:r==1?.237:.391;
        double face=r==1?.491:.216;
        double wide=r==3?.357:r==2?.894:.587;
        d.push(0,.064*beat,0);
        d.box(0,.086,-.037,r==3?.422:.557,.617,r==1?1.044:.574,coat);
        d.box(0,head,face,wide,.531,.442,coat);
        for(int s:PAIR){
            d.box(s*.37*wide,head+.052,face+.216,.117,.151,.096,EYE);
            d.box(s*.37*wide,head+.104,face+.277,.052,.052,.043,FLASH);
            if(r==1){
                d.push(0,.239,.376).lean(s*.404);
                d.box(s*.39,0,0,.26,.813,.358,AMBER);
                d.box(s*.346,.428,0,.211,.207,.191,tip);
                d.pop();
                for(int a:PAIR){
                    double v=a*s*.223*beat;
                    rod(d,coat,.178,s*.189,0,a*.294,s*.247,-.463,a*.319+v);
                    d.box(s*.247,-.456,a*.319+v,.227,.173,.284,LIT);
                }
            }else if(r==3){
                d.push(.148*s,.076,-.148).lean(-s*(.913+.389*beat));
                d.box(0,.169,0,.11,.441,.342,tip);
                d.box(0,.186,.176,.127,.481,.076,AMBER);
                d.pop();
            }else{
                d.push(s*.193,.148,0).lean(s*(.601*beat-(r==2?.279:.14)));
                double w=r==2?.688:.936;
                d.box(s*.43*w,0,0,w,.174,.51,coat);
                d.box(s*.87*w,.043,-.163,w*.617,.118,.369,tip);
                d.box(s*1.157*w,.097,-.087,.281,.094,.237,AMBER);
                d.pop();
                if(r==0)rod(d,tip,.137,.11*s,0,-.21,.388*s,-.281+.177*beat,-1.716);
                else{
                    d.push(.273*s,-.448,.413).lean(.227*s);
                    d.box(0,0,0,.592,.113,.638,tip);
                    d.box(0,.093,0,.541,.096,.606,LIT);
                    d.pop();
                }
            }
        }
        if(r==0){
            rod(d,coat,.161,0,0,-.198,0,-.414+.191*beat,-1.964);
            d.box(0,head+.29,face-.118,.143,.237,.427,AMBER);
        }
        if(r==3){
            rod(d,coat,.266,0,.263,.039,0,.633,.137);
            d.box(0,.724,face+.364,.186,.179,.38,LIT);
            d.box(0,.967,.153,.241,.361,.228,AMBER);
            d.push(0,-.458,.076).tip(beat*.184);
            for(int i=0;i<7;i++){
                d.push(0,0,0).tip(i*.809+.226);
                d.box(0,0,-.337,.18,.312,.145,i==6?AMBER:coat);
                d.pop();
            }
            d.pop();
        }
        d.box(0,head-.076,face+.269,r==1?.411:.183,.142,.211,r==1?LIT:AMBER);
        d.box(0,-.151,face,.393,.343,.329,LIT);
        d.box(0,-.327,face,.46,.083,.357,GOLD);
        d.pop();
    }

    /** On each side of the street a pair of stones face both ways.
     * The upper one remembers the closer bench. A signed order earns
     * either a rose pennant or twin points of turquoise at the foot. */
    static void vow(FairPaint d,int marks,int order,double t,int k){
        for(int s:PAIR){
            int base=s<0?0:1;
            d.push(2.031*s,4.493,0);
            rod(d,OXIDE,.112,0,.249,0,s*.504,.249,0);
            rod(d,GOLD,.078,0,.193,0,s*.491,.096,0);
            d.lean(.062*sin(t*.079+s));
            d.box(0,-.102,0,.352,.684,.156,OXIDE);
            d.box(0,-.102,0,.301,.703,.178,GOLD);
            for(int j=0;j<2;j++){
                boolean on=(marks & (1<<(base+j*2)))!=0;
                double y=.083-.369*j;
                for(int z:PAIR){
                    d.push(0,y,0).yaw(z==1?0:PI);
                    if(k==0)d.box(0,0,.093,.271,.305,.062,on?LIT:TIN);
                    else jewel(d,0,0,.099,.201,.207,on?LIT:0x614471,on?WICK:TIN);
                    d.pop();
                }
            }
            if(order!=0){
                int silk=order==1?0xeb1344:0x11cfba;
                d.box(0,-.472,0,.391,.074,.214,AMBER);
                d.box(0,-.632,0,.302,.281,.133,silk);
                for(int j:PAIR){
                    d.push(.071*j,-.791,.041*sin(.073*t+s)).lean((order==1?-1:1)*j*.492);
                    d.box(0,0,0,.154,.184,.112,silk);
                    d.box(0,-.091,0,.167,.037,.124,GOLD);
                    d.pop();
                }
            }
            d.pop();
        }
    }

    static double blink(double t){
        double q=t-floor(t/147)*147;
        return 1-.923*(span(q,123,124,125,127)+span(q,130,132,133,136));
    }
    // Chamfer along the corners, with a broad flat face for each eye.
    static void gem(FairPaint d,int ink,double x,double y,double z,double w,double h,double v){
        d.push(x,y,z).scale(w,h,v).yaw(PI/8);
        turn(d,8,tone(ink,168),-1,.01,-.91,.626,-.63,1.081);
        turn(d,8,ink,-.63,1.081,.57,1.081);
        turn(d,8,brighten(ink,43),.57,1.081,.943,.692,1,.01);
        d.pop();
    }
    static void eye(FairPaint d,double t,double scale,int gold,int k){
        d.push(0,0,0).scale(scale,scale*blink(t),scale);
        d.box(0,-.013,0,1.862,1.989,.444,gold);
        d.box(.092,.176,.23,1.713,1.833,.237,EYE);
        d.box(.117,.359,.354,1.514,1.194,.151,0x0d0716);
        d.box(-.219,.603,.412,.634,.623,.159,FLASH);
        if(k>0)d.box(.49,-.322,.414,.238,.239,.09,SUGAR);
        d.pop();
    }

    static void heart(FairPaint d,double t,double scale,int k){
        d.push(0,0,0).scale(scale).yaw(PI/6);
        int light=brighten(0xffb521,(int)(68+29*cos(t*.276)+19*cos(t*.479)));
        turn(d,6,light,-.97,.63,-.708,.91,.581,.975,.864,.723);
        turn(d,6,OXIDE,-1.258,0,-1.11,.783,-.809,1.008,-.751,.816);
        turn(d,6,GOLD,.591,.8,.644,1.059,.839,.884,1,0);
        rim(d,-.787,1.042,.157,.076,AMBER,6);
        for(int i=0;i<6;i++){
            d.push(0,0,0).yaw(PI*i/3);
            rod(d,COPPER,.127,0,-.846,.922,0,.716,1.009);
            d.yaw(PI/6);
            d.box(0,-.039,.819,.68,.761,.081,LIT);
            if(k>0){
                for(int s:PAIR)rod(d,OXIDE,.092,0,.334,.875,.383*s,.621,.852);
                d.box(0,-.103,.871,.359,.857,.051,FLASH);
            }
            d.pop();
        }
        d.pop();
    }

    /** A thin folded plate, with a raised bright ridge on one side.
     * Both folds are real triangles so it reads on the return trip. */
    static void leaf(FairPaint d,int base,int lip,double x,double y,double z,double u,double v,double w,
                     double width,double sweep,int k){
        plume(d,base,lip,x,y,z,u,v,w,width,sweep,false);
        if(k==0)return;
        double a=u-x,b=v-y,c=w-z,h=hypot(a,b);
        d.push(x,y,z).lean(-atan2(a,b)).tip(atan2(c,h));
        double r=hypot(h,c);
        rod(d,lip,.021,.036*width,.038*r,.025*width,sweep*.32*width,.46*r,.132*width);
        rod(d,lip,.013,sweep*.32*width,.46*r,.132*width,sweep*.967*width,.979*r,.022*width);
        d.pop();
    }
}
