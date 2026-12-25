package dev.wildercord.trials;

import dev.wildercord.aura.world.BladeSweep;
import dev.wildercord.aura.world.OathSteel;
import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A single clock for the attack, its advance image and the server steel.
 * The entire windup and recovery are inert. The two heads travel along
 * very different paths. A player can pass under or inside the halberd. */
public enum TrialStroke {
    HAMMER("kharvok","anvil_shatter",KharvokRules.SHATTER_TELL_TICKS,
        KharvokRules.SHATTER_ACTIVE_END_TICKS,KharvokRules.SHATTER_DURATION_TICKS,
        .80F,1.05F,2.50F,2.65F,3.5F,Omen.ANVIL,0xff882d),
    HALBERD("vaelkhor","halberd_cleave",VaelkhorRules.CLEAVE_TELL_TICKS,
        VaelkhorRules.CLEAVE_ACTIVE_END_TICKS,VaelkhorRules.CLEAVE_DURATION_TICKS,
        .79F,1.19F,1.68F,3.32F,3.0F,Omen.GILT,0xffd467);

    public static final String EDGE="edge";
    public final String clip;
    public final int tell,through,duration,light;
    public final Omen sign;
    private final String model;
    private final float ready,arrest,rest,standOff,drive;

    TrialStroke(String model,String clip,int tell,int through,int duration,float ready,float arrest,
                float rest,float standOff,float drive,Omen sign,int light) {
        this.model=model;
        this.clip=clip;
        this.tell=tell;
        this.through=through;
        this.duration=duration;
        this.ready=ready;
        this.arrest=arrest;
        this.rest=rest;
        this.standOff=standOff;
        this.drive=drive;
        this.sign=sign;
        this.light=light;
    }

    public String action(){return "animation."+model+"."+clip;}
    public boolean armed(int age){return age>tell && age<=through;}

    public float time(float ticks){
        float t=Mth.clamp(ticks,0,duration);
        if(t<=tell)return ready*t/tell;
        if(t<=through)return Mth.lerp((t-tell)/(through-tell),ready,arrest);
        return Mth.lerp((t-through)/(duration-through),arrest,rest);
    }
    /** A solid object can catch the blade. Check the approach to the
     * active frames as well, so a blade never emerges on the far side. */
    int limit(Vec3 start,float yaw,float stride,int first,List<net.minecraft.world.phys.AABB> obstacles){
        if(obstacles.isEmpty())return through;
        var forward=dev.wildercord.aura.world.OathForm.direction(yaw).forward();
        for(int tick=Math.max(first,tell-3);tick<=through;tick++){
            double before=travel(tick-1,stride);
            Vec3 at=start.add(forward.scale(before));
            Vec3 delta=forward.scale(travel(tick,stride)-before);
            var pass=steel().sweep(2,EDGE,yaw,time(tick-1),time(tick),delta);
            for(var box:obstacles)if(pass.hits(at,box))return tick-1;
        }
        return through;
    }

    public float recoil(float ticks,int limit){
        if(limit>=through || ticks<=limit)return ticks;
        float t=Mth.clamp((ticks-limit)/9,0,1);
        return Math.max(0,limit*(1-t*t*(3-2*t))-1.8F*Mth.sin(t*2*Mth.PI));
    }

    public float weight(float ticks){
        return Mth.clamp(Math.min(ticks/3,(duration-ticks)/4),0,1);
    }
    public float future(float ticks){
        float phase=Mth.clamp(ticks/tell,0,1);
        // Finish the predicted downswing with the hammer planted.
        // Show the halberd crossing the centre, then going past it.
        return Mth.lerp(.18F+phase*(this==HAMMER?.66F:.62F),(float)tell,(float)through);
    }
    public float reach(double separation){
        return Math.clamp((float)separation-standOff,0,4.25F);
    }
    public double travel(float ticks,float stride){
        double u=Mth.clamp((ticks-tell)/drive,0,1);
        return stride*u*u*(3-2*u);
    }

    /** This aftershock activates separately after a second warning.
     * Only a thin layer of floor breaks. No part of it is a melee hit. */
    static final StrikeField CRACK=StrikeField.draw().floor()
        .line(-3.95,2.32,3.95,2.32,.67).line(0,.88,0,7.15,.67).build();

    private static final class Geometry {
        static final OathSteel HAMMER=TrialStroke.HAMMER.load();
        static final OathSteel HALBERD=TrialStroke.HALBERD.load();
    }

    private OathSteel load(){
        return new OathSteel("trials",model,i->clip,Map.of(2,List.of(EDGE)));
    }
    private OathSteel steel(){return this==HAMMER?Geometry.HAMMER:Geometry.HALBERD;}
    Vec3 tip(float yaw,float ticks){return steel().leading(2,EDGE,yaw,time(ticks));}

    BladeSweep sweep(int age,float yaw,Vec3 step){
        if(!armed(age))throw new IllegalArgumentException("Inert weapon");
        return steel().sweep(2,EDGE,yaw,time(age-1),time(age),step);
    }
}
