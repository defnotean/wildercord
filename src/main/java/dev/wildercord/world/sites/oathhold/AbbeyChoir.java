package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Ribbed stone vaults, a rose worked in pink and blue, and an
 * open carved door. The old altar chest sits clear of the lectern. */
final class AbbeyChoir {
    private AbbeyChoir(){}

    static void build(Stonework p){
        p.box(-20,0,-62,20,0,-14,BOND);
        for(int z=-59;z<=-14;z++)for(int x=-19;x<=19;x++){
            int u=Math.abs(x);
            boolean step=z<=-55;
            Block stone=u==3 || u==12 || z==-54?TEAL:(x+z)%4==0?PALE:WHITE;
            if(u<3 && !step)stone=u==2?BRASS:CONCRETE.cyan();
            if(u==3 && z%5==0)stone=GOLD;
            p.put(x,0,z,stone);
        }
        for(int x=-20;x<=20;x++){
            int y=35+Math.round((20-Math.abs(x))*1.36F);
            p.box(x,1,-62,x,y,-60,PALE);
            p.box(x,1,-15,x,y,-14,BOND);
            int high=36+Math.round((20-Math.abs(x))*1.36F);
            p.box(x,high-2,-61,x,high,-14,BLUE);
            if(x%4==0)p.along(x,high-2,-59,-15,LOW);
        }
        for(int s:SIDES){
            int x=20*s;
            p.box(x-1,1,-61,x+1,36,-15,PALE);
            p.along(x,13,-61,-15,TEAL);
            p.along(x,31,-61,-15,MID);
            for(int z=-56;z<=-20;z+=9){
                var outer=p.facade(x,0,z,s>0?EAST:WEST);
                outer.box(-3,2,-1,3,29,1,AIR);
                if(z==-38)arch(outer,0,1,1,3,7,5,3,LOW,BOND);
                else lancet(outer,0,3,1,4,6,5,z%2==0?HONEY:AZURE,MINT);
                outer.box(-4,14,-1,4,15,1,BOND);
                lancet(outer,0,16,1,4,8,5,z%2==0?WATERGLASS:PEARL,GOLD);
                for(int k:new int[]{-4,4}){
                    outer.box(k,1,2,k,27,3,MID);
                    outer.post(k,2,4,22,BOND);
                    outer.post(k,20,5,21,GOLD);
                    outer.stair(k,23,4,QUARTZ_STAIRS,NORTH);
                }
                // Small floating arches spanning the aisle to the nave.
                shaft(p,12*s,1,z,18,true);
                var side=p.facade(12*s,0,z,s>0?EAST:WEST);
                mould(side,0,15,0,5,2,6,BOND);
                side.put(0,22,0,GOLD);
                p.post(12*s,18,z,33,QUARTZ_PILLAR);
                p.post(13*s,18,z,32,BOND);
                p.rib(13*s,30,z,18*s,27,z,PALE);
                p.rib(13*s,31,z,18*s,28,z,WHITE);
                p.rib(12*s,34,z,2*s,43,z,LOW);
                p.rib(12*s,33,z,2*s,42,z,BOND);
                p.rib(2*s,42,z,0,43,z,GOLD);
                for(int k:SIDES){
                    p.rib(12*s,30,z,6*s,39,z+3*k,BOND);
                    p.rib(6*s,39,z+3*k,0,43,z+4*k,PALE);
                }
                if(z!=-38)panier(p,8*s,36,z,19);
            }
            p.along(12*s,24,-59,-16,BOND);
            p.along(12*s,25,-59,-16,GOLD);
            p.along(12*s,33,-59,-16,MID);

            for(int z:new int[]{-48,-44,-40,-32,-28,-24}){
                for(int u=5;u<=10;u++)p.stair(s*u,1,z,DARK_OAK_STAIRS,SOUTH);
                p.along(s*10,1,z-1,z+1,STRIPPED_DARK_OAK_LOG);
                p.put(s*10,2,z,SPRUCE_TRAPDOOR);
                p.put(s*5,1,z,STRIPPED_SPRUCE_LOG);
                p.put(s*5,2,z,LANTERN);
            }
            for(int z:new int[]{-55,-46,-28,-19})
                archBack(p,17*s,z,s);
        }
        // Cut back the feet of the piers at the crossing. The old
        // scribe's desk must still have a path through to the west.
        for(int s:SIDES){
            p.box(12*s-2,1,-36,12*s+2,3,-35,AIR);
            p.box(12*s-1,1,-37,12*s+1,3,-37,BOND);
        }
        for(int z=-55;z<=-20;z+=9){
            p.across(-4,43,z,4,BOND);
            p.put(0,43,z,LIT);
        }
        p.along(0,44,-60,-14,LOW);
        p.along(0,43,-60,-14,CALCITE);
        for(int z:new int[]{-51,-33,-20})chandelier(p,z);
        pitch(p,0,35,-12,-64,22,30,BLUE,SKY);

        // Leaded window over the altar. The petals show in the nave at night too.
        p.box(-12,11,-62,12,35,-60,AIR);
        p.box(-12,11,-62,12,35,-62,AZURE);
        rose(p,0,23,-60,12);
        for(int s:SIDES){
            var q=p.facade(s*15,0,-60,SOUTH);
            lancet(q,0,4,0,3,21,8,AZURE,MINT);
            shaft(p,9*s,1,-57,18,true);
            p.post(9*s,19,-57,33,QUARTZ_PILLAR);
            banner(p,9*s,29,-55,3,15,TEAL);
            p.post(13*s,2,-59,29,BOND);
            p.put(9*s,31,-56,LIT);
            for(int x=2;x<=7;x++){
                int high=9+Math.abs(5-x);
                p.post(x*s,3,-59,high,x%2==0?MINT:COPPER);
                p.put(x*s,high,-58,GOLD);
                p.put(x*s,high+1,-59,LIT);
            }
            p.put(s*6,3,-56,LANTERN);
        }
        p.box(-7,1,-59,7,1,-55,MID);
        p.box(-6,2,-58,6,2,-56,BOND);
        p.across(-5,2,-55,5,GOLD);
        for(int s:SIDES){
            p.post(s*3,3,-56,5,BOND);
            p.put(s*3,6,-56,LIT);
            p.put(s*3,7,-56,END_ROD);
            flambeau(p,s*8,1,-53);
        }
        p.box(-1,3,-57,1,4,-56,DARK_OAK_PLANKS);
        p.put(0,5,-56,BELL);
        front(p);
    }

    private static void archBack(Stonework p,int x,int z,int s){
        var q=p.facade(x,0,z,s>0?WEST:EAST);
        q.box(-1,1,-1,1,1,0,DARK_OAK_PLANKS);
        q.across(-1,2,0,1,BOOKSHELF);
        q.across(-1,3,0,1,BOND);
        q.put(0,4,0,POTTED_AZURE_BLUET);
        q.put(-1,4,0,LANTERN);
    }

    private static void front(Stonework p){
        p.box(-11,16,-15,11,38,-14,AIR);
        p.box(-11,16,-15,11,38,-15,AZURE);
        rose(p,0,27,-14,11);
        arch(p,0,1,-14,5,8,6,2,LOW,PALE);
        mould(p,0,1,-12,7,7,8,TEAL);
        mould(p,0,1,-11,8,8,8,WHITE);
        for(int s:SIDES){
            for(int k=0;k<=9;k++){
                int h=17-k/2;
                p.along(s*k,h,-13,-10,BLUE);
                p.put(s*k,h,-9,GOLD);
            }
            shaft(p,s*9,1,-11,13,true);
            mast(p,s*9,14,-11,6,false);
            p.box(s*14-1,1,-13,s*14+1,42,-11,BOND);
            p.post(s*14,2,-10,40,QUARTZ_PILLAR);
            banner(p,14*s,34,-9,2,17,TEAL);
            needle(p,14*s,42,-12,3,10,MINT,TEAL);
            lancet(p,17*s,3,-14,2,8,4,HONEY,LIT);
            flambeau(p,6*s,1,-8);
            p.rib(0,58,-10,s*12,42,-10,GOLD);
            p.rib(0,57,-10,s*12,41,-10,BOND);
            for(int j=1;j<=4;j++){
                int x=s*(j*3);
                p.post(x,38,-13,55-3*j,TEAL);
                p.post(x,39,-12,54-3*j,j%2==0?MID:BOND);
            }
        }
        wheel(p,0,46,-11,5,8,true);
        mast(p,0,66,-13,7,true);
    }

    private static void rose(Stonework p,int cx,int y,int z,int radius){
        for(int x=-radius;x<=radius;x++)for(int j=-radius;j<=radius;j++){
            double r=Math.hypot(x,j),a=Math.atan2(j,x);
            if(r>radius+.4){
                p.put(cx+x,y+j,z,BOND);
                continue;
            }
            double spread=Math.abs(Math.sin(6*a));
            boolean centre=r<radius*.31;
            Block b=centre?HONEY:r>radius*.9?BLUE:
                r<radius*.41+spread*radius*.42?STAINED_GLASS.pink():WATERGLASS;
            if(Math.abs(r-6)<.45 || centre && r<1.42)b=LIT;
            if(r>radius-1.16)b=MID;
            p.put(cx+x,y+j,z,b);
        }
        ring(p,cx,y,z+1,radius,BOND);
        ring(p,cx,y,z+1,radius-1,GOLD);
        ring(p,cx,y,z+1,3,PALE);
        ring(p,cx,y,z-1,radius-1,BOND);
        for(int k=0;k<12;k++){
            double a=k*Math.PI/6;
            ray(p,cx,y,z+1,a,3,radius-1,k%3==0?GOLD:QUARTZ_PILLAR);
            ray(p,cx,y,z-1,a,3,radius-1,k%3==0?GOLD:QUARTZ_PILLAR);
            int dx=(int)Math.round((radius-3)*Math.cos(a)),dy=(int)Math.round((radius-3)*Math.sin(a));
            p.put(cx+dx,y+dy,z+2,LIT);
        }
    }

    private static void chandelier(Stonework p,int z){
        panier(p,0,42,z,18);
        for(int k=0;k<12;k++){
            double angle=k*Math.PI/6;
            int x=(int)Math.round(Math.sin(angle)*4),w=(int)Math.round(Math.cos(angle)*4);
            int j=(int)Math.round(Math.sin(angle+Math.PI/6)*4),v=(int)Math.round(Math.cos(angle+Math.PI/6)*4);
            p.rib(x,23,z+w,j,23,z+v,BRASS);
            if(k%2==1){
                p.rib(0,30,z,x,24,z+w,IRON_CHAIN);
                p.put(x,24,z+w,GOLD);
                p.put(x,25,z+w,END_ROD);
                p.put(x,22,z+w,LIT);
            }
        }
    }
}
