package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The four reaches of the outer canal. The west and north are the same
 * width as the east and south. Whole footprints are tested for clipping,
 * including hulls whose mooring is in another chunk. */
final class Lockside {
    private Lockside(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG, WOOD=STRIPPED_SPRUCE_LOG;
    private static final java.util.Map<Street,CivicPlan> PLANS=new java.util.concurrent.ConcurrentHashMap<>();
    private static final Roof[] ROOFS=Roof.values();
    private record Street(int side,int trim,int bank,boolean crossing){
        CivicPlan plan(){
            return PLANS.computeIfAbsent(this,s->new CivicPlan(b->{
                var p=b.facade(0,0,0,FACES[s.side]);
                for(int t:SIDES)Lockside.bank(p.facade(0,0,0,t>0?SOUTH:NORTH),s.trim);
                if(s.crossing)bridge(p,s.trim);
                else ferry(p.facade(0,0,0,s.bank>0?SOUTH:NORTH),s.trim);
            }));
        }
    }

    static CivicPlan plan(RingReach b){
        return new Street(b.side(),b.trim(),b.deck(),b.span()).plan();
    }

    static House home(RingReach b,int u,int v){
        int roll=OathholdOrigin.hash(b.x(12*u,27*v),43,b.z(12*u,27*v));
        var area=b.east()?(b.north()?Theme.SCHOLARS_NE:Theme.MARITIME_SE)
            :b.north()?Theme.IRONWORKS_NW:Theme.MERCHANTS_SW;
        var front=FACES[b.side()];
        return new House(7,6,2+roll%3,area,ROOFS[(roll/5)%4],v>0?front.getOpposite():front);
    }

    static void place(OathholdCanvas c){
        if(!c.intersects(-672,-672,672,672) || c.clipMinLx()>-588 && c.clipMaxLx()<588
            && c.clipMinLz()>-588 && c.clipMaxLz()<588)return;
        for(var b:RingReach.ALL){
            int x=b.x(0,0),z=b.z(0,0);
            int w=b.side()%2==0?24:40,d=64-w;
            if(!c.intersects(x-w,z-d,x+w,z+d))continue;
            plan(b).place(c,x,0,z);
            for(int s:SIDES)for(int t:SIDES){
                var role=b.seller(s,t);
                OathholdBuildings.place(c,b.x(12*s,27*t),0,b.z(12*s,27*t),
                    home(b,s,t),Trade.forOffice(role),b.roll()+13*s+23*t);
            }
        }
        CanalTurn.place(c);
    }

    private static void bank(Stonework a,int trim){
        // Straight rails on the eight-block lip. The bridge and slipway
        // override these details only where a pedestrian can cross.
        for(int x=-24;x<=23;x++){
            a.put(x,1,8,LOW);
            a.put(x,2,8,Math.floorMod(x,6)==0?ASHLAR:IRON_BARS);
            if(Math.floorMod(x,6)==0)a.put(x,3,8,Math.abs(x)==18?LANTERN:CHISELED_TUFF);
            for(int z=9;z<=39;z++){
                Block tile=z==9 || z==16 || z==37?PALE:
                    z==10 || z==17 || z==38?MID:z==13&&x%4==0?BRASS:
                    z<16?MUD_BRICKS:z==18 || Math.abs(x)==4?LOW:ASHLAR;
                a.put(x,0,z,tile);
            }
        }
        for(int s:SIDES){
            a.post(18*s,4,8,8,OAK);
            a.put(18*s,6,8,GOLD);
            a.put(18*s,9,8,SEA_LANTERN);
            a.put(18*s,10,8,MINT);
            a.rib(18*s,6,8,18*s,8,11,WOOD);
            a.along(18*s,8,8,12,WOOD);
            a.lamp(18*s,7,12,3,false);
            a.post(16*s,1,17,2,BARREL);
            a.put(16*s,3,17,LANTERN);
            a.put(15*s,1,17,trim==0?CRAFTING_TABLE:trim==1?LOOM:SMITHING_TABLE);
            a.put(14*s,1,17,SPRUCE_PLANKS);
            a.put(14*s,2,17,trim==0?POTTED_POPPY:trim==1?WOOL.red():GRINDSTONE);
            for(int i=-1;i<=1;i++)a.stair(s*3,1,26+i,SPRUCE_STAIRS,s>0?EAST:WEST);
            a.put(3*s,1,23,OAK);
            a.put(3*s,2,23,LANTERN);
            for(int t:SIDES){
                int x=12*s+6*t;
                a.post(x,1,36,2,LOW);
                a.put(x,3,36,t==s?LANTERN:POTTED_FERN);
            }
        }
    }

    private static void bridge(Stonework p,int trim){
        Block rim=trim==0?TEAL:trim==1?COPPER_ROSE:BRICKS;
        // Alternating landings and single steps. Four blocks headroom
        // over water under the nine-block-wide level centre span.
        for(int z=-14;z<=14;z++){
            int h=Math.min(5,(16-Math.abs(z))/2);
            boolean step=Math.abs(z)>=6 && z%2==0;
            p.box(-4,0,z,4,8,z,AIR);
            p.across(-4,h-1,z,4,LOW);
            for(int x=-4;x<=4;x++){
                if(step)p.stair(x,h,z,STONE_BRICK_STAIRS,z<0?SOUTH:NORTH);
                else p.put(x,h,z,Math.abs(x)==3?LOW:PALE);
            }
            for(int s:SIDES){
                p.put(4*s,h,z,LOW);
                p.put(4*s,h+1,z,rim);
                if(z%3==0){
                    p.put(4*s,h+2,z,CHISELED_STONE_BRICKS);
                    if(z%6==0)p.put(4*s,h+3,z,LANTERN);
                }else p.put(4*s,h+2,z,IRON_BARS);
                if(Math.abs(z)>5)p.post(4*s,0,z,h-1,MID);
            }
        }
        for(int s:SIDES){
            var a=p.facade(0,0,4*s,s<0?NORTH:SOUTH);
            a.post(-4,7,0,16,OAK);
            a.post(4,7,0,16,OAK);
            for(int t:SIDES){
                a.put(4*t,9,0,BRASS);
                a.rib(4*t,12,0,t,15,0,WOOD);
                a.post(t*5,-5,0,17,ASHLAR);
                a.put(t*5,7,0,LIT);
                a.put(t*5,15,0,GOLD);
                a.put(t*5,18,0,CHISELED_STONE_BRICKS);
            }
            a.across(-5,15,0,5,WOOD);
            a.lamp(-2,14,0,4,false);
            a.lamp(2,14,0,4,false);
            for(int x=-4;x<=4;x++)a.post(x,16,0,20-Math.abs(x),RUBY);
            a.put(0,18,0,LIT);
            a.put(0,18,1,GOLD);
            a.put(0,17,1,BRASS);
            a.across(-1,19,1,1,BRASS);
        }
        if(trim==0){
            pitch(p,0,16,5,-5,6,6,TEAL,MINT);
            mast(p,0,22,0,8,true);
        }else if(trim==1){
            for(int x=-5;x<=5;x++){
                int h=17+(int)Math.round(4*Math.sqrt(1-x*x/25.0));
                p.along(x,h,-5,5,COPPER_ROSE);
                for(int z:new int[]{-5,0,5})p.put(x,h+1,z,GOLD);
            }
            for(int s:SIDES)for(int t:SIDES)mast(p,5*s,19,4*t,4,false);
        }else{
            for(int t:SIDES){
                p.along(t*5,17,-5,5,BRICKS);
                p.along(t*4,17,-5,5,WOOD);
            }
            for(int k=0;k<7;k++)base(p,0,18+k,0,6-k,6-k,k<6?1:0,k%3==0?COPPER_ROSE:BRICKS);
            mast(p,0,24,0,7,false);
        }
        panier(p,0,20,0,9);
    }

    private static void ferry(Stonework p,int trim){
        Block cloth=trim==0?WOOL.yellow():trim==1?WOOL.red():WOOL.blue();
        // The centre of the channel stays clear. Berth at z=3..7.
        for(int u=-14;u<=14;u++){
            int r=Math.min(2,14-Math.abs(u));
            p.along(u,-2,5-r,5+r,SPRUCE_PLANKS);
            p.along(u,-1,5-r,5+r,OAK);
            p.along(u,0,5-r,5+r,BIRCH_PLANKS);
            if(r==2)p.put(u,1,3,SPRUCE_FENCE);
            else p.along(u,1,5-r,5+r,DARK_OAK_PLANKS);
            if(Math.abs(u)>2)p.put(u,1,5+r,WOOD);
        }
        for(int s:SIDES){
            p.post(12*s,1,5,4,WOOD);
            p.put(12*s,5,5,LANTERN);
            p.put(12*s,3,5,GOLD);
            p.post(12*s,1,8,3,OAK);
            p.put(12*s,4,8,MINT);
            p.lamp(9*s,5,5,2,false);
            for(int t:SIDES){
                p.post(7*s,1,5+t,6,WOOD);
                p.put(7*s,4,5+t,BRASS);
            }
            p.across(7*s-3,6,5,7*s+3,WOOD);
            p.across(7*s-3,1,4,7*s+3,BARREL);
            if(trim==0){
                p.across(7*s-2,2,4,7*s+2,HAY_BLOCK);
                p.put(8*s,3,4,HAY_BLOCK);
                p.put(6*s,3,4,PUMPKIN);
            }else if(trim==1){
                p.across(7*s-2,2,4,7*s+2,BOOKSHELF);
                p.put(6*s,3,4,LECTERN);
                p.put(8*s,3,4,LANTERN);
            }else{
                p.across(7*s-2,2,4,7*s+2,PACKED_ICE);
                p.put(8*s,3,4,cargo(DEAD_BRAIN_CORAL));
                p.put(6*s,3,4,cargo(SEA_PICKLE));
            }
            for(int x=-3;x<=3;x++)for(int z=-2;z<=2;z++){
                int h=7-Math.abs(z);
                p.put(7*s+x,h,z+5,x%3==0?WOOL.white():cloth);
                if(Math.abs(z)==2 && x%2==0)p.put(7*s+x,h-1,z+5,cloth);
            }
        }
        // The opposite walk has a small hand crane. The load hangs
        // above the edge of the quay, clear of the two towpaths.
        p.box(-13,1,-9,-11,2,-9,OAK);
        p.post(-12,3,-9,11,WOOD);
        p.put(-12,4,-9,COPPER);
        p.put(-12,10,-9,GOLD);
        p.along(-12,11,-13,-4,OAK);
        p.rib(-12,6,-9,-12,10,-5,WOOD);
        p.post(-12,5,-4,10,IRON_CHAIN);
        p.box(-13,3,-5,-11,4,-3,trim==0?HAY_BLOCK:trim==1?SPRUCE_PLANKS:PACKED_ICE);
        p.across(-14,4,-4,-10,WOOD);
        p.along(-12,4,-6,-3,OAK);
        p.put(-12,12,-9,LANTERN);
        p.put(-12,10,-12,IRON_BLOCK);
        p.put(-12,9,-12,IRON_BLOCK);
        for(int x=7;x<=12;x++){
            p.put(x,1,-9,x<9?BARREL:WOOD);
            if(x%2==0)p.put(x,2,-9,trim==0?MELON:trim==1?BOOKSHELF:WET_SPONGE);
            p.put(x,3,-7,x>=10?GOLD:MINT);
            p.put(x,2,-7,SPRUCE_PLANKS);
        }
        p.post(7,-5,-7,4,OAK);
        p.post(12,-5,-7,4,OAK);
        p.put(7,5,-7,LANTERN);
        p.put(12,5,-7,LANTERN);
        p.post(0,1,3,15,OAK);
        p.put(0,16,3,LANTERN);
        p.across(-5,12,3,5,WOOD);
        for(int x=-4;x<=4;x++)for(int y=8;y<=11;y++){
            int z=y==8||y==11?3:4;
            p.put(x,y,z,x==0 || y==10?cloth:WOOL.white());
        }
        p.rib(-12,4,5,0,14,3,SPRUCE_FENCE);
        p.rib(12,4,5,0,14,3,SPRUCE_FENCE);
        p.box(-2,1,8,2,4,8,AIR);
        p.across(-2,0,8,2,WOOD);
        for(int s:SIDES){
            p.put(3*s,2,8,OAK);
            p.put(3*s,3,8,LANTERN);
        }
    }
}
