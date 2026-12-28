package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.abs;

/** Two ropewalks astride the beacon towers. Each has an open lane
 * beneath the line, a working floor against the stone and a separate
 * approach to the old stairs. The plank ends sit on real corbels. */
final class FogLoom {
    private FogLoom(){}
    static final Block DRUM=CHISELED_COPPER.waxed().oxidized();
    private static final Block OAK=STRIPPED_SPRUCE_LOG,PITCH=DARK_OAK_WOOD;
    static final int HEAD=226,END=286;
    private static final class Plans{
        static final CivicPlan NORTH=new CivicPlan(w->draw(w,-1),true);
        static final CivicPlan SOUTH=new CivicPlan(w->draw(w,1),true);
    }
    static CivicPlan plan(int s){return s<0?Plans.NORTH:Plans.SOUTH;}
    static void place(OathholdCanvas c){
        for(int s:SIDES)if(c.intersects(946,s*220-71,954,s*220+71))plan(s).place(c);
    }
    private record Port(Block roof,Block edge,Block flag,Block silk,Block glass,Block lantern,Block eaves){
        boolean cold(){return roof==TEAL;}
    }
    private static void draw(Stonework w,int s){
        var f=s<0?new Port(TEAL,MINT,INDIGO,CONCRETE.cyan(),WATERGLASS,SEA_LANTERN,DARK_PRISMARINE_STAIRS):
            new Port(COPPER,COPPER_ROSE,DYED_TERRACOTTA.red(),DYED_TERRACOTTA.orange(),FIREGLASS,LIT,BRICK_STAIRS);
        TideGlass.draw(w,s);
        for(int a=HEAD-3;a<=END+4;a++){
            if(a>=231 && a<=249)continue;
            w.put(947,0,a*s,(a&3)==0?f.edge:MID);
            w.put(948,0,a*s,a%6==0?f.lantern:LOW);
            w.put(949,0,a*s,(a&3)==2?f.edge:MID);
            w.across(950,0,a*s,953,abs(a-HEAD)<=4 || abs(a-END)<=3?DARK:SPRUCE_PLANKS);
        }
        for(int a:new int[]{HEAD,END}){
            boolean head=a==HEAD;
            var p=w.facade(953,0,s*a,WEST);
            hoist(p,f,head);
            if(head)wheel(p,f);
            else weights(p,f);
        }
        for(int i=0;i<3;i++)knotHouse(w.facade(953,0,s*(254+12*i),WEST),f,i);
        for(int a:new int[]{250,260,272,290}){
            var p=w.facade(953,0,a*s,WEST);
            p.box(-1,1,0,1,1,1,OAK);
            p.across(-1,2,0,1,PITCH);
            p.post(0,3,0,4,OAK);
            p.put(0,5,0,f.edge);
            for(int d:SIDES){
                p.put(d,2,1,SPRUCE_FENCE);
                p.put(d,3,1,d==s?SOUL_LANTERN:LANTERN);
            }
            p.put(0,2,1,f.cold()?DARK_PRISMARINE:RED_NETHER_BRICKS);
        }
    }
    private static void hoist(Stonework p,Port f,boolean head){
        int r=head?4:3;
        p.box(-r,1,0,r,9,0,PITCH);
        p.box(1-r,2,0,r-1,8,0,f.lantern);
        p.box(1-r,2,1,r-1,8,1,f.glass);
        p.box(-r,1,1,r,1,1,LOW);
        p.across(-3,1,2,3,LOW);
        for(int d:SIDES){
            int u=r*d;
            p.post(u,1,1,10,OAK);
            p.post(u,2,2,8,PITCH);
            for(int y:new int[]{1,3,7,9})if(y>1 || !head)p.put(u,y,2,y==9?f.roof:BRASS);
            p.put(u,2,3,f.edge);
            p.put(u,3,3,d>0?LANTERN:SOUL_LANTERN);
            p.corbel(u,7,3,SPRUCE_STAIRS,NORTH);
            p.put(u,8,3,OAK);
            p.ledge(u,8,4,DARK_OAK_SLAB);
            p.lamp(u,7,4,2,false);
            p.post(d*2,10,0,14,PITCH);
            p.post(d*2,10,1,13,OAK);
            p.put(d*2,12,1,f.edge);
            p.put(d*2,13,2,GOLD);
            p.put(d*2,14,1,LANTERN);
            p.post(d,10,0,15,f.lantern);
            p.post(d,11,1,14,f.glass);
            p.put(d,13,1,f.edge);
            p.put(d,15,1,BRASS);
            for(int i=0;i<4;i++){
                p.put(d*(1+(3-i)/2),11+i,3-i/2,f.roof);
                p.put(d*(1+(3-i)/2),10+i,3-i/2,f.edge);
            }
        }
        p.box(-r,9,0,r,9,3,PITCH);
        p.box(1-r,10,0,r-1,10,2,f.roof);
        p.across(-r,9,4,r,f.edge);
        for(int d:SIDES){
            p.stair(d*r,10,3,f.eaves,d>0?WEST:EAST);
            p.put(d*r,10,4,BRASS);
            p.put(d*r,11,4,LANTERN);
        }
        p.post(0,10,0,18,OAK);
        p.post(0,11,1,16,f.flag);
        p.post(0,12,2,15,f.silk);
        p.put(0,14,2,f.lantern);
        p.put(0,16,1,GOLD);
        p.put(0,17,1,f.lantern);
        p.put(0,18,0,BRASS);
        p.post(0,19,0,20,SPRUCE_FENCE);
        p.put(0,21,0,LANTERN);
        p.along(0,10,2,7,PITCH);
        p.put(0,9,5,OAK);
        p.corbel(0,8,5,DARK_OAK_STAIRS,NORTH);
        p.put(0,10,6,f.edge);
        p.put(0,10,7,GOLD);
        p.put(0,11,7,f.lantern);
    }
    private static void wheel(Stonework p,Port f){
        for(int d:SIDES){
            p.put(d*3,2,2,f.flag);
            p.put(d*3,7,2,f.flag);
            p.post(d*2,1,3,2,OAK);
            p.put(d*2,1,4,f.roof);
            p.put(d,1,3,BRASS);
            p.put(d,0,5,f.silk);
            p.put(d,0,6,f.flag);
            p.put(d*2,0,6,BRASS);
        }
        p.put(0,4,2,STRIPPED_DARK_OAK_LOG);
        p.put(0,1,3,f.lantern);
        p.put(0,1,4,DRUM);
        p.put(0,0,5,GOLD);
        p.put(0,0,6,f.lantern);
    }
    private static void weights(Stonework p,Port f){
        for(int i=-2;i<=2;i++){
            int bottom=2+(i+2)*(i+2)%3+(i==0?1:0);
            p.post(i,bottom+2,2,8,IRON_CHAIN);
            p.put(i,bottom+1,2,BRASS);
            p.put(i,bottom,2,i%2==0?f.roof:PITCH);
            p.stair(i,1,3,SPRUCE_STAIRS,NORTH);
            if(i%2==0)p.put(i,1,2,f.lantern);
        }
    }
    private static void knotHouse(Stonework p,Port f,int id){
        int rise=id==1?2:0;
        p.box(-3,1,0,3,6+rise,0,f.flag);
        p.box(-2,2,0,2,5,0,f.lantern);
        p.box(-2,2,1,2,5,1,f.glass);
        p.box(-3,1,1,3,1,2,OAK);
        p.across(-2,1,2,2,f.roof);
        for(int d:SIDES){
            p.post(3*d,1,1,7+rise,PITCH);
            p.post(3*d,1,3,5,OAK);
            p.put(3*d,1,3,LOW);
            p.put(3*d,4,3,BRASS);
            p.put(d*2,1,2,SPRUCE_PLANKS);
            p.put(d*2,2,2,LANTERN);
            p.put(d,1,3,f.flag);
            p.put(d,0,4,f.silk);
            p.corbel(d*3,4,4,DARK_OAK_STAIRS,NORTH);
            p.lamp(d*3,4,2,d>0?2:1,f.cold());
        }
        p.put(0,1,3,DRUM);
        p.put(0,0,4,GOLD);
        p.put(0,0,5,f.lantern);
        p.box(-3,5,2,3,5,4,PITCH);
        for(int i=-4;i<=4;i++){
            int h=6+switch(id){
                case 0->(4-abs(i))/2;
                case 1->(4-abs(i));
                default->abs(i)>2?1:0;
            };
            p.post(i,6,0,h,f.flag);
            p.along(i,h,0,4,f.roof);
            p.put(i,h,4,i%2==0?f.edge:f.roof);
            p.put(i,5,4,i%2==0?BONE_BLOCK:f.silk);
            if(abs(i)==4){
                p.put(i,h,4,BRASS);
                p.put(i,h+1,4,LANTERN);
            }
        }
        int top=switch(id){case 1->12;case 0->10;default->9;};
        p.post(0,top-2,1,top+2,OAK);
        p.put(0,top,2,GOLD);
        p.put(0,top+1,1,f.edge);
        p.put(0,top+3,1,LANTERN);
        for(int d:SIDES){
            p.put(d,top-1,1,f.roof);
            p.across(-2,top-2,1,2,PITCH);
            p.put(2*d,top-1,1,BRASS);
        }
    }
}
