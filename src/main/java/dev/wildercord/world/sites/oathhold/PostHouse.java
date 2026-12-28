package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.GateRoad.*;

/** A pair of counters on the existing apron of the gatehouse. Face
 * the road out of town to see the letter desk on your left. */
public enum PostHouse {
    SUN(SOUTH,false,"The Second Sun","Nutmeg"),
    SILK(SOUTH,true,"The Hem of the World","Thimble"),
    LION(WEST,true,"Half a Laurel","Cinder"),
    BELL(NORTH,true,"Ten Before Morning","Treacle");
    public static final List<PostHouse> ALL=List.of(values());
    final GateRoad road;
    public final GateLivery gate;
    public final String sign,horse;
    PostHouse(GateRoad road,boolean outer,String sign,String horse){
        this.road=road;
        this.gate=new GateLivery(road.face,outer);
        this.sign=sign;
        this.horse=horse;
    }
    public int deck(){return gate.outer()?1:0;}
    public int x(int u,int v){return gate.x(u,v-16);}
    public int z(int u,int v){return gate.z(u,v-16);}
    public BlockPos local(int u,int y,int v){return new BlockPos(x(u,v),deck()+y,z(u,v));}
    public String street(){return road.road;}
    public static PostHouse find(GateLivery gate){
        for(var s:ALL)if(s.gate.equals(gate))return s;
        return null;
    }
}
