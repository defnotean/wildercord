package dev.wildercord.combat;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** A boss action with a wind-up before each contact and an open recovery.
 * The origin of every field is fixed as its warning appears. A return
 * can remember the first mark even after a challenger has moved. */
public record EncounterPattern(String clip,int recovery,List<Beat> beats) {
    public enum Anchor { START, MARK, ARENA, FOOT, RETARGET }
    public enum Impulse { NONE, DRAW, LAUNCH, REPEL, LEFT, RIGHT, DROP }

    public record Beat(int warning,Anchor anchor,StrikeField field,double share,Impulse impulse,
                       double stepAcross,double stepAlong,String pose,@Nullable Omen omen) {
        public Beat {
            if(warning<8 || warning>100 || !Double.isFinite(share) || share<=0 || share>1.5
                    || !Double.isFinite(stepAcross+stepAlong) || Math.hypot(stepAcross,stepAlong)>warning*.48)
                throw new IllegalArgumentException("Invalid contact");
        }

        public Beat pass(double across,double along) {
            return new Beat(warning,anchor,field,share,impulse,across,along,pose,omen);
        }

        public Beat play(String pose,Omen omen) {
            return new Beat(warning,anchor,field,share,impulse,stepAcross,stepAlong,pose,omen);
        }
    }

    public static Beat beat(int ticks,Anchor anchor,StrikeField.Builder shape,double scale,Impulse impulse) {
        return new Beat(ticks,anchor,shape.build(),scale,impulse,0,0,"",null);
    }

    public static EncounterPattern action(String clip,int rest,Beat... hits) {
        return new EncounterPattern(clip,rest,List.of(hits));
    }

    public EncounterPattern {
        beats=List.copyOf(beats);
        if(clip.isEmpty() || beats.isEmpty() || beats.size()>6 || recovery<6
                || beats.stream().mapToDouble(Beat::share).sum()>2.45)
            throw new IllegalArgumentException(clip);
    }

    public int contact(int i) {
        int at=0;
        for(int k=0;k<=i;k++) at+=beats.get(k).warning();
        return at;
    }

    public int duration() { return contact(beats.size()-1)+recovery; }

    public int current(float age) {
        int index=0;
        while(index+1<beats.size() && age>=contact(index)) index++;
        return index;
    }

    /** Time within the repeated strike animation. Keep the recovery side
     * of the contact key as the following warning is raised. */
    private int visualBeat(float age) {
        int beat=0;
        while(beat+1<beats.size() && age>contact(beat)+2) beat++;
        return beat;
    }

    public String clip(float age) {
        String pose=beats.get(visualBeat(age)).pose();
        return pose.isEmpty()?clip:pose;
    }

    public float clipTime(float age) {
        int beat=visualBeat(age);
        int hit=contact(beat);
        float start=beat==0?0:contact(beat-1)+2;
        if(age>hit) return 1+(age-hit)/20F;
        return .06F+.94F*Math.clamp((age-start)/(hit-start),0,1);
    }

    public float weight(float age) {
        float rise=Math.clamp(age/3,0,1);
        float drop=Math.clamp((duration()-age)/4,0,1);
        for(int i=0;i<beats.size()-1;i++) {
            float gap=Math.abs(age-contact(i)-2);
            if(gap<1.99F) drop*=Math.min(1,gap/1.99F);
        }
        return Math.min(rise,drop);
    }
}
