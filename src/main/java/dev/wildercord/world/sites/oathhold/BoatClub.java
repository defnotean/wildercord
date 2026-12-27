package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** A name and an errand on one side of a canal. An address survives
 * reordering of the register. The speaker stays the same on every visit. */
record BoatClub(Season gate,int seat,String name,String trade,String hello,String question,String story,String again,
                PlannedSpawn post,int toX,int toZ,int dx,int dz){
    private record Place(Archetype job,int u,int v,int endU,int endV,int du,int dv){}
    private static final Place[] BERTHS={
        new Place(GUILD_RECEPTIONIST,-6,26,-5,25, 2,-1),
        new Place(FISHMONGER_SAILOR,6,26,5,27, -2,-1),
        new Place(BAKER_COOK,-12,10,-12,11, 1,0),
        new Place(CLOTHIER_TAILOR,12,10,12,9, -1,0),
        new Place(CARPENTER_MASON,-12,21,-12,20, 1,0),
        new Place(SCHOLAR_SCRIBE,12,21,12,22, -1,0),
        new Place(ALCHEMIST_HERBALIST,-9,11,-7,12, -2,-1),
        new Place(FISHMONGER_SAILOR,9,9,8,14, 2,1),
        new Place(TOWNSFOLK,-9,21,-8,18, -2,0),
        new Place(NOBLE_PATRON,9,22,7,20, 2,-1),
        new Place(FISHMONGER_SAILOR,-5,7,-6,4, 2,1),
        new Place(CARPENTER_MASON,5,6,6,3, -2,2),
        new Place(TOWNSFOLK,-5,13,-5,15, 2,1),
        new Place(BAKER_COOK,6,14,6,10, -2,2),
        new Place(BLACKSMITH,-6,20,-6,16, 2,-2),
        new Place(SCHOLAR_SCRIBE,5,18,5,21, -2,-1)
    };
    static final List<BoatClub> ALL;
    private static final Map<Integer,BoatClub> BY_POST=new HashMap<>();
    static {
        var out=new ArrayList<BoatClub>();
        for(var port:Season.PORTS){
            var copy=CanalLetters.rows(port);
            if(copy.length!=BERTHS.length)throw new IllegalStateException(port.name);
            for(int i=0;i<BERTHS.length;i++){
                var r=BERTHS[i];
                int dx=port.face*r.du,dz=port.face*r.dv;
                var post=new PlannedSpawn(port.x(r.u),1,port.z(r.v),r.job,9,
                    Math.round((float)toDegrees(atan2(-dx,dz))));
                var word=copy[i];
                var entry=new BoatClub(port,i,word.name(),word.trade(),word.hello(),word.ask(),word.reply(),word.later(),
                    post,port.x(r.endU),port.z(r.endV),dx,dz);
                if(BY_POST.put(entry.id(),entry)!=null)throw new IllegalStateException(entry.name);
                out.add(entry);
            }
        }
        ALL=List.copyOf(out);
    }
    static BoatClub at(Season g,int seat){return ALL.get(g.ordinal()*BERTHS.length+seat);}
    boolean judge(){return seat==0;}
    boolean rival(){return seat==1;}
    boolean vendor(){return seat>=2 && seat<=5;}
    int id(){return post.lx()*2048+post.lz();}
    static BoatClub find(int x,int y,int z,Archetype job){
        return y==1 && Season.near(x,z)!=null?read(x*2048+z,job):null;
    }
    static BoatClub read(int k,Archetype job){
        var b=BY_POST.get(k);
        return b!=null && b.post.archetype()==job?b:null;
    }
}
