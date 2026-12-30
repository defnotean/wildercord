package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** One neighbourhood per row of pews. Each household sends people
 * to the four walks and to the nave. Pace, work and clothes are
 * independent of the part of the pilgrimage a player has reached. */
public record LoftFolk(int id,GardenStreet street,Trade trade,PlannedSpawn post) implements Procession {
    @Override public Trade gesture(){return trade;}
    @Override public boolean slow(){return trade.pew();}
    public enum Trade {
        FOLDER(true,4,SCHOLAR_SCRIBE,
            new int[]{18,36,54,74,95,115,135,163},new int[]{-52}),
        SPOOL(true,4,CLOTHIER_TAILOR,
            new int[]{27,45,64,85,105,123,144,175},new int[]{-53}),
        CUTTER(false,4,BLACKSMITH,
            new int[]{180},new int[]{-71,-91,-109,-127,-145,-163,-181,-198}),
        TAPER(false,4,BAKER_COOK,
            new int[]{182},new int[]{-81,-101,-118,-136,-154,-172,-190,-205}),
        NECTAR(true,5,ALCHEMIST_HERBALIST,
            new int[]{47,63,79,95,113,131,150,171},new int[]{-210}),
        LEDGER(true,4,SCHOLAR_SCRIBE,
            new int[]{54,71,87,104,122,141,161,178},new int[]{-209}),
        LACER(false,5,CLOTHIER_TAILOR,
            new int[]{42},new int[]{-88,-104,-119,-135,-150,-168,-184,-199}),
        PATCH(false,5,CARPENTER_MASON,
            new int[]{116},new int[]{-68,-87,-107,-127,-146,-166,-184,-199}),
        HOST(false,3,TOWNSFOLK,
            new int[]{148,152,148,152,114,114,114,114},new int[]{-57,-64,-73,-82,-60,-77,-97,-118}),
        CHOIR(true,2,PRIEST_CLERIC,
            new int[]{144},new int[]{-99,-109,-119,-129,-139,-149,-159,-169}),
        READER(true,2,SCHOLAR_SCRIBE,
            new int[]{156},new int[]{-99,-109,-119,-129,-139,-149,-159,-169}),
        BEARER(false,6,NOBLE_PATRON,
            new int[]{148,152,148,152,148,152,148,152},new int[]{-94,-104,-114,-124,-134,-144,-154,-164});
        public final boolean across;
        public final int reach;
        final Archetype job;
        final int[] x,z;
        Trade(boolean across,int reach,Archetype job,int[] x,int[] z){
            this.across=across;this.reach=reach;this.job=job;this.x=x;this.z=z;
        }
        public boolean pew(){return this==CHOIR || this==READER;}
    }

    public static final List<LoftFolk> ALL=roll();
    static final int Y=OathholdOrigin.ACROPOLIS_Y+1;
    private static List<LoftFolk> roll(){
        var out=new ArrayList<LoftFolk>();
        for(var trade:Trade.values())for(var a:GardenStreet.ALL){
            int i=a.ordinal();
            int x=trade.x[i%trade.x.length],z=trade.z[i%trade.z.length];
            float yaw=switch(trade){
                case FOLDER,LEDGER->0;
                case SPOOL,NECTAR,CHOIR,READER,BEARER->180;
                case CUTTER,PATCH->90;
                case TAPER,LACER->-90;
                case HOST->x==152?90:-90;
            };
            var job=trade.job;
            if(i%3==1 && (trade==Trade.NECTAR || trade==Trade.FOLDER || trade==Trade.CHOIR))job=TOWNSFOLK;
            if(i%3==2 && (trade==Trade.BEARER || trade==Trade.TAPER || trade==Trade.HOST))job=PRIEST_CLERIC;
            if(i%4==0 && trade==Trade.CUTTER)job=CARPENTER_MASON;
            var place=new PlannedSpawn(x,Y,z,job,trade.reach+2,yaw);
            out.add(new LoftFolk(out.size()+1,a,trade,place));
        }
        return List.copyOf(out);
    }
    public static LoftFolk get(int n){return n<=0 || n>ALL.size()?null:ALL.get(n-1);}
    static LoftFolk read(int n,Archetype job){
        var r=get(n);
        return r!=null && r.post.archetype()==job?r:null;
    }
    static LoftFolk at(int x,int y,int z,Archetype job){
        if(y!=Y || x<15 || z>-50 || z< -211)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.lz()==z && f.post.archetype()==job)return f;
        return null;
    }
    public String name(){return LampVoices.get(id).name();}
    public String story(){return LampVoices.get(id).story();}
    public String work(){
        return switch(trade){
            case FOLDER->"Paper maker";
            case SPOOL->"Silk dyer";
            case CUTTER->"Glass cutter";
            case TAPER->"Candle maker";
            case NECTAR->"Flower tender";
            case LEDGER->"Names clerk";
            case LACER->"Wing lacemaker";
            case PATCH->"Frame mender";
            case HOST->"Usher";
            case CHOIR->"Chorister";
            case READER->"Reader";
            case BEARER->"Lamp bearer";
        };
    }
    public boolean nave(){return trade.pew() || trade==Trade.BEARER;}
    public int period(){return trade==Trade.BEARER?450:trade.pew()?497+7*(id%7):349+id*29%139;}
    public double local(double t){
        double p=period();
        double beat=t+(trade==Trade.BEARER?19*street.ordinal():id*239);
        return (beat-p*floor(beat/p))/p;
    }

    /** Walk to the far end, work there, and carry the result back.
     * The outer shoulders of the path leave the middle open. */
    public record Step(double dx,double dz,float yaw,double work){}
    private static double ease(double u){u=clamp(u,0,1);return u*u*(3-2*u);}
    public Step step(double t){
        double f=local(t);
        double go=ease((f-.029)/.321);
        double back=ease((f-.54)/.324);
        double v=2*(go-back)-1;
        double k=trade.pew()?.88:trade.reach-.39;
        double along=k*v;
        // The neighbouring row's desk is five blocks south of this
        // post. Come back as far as the end of our own bench, leaving
        // room for the two readers. Keep the full northern lamp round.
        // Work still happens at both ends and eases into each turn.
        if(trade==Trade.BEARER && street.ordinal()>0)
            along=-k+(3.51+k)*(go-back);
        double work=ease((f-.814)/.070)+1-ease(f/.071)
            +ease((f-.32)/.055)*(1-ease((f-.51)/.059));
        float moving=trade.across?(go>0 && f<.504?-90:90):f<.505?0:180;
        if(trade.pew())moving=180;
        float yaw=net.minecraft.util.Mth.rotLerp((float)work,moving,post.yaw());
        return new Step(trade.across?along:0,trade.across?0:along,yaw,work);
    }
}
