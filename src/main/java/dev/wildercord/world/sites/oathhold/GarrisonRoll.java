package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.OathForm;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.aura.world.OathForm.House.*;
import static java.lang.Math.*;

/**
 * Local muster roll of the existing garrison. Each row identifies a
 * particular spawn, with a different bed and beat from its partner.
 * Index numbers are part of the save format. Never reorder a post.
 */
final class GarrisonRoll {
    private GarrisonRoll(){}
    enum Task {
        POST,ROUND,BRIEF,INSPECT,TURN_IN,REST,WAKE,MEAL,TRAIN,ESCORT,LISTEN;
        boolean station(){return this==POST || this==ROUND || this==INSPECT || this==ESCORT;}
    }
    record Site(GateRoad road,int station,int side,int flow,int height,String name,String bell) {
        // Stairs are always at -4 and -5, rising from -8 along the nave.
        BlockPos at(int across,int rise,int along){
            int u=-side*across,d=station+along*flow;
            return new BlockPos(road.x(u,d),height+rise,road.z(u,d));
        }
        Direction forward(){return flow==1?road.face:road.face.getOpposite();}
        Direction across(){return side==1?road.face.getClockWise():road.face.getCounterClockWise();}
        int pillow(int slot){return -3+slot*2;}
        BlockPos bed(int slot){return at(pillow(slot),8,3);}
        BlockPos aisle(int slot){return at(pillow(slot),8,1);}
        BlockPos kit(int slot){return at(slot-1,8,-2);}
        BlockPos step(){return at(-4,0,-9);}
        BlockPos brief(int slot){return at((slot&1)==0?-1:1,0,slot<2?1:3);}
    }
    static final List<Site> HOUSES=List.of(
        new Site(GateRoad.SOUTH,374,-1,-1,1,"The Third Chime","The hands stick at noon. Trust the kitchen bell."),
        new Site(GateRoad.WEST,373,1,-1,1,"Lion's Rest","See the children home before you unbar the lists."),
        new Site(GateRoad.NORTH,369,-1,1,1,"The Vesper Arch","When the abbey falls quiet, check both ways along the roof."),
        new Site(GateRoad.EAST,359,-1,1,1,"Salt on the Rafter","The tide waits for no inspection. Let the fish carts through first."),
        new Site(GateRoad.SOUTH,759,1,-1,1,"Sun on Brass","Leave the upper shutters open for the first cart from the gate."),
        new Site(GateRoad.WEST,760,1,-1,1,"The Last Spur","Every rider comes back cold. Count their horses twice."),
        new Site(GateRoad.NORTH,758,-1,-1,1,"Nightjar","The singers come home after midnight. Keep the steps lit."),
        new Site(GateRoad.SOUTH,979,1,-1,2,"The Toll of Rain","A white rope means a missing hand. Check beneath the bridge.")
    );
    static final String[] POSTS={"Clock Road","Lists Road","Abbey Road","Harbor Road",
        "South market","West market","North market","Outer causeway","Ferry steps","Inner bridge",
        "East quay","Fountain plaza","Tournament ground","The honour guard","Dais","Order yard"};
    static final int[][] GROUPS={
        {4,5,16},
        {10,11,19},
        {2,3,21},
        {12,13,24},
        {6,7,17,18},
        {8,9,20},
        {0,1,22,23},
        {25,26},
        {14,15},
        {27,28},
        {29,30},
        {31,32},
        {33,34,35},
        {36,37,38,39},
        {40,41,42,43,44},
        {45,46,47,48}
    };
    record Post(int number,int x,int y,int z,OathForm.House house,String name,int company,int slot){
        BlockPos position(){return new BlockPos(x,y,z);}
        @Nullable Site room(){return company<HOUSES.size()?HOUSES.get(company):null;}
        String district(){return POSTS[company];}
        int size(){return GROUPS[company].length;}
        int span(){return 24000/size();}
        int phase(){return (company*853+214)%1673;}
        int period(long sky){return floorMod(sky-phase(),24000);}
        int turn(long sky){return period(sky)%span();}
        int caller(long sky){return period(sky)/span();}
        int age(long sky){return floorMod(period(sky)-slot*span(),24000);}
        int arrival(){return phase()+slot*span();}
        Post mate(int n){return ALL.get(GROUPS[company][floorMod(n,size())]);}
        boolean training(){return company==15;}
        int lane(){return (slot&1)==0?-1:1;}
        int routeLane(long sky){
            if(room()==null)return lane();
            return caller(sky)==slot?-1:1;
        }
        Post opposite(long sky){
            int lead=caller(sky);
            return mate(slot==lead?lead-1:lead);
        }
        int bedTime(){return 24000-min(6700,span()-876);}
        boolean asleep(long sky){return age(sky)>=bedTime();}
        Task plan(long sky,boolean wet,boolean wounded){
            if(training())return Task.TRAIN;
            int t=age(sky);
            if(t>=bedTime())return Task.REST;
            if(t<448)return Task.WAKE;
            if(t>=bedTime()-1021)return Task.TURN_IN;
            // The incoming and outgoing guards physically meet and
            // speak before the previous watch leaves. A two-person
            // post always keeps one member on the street.
            if(turn(sky)>=448 && turn(sky)<1136 && (caller(sky)==slot || caller(sky)==floorMod(slot+1,size())))return Task.BRIEF;
            if(wounded && caller(sky)!=slot)return Task.TURN_IN;
            int food=span()+1288+(number*747)%413;
            if(t>=food && t<food+1293)return Task.MEAL;
            if(t>=food+1751 && t<food+2811 && number%2==floorMod(floorDiv(sky,24000L),2))return Task.TRAIN;
            if(wet && caller(sky)!=slot && turn(sky)>2583)return Task.POST;
            if(company==12 || company==13 || company==14)return t%5131>=4112?Task.ESCORT:Task.ROUND;
            if(company==8 || company==10 || company==7 || company==9)
                return t%3741<790?Task.INSPECT:Task.ROUND;
            if(size()>=4 && caller(sky)!=slot && floorMod(caller(sky)-slot,size())>1)return Task.POST;
            return Task.ROUND;
        }
    }
    static final List<Post> ALL=List.of(
        new Post(0,-4,1,-760,FALCON,"Ione Preece",6,0),
        new Post(1,4,1,-752,BASTION,"Seth Marr",6,1),
        new Post(2,-4,1,-360,FALCON,"Lenna Hazle",2,0),
        new Post(3,4,1,-352,BASTION,"Vin Mallard",2,1),
        new Post(4,-4,1,360,FALCON,"Keva Lorne",0,0),
        new Post(5,4,1,368,BASTION,"Des Bracken",0,1),
        new Post(6,-4,1,760,FALCON,"Muir Sorrel",4,0),
        new Post(7,4,1,768,BASTION,"Hale Bick",4,1),
        new Post(8,-760,1,-4,CHAMPION,"Mina Kestrel",5,0),
        new Post(9,-752,1,4,FALCON,"Ren Cotton",5,1),
        new Post(10,-360,1,-4,CHAMPION,"Cora Gilmore",1,0),
        new Post(11,-352,1,4,FALCON,"Erin Birch",1,1),
        new Post(12,360,1,-4,CHAMPION,"Kyr Dell",3,0),
        new Post(13,368,1,4,FALCON,"Remi Gale",3,1),
        new Post(14,747,2,-4,CHAMPION,"Sevindra Whitecap",8,0),
        new Post(15,781,2,4,FALCON,"Lio Penn",8,1),
        new Post(16,-4,1,396,FALCON,"Olvan Mead",0,2),
        new Post(17,-4,1,704,FALCON,"Lykke Crow",4,2),
        new Post(18,-4,1,828,FALCON,"Almer Keys",4,3),
        new Post(19,-396,1,-4,BASTION,"Barley Wynn",1,2),
        new Post(20,-828,1,-4,BASTION,"Glyn Hush",5,2),
        new Post(21,4,1,-396,FALCON,"Diya Wren",2,2),
        new Post(22,4,1,-704,FALCON,"Eldric Grey",6,2),
        new Post(23,4,1,-828,FALCON,"Alden Fane",6,3),
        new Post(24,396,1,4,BASTION,"Tory Moss",3,2),
        new Post(25,-5,2,978,FALCON,"Fenne Slate",7,0),
        new Post(26,5,2,978,BASTION,"Tomel Brook",7,1),
        new Post(27,-5,6,242,FALCON,"Cal Blackthorn",9,0),
        new Post(28,5,6,242,BASTION,"Jory Pell",9,1),
        new Post(29,551,2,-12,BASTION,"Ilsa Bell",10,0),
        new Post(30,551,2,12,FALCON,"Nella Croft",10,1),
        new Post(31,-7,1,160,FALCON,"Elian Cloud",11,0),
        new Post(32,7,1,194,CHAMPION,"Rory Thrush",11,1),
        new Post(33,-658,1,3,CHAMPION,"Nash Rye",12,0),
        new Post(34,-566,1,-3,BASTION,"Dell Garnet",12,1),
        new Post(35,-615,1,-46,FALCON,"Olen Ames",12,2),
        new Post(36,-5,17,-118,BASTION,"Lena Waters",13,0),
        new Post(37,5,17,-118,BASTION,"Ewyn Stark",13,1),
        new Post(38,-5,17,-132,FALCON,"Lou Bramble",13,2),
        new Post(39,5,17,-132,FALCON,"Kerry West",13,3),
        new Post(40,-5,17,-146,CHAMPION,"Ansel Torr",14,0),
        new Post(41,5,17,-146,CHAMPION,"Perrie Ash",14,1),
        new Post(42,-5,17,-160,BASTION,"Vanna Joss",14,2),
        new Post(43,5,17,-160,BASTION,"Erle Dun",14,3),
        new Post(44,0,25,-183,MARSHAL,"Oriell Vale",14,4),
        new Post(45,-78,17,-105,CHAMPION,"Maeve Vyne",15,0),
        new Post(46,-70,17,-105,BASTION,"Lorn Alder",15,1),
        new Post(47,-78,17,-95,FALCON,"Tomas March",15,2),
        new Post(48,-70,17,-95,MARSHAL,"Asta Ruby",15,3)
    );
    static @Nullable Post find(int x,int y,int z,OathForm.House type){
        for(var here:ALL)if(here.x==x && here.y==y && here.z==z && here.house==type)return here;
        return null;
    }
}
