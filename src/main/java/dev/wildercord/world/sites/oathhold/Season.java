package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Four short cuts in the ring canal. Looking inland from the starter,
 * the player faces north in summer and autumn, south in winter and spring.
 * Local +u is always to the right. +v leads from the arch to the starter. */
public enum Season {
    SNOW(-1,-1,"Moon on the Ice","Whistle",0x92d9ff,
        "I crossed the frozen channel in my father's shoes. He had to wait at the gate in his socks until I came back with the answer.",
        "All the lamps on the right bank were out. We made a second moon, silver on the outside of a sieve, and held it where the antlers cross."),
    BUD(1,-1,"A Thousand Wings","Feather",0xff89b2,
        "We folded a crane for every roof we could see. I lost count just as a little girl came running with a stack of bright new paper.",
        "She went up the tree beside the landing and let the whole flock go. People on the other bank waved squares of white linen to show they were alive."),
    SUN(-1,1,"The Lion's Drum","Button",0xff6242,
        "When we hit the water, the skin of the drum split all the way across. I thought the drummers would stop.",
        "They beat the empty rim, then the bottoms of their plates, then the planks of the bridge. It was the sound the last boat followed in."),
    LEAF(1,1,"The Golden Leap","Scale",0xffb637,
        "There was a carp the size of a man in the market when the water went down. The fishwives took off their aprons.",
        "It took six aprons knotted end to end to get him home. He leapt clean out of the water. That's why we cast a gold ring over the lock.");

    public final int side,face,x,z,rgb;
    public final String name,token,first,last;
    public static final List<Season> PORTS=List.of(values());
    public static final int LINE=24, BOOK=6, CROWN=10;
    Season(int side,int face,String name,String token,int rgb,String first,String last){
        this.side=side;this.face=face;this.x=84*side;this.z=639*face;
        this.name=name;this.token=token;this.rgb=rgb;this.first=first;this.last=last;
    }
    public int x(int u){return x+face*u;}
    public int z(int v){return z+face*v;}
    public int u(int world){return face*(world-x);}
    public int v(int world){return face*(world-z);}
    public BlockPos at(BlockPos h,int u,int y,int v){return h.offset(x(u),y,z(v));}
    public Direction front(){return face>0?Direction.SOUTH:Direction.NORTH;}
    public static Season near(int x,int z){
        if(Math.abs(Math.abs(x)-84)>15 || Math.abs(Math.abs(z)-639)>31)return null;
        return PORTS.get((z>0?2:0)+(x>0?1:0));
    }
}
