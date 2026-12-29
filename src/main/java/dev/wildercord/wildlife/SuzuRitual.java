package dev.wildercord.wildlife;

import java.util.UUID;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.wildlife.ShrineCatRules.Variant;

/** One voluntary response from one keeper. The player can always walk
 * away. A long step or cutting through Kuro cannot finish his game. */
final class SuzuRitual {
    final UUID cat;
    final Variant who;
    final long began;
    final int hold;
    private long since=-1;
    private boolean cancelled;
    private Vec3 last;
    private double arc;
    SuzuRitual(UUID cat,Variant who,long now,int patience,boolean familiar){
        this.cat=cat;this.who=who;began=now;
        hold=switch(who){
            case YUKI->20;case ODIE->42;case FREYA->0;case KURO->18;
        }+(familiar?-5:0)+Math.clamp((patience-50)/9,-5,5);
    }
    void cancel(){cancelled=true;}
    boolean live(long now){return !cancelled && now>=began && now-began<=240;}
    boolean answer(long now,Vec3 relative,boolean still,boolean gaze,boolean empty,
                   boolean crouched,boolean bell){
        if(!live(now))return false;
        double range=relative.lengthSqr();
        if(who==Variant.FREYA)return bell && range<=16;
        if(who==Variant.KURO){
            var flat=relative.multiply(1,0,1);
            if(flat.lengthSqr()<.81 || flat.lengthSqr()>14 || last!=null && last.distanceToSqr(flat)>3.61){
                last=null;arc=0;since=-1;
                return false;
            }
            if(last==null)since=now;
            else{
                double angle=atan2(last.x*flat.z-last.z*flat.x,last.dot(flat));
                if(abs(angle)>.95){arc=0;since=now;}
                else arc+=angle;
            }
            last=flat;
            return abs(arc)>=PI*.57 && now-since>=hold;
        }
        boolean quiet=still && (who==Variant.YUKI?range<=4 && empty && gaze:crouched && range<=6.25);
        if(!quiet){since=-1;return false;}
        if(since<0)since=now;
        return now-since>=hold;
    }
    String invitation(){
        return switch(who){
            case YUKI->"Yuki lifts her whiskers. Look at her quietly, up close, with an empty hand.";
            case ODIE->"Odie leaves a warm space beside him. Crouch quietly there for a couple of breaths.";
            case FREYA->"Freya tips her bell. Answer with your Suzu in the air, standing up.";
            case KURO->"Kuro flicks his tail. Walk a slow half-circle around him, a few steps away.";
        };
    }
    String greeting(boolean familiar){
        return switch(who){
            case YUKI->familiar?"Yuki greets the empty hand before you can quite hold it still.":
                "Yuki takes one long sniff, then tilts her cheek into the space beneath your hand.";
            case ODIE->familiar?"Odie starts kneading as soon as you settle into your old spot.":
                "Odie makes a small pair of hollows with his paws. His purr slows as you settle beside him.";
            case FREYA->familiar?"Freya knows your answer. This time she leaves exactly one beat for it.":
                "Your note fades. Freya's little bell rings once, very softly, in reply.";
            case KURO->familiar?"Kuro is already looking where you'll finish. He remembers this game.":
                "Kuro follows the arc with his good ear. His tail turns a smaller circle at your feet.";
        };
    }
}
