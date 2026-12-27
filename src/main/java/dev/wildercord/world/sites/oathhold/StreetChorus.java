package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Ten entries into the existing Lantern Register. Two pairs move
 * along each approach. A drummer and the crown walk the inward half
 * while the lantern and the streamer welcome new arrivals. */
public record StreetChorus(int id,int crossing,Part part,String name,PlannedSpawn post) {
    public enum Part { CROWN, DRUM, SILK, LAMP }
    private record Square(GateRoad street,int v,LanternStory story,String crest,String[] players){}
    private static Square square(GateRoad r,int v,LanternStory story,String crest,String... names){
        return new Square(r,v,story,crest,names);
    }
    private static final Square[] MAP={
        square(GateRoad.SOUTH,268,LanternStory.WEDDING,"Sovereign Sun",
            "Zinnia Bell","Ted Sixpence","Layla Kett","Vin of the Steps"),
        square(GateRoad.WEST,268,LanternStory.GLASS,"Lion of the Lists",
            "April Flint","Walt Whitethorn","Nori Bridge","Honey Green"),
        square(GateRoad.NORTH,268,LanternStory.DAWN,"High Bell",
            "Crispin Stone","Peta June","Leda Choir","Reed Ingle"),
        square(GateRoad.EAST,268,LanternStory.WHALE,"Flying Fish",
            "Pavel Hook","Shell Watts","Hildi Mast","Tam Sunfish"),
        square(GateRoad.SOUTH,704,LanternStory.KITE,"Fire Carp",
            "Anna Tulip","Rye Song","Auburn Reed","Chess Peregrine"),
        square(GateRoad.WEST,704,LanternStory.WHEEL,"Wheel of Hours",
            "June Orchard","Lock Oller","Willow Gold","Jasper Noon"),
        square(GateRoad.NORTH,704,LanternStory.RAIN,"Cloud Garden",
            "Lila Freckle","Ari Crumb","Drift Dew","Eden Marr"),
        square(GateRoad.SOUTH,930,LanternStory.SILK,"Marigold",
            "Vince Fold","Holly Tick","Lark Rain","Mila Canter"),
        square(GateRoad.WEST,930,LanternStory.OARS,"Oar of Glass",
            "Sora Penny","Byron Hill","Ines Rowan","Eve Lapel"),
        square(GateRoad.NORTH,930,LanternStory.LINE,"Bell Rope",
            "Mardell Root","Thom Moss","Fay Spindle","Kavi Knot")
    };
    public static final List<StreetChorus> ALL=roster();
    public static final long DURATION=214;
    private static List<StreetChorus> roster(){
        var list=new ArrayList<StreetChorus>();
        for(int i=0;i<MAP.length;i++){
            var hall=MAP[i];
            var road=hall.street;
            for(var part:Part.values()){
                int k=part.ordinal();
                int u=(k==0 || k==2)?3:-3;
                int v=hall.v+(k<2?-8:8);
                var job=switch(part){
                    case CROWN->NOBLE_PATRON;
                    case LAMP->STREET_SWEEPER;
                    default->TOWNSFOLK;
                };
                var post=new PlannedSpawn(road.x(u,v),1,road.z(u,v),job,12,road.yaw()-30*signum(u));
                list.add(new StreetChorus(list.size()+1,i,part,hall.players[k],post));
            }
        }
        return List.copyOf(list);
    }
    public static StreetChorus get(int n){return n<1 || n>ALL.size()?null:ALL.get(n-1);}
    static StreetChorus read(int n,Archetype job){
        var r=get(n);
        return r==null || r.post.archetype()!=job?null:r;
    }
    static StreetChorus at(int x,int y,int z,Archetype job){
        if(y!=1 || min(abs(x),abs(z))!=3)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.lz()==z && f.post.archetype()==job)return f;
        return null;
    }
    GateRoad street(){return MAP[crossing].street;}
    public int x(int u,int v){return street().x(u,centre()+v);}
    public int z(int u,int v){return street().z(u,centre()+v);}
    public float facing(){return street().yaw();}
    public int centre(){return MAP[crossing].v;}
    public String banner(){return MAP[crossing].crest;}
    public LanternStory story(){return MAP[crossing].story;}
    public int side(){return part==Part.CROWN || part==Part.SILK?1:-1;}
    public int lane(){return part==Part.CROWN || part==Part.DRUM?-1:1;}

    /** Festival dress is personal. Keep each civic role (and its save
     * number, trades, legal status and AI) separate from its costume.
     * One cut per performer, with their own complexion, dyes and stature. */
    public record Costume(Archetype coat,int cut){
        public int wear(int style){return style&~3|cut;}
    }
    private static Costume cut(Archetype cloth,int k){return new Costume(cloth,k);}
    private static final Costume[] PARADE={
        cut(NOBLE_PATRON,1),       cut(TOWNSFOLK,2),           cut(CLOTHIER_TAILOR,3),     cut(JEWELER_BANKER,0),
        cut(ARENA_PROMOTER,3),     cut(BLACKSMITH,0),          cut(TOWNSFOLK,1),           cut(SCHOLAR_SCRIBE,1),
        cut(PRIEST_CLERIC,2),      cut(GUILD_RECEPTIONIST,3),  cut(NOBLE_PATRON,3),        cut(STREET_SWEEPER,0),
        cut(FISHMONGER_SAILOR,0),  cut(CARPENTER_MASON,1),     cut(FISHMONGER_SAILOR,1),   cut(TOWNSFOLK,0),
        cut(CLOTHIER_TAILOR,1),    cut(BAKER_COOK,2),          cut(ARENA_PROMOTER,1),      cut(GUILD_RECEPTIONIST,0),
        cut(JEWELER_BANKER,3),     cut(CARPENTER_MASON,2),     cut(ALCHEMIST_HERBALIST,3), cut(GUILD_MASTER,0),
        cut(ALCHEMIST_HERBALIST,1),cut(STREET_SWEEPER,3),      cut(SCHOLAR_SCRIBE,2),      cut(PRIEST_CLERIC,1),
        cut(CLOTHIER_TAILOR,2),    cut(TOWNSFOLK,3),           cut(JEWELER_BANKER,1),      cut(GUILD_RECEPTIONIST,1),
        cut(SCHOLAR_SCRIBE,3),     cut(FISHMONGER_SAILOR,2),   cut(CARPENTER_MASON,3),     cut(FISHMONGER_SAILOR,3),
        cut(GUILD_MASTER,3),       cut(BLACKSMITH,2),          cut(STREET_SWEEPER,1),      cut(SCHOLAR_SCRIBE,0)
    };
    public Costume costume(){return PARADE[id-1];}

    public record Mark(double x,double z,double yaw,double sweep,double high){}
    /** Gather at the four corners of a moving diamond. The opposite
     * partners exchange leads on the return. Don't take the centre. */
    public Mark show(double age){
        int h=side(),k=lane();
        double arc=(age-59)*PI/38;
        double u=h*(2.87+.63*k*cos(arc));
        double v=k*(4.4+h*2.24*sin(arc));
        int dx=street().face.getStepX(),dz=street().face.getStepZ();
        double yaw=street().yaw()+toDegrees(atan2(u,-v))+14*sin(arc);
        double sweep=(age-60)*PI/14;
        return new Mark(dz*(u-h*3)+dx*(v-k*8),-dx*(u-h*3)+dz*(v-k*8),yaw,sweep,.5+.5*sin(arc+h));
    }
    public Mark move(double tick){
        int hand=side();
        int k=lane();
        double phase=2*PI*(tick+61*crossing+(k==1?62:0))/(299+(crossing*23%61));
        double a=7.281;
        if(centre()==704)a=5.872;
        double arc=phase+(hand<0?.637:0);
        double slide=hand*(2.867+.547*sin(2*phase+hand*.52));
        double z=k*8+k*a*cos(arc);
        double forward=-k*sin(arc);
        double x=hand*3.;
        double yaw=street().yaw()+toDegrees(atan2(hand*(.34+.251*cos(2*arc)),forward));
        double sweep=(tick+crossing*7)*2*PI/(86+crossing%4*9);
        int dx=street().face.getStepX(),dz=street().face.getStepZ();
        return new Mark(dz*(slide-x)+dx*(z-k*8),-dx*(slide-x)+dz*(z-k*8),yaw,sweep,.5+.5*sin(arc));
    }
}
