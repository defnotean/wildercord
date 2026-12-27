package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;
import net.minecraft.core.BlockPos;

/** Opposite shores of the market mole. Both stories can be found in
 * either direction. A find is always a pearl on a square of gold, never
 * an invisible hit target or an inventory item to lose on a dive. */
public final class LostSoundings {
    private LostSoundings(){}
    public record Find(int x,int z,int mask,String title,String memory){
        public int side(){return Integer.signum(z);}
        public BlockPos at(){return new BlockPos(x,-6,z);}
    }
    public static final List<Find> FINDS=List.of(
        new Find(900,-91,1,"The inkwell","Under the blue glass, Nell's round hand. ‘The light inside the gate was gold.’"),
        new Find(876,-69,2,"The blotter","The next line is backwards. ‘The green light was on the water, moving towards us.’"),
        new Find(900,-43,4,"The little bottle","A third scrap of the page. ‘The hand on the lamp was very small.’"),
        new Find(900,91,8,"The saw","A steel link, split like an apple. On the inside, deep cuts and a fleck of red paint."),
        new Find(876,69,16,"The towboat","The second link has a twist of red wool tied to it, the size of a child's wrist."),
        new Find(900,43,32,"The broken anchor","The last link is stamped FIRE SALT. There's no rust on the cut. Someone's been polishing it."));
    public static int group(int s){return s<0?7:56;}
    public static int shore(int s){return s<0?64:128;}
    public static int filed(int s){return s<0?256:512;}
    public static BlockPos key(int s,boolean outer){
        return new BlockPos(TideLanding.X-TideLanding.KEY,2,s*(TideLanding.MID+(outer?1:-1)*TideLanding.END));
    }
    public static Block control(int s){return s<0?GLAZED_TERRACOTTA.cyan():GLAZED_TERRACOTTA.red();}
    public static boolean isKey(Block b){return b==control(-1) || b==control(1);}
    public static int bank(BlockPos at){
        for(int s:SIDES)if(at.equals(key(s,false)) || at.equals(key(s,true)))return s;
        return 0;
    }

    static void floor(Stonework p,int s){
        var first=FINDS.get(s<0?0:3);
        var second=FINDS.get(s<0?1:4);
        var third=FINDS.get(s<0?2:5);
        path(p,917,84*s,first.x,first.z,-2,s);
        path(p,first.x,first.z,second.x,second.z,6,s);
        path(p,second.x,second.z,third.x,third.z,-6,s);
        path(p,third.x,third.z,917,36*s,-2,s);
        for(var f:FINDS)if(f.side()==s){
            var a=p.facade(f.x,-8,f.z,SOUTH);
            if(f==second)wreck(a,s);
            else if(f==first)lamp(a,s);
            else flukes(a,s);
            for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
                int d=abs(x)+abs(z);
                if(d<4)a.put(x,0,z,d==3?BRASS:d==2?DARK_PRISMARINE:PRISMARINE_BRICKS);
                if(d==4 && abs(x)==2)a.put(x,0,z,SEA_LANTERN);
            }
            a.put(0,1,0,GOLD);
            a.put(0,2,0,PEARLESCENT_FROGLIGHT);
        }
    }
    private static void path(Stonework p,int x,int z,int to,int end,int sway,int s){
        int n=(int)ceil(hypot(to-x,end-z)*2);
        for(int k=1;k<n;k++){
            double t=k/(double)n;
            int a=(int)round(x+(to-x)*t+sway*sin(t*PI));
            int b=(int)round(z+(end-z)*t);
            p.put(a,-8,b,(k+2)%12<2?SEA_LANTERN:s<0?PRISMARINE_BRICKS:BRASS);
            if(k%12==3)p.put(a+1,-8,b,s<0?MINT:COPPER);
            if(k%12==9)p.put(a-1,-8,b,s<0?MINT:COPPER);
        }
    }
    /** A sprung keel. At least three full blocks of water remain
     * above every fitting, even where the ferry crosses the light. */
    private static void wreck(Stonework p,int s){
        for(int x=-8;x<=8;x++){
            int w=abs(x)>6?2:3;
            p.along(x,0,-w,w,x%3==0?STRIPPED_OAK_WOOD:SPRUCE_PLANKS);
            for(int i:SIDES){
                if(i*x==3 || i*x==4 || x>6 && i==s)continue;
                p.post(x,1,i*w,1+(abs(x)>6?1:0),i==s?DARK_OAK_PLANKS:OAK_PLANKS);
                if((x+1)%4==0)p.put(x,2,i*w,STRIPPED_SPRUCE_WOOD);
            }
        }
        p.rib(-7,1,-s,-10,4,-s,STRIPPED_DARK_OAK_WOOD);
        p.put(-10,4,-s,BRASS);
        p.rib(3,1,-s,6,3,-s,STRIPPED_SPRUCE_WOOD);
        p.put(4,1,s,PRISMARINE);
        p.put(5,1,s,s<0?GLASS:BRICKS);
        p.put(6,1,s,SEA_LANTERN);
    }

    private static void lamp(Stonework p,int s){
        for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
            double r=hypot(x,z);
            if(r<4.35 || r>5.56 || x<0 && abs(z)<2)continue;
            p.put(x,0,z,s<0?MINT:LOW);
            if(x>0 && (abs(z)<2 || z%3==0))p.put(x,1,z,s<0?PRISMARINE_BRICKS:COPPER);
        }
        p.box(4,1,-1,6,1,1,DARK_PRISMARINE);
        p.box(4,2,0,6,2,0,BRASS);
        if(s<0){
            p.put(5,2,0,SEA_LANTERN);
            p.put(5,3,0,STAINED_GLASS.green());
            p.put(4,2,-1,WATERGLASS);
            p.put(6,2,1,GLASS);
        }else{
            for(int x=-4;x<=2;x++)p.put(x,1,4,x<1?IRON_BLOCK:STRIPPED_DARK_OAK_WOOD);
            for(int x=-4;x<=0;x+=2)p.put(x,1,5,IRON_BLOCK);
        }
    }

    private static void flukes(Stonework p,int s){
        if(s<0){
            // A flare bottle, on its side.
            p.box(-6,1,-2,-4,2,2,STAINED_GLASS.green());
            p.box(-6,1,-1,-4,1,1,SEA_LANTERN);
            p.box(-5,1,3,-5,2,4,STAINED_GLASS.lime());
            p.put(-5,1,5,STRIPPED_OAK_LOG);
            p.put(-4,1,2,BRASS);
        }else{
            p.across(-6,1,-4,6,LOW);
            p.across(-2,1,3,5,LOW);
            p.along(4,1,-6,5,LOW);
            for(int i:SIDES){
                p.rib(-5*i,1,-4,-7*i,2,-1,DARK);
                p.put(-6*i,2,-1,GOLD);
            }
            p.frame(3,1,4,5,6,BRASS);
        }
    }
}
