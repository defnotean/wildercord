package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Dispatch by the road clocks. A clerk files the sealed letter on the
 * return walk. Across the street a groom carries water to the horse. */
public record RelayHand(int id,PostHouse house,boolean clerk,PlannedSpawn post,String name)
        implements Procession {
    public static final List<RelayHand> ALL=roster();
    private static List<RelayHand> roster(){
        var list=new ArrayList<RelayHand>();
        add(list,PostHouse.SUN,"Ada Reedwick",SCHOLAR_SCRIBE,"Ilia Moor",TOWNSFOLK);
        add(list,PostHouse.SILK,"Nessa Lark",CLOTHIER_TAILOR,"Arlo Brier",BAKER_COOK);
        add(list,PostHouse.LION,"Vera Halberd",TOWNSFOLK,"Quinn Alder",BLACKSMITH);
        add(list,PostHouse.BELL,"Sion Wax",SCHOLAR_SCRIBE,"Linn Candler",ALCHEMIST_HERBALIST);
        return List.copyOf(list);
    }
    private static void add(List<RelayHand> q,PostHouse h,String desk,Archetype job,String groom,Archetype other){
        for(boolean left:new boolean[]{true,false}){
            int u=left?14:-12;
            var p=new PlannedSpawn(h.x(u,0),h.deck()+1,h.z(u,0),left?job:other,4,h.road.yaw()+180);
            q.add(new RelayHand(q.size()+1,h,left,p,left?desk:groom));
        }
    }
    public static RelayHand get(int id){return id>0 && id<=ALL.size()?ALL.get(id-1):null;}
    static RelayHand read(int id,Archetype job){
        var f=get(id);
        return f!=null && f.post.archetype()==job?f:null;
    }
    public static RelayHand at(int x,int y,int z,Archetype job){
        int n=min(abs(x),abs(z));
        if(n!=12 && n!=14)return null;
        for(var a:ALL){
            var p=a.post;
            if(p.lx()==x && p.ly()==y && p.lz()==z && p.archetype()==job)return a;
        }
        return null;
    }
    public RelayHand other(){return get(id+(clerk?1:-1));}
    @Override public LoftFolk.Trade gesture(){return clerk?LoftFolk.Trade.FOLDER:LoftFolk.Trade.NECTAR;}
    public static final int PERIOD=323;
    public int offset(){return house.ordinal()*73;}
    public double beat(double t){
        double b=t+offset();
        return b-PERIOD*floor(b/PERIOD);
    }
    @Override public double local(double t){return beat(t)/PERIOD;}
    public double call(double t){
        double b=beat(t)-(clerk?0:42);
        return SunBearer.span(b,75,82,109,116);
    }
    public double pumpBeat(double t){
        double n=beat(t);
        return n<102?n%51:-1;
    }
    public double handle(double t){
        return .207-.587*SunBearer.span(pumpBeat(t),2,13,24,44);
    }
    public double seal(double t){
        double b=beat(t);
        return SunBearer.span(b,13,19,27,36)+SunBearer.span(b,37,43,51,58);
    }
    public double offer(double t){return SunBearer.span(beat(t),204,219,245,267);}
    @Override public LoftFolk.Step step(double t){
        double b=beat(t);
        double across=SunBearer.span(b,152,197,269,314);
        double turn=SunBearer.span(b,clerk?139:163,clerk?173:190,271,309);
        double greet=SunBearer.span(b,clerk?62:105,clerk?77:119,clerk?112:153,clerk?126:164);
        double u=clerk?.844*across:-1.907*across;
        double v=clerk?-1.062+2.076*across:-1.081+1.084*across;
        double yaw=house.road.yaw()+180-(clerk?180:90)*turn+(clerk?-51:56)*greet;
        var d=house.gate.face();
        return new LoftFolk.Step(d.getStepZ()*u+d.getStepX()*v,d.getStepZ()*v-d.getStepX()*u,
            (float)yaw,clamp(1-SunBearer.span(b,138,152,197,209)-SunBearer.span(b,268,283,307,320),0.,1.));
    }
}
