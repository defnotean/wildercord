package dev.wildercord.aura.world;

/**
 * One server-authored practice clock. The low 26 bits hold the duration,
 * strength, available power and individual tempo for the current pass.
 * The rest is its start in game ticks. No wall-clock, entity age, client
 * accumulator or frame-to-frame state is needed to join a lesson.
 */
final class PracticeClock {
    private PracticeClock(){}
    private static final int SHIFT=26;

    // First step, turn between cuts, release into guard, length of wake.
    // A long preparation and a long follow-through need not go together.
    private record Style(float approach,float returnCut,float settle,float wake){}
    private static final Style[] HAND={
        new Style(-.31F,-.08F, .24F, .92F), // novice waits, then oversteps
        new Style( .19F,-.33F, .11F, .74F), // copyist checks the returning hand
        new Style(-.12F, .08F,-.18F,1.06F), // orchard
        new Style( .32F, .27F, .23F, .79F), // sprinter
        new Style(-.32F, .12F,-.29F,1.17F), // votary holds the finish
        new Style( .24F,-.12F, .33F, .87F), // runner
        new Style(-.35F,-.15F, .18F,1.16F), // sleeper
        new Style( .15F, .33F,-.08F,1.25F), // dancer carries the second turn
        new Style(-.17F, .03F, .15F, .75F), // herbalist
        new Style( .13F,-.23F,-.14F,1.21F), // wanderer
        new Style(-.23F,-.02F,-.05F,1.33F), // angler
        new Style( .08F,-.31F, .07F, .86F), // reader
        new Style( .19F, .17F,-.11F,1.27F), // intermediate
        new Style(-.13F, .28F,-.33F,1.09F), // inner
        new Style( .27F,-.25F, .22F, .83F), // ringer
        new Style(-.19F,-.29F,-.26F, .94F)  // sentinel
    };
    private static Style style(DiscipleForm form){return HAND[form.pupil().ordinal()];}
    static int tempo(int discipline,int caution){
        return Math.clamp((discipline*2-caution+100)*15/300,0,15);
    }
    static boolean valid(long value){
        int duration=(int)value&255;
        return duration>=44 && duration<=216 && strength(value)<=100 && power(value)<=100;
    }
    static long start(long value){return value>>SHIFT;}
    static int strength(long value){return (int)(value>>>8)&127;}
    private static int power(long value){return (int)(value>>>15)&127;}
    private static int accent(long value){return (int)(value>>>22)&15;}

    /** A worn-out pupil can take another breath between cuts. Even
     * on a short double cut, preserve room for both air sounds to lead
     * their own impacts and for the setup to precede the first one. */
    static int duration(DiscipleForm form,SchoolCadence school,int style,int strength,int effective){
        float fatigue=1-Math.clamp((effective+2F)/(strength+2F),.53F,1);
        float pace=1+(school.sweep-11)*.015F+(7.5F-style)*.004F+fatigue*.31F;
        if(!form.pupil().rank.student())pace-=Math.max(0,strength-DiscipleLife.initial(form.pupil()))*.003F;
        int min=45;
        for(int i=1;i<form.beats();i++)
            min=Math.max(min,(int)Math.ceil(16.25F/(form.hit(i)-form.hit(i-1))));
        return Math.clamp(Math.round(form.period(strength)*pace),min,216);
    }

    /** Change the clock at guard, never inside a throw. Keep the same
     * mark while the rate is unchanged. Long absences cost one modulus. */
    static long next(long value,long now,DiscipleForm form,int school,int accent,int strength,int power,int identity){
        if(valid(value)){
            if(strength(value)==strength && power(value)==power && accent(value)==accent)return value;
            if(Math.floorMod(now-start(value),(int)value&255)!=0)return value;
        }
        var cadence=SchoolCadence.of(MastersRules.schoolId(school));
        int period=duration(form,cadence,accent,strength,power);
        int shift=valid(value)?0:Math.floorMod(SectFriends.mix(identity+form.pupil().ordinal()*181L+school*57L),period);
        return ((now-shift)<<SHIFT)|((long)accent<<22)|(power<<15)|(strength<<8)|period;
    }

    /** At the common bow, start one whole phrase at the pupil’s own
     * speed. The spontaneous phase of solo practice stays outside class. */
    static long inClass(long start,DiscipleForm form,int school,int accent,int strength,int power){
        int period=duration(form,SchoolCadence.of(MastersRules.schoolId(school)),accent,strength,power);
        return (start<<SHIFT)|((long)accent<<22)|(power<<15)|(strength<<8)|period;
    }

    static DiscipleForm.Stroke sample(long value,long now,float partial,DiscipleForm form,int school){
        int duration=(int)value&255;
        float phase=(Math.floorMod(now-start(value),duration)+partial)/duration;
        float nearest=form.hit(0);
        for(int i=1;i<form.beats();i++)if(Math.abs(phase-form.hit(i))<Math.abs(phase-nearest))nearest=form.hit(i);
        int strength=strength(value);
        float power=form.progress(strength)*Math.clamp((power(value)+2F)/(strength+2F),.53F,1);
        return new DiscipleForm.Stroke(form,form.grade(strength),power,duration,phase,nearest,
            SchoolCadence.of(MastersRules.schoolId(school)),accent(value));
    }

    /** Ease into the same authored contacts through different gaits.
     * t²(1−t)² leaves both the position and speed alone at each key.
     * The bounded coefficient keeps time strictly increasing. */
    static float phrase(DiscipleForm.Stroke step,float phase){
        if(phase<=0 || phase>=1)return phase;
        var form=step.form();var school=step.cadence();
        var hand=style(form);
        float a=0,b=1;
        for(int i=0;i<form.beats();i++){
            float mark=form.hit(i);
            if(mark==phase)return phase;
            if(mark>phase){b=mark;break;}
            a=mark;
        }
        float drive=step.force(),pulse=(step.accent()-7.5F)*.015F;
        float bend=a==0?hand.approach+(.50F-school.chamber)*1.82F+pulse+.29F*(drive-.55F):
            b==1?hand.settle+(.95F-school.stop)*.31F-pulse*.51F-.21F*drive:
            hand.returnCut+(2.97F-school.cut)*.23F+pulse+.12F*drive;
        // The first heel attempt rushes the approach. On the return,
        // put the heel down before opening out. A wrist correction
        // changes the release and turn between strokes instead.
        bend+=switch(step.correction()){
            case CourtCoach.LIGHT_HEEL->a==0?.66F:-.16F;
            case CourtCoach.SET_HEEL->a==0?-.62F:.21F;
            case CourtCoach.OPEN_HAND->a==0?-.36F:.68F;
            case CourtCoach.SET_HAND->a==0?.18F:-.51F;
            default->0;
        };
        float t=(phase-a)/(b-a);
        return phase+(b-a)*Math.clamp(bend,-.8F,.8F)*4*t*t*(1-t)*(1-t);
    }

    static float reach(DiscipleForm.Stroke step,float phase){
        float d=1;
        for(int i=0;i<step.form().beats();i++)d=Math.min(d,Math.abs(phase-step.form().hit(i)));
        float drive=step.force();
        float attack=Math.max(0,1-d/(.20F-.075F*drive));
        float plant=attack*attack*(3-2*attack);
        float set=Math.min(1,Math.min(phase,1-phase)*9);
        // A new pupil pulls the cut in. An experienced one takes the
        // shoulders through the line, then recovers the same open guard.
        float change=switch(step.correction()){
            case CourtCoach.LIGHT_HEEL->-.14F*(1-plant);
            case CourtCoach.SET_HEEL->.083F*(1-plant);
            case CourtCoach.OPEN_HAND->-.18F*plant;
            case CourtCoach.SET_HAND->.07F*plant;
            default->0;
        };
        return Math.min(1,.79F+Math.max(0,set)*(.12F*drive+plant*(.06F+.03F*drive)+change));
    }
    static float wake(DiscipleForm.Stroke step){
        float wake=style(step.form()).wake*(.82F+.065F*step.cadence().cut);
        return switch(step.correction()){
            case CourtCoach.LIGHT_HEEL,CourtCoach.OPEN_HAND->wake*.77F;
            case CourtCoach.SET_HEEL,CourtCoach.SET_HAND->wake*1.1F;
            default->wake;
        };
    }
}
