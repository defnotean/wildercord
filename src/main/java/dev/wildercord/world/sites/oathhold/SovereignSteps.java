package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Four real approaches. The river ends in a level crossing at the foot
 * of the central stair. Its two broad landings overlook the city. */
final class SovereignSteps {
    private SovereignSteps(){}
    private static final CivicPlan STEPS=new CivicPlan(SovereignSteps::draw);
    static void place(OathholdCanvas c){STEPS.place(c);}
    static CivicPlan plan(){return STEPS;}

    private static void draw(Stonework p){
        for(int sign:SIDES){
            var flank=p.facade(sign*184,0,-128,sign>0?EAST:WEST);
            flank.box(-84,0,0,84,19,3,LOW);
            flank.box(-84,15,0,84,16,4,PALE);
            for(int x=-77;x<=77;x+=14){
                flank.box(x-1,0,3,x+1,21,5,ASHLAR);
                flank.across(x-1,21,5,x+1,BOND);
                flank.put(x,20,6,LIT);
            }
        }
        p.box(-184,0,-46,184,18,-42,ASHLAR);
        p.box(-184,15,-44,184,16,-41,PALE);
        p.across(-184,17,-42,184,DARK);
        for(int x=-174;x<=174;x+=12){
            if(Math.abs(x)<24 || Math.abs(x+132)<14 || Math.abs(x-80)<14 || Math.abs(x-150)<14)continue;
            p.box(x-5,0,-41,x+5,14,-41,LOW);
            mould(p,x,1,-40,5,7,6,PALE);
            shaft(p,x-6,0,-40,15,false);
            for(int t:SIDES)p.post(x+t*3,2,-40,9,QUARTZ_PILLAR);
            lancet(p,x,3,-40,2,4,4,AZURE,LIT);
            p.across(x-5,14,-40,x+5,BOND);
            p.across(x-6,16,-39,x+6,MID);
            p.across(x-5,18,-41,x+5,PALE);
            p.put(x-6,18,-41,GOLD);
            p.put(x-6,19,-41,LANTERN);
        }
        for(int x:new int[]{-132,80,150}){
            for(int s:SIDES){
                int u=x+s*11;
                turret(p,u,0,-44,4,24,12,x==80);
                banner(p,u,20,-38,2,11,x==80?TEAL:BLUE);
            }
            flight(p,x,5,30,false);
        }
        for(int s:SIDES){
            turret(p,s*23,0,-43,6,29,18,false);
            banner(p,s*23,24,-35,2,15,BLUE);
            StoneVigil.statuette(p,s*17,0,-16,SOUTH);
            garden(p,s*38);
        }
        p.box(-13,-5,-10,13,0,-9,ASHLAR);
        p.box(-17,0,-15,17,0,-9,PALE);
        flight(p,0,11,15,true);
        for(int z=-89;z<=-46;z++)for(int x=-11;x<=11;x++)p.put(x,16,z,paving(x,z));
        for(int s:SIDES)for(int k:new int[]{-54,-67,-79})flambeau(p,10*s,17,k);
        // The blade of the oath points back down the stair to the city.
        for(int d=-8;d<=8;d++)for(int x=-8;x<=8;x++){
            int r=x*x+d*d;
            if(r>72)continue;
            Block stone=r>=53?BRASS:r>=46?GOLD:BLUE;
            if((Math.abs(x)==1 && d>=-2 && d<=5) || (d==-2 && Math.abs(x)<=4)
                    || (x==0 && (d==6 || d< -2 && d>= -5)))stone=GOLD;
            else if(x==0 && d>-2 && d<6)stone=WHITE;
            p.put(x,16,-65+d,stone);
        }
        p.put(0,16,-67,LIT);
    }

    private static void flight(Stonework p,int x,int r,int first,boolean main){
        int y=0;
        for(int k=first;k<=52;k++){
            boolean tread=main?k<=19 || (k>=27 && k<=32) || (k>=41 && k<=45)
                    :k<=37 || (k>=42 && k<=49);
            if(tread)y++;
            p.box(x-r-1,0,-k,x+r+1,y,-k,ASHLAR);
            p.box(x-r-1,y+1,-k,x+r+1,24,-k,AIR);
            for(int i=-r;i<=r;i++){
                Block step=Math.abs(i)==r?DEEPSLATE_TILE_STAIRS:
                        Math.abs(i)<=2?QUARTZ_STAIRS:POLISHED_DIORITE_STAIRS;
                if(tread)p.stair(x+i,y,-k,step,NORTH);
                else p.put(x+i,y,-k,paving(i,-k));
            }
            if(k>=50)continue;
            for(int s:SIDES){
                int post=x+s*(r+1);
                p.put(post,y,-k,DARK);
                p.put(post,y+1,-k,PALE);
                if(k==first || k==37 || k==48 || main && k==23){
                    p.put(post,y+2,-k,GOLD);
                    flambeau(p,post,y+3,-k);
                }else if(tread)p.stair(post,y+2,-k,QUARTZ_STAIRS,NORTH);
            }
        }
    }

    private static Block paving(int u,int z){
        int a=Math.abs(u);
        if(a==4 || a==9)return z%5==0?LIT:GOLD;
        if(a<4)return a==0 && z%4==0?SKY:BLUE;
        return a==10 || a==11?LOW:(z+u)%2==0?PALE:BOND;
    }

    private static void garden(Stonework p,int x){
        p.box(x-6,16,-83,x+6,16,-54,GRASS_BLOCK);
        for(int z:new int[]{-74,-61}){
            p.frame(x-6,17,z-6,x+6,z+6,BOND);
            for(int s:SIDES){
                for(int k=-5;k<=5;k++){
                    p.leaf(x+s*5,17,z+k,AZALEA_LEAVES);
                    p.leaf(x+k,17,z+s*5,FLOWERING_AZALEA_LEAVES);
                    if(k%2==0)p.put(x+k,17,z+s*4,WHITE_TULIP);
                }
            }
            base(p,x,17,z,3,3,2,PALE);
            base(p,x,17,z,2,2,2,WATER);
            p.post(x,17,z,19,CHISELED_QUARTZ_BLOCK);
            p.put(x,20,z,SEA_LANTERN);
            p.put(x,21,z,LIGHTNING_ROD.waxed().unaffected());
        }
    }
}
