package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.world.sites.oathhold.Boulevards.Livery;
import dev.wildercord.world.sites.oathhold.Frontage.Lot;

/** The short edge faces the avenue. Some trades sell directly in the
 * court. Others have a room or two to let above a recessed shop front. */
final class ExchangeRow {
    private ExchangeRow(){}
    private static final Block TIMBER=DARK_OAK_LOG, BEAM=STRIPPED_SPRUCE_LOG;
    static void draw(Stonework p,Lot h,Livery f){
        int d=h.sill();
        yard(p,h,f);
        if(h.court())Promenade.court(p,h,f);
        else{
            for(int i=0;i<h.floors();i++){
                int y=1+8*i;
                var room=p.facade(0,y,0,SOUTH);
                room.box(-8,0,-9,8,0,d,i>0?SPRUCE_PLANKS:PALE);
                wall(room.facade(8,0,0,EAST),9,i,f,false,false,-d);
                wall(room.facade(-8,0,0,WEST),9,i,f,false,false,d);
                wall(room.facade(0,0,-9,NORTH),8,i,f,false,true,d);
                wall(room.facade(0,0,d,SOUTH),8,i,f,true,true,d);
                room.across(-7,7,0,7,TIMBER);
                for(int x:new int[]{-4,4})room.along(x,7,-8,d-1,BEAM);
                room.put(0,7,0,LIT);
                room.lamp(0,6,0,2,false);
                if(i==0){
                    arcade(room,h,f);
                    doors(room,-9);
                }else{
                    balcony(room,h,f,i);
                    flat(room,h,f,i);
                }
            }
            roof(p.facade(0,1+8*h.floors(),0,SOUTH),h,f);
            for(int i=0;i<h.floors()-1;i++)staircase(p.facade(0,1+8*i,0,SOUTH),f);
        }
        ShopGoods.stock(p,h,f);
        pavement(p,h,f);
    }

    private static void pavement(Stonework p,Lot h,Livery f){
        // The sample sits on this desk at eye level from the street.
        p.across(4,2,16,7,STRIPPED_SPRUCE_LOG);
        p.put(4,2,16,f.drape());
        p.put(7,2,16,f.post());
        p.put(7,3,16,h.cut()%2==0?LANTERN:POTTED_RED_TULIP);
        p.put(6,2,16,f.drape());
        int x=-5;
        switch(h.road()){
            case SOUTH -> {
                for(int i=-7;i<=-4;i++){
                    p.put(i,2,17,MOSS_BLOCK);
                    p.put(i,3,17,i%2==0?ALLIUM:WHITE_TULIP);
                }
                p.put(-6,3,17,FLOWERING_AZALEA);
                p.put(-4,2,16,f.belt());
                p.put(-4,3,16,LANTERN);
            }
            case WEST -> {
                p.put(-6,2,17,ANVIL);
                p.put(-5,2,17,SPRUCE_PLANKS);
                if(h.cut()%2==0){
                    p.put(-5,3,17,GRINDSTONE);
                    p.put(-4,2,17,WATER_CAULDRON);
                }else{
                    p.put(-5,3,17,LANTERN);
                    p.put(-4,2,17,SMITHING_TABLE);
                }
                p.put(-7,2,17,COAL_BLOCK);
            }
            case NORTH -> {
                p.post(x-1,2,17,3,BOOKSHELF);
                p.put(x-1,4,17,LANTERN);
                p.put(x,2,17,LECTERN);
                p.put(x+1,2,17,MOSS_BLOCK);
                p.put(x+1,3,17,ALLIUM);
                p.put(x-2,2,17,MOSS_BLOCK);
                p.put(x-2,3,17,FLOWERING_AZALEA);
            }
            case EAST -> {
                p.across(-7,2,17,-4,BARREL);
                p.put(-6,3,17,PACKED_ICE);
                p.put(-7,3,17,SPONGE);
                p.put(-4,3,17,LANTERN);
                p.put(-5,3,17,cargo(SEA_PICKLE));
            }
        }
        // Dress the corners where the cross street looks along a
        // side wall. Keep the central carriageway untouched.
        if(h.court())return;
        for(int t:SIDES){
            int n=h.middle()%48-24;
            if(n*t*h.hand()<0)continue;
            var a=p.facade(t*8,0,0,t<0?WEST:EAST);
            int high=8*h.floors()+1;
            for(int side:SIDES){
                int sx=side*7;
                a.post(sx,2,1,high,f.post());
                a.put(sx,2,1,LOW);
                a.put(sx,3,1,f.belt());
                for(int y=9;y<=high;y+=8){
                    a.across(side*5-1,y,1,side*5+1,f.belt());
                    a.across(side*5-1,y+1,1,side*5+1,MOSS_BLOCK);
                    for(int x0=-1;x0<=1;x0++)a.put(side*5+x0,y+2,1,x0==0?CORNFLOWER:WHITE_TULIP);
                    a.corbel(sx,y-2,2,f.stair(),NORTH);
                    a.lamp(sx,y-3,2,1,false);
                    a.put(sx,y-1,1,GOLD);
                    a.put(sx,y,1,f.belt());
                }
                for(int y=4;y<high;y+=8){
                    a.post(3*side,y-1,1,y+3,f.post());
                    a.corbel(4*side,y+3,1,f.stair(),side<0?EAST:WEST);
                    a.corbel(6*side,y+3,1,f.stair(),side<0?WEST:EAST);
                }
                a.put(side*6,2,1,MOSS_BLOCK);
                a.put(side*6,3,1,FLOWERING_AZALEA);
                a.put(side*5,2,1,BARREL);
                a.put(side*5,3,1,side>0?LANTERN:POTTED_POPPY);
            }
            a.post(0,2,1,high,f.post());
            a.across(-7,high,1,7,f.post());
            banner(a,0,high-2,2,2,10,f.drape());
            for(int j=0;j<3;j++){
                a.across(-2,8-j,1+j,2,j%2==0?f.drape():WOOL.white());
                a.put(-2,7-j,1+j,f.drape());
                a.put(2,7-j,1+j,f.drape());
            }
            a.across(-2,2,1,2,SPRUCE_PLANKS);
            a.put(0,3,1,LANTERN);
            a.put(-2,3,1,POTTED_FERN);
            a.put(2,3,1,POTTED_ORANGE_TULIP);
        }
    }

    private static void wall(Stonework a,int r,int floor,Livery f,boolean face,boolean end,int d){
        int left=end?-r:d<0?d:-9,right=end?r:d<0?9:d;
        a.box(left,1,0,right,7,0,f.wall());
        a.across(left,1,0,right,f.belt());
        a.across(left,7,0,right,f.post());
        for(int t:SIDES){
            int side=t<0?left:right;
            a.post(side,1,0,7,f.post());
            if(end){
                a.post(t*3,1,0,7,f.post());
                a.post(side,1,1,7,f.post());
                a.put(side,1,1,LOW);
                a.put(side,6,1,f.belt());
                a.put(side,7,1,GOLD);
            }
            int x=t*5;
            if(!face || floor>0){
                for(int u=-1;u<=1;u++){
                    int top=u==0?6:5;
                    for(int i=2;i<=top;i++){
                        Block b=u==0 && i==4?LIT:i==5?HONEY:f.glass();
                        a.put(x+u,i,0,b);
                    }
                    if(end && u!=0)a.corbel(x+u,6,1,f.stair(),u<0?WEST:EAST);
                }
                if(end)a.across(x-1,1,1,x+1,f.belt());
            }
        }
        if(end && (face || floor==0))doors(a,0);
        else if(end){
            a.box(-1,2,0,1,5,0,PEARL);
            a.put(0,5,0,LIT);
        }
    }

    private static void doors(Stonework a,int z){
        a.box(-1,1,z,1,4,z,AIR);
        a.corbel(-1,4,z,SPRUCE_STAIRS,WEST);
        a.corbel(1,4,z,SPRUCE_STAIRS,EAST);
        a.across(-1,5,z,1,BEAM);
    }

    private static void arcade(Stonework p,Lot h,Livery f){
        int d=h.sill();
        for(int s:SIDES){
            p.box(s*5-1,1,d,s*5+1,5,d,AIR);
            for(int x:new int[]{s*3,s*8}){
                p.post(x,1,d+3,7,f.post());
                p.put(x,1,d+3,LOW);
                p.put(x,2,d+3,f.belt());
                p.put(x,6,d+3,h.road()==GateRoad.WEST?COPPER:BRASS);
                p.along(x,7,d+1,d+3,f.post());
                p.corbel(x,6,d+2,f.stair(),SOUTH);
            }
            p.corbel(2*s,6,d+3,f.stair(),s<0?WEST:EAST);
            p.corbel(s,7,d+3,f.stair(),s<0?WEST:EAST);
            p.lamp(3*s,5,d+2,1,false);
        }
        p.across(-8,7,d+3,8,f.belt());
        p.lamp(0,7,d+2,2,false);
        if(h.cut()==2){
            for(int s:SIDES)for(int j=-2;j<3;j++){
                p.along(5*s+j,1,d+6,d+7,j%2==0?SPRUCE_PLANKS:STRIPPED_OAK_LOG);
                if(j==-1)p.put(5*s+j,2,d+7,LANTERN);
                if(j==1)p.put(5*s+j,2,d+7,POTTED_RED_TULIP);
            }
        }
    }

    private static void balcony(Stonework a,Lot h,Livery f,int floor){
        int d=h.sill();
        a.box(-8,0,d+1,8,0,d+3,f.wall());
        a.across(-8,0,d+3,8,f.belt());
        a.across(-8,1,d+3,8,f.rail());
        for(int s:SIDES){
            a.along(8*s,1,d+1,d+2,f.rail());
            for(int x:new int[]{3*s,8*s}){
                a.post(x,1,d+3,7,f.post());
                a.along(x,7,d+1,d+3,f.post());
                a.put(x,1,d+3,f.belt());
                a.put(x,6,d+3,GOLD);
                for(int u:SIDES)if(Math.abs(x+u)<=8)
                    a.corbel(x+u,6,d+3,f.stair(),u<0?EAST:WEST);
                a.corbel(x,6,d+2,f.stair(),SOUTH);
            }
            a.lamp(s*3,6,d+1,3,false);
            a.put(6*s,1,d+2,BEAM);
            a.put(6*s,2,d+2,s>0?LANTERN:POTTED_FERN);
            if(h.road()==GateRoad.WEST){
                a.across(5*s-1,0,d+4,5*s+1,DARK_OAK_PLANKS);
                a.put(5*s,1,d+4,IRON_BARS);
            }else{
                for(int i=4;i<=7;i++){
                    a.put(i*s,0,d+4,SMOOTH_SANDSTONE);
                    a.leaf(i*s,1,d+4,i%2==0?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES);
                    if((s*i+floor)%4==0){
                        a.leaf(i*s,1,d+5,FLOWERING_AZALEA_LEAVES);
                        a.leaf(i*s,0,d+5,AZALEA_LEAVES);
                        a.leaf(i*s,-1,d+5,FLOWERING_AZALEA_LEAVES);
                    }
                }
            }
        }
        a.across(-8,7,d+3,8,f.wall());
        a.put(0,7,d+3,GOLD);
        if(h.cut()!=1 || floor==1)for(int x=-3;x<=3;x++){
            int y=Math.abs(x)/2;
            a.post(x,y-1,d+4,y,f.drape());
            a.put(x,y-2,d+4,Math.abs(x)%2==0?BRASS:f.drape());
        }
    }

    private static void staircase(Stonework a,Livery f){
        for(int x=-6;x<=-5;x++){
            for(int k=1;k<=8;k++){
                int z=6-k;
                a.stair(x,k,z,SPRUCE_STAIRS,NORTH);
                a.box(x,k+1,z,x,k+4,z,AIR);
                if(k<=3)a.post(x,1,z,k-1,BEAM);
                else a.put(x,k-1,z,BEAM);
            }
            a.put(x,8,-3,SPRUCE_PLANKS);
            a.box(x,9,-3,x,12,-3,AIR);
        }
        for(int j=0;j<4;j++){
            a.post(-4,j*2+1,5-j*2,j*2+2,f.rail());
            if(j==3)a.put(-4,10,-1,LANTERN);
        }
        a.along(-4,9,-1,0,f.rail());
        a.along(-7,9,-1,0,f.rail());
        a.put(-7,10,0,LANTERN);
    }

    private static void flat(Stonework a,Lot h,Livery f,int floor){
        // The bed at (4,-5) and its second half are placed per clip.
        a.box(2,1,-8,6,2,-8,BEAM);
        for(int x:new int[]{2,6}){
            a.put(x,1,-6,SPRUCE_PLANKS);
            a.put(x,2,-6,x==2?LANTERN:POTTED_FERN);
            a.post(x,1,-7,4,SPRUCE_FENCE);
            a.post(x,1,-4,4,SPRUCE_FENCE);
        }
        a.box(2,5,-7,6,5,-4,f.drape());
        a.frame(2,5,-7,6,-4,BEAM);
        a.across(2,1,-3,6,floor==1?CARPET.yellow():CARPET.cyan());
        a.box(-7,1,-8,-3,4,-8,BOOKSHELF);
        a.across(-7,5,-8,-3,TIMBER);
        a.put(-3,1,-7,CRAFTING_TABLE);
        a.put(-3,2,-7,LANTERN);
        a.along(7,1,-2,4,STRIPPED_OAK_LOG);
        a.put(7,2,-2,LANTERN);
        a.put(7,2,1,POTTED_ORANGE_TULIP);
        a.put(7,2,4,FLOWER_POT);
        a.put(7,1,-1,floor==1?SMOKER:LOOM);
        a.box(3,1,2,4,1,4,SPRUCE_PLANKS);
        a.put(4,2,2,LANTERN);
        a.put(3,2,4,h.road()==GateRoad.NORTH?POTTED_FERN:CAKE);
        for(int z:new int[]{2,4}){
            a.stair(2,1,z,SPRUCE_STAIRS,WEST);
            a.stair(5,1,z,SPRUCE_STAIRS,EAST);
        }
        if(h.floors()==floor+1){
            a.box(-7,1,-1,-7,5,4,BOOKSHELF);
            a.put(-6,1,3,LECTERN);
            a.put(-6,1,-1,BARREL);
            a.put(-6,2,-1,LANTERN);
        }
    }

    private static void roof(Stonework p,Lot h,Livery f){
        int d=h.sill();
        p.box(-9,0,-10,9,0,d+3,f.belt());
        p.frame(-9,0,-10,9,d+3,f.post());
        for(int x=-8;x<=8;x+=4){
            p.corbel(x,0,d+4,f.stair(),NORTH);
            p.put(x,1,d+4,GOLD);
        }
        if(h.cut()==3 || h.cut()==2){
            // Mansard with a glazed ridge, paired dormers and a stack.
            int old=9;
            for(int y=1;y<=9;y++){
                int k=y<3?8:y<5?7:y<7?6:13-y;
                for(int w=k;w<=old;w++)
                    p.frame(-w,y,-w-1,w,d-5+w,y==1?f.seam():f.roof());
                old=k;
            }
            p.box(-4,10,-5,4,10,d-1,f.seam());
            p.box(-2,10,-3,2,10,d-3,f.glass());
            for(int z=-4;z<=d-2;z+=4)p.across(-3,11,z,3,f.post());
            for(int t:SIDES){
                var a=p.facade(t*4,1,d+2,SOUTH);
                for(int i=-3;i<=3;i++){
                    int y=6-Math.abs(i);
                    a.post(i,0,0,y,f.wall());
                    a.box(i,y,-3,i,y+1,1,f.seam());
                    if(Math.abs(i)<2)a.post(i,1,0,3,i==0?LIT:f.glass());
                }
                a.put(0,8,1,GOLD);
                a.across(-2,0,1,2,f.belt());
            }
        }else{
            // Westward eaves are dark timber. The others have a pale
            // outline stepped around the glass rosette.
            int peak=h.cut()==4?12:8;
            for(int x=-9;x<=9;x++){
                int rise=(9-Math.abs(x))*peak/9,prev=Math.max(0,(8-Math.abs(x))*peak/9);
                p.post(x,1,d+1,rise,f.wall());
                p.post(x,1,-9,rise,f.wall());
                p.box(x,prev+1,-10,x,rise+1,d+2,x==0?f.seam():f.roof());
                p.box(x,prev,-11,x,rise+1,-11,f.post());
                p.box(x,prev,d+3,x,rise+1,d+3,f.post());
                if(x%4==0)p.put(x,rise+2,d+3,GOLD);
            }
            wheel(p,0,4,d+1,3,6,h.road()==GateRoad.WEST);
            p.along(0,peak+2,-10,d+3,BRASS);
            for(int z:new int[]{-9,d+2})mast(p,0,peak+2,z,3,false);
        }
        p.post(5,0,-6,11,BRICKS);
        p.put(5,10,-6,MID);
        p.put(5,12,-6,BRICK_WALL);
        p.put(5,13,-6,FLOWER_POT);
    }

    /** Four cuts to a street. Adjacent shops always have different
     * trades. The roofs change again with the next road's stone. */
    private static void lintel(Stonework p,Lot h,Livery f){
        int cut=(h.shop().ordinal()+h.road().ordinal())&3;
        for(int s:SIDES){
            int x=s*2;
            p.post(x,2,-16,6,cut==0?f.wall():cut==2?f.post():BEAM);
            p.put(x,2,-16,cut==3?COPPER_ROSE:f.belt());
            p.put(x,3,-16,cut==0?f.belt():f.post());
            p.put(x,5,-16,cut==1?f.drape():f.seam());
            p.put(x,7,-16,f.roof());
        }
        p.across(-2,6,-16,2,TIMBER);
        p.put(0,6,-16,f.post());
        p.put(0,5,-16,LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
        switch(cut){
            case 0->{
                p.across(-1,7,-16,1,f.wall());
                p.put(0,8,-16,f.roof());
                for(int s:SIDES){
                    p.corbel(s,5,-16,f.stair(),s<0?WEST:EAST);
                    p.stair(s,8,-16,f.stair(),s<0?EAST:WEST);
                }
                p.put(0,9,-16,BRASS);
                p.put(0,10,-16,LIT);
            }
            case 1->{
                for(int s:SIDES){
                    p.put(2*s,7,-16,f.belt());
                    p.post(s,7,-16,8,f.roof());
                    p.put(s,9,-16,f.seam());
                    p.put(s,10,-16,f.rail());
                }
                p.put(0,7,-16,f.glass());
                p.put(0,8,-16,BRASS);
            }
            case 2->{
                p.across(-3,7,-16,3,f.seam());
                p.across(-1,8,-16,1,f.roof());
                for(int s:SIDES)p.put(3*s,8,-16,f.post());
                p.put(0,7,-16,LIT);
            }
            default->{
                p.put(0,7,-16,f.belt());
                for(int s:SIDES)p.put(s,7,-16,f.drape());
            }
        }
    }

    private static void awning(Stonework p,Lot h,Livery f){
        int i=h.shop().ordinal();
        for(int x=3;x<=7;x++){
            p.put(x,6,-15,(x+i)%2==0?f.seam():f.roof());
            p.put(x,6,-12,x%2==0?f.belt():f.roof());
        }
        switch(ShopWindow.design(h)){
            case 0->{
                for(int x=4;x<=6;x++)p.along(x,7,-15,-12,x==5?f.drape():f.wall());
                p.along(5,8,-15,-12,f.seam());
            }
            case 1->{
                p.post(6,7,-13,10,BRICKS);
                p.put(6,9,-13,MID);
                p.put(6,11,-13,BRICK_WALL);
                p.put(6,12,-13,FLOWER_POT);
                p.along(4,7,-15,-12,f.seam());
            }
            case 2->{
                p.box(4,7,-14,6,7,-12,f.glass());
                p.put(5,7,-13,LIT);
                p.post(5,8,-13,9,f.seam());
                p.put(5,10,-13,BRASS);
                p.put(5,11,-13,LIGHTNING_ROD.waxed().unaffected());
            }
            default->{
                p.across(3,7,-13,7,f.wall());
                p.across(4,8,-13,6,f.roof());
                p.put(5,9,-13,f.seam());
            }
        }
    }

    private static void yard(Stonework p,Lot h,Livery f){
        p.box(-8,1,-16,8,1,-10,STONE_BRICKS);
        // Turn of the foot from one covered bench to the next.
        p.along(0,1,-16,-11,POLISHED_ANDESITE);
        p.across(0,1,-14,5,POLISHED_ANDESITE);
        p.put(0,1,-14,f.belt());
        p.across(-8,2,-16,-2,SPRUCE_FENCE);
        p.across(2,2,-16,8,SPRUCE_FENCE);
        for(int s:SIDES){
            int x=s*5;
            p.along(s*8,2,-15,-12,SPRUCE_FENCE);
            if(s<0 && h.road()!=GateRoad.WEST){
                p.box(x-2,1,-15,x+2,1,-12,MOSS_BLOCK);
                for(int j=-2;j<=2;j++){
                    p.put(x+j,2,-15,j%2==0?CORNFLOWER:WHITE_TULIP);
                    p.put(x+j,2,-12,j%2==0?LILY_OF_THE_VALLEY:ALLIUM);
                }
                p.post(x,2,-14,6,CHERRY_LOG);
                for(int i=-3;i<=3;i++)for(int j=-2;j<=2;j++){
                    int k=Math.abs(i)+Math.abs(j);
                    if(k>4)continue;
                    p.leaf(x+i,6,-14+j,k==4?FLOWERING_AZALEA_LEAVES:CHERRY_LEAVES);
                    if(k<3)p.leaf(x+i,7,-14+j,CHERRY_LEAVES);
                }
            }else{
                for(int u:new int[]{x-2,x+2}){
                    for(int v:new int[]{-15,-12})p.post(u,2,v,5,BEAM);
                    p.along(u,6,-15,-12,TIMBER);
                }
                p.box(x-2,6,-15,x+2,6,-12,f.roof());
                p.across(x-1,2,-15,x+1,BARREL);
                // The maker stands at grade. The work must come to
                // their hands, clear of the shelf under the roof.
                if(s>0)p.put(x,2,-15,CRAFTING_TABLE);
                else p.put(x,3,-15,CRAFTING_TABLE);
                p.put(x+1,3,-15,LANTERN);
                p.put(x-2,2,-13,h.road()==GateRoad.WEST?CAULDRON:COMPOSTER);
            }
        }
        lintel(p,h,f);
        awning(p,h,f);
    }
}
