package dev.wildercord.world.sites.ocean;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The vault mouth below the three tines, opposite the sovereign altar. */
final class Leviathan {
    private Leviathan(){}

    private static final Block SCALE=DARK_PRISMARINE;
    private static final Block SOOT=POLISHED_BLACKSTONE_BRICKS;
    private static final Block LAPIS=CONCRETE.blue();
    private static final Block JADE=VERDIGRIS;
    private static final Block HONEY=HONEYCOMB_BLOCK;

    static void seat(Stonework p){
        Stonework face=p.at(30,0,32,EAST);
        // An anglerfish in high relief above a five-block clear passage
        // to the treasury. The eight original obelisks are placed last.
        for(int a=-10;a<=10;a++){
            int v=Math.abs(a),top=22-v*v/13;
            int bottom=v>=6?4:13-v*v/6;
            int depth=v>=6?1:v>=4?2:3;
            for(int h=bottom;h<=top;h++){
                if(v<6 && h<=12)continue;
                int near=-Math.max(1,(h-9)/3);
                face.along(a,h,near,depth,h==top?JADE:h==bottom?SOOT:v%4==0?PRISMARINE_BRICKS:SCALE);
                if(h==bottom+1 || h==top-1)face.put(a,h,depth,JADE);
                if(Math.floorMod(v+2*h,7)==0)face.put(a,h,depth,LAPIS);
            }
            if(v<=5){
                int head=13-v*v/6;
                face.put(a,head,2,POLISHED_BLACKSTONE);
                face.put(a,head+1,2,VERDIGRIS);
                if(v%2==1 || v==0){
                    int tip=head-(v==5?4:v==3?3:2);
                    face.post(a,tip,2,head-1,BONE_BLOCK);
                    face.corbel(a,tip,2,QUARTZ_STAIRS,WEST);
                }
                if(v>=4)face.post(a,4,1,5,MILK);
            }
        }
        for(int s:new int[]{-1,1}){
            for(int h=4;h<=14;h++){
                int a=h<10?6:6-(h-10)/2;
                face.put(s*a,h,1,JADE);
                face.put(s*(a+1),h,1,PRISMARINE_BRICKS);
                if(h%3==0)face.put(s*(a+1),h,1,SEA_LANTERN);
            }
            for(int u=-3;u<=3;u++)for(int h=-3;h<=3;h++){
                int a=s*(6+u),y=16+h+u/3;
                int rr=u*u+h*h;
                if(rr>10)continue;
                face.put(a,y,2,rr>6?JADE:rr>=4?SOOT:SEA_LANTERN);
                if(rr<=4)face.put(a,y,3,rr==0?OCHRE_FROGLIGHT:STAINED_GLASS.lightBlue());
            }
            face.rib(s*2,18,3,s*9,21,2,HONEY);
            face.rib(s*2,17,3,s*10,20,2,SCALE);
            // Four scalloped fins point back, leaving a corridor to the
            // lit crystal ring around the boss and both sentinel posts.
            for(int a=9;a<=21;a++){
                int h=20+(a-9)/3;
                int bottom=6+(a-9)/4;
                int back=(a-9)/4;
                for(int i=bottom;i<=h;i++){
                    int depth=-back-((i+a/4)%3==0?1:0);
                    face.put(a*s,i,depth,(i+a)%3==0?SCALE:JADE);
                    if((i+a)%6==0)face.put(a*s,i,depth-1,SEA_LANTERN);
                }
            }
            for(int i=0;i<=3;i++){
                int length=17+i;
                int h=9+5*i;
                face.rib(9*s,11+2*i,1,length*s,h,-2,Fleet.ADZE);
                face.rib(9*s,10+2*i,1,length*s,h-1,-2,DARK_PRISMARINE);
                face.put(length*s,h,-1,HONEY);
                face.put(length*s,h+1,-1,SEA_LANTERN);
            }
            for(int n=1;n<=3;n++){
                int x=n*s*3;
                face.rib(x,20-n,0,2*x,26-n,-3,JADE);
                face.rib(x,20-n,1,2*x,26-n,-2,HONEY);
                face.put(2*x,27-n,-2,SEA_LANTERN);
            }
            face.rib(0,18,4,3*s,20,3,Fleet.ADZE);
            face.rib(0,22,4,3*s,20,3,Fleet.ADZE);
            face.rib(0,23,2,0,26,-2,HONEY);
            face.put(0,27,-2,SEA_LANTERN);
            for(int z:new int[]{32+22*s,32+17*s}){
                for(int x:new int[]{5,21})cup(p,x,z,z==32+22*s?8:13);
            }
            for(int d=0;d<=12;d++){
                int y=4+d;
                int z=32+s*(27-d);
                for(int x=10;x<=14;x++){
                    p.post(x,3,z,y-1,x==12?CHISELED_DEEPSLATE:SCALE);
                    p.stair(x,y,z,x==12?PRISMARINE_BRICK_STAIRS:DARK_PRISMARINE_STAIRS,s<0?NORTH:SOUTH);
                    if(x==10 || x==14)p.put(x,y+1,z,d%3==0?SEA_LANTERN:PRISMARINE_BRICK_SLAB);
                }
            }
            p.rib(4,6,32+s*19,8,12,32+s*13,JADE);
            eel(p.at(28,0,32+s*27,EAST),s);
        }
        face.put(0,20,4,SEA_LANTERN);
        face.put(0,19,4,STAINED_GLASS.lightBlue());
        face.put(0,21,4,STAINED_GLASS.lightBlue());
        face.put(0,17,4,HONEY);
        face.put(0,16,4,VERDIGRIS);

        for(int x=31;x<=63;x++)for(int z=10;z<=54;z++){
            double r=Math.hypot(x-47,z-32);
            if(r>=13.5 && r<=14.9){
                p.put(x,2,z,(x+z)%7==0?SEA_LANTERN:VERDIGRIS);
                continue;
            }
            if(r<17.8 || r>21.6 || Math.abs(z-32)<5)continue;
            p.put(x,4,z,r<18.9?RUSSET:DEEPSLATE_TILES);
            if(r>=19.1 && r<20.2)p.put(x,5,z,PRISMARINE_BRICKS);
            if(r>=20.3)p.put(x,7,z,(x+z)%4==1?SEA_LANTERN:CHISELED_DEEPSLATE);
        }
        for(int i=0;i<8;i++){
            double a=(i+.5)*Math.PI/4;
            int x=47+(int)Math.round(Math.cos(a)*16.5),z=32+(int)Math.round(Math.sin(a)*16.5);
            octagon(p,x,4,z,1,VERDIGRIS,SCALE);
            for(int s:new int[]{-1,1}){
                p.put(x+s,5,z,HONEY);
                p.put(x,5,z+s,HONEY);
                p.post(x+s,6,z,8,STAINED_GLASS.cyan());
                p.post(x,6,z+s,8,STAINED_GLASS.cyan());
                p.put(x+s,9,z,STAINED_GLASS.lightBlue());
                p.put(x,9,z+s,STAINED_GLASS.lightBlue());
            }
        }
    }

    private static void cup(Stonework p,int x,int z,int y){
        octagon(p,x,y,z,2,JADE,PRISMARINE_BRICKS);
        for(int s:new int[]{-1,1})for(int a:new int[]{-1,1}){
            p.post(x+s,y+1,z+a,y+3,MILK);
            p.put(x+s,y+3,z+a,Fleet.ADZE);
        }
        p.post(x,y+1,z,y+3,SEA_LANTERN);
        octagon(p,x,y+4,z,2,HONEY,SCALE);
        octagon(p,x,y+5,z,1,JADE,JADE);
        p.put(x,y+6,z,SEA_LANTERN);
        p.put(x,y+7,z,LIGHTNING_ROD.waxed().oxidized());
    }

    private static void eel(Stonework p,int s){
        octagon(p,0,3,0,4,SCALE,PRISMARINE_BRICKS);
        octagon(p,0,4,0,3,JADE,PRISMARINE);
        for(int h=4;h<=17;h++){
            int x=(int)Math.rint(2.4*Math.sin(.58*h))*s;
            octagon(p,x,h,0,h<10?2:1,MILK,PRISMARINE_BRICKS);
            p.put(x,h,-1,VERDIGRIS);
            p.put(x,h,1,POLISHED_DIORITE);
        }
        p.box(-2,16,0,1,18,3,MARBLE);
        p.box(-2,16,3,1,16,5,MILK);
        for(int i:new int[]{-1,1}){
            p.put(i,18,2,SEA_LANTERN);
            p.rib(i,18,0,3*i,21,-2,JADE);
            p.put(i,16,5,BELL);
        }
    }

    private static final Block MARBLE=POLISHED_DIORITE;
    private static final Block BELL=DARK_PRISMARINE;
}
