package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;

/** Long arcades, a cold indoor pool, a heated outdoor plunge and the
 * copper dome of the shell. Both passages connect to the inland street. */
final class ShellBaths {
    private ShellBaths(){}
    static final int X=533,Z=-266;
    private static final Block TERRACE=SMOOTH_SANDSTONE;
    static final CivicPlan PLAN=new CivicPlan(p->build(p.facade(X,0,Z,SOUTH)),true);

    static void place(OathholdCanvas c){
        if(!c.intersects(489,-287,577,-222))return;
        PLAN.place(c);
        c.lecternBook(X-10,1,Z+39,SOUTH,"The Long Breath","Keeper of the Shell",List.of(
            "Travel worn? Take the warm pool under the open sky. Wading in the water for five seconds restores you. You can breathe under water for four minutes afterwards.",
            "Wait a full day between baths. The cold pool inside is for getting tar off. Leave your shoes on the steps. Last one out, shut the door on the wind."));
        c.lecternBook(X+11,1,Z+2,WEST,"A Tin Dipper","The laundress",List.of(
            "Once the water reached the lamps, all we had was the cold pool, the little one inside. We filled the bowls from there. That's when I met the girl with the bell rope.",
            "I told her the tide would turn. She asked me which way. I had never thought of it as a choice. Now she comes to sit by the kiln when it rains."));
        c.lecternBook(X-30,1,Z+20,EAST,"Boil, Scrub, Repeat","Ashes on the page",List.of(
            "I get eight shirts per tub, or twelve pair of socks, or one boy who went to work with his father at the slip.",
            "When you go out, if you see that boy, tell him I've found his other boot. It was in a basket of sheets. He's got till the tide turns or I plant a flower in it."));
    }

    private static void build(Stonework p){
        for(int x=-42;x<=42;x++){
            p.along(x,0,-20,44,ASHLAR);
            for(int z=-18;z<=41;z++){
                int frame=Math.floorMod(x,8),stripe=Math.floorMod(z-2,8);
                Block tile=frame==0 && stripe==0?LIT:frame==0 || stripe==0?PALE:frame==1 || stripe==1?
                    (Math.abs(x)<20?TERRACE:BRICKS):(x+z)%4==0?BOND:WHITE;
                p.put(x,0,z,tile);
            }
            if(x>=3 && Math.abs(x)%14<=6)p.stair(x,1,44,STONE_BRICK_STAIRS,SOUTH);
        }
        for(int s:SIDES){
            side(p.facade(s*26,0,10,s>0?WEST:EAST),s<0);
            for(int u:new int[]{-10,10}){
                int x=26*s+u;
                for(int t:new int[]{-15,35}){
                    p.post(x,1,t,13,QUARTZ_PILLAR);
                    p.put(x,14,t,LIT);
                }
            }
            p.box(s*16,1,-16,s*16,24,16,BRICKS);
            for(int z:new int[]{-15,0,15})shaft(p,16*s,1,z,19,true);
            for(int u:new int[]{-8,8}){
                var q=p.facade(16*s,0,u,s>0?EAST:WEST);
                arch(q,0,1,0,4,7,5,2,PALE,WHITE);
                q.across(-6,17,1,6,PALE);
                lancet(q,0,15,0,3,4,3,WATERGLASS,HONEY);
            }
            front(p.facade(0,0,s*16,s>0?SOUTH:NORTH),s>0);
        }
        // The dome's drum sits on a hollow square hall.
        for(int y=21;y<26;y++)p.frame(-16,y,-16,16,16,y%3==0?PALE:BRICKS);
        p.box(-17,25,-17,17,25,17,TEAL);
        p.frame(-18,25,-18,18,18,MINT);
        for(int x=-14;x<=14;x++)for(int z=-14;z<=14;z++)
            if(Math.hypot(x,z)<=14.5)p.put(x,25,z,AIR);
        dome(p);
        pool(p,30,9,6,true);
        pool(p,0,7,7,false);
        for(int s:SIDES){
            for(int z:new int[]{-10,10,22,37}){
                int x=12*s;
                garden(p,x,z);
            }
            for(int z:new int[]{-5,5,26,34}){
                var a=p.facade(13*s,0,z,s>0?WEST:EAST);
                a.across(-2,1,0,2,SMOOTH_QUARTZ);
                a.across(-2,2,-1,2,PALE);
                a.put(-2,2,0,NETHER_BRICK_WALL);
                a.put(2,2,0,NETHER_BRICK_WALL);
                a.put(2,3,0,LANTERN);
            }
        }
        for(int x:new int[]{-22,22})for(int z:new int[]{8,25}){
            var q=p.facade(x,0,z,x>0?WEST:EAST);
            q.across(-2,1,1,2,DARK_OAK_PLANKS);
            q.across(-1,2,1,1,WOOL.white());
            q.put(2,2,1,POTTED_FERN);
            q.put(-2,2,1,LANTERN);
        }
    }

    private static void front(Stonework a,boolean sea){
        a.box(-16,1,0,16,25,0,BRICKS);
        arch(a,0,1,0,7,9,6,2,WHITE,PALE);
        for(int s:SIDES){
            int x=12*s;
            if(sea)banner(a,x,14,2,2,12,TEAL);
            else lancet(a,x,5,0,3,8,5,HONEY,LIT);
            for(int u:new int[]{9,16}){
                a.post(u*s,1,1,19,BOND);
                a.put(u*s,4,1,GOLD);
                a.put(u*s,16,1,GOLD);
            }
            a.rib(0,29,2,16*s,19,2,BOND);
            a.rib(0,30,2,16*s,20,2,PALE);
            a.rib(0,31,2,16*s,21,2,TEAL);
            a.rib(0,32,2,16*s,22,2,MINT);
            a.rib(0,29,1,16*s,19,1,BRICKS);
            for(int j=0;j<15;j++)a.post(j*s,19,1,29-j*10/16,BRICKS);
        }
        a.across(-17,18,2,17,WHITE);
        a.across(-17,19,2,17,GOLD);
        for(int i=-7;i<=7;i++){
            int y=10+profile(i,8,6);
            a.put(i,y,1,i%2==0?BRASS:WHITE);
        }
        a.panel(-10,27,3,new Block[]{WHITE,SMOOTH_SANDSTONE,BRASS,TEAL,WATERGLASS,LIT},
            "        00000        ",
            "      000101000      ",
            "     01001010010     ",
            "     00101010100     ",
            "      010101010      ",
            "  444  0101010  444  ",
            " 43344  01510  44334 ",
            "44  344  202  443  44",
            "333333444444443333333");
        a.along(0,17,-3,1,DARK);
        panier(a,0,16,0,7);
    }

    private static void side(Stonework q,boolean laundry){
        q.box(-26,1,-11,26,15,-11,BRICKS);
        q.box(-26,1,-10,-26,15,8,BRICKS);
        q.box(26,1,-10,26,15,8,BRICKS);
        q.box(-27,15,-12,27,15,9,MINT);
        q.box(-27,16,-12,27,16,9,TEAL);
        q.frame(-27,16,-12,27,9,WHITE);
        for(int u=-22;u<=22;u++){
            var glass=Math.floorMod(u,5)==0?GOLD:Math.floorMod(u,5)==2?LIT:PEARL;
            for(int z=-3;z<=2;z++)q.post(u,15,z,16,(z==-3 || z==2)?MINT:glass);
        }
        for(int i=-2;i<=2;i++){
            int x=i*10;
            q.box(x-5,11,7,x+5,15,8,BRICKS);
            arch(q,x,1,8,3,8,5,2,PALE,BOND);
            if(i==0)arch(q.facade(0,0,-11,NORTH),0,1,0,3,8,5,2,BOND,WHITE);
            else{
                lancet(q.facade(0,0,-11,NORTH),x,5,0,3,4,3,HONEY,LIT);
                var r=q.facade(x,0,-8,SOUTH);
                if(laundry)linen(r);
                else kiln(r);
            }
            panier(q,x,14,3,6);
            q.post(x+5,1,7,14,QUARTZ_PILLAR);
            q.post(x+5,1,8,14,BOND);
            q.put(x+5,8,9,GOLD);
            q.put(x+5,14,8,TEAL);
            q.across(x-5,15,9,x+5,BOND);
            q.put(x,16,4,SEA_LANTERN);
            if(i<2){
                q.post(x+5,14,9,17,PALE);
                q.put(x+5,18,9,BRASS);
                q.put(x+5,19,9,LANTERN);
                for(int j=0;j<5;j++)
                    q.leaf(x+5,16-j,10,j%3==1?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }
        }
        for(int d:SIDES){
            var f=q.facade(d*26,0,0,d>0?EAST:WEST);
            arch(f,0,1,0,3,6,5,2,WHITE,PALE);
            for(int t:SIDES){
                f.post(t*6,1,1,15,QUARTZ_PILLAR);
                f.put(t*6,9,2,GOLD);
            }
            f.across(-10,13,1,9,BOND);
            if(laundry)turret(q,22*d,17,-6,4,10,10,true);
        }
    }

    private static void linen(Stonework q){
        q.box(-3,1,-1,3,8,0,STRIPPED_DARK_OAK_LOG);
        for(int y:new int[]{1,4,7}){
            q.across(-3,y,1,3,OAK_PLANKS);
            q.across(-2,y+1,1,2,WOOL.white());
            q.put(-2,y+2,1,CARPET.white());
            q.put(-1,y+2,1,WOOL.white());
            q.put(1,y+2,1,WOOL.white());
        }
        q.put(-3,1,3,WATER_CAULDRON);
        q.put(-2,1,3,CAULDRON);
        q.put(2,1,3,BARREL);
        q.put(2,2,3,LANTERN);
    }

    private static void kiln(Stonework q){
        q.box(-3,1,-1,3,7,1,STONE_BRICKS);
        q.box(-2,2,1,2,5,1,AIR);
        mould(q,0,1,2,3,3,2,WHITE);
        for(int t=-2;t<=2;t++){
            q.put(t,2,1,CAMPFIRE);
            q.put(t,2,2,IRON_BARS);
            q.put(t,3,2,IRON_BARS);
        }
        q.across(-3,1,2,3,BRICKS);
        q.box(-2,8,-1,2,23,1,BRICKS);
        for(int y:new int[]{12,17,22,24}){
            q.box(-3,y,-2,3,y,2,y==17?LOW:PALE);
        }
        q.box(-1,25,0,1,25,0,CAMPFIRE);
        q.box(-2,26,-1,2,26,1,BRICKS);
        q.put(0,7,2,LIT);
    }

    private static void garden(Stonework p,int x,int z){
        base(p,x,1,z,2,2,1,MID);
        base(p,x,2,z,2,2,1,TERRACOTTA);
        for(int u=-2;u<=2;u++)for(int v=-2;v<=2;v++)if(Math.abs(u)+Math.abs(v)<=3){
            p.leaf(x+u,3,z+v,(u+v)%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            if(Math.abs(u)+Math.abs(v)<2)p.leaf(x+u,4,z+v,AZALEA_LEAVES);
        }
        p.put(x,3,z,LIT);
        p.put(x,5,z,LANTERN);
    }

    private static void pool(Stonework p,int z,int w,int d,boolean warm){
        for(int a=-w;a<=w;a++)for(int v=-d;v<=d;v++){
            int b=z+v,corner=Math.abs(a)+Math.abs(v);
            if(corner>w+d-2)continue;
            boolean edge=Math.abs(a)==w || Math.abs(v)==d || corner==w+d-2;
            p.put(a,-2,b,(a*a+v*v)%8==0?SEA_LANTERN:warm?PRISMARINE_BRICKS:DARK_PRISMARINE);
            if(edge){
                p.put(a,-1,b,MINT);
                p.put(a,0,b,(a+v)%2==0?WHITE:TERRACE);
            }else{
                p.put(a,-1,b,WATER);
                p.put(a,0,b,AIR);
            }
        }
        for(int s:SIDES)for(int t:SIDES){
            p.put(s*(w-2),1,z+t*d,GOLD);
            p.put(s*(w-2),2,z+t*d,LANTERN);
        }
        if(!warm){
            base(p,0,-1,z,2,2,1,BOND);
            base(p,0,0,z,2,2,1,MINT);
            p.post(0,1,z,4,QUARTZ_PILLAR);
            for(int y:new int[]{2,5}){
                int r=y==2?2:1;
                base(p,0,y,z,r,r,1,WHITE);
                for(int s:SIDES){
                    p.put(s*r,y+1,z,SEA_LANTERN);
                    p.put(0,y+1,z+s*r,SEA_LANTERN);
                }
            }
            p.put(0,6,z,GOLD);
            p.put(0,7,z,SEA_LANTERN);
            for(Direction direction:FACES){
                var f=p.facade(0,0,z,direction);
                f.box(0,0,3,0,4,3,WATER.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL,8));
                f.put(0,5,2,WATER);
                f.put(0,5,3,WATER.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL,1));
                for(int cheek:SIDES){
                    f.put(cheek,5,2,MINT);
                    f.put(cheek,5,1,PALE);
                }
                f.put(0,4,2,BOND);
                f.put(0,4,1,PALE);
            }
        }
    }

    private static void dome(Stonework p){
        for(int y=0;y<=19;y++){
            double t=Math.max(0,y-5)/14.;
            int r=(int)Math.round(16*Math.sqrt(1-t*t));
            double prev=Math.max(0,y-6)/14.;
            int old=(int)Math.round(16*Math.sqrt(1-prev*prev));
            for(int x=-17;x<=17;x++)for(int z=-17;z<=17;z++){
                double d=Math.hypot(x,z);
                if(d<r-1.2 || d>old+.45)continue;
                int seam=(int)Math.abs(Math.sin(Math.atan2(z,x)*8)*d);
                Block tile=y==0 || y==5?GOLD:y<5?(seam<2?BOND:y==2?LIT:HONEY):seam==0?MINT:TEAL;
                if(y>5 && (y>16 || seam==0)){
                    tile=(y%4==0 || y==18)?PEARLESCENT_FROGLIGHT:y>16?HONEY:GOLD;
                }
                if(y==12 && seam>=1)tile=SEA_LANTERN;
                p.put(x,26+y,z,tile);
            }
        }
        base(p,0,45,0,4,4,1,BRASS);
        mast(p,0,46,0,6,false);
        for(int i=0;i<8;i++)ray(p,0,53,0,i*Math.PI/4,0,4,GOLD);
        p.put(0,53,0,LIT);
        panier(p,0,44,0,20);
        for(int s:SIDES){
            panier(p,0,25,13*s,7);
            panier(p,s*13,25,0,7);
        }
    }
}
