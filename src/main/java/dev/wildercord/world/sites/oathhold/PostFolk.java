package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** A clerk and a walker meet on the postal road between two blocks.
 * They work their own side from one doorway to the next. The two
 * meetings in a round are for the collection and the reply. */
public record PostFolk(int id,PostRoad road,int side,Job job,PlannedSpawn post) implements Procession {
    public enum Job {
        BIRD("Bird tender",FISHMONGER_SAILOR,Trade.HOST),
        BELL("Night runner",TOWNSFOLK,Trade.TAPER),
        FLAG("Semaphore hand",CLOTHIER_TAILOR,Trade.LACER),
        SHEET("Paper carrier",CARPENTER_MASON,Trade.BEARER),
        GUIDE("Letter runner",TOWNSFOLK,Trade.FOLDER),
        PRESS("Stamp maker",BLACKSMITH,Trade.CUTTER),
        SEAL("Seal cutter",JEWELER_BANKER,Trade.PATCH),
        GLUE("Binder",ALCHEMIST_HERBALIST,Trade.NECTAR),
        WRITER("Letter writer",SCHOLAR_SCRIBE,Trade.LEDGER),
        CLERK("Reader",SCHOLAR_SCRIBE,Trade.READER);
        public final String title;
        final Archetype role;
        final Trade gesture;
        Job(String title,Archetype role,Trade gesture){this.title=title;this.role=role;this.gesture=gesture;}
    }
    private static final Map<Long,PostFolk> BY_STONE=new HashMap<>();
    public static final List<PostFolk> ALL=make();
    private static List<PostFolk> make(){
        var list=new ArrayList<PostFolk>();
        for(var f:PostRoad.ALL)for(int i=0;i<2;i++){
            int id=list.size()+1,s=i*2-1;
            int turn=f.turn();
            // Both home markers stay in the reserved block. On the
            // outward journey the clerk steps out towards the boxes.
            var a=f.local(s<0?-2:1,1,0);
            Job job=Job.values()[(i==0?floorMod(f.id()*7+f.road(),5):5+floorMod(f.id()/5+f.road()*3,5))];
            float yaw=90*(s+turn);
            var post=new PlannedSpawn(a.getX(),1,a.getZ(),job.role,12,yaw);
            var hand=new PostFolk(id,f,s,job,post);
            list.add(hand);
            BY_STONE.put(a.asLong(),hand);
        }
        return List.copyOf(list);
    }
    public static PostFolk get(int id){return id>0 && id<=ALL.size()?ALL.get(id-1):null;}
    static PostFolk at(int x,int y,int z,Archetype role){
        int r=max(abs(x),abs(z));
        if(y!=1 || r!=668 && r!=671)return null;
        var f=BY_STONE.get(net.minecraft.core.BlockPos.asLong(x,y,z));
        return f==null || f.post.archetype()!=role?null:f;
    }
    static PostFolk read(int id,Archetype role){
        var f=get(id);
        return f==null || f.post.archetype()!=role?null:f;
    }
    public PostFolk partner(){return get(id-side);}
    public int period(){return 710+floorMod(road.id()*157,151);}
    public double local(double t){
        double f=(t+road.id()*293)/period();
        return f-floor(f);
    }
    public Trade gesture(){return job.gesture;}
    public String name(){return PostOffice.name(id);}
    public static double ease(double t,double a,double b){
        double u=clamp((t-a)/(b-a),0,1);
        return (3-2*u)*u*u;
    }
    public double bench(double t){
        double f=local(t)*2%1;
        return 1-ease(f,.034,.092)+ease(f,.906,.971);
    }
    public double sorting(double t){
        double h=local(t)*2%1;
        return ease(h,.353,.438)-ease(h,.554,.63);
    }
    public LoftFolk.Step step(double t){
        double f=local(t);
        int up=f<.5?1:-1;
        double h=f*2%1;
        double span=8.427+.631*cos(id*2.319);
        double a=ease(h,.076,.412),b=ease(h,.584,.919);
        double along=span*(a+b-1)*up*side;
        double meet=bench(t);
        double stop=sorting(t);
        double shift=(side>0?.784:0)-side*(.193*(1-stop)+.091*sin(h*2*PI)+.179*stop);
        double x=shift*RiverHand.x(road.turn(),1,0)+along*RiverHand.x(road.turn(),0,1);
        double z=shift*RiverHand.z(road.turn(),1,0)+along*RiverHand.z(road.turn(),0,1);
        double work=stop+meet;
        float face=post.yaw()+180;
        float walk=road.turn()*90+(side*up>0?0:180);
        if(stop>0)face=post.yaw();
        return new LoftFolk.Step(x,z,net.minecraft.util.Mth.rotLerp((float)work,walk,face),work);
    }
}
