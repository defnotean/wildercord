package dev.wildercord.combat;

import java.util.ArrayList;
import java.util.List;

/**
 * Feet, measured in blocks across and along a committed attack. A deployment
 * freezes these numbers before the tell. Its renderer uses the same list as
 * the hit test. Intersections count only once, and rings have real safe cores.
 */
public record StrikeField(List<Area> areas) {
    public enum Height { FLOOR, FULL, HIGH }

    public static final class Builder {
        private final List<Area> list = new ArrayList<>();
        private Height height=Height.FULL;

        public Builder floor() { height=Height.FLOOR; return this; }
        public Builder high() { height=Height.HIGH; return this; }
        public Builder full() { height=Height.FULL; return this; }

        public Builder line(double x, double z, double endX, double endZ, double width) {
            list.add(new Lane(height,x,z,endX,endZ,width));
            return this;
        }

        /** Clockwise angle from the forward direction, in degrees. */
        public Builder spokes(double x,double z,int count,double start,double gap,double length,double width) {
            if (count<=0 || count>12 || gap<0 || gap>=length) throw new IllegalArgumentException("spokes");
            for (int i=0;i<count;i++) {
                double a=Math.toRadians(start+360.0*i/count);
                double dx=Math.sin(a), dz=Math.cos(a);
                line(x+dx*gap,z+dz*gap,x+dx*length,z+dz*length,width);
            }
            return this;
        }

        /** Angles follow the same convention as spokes. */
        public Builder fan(double x,double z,double angle,double inner,double outer,double halfDegrees) {
            list.add(new Fan(height,x,z,angle,inner,outer,halfDegrees));
            return this;
        }

        public Builder circle(double x,double z,double radius) {
            return ring(x,z,0,radius);
        }

        public Builder ring(double x,double z,double inner,double outer) {
            list.add(new Band(height,x,z,inner,outer));
            return this;
        }

        public StrikeField build() { return new StrikeField(list); }
    }

    public static Builder draw() { return new Builder(); }

    public StrikeField {
        areas=List.copyOf(areas);
        if (areas.isEmpty() || areas.size()>16) throw new IllegalArgumentException("Strike count");
    }

    public sealed interface Area permits Band, Lane, Fan {
        Height height();
        boolean contains(double x,double z);
    }

    public record Band(Height height,double x,double z,double inner,double outer) implements Area {
        public Band {
            if (height==null || !Double.isFinite(x+z+inner+outer) || inner<0 || outer<=inner)
                throw new IllegalArgumentException("Ring");
        }
        public boolean contains(double px,double pz) {
            double d=(px-x)*(px-x)+(pz-z)*(pz-z);
            return d>=inner*inner && d<=outer*outer;
        }
    }

    public record Fan(Height height,double x,double z,double angle,double inner,double outer,double halfDegrees) implements Area {
        public Fan {
            if(height==null || !Double.isFinite(x+z+angle+inner+outer+halfDegrees) || inner<0 || outer<=inner
                    || halfDegrees<=0 || halfDegrees>180) throw new IllegalArgumentException("Fan");
        }
        public double across() { return Math.sin(Math.toRadians(angle)); }
        public double along() { return Math.cos(Math.toRadians(angle)); }
        public boolean contains(double px,double pz) {
            double dx=px-x,dz=pz-z;
            double r=Math.hypot(dx,dz);
            return r>=inner && r<=outer && dx*across()+dz*along()+1e-9>=r*Math.cos(Math.toRadians(halfDegrees));
        }
    }

    /** Flat caps, with half-width on either side of the centre line. */
    public record Lane(Height height,double x,double z,double endX,double endZ,double width) implements Area {
        public Lane {
            if (height==null || !Double.isFinite(x+z+endX+endZ+width) || width<=0 || Math.hypot(endX-x,endZ-z)<.01)
                throw new IllegalArgumentException("Lane");
        }
        public boolean contains(double px,double pz) {
            double dx=endX-x,dz=endZ-z,d=dx*dx+dz*dz;
            double forward=(px-x)*dx+(pz-z)*dz;
            if (forward<0 || forward>d) return false;
            double side=(px-x)*dz-(pz-z)*dx;
            return side*side<=width*width*d;
        }
    }

    public boolean hits(double x,double z,double feet,boolean crouching) {
        if (!Double.isFinite(x+z+feet) || feet< -1.35 || feet>2.5) return false;
        for (var area : areas) {
            if (area.height()==Height.FLOOR && feet>.62) continue;
            if (area.height()==Height.HIGH && (feet<-.3 || crouching && feet<.21)) continue;
            if (area.contains(x,z)) return true;
        }
        return false;
    }
}
