package dev.wildercord.world.sites.highland;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The high road, from a horned lodge to the great glass meridian. */
final class Windscar {
    private Windscar(){}

    private static final Block SLATE=DEEPSLATE_TILES;
    private static final Block EDGE=CHISELED_DEEPSLATE;
    private static final Block NIGHT=POLISHED_DEEPSLATE;
    private static final Block SUN=WOOL.yellow();
    private static final Block LIGHT=OCHRE_FROGLIGHT;
    private static final Block BRASS=HONEYCOMB_BLOCK;
    private static final Block COPPER=CUT_COPPER.waxed().unaffected();
    private static final Block BLUE=WOOL.cyan();
    private static final Block INK=DYED_TERRACOTTA.blue();
    private static final Block GLASS_BLUE=STAINED_GLASS.lightBlue();
    private static final Block ICE=SEA_LANTERN;
    private static final Block SNOWY=POLISHED_DIORITE;
    private static final Block PINE=STRIPPED_SPRUCE_LOG;

    static void aerie(Stonework p){
        // The cut in the west overhang leaves all six reeds in daylight.
        for(int k=0;k<=5;k++){
            int h=7+2*k,r=5-k;
            for(int z=3;z<=17;z++){
                for(int d:new int[]{-1,1}){
                    boolean end=z==3 || z==17;
                    int x=10+d*r;
                    Block layer=end?BEAM:z==5 || z==15?DARK_PRISMARINE:VERDIGRIS;
                    p.post(x,h-1,z,h,layer);
                    if(k==0)p.put(x,h-1,z,PINE);
                    if(k!=5)p.stair(x,h+1,z,end?SPRUCE_STAIRS:VERDANT.step(),d<0?EAST:WEST);
                    if(k>0 && z%4==0 && (k+z/4)%2==0)p.put(x+d,h,z,SNOW);
                }
                if(z==4 || z==16){
                    if(r>0)p.box(11-r,h-1,z,9+r,h,z,SPRUCE_PLANKS);
                    p.post(10,h-1,z,h,PINE);
                }
            }
        }
        for(int x=6;x<=14;x++){
            for(int z:new int[]{4,16})p.put(x,6,z,BEAM);
        }
        for(int z:new int[]{4,16}){
            p.post(10,13,z,15,STAINED_GLASS.orange());
            p.post(10,13,z==16?15:5,15,LIGHT);
            p.put(10,12,z,RUSSET);
        }
        for(int s:new int[]{-1,1}){
            int x=10+3*s;
            p.post(x,3,15,8,BEAM);
            p.post(x,5,16,8,BLUE);
            p.put(x,7,16,BRASS);
            p.put(x,8,16,RUSSET);
            p.put(x,4,16,STONE_BRICK_WALL);
            p.put(x,5,17,LIGHT);
            p.put(x,6,17,CUT_COPPER_SLAB.waxed().oxidized());
            p.put(x,7,17,BRASS);
            p.along(x,8,14,17,PINE);
        }
        p.across(7,6,17,13,BEAM);
        p.lamp(9,5,17,0,false);
        ram(p);
        // The wind lifts three ochre ribbons away from the high peaks.
        p.along(10,18,3,17,DARK_PRISMARINE);
        p.along(10,19,4,16,VERDANT.crown());
        streamer(p,10,18,17,23,10);
        streamer(p,10,18,3,21,6);
        p.box(10,13,4,12,19,6,STONE_BRICKS);
        p.frame(10,17,4,12,6,ANDESITE);
        p.frame(10,20,4,12,6,STONE_BRICK_WALL);
        p.put(11,20,5,CAMPFIRE);

        // A sheltered loggia over the east woodpile. Keep the beacon
        // shutter, post, stores, water butt and both paths accessible.
        saddle(p,16,7,9,15,3,VERDANT,TAR,SPRUCE_PLANKS);
        for(int z:new int[]{10,14}){
            p.post(18,3,z,7,PINE);
            p.put(18,4,z,COBBLESTONE);
            p.across(13,7,z,18,BEAM);
            p.put(18,7,z,BRASS);
            p.lamp(17,6,z,1,false);
        }
        p.along(18,6,9,15,BEAM);
        p.post(16,8,14,9,STAINED_GLASS.yellow());
        p.put(16,8,13,LIGHT);
        streamer(p,16,10,14,13,4);
        // Lit rear gable above the stone gateway. A cloth valance
        // across the hearth softens the high gap under the eaves.
        p.across(7,9,4,13,BEAM);
        p.across(8,12,4,12,BEAM);
        for(int x:new int[]{8,9,11,12}){
            p.post(x,10,4,11,STAINED_GLASS.yellow());
            p.post(x,10,5,11,LIGHT);
        }
        p.put(10,11,3,BRASS);
        for(int x:new int[]{8,10})p.put(x,5,8,BEAM);
        p.across(8,6,8,12,PINE);
        p.put(9,5,8,BLUE);
        p.put(11,5,8,BRASS);
        p.put(12,5,8,BLUE);
        p.lamp(9,5,12,0,false);
        p.put(9,6,12,BEAM);
        p.put(8,3,12,CARPET.cyan());
        p.put(8,3,11,CARPET.cyan());
        p.put(8,3,10,CARPET.cyan());
        // Stone markers, stepped towards the entrance.
        for(int i=0;i<=2;i++){
            int x=2+i*2,z=14+i*2;
            int h=6-i;
            p.pile(x,1,z,ANDESITE);
            p.put(x,2,z,STONE_BRICKS);
            p.post(x,3,z,h,COBBLESTONE);
            p.put(x,h,z,CHISELED_STONE_BRICKS);
            p.put(x,h+1,z,COBBLESTONE_WALL);
            p.put(x,h+2,z,STONE_BRICK_SLAB);
        }
    }

    private static void ram(Stonework p){
        p.box(9,9,17,11,11,18,CALCITE);
        p.post(10,8,19,10,BONE_BLOCK);
        p.put(10,11,19,MILK);
        p.put(10,8,20,CHISELED_POLISHED_BLACKSTONE);
        for(int d:new int[]{-1,1}){
            p.put(10+d,10,19,SOUL_SOIL);
            p.put(10+d,9,19,QUARTZ_SLAB);
            p.rib(10+d,11,18,10+2*d,13,18,BONE_BLOCK);
            p.rib(10+2*d,13,18,10+4*d,12,18,MILK);
            p.rib(10+4*d,12,18,10+4*d,10,19,POLISHED_DIORITE);
            p.put(10+3*d,10,19,BONE_BLOCK);
            p.put(10+3*d,11,19,QUARTZ_SLAB);
        }
    }

    private static void streamer(Stonework p,int x,int y,int z,int top,int length){
        p.post(x,y,z,top,PINE);
        p.put(x,top+1,z,BRASS);
        p.put(x,top+2,z,LIGHTNING_ROD.waxed().exposed());
        for(int d=1;d<=length;d++){
            int w=z+(d/3)%2,h=top-(int)Math.rint(1.5*Math.sin(d*.46));
            p.put(x+d,h,w,SUN);
            if(d%3==0)p.put(x+d,h,2*z+1-w,SUN);
            if(d<length-1)p.put(x+d,h-1,w,d<3?OCHRE:SUN);
            if(d<length-4)p.put(x+d,h-2,w,WOOL.orange());
        }
    }

    static void meridian(Stonework p){
        // The eight-point wind rose and the twenty-four divisions of
        // the survey. Everything below the fight is a full block.
        for(int u=-14;u<=14;u++)for(int v=-14;v<=14;v++){
            double r=Math.hypot(u,v);
            if(r<=3 || r>14.4)continue;
            int dx=Math.abs(u),dz=Math.abs(v),d=Math.min(dx,dz);
            boolean point=dx==dz && r<9 || d==0 || d==1 && r<=7;
            int tick=(int)Math.rint(12*Math.atan2(u,v)/Math.PI);
            double angle=Math.abs(12*Math.atan2(u,v)/Math.PI-tick);
            Block b=r>=14?NIGHT:r>=13?SNOWY:r>12?BLUE:r>11.4?BRASS:
                point?r>9?SNOWY:BRASS:r>10 && angle<.19?ICE:
                r>7.9 && r<8.75?VERDIGRIS:d==2?BLUE:INK;
            p.put(17+u,2,17+v,b);
        }
        for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
            needle(p,17+11*i,17+11*j,j<0?23:16);
        }
        for(var d:new net.minecraft.core.Direction[]{NORTH,EAST,WEST}){
            var q=p.at(17,0,17,d);
            for(int s:new int[]{-1,1}){
                int x=s*5;
                q.post(x,3,14,8,EDGE);
                q.put(x,7,14,BRASS);
                q.put(x,8,14,SLATE);
                q.put(x,9,14,ICE);
                q.put(x,10,14,DEEPSLATE_TILE_SLAB);
                q.post(s*3,3,14,6,SNOWY);
                q.put(s*3,4,14,NIGHT);
                q.put(s*3,7,14,VERDIGRIS);
                q.put(s*3,8,14,STONE_BRICK_WALL);
                q.corbel(s*2,6,14,POLISHED_DIORITE_STAIRS,s>0?EAST:WEST);
            }
            q.across(-2,6,14,2,AIR);
            q.across(-3,7,14,3,SNOWY);
            q.across(-2,8,14,2,CUT_COPPER_SLAB.waxed().oxidized());
            q.put(0,6,14,ICE);
            q.put(0,7,14,BRASS);
            q.put(0,8,14,LIGHTNING_ROD.waxed().exposed());
            q.put(0,5,14,AIR);
        }

        // Three courses of a tilted outer bezel and one counter-rotated
        // scale inside it. Follow the curve with a prism at each quarter.
        for(int k=0;k<3;k++){
            int lastX=0,lastY=0,lastZ=0;
            for(int n=0;n<=128;n++){
                double a=n*Math.PI/64,r=k==0?15.7:k==1?14:11.6;
                int x=17+(int)Math.rint(Math.cos(a)*r*.86);
                int z=17+(int)Math.rint(Math.sin(a)*r*.96);
                int h=19+(int)Math.rint(Math.cos(a)*r*.53+(k==2?-4.2:2.15)*Math.sin(a));
                if(n>0){
                    Block rim=k==0?BRASS:k==1?COPPER:VERDIGRIS;
                    p.rib(lastX,lastY,lastZ,x,h,z,n%8==1?LIGHT:rim);
                    if(k==0){
                        p.rib(lastX,lastY-1,lastZ,x,h-1,z,n%8==1?GLASS_BLUE:OCHRE);
                        p.rib(lastX,lastY-2,lastZ,x,h-2,z,COPPER);
                    }
                }
                if(n%8==0 && k==1){
                    p.put(x,h-1,z,ICE);
                    p.put(x,h+1,z,BLUE);
                    p.rib(x,h,z,17+(int)Math.rint(Math.cos(a)*13.4),h,17+(int)Math.rint(Math.sin(a)*15),BRASS);
                }
                lastX=x;lastY=h;lastZ=z;
            }
        }
        // Survey sight above the keeper's shelter. The four central
        // tiles and all the way to the sky over the lodestone stay open.
        for(int s:new int[]{-1,1}){
            int x=17+s*5;
            p.post(x,6,3,19,NIGHT);
            p.post(x,10,4,16,SNOWY);
            p.post(x,11,5,14,BLUE);
            p.put(x,13,5,BRASS);
            p.put(x,18,3,ICE);
            p.put(x,19,3,VERDIGRIS);
            p.rib(x,14,3,17,21,3,NIGHT);
            p.rib(x,16,4,17,23,4,SNOWY);
            p.rib(x,18,3,17+7*s,22,3,VERDIGRIS);
        }
        star(p);
    }

    private static void star(Stonework p){
        int y=28;
        for(int u=-8;u<=8;u++)for(int h=-8;h<=8;h++){
            double r=Math.hypot(u,h);
            int a=Math.abs(u),b=Math.abs(h);
            if(r>6.3 && r<=7.4)p.put(17+u,y+h,3,GLASS_BLUE);
            else if(r<=6.3 && (a<=1 || b<=1))p.put(17+u,y+h,3,ICE);
            if(a==b && r<8)p.put(17+u,y+h,4,GLASS_BLUE);
            if(Math.min(a,b)==0 || a+b<5){
                p.put(17+u,y+h,4,a+b<3?LIGHT:ICE);
                p.put(17+u,y+h,5,a+b<2?BRASS:a+b>5?GLASS_BLUE:COPPER);
            }
        }
        p.post(17,20,3,24,SNOWY);
        p.put(17,37,4,BRASS);
        p.put(17,38,4,LIGHTNING_ROD.waxed().unaffected());
        for(int s:new int[]{-1,1}){
            p.put(17+9*s,y,4,ICE);
            p.put(17+7*s,y,5,BRASS);
            p.put(17+2*s,y+2,5,BRASS);
            p.put(17+2*s,y-2,5,BRASS);
        }
    }

    private static void needle(Stonework p,int x,int z,int h){
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++)if(Math.abs(i)+Math.abs(j)<=3){
            p.pile(x+i,1,z+j,STONE_BRICKS);
        }
        for(int y=2;y<=h;y++){
            int r=y<=6 || y==h-4 || y==h?2:1;
            Block b=y==h || y==6 || y==2 || y==h-4?SNOWY:y==3?SLATE:y<h-4?NIGHT:SLATE;
            octagon(p,x,y,z,r,b,y>=h-3?LIGHT:ANDESITE);
            for(int s:new int[]{-1,1}){
                if(y>=7 && y<=h-5){
                    p.put(x+s,y,z+s,SNOWY);
                    p.put(x-s,y,z+s,SNOWY);
                    p.put(x,y,z+2*s,y==9?BRASS:BLUE);
                    p.put(x+2*s,y,z,y==9?BRASS:BLUE);
                }
                if(y>=h-3 && y<h){
                    p.put(x+s,y,z,STAINED_GLASS.yellow());
                    p.put(x,y,z+s,STAINED_GLASS.yellow());
                }
            }
        }
        octagon(p,x,h+1,z,1,VERDIGRIS,NIGHT);
        p.put(x,h+2,z,NIGHT);
        p.put(x,h+3,z,BRASS);
        p.put(x,h+4,z,LIGHTNING_ROD.waxed().unaffected());
    }
}
