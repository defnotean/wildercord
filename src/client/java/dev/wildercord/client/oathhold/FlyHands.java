package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.RiverHand;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.world.sites.oathhold.FlyTurn.*;
import static java.lang.Math.*;

/** The travelling end of the line belongs to the tier. The baker holds
 * the reel or the tray. Match one point in the world, independently
 * of either person's height. Nobody else renders a duplicate fly. */
final class FlyHands {
    private FlyHands(){}
    private static final int MILK=0xffefd5,GOLD=0xf3b65c,INK=0x243557,CUP=0xe9e3e4;
    private static final int COPPER=0xbc522e,TEAL=0x27a79f,SEA=0x3990b7,GLINT=0x88f2eb;
    private static final int[] SIDES={-1,1};
    private static final int[] FLAG={0x81d9b2,0xdf609a,0xff8526,0xbacbff};

    static boolean live(LampHands h){
        return !h.portrait() && h.f() instanceof RiverHand && motion(h.settlement())!=0;
    }
    private static boolean saskia(RiverHand f){return f.bend()==2 && f.station()==1;}
    private static boolean working(int p){return motion(p)==TIE || motion(p)==POUR || motion(p)==FEEL;}
    static double bow(RiverHand f,int p){
        double k=weight(p);
        return switch(motion(p)){
            case TIE,POUR,FEEL->bring(p)*(saskia(f)?.057:.108)+dip(p)*.04;
            case LISTEN->k*(.039+.049*cos(.144*age(p)+f.id()));
            case SAY->-.064*k;
            case OBSERVE->.097*k;
            default->.023*k;
        };
    }
    static Quaternionf spine(LampHands h,RiverHand f){
        int p=h.settlement();
        double k=working(p)?bring(p):0;
        double turn=(f.bend()-1.4)*.053+sin(h.t()*.068+f.id())*.028;
        double lean=saskia(f)?.052:f.station()==2?-.035:.017;
        var body=new Quaternionf().rotationYXZ((float)(turn*(1-k)),
            (float)(-.073-.288*h.bow()-.083*k),(float)(lean*(1-.52*k)));
        return h.acting()==null?body:h.acting().spine(body);
    }
    static double gaze(int p){
        return working(p)?-.337*bring(p):motion(p)==OBSERVE?-.217:motion(p)==LISTEN?.058:-.019;
    }
    static StreetFace face(LampHands h,int palette){
        var bank=(RiverHand)h.f();
        int p=h.settlement();
        double guard=saskia(bank)?style(p)==0?.426:.168:0;
        return new StreetFace(palette&3,palette>>>8&3,Speech.Mouth.CLOSED,
            (style(p)>0?.246:.126)+.113*sin(bank.id()),guard,0,.073,
            .086*sin(h.t()*.117+bank.id()),gaze(p)-.051,0,.49);
    }
    static Vector3f hand(LampHands h,RiverHand f,int side,boolean lead){
        int p=h.settlement();
        double k=working(p)?bring(p):0;
        double show=motion(p)==SAY?weight(p)*(h.acting()==null?.4:h.acting().cue()):0;
        double wrist=motion(p)==TIE?sin(age(p)*.383+f.bend())*dip(p):0;
        double lift=motion(p)==FEEL?k*(1-dip(p)):0;
        double check=saskia(f) && side==1?1:0;
        double see=motion(p)==OBSERVE?weight(p):0;
        double talk=show*(lead && check==0?1:.15);
        double height=HEIGHT*16/h.size();
        double x=side*((lead?4.362:3.98)+.51*talk+.79*see-1.136*check);
        double y=(lead?18.79:17.617)+h.lift()+.18*h.breath()+2.241*talk+check*1.87+see*(lead?4.11:-.84);
        double z=-(lead?6.309:5.765)-.46*talk+.623*check;
        boolean tray=motion(p)==POUR;
        if(working(p)){
            double to=tray?4.652:lead?3.71:4.4;
            double high=tray?height-.846:height+(lead?.486:-.382)+side*wrist*.66+1.74*lift;
            double deep=tray?-7.784:lead?-7.617:-6.673;
            if(saskia(f) && !tray && style(p)==1 && side==1){
                to=2.51;high-=1.11;deep=-4.161;
            }
            x+=(side*to-x)*k;y+=(high-y)*k;z+=(deep-z)*k;
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    /** Local endpoints meet exactly when both hands are extended.
     * A low pattern partly submerges in the tray. */
    static Vector3f eye(LampHands h,Vector3f near){
        int p=h.settlement();
        double k=bring(p),y=HEIGHT*16/h.size();
        if(motion(p)==FEEL)y+=2.31*(1-dip(p))-(style(p)==2?.255:0);
        return new Vector3f(near).add(0,.268F,-.834F)
            .lerp(new Vector3f(0,(float)y,(float)(-REACH*16/h.size())),(float)k);
    }

    static void pin(FairPaint d,LampHands h,RiverHand f,Vector3f wrist,int lod){
        d.push(wrist.x,wrist.y+.686,wrist.z+.66).lean(.21).scale(.59);
        sample(d,f.bend(),style(h.settlement()),lod);
        d.pop();
    }
    private static void sample(FairPaint d,int bend,int pattern,int lod){
        boolean high=pattern==1;
        int body=high?FLAG[bend]:INK;
        d.box(0,0,0,1.39,.639,.552,body);
        d.box(.765,.113,0,.53,.51,.593,GOLD);
        if(lod>0)d.box(.857,.151,-.305,.184,.219,.13,INK);
        if(bend==0){
            d.push(-.376,.337,0).lean(high?.476:-.087);
            d.box(0,high?.47:.09,0,.682,high?1.504:.474,.31,high?MILK:COPPER);
            if(high)d.box(0,1.072,0,.481,.207,.353,TEAL);
            d.pop();
        }else if(bend==1){
            for(int s:SIDES){
                d.push(-.284,.136,0).lean(.37*s);
                d.box(0,high?.72:.45,0,.264,high?1.429:.862,.252,MILK);
                d.pop();
            }
            d.box(-.284,high?1.439:.875,0,high?1.31:.911,.237,.261,MILK);
            d.box(-.49,-.312,0,.654,.341,.623,high?GOLD:0xdd333d);
        }else if(bend==2){
            for(int s:SIDES){
                d.line(.156,.15,0,-1.627,high?.931:.446,.501*s,.238,FLAG[2]);
                if(lod>0)d.line(-1.627,high?.931:.446,.501*s,-2.014,high?.756:.253,.732*s,.136,MILK);
            }
            if(!high)d.box(-.016,-.332,0,.933,.227,.681,0xbf7653);
        }else{
            d.push(-.257,.583,0).lean(.785);
            d.box(0,0,0,1.051,1.051,.249,high?0xd4e8ff:0x665979);
            if(lod>0)d.box(.232,.145,-.179,.252,.628,.181,high?MILK:INK);
            d.pop();
        }
        if(lod==2)for(int i=0;i<3;i++)
            d.box(.074-i*.248,.028,0,.092,.706,.625,i==1?GOLD:COPPER);
    }
    private static void tray(FairPaint d,LampHands h,Vector3f near,Vector3f far,int accent,boolean water,int lod){
        var centre=eye(h,new Vector3f(near).lerp(far,.5F));
        double x=centre.x,y=centre.y-(water?.21:.144),z=centre.z+1.458;
        for(var palm:new Vector3f[]{near,far}){
            int s=palm.x<0?-1:1;
            d.line(palm.x,palm.y,palm.z-.38,x+s*4.095,y-.55,z+.69,.631,COPPER);
        }
        d.push(x,y,z);
        d.box(0,-.794,0,8.62,.68,4.594,water?CUP:0xb96937);
        for(int s:SIDES){
            d.box(0,-.291,s*2.278,8.764,.676,.357,accent);
            d.box(s*4.26,-.291,0,.318,.676,4.413,accent);
        }
        if(water){
            d.box(0,-.31,0,8.171,.416,4.12,SEA);
            double t=age(h.settlement());
            for(int i=0;i<(lod==2?5:2);i++){
                double a=t*.183+i*1.34;
                d.box(sin(a)*2.86,-.089,.334*i-.546,.685,.078,.146,GLINT);
            }
            if(dip(h.settlement())>.16)for(int s:SIDES)
                d.box(s*(1.071+.61*(1-dip(h.settlement()))),-.051,-1.458,.625,.07,.31,MILK);
        }else for(int i=-3;i<=3;i++)
            d.box(i,-.441,0,.078,.093,4.115,0xd18a43);
        d.pop();
    }
    static void draw(FairPaint d,LampHands h,RiverHand f,Vector3f near,Vector3f far,int lod){
        int p=h.settlement(),colour=FLAG[f.bend()];
        boolean tier=f.station()==2;
        if(working(p)){
            var point=eye(h,near);
            boolean board=saskia(f) && style(p)==2 && motion(p)==TIE;
            if(!tier && (motion(p)==POUR || board)){
                tray(d,h,near,far,colour,!board,lod);
                if(board)d.line(near.x,near.y,near.z,point.x,point.y,point.z,.149,MILK);
            }else{
                d.line(far.x,far.y,far.z,near.x,near.y,near.z,.167,colour);
                d.line(near.x,near.y,near.z,point.x,point.y,point.z,.143,MILK);
                if(tier){
                    d.push(point.x,point.y,point.z).yaw(.38*sin(age(p)*.243)*dip(p));
                    sample(d,f.bend(),style(p),lod);
                    d.pop();
                }
            }
        }else if(style(p)!=0 && f.station()!=11)pin(d,h,f,far,lod);
        if(f.station()==11){
            d.push(far.x,far.y-.253,far.z);
            d.box(0,-1.011,0,2.941,2.258,2.798,0xb26e4a);
            d.box(0,-.237,0,3.228,.461,3.088,colour);
            for(int i=-1;i<=1;i++)d.box(i*.822,.146,.36*sin(i),.781,.821,.87,MILK);
            d.pop();
        }else if(motion(p)!=POUR && !(saskia(f) && style(p)==2 && motion(p)==TIE)){
            var grip=saskia(f) && far.x>0?near:far;
            d.push(grip.x,grip.y,grip.z-.476).tip(.18*weight(p));
            d.box(0,0,0,1.31,2.23,1.31,colour);
            for(int s:SIDES)d.box(0,s*1.17,0,1.743,.39,1.743,GOLD);
            d.pop();
        }
    }
}
