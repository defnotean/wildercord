package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** Forty-six people working in pairs. Each pair has two places of
 * work and one meeting place. A conversation can hold either member
 * back. The client checks for the actual partner before showing speech. */
public record BellFoundry(int id,BellHouse house,Role job,int row,PlannedSpawn post,String name)
        implements Procession {
    public enum Role {
        FOUNDER("Bell founder"),WAX("Pattern maker"),WICK("Lamp keeper"),BASKET("Bread carrier"),
        TUNER("Tuner"),NOTE("Song collector"),VELLUM("Portrait painter"),BUD("Flower seller"),
        TONGS("Forge hand"),LANTERN("Night porter"),SPOOL("Ribbon dyer"),MEASURE("Lace buyer");
        public final String office;
        Role(String title){office=title;}
        public boolean gallery(){return this==VELLUM || this==BUD;}
        public boolean road(){return ordinal()>=TONGS.ordinal();}
        public boolean court(){return this==TUNER || this==NOTE;}
        public boolean under(){return ordinal()<TUNER.ordinal();}
    }
    public static final List<BellFoundry> ALL=StreetPartners.roster();
    public static BellFoundry get(int number){return number>0 && number<=ALL.size()?ALL.get(number-1):null;}
    static BellFoundry read(int id,Archetype type){
        var f=get(id);
        return f!=null && f.post.archetype()==type?f:null;
    }
    static BellFoundry at(int x,int y,int z,Archetype type){
        if(y!=1 && y!=17 || abs(x)<178 || abs(x)>288)return null;
        for(var h:ALL){
            var p=h.post;
            if(p.lx()==x && p.ly()==y && p.lz()==z && p.archetype()==type)return h;
        }
        return null;
    }
    @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.HOST;}
    public boolean first(){return id%2==1;}
    public int pair(){return (id-1)/2;}
    public BellFoundry other(){return get(first()?id+1:id-1);}
    public String shortName(){return name.substring(0,name.indexOf(' '));}
    public String district(){
        if(job.road())return (post.lx()<0?"West":"East")+(job==Role.TONGS || job==Role.LANTERN?" Coppersmiths":" Silk Road");
        if(job.gallery())return "The Portrait Walk";
        return job.court()?(post.lx()<0?"The Wren's Nest":"Heron Court"):house.title;
    }
    public int period(){return job.road()?632:job.gallery()?518:554;}
    public int offset(){return pair()*137;}
    public double beat(double time){
        double t=time+offset();
        return t-period()*floor(t/period());
    }
    @Override public double local(double time){return beat(time)/period();}
    public double call(double time){
        double t=beat(time);
        return first()?span(t,235,241,278,284)+span(t,341,347,379,385):
            span(t,286,293,332,339);
    }
    public double meet(double time){return span(beat(time),43,223,402,period()-9);}
    public double tap(double time){
        double t=beat(time);
        return span(t,199,216,221,234)+span(t,388,395,402,414);
    }
    @Override public LoftFolk.Step step(double time){
        double b=beat(time),u=meet(time),v=1-u;
        double q=span(b,109,206,413,period()-67);
        double w=clamp(1-span(b,36,53,200,222)-span(b,402,416,period()-28,period()-4),0.,1.);
        int s=house.side;
        double x,z,yaw;
        switch(job){
            case FOUNDER -> {
                x=s*(197-5.078-1.884*v);z=row+s*(.104+1.92*v);
                yaw=s*(-90+180*v);w=max(w,span(b,178,198,401,427));
            }
            case WAX -> {
                // Work from the shoulder. Leave the aisle through the middle
                // of the stone open to visitors even during a hammer stroke.
                double seat=span(b,177,221,405,447);
                x=s*(197-1.676-1.305*seat);
                z=row+.816*u+(.104*s-(house.bank()<0?11.932:9.28))*v;
                yaw=s*(90+27*seat);
            }
            case WICK -> {
                x=s*(197+2.034+.604*q);z=row+s*(.788-8.448*v);yaw=s*(90-180*v);
            }
            case BASKET -> {
                x=s*(197+.361+.136*v);z=row+s*(.788+6.347*v);yaw=-90*s;
            }
            case TUNER -> {
                x=s*(205.28+3.385*v);z=-214.934-.154*v;yaw=151*s*v;
            }
            case NOTE -> {
                x=s*(205.28-8.226*v);z=-212.247+.833*v;yaw=180*s-91*s*v;
            }
            case VELLUM -> {
                x=-180.258+.267*v;z=row-7.609*v;yaw=-90+180*v;
            }
            case BUD -> {
                x=-178.043+1.279*v;z=row+7.334*v;yaw=90-180*v;
            }
            case TONGS,SPOOL -> {
                x=s*(288.174+.632*v);z=row-(job==Role.TONGS?14.882:11.668)*v;yaw=s*(90-180*v);
            }
            case LANTERN,MEASURE -> {
                x=s*(285.913-.683*v);z=row+(job==Role.LANTERN?11.351:15.014)*v;yaw=s*(-90+180*v);
            }
            default -> throw new IllegalStateException(job.name());
        }
        return new LoftFolk.Step(x-post.lx(),z-post.lz(),(float)yaw,w);
    }
}
