package dev.wildercord.presentation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Per-rune choices for a cast, a moving projectile and the dispersal at a
 * collision. Coordinates are in the effect's own frame, positive Z forward.
 * Pure visual sampling — no level, random source, gameplay tick or network state.
 */
public record RuneMotion(String lead, Path flight, String fragment, Path dispersal,
                         int count, int period, int accent) {
    public enum Path {
        PLUME, SPIRAL, HELIX, WINGS, DRIFT, BURST, ORBIT, FALL, BOUNCE, LANCE,
        WAVE, SNAP, BLOOM, SHIELD, TIDE, ROOT, FAN, CROSS, RIFT, FLOCK,
        CLOCK, SIPHON, TETHER, CROWN, SHELL, QUAKE, SWARM, BRANCH, DRILL, SPLIT
    }
    public enum Stage { CAST, FLIGHT, IMPACT }
    public record Pose(float x, float y, float z, float rotation, float scale, float opacity) {}

    private static final double TAU = Math.PI*2;
    private static final Map<String,RuneMotion> RUNES = load();

    public static RuneMotion of(String id) {
        return id==null ? null : RUNES.get(id);
    }
    public static int size() { return RUNES.size(); }

    private static Map<String,RuneMotion> load() {
        var result = new HashMap<String,RuneMotion>();
        var file = RuneMotion.class.getResourceAsStream("/wildercord-motion.txt");
        try (var reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(file),StandardCharsets.UTF_8))) {
            for (String row; (row=reader.readLine())!=null;) {
                if (row.isBlank() || row.startsWith("#")) continue;
                String[] a = row.split(" ");
                if (a.length!=8) throw new IllegalArgumentException(row);
                String id = "wildercord:"+a[0];
                var part = new RuneMotion(a[1],Path.valueOf(a[2].toUpperCase(Locale.ROOT)),
                    a[3],Path.valueOf(a[4].toUpperCase(Locale.ROOT)),Integer.parseInt(a[5]),
                    Integer.parseInt(a[6]),Integer.parseInt(a[7],16));
                if (part.count<2 || part.count>8 || Math.abs(part.period)<6 || Math.abs(part.period)>40
                    || part.accent<0 || part.accent>0xFFFFFF || result.put(id,part)!=null)
                    throw new IllegalArgumentException(row);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return Map.copyOf(result);
    }

    /** Local animation phase wraps independently for each rune and each lane.
     * The cast draws inward and releases, the projectile loops, and the
     * impact visits the complete curve once and dies without wrapping. */
    public Pose sample(Stage stage,int index,float age,float progress) {
        if (index<0 || index>=count) throw new IndexOutOfBoundsException(index);
        double t=Math.clamp(progress,0,1);
        double lane=index/(double)count;
        double side=(index&1)==0?-1:1;
        double pair=((index/2)+.5)/((count+1)/2);
        double spread=2.0*index/(count-1)-1;
        double time=age/Math.abs(period), spin=TAU*age/period, phase=TAU*lane;
        double alpha=1, length=.43, angle=0, z=0;
        double q;
        if (stage==Stage.FLIGHT) {
            q=time+lane-Math.floor(time+lane);
        } else if (stage==Stage.CAST) {
            q=1-t*.85;
        } else {
            q=Math.clamp((t-.14*lane)*1.24,0,1);
        }
        double arc=Math.sin(Math.PI*q), tail=1-q;
        double a=phase+spin, ca=Math.cos(a), sa=Math.sin(a);
        double x=ca, y=sa;
        double flutter=Math.sin(phase*2+spin);
        Path path=stage==Stage.IMPACT ? dispersal : flight;
        switch(path) {
            case PLUME -> {
                x=spread*(.49+.57*q)+flutter*.18;
                y=q*1.83-.42;
                z=-q*.85;
                angle=-.26*flutter;
                length=.68-.38*q;
            }
            case SPIRAL -> {
                double r=.27+q*1.15;
                x*=r; y*=r; z=-q*1.35;
                angle=a;
            }
            case HELIX -> {
                double turn=spin+pair*TAU;
                x=side*.81*Math.cos(turn); y=side*.81*Math.sin(turn);
                z=1.18-pair*2.75;
                angle=turn+side*1.57;
            }
            case WINGS -> {
                double flap=Math.sin(spin-pair*1.55);
                x=side*(.56+pair*1.03);
                y=.29+pair*.89*flap;
                z=-pair*1.38;
                angle=side*(-1.04+.52*flap);
                length=.71-.23*pair;
            }
            case DRIFT -> {
                x=spread*1.12+.23*flutter;
                y=.72*sa+.56*q;
                z=ca*.69; angle=.78*flutter; length=.43+.08*ca;
            }
            case BURST -> {
                double r=.26+1.24*(1-tail*tail);
                x*=r; y*=r; z=side*q*.71;
                angle=a-Math.PI*.5; length=.69-.32*q;
            }
            case ORBIT -> {
                x=1.09*ca; y=.58*sa+.31*ca; z=.89*sa; angle=a;
            }
            case FALL -> {
                x=spread*1.21+.12*ca;
                y=1.32-2.46*q*q;
                z=.6*sa-.75*q; angle=Math.PI+.16*sa;
            }
            case BOUNCE -> {
                x=side*(.32+1.1*q);
                y=1.59*Math.abs(Math.sin(q*TAU))*tail-.46;
                z=pair-.51; angle=spin*side;
            }
            case LANCE -> {
                x=ca*(.25+q*.62); y=sa*(.25+q*.62);
                z=1.32-2.87*q; angle=a+Math.PI*.5; length=.65-.23*q;
            }
            case WAVE -> {
                x=spread*1.55;
                y=Math.sin(spin+spread*2.76)*.67;
                z=-1.09*q;
                angle=-1.2+.65*Math.cos(spin+spread*2.76);
            }
            case SNAP -> {
                x=side*(.54+pair*.66+.31*flutter); y=spread*.76+sa*.43;
                z=-pair; angle=side*(.54+q*1.02);
                length=.51+.21*arc;
            }
            case BLOOM -> {
                double r=.45+.79*arc;
                x=r*Math.cos(phase+.19*sa); y=r*Math.sin(phase+.19*sa);
                z=.89*arc-.35; angle=phase-Math.PI*.5;
                length=.31+.38*arc;
            }
            case SHIELD -> {
                x=Math.sin(spread*1.39)*1.36;
                y=side*.39+.19*sa;
                z=.78*Math.cos(spread*1.39);
                angle=-spread*.5; length=.61;
            }
            case TIDE -> {
                x=spread*1.34+.38*ca;
                y=.51*Math.cos(spread*2.14+spin)+.37*arc;
                z=sa*.67; angle=.39*sa; length=.64;
            }
            case ROOT -> {
                x=spread*1.21;
                y=-.74+q*(1.73-.68*Math.abs(spread));
                z=.39*ca;
                angle=-spread*.84; length=.39+.29*q;
            }
            case FAN -> {
                angle=-spread*1.27;
                x=-Math.sin(angle)*(.56+.91*q);
                y=Math.cos(angle)*(.56+.91*q)-.49;
                z=-.78*q;
            }
            case CROSS -> {
                x=side*(q*2.34-1.17);
                y=(index%4<2?1:-1)*(q*2.34-1.17);
                z=-.39*side; angle=-side*(index%4<2?.78:2.36);
                length=.67;
            }
            case RIFT -> {
                x=side*(.23+.55*arc); y=spread*1.32;
                z=.63*ca; angle=side*.38*sa;
                length=.53+.17*arc;
            }
            case FLOCK -> {
                x=side*(.31+pair*1.13); y=.34*sa+.38-pair*.81;
                z=.91-2.27*pair; angle=-side*(.35+.21*ca);
            }
            case CLOCK -> {
                x=Math.cos(phase)*1.2; y=Math.sin(phase)*1.2;
                angle=phase-Math.PI*.5;
                z=.24*ca; length=.34+.31*Math.max(0,ca);
                alpha=.54+.46*(ca*.5+.5);
            }
            case SIPHON -> {
                x*=1.45*tail+.18; y*=1.45*tail+.18;
                z=1.26*tail; angle=a+Math.PI*.5;
                length=.23+.39*tail;
            }
            case TETHER -> {
                x=side*.29*ca; y=.49*spread+.31*flutter;
                z=1.6-3.21*lane; angle=side*.79;
                if (stage!=Stage.FLIGHT) x+=spread*1.15;
            }
            case CROWN -> {
                x=ca*1.24; y=.67+.35*sa+.18*side;
                z=sa; angle=-.39*ca; length=.54+.11*side;
            }
            case SHELL -> {
                x=ca*Math.sqrt(1-spread*spread);
                y=spread; z=sa*Math.sqrt(1-spread*spread);
                angle=phase+spin;
            }
            case QUAKE -> {
                x=spread*(.49+1.21*q);
                y=-.72+arc*(.96+.35*side);
                z=.69*ca; angle=spread*1.2+side*q;
                length=.33+.38*arc;
            }
            case SWARM -> {
                x=.94*ca+.21*flutter; y=.75*Math.sin(spin*2+phase)+.43*ca;
                z=.87*flutter; angle=a+flutter; length=.35+.09*sa;
            }
            case BRANCH -> {
                x=side*(.43+pair*.96); y=pair*1.76-.67+.22*sa;
                z=pair*.83; angle=-side*(.72+pair*.37);
            }
            case DRILL -> {
                x*=.24+q*1.07; y*=.24+q*1.07;
                z=.9-2.45*q; angle=a+q*2;
                length=.24+.39*q;
            }
            case SPLIT -> {
                x=side*(.42+q*1.1);
                y=(pair-.5)*1.57+.25*sa;
                z=.38-1.59*q; angle=-side*(1.28+.26*pair);
            }
        }

        if (stage==Stage.CAST) {
            double radius=1.37-.56*t;
            x*=radius; y*=radius; z*=.57;
            alpha*=.48+.52*Math.sin(Math.PI*t);
        } else if (stage==Stage.IMPACT) {
            double radius=.45+1.15*(1-tail*tail);
            x*=radius; y*=radius; z*=.88;
            length*=.54+.58*arc;
            alpha*=Math.min(1,tail*3);
        } else {
            // Hide the seam on paths that jump back to their origin.
            if (switch(path) {
                case PLUME, SPIRAL, BURST, FALL, BOUNCE, LANCE, WAVE, SNAP, ROOT, FAN, CROSS,
                     SIPHON, QUAKE, DRILL, SPLIT -> true;
                default -> false;
            }) alpha*=Math.min(1,arc*2.9);
        }
        return new Pose((float)x,(float)y,(float)z,(float)angle,(float)length,(float)alpha);
    }
}
