package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Six cooks and six shipmates from the flood. The three rows are in
 * matching order on the two streets. Diners can recognise their own boat. */
public record CrewSeat(int id, Job job, int boat, String name, PlannedSpawn post) {
    public static final int KITCHEN_X=86, KITCHEN_Z=111, HALL_X=-165, HALL_Z=-74;
    public static final int OVEN_X=-30, OVEN_Z=21;
    public enum Job { COOK, GUEST, PORTER, MATE, BAKER, QUAY, PUPPETEER }
    public static final List<CrewSeat> ALL;
    static {
        var seats=new ArrayList<CrewSeat>();
        String[] names={
            "Ansa Apron","Bramble Dee","Suri Longspoon","Mole Reed","Paz Copper","Yen of the Ice",
            "Old Mallow","Nella Winn","Dov Ash","Rye Teal","Pip Noon","Joss Cobb",
            "Tom Elm","Saffron West","Scallop","Bramble’s Aunt",
            "Iris Silvers","Red Sal","Knot","Ader Gale","Wren Day","Tobias Wake",
            "Timber Linn","Snow Ale",
            "Red Basket","Kez Marrow","Celia Pell","Old Staff",
            "Connie Pins","Hal Bright","Lucia Dye","Cherry Knock","Yon Near","Matthias Bolt"
        };
        Archetype[] jobs={
            BAKER_COOK,CLOTHIER_TAILOR,ALCHEMIST_HERBALIST,FISHMONGER_SAILOR,BLACKSMITH,SCHOLAR_SCRIBE,
            CARPENTER_MASON,CLOTHIER_TAILOR,GUILD_RECEPTIONIST,FISHMONGER_SAILOR,SCHOLAR_SCRIBE,TOWNSFOLK,
            STREET_SWEEPER,BAKER_COOK,JEWELER_BANKER,TOWNSFOLK,
            NOBLE_PATRON,FISHMONGER_SAILOR,BLACKSMITH,BAKER_COOK,PRIEST_CLERIC,ALCHEMIST_HERBALIST,
            BAKER_COOK,STREET_SWEEPER,
            FISHMONGER_SAILOR,TOWNSFOLK,CLOTHIER_TAILOR,CARPENTER_MASON,
            CLOTHIER_TAILOR,FISHMONGER_SAILOR,ALCHEMIST_HERBALIST,BAKER_COOK,SCHOLAR_SCRIBE,BLACKSMITH
        };
        for(int i=0;i<names.length;i++){
            Job job=i<6?Job.COOK:i<12?Job.GUEST:i<16?Job.PORTER:i<22?Job.MATE:i<24?Job.BAKER:i<28?Job.QUAY:Job.PUPPETEER;
            int boat=i<12?i%6:i<16?i-12:i<22?i-16:i<24?i-22:i<28?i-24:i-28;
            int side=boat<3?-1:1;
            int x,z,y=1,yaw;
            switch(job){
                case COOK->{x=KITCHEN_X+4*side;z=KITCHEN_Z+row(boat);yaw=-side*90;}
                case GUEST->{x=HALL_X+4*side;z=HALL_Z+row(boat);y=17;yaw=-side*90;}
                case MATE->{x=HALL_X+8*side;z=HALL_Z+row(boat);y=17;yaw=side*90;}
                case PORTER->{
                    side=(boat&1)==0?-1:1;
                    x=KITCHEN_X+2*side;z=KITCHEN_Z+(boat<2?-11:11);yaw=boat<2?0:180;
                }
                case QUAY->{x=(boat&1)==0?485:495;z=boat<2?-21:21;y=2;yaw=boat<2?0:180;}
                case PUPPETEER->{
                    x=ClockworkHouse.x(boat)-side;
                    y=ClockworkHouse.y(boat)+1;
                    z=ClockworkHouse.z(boat)+4;
                    yaw=180;
                }
                case BAKER->{x=OVEN_X-1;z=OVEN_Z+(boat==0?-2:2);yaw=90;}
                default->throw new AssertionError(job);
            }
            seats.add(new CrewSeat(i+1,job,boat,names[i],new PlannedSpawn(x,y,z,jobs[i],10,yaw)));
        }
        ALL=List.copyOf(seats);
    }
    public static int row(int i){return switch(i%3){case 0->-10;case 1->-5;default->5;};}
    public static CrewSeat get(int id){return id<1 || id>ALL.size()?null:ALL.get(id-1);}
    static CrewSeat read(int id,Archetype role){
        var s=get(id);
        return s!=null && s.post.archetype()==role?s:null;
    }
    static CrewSeat find(int x,int y,int z,Archetype role){
        if(y!=1 && y!=17 && y!=2)return null;
        for(var a:ALL){
            var p=a.post;
            if(p.lx()==x && p.ly()==y && p.lz()==z && p.archetype()==role)return a;
        }
        return null;
    }
    public int side(){
        return switch(job){
            case PORTER,QUAY->(boat&1)==0?-1:1;
            case BAKER->-1;
            default->boat<3?-1:1;
        };
    }
    public String ship(){return ShipRegister.values()[boat].name;}
}
