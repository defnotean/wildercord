package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.Shipwright.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Walking east, the north pier sells glass and lamp oil. The school
 * owns the round chart house, and fruit comes in under striped sail
 * to the south. Keep the old moorings, tall cranes and boarding bridges. */
final class SevenWharves {
    private SevenWharves(){}
    static final int[] COAST={561,579,598,621,637,660,678,696,729,758,779,814,833,859,878,909,934};
    static final CivicPlan PLAN=new CivicPlan(SevenWharves::yards,true);
    static void place(OathholdCanvas c){PLAN.place(c);}
    private static Block colour(int k){return k<0?TEAL:k>0?DYED_TERRACOTTA.red():INDIGO;}
    private static Block bright(int k){return k<0?CONCRETE.lightBlue():k>0?CONCRETE.orange():CONCRETE.purple();}
    private static Block lens(int k){return k<0?WATERGLASS:k>0?FIREGLASS:STAINED_GLASS.purple();}
    private static void yards(Stonework p){
        for(int k:new int[]{-1,0,1}){
            var q=p.facade(0,0,120*k,SOUTH);
            for(int x=557;x<=694;x++){
                if(k==0 && x>=616 && x<=624)continue;
                int j=x%16;
                for(int d:SIDES){
                    q.put(x,1,2*d,j==0?LIT:j==1 || j==15?BRASS:j%4==0?colour(k):BOARD);
                    if(j==1 || j==15)q.put(x,1,d,GOLD);
                    if(j==5 || j==11)q.put(x,1,3*d,STRIPPED_BIRCH_LOG);
                }
                if(j==2 || j==14)q.put(x,1,0,BRASS);
                if(j==0)q.put(x,1,0,bright(k));
            }
            portal(q,565,k);
            for(int side:SIDES){
                cloth(q,577,side,k,3);
                cloth(q,651,side,k,4);
                if(k!=0)cloth(q,687,side,k,4);
                house(q,613,side,k);
                baskets(q,563,side,k);
                baskets(q,648,side,k);
                if(k!=0)baskets(q,688,side,k);
                int[] poles=k==0?new int[]{572,604,640}:new int[]{572,604,640,672};
                for(int x:poles){
                    int z=6*side;
                    q.put(x,9,z,colour(k));
                    for(int i=1;i<=4;i++){
                        int y=i==4?9:10;
                        q.put(x+i,y,z,i<3?bright(k):i==3?WHITE:GOLD);
                        if(i<4)q.put(x+i,9,z,i==1?GOLD:colour(k));
                    }
                    q.post(x,11,z,12,MAST);
                    q.put(x,13,z,LIT);
                }
            }
            baskets(q,597,k>0?-1:1,k);
            baskets(q,632,k>0?1:-1,k);
            if(k==0){
                q.post(708,2,-5,6,MAST);
                q.post(708,2,5,6,MAST);
                q.along(708,7,-5,5,OAK);
                for(int j=-4;j<=4;j++)q.put(708,6,j,j%3!=0?tile(j):LIT);
                baskets(q,704,1,k);
            }
        }
        for(var a:Manifest.ALL)derrick(p,a);
        for(int d:SIDES){
            gate(p,d);
            for(int t=0;t<COAST.length;t++){
                int x=COAST[t];
                for(int j=-2;j<=2;j++){
                    p.put(x+j,1,d*214,j==0?GOLD:colour(d));
                    p.put(x+j,1,d*218,j==0?LIT:OAK);
                }
                var f=p.facade(x,0,d*210,d>0?SOUTH:NORTH);
                if((t+2*d)%3!=0)coaster(f,d,t);
                else sail(f,d,t);
            }
        }
    }
    private static Block tile(int j){return j%2==0?COPPER_ROSE:TEAL;}

    private static void portal(Stonework q,int x,int k){
        for(int d:SIDES){
            int z=d*5;
            for(int i:new int[]{-2,2}){
                q.post(x+i,2,z,8,MAST);
                for(int h:new int[]{2,5,8})q.put(x+i,h,z,h==8?GOLD:COPPER);
                q.rib(x+i,6,z,x+i,8,3*d,OAK);
                q.rib(x+i,8,z,x+i,10,0,colour(k));
                q.put(x+i,6,z-d,LANTERN);
            }
            q.across(x-3,8,z,x+3,OAK);
            q.across(x-3,9,z,x+3,bright(k));
            q.across(x-2,10,z,x+2,WHITE);
            q.across(x-1,11,z,x+1,colour(k));
            q.put(x,12,z,GOLD);
            q.put(x,13,z,LANTERN);
        }
        if(k==0){
            // Open astrolabe above the road, seen against the sky from the customs hall.
            for(int a=-5;a<=5;a++)for(int b=-5;b<=5;b++){
                int r=a*a+b*b;
                if(r>=20 && r<=28)q.put(x,14+a,b,a*b==0?LIT:COPPER);
                if(a==b && abs(a)<=4)q.put(x-1,14+a,b,GOLD);
                if(abs(a)+abs(b)<=2)q.put(x,14+a,b,r==0?LIT:r<=1?AZURE:WATERGLASS);
                if(a==0 && b!=0 && abs(b)<5)q.put(x,14,b,LINE);
            }
            q.along(x,9,-5,5,OAK);
        }else if(k<0){
            for(int t=-3;t<=3;t++){
                int y=13-abs(t);
                q.across(x-3,y,t,x+3,TEAL);
                q.across(x-2,y+1,t,x+2,t%2==0?WATERGLASS:WHITE);
                q.put(x-3,y+1,t,t%2==0?LIT:PEARL);
            }
            q.post(x,14,0,17,TEAL);
            for(int i:SIDES)q.rib(x,15,0,x,18,3*i,GOLD);
            q.across(x-1,12,0,x+1,LIT);
        }else{
            for(int i=-6;i<=6;i++){
                int y=9+(i*i)/7;
                q.across(x-2,y,i,x+2,abs(i)%3==1?WHITE:bright(k));
                q.put(x-3,y,i,abs(i)%3==1?GOLD:colour(k));
                if(i%2==0)q.put(x-3,y-1,i,LANTERN);
                if(abs(i)==6)q.post(x,8,i,y+1,OAK);
            }
            for(int j:SIDES){
                q.rib(x,11,5*j,x,14,4*j,MAST);
                q.put(x,15,4*j,SHROOMLIGHT);
                q.rib(x,16,4*j,x,17,1*j,MOSS_BLOCK);
            }
        }
    }
    private static void cloth(Stonework q,int x,int d,int k,int w){
        int z=d*5;
        for(int j:SIDES){
            int u=x+w*j;
            q.post(u,2,6*d,Math.max(7,k>0?6+w*w/5:8),MAST);
            q.rib(u,5,6*d,u,7,4*d,OAK);
            q.put(u,8,6*d,GOLD);
            q.put(u,9,6*d,LANTERN);
        }
        for(int i=-w;i<=w;i++){
            int y=(k==0?8-abs(i)/2:k<0?7+(abs(i)+1)/3:6+i*i/5);
            for(int h=4;h<=6;h++)q.put(x+i,y+(h==6?1:0),h*d,i%3==0?WHITE:bright(k));
            q.put(x+i,y-1,4*d,i%3==0?BRASS:colour(k));
            if(abs(i)==w-1)q.put(x+i,y-2,4*d,LANTERN);
        }
        q.across(x-w,3,z+d,x+w,BOARD);
    }
    private static void baskets(Stonework q,int x,int s,int k){
        q.across(x-2,2,4*s,x+2,BARREL);
        q.put(x-2,3,4*s,LANTERN);
        q.put(x,3,4*s,k>0?MELON:k==0?BOOKSHELF:PRISMARINE_BRICKS);
        q.put(x+1,3,4*s,k>0?PUMPKIN:k==0?CARTOGRAPHY_TABLE:SEA_LANTERN);
        q.put(x+2,2,5*s,COMPOSTER);
    }
    private static void house(Stonework q,int x,int s,int k){
        for(int d:SIDES){
            q.post(x+4*d,2,4*s,8,MAST);
            q.post(x+4*d,2,6*s,8,MAST);
            q.rib(x+4*d,5,5*s,x+2*d,7,5*s,OAK);
            q.put(x+4*d,6,4*s,GOLD);
            q.put(x+4*d,9,6*s,LIT);
        }
        q.across(x-4,7,4*s,x+4,BOARD);
        for(int u=-3;u<=3;u++){
            q.post(x+u,2,6*s,6,abs(u)<3?lens(k):OAK);
            q.put(x+u,2,4*s,k<0?DARK_PRISMARINE:k==0?STRIPPED_MANGROVE_LOG:BARREL);
            q.put(x+u,3,4*s,abs(u)==2?LANTERN:u==0?CRAFTING_TABLE:AIR);
        }
        for(int j=-5;j<=5;j++){
            int h=8+(k<0?(int)sqrt(max(0,16-j*j)):k>0?(5-abs(j))/2:j%2==0?1:0);
            for(int i=3;i<=7;i++){
                q.put(x+j,h,i*s,i==3 || i==7?colour(k):j%2==0?bright(k):WHITE);
                if(h>8 && i>3 && i<7)q.post(x+j,8,i*s,h-1,abs(j)==5?OAK:lens(k));
            }
            q.put(x+j,h,3*s,j%3==0?GOLD:colour(k));
        }
        if(k==0)for(int i:SIDES){
            q.post(x+3*i,9,5*s,13,BOARD);
            q.put(x+3*i,14,5*s,LIT);
        }
    }

    private static void derrick(Stonework p,Manifest a){
        var q=p.facade(a.x,0,a.pier,a.side>0?SOUTH:NORTH);
        int k=sign(a.pier);
        Block coat=switch(a){
            case KITE->RED;case HART->MINT;case SCHOOL->PURPLE;case CROWN->BLUE;
            case BELLHOUSE->DARK_PRISMARINE;case SALT->CONCRETE.orange();case TENDER->TEAL;
        };
        // The green tile, brass and lamp form the winch signature.
        q.put(0,1,5,GOLD);
        q.put(0,2,5,GLAZED_TERRACOTTA.lime());
        for(int s:SIDES){
            q.put(s,2,5,coat);
            q.put(s,1,5,COPPER);
            q.post(3*s,2,6,11,MAST);
            q.post(3*s,2,5,3,BOARD);
            q.rib(3*s,5,6,s,10,10,OAK);
            q.rib(3*s,4,6,3*s,9,4,ROPE);
            q.rib(s,10,10,s,10,14,coat);
            q.rib(3*s,12,6,s,10,14,GOLD);
            q.put(3*s,7,6,COPPER);
            q.put(3*s,12,6,LIT);
            q.post(s,10,4,14,coat);
            q.put(s,15,4,LANTERN);
            q.rib(s,14,4,s,11,14,LINE);
            q.rib(s,8,4,s,10,4,MAST);
        }
        q.across(-3,8,4,3,OAK);
        q.across(-3,9,4,3,coat);
        q.across(-3,10,6,3,COPPER);
        q.along(0,10,4,13,BOARD);
        q.put(0,10,12,LIT);
        q.put(0,9,4,GOLD);
        q.put(0,8,4,LIT);
        q.put(0,14,4,bright(k));
        for(int j=-2;j<=2;j++){
            q.put(j,1,4,abs(j)==2?coat:BRASS);
            if(j!=0)q.put(j,2,6,abs(j)==2?SEA_LANTERN:BOARD);
        }
    }
    private static int sign(int n){return Integer.signum(n);}
    private static void coaster(Stonework q,int d,int t){
        for(int h:SIDES){
            q.post(h*3,2,8,6,MAST);
            q.put(h*3,7,8,LIT);
            q.rib(h*3,5,8,h*3,7,5,COPPER);
            q.put(h*3,8,5,BRASS);
        }
        for(int i=-3;i<=3;i++){
            int y=7+((i+t)%3==0?1:0);
            q.along(i,y,5,8,abs(i)==2?WHITE:bright(d));
            q.put(i,y-1,5,i%2==0?colour(d):WHITE);
            q.put(i,2,8,abs(i)==3?OAK:t%2==0?BARREL:BOARD);
            if(i%2==0)q.put(i,3,8,i==0?LIT:t%3==0?HAY_BLOCK:t%3==1?MELON:BOOKSHELF);
        }
        q.across(-3,6,8,3,BOARD);
        q.across(-3,7,5,3,colour(d));
    }
    private static void sail(Stonework q,int d,int t){
        q.post(0,2,8,13,MAST);
        q.put(0,14,8,LIT);
        q.across(-4,12,8,4,BRASS);
        // At the kite loft the sail bellies out over the water. Leave
        // the full air column above the launch strip clear on the quay.
        int belly=d>0 && COAST[t]==934?9:7;
        for(int j=-3;j<=3;j++){
            int i=4-abs(j);
            for(int n=1;n<=i+1;n++)q.put(j,12-n,n==2 || n==3?belly:8,n==i+1?colour(d):j%2==0?WHITE:bright(d));
        }
        q.across(-3,2,8,3,BOARD);
        q.across(-2,3,8,2,t%2==0?DRIED_KELP_BLOCK:HAY_BLOCK);
    }
    private static void gate(Stonework p,int d){
        // The alley narrows to four blocks at the back of the nets.
        // The arch is mostly over the heads of the two fish porters.
        var q=p.facade(654,0,d*288,d>0?SOUTH:NORTH);
        for(int s:SIDES){
            for(int u:new int[]{-7,5}){
                q.post(u,1,s*2,6,MAST);
                q.put(u,1,s*2,TEAL);
                q.put(u,5,s*2,LIT);
                q.rib(u,5,s*2,u,7,0,GOLD);
                q.put(u,8,s*2,bright(d));
            }
            q.across(-7,6,s*2,5,BOARD);
            for(int u=-6;u<=4;u++)q.put(u,7,s*2,u%3==0?GOLD:colour(d));
        }
        q.across(-7,7,0,5,OAK);
        for(int u=-10;u<=8;u++){
            q.put(u,0,-2,u%3==0?LIT:colour(d));
            q.put(u,0,2,u%4==0?BRASS:TEAL);
            if(u%6==0)q.put(u,0,0,GOLD);
        }
        for(int j=-2;j<=2;j++){
            q.along(-7,8,j,j,abs(j)==2?COPPER:bright(d));
            q.put(5,8,j,abs(j)==2?COPPER:bright(d));
        }
        for(int u:new int[]{-4,-1,2}){
            int h=u==-1?4:5;
            q.post(u,h,0,6,LINE);
            q.put(u,h,0,SEA_LANTERN);
        }
        for(int u:new int[]{-5,0,3}){
            q.put(u,1,-2,BARREL);q.put(u,2,-2,u==0?LANTERN:DRIED_KELP_BLOCK);
            q.put(u+1,1,2,BARREL);
        }
    }
}
