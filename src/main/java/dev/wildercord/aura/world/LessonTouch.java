package dev.wildercord.aura.world;

import org.jspecify.annotations.Nullable;

/** A soft point on a visitor who hasn't raised a guard. Leave both
 * hands of the visitor alone. Carry the partner's checked stroke with
 * the current pass, above the cut, grade and level (bits zero to eight).
 * Only the first real touch can write it. A fresh pass clears it. */
public final class LessonTouch {
    private LessonTouch(){}
    private static final int SHIFT=9,MASK=0x7fff;

    /** During a paired lesson the student stands directly in front.
     * Ease the point past their sleeve at rest. Each school retains
     * its own weight, shoulders, feet, edge and free hand. */
    static GuardPose waiting(RoadForm.Figure pupil,GuardPose guard){
        return switch(FencingSchool.of(pupil.school())){
            case EMBER -> guard.lead(2,-5,-4,25,42,guard.edge());
            case STONE -> guard.lead(-1,-3,-3,20,78,guard.edge());
            case RIME -> guard.lead(2,-3,-4,32,27,guard.edge());
            case THUNDER -> guard.lead(2,-5,2,24,5,guard.edge());
            case HOLLOW -> guard.lead(-7,-1,-3,-97,23,guard.edge());
            case HOURGLASS -> guard.lead(-3,-6,-1,-35,85,guard.edge());
            case TIDE -> guard.lead(-7,-3,1,-80,14,guard.edge());
            case ECHO -> guard.lead(-7,1,-2,-86,57,guard.edge());
            case DAWN -> guard.lead(2,-4,-7,8,52,guard.edge());
            case VENOM -> guard.lead(4,-2,-5,21,11,guard.edge());
            default -> guard;
        };
    }

    private static boolean matches(int code,RoadForm form){
        return SectCompany.lesson(code) && form.actor.kind()==RoadForm.Kind.TEACHER && form.actor.practice()
            && (code&15)==form.cut.ordinal() && (code>>4&3)==form.actor.grade() && form.cut!=RoadForm.Cut.WAVE;
    }

    static int record(int code,RoadForm form,int tick,BladeSweep.@Nullable Touch hit){
        if(hit==null || !matches(code,form) || (code>>SHIFT&MASK)!=0 || !form.dangerous(tick)
                || !Double.isFinite(hit.t()) || hit.t()<0 || hit.t()>1)return code;
        return code|RoadRecovery.encode(tick,hit.t(),RoadRecovery.Stop.CHECK)<<SHIFT;
    }

    public static @Nullable RoadRecovery recovery(RoadForm form,int code){
        int signal=code>>SHIFT&MASK;
        if(signal==0 || !matches(code,form) || RoadRecovery.kind(signal)!=RoadRecovery.Stop.CHECK)return null;
        float time=RoadRecovery.time(signal);
        return time<form.launch || time>form.finish?null:new RoadRecovery(form,signal);
    }
}
