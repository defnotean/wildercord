package dev.wildercord.world.sites.oathhold;

import java.util.List;
import static dev.wildercord.world.sites.oathhold.GlassRoad.*;

/** The eight walks between the houses and the back of the canal.
 * Sign of u and direction are those of RingReach. The numbered roads
 * in old player books stay the same regardless of street order. */
public enum GardenStreet {
    LILAC(0,-1,CHOIR,"Singing Lilacs","southwest of the Exchange","Moon Harp","Violet Ear",0xc85bea,0xf784b9),
    APRICOT(0,1,DIAL,"Apricot Steps","east of the Exchange","Little Summer","Honeyglass",0xff952f,0xfde052),
    CINDER(1,-1,KILN,"Ash and Honey","north of the Lists","Coal Rose","Wine Plum",0xf72e29,0xf48630),
    STONE(1,1,QUARRY,"Delvers’ Garden","south of the Lists","Knucklebone","Iron Star",0x56d8bc,0xf0b448),
    ASTER(2,-1,SKY,"Starwell","east of the abbey","Night Star","Morning Star",0x796af2,0x83d8ff),
    KESTREL(2,1,PASS,"Kestrel Row","west of the abbey","Wind Fan","Thunder Lily",0x3d94de,0xfe6572),
    POOL(3,-1,FALLS,"The Rain Steps","south of the shipyards","Frost Bell","Reef Cup",0x40d8f6,0xff6369),
    MINT(3,1,ROOTS,"Mint Lane","north of the shipyards","Summer Vine","Adder’s Hood",0x72d044,0x267a5d);

    public static final List<GardenStreet> ALL=List.of(values());
    public final int side,sign;
    public final GlassRoad road;
    public final String name,place,sun,rain;
    public final int petal,heart;
    GardenStreet(int side,int sign,GlassRoad road,String name,String place,
                 String sun,String rain,int petal,int heart){
        this.side=side;this.sign=sign;this.road=road;this.name=name;
        this.place=place;this.sun=sun;this.rain=rain;this.petal=petal;this.heart=heart;
    }
    public String key(){return name().toLowerCase(java.util.Locale.ROOT);}
    public int length(){return side==3?6:10;}
    public String strain(boolean wet){return wet?rain:sun;}
    public int number(int strip){
        int n=strip;
        for(var g:ALL){if(g==this)break;n+=g.length();}
        return n;
    }
    public int first(){return side==3?312:120;}
    public int middle(int strip){return (first()+strip*48)*sign;}
    public int index(){return road.slot;}
    public SeedBed bed(int row){return SeedBed.ALL.get(number(row));}
}
