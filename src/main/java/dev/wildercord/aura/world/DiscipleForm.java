package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;

/** The same beat positions drive the limb clips, cutting edge, effects,
 * hunt and a visitor's practice. A stroke is not a loop of particles.
 * The two pairs study on a common clock and keep their answering beats. */
public final class DiscipleForm {
    private static final Map<SectCast,DiscipleForm> ROLL=load();

    private static Map<SectCast,DiscipleForm> load(){
        var result=new EnumMap<SectCast,DiscipleForm>(SectCast.class);
        try(var stream=DiscipleForm.class.getResourceAsStream("/assets/wildercord/rigs/disciple_forms.json")){
            if(stream==null)throw new IllegalStateException("No practice times");
            var json=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            for(SectCast pupil:SectCast.ROLL){
                if(!pupil.rank.sword())continue;
                var form=json.getAsJsonObject(pupil.rig());
                var beats=form.getAsJsonArray("beats");
                float[] cuts=new float[beats.size()];
                for(int i=0;i<cuts.length;i++)cuts[i]=beats.get(i).getAsFloat();
                result.put(pupil,new DiscipleForm(pupil,form.get("period").getAsInt(),cuts));
            }
        }catch(IOException failure){
            throw new IllegalStateException("Reading the practice rolls",failure);
        }
        return Map.copyOf(result);
    }

    public static DiscipleForm of(SectCast person){
        return ROLL.getOrDefault(person,ROLL.get(SectCast.NOVICE));
    }

    /** Seatless and old summoned roles have the same fallback in the
     * renderer and the server's practice clock. */
    public static DiscipleForm of(SectCast person,SectRole role){
        if(person.rank==role)return of(person);
        return of(switch(role){
            case OUTER -> SectCast.COPYIST;
            case INTERMEDIATE -> SectCast.INTERMEDIATE;
            case INNER -> SectCast.INNER;
            default -> SectCast.NOVICE;
        });
    }

    private final SectCast pupil;
    private final float[] cuts;
    private final int period;
    private DiscipleForm(SectCast pupil,int period,float[] cuts){
        this.pupil=pupil;
        this.period=period;
        this.cuts=cuts;
    }

    public SectCast pupil(){return pupil;}
    public int beats(){return cuts.length;}
    public float hit(int index){return cuts[index];}

    /** Office is permanent. A novice can earn steel under their own
     * name without displacing a more senior member of the school. */
    public int grade(int strength){
        int growth=Math.max(0,strength-DiscipleLife.initial(pupil));
        int rank=pupil.rank.ordinal();
        return Math.min(3,rank+(growth>=26?3:growth>=15?2:growth>=6?1:0));
    }

    public float progress(int strength){
        int delta=Math.max(0,strength-DiscipleLife.initial(pupil));
        return Math.clamp(.032F+.142F*pupil.rank.ordinal()+.0042F*strength+.018F*delta,0,1);
    }

    public int period(int strength){
        if(!pupil.rank.student())return period;
        return Math.round(period*(1.14F-.55F*progress(strength)));
    }

    public record Stroke(DiscipleForm form,int grade,float force,int duration,float phase,float beat,
                         SchoolCadence cadence,int accent,int correction){
        public Stroke(DiscipleForm form,int grade,float force,int duration,float phase,float beat,SchoolCadence cadence,int accent){
            this(form,grade,force,duration,phase,beat,cadence,accent,0);
        }
        Stroke coached(int motion){
            return motion==0?this:new Stroke(form,grade,force,duration,phase,beat,cadence,accent,motion);
        }
        // Fixed recital clocks keep their existing cycle.
        public Stroke(DiscipleForm form,int grade,float force,int duration,float phase,float beat){
            this(form,grade,force,duration,phase,beat,SchoolCadence.EMBER,-1);
        }
        public String clip(String school){return PracticeAdjustment.clip("form_"+school,correction);}
        public float offset(){return (phase-beat)*duration;}
        public float seconds(float earlier){
            float t=phase-earlier/duration;
            return form.warp(accent<0?t:PracticeClock.phrase(this,t),force)*4.8F;
        }
        public float weight(){return weight(0);}
        public float weight(float earlier){
            return accent<0?.78F+.22F*force:PracticeClock.reach(this,phase-earlier/duration);
        }
        public float wake(){return accent<0?1:PracticeClock.wake(this);}
    }

    /** Earlier plant, fast finish and increasingly decisive stop. The
     * warp is continuous, monotone and fixes both the beat and endpoints.
     * More advanced pairs finish the strike in less time without losing
     * the exact instant of the reply on the other side of the dais. */
    public float warp(float phase,float force){
        for(float beat:cuts){
            float d=phase-beat;
            float width=d<0?.116F:.095F;
            float u=Math.abs(d)/width;
            if(u>=1)continue;
            float factor=(2.72F*force-.44F)*(1-u)*(1-u);
            return phase+factor*d;
        }
        return phase;
    }

    public Stroke sample(long time,float partial,int strength,int effective){
        int n=period(strength);
        int shift=pupil.rank.student()?pupil.ordinal()*37:0;
        float phase=(Math.floorMod(time+shift,n)+partial)/n;
        float nearest=cuts[0];
        for(float cut:cuts)if(Math.abs(phase-cut)<Math.abs(phase-nearest))nearest=cut;
        float discipline=progress(strength);
        float form=discipline*Math.clamp((effective+2F)/(strength+2F),.53F,1);
        return new Stroke(this,grade(strength),form,n,phase,nearest);
    }
}
