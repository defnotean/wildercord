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

import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.PostFolk.ease;

/** Individuals with a task at both ends of the same errand. Short
 * rounds work longer at the bench. Loaded halfway through a round,
 * they rejoin their own lane on foot. */
public record WingMaker(int id,String name,Job job,PlannedSpawn post,int dx,int dz,
        float turn,String story) implements Procession {
    public enum Job {
        COIL("Spring winder",JEWELER_BANKER,Trade.SPOOL,GardenStreet.APRICOT),
        GLASS("Eye painter",ALCHEMIST_HERBALIST,Trade.LEDGER,GardenStreet.POOL),
        LACER("Silk braider",CLOTHIER_TAILOR,Trade.LACER,GardenStreet.LILAC),
        DRAFT("Pattern maker",SCHOLAR_SCRIBE,Trade.FOLDER,GardenStreet.ASTER),
        GRAIN("Feed seller",FISHMONGER_SAILOR,Trade.BEARER,GardenStreet.MINT),
        FILE("Joint fitter",CARPENTER_MASON,Trade.PATCH,GardenStreet.STONE),
        NOTE("Tunemaker",TOWNSFOLK,Trade.CHOIR,GardenStreet.KESTREL),
        LANTERN("Lamplighter",TOWNSFOLK,Trade.TAPER,GardenStreet.CINDER),
        TENDER("Flight keeper",FISHMONGER_SAILOR,Trade.HOST,GardenStreet.POOL),
        TOOL("Rivet smith",BLACKSMITH,Trade.CUTTER,GardenStreet.APRICOT),
        BLADE("Feather smith",BLACKSMITH,Trade.PATCH,GardenStreet.CINDER);
        public final String title;
        public final GardenStreet colour;
        final Archetype role;
        final Trade gesture;
        Job(String title,Archetype role,Trade gesture,GardenStreet colour){
            this.title=title;this.role=role;this.gesture=gesture;this.colour=colour;
        }
    }
    private static final Map<Long,WingMaker> BY_STONE=new HashMap<>();
    public static final List<WingMaker> ALL=make();
    private static List<WingMaker> make(){
        var list=new ArrayList<WingMaker>();
        RollOfBrass.each((x,z,u,v,y,r,j,n,s)->{
            var post=new PlannedSpawn(x,1,z,j.role,5+abs(u)+abs(v),y);
            var a=new WingMaker(list.size()+1,n,j,post,u,v,r,s);
            list.add(a);
            if(BY_STONE.put(BlockPos.asLong(x,1,z),a)!=null)throw new IllegalStateException(n);
        });
        return List.copyOf(list);
    }
    public static WingMaker get(int id){return id<1 || id>ALL.size()?null:ALL.get(id-1);}
    static WingMaker at(int x,int y,int z,Archetype job){
        if(y!=1 || x> -26 || x< -194 || z<30 || z>130)return null;
        var a=BY_STONE.get(BlockPos.asLong(x,y,z));
        return a==null || a.job.role!=job?null:a;
    }
    static WingMaker read(int id,Archetype job){
        var a=get(id);
        return a==null || a.job.role!=job?null:a;
    }
    public Trade gesture(){return job.gesture;}
    public String place(){
        return post.lx()>=-45?"Birdsong Walk":post.lx()>=-122?"The Market Road":
              post.lz()>106?"The Flight Yard":post.lx()>=-135?"Rivet Lane":"The Great Forge";
    }
    public int period(){return 283+floorMod(157*id,103)+18*(abs(dx)+abs(dz));}
    public double local(double t){
        double q=(t+387.83*id)/period();
        return q-floor(q);
    }
    public LoftFolk.Step step(double t){
        double r=local(t),h=r*2%1;
        int dir=r<.5?1:-1;
        double offset=floorMod(id,4)*.017;
        double q=ease(h,.115+offset,.752+offset);
        double u=dir>0?q:1-q;
        double v=(sin(h*2*PI)*.053+.038*cos(id*.79))*sin(q*PI);
        double work=1-ease(h,.034+offset,.181+offset)+ease(h,.692+offset,.823+offset);
        float face=(h<.48)==(dir==1)?post.yaw():turn;
        float walk=(float)toDegrees(atan2(-dir*dx,dir*dz));
        return new LoftFolk.Step(dx*u+(dx==0?v:0),dz*u+(dz==0?v:0),
            net.minecraft.util.Mth.rotLerp((float)work,walk,face),work);
    }
}
