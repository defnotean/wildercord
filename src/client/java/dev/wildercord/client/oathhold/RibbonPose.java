package dev.wildercord.client.oathhold;

import dev.wildercord.aura.world.FighterRig;
import dev.wildercord.aura.world.RibbonLesson;
import dev.wildercord.world.sites.oathhold.ButtonFolk;
import java.util.HashMap;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** In town a pair meet between the posts, change hands, skip and
 * turn out to face the next partner. At school both feet are on a
 * small patch of floor. The silk follows the actual wrist at either end. */
final class RibbonPose {
    private static final int[] SIDES={-1,1};
    final int ink,style,way;
    final double beat,t,turn,bow,leap,side,exchange,swing,fold,rise;
    final boolean local,rest;
    final float lift;
    final Quaternionf spine;
    private final Vector3f left,right;
    private static double curve(double t){double f=clamp(t,0,1);return f*f*(3-2*f);}
    private static double crest(double t,double centre,double width){return curve(1-abs(t-centre)/width);}

    RibbonPose(ButtonFolk g,double t,boolean here,RibbonLesson.Start lesson,int learner){
        style=g.dancer();
        way=g.way();
        this.t=t;
        ink=g.colour();
        local=lesson!=null;
        rest=!local && !here;
        double accent=(learner<0?style:learner%7)*.3125;
        double crossing=g.pass(t);
        double phase=sin(t*PI/27);
        beat=t*PI/9+style*PI;
        swing=sin(t*PI/27+accent);
        if(local){
            int i=lesson.round((long)floor(t));
            var pick=lesson.cue(i);
            double k=t-lesson.beat(i);
            double open=i<0?0:curve((k+1)/12)*curve((53-k)/11);
            double mod=learner<0?1:.86+.14*sin(learner*2.783);
            side=(pick==RibbonLesson.Step.LEFT?1:pick==RibbonLesson.Step.RIGHT?-1:0)*open;
            bow=pick==RibbonLesson.Step.BOW?open:0;
            rise=pick==RibbonLesson.Step.SPRING?open:0;
            leap=rise*max(0,1-pow((k-26.5)/13.5,2))*mod;
            fold=rise*(crest(k,10,8)+crest(k,43,9))*.494;
            exchange=0;
            turn=.168*sin(accent+beat*.508)+.179*way*open;
        }else{
            // The eight solo figures take turns on the quarter beat.
            double flourish=rest?0:crest((t+54*(style/2)+21600)%216,54,26);
            double change=way*crossing;
            double drop=style==0?.83:style==5?.92:style==7?.713:.197;
            double high=style==4?1.08:style==2?.87:style==6?.61:.319;
            exchange=rest?0:crossing*crossing*crossing;
            side=rest?0:.366*phase+(.21+.218*accent)*way*flourish;
            bow=max(0,change)*abs(exchange)*drop+(style==7?flourish*.33:0);
            rise=max(0,-change)*abs(exchange)*high+.426*flourish;
            leap=rest?0:high*(flourish*.774+max(0,-change)*pow(abs(exchange),3)*.483);
            fold=rest?0:.33*crest(abs(phase),.75,.21)*(style==4?1:.36);
            turn=rest?0:.225*way+.514*exchange+.187*swing;
        }
        double bounce=rest?.131*cos(t*.146):local?.266*sin(beat):.548*abs(sin(beat));
        lift=(float)(-1.164+bounce+4.72*leap-1.465*fold-2.514*bow-.55*abs(side));
        spine=new Quaternionf().rotationYXZ((float)turn,(float)(-.056-.544*bow-.263*fold+.154*leap),
            (float)(-.241*side+.062*phase));
        left=wrist(-1);
        right=wrist(1);
    }
    private Vector3f wrist(int s){
        double flute=cos(.174*t+s*1.36+style*.91);
        double high=rise+.817*s*side;
        double x=rest?1.09:3.507+1.616*flute+.833*abs(side);
        double y=rest?-5.013+.384*swing:-1.701+6.898*high-3.16*bow+1.348*s*flute;
        double z=rest?-4.88:-3.18-1.933*s*exchange-1.246*swing-1.483*bow;
        if(!rest && !local)switch(style){
            case 0->{y-=1.787*bow;z-=1.57;}
            case 1->{x+=1.82;y+=2.081*s*swing;}
            case 2->{y+=2.164;z+=s*1.373;}
            case 3->{x+=s*1.693*swing;y-=1.155;z-=1.83;}
            case 4->{x+=1.224;y+=1.756*flute;}
            case 5->{x+=1.717;y+=1.74*bow;z-=1.157;}
            case 6->{x-=1.924;y+=s>0?4.755:0;z-=1.65;}
            case 7->{z-=1.921;y+=1.836*abs(swing);}
        }
        var v=new Vector3f((float)(s*x),(float)y,(float)z);
        if(v.lengthSquared()>8.515F*8.515F)v.normalize(8.515F);
        return spine.transform(v.add(6.25F*s,9.85F,.12F)).add(0,11.4F+lift,0);
    }
    Vector3f hand(int s){return s<0?left:right;}
    Map<String,Quaternionf> joints(){
        var m=new HashMap<String,Quaternionf>(18);
        m.put("body",spine);
        m.put("head",new Quaternionf(spine).conjugate().mul(new Quaternionf().rotationYXZ(
            (float)(.231*exchange-.142*turn-.102*side),(float)(-.043-.18*bow+.126*rise),
            (float)(.121*swing-.144*side))));
        m.put("hem",new Quaternionf().rotationY((float)(-.497*turn)));
        m.put("cape",new Quaternionf().rotationYXZ((float)(-.307*turn),(float)(-.211-.409*leap-.124*swing),0));
        for(int s:SIDES){
            FighterRig.reach(m,spine,lift,s,hand(s));
            double foot=beat+(s<0?0:PI);
            double air=max(0,sin(foot));
            double x=2.26+(local?max(0,s*side)*3.15:.834*exchange*s);
            double z=rest?s*.693:local?.812*s+1.167*side:3.606*cos(foot);
            double y=1.653+4.653*leap+(rest?0:local?.977*abs(side)*(1-abs(side)):air*2.551);
            if(style==4 && !local && !rest && s==1){
                y+=3.077*rise;
                z-=1.915*rise;
            }
            FighterRig.plant(m,lift,s,(float)(s*x),(float)y,(float)z,
                (float)(19*leap+(local || rest?0:16*air)));
        }
        return m;
    }

    void draw(FairPaint d,int detail){
        int dark=tone(ink,126);
        for(int s:SIDES){
            var hand=hand(s);
            d.push(hand.x,hand.y,hand.z);
            double pitch=-s*(.251+.44*side+.381*cos(t*.127+style));
            d.lean(pitch);
            d.box(0,.539,0,.364,3.627,.367,OXIDE);
            d.box(0,2.076,0,.784,.933,.821,GOLD);
            d.box(0,2.896,0,.422,.711,.449,ink);
            d.pop();
            double x=hand.x-2.633*sin(pitch),y=hand.y+2.633*cos(pitch),z=hand.z;
            // The silk turns over. A bright selvedge and two gold
            // stitches let the eye follow the hand behind a neighbour.
            int count=detail==0?6:detail==1?12:21;
            double width=local?1.119:.929;
            double run=rest?.13:local?.43:.88;
            Vector3f last=null,edge=null;
            for(int j=0;j<=count;j++){
                double u=j/(double)count;
                double time=t*.154+style*.59+s*.876;
                double k=time-u*(5.831+run*.554);
                double x1=x+s*u*((rest?2.34:8.138)+5.774*cos(k*.807));
                double y1=max(1.24,y+u*(7.493*sin(k)+2.83*rise-11.754+3.332*run));
                double z1=z+u*(5.441+11.384*run+2.501*sin(k+s));
                double roll=k*.752-.423+turn;
                double span=width*(1-.391*u);
                double dx=cos(roll)*span,dy=sin(roll)*span;
                var a=d.pos(x1-dx,y1-dy,z1);
                var b=d.pos(x1+dx,y1+dy,z1);
                if(last!=null){
                    int dye=(j==count || j==(count*3)/4)?GOLD:s==1?ink:style==2?0xffaccd:SILK;
                    d.panel(last,edge,b,a,dye);
                    d.panel(last,a,b,edge,dye==ink?dark:tone(dye,192));
                    if(detail>0)d.thread(edge,b,.086/16,s<0?ink:CANDLE);
                }
                last=a;edge=b;
                if(j==count){
                    d.box(x1,y1,z1,1.101,.983,.847,GOLD);
                    if(detail>0)for(int n=-1;n<=1;n++){
                        double len=1.42-.23*n;
                        d.box(x1+n*.342,y1-.55*len,z1,.191,len,.274,n==0?SILK:ink);
                    }
                }
            }
        }
    }
}
