package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Two teams. Enter from the east under red, from the west under blue.
 * Local u runs away from the arena, v towards the nearest observer. */
public enum GamesRoad {
    SUN(-1),MOON(1);

    public static final int ORIGIN=-584, STAGE=16;
    public final int side;
    GamesRoad(int s){side=s;}
    public int x(int v){return ORIGIN-side*v;}
    public int z(int u){return (84+u)*side;}
    public int u(int z){return side*z-84;}
    public int v(int x){return side*(ORIGIN-x);}
    public boolean day(){return side<0;}
    public int first(){return side<0?-38:-55;}
    public int last(){return side<0?55:38;}
    public static GamesRoad near(int x,int z){
        return x>=-622 && x<=-529 && Math.abs(z)>=74 && Math.abs(z)<=95?(z<0?SUN:MOON):null;
    }

    public enum Trade {
        STEEL(BLACKSMITH),PIE(BAKER_COOK),TEA(ALCHEMIST_HERBALIST),SILK(CLOTHIER_TAILOR),
        DRUM(CARPENTER_MASON),LAUREL(SCHOLAR_SCRIBE),FISH(FISHMONGER_SAILOR),PLATE(GUILD_RECEPTIONIST);
        public final Archetype seller;
        Trade(Archetype seller){this.seller=seller;}
    }
    public record Counter(int bank,int v,Trade trade){}
    public List<Counter> row(){return this==SUN?NORTH:SOUTH;}
    private static final List<Counter> NORTH=List.of(
        new Counter(1,11,Trade.TEA),new Counter(1,20,Trade.PIE),
        new Counter(1,-11,Trade.STEEL),new Counter(1,-20,Trade.SILK),
        new Counter(-1,33,Trade.LAUREL),new Counter(1,33,Trade.DRUM),
        new Counter(-1,45,Trade.PLATE),new Counter(1,45,Trade.FISH));
    private static final List<Counter> SOUTH=List.of(
        new Counter(1,11,Trade.FISH),new Counter(1,20,Trade.TEA),
        new Counter(1,-11,Trade.LAUREL),new Counter(1,-20,Trade.STEEL),
        new Counter(-1,-33,Trade.PIE),new Counter(1,-33,Trade.PLATE),
        new Counter(-1,-45,Trade.SILK),new Counter(1,-45,Trade.DRUM));

    public static final List<Integer> STANDARDS=List.of(-620,-607,-589,-578,-559,-546,-533);
    private PlannedSpawn post(int u,int v,Archetype person,boolean out,int roam){
        return new PlannedSpawn(x(v),1,z(u),person,roam,(out?side:-side)>0?0:180);
    }
    private static List<PlannedSpawn> cast(){
        var list=new ArrayList<PlannedSpawn>();
        for(var r:values()){
            list.add(new PlannedSpawn(r.x(STAGE)-1,2,r.z(-7),TOWNSFOLK,4,-90));
            list.add(new PlannedSpawn(r.x(STAGE)+2,2,r.z(-7),TOWNSFOLK,4,90));
            for(var counter:r.row()){
                int s=counter.bank;
                list.add(r.post(s*8,counter.v,counter.trade.seller,s<0,3));
            }
            list.add(r.post(-7,-11,NOBLE_PATRON,true,4));
            list.add(r.post(-8,-17,GUILD_RECEPTIONIST,true,3));
            list.add(r.post(-7,-21,CITY_WATCHMAN,true,3));
            list.add(r.post(-5,8,ARENA_PROMOTER,true,4));
            list.add(r.post(-3,10,TOWNSFOLK,false,3));
            list.add(r.post(-3,18,BAKER_COOK,false,2));
            list.add(r.post(-3,22,SCHOLAR_SCRIBE,false,3));
            list.add(r.post(4,13,STREET_SWEEPER,true,8));
            list.add(r.post(4,-12,TOWNSFOLK,true,6));
            list.add(r.post(4,35*r.side,CLOTHIER_TAILOR,false,5));
            list.add(r.post(4,-43*r.side,TOWNSFOLK,true,7));
            // A travelling delegation. The hall roster is unchanged.
            // The quieter pair at the far end have jobs at the quay.
            for(int visitor=0;visitor<10;visitor++)
                list.add(r.post(bank(visitor)*3,meet(r,visitor),visitor==8?FISHMONGER_SAILOR:
                    visitor==9?CARPENTER_MASON:TOWNSFOLK,bank(visitor)>0,19));
        }
        return List.copyOf(list);
    }
    static int bank(int visitor){return visitor%2==0?1:-1;}
    private static final int[] MARKS={9,28,32,33,20,19,11,24,43,46};
    static int meet(GamesRoad r,int visitor){
        int spot=MARKS[visitor];
        return visitor<6?spot:visitor==6?-spot:visitor==7?-spot:-spot*r.side;
    }
    static final List<PlannedSpawn> PEOPLE=cast();
    // Index stored on the visitor's record is resolved by the original
    // address on load. No dependency on entity or chunk creation order.
    static int position(int x,int y,int z,Archetype job){
        if(near(x,z)==null)return -1;
        for(int i=0;i<PEOPLE.size();i++){
            var seat=PEOPLE.get(i);
            if(seat.lx()==x && seat.ly()==y && seat.lz()==z && seat.archetype()==job)return i;
        }
        return -1;
    }
    public static GamesRoad road(int index){
        if(index<0 || index>=PEOPLE.size())return null;
        return PEOPLE.get(index).lz()<0?SUN:MOON;
    }
    public static int position(int index){return index%(PEOPLE.size()/2);}
    public static boolean onStage(int index){return index>=0 && index<PEOPLE.size() && position(index)<2;}
}
