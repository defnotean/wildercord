package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Each person looks after one bank. The carrier fills up at the tap
 * and waits by the path for the keeper with a can. Both put down their
 * work to talk. Only a meeting in the world can fill the second can. */
public record Gardener(int id,SeedBed bed,boolean keeper,PlannedSpawn post) {
    public static final int MEET=340;
    public static final List<Gardener> ALL=roster();
    private static List<Gardener> roster(){
        var all=new ArrayList<Gardener>();
        Archetype[] keep={ALCHEMIST_HERBALIST,TOWNSFOLK,CLOTHIER_TAILOR,SCHOLAR_SCRIBE,BAKER_COOK};
        Archetype[] carry={STREET_SWEEPER,FISHMONGER_SAILOR,CARPENTER_MASON,TOWNSFOLK};
        for(var b:SeedBed.ALL)for(int s:new int[]{1,-1}){
            int n=b.row()+b.street().ordinal()*7;
            var job=s==1?keep[n%keep.length]:carry[(n+2)%carry.length];
            var p=new PlannedSpawn(b.x(s*9,s*3),1,b.z(s*9,s*3),job,14,b.yaw()+(s==1?0:180));
            all.add(new Gardener(all.size()+1,b,s==1,p));
        }
        return List.copyOf(all);
    }
    public Gardener other(){return ALL.get((id-1)^1);}
    public String name(){
        var r=GardenPair.lives(bed);
        return keeper?r.keeper():r.carrier();
    }
    public String story(){
        var r=GardenPair.lives(bed);
        return keeper?r.first():r.second();
    }
    public static Gardener get(int id){return id<=0 || id>ALL.size()?null:ALL.get(id-1);}
    static Gardener read(int i,Archetype job){
        var f=get(i);
        return f!=null && f.post.archetype()==job?f:null;
    }
    static Gardener at(int x,int y,int z,Archetype job){
        if(y!=1 || (max(abs(x),abs(z))!=581 && max(abs(x),abs(z))!=587))return null;
        var b=SeedBed.at(x,z);
        if(b!=null)for(int i=0;i<2;i++){
            var f=ALL.get(2*b.id()+i);
            if(f.post.archetype()==job && f.post.lx()==x && f.post.lz()==z)return f;
        }
        return null;
    }

    public int period(){return 488+bed.id()*7%41;}
    public int local(long t){return floorMod(t+bed.id()*187L+bed.street().side*137L,period());}
    private static double path(double t,double first,double last){
        // Linear travel with eight ticks of ease in and out.
        double pause=8,span=last-first,x=clamp(t-first,0,span);
        return (x<pause?x*x/(2*pause):x>span-pause?span-pause-pow(span-x,2)/(2*pause):x-pause*.5)/(span-pause);
    }
    public record Mark(double dx,double dz,double yaw){}
    public Mark step(long t){
        int s=keeper?1:-1;
        int k=local(t);
        double far=15.67+(id*3%9)*.482;
        double end=keeper?137:128;
        double a=path(k,52,end),b=path(k,170+(keeper?0:5),326),c=path(k,384,469);
        double u=9+(far-9)*a-far*b+9*c;
        double v=2.998-.761*sin(PI*a)-1.968*b+1.968*c;
        double face=bed.yaw()+(keeper?0:180);
        if(k>=52 && k<end)face-=90;
        else if(k>=end && k<170)face+=13*sin(.145*k);
        else if(k>=170 && k<319)face+=97;
        else if(k>=319 && k<384)face+=180;
        else if(k>=384 && k<465)face-=78;
        var out=bed.outward();
        return new Mark(s*((u-9)*out.getStepZ()+(v-3)*out.getStepX()),
            s*((v-3)*out.getStepZ()-(u-9)*out.getStepX()),face);
    }
}
