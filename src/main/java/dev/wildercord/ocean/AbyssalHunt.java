package dev.wildercord.ocean;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.ocean.DepthField.*;

/** Seven dives. The first target position is remembered throughout each
 * phrase. The later lantern and the closing mesh reveal a new centre only
 * when their own warnings start. Distances are blocks in three dimensions. */
public enum AbyssalHunt {
    HYDRO_BEAM(1,"hydro_beam",0x5dfaff,17,19,33),
    MAELSTROM(2,"maelstrom_spin",0x5798ff,19,22,36,50),
    BITE(3,"bite_lunge",0xfe5c87,16,15),
    LANTERN(4,"lantern_drop",0xffc358,18,20,33,49),
    NET(5,"ribbon_net",0xdc74fc,17,20,36),
    BREACH(6,"breach",0x51ffbc,22,23,38),
    WHIP(7,"tail_whip",0x87deff,14,16,29);

    private static final AbyssalHunt[][] ROTATIONS={
        {HYDRO_BEAM,BITE,LANTERN,WHIP,BITE,NET},
        {MAELSTROM,NET,BREACH,BITE,LANTERN,HYDRO_BEAM,WHIP},
        {BREACH,WHIP,MAELSTROM,NET,HYDRO_BEAM,BITE,LANTERN,NET,WHIP}
    };
    public final int id,color;
    public final String clip;
    private final int rest;
    private final int[] hits;

    AbyssalHunt(int id,String clip,int color,int rest,int... hits) {
        this.id=id;
        this.clip=clip;
        this.color=color;
        this.rest=rest;
        this.hits=hits;
    }

    public static @Nullable AbyssalHunt byId(int id) {
        return switch(id) {
            case 1 -> HYDRO_BEAM;
            case 2 -> MAELSTROM;
            case 3 -> BITE;
            case 4 -> LANTERN;
            case 5 -> NET;
            case 6 -> BREACH;
            case 7 -> WHIP;
            default -> null;
        };
    }

    public static AbyssalHunt choose(int phase,int completed,double range) {
        var cycle=ROTATIONS[Math.clamp(phase,1,3)-1];
        var next=cycle[Math.floorMod(completed,cycle.length)];
        if(next==BREACH && range>10.4) return LANTERN;
        if(next==BITE && range>10.9) return HYDRO_BEAM;
        if(next==WHIP && range>9.1) return LANTERN;
        return next;
    }

    public int count() { return hits.length; }
    public int impact(int beat) { return hits[beat]; }
    public int duration() { return hits[count()-1]+rest; }
    public int warning(int beat) { return hits[beat]-(beat==0?0:hits[beat-1]); }

    public float clipTime(float age) {
        int index=0;
        while(index+1<count() && age>hits[index]+3) index++;
        int hit=hits[index];
        if(age>hit) return 1+(age-hit)/20;
        float from=index==0?0:hits[index-1]+3;
        return Math.clamp((age-from)/(hit-from),0,1);
    }

    public float weight(float age) {
        float w=Math.clamp(Math.min(age/4,(duration()-age)/5),0,1);
        for(int i=0;i<count()-1;i++) w=Math.min(w,Math.abs(age-hits[i]-3)/2.9F);
        return w;
    }

    float damage(int beat) {
        return switch(this) {
            case HYDRO_BEAM -> OceanRules.THALASSOR_BEAM_DAMAGE*(beat==0?1:.75F);
            case MAELSTROM -> beat<2?6:10;
            case BITE -> (float)OceanRules.THALASSOR_MELEE_DAMAGE;
            case LANTERN -> beat==2?12:7;
            case NET -> beat==0?9:11;
            case BREACH -> beat==0?16:8;
            case WHIP -> beat==0?10:12;
        };
    }

    /** A fixed frame around the first line of sight. Avoid degeneracy
     * when a diver is above, below or directly inside the mouth. */
    public record Track(Vec3 mouth,Vec3 mark,Vec3 forward,Vec3 side,Vec3 vertical) {
        public static Track aim(Vec3 mouth,Vec3 mark) {
            var f=mark.subtract(mouth).normalize();
            if(f.lengthSqr()<.9) f=new Vec3(0,0,1);
            var s=new Vec3(0,1,0).cross(f).normalize();
            if(s.lengthSqr()<.9) s=new Vec3(1,0,0);
            return new Track(mouth,mark,f,s,f.cross(s).normalize());
        }

        Vec3 across(double u,double v) { return side.scale(u).add(vertical.scale(v)); }
        Vec3 point(double u,double v,double d) { return mouth.add(across(u,v)).add(forward.scale(d)); }
    }

    private static Volume ray(Track t,double u,double v,double r) {
        return new Tube(t.mouth,t.point(u,v,24),r);
    }

    private static Volume thread(Vec3 at,Track t,double u,double v,boolean horizontal) {
        var center=at.add(t.across(u,v));
        Vec3 end=(horizontal?t.side:t.vertical).scale(7.6);
        return new Tube(center.subtract(end),center.add(end),1.12);
    }

    public DepthField field(Track t,Vec3 latest,int i) {
        if(i<0 || i>=count()) throw new IllegalArgumentException("No such wave");
        return switch(this) {
            case HYDRO_BEAM -> i==0?new DepthField(ray(t,0,0,1.24))
                :new DepthField(ray(t,9.6,0,1),ray(t,-9.6,0,1));
            case MAELSTROM -> switch(i) {
                case 0 -> new DepthField(new Shell(t.mouth,10.6,OceanRules.THALASSOR_VORTEX_RADIUS));
                case 1 -> new DepthField(new Shell(t.mouth,5.4,11.2));
                default -> new DepthField(new Shell(t.mouth,0,6.16));
            };
            case BITE -> new DepthField(new Tube(t.mouth,t.point(0,0,10.92),2.15));
            case LANTERN -> switch(i) {
                case 0 -> new DepthField(new Shell(t.mark,0,2.53));
                case 1 -> new DepthField(new Shell(latest,0,2.38));
                default -> new DepthField(new Shell(t.mark,1.91,5.42));
            };
            case NET -> i==0
                ?new DepthField(thread(t.mark,t,-4.4,0,false),thread(t.mark,t,0,0,false),thread(t.mark,t,4.4,0,false))
                :new DepthField(thread(latest,t,0,-4.4,true),thread(latest,t,0,0,true),thread(latest,t,0,4.4,true));
            case BREACH -> i==0?new DepthField(new Tube(t.mark.add(0,-9,0),t.mark.add(0,8,0),2.29))
                :new DepthField(new Shell(t.mark,2.32,6.55));
            case WHIP -> {
                var mid=i==0?t.mouth:t.mouth.add(0,2.62,0);
                yield new DepthField(new Tube(mid.add(0,-1.16,0),mid.add(0,1.16,0),9.36));
            }
        };
    }
}
