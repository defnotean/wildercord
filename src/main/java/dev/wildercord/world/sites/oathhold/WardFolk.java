package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.WardFolk.Job.*;
import static java.lang.Math.*;

/** Four neighbours recovering under each stretch of wall. The
 * herbalist inside and the chaplain on the walk are the original
 * two appointments of the house. Keep their trades and addresses. */
public record WardFolk(int id,PlannedSpawn post,String name,Job job,int place,int seat) implements RailShift.Tenant {
    public enum Job {
        STITCH(Trade.SPOOL,"sewing"), READ(Trade.LEDGER,"reading"), TEA(Trade.HOST,"taking tea"),
        REMEDY(Trade.NECTAR,"apothecary"), HERB(Trade.PATCH,"herbalist"), STEW(Trade.BEARER,"cook"),
        MEASURE(Trade.LACER,"tailor"), GUIDE(Trade.TAPER,"guide"), LETTER(Trade.FOLDER,"letter writer"),
        MOP(Trade.CUTTER,"porter"), NIGHT(Trade.TAPER,"night reader");
        final Trade hand;
        public final String title;
        Job(Trade hand,String title){this.hand=hand;this.title=title;}
    }

    private static final String[] TEAM={
        "Hett Thimble","Bo Cress","Jonie Keel","Dara Leaf","Pip Croll","Chai Cotton","Tam Gum","Kito Finch",
        "Ruth Nap","Jan Trey","Yali Birch","Louis Nine","Ione Finch","Bean Far","Tabby Salt","Rue Green"
    };
    private static final String[] STAFF={
        "Suli Cane","Yao Ebb","Pari Steel","Art Minnow","Kit Pearmain","Lali Fern","Lulu Wells","Rey Catkin",
        "Jing Hill","Lucky Maze","Ora Apple","Col Star","Lin Petal","Arun Leek","Yani Cross","Juno Slate",
        "Mae Winch","Inya Dusk","Ran Penn","Bri Moon","Hal Braid","Leaf Lune"
    };
    public static final List<WardFolk> ALL=roster();
    static final List<WardFolk> NEW=ALL.stream().filter(f->f.resident() || f.gate()).toList();
    private static List<WardFolk> roster(){
        var a=new ArrayList<WardFolk>();
        var roles=new Archetype[]{TOWNSFOLK,CLOTHIER_TAILOR,SCHOLAR_SCRIBE,NOBLE_PATRON,
            GUILD_RECEPTIONIST,BAKER_COOK,CARPENTER_MASON,ALCHEMIST_HERBALIST,PRIEST_CLERIC};
        Job[] pastimes={TEA,STITCH,READ,LETTER,MEASURE,STITCH,TEA,NIGHT};
        for(var w:Ward.ALL)for(int i=0;i<4;i++){
            int k=w.first+i;
            var home=w.house.home(Ward.bed(i),0,11,roles[(k*7+k/4)%roles.length],6,0);
            var tale=FourPillows.find(w.token(i));
            a.add(new WardFolk(k+1,home,tale.name(),pastimes[(k*3+w.first/4)%8],w.stop(),i));
        }
        for(int s:new int[]{-1,1}){
            boolean e=s==1;
            stand(a,s,192,-42,0,e?STITCH:REMEDY,e?CLOTHIER_TAILOR:ALCHEMIST_HERBALIST);
            stand(a,s,196,-42,0,e?MEASURE:HERB,e?GUILD_RECEPTIONIST:TOWNSFOLK);
            stand(a,s,194,-40,180,e?LETTER:TEA,SCHOLAR_SCRIBE);
            stand(a,s,191,-35,0,e?STITCH:HERB,TOWNSFOLK);
            stand(a,s,202,-40,0,GUIDE,PRIEST_CLERIC);
            stand(a,s,214,-43,0,e?LETTER:STEW,e?SCHOLAR_SCRIBE:BAKER_COOK);
            stand(a,s,214,-41,180,e?READ:TEA,CLOTHIER_TAILOR);
            stand(a,s,211,-35,180,MOP,GUILD_RECEPTIONIST);
        }
        for(var w:Ward.ALL){
            int i=w.first/2;
            a.add(new WardFolk(i+61,w.house.home(1,0,12,ALCHEMIST_HERBALIST,3,0),STAFF[i],REMEDY,w.stop(),4));
            a.add(new WardFolk(i+62,w.house.home(-5,0,17,PRIEST_CLERIC,5,-160),STAFF[i+1],NIGHT,w.stop(),5));
        }
        yard(a,"Sweets Boult",-192,-26,0,HERB,TOWNSFOLK);
        yard(a,"Rei Lye",-188,-26,0,MEASURE,SCHOLAR_SCRIBE);
        yard(a,"Ila Harp",-190,-22,0,REMEDY,ALCHEMIST_HERBALIST);
        yard(a,"Peter Kite",-190,-20,180,LETTER,GUILD_RECEPTIONIST);
        yard(a,"Cay Dole",-211,-16,90,HERB,TOWNSFOLK);
        yard(a,"Jax Myrrh",-207,-15,-90,MOP,CARPENTER_MASON);
        yard(a,"Torin Page",196,-20,180,STITCH,CLOTHIER_TAILOR);
        yard(a,"Una Hems",202,-20,180,MEASURE,GUILD_RECEPTIONIST);
        yard(a,"Cora Day",210,-22,-90,STITCH,TOWNSFOLK);
        yard(a,"Sil Half",210,-14,-90,MEASURE,CLOTHIER_TAILOR);
        yard(a,"Kana Wool",196,-11,-90,TEA,BAKER_COOK);
        yard(a,"Tess Stone",202,-11,90,READ,SCHOLAR_SCRIBE);
        return List.copyOf(a);
    }
    private static void yard(ArrayList<WardFolk> a,String name,int x,int z,int yaw,Job task,Archetype role){
        int seat=8+(a.size()-82)%6;
        a.add(new WardFolk(a.size()+1,new PlannedSpawn(x,1,z,role,6,yaw),name,task,x<0?0:1,seat));
    }
    private static void stand(ArrayList<WardFolk> a,int s,int x,int z,int yaw,Job job,Archetype role){
        var point=new PlannedSpawn(x*s,1,z,role,6,yaw);
        a.add(new WardFolk(a.size()+1,point,TEAM[a.size()-44],job,s<0?Ward.STILL:Ward.LOOM,(a.size()-44)%8));
    }
    public boolean resident(){return id<=44;}
    public boolean gate(){return place<2;}
    public Ward house(){return Ward.numbered(place);}
    public FourPillows story(){
        return resident()?FourPillows.find(house().token(seat)):id==45?FourPillows.find(Keepsake.COLLAR):null;
    }
    public int colour(){
        return resident()?house().token(seat).rgb:place==0?0x5eab35:place==1?0xd9446a:0x1e99ad;
    }
    public static WardFolk get(int i){return i<=0 || i>ALL.size()?null:ALL.get(i-1);}
    static WardFolk read(int i,Archetype role){
        var a=get(i);
        return a!=null && a.post.archetype()==role?a:null;
    }
    static WardFolk at(int x,int y,int z,Archetype role){
        if(y!=1 || (max(abs(x),abs(z))<914 && (z< -43 || z> -11 || abs(x)<188 || abs(x)>214)))return null;
        for(var a:ALL)if(a.post.lx()==x && a.post.lz()==z && a.post.archetype()==role)return a;
        return null;
    }
    @Override public Trade gesture(){return job.hand;}
    @Override public boolean slow(){return resident();}
    public Direction head(){return gate()?Direction.NORTH:house().house.side().face;}
    public BlockPos pillow(BlockPos post){return post.relative(head(),3);}
    public boolean asleep(long day){
        if(!resident())return false;
        int shift=seat==3?5300:seat*713;
        return floorMod(day-shift,24000)>=13600 && floorMod(day-shift,24000)<21900;
    }
    public String rest(){
        return switch(seat){
            case 3->"I turn in well after midnight. Call after breakfast.";
            case 2->"Call in the morning. I read in bed until late.";
            default->"Come by in daylight. I sleep through the night.";
        };
    }

    @Override public double local(double time){
        double t=gate()?(time+place*57+seat/2*39)/328.:
            (time+place*55+(resident()?seat/2*109:42))/(resident()?412.+place%3*31:367.);
        return t-floor(t);
    }
    private static double ease(double x){double t=clamp(x,0,1);return t*t*(3-2*t);}
    public boolean talking(double time){
        double t=local(time);
        return seat%2==0?t>.511 && t<.607:t>.615 && t<.708;
    }
    @Override public Step step(double time){
        double t=local(time);
        double away=ease((t-.147)/.19)-ease((t-.72)/.184);
        double face=ease((t-.398)/.096)-ease((t-.709)/.073);
        double work=1-ease((t-.115)/.067)+ease((t-.889)/.093)+ease((t-.307)/.057)-ease((t-.411)/.042);
        double talk=seat%2==0?1:-1;
        if(gate()){
            if(seat>=8){
                double dx=switch(id){
                    case 83,85->1.341;
                    case 84->-1.182;
                    case 86->-1.617;
                    case 89->1.84;
                    case 90->-1.42;
                    default->0;
                };
                double dz=switch(id){
                    case 87->2.891;
                    case 88->-2.64;
                    case 91->2.29;
                    case 92->-2.11;
                    case 93,94->-3.22;
                    default->0;
                };
                double lean=switch(id){
                    case 83,84->-73*talk;
                    case 89,90->72*talk;
                    case 87,88,91,92->-52*talk;
                    default->21*talk;
                };
                return new Step(dx*away,dz*away,(float)(post.yaw()+lean*face),work);
            }
            int side=place==Ward.STILL?-1:1;
            double u=switch(seat){
                case 0,3->1.93;
                case 1->-1.169;
                case 2->-1.123;
                // The book is a block entity at 201, outside the masonry plan.
                // Turn towards the outer road and back up to the reader.
                case 4->2.81;
                case 5,6->.863;
                default->4.92;
            };
            double z=seat<2?-.421*away:0;
            float yaw=(float)(post.yaw()+side*face*(seat<2?-74*talk:seat==4?43:seat==7?59:17*talk));
            return new Step(side*u*away,z,yaw,work);
        }
        double u=resident()?talk*.612*face:seat==4?-2.469*away:3.94*away;
        double v=resident()?2.267*away:seat==4?-1.259*away:1.642*away;
        int a=head().getStepX(),b=head().getStepZ();
        float angle=(float)(post.yaw()+(resident()?talk*(-76*face+19*(1-face)):seat==4?-41*face:33*face));
        return new Step(-u*b-v*a,u*a-v*b,angle,work);
    }
}
