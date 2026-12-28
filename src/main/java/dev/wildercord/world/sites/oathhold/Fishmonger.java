package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** At the edges of each pool a cook competes with a song seller.
 * The people between the booths and the water actually go to both. */
public record Fishmonger(int id,String name,Job job,int side,int hand,PlannedSpawn post) implements Procession {
    public enum Job{
        COOK("Ship's Cook",BAKER_COOK,11,0),SONG("Song Seller",SCHOLAR_SCRIBE,11,0),
        ANGLER("Pool Keeper",FISHMONGER_SAILOR,6,0),BIRD("Lantern Painter",CARPENTER_MASON,6,0),
        KITCHEN("Galley Hand",BAKER_COOK,10,3),SINGER("Abbey Singer",TOWNSFOLK,10,3),
        NET("Net Runner",STREET_SWEEPER,4,4),LOVER("Eavesdropper",NOBLE_PATRON,4,4);
        public final String title;
        final Archetype trade;
        final int x,z;
        Job(String title,Archetype trade,int x,int z){this.title=title;this.trade=trade;this.x=x;this.z=z;}
    }
    private static final Job[] JOBS=Job.values();
    public static final List<Fishmonger> ALL=plan();
    private static List<Fishmonger> plan(){
        String[] names={"Ivy Fluke","Lev Foxglove","Bo Wren","Lulu Quay","Farris Egg","Saul Rye","Ines Ring","Marcel Bell",
            "Hettie Roux","Sylvie Spool","Ollie Wing","Oona Stem","Seren Bracken","Heath Finch","Hana Shoal","Teo Bright"};
        var list=new ArrayList<Fishmonger>();
        for(int s:new int[]{-1,1})for(var j:JOBS){
            int d=(j.ordinal()%2==0?-1:1)*s;
            float yaw=j.x==11?s<0?180:0:j.x==6?90*d*s:s>0?180:0;
            var p=new PlannedSpawn(MoonScale.X+j.x*d*s,2,s*(MoonScale.Z+j.z),j.trade,6,yaw);
            list.add(new Fishmonger(list.size()+1,names[list.size()],j,s,d,p));
        }
        return List.copyOf(list);
    }
    public static Fishmonger get(int id){return id>0 && id<=ALL.size()?ALL.get(id-1):null;}
    static Fishmonger read(int id,Archetype job){
        var f=get(id);
        return f!=null && f.job.trade==job?f:null;
    }
    static Fishmonger at(int x,int y,int z,Archetype job){
        if(y!=2 || abs(x-MoonScale.X)>11 || abs(abs(z)-MoonScale.Z)>4)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.lz()==z && f.job.trade==job)return f;
        return null;
    }
    @Override public Trade gesture(){return Trade.HOST;}
    private double tick(double t){
        double v=t+52*(side+1)+81*(hand+1);
        return v-400*floor(v/400);
    }
    @Override public double local(double t){return tick(t)/400;}
    public double offer(double t){
        return switch(job.x){
            case 11,10->span(tick(t),20,42,66,94);
            case 6->span(tick(t),229,269,296,333);
            default->span(tick(t),130,162,190,223);
        };
    }
    public double call(double t){
        double u=tick(t);
        return switch(job.x){
            case 11->span(u,4,9,44,51);
            case 10->span(u,54,61,92,98);
            case 6->span(u,281,293,331,342);
            default->span(u,231,244,277,282);
        };
    }
    @Override public Step step(double t){
        double q=tick(t),u=span(q,102,182,276,365);
        int d=side*hand;
        float front=side<0?180:0,back=side<0?0:180;
        if(job.x==11)return new Step(d*(.72*sin(.062832*q)-.19*offer(t)),side*(-.46+.55*offer(t)),
            (float)(front+hand*(19+21*cos(.062832*q))),1);
        if(job.x==10)return new Step(d*(.524-3.132*u),side*(.12+.211*u),q<102?back:q<276?d*90:-d*90,1);
        if(job.x==6)return new Step(.152*d*cos(.047124*q),side*(-1.07+3.812*u),
            q<102?d*90:q<182?front:q<276?(float)(front+hand*48):back,1);
        double v=span(q,46,147,317,396);
        return new Step(d*(-1.22+2.01*v),side*.06*sin(.062832*q),
            q<46?back:q<147?-90*d:q<317?(float)(back+hand*55):90*d,1);
    }
}
