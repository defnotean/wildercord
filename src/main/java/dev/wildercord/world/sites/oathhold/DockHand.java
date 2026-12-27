package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.PostFolk.ease;
import static java.lang.Math.*;

/** Independent shoreside rounds. People keep the middle clear for
 * carts and never cross the landing planks of the two flagships. */
public record DockHand(int id,Job job,String name,PlannedSpawn post,int span,int side,Manifest vessel) implements Procession {
    public enum Job {
        HAUL("Porter",TOWNSFOLK,Trade.BEARER),
        WINCH("Winch tender",CARPENTER_MASON,Trade.PATCH),
        DIVER("Pearl diver",FISHMONGER_SAILOR,Trade.NECTAR),
        FRUIT("Fruit seller",BAKER_COOK,Trade.HOST),
        SOUND("Lead caster",FISHMONGER_SAILOR,Trade.LACER),
        LOAN("Bond clerk",SCHOLAR_SCRIBE,Trade.LEDGER),
        LENS("Lamp trimmer",ALCHEMIST_HERBALIST,Trade.TAPER),
        SHRIMP("Shrimp seller",FISHMONGER_SAILOR,Trade.SPOOL);
        public final String name;
        final Archetype role;
        final Trade gesture;
        Job(String name,Archetype role,Trade gesture){this.name=name;this.role=role;this.gesture=gesture;}
    }
    private static final String[] GIVEN=("Ian Pam Tom Alix Ora Val Wei June Anka Louie Hugh Sol Arlo Mina Erin Wally Opal Curtis Di Dorian "+
        "Fern Joel Miranda Amber Roc Marin Jia Irene Leonid Fara Aru Moana Rainie").split(" ");
    private static final String[] FAMILY=("Kittiwake Lloyd Bass Shore Minnow Douse Grail Hull Nutt Lowen Loy Mead Cramm Pilot "+
        "Light Tupper Cole Lampwick Ruan Reed Cress Linn Bassett Xue Pearl Vail Stowe Chou Shell Alden").split(" ");
    private static final Map<Long,DockHand> HOMES=new HashMap<>();
    private static final Map<Integer,Archetype> PREVIOUS=new HashMap<>();
    public static final List<DockHand> ALL=list();
    private static List<DockHand> list(){
        var rows=new ArrayList<DockHand>();
        for(int r:new int[]{-120,0,120})for(int s:new int[]{-1,1}){
            int z=r+3*s;
            add(rows,560,z,6,s,r==0?Job.LOAN:r*s<0?Job.HAUL:Job.LENS);
            add(rows,570,z,5,s,r<0?Job.DIVER:r>0?Job.FRUIT:Job.SOUND);
            add(rows,s<0?578:586,z,5,s,r<0?Job.LENS:r==0?Job.SHRIMP:Job.HAUL);
            add(rows,591,z,4,s,Job.WINCH);
            add(rows,599,z,5,s,r>0?Job.FRUIT:Job.HAUL);
            add(rows,608,z,7,s,r<0?Job.DIVER:r>0?Job.FRUIT:Job.LOAN);
            add(rows,626,z,4,s,Job.WINCH);
            add(rows,635,z,6,s,r<0?Job.SOUND:Job.LENS);
            add(rows,646,z,8,s,r>0?Job.SHRIMP:r<0?Job.HAUL:Job.DIVER);
            add(rows,669,z,5,s,s<0?Job.WINCH:Job.HAUL);
            if(r==0 && s<0)add(rows,681,z,3,s,Job.LENS);
            else add(rows,678,z,5,s,s>0?Job.SOUND:Job.LENS);
            add(rows,688,z,r==0 && s>0?2:5,s,s>0?Job.HAUL:Job.LOAN);
        }
        for(int s:new int[]{-1,1}){
            for(int u:new int[]{700,745,778,823,843,859,894,936})
                add(rows,u,3*s,6,s,u%2==0?Job.SOUND:Job.HAUL);
            int j=0;
            for(int u:SevenWharves.COAST){
                Job f=Job.values()[floorMod(++j*3+s,8)];
                add(rows,u-3,s*217,6,s,f);
            }
            for(int u:new int[]{643,653,663,674}){
                add(rows,u,s*287,5,-s,u%2==0?Job.HAUL:Job.SHRIMP);
                // Moor at the last lamp of the waterfront parcel. Continue
                // the walk to the house next door, without claiming a bed.
                add(rows,u==674?671:u+1,s*289,5,s,u%2==0?Job.FRUIT:Job.DIVER);
            }
        }
        // Behind each crane the shopfronts briefly hide the inland
        // porters. A shorter round runs between the cargo and the rail.
        // Append these IDs after the net menders to preserve saved jobs.
        for(int s:new int[]{-1,1}){
            int turn=s<0?0:3;
            for(int x:new int[]{569,588,621,644,665,688,711,733,759,772,789,802,821,849,866,885,912,925}){
                var duty=switch(turn++%7){
                    case 0->Job.SOUND;
                    case 1->Job.FRUIT;
                    case 2->Job.WINCH;
                    case 3->Job.HAUL;
                    case 4->Job.SHRIMP;
                    case 5->Job.LENS;
                    default->Job.LOAN;
                };
                add(rows,x,214*s,x%3==0?7:5,s,duty);
            }
        }
        return List.copyOf(rows);
    }
    private static void add(List<DockHand> rows,int x,int z,int span,int s,Job job){
        int i=rows.size(),y=abs(z)>280?1:2;
        int n=floorMod(53+173*i,GIVEN.length*FAMILY.length);
        String name=GIVEN[n%GIVEN.length]+" "+FAMILY[n/GIVEN.length];
        var task=otherBank(x,z,s,job);
        if(task.role!=job.role)PREVIOUS.put(i+1,job.role);
        var p=new PlannedSpawn(x,y,z,task.role,span+3,s>0?0:180);
        var ship=Manifest.nearby(x+span/2,z);
        var f=new DockHand(i+1,task,name,p,span,s,ship);
        if(HOMES.put(BlockPos.asLong(x,y,z),f)!=null)throw new IllegalStateException(name);
        rows.add(f);
    }
    /** Pair different trades across the cart lane. Leave the seven
     * actual winch keepers in place, including the reversed south pier. */
    private static Job otherBank(int x,int z,int side,Job f){
        if(abs(z)>123)return f;
        if(x>=700){
            if(side<0)return f;
            return switch(x){
                case 700,823->Job.LOAN;
                case 745,859,936->Job.LENS;
                default->Job.FRUIT;
            };
        }
        int r=z-side*3;
        if(x==591 && side!=(r>0?1:-1))return r>0?Job.LOAN:Job.FRUIT;
        if(x==626 && side!=(r>0?-1:1))return r==0?Job.SOUND:Job.HAUL;
        if(side<0)return f;
        return switch(x){
            case 560->r==0?Job.LENS:f;
            case 570->r>0?Job.DIVER:Job.FRUIT;
            case 586->r<0?Job.SHRIMP:Job.LOAN;
            case 599->r<0?Job.DIVER:r==0?Job.LOAN:Job.LENS;
            case 608->r==0?Job.WINCH:r>0?Job.SOUND:Job.HAUL;
            case 635->r<0?Job.FRUIT:Job.SHRIMP;
            case 646->r>0?Job.HAUL:Job.LOAN;
            default->f;
        };
    }
    public static DockHand get(int id){return id>0 && id<=ALL.size()?ALL.get(id-1):null;}
    static DockHand at(int x,int y,int z,Archetype role){
        if(x<555 || x>947 || abs(z)>290 || y<1 || y>2)return null;
        var f=HOMES.get(BlockPos.asLong(x,y,z));
        return f!=null && f.post.archetype()==role?f:null;
    }
    static DockHand read(int id,Archetype role){
        var f=get(id);
        return f!=null && (f.post.archetype()==role || role!=null && PREVIOUS.get(id)==role)?f:null;
    }
    public Trade gesture(){return job.gesture;}
    public int period(){return 240+id*27%104+span*13;}
    public double local(double t){
        double q=(t+id*119.43)/period();
        return q-floor(q);
    }
    public Step step(double t){
        double h=local(t),p=h*2%1;
        double q=ease(p,.166,.825);
        double x=span*(h<.5?q:1-q);
        double z=(post.ly()==1?-.185:abs(post.lz())==214?-.224:-.63)*side*sin(PI*q);
        double work=1-ease(p,.107,.241)+ease(p,.762,.882);
        float yaw=net.minecraft.util.Mth.rotLerp((float)work,h<.5?-90:90,post.yaw());
        return new Step(x,z,yaw,work);
    }
}
