package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Figures in the two street plays, built from painted articulated wood.
 * The oar drives both grips. Each hand then determines its own elbow
 * and the end of its string, including during the hat tip and bows. */
final class Marionettes {
    private Marionettes(){}
    static final int HONEY=0xffbb4b,LIGHT=0xffec99,CORD=0xf2c797,COAL=0x321c27,
        GOLD=0xda772b,SEA=0x325d93,MILK=0xffecd0;
    static final int[] BOTH={-1,1};
    private enum Role {
        GIRL(0xd12c39,0x7b142a,0xffb477,0x572335,0x8e3e2e),
        SAILOR(0x264b83,0x1b2746,0xc97947,0x3f2530,0x734334),
        SISTER(0xeb3248,0x891734,0xb75c3d,0x301c32,0x743339),
        BOY(0x168b8c,0x17526c,0xba6741,0x352338,0x652c31);

        final int coat,lapel,skin,hair,light;
        Role(int coat,int lapel,int skin,int hair,int light){
            this.coat=coat;this.lapel=lapel;this.skin=skin;this.hair=hair;this.light=light;
        }
        boolean child(){return this!=SAILOR;}
        boolean red(){return this==GIRL || this==SISTER;}
    }

    private static void string(FairPaint d,double x,double y,double z,double offset){
        var a=d.pos(x,y,z);
        d.thread(a,new Vector3f(a.x+(float)offset,10.77F,a.z-.44F),.017,CORD);
    }

    private static void face(FairPaint d,Role r,double t,double glad,double bow,double glance){
        d.push(0,2.58,0).yaw(glance).tip(.48*bow+.065*sin(t*.14)-glad*.12);
        int skin=r.skin,hair=r.hair;
        int fringe=r.light,brow=tone(hair,213);
        d.box(0,.65,0,1.57,1.39,1.39,skin);
        d.box(0,.1,0,1.26,.42,1.17,tone(skin,229));
        d.box(0,.74,-.48,1.78,1.56,.69,hair);
        d.box(0,1.28,0,1.83,.45,1.49,hair);
        d.box(-.46,1.14,.69,.76,.29,.21,fringe);
        d.box(-.14,1.03,.69,.24,.32,.24,hair);
        d.box(.61,1.09,.69,.45,.38,.24,hair);
        d.box(-.73,.9,.63,.22,.65,.19,hair);
        double blink=span(t%111,63,64,66,68);
        for(int s:BOTH){
            d.box(.79*s,.87,0,.24,.9,1.3,hair);
            d.box(.83*s,.47,.17,.23,.35,.3,skin);
            d.box(.35*s,.84,.709,.31,.074,.041,brow);
            d.push(s*.349,.592,.704);
            double gap=1-.88*blink;
            d.box(0,0,.03,.221,.345*gap,.066,0x301621);
            d.box(-.045,.062*gap,.069,.091,.121*gap,.022,0xfffcde);
            d.box(.194*s,-.213,.018,.211,.086,.032,r.skin==0xffb477?0xe76850:0xa23733);
            d.pop();
        }
        d.box(0,.252,.706,.251,.07,.048,0x731f29);
        if(glad>.35)for(int s:BOTH)d.box(s*.155,.298,.71,.075,.09,.05,0x731f29);
        else if(sin(t*.28)>.52)d.box(0,.203,.71,.162,.106,.05,0x581e26);

        switch(r){
            case SAILOR -> {
                d.box(0,.025,.43,1.46,.46,.91,hair);
                d.box(0,-.21,.51,.92,.31,.77,hair);
                for(int s:BOTH){
                    d.box(.6*s,.216,.686,.34,.46,.235,hair);
                    d.box(.235*s,.312,.784,.461,.22,.178,fringe);
                    d.box(.48*s,.245,.784,.232,.22,.18,hair);
                }
                d.box(0,.494,.812,.266,.24,.32,skin);
                if(glad>.34)d.box(0,.178,.87,.354,.085,.112,0xffd198);
                d.push(0,1.23,0).lean(-.09-.16*glad).tip(-.19*glad);
                d.box(0,0,.19,2,.224,1.945,0x1e2846);
                d.box(0,.162,0,1.95,.26,1.68,0x5686b4);
                d.box(0,.369,-.12,1.847,.248,1.62,SEA);
                d.box(0,.571,-.22,1.42,.23,1.139,0x5686b4);
                d.box(0,.141,.881,.212,.179,.13,LIGHT);
                d.box(0,-.046,1.184,1.771,.067,.062,HONEY);
                d.pop();
            }
            case GIRL -> {
                d.push(0,1.29,0).lean(.1+.1*sin(t*.13));
                d.box(0,.053,0,2.11,.181,1.82,r.lapel);
                d.box(0,.172,0,1.91,.221,1.553,r.coat);
                d.box(-.114,.37,-.083,1.523,.303,1.25,0xff5143);
                d.box(-.287,.52,-.105,1.042,.17,1.05,r.coat);
                d.box(0,.101,.918,.245,.19,.066,HONEY);
                d.box(-1.12,.17,.43,.24,.24,.33,GOLD);
                d.box(-1.248,.344,.43,.21,.29,.24,HONEY);
                d.box(-1.373,.521,.43,.16,.22,.18,LIGHT);
                d.pop();
                d.box(-.417,-.31,-.64,.61,1.24,.48,hair);
                d.box(-.417,-.84,-.64,.64,.186,.5,HONEY);
            }
            case SISTER -> {
                d.box(0,1.324,0,1.919,.213,1.6,r.coat);
                d.box(-.25,1.758,-.22,.921,.723,.88,hair);
                d.box(-.25,1.55,-.22,1,.16,.945,HONEY);
                d.box(-.25,1.868,-.1,1.792,.104,.13,LIGHT);
                for(int s:BOTH){
                    d.box(s*.796,.124,-.474,.392,1.94,.53,hair);
                    d.box(s*.796,-.664,-.474,.412,.17,.552,r.coat);
                    d.box(s*.854,.273,.35,.144,.27,.14,HONEY);
                }
                d.box(.64,1.297,.865,.333,.318,.133,HONEY);
                d.box(.64,1.297,.967,.168,.165,.073,LIGHT);
            }
            case BOY -> {
                d.box(-.52,1.551,0,.756,.391,1.289,hair);
                d.box(0,1.508,-.097,.714,.574,1.218,hair);
                d.box(-.168,1.264,.772,.48,.244,.102,fringe);
                d.box(.681,1.51,0,.487,.286,.925,hair);
                d.box(.881,.936,.283,.237,.393,.673,0xa84933);
                d.box(0,.025,.186,1.472,.215,1.32,0xff9744);
            }
        }
        string(d,-.45,1.37,-.07,-.38);
        string(d,.45,1.38,-.07,.38);
        d.pop();
    }

    private static void body(FairPaint d,Role r,double walk){
        for(int s:BOTH){
            d.push(s*.271,1.295,0).lean(s*(.09+walk*.305)).tip(s*.26*walk);
            d.box(0,-.337,0,.428,.784,.558,r.lapel);
            d.push(0,-.61,0).tip(.4*abs(walk));
            d.box(0,-.164,0,.404,.506,.457,r.child()?0xd29367:0x392130);
            d.box(0,-.217,0,.491,.165,.53,HONEY);
            d.box(0,-.444,.1,.506,.411,.78,0x4c2530);
            d.box(.075*s,-.579,.137,.653,.162,.802,COAL);
            d.box(.241*s,-.441,.221,.251,.164,.492,0x683533);
            d.pop();d.pop();
        }
        d.box(0,1.921,0,1.063,1.357,.741,r.coat);
        d.box(0,1.441,0,1.259,.495,.86,r.coat);
        d.box(0,1.231,0,1.382,.254,.93,r.lapel);
        d.box(0,1.25,0,1.414,.092,.951,HONEY);
        d.box(0,2.501,0,1.224,.208,.821,r.lapel);
        d.box(0,2.363,.393,.462,.28,.082,MILK);
        d.box(0,2.221,.4,.218,.19,.09,MILK);
        d.box(0,1.798,0,1.208,.242,.816,COAL);
        d.box(-.058,1.801,.415,.34,.253,.106,HONEY);
        d.box(-.058,1.801,.471,.181,.133,.056,GOLD);
        for(int s:BOTH){
            d.box(s*.384,2.289,.409,.155,.388,.093,r.lapel);
            d.box(s*.205,2.006,.402,.106,.099,.101,LIGHT);
        }
    }

    private static Vector3f point(double x,double y,double z){return new Vector3f((float)x,(float)y,(float)z);}
    private static void sleeve(FairPaint d,Vector3f a,Vector3f b,int cloth,int band,double w){
        var v=new Vector3f(b).sub(a);
        double length=v.length();
        d.push(a.x,a.y,a.z).yaw(atan2(-v.z,v.x)).lean(atan2(hypot(v.x,v.z),-v.y));
        d.box(0,-length*.5,0,w,length+.166,w,cloth);
        d.box(0,-length*.824,0,w+.044,.127,w+.044,band);
        d.pop();
    }

    private static void arm(FairPaint d,Role r,int s,Vector3f wrist){
        var shoulder=point(s*.57,2.41,0);
        Vector3f axis=new Vector3f(wrist).sub(shoulder);
        double half=axis.length()*.5;
        axis.normalize();
        var elbow=point(s*.6,-1,-.65);
        elbow.fma(-axis.dot(elbow),axis).normalize((float)sqrt(max(.003,.845*.845-half*half)))
            .add(new Vector3f(shoulder).lerp(wrist,.5F));
        sleeve(d,shoulder,elbow,r.coat,r.lapel,.47);
        sleeve(d,elbow,wrist,r.lapel,HONEY,.386);
        d.box(wrist.x,wrist.y,wrist.z,.39,.42,.415,r.skin);
        d.box(wrist.x-.165*s,wrist.y+.064,wrist.z+.13,.168,.19,.205,brighten(r.skin,66));
        string(d,wrist.x,wrist.y+.126,wrist.z,-s*.437);
    }

    private static void signal(FairPaint d,double t,double lift){
        int glow=lift>.96?0xfff9c4:0xe57524;
        d.box(0,-.386,0,.064,.562,.073,COAL);
        d.box(0,-.735,0,.684,.143,.684,GOLD);
        d.box(0,-.636,0,.427,.147,.431,HONEY);
        d.box(0,-.453,0,.208,.239,.216,LIGHT);
        d.box(0,-1.08,0,.663,.58,.663,glow);
        d.box(0,-1.08,0,.465,.625,.712,brighten(glow,76));
        for(int s:BOTH){
            d.box(.325*s,-1.1,.301,.074,.63,.089,HONEY);
            d.box(.325*s,-1.1,-.301,.074,.63,.089,GOLD);
        }
        d.box(0,-1.46,0,.785,.147,.757,GOLD);
        d.box(0,-1.587,0,.431,.132,.431,HONEY);
        if(lift>.95){
            for(int i=0;i<8;i++){
                d.push(0,-1.07,.013).lean(i*PI*.25);
                double flash=.5+.5*sin(t*.24+i*.51);
                d.box(0,.713+flash*.11,0,.078,.154+.221*flash,.079,LIGHT);
                d.pop();
            }
        }
    }

    static void keeper(FairPaint d,boolean boat,double t,double glad,double lift,double bow){
        var r=boat?Role.GIRL:Role.SISTER;
        double walk=sin(t*.264)*span(t,58,84,155,170);
        body(d,r,walk);
        d.push(0,1.86,0).tip(bow*.54).lean(-.063*sin(t*.1));
        d.push(0,-1.86,0);
        face(d,r,t,glad,bow,.18+lift*.281-glad*.65);
        double wave=.43*sin(t*.27)*glad;
        arm(d,r,-1,point(-.92-.819*glad,1.256+1.467*glad+wave,.335+.39*glad));
        var wrist=point(1.541+.11*lift,1.42+2.231*lift+.062*sin(t*.27),.329);
        arm(d,r,1,wrist);
        d.push(wrist.x,wrist.y,wrist.z).lean(.114*sin(t*.149)+.167*walk).scale(.84);
        signal(d,t,lift);
        d.pop();d.pop();d.pop();
    }

    static void ferryman(FairPaint d,double t,double glad,double bow){
        var r=Role.SAILOR;
        body(d,r,0);
        double pull=sin(t*.097);
        double arc=-.463+.481*pull-glad*.211;
        face(d,r,t+87,glad,bow,-.33+.27*glad);
        var base=point(-.117+.27*pull,2.05+.39*cos(t*.097),.791);
        for(int s:BOTH){
            var hand=new Vector3f(s*.757F,0,0).rotateZ((float)arc).add(base);
            arm(d,r,s,hand);
        }
        d.push(base.x,base.y,base.z).lean(arc);
        d.box(.855,0,0,4.444,.182,.164,0x9f4c25);
        d.box(.855,.045,.077,4.52,.099,.075,0xffcb70);
        d.box(-1.327,0,0,.23,.308,.291,0xf9b95c);
        d.box(3.24,0,0,1.386,.497,.178,0xc97432);
        d.box(3.701,0,0,.642,.68,.193,HONEY);
        d.box(3.442,.077,.094,.858,.122,.044,0xffde8b);
        d.box(2.722,0,0,.214,.521,.213,GOLD);
        d.pop();
    }

    static void brother(FairPaint d,double t,double glad,double bow){
        var r=Role.BOY;
        body(d,r,sin(.314*t)*.8);
        face(d,r,t+51,glad,bow,-.32+.125*sin(t*.11));
        arm(d,r,1,point(1.172+.256*sin(t*.17),2.282+.92*cos(t*.114),.412));
        var hand=point(-1.44,1.654+1.878*glad+.258*sin(t*.148),.51);
        arm(d,r,-1,hand);
        d.push(hand.x,hand.y,hand.z+.063).lean(.216*sin(.139*t)-.41);
        for(int s:BOTH){
            d.box(.241*s,.478,0,.122,.531,.172,HONEY);
            d.box(0,.478+.231*s,0,.427,.131,.171,LIGHT);
        }
        d.box(0,-.283,0,.152,1.204,.173,HONEY);
        d.box(0,-.92,0,.51,.175,.173,GOLD);
        d.box(.145,-.61,0,.336,.162,.153,LIGHT);
        d.pop();
    }
}
