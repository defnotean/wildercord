package dev.wildercord.world.sites.ocean;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Four houses shelter in the folds of an open pearl shell. */
final class PearlGardens {
    private PearlGardens(){}

    private static final Block ROSE=WOOL.pink();
    private static final Block BLUSH=DYED_TERRACOTTA.pink();
    private static final Block MARBLE=POLISHED_DIORITE;
    private static final Block GILT=HONEYCOMB_BLOCK;
    private static final Block[] REEF={BRAIN_CORAL_BLOCK,HORN_CORAL_BLOCK,FIRE_CORAL_BLOCK,TUBE_CORAL_BLOCK};

    static void sanctuary(Stonework p,Stonework dry){
        for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL){
            Stonework q=p.at(24,0,24,side);
            // Wet central market, dry shops. Each walkway gets a button-free
            // door at its inner end, looking back into the flooded plaza.
            q.across(-1,6,5,1,MARBLE);
            for(int s:new int[]{-1,1}){
                q.post(s,4,5,5,VERDIGRIS);
                q.put(2*s,6,5,SEA_LANTERN);
                q.post(s*3,4,4,7,QUARTZ_PILLAR);
                q.put(s*3,8,4,RUSSET);
                q.rib(s*3,8,4,0,9,4,MARBLE);
                q.rib(s*3,8,4,s*4,11,6,ROSE);
                q.put(3*s,7,4,PEARLESCENT_FROGLIGHT);
                for(int z:new int[]{6,8}){
                    q.post(3*s,4,z,7,MARBLE);
                    q.post(3*s,5,z,6,RUSSET);
                    q.put(3*s,7,z,SEA_LANTERN);
                    q.across(-2,8,z,2,Fleet.ADZE);
                }
                // The pale edge turns into gold inside the valve.
                for(int i=0;i<6;i++){
                    int z=3+i,h=9+i,r=i<2?2:i<=3?3:2;
                    if(i==5)r=1;
                    q.across(-r,h,z,r,i<2?BLUSH:ROSE);
                    q.across(-r,h-1,z,r,BLUSH);
                    q.put(r*s,h,z,MILK);
                    q.put(0,h,z,i<=1?GILT:PEARLESCENT_FROGLIGHT);
                    q.put(s*(r-1),h+1,z,i==5?MILK:STAINED_GLASS.pink());
                }
            }
            Fleet.hatch(q,0,4,5,SOUTH);
            q.put(0,7,5,GILT);
            for(int z=2;z<=5;z++)q.put(0,8,z,RUSSET);
            q.put(0,9,2,SEA_LANTERN);
        }
        octagon(p,24,9,24,3,VERDIGRIS,PRISMARINE_BRICKS);
        octagon(p,24,10,24,2,GILT,Fleet.ADZE);
        for(int h=-3;h<=3;h++)for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
            int r=x*x+h*h+z*z;
            if(r>11)continue;
            p.put(24+x,14+h,24+z,r<8?PEARLESCENT_FROGLIGHT:h>0?STAINED_GLASS.white():MILK);
        }
        house(p,dry,24,9,0);
        house(p,dry,39,24,1);
        house(p,dry,24,39,2);
        house(p,dry,9,24,3);
        // Each corner is a separate reef, with caves under the branches.
        for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
            int a=24+sx*15,b=24+sz*15;
            bloom(p,a,b,9+(sx+sz),sx,sz,sx==1?0:1);
            bloom(p,a+sx*5,b-sz*6,6,-sx,-sz,2);
            bloom(p,a-sx*5,b+sz*6,5,sz,-sx,3);
            bloom(p,a-sx*4,b-sz*4,5,-sz,sx,0);
            for(int t=-2;t<=2;t++){
                int x=a+sx*t,z=b+sz*(6-Math.abs(t));
                int h=8-t;
                p.pile(x,2,z,TUFF);
                p.post(x,3,z,h,PRISMARINE);
                p.put(x,h,z,SEA_LANTERN);
                p.put(x,h+1,z,HORN_CORAL_BLOCK);
                p.put(x,h+2,z,HORN_CORAL);
            }
            // Miniature anemones reach towards the central bloom.
            for(int v=0;v<=2;v++){
                int x=24+sx*(8+v),z=24+sz*(9-v);
                p.post(x,3,z,7+v,STAINED_GLASS.cyan());
                octagon(p,x,7+v,z,1,STAINED_GLASS.lightBlue(),SEA_LANTERN);
                p.put(x,8+v,z,STAINED_GLASS.white());
            }
        }
    }

    private static void house(Stonework p,Stonework dry,int x,int z,int style){
        // Hold the shell radius outside the dry sphere. The last rib
        // closes the ceiling over the suspended shop lamp.
        p.put(x,10,z,VERDIGRIS);
        dry.post(x,9,z,9,IRON_CHAIN);
        for(int h=0;h<=5;h++){
            int radius=7-(h*h+5)/6;
            for(int s:new int[]{-1,1})for(int i:new int[]{-1,1}){
                p.put(x+s*radius,6+h,z+2*i,Fleet.ADZE);
                p.put(x+s*2,6+h,z+radius*i,Fleet.ADZE);
            }
        }
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
            int u=x+5*s,w=z+5*t;
            p.pile(u,2,w,PRISMARINE);
            p.post(u,3,w,8,MARBLE);
            p.put(u,6,w,GILT);
            p.rib(u,8,w,x+3*s,10,z+3*t,VERDIGRIS);
            p.put(u,8,w,SEA_LANTERN);
            p.put(u+s,4,w,REEF[style]);
            p.put(u+s,5,w,REEF[style]);
            p.put(u+s,6,w,SEA_PICKLE);
            dry.put(x+3*s,3,z+3*t,SEA_LANTERN);
            dry.put(x+2*s,3,z+2*t,VERDIGRIS);
            dry.put(x+4*s,4,z+3*t,MARBLE);
            dry.put(x+4*s,5,z+3*t,style%2==1?STAINED_GLASS.orange():STAINED_GLASS.pink());
            dry.put(x+4*s,6,z+3*t,PEARLESCENT_FROGLIGHT);
        }
        for(int u=-7;u<=7;u++)for(int v=-7;v<=7;v++){
            int r=u*u+v*v;
            if(r>46 && r<=58)p.put(x+u,7,z+v,r%5==0?GILT:VERDIGRIS);
        }
        octagon(p,x,11,z,3,VERDIGRIS,STAINED_GLASS.cyan());
        octagon(p,x,12,z,2,Fleet.ADZE,DARK_PRISMARINE);
        octagon(p,x,13,z,1,STAINED_GLASS.yellow(),OCHRE_FROGLIGHT);
        p.put(x,14,z,ADORN[style]);
        p.put(x,15,z,LIGHTNING_ROD.waxed().exposed());
    }

    private static final Block[] ADORN={GILT,CHISELED_QUARTZ_BLOCK,AMETHYST_BLOCK,VERDIGRIS};

    private static void bloom(Stonework p,int x,int z,int h,int s,int t,int hue){
        Block b=REEF[hue];
        for(int i=-1;i<=1;i++){
            p.pile(x+i,2,z,DARK_PRISMARINE);
            p.put(x+i,3,z,i==0?SEA_LANTERN:PRISMARINE_BRICKS);
        }
        p.post(x,4,z,h+3,b);
        for(int i=0;i<3;i++){
            int side=i%2==0?s:-s;
            int u=x+side*(2+i/2),v=z+t*(i-1),y=4+h/2+i;
            p.rib(x,y,z,u,y+1,v,b);
            p.post(u,y+2,v,y+3+i%2,b);
            p.put(u,y+3+i%2,v,i==2?SEA_LANTERN:b);
        }
        p.put(x,4+h,z,SEA_PICKLE);
    }
}
