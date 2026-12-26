package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.TempleTiers.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The black smithy below the firebird and the chained palace of the
 * eclipse. The same forge trial sits at their heart. The approach, main
 * masses, courts, towers and silhouettes belong to the individual school. */
final class FurnacePalace extends GreatCourt {
    private static final Block FIRE=SHROOMLIGHT;
    private static final Block RUBY=STAINED_GLASS.red();
    private static final Block COAL=POLISHED_BLACKSTONE;
    private static final Block CLAY=STAINED_GLASS.orange();
    private static final Block LAVA=MAGMA_BLOCK;
    private static final Block BLOOD=REDSTONE_BLOCK;
    private static final Block DARK=NETHER_BRICKS;
    private static final Block IRON=POLISHED_BASALT;
    private final boolean crimson;

    private FurnacePalace(SchoolPlan.Drawing plan,boolean crimson){
        super(plan,new SchoolPlan.Stone(BLACKSTONE,crimson?DARK:POLISHED_DEEPSLATE,CHISELED_POLISHED_BLACKSTONE,
            crimson?STONE_BRICKS:SMOOTH_STONE,STONE_BRICK_STAIRS,crimson?SHROOMLIGHT:GLOW,crimson?SCALE:BRASS));
        this.crimson=crimson;
    }

    static void raise(SchoolPlan.Drawing plan,boolean crimson){
        var forge=new FurnacePalace(plan,crimson);
        if(crimson)forge.moon();
        else forge.ember();
    }

    private void ember(){
        court(32,36,9);
        for(int s:SIDES){
            crag(s*39,3,23,33,13,COAL);
            crag(s*50,-18,14,24,5,POLISHED_DEEPSLATE);
            crag(s*30,-34,16,20,6,IRON);
            plinth(s*41,6,16,24,14,5,NIGHT);
            plinth(s*29,-23,10,15,4,4,COAL);
            // Fire pouring down two inset channels behind black iron.
            channels(s,43,-23,16);
            channels(s,54,-10,11);
            sideHall(s);
        }
        nave();
        for(int s:SIDES){
            furnace(s*36,0,13,63,6);
            furnace(s*53,14,8,44,5);
            furnace(s*46,-18,0,38,4);
            bannerTower(s*22,-27,4,26);
            flare(s*15,-38,-5,7);
            flare(s*23,-45,-6,5);
            for(int k=0;k<3;k++)shroudedTree(s*(30+7*k),-47+k*3,-5+k,s);
            // A terraced pilgrimage walkway serves the elevated smithies.
            ascent(s);
        }
        ForgePhoenix.build(p);
    }

    private void nave(){
        // A high hall with paired buttresses, open through both ends.
        for(int s:SIDES){
            int x=24*s;
            for(int z=-20;z<=25;z++){
                int dz=Math.floorMod(z+20,9);
                p.post(x,1,z,30,dz==0?IRON:NIGHT);
                if(dz>=3 && dz<=6){
                    p.post(x,7,z,20,CLAY);
                    p.post(x+s,7,z,20,dz%2==0?FIRE:IRON);
                    for(int y:new int[]{6,11,18,21})p.put(x,y,z,COAL);
                }
                if(dz==0){
                    p.post(x-s,1,z,30,IRON);
                    p.corbel(x-2*s,23,z,POLISHED_BLACKSTONE_STAIRS,s>0?EAST:WEST);
                    p.post(x-2*s,24,z,29,WOOD);
                    p.post(x-3*s,27,z,29,BRASS);
                    emberLamp(p,x-2*s,21,z,4);
                }
            }
            for(int z:new int[]{-20,25}){
                Stonework face=p.at(0,0,z,z<0?NORTH:SOUTH);
                int a=10*s;
                for(int i=0;i<=14;i++){
                    int u=a+i*s;
                    face.post(u,0,0,29,COAL);
                    face.post(u,0,1,29,NIGHT);
                    if(i%5==0)face.post(u,2,-1,27,IRON);
                    if(i%5==2 || i%5==3){
                        face.post(u,6,0,25,CLAY);
                        face.post(u,6,1,25,FIRE);
                        for(int h=8;h<25;h+=4)face.put(u,h,0,WOOD);
                    }
                }
                pier(face,11*s,0,-2,2,27,WOOD,SCALE,BRASS);
                face.post(11*s,4,-5,24,SCALE);
                face.put(11*s,6,-5,BRASS);
                face.put(11*s,21,-5,BRASS);
                emberLamp(face,10*s,21,-6,4);
            }
        }
        for(int z:new int[]{-20,25}){
            Stonework face=p.at(0,0,z,z<0?NORTH:SOUTH);
            for(int x=-10;x<=10;x++){
                int h=20-(int)Math.round(7*Math.pow(x/10.0,2));
                face.post(x,h,0,30,WOOD);
                face.post(x,h,1,30,NIGHT);
                if(x%3!=0)face.post(x,23,0,28,CLAY);
            }
            arch(face,0,0,-4,10,12,19,6,NIGHT,COAL,BRASS);
            face.across(-13,22,-4,13,WOOD);
            gable(face,0,23,-7,15,9,8,RED,SLATE,BRASS);
            face.panel(-3,27,-8,new Block[]{WOOD,FIRE,SCALE,BRASS},
                "   3   ","   1   ","  212  ","2 131 2"," 21212 ","  212  ","   3   ");
            for(int x:new int[]{-10,10})face.post(x,20,-7,24,WOOD);
        }
        // Top gallery lantern light shines up the chimney. The vertical
        // channel above the forge stays open to the sky through every tier.
        roof(p,0,30,2,30,28,9,SLATE,WOOD,BRASS);
        tier(p,0,33,2,20,17,8,5,7,RED,CLAY,BRASS,SLATE);
        tier(p,0,44,2,14,12,8,5,6,SCALE,CLAY,BRASS,SLATE);
        tier(p,0,55,2,9,8,7,4,5,WOOD,CLAY,BRASS,SLATE);
        gable(p,0,41,-22,12,8,5,RED,SLATE,BRASS);
        for(int s:SIDES){
            if(s<0)for(int z=-16;z<=20;z+=9){
                p.across(-23,29,z,23,WOOD);
                p.across(-23,30,z,23,WOOD);
                for(int x:new int[]{-15,15})emberLamp(p,x,28,z,3);
            }
            for(int z:new int[]{-12,14}){
                pier(p,18*s,0,z,2,29,NIGHT,IRON,BRASS);
                p.across(18*s-3,25,z,18*s+3,WOOD);
                p.along(18*s,25,z-3,z+3,WOOD);
                for(int k:SIDES)emberLamp(p,18*s+3*k,24,z,4);
            }
        }
        for(int z=-17;z<=20;z+=5)for(int x:new int[]{-13,13}){
            p.put(x,0,z,SHROOMLIGHT);
            p.put(x,1,z,IRON_BARS);
            p.put(x,2,z,BRASS);
            p.put(x,3,z,LANTERN);
        }
        for(int x=4;x<=6;x++)for(int z=0;z<=2;z++)
            p.post(x,23,z,46,x==5 && z==1?AIR:POLISHED_BASALT);
        p.post(5,47,1,75,AIR);
    }

    private static void emberLamp(Stonework p,int x,int y,int z,int len){
        p.post(x,y-len+1,z,y,IRON_CHAIN);
        p.put(x,y-len,z,BRASS);
        p.post(x,y-len-2,z,y-len-1,FIRE);
        p.put(x,y-len-3,z,SCALE);
        p.lamp(x,y-len-4,z,0,false);
    }

    private void sideHall(int side){
        int x=side*41;
        p.box(x-10,15,-15,x+10,15,21,NIGHT);
        tier(p,x,15,3,10,18,9,4,6,WOOD,CLAY,BRASS,SLATE);
        tier(p,x,26,3,7,13,7,3,5,SCALE,RUBY,BRASS,SLATE);
        gable(p,x,24,-21,8,10,5,RED,SLATE,BRASS);
        p.box(x-2,16,-17,x+2,20,-14,AIR);
        for(int s:SIDES){
            int u=x+7*s;
            p.post(u,16,-17,22,WOOD);
            emberLamp(p,u,22,-18,1);
        }
        for(int z=4;z<=20;z+=4){
            p.put(side*49,16,z,BLAST_FURNACE);
            p.put(side*47,16,z,SMITHING_TABLE);
            p.put(side*45,16,z,ANVIL);
            p.put(side*49,17,z,IRON_BARS);
            p.post(side*49,18,z,21,BRASS);
            p.lamp(side*49,20,z-1,1,false);
            p.put(side*49,21,z-1,COAL);
        }
    }

    private void channels(int side,int x,int z,int height){
        for(int i=-3;i<=3;i++){
            int u=side*(x+i);
            int top=height-2*Math.abs(i);
            land.floor(u,-8,z,COAL);
            p.post(u,-7,z,top,Math.abs(i)<2?FIRE:IRON);
            p.post(u,-7,z-1,top,Math.abs(i)<2?CLAY:COAL);
            for(int h=0;h<=top;h+=5)p.put(u,h,z-2,NIGHT);
            if(Math.abs(i)<=1){
                p.put(u,-7,z-2,FIRE);
                p.put(u,-7,z-3,LAVA);
            }
        }
    }

    private void furnace(int x,int z,int y,int top,int r){
        for(int j=y;j<=top;j++){
            int radius=r+(j<top-9?(top-j)/19:0)+(j>top-4?1:0);
            for(int a=-radius;a<=radius;a++)for(int b=-radius;b<=radius;b++){
                int d=Math.abs(a)+Math.abs(b);
                if(d>2*radius-2 || Math.max(Math.abs(a),Math.abs(b))<radius-1 && d<2*radius-3)continue;
                boolean slit=Math.abs(a)<=1 || Math.abs(b)<=1;
                int v=j-y;
                Block face=j==top || v%11==0?BRASS:v%11==1?COAL:slit?FIRE:d%2==0?NIGHT:IRON;
                if(slit && v%11>1 && Math.max(Math.abs(a),Math.abs(b))==radius)
                    face=(j%4==0 && a+b!=0)?LAVA:CLAY;
                p.put(x+a,j,z+b,face);
            }
        }
        for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++){
            if(Math.abs(a)+Math.abs(b)>3)continue;
            p.post(x+a,top-5,z+b,top,Math.abs(a)+Math.abs(b)<2?FIRE:LAVA);
        }
        p.put(x,top+1,z,CAMPFIRE);
        for(int side:SIDES){
            p.put(x+side,top+1,z,FIRE);
            p.put(x+2*side,top+1,z,LAVA);
            p.post(x+side,top+2,z,top+3,FIRE);
            p.put(x+side,top+4,z,STAINED_GLASS.yellow());
        }
    }

    private void bannerTower(int x,int z,int y,int high){
        plinth(x,z,6,7,y,3,COAL);
        pier(p,x,y,z,5,high-6,NIGHT,IRON,BRASS);
        p.frame(x-5,high-9,z-5,x+5,z+5,COAL);
        tier(p,x,high-6,z,4,4,7,3,4,WOOD,crimson?RUBY:CLAY,BRASS,SLATE);
        pennant(p,x,high-7,z-6,high-y-9,SCALE,AMBER);
        for(int s:SIDES){
            int u=x+4*s;
            p.post(u,y+1,z-5,high-6,COAL);
            p.put(u,high-10,z-6,BRASS);
            p.lamp(u,high-11,z-6,2,false);
        }
    }

    private void ascent(int side){
        // Return at the retaining wall, then head back into the forge.
        Stonework q=p.at(side*13,0,-38,side==1?EAST:WEST);
        for(int i=0;i<=28;i++){
            int h=-6+(i*3+2)/4;
            int prev=i==0?-6:-6+((i-1)*3+2)/4;
            for(int j=-3;j<=3;j++){
                int x=side*(13+i),z=-38-side*j;
                land.floor(x,h,z,COAL);
                q.post(j,h+1,i,h+5,AIR);
                if(Math.abs(j)==3){
                    q.put(j,h+1,i,stone.wall());
                    q.put(j,h+2,i,stone.edge());
                    if(i%5==1)q.put(j,h+3,i,LANTERN);
                }else if(h>prev)q.stair(j,h,i,STONE_BRICK_STAIRS,NORTH);
                else q.put(j,h,i,STONE_BRICKS);
            }
        }
        int x=side*41;
        for(int z=-38;z<=-15;z++)for(int a=-3;a<=3;a++){
            land.floor(x+a,15,z,STONE_BRICKS);
            p.post(x+a,16,z,21,AIR);
            if(Math.abs(a)==3){
                p.put(x+a,16,z,COAL);
                if(z%4==0)p.put(x+a,17,z,LANTERN);
                else p.put(x+a,17,z,POLISHED_BLACKSTONE_BRICK_WALL);
            }
        }
        for(int u=9;u<=13;u++)for(int z=-40;z<=-36;z++)land.floor(u*side,-6,z,STONE_BRICKS);
        for(int z=-40;z<=-37;z++)p.put(side*8,-6,z,STONE_BRICKS);
        p.box(6*side-1,-5,-37,6*side+1,-3,-37,AIR);
    }

    private void flare(int x,int z,int floor,int high){
        plinth(x,z,4,4,floor,2,COAL);
        pier(p,x,floor,z,2,floor+high,IRON,COAL,BRASS);
        p.frame(x-3,floor+high,z-3,x+3,z+3,COAL);
        p.frame(x-2,floor+high+1,z-2,x+2,z+2,BRASS);
        p.box(x-1,floor+high+1,z-1,x+1,floor+high+1,z+1,FIRE);
        p.put(x,floor+high+2,z,CAMPFIRE);
    }

    private void moon(){
        court(29,42,8);
        plinth(36,14,24,39,2,10,COAL);
        plinth(-38,23,17,29,3,5,NIGHT);
        crag(-49,8,15,38,15,COAL);
        crag(47,2,17,38,9,COAL);
        crag(32,33,25,26,13,NIGHT);
        // The east tower is much higher. An arched passage under it
        // frames the hanging blade from the outer torii.
        donjon(38,12,17,18,12,7);
        donjon(-36,23,14,14,3,5);
        donjon(50,39,9,11,11,4);
        moonGate();
        for(int side:SIDES){
            bannerTower(side*29,-22,1,42);
            p.post(25*side,1,-6,48,IRON);
            p.post(25*side,1,23,48,IRON);
            p.along(25*side,48,-6,23,BRASS);
            tusk(side);
            outerCourt(side);
            for(int i=0;i<4;i++){
                int z=-36+i*12;
                shroudedTree(side*(20+i%2*4),z,i==0?-4:1,side);
            }
            for(int z:new int[]{5,33})flare(side*17,z,0,8);
            chain(p,side*47,68,5,side*17,50,-20,5,COAL,BRASS);
        }
        // Rear aqueduct and the high cantilever on the west cliff.
        for(int x:new int[]{-46,-17,17,46}){
            pier(p,x,0,43,4,42,NIGHT,IRON,BRASS);
            plinth(x,43,5,6,0,2,COAL);
        }
        for(int x:new int[]{-32,0,32}){
            int half=x==0?17:14;
            arch(p,x,0,39,half,23,37,5,NIGHT,IRON,BRASS);
        }
        p.box(-47,41,38,47,42,45,NIGHT);
        p.frame(-47,43,38,47,45,POLISHED_BLACKSTONE_WALL);
        SuspendedBlade.eclipse(p);
        for(int s:SIDES){
            chain(p,s*13,91,10,s*27,53,-3,5,COAL,BRASS);
            chain(p,s*9,88,8,s*14,60,-20,4,NIGHT,SCALE);
        }
        chain(p,2,95,9,0,78,-20,2,IRON,BRASS);
        SuspendedBlade.sword(p,0,57,-22,42,false);
    }

    private void donjon(int x,int z,int rx,int rz,int y,int stories){
        // Built-up platform, sheltered lower arcade and a staggered stair
        // of diminishing inhabited galleries. The crown ends in tall horns.
        plinth(x,z,rx+2,rz+1,Math.min(3,y),4,COAL);
        for(int s:SIDES){
            p.box(x+s*rx-1,0,z-rz,x+s*rx+1,y+8,z+rz,NIGHT);
            p.post(x+s*rx,1,z-rz-1,y+9,IRON);
            pier(p,x+s*(rx-2),0,z+rz-2,2,y+8,NIGHT,COAL,BRASS);
        }
        p.across(x-rx,y,z-rz,x+rx,IRON);
        p.box(x-rx,y,z-rz,x+rx,y,z+rz,COAL);
        for(int i=0;i<stories;i++){
            int a=Math.max(4,rx-i*2),b=Math.max(4,rz-i*2);
            int h=y+i*11;
            tier(p,x,h,z,a,b,9,4,6,i%2==0?NIGHT:DARK,RUBY,i%2==0?SCALE:COAL,SLATE);
            if(i%2==1)gable(p,x,h+9,z-b-5,Math.min(a,10),6,5,SCALE,SLATE,BRASS);
            if(i==stories-1)for(int s:SIDES)
                spike(p,x+s*(a+2),h+12,z-b-2,s*3,9,0,1,COAL,DARK,BRASS);
        }
        if(rx>=12){
            for(int s:SIDES)pennant(p,x+s*(rx-4),y+28,z-rz-4,25,SCALE,AMBER);
            p.box(x-2,y+1,z-rz-2,x+2,y+6,z-rz+2,AIR);
            int base=x<0?3:2;
            for(int k=0;k<y-base;k++){
                int at=z-rz-1-k;
                land.tile(x-2,y-k,at,x+2,at,COAL);
                for(int i=-2;i<=2;i++)p.stair(x+i,y-k,at,STONE_BRICK_STAIRS,NORTH);
                p.box(x-2,y+1-k,at,x+2,y+5-k,at,AIR);
            }
        }
    }

    private void moonGate(){
        for(int s:SIDES){
            pier(p,s*18,0,-15,5,42,NIGHT,IRON,SCALE);
            p.frame(s*18-5,20,-20,s*18+5,-10,BRASS);
            p.frame(s*18-5,26,-20,s*18+5,-10,BRASS);
            pennant(p,s*18,37,-21,29,SCALE,AMBER);
            tier(p,s*18,39,-15,6,6,8,4,5,COAL,RUBY,SCALE,SLATE);
            spike(p,s*18,49,-15,s*1,14,1,3,NIGHT,SCALE,BRASS);
            for(int z=-10;z<30;z+=10){
                pier(p,s*19,0,z,2,32,NIGHT,IRON,BRASS);
                p.box(s*19-1,31,z,s*19+1,32,z+9,DARK);
            }
        }
        arch(p,0,0,-18,14,24,36,9,NIGHT,IRON,SCALE);
        for(int x=-14;x<=14;x++){
            p.post(x,36-(int)(12*Math.pow(x/14.0,2)),-14,41,DARK);
            if(x%4==0)p.post(x,39,-15,41,BLOOD);
        }
        roof(p,0,42,-14,18,7,6,SLATE,COAL,SCALE);
        gable(p,0,43,-21,12,6,7,DARK,SLATE,BRASS);
    }

    private void tusk(int side){
        int base=side*17;
        plinth(base,-28,7,7,0,4,COAL);
        for(int i=0;i<=42;i++){
            double u=i/42.0;
            int r=(int)Math.round(6*(1-u*u));
            int x=base-(int)Math.round(8*side*u*u);
            int z=-28+(int)Math.round(4*u*u);
            for(int j=-r;j<=r;j++)for(int k=-r;k<=r;k++){
                if(j*j+k*k>r*r+1)continue;
                boolean band=i%15==4 || i%15==5 || i==20;
                Block b=band?(i%15==4?BRASS:DARK):j%3==0?TUSK:CALCITE;
                p.put(x+j,i,z+k,b);
            }
        }
    }

    private void outerCourt(int side){
        // The torii line the road instead of screening the suspended sword.
        int x=side*18;
        plinth(x,-49,9,14,-7,3,COAL);
        for(int k=0;k<3;k++){
            int z=-57+8*k;
            int h=5+k*2;
            for(int s:SIDES){
                int u=x+5*s;
                p.box(u-1,-6,z,u+1,h,z+1,RED);
                p.box(u-1,-6,z,u+1,-4,z+1,COAL);
                p.post(u,-3,z-1,h-3,SCALE);
                p.put(u,h-2,z-1,BRASS);
                p.put(u,h-4,z-1,FIRE);
                p.put(u,-3,z-1,CHISELED_POLISHED_BLACKSTONE);
                p.put(u,-2,z-1,BRASS);
                p.lamp(x+s*3,h-4,z,1,false);
            }
            for(int i=-8;i<=8;i++){
                int top=h+Math.max(0,Math.abs(i)-6);
                p.post(x+i,top-1,z,top,RED);
                p.along(x+i,top+1,z-1,z+1,COAL);
                p.stair(x+i,top+2,z-1,TILE,NORTH);
                p.stair(x+i,top+2,z+1,TILE,SOUTH);
                if(Math.abs(i)==8)p.put(x+i,top+2,z,BRASS);
            }
            p.across(x-6,h-3,z,x+6,RED);
            p.post(x,h-2,z,h,BRASS);
            p.put(x,h-1,z-1,GLOW);
        }
        for(int k=0;k<4;k++)shroudedTree(side*(31+k*5),-42+k*6,-5+k,side);
    }

    private void shroudedTree(int x,int z,int y,int s){
        plinth(x,z,4,4,y,1,COAL);
        p.rib(x,y+1,z,x+2*s,y+9,z,WOOD);
        for(int i=0;i<3;i++){
            int cx=x+(i-1)*s*3,cz=z+(i==1?3:0);
            int h=y+8+i*2;
            p.rib(x+s,y+6,z,cx,h,cz,WOOD);
            for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++){
                int n=grain(cx+dx,h,cz+dz);
                int d=dx*dx+dz*dz;
                if(d>14+n%6)continue;
                p.post(cx+dx,h-d/8,cz+dz,h+1-d/14,n<49?NETHER_WART_BLOCK:SCALE);
                if(n<11 && d<14)p.put(cx+dx,h-2,cz+dz,SHROOMLIGHT);
            }
        }
    }
}
