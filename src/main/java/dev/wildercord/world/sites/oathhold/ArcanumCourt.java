package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Astronomers' cloister around a three-storey round reading room.
 * Side stairs lead up through the stacks to the telescope galleries. */
final class ArcanumCourt {
    private ArcanumCourt(){}
    static final CivicPlan PLAN=new CivicPlan(ArcanumCourt::build);

    private static void build(Stonework p){
        paving(p);
        stacks(p);
        gallery(p);
        sky(p);
        loggia(p);
        scriptorium(p);
        kitchenGarden(p);
        CelestialArts.armillary(p,15,0,52);
    }

    private static void paving(Stonework p){
        for(int x=-31;x<=31;x++)for(int z=-33;z<=70;z++){
            int dx=Math.abs(x);
            int r=(int)Math.round(Math.hypot(x,z));
            Block b=(x+z)%2==0?PALE:SMOOTH_STONE;
            if(z<=-27){
                int center=Math.max(-3,Math.min(0,(z+27)/2));
                int line=Math.abs(x-center);
                b=z==-33 || z==-29?MINT:z==-30 || z==-32?WHITE:BOND;
                if(z==-31 && x%5==0)b=LIT;
                if(line<=4)b=line==4?TEAL:line==0?GOLD:WHITE;
            }else if(z>23){
                int d=(int)Math.round(Math.hypot(x-15,z-52));
                if(d<14)b=d==12 || d==7?GOLD:d==13?LOW:d%2==0?MINT:TEAL;
                if(dx<5)b=dx==4?BRASS:dx==0 && z%6==1?LIT:BOND;
            }else if(r<=24){
                b=r==8 || r==14 || r==20?GOLD:r==9 || r==21?TEAL:r<8?INDIGO:BOND;
                int spokes=Math.min(Math.min(dx,Math.abs(z)),Math.abs(dx-Math.abs(z)));
                if(spokes==0)b=r%4==0?LIT:SKY;
                if(dx+Math.abs(z)<4)b=GOLD;
            }
            p.put(x,0,z,b);
        }
    }

    private static void stacks(Stonework p){
        octagon(p,0,0,0,26,30,BOND);
        for(int floor:new int[]{0,10,20}){
            for(int sign:SIDES)for(int t:SIDES){
                // Deep diagonal bookcases with maple end frames.
                for(int i=10;i<=24;i++){
                    int x=i*sign,z=(35-i)*t;
                    boolean divider=i%5==0;
                    p.post(x,floor+1,z,floor+7,divider?STRIPPED_SPRUCE_LOG:BOOKSHELF);
                    p.put(x,floor+8,z,DARK_OAK_PLANKS);
                    if(divider){
                        p.put(x,floor+6,z-t,GOLD);
                        p.lamp(x,floor+5,z-t,2,false);
                    }
                    p.put(x,floor+1,z-t,DARK_OAK_SLAB);
                }
            }
            for(Direction side:FACES){
                var a=p.facade(0,floor,0,side);
                for(int d:SIDES){
                    a.box(7*d,1,24,7*d,9,25,STRIPPED_SPRUCE_LOG);
                    a.box(8*d,1,24,8*d,8,25,BOOKSHELF);
                    a.box(9*d,1,24,9*d,8,25,BOOKSHELF);
                    a.box(10*d,1,24,10*d,9,25,STRIPPED_SPRUCE_LOG);
                    a.put(9*d,2,23,LECTERN);
                    a.across(d<0?-10:7,1,23,d<0?-7:10,SPRUCE_PLANKS);
                    a.post(6*d,1,26,9,QUARTZ_PILLAR);
                    a.post(11*d,1,26,9,QUARTZ_PILLAR);
                    a.post(d*12,1,25,9,PALE);
                }
                a.box(-11,9,25,11,9,27,PALE);
                a.across(-11,10,27,11,TEAL);
                if(floor==0 && (side==SOUTH || side==NORTH))arch(a,0,1,26,5,5,5,2,PALE,WHITE);
                else lancet(a,0,2,26,5,4,4,WATERGLASS,HONEY);
                for(int t:SIDES)if(floor==0 || floor==20){
                    int x=t*8;
                    shaft(a,x,0,28,10,true);
                    a.put(x,7,30,GOLD);
                    a.lamp(x,6,30,3,false);
                }else{
                    a.post(t*8,0,28,10,BOND);
                    a.post(t*8,1,29,9,QUARTZ_PILLAR);
                    banner(a,t*8,8,30,2,7,TEAL);
                }
            }
        }
        base(p,0,1,0,3,3,2,BRASS);
        base(p,0,2,0,2,2,1,BOOKSHELF);
        p.put(0,3,0,ENCHANTING_TABLE);
        for(int s:SIDES)for(int t:SIDES)p.put(s*2,3,t,END_ROD);
    }

    private static void scriptorium(Stonework p){
        for(int s:SIDES)for(int t:SIDES){
            // Small copying desks on the inner side of the column bases.
            int z=t*10;
            p.put(6*s,1,z,SPRUCE_PLANKS);
            p.put(7*s,1,z,CARTOGRAPHY_TABLE);
            p.put(6*s,2,z,s==t?LANTERN:FLOWER_POT);
            for(int x=6;x<=7;x++){
                p.stair(x*s,1,z-2,SPRUCE_STAIRS,NORTH);
                p.stair(x*s,1,z+2,SPRUCE_STAIRS,SOUTH);
            }
            // The south-west table has a standing side. The route from
            // the archive chest to the west stairs runs behind it.
            for(int x=9;x<=11;x++){
                int u=s*x;
                p.put(u,1,4*t,x==10?CARTOGRAPHY_TABLE:SPRUCE_PLANKS);
                p.stair(u,1,6*t,SPRUCE_STAIRS,t<0?NORTH:SOUTH);
                if(s>0 || t<0)p.stair(u,1,2*t,SPRUCE_STAIRS,t<0?SOUTH:NORTH);
            }
            p.put(9*s,2,4*t,CARPET.cyan());
            p.put(11*s,2,4*t,t>0?LANTERN:FLOWER_POT);

            // Leave the turn behind each bench open and keep the shelves
            // and both night-watch books reachable from the far side.
            for(int h:new int[]{11,21}){
                for(int i=7;i<=9;i++){
                    p.put(i*s,h,20*t,i==8?CARTOGRAPHY_TABLE:DARK_OAK_PLANKS);
                    p.stair(i*s,h,18*t,SPRUCE_STAIRS,t>0?NORTH:SOUTH);
                }
                p.put(7*s,h+1,20*t,h==11?LANTERN:SOUL_LANTERN);
                p.put(9*s,h+1,20*t,s==t?CARPET.lightBlue():CARPET.white());
            }
        }
        // A sight for the copyist. From the square of light the brass
        // frame lines up with the gold equator of the garden armillary.
        // Two glazed slots pierce the otherwise solid porch finials.
        for(int s:SIDES){
            p.box(7*s,22,35,7*s,23,37,HONEY);
            p.post(8*s,22,36,23,HONEY);
        }
        p.put(0,20,19,LIT);
        p.put(1,20,21,GOLD);
        p.put(2,20,23,GOLD);
        p.put(3,20,25,GOLD);
        p.across(1,21,23,4,BRASS);
        p.across(1,24,23,4,BRASS);
        for(int x:new int[]{1,4}){
            p.post(x,22,23,23,TEAL);
            p.put(x,24,23,GOLD);
            p.put(x,21,23,x==1?CARTOGRAPHY_TABLE:GOLD);
        }
    }

    private static void gallery(Stonework p){
        for(int x=-25;x<=25;x++)for(int z=-25;z<=25;z++){
            if(Math.abs(x)+Math.abs(z)>36)continue;
            double dist=Math.hypot(x,z);
            if(dist<15)continue;
            for(int floor:new int[]{10,20}){
                p.put(x,floor,z,dist<16?PALE:dist<17?MINT:DARK_OAK_PLANKS);
                if(dist<16){
                    p.put(x,floor+1,z,DARK_OAK_FENCE);
                    p.put(x,floor-1,z,BRASS);
                    if(x%6==0 || z%6==0)p.put(x,floor+2,z,LANTERN);
                }
            }
        }
        for(int k=0;k<12;k++){
            double a=(k+.5)*Math.PI/6;
            int x=(int)Math.round(14*Math.sin(a)),z=(int)Math.round(14*Math.cos(a));
            for(int y=0;y<30;y+=10)shaft(p,x,y,z,10,true);
            p.put(x,29,z,LIT);
            p.rib(x,30,z,x*3/2,30,z*3/2,BOND);
        }
        // Two adjoining flights leave the shared landing clear, even at
        // the inside of the turn where stair blocks form a corner.
        for(int s:SIDES){
            for(int floor:new int[]{0,10}){
                int front=floor==0?1:-1;
                int first=floor==0?17:21;
                for(int j=0;j<10;j++){
                    int z=front*(5-j);
                    for(int i=first;i<first+3;i++){
                        p.post(s*i,floor+1+j,z,floor+13,AIR);
                        p.stair(s*i,floor+1+j,z,QUARTZ_STAIRS,front>0?NORTH:SOUTH);
                        if(j>0)p.corbel(s*i,floor+j,z,QUARTZ_STAIRS,front>0?SOUTH:NORTH);
                    }
                    int rail=s*(first+(front>0?-1:3));
                    p.put(rail,floor+j+1,z,LOW);
                    p.put(rail,floor+j+2,z,BIRCH_FENCE);
                    if(j%4==0)p.put(rail,floor+j+3,z,LANTERN);
                }
            }
            for(int z=-4;z<=4;z++){
                p.post(s*20,6-z,z,16+z,BOND);
                p.put(s*20,17+z,z,GOLD);
                if(z%3==0)p.put(s*20,18+z,z,LANTERN);
            }
        }
    }

    private static void sky(Stonework p){
        for(int x=-28;x<=28;x++)for(int z=-28;z<=28;z++){
            if(Math.abs(x)+Math.abs(z)>40)continue;
            double r=Math.hypot(x,z);
            if(r>17)p.put(x,30,z,r<18?BRASS:BOND);
        }
        for(int k=0;k<20;k++){
            double a=k*Math.PI*.1;
            int x=(int)Math.round(21*Math.cos(a)),z=(int)Math.round(21*Math.sin(a));
            p.post(x,30,z,40,QUARTZ_PILLAR);
            p.put(x,39,z,GOLD);
            p.put(x,38,z,LIT);
            p.post(x,40,z,42,BOND);
            p.rib(x,42,z,x*7/6,48,z*7/6,GOLD);
        }
        for(int x=-23;x<=23;x++)for(int z=-23;z<=23;z++){
            double d=Math.hypot(x,z);
            if(d>22.4 || d<=20.8)continue;
            p.put(x,40,z,GOLD);
            p.put(x,41,z,TEAL);
            if(d<21.8)p.post(x,31,z,39,STAINED_GLASS.cyan());
        }
        CelestialArts.dome(p,0,42,0,23,22,20,TEAL,GOLD);
        // Suspended model of the night sky over the central book.
        p.post(0,33,0,63,IRON_CHAIN);
        CelestialArts.hoop(p,0,25,0,9,1.04,.6,GOLD,true);
        CelestialArts.hoop(p,0,25,0,8,1.28,-.34,MINT,false);
        CelestialArts.hoop(p,0,25,0,10,.27,-.57,GOLD,true);
        p.post(0,25,0,34,GOLD);
        p.box(-1,24,-1,1,26,1,SEA_LANTERN);
        for(int s:SIDES){
            p.post(s,25,0,29,GOLD);
            p.rib(0,27,0,s*6,28,0,IRON_BARS);
            p.put(s*6,27,0,END_ROD);
        }
    }

    private static void loggia(Stonework p){
        for(Direction d:new Direction[]{SOUTH,NORTH}){
            var f=p.facade(0,0,0,d);
            // Steps of the side cloister recede from the weathered drums.
            for(int s:SIDES){
                int x=s*19;
                octagon(f,x,0,19,6,17,PALE);
                for(Direction wall:FACES){
                    var a=f.facade(x,0,19,wall);
                    lancet(a,0,3,6,3,7,4,WATERGLASS,HONEY);
                }
                base(f,x,16,19,7,7,4,MID);
                base(f,x,17,19,7,7,4,GOLD);
                CelestialArts.dome(f,x,18,19,7,8,8,MINT,GOLD);
                shaft(f,s*13,0,24,17,true);
                needle(f,s*13,17,24,2,11,TEAL,WHITE);
            }
        }
        for(int s:SIDES){
            for(int u:new int[]{7,17,27}){
                int x=s*u;
                shaft(p,x,0,36,14,true);
                p.lamp(x,12,38,4,false);
                p.post(x,14,36,19,BOND);
                p.put(x,19,37,LIT);
                needle(p,x,20,36,2,7,TEAL,GOLD);
            }
            for(int u:new int[]{12,22}){
                int x=s*u;
                mould(p,x,1,36,5,7,6,BOND);
                mould(p,x,1,37,4,7,5,PALE);
                p.box(x-4,14,31,x+4,14,37,PALE);
                p.across(x-4,15,37,x+4,BRASS);
                p.across(x-4,16,37,x+4,DIORITE_WALL);
                p.across(x-4,17,37,x+4,BOND);
                if(u==22){
                    p.box(x-4,14,24,x+4,14,31,PALE);
                    p.post(x,2,33,13,IRON_CHAIN);
                    p.put(x,1,33,LANTERN);
                }else{
                    p.box(x-4,14,25,x+4,14,31,BOND);
                    banner(p,x,14,38,2,9,TEAL);
                }
            }
        }
        mould(p,0,1,36,7,8,9,BOND);
        mould(p,0,1,37,6,8,8,PALE);
        for(int x=-7;x<=7;x++){
            int y=18+profile(x,8,6);
            p.post(x,10+profile(x,7,8),36,y,TEAL);
            p.put(x,y,37,GOLD);
            p.put(x,y+1,36,BOND);
        }
        ring(p,0,20,37,3,GOLD);
        p.put(0,20,37,LIT);
        p.post(0,23,36,27,GOLD);
        p.put(0,28,36,LIT);
        for(int t:SIDES)for(int j=0;j<=9;j++){
            int x=t*(9+2*j);
            p.post(x,0,65,1,LOW);
            p.put(x,2,65,j%3==0?LANTERN:FLOWERING_AZALEA);
        }
    }

    private static void kitchenGarden(Stonework p){
        p.box(-28,0,42,-8,0,63,GRASS_BLOCK);
        for(int x=-27;x<=-9;x++)for(int z=44;z<=61;z++){
            int d=(x+17)*(x+17)+(z-52)*(z-52);
            if(d<38)p.put(x,0,z,WATER);
            if(d>=38 && d<=54)p.put(x,0,z,BOND);
            if(d>65 && (x*31+z*7)%5==0)p.put(x,1,z,(x+z)%2==0?PINK_TULIP:AZURE_BLUET);
        }
        p.box(-18,0,50,-16,0,54,GRASS_BLOCK);
        p.post(-17,1,52,9,CHERRY_LOG);
        for(int j=0;j<7;j++){
            int x=-17+(int)Math.round(Math.sin(j*2.71)*(j==6?0:4));
            int z=52+(int)Math.round(Math.cos(j*2.71)*(j==6?0:4));
            int y=9+j%3*2+(j==6?6:0);
            p.rib(-17,4+j/2,52,x,y,z,CHERRY_LOG);
            for(int u=-5;u<=5;u++)for(int v=-5;v<=5;v++){
                int r=u*u+v*v;
                if(r>22)continue;
                p.leaf(x+u,y,z+v,CHERRY_LEAVES);
                if(r<16)p.leaf(x+u,y+1,z+v,CHERRY_LEAVES);
                if(r<7)p.leaf(x+u,y+2,z+v,CHERRY_LEAVES);
                if((u*13+v*7)%3==0)p.leaf(x+u,y-1,z+v,CHERRY_LEAVES);
            }
            if(j%2==1)p.lamp(x,y-1,z,3,false);
        }
        for(int s:SIDES)for(int t:SIDES){
            p.post(-17+s*9,1,53+t*8,2,BOND);
            p.put(-17+s*9,3,53+t*8,LANTERN);
        }
        for(int z=48;z<=57;z++)p.stair(-8,1,z,CHERRY_STAIRS,EAST);
    }
}
