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
        if(line.key().startsWith("yard_"))return PracticeGesture.speak(line,ms,mine,h,v,seed);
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
            case "tyne/weight","tyne/ferry"->{
                boolean hurt=key.endsWith("weight");
                a=Action.COVER;cue=arc(t,hurt?.282:.016,hurt?.632:.381,.981);
                worry=.373+.491*cue;anger=hurt?.238*cue:0;tired=.469;joy=.03;
                down-=.82*cue;aside+=hurt?.159*cue:-.73*response;
                nod=hurt?.362*nod:-.428*response;tilt=-.117;lean=hurt?.139:-.018;
            }
            case "nash/pincers","nash/bite","nash/wrap"->{
                a=Action.REACH;
                down-=.543*cue;worry=.284+.458*cue;
                tilt=.114;lean=.136;joy=.126+.286*response;nod*=.724;
                if(key.endsWith("wrap"))nod+=.702*arc(t,0,.194,.373);
            }
            case "tyne/hand","tyne/thumb"->{
                a=Action.SHOW;
                boolean works=key.endsWith("thumb");
                double ease=works?smooth((t-.149)/.627):.08;
                worry=.652-.554*ease;joy=.129+.721*ease;tired=.341-.27*ease;
                down-=.746*arc(t,.018,.38,.818);tilt=-.108;nod=works?.64*response:-.4*cue;
            }
            case "nash/pink"->{
                double wince=arc(t,0,.104,.371);
                a=Action.COVER;nod=wince*1.294-.772*response;
                tilt=-.184;anger=.417*wince;tired=.811*wince;joy=.717*response;
                aside+=.841*cue;lean=-.154;
            }
            case "nash/nose","nash/sweets","tyne/closer","tyne/win"->{
                a=Action.LAUGH;lean=-.071;tilt=.124;
                joy=.536+.421*cue;aside+=.375*cue;
                nod=.472*nod+.436*sin(ms*.024)*arc(t,0,.132,.661);
            }
            case "june/torn","june/short","june/top","june/mouth"->{
                boolean hard=key.endsWith("short") || key.endsWith("torn");
                a=hard?Action.SHOW:Action.LEAN;tilt=hard?-.061:.147;
                down+=key.endsWith("top")?.812*cue:-.534*cue;
                worry=hard?.148:.397+.221*response;joy=hard?.426-.268*response:.092;
                lean=.093;nod=(hard?.78:-.612)*nod;
            }
            case "willow/edge","willow/please","willow/shake","willow/no"->{
                boolean stop=key.endsWith("no");
                a=stop?Action.REACH:Action.COVER;
                double recoil=arc(t,0,.23,.687);
                worry=stop?.918:.357+.539*recoil;joy=key.endsWith("edge")?.298-.314*cue:-.078;
                tired=.17+.441*response;aside-=.727*cue;down-=.803*response;
                nod=.585*nod+sin(ms*.026)*recoil*.16;
                tilt=-.106;lean=stop?-.19:.074;
            }
            case "willow/crowd","willow/secret"->{
                a=Action.HUSH;tilt=.102;lean=.118;joy=.131+.429*response;
                aside+=.611*cue;worry=key.endsWith("crowd")?.423:.171;nod*=.463;
            }
            case "june/lower","june/wait","june/alone"->{
                a=Action.THANK;lean=.104;tilt=-.101;
                down-=.562*arc(t,.027,.221,.651);worry=.437-.306*response;
                joy=.181+.268*response;nod=.654*arc(t,.346,.599,.949);
            }
            case "willow/start","willow/here","june/mark"->{
                a=Action.POINT;cue=arc(t,.065,.295,.724);tilt=-.101;
                down-=.832*cue;nod*=.471;lean=.107;
                worry=key.endsWith("start")?.474:.274;joy=.219+.268*response;
            }
            case "willow/apology","willow/first","willow/choice"->{
                a=Action.COUNT;tilt=-.067;lean=.067;
                double beat=arc(t,.027,.214,.369)+arc(t,.425,.644,.879);
                cue=beat;nod=.72*beat;anger=key.endsWith("apology")?.371*(1-response):.04;
                joy=.142+.262*response;worry=.207;
            }
            case "june/turn","june/following","willow/ready"->{
                a=Action.LAUGH;tilt=.117;lean=-.069;joy=.416+.565*cue;
                down-=.415*response;nod=.441*nod+.412*sin(ms*.024)*response;
            }
            case "alix/wick","alix/shoe"->{
                boolean shoe=key.endsWith("shoe");
                a=shoe?Action.FOLD:Action.COUNT;
                double turn=smooth((t-.27)/.23);
                anger=(shoe?.673:.347)*(.43+.57*turn);
                worry=(shoe?.57:.311)*response;joy=-.12;
                tilt=shoe?.14:-.071;lean=shoe?-.106:.089;
                down-=.633*(1-turn);nod=arc(t,.27,.419,.613)-.3*response;
            }
            case "alix/tonight","alix/watch","alix/home"->{
                // Her eyes go to the lamp before the private explanation.
                boolean admit=key.endsWith("home");
                a=admit?Action.HAND:key.endsWith("watch")?Action.POINT:Action.SHOW;
                double consider=arc(t,.027,.388,.798);
                aside+=.764*consider;down-=admit?.655*response:.524*consider;
                worry=.216+.486*consider;tired=.277;
                joy=admit?.109+.364*response:.053;anger=key.endsWith("tonight")?.32*(1-response)*cue:0;
                nod*=.42;lean=admit?.114:.032;tilt=admit?-.089:.069;
            }
            case "alix/pocket"->{
                a=Action.REACH;cue=arc(t,0,.189,.78);nod=-.836*cue;worry=.38+.54*cue;
                lean=.171;joy=.054;down-=.501*response;
            }
            case "alix/thread","leonid/braid","leonid/give"->{
                boolean offer=key.endsWith("give");
                a=offer?Action.REACH:Action.SHOW;cue=arc(t,.04,.34,.882);
                joy=.102+(offer?.238:.559)*response;worry=(offer?.573:.24)*(1-response);
                down-=.81*cue;aside+=.317*cue;lean=.135;tilt=-.091;nod*=.654;
            }
            case "alix/one","alix/two"->{
                boolean home=key.endsWith("two");
                a=home?Action.THANK:Action.COUNT;
                cue=arc(t,.012,.206,.691);aside+=.571*cue;down+=.534*cue;
                joy=home?.428+.49*response:.214+.307*response;
                worry=(home?.174:.39)*(1-response);
                nod=.694*response;lean=home?-.093:.065;tilt=.109;
            }
            case "alix/come"->{
                a=Action.GREET;joy=.733+.228*cue;tilt=.031;nod=-.768*cue;
                response=sin(ms*.013)*cue;lean=.095;
            }
            case "leonid/pier","leonid/shell"->{
                a=Action.LEAN;tilt=-.117;lean=-.072;
                double soften=key.endsWith("shell")?smooth((t-.56)/.313):0;
                aside-=.419*cue;down-=.664*cue;nod*=.526;
                worry=.59-.34*soften;joy=.037+.421*soften;tired=.233;
            }
            case "leonid/one","leonid/other"->{
                a=Action.HAND;tilt=.171;lean=.062;joy=.176;worry=.397*cue;
                nod=-.848*arc(t,.391,.717,.99);aside-=.348*cue;
            }
            case "leonid/hem","leonid/carry"->{
                a=Action.SHOW;tilt=-.083;lean=.109;
                down-=.826*cue;joy=.197+.403*response;worry=.377*(1-response);
                nod*=.71;
            }
            case "alix/sew","leonid/saved","leonid/cut","leonid/answer"->{
                boolean rueful=key.endsWith("cut");
                a=Action.LAUGH;lean=-.068;tilt=.131;
                double levity=smooth((t-.34)/.39);
                joy=(rueful?.084:.371)+.552*levity;worry=rueful?.651-.251*levity:.048;
                down-=.477*cue;aside-=.389*cue;nod=.49*nod+.457*response*sin(ms*.023);
            }
            case "alix/late","leonid/late"->{
                boolean hurt=key.startsWith("alix");
                a=Action.FOLD;lean=-.131;joy=-.19;anger=hurt?.486*cue:.064;
                tired=.528;worry=.348+.337*response;nod*=.234;
                aside+=(hurt?.487:-.733)*response;down-=.716*response;
            }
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
            // Marigold. Kavi checks the stitches first, then watches the
            // person who recognised them. Her laugh stops short at the flood.
            case "kavi/cuff","kavi/edge","kavi/loose","elva/moon","remi/round"->{
                a=Action.SHOW;
                cue=arc(t,.042,.336,.704);
                down-=.711*cue;aside+=key.startsWith("kavi/")?.344*cue:-.249*cue;
                tilt=-.117;lean=.113;worry=.236+.346*cue;
                joy=.16+.161*response;nod=.634*nod-.658*response;
            }
            case "kavi/row","elva/how"->{
                a=Action.FOLD;
                anger=key.endsWith("how")?.37*cue:.046;
                tilt=-.143;worry=.312+.399*cue;aside+=.29*cue;
                lean=-.137;nod=-.61*cue;joy=.014;
            }
            case "kavi/tow","kavi/wait","elva/only"->{
                a=Action.HUSH;
                tilt=.061;anger=.169+.23*cue;joy=key.endsWith("tow")?.581*response:.04;
                nod=.391*sin(12*t)*cue;aside-=.47*cue;lean=-.086;
            }
            case "kavi/safe","kavi/bandage","elva/let","remi/steady","elva/last"->{
                a=Action.COVER;
                boolean secret=key.equals("remi/steady"),lost=key.equals("elva/last");
                cue=arc(t,0,secret?.278:.429,.994);
                worry=.27+(lost?.636:.458)*cue;
                tired=.14+.313*cue;joy=.073-.102*cue+(secret?.203:.091)*response;
                aside+=(secret?-.776:.287)*cue;down-=.786*cue;
                tilt=secret?.04:-.054;lean=.084;nod=.512*cue-.347*response;
            }
            case "kavi/find","kavi/test","elva/where","elva/pool","elva/due","elva/ready","elva/mine"->{
                a=Action.HAND;
                boolean ask=key.equals("elva/where");
                worry=ask?.531-.327*response:.108;
                joy=ask?.081+.284*response:.412+.229*response;
                down-=(ask?.544:.262)*cue;lean=.074;tilt=.098;
                nod=.751*nod-.261*response;
            }
            case "elva/away"->{
                a=Action.FOLD;
                cue=arc(t,.022,.566,.982);worry=.512+.21*response;joy=-.163;
                tired=.384;anger=.16+.424*cue;lean=-.154;
                aside-=.688*cue;down-=.363*response;tilt=-.091;nod*=.363;
            }
            case "elva/peace","remi/father","elva/breakfast","elva/braid","remi/private"->{
                a=Action.THANK;
                double ease=smooth((t-.159)/.697);
                joy=.07+.69*ease;worry=.617-.523*ease;down-=.651*(1-ease);
                cue=arc(t,.09,.582,.883);tilt=.106;lean=.061;nod=.703*cue;
            }
            case "elva/sleeve","elva/wrist","elva/blue","elva/hair","kavi/white","kavi/bird","elva/gold"->{
                a=Action.SHOW;
                boolean cuff=key.equals("elva/sleeve") || key.equals("elva/wrist");
                cue=arc(t,.052,.484,.872);joy=.426+.354*response;
                tilt=(cuff?.113:-.194)*cue;down-=cuff?.67*cue:-.225*cue;
                aside+=(key.startsWith("kavi/")?-.586:.626)*cue;nod*=.549;
            }
            case "elva/dye","kavi/shine","elva/turn","elva/four","remi/again","remi/back","remi/cold"->{
                a=Action.GREET;
                cue=arc(t,.01,.262,.767);joy=.592+.357*cue;tilt=.147;
                down+=.338*response;nod=-.61*cue+.658*response;lean=.083;
            }
            case "kavi/books","kavi/dance","remi/more","remi/seat","remi/supper","elva/wind",
                 "remi/paid","remi/lesson","remi/after","remi/heel","remi/fault"->{
                a=Action.LAUGH;
                boolean weary=key.equals("remi/seat");
                tired=weary?.638:.102;joy=(weary?.248:.432)+.397*response;
                tilt=-.123;nod=.4*nod+sin(ms*.016)*response*.518;
                down+=.302*cue;lean=weary?-.142:-.071;
            }
            case "remi/hand","remi/wait","remi/pass","remi/late","remi/still","remi/far","remi/quiet"->{
                a=Action.HUSH;
                joy=.139+.258*response;worry=.268-.129*response;lean=-.069;
                tilt=-.108;down-=.71*cue;nod*=.47;
            }
            case "remi/nose","remi/offer"->{
                a=Action.REACH;
                joy=.71+.161*cue;down-=.802*cue;tilt=.156;lean=.121;nod=.46*cue;
            }
            case "elva/wall"->{a=Action.COUNT;aside+=.59*cue;joy=.417;tilt=-.054;nod=.251*cue;}
            default->a=Action.LEAN;
        }
        if(!mine){
            boolean concerned=a==Action.COVER || a==Action.FOLD || a==Action.REACH;
            worry=concerned?.109+.713*response:worry*.6;anger*=.316;
            joy=concerned?.071:joy*(.226+.736*response);
            aside=-h/97.+.16*cue;down=v/81.-(concerned?.631:.136)*response;
            nod=arc(t,.595,.784,.907)-.36*arc(t,.763,.895,1);
            lean=concerned?.13:.061;tilt=seed%2==0?.114:-.082;
            if(key.startsWith("elva/") || key.startsWith("kavi/") || key.startsWith("remi/")){
                // These are the original festival positions, not appearances.
                boolean third=seed==5;
                double heard=third?arc(t,.202,.541,.766):seed==4?
                    arc(t,.348,.675,.877):arc(t,.521,.779,.974);
                nod=heard*(third?.43:.846);
                if(key.equals("remi/steady")){
                    worry=seed==4?.192+.659*heard:.121+.458*heard;
                    down-=seed==4?.316*heard:.093*heard;
                    joy=.07+.289*response;
                }else if(key.equals("elva/last") && third){
                    worry=.417+.359*heard;aside+=.526*heard;down-=.417*heard;
                }else if(key.equals("elva/turn") && third){
                    joy=.122+.646*heard;tired=.571;nod-=.423*response;
                }else if(key.equals("kavi/test") || key.equals("kavi/cuff")){
                    down-=.472*heard;tilt*=1.47;
                }
                response=heard;
            }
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
