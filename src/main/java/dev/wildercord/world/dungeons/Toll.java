package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The two drowned thresholds. The upper shells mark the hidden swims below them. */
final class Toll {
    private Toll(){}

    private static final Block GLINT=OCHRE_FROGLIGHT;
    private static final Block FOAM=SEA_LANTERN;
    private static final Block PEARL=PEARLESCENT_FROGLIGHT;
    private static final Block GILT=HONEYCOMB_BLOCK;
    private static final Block ROSE=CUT_COPPER.waxed().unaffected();
    private static final Block KELP=CUT_COPPER.waxed().weathered();
    private static final Block LAGOON=PRISMARINE_BRICKS;
    private static final Block DEEP=DARK_PRISMARINE;
    private static final Block GLASSY=STAINED_GLASS.cyan();
    private static final Block LAPIS=STAINED_GLASS.blue();
    private static final Block ASH=DEEPSLATE_BRICKS;
    private static final Block LEAD=POLISHED_DEEPSLATE;
    private static final Block WHALE=CHISELED_DEEPSLATE;
    private static final Block CLAY=DYED_TERRACOTTA.blue();
    private static final Block TUSK=QUARTZ_BLOCK;

    private static void pearl(Stonework p,int x,int z,int cap){
        for(int i=-3;i<=3;i++)for(int k=-3;k<=3;k++){
            if(Math.abs(i)+Math.abs(k)>4)continue;
            p.pile(x+i,1,z+k,PRISMARINE);
            p.post(x+i,2,z+k,7,DEEP);
        }
        for(int y=8;y<=cap;y++){
            boolean ring=y==cap || y==cap-4 || y==9;
            int r=ring?4:3;
            Block course=ring?TUSK:y%6==0?LAGOON:PRISMARINE;
            octagon(p,x,y,z,r,course,LAGOON);
            if(ring){
                octagon(p,x,y-1,z,r,y==9?VERDIGRIS:GILT,null);
                continue;
            }
            for(int i:new int[]{-1,1}){
                p.put(x+2*i,y,z+2,TUSK);
                p.put(x+2*i,y,z-2,TUSK);
                p.put(x+3*i,y,z,y>=cap-3?GLINT:GLASSY);
                p.put(x,y,z+3*i,y>=cap-3?GLINT:GLASSY);
                p.put(x+i,y,z+3,QUARTZ_PILLAR);
                p.put(x+i,y,z-3,QUARTZ_PILLAR);
                p.put(x+3*i,y,z+1,QUARTZ_PILLAR);
                p.put(x+3*i,y,z-1,QUARTZ_PILLAR);
                if(y%3==0 || y>cap-4){
                    p.put(x+i*2,y,z,FOAM);
                    p.put(x,y,z+2*i,FOAM);
                }
            }
        }
        for(int y=1;y<=4;y++){
            int r=y==1?3:5-y;
            octagon(p,x,cap+y,z,r,GLASSY,FOAM);
            for(int s:new int[]{-1,1}){
                p.put(x+s*r,cap+y,z,VERDIGRIS);
                p.put(x,cap+y,z+s*r,VERDIGRIS);
            }
        }
        p.put(x,cap+5,z,GILT);
        p.put(x,cap+6,z,PEARL);
        p.put(x,cap+7,z,END_ROD);
    }

    static void shell(Stonework p){
        // The old opening and both roof pockets have water on all
        // four sides. None of the stair-like terraces enter the tunnel.
        for(int s:new int[]{-1,1}){
            int a=20+16*s;
            pearl(p,a,9,s>0?19:17);
            pearl(p,a,22,s>0?28:24);
            pearl(p,a,43,s>0?21:26);
            for(int z=5;z<=45;z++){
                int x=20+s*18;
                p.put(x,13,z,TUSK);
                p.put(x,12,z,GILT);
                p.put(x,11,z,LAGOON);
                p.put(x,14,z,MILK);
                p.put(x-s,13,z,DEEP);
                if(z%6==0){
                    p.post(x,2,z,11,QUARTZ_PILLAR);
                    p.pile(x,1,z,LAGOON);
                    p.post(x,15,z,16,TUSK);
                    p.put(x,17,z,FOAM);
                    p.put(x,18,z,GILT);
                }
                if(z<10 || z>42)continue;
                int d=Math.floorMod(z,6);
                p.put(x,10-Math.max(0,2-Math.min(d,6-d)),z,TUSK);
            }
            for(int i=0;i<10;i++){
                int x=20+s*(4+i),h=8+(i/2),z=1+(i*i/23);
                for(int j=0;j<3;j++){
                    p.post(x,2,z+j,h-1,j==0?VERDIGRIS:DEEP);
                    p.pile(x,1,z+j,LAGOON);
                    p.put(x,h,z+j,j==0?TUSK:FOAM);
                }
                p.put(x,h-1,z,GILT);
                p.put(x,5,z,i%3==0?FOAM:QUARTZ_BRICKS);
                p.put(x,4,z,i%3==0?GLASSY:TUSK);
                if(i%3==0){
                    p.post(x,h+1,z,h+3,QUARTZ_PILLAR);
                    p.put(x,h+4,z,PEARL);
                }
            }
            // Hall ribs rise from book stacks. Keep the central aisle
            // and the shelves' side passages clear up to the chest.
            for(int z:new int[]{27,33,39}){
                p.rib(20+10*s,15,z,20+6*s,18,z,TUSK);
                p.rib(20+6*s,18,z,20+s,20,z,VERDIGRIS);
                p.rib(20+6*s,17,z,20+s,19,z,MILK);
                for(int d:new int[]{5,8}){
                    int x=20+s*d;
                    p.put(x,d==5?17:15,z,FOAM);
                    p.put(x,d==5?16:14,z,GILT);
                }
            }
            for(int z=25;z<=41;z++){
                p.put(20+s*4,8,z,z%6==3?PEARL:LAGOON);
                if(z<27 || z>39 || z==33)continue;
                p.put(20+s*6,12,z,z%3==0?GLINT:DEEP);
                p.put(20+s*7,12,z,z%3==0?TUSK:GILT);
            }
            for(int z:new int[]{24,42}){
                p.post(20+s*4,9,z-1,14,QUARTZ_PILLAR);
                p.put(20+s*4,13,z-1,FOAM);
                p.put(20+s*4,14,z-1,GILT);
                p.rib(20+s*3,14,z-1,20,15,z-1,TUSK);
            }
        }
        // In the moon pool room the two branches of the shell point
        // down at the first gate. Keep the crown solid above the water.
        for(int s:new int[]{-1,1}){
            int x=20+s*3;
            p.post(x,9,23,13,MILK);
            p.put(x,10,23,FOAM);
            p.put(x,12,23,GLINT);
            p.put(x,13,23,GILT);
            p.put(x+s,9,23,DEEP);
            p.put(x+s,10,23,LAGOON);
            p.put(x+s,11,23,TUSK);
            p.put(x+s,12,23,GLASSY);
            p.put(x+s,13,23,MILK);
            p.put(x-s,13,23,KELP);
            p.put(x-2*s,13,23,FOAM);
            for(int z=16;z<=22;z++){
                int h=20+s*(z<19?4:3);
                p.put(h,8,z,z%3==1?GLINT:VERDIGRIS);
                p.put(h+s,8,z,z%3==1?TUSK:LAGOON);
                p.put(h,14,z,z%3==1?PEARL:MILK);
                if(z%2==0){
                    p.put(h+s,14,z,GILT);
                    p.put(h+s*2,13,z,VERDIGRIS);
                }
            }
        }
        p.put(20,13,23,PEARL);
        p.put(20,14,23,GILT);
        p.put(20,8,22,FOAM);
        // A fan of translucent flutes opens over the archive. The
        // scalloped rim and back ribs follow the same folding surface.
        for(int dx=-19;dx<=19;dx++)for(int y=22;y<=55;y++){
            int u=y-22;
            double t=Math.atan2(dx,u+4),v=Math.cos(22*t);
            double d=Math.sqrt(dx*dx*1.40+(u+4)*(u+4));
            double edge=36+1.1*v-9*Math.abs(t);
            if(d>edge || Math.abs(t)>.87)continue;
            int z=24+u/4+(int)Math.round(1.55*v)-Math.abs(dx)/4;
            boolean rib=v>.75,lip=d>=edge-1.25||Math.abs(t)>.825;
            Block glass=lip?TUSK:rib?MILK:v>0?STAINED_GLASS.lightBlue():GLASSY;
            p.along(20+dx,y,z,z+2,glass);
            if(rib || lip){
                p.put(20+dx,y,z-1,lip?GILT:TUSK);
                p.put(20+dx,y,z+3,lip?GILT:VERDIGRIS);
            }else if(v<-.78 || d<14){
                p.put(20+dx,y,z+1,d%6<1.2?FOAM:LAGOON);
            }
            if(lip && rib)p.put(20+dx,y,z-1,PEARL);
        }

        p.put(20,55,34,PEARL);
        // At the waterline the smaller spiral points down at the
        // tunnel. Its centre is a faceted white pearl in a copper lip.
        for(int x=-9;x<=9;x++)for(int y=-9;y<=9;y++){
            double r=Math.hypot(x,y),t=Math.atan2(y,x);
            if(r>9.4)continue;
            int a=20+x,h=17+y,z=1+(int)(r/4);
            boolean ray=Math.cos(13*t+r*.42)>.66;
            p.along(a,h,z+1,6,PRISMARINE);
            p.put(a,h,z,r>8.2?TUSK:ray?MILK:FOAM);
            p.put(a,h,z-1,r>8.2?GILT:ray?GILT:r>6?GLASSY:STAINED_GLASS.lightBlue());
            if(r>2.05 && r<3.2)p.put(a,h,0,RUSSET);
            else if(r<=2.05)p.put(a,h,0,r<1.2?PEARL:TUSK);
        }
        for(int s:new int[]{-1,1}){
            p.post(20+9*s,4,5,17,TUSK);
            p.post(20+10*s,4,6,19,LAGOON);
            p.rib(20+7*s,23,6,20+s*11,18,9,TUSK);
            p.rib(20+8*s,19,6,20+s*11,14,8,GILT);
            p.rib(20+4*s,22,6,20+s*10,26,15,TUSK);
            p.rib(20+10*s,26,15,20+7*s,26,23,MILK);
            p.post(20+3*s,3,3,9,QUARTZ_PILLAR);
            p.post(20+4*s,3,2,7,GLASSY);
            p.put(20+3*s,7,2,GILT);
            p.put(20+s*3,6,2,FOAM);
            p.rib(20+3*s,7,2,20,8,2,TUSK);
            p.put(20+s,7,3,FOAM);
            for(int z:new int[]{7,10,13,16})p.put(20+s*3,4,z,MILK);
        }
        // The hollow above the flood mechanism has a luminous shell
        // of its own. Trace the ribs on the outside of the actual glass.
        for(int k=0;k<12;k++){
            double t=k*Math.PI/6;
            for(int i=0;i<30;i++){
                double a=i*Math.PI/60;
                int x=20+(int)Math.round(16*Math.cos(t)*Math.cos(a));
                int z=63+(int)Math.round(16*Math.sin(t)*Math.cos(a));
                int y=16+(int)Math.round(10*Math.sin(a));
                p.put(x,y,z,i%8==0?PEARL:VERDIGRIS);
                if(i%8==0)p.put(x,y+1,z,GLASSY);
            }
        }
        for(int y=25;y<=29;y++)octagon(p,20,y,63,y>27?2:3,y%2==0?GILT:TUSK,LAGOON);
        p.post(20,30,63,33,PEARL);
        for(int s:new int[]{-1,1}){
            p.post(20+s,30,63,32,GLASSY);
            p.post(20,30,63+s,32,GLASSY);
        }
        p.put(20,34,63,GILT);
        p.put(20,35,63,END_ROD);
    }

    private static void buttress(Stonework p,int x,int z,int h,int w){
        // Blade-like spires with interrupted copper rings. Second
        // windows sit at a different elevation on the transept.
        for(int a=-w;a<=w;a++)for(int b=-w;b<=w;b++){
            if(Math.abs(a)+Math.abs(b)>w+w/2)continue;
            p.pile(x+a,1,z+b,DEEP);
        }
        for(int y=2;y<h;y++){
            int k=h-y;
            boolean ring=k==11 || k==20 || y==6 || y==16;
            int r=k<4?0:k<7?1:k<11?2:w;
            r=Math.min(w,r);
            Block edge=ring?WHALE:k<11?DEEP:k%7==0?LEAD:ASH;
            octagon(p,x,y,z,r,edge,ASH);
            if(k>=11){
                for(int s:new int[]{-1,1}){
                    p.put(x+w*s,y,z,ring?WHALE:y%6==0?GLINT:CLAY);
                    p.put(x,y,z+w*s,ring?WHALE:y%6==0?GLINT:LAPIS);
                    p.put(x,y,z+(w-1)*s,ring?WHALE:y%6<4?FOAM:ASH);
                    for(int d:new int[]{-1,1}){
                        p.put(x+w*s,y,z+d,ring?KELP:LEAD);
                        p.put(x+d,y,z+w*s,ring?KELP:LEAD);
                    }
                    if(w==3)for(int side:new int[]{-1,1})
                        p.put(x+2*s,y,z+2*side,ring?MILK:STONE_BRICKS);
                }
            }
            if(k==7 || k==12 || k==21)octagon(p,x,y,z,r,k==7?KELP:VERDIGRIS,null);
        }
        p.put(x,h-3,z,KELP);
        p.put(x,h-2,z,FOAM);
        p.put(x,h-1,z,DEEPSLATE_BRICK_WALL);
        p.put(x,h,z,LIGHTNING_ROD.waxed().weathered());
    }

    static void belfry(Stonework p){
        // The small original working bell still hangs in the lower
        // belfry. The sea bell sways in silhouette above the waves.
        for(int s:new int[]{-1,1}){
            int x=15+10*s;
            buttress(p,x,9,60,3);
            buttress(p,x,16,49,3);
            for(int y:new int[]{7,15,22,29,36,43,50}){
                p.box(x-1,y,11,x+1,y,14,LEAD);
                p.put(x+2*s,y,12,KELP);
                p.put(x+2*s,y,13,VERDIGRIS);
                p.put(x+2*s,y-1,12,FOAM);
            }
            // Arches between towers sweep above a free bell mouth.
            p.rib(x,41,9,15,50,9,LEAD);
            p.rib(x,42,9,15,51,9,KELP);
            p.rib(x,43,9,15,52,9,DEEP);
            p.rib(x,44,9,15,53,9,ASH);
            p.rib(x,41,10,15,50,10,ASH);
            p.rib(x,38,16,15,47,16,LEAD);
            p.rib(x,39,16,15,48,16,DEEP);
            p.rib(x,39,15,15,48,15,VERDIGRIS);
            for(int j=1;j<9;j++){
                int a=15+s*j;
                p.put(a,52-j,8,j%3==0?GLINT:VERDIGRIS);
                p.put(a,50-j,8,DEEP);
                p.put(a,51-j,8,LEAD);
            }
            for(int i=0;i<5;i++){
                int z=22+7*i;
                int u=15+s*13;
                buttress(p,u,z,29+(i%2)*5,2);
                p.rib(u,22,z,15+5*s,26,z,ASH);
                p.rib(u,23,z,15+5*s,27,z,DEEP);
                p.rib(u,18,z,15+7*s,24,z,VERDIGRIS);
                p.rib(15+5*s,26,z,15,29,z,LEAD);
                p.rib(15+5*s,27,z,15,30,z,DEEP);
                p.put(15+s*8,25,z,FOAM);
                // These ribs are on the dry side of the vault.
                p.rib(15+7*s,14,z,15+2*s,18,z,LEAD);
                p.put(15+s*5,16,z,FOAM);
                p.put(15+s*4,17,z,GILT);
                p.put(15+s*2,18,z,KELP);
                p.put(15+s,19,z,FOAM);
                if(i==4)continue;
                for(int d=1;d<=6;d++){
                    int y=26-Math.abs(d-3);
                    p.post(u,y,z+d,y+1,ASH);
                    p.put(u,y+2,z+d,KELP);
                    p.put(u,y-1,z+d,d==3?FOAM:LEAD);
                }
            }
            p.post(15+5*s,2,6,15,LEAD);
            p.pile(15+5*s,1,6,ASH);
            p.post(15+5*s,7,5,14,DEEP);
            p.post(15+5*s,9,4,13,GLINT);
            p.post(15+5*s,9,3,13,LAPIS);
            p.rib(15+3*s,7,4,15,11,4,KELP);
            p.rib(15+3*s,6,3,15,10,3,LEAD);
            p.put(15+2*s,7,3,FOAM);
        }
        p.along(15,30,22,50,DEEP);
        p.along(15,29,22,50,KELP);
        p.along(15,48,9,16,LEAD);
        p.post(15,45,11,53,KELP);
        p.post(15,45,10,51,GILT);
        p.post(15,52,9,55,GLINT);
        p.put(15,56,9,DEEPSLATE_BRICK_WALL);
        p.put(15,57,9,LIGHTNING_ROD.waxed().exposed());
        seaBell(p);
        rose(p);
    }

    private static void seaBell(Stonework p){
        // The bell is hollow. Looking straight up through its mouth
        // reveals a green interior and an bronze clapper.
        int[] radii={6,6,5,5,4,4,4,4,4,4,4,4,3,2};
        for(int i=0;i<radii.length;i++){
            int r=radii[i],y=32+i;
            for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
                double d=Math.hypot(x,z);
                if(d>r+.35 || d<r-1.1&&i<12)continue;
                Block bronze=d<r-.65?KELP:i==1 || i==4 || i==10 || i==12?GILT:i==0?RUSSET:ROSE;
                if(i>4&&i<10 && (Math.abs(x)==Math.abs(z) || x*z==0))bronze=RUSSET;
                if(i==3 && (x==0 || z==0))bronze=GLINT;
                p.put(15+x,y,11+z,bronze);
            }
        }
        p.post(15,30,11,44,DEEP);
        octagon(p,15,30,11,1,GILT,GLINT);
        p.put(15,29,11,ROSE);
        p.put(15,31,11,LEAD);
        for(int i=0;i<=3;i++){
            p.put(15+i,39-i,6,GILT);
            p.put(15-i,39-i,6,GILT);
            p.put(15+i,33+i,6,GILT);
            p.put(15-i,33+i,6,GILT);
        }
        p.put(15,36,6,GLINT);
        p.put(15,37,6,KELP);
        p.put(15,35,6,KELP);
        p.put(14,36,6,VERDIGRIS);
        p.put(16,36,6,VERDIGRIS);
        for(int s:new int[]{-1,1}){
            p.post(15+s,44,11,47,ROSE);
            p.put(15+s,47,10,GILT);
            p.put(15+s,46,10,LEAD);
        }
    }

    private static void rose(Stonework p){
        // The wheel carries the colours of the small window behind
        // the Bell Shard. The original bell remains clear at z=13.
        for(int x=-8;x<=8;x++)for(int y=-8;y<=8;y++){
            double r=Math.hypot(x,y);
            if(r>8.3)continue;
            double t=Math.atan2(x,y),petal=Math.sin(t*6);
            boolean spoke=Math.abs(petal)<.40;
            int u=15+x,v=19+y;
            Block window=spoke?KELP:Math.abs(petal)>.8?LAPIS:STAINED_GLASS.lightBlue();
            p.along(u,v,6,8,r>7.4?ASH:spoke?LEAD:r>2?FOAM:GLINT);
            p.put(u,v,5,r>7.3?LEAD:r>6.5?VERDIGRIS:r>3?window:r>2?GILT:STAINED_GLASS.yellow());
            if(r>7.1)p.put(u,v,4,WHALE);
            if((r>4.8&&r<6.7&&spoke)||r<.6)p.put(u,v,4,GLINT);
            if(spoke && r>3.5 && r<5.3)p.put(u,v,4,GILT);
        }
        for(int s:new int[]{-1,1}){
            p.rib(15+8*s,21,3,15,28,3,LEAD);
            p.rib(15+8*s,22,3,15,29,3,DEEP);
            p.rib(15+8*s,23,4,15,30,4,KELP);
            p.rib(15+7*s,8,4,15,12,4,ASH);
            p.rib(15+7*s,9,4,15,13,4,DEEP);
        }
        p.put(15,30,4,FOAM);
        p.put(15,31,4,LIGHTNING_ROD.waxed().exposed());
    }
}
