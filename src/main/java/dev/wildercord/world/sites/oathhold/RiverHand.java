package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** The cloth on a bell rope and the four courtyards on the canal.
 * Local +x runs across the first row of warehouses. At the next bell
 * the entire street, gestures and all, turns a quarter turn. */
public record RiverHand(int id,int bend,int station,Job job,PlannedSpawn post) implements Procession {
    public enum Job {
        CATCH("Fisher",FISHMONGER_SAILOR,Trade.TAPER),
        BAIT("Crumb seller",BAKER_COOK,Trade.NECTAR),
        FLY("Fly tier",CLOTHIER_TAILOR,Trade.LACER),
        GLASS("Lookout",SCHOLAR_SCRIBE,Trade.HOST),
        RIBBON("Standard bearer",TOWNSFOLK,Trade.HOST),
        LAUNCH("Boatwright",CARPENTER_MASON,Trade.BEARER),
        READER("Water clerk",SCHOLAR_SCRIBE,Trade.LEDGER),
        SALT("Salt porter",FISHMONGER_SAILOR,Trade.FOLDER),
        HERBS("Herb seller",ALCHEMIST_HERBALIST,Trade.NECTAR),
        COIL("Line tender",TOWNSFOLK,Trade.SPOOL),
        MALLET("Bell founder",BLACKSMITH,Trade.CUTTER);
        public final String title;
        final Archetype role;
        final Trade hands;
        Job(String title,Archetype role,Trade hands){this.title=title;this.role=role;this.hands=hands;}
    }
    private record Walk(int x,int z,boolean across,int reach,Job job){}
    private static final Walk[] POINTS={
        new Walk(-17,20,true,3,Job.CATCH),
        new Walk(0,20,true,5,Job.BAIT),
        new Walk(12,20,true,4,Job.FLY),
        new Walk(20,-17,false,3,Job.GLASS),
        new Walk(20,0,false,5,Job.RIBBON),
        new Walk(20,12,false,4,Job.CATCH),
        new Walk(-9,-20,true,5,Job.LAUNCH),
        new Walk(9,-20,true,5,Job.READER),
        new Walk(-20,-9,false,5,Job.SALT),
        new Walk(-20,9,false,5,Job.HERBS),
        new Walk(-15,43,true,4,Job.COIL),
        new Walk(-4,40,true,4,Job.BAIT),
        new Walk(8,43,true,4,Job.MALLET),
        new Walk(19,40,true,4,Job.GLASS),
        new Walk(31,43,true,4,Job.RIBBON),
        new Walk(43,-15,false,4,Job.SALT),
        new Walk(40,-4,false,4,Job.FLY),
        new Walk(43,8,false,4,Job.COIL),
        new Walk(40,19,false,4,Job.BAIT),
        new Walk(43,31,false,4,Job.LAUNCH),
        new Walk(-18,64,true,4,Job.MALLET),
        new Walk(-2,67,true,6,Job.HERBS),
        new Walk(14,64,true,5,Job.SALT),
        new Walk(30,67,true,6,Job.READER),
        new Walk(45,64,true,5,Job.RIBBON),
        new Walk(59,67,true,4,Job.LAUNCH),
        new Walk(64,-18,false,4,Job.HERBS),
        new Walk(67,-2,false,6,Job.SALT),
        new Walk(64,14,false,5,Job.READER),
        new Walk(67,30,false,6,Job.MALLET),
        new Walk(64,45,false,5,Job.GLASS),
        new Walk(67,59,false,4,Job.COIL)
    };
    public static final List<RiverHand> ALL=collect();
    public static final String[] BELLS={"Lead","Salt","Fire","Rain"};
    public static final String[] FISH={"Tinsnip","Lacemaker","Ember","Bluecap"};
    public static int x(int k,int u,int v){return switch(k){case 0->u;case 1->-v;case 2->-u;default->v;};}
    public static int z(int k,int u,int v){return x(k,v,-u);}
    public static BlockPos offset(BlockPos h,int k,int u,int y,int v){
        return h.offset(x(k,u+600,v+600),y,z(k,u+600,v+600));
    }
    private static List<RiverHand> collect(){
        var out=new ArrayList<RiverHand>();
        for(int k=0;k<4;k++)for(int i=0;i<POINTS.length;i++){
            var a=POINTS[i];
            int u=a.x+600,v=a.z+600;
            int cross=a.across?a.z:a.x;
            // From the near wall face out, from the docks face back
            // over the water. The back row faces the passers-by.
            boolean forward=cross==20 || cross==43 && a.job==Job.MALLET || cross==64;
            float yaw=(a.across?0:-90)+(forward?0:180)+k*90;
            var role=a.job.role;
            if((i+2*k)%5==0)role=role==TOWNSFOLK?CLOTHIER_TAILOR:TOWNSFOLK;
            if((i+k)%7==0 && role==SCHOLAR_SCRIBE)role=JEWELER_BANKER;
            if(i==20 && k==2)role=CARPENTER_MASON;
            var post=new PlannedSpawn(x(k,u,v),1,z(k,u,v),role,a.reach+2,yaw);
            out.add(new RiverHand(out.size()+1,k,i,a.job,post));
        }
        return List.copyOf(out);
    }
    public static RiverHand get(int id){return id<=0 || id>ALL.size()?null:ALL.get(id-1);}
    static RiverHand read(int n,Archetype job){
        var a=get(n);
        return a!=null && a.post.archetype()==job?a:null;
    }
    static RiverHand at(int x,int y,int z,Archetype job){
        if(y!=1 || abs(x)<575 || abs(x)>670 || abs(z)<575 || abs(z)>670)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.lz()==z && f.post.archetype()==job)return f;
        return null;
    }
    public String name(){return MooringStories.line(this).name();}
    public String story(){return MooringStories.line(this).memory();}
    public Trade gesture(){return job.hands;}
    public int period(){return 357+id*53%137;}
    public double local(double t){
        double f=(t+station*177+bend*34)/period();
        return f-floor(f);
    }
    private static double g(double t){double v=clamp(t,0,1);return v*v*(3-2*v);}
    public LoftFolk.Step step(double t){
        var a=POINTS[station];
        double f=local(t),u=g((f-.137)/.345),v=g((f-.596)/.329);
        double d=(u-v-.5)*2*(a.reach-.39);
        double duty=1-g((f-.094)/.051)+g((f-.429)/.063)-g((f-.559)/.063)+g((f-.892)/.073);
        int dx=x(bend,a.across?1:0,a.across?0:1);
        int dz=z(bend,a.across?1:0,a.across?0:1);
        float walk=(float)toDegrees(atan2(-dx,dz))+(f<.538?0:180);
        float yaw=net.minecraft.util.Mth.rotLerp((float)duty,walk,post.yaw());
        return new LoftFolk.Step(dx*d,dz*d,yaw,duty);
    }
}
