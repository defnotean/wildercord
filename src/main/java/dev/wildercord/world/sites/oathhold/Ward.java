package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import java.util.List;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.GateRoad.*;
import static dev.wildercord.world.sites.oathhold.MarinerRoute.Stop;

/** The eleven sick houses have real beds in the wall. Addresses
 * are printed on the quilt. No saved number depends on the order
 * in which pieces generate or the iteration order of a roster. */
public enum Ward {
    ROOT("Hazel",SOUTH,-264,0),
    SNOW("Snowdrop",SOUTH,-744,4),
    TIN("Tin Cup",SOUTH,504,8),
    SALT("Salt Window",WEST,-504,12),
    HILL("High Water",WEST,264,16),
    PEAR("Prickly Pear",WEST,744,20),
    SHOE("Old Shoe",NORTH,-264,24),
    SPARK("Spark",NORTH,-744,28),
    GROW("Night Garden",NORTH,504,32),
    RAIN("Rain Barrel",EAST,-504,36),
    SUN("Morning Star",EAST,744,40);

    public static final int STILL=0,LOOM=1;
    public static final List<Ward> ALL=List.of(values());
    public final String title;
    public final int first;
    final WallCourt house;
    Ward(String title,GateRoad road,int along,int first){
        this.title=title;
        this.first=first;
        house=WallCourt.COURTS.stream().filter(q->q.side()==road && q.along()==along &&
            q.use()==WallCourt.Use.INFIRMARY).findFirst().orElseThrow();
    }
    public int stop(){return 2+first/4;}
    public static int bed(int i){
        return switch(i){case 0->-7;case 1->-4;case 2->4;case 3->7;default->throw new IndexOutOfBoundsException(i);};
    }
    public BlockPos at(int across,int depth){return new BlockPos(house.x(across,depth),1,house.z(across,depth));}
    public Keepsake token(int index){
        if(index<0 || index>=4)throw new IndexOutOfBoundsException(index);
        int i=first+index;
        return Keepsake.at(i>=28?i+4:i>=5?i+1:i);
    }
    public static int printed(Keepsake k){
        if(k==Keepsake.COLLAR)return STILL;
        if(k.slot>=29 && k.slot<32)return -1;
        return 2+(k.slot>=32?k.slot-4:k.slot>=6?k.slot-1:k.slot)/4;
    }
    public long patches(){
        return token(0).bit|token(1).bit|token(2).bit|token(3).bit;
    }
    public static Ward numbered(int i){
        if(i<2 || i>=2+ALL.size())throw new IndexOutOfBoundsException(i);
        return ALL.get(i-2);
    }
    // Earned news is only a routing hint. Never turn it into a patch.
    static long chart(Quilt b,long proof){
        long waiting=proof&~b.sewn();
        long page=b.sewn() | ((long)b.visits()<<59);
        if(Keepsake.COLLAR.earned(waiting))page|=1L<<61;
        for(var w:ALL)if((w.patches()&waiting)!=0)page|=1L<<(48+w.first/4);
        return page;
    }
    static int suggest(long page){
        if((page&1L<<61)!=0)return STILL;
        for(var w:ALL)if((page&1L<<(48+w.first/4))!=0)return w.stop();
        if((page&1L<<59)==0)return STILL;
        if((page&1L<<60)==0)return LOOM;
        for(var w:ALL)if((page&w.patches())!=w.patches())return w.stop();
        return LOOM;
    }
    public static String printedName(int address){
        return address==STILL?"The Great Still":address==LOOM?"Eye of the Needle":numbered(address).title+" Ward";
    }
    static Stop stop(int i,long page){
        String name=printedName(i);
        if(i==STILL)return new Stop(new BlockPos(-192,1,-40),name,
            (page&1L<<61)!=0?"Hett at the green counter will know that muddy buckle. Ask her to sew the first knot.":
            "Hett remembers Mojito. Bring her Home by Supper. Ask the green counter for an address under the outer wall.",
            (page&Keepsake.COLLAR.bit)!=0);
        if(i==LOOM)return new Stop(new BlockPos(192,1,-40),name,
            "Ask Ruth about the travelling quilt. South of her, try your satchel on the lit campfire by the fox.",
            (page&1L<<60)!=0);
        var w=numbered(i);
        var spot=w.at(0,16);
        int n=Long.bitCount(page&w.patches());
        var names=new java.util.StringJoiner(", ");
        for(int j=0;j<4;j++)if(!w.token(j).earned(page))names.add(FourPillows.find(w.token(j)).name());
        boolean ready=(page&1L<<(48+w.first/4))!=0;
        return new Stop(spot,name,n==4?"All four patches sewn. Return to any bed in daylight to turn a patch or bring it to the front.":
            (ready?"You have news here. ":"")+n+"/4. Visit after breakfast. "+names+". The herbalist knows who can sew.",
            n==4);
    }
}
