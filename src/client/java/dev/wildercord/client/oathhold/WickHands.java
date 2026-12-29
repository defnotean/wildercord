package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.DockHand;
import dev.wildercord.world.sites.oathhold.SecondWick;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.world.sites.oathhold.SecondWick.*;
import static java.lang.Math.*;

/** Leonid keeps his bell on a loop at his left hip. Alix works left-handed,
 * leaving her other hand free to balance the lantern. The pole only reaches
 * the overhead bracket at the server's flash. */
final class WickHands {
    private WickHands(){}
    static int frame(long cue,double t){
        int action=action(cue);
        int end=switch(action){
            case GIVE, TAKE->42;
            case RAISE->59;
            case PULL, SEW, REACH->81;
            case SPEAK->130;
            default->0;
        };
        double age=t-(cue>>>6);
        return age<0 || age>=end?(int)cue&(RIP|STITCHED):
            ((int)cue&63) | ((int)(age*8)<<6);
    }
    static boolean active(LampHands h){
        return !h.portrait() && h.f() instanceof DockHand f && SecondWick.actor(f)
            && (h.acting()!=null || action(h.settlement())!=0);
    }
    static boolean carries(int status){
        // Only the server may put thread into the other person's hand.
        boolean taken=(status&RECEIVED)!=0;
        return taken?action(status)==TAKE:action(status)==GIVE;
    }
    private static double age(LampHands h){return (h.settlement()>>>6)/8.;}
    private static double work(LampHands h){
        double t=age(h);
        return switch(action(h.settlement())){
            case GIVE->span(t,0,15,24,40);
            case TAKE->span(t,4,18,26,41);
            case RAISE->span(t,0,22,34,58);
            case SEW, REACH, PULL->span(t,0,13,62,80);
            default->0;
        };
    }
    static Quaternionf spine(LampHands h,DockHand f){
        boolean bell=f.job()==DockHand.Job.DIVER;
        int part=action(h.settlement());
        var idle=new Quaternionf().rotationYXZ(
            (float)((bell?-.054:.033)+h.speed()*.104*sin(h.stride())),
            (float)((bell?-.044:.022)+.015*h.breath()),bell?-.032F:.014F);
        if(h.acting()!=null)idle=h.acting().spine(idle);
        Quaternionf move=switch(part){
            case GIVE->new Quaternionf().rotationYXZ(.073F,-.129F,-.048F);
            case TAKE->new Quaternionf().rotationYXZ(-.082F,-.172F,.036F);
            case PULL->new Quaternionf().rotationYXZ(-.134F,-.188F,.092F);
            case RAISE->new Quaternionf().rotationYXZ(.028F,.083F,.054F);
            case SEW->new Quaternionf().rotationYXZ(.127F,-.26F,-.079F);
            case REACH->new Quaternionf().rotationYXZ(-.118F,-.173F,.071F);
            default->null;
        };
        return move==null?idle:idle.slerp(move,(float)work(h));
    }
    static Quaternionf gaze(LampHands h,DockHand f){
        boolean bell=f.job()==DockHand.Job.DIVER;
        var idle=new Quaternionf().rotationYXZ((float)(.033*sin(h.t()*.051+f.id())),
            (float)((bell?-.085:.046)+.014*h.breath()),bell?.025F:-.049F);
        if(h.acting()!=null)idle=h.acting().head(idle);
        int part=action(h.settlement());
        if(part==0 || part==SPEAK)return idle;
        double y=switch(part){
            case GIVE, SEW->-.204;
            case TAKE, PULL, REACH->.214;
            default->0;
        };
        double pitch=switch(part){
            case RAISE->.733;
            case SEW,REACH,PULL->-.538;
            default->-.324;
        };
        return idle.slerp(new Quaternionf().rotationYXZ((float)y,(float)pitch,
            bell?.064F:-.053F),(float)(.93*work(h)));
    }
    /** The same bounded point goes to the shoulder solver and the prop.
     * All lengths at the handoff are in world pixels, not coat sizes. */
    static Vector3f hand(LampHands h,DockHand f,int s){
        boolean bell=f.job()==DockHand.Job.DIVER;
        boolean busy=bell?s<0:s>0;
        double swing=h.speed()*sin(h.stride())*s;
        var p=new Vector3f((float)(s*(busy?6.09:5.16)),
            (float)(h.lift()+(busy?16.076:15.284)+.171*h.breath()),
            (float)((busy?-3.14:-4.261)+2.49*swing));
        if(h.acting()!=null){
            var aimed=h.acting().aim(new Vector3f(p),h.lift(),s);
            // Alix counts on the free hand. Leonid explains in shorter
            // arcs with the right wrist and checks his bag with his left.
            if(!busy && bell){
                aimed.y-=.57F*h.acting().mix();
                aimed.z+=.42F*h.acting().mix();
            }
            p.lerp(aimed,busy?.13F:1F);
        }
        double n=age(h), strain=work(h), size=h.size();
        double knot=sin(.336*n);
        switch(action(h.settlement())){
            case GIVE,TAKE->{
                if(!busy)reach(p,strain,4.11*s/size,19.075/size,-7.11/size);
            }
            case PULL->{
                double pull=step(n,16,36)-step(n,41,56)*.32;
                if(s<0)reach(p,strain,-4.06,13.41+h.lift(),-4.577);
                else reach(p,strain,.363+3.931*pull,15.781+.274*knot+3.183*pull,-5.011-1.51*pull);
            }
            case RAISE->{
                if(s<0)reach(p,strain,-2.711,24.661,-5.837);
                else reach(p,strain,2.843,18.651,-5.334);
            }
            case SEW,REACH->{
                if(!busy){
                    double stitch=bell?0:.672*(1+knot);
                    reach(p,strain,3.49*s/size,(17.78+stitch)/size,(-7.19+stitch)/size);
                }
            }
        }
        var socket=h.spine().transform(new Vector3f(s*6.25F,9.85F,.12F)).add(0,11.4F+h.lift(),0);
        p.sub(socket);
        if(p.lengthSquared()<.0001F)p.set(0,-1,0);
        return p.normalize(clamp(p.length(),1.48F,8.69F)).add(socket);
    }
    private static void reach(Vector3f p,double amount,double x,double y,double z){
        p.lerp(new Vector3f((float)x,(float)y,(float)z),(float)amount);
    }
    static void lining(FairPaint d,int cue,int detail){
        if(detail==0 || (cue&(RIP|STITCHED))==0)return;
        int n=action(cue)==REACH?min(5,max(0,((cue>>>6)/8-6)/12)):(cue&STITCHED)!=0?5:0;
        d.push(-3.522,-1.793,-3.263).lean(-.13);
        if(n<5){
            d.box(0,-.197,-.014,2.18,1.116,.346,OXIDE);
            d.box(.144,-.077,-.243,2.086,.479,.226,DARK);
            for(int i=n;i<5;i++){
                double x=.373*i-.697;
                double tip=1.189+.427*sin(3.8*i);
                rod(d,CANDLE,.15,x,-.196,-.366,x-.319,-tip,-.437);
            }
        }
        for(int i=0;i<n;i++){
            double x=.373*i-.899;
            rod(d,SILK,.181,x,-.449,-.467,x+.251,.113,-.472);
        }
        d.pop();
    }
    static void draw(FairPaint d,LampHands h,DockHand f,Vector3f left,Vector3f right,int detail){
        boolean bell=f.job()==DockHand.Job.DIVER;
        var face=h.expression();
        var top=h.spine().transform(new Vector3f(0,11.01F,0));
        d.faceLight(true);
        d.push(top.x,14.18+h.lift()+top.y,top.z).rotate(h.gaze());
        face.atLamp(d,bell,h.t(),detail);
        d.pop();
        d.faceLight(false);
        int part=action(h.settlement());
        fingers(d,h,left,-1,!bell,detail);
        fingers(d,h,right,1,bell,detail);
        if(bell)helmet(d,left,detail);
        else lantern(d,right,h);
        if(carries(h.settlement())){
            var wrist=bell?right:left;
            d.push(wrist.x,wrist.y,wrist.z-.89/h.size()).scale(1./h.size());
            bobbin(d,detail);
            d.pop();
        }
        switch(part){
            case PULL->{
                double sag=(1-work(h))*1.52+.864;
                bend(d,CANDLE,.177,left.x,left.y-.37,left.z-.48,
                    (left.x+right.x)*.5,(left.y+right.y)*.5-sag,(left.z+right.z)*.5-.93,
                    right.x,right.y-.034,right.z-.818);
                d.push(right.x,right.y,right.z-.826).lean(.328).scale(.76);
                bobbin(d,detail);
                d.pop();
            }
            case SEW->{
                double stitch=work(h)*(.672+.672*sin(.336*age(h)))/h.size();
                double x=left.x,y=left.y-stitch,z=left.z-.82-stitch;
                rod(d,STEEL,.184,left.x+.163,left.y+.371,left.z-.489,x,y,z);
                bend(d,CANDLE,.183,x,y,z,x-.492,y-.74,z+.29,left.x-.539,left.y,left.z);
            }
            case REACH->{
                // Leonid presents the torn corner. The new lining appears
                // one stitch at a time on the pocket as she works.
                var seam=h.spine().transform(new Vector3f(-3.54F,-1.88F,-3.49F));
                double x=seam.x,y=14.18+h.lift()+seam.y,z=seam.z;
                bend(d,OXIDE,.792,x,y,z,x+.711,y-.714,z-1.62,right.x,right.y-.431,right.z-.76);
                d.box(right.x,right.y-.41,right.z-.861,1.219,.813,.382,COPPER);
            }
            case RAISE->pole(d,h,left,right);
        }
    }
    private static void fingers(FairPaint d,LampHands h,Vector3f palm,int side,boolean free,int detail){
        var face=h.expression();
        int mode=action(h.settlement());
        boolean point=free && h.acting()!=null && h.acting().action()==SpeakingPose.Action.POINT;
        double open=free?(mode==GIVE || mode==TAKE?.91*work(h):
            h.acting()==null?.19:.59*h.acting().cue()):.12;
        d.push(palm.x,palm.y,palm.z).lean(side*(.123+.341*open));
        d.box(0,0,-.119,1.719,1.182,1.074,face.palm());
        d.push(-side*.819,.173,-.571).lean(-side*.429);
        d.box(0,.047,-.087,.562,.761,.787,face.palm());
        d.pop();
        int count=detail==2?4:2;
        for(int i=0;i<count;i++){
            double width=1.75/count;
            double x=side*width*(i-(count-1)*.5);
            double reach=point && i==0?1.213*h.acting().cue():0;
            double bend=(1-open)*.937+.057*i;
            d.push(x,-.337,-.766).tip(bend);
            d.box(0,-.092,-.134,width*.933,.489,.641,face.palm());
            d.push(0,-.221,-.359).tip((1-open)*.757);
            d.box(0,-.087,-reach*.5,width*.846,.363,.422+reach,face.palm());
            if(detail==2)d.box(0,-.067,-.191-reach,width*.664,.232,.124,face.crease());
            d.pop();d.pop();
        }
        d.pop();
    }
    private static void bobbin(FairPaint d,int detail){
        d.box(0,0,0,.588,2.257,.596,COPPER);
        for(int s:SIDE)d.box(0,.96*s,0,1.137,.239,.943,GOLD);
        d.box(0,0,0,1.141,1.619,1.162,CANDLE);
        if(detail==2){
            for(int i=-1;i<=1;i++){
                d.push(0,.418*i,0).lean(.164);
                d.box(0,0,0,1.17,.142,1.218,SILK);d.pop();
            }
        }
    }
    private static void helmet(FairPaint d,Vector3f h,int detail){
        // The bell hangs outside the coat so he can use his right hand.
        d.push(h.x-.893,h.y-4.012,h.z+.391).yaw(.432);
        for(int s:SIDE)rod(d,OXIDE,.359,s*1.722,1.872,0,.37,4.091,-.451);
        d.push(0,-1.026,0).scale(.861);
        oval(d,BRASS,0,0,0,3.764,4.146,3.663,detail>1?10:6);
        d.box(0,0,-3.231,4.221,3.991,1.41,GOLD);
        d.box(0,0,-3.777,3.711,3.423,1.149,PEACOCK);
        for(int s:SIDE)d.box(s*.771,0,-4.387,.319,3.513,.249,COPPER);
        d.box(0,-3.49,0,7.192,.997,7.119,OXIDE);d.pop();d.pop();
    }
    private static void lantern(FairPaint d,Vector3f h,LampHands frame){
        d.push(h.x+.439,h.y,h.z-.477).lean(.071*frame.speed()*cos(frame.stride()));
        bend(d,STEEL,.312,-1.7,-2.288,0,-.439,.137,0,1.728,-2.288,0);
        d.box(0,-4.137,0,3.164,3.871,3.248,LIGHT);
        for(int k:SIDE){
            d.box(0,-4.137+2.083*k,0,3.893,.583,3.982,OXIDE);
            d.box(1.578*k,-4.099,-1.512,.228,4.15,.241,COPPER);
        }
        d.pop();
    }
    static Vector3f tip(LampHands h,Vector3f left){
        double n=work(h);
        return new Vector3f(left.x+.829F,left.y+7.365F,left.z-1.592F)
            .lerp(new Vector3f(0,67.84F/h.size(),-16F/h.size()),(float)n);
    }
    private static void pole(FairPaint d,LampHands h,Vector3f left,Vector3f right){
        var end=tip(h,left);
        double x=left.x,y=left.y,z=left.z-.539;
        var joint=end.lerp(new Vector3f(left),.537F,new Vector3f());
        rod(d,BRASS,.441,x,y,z,joint.x,joint.y,joint.z);
        rod(d,STEEL,.294,joint.x,joint.y,joint.z,end.x,end.y,end.z);
        d.box(joint.x,joint.y,joint.z,.612,.734,.621,GOLD);
        double hold=work(h);
        if(hold>.028){
            rod(d,OXIDE,.56,x,y,z,x,right.y,z);
            rod(d,COPPER,.414,x,right.y,z,x+(right.x-x)*hold,right.y,z+(right.z-z)*hold);
        }
        d.box(end.x,end.y-.469,end.z,.847,1.213,.834,COPPER);
        d.box(end.x,end.y+.341,end.z,.451,.774,.473,age(h)<23?FIRE:LIGHT);
    }
}
