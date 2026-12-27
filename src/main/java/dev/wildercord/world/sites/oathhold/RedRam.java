package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The debt of sixteen rolls. The big ram faces downhill. On the
 * uphill side the arch is a clock with four loaves for each order.
 * All horizontal measurements are from the centre of the lists. */
final class RedRam {
    private RedRam(){}
    static final int X=-74, Z=-57, Y=OathholdOrigin.ACROPOLIS_Y;
    static final Block VELVET=WOOL.red(), WINE=RED_NETHER_BRICKS,
        RED=CONCRETE.red(), AMBER=CONCRETE.yellow(), LAPIS=CONCRETE.cyan(),
        HEART=DYED_TERRACOTTA.red(), TIMBER=STRIPPED_DARK_OAK_LOG;
    static final Block[] SILKS={VELVET,BLUE,TEAL,WOOL.purple()};
    static final CivicPlan PLAN=new CivicPlan(RedRam::court,true);

    static void place(OathholdCanvas c){
        PLAN.place(c,0,Y,0);
        for(int s:SIDES)c.lecternBook(X+14*s,Y+1,Z+2,SOUTH,
            s<0?"Four Folds":"A Split Shield",s<0?"Liss at the west oven":"Master Haran",List.of(
                s<0?"Leave your weapons by the door. Touch the blue tile on either counter with a bare hand. Follow the puffs of flour. Press, fold, turn and bake.":
                    "I said a page could never turn my shield. I do remember promising one roll if he did. The boy said I would have to feed his whole table.",
                s<0?"The watch owes a page sixteen hot rolls. Take the tray to the striped roofs in the lane west of the stands. Four orders, four mouths each.":
                    "We had taken in sixteen children that week. One tried to post his roll home in a letter. I sent a wagon instead.",
                s<0?"A loaf on the road goes four ways. Ask the people who eat here to teach you how.":
                    "There was a little boat in the yard when the wagon came back. The girl who stepped out turned my shield the very same way."));
        c.lecternBook(-106,Y+1,-58,EAST,"The curved horns","Gate porter",List.of(
            "The ram points down the hill. The bakers complain that nobody sees the little clock we put in the back of his head.",
            "It counts rolls. There are sixteen brass marks, one for every name Lini took down on the morning the water came."));
    }

    private static void court(Stonework work){
        var p=work.facade(X,0,Z,SOUTH);
        pavement(p);
        gate(p);
        head(p);
        clock(p);
        for(int s:SIDES){
            oven(p,s);
            tub(p,s*13,6);
            tub(p,s*27,6);
            bench(p,s*19,9);
            footlight(p,5*s,9);
            pennon(p,s*26,-3,VELVET);
        }
        booths(work);
    }

    private static void pavement(Stonework p){
        // Main walk east-west behind the counters. Cut four lozenges
        // into the second crossing, where the two trays come out.
        for(int u=-34;u<=29;u++)for(int v=-9;v<=10;v++){
            int a=abs(u),b=abs(v-6),c=abs(v+6);
            int k=OathholdOrigin.hash(u,7,v);
            Block tile=k<21?BOND:k<36?WHITE:PALE;
            if(a==29 || v==10 || v==-9 || b==3 || c==3)tile=LOW;
            if(a==28 || v==9 || v==-8 || b==2 || c==2)tile=BOND;
            if(a==4 || a==13 || a==26 || b==1 || c==1)tile=BRASS;
            if(a==0 || b==0 || c==0 || a==12 || a==27)tile=VELVET;
            if(a<=3 && b<=3 || a<4 && c<4){
                int d=a+min(b,c);
                tile=d==0?LIT:d==1?GOLD:d==2?BOND:d==3?VELVET:d==4?BRASS:PALE;
            }
            p.put(u,0,v,tile);
        }
        for(int u:new int[]{-25,-13,-5,5,13,25})for(int v:new int[]{-6,6}){
            p.put(u,0,v,GOLD);
            p.put(u,0,v+1,TEAL);
            p.put(u,0,v-1,TEAL);
        }
    }

    private static void gate(Stonework p){
        for(int s:SIDES){
            int x=s*9;
            p.box(x-2,1,-2,x+2,15,2,BOND);
            for(int y=1;y<=15;y++){
                Block b=switch(y){
                    case 1,9,15->PALE;
                    case 2,4,11,14->GOLD;
                    case 3,10,13->TEAL;
                    default->WHITE;
                };
                p.frame(x-2,y,-2,x+2,2,b);
                if(y==1 || y==9 || y==15){
                    // The old watchman's post stands against the back of the west pier.
                    if(y>1)p.across(x-2,y,-3,x+2,PALE);
                    p.across(x-2,y,3,x+2,PALE);
                    p.along(x+3*s,y,-2,2,PALE);
                }
            }
            for(int t:SIDES){
                for(int y=5;y<=9;y++){
                    p.put(x,y,t*3,VELVET);
                    for(int k:SIDES)if(y>5)p.put(x+k,y,t*3,RED);
                    else p.stair(x+k,y,t*3,QUARTZ_STAIRS,k>0?WEST:EAST);
                }
                for(int k:SIDES){
                    p.put(x+k,10,t*3,GOLD);
                    p.put(x,10+k,t*3,GOLD);
                }
                p.put(x,10,t*3,RUBY);
                p.put(x,10,t*2,LIT);
            }
        }
        int[] rise={13,13,13,12,12,11,10};
        for(int x=-6;x<=6;x++){
            int a=abs(x),h=rise[a];
            p.box(x,h,-2,x,16,2,WINE);
            p.put(x,h,0,HEART);
            for(int k:SIDES){
                p.put(x,h+1,2*k,RED);
                p.put(x,h+2,2*k,GOLD);
                if(a==3 || a>=5)p.corbel(x,h,2*k,RED_NETHER_BRICK_STAIRS,x>0?EAST:WEST);
            }
        }
        // A lantern on a long drop, lit from the core with brass caps.
        p.post(0,10,0,12,IRON_CHAIN);
        p.put(0,9,0,GOLD);
        p.put(0,8,0,LIT);
        p.put(0,7,0,BRASS);
        for(int s:SIDES){
            p.put(s,8,0,HONEY);
            p.put(0,8,s,HONEY);
        }
    }

    private static void head(Stonework p){
        // A head in the round. Build out from the neck in successively
        // smaller planes, and break the brow over the eye sockets.
        for(int y=13;y<=25;y++){
            int wide=switch(y){case 13->0;case 14->1;case 15,25->3;case 16,24->4;default->5;};
            for(int x=-wide;x<=wide;x++){
                int a=abs(x);
                int depth=(a==wide && wide>1?3:a>2?4:5)-(y>=24?1:0);
                p.along(x,y,-2,depth,WINE);
                p.put(x,y,depth,a==wide?RED:y<17?HEART:VELVET);
                if(y>=18 && y<=21 && a<=1)p.put(x,y,5,a==0?BOND:WHITE);
                if(y==22 && a<2 || y==23 && a==2 || y==24 && a==3)p.put(x,y,5,WHITE);
            }
        }
        for(int s:SIDES){
            for(int a=4;a<=9;a++){
                int h=a<6?22:23;
                p.box(s*a,h-2,-2,s*a,h,1,WINE);
                p.put(s*a,h,2,VELVET);
                if(a<=8)p.put(s*a,h-1,2,RED);
            }
            p.put(s*5,19,4,RED);
            p.put(s*5,18,4,VELVET);
            p.put(s*4,18,5,RED);
            p.put(s*4,17,5,VELVET);
            p.put(s*3,17,5,HEART);
            p.put(s*3,16,5,RED);
            for(int a=2;a<=4;a++){
                p.post(s*a,19,4,22,NIGHT);
                p.put(s*a,20,5,a==2?SKY:a==3?DIAMOND_BLOCK:SEA_LANTERN);
                p.put(s*a,19,5,a==2?NIGHT:RED);
                p.put(s*a,21,5,a==2?RED:a==3?LAPIS:NIGHT);
            }
            for(int a=2;a<=6;a++){
                int y=21+(a-1)/2;
                p.put(s*a,y,a<5?6:4,VELVET);
                if(a<5)p.put(s*a,y+1,5,RED);
            }
            p.put(s,18,6,BOND);
            p.put(s*2,18,6,WHITE);
            p.put(s*2,17,7,WHITE);
            p.put(s*2,16,7,PALE);
            p.put(s,16,7,BOND);
            p.put(s,17,8,SOUL_SOIL);
            p.put(s*3,21,5,WHITE);
            p.put(s*2,22,6,VELVET);
            p.put(s*2,23,6,WHITE);
            p.put(s*3,24,5,BOND);
            p.put(s,24,6,GOLD);
            p.put(s,23,6,WHITE);
            p.put(s*2,15,5,RED);
            curl(p,s);
        }
        p.box(-2,16,5,2,17,6,WHITE);
        p.across(-1,18,7,1,WHITE);
        p.across(-1,17,7,1,SOUL_SOIL);
        p.put(0,17,8,CONCRETE.brown());
        p.put(0,16,7,NIGHT);
        p.put(0,15,6,RED);
        p.post(0,13,4,15,VELVET);
        p.put(0,25,5,RED);
        p.put(0,25,6,GOLD);
        p.put(0,24,6,GOLD);
        p.put(0,24,7,LIT);
        p.put(0,23,6,GOLD);
        p.put(0,22,6,BOND);
    }

    private static void curl(Stonework p,int s){
        // A pair of heavy, ribbed spirals. The lower half swings
        // forward into the light, then narrows to a single square tip.
        int[][] rings={
            {4,24,1},{5,25,1},{6,26,2},{7,27,2},{8,27,2},{9,28,2},
            {10,28,2},{11,28,2},{12,28,2},{13,27,2},{14,27,2},{15,26,2},
            {16,25,2},{16,24,2},{17,23,3},{17,22,3},{17,21,3},{17,20,3},
            {17,19,3},{16,18,3},{16,17,3},{15,16,3},{14,16,3},{13,15,3},
            {12,15,3},{11,15,4},{10,15,4},{9,16,4},{8,17,4},{8,18,4},
            {8,19,4},{8,20,4},{9,21,4},{10,22,4},{11,22,4},{12,22,4},
            {12,21,5},{13,21,5},{13,20,5},{13,19,5}
        };
        for(int i=0;i<rings.length;i++){
            int[] q=rings[i];
            int r=i<4?2:i<35?1:0;
            for(int dx=-r;dx<=r;dx++)for(int dy=-r;dy<=r;dy++){
                if(dx*dx+dy*dy>r*r)continue;
                if(i>29 && dx==1 && q[0]<=9)continue;
                int x=(q[0]+dx)*s,y=q[1]+dy;
                int reach=q[2]+(i%4==1 && r>0?1:0)+(i<13?1:0);
                // Hollow sky between each tip and its outer turn. Dedicate
                // the bright edge to the top plane of each winding rib.
                int back=q[2]-(i<10?4:i<28?3:i<35?2:1);
                p.along(x,y,back,reach-1,dy<0?BRASS:AMBER);
                p.put(x,y,back,dy==0 && i%4==0?GOLD:dy<0?BRASS:AMBER);
                p.put(x,y,reach,dy<0 && i%3!=0?BRASS:i%4==2?AMBER:GOLD);
                if(i==6 && dy==0 || i==16 && dx==0 && dy==0 || i==33 && dx==0 && dy==0)
                    p.put(x,y,reach,LIT);
            }
        }
    }

    private static void clock(Stonework p){
        for(int x=-6;x<=6;x++)for(int y=-6;y<=6;y++){
            int r=(int)round(hypot(x,y));
            if(r>6)continue;
            p.put(x,20+y,-3,r==6?TEAL:r==5?GOLD:r==0?LIT:NIGHT);
        }
        for(int i=0;i<16;i++){
            int x=(int)round(4*sin(i*PI/8)),y=(int)round(4*cos(i*PI/8));
            p.put(x,20+y,-4,i%4==0?LIT:AMBER);
        }
        p.rib(0,20,-4,-1,22,-4,WHITE);
        p.rib(0,20,-4,3,21,-4,WHITE);
        p.put(0,20,-5,GOLD);
    }

    private static void footlight(Stonework p,int x,int z){
        p.put(x,1,z,CHISELED_QUARTZ_BLOCK);
        p.put(x,2,z,TEAL);
        p.put(x,3,z,LANTERN);
    }
    private static void bench(Stonework p,int x,int z){
        for(int i=-3;i<=3;i++)p.stair(x+i,1,z,DARK_OAK_STAIRS,SOUTH);
        for(int t:SIDES){
            p.put(x+t*4,1,z,STRIPPED_SPRUCE_LOG);
            p.put(x+t*4,2,z,FLOWER_POT);
            p.put(x+t*3,1,z-1,SPRUCE_SLAB);
        }
    }
    private static void tub(Stonework p,int x,int z){
        base(p,x,1,z,1,1,1,COPPER);
        p.put(x,1,z,MOSS_BLOCK);
        p.post(x,2,z,5,OAK_LOG);
        for(int u=-2;u<=2;u++)for(int v=-2;v<=2;v++)for(int y=4;y<=8;y++){
            int h=abs(y-6);
            int a=abs(u),b=abs(v);
            if(a+b==0 && y<=5 || 2*h+2*max(a,b)+min(a,b)>5)continue;
            p.leaf(x+u,y,z+v,OathholdOrigin.hash(u,y,z+v)%6==0?FLOWERING_AZALEA_LEAVES:OAK_LEAVES);
        }
        for(int t:SIDES)for(int s:SIDES){
            p.put(x+s,1,z+t,GRASS_BLOCK);
            p.put(x+s,2,z+t,t<0?RED_TULIP:s<0?ALLIUM:CORNFLOWER);
        }
    }

    private static void pennon(Stonework p,int x,int z,Block cloth){
        p.box(x,1,z,x,2,z,MID);
        p.post(x,3,z,15,TIMBER);
        p.put(x,15,z,GOLD);
        p.put(x,16,z,LANTERN);
        p.across(x-2,14,z,x+2,GOLD);
        for(int i=-1;i<=1;i++){
            for(int h=0;h<6;h++)p.put(x+i,13-h,z+1,h==5-abs(i)?GOLD:cloth);
            p.put(x+i,14,z+1,TIMBER);
        }
        p.put(x,10,z+1,GOLD);
        p.put(x,13,z+1,BRASS);
    }

    static Block board(int i){
        return switch(i){case 0->SKY;case 1->CHISELED_QUARTZ_BLOCK;case 2->RED;default->GOLD;};
    }

    private static void oven(Stonework p,int side){
        var a=p.facade(20*side,0,0,SOUTH);
        a.box(-4,1,-5,4,5,-4,BOND);
        a.box(-3,1,-3,3,5,-2,BRICKS);
        a.box(-2,2,-2,2,3,-2,DARK);
        a.box(-1,2,-2,1,2,-2,SHROOMLIGHT);
        a.put(0,3,-2,LIT);
        a.across(-1,2,-1,1,IRON_BARS);
        a.across(-3,1,-1,3,LOW);
        for(int s:SIDES){
            a.box(4*s,1,-4,4*s,5,0,BOND);
            a.post(4*s,1,1,5,TIMBER);
            a.put(4*s,4,1,GOLD);
            a.corbel(3*s,3,-1,BRICK_STAIRS,s<0?WEST:EAST);
            a.post(3*s,1,-1,2,BRICKS);
            a.put(3*s,1,0,SPRUCE_PLANKS);
            a.put(3*s,2,0,FLOWER_POT);
            a.put(s*4,1,3,BARREL);
            a.put(s*4,2,3,LANTERN);
            a.put(s*5,1,-3,BARREL);
            a.put(s*5,2,-3,COMPOSTER);
        }
        // Clear both sides of the bench. A baker crosses behind
        // the blue and red boards as a visitor tends the tray.
        for(int u=-5;u<=5;u++){
            int h=5+(6-abs(u))/2;
            a.along(u,h,-6,1,WINE);
            a.along(u,h+1,-6,1,VELVET);
            a.put(u,h,1,HEART);
            if(abs(u)<=4){
                a.along(u,5,1,3,u%2==0?RED:WHITE);
                a.put(u,4,4,u%2==0?VELVET:PALE);
                a.put(u,5,4,u%2==0?RED:WHITE);
            }
            if(abs(u)<4){
                a.put(u,1,3,u%2==0?STRIPPED_SPRUCE_LOG:board((u+3)/2));
                if(u%2!=0)a.put(u,0,3,GILDED_BLACKSTONE);
            }
        }
        a.across(-3,5,0,3,SPRUCE_PLANKS);
        a.put(0,6,2,GOLD);
        a.put(0,5,0,LIT);
        a.post(2*side,7,-4,11,BRICKS);
        a.put(2*side,11,-4,DARK);
        a.put(2*side,12,-4,CAMPFIRE);
    }

    // The route from the west stair crosses the fronts of all four
    // order houses. Keep the east side open to the stands and rose garden.
    private static void booths(Stonework p){
        for(int x=-108;x<=-92;x++)for(int z=-98;z<=-60;z++){
            int u=abs(x+98);
            Block b=u==4?LOW:u==3?BRASS:u<3?BOND:PALE;
            if(u==0)b=VELVET;
            if(z==-95 || z==-61)b=BRASS;
            p.put(x,0,z,b);
        }
        for(int i=0;i<4;i++){
            int z=RamHand.bay(i);
            var a=p.facade(-104,0,z,EAST);
            var silk=SILKS[i];
            for(int v=1;v<=10;v++)for(int u=-2;u<=2;u++){
                int d=abs(v-6)+abs(u);
                if(d<=2 || u==0)a.put(u,0,v,d==0?LIT:d==1?GOLD:d==2?silk:BRASS);
            }
            a.box(-3,1,-4,3,6,-3,LOW);
            a.box(-2,1,-2,2,4,-2,BOND);
            a.box(-1,2,-2,1,3,-2,silk);
            a.put(0,3,-2,LIT);
            for(int s:SIDES){
                a.post(s*3,1,-2,7,TIMBER);
                a.post(s*3,1,2,6,TIMBER);
                a.put(s*3,4,2,TEAL);
                a.put(s*3,5,2,GOLD);
                a.put(s*2,1,-1,BARREL);
                a.put(s*2,2,-1,LANTERN);
                a.put(s,1,2,SPRUCE_PLANKS);
                a.put(s,2,2,s<0?FLOWER_POT:LANTERN);
            }
            a.put(0,1,2,silk);
            for(int u=-4;u<=4;u++){
                int y=6+(4-abs(u));
                a.along(u,y,-4,2,TIMBER);
                a.along(u,y+1,-4,2,abs(u)==4?GOLD:TEAL);
                a.put(u,y,2,silk);
                if(abs(u)<4){
                    a.along(u,6,1,2,silk);
                    a.put(u,5,3,u%2==0?WHITE:silk);
                    a.put(u,6,3,u%2==0?BOND:silk);
                    if(abs(u)<3)a.post(u,7,2,max(y-1,7),BOND);
                }
            }
            a.put(0,8,3,silk);
            a.put(0,9,3,GOLD);
            a.put(0,7,3,GOLD);
            a.put(1,8,3,GOLD);
            a.put(-1,8,3,GOLD);
            a.put(0,8,4,LIT);
            if(i<3)footlight(p,-94,z+4);
        }
        for(int z:new int[]{-95,-68}){
            pennon(p,-93,z,BLUE);
            footlight(p,-100,z==-68?-65:z);
        }
    }
}
