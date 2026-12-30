package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import org.joml.Vector3f;

import static dev.wildercord.client.oathhold.SpeakingPose.Action;
import static java.lang.Math.*;

/** In the pause on the marks, the weapon stays on the outside. Only the
 * free hand marks a beat, asks for the next pass, or shows where to look.
 * The same recording has separate directions for each end of the exchange. */
final class PracticeGesture {
    private PracticeGesture(){}

    private static double smooth(double x){
        var n=clamp(x,0,1);
        return n*n*(3-2*n);
    }
    private static double at(double t,double centre,double spread){
        return smooth(1-abs(t-centre)/spread);
    }

    static SpeakingPose waitForPartner(int seat,double ticks){
        double breath=sin(ticks*.087+seat*4.46);
        return new SpeakingPose(Speech.Mouth.CLOSED,Action.WAIT,.84,.052*breath,0,
            .128,.043,0,.067,0,0,.031*(seat%2==0?1:-1),.016*breath,0,.009*breath,.02);
    }

    static SpeakingPose speak(Speech.Line line,int ms,boolean mine,double h,double v,int seat){
        var key=line.key().substring(line.key().indexOf('/')+1);
        double t=clamp(ms/(double)line.duration(),0,1);
        double mix=smooth(ms/178.)*smooth((line.duration()-ms)/208.);
        double arc=at(t,.394,.39),answer=at(t,.709,.27);
        double tilt=(seat%2==0?.072:-.065);
        double nod=at(t,.31,.17)-.48*at(t,.446,.134);
        double aside=-h/95,down=v/95,forward=.033,joy=.161,worry=.081,tired=.028,anger=0;
        double effort=switch(seat){case 12->.861;case 14->1;case 15->.651;default->.763;};
        Action action;
        switch(key){
            case "ask","bold","guard"->{
                action=key.equals("guard")?Action.SHOW:Action.GREET;
                joy=key.equals("bold")?.593+.335*answer:.183+.156*answer;
                forward=.069;tilt*=1.77;nod=-.573*answer;
                arc=at(t,key.equals("ask")?.703:.418,.286);
            }
            case "friend","yes","dare","respect"->{
                action=key.equals("dare")?Action.LEAN:Action.HAND;
                arc=at(t,.31,.251);nod*=1.19;
                forward=key.equals("respect")?-.034:.104;
                joy=key.equals("friend")?.519+.413*arc:.269+.133*answer;
            }
            case "wary"->{
                action=Action.FOLD;joy=-.198;worry=.386;anger=.276+.346*answer;
                aside+=.57*answer;forward=-.108;tilt*=.3;nod*=.21;
            }
            case "tired","stop","rest","hurt"->{
                action=key.equals("stop")?Action.GREET:Action.FOLD;
                forward=.131*arc;down-=.503*arc;joy=key.equals("rest")?.313:-.09;
                tired=.541+.369*arc;worry=key.equals("hurt")?.731:.227;
                nod=.431*answer;tilt*=1.31;
            }
            case "press","forward","step","pass","turn","heel","belt"->{
                action=seat==14 && (key.equals("press") || key.equals("step"))?Action.COUNT:Action.POINT;
                aside+=.492*arc;down-=.623*arc;forward=.068;
                if(action==Action.COUNT){
                    arc=at(t,.108,.105)+.81*at(t,.274,.135)+.571*at(t,.449,.127);
                    nod=arc*.69;
                }else nod-=.532*answer;
            }
            case "counter","hand","tuck","wrist","notice","cover","bend","low","light"->{
                action=Action.SHOW;
                arc=at(t,.474,.454);aside-=.443*arc;down-=.71*arc;
                forward=.102;joy=.208+.236*answer;tilt*=-1.1;
            }
            case "rise"->{
                action=Action.REACH;
                forward=.151;worry=.467+.317*answer;joy=-.029;down-=.452*arc;tilt*=2;
            }
            case "false","sleeve","chase"->{
                action=Action.LAUGH;joy=.558+.357*arc;
                forward=-.063;nod=.613*arc*sin(t*25);tilt*=1.87;aside+=.312*answer;
            }
            default->{
                // Requests for initiative. Check one's own grip, then look up.
                action=Action.HAND;
                forward=.137*answer;aside-=.321*arc;down-=.583*arc;nod=-.753*answer;
                worry=.286*(1-t);joy=.212+.257*answer;
            }
        }
        if(!mine){
            boolean refused=key.equals("wary") || key.equals("tired") || key.equals("hurt");
            boolean demo=action==Action.SHOW || action==Action.POINT || action==Action.COUNT;
            double look=at(t,seat==15?.684:.528,.323);
            boolean concerned=refused || action==Action.REACH || action==Action.FOLD;
            // Follow a demonstration first. A response comes after the cue.
            aside=-h/94+(demo?(action==Action.SHOW?.504:-.439):.132)*look;
            down=v/96-(demo?.712:concerned?.415:.127)*look;
            worry=concerned?.291+.431*look:.091;anger=0;tired=.049;
            joy=concerned?.023:joy*(.21+.779*answer);
            nod=(refused?.287:.804)*at(t,seat==14?.693:.827,.164);
            tilt=(seat%2==0?-.074:.11)*look;
            forward=refused?-.092:demo?.106:.052;
            action=concerned?Action.LISTEN:Action.WAIT;
            arc=refused?.046:.392*look;
        }
        arc*=effort;
        return new SpeakingPose(mine?line.mouth(ms):Speech.Mouth.CLOSED,action,mix,arc,answer,joy,worry,anger,
            tired,clamp(aside,-1,1),clamp(down,-1,1),tilt,nod,
            -toRadians(h)*.79+.157*aside,toRadians(v)-.141*nod+.251*down,forward+.033*arc);
    }

    static float show(SpeakingPose pose){
        return pose.action()==Action.SHOW?(float)(pose.cue()*pose.mix()):0;
    }
    static Vector3f aim(SpeakingPose p,int seat,int side){
        float point=show(p);
        float ease=(float)(p.cue()*p.mix());
        if(side>0){
            // Deliberately keep the steel outside the two bodies. The tip
            // lifts with the wrist only during a demonstration.
            return new Vector3f(6.14F+.21F*(seat-12)-1.193F*point,
                14.631F+3.57F*point+.343F*ease,-2.22F-3.991F*point);
        }
        Vector3f start=new Vector3f(-6.47F,13.91F,-1.86F);
        Vector3f goal=switch(p.action()){
            case SHOW->new Vector3f(.526F,17.207F,-6.091F);
            case GREET->new Vector3f(-6.29F,23.412F,-7.53F);
            case COUNT->new Vector3f(-4.194F,20.15F+2.74F*ease,-7.11F);
            case POINT->new Vector3f(-9.264F,14.782F,-6.313F);
            case HAND->new Vector3f(-1.262F,20.791F,-5.431F);
            case FOLD->new Vector3f(1.148F,17.293F,-5.847F);
            case REACH,LISTEN->new Vector3f(-3.91F,17.92F,-8.233F);
            case LAUGH->new Vector3f(-2.19F,23.162F,-5.413F);
            default->new Vector3f(-5.71F,16.41F,-3.428F);
        };
        return start.lerp(goal,clamp(ease*1.46F,0,1));
    }
}
