package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.PostFolk.ease;
import static java.lang.Math.*;

/** One worker to each passage. Two rows may face each other
 * across the river. They never share a home marker or a name. */
public record WashDay(int id,WashLane lane,String name,PlannedSpawn post) implements Procession {
    private static final String[] GIVEN=("Abel Senna Elio Nance Pavi Rue Della Ivo Nim Tansy Lo Fenna Emmet Linet Samir Uma Tala "+
        "Jin Otis Liv Ada Pim Ole Kea Colin Tsai Mira Hanna Odil Eva Leon Lark Han Remy Paz Anik Wout Enid").split(" ");
    private static final String[] FAMILY=("Ashlett Blueway Verdin Ryebell Silk Crowell Orlo Northway Overbeck Sable Harrow Lyle "+
        "Keel Barton Tiller Stave Bywater Teasel Mendel Daro Bellows Teal Tam Fairchild Parrish Deepwell Sparks Larkspur "+
        "Chime Rourke Blythe Lao Saye Brodie Wells Bright Tomlin Jun Herring Thyme").split(" ");
    private static final Map<Long,WashDay> HOMES=new HashMap<>();
    public static final List<WashDay> ALL=WashLane.ALL.stream().map(WashDay::keeper).toList();
    private static WashDay keeper(WashLane a){
        int i=a.id(),n=floorMod(317*i+99,GIVEN.length*FAMILY.length);
        // Each of the eight doors the visitor is sent to has its own
        // family. At the other workshops neighbours may be related.
        String name=a.cat()?switch(a.district()){
            case LILAC->"Ira Tiller";
            case APRICOT->"Della Overbeck";
            case CINDER->"Abel Stave";
            case STONE->"Pavi Rill";
            case ASTER->"Ada Saye";
            case KESTREL->"Odil Pike";
            case POOL->"Samir Tomlin";
            case MINT->"Mila Heartseed";
        }:GIVEN[n%GIVEN.length]+" "+FAMILY[n/GIVEN.length];
        var job=switch(a.craft()){
            case RUG->CLOTHIER_TAILOR;case ROSE,SOAP->ALCHEMIST_HERBALIST;
            case RYE,CITRUS->BAKER_COOK;case SCREEN->SCHOLAR_SCRIBE;
            case LAMP->CARPENTER_MASON;case SAIL->FISHMONGER_SAILOR;
        };
        var q=a.local(2*a.hand(),1,-4);
        var post=new PlannedSpawn(q.getX(),1,q.getZ(),job,10,turn(a));
        var f=new WashDay(i+1,a,name,post);
        if(HOMES.put(q.asLong(),f)!=null)throw new IllegalStateException(name);
        return f;
    }
    private static float turn(WashLane a){return 90F*(a.turn()-a.hand());}
    public static WashDay get(int id){return id>0 && id<=ALL.size()?ALL.get(id-1):null;}
    static WashDay at(int x,int y,int z,Archetype job){
        if(y!=1 || abs(abs(x)-630)>34 && abs(abs(z)-630)>34)return null;
        var a=HOMES.get(BlockPos.asLong(x,y,z));
        return a!=null && a.post.archetype()==job?a:null;
    }
    static WashDay read(int id,Archetype job){
        var a=get(id);
        return a!=null && a.post.archetype()==job?a:null;
    }
    public Trade gesture(){
        return switch(lane.craft()){
            case RUG->Trade.PATCH;case ROSE->Trade.LACER;case RYE->Trade.BEARER;
            case SOAP->Trade.NECTAR;case SCREEN->Trade.FOLDER;case SAIL->Trade.SPOOL;
            case CITRUS->Trade.LEDGER;case LAMP->Trade.TAPER;
        };
    }
    public int period(){return 345+id*31%117;}
    @Override public double local(double t){
        double q=(t+id*147.17)/period();
        return q-floor(q);
    }
    @Override public Step step(double t){
        double h=local(t),p=h*2%1;
        boolean out=h<.5;
        double q=ease(p,.139,.749),v=(lane.cat()?6:8)*(out?q:1-q);
        double x=lane.facing().getStepX(),z=lane.facing().getStepZ();
        double u=-lane.hand()*.878*sin(PI*q);
        double work=1-ease(p,.072,.205)+ease(p,.683,.814);
        float yaw=lane.turn()*90+(out?0:180);
        return new Step(x*v+z*u,z*v-x*u,net.minecraft.util.Mth.rotLerp((float)work,yaw,post.yaw()),work);
    }
}
