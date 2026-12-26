package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Roof;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.Roofwork.*;

/** Study hall in the open air. White stone makes a readable frame
 * behind the glass. The copper drum is hollow all the way down to the desk. */
final class StudyRoof {
    private StudyRoof(){}
    static void draw(Stonework p,Roof roof,int d){
        switch(roof){
            case GABLE -> conservatory(p,d);
            case BOW -> observatory(p,d);
            case CROSS -> orrery(p,d);
            case STEPPED -> lookout(p,d);
        }
        for(int s:SIDES){
            int z=s*(d-1);
            p.box(-6,1,z,-4,2,z,BOOKSHELF);
            p.put(-6,3,z,LANTERN);
            p.put(-5,3,z,POTTED_WHITE_TULIP);
            p.put(-4,3,z,POTTED_ALLIUM);
        }
    }

    private static void conservatory(Stonework p,int d){
        for(int s:SIDES){
            p.across(-8,5,(d+1)*s,8,BOND);
            p.along(8*s,5,-d,d,TEAL);
            for(int x:new int[]{-6,-1,5}){
                p.put(x,1,d*s+s,PALE);
                p.leaf(x,2,d*s+s,FLOWERING_AZALEA_LEAVES);
                p.leaf(x+1,2,d*s+s,AZALEA_LEAVES);
                p.leaf(x,3,d*s+s,CHERRY_LEAVES);
            }
            int x=3*s;
            p.post(x,1,3,3,STRIPPED_JUNGLE_LOG);
            p.put(x,1,3,CHISELED_QUARTZ_BLOCK);
            p.post(x,4,3,6,JUNGLE_LOG);
            for(var f:FACES){
                var a=p.facade(x,6,3,f);
                a.leaf(0,1,0,AZALEA_LEAVES);
                a.leaf(0,1,1,JUNGLE_LEAVES);
                a.leaf(0,0,1,JUNGLE_LEAVES);
                a.leaf(0,0,2,JUNGLE_LEAVES);
                a.leaf(0,-1,2,JUNGLE_LEAVES);
                a.leaf(1,0,1,s>0?FLOWERING_AZALEA_LEAVES:JUNGLE_LEAVES);
                a.put(0,-1,1,s>0?SHROOMLIGHT:OCHRE_FROGLIGHT);
            }
        }
        for(int i=0;i<6;i++){
            int w=8-i,l=d+1-Math.min(i,4),y=6+i;
            Block glass=i==0?TEAL:i==4?MINT:WATERGLASS;
            p.frame(-w,y,-l,w,l,glass);
            if(i>0)p.frame(-w,y-1,-l,w,l,PEARL);
            for(int s:SIDES){
                for(int x=-w;x<=w;x++){
                    if(Math.abs(x)==w || x%3==0){
                        p.put(x,y,s*l,x==0?BRASS:MINT);
                        p.put(x,y-1,s*l,x==0?GOLD:TEAL);
                    }
                }
                p.put(w*s,y,0,MINT);
                p.put(w*s,y-1,0,MINT);
            }
        }
        p.box(-2,11,3-d,2,11,d-3,WATERGLASS);
        p.frame(-3,12,3-d,3,d-3,TEAL);
        p.box(-2,12,4-d,2,12,d-4,PEARL);
        for(int x=-3;x<=3;x+=3){
            p.along(x,12,3-d,d-3,BRASS);
            p.put(x,13,0,GOLD);
            if(x!=0)p.put(x,14,0,END_ROD);
        }
        p.box(1,1,d-1,6,1,d-1,MOSS_BLOCK);
        for(int x=1;x<=6;x++)p.put(x,2,d-1,x%2==0?LILY_OF_THE_VALLEY:ALLIUM);
    }

    private static void observatory(Stonework p,int d){
        // Seal the shoulder of the dome, then hollow a well over the table.
        p.box(-8,5,-d-1,8,5,d+1,MINT);
        p.frame(-8,6,-d-1,8,d+1,BOND);
        for(int z=-4;z<=4;z++){
            int w=4-Math.max(0,Math.abs(z)-2);
            p.across(-w,5,z,w,AIR);
        }
        octagon(p,0,6,0,5,7,WATERGLASS);
        for(int s:SIDES){
            for(var side:FACES){
                var q=p.facade(0,0,0,side);
                q.post(s*2,6,5,12,BOND);
                q.put(s*2,7,5,GOLD);
                q.put(s*2,11,5,BRASS);
                q.post(s*4,7,3,11,PEARL);
                q.put(s*4,7,3,LIT);
                q.put(s*4,11,3,BRASS);
                q.put(s*3,7,4,HONEY);
                q.put(s*3,11,4,HONEY);
                q.post(s*3,8,4,10,WATERGLASS);
                q.post(s*2,7,6,11,CUT_COPPER.waxed().weathered());
                q.post(0,7,5,11,HONEY);
            }
            p.put(s*6,7,d,LANTERN);
            p.put(s*6,6,d,WHITE);
            p.post(s*6,6,-d,10,BOND);
            p.put(s*6,11,-d,GOLD);
            p.put(s*6,12,-d,END_ROD);
        }
        octagon(p,0,12,0,5,1,MINT);
        octagon(p,0,12,0,6,1,TEAL);
        // The returning ribs meet at the pivot cap.
        int[] rad={6,5,5,4,3,1};
        for(int j=0;j<rad.length;j++){
            int r=rad[j],y=13+j;
            if(j>0 && rad[j-1]!=r)for(int k=r;k<rad[j-1];k++)octagon(p,0,y-1,0,k,1,TEAL);
            octagon(p,0,y,0,r,1,j==0?MINT:TEAL);
            for(var f:FACES){
                var a=p.facade(0,y,0,f);
                a.put(0,0,r,j==0?GOLD:BRASS);
                a.put(0,-1,r,GOLD);
                if(r>=4)for(int k:SIDES)a.put(k,0,r,WATERGLASS);
            }
        }
        p.post(0,18,0,20,GOLD);
        p.panel(-1,24,0,new Block[]{BRASS,GOLD,LIT}," 11 ","11  ","10  ","11  "," 112");
        // Two brass rails come down from the tumbler. The objective
        // sits high enough to see through the glazed drum.
        for(int s:SIDES){
            p.post(0,10,s,18,IRON_BARS);
            p.put(0,10,s,GOLD);
        }
        for(int u=-3;u<=3;u++){
            int y=9+Math.floorDiv(u+1,2);
            Block metal=Math.abs(u)==3?GOLD:u==-1?IRON:BRASS;
            p.post(u,y-1,0,y,metal);
            if(u>1)p.along(u,y, -1,1,metal);
        }
        p.post(4,10,0,11,AZURE);
        p.put(3,12,0,GOLD);
        p.put(0,10,0,LIT);
        p.box(2,1,d-1,5,2,d-1,BOOKSHELF);
        p.put(2,3,d-1,LANTERN);
        p.put(5,3,d-1,POTTED_BLUE_ORCHID);
    }

    private static void orrery(Stonework p,int d){
        p.box(-8,5,-d-1,8,5,d+1,TEAL);
        p.frame(-8,6,-d-1,8,d+1,MINT);
        base(p,-2,6,0,5,5,2,WHITE);
        octagon(p,-2,7,0,4,6,PEARL);
        for(var f:FACES){
            var q=p.facade(-2,7,0,f);
            q.post(0,0,4,5,BOND);
            q.put(0,2,4,LIT);
            for(int s:SIDES){
                q.post(2*s,0,4,5,QUARTZ_PILLAR);
                q.put(s,2,4,HONEY);
                q.put(2*s,5,4,GOLD);
            }
        }
        needle(p,-2,13,0,5,8,TEAL,MINT);
        p.post(4,6,1,9,BOND);
        p.post(4,6,-1,11,BRASS);
        ring(p,4,12,0,3,GOLD);
        ring(p,4,12,0,2,BRASS);
        p.rib(2,10,0,6,14,0,BLUE);
        p.put(4,12,0,LIT);
        for(int s:SIDES){
            p.post(7*s,6,d*s,9,BOND);
            p.put(7*s,10,d*s,GOLD);
            p.put(7*s,11,d*s,END_ROD);
        }
        p.box(1,1,d-1,5,3,d-1,BOOKSHELF);
        p.put(3,2,d-1,LIT);
        p.put(3,1,d-2,ENCHANTING_TABLE);
    }

    private static void lookout(Stonework p,int d){
        for(int s:SIDES){
            p.box(s*6-1,1,-d+1,s*6+1,2,-d+2,BOND);
            p.post(s*6,2,1-d,9,QUARTZ_PILLAR);
            p.put(s*6,9,1-d,GOLD);
            p.put(s*6,10,1-d,END_ROD);
            for(int j=0;j<=6;j++){
                int y=8-(12*j-j*j)/14;
                p.post((6-j)*s,y,1-d,8-(12*Math.max(j-1,0)-(j-1)*(j-1))/14,IRON_CHAIN);
                if(j%3==0){
                    p.put((6-j)*s,y,1-d,GOLD);
                    p.lamp((6-j)*s,y-1,1-d,0,false);
                }
            }
        }
        p.box(0,1,2,6,1,d-1,BOND);
        tube(p,3,3,1,-1);
        p.box(5,2,2,6,2,d-1,BOOKSHELF);
        p.put(5,3,d-1,LANTERN);
        p.put(-1,1,3,LECTERN);
        mast(p,-6,1,d,12,true);
    }
}
