package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.List;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The hill is sixteen blocks of dressed stone. Long vaulted houses open
 * onto its side courts. The circuses have four corresponding team houses
 * below the paving, with two separate approaches for the crowds. All of
 * them sit outside the ring. No entrance is on a spawning mark. */
final class LamplightRooms {
    private LamplightRooms(){}
    enum House {
        RUSSET(MANGROVE_PLANKS,CHERRY_PLANKS,DYED_TERRACOTTA.red(),RUBY,DyeColor.RED),
        PEAR(STRIPPED_OAK_WOOD,BIRCH_PLANKS,MINT,STAINED_GLASS.lime(),DyeColor.LIME),
        COBALT(DARK_OAK_PLANKS,SPRUCE_PLANKS,INDIGO,WATERGLASS,DyeColor.BLUE),
        HONEYCOMB(STRIPPED_SPRUCE_WOOD,OAK_PLANKS,BRASS,FIREGLASS,DyeColor.YELLOW),
        HEATHER(STRIPPED_DARK_OAK_WOOD,CHERRY_PLANKS,DYED_TERRACOTTA.purple(),STAINED_GLASS.magenta(),DyeColor.PURPLE);
        final Block beam,board,sill,pane;
        final DyeColor dye;
        House(Block beam,Block board,Block sill,Block pane,DyeColor dye){
            this.beam=beam;this.board=board;this.sill=sill;this.pane=pane;this.dye=dye;
        }
    }
    record Hall(int x,int z,Direction front,House house){
        boolean low(){return x<-500;}
        int floor(){return low()?-8:8;}
    }
    static final List<Hall> HOMES=List.of(
        new Hall(-152,-127,WEST,House.RUSSET),
        new Hall(-123,-129,EAST,House.PEAR),
        new Hall(-76,-163,NORTH,House.COBALT),
        new Hall(-74,-98,SOUTH,House.HONEYCOMB),
        new Hall(-26,-118,WEST,House.HEATHER),
        new Hall(31,-114,EAST,House.RUSSET),
        new Hall(94,-159,WEST,House.PEAR),
        new Hall(148,-192,NORTH,House.COBALT),
        new Hall(105,-81,SOUTH,House.HONEYCOMB),
        new Hall(159,-90,WEST,House.HEATHER),
        new Hall(-612,-48,NORTH,House.RUSSET),
        new Hall(-660,0,WEST,House.PEAR),
        new Hall(-612,48,SOUTH,House.COBALT),
        new Hall(-564,0,EAST,House.HONEYCOMB));
    private static final class Hill {
        static final CivicPlan PLAN=new CivicPlan(p->HOMES.stream().filter(h->!h.low()).forEach(h->gallery(p,h)),true);
    }
    private static final class Bowl {
        static final CivicPlan PLAN=new CivicPlan(p->HOMES.stream().filter(Hall::low).forEach(h->gallery(p,h)),true);
    }
    static void place(OathholdCanvas c){
        if(c.intersects(-178,-210,181,-48))Hill.PLAN.place(c);
        if(c.intersects(-676,-64,-548,64))Bowl.PLAN.place(c);
    }
    static void bed(Stonework p,int x,int y,int z,DyeColor colour,Direction toward){
        var b=Blocks.BED.pick(colour).defaultBlockState().setValue(BedBlock.FACING,toward);
        p.put(x,y,z,b.setValue(BedBlock.PART,BedPart.FOOT));
        p.put(x+toward.getStepX(),y,z+toward.getStepZ(),b.setValue(BedBlock.PART,BedPart.HEAD));
    }
    static void door(Stonework p,int x,int y,int z,Direction facing){
        var b=SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,facing);
        p.put(x,y,z,b.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));
        p.put(x,y+1,z,b.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
    }
    static void gallery(Stonework site,Hall h){
        Stonework p=site.facade(h.x,h.floor(),h.z,h.front);
        var wood=h.house;
        p.box(-35,-1,-12,35,-1,12,LOW);
        p.box(-35,0,-12,35,0,12,wood.board);
        p.box(-34,1,-11,34,5,11,AIR);
        p.box(-35,6,-12,35,6,12,LOW);
        for(int y=1;y<=5;y++)p.frame(-35,y,-12,35,12,y==1?wood.beam:y==5?MID:BOND);
        for(int x=-34;x<=34;x++){
            for(int z=-2;z<=2;z++){
                boolean star=abs(x)%10==abs(z);
                p.put(x,0,z,star?(z==0?GOLD:PALE):abs(z)==1?wood.sill:abs(z)==2?LOW:BOND);
                p.put(x,5,z,abs(z)==2?wood.beam:abs(x)%10==0?wood.sill:wood.board);
            }
            if(x%5==0)p.lamp(x,4,0,1,false);
        }
        for(int x=-35;x<=35;x+=10){
            for(int s:SIDES){
                p.box(x,1,min(3*s,12*s),x,5,max(3*s,12*s),wood.beam);
                p.post(x,1,s*2,4,LOW);
                p.put(x,3,s*2,BRASS);
                p.put(x,4,s*2,CHISELED_STONE_BRICKS);
                p.corbel(x,4,s,s<0?QUARTZ_STAIRS:SMOOTH_QUARTZ_STAIRS,s<0?NORTH:SOUTH);
            }
        }
        for(int n=-3;n<=3;n++)for(int side:SIDES){
            int x=10*n;
            var room=p.facade(x,0,0,side>0?SOUTH:NORTH);
            int id=floorMod(h.x*997+h.z+side*7+n*23,101);
            boolean entry=side>0 && (h.low()?abs(n)==2:n==0);
            if(!entry)chamber(room,wood,id);
            else stairwell(room,wood,h.low()?n:0);
        }
        for(int s:SIDES){
            p.post(34*s,1,-1,3,BOOKSHELF);
            p.post(34*s,1,1,3,BOOKSHELF);
            p.put(34*s,1,0,LECTERN);
            p.put(35*s,2,0,LIT);
            p.put(34*s,2,0,wood.pane);
        }
    }
    /** Four full beds, separators at the pillows, a reading table and
     * either a washstand, a work bench or a little kitchen by the door. */
    private static void chamber(Stonework p,House w,int id){
        p.box(-4,1,3,4,5,3,PALE);
        for(int s:SIDES){
            p.post(4*s,1,3,4,w.beam);
            p.across(s<0?-3:1,1,3,s<0?-1:3,w.beam);
            p.post(2*s,2,3,3,w.pane);
            p.post(s*4,1,5,3,id%2==0?BOOKSHELF:w.beam);
            p.put(3*s,1,4,s<0?CRAFTING_TABLE:id%2==0?CAULDRON:FURNACE);
            p.put(4*s,1,4,id%5==1?BARREL:SMOKER);
            p.put(s*4,1,7,w.beam);
            p.put(s*4,2,7,s<0?POTTED_FERN:LANTERN);
        }
        p.across(-4,4,3,4,w.beam);
        p.put(0,3,3,w.sill);
        door(p,0,1,3,NORTH);
        p.box(-3,0,5,3,0,8,SPRUCE_PLANKS);
        for(int x=-2;x<=2;x++)for(int z=6;z<=7;z++)p.put(x,0,z,abs(x)==1?w.sill:x==0?BONE_BLOCK:BRASS);
        for(int x=-4;x<=4;x++){
            p.along(x,5,4,11,abs(x)==3?w.beam:w.board);
            if(x%2!=0){
                bed(p,x,1,10,((id+x)&3)==0?DyeColor.WHITE:w.dye,SOUTH);
                p.put(x,2,12,w.sill);
                p.put(x,3,12,x==1 || x==-1?LIT:w.pane);
            }else{
                p.put(x,1,11,x==0?BOOKSHELF:w.beam);
                if(x!=0)p.put(x,2,11,abs(x)==2?LANTERN:BOOKSHELF);
                p.put(x,4,11,w.beam);
            }
        }
        p.lamp(0,4,7,1,id%5==4);
        if((id&3)==1){
            p.put(-3,1,6,FLETCHING_TABLE);
            p.stair(-3,1,7,SPRUCE_STAIRS,SOUTH);
        }else{
            p.ledge(-3,1,6,DARK_OAK_SLAB);
            p.put(-3,2,6,id%2==0?POTTED_CORNFLOWER:POTTED_POPPY);
            p.stair(-3,1,7,CHERRY_STAIRS,SOUTH);
        }
    }

    /** A pair of shaded benches flank the lightwell. The sill is only
     * five wide at street level. Keep all four blocks past the rise open. */
    private static void stairwell(Stonework p,House w,int shift){
        for(int s:SIDES){
            p.box(4*s,1,4,4*s,4,11,w.beam);
            for(int z=5;z<=9;z++)p.stair(3*s,1,z,SPRUCE_STAIRS,s>0?EAST:WEST);
            p.put(3*s,1,10,BOOKSHELF);
            p.put(3*s,2,10,LANTERN);
        }
        // Offset the two team stairs so the ramps miss the gateposts.
        int x=Integer.signum(shift);
        for(int s:SIDES){
            p.box(x+2*s,1,3,x+2*s,8,10,LOW);
            for(int z=4;z<=10;z++)p.put(x+2*s,9,z,z==4 || z==10?CHISELED_STONE_BRICKS:w.sill);
            p.post(x+2*s,1,11,5,LOW);
            for(int z:new int[]{4,10}){
                p.post(x+2*s,10,z,11,w.beam);
                p.put(x+2*s,12,z,BRASS);
            }
            p.along(x+2*s,13,4,10,DARK);
            p.put(x+2*s,10,7,LANTERN);
        }
        for(int t=0;t<8;t++){
            int z=3+t;
            if(t>0)p.box(x-1,1,z,x+1,t,z,LOW);
            p.box(x-1,t+1,z,x+1,t<1?5:12,z,AIR);
            for(int dx=-1;dx<=1;dx++)p.stair(x+dx,t+1,z,dx==0?SMOOTH_QUARTZ_STAIRS:POLISHED_ANDESITE_STAIRS,SOUTH);
        }
        p.box(x-1,1,11,x+1,6,11,LOW);
        p.across(x-2,9,3,x+2,w.sill);
        for(int z=4;z<=10;z++){
            p.across(x-1,13,z,x+1,z%3==0?w.pane:w.beam);
            for(int s:SIDES)p.ledge(x+s,14,z,DARK_PRISMARINE_SLAB);
            p.put(x,14,z,z==4 || z==10?BRASS:MINT);
        }
        for(int z:new int[]{4,10})p.lamp(x,12,z,1,false);
    }
}
