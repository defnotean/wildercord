package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** One person to each room, and one to the winding drum between towers.
 * The ropemakers and the riggers actually cross the bridge to compare
 * their marks. Nobody needs to change levels or teleport to a station. */
public record GateHours(int id,GateLivery gate,Job job,PlannedSpawn post) implements RailShift.Tenant {
    public enum Job {
        LEDGER("Clock clerk",SCHOLAR_SCRIBE,LoftFolk.Trade.LEDGER,0,-2,0),
        COOK("Night cook",BAKER_COOK,LoftFolk.Trade.TAPER,-1,0,2),
        BOW("Fletcher",CITY_WATCHMAN,LoftFolk.Trade.LACER,1,1,0),
        ROPE("Ropemaker",CARPENTER_MASON,LoftFolk.Trade.SPOOL,-1,0,0),
        SKY("Star reader",SCHOLAR_SCRIBE,LoftFolk.Trade.READER,-1,-2,0),
        SWORD("Sword keeper",CITY_WATCHMAN,LoftFolk.Trade.CUTTER,2,2,0),
        LINEN("Keeper of linen",CLOTHIER_TAILOR,LoftFolk.Trade.PATCH,-1,0,2),
        SMITH("Armourer",CITY_WATCHMAN,LoftFolk.Trade.CUTTER,3,-1,0),
        BRASS("Rigger",BLACKSMITH,LoftFolk.Trade.LACER,-1,0,0),
        LENS("Lens grinder",ALCHEMIST_HERBALIST,LoftFolk.Trade.NECTAR,-1,2,0),
        DRUM("Captain of the watch",CITY_WATCHMAN,LoftFolk.Trade.HOST,4,4,-2);

        public final String office;
        final Archetype kind;
        final LoftFolk.Trade trade;
        final int original,u,v;
        Job(String office,Archetype kind,LoftFolk.Trade trade,int original,int x,int z){
            this.office=office;this.kind=kind;this.trade=trade;this.original=original;this.u=x;this.v=z;
        }
        public boolean crossing(){return this==BRASS || this==ROPE;}
        public boolean bunk(){return this==COOK || this==LINEN;}
        public int side(){return ordinal()<5?-1:1;}
        public int floor(){return this==DRUM?3:ordinal()%5;}
        GateQuarters room(GateLivery g){return new GateQuarters(g,side(),floor());}
    }
    public static final List<GateHours> ALL=roster();
    private static List<GateHours> roster(){
        var actors=new ArrayList<GateHours>();
        for(var gate:GateLivery.ALL)for(var job:Job.values()){
            var room=job.room(gate);
            var point=room.local(job.u,0,job.v);
            var p=job.original>=0?GateRoad.ALL.get(5*(actors.size()/11)+job.original)
                :new PlannedSpawn(point.getX(),point.getY(),point.getZ(),job.kind,job.crossing()?24:8,
                    (float)-toDegrees(room.angle()));
            actors.add(new GateHours(actors.size()+1,gate,job,p));
        }
        return List.copyOf(actors);
    }
    public static GateHours get(int id){return id<=0 || id>ALL.size()?null:ALL.get(id-1);}
    static GateHours read(int id,Archetype job){
        var g=get(id);
        return g!=null && g.post.archetype()==job?g:null;
    }
    static GateHours at(int x,int y,int z,Archetype job){
        if(y<2 || y>34 || (y-2)%8!=0 || min(abs(x),abs(z))>29)return null;
        for(var h:ALL){
            var p=h.post;
            if(p.lx()==x && p.ly()==y && p.lz()==z && p.archetype()==job)return h;
        }
        return null;
    }
    public GateQuarters room(){return job.room(gate);}
    public int arch(){return (id-1)/11;}
    public boolean extra(){return job.original<0;}
    public boolean atDrum(){return job.crossing() || job==Job.DRUM;}
    long round(long time){return floorDiv(time+offset(),period());}
    // Let all three regular work calls finish before opening the floor.
    boolean canMeet(long time){return atDrum() && beat(time)>=538 && beat(time)<=547;}
    public GateHours partner(Job other){return get(arch()*11+other.ordinal()+1);}
    private static final String[][] NAMES={
        {"Jasper Bellwether","Mira Trout","Soren Weir","Ronan Fenn","Lyra Hazel","Clara Trout","Talia Button","Percival Cope","Florian Fenn","Isolde Mell","Bram Harker"},
        {"Rosalind Fairmile","Nadia Tuck","Milo Slade","Darius Teal","Una Moss","Garrick Ashe","Freya Crow","Ulric Hill","Vance Harley","Wren Quill","Jocelyn Rider"},
        {"Delia Yarrow","Sylvie Page","Rowan Hart","Gideon Cray","Yvette Wood","Lucian Corbett","Elena Fay","Petra Mallow","Matthias Todd","Ophelia Kite","Cassian Rook"},
        {"Evander Vane","Orin Price","Alaric Champion","Aldric Shepherd","Nell Joy","Julian York","Brynna Tailor","Tobias Lamb","Helena Garland","Xander Webb","Kira Hartwell"},
        {"Aeliana Salt","Giselle Wray","Quentin Pike","Theron Rush","Valeria Frost","Jory Hearn","Zora Cobb","Corin Reed","Quinn Hay","Halvor Oaks","Leoric North"},
        {"Dorian Marsh","Zane Flood","Elspeth Wicks","Liza Rill","Giles Penn","Kaelen Barley","May Blythe","Hadrian Poole","Alice Brooks","Hugh Palfrey","Joy Tern"},
        {"Warren Rusk","Rose Dew","Cedric Lake","Edith Kettle","Ivy Rain","Magnus Bass","Nora Press","Otto Fox","Hilda Cask","Faelan Crowe","Ivor Neale"},
        {"Bea Morton","Lina Canton","Tomas Glass","Kit Fleet","Vera Starr","Len Ball","Iris Clark","Gavin Bell","Enid Clay","Frida Rowe","Edric Dock"}
    };
    @Override public String name(){return NAMES[arch()][job.ordinal()];}
    public String first(){return name().substring(0,name().indexOf(' '));}
    public String district(){
        return GateRoad.valueOf(gate.face().name()).badge+(gate.outer()?" Watch":" Passage");
    }
    public String where(){
        if(job==Job.DRUM)return "at the great drum between the towers, three flights up";
        String place=switch(job){
            case LEDGER -> "the register";
            case COOK -> "the night kitchen";
            case BOW -> "the fletchers' landing";
            case ROPE -> "the rope loft";
            case SKY -> "the little brass sky";
            case SWORD -> "the ready room";
            case LINEN -> "the sleeping watch";
            case SMITH -> "the armourer's bench";
            case BRASS -> "the weights";
            case LENS -> "the long glass";
            default -> throw new IllegalArgumentException("room");
        };
        String tower=job.side()<0?"clock":"shield";
        String floor=switch(job.floor()){
            case 0 -> "ground floor";
            case 1 -> "one flight up";
            case 2 -> "two flights up";
            case 3 -> "three flights up";
            default -> "four flights up";
        };
        return "by "+place+", "+floor+" in the "+tower+" tower";
    }
    @Override public LoftFolk.Trade gesture(){return job.trade;}
    @Override public Direction head(){return job.side()<0?gate.face().getClockWise():gate.face().getCounterClockWise();}
    @Override public BlockPos pillow(BlockPos home){
        var p=room().local((arch()%2==0?1:-1)*job.side()*2,0,-7);
        return home.offset(p.getX()-post.lx(),p.getY()-post.ly(),p.getZ()-post.lz());
    }
    @Override public boolean asleep(long clock){
        int i=floorMod(clock,24000);
        return job==Job.COOK?i>=2750 && i<9780:job==Job.LINEN && i>=13710 && i<21940;
    }

    // The shortest vanilla route hops onto the bench and walks across
    // the place settings. Use the aisle opposite the stair rail, in
    // room coordinates. A loaded sleeper needs no saved waypoint.
    LoftFolk.Step aisle(double dx,double dz,boolean toBed){
        if(!job.bunk())return null;
        double a=room().angle(),c=cos(a),s=sin(a);
        double x=c*dx-s*dz+job.u,z=s*dx+c*dz+job.v;
        if(x< -3.43 || x>3.43 || z< -7.65 || z>6.47 || !toBed && z>=-.02)return null;
        double u=-3,v;
        if(toBed){
            if(z<=-3.7){u=(arch()%2==0?1:-1)*job.side()*2;v=-5;}
            else v=z>-.16 && abs(x+3)>.074?.442:-4.02;
        }else v=z< -2.83 && abs(x+3)>.074?-4.02:.442;
        u-=job.u;v-=job.v;
        return new LoftFolk.Step(c*u+s*v,c*v-s*u,0,0);
    }

    // Fall back to navigation when displaced outside the room.
    boolean behindTable(double dx,double dz){
        return job.bunk() && dx*head().getStepX()+dz*head().getStepZ()>2.035;
    }

    public int period(){return job.crossing() || job==Job.DRUM?810:382+14*(id%4);}
    public int offset(){return 67*arch()+((job.crossing() || job==Job.DRUM)?0:113*job.ordinal());}
    public double beat(double time){
        double t=time+offset();
        return t-period()*floor(t/period());
    }
    @Override public double local(double time){return beat(time)/period();}
    public double call(double time){
        double b=beat(time);
        if(job==Job.ROPE)return span(b,374,382,422,429);
        if(job==Job.BRASS)return span(b,431,438,475,481);
        if(job==Job.DRUM)return span(b,484,492,528,536);
        return span(b,255,263,305,312);
    }
    public double visit(double time){
        return job.crossing()?span(beat(time),101,365,542,804):
            job==Job.DRUM?span(beat(time),190,296,589,695):span(beat(time),112,214,308,373);
    }
    @Override public LoftFolk.Step step(double time){
        double b=beat(time),v=visit(time);
        var j=job;
        if(j==Job.DRUM){
            // Walk from the chart table to the right shoulder of the
            // bridge. Keep the central path to the keyhole open.
            double u=1.764-3.587*v;
            return new LoftFolk.Step(u*gate.face().getStepZ(),-u*gate.face().getStepX(),
                gate.face().toYRot()+(float)(35*v+24*span(b,356,376,420,437)-12*span(b,418,437,477,492)),
                clamp(1-span(b,190,209,276,300)-span(b,589,610,689,704),0.,1.));
        }
        double work=j.crossing()?clamp(1-span(b,91,115,352,370)-span(b,540,554,792,809),0.,1.):
            clamp(1-span(b,107,128,204,219)-span(b,306,321,364,379),0.,1.);
        double x,z,yaw;
        switch(j){
            case LEDGER -> {x=1.065-6.711*v;z=-.168; yaw=-90+180*v;}
            case SWORD -> {x=2.083-7.729*v;z=.159; yaw=-90+180*v;}
            case BOW,SMITH -> {
                int s=j==Job.BOW?1:-1;
                x=s*1.087*(1-v);z=.272-5.338*v; yaw=-90*s*(1-v)+180*s*v;
            }
            case COOK,LINEN -> {x=j==Job.COOK?-.53:.51;z=.078+5.946*v; yaw=180*(1-v);}
            case SKY,LENS -> {
                int s=j==Job.SKY?-1:1;
                x=s*(1.778+2.803*v);z=-2.994+.059*v; yaw=90*s*(1-2*v);
            }
            case ROPE,BRASS -> {x=0;z=-4.248+22.108*v; yaw=180*(1-v);}
            default -> throw new IllegalArgumentException("job");
        }
        // Turn the right- and forward-facing axes with the gate.
        double a=room().angle(),c=cos(a),s=sin(a);
        x-=j.u;
        z-=j.v;
        return new LoftFolk.Step(c*x+s*z,c*z-s*x,(float)(yaw-toDegrees(a)),work);
    }
}
