package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

/** A pot large enough to warm the late shift. Both the brick
 * serving arcade and the tiled room inside the kettle are open. */
final class HearthKettle {
    private HearthKettle(){}
    private static final Block SHINE=CUT_COPPER.waxed().unaffected();

    static void build(Stonework p){
        arcade(p);
        bowl(p);
        handle(p);
        spout(p);
        for(int s:SIDES){
            stair(p.facade(15*s,0,0,s<0?SOUTH:NORTH));
            for(int t:SIDES){
                table(p,14*s,14*t,true);
                basket(p,17*s,12*t,s==t);
                basket(p,12*s,17*t,s!=t);
                table(p,6*s,7*t,false);
            }
        }
        room(p);
        moth(p.facade(0,0,0,SOUTH));
        moth(p.facade(0,0,0,NORTH));
    }

    private static void arcade(Stonework p){
        for(var edge:FACES){
            var a=p.facade(0,0,0,edge);
            for(int s:SIDES)for(int y=1;y<=7;y++){
                int x=4*s;
                a.box(x-1,y,9,x+1,y,11,y==5?BOND:y==1?LOW:BRICKS);
                a.put(x,y,12,y==2?LIT:y==3?GOLD:y==4?BARK:GRANITE);
            }
            for(int j=-1;j<=1;j++){
                int c=j*8;
                for(int x=-3;x<=3;x++){
                    int low=abs(x)==3?4:abs(x)==2?6:7;
                    a.box(x+c,low,9,x+c,7,11,BRICKS);
                    a.put(x+c,low,12,POLISHED_GRANITE);
                }
                a.put(c,7,12,CHISELED_QUARTZ_BLOCK);
                a.lamp(c,6,10,1,false);
            }
            // Mitred corners join adjacent colonnades.
            for(int i=8;i<=10;i++)a.box(i,1,8,i,7,10,i==8?GRANITE:BRICKS);
        }
        for(int x=-16;x<=16;x++)for(int z=-16;z<=16;z++){
            int r=(int)round(hypot(x,z));
            if(r>14)continue;
            if(r>=12)p.put(x,7,z,r==14?POST:BRICKS);
            p.put(x,8,z,r==14?BRASS:r<9 && (x+z)%2==0?CALCITE:SPRUCE_PLANKS);
            if(r==14){
                p.put(x,9,z,OAK_FENCE);
                if(abs(x)==4 || abs(z)==4){
                    p.put(x,9,z,COPPER);
                    p.put(x,10,z,LANTERN);
                }
            }
        }
        // Downstairs counter and banks of cups.
        for(int x=-4;x<=4;x++){
            p.put(x,1,1,x==0?SMOKER:POST);
            p.put(x,1,-2,x==-2?CRAFTING_TABLE:BARREL);
            p.put(x,2,-2,x%3==0?LANTERN:FLOWER_POT);
            if(x%2==1)p.put(x,2,1,CAKE);
        }
        for(int s:SIDES){
            p.post(s*4,2,1,7,OAK);
            p.put(s*4,4,1,LIT);
        }
        p.across(-4,5,1,4,POST);
        p.lamp(0,4,1,1,false);
    }

    private static void stair(Stonework a){
        for(int i=0;i<8;i++){
            int z=8-i;
            for(int x=-1;x<=1;x++){
                a.post(x,1,z,i,BRICKS);
                a.stair(x,i+1,z,BRICK_STAIRS,NORTH);
                a.post(x,i+2,z,11,AIR);
            }
            a.post(-2,1,z,i+1,POLISHED_GRANITE);
            a.put(-2,i+2,z,OAK_FENCE);
        }
        a.box(-1,1,-1,1,7,0,BRICKS);
        a.box(-2,8,-1,1,8,0,SPRUCE_PLANKS);
        a.box(-2,9,-1,1,11,0,AIR);
        a.along(-2,9,-1,0,DARK_OAK_FENCE);
        a.across(-2,9,-2,1,DARK_OAK_FENCE);
        a.put(-2,9,-1,BRASS);
        a.put(-2,10,-1,LANTERN);
    }

    private static void bowl(Stonework p){
        int[] radii={9,10,10,11,11,12,12,12,12,12,12,11,11,10,9,8};
        for(int i=0;i<radii.length;i++){
            int y=i+9,r=radii[i];
            for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
                double h=hypot(x,z);
                if(h>r+.43 || h<=r-1.112)continue;
                int ring=(int)round(atan2(z,x)*24/PI);
                var tile=ring%4==0?SHINE:(ring+y)%13==7?GRANITE:COPPER_ROSE;
                if(y==9 || y==22 || y==24)tile=BRASS;
                if(y==10 && ring%4==0 || y==22 && ring%3==0)tile=GOLD;
                if(y>=12 && y<=17 && abs(ring)%4!=0 && (y<17 || ring%2==0))
                    tile=(y==16 && ring%2==0)?LIT:y==14?FIREGLASS:HONEY;
                p.put(x,y,z,tile);
            }
        }
        for(int s:SIDES){
            var a=p.facade(0,0,0,s<0?WEST:EAST);
            a.box(-1,9,7,1,12,12,AIR);
            for(int t:SIDES){
                a.post(t*2,9,10,12,OAK);
                a.put(t*2,12,11,GOLD);
            }
            a.across(-2,13,11,2,BRASS);
        }
        // Copper ribs around a jade glass crown.
        for(int i=0;i<=6;i++){
            int r=new int[]{8,8,7,6,5,4,2}[i];
            for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
                double h=hypot(x,z);
                if(h>r+.45 || (h<=r-1.35 && i!=6))continue;
                boolean brace=x==0 || z==0 || abs(x)==abs(z);
                p.put(x,25+i,z,i==0?GOLD:brace?BRASS:STAINED_GLASS.lime());
            }
        }
        base(p,0,32,0,2,2,1,COPPER);
        p.post(0,32,0,35,GOLD);
        base(p,0,34,0,1,1,1,LIT);
        p.put(0,36,0,COPPER);
    }

    private static void handle(Stonework p){
        int px=14,py=21;
        for(int j=1;j<=48;j++){
            double a=PI*j/48;
            int x=(int)round(14*cos(a)),y=21+(int)round(19*sin(a));
            for(int k=-1;k<=1;k++){
                p.rib(px,py,k,x,y,k,k==0?GOLD:BRASS);
                p.rib(px,py-1,k,x,y-1,k,k==0?OAK:COPPER);
            }
            if(j%8==0){
                p.box(x-1,y-2,-2,x+1,y+1,2,BRASS);
                for(int t:SIDES){
                    p.put(x,y,2*t,GOLD);
                    p.put(x,y-1,2*t,LIT);
                }
            }
            px=x;py=y;
        }
        for(int s:SIDES){
            p.box(12*s-1,18,-1,12*s+1,21,1,COPPER);
            p.box(14*s-1,20,-1,14*s+1,21,1,BRASS);
            p.put(14*s,20,2,GOLD);
        }
    }

    private static void spout(Stonework p){
        int[] route={11,12,13,14,15,16,16,17,17,18,18,19,19};
        for(int i=0;i<route.length;i++){
            int x=-route[i],y=14+i,r=i<6?2:1;
            base(p,x,y,1,r,r,1,i==0 || i==5 || i==11?BRASS:SHINE);
        }
        base(p,-19,27,1,2,2,1,BRASS);
        base(p,-19,27,1,1,1,1,IRON);
        p.put(-19,27,1,LIT);
    }

    private static void room(Stonework p){
        for(int s:SIDES)for(int t:SIDES){
            var a=p.facade(4*s,8,4*t,t>0?SOUTH:NORTH);
            a.across(-1,1,0,1,POST);
            a.put(1,2,0,FLOWER_POT);
            a.put(-1,2,0,CAKE);
            for(int i=-1;i<=1;i++){
                a.stair(i,1,2,DARK_OAK_STAIRS,SOUTH);
                a.stair(i,1,-2,DARK_OAK_STAIRS,NORTH);
            }
        }
        p.box(-1,9,-1,1,9,1,BARREL);
        p.post(0,10,0,24,IRON_CHAIN);
        for(int s:SIDES){
            p.across(-4,15,0,4,POST);
            p.along(0,15,-4,4,POST);
            p.lamp(4*s,14,0,2,false);
            p.lamp(0,14,4*s,2,false);
            p.rib(4*s,16,0,0,19,0,IRON_CHAIN);
            p.rib(0,16,4*s,0,19,0,IRON_CHAIN);
        }
        p.put(0,14,0,GOLD);
        p.put(0,13,0,LIT);
    }

    private static void moth(Stonework p){
        for(int s:SIDES){
            for(int i=1;i<=6;i++){
                int top=i==6?18:i==5 || i==4?19:17+i/2;
                int bottom=i>4?16:i>2?13:14;
                for(int j=bottom;j<=top;j++){
                    Block b=j==bottom || j==top || i==6?BRASS:i==2 || i==5?FIREGLASS:LIT;
                    p.put(i*s,j,12-i/4,b);
                }
            }
            p.rib(0,19,12,s*2,21,12,GOLD);
        }
        p.post(0,13,13,19,IRON);
        p.put(0,14,13,BRASS);
        p.put(0,17,13,BRASS);
        p.put(0,19,13,GOLD);
    }
}
