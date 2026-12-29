package dev.wildercord.aura.world;

import dev.wildercord.aura.world.FenceSound.Cut;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;

/** A practice blade displaces air. Only a paired, confirmed crossing may
 * ring as a collision. Both use the clock of the visible practice clip. */
final class PracticeSound {
    private PracticeSound(){}
    record Shape(Cut opening,Cut answer,Cut prepare,float rate){}
    record Cue(Cut cut,float gain,float rate,boolean foot){}

    // The first and returning motions mirror the elevation, turn and step
    // in the corresponding form. Cloth and grip sounds precede the stroke.
    private static final Shape[] STYLE={
        new Shape(Cut.CUT,Cut.SWING,Cut.GRIP,.97F),     // Ember
        new Shape(Cut.RISE,Cut.THRUST,Cut.TURN,1.14F), // Gale
        new Shape(Cut.CUT,Cut.CUT,Cut.PLANT,.83F),     // Stone
        new Shape(Cut.THRUST,Cut.CUT,Cut.GRIP,1.07F),  // Rime
        new Shape(Cut.CUT,Cut.THRUST,Cut.PIVOT,1.16F), // Thunder
        new Shape(Cut.RISE,Cut.SWING,Cut.TURN,.93F),   // Verdant
        new Shape(Cut.THRUST,Cut.SWING,Cut.PIVOT,.84F),// Hollow
        new Shape(Cut.SWING,Cut.RISE,Cut.TURN,1.09F),  // Starlit
        new Shape(Cut.CUT,Cut.RISE,Cut.GRIP,.90F),     // Hourglass
        new Shape(Cut.RISE,Cut.CUT,Cut.PIVOT,1.02F),   // Crimson
        new Shape(Cut.SWING,Cut.RISE,Cut.TURN,.87F),   // Tide
        new Shape(Cut.CUT,Cut.THRUST,Cut.PLANT,.86F),  // Iron
        new Shape(Cut.SWING,Cut.SWING,Cut.PIVOT,.96F), // Dune
        new Shape(Cut.THRUST,Cut.RISE,Cut.TURN,1.02F), // Echo
        new Shape(Cut.RISE,Cut.CUT,Cut.GRIP,1.09F),    // Dawn
        new Shape(Cut.THRUST,Cut.THRUST,Cut.GRIP,1.16F)// Venom
    };

    // Peak energy measured in the local mono takes, in 20 Hz ticks.
    static int advance(Cut cue,float rate){
        return Math.round(switch(cue){
            case CUT->3.6F;
            case THRUST->3.2F;
            case SWING->2.8F;
            case RISE->5.7F;
            default->throw new IllegalArgumentException("Contact sound in a solo form");
        }/rate);
    }

    static Cue cue(int school,DiscipleForm.Stroke stroke){
        var shape=STYLE[school];
        boolean first=stroke.beat()==stroke.form().hit(0);
        Cut motion=first?shape.opening:shape.answer;
        int ticks=Math.round(stroke.beat()*stroke.duration())-Math.round(stroke.phase()*stroke.duration());
        float rate=Math.clamp(shape.rate+.113F*stroke.force()-.012F*stroke.grade()
            +(stroke.form().pupil().ordinal()%5-2)*.016F,.76F,1.24F);
        if(ticks==advance(motion,rate)){
            float gain=(motion==Cut.CUT?.33F:.48F)*(.74F+stroke.force()*.53F);
            return new Cue(motion,gain,rate,false);
        }
        if(first && ticks==Math.max(9,Math.round(stroke.duration()*.112F))){
            boolean foot=shape.prepare==Cut.PLANT || shape.prepare==Cut.PIVOT;
            return switch(stroke.correction()){
                case CourtCoach.LIGHT_HEEL->new Cue(Cut.PIVOT,.185F,rate+.025F,true);
                case CourtCoach.SET_HEEL->new Cue(Cut.PLANT,.235F,rate-.04F,true);
                case CourtCoach.OPEN_HAND->new Cue(Cut.LOOSE,.17F,rate+.044F,false);
                case CourtCoach.SET_HAND->new Cue(Cut.GRIP,.25F,rate-.022F,false);
                default->new Cue(shape.prepare,foot?.155F:.23F,rate-.016F,foot);
            };
        }
        return null;
    }

    static void step(ServerLevel world,SectMember pupil){
        var stroke=pupil.practice(0);
        var sound=cue(pupil.school(),stroke);
        if(sound==null)return;
        var p=pupil.position();
        if(sound.foot){
            var surface=pupil.getBlockStateOn().getSoundType();
            if(surface!=net.minecraft.world.level.block.SoundType.STONE){
                world.playSound(null,pupil.blockPosition(),surface.getStepSound(),SoundSource.NEUTRAL,
                    sound.gain,sound.rate);
                return;
            }
        }else{
            double facing=Math.toRadians(pupil.getYRot());
            p=p.add(-Math.sin(facing)*.53,pupil.getBbHeight()*.61,Math.cos(facing)*.53);
        }
        FenceSound.at(world,p,sound.cut,false,sound.gain,sound.rate);
    }
}
