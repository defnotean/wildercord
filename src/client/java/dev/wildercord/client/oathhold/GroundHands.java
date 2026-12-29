package dev.wildercord.client.oathhold;

import dev.wildercord.aura.world.FighterRig;
import dev.wildercord.folk.Speech;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.world.sites.oathhold.GroundDance.*;
import static java.lang.Math.*;

/** The cuff, the ribbon and the visible stop are personal to June
 * and Willow. Nobody copies the other speaker's mouth or gestures.
 * The staff has two sockets, even when June frees her lower hand. */
record GroundHands(boolean silk,int part,int style,double time,double age,double angle,double rise,
                   double worry,double proud,double offer,StreetFace face,@Nullable SpeakingPose speaking) {
    private static final int[] IRIS={0x39202a,0x163747,0x1e4037,0x582c21};
    private static final int[] LIP={0x842d38,0x742735,0x591b24,0x451826};
    static ChorusHands dress(ChorusHands h,long stamp,@Nullable SpeakingPose voice,int palette){
        if(!actor(h.f()) || stamp==0 && voice==null)return h;
        boolean silk=h.f().id()==WILLOW;
        int part=motion(stamp),style=colour(stamp);
        double age=h.t()-start(stamp);
        boolean stepping=part>=PRACTISE && part<=ENCORE;
        double rise=stepping?lift(age):0;
        double angle=stepping?turn(part,style,age):0;
        double freeze=part==BREAK?span(age,29,40,114,173):0;
        double pressure=part==BREAK?freeze:style==UNSURE?.65:part==TALK || part==WAITING?.42:0;
        if(!silk)pressure*=.47;
        double proud=part==LEAD || part==ENCORE?.81*rise:
            (part==WALK || part==REST) && style!=PLAIN && style!=UNSURE?.54:0;
        double offer=silk?0:part==BREAK?span(age,43,68,143,185):
            voice!=null?.88*voice.mix()*voice.cue():part==WAITING?.18:0;
        double w=voice==null?pressure:clamp(voice.worry()+pressure*.41,0,1);
        double joy=voice==null?.094+proud-.12*pressure:voice.joy();
        double aside=voice==null?.129*sin(h.t()*.084)+.21*pressure:voice.aside();
        double down=voice==null?-.083-.78*pressure+.32*proud:voice.down();
        var face=new StreetFace(palette&3,palette>>>8&3,voice==null?Speech.Mouth.CLOSED:voice.mouth(),
            joy,w,voice==null?0:voice.anger(),voice==null?pressure*.15:voice.tired(),
            aside,down,voice==null?0:voice.nod(),.47);
        var body=new GroundHands(silk,part,style,h.t(),age,angle,rise,pressure,proud,offer,face,voice);
        double phase=stepping?angle+.312*sin(age*.107)*rise:part==WALK?h.a():
            .174*sin(h.t()*.069+h.f().id());
        float root=(float)(h.lift()-(silk?1.19:.713)*pressure+.16*proud+.084*cos(angle*4)*rise);
        return new ChorusHands(h.f(),h.t(),h.stride(),h.speed(),root,h.yaw(),h.size(),phase,
            h.cheer(),h.sealed(),h.playing(),body);
    }
    Quaternionf spine(ChorusHands h){
        double t=h.t(),s=silk?1:-1;
        double thrust=sin(angle*2+s*.46)*rise;
        double twist=s*(.064+.157*thrust)+.071*sin(h.stride())*h.speed();
        double pitch=-.045-.16*worry+.081*proud+.019*sin(.135*t+s);
        double tilt=s*(.031+.091*thrust-.11*worry);
        var body=new Quaternionf().rotationYXZ((float)twist,(float)pitch,(float)tilt);
        if(speaking!=null)body=speaking.spine(body);
        return body;
    }
    Quaternionf head(){
        double s=silk?1:-1;
        double shift=sin(time*.057+s);
        var head=new Quaternionf().rotationYXZ((float)(.075*shift+.184*s*worry),
            (float)(-.054-.349*worry+.211*proud+.037*cos(time*.148)),
            (float)(s*(.057+.19*worry)-.067*sin(angle)*rise));
        return speaking==null?head:speaking.head(head);
    }
    private Vector3f bounded(ChorusHands h,int side,double x,double y,double z){
        var socket=spine(h).transform(new Vector3f(6.25F*side,9.85F,.12F)).add(0,11.4F+h.lift(),0);
        var reach=new Vector3f((float)x,(float)y,(float)z).sub(socket);
        if(reach.lengthSquared()<.00001F)reach.set(0,-1,0);
        return reach.normalize(clamp(reach.length(),1.47F,8.685F)).add(socket);
    }
    Vector3f grip(ChorusHands h,int side,double phase){
        double settle=part==TALK || part==WAITING?.651:worry;
        double shift=sin(phase)*(.61+.541*rise);
        double x=side*(1.756+.312*sin(phase*.7))+shift;
        double y=19.181+h.lift()+side*3.287+1.268*proud-1.10*settle+.68*rise*sin(2*phase);
        double z=-5.268-.327*side+.381*cos(phase);
        return bounded(h,side,x,y,z);
    }
    Vector3f hand(ChorusHands h,int side,double phase){
        if(!silk){
            var hand=grip(h,side,phase);
            if(side>0 || offer==0)return hand;
            double x=hand.x+(-5.756-hand.x)*offer;
            double y=hand.y+(17.942+h.lift()-hand.y)*offer;
            double z=hand.z+(-7.736-hand.z)*offer;
            return bounded(h,side,x,y,z);
        }
        double tremor=.294*worry*sin(1.28*time+side*1.96);
        double horizon=style==LOW || style==SLOW?-.734:style==HIGH?1.24:0;
        double spread=part==TALK || part==WAITING?.31:1-.64*worry;
        double radius=(1.42+2.198*proud+1.06*rise+1.47*h.cheer())*spread;
        double x=side*(6.513+1.44*spread+radius*cos(phase-.641*side));
        double y=18.06+h.lift()+horizon+proud*2.33+radius*sin(phase*1.89+side*1.317)+tremor;
        double z=-4.064+side*spread*2.053*sin(phase)+.56*tremor;
        return bounded(h,side,x,y,z);
    }
    void step(Map<String,Quaternionf> bones,ChorusHands h,int side){
        double roll=sin(angle*4+(silk?0:.76));
        double pass=rise*(1-worry);
        double stride=h.speed()*cos(h.stride()+(side<0?PI:0));
        double up=max(0,side*roll)*pass;
        double high=1.64+2.11*up+.944*abs(stride);
        FighterRig.plant(bones,h.lift(),side,
            (float)(2.168*side+.952*pass*roll+side*.44*worry),
            (float)high,(float)(.357*side+.863*pass*side+stride*2.719),(float)(up*18.733));
    }
    double lower(){
        if(silk)return 0;
        if(part==WAITING)return ease((age-8)/31);
        if(part==BREAK)return worry;
        return part==REST && style==UNSURE?1:0;
    }
    double brush(){
        if(!silk)return 0;
        if(part==BREAK)return .15+.85*worry;
        if(part==TALK || part==WAITING)return 1;
        if(part==PRACTISE)return .61-.28*rise;
        if(style==UNSURE)return .87;
        return 0;
    }
    int cuff(int original){
        return switch(style){
            case SCARLET->0xdf3834;
            case MARK->0xf7c96b;
            case AGAIN->0x59c8b5;
            case LOW->0x645697;
            case HIGH->0xf5a57b;
            case SLOW->0xb8e2a6;
            default->original;
        };
    }
    void draw(FairPaint d,ChorusHands h,int detail,int trim){
        var top=spine(h).transform(new Vector3f(0,11.01F,0));
        d.faceLight(true);
        d.push(top.x,14.18+h.lift()+top.y,top.z).rotate(head());
        eyes(d,detail);
        d.pop();
        d.faceLight(false);
        for(int s:new int[]{-1,1})fingers(d,h,s,detail,trim);
    }
    private void fingers(FairPaint d,ChorusHands h,int s,int detail,int trim){
        var p=h.hand(s);
        double opening=s<0?offer:0;
        d.push(p.x,p.y,p.z).lean(s*(.171+.317*opening));
        d.box(0,-.056,-.236,1.683,1.279,1.147,face.palm());
        d.push(-s*.783,.119,-.672).lean(-s*.49);
        d.box(0,.03,-.119,.577,.802,.813,face.palm());
        d.pop();
        int n=detail==2?4:2;
        for(int i=0;i<n;i++){
            double w=(silk?1.69:1.799)/n;
            double x=(i-(n-1)*.5)*s*w;
            d.push(x,-.261,-.762).lean((i-1.4)*.134*opening).tip(.453-.63*opening);
            d.box(0,-.32,-.104,.938*w,.863,.53,face.palm());
            d.push(0,-.691,0).tip(-.79+.714*opening);
            d.box(0,-.188,-.116,.863*w,.618,.466,face.palm());
            if(detail==2)d.box(0,-.17,-.36,w*.543,.312,.071,face.crease());
            d.pop();d.pop();
        }
        if(style!=PLAIN && style!=UNSURE && s==(silk?1:-1)){
            d.box(0,.501,-.119,2.058,.419,2.187,cuff(trim));
            d.box(1.02*s,.348,-.567,.567,.666,.693,0xffdc8b);
            d.push(1.071*s,.186,-.603).lean(.514*s+.17*sin(time*.162));
            d.box(0,-.811,0,.502,1.75,.273,cuff(trim));
            d.pop();
        }
        d.pop();
    }

    private void eyes(FairPaint d,int detail){
        int brow=silk?0x47231e:0x2e1c27,iris=IRIS[face.colour()];
        double tilt=.176*face.anger()-.214*face.worry()-.047*face.joy();
        for(int s:new int[]{-1,1}){
            double blink=(time+(silk?14:73)+s*.084)%(silk?79:103);
            double close=max(0,1-abs(blink-3.119)/1.938);
            if(silk)close=max(close,worry*max(0,1-abs(blink-10.319)/1.743));
            close=clamp(max(1.31*close,.421*face.tired()+.108*max(0,face.joy())),0,1);
            double x=1.49*s,y=3.18-.147*close;
            double cx=x+.293*face.aside()-.053*s;
            double cy=y+.168*face.down();
            double gap=(1-close)*(silk?1.045:.938);
            if(gap>.084){
                d.box(x,y,-3.429,1.487,gap,.244,0xffe7cd);
                d.box(cx,cy,-3.56,.843,gap*.919,.198,iris);
                d.box(cx-.061*s,cy,-3.657,.488,gap*.783,.14,0x1c1122);
                if(detail==2 && gap>.557)d.box(cx-.151,cy+.174,-3.759,.237,.242,.123,0xfff3cf);
            }
            d.push(x,y+.437-.544*close,-3.731).lean(s*(close>.87?.076:tilt*.48));
            d.box(0,0,0,1.649,silk?.223:.174,.18,0x241422);
            if(silk && detail==2)d.box(.835*s,.097,0,.276,.26,.149,0x241422);
            d.pop();
            double by=4.427+.227*face.worry()-.176*face.anger()+.134*s*face.aside();
            d.push(x,by,-3.612).lean(s*(tilt-.024)+.108*face.worry());
            d.box(0,0,0,1.678,silk?.236:.321,.257,brow);
            if(detail==2)d.box(.851*s,-.054,0,.371,.203,.166,brow);
            d.pop();
            if(detail==2)d.box(s*2.051,2.516+.138*face.joy(),-3.402,.816,.171,.158,face.crease());
        }
        var phone=face.mouth();
        double smile=.198*face.joy()-.163*face.worry()-.147*face.anger();
        double y=1.833-.147*phone.open()-.069*face.tired();
        double z=-3.548-.354*phone.round(),w=1.719*phone.width()+.285*max(0,face.joy());
        int lip=LIP[face.skin()];
        if(phone.open()>.037){
            double a=.779*phone.open();
            d.box(0,y-a*.476,z,w,a,.256,0x3d1022);
            if(phone.teeth()>.017)d.box(0,y-a*.121,z-.173,.866*w,min(a*.529,.329*phone.teeth()),.11,0xffebce);
            if(phone.tongue()>.071)d.box(0,y-a*.707,z-.147,.618*w,min(a*.316,.293*phone.tongue()),.108,0xcc6658);
            d.box(0,y-a,z-.145,.853*w,.145,.152,lip);
        }
        d.box(0,y+.031,z-.124,w,.158,.143,lip);
        for(int s:new int[]{-1,1}){
            double curve=smile*(1+s*(silk?.18:.27));
            d.push(.517*w*s,y+curve*.503,z-.113).lean(s*curve*1.778);
            d.box(0,0,0,.411,.171,.172,lip);
            d.pop();
        }
    }
}
