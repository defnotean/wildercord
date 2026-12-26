package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.world.sites.oathhold.OathholdBuildings.Theme;

/** Three bells along each walk of the cloister. They are real bells.
 * The spring in the centre is set below the level of the flagstones. */
final class AbbeyGarden {
    private AbbeyGarden(){}

    static void garth(Stonework p){
        for(int z=-3;z<=50;z++)for(int x=-36;x<=36;x++){
            int u=Math.abs(x),v=Math.abs(z-22);
            boolean road=u<=4 || v<=4 || u>=32 || z<=1 || z>=45;
            Block stone=road?(u==4 || v==4?TEAL:(x+z)%5==0?BOND:PALE):GRASS_BLOCK;
            if(road && u>4 && u%4==0 && z%4==2)stone=MINT;
            p.put(x,0,z,stone);
        }
        for(int s:SIDES){
            wing(p.facade(39*s,0,22,s<0?EAST:WEST));
            for(int t:SIDES){
                flowerBed(p,s,t);
                SmallGardens.tree(p,28*s,22+14*t,Theme.SCHOLARS_NE,2);
                SmallGardens.tree(p,9*s,22+17*t,Theme.SCHOLARS_NE,2);
            }
            for(int x:new int[]{20,33,50,63}){
                SmallGardens.tree(p,x*s,64,Theme.SCHOLARS_NE,2);
                for(int k=0;k<3;k++)p.put(s*(x+k),0,61,MINT);
            }
            // The walk to the west book with a lamp on either side.
            for(int u:new int[]{10,18})flambeau(p,u*s,1,59);
            for(int u=16;u<=32;u++){
                p.put(s*u,0,59,TEAL);
                if(u%4!=0)p.stair(s*u,1,58,DARK_OAK_STAIRS,NORTH);
                else{
                    p.put(s*u,1,58,CHISELED_QUARTZ_BLOCK);
                    p.put(s*u,2,58,LANTERN);
                }
            }
        }
        p.box(11,0,34,13,0,37,BOND);
        p.box(11,1,34,13,3,37,AIR);
        well(p.facade(0,0,22,SOUTH));
        cloister(p);
    }

    private static void wing(Stonework p){
        p.box(-27,0,-5,27,0,3,BOND);
        p.box(-27,11,-5,27,12,3,LOW);
        p.box(-27,13,-5,27,13,3,TEAL);
        for(int u=-27;u<=27;u+=9){
            shaft(p,u,1,1,11,true);
            p.put(u,10,3,LIT);
            p.put(u,12,3,GOLD);
            p.put(u,13,3,BOND);
            p.put(u,14,3,DIORITE_WALL);
            if(u<27){
                mould(p,u+5,7,1,5,1,3,BOND);
                mould(p,u+5,7,2,5,1,4,MID);
            }
        }
        for(int s:SIDES)p.along(27*s,11,-5,3,BOND);
        for(int x=-26;x<=26;x++){
            p.put(x,11,3,BOND);
            p.put(x,12,3,MINT);
            p.put(x,13,2,WHITE);
            p.put(x,14,2,x%4==0?BOND:DIORITE_WALL);
            if(x%4==0)p.put(x,15,2,LANTERN);
        }
        for(int k:new int[]{-18,0,18}){
            p.across(k-2,0,0,k+2,TEAL);
            p.put(k,0,0,GOLD);
            p.put(k,1,-1,CHISELED_QUARTZ_BLOCK);
            p.put(k,2,-1,BELL);
            p.lamp(k,10,-2,3,false);
        }
        for(int k=-23;k<=23;k+=9)p.lamp(k,10,-1,4,false);
    }

    private static void flowerBed(Stonework a,int s,int t){
        // A winding, open parterre with a service path through it.
        int x=18*s,z=22+t*12;
        var p=a.facade(x,0,z,t>0?SOUTH:NORTH);
        for(int i=-11;i<=11;i++){
            int r=7-Math.max(0,Math.abs(i)-8);
            for(int j=-r;j<=r;j++){
                boolean hedge=Math.abs(j)==r || Math.abs(i)==11;
                boolean gate=Math.abs(i)<2 || Math.abs(j)<=1;
                int d=Math.abs(i)+Math.abs(j);
                if(gate)p.put(i,0,j,d%4==0?MINT:BOND);
                if(hedge && !gate){
                    p.put(i,0,j,GRASS_BLOCK);
                    p.leaf(i,1,j,OAK_LEAVES);
                    if(d%5==0)p.leaf(i,2,j,FLOWERING_AZALEA_LEAVES);
                    continue;
                }
                if(d==0){
                    p.put(i,0,j,GOLD);
                    p.put(i,1,j,CHISELED_QUARTZ_BLOCK);
                    p.put(i,2,j,LANTERN);
                }else if(!gate){
                    boolean border=Math.abs(i)<=3 || Math.abs(j)==2 || Math.abs(i)==8;
                    Block b=s<0?(t<0?MOSS_BLOCK:GRASS_BLOCK):t<0?GRASS_BLOCK:HAY_BLOCK;
                    p.put(i,0,j,b);
                    if(border)p.leaf(i,1,j,d%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                    else if(b==HAY_BLOCK){
                        if(d%3==0)p.put(i,1,j,HAY_BLOCK);
                    }else p.put(i,1,j,s<0?(t<0?FERN:CORNFLOWER):POPPY);
                }
            }
        }
    }

    private static void well(Stonework p){
        base(p,0,0,0,8,8,4,WHITE);
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
            int w=Math.abs(x)+Math.abs(z);
            if(w>5)continue;
            boolean water=Math.max(Math.abs(x),Math.abs(z))<3 && w<4;
            p.put(x,-1,z,w%3==0?SEA_LANTERN:TEAL);
            p.put(x,0,z,water?WATER:MINT);
            if(!water)slab(p,x,1,z,QUARTZ_SLAB);
        }
        for(int s:SIDES)for(int t:SIDES){
            shaft(p,5*s,1,5*t,12,false);
            mast(p,5*s,13,5*t,5,false);
            p.put(5*s,2,5*t,GOLD);
        }
        for(Direction d:FACES){
            var q=p.facade(0,0,0,d);
            mould(q,0,8,5,5,1,4,WHITE);
            mould(q,0,8,6,5,1,4,BOND);
            q.across(-4,13,6,4,GOLD);
            q.put(0,12,7,CHISELED_QUARTZ_BLOCK);
            q.put(0,13,7,SEA_LANTERN);
        }
        for(int y=0;y<9;y++){
            int w=(int)Math.round(7*Math.sqrt(1-y*y/81.0));
            octagon(p,0,13+y,0,w,1,y==0?BOND:y==1?GOLD:TEAL);
            for(int s:SIDES){
                p.put(w*s,13+y,0,MINT);
                p.put(0,13+y,w*s,MINT);
            }
        }
        panier(p,0,20,0,12);
        base(p,0,21,0,3,3,2,GOLD);
        base(p,0,22,0,2,2,1,MINT);
        mast(p,0,23,0,6,false);
    }

    private static void cloister(Stonework p){
        p.box(-43,0,49,43,0,55,BOND);
        for(int s:SIDES){
            for(int z:new int[]{49,55}){
                for(int x:new int[]{9,19,29,39}){
                    shaft(p,x*s,1,z,11,true);
                    if(x!=39){
                        int h=(x+5)*s;
                        mould(p,h,6,z,5,1,4,WHITE);
                        mould(p,h,6,z+1,5,1,5,TEAL);
                    }
                }
                p.box(24*s-16,12,z,24*s+16,12,z,MID);
            }
            p.box(24*s-16,12,48,24*s+16,13,56,LOW);
            p.box(24*s-16,14,48,24*s+16,14,56,MINT);
            p.across(24*s-16,14,57,24*s+16,BOND);
            for(int x=11;x<39;x+=3){
                p.put(x*s,15,56,DIORITE_WALL);
                p.put(x*s,16,56,GOLD);
            }
            for(int x:new int[]{14,24,34})p.lamp(s*x,11,52,4,false);
            turret(p,40*s,12,52,4,10,10,true);
            p.box(s*8-1,1,48,s*8+1,22,55,BOND);
            p.post(s*8,7,56,21,QUARTZ_PILLAR);
            needle(p,8*s,21,52,4,12,TEAL,MINT);
            banner(p,s*8,19,57,2,12,BLUE);
        }
        p.box(-7,12,49,7,20,55,BOND);
        arch(p,0,1,55,5,9,8,7,LOW,PALE);
        mould(p,0,1,57,7,9,9,MINT);
        p.put(0,20,56,GOLD);
        pitch(p,0,20,56,48,8,7,TEAL,MINT);
        wheel(p,0,22,57,3,6,false);
        mast(p,0,27,52,4,false);
    }
}
