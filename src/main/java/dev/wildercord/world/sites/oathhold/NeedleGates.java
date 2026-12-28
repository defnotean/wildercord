package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Twin trades on either side of the palace stairs. Keep the turn
 * at 208 open all the way through to the long wall walk. */
final class NeedleGates {
    private NeedleGates(){}
    static final Block WOOD=STRIPPED_DARK_OAK_LOG,PINE=STRIPPED_SPRUCE_LOG;
    static final Block CORAL=WOOL.red(),PINK=WOOL.pink(),MILK=WOOL.white(),FLAX=WOOL.yellow();
    static final Block LEAF=WOOL.lime(),LICHEN=WOOL.green(),MULBERRY=WOOL.purple(),IRIS=WOOL.magenta();
    static final Block LIME=STAINED_GLASS.lime(),LAVENDER=STAINED_GLASS.purple();
    static final CivicPlan PLAN=new CivicPlan(NeedleGates::plan,true);
    static void place(OathholdCanvas c){
        if(!c.intersects(-218,-49,218,-4) || c.clipMinLx()>-185 && c.clipMaxLx()<185)return;
        PLAN.place(c);
        c.lecternBook(-201,1,-40,SOUTH,"The short measure","Hett at the Still",List.of(
            "The first bottle has a line for a man and a line for a horse. I was nine. I filled to the wrong one. The horse made such a fuss.",
            "It was the smallest horse in the ward. I carried it home in my hat.",
            "I keep toy horses for the night rounds. Four beds to a house, eleven houses close under the outer wall. Take the warm sheet to the foot of the bed. They'll ask you for the news."));
        c.lecternBook(201,1,-40,SOUTH,"A quilt for the road","The Eye of the Needle",List.of(
            "The cutters wanted all the squares the same. A coat is a coat, they said. A brave girl cut her square in the shape of a fish.",
            "Her brother cut a pan to fry it in. I gave up and let the whole ward at the scissors.",
            "Bring back something from a hard road. Someone under the wall will know it. Ask them what they'd like to sew."));
    }
    private static void plan(Stonework p){
        FoxLoom.yards(p);
        for(int s:SIDES){
            boolean east=s>0;
            for(int x=185;x<=218;x++)for(int z=-43;z<=-33;z++){
                int line=abs(2*z+75),span=abs(x-208);
                int point=abs(floorMod(x-194+4,8)-4)*2+line;
                Block b=line<6?PALE:MID;
                if(line==7)b=BOND;
                if(span<=2)b=PALE;
                if((line==5 && span>=2) || line>=5 && span==2)b=east?COPPER_ROSE:MINT;
                if(span==2 && line==5)b=GOLD;
                if(point<=5 && line<=3)b=point==5?(east?INDIGO:TEAL):point==3?(east?CORAL:LEAF):LIT;
                if(point==3 && line==3)b=east?PINK:FLAX;
                if(line==9 && span>3)b=abs(x-194)%4==0?LIT:ASHLAR;
                p.put(s*x,0,z,b);
            }
            var house=p.facade(194*s,0,-44,SOUTH);
            bench(house,east);
            if(east)needle(house);
            else still(house);
            barrow(p.facade(214*s,0,-44,SOUTH),east);
            stretcher(p.facade(191*s,0,-33,NORTH),east);
            hedge(p.facade(214*s,0,-33,NORTH),east);
            standard(p.facade(203*s,0,-38,EAST),east);
            p.across(203*s-2,0,-40,203*s+2,CHISELED_COPPER.waxed().weathered());
            p.put(201*s,0,-40,GOLD);
        }
    }

    private static void bench(Stonework p,boolean sewing){
        Block cloth=sewing?CORAL:LICHEN,flash=sewing?PINK:LEAF;
        Block edge=sewing?INDIGO:TEAL;
        p.box(-5,0,-4,5,0,3,BIRCH_PLANKS);
        p.frame(-5,0,-4,5,3,PINE);
        p.box(-5,1,-4,5,6,-4,WOOD);
        p.box(-4,2,-4,4,5,-4,sewing?LAVENDER:HONEY);
        for(int a:SIDES){
            for(int z:new int[]{-4,3}){
                int v=a*5;
                p.post(v,1,z,7,WOOD);
                p.put(v,1,z,LOW);
                p.put(v,2,z,COPPER_ROSE);
                p.put(v,6,z,GOLD);
                p.corbel(a*4,6,z,SPRUCE_STAIRS,a>0?EAST:WEST);
                p.corbel(v,6,z+(z<0?1:-1),SPRUCE_STAIRS,z<0?NORTH:SOUTH);
                if(z==3)p.lamp(a*6,6,z,2,!sewing);
            }
            p.along(a*5,7,-4,3,WOOD);
            p.along(a*5,1,-3,0,PINE);
            for(int z=-3;z<=0;z++){
                p.put(5*a,2,z,z==0?LANTERN:sewing?z==-2?PINK:MULBERRY:z==-1?POTTED_FERN:POTTED_ALLIUM);
                if(z%2==0)p.lamp(5*a,6,z,2,sewing);
            }
            // Glass fronted cabinet and two rows of folded linen or bottles.
            p.box(2*a-1,1,-3,2*a+1,5,-3,PINE);
            for(int x=2*a-1;x<=2*a+1;x++)for(int y:new int[]{2,4}){
                int d=abs(x)+y/2;
                Block b=sewing?d%3==0?MILK:d%3==1?IRIS:CORAL:
                    d%3==0?LIME:d%3==1?FIREGLASS:WATERGLASS;
                p.put(x,y,-3,b);
                p.ledge(x,y-1,-2,SPRUCE_SLAB);
                p.put(x,y,-2,sewing?d%2==0?CARPET.white():CARPET.red():
                    d%3==1?POTTED_CRIMSON_FUNGUS:d%3==2?FLOWER_POT:BREWING_STAND);
            }
            p.post(4*a,1,-3,6,edge);
            p.lamp(a*3,6,1,2,sewing);
        }
        p.post(0,1,-3,5,BOND);
        p.post(0,2,-3,4,LIT);
        p.put(0,1,-2,sewing?LOOM:WATER_CAULDRON);
        p.across(-3,1,3,3,WOOD);
        for(int i=-3;i<=3;i++){
            p.put(i,1,3,i%2==0?CHISELED_COPPER.waxed().exposed():PINE);
            p.put(i,2,3,i==0?LANTERN:sewing?i==-3?FLOWER_POT:i==2?POTTED_POPPY:
                i%2==0?CARPET.pink():CARPET.lightBlue():
                i==-3?BREWING_STAND:i==2?POTTED_FERN:i%2==0?CARPET.lime():FLOWER_POT);
        }
        // Hang cloth along the leading edge. The back corners
        // leave the stone fliers of the high walk clear.
        p.box(-6,7,-4,6,7,3,WOOD);
        p.box(-4,7,-3,4,7,1,sewing?LAVENDER:HONEY);
        p.box(-5,8,-4,5,8,3,edge);
        for(int x=-6;x<=6;x++){
            int f=abs(x);
            for(int z=-4;z<=4;z++){
                if(f==6 && z< -1)continue;
                int v=max(2*f,3*abs(z));
                int y=v>=12?7:v>8?8:9;
                Block b=x%4==0?flash:x%2==0?MILK:cloth;
                if(f==6 || z==4)b=(x+z)%2==0?cloth:MILK;
                p.put(x,y,z,b);
                if(v==12 && (x+z)%2==0)p.put(x,y-1,z,flash);
            }
            if(x%2==0){
                p.put(x,6,4,x==0?GOLD:cloth);
                p.put(x,5,4,f==4?LIT:flash);
            }
        }
    }

    /** A cut glass receiver. The liquid has its own meniscus behind
     * the clear shell, with hot beads rising toward the condenser. */
    private static void still(Stonework p){
        for(int a:SIDES){
            p.post(4*a,9,0,15,WOOD);
            p.across(4*a-1,15,0,4*a+1,COPPER_ROSE);
            p.post(5*a,13,0,15,COPPER);
            p.post(5*a,11,0,12,MINT);
            p.rib(5*a,11,0,6*a,10,0,TEAL);
            p.post(6*a,8,0,10,TEAL);
            p.lamp(6*a,7,0,3,true);
            p.rib(4*a,14,0,6*a,16,0,LICHEN);
            p.rib(6*a,16,0,6*a,17,0,LEAF);
            p.put(5*a,16,0,LEAF);
            p.rib(4*a,14,0,4*a,18,0,LICHEN);
            p.rib(4*a,18,0,5*a,19,0,LEAF);
        }
        base(p,0,10,0,4,3,2,WOOD);
        base(p,0,11,0,4,3,2,BRASS);
        base(p,0,12,0,3,3,2,GOLD);
        for(int y=12;y<=19;y++){
            int r=y==19?1:y==18||y==12?2:3;
            for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
                double q=hypot(i,j);
                if(q>r+.31)continue;
                boolean edge=q>r-.7;
                Block dye=(i==1 && j==-1 || i==-1 && j==1)?LIT:y<15?FIREGLASS:HONEY;
                Block glass=i==-2 && j>=0 && y>14?PEARL:WATERGLASS;
                p.put(i,y,j,edge?glass:y>15?abs(i)+abs(j)==0 && (y==17 || y==19)?LIT:AIR:dye);
            }
        }
        base(p,0,20,0,2,2,1,COPPER_ROSE);
        base(p,0,21,0,1,1,0,PINE);
        p.put(0,21,1,GOLD);
        p.rib(0,22,0,3,22,0,COPPER);
        p.rib(3,22,0,4,21,0,COPPER);
        p.put(4,20,0,LIT);
        p.rib(0,21,0,-1,22,0,COPPER);
        p.rib(-1,22,0,-3,22,0,COPPER);
        p.post(-3,20,0,21,COPPER);
        p.put(-3,19,0,HONEY);
        // The little sprig appears even from the wall walk.
        for(int a:SIDES){
            p.rib(0,11,4,a*3,12,4,LICHEN);
            p.rib(a*3,12,4,a*4,14,3,LEAF);
            p.put(a*2,13,4,LEAF);
        }
        p.panel(-2,14,5,new Block[]{FLAX,LIT,MILK},
            "  0  "," 202 ","00100"," 202 ","  0  ");
    }

    /** Thread passes through the eye, round the back of the other
     * bobbin and down to a patch of red on the worktable. */
    private static void needle(Stonework p){
        for(int a:SIDES){
            int x=a*4,top=a<0?16:14;
            base(p,x,9,0,2,2,1,WOOD);
            base(p,x,10,0,2,2,1,GOLD);
            for(int y=11;y<=top;y++){
                Block silk=a<0?(y%2==0?PINK:CORAL):(y%2==0?WOOL.cyan():WOOL.lightBlue());
                base(p,x,y,0,2,2,2,silk);
                p.put(x, y, 2,a<0?CORAL:WOOL.cyan());
            }
            base(p,x,top+1,0,2,2,1,BRASS);
            base(p,x,top+2,0,2,2,1,PINE);
            p.put(x,top+3,0,GOLD);
            p.put(x,top+4,0,LIT);
        }
        p.post(0,10,1,17,IRON_BLOCK);
        p.rib(0,17,1,1,18,1,WHITE);
        p.rib(0,17,1,-1,18,1,PALE);
        for(int a:SIDES){
            p.post(a,18,1,22,a>0?WHITE:PALE);
            p.put(a,22,1,GOLD);
        }
        p.put(0,23,1,WHITE);
        p.put(0,22,1,GOLD);
        p.along(0,20,-1,3,CORAL);
        p.rib(-4,15,3,0,20,3,CORAL);
        p.rib(-4,15,3,-5,12,3,PINK);
        p.rib(-5,12,3,-4,8,4,CORAL);
        p.rib(0,20,-1,3,21,-2,CORAL);
        p.rib(3,21,-2,5,20,-2,PINK);
        p.rib(5,20,-2,6,16,-1,CORAL);
        p.rib(6,16,-1,6,12,2,CORAL);
        p.rib(6,12,2,5,9,3,PINK);
        p.panel(-3,14,4,new Block[]{INDIGO,CORAL,WHITE,LIT,WOOL.cyan(),PINK},
            "0023200","0124210","2205022","3455543","2205022","0124210","0023200");
        for(int a:SIDES){
            p.rib(3*a,12,3,5*a,11,2,GOLD);
            p.put(4*a,10,3,BRASS);
            p.lamp(5*a,9,3,1,true);
        }
    }

    private static void barrow(Stonework p,boolean east){
        Block dye=east?MULBERRY:LIME,trim=east?PINK:FLAX;
        p.box(-2,0,-2,2,0,3,PINE);
        for(int s:SIDES){
            p.post(2*s,1,-2,5,WOOD);
            p.put(2*s,4,-2,BRASS);
            p.rib(2*s,5,-2,2*s,6,0,COPPER_ROSE);
            p.rib(2*s,6,0,2*s,5,3,WOOD);
            p.lamp(2*s,4,3,1,!east);
            p.post(2*s,1,2,2,WOOD);
            p.put(2*s,1,3,CHISELED_COPPER.waxed().unaffected());
            // Leave a step on both sides of the axle for the cook.
            p.put(2*s,1,0,SPRUCE_PLANKS);
            p.put(s,2,-2,BOOKSHELF);
            p.put(s,1,-2,BARREL);
        }
        p.across(-2,1,2,2,PINE);
        p.put(0,1,-2,east?CARTOGRAPHY_TABLE:SMOKER);
        p.put(0,2,-2,east?BOOKSHELF:COPPER);
        p.post(0,3,-2,7,east?WOOD:COPPER_ROSE);
        p.put(0,8,-2,GOLD);
        p.put(0,9,-2,east?LANTERN:SOUL_LANTERN);
        for(int x=-2;x<=2;x++){
            for(int z=-2;z<=3;z++){
                int y=z>=-1 && z<=1?6:5;
                p.put(x,y,z,x%2!=0?MILK:east?WOOL.cyan():WOOL.orange());
            }
            if(x%2==0)p.put(x,4,3,trim);
        }
        p.put(0,2,2,east?POTTED_BLUE_ORCHID:CAULDRON);
        p.put(-1,2,2,east?CARPET.purple():POTTED_BROWN_MUSHROOM);
        p.put(1,2,2,east?CARPET.red():FLOWER_POT);
        p.put(-2,2,0,LANTERN);
        p.put(2,2,0,dye);
        p.put(2,3,0,POTTED_ALLIUM);
        p.put(-3,1,0,PINE);
        p.put(-3,2,0,dye);
        p.put(3,1,0,BARREL);
        p.put(3,2,0,trim);
    }
    private static void stretcher(Stonework p,boolean east){
        Block ink=east?WOOL.cyan():LICHEN;
        p.across(-3,1,0,3,PINE);
        for(int s:SIDES){
            p.stair(s*3,1,1,SPRUCE_STAIRS,s>0?EAST:WEST);
            p.post(s*3,1,0,3,WOOD);
            p.put(s*3,4,0,GOLD);
            p.put(s*3,5,0,LANTERN);
            p.put(s*2,2,0,s>0?POTTED_RED_TULIP:FLOWER_POT);
            p.put(s*2,1,1,BIRCH_PLANKS);
            p.put(s*2,2,1,s>0?CARPET.white():CARPET.cyan());
        }
        for(int x=-1;x<=1;x++){
            p.put(x,1,1,x==1?MILK:ink);
            p.put(x,2,0,x==0?LIT:ink);
        }
        p.across(-3,3,0,3,SPRUCE_FENCE);
        p.put(0,3,0,GOLD);
        p.put(0,4,0,east?IRIS:LEAF);
    }

    private static void hedge(Stonework p,boolean east){
        for(int x=-3;x<=3;x++){
            p.stair(x,1,1,POLISHED_DIORITE_STAIRS,NORTH);
            p.put(x,1,0,MINT);
            p.leaf(x,2,0,x%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            if(abs(x)==2)p.put(x,3,0,LANTERN);
            if(x==0){
                p.post(0,1,0,4,east?STRIPPED_CHERRY_LOG:STRIPPED_BIRCH_LOG);
                for(int u=-2;u<=2;u++)for(int v=-1;v<=1;v++){
                    int d=abs(u)+abs(v);
                    if(d>2)continue;
                    p.leaf(u,5-d/2,v,east?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES);
                    if(d<2)p.leaf(u,6,v,east?CHERRY_LEAVES:AZALEA_LEAVES);
                }
            }
        }
    }

    private static void standard(Stonework p,boolean east){
        Block ribbon=east?CORAL:LICHEN;
        for(int s:SIDES){
            p.post(4*s,1,0,10,WOOD);
            p.put(4*s,1,0,CHISELED_STONE_BRICKS);
            p.put(4*s,2,0,east?INDIGO:TEAL);
            p.put(4*s,6,0,GOLD);
            p.put(4*s,10,0,BRASS);
            p.put(4*s,11,0,LANTERN);
            p.rib(4*s,6,0,2*s,8,0,PINE);
            p.rib(4*s,10,0,0,8,0,ribbon);
            p.put(3*s,6,0,BRASS);
            p.lamp(3*s,5,0,1,east);
            p.across(4*s-1,8,0,4*s+1,WOOD);
            p.rib(4*s,7,0,4*s,8,1,WOOD);
            p.rib(4*s,7,0,4*s,8,-1,WOOD);
            for(int w:SIDES){
                p.along(4*s,9,min(w*2,0),max(w*2,0),ribbon);
                p.lamp(4*s,8,2*w,2,false);
            }
        }
        p.across(-3,8,0,3,WOOD);
        p.panel(-2,11,0,new Block[]{GOLD,ribbon,MILK,LIT,east?PINK:FLAX},
            "  0  "," 141 ","01210"," 131 ","  0  ");
        p.put(0,6,0,LIT);
        p.put(0,5,0,GOLD);
        for(int w:SIDES){
            p.put(0,9,w,LIT);
            p.put(0,8,w,east?PINK:LEAF);
        }
    }
}
