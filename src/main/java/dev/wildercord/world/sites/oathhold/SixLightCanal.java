package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Two spans with actual treads, a junction at the palace stair,
 * and walks at quay level from the fountain to the west gate. */
final class SixLightCanal {
    private SixLightCanal(){}
    private static final Block RAIL=STRIPPED_DARK_OAK_LOG;
    private static final CivicPlan QUAYS=new CivicPlan(SixLightCanal::banks);
    private static final CivicPlan CLOISTER=new CivicPlan(p->bridge(p,true));
    private static final CivicPlan SUNSPAN=new CivicPlan(p->bridge(p,false));

    static void place(OathholdCanvas c){
        QUAYS.place(c);
        crossing(c,56);
        crossing(c,116);
        BellFleet.place(c);
    }
    static void crossing(OathholdCanvas c,int z){span(z).place(c,0,0,z);}
    static CivicPlan bank(){return QUAYS;}
    static CivicPlan span(int z){return z==56?CLOISTER:SUNSPAN;}

    private static void banks(Stonework p){
        for(int x=-26;x<=26;x++)for(int z=-9;z<=149;z++){
            int u=Math.abs(x);
            if(u<10)continue;
            Block m=u==10?LOW:u==11 || u==16?BOND:u==12?MINT:u==15?PALE:
                u<=18?MID:u==24?BRASS:(x+z)%5==0?MUD_BRICKS:ASHLAR;
            if((z==56 || z==116) && u>12)m=COPPER_ROSE;
            if(u<=11)p.post(x,-4,z,-1,ASHLAR);
            if(u==10 && z%6==0)p.put(x,-1,z,SEA_LANTERN);
            p.put(x,0,z,m);
        }
        for(int s:SIDES){
            // Leave gaps between the bollards at each boat's gangway.
            for(int z=0;z<=148;z++){
                if(Math.abs(z-56)<=5 || Math.abs(z-116)<=5)continue;
                boolean board=false;
                for(var boat:CanalCrew.values())if(boat.side==s && Math.abs(boat.z-z)<=2)board=true;
                if(board)continue;
                if(z%6==0){
                    p.put(s*10,1,z,RAIL);
                    p.put(s*10,2,z,z%12==0?LANTERN:GOLD);
                }else p.put(s*10,1,z,OathholdStreetscape.chainAxis(Direction.Axis.Z));
            }
            for(int z:new int[]{3,27,51,81,109,147})lampPost(p,s*17,z);
            for(int z:new int[]{15,39,72,97,134}){
                var table=p.facade(s*21,0,z,s<0?EAST:WEST);
                garden(table,s,z);
            }
        }
        p.box(-9,-4,149,9,0,149,LOW);
        p.across(-9,0,149,9,PALE);
        for(int x=-9;x<=9;x++){
            if(x%3==0){
                p.put(x,1,149,RAIL);
                p.put(x,2,149,Math.abs(x)%6==0?LANTERN:GOLD);
            }else p.put(x,1,149,OathholdStreetscape.chainAxis(Direction.Axis.X));
        }
        p.box(-13,-1,-9,13,0,-1,ASHLAR);
        p.box(-12,0,-8,12,0,-2,PALE);
        for(int x=-11;x<=11;x++){
            p.put(x,0,-5,Math.abs(x)%4==0?GOLD:BRASS);
            if(x%5==0){
                p.put(x,1,-1,LOW);
                p.put(x,2,-1,LANTERN);
            }else p.put(x,1,-1,OathholdStreetscape.chainAxis(Direction.Axis.X));
        }
        for(int x=-4;x<=4;x++)p.along(x,0,-9,-2,Math.abs(x)==4?GOLD:x==0?SKY:BLUE);
    }

    private static void lampPost(Stonework p,int x,int z){
        p.post(x,1,z,7,RAIL);
        p.put(x,1,z,LOW);
        p.put(x,2,z,GOLD);
        p.put(x,7,z,COPPER);
        p.put(x,8,z,LIT);
        p.along(x,6,z-2,z+2,RAIL);
        for(int s:SIDES){
            p.put(x,6,z+s,BRASS);
            p.lamp(x,5,z+s*2,2,false);
        }
    }

    private static void garden(Stonework p,int side,int z){
        p.box(-7,0,-4,7,0,3,MUD_BRICKS);
        p.frame(-7,0,-4,7,3,SPRUCE_PLANKS);
        p.box(-7,1,-4,7,1,-4,LOW);
        for(int x=-7;x<=7;x++){
            p.leaf(x,2,-4,x%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            if(x%5==0){
                p.put(x,2,-4,GOLD);
                p.put(x,3,-4,LANTERN);
            }
        }
        boolean blossom=(z>60)==(side<0);
        int k=(z==134||z==39)?-5:5;
        p.box(k-2,0,-3,k+2,0,2,GRASS_BLOCK);
        p.post(k,1,0,6,blossom?CHERRY_LOG:OAK_LOG);
        p.rib(k,4,0,k-1,6,2,blossom?CHERRY_LOG:OAK_LOG);
        for(int x=-3;x<=3;x++)for(int v=-3;v<=3;v++){
            int d=x*x+v*v;
            if(d>12)continue;
            int h=d<5?10:d<9?9:8;
            for(int y=7;y<=h;y++)p.leaf(k+x,y,v,blossom?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES);
            if((v+3*x)%5==0)p.leaf(k+x,6,v,blossom?CHERRY_LEAVES:AZALEA_LEAVES);
            if(d==1)p.put(k+x,1,v,x==0?WHITE_TULIP:OXEYE_DAISY);
        }
        p.lamp(k,6,2,2,false);
        int table=k>0?-2:2;
        p.across(table-1,1,0,table+1,STRIPPED_SPRUCE_LOG);
        p.put(table-1,2,0,LANTERN);
        p.put(table,2,0,z==72 || z==134?CAKE:POTTED_FERN);
        for(int s:SIDES)for(int u=-1;u<=1;u++)
            p.stair(table+u,1,s*2,SPRUCE_STAIRS,s<0?NORTH:SOUTH);
        p.post(table-2,1,-2,4,RAIL);
        p.post(table+2,1,-2,4,RAIL);
        for(int u=-3;u<=3;u++){
            int y=5-Math.abs(u)/3;
            Block stripe=z%2==1?WOOL.red():WOOL.cyan();
            p.along(table+u,y,-3,2,u%2==0?WOOL.white():stripe);
            p.put(table+u,y-1,2,u%2==0?WOOL.white():stripe);
        }
    }

    private static void bridge(Stonework p,boolean roof){
        for(int x=-12;x<=12;x++){
            int u=Math.abs(x);
            int y=u==12?1:u>7?2:u==7?3:4;
            int low=u>=10?-4:u>=8?0:u>=6?1:2;
            boolean tread=u==6 || u==7 || u==11 || u==12;
            p.box(x,low,-4,x,y-1,4,ASHLAR);
            for(int z=-4;z<=4;z++){
                boolean edge=Math.abs(z)==3;
                if(tread)p.stair(x,y,z,edge?POLISHED_DIORITE_STAIRS:QUARTZ_STAIRS,x>0?WEST:EAST);
                else p.put(x,y,z,edge?BRASS:z==0 && u==0?LIT:roof?SPRUCE_PLANKS:BOND);
            }
            for(int s:SIDES){
                int z=s*4;
                p.put(x,y,z,LOW);
                p.put(x,y+1,z,(u%3)==0?BOND:DIORITE_WALL);
                p.put(x,y-1,z,PALE);
                if(u==4 || u==8 || u==12){
                    p.put(x,y+1,z,LOW);
                    p.put(x,y+2,z,GOLD);
                    p.put(x,y+3,z,LANTERN);
                }
            }
        }
        for(int s:SIDES){
            int z=4*s;
            for(int u:new int[]{-10,10}){
                p.box(u-1,-4,z-1,u+1,1,z+1,LOW);
                p.post(u,-3,z+s,2,BOND);
                p.put(u,0,z+s,SEA_LANTERN);
            }
            p.put(0,3,z+s,GOLD);
            p.put(0,4,z+s,LIT);
            for(int u:new int[]{5,6,7})for(int t:SIDES){
                p.put(u*t,u==5?2:u==6?1:0,z+s,MINT);
            }
        }
        if(roof)cloister(p);
        else for(int s:SIDES){
            for(int t:SIDES){
                p.post(8*t,3,4*s,9,PALE);
                p.put(8*t,8,4*s,GOLD);
                p.put(8*t,9,4*s,LIT);
                needle(p,8*t,10,4*s,2,6,BLUE,GOLD);
                p.rib(8*t,9,4*s,4*t,6,4*s,BRASS);
                p.put(5*t,7,4*s,GOLD);
            }
            ring(p,0,9,4*s,4,GOLD);
            ring(p,0,9,4*s,3,BRASS);
            for(int k=0;k<8;k++)ray(p,0,9,4*s,k*Math.PI/4,1,4,GOLD);
            p.put(0,9,4*s,LIT);
            p.put(0,9,5*s,HONEY);
            p.post(0,14,4*s,15,GOLD);
            p.put(0,16,4*s,LIT);
        }
    }

    private static void cloister(Stonework p){
        for(int s:SIDES){
            for(int x:new int[]{-9,-3,3,9}){
                p.post(x,2,4*s,11,RAIL);
                p.put(x,7,4*s,GOLD);
                p.put(x,10,4*s,GOLD);
            }
            p.across(-10,11,4*s,10,RAIL);
            for(int x:new int[]{-6,0,6}){
                mould(p,x,5,4*s,3,3,3,STRIPPED_SPRUCE_LOG);
                p.lamp(x,10,4*s,2,false);
            }
            var a=p.facade(9*s,0,0,s>0?EAST:WEST);
            mould(a,0,3,0,4,6,4,RAIL);
            a.across(-4,12,0,4,RAIL);
            for(int u=-4;u<=4;u++){
                int h=16-Math.abs(u);
                a.post(u,12,0,h,u==0?RAIL:CALCITE);
                a.put(u,h,1,GOLD);
            }
            a.put(0,14,1,LIT);
        }
        for(int z=-5;z<=5;z++){
            int h=17-Math.abs(z);
            p.box(-11,h-1,z,11,h,z,MINT);
            for(int x=-10;x<=10;x+=5){
                p.post(x,h-1,z,h+1,TEAL);
                p.put(x,h+1,z,COPPER_ROSE);
            }
            for(int s:SIDES)p.post(11*s,h-1,z,h,RAIL);
        }
        p.across(-11,18,0,11,GOLD);
        for(int x:new int[]{-10,0,10})p.post(x,19,0,20,LIT);
        for(int x:new int[]{-5,0,5})p.lamp(x,15,0,5,false);
    }
}
