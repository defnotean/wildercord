package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static java.lang.Math.*;

/** Direction follows the actual eye of the partner. Finger and wrist cues
 * are local to the recorded syllables. The listener never inherits a
 * phoneme or the other person's gesture. */
record SpeakingPose(Speech.Mouth mouth,Action action,double mix,double cue,double response,
                    double joy,double worry,double anger,double tired,double aside,double down,
                    double tilt,double nod,double yaw,double pitch,double roll) {
    enum Action { FOLD, COVER, HAND, SHOW, LEAN, POINT, LAUGH, GREET, REACH, COUNT, THANK, HUSH, LISTEN, WAIT }
    private static double smooth(double x){
        double a=clamp(x,0,1);return a*a*(3-2*a);
    }
    private static double arc(double n,double from,double at,double to){
        return n<at?smooth((n-from)/(at-from)):1-smooth((n-at)/(to-at));
    }
    static SpeakingPose frame(Speech.Line line,int ms,boolean mine,double h,double v,int seed){
        int len=line.duration();
        double t=clamp(ms/(double)len,0,1);
        double mix=smooth((ms+21.)/242)*smooth((len-ms)/266.);
        double nod=arc(t,.16,.286,.444)-.57*arc(t,.341,.478,.619);
        double cue=arc(t,.087,.48,.91);
        double b=.46*sin(seed*3.42+ms*.0036);
        double response=arc(t,.422,.761,.961);
        double joy=.14,worry=.041,anger=0,tired=.01,aside=-h/94.,down=v/92.,tilt=.067,lean=.037;
        Action a;
        String key=line.key();
        switch(key){
            case "pella/cold","pella/together"->{
                a=Action.HUSH;tilt=-.09;lean=.134;worry=.621-.263*response;tired=.36;
                down-=.721*cue;aside+=.57*cue;nod*=.41;joy=key.endsWith("together")?.322:.067;
            }
            case "pella/meal","pella/awake","pella/standing","pella/stir"->{
                boolean ear=key.endsWith("stir");
                a=ear?Action.SHOW:Action.COUNT;cue=arc(t,.018,.263,.8);tilt=.087;lean=.076;
                nod=ear?-1.13*cue:.723*nod;joy=ear?.319+.562*cue:.161+.364*response;
                worry=ear?.364-.309*cue:.372*(1-response);
                down-=.511*response;aside+=.573*response;
            }
            case "pella/well","pella/safe","pella/wait"->{
                a=Action.THANK;
                double breath=smooth((t-.186)/.483);
                worry=.64-.591*breath;joy=.124+.638*breath;tired=.317-.19*breath;
                nod=.948*arc(t,.272,.587,.821)-.562*arc(t,0,.193,.438);
                down-=.267*cue;tilt=-.073;lean=.113-.157*breath;
            }
            case "pella/brother","pella/door"->{
                boolean door=key.endsWith("door");
                a=Action.LEAN;
                double thought=smooth((t-.262)/.5);
                joy=(door?.282:.569)*(1-.903*thought);worry=.131+(door?.667:.397)*thought;tired=.216+.218*thought;
                aside-=.822*arc(t,.076,.551,.949);down-=.693*thought;
                tilt=.095;lean=-.063;nod*=.313;
            }
            case "pella/vow"->{
                a=Action.FOLD;lean=.141;tilt=-.085;joy=-.14;anger=.492*cue;worry=.172+.511*response;
                nod=.728*arc(t,.01,.082,.2);aside+=.58*sin(ms*.011)*arc(t,0,.112,.336);
            }
            case "pella/gone"->{
                a=Action.POINT;lean=.094;tilt=.08;joy=-.102;worry=.698;aside+=.956*cue;nod=-.517*cue;
            }
            case "pella/return","pella/work","pella/taste"->{
                a=Action.LAUGH;lean=-.056;tilt=.129;joy=.44+.54*cue;worry=.01;
                nod=.49*nod+.432*response*sin(ms*.027);down-=.482*cue;aside+=.48*cue;
            }
            case "cuff/crack","cuff/flinch","cuff/stranger","cuff/broom"->{
                a=Action.COVER;
                boolean forced=key.endsWith("flinch") || key.endsWith("broom");
                double wince=arc(t,0,.196,.523);
                cue=arc(t,.061,.417,.929);
                response=arc(t,.428,.748,.958);
                joy=forced?.91*response:.106;
                anger=.21*wince;worry=.452+.44*cue;tired=.25+.61*wince;
                aside+=.812*cue;down-=.923*wince+.339*cue;
                nod=1.126*wince-.354*response;lean=.206*cue;tilt=-.179;
            }
            case "cuff/trust","cuff/wrap","cuff/place","cuff/ask"->{
                a=Action.COVER;
                double ease=smooth((t-.28)/.49);
                boolean relieved=key.endsWith("wrap");
                cue=.884-.704*ease;
                response=ease;worry=.913-.46*ease;joy=relieved?.451*ease:.079;
                tired=.34+.43*cue;aside-=.92*cue;down-=.761*cue;
                lean=.132+.139*ease;nod+=.574*ease;tilt=.103;
            }
            case "slate/flat","pebble/step"->{a=Action.POINT;lean=.141;tilt=-.096;down-=.607*cue;nod*=1.5;}
            case "slate/what","slate/fair","slate/watch","pebble/teach","pebble/stood"->{
                a=Action.FOLD;worry=.218;lean=-.104;tilt=.129;anger=.354*cue;joy=.058;nod*=.535;
            }
            case "cuff/speak","cuff/late","pebble/lie","cuff/sheet","cuff/know"->{
                a=Action.FOLD;anger=key.endsWith("late")?.09:.506+.42*cue;
                joy=-.319;worry=.278+.317*response;down-=.452*response;aside+=.471*response;lean=-.163;
            }
            case "hua/finger"->{
                a=Action.COVER;
                // The first "just" ends at 720 ms, followed by a breath,
                // and the new thought starts at 1020 ms.
                double hide=arc(ms,41,838,2690);
                joy=.614*hide;
                worry=.45+.49*smooth((ms-531.)/1069.);
                aside+=.813*hide;down-=.88*arc(t,.201,.462,.983);
                cue=smooth((ms-124.)/572)*smooth((len-ms)/551.);
                response=arc(ms,1591,2198,3133);
                tired=.24+.51*hide;nod=1.2*hide+.87*response;tilt=-.118;lean=.154*hide;
            }
            case "hua/still","esme/thread"->{a=Action.SHOW;joy=.27+.369*cue;down-=.412*cue;tilt=-.111;}
            case "pebble/hand","slate/wrist","pebble/what","cuff/alone","esme/thumb","hua/want","esme/friend","valo/offer","esme/cover"->{
                a=Action.REACH;lean=.128;worry=.451+.321*response;joy=.238-.192*response;down-=.487*response;
            }
            case "cuff/quiet","hua/hush","esme/trust","esme/bite"->{
                a=Action.HUSH;tilt=.108;worry=.421+.327*cue;lean=.174;aside-=.72*response;
            }
            case "pebble/coins","cuff/tease","esme/shoes","esme/boot","esme/return","valo/shop","hua/line"->{
                a=Action.LAUGH;joy=.683+.278*cue;tilt=.136;nod=.734*nod+cue*.671*sin(ms*.018);
                lean=-.129;down+=.36*cue;
            }
            case "slate/safe","pebble/stayed","pebble/thanks","pebble/admit","pebble/cover","hua/rest","hua/thanks","esme/bread","esme/home","hua/quiet","valo/spring"->{
                a=Action.THANK;joy=.202+.416*response;worry=.47*(1-t);tilt=-.109;
                nod=1.381*arc(t,.18,.531,.967);lean=.096;
            }
            case "hua/cold","hua/late","esme/miss","valo/miss","esme/alone"->{
                a=Action.FOLD;tilt=-.064;anger=key.equals("hua/cold")?.864:.179;
                worry=.409+.207*cue;joy=-.181;aside+=.47*cue;down-=.391*response;lean=-.14;
            }
            case "hua/short","hua/coin"->{a=Action.HAND;tired=.791;worry=.421;joy=.07;lean=.12;}
            case "pebble/chip","slate/back","cuff/lesson","esme/found","esme/bite2","valo/back","hua/better"->{
                a=Action.GREET;joy=.867+.11*response;tilt=.073;nod=-.83*nod;
                cue=arc(t,0,.283,.887);response=sin(ms*.016)*cue;
            }
            case "pebble/turn","esme/walk","valo/close"->{a=Action.POINT;joy=.571;tilt=-.081;}
            case "pebble/book","slate/name","hua/shoe","valo/knew","esme/later"->{a=Action.COUNT;joy=.39;tilt=-.124;aside-=.44*cue;}
            case "cuff/recovery","valo/ask","esme/fish"->{a=Action.SHOW;joy=.61;lean=.121;tilt=.113;}
            default->a=Action.LEAN;
        }
        if(!mine){
            boolean concerned=a==Action.COVER || a==Action.FOLD || a==Action.REACH;
            worry=concerned?.109+.713*response:worry*.6;anger*=.316;
            joy=concerned?.071:joy*(.226+.736*response);
            aside=-h/97.+.16*cue;down=v/81.-(concerned?.631:.136)*response;
            nod=arc(t,.595,.784,.907)-.36*arc(t,.763,.895,1);
            lean=concerned?.13:.061;tilt=seed%2==0?.114:-.082;
            a=concerned?Action.LISTEN:Action.WAIT;
        }
        return new SpeakingPose(mine?line.mouth(ms):Speech.Mouth.CLOSED,a,mix,cue,response,joy,worry,anger,
            tired,clamp(aside,-1,1),clamp(down,-1,1),tilt,nod,
            -toRadians(h)*.735+aside*.16,toRadians(v)-.197*nod+.291*down,lean*(.6+cue*.49)+b*.033);
    }
    StreetFace face(int palette){
        return new StreetFace(palette&3,palette>>>8&3,mouth,joy,worry,anger,tired,aside,down,nod,.52);
    }
    Quaternionf spine(Quaternionf idle){
        return idle.slerp(new Quaternionf().rotationYXZ((float)(.39*yaw-.083*cue),
            (float)(-.039-roll),(float)(.28*tilt+.043*nod)),(float)mix);
    }
    Quaternionf head(Quaternionf idle){
        return idle.slerp(new Quaternionf().rotationYXZ((float)yaw,(float)pitch,
            (float)(tilt*(.48+.589*cue))),(float)mix);
    }
    Vector3f aim(Vector3f idle,double lift,int s){
        double x=s*5.456,y=14.671,z=-3.4;
        boolean right=s>0;
        switch(action){
            case COVER,FOLD->{
                x=s*(action==Action.COVER?1.49:2.384);
                // The left thumb rests on the right sleeve rather than
                // pushing both palms through the same point.
                y=right?16.61+1.221*cue:18.44+.681*cue;
                z=right?-5.226:-6.692-.244*response;
            }
            case HAND,THANK->{
                if(right){x=2.017;y=18.329+2.027*cue;z=-5.63;}
            }
            case REACH,LISTEN->{
                if(right || action==Action.REACH){
                    x=s*(4.896-cue*1.71);y=16.461+2.536*cue;z=-4.516-cue*3.739;
                }
            }
            case HUSH,LAUGH->{
                if(!right){x=-4.883+2.981*cue;y=16.926+7.019*cue;z=-5.731;}
            }
            case COUNT,POINT,GREET->{
                if(!right){
                    x=-5.46-(action==Action.POINT?5.9:1.74)*cue-1.191*response;
                    y=17.762+(action==Action.GREET?9.113:4.346)*cue;z=-4.74-2.378*cue;
                }
            }
            case SHOW->{x=s*(4.061-.926*cue);y=16.123+(right?4.16:1.234)*cue;z=-5.76-2.143*cue;}
            case WAIT,LEAN->{y+=cue*1.29;z-=response;}
        }
        return idle.lerp(new Vector3f((float)x,(float)(lift+y),(float)z),(float)mix);
    }
}
