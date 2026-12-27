package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Two companies of twelve at the fountain and the twelve hours on
 * the abbey step. The dance position is relative to a permanent mark.
 * Coordinates, not the order in a list of names, survive in the save. */
public record Mummer(int side,int place,PlannedSpawn home){
    private static final Archetype[] STAGE={
        BAKER_COOK, CLOTHIER_TAILOR, SCHOLAR_SCRIBE, TOWNSFOLK,
        ALCHEMIST_HERBALIST, CARPENTER_MASON, FISHMONGER_SAILOR, JEWELER_BANKER,
        BLACKSMITH, NOBLE_PATRON, STREET_SWEEPER, CLOTHIER_TAILOR
    };
    public static final int SIZE=12, MARKET=628, ABBEY=-673, CYCLE=720;
    public static final List<Mummer> ALL;
    static {
        var out=new ArrayList<Mummer>();
        for(int s=-1;s<=1;s++)for(int i=0;i<SIZE;i++){
            int x=s==0?3*(i<6?i-6:i-5):s*(64-4*i);
            var office=s==0 && (i==2 || i==9)?PRIEST_CLERIC:STAGE[(i+(s+1)*4)%SIZE];
            out.add(new Mummer(s,i,new PlannedSpawn(x,1,s==0?ABBEY:MARKET,office,s==0?3:6,s==0?180:-s*90)));
        }
        ALL=List.copyOf(out);
    }
    public static Mummer of(int side,int place){return ALL.get((side+1)*SIZE+place);}
    public int id(){return (side+1)*SIZE+place+1;}
    public static Mummer part(int sign){return sign>0 && sign<=ALL.size()?ALL.get(sign-1):null;}
    public boolean choir(){return side==0;}
    public String title(){return MasqueLetters.row(this).name();}
    int code(){return home.lx()*2048+home.lz();}
    static Mummer seat(int x,int y,int z,Archetype type){
        if(y!=1 || z!=MARKET && z!=ABBEY || abs(x)>64)return null;
        return read(x*2048+z,type);
    }
    static Mummer read(int code,Archetype type){
        if(code!=0)for(var a:ALL)if(a.code()==code && type==a.home.archetype())return a;
        return null;
    }

    public record Step(double x,double z,float yaw){}
    public static double phase(double tick){return (tick%CYCLE)*(2*PI/CYCLE);}
    public Step step(double tick){
        double q=phase(tick);
        if(choir()){
            double y=2*q+place*.472;
            return new Step(.164*sin(y),.236*cos(3*q+place*.48),(float)(180-3.05*home.lx()+5*sin(y)));
        }
        // Each runner crosses to the opposite side of the avenue,
        // turns under a rising rib and runs back past the next dancer.
        double a=q*5-.74*place+side*1.672;
        double b=q*4-.296*place+.481*side;
        double x=side*(.987*sin(b)+.319*cos(a*2));
        double z=2.52*sin(a)+.551*sin(2*q+place*.196)+.187*sin(11*q);
        double look=90*side-39*side*cos(a)+14*sin(b);
        return new Step(x,z,(float)-look);
    }
    public double lift(double tick){
        double q=phase(tick);
        double a=9*q-place*1.096+side*.961;
        return 4.424+(place==1?.713:0)+.974*sin(a)+.342*cos(q*3-.413*place)
            +.331*sin(16*q-place*.437)+.236*cos(2*a);
    }
}
