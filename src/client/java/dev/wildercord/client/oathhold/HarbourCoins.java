package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.CopperSwing;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** The two rims hang from drilled holes on either side of a brass stop.
 * All distances are in blocks in the local space of the yoke. */
final class HarbourCoins {
    private HarbourCoins(){}
    static final double PIN=.104, STOP=.012, BACK=-.089, HEIGHT=.774;
    // A short cantilever keeps the inward rim clear of the performer's
    // spectacles as he turns to the person who spoke from the pavement.
    static final double ARM=.258;
    static final int CORD=0xa92323, TWIST=0xf54b32, WALNUT=0x75321e;
    static double radius(int side){return side<0?.082:.069;}
    static double length(int state,int side){
        return side<0?.181:switch(CopperSwing.knot(state)){
            case 1->.238;
            case 2->.168;
            default->.205;
        };
    }
    static double angle(int state,int side,double t){
        double arc=CopperSwing.arc(state,side,t);
        double rest=.126+.079*sin(.17*t+side*.77);
        double touch=asin((radius(side)+STOP-PIN)/length(state,side));
        return rest+(touch-rest)*arc;
    }
    // The broader copper rings lower. The length of cord and the
    // rocking of the yoke both affect the speed into the centre stop.
    static float pitch(int side){
        return (float)(.811*pow(.082/radius(side),1.55));
    }
    static float gain(int state,int side,long tick){
        double approach=angle(state,side,tick-.5)-angle(state,side,tick);
        double speed=max(0,approach)*2*length(state,side);
        return (float)min(.969,.831+speed*1.92);
    }
    static void draw(FairPaint d,int state,double t,boolean fine){
        d.box(ARM*.5,.009,-.041,ARM+.112,.064,.086,WALNUT);
        rod(d,0xd88c36,.036,0,-.122,-.038,ARM,.024,-.042);
        d.box(.008,-.058,-.029,.098,.199,.071,0xb0622d);
        if(fine)for(double y:new double[]{-.118,-.034,.019})
            d.box(0,y,-.033,.129,.023,.103,0xf7b859);
        d.push(ARM,0,0);
        d.box(0,0,-.042,.317,.086,.057,0xc17536);
        d.box(0,.016,-.041,.302,.067,.059,0xdf9949);
        d.box(0,-.033,-.041,.301,.038,.056,0x9e512c);
        d.box(0,-.171,BACK,2*STOP,.280,.018,0xdf9437);
        d.box(.002,-.171,BACK-.009,.013,.266,.005,0xffce67);
        d.box(0,-.304,BACK-.004,.021,.018,.022,0xbf7626);
        for(int s:new int[]{-1,1}){
            rod(d,CORD,.014,.048*s,.044,-.077,-.024*s,-.048,-.077);
            rod(d,CORD,.014,.040*s,.048,.024,.048*s,.046,-.077);
            if(fine){
                rod(d,CORD,.012,.052*s,.044,-.073,.047*s,-.042,-.073);
                rod(d,TWIST,.004,.050*s,.041,-.083,-.023*s,-.045,-.083);
                // Paired incised leaves, cut into the ends of the bar.
                for(int n=-1;n<=1;n++){
                    rod(d,WALNUT,.009,.073*s,.006,-.073,.127*s,.022*n,-.073);
                    rod(d,0xf6b660,.004,.074*s,.010,-.074,.125*s,.022*n+.005,-.074);
                }
            }
            piece(d,s,state,t,fine);
        }
        oval(d,GOLD,0,.004,-.09,.019,.019,.014,8);
        d.pop();
    }
    private static void piece(FairPaint d,int s,int state,double t,boolean fine){
        double r=radius(s),len=length(state,s),a=angle(state,s,t);
        d.push(s*PIN,-.048,BACK);
        d.box(0,.003,.009,.020,.024,.036,CORD);
        d.push(0,0,0).lean(s*a);
        d.box(0,-(len-r*.69)*.5,0,.009,len-r*.69,.009,CORD);
        if(fine){
            d.box(.001,-(len-r*.69)*.5,-.005,.003,len-r*.69,.002,TWIST);
            d.box(0,-len+r+.009,0,.019,.012,.017,CORD);
        }
        // Keep each face vertical while the cord swings. The inmost point
        // at the strike is the side of the rim, tangent to the stop.
        d.push(0,-len,0).lean(-s*a).scale(r);
        int base=s<0?0x9e4928:0xc87827,edge=s<0?0xf09a53:0xffc255;
        int steps=fine?12:8;
        d.push(0,0,0).tip(-PI/2);
        turn(d,steps,base,-.118,0,-.118,.908,-.07,1,.063,1);
        turn(d,steps,edge,.063,1,.133,.927,.133,.839,.093,.795);
        turn(d,steps,base,.093,.795,.093,0);
        d.pop();
        if(fine){
            d.box(0,.739,-.119,.139,.16,.066,0x4b211e);
            d.box(.036,.884,-.152,.076,.32,.048,CORD);
            d.box(-.016,.84,-.149,.069,.234,.046,TWIST);
            for(int n=0;n<3;n++)
                d.box(-.642+.105*n,-.29-.113*n,-.10,.072,.057,.039,0x628070);
            if(s<0)boat(d,edge);
            else star(d,edge);
        }else d.box(0,0,-.131,.428,.259,.034,edge);
        d.pop();d.pop();d.pop();
    }
    private static void boat(FairPaint d,int rim){
        d.box(.05,.238,-.141,.064,.68,.081,rim);
        d.box(-.014,-.164,-.14,.807,.126,.084,0xd46c34);
        for(int s:new int[]{-1,1}){
            rod(d,rim,.065,0,-.215,-.184,.511*s,-.093,-.184);
            for(int i=0;i<4;i++){
                double length=.115+(.303-i*.077)*(s<0?1:.677);
                d.box(.046+s*length*.5,.041+.111*i,-.145,length,.111,.07,
                    i==0?0xbb5832:s<0?rim:0xe7823c);
            }
        }
        for(int i=-2;i<2;i++)rod(d,rim,.052,.235*i,-.398+.043*sin(2*i),-.151,
            .235*(i+1),-.398+.043*sin(2*(i+1)),-.151);
        d.box(0,-.58,-.137,.381,.049,.064,rim);
    }
    private static void star(FairPaint d,int rim){
        for(int i=0;i<4;i++){
            d.push(0,0,0).lean(i*PI/2);
            for(int n=0;n<4;n++){
                double w=.288-.067*n;
                d.box(-w*.25,.11+.122*n,-.14,w*.5,.126,.083,0xffdf7b);
                d.box(w*.25,.11+.122*n,-.14,w*.5,.126,.086,n<2?0xaa5426:rim);
            }
            d.pop();
        }
        d.box(0,0,-.151,.204,.204,.089,rim);
    }
}
