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

import static dev.wildercord.world.sites.oathhold.Slipway.*;

/** The casting pool is real water. A dry service tunnel and a pair of
 * covered gangways give access to the bell while it hangs in the frame.
 * The four workers can still leave by the ends of the tunnel. */
final class Coppersmith {
    private Coppersmith(){}
    static void build(Stonework p){
        water(p);
        for(int s:SIDES){
            for(int t:SIDES){
                office(p,s,t,BARK,t==1?SMITHING_TABLE:BLAST_FURNACE,s*t==1?TARTAN:PASTRY);
                pier(p,s,t);
            }
            booth(p,18*s,-16,NORTH,COVE,ANVIL,BLAST_FURNACE,GRINDSTONE);
            booth(p,18*s,14,SOUTH,TARTAN,BARREL,COPPER,CHISELED_TUFF_BRICKS);
        }
        for(int t:SIDES)beam(p,-3+t*9);
        bell(p);
        for(int s:SIDES)board(p,s);
    }

    private static void water(Stonework p){
        for(int x=-14;x<=14;x++)for(int z=-19;z<=16;z++){
            int a=abs(x),b=abs(z+2);
            int edge=min(min(14-a,17-b),25-a-b);
            int c=max(a-6,b-11);
            if(edge<0 || c<0 || abs(z)<=1)continue;
            boolean rail=edge==0 || c==0 || abs(z)==2;
            if(rail){
                p.post(x,1,z,3,IRON);
                p.put(x,2,z,edge==0 && z>8?GLASS:COPPER_ROSE);
                if(z>8 && edge==0)p.put(x,1,z,REEF_GLASS);
                p.put(x,3,z,BRASS);
                if(edge==0 && (a+b)%4==0)stanchion(p,x,4,z,POST);
                else if(c>0 && (a+b)%2==0)p.put(x,4,z,DARK_OAK_FENCE);
            }else{
                p.put(x,0,z,(a+b)%7==0?SEA_LANTERN:DARK_PRISMARINE);
                p.post(x,1,z,3,WATER);
            }
        }
        p.box(-5,1,16,5,1,17,COPPER);
        p.box(-4,2,16,4,2,16,WHITE);
        for(int x=-4;x<=4;x++){
            for(int i=0;i<3;i++)p.stair(x,i+1,18-i,PRISMARINE_BRICK_STAIRS,NORTH);
            p.post(x,4,15,6,AIR);
        }
        for(int x:new int[]{-5,5})stanchion(p,x,2,16,POST);
        // Southern and northern service entries under iron shutters.
        for(int s:SIDES){
            int z=11*s-2;
            for(int x=-3;x<=3;x++){
                p.put(x,3,z,GOLD);
                p.put(x,4,z,IRON_BARS);
            }
            for(int x:new int[]{-5,5})p.put(x,4,z,LANTERN);
        }
        for(int x:new int[]{-15,15}){
            p.along(x,1,-6,-3,IRON);
            p.along(x,1,3,6,IRON);
        }
    }
    private static void pier(Stonework p,int s,int t){
        int x=s*17,z=-3+t*9;
        base(p,x,1,z,3,3,1,IRON);
        for(int y=2;y<40;y++){
            if(y==5 || y==19 || y==32 || y==39){
                base(p,x,y,z,2,2,1,IRON);
                base(p,x,y+1,z,2,2,1,SCARLET);
            }
            for(int k:SIDES)for(int j:SIDES){
                p.put(x+k,y,z+j,y%8==2?GOLD:RED);
                if(y%4==2)p.put(x+2*k,y,z+j,SCARLET);
            }
        }
        for(int y=4;y<32;y+=7){
            p.rib(x-s,y,z-1,x+s,y+6,z+1,VERMILION);
            p.rib(x-s,y,z+1,x+s,y+6,z-1,VERMILION);
            p.post(x,y,z,y+6,IRON_BARS);
        }
        for(int y:new int[]{7,21,33}){
            base(p,x,y,z,3,3,1,RED);
            for(int a:SIDES)for(int u=-2;u<=2;u++){
                p.put(x+a*3,y+1,z+u,u==0?GOLD:DARK_OAK_FENCE);
                p.put(x+u,y+1,z+a*3,u==0?GOLD:DARK_OAK_FENCE);
            }
            p.lamp(x+3*s,y-1,z,2,false);
            p.lamp(x,y-1,z+3*t,2,false);
        }
        for(int y=10;y<=30;y+=10){
            p.rib(x,y,z,x,y+9,-3,RED);
            p.rib(x+s,y,z,x+s,y+9,-3,SCARLET);
            p.rib(x,y,z,x,y+9,z-6*t,RED);
        }
        if(t==1){
            for(int y:new int[]{9,20,31,39}){
                p.along(x,y,-12,6,SCARLET);
                p.along(x+s,y,-12,6,RED);
            }
            pennant(p,x,40,z,-s,TARTAN);
        }
    }
    private static void beam(Stonework p,int z){
        for(int y:new int[]{35,40}){
            p.box(-20,y,z-1,20,y,z+1,SCARLET);
            p.across(-19,y,z+1,19,RED);
            p.across(-19,y-1,z,19,VERMILION);
        }
        for(int j=-3;j<=3;j++){
            int x=j*6;
            p.post(x,35,z,41,RED);
            p.put(x,35,z+1,BRASS);
            if(j<3)p.rib(x,j%2==0?35:39,z+1,x+6,j%2==0?39:35,z+1,RED);
            p.put(x,41,z,GOLD);
            p.put(x,42,z,LANTERN);
        }
    }

    private static void bell(Stonework p){
        for(int x=-11;x<=11;x++)for(int z=-11;z<=11;z++){
            double r=hypot(x,z);
            int v=z-3;
            if(r>11.333)continue;
            p.put(x,5,v,IRON);
            p.put(x,6,v,r>10?COPPER:r>9?BRASS:r<3?IRON:BARK);
            if(r>9.416 && r<10.755){
                for(int y=7;y<=21;y++){
                    int a=abs(z)>abs(x)?x:z;
                    double port=hypot(a,(y-16)*.961);
                    Block copper=y==8 || y==21?BRASS:y%6==1?COPPER_ROSE:COPPER;
                    if(port<6.68 && abs(z)>abs(x))copper=port<5.311?WATERGLASS:GOLD;
                    if(abs(x)>=abs(z) && hypot(a,y-17)<3)copper=WATERGLASS;
                    p.put(x,y,v,copper);
                }
            }
            double top=sqrt(max(0,109-r*r))*.826;
            int h=21+(int)round(top);
            if(r<=10.74){
                p.post(x,h-2,v,h-1,abs(x)==abs(z)?BRASS:COPPER);
                if(abs(x)+abs(z)==4)p.put(x,h-1,v,LIT);
            }
        }
        for(int s:SIDES){
            // Through-doors on either side with low lamps.
            int u=min(s*8,s*12),v=max(s*8,s*12);
            p.box(u,7,-5,v,11,-1,AIR);
            var a=p.facade(11*s,6,-3,s>0?EAST:WEST);
            mould(a,0,1,0,3,3,3,BRASS);
            mould(a,0,1,1,4,3,4,IRON);
            for(int k:SIDES){
                stanchion(a,k*3,1,1,IRON);
                p.lamp(s*3,24,k*6-3,10,false);
                p.post(6*s,7,4*k-3,17,IRON);
                for(int y=8;y<=17;y+=4)p.put(6*s,y,4*k-3,GOLD);
                p.rib(s*6,17,k*4-3,s*3,21,k*2-3,COPPER_ROSE);
            }
            p.box(s*6-1,7,3,s*6+1,7,3,BARREL);
            p.put(s*6,8,3,LANTERN);
            p.put(s*5,8,3,GRINDSTONE);
        }
        // Three pressure wheels at the back and a centre speaking tube.
        for(int i=-1;i<=1;i++){
            p.across(i*4-1,7,-8,i*4+1,IRON);
            p.put(i*4,8,-8,i==0?LODESTONE:CHISELED_TUFF_BRICKS);
            p.put(i*4,9,-8,i<0?TEAL:i>0?RED:BRASS);
            p.post(i*4,7,-9,15,COPPER_ROSE);
            p.put(i*4,10,-9,SEA_LANTERN);
            p.put(i*4,16,-9,BRASS);
        }
        p.put(0,6,0,SEA_LANTERN);
    }
    private static void board(Stonework p,int s){
        for(int i=9;i<=14;i++)for(int z=-7;z<=10;z++){
            int x=s*i;
            p.put(x,5,z,IRON);
            p.put(x,6,z,(i==9 || i==14)?BRASS:POST);
            if(i==14 || z==-7 || z==10 || i==9 && z>1)
                p.put(x,7,z,DARK_OAK_FENCE);
        }
        for(int z:new int[]{-7,0,9})stanchion(p,s*14,7,z,IRON);
        p.across(11*s-1,7,10,11*s+1,AIR);
        flight(p,11*s,1,16,6,POLISHED_BLACKSTONE_STAIRS,IRON,DARK_OAK_FENCE);
    }
}
