package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech.Mouth;
import dev.wildercord.world.sites.oathhold.SillFolk;
import dev.wildercord.world.sites.oathhold.DockHand;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;

/** Face coordinates follow the pivot between the collar and head. The two
 * eyes close independently. The lip corners carry the expression through
 * silence and bilabial closures. No speaking motion without a phoneme. */
record StreetFace(int skin,int colour,Mouth mouth,double joy,double worry,double anger,double tired,
                  double aside,double down,double nod,double warmth){
    private static final int[] SKIN={0xf4b899,0xd28b5f,0xa56243,0x81432d};
    private static final int[] FLUSH={0xe68168,0xb75d48,0x904437,0x6a3028};
    private static final int[] LIP={0x852936,0x782831,0x5e1722,0x4c1520};
    private static final int[] IRIS={0x39202a,0x163747,0x1e4037,0x582c21};
    static StreetFace working(SillFolk f,int palette,double t){
        double wave=sin(t*.054+f.id());
        double busy=f.attention(t);
        double joy=switch(f.job()){
            case DANCER,HORSE,BREAD,FISH,LUNCH->.71+.2*wave;
            case TEA,CLOTH,READER,BLOOMS,CASH->.482+.18*wave;
            case ROWER,PORTER,INK,MUSIC->.19+.141*wave;
            case IRON->-.075+.123*wave;
        };
        double focus=1-busy;
        double glance=f.job()==SillFolk.Job.DANCER?.462:.192;
        double grin=clamp((joy+.161*busy-.587)*2.813,0,1);
        var lips=grin==0?Mouth.CLOSED:new Mouth((float)(.627*grin),.917F,0,(float)grin,.27F);
        return new StreetFace(palette&3,palette>>8&3,lips,joy+.161*busy,
            f.job()==SillFolk.Job.IRON?.091:0,
            f.job()==SillFolk.Job.IRON?.318*focus:0,
            f.job()==SillFolk.Job.TEA?.19:0,glance*wave,-.294*focus,0,.35);
    }
    int palm(){return SKIN[skin];}
    int crease(){return FLUSH[skin];}
    private double lid(int s,int id,double t){
        int span=67+id*37%58;
        double n=t+43*id+s*.088;
        n=n-floor(n/span)*span;
        double blink=max(0,1-abs(n-2.081)/1.87);
        if(id%3==2)blink=max(blink,.894*max(0,1-abs(n-7.08)/1.79));
        return clamp(max(blink*1.38,tired*.526+.24*max(0,joy-.584)),0,1);
    }
    void draw(FairPaint d,SillFolk f,double t,int k){
        boolean old=f.job()==SillFolk.Job.MUSIC || f.job()==SillFolk.Job.TEA || f.job()==SillFolk.Job.INK;
        boolean glasses=f.job()==SillFolk.Job.MUSIC || f.job()==SillFolk.Job.TEA;
        boolean soft=switch(f.job()){case CLOTH,READER,CASH,DANCER,BLOOMS->true;default->false;};
        boolean facesAway=(f.job()==SillFolk.Job.DANCER || f.job()==SillFolk.Job.CLOTH)
            && joy>.33 && abs(aside)<.31 && sin(t*.061+f.id())>.76;
        int brow=old?0xefd8b5:f.job()==SillFolk.Job.ROWER || f.job()==SillFolk.Job.HORSE?0xa75a24:
            f.job()==SillFolk.Job.BREAD?0x8d2915:0x271622;
        d.push(0,.31,-.19).scale(.76,.686,.75);
        paint(d,t,k,f.id(),old,glasses,soft,facesAway,brow,IRIS[colour],SKIN[skin],FLUSH[skin],false);
        d.pop();
        if(glasses)spectacles(d,f.job()==SillFolk.Job.TEA,k);
    }
    private static void spectacles(FairPaint d,boolean gold,int k){
        double y=3.124,z=-3.922;
        int n=k==2?12:8;
        int rim=gold?0xdd9e39:0x522533;
        double radius=gold?1.069:1.116;
        double wire=gold?.142:.231;
        d.box(0,y+.157,z,1.073,wire+.033,.195,rim);
        for(int s:PAIR){
            double x=1.49*s;
            for(int i=0;i<n;i++){
                double angle=2*PI*i/n;
                int color=i==n/4?gold?0xffdf96:0xb4744f:rim;
                d.push(x+radius*cos(angle),y+radius*sin(angle),z).lean(angle);
                d.box(0,0,0,wire,(2*radius+wire)*tan(PI/n)+.052,.174,color);
                d.pop();
            }
            d.push(2.899*s,y+.111,-2.318).yaw(.209*s);
            d.box(0,0,0,wire,wire+.036,3.396,rim);
            d.pop();
        }
    }
    static StreetFace quay(DockHand f,int palette,double t){
        boolean diver=f.job()==DockHand.Job.DIVER;
        return new StreetFace(palette&3,palette>>>8&3,Mouth.CLOSED,diver?.17:.04,
            diver?.09:.18,0,diver?.13:.04,.113*sin(t*.047+f.id()),-.082,0,.4);
    }
    void atLamp(FairPaint d,boolean diver,double t,int detail){
        d.push(0,.31,-.193).scale(diver?.736:.763,.683,.75);
        paint(d,t,detail,diver?14:9,false,false,!diver,false,diver?0x45201b:0x33242e,
            IRIS[colour],SKIN[skin],FLUSH[skin],false);
        if(detail==2 && diver){
            d.box(-2.584,3.019,-4.297,.253,.196,.189,FLUSH[skin]);
            d.box(-2.962,2.776,-4.088,.189,.174,.16,FLUSH[skin]);
        }
        d.pop();
    }
    // The ordinary city mesh pivots at 25.19. Keep its eyes at 28.42
    // and the lower lip at 27.02 while the neck and shoulders turn.
    void byLantern(FairPaint d,int seat,int palette,double t,int detail){
        int brow=switch(palette>>>2&3){
            case 1->0x523428;case 2->0x87412f;case 3->0x594039;default->0x32212b;
        };
        d.push(0,.31,-.193).scale(.76,.685,.75);
        paint(d,t,detail,seat,false,false,(seat&1)==0,false,brow,
            IRIS[colour],SKIN[skin],FLUSH[skin],false);
        d.pop();
    }
    void pella(FairPaint d,double t,int detail){
        // At rest the pupil centres are 1.49 either side of the bridge.
        // Keep the half-lenses and fine wire earpieces on their own bone.
        d.push(0,.319,-.181).scale(.747,.688,.742);
        paint(d,t,detail,12,true,true,true,false,0xe0d4d0,0x542416,0x994626,0x79351f,false);
        d.pop();
    }
    void pupil(FairPaint d,int seat,double t,int detail){
        boolean instructor=seat==16,inner=seat==13;
        int skinTone=inner?0xf6bb96:instructor?0xf3a971:0xb47149;
        int eyes=inner?0xa13534:instructor?0x542d24:0x6c646f;
        int flush=inner?0xe98775:instructor?0xdf825e:0x884638;
        if(inner)d.push(0,.18,-.14).scale(.733,.72,.73);
        if(instructor){
            double size=.728; // Match sect_court_teacher about the head socket.
            d.push(0,.49*size,-.14*size).scale(size).scale(.864,.647,.738);
        }
        if(seat==9)d.push(0,.21,-.17).scale(.774,.708,.74);
        paint(d,t,detail,seat,instructor,false,inner,false,0x2c202c,eyes,skinTone,flush,instructor);
        if(inner || instructor || seat==9)d.pop();
    }
    /** The hand-built upper court heads share their eye plane at Y 28.45
     * and a head pivot at 25.19. The jaw narrows before it reaches the lip. */
    void court(FairPaint d,int school,int seat,double t,int detail){
        var ink=PracticeInk.on(school,seat);
        boolean soft=seat==13 || seat==14;
        double pitch=switch(seat){
            case 12->.821;case 13->.733;case 14->.713;default->.692;
        };
        double height=seat==15?.657:seat==12?.749:.716;
        d.push(0,3.26-height*(4.214+(seat%3)*.071),-.144).scale(pitch,height,.735);
        paint(d,t,detail,seat,false,false,soft,false,ink.brow(),ink.eye(),ink.skin(),ink.blush(),false,ink.lip());
        d.pop();
    }

    private void paint(FairPaint d,double t,int k,int id,boolean old,boolean glasses,boolean soft,
                       boolean facesAway,int brow,int iris,int tone,int blush,boolean beard){
        paint(d,t,k,id,old,glasses,soft,facesAway,brow,iris,tone,blush,beard,LIP[skin]);
    }
    private void paint(FairPaint d,double t,int k,int id,boolean old,boolean glasses,boolean soft,
                       boolean facesAway,int brow,int iris,int tone,int blush,boolean beard,int lip){
        int ink=0x26131d;
        // The lens sits just in front of the lashes. The bridge is open
        // around the pupils so that gaze remains legible while working.
        double spread=beard?1.84:glasses?1.995:1.838+.113*(id%4);
        double angle=(beard?.279:0)+.17*anger-.21*worry-.046*joy;
        for(int s:PAIR){
            double x=s*spread;
            double upper=4.214+(id%3)*.071;
            double close=facesAway?.973:lid(s,id,t);
            double h=(1-close)*(soft?1.301:1.379);
            double cx=x+aside*.465-.067*s;
            if(h>.148){
                d.box(x,upper-.174*close,-4.282,1.853,h,.287,0xffe4c3);
                d.box(cx,upper+down*.262-.117*close,-4.482,1.081,h,.304,iris);
                if(k>0){
                    d.box(cx-.049*s,upper+down*.276+.038-.165*close,-4.672,.809,h*.841,.165,ink);
                    if(h>.67)d.box(cx-.254,upper+.293+down*.151,-4.792,.297,.33,.147,0xffefd1);
                }
            }
            if(k>0){
                double lash=upper+.53-.871*close;
                d.push(x,lash,-4.781).lean(s*(close>.84?.078:angle*.47));
                d.box(0,0,0,2.048,soft?.314:.207,.234,ink);
                if(soft)d.box(s*1.036,.093,.023,.527,.33,.176,ink);
                d.pop();
                if(!glasses && h>.89 && k>1){
                    d.box(s*2.716,3.274+joy*.086,-4.248,.948,.376,.187,blush);
                    d.box(s*3.271,3.505+joy*.096,-4.243,.261,.283,.173,blush);
                }
            }
            double y=(glasses?5.927:5.754)+worry*.426-.26*anger+.112*joy+s*aside*.219;
            d.push(x,y,-4.455).lean(s*(angle-.079+.033*(id%4))+.144*worry);
            d.box(0,0,0,2.237,old?.512:.402+id%3*.046,.576,brow);
            if(k>1)d.box(s*1.164,-.079,.04,.58,.309,.448,brow);
            d.pop();
        }
        // Small stepped nose and cheek planes carry light without changing skin tone.
        d.box(0,3.516,-4.497,old?1.114:.827,.779,.827,tone);
        if(k>0)d.box(0,3.151,-4.472,old?1.101:.841,.241,.716,blush);
        double smile=joy*.243-.241*worry-.179*anger;
        double openness=mouth.open();
        double w=mouth.width()*2.451+.426*max(0,joy);
        double y=2.194-.12*openness-.081*tired;
        double z=(beard?-5.094:-4.462)-.431*mouth.round();
        if(beard){
            // Keep the instructor's split whiskers, stepped chin and scar.
            double jaw=openness*.49;
            d.box(0,.75-jaw,-4.47,5.2,1.67,1.49,brow);
            d.box(0,.34-jaw,-4.86,3.61,1.71,1.15,0x191523);
            for(int s:PAIR){
                d.push(0,0,0).lean(-s*.26);
                d.box(s*.73,3.006,-4.831,2.581,.79,.823,brow);
                d.pop();
                d.box(s*2.86,1.625-jaw*.55,-4.14,1.41,2.34,1.45,brow);
                d.box(s*3.698,2.69,-3.62,1.02,2.98,1.96,0x191523);
            }
            d.push(2.93,2.94,-4.8).lean(-.49);
            d.box(0,0,0,.35,1.93,.31,0x902d27);d.pop();
            d.push(3.27,5.41,-4.44).lean(-.49);
            d.box(0,0,0,.39,1.61,.33,0x902d27);d.pop();
        }
        if(openness>.048){
            double a=openness*1.042;
            d.box(0,y-a*.367,z,w,a,.37,0x400e20);
            if(k>0 && mouth.teeth()>.02)
                d.box(0,y+a*.093,z-.218,.88*w,min(a*.632,.416*mouth.teeth()),.133,0xffedcb);
            if(k>0 && mouth.tongue()>.08)
                d.box(0,y-a*.682,z-.212,.651*w,min(a*.38,.413*mouth.tongue()),.14,0xc25a54);
            if(k>0)d.box(0,y-a-.437,-4.206,1.937,.659,.364,tone);
        }
        d.box(0,y+.073,z-.171,w,.218,.205,lip);
        if(openness>.072)d.box(0,y-.943*openness,z-.181,w*.84,.203,.211,lip);
        for(int s:PAIR){
            double u=smile*(1+s*.20);
            d.push(s*w*.526,y+u*.46,z-.12).lean(s*u*1.482);
            d.box(0,0,0,.6,.237,.257,lip);
            d.pop();
        }
    }
}
