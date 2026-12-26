package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.EnumMap;

/** One course of sixteen blocks, repeated around the two walls.
 * Each relief includes its corbels and lantern supports in one drawing.
 * Use a plain joining course behind every tower and water arch. */
final class Curtain {
    private Curtain(){}
    private static final EnumMap<GateRoad,CivicPlan[]> STRIPS=compile();

    private static EnumMap<GateRoad,CivicPlan[]> compile(){
        var map=new EnumMap<GateRoad,CivicPlan[]>(GateRoad.class);
        for(var s:GateRoad.values()){
            var strips=new CivicPlan[4];
            for(int i=0;i<strips.length;i++){
                boolean outer=i>=2,relief=i%2!=0;
                strips[i]=new CivicPlan(w->bay(w.facade(0,0,0,s.face),outer,relief,s),true);
            }
            map.put(s,strips);
        }
        return map;
    }

    static CivicPlan plan(GateRoad r,boolean outer,boolean relief){
        return STRIPS.get(r)[(outer?2:0)+(relief?1:0)];
    }

    static void place(OathholdCanvas c,boolean outer){
        int r=outer?GateRoad.OUTER:GateRoad.INNER;
        for(var s:GateRoad.values()){
            boolean alongX=s.face.getStepZ()!=0;
            int a=alongX?c.clipMinLx():c.clipMinLz(),b=alongX?c.clipMaxLx():c.clipMaxLz();
            int f=alongX?c.clipMinLz():c.clipMinLx(),g=alongX?c.clipMaxLz():c.clipMaxLx();
            int side=s.face.getStepX()+s.face.getStepZ();
            if(f>side*r+9 || g<side*r-9)continue;
            int first=Math.max(-r,Math.floorDiv(s.x(1,0)+s.z(1,0)>0?a:-b,16)*16);
            int last=Math.min(r-1,s.x(1,0)+s.z(1,0)>0?b:-a);
            for(int edge=first;edge<=last;edge+=16){
                int u=edge+8,t=Math.abs(u);
                if(t==8)continue;
                int interval=outer?240:112;
                boolean trim=t>24 && t%interval!=8 && t%interval!=interval-8;
                if(outer && s==GateRoad.EAST && Math.abs(t-120)<=16)trim=false;
                plan(s,outer,trim).place(c,s.x(u,r),0,s.z(u,r));
            }
        }
    }

    private static void bay(Stonework p,boolean outer,boolean trim,GateRoad side){
        int w=outer?4:3,h=outer?20:17;
        Block stone=outer?ASHLAR:BOND;
        p.box(-8,-6,-w,7,5,w,DARK);
        p.box(-8,0,-w,7,2,w,NIGHT);
        p.box(-8,6,-w,7,h-1,w,stone);
        p.box(-8,h,-w,7,h,w,MID);
        for(int x=-8;x<=7;x++){
            p.put(x,h,0,x%4==0?CHISELED_STONE_BRICKS:SMOOTH_STONE);
            p.put(x,h,-w,PALE);
            p.put(x,h,w,PALE);
            p.put(x,h+1,-w,STONE_BRICKS);
            p.put(x,h+1,w,stone);
            if(Math.floorMod(x,4)<2){
                p.put(x,h+2,w,BOND);
                p.put(x,h+3,w,outer?MINT:SKY);
            }
        }
        if(!trim)return;
        var a=p.facade(0,0,w,SOUTH);
        var b=p.facade(0,0,-w,NORTH);
        for(int x=-8;x<=7;x++){
            if((x&1)==0)a.corbel(x,h-2,1,STONE_BRICK_STAIRS,NORTH);
            a.put(x,h-1,1,PALE);
            a.put(x,h,1,outer?MINT:BLUE);
            a.put(x,5,1,LOW);
            if(outer){
                a.put(x,6,1,MID);
                a.put(x,7,1,PALE);
            }
        }
        for(int t:SIDES){
            int x=t*7;
            a.post(x,-5,1,h+1,WHITE);
            a.box(x-1,-5,1,Math.min(7,x+1),4,2,NIGHT);
            a.box(x-1,5,1,Math.min(7,x+1),7,2,LOW);
            a.post(x,6,2,10,PALE);
            a.stair(x,11,2,POLISHED_DIORITE_STAIRS,NORTH);
            a.post(x,-5,3,4,DARK);
            a.stair(x,5,3,DEEPSLATE_TILE_STAIRS,NORTH);
            a.put(x,h-3,1,CHISELED_QUARTZ_BLOCK);
            a.corbel(x,h-4,2,QUARTZ_STAIRS,NORTH);
            a.lamp(x,h-5,2,3,false);
            a.put(x,h+1,1,CHISELED_STONE_BRICKS);
            a.put(x,h+2,1,IRON_BARS);
            a.put(x,h+3,1,LANTERN);
            a.post(5*t,7,0,h-3,MID);
            a.post(5*t,8,0,11,STAINED_GLASS.black());
            a.post(5*t,8,1,11,IRON_BARS);
            b.post(6*t,1,1,h-3,outer?MID:QUARTZ_PILLAR);
            b.put(t*6,h-4,1,BRASS);
            b.corbel(t*6,h-6,2,outer?STONE_BRICK_STAIRS:QUARTZ_STAIRS,NORTH);
            b.lamp(t*6,h-7,2,2,false);
        }
        int icon=outer?15:13;
        Block cloth=switch(side){
            case SOUTH -> BLUE;
            case WEST -> DYED_TERRACOTTA.red();
            case NORTH -> DARK_PRISMARINE;
            case EAST -> INDIGO;
        };
        for(int x=-3;x<=3;x++){
            int m=Math.abs(x);
            int top=icon-m/2;
            int low=icon-8+m;
            a.post(x,low,1,top,m==3?BRASS:cloth);
            a.put(x,low,1,GOLD);
            a.put(x,top,1,GOLD);
            a.post(x,top+1,1,h-2,x%2==0?BOND:LOW);
        }
        // Radiant sun, sword between the lists, abbey bell and anchor.
        Block[] metals={GOLD,LIT,BOND};
        switch(side){
            case SOUTH -> {
                a.post(0,icon-6,2,icon-1,GOLD);
                a.across(-2,icon-3,2,2,GOLD);
                a.put(0,icon-3,2,LIT);
            }
            case WEST -> a.panel(-2,icon-1,2,metals,
                "  2  ","0 2 0","0 2 0","00200","  1  ","  0  ");
            case NORTH -> a.panel(-2,icon-1,2,metals,
                "  0  "," 000 "," 010 "," 000 ","00000","  2  ");
            case EAST -> a.panel(-2,icon-1,2,metals,
                "  1  "," 000 ","  0  ","0 0 0","00000","  0  ");
        }
        if(!outer){
            b.across(-7,6,1,7,PALE);
            b.across(-7,h-2,1,7,PALE);
            mould(b,0,1,1,5,8,5,BOND);
            b.post(0,3,1,9,AZURE);
            b.put(0,7,1,LIT);
        }
    }
}
