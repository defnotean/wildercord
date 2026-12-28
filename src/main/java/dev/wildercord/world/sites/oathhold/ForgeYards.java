package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.CraftMarket.Dye;
import static dev.wildercord.world.sites.oathhold.GuildForms.*;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The seven working neighbours of the iron stamp. */
final class ForgeYards {
    private ForgeYards(){}
    static void build(Stonework p,GuildSquare square,Dye d){
        int n=square.trim();
        switch(square.trade()){
            case WYRM -> wyrm(p,n,d);
            case WATCH -> watch(p,n,d);
            case LANTERN -> lantern(p,n,d);
            case HELM -> helm(p,n,d);
            case KEYS -> keys(p,n,d);
            case DIRIGIBLE -> dirigible(p,n,d);
            case ENGINE -> engine(p,n,d);
            default -> throw new IllegalArgumentException(square.name());
        }
    }

    private static void wyrm(Stonework p,int n,Dye d){
        // Kiln mouth in the breast, swan neck, hooked snout, two
        // different-sized horns and scalloped membranes behind the ears.
        for(int y=1;y<=9;y++)base(p,0,y,0,y<=2?6:5,4,2,y==2||y==7?COPPER:RED);
        for(int s:SIDES){
            var front=p.facade(0,0,0,s>0?SOUTH:NORTH);
            mould(front,0,1,4,4,3,3,NIGHT);
            for(int u=-2;u<=2;u++){
                int h=4-abs(u);
                front.post(u,1,4,h,BLACKSTONE);
                front.put(u,2,4,u%2==0?SHROOMLIGHT:LIT);
                front.put(u,1,5,BLAST_FURNACE);
                front.put(u,3+h/2,4,IRON_BARS);
            }
            front.post(-4,3,4,6,BEAM);
            front.post(4,3,4,6,BEAM);
            front.across(-4,7,4,4,NIGHT);
            front.put(0,7,5,GOLD);
            front.lamp(0,6,4,2,false);
            p.box(6*s-2,1,-3,6*s+2,3,3,RED);
            for(int j=-1;j<=1;j++)p.post(s*6+j*2,1,4,2,IVORY);
            p.box(s*6-1,3,-2,s*6+1,10,2,RED);
            p.rib(s*6,8,0,s*3,12,0,NIGHT);
            // The outer hand of each wing rises into a hooked claw.
            // Copper bones divide the membrane into three open scallops.
            for(int i=4;i<=17;i++){
                int x=i*s;
                int top=i<12?i+13:25-(i-12)*(i-12)/3;
                int bottom=switch(i){
                    case 4,5 -> 11;
                    case 6,8,10 -> 14;
                    case 7,13 -> 16;
                    case 11,15 -> 13;
                    case 12,16 -> 15;
                    case 14 -> 14;
                    case 17 -> 17;
                    default -> 12;
                };
                int z=-1-abs(i-10)/3;
                p.post(x,bottom,z-1,top,RED);
                p.post(x,bottom,z,top-1,i==5||i==9||i==12||i==16?COPPER_ROSE:i%3==0?DYED_TERRACOTTA.red():d.deep());
                p.put(x,top,z,COAL);
                p.put(x,top+1,z,BRASS);
                p.put(x,bottom,z,GOLD);
            }
            p.rib(4*s,12,-1,12*s,25,0,NIGHT);
            for(int x:new int[]{5,9,12,16})p.rib(s*x,15,0,s*12,25,0,COPPER);
            p.rib(12*s,25,0,14*s,29,-2,IVORY);
        }
        oval(p,0,10,0,5,4,4,RED);
        for(int y=10;y<=17;y++){
            int z=(y-10)/3-2;
            base(p,0,y,z,3,3,2,y%2==0?NIGHT:RED);
            p.across(-1,y,z+3,1,y%2==0?COPPER_ROSE:BRASS);
            p.put(0,y,z-4,GOLD);
        }
        oval(p,0,19,0,6,5,5,RED);
        p.box(-4,16,2,4,17,5,RED);
        p.box(-3,14,4,3,15,7,RED);
        p.box(-2,18,5,2,19,7,RED);
        p.box(-2,16,3,2,17,6,NIGHT);
        p.across(-2,16,6,2,SHROOMLIGHT);
        p.across(-1,15,7,1,RUBY);
        p.across(-3,14,7,3,BRASS);
        p.post(0,20,4,23,COPPER);
        p.post(0,23,3,25,GOLD);
        for(int s:SIDES){
            p.post(3*s,16,7,18,IVORY);
            p.put(2*s,15,7,IVORY);
            p.put(2*s,19,7,NIGHT);
            p.rib(4*s,18,0,8*s,15,-1,COPPER);
            p.rib(4*s,21,-1,7*s,26,-3,BRASS);
            p.rib(7*s,26,-3,8*s,29+n%3,-6,IVORY);
            p.rib(4*s,23,0,8*s,26,-1,IVORY);
            p.rib(6*s,24,-1,9*s,25,0,IVORY);
            p.box(s*4-2,18,3,s*4+2,21,6,NIGHT);
            p.across(4*s-1,19,7,4*s+1,LIT);
            p.across(4*s-1,20,7,4*s+1,GOLD);
            p.put(s*4,20,7,NIGHT);
            p.put(s*4,19,7,HONEY);
            p.rib(1*s,20,7,6*s,22,7,BRASS);
            p.rib(2*s,21,7,8*s,23,5,RED);
            p.rib(5*s,18,6,8*s,17,4,COPPER_ROSE);
            p.rib(5*s,17,6,7*s,15,4,GOLD);
            p.rib(5*s,16,5,9*s,14,8,IVORY);
            p.rib(9*s,14,8,11*s,16,9,IVORY);
            p.put(s,20,6,CAMPFIRE);
        }
    }

    private static void watch(Stonework p,int n,Dye d){
        base(p,0,1,0,10,4,3,LOW);
        base(p,0,2,0,9,3,2,BRASS);
        for(int s:SIDES){
            p.post(s*8,3,0,21,BEAM);
            p.rib(s*8,20,0,s*3,25,0,PINE);
            p.rib(s*8,17,0,s*3,23,0,BRASS);
            for(int y=3;y<22;y+=4)base(p,s*8,y,0,1,1,0,y%8==3?COPPER:GOLD);
            p.post(s*6,6,0,19,IRON_CHAIN);
            int drop=s<0?5+n:9-n;
            p.post(s*6,drop,0,drop+3,NIGHT);
            p.put(s*6,drop,0,GOLD);
            var a=p.facade(0,0,s*2,s>0?SOUTH:NORTH);
            axle(a,-5,6,0,3,8,COPPER,BRASS);
            axle(a,3,6,0,4,7,BEAM,COPPER_ROSE);
            a.rib(0,13,1,2*n-4,4,1,GOLD);
            oval(a,2*n-4,4,1,2,2,1,COPPER);
            a.put(2*n-4,4,3,LIT);
        }
        oval(p,0,17,0,7,7,2,NIGHT);
        for(int s:SIDES){
            var a=p.facade(0,0,0,s>0?SOUTH:NORTH);
            for(int i=-5;i<=5;i++){
                int r=(int)round(sqrt(30-i*i));
                a.across(-r,17+i,3,r,i%3==0?BOND:SMOOTH_SANDSTONE);
            }
            ring(a,0,17,3,6,COPPER);
            ring(a,0,17,4,6,GOLD);
            for(int i=0;i<12;i++)ray(a,0,17,4,i*PI/6,4.7,5,i%3==0?LIT:NIGHT);
            ray(a,0,17,4,PI*(.17+n/6.),0,3,RED);
            ray(a,0,17,4,PI*(1.32-n/4.),0,4,COAL);
            a.put(0,17,5,GOLD);
            a.rib(8,21,0,10,23,0,COPPER);
            a.put(10,24,0,LIT);
        }
        p.post(0,23,0,26,BRASS);
        ring(p,0,28,0,2,GOLD);
    }

    private static void lantern(Stonework p,int n,Dye d){
        // A hot blown glass drop between two cold, clear vessels.
        int[] hull={3,4,4,3,2,1,2,3,4,5,5,5,4,4,3,2,2,1};
        for(int a=-1;a<=1;a++){
            int x=a*9;
            for(int y=0;y<hull.length;y++){
                int h=y+1;
                if(a!=0 && y>=5 && y<=10)continue;
                if(a!=0&&y>10)h-=6;
                int r=max(1,hull[y]-abs(a)),z=min(4,r);
                int cut=r<2?0:max(1,r/2);
                Block glass=a==0?((n&1)==0?FIREGLASS:HONEY):a<0?WATERGLASS:PEARL;
                if(y<5||y>13){
                    base(p,x,h,0,r,z,cut,y==1||y==14||y==17?BRASS:NIGHT);
                    continue;
                }
                for(int i=-z;i<=z;i++){
                    int w=r-max(0,abs(i)-z+cut);
                    p.across(x-w,h,i,x+w,glass);
                    if(abs(i)<z){
                        p.across(x-w+1,h,i,x+w-1,AIR);
                        if(i==0)p.put(x,h,0,y%3==0?LIT:a==0?SHROOMLIGHT:SEA_LANTERN);
                    }
                    if(i==0||abs(i)==z)for(int s:SIDES)p.put(x+s*w,h,i,COPPER_ROSE);
                }
            }
            int h=a==0?20:14;
            ring(p,x,h,0,2,GOLD);
            for(int t:SIDES){
                p.put(x,2,3*t,LIT);
                p.put(x,1,4*t,a==0?FURNACE:GLASS);
            }
        }
        for(int s:SIDES){
            p.rib(0,22,0,s*7,26,0,COAL);
            p.rib(s*7,26,0,s*13,20,0,BEAM);
            p.post(9*s,16,0,24,IRON_CHAIN);
            p.post(13*s,1,0,20,NIGHT);
            for(int k=2;k<=20;k+=4)base(p,s*13,k,0,1,1,1,COPPER);
        }
    }

    private static void helm(Stonework p,int n,Dye d){
        for(int y=1;y<=9;y++){
            int w=y<4?7:y==8?9:6;
            base(p,0,y,0,w,4,2,y==3||y==7?BRASS:y<3?LOW:NIGHT);
        }
        for(int s:SIDES){
            p.post(s*9,1,0,15,BEAM);
            p.rib(10*s,2,0,10*s,14,0,SILVER);
            p.box(s*9-2,7,-3,s*9+2,11,3,MINT);
            p.box(s*9-2,8,-4,s*9+2,9,4,TEAL);
            p.box(s*9-2,8,0,s*9+2,8,4,BRASS);
            p.box(s*9-1,12,-1,s*9+1,12,1,GOLD);
            p.post(10*s,15,0,20,IVORY);
            p.rib(10*s,17,0,11*s,19,0,SILVER);
            p.rib(10*s,17,0,9*s,19,0,SILVER);
            p.put(10*s,21,0,GOLD);
            p.put(0,3,s*5,SMITHING_TABLE);
            p.put(-2,1,s*5,ANVIL);
            p.put(2,1,s*5,BLAST_FURNACE);
            p.rib(0,8,4*s,4,5,4*s,BRASS);
            p.rib(0,8,4*s,-4,5,4*s,BRASS);
            p.put(0,6,5*s,LIT);
        }
        oval(p,0,15,0,7,7,6,TEAL);
        for(int y=10;y<=18;y++){
            int r=y==10?3:5;
            p.across(-r,y,5,r,NIGHT);
            if(y<16)for(int x=-4;x<=4;x+=2)p.put(x,y,6,MINT);
        }
        for(int s:SIDES){
            p.rib(s*2,16,6,s*5,17,5,LIT);
            p.rib(0,17,7,s*6,19,5,BRASS);
            p.rib(s*5,19,3,s*9,23,-3,IVORY);
            for(int i=12;i<=18;i+=2)p.put(s*6,i,3,GOLD);
            p.rib(5*s,18,-4,0,14,-6,COPPER);
        }
        p.post(0,11,7,18,GOLD);
        p.rib(0,18,7,0,22,0,COPPER);
        p.post(0,21,0,25,GOLD);
        for(int z=0;z<=9;z++){
            int y=26-(int)round(pow(z-3,2)/5);
            for(int x=-1;x<=1;x++)p.post(x,y-2,-z,y,x==0?d.light():d.deep());
            if(z%3==0)p.put(0,y+1,-z,d.deep());
        }
    }

    private static void keys(Stonework p,int n,Dye d){
        // The two keys turn in opposite wards. The lock forms a gate.
        for(int s:SIDES){
            var a=p.facade(0,0,0,s>0?SOUTH:NORTH);
            for(int j=3;j<=7;j++){
                a.box(j,1,-2,j,13,2,j==6?COPPER_ROSE:NIGHT);
                a.post(j,4,3,11,COAL);
                a.post(-j,4,3,11,COAL);
            }
            a.box(-7,8,0,7,14,3,NIGHT);
            for(int y:new int[]{2,5,13,14})for(int t:SIDES){
                a.across(4*t-2,y,3,4*t+2,y==14?COPPER:BRASS);
                a.put(t*6,y,4,GOLD);
            }
            a.rib(-2,5,3,0,9,3,BRASS);
            a.rib(2,5,3,0,9,3,BRASS);
            ring(a,0,10,4,2,GOLD);
            a.lamp(0,7,0,2,true);
            a.put(-5,1,4,GRINDSTONE);
            a.put(5,1,4,SMITHING_TABLE);
            a.box(8,1,-1,12,2,1,LOW);
            a.post(10,3,0,17,s>0?GOLD:SILVER);
            for(int y=4;y<9;y+=3)a.across(10,y,0,13,s>0?GOLD:SILVER);
            ring(a,10,20,0,3,s>0?GOLD:SILVER);
            ring(a,10,20,0,2,COPPER_ROSE);
            a.across(7,20,0,13,d.deep());
            a.post(10,18,0,22,d.deep());
            a.put(10,20,1,LIT);
            a.put(10,20,-1,LIT);
        }
        for(int z=-1;z<=1;z++){
            ring(p,0,18,z,5,SILVER);
            for(int t:SIDES)p.post(t*5,14,z,18,SILVER);
        }
        p.box(-7,13,-3,7,14,3,COPPER);
        for(int s:SIDES)p.across(-7,14,3*s,7,BRASS);
        p.lamp(0,22,0,4,false);
    }

    private static void dirigible(Stonework p,int n,Dye d){
        // The flying post rides in a boat hung from a striped silk hull.
        for(int s:SIDES){
            p.box(10*s-1,1,-3,10*s+1,2,3,LOW);
            p.post(10*s,3,0,9,BEAM);
            for(int t:SIDES){
                p.post(10*s,3,3*t,6,PINE);
                p.rib(s*10,5,t*3,s*10,9,0,BEAM);
                p.rib(s*10,9,0,s*7,12,0,IRON_CHAIN);
                p.rib(s*6,6,t*2,s*7,13,t*4,DARK_OAK_FENCE);
                p.rib(s*3,7,t*2,s*3,12,t*4,DARK_OAK_FENCE);
            }
            p.put(10*s,10,0,LIT);
            p.across(-6,2,s*3,6,SPRUCE_PLANKS);
            p.across(-6,3,s*3,6,SPRUCE_FENCE);
            p.across(-5,5,s*2,5,PINE);
            p.across(-5,6,s*2,5,BRASS);
            for(int j=-4;j<=4;j++)p.put(j,7,s*2,j%2==0?BEAM:HONEY);
            p.lamp(0,4,s*2,2,false);
            p.rib(6,5,2*s,8,8,0,BEAM);
            p.rib(-5,6,2*s,-7,10,0,COPPER);
        }
        p.box(-5,4,-1,5,5,1,SPRUCE_PLANKS);
        p.box(-6,8,-2,6,8,2,MINT);
        p.box(-4,9,-1,4,9,1,TEAL);
        p.put(-4,1,0,LOOM);
        p.put(4,1,0,BARREL);
        for(int x=-12;x<=12;x++){
            int r=(int)round(6.38*sqrt(1-pow(x/12.46,2)));
            for(int y=-r;y<=r;y++){
                int z=(int)round(sqrt(r*r-y*y));
                boolean rope=abs(x)==8||abs(x)==3||abs(x)==12;
                for(int t:SIDES){
                    Block b=rope?BRASS:abs(y)<=1?WOOL.white():y>0?d.light():d.deep();
                    p.put(x,17+y,z*t,b);
                    if(y==0)p.put(x,17,z*t,rope?GOLD:x%4==0?LIT:COPPER);
                }
                if(z==0 || abs(y)==r)p.along(x,17+y,-z,z,rope?GOLD:d.deep());
            }
        }
        for(int t:SIDES){
            ring(p,0,17,t*6,2,BRASS);
            p.put(0,17,t*7,LIT);
            for(int i=0;i<=4;i++){
                p.along(-11-i,17,t*(i+2)-1,t*(i+2)+1,i==4?GOLD:d.light());
                p.post(-11-i,17+t*(i+2)-1,0,17+t*(i+2)+1,i==4?BRASS:d.deep());
            }
            p.rib(0,14,t*5,-4,14,t*10,TEAL);
            p.rib(-2,14,t*5,-4,14,t*10,GOLD);
        }
        p.put(13,17,0,LIT);
        flag(p,0,23,0,-1,d.light());
    }

    private static void engine(Stonework p,int n,Dye d){
        for(int s:SIDES){
            p.across(-13,1,2*s,13,IRON_BLOCK);
            p.across(-12,2,2*s,12,NIGHT);
            for(int x=-13;x<=13;x+=2)p.along(x,1,-3,3,BEAM);
            var side=p.facade(0,0,s*3,s>0?SOUTH:NORTH);
            axle(side,-7*s,4,0,2,6,RED,BRASS);
            axle(side,-s,4,0,3,8,RED,GOLD);
            axle(side,s*6,4,0,3,8,RED,GOLD);
            side.across(-8,4,1,7,SILVER);
            for(int x:new int[]{-7,-1,6})side.put(x*s,4,1,BRASS);
        }
        p.box(-11,5,-2,10,7,2,NIGHT);
        p.box(-11,7,-3,10,7,3,COPPER);
        p.box(-10,8,-3,-4,14,3,RED);
        p.box(-9,10,-3,-5,13,3,HONEY);
        p.box(-11,15,-4,-3,15,4,NIGHT);
        p.box(-10,16,-3,-4,16,3,d.deep());
        for(int s:SIDES){
            p.post(-7,10,3*s,13,BEAM);
            p.put(-7,12,3*s,GOLD);
            p.put(-10,3,s*4,BARREL);
            p.put(-10,4,s*4,LANTERN);
            p.put(10,8,s*3,LIT);
        }
        for(int i=-3;i<=10;i++){
            for(int y=-3;y<=3;y++){
                int r=(int)round(sqrt(9-y*y));
                p.along(i,10+y,-r,r,i%4==0?BRASS:i==10?COAL:TEAL);
            }
        }
        p.box(5,13,-1,7,19,1,NIGHT);
        for(int h:new int[]{14,18,20})base(p,6,h,0,h==20?2:1,h==20?2:1,1,COPPER);
        p.put(6,21,0,CAMPFIRE);
        base(p,0,14,0,2,2,1,GOLD);
        p.post(0,14,0,16,BRASS);
        var nose=p.facade(11,10,0,EAST);
        ring(nose,0,0,0,3,BRASS);
        ring(nose,0,0,0,1,COPPER);
        nose.put(0,0,1,LIT);
        for(int i=0;i<=2;i++)p.along(13-i,3+i,-3,3,i==2?RED:BEAM);
    }
}
