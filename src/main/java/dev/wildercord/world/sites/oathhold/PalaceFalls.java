package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;
import net.minecraft.world.level.block.LiquidBlock;

/** Water flows over a dry reading room and into three progressively
 * wider pools. Every outlet has its own lip above a clear drop. */
final class PalaceFalls {
    private PalaceFalls(){}
    private static final CivicPlan EASTERN=new CivicPlan(p->draw(p,WaterStair.LIMESTONE),true);
    private static final CivicPlan WESTERN=new CivicPlan(p->draw(p,WaterStair.BASALT),true);

    static CivicPlan plan(WaterStair q){return q==WaterStair.LIMESTONE?EASTERN:WESTERN;}

    static void place(OathholdCanvas c){
        if(!c.intersects(-217,-219,217,-45))return;
        for(var q:WaterStair.values()){
            if(!c.intersects(Math.min(q.x(0),q.x(33)),-219,Math.max(q.x(0),q.x(33)),-45))continue;
            plan(q).place(c,q.x(0),0,-128);
            if(q==WaterStair.LIMESTONE){
                c.lecternBook(q.x(5),1,q.z(-4),q.face,"The Wrong Dawn","Tev",List.of(
                    "Here is what I should have told them. At midnight I saw the tower wink twice. Then the shutters outside our library opened in order all the way around the star.",
                    "On the blue pages you can see the true order if you hold them up to a light. None of the six hours is missing. I am so ashamed.",
                    "Start at the north glass in the star garden. When you have seen it, copy the hours. Use an empty hand on the blue stone next to this book."));
                c.lecternBook(q.x(10),1,q.z(51),q.face,"The Glove Stall","Pyre",List.of(
                    "The man who asked me to embroider a little key took his gloves away unfinished when the bell rang. I had to go running down to the docks to get my needle back.",
                    "Before the high stair. Under the gold and white awning. I keep the left glove here in case he ever comes back."));
            }else{
                c.lecternBook(q.x(5),1,q.z(-4),q.face,"No Second Toll","Ivo",List.of(
                    "My job is to count the little knocks in the pipes. Water moving out of the cistern knocks once. Water moving back up knocks twice.",
                    "When the lower locks failed the stone under my feet rang like a hammer. A girl came running from the tower to see if I had heard the second toll.",
                    "If you came by the other stair, show the red stone beside this book what you copied. I will tell you why we left her to answer alone."));
                c.lecternBook(q.x(10),1,q.z(51),q.face,"The People Upstairs","A filer",List.of(
                    "I have yet to hear a knight swear at his sword. They are very cross with the tools that sharpen them.",
                    "I have made a place by the forge for the woman with the cracked lance. She had to sell the head to pay for a new front door."));
            }
        }
    }

    private static void draw(Stonework world,WaterStair q){
        var p=world.facade(0,0,0,q.face);
        boolean east=q==WaterStair.LIMESTONE;
        for(int u=-83;u<=83;u++){
            for(int v=4;v<=27;v++){
                int k=OathholdOrigin.hash(u,v,q.side);
                Block b=k<48?PALE:k<92?SMOOTH_STONE:BOND;
                if(v>=23)b=v==23 || v==27?LOW:v==25 && u%7==0?LIT:
                    u%5==0?BRICKS:k<22?PACKED_MUD:POLISHED_GRANITE;
                p.put(u,0,v,b);
            }
        }
        for(int s:SIDES){
            flight(p,s*70,east);
            FlowerStalls.row(p,s,east);
        }
        cliff(p,east);
        stillroom(p,east);
        troughs(p,east);
        crest(p,east);
        FlowerStalls.shade(p,east);
        BellArcade.under(p,q);
        BellCourt.yards(world,q.side);
    }

    private static void flight(Stonework p,int mid,boolean east){
        int y=0;
        for(int v=23;v>=0;v--){
            boolean tread=v>=16 || v<=12 && v>=5;
            if(tread)y++;
            p.box(mid-6,0,v,mid+6,y,v,LOW);
            p.box(mid-6,y+1,v,mid+6,24,v,AIR);
            for(int i=-5;i<=5;i++){
                int n=Math.abs(i);
                Block step=n==5?DEEPSLATE_TILE_STAIRS:n==4?CUT_COPPER_STAIRS.waxed().unaffected():
                    n<=2?QUARTZ_STAIRS:POLISHED_DIORITE_STAIRS;
                if(tread)p.stair(mid+i,y,v,step,NORTH);
                else p.put(mid+i,y,v,n==5?LOW:n==4?GOLD:n==0 && v%3==0?LIT:BOND);
            }
            for(int s:SIDES){
                int x=mid+6*s;
                p.put(x,y+1,v,PALE);
                if(v==23 || v==14 || v==5){
                    p.put(x,y+2,v,east?TEAL:NIGHT);
                    p.put(x,y+3,v,GOLD);
                    p.put(x,y+4,v,LANTERN);
                }else if(v>=5)p.stair(x,y+2,v,QUARTZ_STAIRS,NORTH);
            }
        }
        for(int s:SIDES){
            shaft(p,mid+s*7,17,3,8,false);
            p.along(mid+s*6,25,1,5,GOLD);
            p.put(mid+s*6,26,3,LIT);
            p.put(mid+s*6,27,3,END_ROD);
        }
        for(int v=2;v<=4;v++)mould(p,mid,17,v,6,6,5,v==3?GOLD:WHITE);
        p.put(mid,29,3,east?TEAL:NIGHT);
        p.put(mid,30,3,GOLD);
        p.put(mid,31,3,END_ROD);
        p.lamp(mid,27,3,3,false);
        for(int i=0;i<4;i++)p.across(mid-6,0,24+i,mid+6,i==0?BRASS:i==3?PALE:BOND);
    }

    private static void cliff(Stonework p,boolean east){
        Block stone=east?MID:NIGHT;
        p.box(-20,0,3,20,19,9,stone);
        p.box(-20,16,1,20,19,5,stone);
        for(int x=-20;x<=20;x++){
            int u=Math.abs(x);
            for(int y=7;y<=19;y++){
                int k=OathholdOrigin.hash(x,y,9);
                Block tile=k<19?MOSSY_STONE_BRICKS:k<41?TUFF_BRICKS:
                    k<66?POLISHED_ANDESITE:k<80?DEEPSLATE_BRICKS:stone;
                p.put(x,y,9,tile);
                if(u>10){
                    if(k<11)p.put(x,y,10,MOSS_BLOCK);
                    else if(k<39)p.put(x,y,10,tile);
                }
            }
            if(u<=10){
                p.put(x,19,9,east?WHITE:POLISHED_BLACKSTONE);
                p.put(x,18,9,GOLD);
                p.put(x,7,9,LIT);
                if(x%3==0)p.post(x,9,9,16,east?PRISMARINE_BRICKS:BLUE);
            }
        }
        for(int s:SIDES){
            for(int u:new int[]{12,19}){
                int x=u*s;
                p.post(x,1,10,22,LOW);
                p.post(x,8,11,21,QUARTZ_PILLAR);
                p.post(x,8,12,21,PALE);
                p.across(x-1,20,11,x+1,WHITE);
                p.put(x,19,12,GOLD);
                p.put(x,18,12,CHISELED_QUARTZ_BLOCK);
                p.put(x,9,12,LIT);
                p.put(x,8,12,GOLD);
                base(p,x,22,10,2,2,1,WHITE);
                base(p,x,23,10,1,1,0,east?TEAL:DARK);
                p.put(x,24,10,GOLD);
                p.put(x,25,10,LANTERN);
            }
            for(int v=4;v<=9;v++)p.across(Math.min(s*11,s*20),20,v,Math.max(s*11,s*20),PALE);
            for(int i=13;i<=18;i++){
                int x=s*i;
                p.put(x,20,10,WHITE);
                p.put(x,21,10,GOLD);
                int n=1+OathholdOrigin.hash(x,18,10)%6;
                for(int y=22;y>=22-n;y--)p.leaf(x,y,11,y%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                p.put(x,21-n,11,HANGING_ROOTS);
            }
            // A high banner between the two drops and the garden stairs.
            banner(p,s*16,18,12,2,7,east?BLUE:OrderKeep.MAROON);
            p.across(Math.min(s*13,s*19),19,12,Math.max(s*13,s*19),SPRUCE_LOG);
        }
    }

    private static void stillroom(Stonework p,boolean east){
        p.box(-20,1,5,20,5,9,AIR);
        for(int x=-20;x<=20;x++){
            int i=Math.abs(x);
            for(int v=5;v<=9;v++){
                p.put(x,0,v,v==7?(i%7==0?LIT:BRASS):v==5 || v==9?LOW:BOND);
                p.put(x,6,v,DARK_OAK_PLANKS);
                if(i==1 || i==9 || i==17)p.put(x,5,v,STRIPPED_DARK_OAK_LOG);
            }
            p.post(x,1,4,4,BOOKSHELF);
            if(i%4==0)p.post(x,1,4,5,STRIPPED_DARK_OAK_LOG);
            p.post(x,1,10,5,LOW);
            if(i%5!=0)p.post(x,2,10,3,east?AZURE:RUBY);
        }
        for(int s:SIDES){
            for(int i:new int[]{1,9,17}){
                int x=s*i;
                p.post(x,1,5,4,STRIPPED_DARK_OAK_LOG);
                p.post(x,1,9,4,STRIPPED_DARK_OAK_LOG);
                p.lamp(x,4,7,1,false);
            }
            for(int j:new int[]{6,14}){
                int x=s*j;
                p.stair(x,1,9,SPRUCE_STAIRS,SOUTH);
                p.stair(x+s,1,9,SPRUCE_STAIRS,SOUTH);
                p.put(x,1,5,CARTOGRAPHY_TABLE);
                p.put(x,2,5,j==6?LANTERN:POTTED_BLUE_ORCHID);
            }
            for(int i=18;i<=20;i++){
                p.put(s*i,0,7,BRASS);
                p.put(s*i,5,7,GOLD);
            }
            var a=p.facade(s*20,0,7,s>0?EAST:WEST);
            mould(a,0,1,1,3,3,3,WHITE);
            a.put(0,7,1,LIT);
            a.put(0,8,1,GOLD);
        }
        p.put(-3,1,5,CHISELED_QUARTZ_BLOCK);
        p.put(-3,2,5,east?LAPIS_BLOCK:REDSTONE_BLOCK);
        p.put(-2,1,5,CRAFTING_TABLE);
        p.put(-2,2,5,FLOWER_POT);
        p.across(2,1,5,5,BIRCH_PLANKS);
        p.put(4,2,5,CAKE);
        p.put(3,2,5,FLOWER_POT);
    }

    private static void troughs(Stonework p,boolean east){
        // The head race sits in the crown of the wall. Columns under a
        // weir are flowing water. Only the horizontal pools are sources.
        p.box(-11,20,6,11,20,10,WHITE);
        p.box(-10,20,7,10,20,9,WATER);
        for(int i=0;i<3;i++){
            int w=12+i*3;
            int back=i==0?10:i==1?14:17;
            int end=i==0?14:i==1?17:21;
            int y=6-3*i;
            if(y>0)p.box(-w,0,back,w,y-1,end-1,LOW);
            else p.box(-w,-1,back,w,-1,end,LOW);
            p.across(1-w,y,back-1,w-1,WHITE);
            p.box(-w,y,back,w,y,end,WHITE);
            p.box(1-w,y,back,w-1,y,end-1,WATER);
            for(int x=1-w;x<w;x++)for(int v=back;v<end;v++){
                int mark=OathholdOrigin.hash(x,1,v);
                p.put(x,y-1,v,mark<18?SEA_LANTERN:mark<66?DARK_PRISMARINE:PRISMARINE_BRICKS);
            }
            for(int s:SIDES){
                int x=w*s;
                p.along(x,y,back,end,WHITE);
                p.put(x,y,end,BOND);
                p.put(x,y+1,end,CHISELED_QUARTZ_BLOCK);
                p.put(x,y+2,end,LANTERN);
                for(int j=1;j<=2;j++)p.put(x-s*j,y,end,j==2?GOLD:WHITE);
                if(i==2)for(int j=2;j<=4;j++){
                    p.put(x-s*j,y+1,end-1,LILY_PAD);
                }
            }
        }
        for(int x=-10;x<=10;x++){
            int u=Math.abs(x);
            if(east?u<=6 || u==9:u>=3 && u<=8)fall(p,x,10,20,6);
            if(east?u<=3 || u>=7 && u<=9:u>=2 && u<=5 || u==9)fall(p,x,14,6,3);
            if(east?u<=1 || u>=5 && u<=6:u==0 || u>=5 && u<=9)fall(p,x,17,3,0);
            if(u==0 || u==4 || u==10)p.put(x,0,21,GOLD);
        }
        for(int x:new int[]{-13,-3,3,13}){
            p.put(x,1,21,PALE);
            p.put(x,2,21,LANTERN);
        }
    }

    private static void fall(Stonework p,int x,int v,int top,int bottom){
        p.put(x,top,v,WATER.defaultBlockState().setValue(LiquidBlock.LEVEL,1));
        p.box(x,bottom+1,v,x,top-1,v,WATER.defaultBlockState().setValue(LiquidBlock.LEVEL,8));
    }

    private static void crest(Stonework p,boolean east){
        // A coronet of cherry and copper above the pale falls. On the
        // other bank a split black gable carries two lion masks.
        for(int s:SIDES){
            int x=s*15;
            p.box(x-3,20,4,x+3,20,9,BOND);
            WallGardens.tree(p.facade(x,20,7,SOUTH),0,0,east?3:2);
        }
        if(east){
            for(int v=6;v<=8;v++)mould(p,0,21,v,11,2,9,v==7?MINT:WHITE);
            for(int i=-10;i<=10;i++){
                int h=24+profile(i,11,9);
                p.put(i,h,7,TEAL);
                if(i%2==0)p.post(i,h+1,7,h+Math.max(1,3-Math.abs(i)/3),GOLD);
            }
            wheel(p,0,28,8,3,8,true);
            p.post(0,33,7,38,GOLD);
            p.put(0,39,7,END_ROD);
            for(int s:SIDES){
                p.post(11*s,21,8,25,WHITE);
                p.put(11*s,26,8,GOLD);
                p.put(11*s,27,8,LANTERN);
            }
        }else{
            p.box(-2,21,6,2,28,8,NIGHT);
            for(int s:SIDES){
                int x=6*s;
                p.box(x-5,21,5,x+5,26,7,NIGHT);
                base(p,x,26,7,6,3,2,DARK);
                needle(p,x,27,7,6,9,DARK,BRASS);
                p.box(x-4,22,8,x+4,26,9,BRASS);
                p.box(x-3,21,9,x+3,25,10,GOLD);
                p.box(x-2,21,10,x+2,22,11,WHITE);
                p.across(x-1,22,12,x+1,NIGHT);
                p.put(x,23,11,LOW);
                for(int d:SIDES){
                    p.post(x+d*3,25,10,27,GOLD);
                    p.put(x+d*2,24,11,LIT);
                    p.put(x+d*2,25,11,LOW);
                    p.put(x+d*2,21,12,CHISELED_QUARTZ_BLOCK);
                }
            }
        }
    }
}
