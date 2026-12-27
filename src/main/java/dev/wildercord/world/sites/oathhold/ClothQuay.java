package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.core.Direction.*;
import static java.lang.Math.*;

/** The day the river turns. Leave the surface of the canal and the
 * entire column of air above it free. Four independent civic colours
 * and four different things people hung from the roofs that night. */
final class ClothQuay {
    private ClothQuay(){}
    record Bunting(Block deep,Block stripe,Block trim,Block glass,Block bloom){}
    static final Bunting[] FLAGS={
        new Bunting(DARK_PRISMARINE,MINT,COPPER,WATERGLASS,POTTED_AZURE_BLUET),
        new Bunting(DYED_TERRACOTTA.purple(),CONCRETE.magenta(),CHERRY_PLANKS,
            STAINED_GLASS.pink(),POTTED_PINK_TULIP),
        new Bunting(RED_NETHER_BRICKS,CONCRETE.red(),POLISHED_BLACKSTONE_BRICKS,
            FIREGLASS,POTTED_ORANGE_TULIP),
        new Bunting(INDIGO,CONCRETE.lightBlue(),SKY,STAINED_GLASS.purple(),POTTED_CORNFLOWER)
    };
    private static final Block TIMBER=STRIPPED_DARK_OAK_LOG;
    static void dress(Stonework p,int k){
        var c=FLAGS[k];
        // The tower court has four wide doors. A procession and a
        // horse can pass behind each flowerbed and under each banner.
        for(var d:FACES){
            var q=p.facade(0,0,0,d);
            braid(q,-21,21,19,1,c);
            gate(q,0,17,c,k,true);
            for(int s:SIDES){
                int a=9*s;
                for(int i=-2;i<=2;i++){
                    q.put(a+i,1,16,abs(i)==2?c.deep:c.trim);
                    if(i%2==0)q.put(a+i,2,16,c.bloom);
                    else q.leaf(a+i,2,16,FLOWERING_AZALEA_LEAVES);
                }
                q.post(12*s,1,16,4,c.deep);
                q.put(12*s,5,16,GOLD);
                q.put(12*s,6,16,LIT);
            }
        }
        for(int arm=0;arm<2;arm++){
            boolean east=arm==1;
            var q=p.facade(0,0,0,east?WEST:SOUTH);
            int r=east?-1:1;
            braid(q,-22,43,41*r,2,c);
            braid(q,-22,68,66*r,3,c);
            // Turn the towpath. The opposite bank is the best place
            // to see which flags the neighbours put up over their door.
            for(int j=0;j<3;j++){
                int x=-10+j*23;
                if(east && j==2)break;
                var a=q.facade(x,0,44*r,east?SOUTH:NORTH);
                valance(a,c,k,j+arm);
                int[] steps={-5,5};
                for(int i:steps){
                    a.put(i,1,0,BARREL);
                    a.put(i,2,0,i<0?c.bloom:LANTERN);
                }
            }
            for(int x:new int[]{-13,6,23,40,57}){
                var a=q.facade(x,0,62*r,east?NORTH:SOUTH);
                crossing(a,c,k,x);
            }
            // The tide marks below the rail. Paired bars of ivory
            // repeat up the tower. A lamp burns behind every other float.
            for(int u=-21;u<=21;u++){
                int b=floorMod(u+21,12);
                q.put(u,0,22*r,b==0?SEA_LANTERN:b==6?GOLD:b<2 || b>10?c.stripe:c.deep);
                q.put(u,1,22*r,b%6==0?c.trim:b%6==1 || b%6==5?PALE:c.deep);
                q.put(u,0,38*r,b%6==0?c.trim:b%6==3?c.glass:c.deep);
            }
            // Leave one block of parapet where people stop to watch
            // the water. Keep the tall flags and the inner iron rail.
            for(int u=-21;u<=26;u++){
                if((u+21)%9==0)continue;
                q.put(u,1,38*r,(u+21)%3==0?c.trim:c.deep);
                q.put(u,2,38*r,AIR);
                q.put(u,3,38*r,AIR);
            }
            // Lanterns on the embankment. Keep the sightline open at
            // the corner where a little jetty looks over the water.
            for(int a=-21;a<=24;a+=9){
                int z=38*r;
                q.post(a,1,z,4,c.trim);
                q.put(a,2,z,(a+12)%18==0?SEA_LANTERN:c.stripe);
                q.put(a,5,z,GOLD);
                q.put(a,6,z,LIT);
                if((a+21)%18!=0)continue;
                q.rib(a,5,z,a,7,41*r,c.deep);
                q.put(a,7,42*r,GOLD);
                q.lamp(a,6,42*r,2,k==3);
            }
        }
        // A single shared sounding post at the angle of the two banks.
        // No room for a second book here. The palm of the reader's
        // hand fits over the pearl.
        for(int x=38;x<=42;x++)for(int z=38;z<=42;z++){
            int d=abs(x-39)+abs(z-39);
            p.put(x,0,z,d==1?GOLD:d<=3?c.deep:c.stripe);
        }
        for(int j=27;j<39;j++){
            p.put(j,2,38,AIR);
            p.put(38,2,j,AIR);
            p.put(j,3,38,AIR);
            p.put(38,3,j,AIR);
            p.put(j,1,38,j%3==1?GOLD:c.deep);
            p.put(38,1,j,j%3==1?GOLD:c.deep);
        }
        p.put(39,1,39,SEA_LANTERN);
    }
    private static void braid(Stonework p,int u0,int u1,int mid,int r,Bunting c){
        for(int i=u0;i<=u1;i++)for(int a=-r;a<=r;a++){
            int b=abs(floorMod(i+5,10)-5);
            int edge=abs(a);
            int q=edge+b;
            Block tile=edge==r?(b==0?GOLD:b==1?c.trim:c.deep):
                q==0?LIT:q==1?GOLD:q==2?c.stripe:b%5==0?c.trim:edge==r-1?c.deep:PALE;
            p.put(i,0,mid+a,tile);
        }
    }
    private static void gate(Stonework p,int u,int v,Bunting c,int k,boolean low){
        int r=low?6:4;
        for(int s:SIDES){
            int x=u+r*s;
            p.post(x,1,v,8,TIMBER);
            for(int j=1;j<=3;j++)p.put(x,j,v,j==3?GOLD:c.deep);
            p.put(x,6,v,c.trim);
            p.rib(x,5,v,x-3*s,8,v,c.trim);
            p.post(x,9,v,10,c.deep);
            p.put(x,11,v,GOLD);
            p.put(x,12,v,LIT);
            p.lamp(x-s,5,v,1,k==3);
        }
        for(int i=-r-1;i<=r+1;i++){
            int j=abs(i);
            int y=9+max(0,3-j);
            p.put(u+i,8,v,j%2==0?GOLD:c.trim);
            p.put(u+i,9,v,c.deep);
            if(j<=r){
                p.post(u+i,9,v,y,c.stripe);
                p.put(u+i,y+1,v,c.deep);
                p.put(u+i,y+2,v,j==0?LIT:GOLD);
            }
            if(j==r)continue;
            int b=6+abs(i)%2;
            p.post(u+i,b,v,7,j%2==0?c.glass:c.stripe);
            p.put(u+i,b,v,j%3==0?LIT:c.glass);
        }
        device(p.facade(u,0,v,SOUTH),c,k,0,13,1);
        device(p.facade(u,0,v,NORTH),c,k,0,13,1);
    }
    private static void device(Stonework p,Bunting c,int k,int x,int y,int z){
        Block[] a={c.deep,c.stripe,c.glass,WHITE,GOLD,LIT,c.trim};
        // Weathervane fish, five white pennants, a banked fire
        // and the rain glove with its backwards star.
        switch(k){
            case 0->p.panel(x-3,y,z,a,
                "   4   ","  4664 ","0466314","4046615","04 44  ","  4    ");
            case 1->p.panel(x-3,y,z,a,
                "   4   "," 33433 "," 33433 ","33 4 33","0444440"," 00500 ");
            case 2->p.panel(x-3,y,z,a,
                "    4  ","  442  "," 42 24 ","4225124","4411144","  444  ");
            default->p.panel(x-3,y,z,a,
                "  3 3  "," 33333 "," 33133 ","334543 "," 33433 ","  444  ");
        }
    }
    private static void crossing(Stonework a,Bunting c,int k,int marker){
        // Keep heads and shoulders clear on the cross street. The
        // screens rise from planting beds outside both walking files.
        var q=a.facade(0,0,4,WEST);
        if(marker==6 || marker==40){
            gate(q,0,0,c,k,false);
            return;
        }
        for(int s:SIDES){
            int x=4*s;
            for(int z=-2;z<=2;z++){
                q.put(x,1,z,abs(z)==2?c.deep:c.trim);
                if(abs(z)==1)q.leaf(x,2,z,AZALEA_LEAVES);
                else q.put(x,2,z,z==0?c.stripe:c.bloom);
            }
            q.post(x,2,0,8,c.deep);
            q.put(x,5,0,GOLD);
            q.put(x,7,0,LIT);
            q.rib(x,7,0,2*s,5,0,c.trim);
            q.put(x,9,0,GOLD);
        }
        for(int x=-4;x<=4;x++){
            int y=5+abs(x)*abs(x)/6;
            q.put(x,y,0,GOLD);
            q.put(x,y+1,0,(x&1)==0?c.stripe:WHITE);
            if(x%2==0)q.put(x,y-1,0,x%4==0?c.deep:LIT);
        }
        q.lamp(0,4,0,1,k==3);
    }

    private static void valance(Stonework a,Bunting c,int k,int index){
        for(int x=-6;x<=6;x++){
            int high=7+(6-abs(x))/3;
            a.put(x,high,0,c.deep);
            a.put(x,high-1,0,x%2==0?c.stripe:WHITE);
            a.put(x,high-2,0,x%3==0?GOLD:c.trim);
            if(x%3==0)a.lamp(x,high-3,0,1,k==3);
        }
        for(int s:SIDES){
            a.post(s*6,1,0,8,c.deep);
            a.put(s*6,4,0,LIT);
            a.put(s*6,8,0,GOLD);
            a.ledge(s*6,9,0,QUARTZ_SLAB);
        }
        if(index%2==0)device(a,c,k,0,12,1);
        else for(int j=-2;j<=2;j++){
            a.put(j*2,9,0,c.trim);
            a.post(j*2,10,0,11,GOLD);
            a.put(j*2,12,0,j%2==0?c.glass:c.stripe);
        }
    }
}
