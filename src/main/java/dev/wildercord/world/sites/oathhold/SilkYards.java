package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.CraftMarket.Dye;
import static dev.wildercord.world.sites.oathhold.GuildForms.*;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Fruit, cloth, instruments and the little theatre of the south market. */
final class SilkYards {
    private SilkYards(){}
    static void build(Stonework p,GuildSquare square,Dye d){
        int n=square.trim();
        switch(square.trade()){
            case CITRON -> citron(p,n,d);
            case NOODLES -> noodles(p,n,d);
            case TIGER -> tiger(p,n,d);
            case CARPET -> carpet(p,n,d);
            case FAN -> fan(p,n,d);
            case SWEETS -> sweets(p,n,d);
            case HARP -> harp(p,n,d);
            default -> throw new IllegalArgumentException(square.name());
        }
    }

    private static void citron(Stonework p,int n,Dye d){
        // A spiral of peel hangs down over the juice counter.
        for(int s:SIDES){
            p.box(-8,1,3*s,8,2,3*s,STRIPPED_BIRCH_LOG);
            p.across(-8,2,3*s,8,QUARTZ_BRICKS);
            for(int x=-7;x<=7;x+=2){
                p.put(x,3,3*s,(x+s)%3==0?PUMPKIN:MELON);
                p.put(x,1,4*s,BARREL);
            }
            p.post(s*8,1,0,11,PINE);
            p.rib(s*8,6,0,s*3,10,0,PINE);
            p.put(s*8,12,0,LANTERN);
        }
        p.box(-1,1,-2,1,12,2,STRIPPED_OAK_LOG);
        base(p,0,8,0,9,5,3,WOOL.green());
        base(p,0,9,0,8,4,3,LEAF_TILE);
        oval(p,0,17,0,8,8,6,DYED_TERRACOTTA.orange());
        for(int t:SIDES){
            var a=p.facade(0,17,t*5,t>0?SOUTH:NORTH);
            for(int x=-7;x<=7;x++){
                int r=(int)sqrt(52-x*x);
                a.post(x,-r,0,r,WOOL.orange());
            }
            ring(a,0,0,0,7,BRASS);
            ring(a,0,0,1,6,IVORY);
            for(int i=0;i<8;i++)ray(a,0,0,1,PI*(i*.25+n*.05),0,6,IVORY);
            a.put(0,0,1,LIT);
            a.put(2,-2,1,GOLD);
            a.put(-1,3,1,GOLD);
        }
        p.rib(0,25,0,-2,28,0,PINE);
        oval(p,3,26,0,5,2,2,LEAF_TILE);
        oval(p,-5,25,1,4,1,3,DYED_TERRACOTTA.green());
        p.rib(0,25,2,7,27,0,WOOL.lime());
        for(int k=0;k<80;k++){
            double angle=k*.135;
            int x=(int)round(10.7*cos(angle)),h=20-k/5,z=(int)round(7*sin(angle));
            if(h<=4 && abs(z)>5)continue;
            p.post(x,h-1,z,h,WOOL.orange());
            p.put(x,h+1,z,WOOL.yellow());
        }
    }

    private static void noodles(Stonework p,int n,Dye d){
        // Two sticks have caught the last three noodles.
        for(int s:SIDES){
            p.box(s*7-1,1,-2,s*7+1,7,2,BEAM);
            p.rib(s*7,5,0,s*4,8,0,BEAM);
            p.across(-9,1,s*4,9,PINE);
            for(int i=-8;i<=8;i+=2){
                p.put(i,2,4*s,i==0?LANTERN:i%4==0?CAULDRON:FLOWER_POT);
                p.stair(i,1,5*s,SPRUCE_STAIRS,s>0?SOUTH:NORTH);
            }
            p.put(-6,1,3*s,SMOKER);
            p.put(6,1,3*s,BARREL);
        }
        p.box(-9,7,-3,9,8,3,RED);
        for(int y=9;y<=16;y++){
            int r=y<11?4:y-6;
            base(p,0,y,0,r,min(6,r),r/3,y==10||y==15?BRASS:y%3==0?WHITE:d.deep());
            if(y>=12 && y<=14)for(int s:SIDES)p.put((y-13)*2,y,s*min(6,r),BOND);
        }
        base(p,0,16,0,9,5,3,DYED_TERRACOTTA.orange());
        for(int j=-1;j<=1;j++){
            p.across(j*4-1,17,-2,j*4+1,WOOL.white());
            p.put(j*4,18,-2,GOLD);
            p.across(j*4-1,17,3,j*4+1,WOOL.lime());
            p.put(j*4+2,17,2,DYED_TERRACOTTA.green());
            for(int y=0;y<=9;y++){
                int dx=(y+3+j)%5==0?1:0;
                p.across(-4+2*j,17+y,0,-4+2*j+dx,SMOOTH_SANDSTONE);
                if(dx!=0)p.put(-3+2*j,18+y,0,SMOOTH_SANDSTONE);
            }
        }
        for(int s:SIDES){
            p.rib(-8,24,s,10,30,4*s,PINE);
            p.rib(-8,25,s,10,31,4*s,RED);
            p.rib(6,29,3*s,10,30,4*s,GOLD);
            p.put(4,17,s,CAMPFIRE);
            p.rib(-10,8,s*2,-12,12,s*2,d.light());
            p.post(-12,1,s*2,11,BEAM);
            p.put(-12,6,s*2,LIT);
        }
    }

    private static void tiger(Stonework p,int n,Dye d){
        // Sliding screens open under the jaw of the festival mask.
        for(int s:SIDES){
            p.box(s*8-1,1,-4,s*8+1,17,4,RED);
            p.box(s*8-1,2,-4,s*8+1,3,4,BRASS);
            p.box(s*8-1,9,-4,s*8+1,9,4,BEAM);
            p.along(s*10,1,-3,3,PINE);
            for(int t:SIDES){
                p.post(8*s,5,4*t,8,d.deep());
                p.put(8*s,4,t*4,LIT);
                p.lamp(s*5,11,t*3,4,false);
                p.rib(s*7,6,3*t,3*s,10,3*t,BEAM);
            }
        }
        p.box(-9,11,-3,9,13,3,RED);
        oval(p,0,18,0,9,8,5,DYED_TERRACOTTA.orange());
        for(int s:SIDES){
            oval(p,s*7,24,0,3,3,2,NIGHT);
            oval(p,s*7,24,2,2,2,1,d.light());
            p.rib(s*7,17,3,s*11,21,3,COAL);
            p.rib(s*7,17,-3,s*11,21,-3,BRASS);
            p.post(s*10,12,3,16,RED);
            p.put(s*10,11,3,LIT);
            for(int i=0;i<3;i++){
                p.rib(9*s,19-i*2,3,6*s,19-i*2,5,NIGHT);
                p.rib(9*s,19-i*2,-3,6*s,19-i*2,-5,NIGHT);
                p.rib(4*s,16-i,7,11*s,17-2*i,6,IVORY);
            }
            oval(p,3*s,15,5,3,2,2,IVORY);
            p.post(s*3,10,6,14,IVORY);
            p.post(s*4,12,6,13,IVORY);
            p.rib(s,18,6,s*6,20,5,NIGHT);
            p.rib(s,19,6,s*7,21,4,BEAM);
            p.across(s*4-1,18,6,s*4+1,LIT);
            p.put(s*4,18,7,COAL);
            p.rib(s,22,5,s*4,24,4,NIGHT);
        }
        p.across(-2,16,7,2,NIGHT);
        p.across(-1,15,7,1,NIGHT);
        p.post(0,20,5,25,NIGHT);
        p.across(-4,22,5,4,NIGHT);
        p.across(-3,24,5,3,NIGHT);
        ring(p,0,19,-5,5,BRASS);
        for(int i=0;i<8;i++)ray(p,0,19,-5,i*PI/4,0,4,d.deep());
        p.put(0,19,-6,LIT);
        pitch(p,0,6,0,-4,6,3,d.roof(),GOLD);
    }

    private static void carpet(Stonework p,int n,Dye d){
        for(int x:new int[]{-10,0,10}){
            p.box(x-1,1,-1,x+1,7,1,BEAM);
            p.post(x,6,0,16,PINE);
            base(p,x,3,0,2,2,1,d.edge());
            base(p,x,7,0,2,2,1,GOLD);
            for(int s:SIDES){
                p.put(x,1,3*s,LOOM);
                p.put(x,2,3*s,LANTERN);
            }
        }
        for(int s:SIDES){
            p.across(-10,12,s,10,BEAM);
            p.across(-10,16,s,10,BRASS);
            p.rib(10*s,14,0,10*s,17,5*s,BEAM);
            p.rib(10*s,14,0,10*s,17,-5*s,BEAM);
            for(int i=-8;i<=8;i++){
                int h=10+floorMod(i+4,4);
                if(abs(i)<=1)continue;
                p.post(i,h-6,2*s,h,i%3==0?d.light():WOOL.purple());
                p.put(i,h-7,s*2,GOLD);
            }
        }
        for(int x=-13;x<=13;x++){
            int h=18+(int)round(sin((x+n)*.297)*2);
            for(int z=-6;z<=6;z++){
                int y=h+(abs(z)<4?0:1)+(x*z>0?1:0);
                int r=abs(x)+2*abs(z),border=min(13-abs(x),6-abs(z));
                var b=border==0?GOLD:border==1?d.deep():r==4?LIT:r==6||r==9?IVORY:
                    r<4?BRASS:(x+z)%2==0?d.deep():d.light();
                p.post(x,y-1,z,y,b);
                if((x+z)%2==0 && border==0)p.post(x,y-4,z,y-2,(x+z)%4==0?IVORY:d.light());
            }
        }
    }

    private static void fan(Stonework p,int n,Dye d){
        for(int s:SIDES){
            p.box(7*s-1,1,-2,7*s+1,9,2,COPPER_ROSE);
            p.post(7*s,3,3*s,7,BEAM);
            p.box(7*s-2,1,-3,7*s+2,2,3,TEAL);
            p.rib(s*7,9,0,s*3,5,0,NIGHT);
        }
        base(p,0,1,0,4,4,2,LOW);
        oval(p,0,6,0,4,6,4,TEAL);
        // Folded ribs, eye-spotted feathers, then the little blue head.
        for(int j=0;j<13;j++){
            double a=PI*j/12;
            int r=14-abs(j-6)/3;
            int x=(int)round(cos(a)*r),y=11+(int)round(sin(a)*r);
            for(int k=-3;k<=3;k++){
                if((j==0&&k<0)||(j==12&&k>0))continue;
                ray(p,0,9,-2,a+k*.045,2,r+1,k==0?GOLD:k%2==0?TEAL:MINT);
            }
            p.rib(0,7,-1,x,y,-1,BRASS);
            oval(p,x,y,0,2,2,1,d.deep());
            for(int s:SIDES){
                ring(p,x,y,s,2,GOLD);
                p.put(x,y,s,SEA_LANTERN);
                p.put(x,y+1,s,BLUE);
                p.put(x,y-1,s,TEAL);
            }
        }
        oval(p,0,14,3,3,7,2,BLUE);
        oval(p,0,21,4,3,3,2,TEAL);
        for(int s:SIDES){
            p.put(2*s,22,5,WHITE);
            p.put(2*s,22,6,NIGHT);
            p.rib(0,22,4,s*2,26,4,GOLD);
            p.put(2*s,27,4,d.deep());
            p.rib(0,10,5,s*2,13,5,MINT);
        }
        p.along(0,20,6,8,BRASS);
        p.put(0,19,8,GOLD);
    }

    private static void sweets(Stonework p,int n,Dye d){
        p.box(-8,1,-3,8,6,3,STRIPPED_BIRCH_LOG);
        for(int t:SIDES){
            var a=p.facade(0,0,3*t,t>0?SOUTH:NORTH);
            a.box(-6,2,-1,6,5,0,AIR);
            a.across(-7,1,1,7,PINE);
            a.across(-6,2,-2,6,SMOKER);
            for(int i=-6;i<=6;i+=2)a.put(i,2,1,i%4==0?CAKE:LANTERN);
            for(int i=-9;i<=9;i++){
                a.post(i,6,1,7,i%2==0?WOOL.white():d.deep());
                if(i%2==0)a.put(i,5,1,d.light());
            }
        }
        for(int j=0;j<4;j++){
            int h=8+j*4,r=10-j*2;
            for(int k=0;k<4;k++){
                base(p,0,h+k,0,r,min(6,r),r/3,k==0?BRASS:k==2?d.light():k==3?WHITE:MUD_BRICKS);
            }
            for(int t:SIDES)for(int x=2-r;x<r-1;x+=3){
                int z=min(6,r)-max(0,abs(x)-r+r/3);
                p.post(x,h+2,z*t,h+3,IVORY);
                p.put(x,h+4,z*t,RED_NETHER_BRICKS);
            }
        }
        for(int i=-1;i<=1;i++){
            p.post(2*i,24,0,26,d.deep());
            p.put(2*i,27,0,LIT);
            p.put(2*i,28,0,HONEY);
        }
    }

    private static void harp(Stonework p,int n,Dye d){
        p.box(-9,1,-3,9,2,3,BEAM);
        for(int i=-8;i<=8;i++){
            int h=5+(8-i)/3;
            p.box(i,3,-2,i,h,2,PINE);
            for(int t:SIDES)p.put(i,h,2*t,BRASS);
            p.post(i,h+1,0,23+(int)round(2*sin(.37*i)),i%3==0?END_ROD:IRON_CHAIN);
        }
        for(int s:SIDES){
            p.box(s*9-1,2,-2,s*9+1,22,2,BEAM);
            p.rib(9*s,2,3,11*s,16,3,COPPER_ROSE);
            p.rib(9*s,2,-3,11*s,16,-3,COPPER_ROSE);
            for(int h:new int[]{3,12,19})base(p,s*9,h,0,2,2,0,BRASS);
            p.put(s*9,4,3*s,LIT);
            ring(p,-2*s,5,3*s,2,GOLD);
            p.put(-2*s,5,3*s,NIGHT);
        }
        for(int i=-10;i<=10;i++){
            int h=23+(int)round(2*sin(.37*i));
            p.box(i,h-1,-1,i,h+1,1,PINE);
            for(int t:SIDES)p.put(i,h,2*t,i%3==0?LIT:GOLD);
        }
        ring(p,-9,24,0,3,BRASS);
        ring(p,9,22,0,3,BRASS);
    }
}
