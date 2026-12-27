package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The Lamp Bearer faces the south road. Water leaves the four spouts
 * under her feet and the receptionist stands on the west landing. */
final class LanternSquare {
    private LanternSquare(){}
    private static final Block GLOVE=POLISHED_DEEPSLATE, ARMOUR=IRON_BLOCK;
    private static final Block EDGE=POLISHED_BLACKSTONE, CLOAK=CONCRETE.blue();
    static final CivicPlan PLAN=new CivicPlan(LanternSquare::build);

    private static void build(Stonework p){
        for(int x=-26;x<=26;x++)for(int z=-26;z<=36;z++){
            int u=Math.abs(x),v=Math.abs(z);
            int r=(int)Math.round(Math.hypot(x,z));
            Block m=(x+z)%4==0?ASHLAR:MID;
            if(r<=23)m=r==23 || r==17?LOW:r==22 || r==16?MINT:r==13?BRASS:r==12?BOND:PALE;
            if(u<6 && v>14)m=u==5?MID:u==4?BRASS:(x+z)%4==0?PALE:BOND;
            if(r<9)m=(x+z)%3==0?SEA_LANTERN:TEAL;
            p.put(x,0,z,m);
            if(r<=8)p.put(x,1,z,WATER);
            else if(r==9 || r==10 && u+v<=13)p.put(x,1,z,r==9?BOND:MID);
            if(r==9 && (x*7+z*3)%5==0)p.put(x,1,z,SEA_LANTERN);
        }
        landings(p);
        // The south lip was a solid course. Keep the walk level on
        // both sides and use its front stone to collect the letters.
        p.put(0,0,10,SEA_LANTERN);
        p.put(0,1,10,GOLD_BLOCK);
        for(int s:SIDES){
            p.put(2*s,1,10,TEAL);
            p.put(2*s,2,10,LANTERN);
            p.put(s,1,10,CHISELED_QUARTZ_BLOCK);
        }
        for(int y=1;y<=7;y++){
            int r=y==7?4:y>=3 && y<=5?2:3;
            base(p,0,y,0,r,r,y==7?2:1,y==1?LOW:y==7?BOND:y==6?GOLD:MID);
        }
        for(Direction face:FACES){
            var q=p.facade(0,0,0,face);
            q.post(-1,2,2,5,QUARTZ_PILLAR);
            q.post(1,2,2,5,QUARTZ_PILLAR);
            q.put(0,3,2,SEA_LANTERN);
            q.across(-1,6,4,1,BOND);
            q.across(-1,5,3,1,PALE);
            q.put(0,5,4,CHISELED_QUARTZ_BLOCK);
            q.put(0,5,5,WATER);
            q.put(-1,5,5,WHITE);
            q.put(1,5,5,WHITE);
            q.put(0,5,6,WHITE);
            q.across(-1,6,5,1,GOLD);
            q.put(0,6,6,LIT);
            // A swimmer can ride this jet up into the enclosed source.
            // The copper skirt and glass collar leave the falling water
            // visible above the rail, with no two-block opening into it.
            for(int side:SIDES){
                q.put(side,2,5,COPPER_GRATE.waxed().weathered());
                q.put(side,3,5,WATERGLASS);
                q.put(0,2,5+side,COPPER_GRATE.waxed().weathered());
                q.put(0,3,5+side,WATERGLASS);
            }
            for(int h=2;h<=4;h++)q.put(0,h,5,WATER.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL,8));
        }
        armour(p);
        shield(p.facade(6,0,5,SOUTH));
        lamp(p.facade(-10,32,3,SOUTH));
        gardens(p);
    }

    private static void landings(Stonework p){
        for(int s:SIDES){
            var side=p.facade(0,0,0,s<0?WEST:EAST);
            side.box(-2,1,6,2,1,11,PALE);
            for(int u=-1;u<=1;u++)side.stair(u,1,12,QUARTZ_STAIRS,NORTH);
            for(int t:SIDES){
                side.post(2*t,1,7,2,LOW);
                side.put(2*t,3,7,LANTERN);
                side.along(2*t,2,8,10,QUARTZ_SLAB);
                side.put(2*t,1,6,GOLD);
            }
        }
        p.box(-14,1,-12,-11,1,-9,LOW);
        p.box(-14,1,-11,-11,1,-10,PALE);
        p.stair(-13,1,-8,POLISHED_DIORITE_STAIRS,NORTH);
        p.stair(-12,1,-8,POLISHED_DIORITE_STAIRS,NORTH);
        p.stair(-13,1,-13,POLISHED_DIORITE_STAIRS,SOUTH);
        p.stair(-12,1,-13,POLISHED_DIORITE_STAIRS,SOUTH);
        for(int z:new int[]{-12,-9}){
            p.post(-14,2,z,6,DARK_OAK_LOG);
            p.along(-14,6,-12,-9,DARK_OAK_LOG);
            p.put(-14,5,z,GOLD);
            p.across(-14,6,z,-11,MINT);
            p.lamp(-11,5,z,1,false);
        }
        p.box(-14,7,-12,-11,7,-9,TEAL);
        p.box(-13,8,-11,-12,8,-10,MINT);
    }

    private static void armour(Stonework p){
        // One heel back, a bent right knee and a travelling cloak.
        for(int s:SIDES){
            int x=2*s,z=s<0?1:-1;
            p.box(x-1,8,z-1,x+1,9,z+2,LOW);
            for(int t=-1;t<=1;t++)p.stair(x+t,9,z+3,POLISHED_DIORITE_STAIRS,NORTH);
            p.box(x-1,10,z-1,x+1,13,z+1,PALE);
            p.box(x-1,13,z,x+1,15,z+2,ARMOUR);
            p.put(x,14,z+3,GOLD);
            p.box(x-1,16,-1,x+1,17,1,MID);
            p.post(x,10,z+2,12,BOND);
            for(int k=0;k<7;k++){
                int d=k/2;
                int u=s*(d+1);
                int trailing=2+k/3;
                p.box(u-1,12+k,-trailing-1,u+1,12+k,-trailing,SKY);
            }
        }
        for(int h=0;h<=6;h++){
            int y=24+h;
            for(int s:SIDES){
                p.box(4*s-1,y,-3,4*s+1,y,-2,CLOAK);
                for(int i=0;i<=3;i++)p.put(i*s,y,-4,SKY);
            }
        }
        for(int k=0;k<16;k++){
            int y=24-k,u=Math.min(8,3+k/3),shift=k/4;
            for(int x=-u;x<=u;x++){
                int z=-4-Math.min(k/3,3)+Math.abs(x)/4;
                p.put(x+shift,y,z,Math.abs(x)==u || k==15?GOLD:x%4==0?SKY:BLUE);
                if(k>0)p.put(x+shift,y+1,z,Math.abs(x)==u?GOLD:x%4==0?SKY:BLUE);
            }
            p.put(shift,y,-5-Math.min(k/3,3),k%4==0?GOLD:BRASS);
        }
        for(int y=16;y<=20;y++){
            int r=5-(y-16)/2;
            base(p,0,y,0,r,3,1,y%2==0?MID:ARMOUR);
            p.put(0,y,3,BLUE);
            p.put(1,y,3,GOLD);
            p.put(-1,y,3,GOLD);
        }
        for(int y=21;y<=28;y++){
            int w=y>=25?5:4;
            base(p,0,y,0,w,3,2,y==21?LOW:y==22?GOLD:PALE);
            if(y>22)for(int s:SIDES){
                p.put(2*s,y,3,ARMOUR);
                p.rib(s,y,3,s*3,y+2,2,BOND);
            }
        }
        p.across(-1,22,4,1,BRASS);
        p.put(0,22,4,LIT);
        p.post(0,24,4,27,GOLD);
        p.across(-1,26,4,1,GOLD);
        p.put(0,26,4,LIT);
        for(int s:SIDES){
            for(int k=0;k<=3;k++){
                int r=k<2?3:2;
                base(p,5*s,26+k,0,r,r,1,k==0?GOLD:k==3?ARMOUR:MID);
                p.put(5*s,26+k,r,k==2?LIT:WHITE);
            }
        }
        p.box(6,22,-1,8,26,1,MID);
        p.box(5,22,0,7,24,4,GLOVE);
        p.box(-8,25,0,-6,27,3,PALE);
        p.box(-10,24,1,-8,26,3,MID);
        p.box(-11,25,2,-9,29,4,PALE);
        p.box(-11,28,2,-9,29,4,GOLD);
        p.box(-12,30,1,-8,31,4,GLOVE);
        p.across(-12,31,5,-8,ARMOUR);
        helm(p);
    }

    private static void helm(Stonework p){
        base(p,0,29,0,3,3,1,LOW);
        for(int h=30;h<=36;h++){
            int u=h==36?2:3;
            base(p,0,h,0,u,u,1,h==30 || h==34?MID:BOND);
        }
        // Deep sight slit and two swept cheek guards.
        p.box(-2,31,3,2,33,3,GLOVE);
        p.across(-2,33,3,2,NIGHT);
        p.across(-3,34,4,3,GOLD);
        for(int s:SIDES){
            p.post(2*s,30,4,32,PALE);
            p.post(3*s,31,4,33,MID);
            p.put(s,33,4,LIT);
            p.put(3*s,34,3,GOLD);
            p.rib(3*s,33,1,6*s,37,0,GOLD);
            p.rib(3*s,32,0,6*s,36,-1,BRASS);
            p.post(6*s,37,-1,38,GOLD);
        }
        p.post(0,30,4,35,ARMOUR);
        p.post(0,32,5,35,GOLD);
        p.put(0,35,5,LIT);
        p.box(-1,36,-1,1,37,1,EDGE);
        p.rib(0,37,1,0,40,-3,INDIGO);
        p.rib(0,39,-2,0,38,-6,SKY);
        p.rib(0,38,-6,0,35,-7,BLUE);
        p.rib(0,36,-7,0,32,-7,INDIGO);
        p.along(0,39,-5,0,SKY);
        p.along(0,38,-4,0,GOLD);
    }

    private static void shield(Stonework p){
        for(int u=-5;u<=5;u++){
            int r=Math.abs(u),low=13+r,top=r==5?27:r>=3?28:29;
            int z=r<=2?2:r<=4?1:0;
            p.post(u,low,z-1,top,LOW);
            p.post(u,low,z,top,BLUE);
            p.put(u,low,z,GOLD);
            p.put(u,top,z,GOLD);
            if(r==5)p.post(u,low,z,top,GOLD);
            if(r==4)for(int y=19;y<=27;y+=4)p.put(u,y,z+1,ARMOUR);
            if(r!=0)p.put(u,22,z+1,GOLD);
            if(r>0 && r<=3)for(int s:SIDES)p.put(u,22+s*r,z+1,BRASS);
        }
        p.post(0,16,3,28,GOLD);
        ring(p,0,22,3,2,GOLD);
        p.put(0,22,4,LIT);
        p.put(0,22,3,ARMOUR);
    }

    private static void lamp(Stonework p){
        base(p,0,0,0,3,3,1,DARK);
        base(p,0,1,0,3,3,1,GOLD);
        base(p,0,2,0,2,2,1,BRASS);
        for(int y=3;y<=7;y++){
            base(p,0,y,0,2,2,1,HONEY);
            p.box(-1,y,-1,1,y,1,LIT);
            for(int s:SIDES)for(int t:SIDES)p.put(2*s,y,2*t,DARK);
        }
        for(Direction f:FACES){
            var side=p.facade(0,0,0,f);
            side.put(0,5,2,LIT);
            side.stair(0,2,3,DEEPSLATE_TILE_STAIRS,NORTH);
            side.corbel(0,7,3,DEEPSLATE_TILE_STAIRS,NORTH);
        }
        base(p,0,8,0,3,3,1,GOLD);
        base(p,0,9,0,3,3,1,DARK);
        base(p,0,10,0,2,2,1,EDGE);
        base(p,0,11,0,1,1,0,BRASS);
        p.post(0,12,0,13,GOLD);
        p.put(0,14,0,LIT);
    }

    private static void gardens(Stonework p){
        for(int s:SIDES)for(int t:SIDES){
            int x=20*s,z=18*t;
            p.box(x-5,0,z-6,x+5,0,z+6,GRASS_BLOCK);
            p.frame(x-5,1,z-6,x+5,z+6,BOND);
            for(int u=-4;u<=4;u++)for(int v=-5;v<=5;v++){
                int r=u*u+v*v;
                if(r>=16)p.leaf(x+u,1,z+v,(u+v)%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                else if(r>=4)p.put(x+u,1,z+v,(u+v)%2==0?WHITE_TULIP:ALLIUM);
            }
            p.box(x-1,1,z-1,x+1,1,z+1,PALE);
            p.post(x,2,z,10,QUARTZ_PILLAR);
            base(p,x,8,z,2,2,1,LOW);
            base(p,x,9,z,2,2,1,GOLD);
            base(p,x,10,z,2,2,1,ASHLAR);
            needle(p,x,11,z,2,6,BLUE,GOLD);
            for(Direction side:FACES){
                var b=p.facade(x,0,z,side);
                b.put(0,2,1,CHISELED_QUARTZ_BLOCK);
                b.put(0,7,1,GOLD);
                b.lamp(0,7,2,3,false);
            }
            flambeau(p,11*s,0,17*t);
            for(int v:new int[]{-6,6})p.put(x,2,z+v,LANTERN);
        }
        for(int s:SIDES){
            var side=p.facade(21*s,0,1,s<0?EAST:WEST);
            for(int t:SIDES){
                side.post(5*t,1,-3,7,STRIPPED_DARK_OAK_LOG);
                side.post(5*t,1,2,7,STRIPPED_DARK_OAK_LOG);
                side.put(5*t,2,2,GOLD);
                side.put(5*t,5,2,LIT);
                side.lamp(4*t,6,2,2,false);
                side.across(-5,7,2,5,DARK_OAK_LOG);
            }
            for(int x=-6;x<=6;x++)for(int z=-4;z<=3;z++){
                int y=10-Math.abs(z);
                boolean stripe=Math.abs(x)%4<=1;
                side.put(x,y,z,stripe?WOOL.white():s<0?WOOL.red():WOOL.blue());
                if(z==3)side.put(x,y-1,z,stripe?WOOL.white():WOOL.yellow());
            }
            side.across(-4,1,-3,4,SPRUCE_PLANKS);
            side.across(-4,1,0,4,DARK_OAK_PLANKS);
            side.put(-2,2,0,s<0?CAKE:WOOL.lightBlue());
            side.put(0,1,0,s<0?SMOKER:LOOM);
            side.put(2,2,0,POTTED_FERN);
            side.put(-3,2,-3,LANTERN);
            side.put(3,2,-3,CRAFTING_TABLE);
            side.put(3,3,-3,LANTERN);
            for(int u=-3;u<=3;u++)p.stair(s*20+u,1,28,DARK_OAK_STAIRS,SOUTH);
            for(int u:new int[]{-4,4}){
                p.post(s*20+u,1,28,2,LOW);
                p.put(s*20+u,3,28,LANTERN);
            }
        }
    }
}
