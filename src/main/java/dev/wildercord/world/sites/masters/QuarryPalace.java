package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.TempleTiers.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The two quarry schools preserve the fighting pit and lowering gear.
 * At Stone the ancestor holds up a cliff with his elbows. At Iron the
 * auger and its two wheel houses flank a furnace gallery. */
final class QuarryPalace extends GreatCourt {
    private static final Block GREY=POLISHED_ANDESITE;
    private static final Block PALE=POLISHED_DIORITE;
    private static final Block DARK=POLISHED_DEEPSLATE;
    private static final Block POST=POLISHED_BASALT;
    private static final Block GREEN=DARK_PRISMARINE;
    private static final Block WARM=STAINED_GLASS.orange();
    private static final Block COAL=CHISELED_POLISHED_BLACKSTONE;
    private final boolean iron;

    private QuarryPalace(SchoolPlan.Drawing plan,boolean iron){
        super(plan,iron?
            new SchoolPlan.Stone(BLACKSTONE,DEEPSLATE_BRICKS,COAL,SMOOTH_STONE,STONE_BRICK_STAIRS,SHROOMLIGHT,BRASS):
            new SchoolPlan.Stone(ANDESITE,STONE_BRICKS,CHISELED_STONE_BRICKS,GREY,STONE_BRICK_STAIRS,SEA_LANTERN,GREEN));
        this.iron=iron;
    }

    static void raise(SchoolPlan.Drawing plan,boolean iron){
        var hall=new QuarryPalace(plan,iron);
        hall.court(33,40,9);
        if(iron)hall.foundry();
        else hall.sanctuary();
        hall.door();
        for(int s:SIDES)hall.walk(s);
    }

    private void sanctuary(){
        crag(0,39,54,25,42,TUFF_BRICKS);
        for(int s:SIDES){
            crag(s*42,10,22,39,31,TUFF_BRICKS);
            crag(s*29,-28,15,24,10,MOSS_BLOCK);
            crag(s*52,30,12,27,45,ANDESITE);
            plinth(32*s,-18,11,9,12,3,STONE_BRICKS);
            for(int i=0;i<6;i++){
                int x=s*(33+5*i),z=29+(i%2)*7;
                int top=78+grain(i,19,s)%19;
                pier(p,x,12,z,4,top-20,TUFF_BRICKS,POST,STONE);
                spike(p,x,top-20,z,s*(3-i),20,0,4,TUFF,STONE,ANDESITE);
            }
            for(int j=0;j<=2;j++){
                int x=s*(21+14*j),z=-18-3*j;
                int h=j==1?43:j==0?33:24;
                arcade(x,0,z,h,5);
                spike(p,x,h+1,z,0,7,0,2,STONE_BRICKS,PALE,SEA_LANTERN);
            }
            for(int i=0;i<=2;i++){
                int x=s*(12+i*4),h=31+4*i,z=-12+i;
                pier(p,x,0,z,2,h,STONE_BRICKS,GREY,PALE);
                p.post(x,4,z-3,h-5,DARK);
                p.post(x,11,z-3,h-12,STAINED_GLASS.cyan());
                for(int y=6;y<h-4;y+=8)p.put(x,y,z-3,SEA_LANTERN);
            }
            // Stone lantern chapels on the outcrops below the mountain.
            int x=s*26;
            crag(x,-37,12,16,7,STONE_BRICKS);
            p.box(x-6,6,-43,x+6,8,-31,CHISELED_STONE_BRICKS);
            tier(p,x,8,-37,5,5,8,3,5,GREY,WARM,BRASS,SLATE);
            tier(p,x,19,-37,4,4,6,3,4,WOOD,WARM,BRASS,SLATE);
            spike(p,x,28,-37,0,7,0,1,SLATE,BRASS,GLOW);
            cliffFalls(s);
        }
        StoneAncestor.statue(p);
    }

    private void cliffFalls(int s){
        for(int i=0;i<=1;i++){
            int x=s*(40+i*13),z=-30+i*11;
            int h=10+i*22;
            plinth(x,z+3,6,5,-5,1,STONE);
            for(int a=-2;a<=2;a++){
                int v=z+Math.abs(a);
                p.post(x+a,-8,v,h,a==0?STAINED_GLASS.lightBlue():STAINED_GLASS.cyan());
                p.box(x+a,-3,v+1,x+a,h-2,v+5,GREY);
                for(int y=-6;y<h;y+=4)p.put(x+a,y,v+1,SEA_LANTERN);
                p.along(x+a,h,v,v+7,STAINED_GLASS.lightBlue());
            }
            for(int j=0;j<3;j++){
                int a=x+(j-1)*s*5;
                int b=j%2==0?z+2:z+6;
                int y=h+j;
                p.box(a-1,-2,b-1,a+1,y,b+2,TUFF);
                p.post(a,y,b,y+6,SPRUCE_LOG);
                for(int k=0;k<3;k++)for(int d=-3+k;d<=3-k;d++)for(int e=-3+k;e<=3-k;e++){
                    if(Math.abs(d)+Math.abs(e)<5-k)p.leaf(a+d,y+3+k*2,b+e,SPRUCE_LEAVES);
                }
            }
        }
    }

    private void foundry(){
        plinth(0,32,51,22,0,6,DEEPSLATE_BRICKS);
        for(int s:SIDES){
            crag(s*40,5,23,36,7,DARK);
            crag(s*36,-25,17,18,4,POLISHED_BLACKSTONE);
            plinth(s*38,-7,15,17,8,4,COAL);
            arcade(25*s,0,2,86,6);
            arcade(34*s,4,-10,53,5);
            arcade(46*s,0,-17,28,5);
            arcade(18*s,0,-18,34,4);
            for(int u:new int[]{18,34})pennant(p,u*s,u==18?32:51,u==18?-24:-17,u==18?20:27,RED,AMBER);
            for(int i=0;i<3;i++){
                int x=s*(17+15*i);
                chimney(x,29,56+16*i,i!=0 && s==1);
            }
            chimney(54*s,-12,40,true);
            chimney(42*s,-28,21,false);
            p.box(s*24-8,7,23,s*24+8,36,32,SLATE);
            p.box(s*41-10,12,28,s*41+10,72,34,DEEPSLATE_BRICKS);
            p.box(s*42-14,30,24,s*42+14,49,31,DARK);
            for(int h:new int[]{18,31,43}){
                int x=s*39;
                p.box(x-12,h,20,x+12,h+1,33,COAL);
                p.across(x-12,h,19,x+12,BRASS);
                for(int i=-10;i<=10;i+=4){
                    p.post(x+i,h+2,22,h+6,STAINED_GLASS.orange());
                    p.post(x+i,h+2,23,h+6,SHROOMLIGHT);
                }
            }
            // Rows of coal-fed furnaces seen from the side paths.
            for(int i=0;i<4;i++)stove(24*s,-20+i*9,s);
        }
        BoringMill.machinery(p);
    }

    private void chimney(int x,int z,int top,boolean steam){
        pier(p,x,0,z,4,top,DARK,POST,COAL);
        for(int j=top-1;j>0;j-=11){
            p.frame(x-5,j,z-5,x+5,z+5,BRASS);
            p.frame(x-5,j-1,z-5,x+5,z+5,NIGHT);
            for(int s:SIDES){
                p.post(x+s*2,Math.max(0,j-8),z-4,j-2,SHROOMLIGHT);
                p.post(x-4,Math.max(0,j-8),z+s*2,j-2,SHROOMLIGHT);
                p.post(x+4,Math.max(0,j-8),z+s*2,j-2,SHROOMLIGHT);
            }
        }
        p.box(x-3,top,z-3,x+3,top,z+3,MAGMA_BLOCK);
        p.frame(x-4,top+1,z-4,x+4,z+4,BRASS);
        if(steam)BoringMill.steam(p,x,top+1,z,13);
    }

    private void stove(int x,int z,int s){
        var a=p.at(x,0,z,s<0?WEST:EAST);
        a.box(-3,0,0,3,9,4,SLATE);
        a.box(-2,2,-1,2,6,1,SHROOMLIGHT);
        for(int i=-2;i<=2;i++){
            a.post(i,2,-2,6,i%2==0?IRON_BARS:STAINED_GLASS.orange());
            a.put(i,7,-2,BRASS);
        }
        a.box(-3,1,-2,3,1,-1,BRASS);
        a.box(-3,8,-2,3,8,3,COAL);
        a.lamp(0,7,-3,2,false);
    }

    private void arcade(int x,int floor,int z,int h,int r){
        Block rock=stone.wall(),light=iron?SHROOMLIGHT:GLOW,edge=iron?BRASS:PALE;
        plinth(x,z,r+2,r+2,floor,1,rock);
        pier(p,x,floor,z,r,h,rock,iron?POST:GREY,edge);
        for(int y=h;y>floor+6;y-=14){
            p.frame(x-r-1,y,z-r-1,x+r+1,z+r+1,edge);
            p.frame(x-r-1,y-1,z-r-1,x+r+1,z+r+1,stone.edge());
            for(int i=-r;i<=r;i++){
                if(Math.abs(i)==r || Math.abs(i)%3==0){
                    p.post(x+i,Math.max(floor,y-13),z-r-1,y-1,iron?POST:GREY);
                    p.put(x+i,y-2,z-r-2,edge);
                }else{
                    p.post(x+i,y-6,z-r,y-3,light);
                    p.post(x+i,y-6,z-r-1,y-3,iron?WARM:IRON_BARS);
                    p.put(x+i,y-7,z-r-1,edge);
                }
            }
            for(int a:SIDES){
                p.post(x+a*r,y-6,z,y-3,light);
                p.post(x+a*(r+1),y-6,z,y-3,IRON_BARS);
            }
        }
        for(int i=-r;i<=r;i+=3)beacon(p,x+i,h,z-r,edge,light);
    }

    private void door(){
        Block edge=iron?BRASS:PALE,core=iron?DARK:GREY;
        Block light=iron?SHROOMLIGHT:SEA_LANTERN;
        arch(p,0,0,-14,10,13,22,5,stone.wall(),core,edge);
        arch(p,0,0,-16,8,10,18,3,core,stone.edge(),light);
        for(int s:SIDES){
            pier(p,10*s,0,-17,2,17,stone.wall(),core,edge);
            beacon(p,10*s,17,-17,edge,light);
        }
        for(int x=-11;x<=11;x++){
            int top=25+(iron?2:0);
            int y=23-Math.abs(x)*2/3;
            p.box(x,y,-13,x,top,-8,stone.wall());
            p.put(x,top,-14,edge);
            if(x%3==0)p.put(x,top-1,-14,light);
        }
        if(iron){
            BoringMill.wheel(p,0,26,-15,5,6,0);
            p.box(-15,25,-13,15,28,8,DARK);
            p.across(-15,28,-14,15,BRASS);
        }
    }

    private void walk(int s){
        // A climb to the lamp gallery, accessible from the processional stair.
        int h=iron?4:8;
        for(int i=0;i<=11;i++){
            int x=s*(9+i);
            int y=Math.min(i,h);
            for(int z=-24;z<=-21;z++){
                p.post(x,0,z,y,stone.wall());
                if(i>0 && i<=h)p.stair(x,y,z,stone.stair(),s>0?EAST:WEST);
                if(z==-24 && i%4==0)beacon(p,x,y,z,stone.finish(),stone.lamp());
            }
        }
        int z0=iron?-32:-36;
        int x=s*19;
        p.box(x-2,h-1,z0,x+2,h,-21,stone.road());
        for(int i=z0;i< -24;i++){
            p.put(x-s*2,h+1,i,stone.edge());
            if(i%4==0)beacon(p,x-s*2,h+1,i,stone.finish(),stone.lamp());
        }
        if(iron){
            p.box(x-3,h-1,z0-4,x+4,h,-29,DARK);
            p.frame(x-3,h+1,z0-4,x+4,-29,BRASS);
            p.across(x-1,h+1,-29,x+1,AIR);
            beacon(p,x,h,z0-2,BRASS,GLOW);
        }else{
            int u=s*26;
            p.box(u-4,h+1,-41,u+4,h+4,-33,AIR);
            int v=s==1?u-7:u+3;
            p.box(v,h+1,-38,v+4,h+4,-36,AIR);
            p.box(u-3,h+1,-40,u+3,h+1,-39,DARK_OAK_SLAB);
            p.box(u-3,h+1,-35,u+3,h+1,-34,DARK_OAK_SLAB);
            p.put(u,h+1,-37,STONECUTTER);
            p.lamp(u,h+6,-37,1,false);
        }
    }
}
