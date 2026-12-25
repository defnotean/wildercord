package dev.wildercord.combat;

import dev.wildercord.content.LightOption;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/**
 * Bounded sampling of the dangerous surface. Samples are offsets from a
 * double precision origin. The camera and the server never advance this
 * pattern. Random-looking variation comes from the same sequence each time.
 */
public final class OmenScatter {
    private OmenScatter() {}

    /** Half size of the floor print, heading in radians and distance
     * through the wave. Boundary samples get the strongest silhouette. */
    public record Site(Vec3 position,float half,float angle,float phase,boolean edge) {}

    private static final double TAU=Math.PI*2;
    private static final double GOLDEN=2.399963229728653;
    private static final Vec3 UP=new Vec3(0,1,0),EAST=new Vec3(1,0,0);

    public static List<Site> sites(LightOption packet,int limit) {
        if(!Omen.valid(packet)) return List.of();
        int max=Math.clamp(limit,12,256);
        var result=new ArrayList<Site>();
        if(packet.stretch()) {
            var axis=new Vec3(packet.a(),packet.b(),packet.c());
            if(packet.volume() && Omen.material(packet)==Omen.JAWS) jaw(result,axis,packet.width(),max);
            else if(packet.volume()) tube(result,axis,packet.width(),max);
            else path(result,axis,packet.width(),max);
        } else if(packet.volume()) shell(result,packet.a(),packet.width(),max);
        else if(packet.c()<0) band(result,packet.a(),packet.width(),max,packet.b(),Math.min(Math.PI,-packet.c()));
        else band(result,packet.a(),packet.width(),max,0,Math.PI);
        if(packet.kind()==LightOption.FIELD && packet.c()>=0) {
            if(Omen.material(packet)==Omen.KILN) {
                int mask=((int)packet.b()&65535) | ((int)packet.c()<<16);
                if(mask!=0) result.removeIf(site->{
                    var p=site.position;
                    double angle=Math.atan2(p.z,p.x);
                    int sector=Math.min(31,(int)((angle<0?angle+TAU:angle)*32/TAU));
                    return (mask&(1<<sector))==0;
                });
            } else if(Omen.material(packet)==Omen.SAND && packet.c()>0) {
                double x=Math.cos(packet.b()),z=Math.sin(packet.b());
                result.removeIf(site->{
                    var p=site.position;
                    // Allow for the bearing being rounded to float on the wire.
                    return p.x*x+p.z*z>=-.00001 && Math.abs(p.z*x-p.x*z)<=packet.c()+.00001;
                });
            }
        }
        return List.copyOf(result);
    }

    /** Interlocked rough cobbles. The stagger is entirely inside the
     * rectangle. Both ends and both flanks stay occupied. */
    private static void path(List<Site> out,Vec3 axis,double half,int cap) {
        double length=axis.length();
        var normal=axis.cross(UP);
        if(normal.lengthSqr()<1.e-8) normal=EAST;
        normal=normal.normalize();
        double step=Math.max(.71,Math.sqrt(length*half*2/cap));
        int columns=Math.clamp((int)Math.ceil(2*half/step),2,Math.min(24,cap/2));
        int rows=Math.clamp((int)Math.ceil(length/step),2,cap/columns);
        double dx=2*half/columns,dz=length/rows;
        float radius=(float)Math.min(2.56,Math.max(dx,dz)*.83);
        for(int j=0;j<rows;j++) for(int i=0;i<columns;i++) {
            boolean outer=i==0 || i==columns-1;
            double across=-half+(i+.5+Math.cos(out.size()*GOLDEN)*(outer?.13:.24))*dx;
            double fraction=(j+.5+.17*Math.sin(out.size()*GOLDEN))/rows;
            var at=axis.scale(fraction).add(normal.scale(across));
            float a=(float)(Math.atan2(axis.z,axis.x)+.41*Math.cos(j*4+i));
            out.add(new Site(at,radius,a,(float)fraction,outer || j==0 || j==rows-1));
        }
    }

    /** Fill the wound, preserving the clean centre of an annulus. Change
     * the angle from one course to the next so there are no radial rails. */
    private static void band(List<Site> out,double inner,double outer,int cap,double angle,double halfTurn) {
        double arc=halfTurn*2;
        boolean cone=halfTurn<Math.PI;
        double area=halfTurn*(outer*outer-inner*inner);
        double stride=Math.max(.73,Math.sqrt(area/cap));
        int rings=Math.clamp((int)Math.ceil((outer-inner)/stride),1,Math.min(18,cap/4));
        double thickness=(outer-inner)/rings;
        for(int j=0;j<rings;j++) {
            double r=inner+thickness*(j+.5);
            int left=rings-j;
            double future=left*(r+outer-thickness*.5)*.5;
            int budget=cap-out.size();
            int count=Math.clamp((int)Math.ceil(arc*r/stride),3,
                Math.min(budget-3*(left-1),Math.max(3,(int)Math.round(budget*r/future))));
            boolean edge=j==rings-1 || inner>0 && j==0;
            double size=Math.min(2.6,Math.max(thickness,arc*r/count)*.84);
            for(int i=0;i<count;i++) {
                double a=cone?angle-halfTurn+(i+.5+.15*Math.sin(GOLDEN*i+j))*arc/count
                    :(i+.17*Math.sin(GOLDEN*i))*TAU/count+j*GOLDEN;
                double distance=r+thickness*(edge?.12:.21)*Math.sin(i*GOLDEN+j);
                double safe=inner==0?size:Math.min(size,(distance-inner)*1.53);
                var at=new Vec3(Math.cos(a)*distance,0,Math.sin(a)*distance);
                out.add(new Site(at,(float)safe,(float)a,(float)((distance-inner)/(outer-inner)),edge || cone && (i==0 || i==count-1)));
            }
        }
    }

    /** Opposed upper and lower rows of teeth follow the bite, with
     * a bow of small bubbles joining the jaws at the sides. */
    private static void jaw(List<Site> out,Vec3 axis,double radius,int cap) {
        var along=axis.normalize();
        var lateral=along.cross(Math.abs(along.y)>.94?EAST:UP).normalize();
        var up=lateral.cross(along);
        int rows=Math.clamp((int)Math.ceil(axis.length()/.86),2,cap/6);
        int across=cap>=10*rows?5:3;
        for(int row=0;row<rows;row++) {
            double t=(row+.48)/rows;
            var mid=axis.scale(t);
            for(int tooth=0;tooth<across;tooth++) {
                double a=(tooth+.3)/(across-.4)*Math.PI;
                for(int sign:new int[]{-1,1}) {
                    double side=radius*.88*Math.cos(a);
                    var p=mid.add(lateral.scale(side)).add(up.scale(sign*radius*.82*Math.sin(a)));
                    out.add(new Site(p,(float)Math.min(.83,radius*.35),(float)a,(float)t,
                        tooth>0 && tooth<across-1));
                }
            }
        }
    }

    /** A helix of entrained water or teeth around the incoming column.
     * Large disks use several concentric wakes to keep the interior visible. */
    private static void tube(List<Site> out,Vec3 axis,double radius,int cap) {
        double length=axis.length();
        var dir=axis.normalize();
        var side=dir.cross(Math.abs(dir.y)>.94?EAST:UP).normalize();
        var top=dir.cross(side);
        double stride=Math.max(.74,Math.sqrt(TAU*radius*length/cap));
        int n=Math.clamp((int)Math.ceil(TAU*radius/stride),4,cap/3);
        int rings=Math.clamp((int)Math.ceil(length/stride),3,cap/n);
        boolean disk=length<radius;
        for(int j=0;j<rings;j++) for(int i=0;i<n;i++) {
            double a=TAU*i/n+.54*j;
            double f=(j+.42+.19*Math.sin(a*3))/rings;
            double r=radius*(disk?(j+.78)/rings:.81+.17*Math.cos(a*4+f*5));
            var at=axis.scale(f).add(side.scale(Math.cos(a)*r)).add(top.scale(Math.sin(a)*r));
            out.add(new Site(at,(float)Math.min(1.45,stride*.53),(float)a,(float)f,
                disk?j==rings-1:i%3==0 || j==0 || j==rings-1));
        }
    }

    /** Fibonacci sampling of an actual spherical shell. The diver can
     * read the opening above and below, even looking straight up. */
    private static void shell(List<Site> out,double inner,double outer,int cap) {
        int n=Math.clamp((int)Math.ceil(11*outer*outer),12,cap);
        double size=Math.clamp(outer*Math.sqrt(4*Math.PI/n)*.53,.22,1.62);
        for(int i=0;i<n;i++) {
            double y=1-2*(i+.5)/n;
            double a=i*GOLDEN;
            double s=Math.sqrt(1-y*y);
            boolean edge=i%3!=2;
            double f=edge?(inner>0 && i%3==1?.13:.95):.35+.25*Math.sin(3*a);
            double r=inner+(outer-inner)*f;
            var at=new Vec3(s*Math.cos(a)*r,y*r,s*Math.sin(a)*r);
            out.add(new Site(at,(float)size,(float)a,(float)f,edge));
        }
    }
}
