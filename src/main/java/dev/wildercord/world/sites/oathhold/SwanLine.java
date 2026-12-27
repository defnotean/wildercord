package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Twelve platforms, one continuous cable. Six cars are evenly spaced
 * in time. The southern and northern loops carry the cars back to the
 * opposite side without reversing the riders. No global timer state. */
public final class SwanLine {
    private SwanLine(){}
    public static final int X=490,Y=14,GUIDEWAY=22,WIDTH=4,END=204,STATIONS=6,CARS=6;
    public static final int HOLD=90,PACE=240,GAP=2*PACE,DAY=PACE*12;
    public static final int BENCHES=4;

    public enum Stop {
        NORTH(-END,"North Light","Last lamp before the northern reach. The old wardens watched over the six boats."),
        IRIS(-144,"Blue Dyer","Walk south to the gap between the ships on the walls. Cross the water there for Twilight School."),
        COIL(-66,"Ropewalk","Down the steps and just north. Ask at Soundings for the lost lead."),
        INN(66,"Leaping Marlin","Hot soup down past the innkeeper’s pots. Look for the fish over the door."),
        THREAD(144,"Dry Sleeve","Take the south crossing to the dry dock. They still tell the story of the boy with the key."),
        SOUTH(END,"Candle End","The little bell at the canal. Ask for a candle at the last house on the quay.");
        public final int z;
        public final String name,line;
        Stop(int z,String name,String line){this.z=z;this.name=name;this.line=line;}
        public int stairs(){return Integer.signum(z)*(abs(z)==END?-1:1);}
    }
    public static final List<Stop> PLACES=List.of(Stop.values());
    public static final List<Integer> RIBS=List.of(-216,-177,-132,-108,-90,-52,-24,24,52,90,108,132,177,216);
    public static final List<Integer> LEMONS=List.of(-222,-194,-171,-127,-113,-98,-57,-41,-13,
        13,41,57,98,113,127,171,194,222);
    public static final List<Integer> CARTS=List.of(-212,-136,-103,-44,44,103,136,212);
    public static final List<Integer> LAMPS=List.of(-218,-183,-162,-111,-94,-72,-33,33,72,94,111,162,183,218);
    public static int cartSide(int z){return abs(z)==103 || abs(z)==212?Integer.signum(z):-Integer.signum(z);}
    /** Platforms zero through five head south, six through eleven north. */
    public static int index(int at){return at<STATIONS?at:11-at;}
    public static int side(int at){return at<STATIONS?-1:1;}
    public static Stop stop(int at){return PLACES.get(index(at));}
    public static int track(int at){return X+side(at)*WIDTH;}
    public static int platform(int at){return X+side(at)*8;}
    public static int board(int at){return platform(at)-side(at);}
    public static int next(int at){return (at+1)%12;}
    public static int legs(int at,boolean through){
        if(!through)return 1;
        int n=5-at%6;
        return n==0?6:n;
    }
    public static BlockPos counter(BlockPos home,int at,boolean far){
        return home.offset(board(at),Y+1,stop(at).z+(far?2:1));
    }
    public static BlockPos landing(BlockPos home,int at){
        return home.offset(platform(at),Y+1,stop(at).z);
    }
    public static int locate(int x,int y,int z){
        if(y!=Y+1 || abs(x-X)!=7)return -1;
        for(var place:PLACES)if(z-place.z==1 || z-place.z==2)
            return x<X?place.ordinal():11-place.ordinal();
        return -1;
    }
    // Oathhold finishes masonry and wood with VAULT reliefs at
    // placement. Both the original stock and its inlays are rails.
    public static boolean rail(net.minecraft.world.level.block.state.BlockState state){
        var b=state.getBlock();
        return b==net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE ||
            b==net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES ||
            b==net.minecraft.world.level.block.Blocks.CHISELED_DEEPSLATE;
    }
    public static boolean truck(net.minecraft.world.level.block.state.BlockState state){
        return state.is(net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS) ||
            state.is(net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS);
    }
    public static int phase(long time){return floorMod(time,PACE);}
    public static int clock(long time,int cabin){return floorMod(time+GAP*cabin,DAY);}
    public static int car(long time,int at){
        int diff=floorMod(at-floorDiv(time,PACE),12);
        return diff%2==0 && phase(time)<HOLD?diff/2:-1;
    }
    public static int in(long time,int at){
        int since=floorMod(time-(long)at*PACE,GAP);
        return since<HOLD?0:GAP-since;
    }

    /** Smooth acceleration and braking, with a steady stretch between. */
    public static double travel(double tick){
        double v=clamp((tick-HOLD)/(PACE-HOLD),0,1),ease=.19;
        if(v<ease)return v*v/(2*ease*(1-ease));
        if(v>1-ease)return 1-(1-v)*(1-v)/(2*ease*(1-ease));
        return (v-ease/2)/(1-ease);
    }
    public record Car(int from,double x,double z,double angle,double run) {
        public Vec3 point(BlockPos home,double cross,double above,double forward){
            double s=sin(angle),c=cos(angle);
            return new Vec3(home.getX()+x+.5+cross*c+forward*s,home.getY()+Y+1+above,
                home.getZ()+z+.5-cross*s+forward*c);
        }
        public Vec3 seat(BlockPos home,int k){
            return point(home,k%2==0?.942:-.942,.507,k<2?.973:-1.091);
        }
    }
    public static Car carAt(int at,double tick){
        double q=travel(tick);
        int d=-side(at);
        if(at==5 || at==11){
            double a=q*PI;
            return new Car(at,X-WIDTH*d*cos(a),d*(END+WIDTH*sin(a)),
                d==1?a:PI+a,q*PI*WIDTH);
        }
        int len=stop(next(at)).z-stop(at).z;
        return new Car(at,track(at),stop(at).z+q*len,d==1?0:PI,q*abs(len));
    }
    public static Car sample(long tick,float partial,int cabin){
        int clock=clock(tick,cabin);
        return carAt(clock/PACE,clock%PACE+partial);
    }
}
