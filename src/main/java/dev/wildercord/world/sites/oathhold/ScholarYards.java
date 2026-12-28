package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.CraftMarket.Dye;
import static dev.wildercord.world.sites.oathhold.GuildForms.*;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Books, practical astronomy and the botanical school. */
final class ScholarYards {
    private ScholarYards(){}
    static void build(Stonework p,GuildSquare square,Dye d){
        int n=square.trim();
        switch(square.trade()){
            case OWL -> owl(p,n,d);
            case TONIC -> tonic(p,n,d);
            case LENS -> lens(p,n,d);
            case QUILL -> quill(p,n,d);
            case SUMS -> sums(p,n,d);
            case BLOOM -> bloom(p,n,d);
            case MOON -> moon(p,n,d);
            default -> throw new IllegalArgumentException(square.name());
        }
    }

    private static void owl(Stonework p,int n,Dye d){
        // A lending library under the wings. The owl clasps an open book.
        for(int s:SIDES){
            p.box(s*7-2,1,-2,s*7+2,9,2,BOOKSHELF);
            for(int i=2;i<=10;i+=4)p.box(s*7-2,i,-3,s*7+2,i,3,BEAM);
            for(int t:SIDES){
                p.post(s*9,1,3*t,10,PINE);
                p.put(s*9,2,t*3,d.edge());
                p.put(s*9,7,t*3,LIT);
                p.put(s*6,1,t*4,LECTERN);
                p.stair(s*8,1,t*4,SPRUCE_STAIRS,t>0?NORTH:SOUTH);
            }
        }
        p.box(-8,9,-3,8,10,3,BEAM);
        for(int s:SIDES){
            var a=p.facade(0,0,s*3,s>0?SOUTH:NORTH);
            mould(a,0,1,0,5,5,4,BOND);
            a.lamp(0,8,0,3,false);
            for(int i=0;i<7;i++){
                int y=9+i/3;
                a.post(s*i,y,1,y+2,IVORY);
                a.put(s*i,y-1,1,d.deep());
                a.post(-s*i,y,1,y+2,IVORY);
                a.put(-s*i,y-1,1,d.deep());
                if(i>1&&i<6)a.put(i,y+1,1,SMOOTH_SANDSTONE);
            }
        }
        Block feather=n%2==0?DARK_OAK_PLANKS:DYED_TERRACOTTA.gray();
        oval(p,0,17,0,7,7,5,feather);
        oval(p,0,16,2,5,5,4,SMOOTH_SANDSTONE);
        oval(p,0,22,0,8,6,5,feather);
        for(int s:SIDES){
            for(int i=0;i<5;i++){
                int y=11+i;
                p.post((6+i)*s,y,0,21-i/2,BEAM);
                p.post((6+i)*s,y+1,1,20-i/2,i%2==0?PINE:feather);
                p.rib(6*s,21-i,(i-2),s*10,19-i,(i-2),d.roof());
            }
            for(int x=0;x<=2;x++){
                p.post(s*(x+2),11,4,12,BRASS);
                p.put(s*(x+2),11,5,GOLD);
            }
            for(int j=0;j<5;j++){
                p.rib(4*s,25,2-j,8*s,29-j,2-j,feather);
                p.rib(6*s,25,2-j,8*s,28-j,2-j,feather);
            }
            oval(p,3*s,23,4,4,4,2,IVORY);
            ring(p,3*s,23,6,3,BRASS);
            oval(p,3*s,23,6,2,2,1,NIGHT);
            p.put(s*3,24,7,LIT);
            p.rib(0,25,7,s*7,27,4,BEAM);
            p.rib(3*s,25,-4,6*s,21,-5,BRASS);
            p.rib(s*6,21,-5,s*2,17,-5,BRASS);
        }
        for(int i=0;i<=3;i++)p.put(0,22-i,7-i/2,i==3?BRASS:GOLD);
        for(int i=0;i<=5;i++)p.put(0,14+i,-5,i%2==0?d.edge():COPPER_ROSE);
    }

    private static void tonic(Stonework p,int n,Dye d){
        // Two flasks at distinct temperatures share a coiled condenser.
        for(int side:SIDES){
            int x=side*6,r=side<0?5:4;
            base(p,x,1,0,5,4,2,LOW);
            base(p,x,2,0,4,3,1,COPPER);
            base(p,x,3,0,3,3,2,side<0?SHROOMLIGHT:PACKED_ICE);
            int h=side<0?11:9;
            for(int j=4;j<=h+r;j++){
                int a=j-h;
                int w=(int)round(sqrt(max(0,(r+1)*(r+1)-a*a)));
                w=max(2,w);
                int dep=min(w,j<=5?4:5),cut=w/2;
                for(int dz=-dep;dz<=dep;dz++){
                    int m=w-max(0,abs(dz)+cut-dep);
                    p.across(x-m,j,dz,x+m,side<0?HONEY:WATERGLASS);
                    if(abs(dz)<dep && m>0)p.across(x-m+1,j,dz,x+m-1,j<h+n%3?
                        (side<0?RUBY:STAINED_GLASS.cyan()):AIR);
                }
                if(j<h+n%3)p.put(x,j,0,j%2==0?LIT:SEA_LANTERN);
                if(j==h-2||j==h+4)octagon(p,x,j,0,w,1,COPPER);
            }
            int top=side<0?23:18;
            for(int y=h+r+1;y<=top;y++)base(p,x,y,0,2,2,1,y>=top-2?COPPER:PEARL);
            p.post(x,top+1,0,top+2,BRASS);
            p.post(x,2,4,4,CAULDRON);
            for(int s:SIDES)p.put(x+2*s,2,4,BREWING_STAND);
            for(int j=0;j<5;j++)p.put(x-1,h+j-2,5,j==1||j==4?GLOWSTONE:PEARL);
        }
        p.across(-6,25,0,0,BRASS);
        p.across(0,20,0,6,BRASS);
        for(int i=0;i<96;i++){
            double a=i*.196;
            p.put((int)round(sin(a)*2),20+i/16,(int)round(cos(a)*2),COPPER);
        }
    }

    private static void lens(Stonework p,int n,Dye d){
        for(int x=-8;x<=8;x+=8){
            base(p,x,1,0,3,3,2,BOND);
            base(p,x,2,0,2,2,1,BRASS);
            p.box(x-1,3,-1,x+1,6,1,INDIGO);
            p.rib(x,6,0,0,12,0,BLUE);
            for(int s:SIDES)p.rib(x+s,6,s,s,12,s,GOLD);
        }
        int eye=14;
        for(int x=-11;x<=11;x++){
            int w=x<-8?1:x<-3?2:x<4?3:x<9?4:5;
            int h=eye+(int)round(x*.71);
            boolean ring=x==11||x==8||x==4||x==-4||x==-9;
            for(int z=-w;z<=w;z++){
                int y=(int)round(sqrt(w*w-z*z));
                p.post(x,h-y,z,h+y,ring?GOLD:x==10?MINT:d.roof());
                if(x==11 && abs(z)<w)p.post(x,h-y+1,z,h+y-1,z<0?AZURE:WATERGLASS);
            }
        }
        p.put(12,22,0,SEA_LANTERN);
        p.put(12,25,2,PEARL);
        for(int s:SIDES){
            var b=p.facade(0,0,s*4,s>0?SOUTH:NORTH);
            axle(b,0,11,0,3,8,BRASS,COPPER_ROSE);
            b.put(0,11,1,LIT);
            b.put(-3,1,0,CARTOGRAPHY_TABLE);
            b.put(3,1,0,LECTERN);
            b.rib(s*7,2,0,s*3,8,0,BEAM);
        }
        for(int y=8;y<=16;y++)p.put(-12,y,-3,y%2==0?BEAM:BRASS);
        p.post(-12,1,-3,7,BEAM);
        flag(p,-12,16,-3,1,d.deep());
    }

    private static void quill(Stonework p,int n,Dye d){
        for(int j=1;j<=7;j++){
            int w=j==1||j==5?6:j<5?5:3;
            base(p,-3,j,0,w,min(4,w),2,j==5?GOLD:j==7?BRASS:INDIGO);
        }
        base(p,-3,7,0,2,2,1,COAL);
        for(int t:SIDES){
            p.box(4,1,t*3,11,2,t*3,BEAM);
            for(int i=0;i<8;i++){
                int k=3+i/4;
                int x=4+i;
                p.post(x,k,3*t,k+2,IVORY);
                p.put(x,k,4*t,n%2==0?d.deep():COPPER_ROSE);
                p.put(x,k+2,4*t,SMOOTH_SANDSTONE);
            }
            p.put(7,3,t*4,LECTERN);
            p.put(-3,3,4*t,CHISELED_QUARTZ_BLOCK);
            p.put(-3,4,4*t,LIT);
        }
        for(int y=7;y<=31;y++){
            int k=y-7,x=-3+k/2;
            p.post(x,y,0,y+1,k<6?BRASS:GOLD);
            if(k<5)continue;
            for(int t:SIDES){
                int span=(int)round((t>0?4.2:6)*sin(PI*(k-5)/20));
                if(k%5==0)span-=2;
                for(int i=1;i<=span;i++){
                    int h=y-t*i/2;
                    p.post(x+i*t,h,-1,h+1,i==span?d.light():IVORY);
                    p.put(x+i*t,h,0,i==span?d.deep():BOND);
                }
                p.put(x,y,t,k%3==1?LIT:BRASS);
            }
        }
    }

    private static void sums(Stonework p,int n,Dye d){
        // Each column adds up to its position on the counting frame.
        base(p,0,1,0,11,4,2,LOW);
        for(int s:SIDES){
            p.box(s*10-1,2,-2,s*10+1,20,2,BEAM);
            for(int h:new int[]{3,8,15,19})base(p,10*s,h,0,1,3,0,BRASS);
            p.put(10*s,9,3*s,LIT);
            p.across(-8,1,4*s,8,d.edge());
            for(int i=-6;i<=6;i+=2){
                p.put(i,2,4*s,BOOKSHELF);
                if(i%4==0)p.put(i,3,4*s,LANTERN);
            }
        }
        for(int h:new int[]{3,14,21}){
            p.box(-11,h,-1,11,h+1,1,PINE);
            p.across(-11,h,2,11,BRASS);
            p.across(-11,h,-2,11,BRASS);
        }
        for(int i=-2;i<=2;i++){
            int x=i*4,k=(n+i+7)%5;
            p.post(x,4,0,21,GOLD);
            for(int a=0;a<5;a++){
                boolean top=a==4;
                int y=top?((n+i)%2==0?17:19):5+2*a+(a<4-k?0:2);
                base(p,x,y,0,1,2,1,top?MINT:(a%2==0?d.deep():d.light()));
                p.across(x-1,y+1,0,x+1,top?TEAL:BRASS);
                p.put(x,y,2,LIT);
                p.put(x,y,-2,LIT);
            }
        }
        for(int x=-12;x<=12;x++){
            int h=23+max(0,abs(x)-9);
            p.along(x,h,-3,3,d.roof());
            for(int s:SIDES)p.put(x,h,s*4,BRASS);
        }
    }

    private static void bloom(Stonework p,int n,Dye d){
        // Botanist's conservatory with a specimen growing through the roof.
        p.box(-10,1,-4,10,1,4,BOND);
        for(int s:SIDES){
            p.box(-9,2,3*s,9,2,3*s,GRASS_BLOCK);
            for(int x=-9;x<=9;x++){
                p.put(x,2,4*s,POLISHED_GRANITE);
                p.put(x,3,s*3,x%3==0?AZALEA:FLOWERING_AZALEA);
            }
        }
        for(int x=-9;x<=9;x++){
            int a=abs(x),h=10+(a<4?3:a<7?1:0);
            for(int s:SIDES){
                p.post(x,3,4*s,h-4,x%3==0?TEAL:PEARL);
                for(int i=0;i<=4;i++){
                    if(a<4&&i>1)continue;
                    p.put(x,h-4+i,(4-i)*s,x%3==0||i==0?MINT:WATERGLASS);
                }
                if(a==3||a==6||a==9)p.put(x,4,5*s,LIT);
            }
        }
        for(int x:new int[]{-5,0,5}){
            int h=x==0?22:14;
            int w=x==0?7:4;
            p.post(x,1,0,h,WOOL.green());
            for(int s:SIDES){
                p.rib(x,h-w,0,x+s*w,h-2,0,LEAF_TILE);
                p.rib(x,h-w+1,0,x+s*(w-2),h-3,0,WOOL.green());
            }
            for(int i=0;i<6;i++){
                double a=i*PI/3+.19*n;
                int u=x+(int)round(w*.64*cos(a)),y=h+(int)round(w*.64*sin(a));
                oval(p,u,y,0,x==0?3:2,x==0?3:2,2,i%2==0?d.light():d.deep());
                ray(p,x,h,2,a,1,w*.89,WOOL.white());
            }
            for(int s:SIDES){
                oval(p,x,h,2*s,x==0?3:2,x==0?3:2,1,BRASS);
                p.put(x,h,3*s,LIT);
                for(int i=0;i<6;i++)ray(p,x,h,3*s,i*PI/3,1,2,GOLD);
            }
        }
    }

    private static void moon(Stonework p,int n,Dye d){
        // A hollow crescent balances between the ends of a covered walk.
        for(int s:SIDES){
            p.box(8*s-1,1,-3,8*s+1,8,3,INDIGO);
            p.box(8*s-2,2,-3,8*s+2,2,3,BOND);
            for(int t:SIDES){
                p.post(7*s,3,t*3,10,BRASS);
                p.put(8*s,5,t*3,SEA_LANTERN);
                p.rib(7*s,6,t*2,4*s,9,t*2,MINT);
            }
            p.rib(7*s,8,0,13*s,12,0,TEAL);
            p.rib(9*s,8,0,13*s,12,0,GOLD);
        }
        for(int i=-12;i<=12;i++){
            int h=10+max(0,abs(i)-9);
            p.along(i,h,-4,4,TEAL);
            if(i%5==0)for(int s:SIDES)p.lamp(i,h-1,3*s,3,true);
        }
        for(int y=-10;y<=10;y++)for(int x=-10;x<=10;x++){
            double r=hypot(x,y),j=hypot(x-4,y-2);
            if(r>10||j<8.8)continue;
            p.along(x,19+y,-1,1,r>9||j<9.8?GOLD:IVORY);
            if(r<9&&j>10)p.along(x,19+y,-2,2,(x+y)%7==0?LIT:WHITE);
        }
        p.post(6,12,0,20,IRON_CHAIN);
        for(int i=0;i<8;i++)ray(p,6,20,0,i*PI/4,0,i%2==0?4:2,BRASS);
        for(int s:SIDES)p.put(6,20,s,LIT);
        for(int i=0;i<3;i++)oval(p,i*4-7,11+i%2,0,4,2,3,i%2==0?PEARL:WATERGLASS);
    }
}
