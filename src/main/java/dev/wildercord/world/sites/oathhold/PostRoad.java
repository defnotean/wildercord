package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.ReturningGardens.Dye;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.RiverHand.*;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.core.Direction.*;
import static java.lang.Math.*;

/** A way through the long gaps between the ward blocks. Keep five
 * unobstructed columns between the people waiting for letters. */
public record PostRoad(int id,int road,int station,int u,Kind kind,GardenStreet colour) {
    public enum Kind { SAIL, FRUIT, PICK, KITE, PRESS, PERCH, YARD, WINGS }
    public static final int LINE=670;
    private static final String[] NAMES={"Flying Fish","Red Lead","Saffron Steps","Bellflower Walk",
        "Ironhook","The Singing Saws","Evening Star","Drum Kite"};
    private static final GardenStreet[] DYES={GardenStreet.POOL,GardenStreet.MINT,GardenStreet.APRICOT,
        GardenStreet.LILAC,GardenStreet.STONE,GardenStreet.CINDER,GardenStreet.ASTER,GardenStreet.KESTREL};
    private static final Kind[] ORDER={Kind.PERCH,Kind.PRESS,Kind.SAIL,Kind.YARD,Kind.WINGS,Kind.PRESS,
        Kind.PERCH,Kind.SAIL,Kind.PRESS,Kind.YARD,Kind.SAIL,Kind.WINGS,Kind.PERCH,Kind.YARD};
    public static final List<PostRoad> ALL=roll();
    public int turn(){return road/2;}
    public int sign(){return road%2==0?1:-1;}
    public String name(){return NAMES[road];}
    public int tint(){return colour.petal;}
    public int length(){return road<2?12:20;}
    public int x0(){return x(turn(),LINE,u);}
    public int z0(){return z(turn(),LINE,u);}
    public BlockPos local(int across,int y,int along){
        return new BlockPos(x(turn(),LINE+across,u+along),y,z(turn(),LINE+across,u+along));
    }
    public PostRoad next(){return ALL.get(station+1==length()?id-1:id+1);}
    public int wind(){return floorMod(station*3+road*7,13);}
    private static List<PostRoad> roll(){
        var list=new ArrayList<PostRoad>();
        for(int road=0;road<8;road++){
            int sign=road%2==0?1:-1;
            int count=road<2?12:20;
            for(int j=0;j<count;j++){
                int along=sign*(564-24*j);
                var k=ORDER[floorMod(j+road*3,ORDER.length)];
                if(k==Kind.SAIL)k=Kind.values()[road/2];
                if(j==0 || j==count-1)k=Kind.WINGS;
                list.add(new PostRoad(list.size(),road,j,along,k,DYES[road]));
            }
        }
        return List.copyOf(list);
    }

    private static class Plans {
        static final List<CivicPlan> ALL=PostRoad.ALL.stream().map(f->
            new CivicPlan(p->f.lay(p.facade(0,0,0,FACES[f.turn()])),true)).toList();
    }
    CivicPlan plan(){return Plans.ALL.get(id);}
    static void place(OathholdCanvas c){
        if(!c.intersects(-673,-673,673,673) || c.clipMinLx()>-667 && c.clipMaxLx()<667
            && c.clipMinLz()>-667 && c.clipMaxLz()<667)return;
        for(var f:ALL)if(c.intersects(f.x0()-12,f.z0()-12,f.x0()+12,f.z0()+12))
            f.plan().place(c,f.x0(),0,f.z0());
    }
    private void lay(Stonework p){
        Dye d=ReturningGardens.dye(colour);
        int seed=wind();
        for(int a=-3;a<=3;a++)for(int b=-12;b<12;b++){
            int side=abs(a),j=abs(b);
            int h=side+j;
            Block walk;
            if(side==3)walk=j%3==0?d.trim():d.wall();
            else if(side==2)walk=j%6==0?GOLD:j%6==1?d.trim():d.tile();
            else if(h<=2)walk=h==0?d.fruit():h==1?d.trim():d.wall();
            else if(j>8)walk=(h%2==1)?STONE_BRICKS:d.wall();
            else if((h+seed)%7==0)walk=d.tile();
            else walk=(side+j+seed)%3==0?MID:ASHLAR;
            p.put(a,0,b,walk);
        }
        // The letter boxes face the lane. Odd and even spans disagree
        // about how to keep a parcel dry and where to plant flowers.
        for(int s:SIDES){
            int x=s*3;
            int v=s*(seed%2==0?6:-6);
            bench(p,d,x,v,floorMod(seed+s,6));
            p.put(x,1,-v,d.plank());
            p.put(x,2,-v,(seed+s)%3==0?LANTERN:BARREL);
            if((seed+s)%3!=0)p.put(x,3,-v,POTTED_BLUE_ORCHID);
            if(kind==Kind.YARD || kind==Kind.PERCH)tree(p,d,x,-v+2);
            if(kind==Kind.YARD){
                p.put(x,1,0,d.wall());
                p.leaf(x,2,0,d.leaf());
                continue;
            }
            int h=kind==Kind.PRESS?6:kind==Kind.WINGS?10:8;
            p.post(x,1,0,h,d.wood());
            p.put(x,1,0,d.trim());
            p.put(x,2,0,d.tile());
            p.put(x,4,0,GOLD);
            p.put(x,h,0,d.trim());
            p.put(x,h+1,0,d.fruit());
            p.put(x,h+2,0,d.trim());
            if(kind==Kind.PRESS){
                p.post(x,3,v,h-1,d.wood());
                for(int i=min(0,v);i<=max(0,v);i++){
                    p.put(x,h,i,i%2==0?d.tile():d.wall());
                    p.put(x-s,h-1,i,i%2==0?d.silk():WOOL.white());
                }
                p.lamp(x-s,h-2,v,0,false);
            }
        }
        if(kind==Kind.PRESS || kind==Kind.YARD)return;
        int y=kind==Kind.WINGS?9:8;
        for(int i=-2;i<=2;i++){
            int h=y-abs(i)/2;
            p.put(i,h,0,d.trim());
            p.put(i,h-1,0,d.plank());
            if(i!=0)p.put(i,h+1,0,d.tile());
        }
        p.put(0,y-1,0,GOLD);
        if(kind==Kind.PERCH){
            p.lamp(0,6,0,0,false);
            for(int i:SIDES){
                p.post(2*i,8,2*i,9,d.trim());
                p.along(2*i,8,min(0,2*i),max(0,2*i),d.plank());
                p.lamp(2*i,7,2*i,2,false);
            }
            return;
        }
        emblem(p,d,y);
    }
    private static void bench(Stonework p,Dye d,int x,int v,int i){
        for(int j=-1;j<=1;j++)p.put(x,1,v+j,j==0?d.plank():d.trim());
        Block top=switch(i){
            case 0->CARTOGRAPHY_TABLE;
            case 1->LOOM;
            case 2->BOOKSHELF;
            case 3->SMITHING_TABLE;
            case 4->CHISELED_BOOKSHELF;
            default->BEEHIVE;
        };
        p.put(x,1,v,top);
        p.put(x,2,v+1,i%2==0?LANTERN:POTTED_CORNFLOWER);
        if(i%2==0)p.put(x,2,v-1,POTTED_FERN);
    }
    private static void tree(Stonework p,Dye d,int x,int z){
        p.post(x,1,z,5,d.wood());
        p.put(x,1,z,d.wall());
        for(int a=-1;a<=1;a++)for(int b=-2;b<=2;b++){
            int r=abs(a)+abs(b);
            if(x*a>0 || r==3)continue;
            p.leaf(x+a,5,z+b,r==1?d.shade():d.leaf());
            if(r<2)p.leaf(x+a,6,z+b,d.leaf());
            if(r<2 && a!=0)p.put(x+a,4,z+b,d.fruit());
        }
        p.leaf(x,7,z,d.shade());
    }
    private void emblem(Stonework p,Dye d,int y){
        int side=wind()%2==1?1:-1;
        p.put(0,y,0,d.fruit());
        if(kind==Kind.WINGS){
            for(int s:SIDES){
                p.rib(0,y+1,0,s*3,y+4,0,d.trim());
                p.rib(0,y,0,s*3,y+3,0,d.wall());
                p.rib(s,y,0,s*3,y+2,0,d.tile());
                p.rib(s*3,y+2,-1,s*3,y+4,-3,GOLD);
                p.rib(s*3,y+2,1,s*3,y+4,3,GOLD);
                p.post(2*s,5,0,6,d.silk());
                p.lamp(2*s,4,0,0,false);
                p.put(s,y+1,-1,d.glass());
                p.put(s,y+1,1,d.glass());
            }
            p.post(0,y+1,0,y+3,GOLD);
            p.put(0,y+2,-1,LIT);
            p.put(0,y+2,1,LIT);
            p.lamp(0,y-2,0,2,false);
        }else if(kind==Kind.SAIL){
            p.post(0,y,0,y+7,d.wood());
            p.across(-2,y+1,0,2,d.trim());
            for(int i=-2;i<=2;i++){
                int top=5-abs(i);
                p.post(i,y+2,-1,y+top,-i==side?d.tile():d.wall());
                p.post(i,y+2,1,y+top,i==side?d.silk():d.wall());
            }
            p.put(0,y+7,0,GOLD);
            p.put(side,y+6,0,d.silk());
            p.put(2*side,y+6,0,d.silk());
        }else if(kind==Kind.FRUIT){
            for(int s:SIDES){
                p.post(2*s,y+1,0,y+4,d.tile());
                p.post(s,y,0,y+4,d.silk());
                p.put(s,y+5,0,d.tile());
                p.put(s,y+2,s,d.fruit());
                p.put(s,6,0,d.silk());
                p.put(s,5,0,LIT);
            }
            p.post(0,y,0,y+5,d.tile());
            p.post(0,y+6,0,y+7,d.wood());
            p.leaf(side,y+7,0,d.leaf());
            p.leaf(side*2,y+8,0,d.shade());
        }else if(kind==Kind.PICK){
            for(int s:SIDES){
                p.rib(s*2,y+1,s,-s*2,y+6,s,d.wood());
                p.box(-s*2-1,y+6,s,-s*2+1,y+7,s,d.trim());
                p.put(-s*3,y+6,s,IRON_BLOCK);
                p.put(-s,y+7,s,COPPER);
                p.put(0,y+3,s,GOLD);
                p.lamp(s,y-2,0,2,true);
            }
        }else if(kind==Kind.KITE){
            for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
                int r=abs(i)+abs(j);
                if(r>2)continue;
                p.put(i,y+3+j,0,r==2?GOLD:r==1?d.glass():LIT);
            }
            p.post(side,y+4,0,y+6,d.silk());
            p.put(2*side,y+6,0,LIT);
            p.post(-side,6,0,7,d.trim());
            p.put(-side,5,0,d.fruit());
        }
    }
}
