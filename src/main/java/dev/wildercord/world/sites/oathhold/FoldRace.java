package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import static java.lang.Math.*;

/** One running heat. All observers use the same eight crossings, clock
 * and turn. The only steering input is the racer's position on the mat.
 * A lane is signed from the shore even while the boat is returning. */
public record FoldRace(BlockPos home,int club,long start,int layout,int passed){
    public static final int READY=56, END=8, WIN=6, LAP=55;
    public static final double PITCH=2.19, RADIUS=1.035;
    public static final double NEAR=20.65, FAR=-3.16;
    private static final int[][] RUN={
        {0,-1,0,1, 0,1,0,-1},
        {-1,1,0,1, -1,0,-1,1},
        {1,0,-1,1, -1,1,0,-1},
        {1,-1,1,0, 1,-1,0,1}
    };
    // Paired, even, syncopated and accelerating strokes.
    private static final int[][] BEATS={
        {52,42,52,42, 58,52,42,52,42},
        {46,46,46,46, 58,46,46,46,46},
        {55,36,40,52, 62,52,40,36,55},
        {58,51,44,37, 56,37,44,51,58}
    };
    public Season gate(){return Season.PORTS.get(club);}
    public int score(){return Integer.bitCount(passed&255);}
    public int age(long clock){return (int)(clock-start);}
    public int cross(int index){
        int n=READY;
        for(int i=0;i<=index;i++)n+=BEATS[club][i];
        return n;
    }
    public int finish(){return cross(END);}
    public int target(int index){
        int pos=(index+(layout>>1))&7;
        return RUN[club][pos]*((layout&1)==0?1:-1);
    }
    public double u(int index){return PITCH*target(index);}
    public double helm(double worldX){return clamp((worldX-home.getX()-.5-gate().x)*gate().face,-2.67,2.67);}
    public double v(int index){
        double step=(NEAR-FAR)/4.5;
        return NEAR-(index<4?index+1:8-index)*step;
    }
    public int due(double tick){
        for(int i=0;i<END;i++)if(tick<cross(i))return i;
        return END;
    }
    public static double fraction(double t,double a,double b){return clamp((t-a)/(b-a),0,1);}
    public double distance(double tick){
        if(tick<=READY || tick>=finish())return NEAR;
        int i=due(tick);
        double q=fraction(tick,i==0?READY:cross(i-1),cross(i));
        return i==4?v(3)+(FAR-v(3))*sin(q*PI):v(i-1)*(1-q)+v(i)*q;
    }

    public boolean clear(int index,double u){return abs(u-u(index))<RADIUS;}
    public boolean through(int index){return (passed&(1<<index))!=0;}
    FoldRace score(int index,double u){
        return clear(index,u)?new FoldRace(home,club,start,layout,passed|1<<index):this;
    }

    // Each pilot holds five windows. They disclose their route by moving
    // early. Steering behind them earns a draw, never the winning sixth.
    public boolean rivalClear(int i){
        int j=(i+club+layout)&7;
        return j!=1 && j!=4 && j!=6;
    }
    private double other(int index){
        if(index<0 || index>=END)return -1.66;
        if(rivalClear(index))return u(index);
        int lane=target(index);
        return lane==0?PITCH*(club%2==0?-1:1):0;
    }
    public double otherU(double t){
        if(t<=READY)return other(-1);
        if(t>=finish())return other(END);
        int i=due(t);
        double k=fraction(t,(i==0?READY:cross(i-1))+5,cross(i)-6);
        double v=k*k*(3-2*k);
        return other(i-1)*(1-v)+other(i)*v;
    }
    public int otherScore(double tick){
        int n=0;
        for(int j=0;j<END && tick>=cross(j);j++)if(rivalClear(j))n++;
        return n;
    }
}
