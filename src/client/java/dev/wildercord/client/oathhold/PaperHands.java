package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.FeatherFolk;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A different centre of balance for each load. The counterweights
 * are books, instruments or the other arm. The head stays free to
 * find a speaker even when both hands are full. */
final class PaperHands {
    private PaperHands(){}
    private static final int BRASS=0xeab645,INDIGO=0x1c3160,LEATHER=0x622637,BLACK=0x291629,
        MILK=0xffedce,TEAL=0x007b6c,PLUM=0x6c3466;
    private static final int[] CLOTH={
        0x057956,0x922651,0x065665,0x3d3387,0x771935,0xef6447,0x90502f,0x448895,
        0x863b89,0xbd6721,0x963947,0x586137,0x164562,0x52819a,0x414575,0x623454
    };
    static double bow(FeatherFolk f,double t,double work){
        double v=f.action(t),beat=f.local(t)*2*PI;
        return work*(switch(f.part()){
            case PORTER->-.117+.057*cos(t*.232);
            case LISTENER->-.027-.117*v;
            case DEALER->.11+.192*v;
            case RULES->.025+.115*v;
            case INK->.151+.291*v;
            case VEIL->.167-.117*v;
            case ROAD->.192+.051*cos(beat*3);
            case HILL->.122-.12*v;
            case CHIME->.234*v;
            case SONG->.037+.063*v;
            case TEA->.106+.197*v;
            case LIGHT->.112-.236*v;
            case TUNE->.194-.147*v;
            case PALM->.283-.192*v;
            case HORIZON->.173+.086*cos(beat*4);
            case CHOIR->.241-.177*v;
        }-.109*f.hear(t));
    }
    static Quaternionf spine(LampHands h,FeatherFolk f){
        double t=h.t(),b=f.action(t);
        double roll=f.part()==FeatherFolk.Part.PORTER?.119*sin(t*.221):.027*h.breath();
        double twist=switch(f.part()){
            case PORTER->.108*cos(t*.195);
            case LISTENER->-.273*b;
            case INK->.139-.344*b;
            case TEA->.277-.464*b;
            case VEIL->.281*b;
            case TUNE->-.097-.1*sin(.076*t);
            default->.121*cos(f.local(t)*2*PI)+.182*f.hear(t);
        };
        return new Quaternionf().rotationYXZ((float)(twist*h.work()),(float)(-.045-.741*h.bow()),(float)roll);
    }
    static double gaze(LampHands h,FeatherFolk f){
        double t=h.t();
        return .313*f.hear(t)+.116*f.call(t)+switch(f.part()){
            case PORTER->.173+.091*sin(.173*t);
            case DEALER,LISTENER->.176+.257*f.action(t);
            case PALM,CHOIR,HORIZON->-.303+.113*f.action(t);
            case INK,ROAD,TEA->-.201+.048*h.breath();
            case CHIME,LIGHT->-.122+.363*f.action(t);
            default->-.069+h.breath()*.117;
        };
    }
    static Vector3f hand(LampHands h,FeatherFolk f,int s){
        double t=h.t(),v=f.action(t),call=f.call(t),u=f.local(t)*PI*2;
        double x=s*4.84,y=16.03+h.lift()+.137*h.breath(),z=-5.927;
        switch(f.part()){
            case DEALER->{x=s*(4.49-.829*v);y+=1.407+v*2.487;z-=1.473;}
            case LISTENER->{
                if(s<0){x=-6.086;y+=2.519+5.677*v;z+=2.216*v;}
                else{x=3.447;y+=1.927+call;z-=1.345;}
            }
            case PORTER->{x=4.472*s+.493*sin(t*.221);y+=.296+s*.347*sin(t*.221);z-=.548;}
            case RULES->{
                if(s>0){y+=2.614+.991*v+2.184*cos(12*u)*v;z-=1.523;}
                else{x+=1.8;y+=1.764+.826*call;}
            }
            case INK->{
                x=s<0?-3.528:1.138+.346*sin(3*u);
                y+=s>0?4.768-v*3.464:.786;z-=s>0?1.534:.985;
            }
            case VEIL->{x=(3.092+2.515*v)*s;y+=2.332+s*(1.751-v*2.113);z-=1.26;}
            case ROAD->{x=s*(3.932+v);y+=1.919+s*.612*sin(2*u);z-=.921;}
            case HILL->{x=s<0?-4.098:4.019-5.983*v;y+=s<0?.449:2.178+v*1.966;z-=1.052;}
            case SONG->{x+=s*(-2.746+1.21*v);y+=s<0?4.484:.992+2.673*v;z-=1.396;}
            case CHIME->{x=s<0?-3.211:4.979-4.486*v;y+=s<0?1.926:1.145+1.535*v;z-=.762;}
            case PALM,HORIZON,CHOIR->{
                double sway=.348*sin(2*u);
                x=s*4.283+sway;
                y+=1.524+v*1.948+s*sway;z-=1.376;
            }
            case TEA->{x=4.361*s;y+=1.496-.815*v;z-=1.31+.866*v;}
            case LIGHT->{x=s*(3.077+v);y+=s<0?1.947:v*4.83+2.527;z-=1.263;}
            case TUNE->{x=s*3.047;y+=1.238+v*2.922+s*1.157;z-=1.066;}
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static void draw(FairPaint d,LampHands h,FeatherFolk f,Vector3f a,Vector3f b,int k){
        int coat=CLOTH[f.id()-1];
        double t=h.t(),v=f.action(t);
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        d.box(0,.848,0,10.195,1.732,7.197,coat);
        d.box(0,.195,0,10.373,.336,7.274,BRASS);
        if(f.seated() || f.id()==3 || f.id()==6 || f.id()==14){
            // Overlapping shawl and long pin.
            for(int s:new int[]{-1,1}){
                beam(d,coat,2.212,1.118,s*4.621,9.962,-3.516,s*1.308,3.733,-3.671);
                d.box(s*5.298,10.067,0,3.787,1.54,6.717,coat);
            }
            d.box(1.433,6.01,-4.113,1.192,1.357,.743,GOLD);
        }else{
            d.box(0,5.68,-3.526,8.643,8.211,.908,coat);
            for(int j=0;j<4;j++)d.box(-1.843,4.418+j*1.364,-4.084,.621,.574,.301,GOLD);
            beam(d,MILK,.511,.623,-3.717,10.026,-4.103,4.021,7.23,-4.128);
            if(f.id()%2==1)d.box(0,-1.218,-3.572,7.961,4.233,.831,coat);
        }
        d.pop();
        var top=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(top.x,11.4+h.lift()+top.y,top.z).rotate(h.gaze());
        face(d,f,coat,k);
        d.pop();
        if(h.work()<=.001)return;
        var mid=a.lerp(b,.5F,new Vector3f());
        switch(f.part()){
            case PALM,HORIZON,CHOIR,DEALER->{
                d.push(mid.x,mid.y,mid.z).yaw(PI).lean(atan2(a.y-b.y,b.x-a.x)).tip(-.546+.139*v).scale(11.026);
                int mark=h.settlement();
                int ink=mark==0?coat:f.id()==1?(mark==1?INDIGO:TEAL):
                    f.row()==0?0xc34d3b:f.row()==1?0x017a9b:0x752183;
                FairBindings.book(d,ink,t+f.id()*35,k);
                if(mark!=0){
                    // Long sewn marker. It falls over the fore edge even
                    // at the lower levels of detail.
                    d.push(.245,.062,.36).lean(-.174);
                    d.box(0,0,0,.097,.194,.035,BRASS);
                    d.box(0,-.153,0,.093,.214,.033,ink);
                    d.push(0,-.251,0).lean(PI/4);
                    d.box(0,0,0,.128,.128,.051,BRASS);
                    d.box(0,0,.031,.073,.073,.018,ink);
                    d.pop();d.pop();
                }
                d.pop();
            }
            case PORTER->{
                d.push(mid.x,mid.y-.107,mid.z-.484).lean(atan2(b.y-a.y,b.x-a.x)).scale(11.4);
                FairBindings.pile(d,3,7,k,.23);
                d.pop();
            }
            case LISTENER->{
                d.push(b.x,b.y,b.z).tip(-.561).lean(-.437).scale(8.794);
                FairBindings.volume(d,PLUM,k);d.pop();
                rod(d,LEATHER,.362,a.x,a.y,a.z,a.x-1.22,a.y+2.32,a.z-.54);
            }
            case RULES,CHIME->{
                var q=f.id()==4?b:a;
                d.push(q.x,q.y,q.z).lean(f.id()==4?.773*v*cos(.223*t):.09);
                rod(d,BLACK,.463,0,-.859,0,0,.825,0);
                turn(d,10,BRASS,-3.111,1.494,-2.734,1.562,-2.011,1.011,-1.302,.911,-.665,.124);
                oval(d,LEATHER,0,-3.12,0,.591,.521,.527,7);
                d.pop();
                if(f.id()==10)rod(d,GOLD,.422,b.x,b.y-1,b.z,b.x-1.962,b.y-2,b.z);
            }
            case INK,HILL->{
                d.push(a.x+1.08,a.y,a.z-.53).scale(9.21);FairBindings.volume(d,INDIGO,k);d.pop();
                rod(d,LEATHER,.789,b.x,b.y+1.686,b.z,b.x,b.y-.902,b.z);
                d.box(b.x,b.y-1.102,b.z,1.938,.546,1.931,GOLD);
            }
            case VEIL,ROAD->{
                d.push(mid.x,mid.y,mid.z).lean(atan2(b.y-a.y,b.x-a.x)).tip(.34);
                double r=mid.distance(b);
                d.box(0,.351,0,2*r,4.038,.224,f.id()==6?coat:MILK);
                for(int s:new int[]{-1,1})d.box(s*r,.336,0,.67,4.897,.667,GOLD);
                for(int j=-1;j<=1;j++)d.box(j*r*.508,.341,-.184,1.072,.426,.167,f.id()==6?CANDLE:TEAL);
                d.pop();
            }
            case SONG,TUNE->{
                for(int i=0;i<6;i++){
                    double dy=3.382+.845*i;
                    d.box(mid.x-2.263+.906*i,mid.y+.416*i,mid.z,.819,dy,.817,i%2==0?BRASS:LEATHER);
                }
                d.box(mid.x,mid.y,mid.z,6.89,.481,1.19,TEAL);
            }
            case TEA->{
                d.push(mid.x,mid.y,mid.z);
                d.box(0,0,0,10.221,.455,6.723,LEATHER);
                for(int s:new int[]{-1,1}){
                    d.push(s*2.41,.132,0);
                    turn(d,8,s<0?INDIGO:coat,0,.948,1.866,1.62,1.98,1.57);
                    rim(d,1.95,1.579,.21,.082,GOLD,9);
                    turn(d,8,OXIDE,1.94,1.532,1.947,0);d.pop();
                }
                d.pop();
            }
            case LIGHT->{
                d.push(b.x,b.y+1.425,b.z).scale(8.791);
                FairBindings.lamp(d,0,0,0,.115*sin(.098*t),k);d.pop();
                d.box(a.x,a.y,a.z,2.284,2.817,.714,TEAL);
            }
        }
    }
    private static void face(FairPaint d,FeatherFolk f,int coat,int k){
        int id=f.id();
        if(id==1 || id==4 || id==7 || id==13){
            d.push(0,7.864,0).lean(id==1?.171:id==7?-.209:.081);
            turn(d,11,coat,-.482,5.989,.18,6.043,1.612,5.293,2.141,3.065,2.219,0);
            rim(d,-.44,5.925,.389,.149,GOLD,12);
            d.box(0,-.341,-5.831,1.281,1.237,.463,CANDLE);
            if(id==7 || id==13)d.box(0,-.409,-5.198,7.752,.473,4.147,BLACK);
            d.pop();
        }else if(id==2 || id==5 || id==6 || id==11 || id==12){
            boolean grey=id==2;
            int hair=grey?0xe6dbcd:id==11?LEATHER:BLACK;
            oval(d,hair,(id%3-1)*1.931,8.558,3.397,2.867,2.613,2.349,8);
            d.box(0,7.646,0,9.878,1.338,9.392,coat);
            for(int j=0;j<(k==0?1:3);j++)d.box(-4.494+j*.683,8.017+j*.491,-4.397,
                .965,.973,.652,j==1?CANDLE:BRASS);
            if(grey){
                for(int s:new int[]{-1,1}){
                    d.box(s*4.475,5.346,1.199,1.174,4.317,5.807,hair);
                    d.box(s*4.918,3.362,-1.289,.65,1.224,.413,GOLD);
                }
            }
        }else{
            int s=id%2==1?1:-1;
            d.push(4.473*s,6.703,id%3==0?-3.32:1.857).lean(-.412*s);
            d.box(0,0,0,1.731,1.96,1.718,coat);
            if(k>0)for(int i=0;i<(id==9?3:1);i++)
                plume(d,i==0?GOLD:coat,CANDLE,0,0,0,i*1.054,3.816+i,1.221,1.661,.173,true);
            d.pop();
        }
        if(id==1 || id==5 || id==8 || id==11 || id==13 || id==16){
            double y=id==11?3.251:4.176;
            for(int s:new int[]{-1,1}){
                d.push(s*2.158,y,-4.334).tip(-PI/2);
                rim(d,0,1.628,.359,.239,id==16?BRASS:BLACK,10);
                d.pop();
                d.box(4.071*s,y,.34,.296,.297,8.902,BLACK);
            }
            d.box(0,y+.029,-4.407,1.453,.296,.366,BRASS);
        }
    }
}
