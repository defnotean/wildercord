package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** The oil-paper shop by the west fountain and the lamp makers on
 * the east. They work in relays. Hold the middle of each court open
 * for passengers. The lines of lamps use the same clock. */
public record LanternFamily(int id,Role role,PlannedSpawn post,String name) implements Procession {
    public enum Role {
        FOLD("Paper folder",CLOTHIER_TAILOR,"Willa Aster"),
        WIRE("Wire bender",BLACKSMITH,"Trent Ash"),
        INK("Brush maker",SCHOLAR_SCRIBE,"Veda Mink"),
        PULP("Vat tender",CARPENTER_MASON,"Laurie Marsh"),
        PASTE("Rice cook",BAKER_COOK,"Mimi Lyon"),
        FAN("Fan painter",CLOTHIER_TAILOR,"Fel Bracken"),
        DAUB("Signwriter",SCHOLAR_SCRIBE,"Dawn Gill"),
        WASH("Paper washer",FISHMONGER_SAILOR,"Calico Frost"),

        WICK("Lamplighter",TOWNSFOLK,"Bryn Aster"),
        FLAME("Glass blower",BLACKSMITH,"Shen Fox"),
        OIL("Oil seller",JEWELER_BANKER,"Alba Ling"),
        SHADE("Shade cutter",CLOTHIER_TAILOR,"Ellis Bay"),
        RIB("Cane splitter",CARPENTER_MASON,"Walt Pine"),
        MATCH("Flint seller",TOWNSFOLK,"Marie Bly"),
        MOTH("Night keeper",SCHOLAR_SCRIBE,"Imri Gale"),
        ASH("Chimney sweep",TOWNSFOLK,"Flor Bell");
        public final String office;
        final String name;
        final Archetype trade;
        Role(String office,Archetype trade,String name){
            this.office=office;this.name=name;this.trade=trade;
        }
    }
    public static final int LOOP=544;
    public static final List<LanternFamily> ALL=make();
    private static List<LanternFamily> make(){
        var cast=new ArrayList<LanternFamily>();
        for(var r:Role.values()){
            int id=r.ordinal()+1,j=r.ordinal()%8,s=id<=8?-1:1;
            int x=s*switch(j){case 0->39;case 1->43;case 6->36;case 7->45;default->41;};
            int z=-268+switch(j){case 2->-5;case 3->5;case 4->-3;case 5->3;default->0;};
            var p=new PlannedSpawn(x,2,z,r.trade,9,j==2?180:j==3?0:j==1 || j==7?90*s:-90*s);
            cast.add(new LanternFamily(id,r,p,r.name));
        }
        return List.copyOf(cast);
    }
    public static LanternFamily get(int n){return n>0 && n<=ALL.size()?ALL.get(n-1):null;}
    static LanternFamily read(int n,Archetype a){var f=get(n);return f!=null && f.role.trade==a?f:null;}
    static LanternFamily at(int x,int y,int z,Archetype a){
        if(y!=2 || z< -273 || z> -263 || abs(x)<36 || abs(x)>45)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.lz()==z && f.role.trade==a)return f;
        return null;
    }
    public boolean red(){return id<=8;}
    public int side(){return red()?-1:1;}
    public int seat(){return (id-1)%8;}
    public boolean head(){return seat()==0;}
    @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.HOST;}
    public static double beat(double t){return t-LOOP*floor(t/LOOP);}
    public double moment(double t){return beat(t+(red()?0:LOOP*.5));}
    @Override public double local(double t){return moment(t)/LOOP;}
    public double call(double t){
        int k=seat()*65+9;
        return span(moment(t),k,k+6,k+47,k+54);
    }
    public double work(double t){
        double u=beat(moment(t)+seat()*41);
        return span(u,18,46,105,128)+span(u,157,178,204,238)
            +span(u,260,279,333,351)+span(u,375,401,471,513);
    }
    public double send(double t){
        return span(moment(t),116,154,187,223)+span(moment(t),405,425,461,503);
    }
    @Override public LoftFolk.Step step(double t){
        double u=moment(t),f=u*2*PI/LOOP,s=side(),a=call(t),x,z,yaw;
        switch(seat()){
            case 0,1 -> {
                // Lay down a hoop, turn the paper into the light, and
                // raise both arms together as the first lamp lifts.
                boolean lead=head();
                double j=span(u,18,102,192,272)+span(u,291,373,469,537);
                x=(lead?-1:1)*(2.236-.329*send(t)+.087*sin(f*4));
                z=(lead?1:-1)*(-2.348+4.696*j);
                yaw=(lead?-90:90)*s-(lead?1:-1)*s*(z*18.5+23*a);
            }
            case 2,3 -> {
                boolean atNorth=seat()==2;
                double v=f*2+(atNorth?0:1.681);
                x=1.695*cos(v);
                z=(atNorth?-1:1)*(4.863+.148*sin(2*v));
                yaw=(atNorth?180:0)+(atNorth?1:-1)*s*(32*sin(v)+a*136);
            }
            case 4,5 -> {
                boolean north=seat()==4;
                double v=f*2+(north?.582:2.913);
                x=1.26*cos(v);
                z=(north?-1:1)*(3.435+.147*sin(v*2));
                yaw=(north?0:180)+s*36*sin(v)+(north?-1:1)*s*143*work(t);
            }
            case 6 -> {
                x=-4.721+.265*cos(4*f);
                z=5.376*sin(2*f);
                yaw=-90*s+s*71*cos(f*2);
            }
            default -> {
                x=3.973+.167*cos(f*2);
                z=4.697*sin(f*2-.716);
                yaw=90*s-s*75*cos(2*f-.716);
            }
        }
        return new LoftFolk.Step(s*(41+x)-post.lx(),-268+z-post.lz(),(float)yaw,
            seat()>=6?.364+.625*work(t):.772+.228*work(t));
    }
}
