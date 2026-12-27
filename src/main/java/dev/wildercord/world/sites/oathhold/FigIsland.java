package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.OathholdOrigin.hash;

/** Northern entrance above the south-east moat. A single plan keeps
 * the hanging roots, pond and span continuous across chunk boundaries.
 * The orchard is only placed by sector generation. */
public final class FigIsland {
    private FigIsland(){}
    public static final int X=982, Z=986, DECK=99;
    public static final int KEEPER_X=X-4, KEEPER_Z=Z-9;
    public static final int MOOR_X=X-5, MOOR_Z=Z-34;
    public static final int TREE_X=X+12, TREE_Z=Z-3;
    /** The same stems carry the voxel leaves and the fine flower
     * clusters. No shape walk or block probes in a render frame. */
    public record Bough(int x,int z,int dx,int dz,int section,boolean root){
        public int along(int j){return x+2*dx-dz*j;}
        public int out(int j){return z+2*dz+dx*j;}
        public boolean open(int j){return !root && !CloudBank.in(along(j),out(j));}
        public int length(int j){return 3+hash(along(j),8,out(j))%3+(2-abs(j))*2;}
    }
    public static final java.util.List<Bough> BOUGHS=boughs();
    private static java.util.List<Bough> boughs(){
        var lip=new java.util.ArrayList<Bough>();
        for(int i=0;i<28;i++){
            double a=2*i*PI/28;
            int dx=(int)round(cos(a)),dz=(int)round(sin(a));
            int u=0,v=0;
            for(int j=35;j>=14;j--){
                u=(int)round(j*cos(a));v=(int)round(j*.771*sin(a));
                if(CloudBank.in(u,v))break;
            }
            if(v>=14 && abs(u-5)<8)continue;
            lip.add(new Bough(u,v,dx,dz,i,i%3==1));
        }
        return java.util.List.copyOf(lip);
    }
    private static final class Map {
        static final CivicPlan PLAN=new CivicPlan(w->{
            var p=w.facade(X,DECK,Z,NORTH);
            CloudBank.build(p);
            ApricotHouse.build(p.facade(15,0,-8,SOUTH));
            MotherTree.build(p.facade(-14,0,-3,SOUTH));
            landing(p);
        },true);
    }
    static CivicPlan plan(){return Map.PLAN;}
    public static void build(OathholdCanvas c){
        if(!c.intersects(X-41,Z-42,X+41,Z+37))return;
        plan().place(c);
        c.lecternBook(X+4,DECK+1,Z-6,NORTH,"First Rain","Talla Vale",java.util.List.of(
            "My husband would have me measure our rain in inches. Here is our spring accounted for in full.",
            "First rain. Enough to fill the brim of a hat and the hollows in the old board where the two of us stand to watch the lights come on.",
            "Second rain. A full barrel. A shirt left on the line. Two wet boots. Three, if you count the one that came in on the boat with an egg in it.",
            "Last rain of the season. Enough for one more tree. I think I'll put it on the east side where it can get a good look at the sun."));
    }
    private static void landing(Stonework p){
        for(int z=18;z<=38;z++){
            int width=z>35?2:z>=29?5:3;
            for(int u=-width;u<=width;u++){
                int x=5+u;
                if(z>36 && abs(u)>1)continue;
                p.put(x,0,z,abs(u)==width || z==36?DARK_OAK_PLANKS:
                        abs(u)==1 && z%4==0?COPPER:hash(x,0,z)<45?SPRUCE_PLANKS:STRIPPED_SPRUCE_WOOD);
                if(z>22)p.post(x,1,z,10,AIR);
                if(abs(u)==width && z<=35){
                    p.put(x,1,z,DARK_OAK_FENCE);
                    p.ledge(x,-1,z,DARK_OAK_SLAB);
                }
            }
            if(z%5==0){
                p.across(5-width,-1,z,5+width,DARK_OAK_LOG);
                for(int s:SIDES){
                    int a=5+s*width;
                    p.post(a,-3,z,1,SPRUCE_LOG);
                    p.put(a,-2,z,COPPER);
                    p.put(a,2,z,BRASS);
                    p.put(a,3,z,LANTERN);
                }
            }
        }
        for(int u:new int[]{3,7}){
            p.rib(u,-7,17,u,-1,32,SPRUCE_WOOD);
            p.rib(u,-5,24,u,-1,35,DARK_OAK_WOOD);
        }
        // From the centre of the pier the wheel is to the right, clear of embarkation.
        p.put(8,1,34,LODESTONE);
        p.put(5,0,34,SEA_LANTERN);
        p.post(9,-4,27,12,DARK_OAK_LOG);
        p.put(9,11,27,GOLD);
        p.put(9,13,27,LIT);
        p.put(9,14,27,LIGHTNING_ROD.waxed().unaffected());
        p.post(9,2,27,3,COPPER);
        p.across(7,7,27,11,STRIPPED_SPRUCE_WOOD);
        for(int u:new int[]{7,11})p.lamp(u,6,27,1,false);
        p.post(0,-3,32,2,SPRUCE_WOOD);
        p.put(0,3,32,LANTERN);
        p.put(1,1,31,BARREL);
        p.put(1,1,32,HAY_BLOCK);
        p.put(1,2,32,FLOWER_POT);
    }
}
