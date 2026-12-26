package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The brass clock on the mesa and the weather engine on the peak. */
final class Escapement {
    private Escapement(){}

    private static final Block FACE=OCHRE_FROGLIGHT;
    private static final Block GILT=HONEYCOMB_BLOCK;
    private static final Block BRONZE=CUT_COPPER.waxed().unaffected();
    private static final Block GEAR=WOOL.yellow();
    private static final Block SLATE=DEEPSLATE_TILES;
    private static final Block FLINT=CHISELED_DEEPSLATE;
    private static final Block BLACK=POLISHED_BLACKSTONE;
    private static final Block INK=CONCRETE.blue();
    private static final Block WICK=SEA_LANTERN;
    private static final Block AURORA=STAINED_GLASS.lightBlue();
    private static final Block BOTTLE=DARK_PRISMARINE;

    static void crypt(Stonework p){
        // Live belfry inside. Both clock hands stand off the front of
        // the dial. No elements in the line of the countdown trap.
        for(int x=4;x<=20;x++){
            int h=29-(x-12)*(x-12)/10;
            int low=Math.abs(x-13)<=3?14:9;
            for(int z=6;z<=13;z++){
                if(x>=10 && x<=16 && z<=12)continue;
                if(x<10 || x>16)p.pile(x,8,z,DEEPSLATE_BRICKS);
                p.post(x,low,z,h,x%4==0?POLISHED_DEEPSLATE:SLATE);
                p.put(x,h,z,BRONZE);
                if(z==13){
                    if(x%3==0)p.post(x,12,z,h-2,BLACK);
                    if(x%3==1)p.post(x,16,z,h-4,STAINED_GLASS.orange());
                    p.put(x,13,z,BRONZE);
                    p.put(x,14,z,FLINT);
                }
            }
            if(x>=10 && x<=16){
                p.box(x,24,6,x,h,12,SLATE);
                p.along(x,h,6,12,BRONZE);
            }
            p.along(x,h+1,5,13,CUT_COPPER_SLAB.waxed().unaffected());
        }
        // A polished copper arch over the head of the stair.
        for(int dx=-5;dx<=5;dx++){
            int h=15-dx*dx/5;
            int x=13+dx;
            p.box(x,h,0,x,h+1,5,SLATE);
            p.post(x,h+1,0,h+2,BRONZE);
            p.put(x,h,0,FLINT);
            if(Math.abs(dx)==5)p.box(x,9,0,x,h,5,BLACK);
            if(Math.abs(dx)==4)p.put(x,h,0,GILT);
        }
        p.put(13,15,0,FACE);
        p.lamp(13,14,2,0,false);
        // The hour ring has twelve glass indices and a second dark edge.
        for(int dx=-8;dx<=8;dx++)for(int dy=-8;dy<=8;dy++){
            double r=Math.hypot(dx,dy);
            if(r>8.4)continue;
            int x=12+dx,y=21+dy;
            p.along(x,y,4,6,r>7?BLACK:FACE);
            Block rim=r>7.5?BRONZE:r>6.6?SLATE:r>5.4?GILT:r>4.6?STAINED_GLASS.orange():STAINED_GLASS.yellow();
            p.put(x,y,3,rim);
            if(r>7.4 && dx%4==0)p.put(x,y,2,RUSSET);
        }
        for(int i=0;i<12;i++){
            double a=i*Math.PI/6;
            int x=12+(int)Math.rint(Math.cos(a)*6),y=21+(int)Math.rint(Math.sin(a)*6);
            p.put(x,y,2,i%3==0?BLACK:POLISHED_DEEPSLATE);
            if(i%3==0)p.put(12+(int)Math.rint(Math.cos(a)*5),21+(int)Math.rint(Math.sin(a)*5),2,FLINT);
        }
        p.rib(12,21,2,9,25,2,BLACK);
        p.rib(12,21,2,15,23,2,SLATE);
        p.put(12,21,1,BRONZE);
        p.put(12,21,0,FACE);
        gear(p,19,16,1,4);
        gear(p,23,22,4,3);
        gear(p,5,15,2,2);

        // The two open loops sit on the same axle as the large dial.
        p.rib(17,26,9,22,31,9,FLINT);
        p.rib(17,27,9,22,32,9,BRONZE);
        p.rib(18,27,10,23,32,10,GILT);
        for(int[] hub:new int[][]{{19,34},{24,30}}){
            int x=hub[0],y=hub[1];
            for(int u=-2;u<=2;u++)for(int v=-2;v<=2;v++){
                if(u*u+v*v<=2 || u*u+v*v>=8)continue;
                p.put(x+u,y+v,9,GILT);
                p.put(x+u,y+v,10,BRONZE);
            }
        }
        p.rib(20,32,9,22,31,9,GILT);
        p.put(21,32,9,BRONZE);

        // Two worn brass conduits connect the tower to the buried works.
        for(int s:new int[]{-1,1}){
            int x=13+s*10;
            for(int z=9;z<=29;z++){
                if(z%5==0 || z==9 || z==29){
                    p.pile(x,8,z,SLATE);
                    p.post(x,9,z,14,POLISHED_DEEPSLATE);
                    p.put(x,12,z,FLINT);
                    p.put(x+s,13,z,FACE);
                }
                p.put(x,15,z,BRONZE);
                p.put(x,16,z,z%5==0?FLINT:CUT_COPPER_SLAB.waxed().exposed());
            }
            p.across(Math.min(x,13+7*s),15,9,Math.max(x,13+7*s),RUSSET);
            p.across(Math.min(x,13+6*s),15,29,Math.max(x,13+6*s),RUSSET);
            cupola(p,13+6*s,14,29,TILE,BRONZE,FACE);
            for(int z:new int[]{13,19}){
                p.post(x-s*2,1,z,4,FLINT);
                p.put(x-s*2,3,z,BRONZE);
                p.put(x-s*2,5,z,FACE);
                p.put(x-s*2,6,z,POLISHED_DEEPSLATE_SLAB);
            }
            for(int z=25;z<=31;z++){
                if(s<0)continue; // A variant uses the west side as an extra clock lane.
                p.put(13+s*5,1,z,FLINT);
                p.put(13+s*5,4,z,BRONZE);
                if(z%3==1){
                    p.post(13+s*5,2,z,3,GLASS);
                    p.post(13+s*6,2,z,3,FACE);
                }
            }
        }
        rearDial(p);
        for(int s:new int[]{-1,1}){
            p.post(13+s*4,2,33,6,FLINT);
            p.put(13+s*4,4,33,FACE);
            p.put(13+s*3,4,33,BRONZE);
            p.put(13+s*3,5,33,GILT);
            p.put(13+s*2,6,33,FACE);
            p.put(13+s,5,33,STAINED_GLASS.yellow());
        }
        p.across(10,6,33,16,BRONZE);
        p.put(13,5,33,FACE);
        p.put(13,4,33,STAINED_GLASS.orange());
    }

    // The walking court is a dial in its own right. The tiled hands
    // point back to the suspended counterweight and its winding key.
    private static void rearDial(Stonework p){
        for(int a=-9;a<=9;a++)for(int b=-4;b<=4;b++){
            int x=13+a,z=18+b;
            double r=Math.hypot(a,b);
            Block tile=Math.abs(a)==9?FLINT:r<2?GILT:r<3.5?POLISHED_ANDESITE:
                r<4.5?BRONZE:Math.abs(a)>7?DEEPSLATE_BRICKS:SLATE;
            if((Math.abs(a)==4 && b==0) || (Math.abs(b)==4 && a==0))tile=FACE;
            if((a==b && b>=0 || a==0 && b<=0) && r<4.5)tile=BLACK;
            p.put(x,8,z,tile);
        }
        p.put(13,8,18,FACE);
        for(int z=15;z<=20;z++){
            int x=13+(z-15)/2;
            p.put(x,8,z,BRONZE);
        }
        // The pendulum stands proud of the back wall.
        p.across(7,25,14,17,BRONZE);
        p.across(8,26,14,16,GILT);
        p.put(12,26,15,FACE);
        p.rib(12,25,15,15,16,15,FLINT);
        p.rib(13,25,15,16,16,15,BRONZE);
        for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++){
            int d=a*a+b*b;
            if(d>5)continue;
            p.along(15+a,15+b,15,16,d<4?FACE:BRONZE);
            p.put(15+a,15+b,17,d<4?GILT:BLACK);
        }
        p.put(15,15,17,FACE);
        for(int s:new int[]{-1,1}){
            int x=12+6*s;
            p.post(x,9,14,24,BLACK);
            p.put(x,25,14,FLINT);
            p.post(x,15,15,21,STAINED_GLASS.orange());
            p.put(x,14,15,FACE);
            p.put(x,22,15,FACE);
            p.put(x,23,15,BRONZE);
            int axle=13+9*s;
            for(int z:new int[]{15,20,25}){
                p.post(axle,9,z,12,FLINT);
                if(z==25)p.post(axle,10,z,15,BRONZE);
                p.put(axle,13,z,GILT);
                p.post(axle+s,12,z,14,BRONZE);
                p.put(axle+s,14,z-1,FLINT);
                p.put(axle+s,14,z+1,FLINT);
                p.put(axle+s*2,13,z+1,CUT_COPPER_SLAB.waxed().exposed());
                p.put(axle+s*2,12,z,BLACK);
            }
            int x1=13+6*s;
            for(int z=21;z<=33;z++){
                p.put(x1,12,z,BRONZE);
                p.put(x1,13,z,z%3==0?FLINT:CUT_COPPER_SLAB.waxed().exposed());
                if(z==25 || z==29 || z==33){
                    p.post(x1,10,z,15,BLACK);
                    p.put(x1+s,12,z,FACE);
                    p.put(x1+s,13,z,BRONZE);
                    p.put(x1+s,11,z,DEEPSLATE_TILE_SLAB);
                }
                if(z<23)p.post(x1,9,z,11,DEEPSLATE_BRICKS);
            }
            for(int a=1;a<=6;a++){
                int y=20-a;
                p.along(13+a*s,y,24,33,RUSSET);
                p.post(13+a*s,12,33,y-1,SLATE);
                p.stair(13+a*s,y,34,CUT_COPPER_STAIRS.waxed().unaffected(),s<0?EAST:WEST);
                p.put(13+a*s,13,34,a%3==0?FACE:BLACK);
            }
        }
        p.along(13,20,24,34,BRONZE);
        p.post(13,12,33,19,BLACK);
        for(int y=14;y<=18;y++){
            int w=y==16?2:y==15 || y==17?1:0;
            p.across(13-w,y,34,13+w,FACE);
            p.put(13,y,34,y==16?GILT:FLINT);
        }
        p.box(11,12,23,15,16,23,BLACK);
        for(int x=11;x<=15;x++)p.stair(x,9,21,DEEPSLATE_BRICK_STAIRS,NORTH);
        for(int x=11;x<=15;x++)p.stair(x,10,22,DEEPSLATE_BRICK_STAIRS,NORTH);
        p.box(11,11,23,15,11,24,POLISHED_DEEPSLATE);
        p.box(12,12,23,14,14,24,AIR);
        p.put(13,15,23,FACE);
        p.along(13,12,25,27,BRONZE);
        p.put(13,13,25,FLINT);
        p.put(13,14,25,FACE);
    }

    private static void gear(Stonework p,int x,int y,int z,int r){
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
            double a=Math.hypot(i,j);
            boolean spoke=i==0 || j==0;
            if(a>r+.25)continue;
            if(spoke || Math.abs(a-r+1)<.6)p.put(x+i,y+j,z,spoke?GILT:GEAR);
            if(a>=r-.55 && Math.abs(i+j)%2==0)p.put(x+i,y+j,z,BRONZE);
        }
        p.along(x,y,z+1,6,BLACK);
        p.put(x,y,z,FLINT);
        p.put(x,y,z-1,FACE);
    }

    static void tower(Stonework p){
        // Buttresses sweep into paired forks. They frame the original
        // switchbacks and preserve the upper ward through the outer wall.
        for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL){
            var q=p.at(11,0,11,dir);
            for(int s:new int[]{-1,1}){
                int u=s*6;
                q.pile(u,-1,11,DEEPSLATE_BRICKS);
                q.put(u,0,11,SLATE);
                for(int y=1;y<=27;y++){
                    q.put(u,y,11,y%7==0?BRONZE:y%7==2?FLINT:SLATE);
                    q.put(u+s,y,10,y%7==0?VERDIGRIS:BLACK);
                    if(y%7==4)q.put(u,y,11,GILT);
                    q.put(3*s,y,10,y%7==0?BOTTLE:y%7==1?SLATE:y%7==6?BLACK:STAINED_GLASS.orange());
                    if(y%7==4)q.put(3*s,y,10,FACE);
                    if(y>=15 && y<=22)q.put(u+s,y,11,y==20?GILT:INK);
                }
                for(int y:new int[]{7,14,21}){
                    q.across(Math.min(u,2*s),y,11,Math.max(u,2*s),BOTTLE);
                    q.put(2*s,y-1,11,BRONZE);
                    q.corbel(5*s,y-1,11,DEEPSLATE_TILE_STAIRS,s>0?EAST:WEST);
                    q.put(4*s,y+1,11,POLISHED_DEEPSLATE_SLAB);
                }
                q.post(4*s,18,11,19,INK);
                q.put(4*s,20,11,GILT);
                q.put(5*s,20,11,GILT);
                q.put(4*s,21,11,BRONZE);
                // A star of eight long lightning collectors, braided
                // with yellow glass along the inside of the forks.
                int x=4*s;
                q.rib(x,23,10,x,28,11,BOTTLE);
                q.rib(x,27,8,x,34,10,SLATE);
                for(int y=28;y<=50;y++){
                    int z=10-(y<39?0:(y-39)/3);
                    int k=(y>43?3:4)*s;
                    q.put(k,y,z,VERDIGRIS);
                    if(y<=46)q.put(k-s,y,z,BOTTLE);
                    if(y<=42)q.put(k+s,y,z,SLATE);
                    q.put(k,y,z-1,y%5==0?WICK:BRONZE);
                    if(y%5==0){
                        q.put(k,y,z+1,FLINT);
                        q.put(k-s,y,z+1,WICK);
                    }
                }
                q.rib(3*s,49,7,2*s,53,5,VERDIGRIS);
                q.put(2*s,54,5,WICK);
                q.put(2*s,55,5,LIGHTNING_ROD.waxed().oxidized());
                q.post(9*s,0,9,19,SLATE);
                q.pile(9*s,-1,9,DEEPSLATE_BRICKS);
                q.post(9*s,10,9,12,BRONZE);
                q.put(9*s,16,9,WICK);
                q.put(9*s,19,9,BRONZE);
                q.put(9*s,20,9,DEEPSLATE_TILE_WALL);
                q.put(9*s,21,9,LIGHTNING_ROD.waxed().oxidized());
                for(int y=10;y<17;y++)q.put(8*s,y,9,y%2==0?VERDIGRIS:BOTTLE);
                q.rib(9*s,15,9,6*s,19,10,POLISHED_DEEPSLATE);
            }
            // Angular arcs link pairs of grounded conductor posts.
            q.rib(-4,41,10,-1,39,10,GILT);
            q.rib(-1,39,10,0,42,10,FACE);
            q.rib(0,42,10,4,40,10,GILT);
            q.rib(5,40,10,8,43,8,GILT);
            q.rib(8,43,8,10,40,5,FACE);
        }
        for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++){
            double r=Math.hypot(x,z);
            if(r>=9 && r<10.6){
                p.put(x+11,28,z+11,(x+z)%5==0?GILT:BOTTLE);
                p.put(x+11,29,z+11,r>9.7?VERDANT.crown():BLACKSTONE_SLAB);
            }else if(r<=7.7 && r>=6.8)p.put(x+11,27,z+11,x==0 || z==0?WICK:BRONZE);
        }
        for(int s:new int[]{-1,1}){
            p.post(11+s*3,22,14,25,BLACK);
            p.put(11+s*3,23,14,WICK);
            p.put(11+s*3,24,14,BRONZE);
            p.put(11+s*2,26,14,BRONZE);
            p.put(11+s*2,25,14,WICK);
        }
        p.across(10,26,14,12,BRONZE);
        p.put(11,26,14,FACE);
        // A side ladder from the unsealed gallery opens onto the roof.
        // It never intersects the protected top floor beyond z=14.
        p.post(18,22,11,27,POLISHED_DEEPSLATE);
        p.box(17,22,11,17,27,11,LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING,WEST));
        p.post(17,28,11,30,AIR);
        p.post(16,28,11,30,AIR);
        p.put(16,27,11,FACE);
        p.post(11,29,11,38,BOTTLE);
        for(int h=30;h<=36;h++){
            int r=h<=31?1:h<=34?2:1;
            octagon(p,11,h,11,r,AURORA,WICK);
        }
        for(int a=-4;a<=4;a++){
            int v=(int)Math.round(Math.sqrt(16-a*a));
            for(int s:new int[]{-1,1}){
                p.put(11+a,33+a/2,11+s*v,BRONZE);
                p.put(11+s*v,33+s*v/2,11+a,BRONZE);
            }
        }
        p.post(11,39,11,46,WICK);
        p.put(11,47,11,LIGHTNING_ROD.waxed().unaffected());
        // Crown cap over the back pair of prongs.
        for(int s:new int[]{-1,1}){
            p.put(11+s*2,55,16,BRONZE);
            p.put(11+s*2,56,16,LIGHTNING_ROD.waxed().unaffected());
        }
    }
}
