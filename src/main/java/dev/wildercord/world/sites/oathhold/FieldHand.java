package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** The first pair hold a print against the light. The two assistants
 * shuttle between the footway and the animals while the engraver and
 * colour mixer move among the two chests at the back of the wagon. */
public record FieldHand(int id,String name,Job job,WildCamp camp,PlannedSpawn post) implements Procession {
    public enum Job{
        KEEPER("Naturalist",SCHOLAR_SCRIBE,-2,4),
        PAINTER("Wildlife Painter",CLOTHIER_TAILOR,2,4),
        ATTENDANT("Animal Nurse",ALCHEMIST_HERBALIST,-5,4),
        SCOUT("Field Scout",TOWNSFOLK,5,4),
        CUTTER("Wood Engraver",CARPENTER_MASON,-10,-2),
        INK("Colour Mixer",JEWELER_BANKER,10,-2);
        public final String title;
        final Archetype trade;
        final int x,z;
        Job(String title,Archetype role,int x,int z){this.title=title;trade=role;this.x=x;this.z=z;}
    }
    public static final List<FieldHand> ALL=plan();
    private static List<FieldHand> plan(){
        var list=new ArrayList<FieldHand>();
        String[] names={
            "Nora Pineglass","Tao Briar","Ulla Speck","Robin Needle","Jay Amber","Mickey Fen",
            "Jun Parsley","Winna Snow","Aziz Blue","Fawn Tippet","Eli Mire","Kim Plum",
            "Edda Husk","Pim Snug","Chen Beech","Reuben Corn","Hattie Nine","Eve Crumb",
            "Reed Pyre","Irene Opal","Lark Cricket","Finn Parch","Alia Glass","Jago Rusk",
            "Zora Dune","Alec Saffron","Faye Cumin","Luna Potts","Rafi Coal","Liu Nettle",
            "Bay Pepper","Rani Loom","Tilda Bellwort","Heath Cress","Bea Jet","Bo Willow"
        };
        for(var c:WildCamp.ALL)for(var j:Job.values()){
            var b=c.point(j.x,2,j.z);
            var p=new PlannedSpawn(b.getX(),2,b.getZ(),j.trade,5,c.face.toYRot()+180);
            list.add(new FieldHand(list.size()+1,names[list.size()],j,c,p));
        }
        return List.copyOf(list);
    }
    public static FieldHand get(int i){return i>0 && i<=ALL.size()?ALL.get(i-1):null;}
    public static FieldHand guide(WildCamp c){return get(c.person(0));}
    static FieldHand read(int i,Archetype a){
        var f=get(i);
        return f!=null && f.job.trade==a?f:null;
    }
    static FieldHand at(int x,int y,int z,Archetype a){
        if(y!=2 || max(abs(x),abs(z))<920 || min(abs(x),abs(z))>41)return null;
        for(var f:ALL)if(f.job.trade==a && f.post.lx()==x && f.post.lz()==z)return f;
        return null;
    }
    @Override public Trade gesture(){return Trade.HOST;}
    @Override public double local(double t){return camp.phase(t);}
    public double call(double t){
        double q=local(t);
        return switch(job){
            case KEEPER->span(q,.901,.918,.991,1.04)+span(q+1,.901,.918,.991,1.04);
            case PAINTER->span(q,.412,.437,.521,.563);
            case ATTENDANT->span(q,.055,.079,.167,.201);
            case SCOUT->span(q,.57,.61,.699,.737);
            case CUTTER->span(q,.248,.275,.324,.349);
            case INK->span(q,.751,.77,.826,.864);
        };
    }
    public double stroke(double t){
        double u=local(t)*(job==Job.CUTTER?9:job==Job.INK?5:3);
        return span(u-floor(u),.074,.291,.389,.907);
    }
    public int partner(){
        return switch(job){
            case KEEPER,PAINTER->id+2;
            case ATTENDANT,SCOUT->id-2;
            case CUTTER,INK->-1;
        };
    }
    @Override public Step step(double t){
        int s=Integer.signum(job.x);
        double u=local(t)+(s<0?0:.5);
        u-=floor(u);
        double a=cos(2*PI*u),b=sin(2*PI*u),dx,dz,yaw;
        if(abs(job.x)==2){
            dx=s*(.177+.848*a);
            dz=-.273-.476*a-.121*b;
            yaw=180+s*(-42*a+10*b);
        }else if(abs(job.x)==5){
            dx=s*(-.054-.584*a+.313*b);
            dz=.47-.454*a+1.113*b;
            yaw=90*s+71*b;
        }else{
            dx=s*(-.218-1.938*a);
            dz=.173+.188*b;
            yaw=180+62*b*s;
        }
        int ex=camp.face.getStepX(),ez=camp.face.getStepZ();
        return new Step(dx*ez+dz*ex,-dx*ex+dz*ez,camp.face.toYRot()+(float)yaw,1);
    }
}
