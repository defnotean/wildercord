package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

import static dev.wildercord.world.sites.oathhold.Drapers.*;

/** The orchard keeps its oldest persimmon. Two flights meet on
 * the dancing floor. A second stair goes all the way around the
 * trunk in three turns with a resting house at every bend. */
public final class NightOrchard {
    public record Branch(int x,int y,int z){}
    public static final java.util.List<Branch> CROWN=java.util.List.of(
        new Branch(-16,20,3),
        new Branch(8,22,-12),
        new Branch(16,26,8),
        new Branch(-4,27,12),
        new Branch(-16,33,-5),
        new Branch(1,35,-15),
        new Branch(16,39,-3),
        new Branch(-11,42,9),
        new Branch(14,44,13),
        new Branch(-9,49,-10),
        new Branch(-8,53,6),
        new Branch(8,55,-5),
        new Branch(0,59,0));
    private NightOrchard(){}
    static void build(Stonework p){
        tree(p);
        p.put(0,5,0,SEA_LANTERN);
        for(int s:SIDES){
            booth(p,s*17,11,s==1?EAST:WEST,SCARLET,PUMPKIN,CAULDRON,HONEYCOMB_BLOCK,BARREL,CARVED_PUMPKIN);
            orange(p,s*16,1,15);
            table(p,s*9,-16,true);
            orange(p,s*16,1,-6);
        }
        for(int x:new int[]{-8,8})for(int z:new int[]{-1,4,11}){
            goldPost(p,x,1,z,10,CINNAMON);
            p.put(x,9,z,RED);
        }
        // A market under the stairs. Keep the whole centre aisle open
        // from the book stand to the votive niche in the trunk.
        for(int s:SIDES){
            for(int k:new int[]{2,6}){
                p.lamp(k*s,9,12,k==2?4:3,false);
                p.lamp(k*s,9,7,2,false);
            }
            p.post(2*s,1,1,7,CINNAMON);
            p.put(2*s,2,1,GOLD);
            p.put(2*s,6,1,LIT);
            p.put(s,4,1,BRASS);
            p.put(s,5,1,RED);
            p.put(s,6,1,BRASS);
            p.box(s*6-1,1,3,s*6+1,1,4,BARREL);
            p.put(6*s,2,4,HONEYCOMB_BLOCK);
            p.put(7*s,2,4,PUMPKIN);
            p.put(6*s,2,3,SHROOMLIGHT);
            p.put(6*s,3,3,MOSS_BLOCK);
            p.put(6*s,4,3,PINK_TULIP);
            for(int i=0;i<8;i++){
                int x=s*(1+i);
                p.put(x,10,12,i%2==0?BRASS:RED);
                p.put(x,9,12,i%4==0?GOLD:SCARLET);
                p.put(x,9,6,LIT);
            }
        }
        p.across(-3,7,1,3,RED);
        p.put(0,4,1,LIT);
        p.put(0,6,1,GOLD);
        // Floor, orchestra and witness seats.
        landing(p,-13,11,-2,13,12);
        for(int x=-8;x<=8;x++)for(int z=0;z<=11;z++){
            int u=abs(x),v=abs(z-5);
            int r=(int)round(hypot(u,v));
            if(u==8 && z<=5)continue;
            p.put(x,11,z,r==5?GOLD:r==4?SCARLET:r==2 || u==v?RED:r<4?CHERRY_PLANKS:POST);
        }
        for(int s:SIDES){
            for(int i=0;i<=6;i++){
                int x=s*7,z=i+3;
                p.stair(x,12,z,MANGROVE_STAIRS,s<0?WEST:EAST);
                p.put(x-s,12,z,i==3?CHISELED_QUARTZ_BLOCK:CINNAMON);
                p.put(x-s,13,z,i%3==0?LANTERN:i%2==0?FLOWER_POT:CAKE);
            }
            p.lamp(s*5,9,9,2,false);
            p.lamp(s*5,9,1,2,false);
            p.put(4*s,1,4,BARREL);
            p.put(4*s,2,4,LANTERN);
            p.across(4*s-1,1,9,4*s+1,OAK);
            p.put(4*s,2,9,CAKE);
            p.put(4*s-1,2,9,LANTERN);
            p.put(4*s+1,2,9,FLOWER_POT);
        }
        p.put(0,12,1,LODESTONE);
        for(int s:SIDES){
            p.post(3*s,12,1,17,CINNAMON);
            p.put(3*s,16,1,GOLD);
            p.put(3*s,13,1,BRASS);
        }
        p.across(-4,18,1,4,RED);
        p.across(-3,19,1,3,GOLD);
        for(int x:new int[]{-4,-2,2,4})p.lamp(x,17,1,1,false);
        landing(p,9,11,-2,18,7);
        rest(p,15,11,2);
        landing(p,-18,23,-14,-6,-8);
        rest(p,-14,23,-11);
        landing(p,7,35,-17,18,-8);
        rest(p,13,35,-13);
        landing(p,1,47,5,14,14);
        rest(p,6,47,10);
        // Carve out foliage first. Add handrails after the carving so
        // every flight retains a continuous rail through the canopy.
        for(int s:SIDES)stair(p,11*s,1,19,11);
        stair(p,-10,12,4,12);
        stair(p.facade(0,0,0,WEST),-12,24,5,12);
        stair(p.facade(0,0,0,NORTH),-11,36,7,12);
        // Both decks had a railing before the tea house was attached.
        p.box(8,12,1,12,15,5,AIR);
        p.box(13,12,5,13,15,6,AIR);
        p.box(12,12,1,13,15,3,AIR);
        p.box(-11,12,5,-9,15,7,AIR);
        p.box(-11,24,-10,-9,27,-8,AIR);
        p.box(-6,24,-13,-6,27,-9,AIR);
        p.box(7,36,-13,11,39,-11,AIR);
        p.box(10,36,-10,12,39,-8,AIR);
        p.box(10,48,5,12,51,10,AIR);
        p.box(6,48,9,11,51,11,AIR);
    }

    private static void tree(Stonework p){
        for(int y=1;y<=53;y++){
            int r=y<4?6-y/2:y<19?4:y<37?3:y<47?2:1;
            int cx=(int)round(1.43*sin(y*.177)),cz=y<23?-4:-3;
            for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
                if(hypot(dx,dz)>r+.221)continue;
                if(y<=6 && abs(cx+dx)>=3 && abs(cz+dz)>=5)continue;
                p.put(cx+dx,y,cz+dz,(dx*17+dz)%4==0?SPRUCE_WOOD:DARK_OAK_WOOD);
            }
        }
        for(int i=0;i<9;i++){
            double a=i*PI*2/9;
            int x=(int)round(7*cos(a)),z=-4+(int)round(6*sin(a));
            if(x<=-2 && z<=-4 || x>=2 && z<=-4)continue;
            p.rib(0,8,-4,x,1,z,DARK_OAK_WOOD);
        }
        for(int i=0;i<CROWN.size();i++){
            var arm=CROWN.get(i);
            int x=arm.x(),y=arm.y(),z=arm.z();
            int h=y-9;
            int u=x*2/3,v=(z+3)*2/3-3;
            for(int j=-1;j<=1;j++){
                p.rib(j,h,-3,u+j,h+4,v,DARK_OAK_WOOD);
                p.rib(j,h+1,-3,u+j,h+5,v,SPRUCE_WOOD);
            }
            p.rib(u,h+5,v,x,y,z,DARK_OAK_WOOD);
            canopy(p,x,y,z,5,i);
            p.rib(u,h+5,v,u-2,h+7,v+3,SPRUCE_WOOD);
            canopy(p,u-2,h+8,v+3,3,i+3);
        }
    }

    private static void canopy(Stonework p,int x,int y,int z,int r,int hue){
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
            if(abs(x+i)>21 || abs(z+j)>21)continue;
            double d=hypot(i,j);
            int v=floorMod(5*i+17*j+hue,19);
            if(d>r-.49+.074*v)continue;
            int h=(int)round(2.354*(1-d*d/(r*r)))+(v&1);
            for(int k=0;k<=max(0,h);k++)
                p.leaf(x+i,y+k,z+j,k==h && v==0?FLOWERING_AZALEA_LEAVES:v%4==0?OAK_LEAVES:AZALEA_LEAVES);
            if(v==1)p.put(x+i,y-1,z+j,SHROOMLIGHT);
            if(v==3)p.put(x+i,y-1,z+j,WOOL.orange());
        }
    }

    private static void stair(Stonework p,int x,int y,int z,int n){
        for(int j=0;j<n;j++)p.box(x-2,y+j-1,z-j,x+2,y+j+5,z-j,AIR);
        flight(p,x,y,z,n,MANGROVE_STAIRS,CINNAMON,MANGROVE_FENCE);
        for(int j=2;j<n;j+=4)for(int s:SIDES){
            p.put(x+s*2,y+j+1,z-j,GOLD);
            p.put(x+s*2,y+j+2,z-j,LANTERN);
        }
    }
    private static void landing(Stonework p,int x,int y,int z,int u,int v){
        p.box(x,y-1,z,u,y-1,v,CINNAMON);
        p.box(x,y,z,u,y,v,RED);
        if(y>11)p.box(x,y+1,z,u,y+5,v,AIR);
        p.frame(x,y,z,u,v,BRASS);
        p.frame(x,y+1,z,u,v,MANGROVE_FENCE);
        for(int i=x;i<=u;i+=4){
            p.put(i,y+1,v,GOLD);
            p.put(i,y+2,v,LANTERN);
        }
    }
    private static void rest(Stonework p,int x,int y,int z){
        p.box(x-3,y,z-3,x+3,y,z+3,POST);
        for(int s:SIDES)for(int j:SIDES)goldPost(p,x+j*2,y+1,z+s*2,6,CINNAMON);
        int seat=x+(x==15?1:-1);
        p.put(seat,y+1,z,CRAFTING_TABLE);
        p.put(seat,y+2,z,LANTERN);
        for(int s:SIDES)p.stair(seat,y+1,z+s,MANGROVE_STAIRS,s>0?SOUTH:NORTH);
        swept(p,x,y+7,z,4,DARK);
    }
}
