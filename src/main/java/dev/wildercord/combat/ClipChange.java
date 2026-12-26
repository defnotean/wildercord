package dev.wildercord.combat;

import java.util.Objects;

/** Presentation timeline for one actor. A restart of the same swing
 * needs the same handoff as a change of move. No server state or entity
 * references are retained here, nor a chain of earlier blends. */
public final class ClipChange {
    public record Frame(float age,boolean walk,String clip,float sec,float weight){}
    public record From(Frame previous,float amount){}
    private Frame shown,held;
    private float change;

    public From advance(float age,boolean moving,String clip,float seconds,float weight){
        var current=new Frame(age,moving,clip,seconds,weight);
        if(shown==null || age<shown.age || age-shown.age>4)held=null;
        else if(!Objects.equals(shown.clip,clip) || seconds<shown.sec-.075F
                || (clip==null && moving!=shown.walk)){
            held=shown;
            change=age;
        }
        shown=current;
        if(held==null)return null;
        float mix=Math.clamp((age-change)/2.5F,0,1);
        // The contact key on a timed strike must stay on the damage tick,
        // even after a short warning or a dropped render frame.
        if(clip!=null && !clip.equals("die"))
            mix=Math.max(mix,Math.clamp((seconds-.6F)/.36F,0,1));
        if(mix>=1){
            held=null;
            return null;
        }
        return new From(held,mix*mix*(3-2*mix));
    }
}
