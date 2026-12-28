package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;

/** The four bells cast for the old water stairs. Positive x points
 * down the flight. The mouths of each passage are six blocks from
 * the keystone, on opposite sides of the stairs. */
public enum BellHouse {
    WREN(-1,-198,"The Brass Wren",0xa63826,0xffc04d),
    MOTH(-1,-58,"The Miller's Moth",0x693267,0xff929b),
    LILY(1,-58,"The Lily in the Ashes",0x05796e,0xffea97),
    HERON(1,-198,"The Blue Heron",0x174d99,0x82f1ec);

    public static final List<BellHouse> ALL=List.of(values());
    public static final List<Integer> WALK=List.of(-172,-148,-124,-99,-77);
    public final int side,z,dye,silk;
    public final String title;
    BellHouse(int side,int z,String title,int dye,int silk){
        this.side=side;this.z=z;this.title=title;this.dye=dye;this.silk=silk;
    }
    public int x(int a){return side*(197+a);}
    public int z(int b){return z+side*b;}
    public int bank(){return z< -128?-1:1;}
    int mid(){return -side*(128+z);}
    WaterStair steps(){return side<0?WaterStair.BASALT:WaterStair.LIMESTONE;}
    public BlockPos local(int a,int y,int b){return new BlockPos(x(a),y,z(b));}
}
