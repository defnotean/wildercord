package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.House;
import dev.wildercord.world.sites.oathhold.WardStreets.Address;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


/** Keep shop doors, upstairs beds, crossings, post routes and shopkeepers.
 * A bedroom that would sit directly in front of a square moves to the
 * nearest house in the same ward with a free floor. This is a one-time
 * allocation for new generation. No live chunk is read or changed. */
public final class BalconyRow {
    private BalconyRow(){}
    private record Change(int floors,boolean open){}
    private static int at(Address a){return a.x()*2048+a.z();}
    private static final Map<Integer,Change> PLACES=assign();

    static Address fit(Address a){
        Change c=PLACES.get(at(a));
        if(c==null)return a;
        var h=a.house();
        var room=new House(h.r(),h.d(),c.floors,h.theme(),h.roof(),h.front(),h.attic(),c.open);
        return new Address(a.x(),a.z(),room,a.trade(),a.key());
    }

    /** The middle of the front aspect and a single return on each side.
     * Keep tall rooftops behind the show. An address with a delivery book
     * keeps its precise eave height, approach, room and pigeon hole. */
    static boolean opposite(FairDay fair,int x,int z){
        int dx=abs(x-fair.x),dz=z-fair.z;
        return dx<=20 && dz>=24 && dz<=44 || abs(dz)<=20 && dx>=24 && dx<=44;
    }
    private static boolean post(Address a){
        for(var h:LostMail.OFFICES)if(h.x()==a.x() && h.z()==a.z())return true;
        return false;
    }

    private static Map<Integer,Change> assign(){
        var places=new HashMap<Integer,Change>();
        var lower=new ArrayList<Address>();
        var spare=new ArrayList<Address>();
        var sites=FairDay.values();
        for(int x=-888;x<=888;x+=48)for(int z=-888;z<=888;z+=48){
            if(OathholdOrigin.overlapsMajorFeature(x-20,z-20,x+20,z+20))continue;
            var block=WardPlan.at(x-20,z-20);
            for(var a:WardStreets.original(block)){
                if(post(a))continue;
                boolean open=false;
                for(var f:sites)if(opposite(f,a.x(),a.z())){open=true;break;}
                if(open){
                    lower.add(a);
                    places.put(at(a),new Change(2,true));
                }else if(a.house().floors()<4)spare.add(a);
            }
        }
        for(var site:lower){
            for(int j=2;j<site.house().floors();j++){
                int best=Integer.MAX_VALUE;
                Address dest=null;
                for(var candidate:spare){
                    if(candidate.house().theme()!=site.house().theme())continue;
                    Change now=places.get(at(candidate));
                    if(now!=null && now.floors==4)continue;
                    int x=candidate.x()-site.x(),z=candidate.z()-site.z();
                    int d=x*x+z*z;
                    if(d<best){best=d;dest=candidate;}
                }
                if(dest==null)throw new IllegalStateException("No free room near "+site);
                var old=places.get(at(dest));
                int floors=old==null?dest.house().floors():old.floors;
                places.put(at(dest),new Change(floors+1,false));
            }
        }
        return Map.copyOf(places);
    }

    /** Reachable viewing points. Coordinates refer to the floor under
     * the visitor, relative to the city's central paving. */
    public record Platform(int x,int y,int z){}
    public static java.util.List<Platform> around(FairDay f){
        var result=new ArrayList<Platform>();
        for(int[] step:new int[][]{{0,48},{-48,0},{48,0}}){
            int x=f.x+step[0],z=f.z+step[1];
            if(abs(x)>888 || abs(z)>888 || OathholdOrigin.overlapsMajorFeature(x-20,z-20,x+20,z+20))continue;
            var b=WardPlan.at(x-20,z-20);
            for(var a:WardStreets.addresses(b))
                if(a.house().lookout() && opposite(f,a.x(),a.z()))
                    result.add(new Platform(a.x(),1+a.house().top(),a.z()));
        }
        return java.util.List.copyOf(result);
    }

    static void terrace(Stonework p,House h){
        Block tile=switch(h.theme()){
            case IRONWORKS_NW -> POLISHED_DEEPSLATE;
            case SCHOLARS_NE -> SMOOTH_QUARTZ;
            case MERCHANTS_SW -> SMOOTH_SANDSTONE;
            default -> DARK_PRISMARINE;
        };
        Block trim=switch(h.theme()){
            case IRONWORKS_NW -> COPPER;
            case SCHOLARS_NE -> TEAL;
            case MERCHANTS_SW -> RED_NETHER_BRICKS;
            default -> WARPED_PLANKS;
        };
        Block rail=h.theme()==OathholdBuildings.Theme.SCHOLARS_NE?DIORITE_WALL:DARK_OAK_FENCE;
        // The carpet and brass corners are visible from the monument.
        int r=h.r(),d=h.d();
        p.frame(-r,0,-d,r,d,tile);
        p.frame(1-r,0,1-d,r-1,d-1,trim);
        p.frame(-r,1,-d,r,d,rail);
        for(int x=-2;x<=3;x++)for(int z=-2;z<=2;z++)
            p.put(x,0,z,abs(2*x-1)+2*abs(z)==5?BRASS:x==1 && z==0?LIT:tile);
        for(int s:SIDES){
            for(int t:SIDES){
                p.put(r*s,1,d*t,trim);
                p.put(r*s,2,d*t,GOLD);
                p.put(r*s,3,d*t,LANTERN);
                for(int j=2;j<=4;j++){
                    p.put(j*s,1,d*t,MOSS_BLOCK);
                    p.put(j*s,2,d*t,j==3?POPPY:WHITE_TULIP);
                }
            }
            if(h.roof()==OathholdBuildings.Roof.BOW || h.roof()==OathholdBuildings.Roof.GABLE){
                p.put(3*s,1,0,STRIPPED_SPRUCE_LOG);
                p.put(3*s,2,0,s>0?FLOWER_POT:LANTERN);
                for(int i:new int[]{-1,1})
                    p.stair(s*3,1,i,SPRUCE_STAIRS,s<0?WEST:EAST);
            }else{
                p.put(3*s,1,2,CHISELED_QUARTZ_BLOCK);
                p.put(3*s,2,2,s>0?LANTERN:FLOWER_POT);
                p.stair(2*s,1,2,SPRUCE_STAIRS,SOUTH);
            }
        }
        for(int v:new int[]{d,-d})for(int x:new int[]{-5,5})p.put(x,0,v,GOLD);
    }
}
