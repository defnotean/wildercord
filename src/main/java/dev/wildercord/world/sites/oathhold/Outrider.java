package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** Six people to each awning. The team at the table sorts kit while
 * four more travel down the street in two files. They wheel in, count
 * each other and shoulder the packs for the next section. */
public record Outrider(int id,Outfit team,Kit kit,PlannedSpawn post,String name) implements Procession {
    public enum Kit {
        NEEDLE("Sailmaker",CLOTHIER_TAILOR), LEAD("Sounder",FISHMONGER_SAILOR),
        POLE("Channel pilot",CARPENTER_MASON), CHART("Soundings clerk",SCHOLAR_SCRIBE),
        ROPE("Rescue diver",FISHMONGER_SAILOR), LAMP("Wreck finder",TOWNSFOLK),

        TAGS("Pay clerk",JEWELER_BANKER), TUTOR("Weapons tutor",BLACKSMITH),
        FOIL("First sword",TOWNSFOLK), BUCKLER("Second sword",TOWNSFOLK),
        PACK("Baggage runner",CARPENTER_MASON), COLOURS("Standard bearer",CLOTHIER_TAILOR),

        JAR("Field apothecary",ALCHEMIST_HERBALIST), WRAP("Dresser",CLOTHIER_TAILOR),
        BOW("Hill ranger",TOWNSFOLK), SLING("Injured runner",FISHMONGER_SAILOR),
        BROTH("Camp cook",BAKER_COOK), CRUTCH("Rescue porter",CARPENTER_MASON);
        public final String office;
        final Archetype kind;
        Kit(String job,Archetype kind){this.kind=kind;this.office=job;}
    }
    public static final int CYCLE=864;
    public static final List<Outrider> ALL=roster();
    private static List<Outrider> roster(){
        var list=new ArrayList<Outrider>();
        String[] names={"Jori Bast","Kitto Fyfe","Senna Nightjar","Halim Wye","Edda Cairn","Hollis Hooks",
            "Ada Perch","Ish Roan","Bess Meadows","Pavel Mossbank","Tilly Nettle","Shel Kettle",
            "Enna Gale","Teo Bent","Sile Ward","Wilf Ward","Hana Current","Ari Crabtree"};
        for(var kit:Kit.values()){
            int i=kit.ordinal(),slot=i%6;
            var team=Outfit.ALL.get(i/6);
            int x=team.x+switch(slot){case 0->0;case 1->3;default->(slot%2==0?-1:1);};
            int z=switch(slot){case 0->41;case 1->39;case 2,3->38;default->36;};
            var post=new PlannedSpawn(x,1,z,kit.kind,22,slot<=1?180:0);
            list.add(new Outrider(i+1,team,kit,post,names[i]));
        }
        return List.copyOf(list);
    }
    public static Outrider get(int n){return n>0 && n<=ALL.size()?ALL.get(n-1):null;}
    static Outrider read(int id,Archetype kind){
        var a=get(id);
        return a!=null && a.kit.kind==kind?a:null;
    }
    static Outrider at(int x,int y,int z,Archetype kind){
        if(y!=1 || x<119 || x>155 || z<36 || z>41)return null;
        for(var a:ALL)if(a.post.lx()==x && a.post.lz()==z && a.kit.kind==kind)return a;
        return null;
    }
    public int slot(){return (id-1)%6;}
    public String first(){return name.substring(0,name.indexOf(' '));}
    public boolean road(){return slot()>=2;}
    @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.HOST;}
    public int offset(){return team.ordinal()*CYCLE/3;}
    public double beat(double time){
        double t=time+offset();
        return t-floor(t/CYCLE)*CYCLE;
    }
    @Override public double local(double time){return beat(time)/CYCLE;}
    public double stop(double time){return span(beat(time),224,318,604,696);}
    private int sayAt(){
        return switch(slot()){
            case 0 -> 388;case 1 -> 429;case 2 -> 347;case 3 -> 511;case 4 -> 470;default -> 552;
        };
    }
    public double call(double time){
        int k=sayAt();
        return span(beat(time),k,k+5,k+34,k+40);
    }
    public double gesture(double time){
        double t=beat(time);
        return slot()<2?span(t,38,61,160,179)+span(t,313,341,488,526)+span(t,699,726,802,823):
            span(t,309,338,397,414)+span(t,425,469,555,588);
    }
    private static double ease(double t,double first,double last){
        double x=clamp((t-first)/(last-first),0.,1.);
        // Blend a steady marching pace with a short foot plant at either end.
        if(x<.125)return x*x/.21875;
        if(x>.875)return 1-(1-x)*(1-x)/.21875;
        return (x-.0625)/.875;
    }
    private double march(double t,int lane){
        double start=35+lane*11;
        return ease(t,start,229+lane*8)-ease(t,669-lane*5,852-lane*7);
    }
    private double start(){
        return switch(team){case WAKE->-18.26;case DANDELION->-9.37;case ROSE->7.224;};
    }
    @Override public LoftFolk.Step step(double time){
        double t=beat(time),u=stop(time);
        double x,z,yaw,w;
        int slot=slot();
        if(slot==0){
            double a=span(t,61,169,340,382)+span(t,664,727,760,841);
            x=-1.821+3.422*a;
            z=41.112+.328*span(t,172,237,604,666);
            yaw=180-19*x+19*call(time);
            w=1-span(t,56,71,151,173)-span(t,340,353,369,390)
                -span(t,661,680,719,734)-span(t,759,774,829,847);
        }else if(slot==1){
            double a=span(t,89,256,629,809);
            if(team==Outfit.WAKE){
                // Kitto sounds the east edge of the wharf. Leave the
                // channel from a traveller to the model boat open.
                x=3.546-.54*a;
                z=33.364+5.543*a;
                yaw=180-112*span(t,57,103,606,668)-53*span(t,95,126,215,272);
            }else{
                x=-3.488+6.787*a;
                z=38.83-.47*a;
                yaw=-90+186*a;
            }
            w=1-span(t,82,103,239,262)-span(t,623,641,784,811);
        }else{
            int s=slot%2==0?-1:1;
            boolean back=slot>=4;
            boolean east=team==Outfit.ROSE;
            int lane=(back?1:0)+(east?s:-s);
            double m=march(t,lane);
            double line=span(t,213+lane*8,303+lane*7,609+lane*5,700+lane*4);
            double spread=team==Outfit.WAKE?.606:.172;
            x=start()*(1-m)+s*(1.094+spread*line+.386*(back?u:0));
            z=(back?33.092:35.074)+line*(back?2.782:3.029);
            double road=(east?90:-90)*(1-2*span(t,598,682,811,859));
            double glance=span(t,394,421,551,579);
            yaw=road*(1-u)+u*(back?s*(17+19*glance):s*(18+63*glance));
            w=1-span(t,21+lane*8,53+lane*9,288+lane*6,317+lane*7)-
                span(t,601+lane*6,637+lane*4,827-lane*6,859-lane*6);
        }
        return new LoftFolk.Step(team.x+x-post.lx(),z-post.lz(),(float)yaw,clamp(w,0.,1.));
    }
}
