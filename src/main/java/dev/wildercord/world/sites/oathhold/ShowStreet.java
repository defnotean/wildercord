package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.GateRoad.*;

/** A street theatre takes two strips of kerb. All four players stay
 * on their own stretch, even if a neighbour's chunk is sleeping.
 * The last four companies play the shorter piers, above street level. */
public record ShowStreet(int index,GateRoad road,int block,int depth,int floor,double scale,
                         int play,String house,List<String> company) {
    public static final List<ShowStreet> ALL=route();

    private static List<ShowStreet> route(){
        var all=new ArrayList<ShowStreet>();
        // In walking order around the inner wall. The four given names
        // are the puppet driver, the juggler, the paper dancer and the drum.
        ring(all,SOUTH,
            "4 Catt Ish Jinny Barra Eel","1 Ashworth Syl Red Adin Skye",
            "5 Nook Ashton Rhys Fern Durra","0 Carrow Gwen Mari Brody Sera",
            "3 Kindling Carly Noa Ernest Anya","7 Rush Meg Eris Moody Lea",
            "2 Looper Lillam Elke Toby June","6 Lowes Lacey Shiloh Rain Orin");
        ring(all,WEST,
            "7 Ferry Bryony Tempest Ada Gareth","0 Clement Tabitha Benji Louis Wind",
            "4 Jory Flint Ena Lou Perry","2 Grist Sabine Ravi Leah Willow",
            "6 Piper Solomon Rory Max Plum","3 Loam Graeme Sawyer Pearl Otis",
            "1 McBee Marnie Chester Ava Julian","5 Roots Martin Autumn Brie Crow");
        ring(all,NORTH,
            "2 Zhen Xiu Rui An Guo","3 Mulberry Uma Avis Otter Lin",
            "7 Draper Harlow Angus Starling Ivy","6 Vanes Chris Hattie Amir Jaime",
            "5 Ogle Maeva Hob Fenella Niles","4 Post Finch Bea Lars Lotus",
            "0 Chirrup Sonia Kiro Lena Pan","1 Moon Elia Mason Sylvia Bess");
        ring(all,EAST,
            "5 Cobble Suzie Jet Ada Tomas","4 Prune Errol Tilly Pen Ralph",
            "6 Bower Kaye Herring Dawn Sharp","1 Pinch Lisa Lance Charlie Cleo",
            "0 Morrow Fleur Harris Wye Nova","2 Tsai Jia Li Yun Fei",
            "7 Latch Nim Hazel Rook Freda","3 Kestrel Jess Luca Briar Bert");
        cast(all,SOUTH,-40,531,1,1,"6 Banks Ena Toby Edwin Mick");
        cast(all,SOUTH,40,531,1,1,"0 Brook Yara Gwen Zak Cody");
        cast(all,NORTH,-40,531,1,1,"7 Crumb Hope Hank Bette Key");
        cast(all,NORTH,40,531,1,1,"5 Plover Raine Wen Suzie Jem");
        cast(all,SOUTH,-72,718,1,1,"3 Stout Brie Caspian Iris Mick");
        cast(all,SOUTH,72,718,1,1,"2 Silver Shay Emma Theo Edie");
        cast(all,NORTH,-72,718,1,1,"1 Willow Kim Fay Ted Gerry");
        cast(all,NORTH,72,718,1,1,"4 Shear Joan Ari Lester Astrid");
        cast(all,SOUTH,518,122,2,.57,"5 Grange Rue Paige Ben Oona");
        cast(all,SOUTH,545,122,2,.57,"2 Rose Del Max Wren Clover");
        cast(all,NORTH,-518,122,2,.57,"4 Day Nell Jay Lon Moira");
        cast(all,NORTH,-545,122,2,.57,"6 Velvet Raven Mia Tash Craig");
        return List.copyOf(all);
    }
    private static void ring(List<ShowStreet> out,GateRoad side,String... names){
        for(int k=0;k<8;k++)cast(out,side,(k<4?k-5:k-3)*48+24,285,1,1,names[k]);
    }
    private static void cast(List<ShowStreet> out,GateRoad side,int x,int z,int y,double span,String cast){
        var a=cast.split(" ");
        out.add(new ShowStreet(out.size(),side,x,z,y,span,Integer.parseInt(a[0]),a[1],
            List.of(a[2],a[3],a[4],a[5])));
    }
    public boolean ring(){return depth==285;}
    public boolean quay(){return floor==2;}
    public int x(int u,int v){return road.x(block+u,depth+v);}
    public int z(int u,int v){return road.z(block+u,depth+v);}
    public int colour(){return road.ordinal();}
    public int phase(){return (index*151+play*39+153)%PennyPlayer.PERIOD;}
    public int ending(long record){
        return !Keepsake.answered(record,play)?0:Keepsake.alternative(record,play)?2:1;
    }
}
