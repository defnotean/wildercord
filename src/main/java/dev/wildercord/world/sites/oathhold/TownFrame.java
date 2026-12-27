package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.House;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Roof;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Plaster and coloured timber panels, oriels, eaves and stair wells. */
final class TownFrame {
    private TownFrame(){}
    private static final Block BEAM=STRIPPED_DARK_OAK_LOG, RAIL=DARK_OAK_LOG,
        JOIST=STRIPPED_SPRUCE_LOG, SHADOW=POLISHED_BLACKSTONE_BRICKS;

    private record Finish(Block foot,Block plaster,Block belt,Block roof,Block step,Block tile){
        static Finish of(House h){
            int j=h.roof().ordinal();
            return switch(h.theme()){
                case CITADEL -> new Finish(LOW,j==1?SMOOTH_SANDSTONE:j==2?DYED_TERRACOTTA.white():CALCITE,BRASS,SPRUCE_PLANKS,SPRUCE_STAIRS,SPRUCE_SLAB);
                case IRONWORKS_NW -> new Finish(DEEPSLATE_BRICKS,j==0?TERRACOTTA:j==1?CALCITE:j==2?BRICKS:DYED_TERRACOTTA.red(),COBBLED_DEEPSLATE,
                    DEEPSLATE_TILES,DEEPSLATE_TILE_STAIRS,DEEPSLATE_TILE_SLAB);
                case SCHOLARS_NE -> new Finish(ASHLAR,j==1?DYED_TERRACOTTA.cyan():j==3?BOND:SMOOTH_QUARTZ,MINT,TEAL,
                    CUT_COPPER_STAIRS.waxed().oxidized(),CUT_COPPER_SLAB.waxed().oxidized());
                case MERCHANTS_SW -> new Finish(STONE_BRICKS,j==0?BRICKS:j==2?DYED_TERRACOTTA.yellow():SMOOTH_SANDSTONE,TERRACOTTA,
                    MANGROVE_PLANKS,MANGROVE_STAIRS,MANGROVE_SLAB);
                case MARITIME_SE -> new Finish(TUFF_BRICKS,j==0?DYED_TERRACOTTA.lightBlue():j==1?MINT:j==3?BOND:CALCITE,WARPED_PLANKS,
                    DARK_PRISMARINE,DARK_PRISMARINE_STAIRS,DARK_PRISMARINE_SLAB);
            };
        }
    }

    static void build(Stonework p,House h){
        Finish f=Finish.of(h);
        int w=h.r(),d=h.d(),peak=h.top();
        for(int k=0;k<=h.floors();k++){
            int y=5*k;
            p.box(-w,y,-d,w,y,d,k%2==1?OAK_PLANKS:SPRUCE_PLANKS);
            if(k==1 && h.loft()){
                p.box(-w+2,y,2,w-2,y,d-2,AIR);
                p.across(-w+2,y,1,w-2,RAIL);
                p.across(-w+2,y+1,1,w-2,DARK_OAK_FENCE);
                p.along(w-2,y,2,d-1,RAIL);
                p.along(w-2,y+1,2,d-1,DARK_OAK_FENCE);
            }
            p.frame(-w,y,-d,w,d,k==0?f.foot:RAIL);
            if(k==h.floors())break;
            for(int s:SIDES){
                var face=p.facade(0,y,d*s,s>0?SOUTH:NORTH);
                var flank=p.facade(w*s,y,0,s>0?EAST:WEST);
                panels(face,w,k,f,true,s==1,h.roof());
                panels(flank,d,k,f,false,false,h.roof());
            }
        }
        for(int s:SIDES)for(int t:SIDES){
            p.post(s*w,1,t*d,peak,RAIL);
            p.put(s*w,1,t*d,f.foot);
            for(int y=5;y<peak;y+=5)p.put(s*w,y,t*d,f.belt);
        }
        if(h.lookout())BalconyRow.terrace(p.facade(0,peak,0,SOUTH),h);
        else if(h.attic())Roofwork.draw(p.facade(0,peak,0,SOUTH),h);
        else if(w==7 && d<=6 && h.theme()!=OathholdBuildings.Theme.CITADEL)
            GableEnds.draw(p.facade(0,peak,0,SOUTH),h);
        else roof(p,h,f);
        rooms(p,h,f);
        staircase(p,h);
    }

    private static void panels(Stonework p,int r,int floor,Finish t,boolean street,boolean front,Roof roof){
        int gap=r>=9?4:r>=7?3:2;
        boolean shop=floor==0;
        p.box(-r+1,1,0,r-1,4,0,shop?t.foot:t.plaster);
        if(!shop){
            p.across(1-r,5,1,r-1,BEAM);
            p.across(2-r,1,0,r-2,t.belt);
            for(int x=gap;x<r;x+=5)for(int s:SIDES){
                int u=x*s;
                p.post(u,1,0,4,RAIL);
                p.put(u,5,1,JOIST);
                p.corbel(u,4,1,DARK_OAK_STAIRS,NORTH);
                if(x<r-3){
                    p.rib(u+s,1,0,u+3*s,4,0,BEAM);
                    p.rib(u+s,4,0,u+3*s,1,0,BEAM);
                }
            }
            if(r>=7)for(int s:SIDES)window(p,(r-2)*s,2,1,true,floor%2==0);
            int radius=r>=7?2:1;
            if(front && (floor==1 || roof==Roof.BOW)){
                p.box(-radius,1,0,radius,4,0,BEAM);
                p.box(-radius,2,0,radius,3,0,HONEY);
                for(int s:SIDES)p.post(s*radius,2,1,3,BEAM);
                p.across(-radius-1,1,1,radius+1,JOIST);
                p.across(-radius-1,4,1,radius+1,JOIST);
                p.put(0,3,0,LIT);
                for(int u=-radius;u<=radius;u++){
                    p.leaf(u,1,2,u%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                    if(Math.abs(u)<radius)p.put(u,2,2,u==0?POTTED_POPPY:POTTED_CORNFLOWER);
                    p.stair(u,4,2,SPRUCE_STAIRS,NORTH);
                }
            }else window(p,0,2,radius,false,roof==Roof.CROSS);
            if(r<7)for(int s:SIDES)p.rib(s*(r-1),4,0,s*gap,1,0,BEAM);
            return;
        }

        if(street){
            for(int s:SIDES){
                p.post(2*s,1,0,4,RAIL);
                p.post(2*s,1,1,3,JOIST);
                p.put(2*s,1,1,t.foot);
                p.put(2*s,3,1,t.belt);
                p.corbel(s,3,0,SPRUCE_STAIRS,s<0?WEST:EAST);
                p.corbel(s,4,1,DARK_OAK_STAIRS,s<0?WEST:EAST);
                p.post(s,1,0,2,AIR);
                p.put(2*s,4,1,BEAM);
            }
            p.post(0,1,0,3,AIR);
            p.across(-2,4,0,2,RAIL);
            p.put(0,4,1,LIT);
            if(!front)for(int s:SIDES){
                var hinge=s<0?DoorHingeSide.LEFT:DoorHingeSide.RIGHT;
                var door=SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,NORTH)
                    .setValue(DoorBlock.OPEN,true).setValue(DoorBlock.HINGE,hinge);
                p.put(s,1,0,door.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));
                p.put(s,2,0,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
            }
        }else{
            window(p,0,2,1,false,true);
            for(int s:SIDES)p.post(s*2,1,0,4,BEAM);
        }
        for(int s:SIDES){
            int x=s*(3+(r-4)/2),w=Math.min(2,Math.max(0,(r-5)/2));
            window(p,x,2,w,false,true);
            p.corbel(s*(r-1),4,1,DARK_OAK_STAIRS,NORTH);
        }
        p.across(-r,5,1,r,RAIL);
    }

    private static void window(Stonework p,int cx,int y,int radius,boolean box,boolean warm){
        for(int u=-radius;u<=radius;u++){
            int x=cx+u;
            p.put(x,y,0,warm?HONEY:WATERGLASS);
            p.put(x,y+1,0,u==0?LIT:warm?PEARL:HONEY);
            if(box){
                p.put(x,y-1,1,SPRUCE_PLANKS);
                p.put(x,y,1,u==0?POTTED_BLUE_ORCHID:POTTED_OAK_SAPLING);
            }else slab(p,x,y-1,1,SPRUCE_SLAB);
            p.ledge(x,y+2,1,SPRUCE_SLAB);
        }
        if(radius>=1)for(int s:SIDES){
            int x=cx+(radius+1)*s;
            for(int k=0;k<2;k++)p.put(x,y+k,1,OathholdStreetscape.trapdoor(
                DARK_OAK_TRAPDOOR,NORTH,true));
        }
    }

    private static int rise(int u,int w,Roof style){
        int r=Math.min(w+1,Math.abs(u));
        return switch(style){
            case BOW -> 1+(int)Math.round((w+.8)*.82*Math.sqrt(1-r*r/((w+1.0)*(w+1.0))));
            case CROSS -> 1+w+1-r;
            case STEPPED -> 1+(w+1-r)*4/3;
            case GABLE -> 1+(w+1-r)*5/4;
        };
    }

    private static void roof(Stonework p,House h,Finish f){
        int w=h.r(),d=h.d(),deck=h.top();
        boolean cross=h.roof()==Roof.CROSS;
        int peak=deck+rise(0,w,h.roof());
        for(int u=-w-1;u<=w+1;u++){
            int k=Math.abs(u),y=deck+rise(k,w,h.roof()),low=deck+rise(k+1,w,h.roof());
            if(k<=w){
                for(int t:SIDES){
                    int z=t*d;
                    p.post(u,deck+1,z,y,Math.abs(u)%4==0?RAIL:f.plaster);
                    p.put(u,deck+3,z,k%4==0?BEAM:f.belt);
                }
            }
            p.box(u,low,-d-1,u,y-1,d+1,f.roof);
            if(k==0 || h.roof()==Roof.BOW || h.roof()==Roof.STEPPED){
                p.along(u,y,-d-1,d+1,k==0?RAIL:h.roof()==Roof.BOW?MINT:f.roof);
            }else for(int z=-d-1;z<=d+1;z++){
                p.stair(u,y,z,f.step,u<0?EAST:WEST);
            }
            for(int s:SIDES){
                int z=(d+1)*s;
                p.post(u,low-1,z,y,h.roof()==Roof.STEPPED?ASHLAR:RAIL);
                if(h.roof()==Roof.STEPPED){
                    p.put(u,y+1,z,k%3==0?COPPER_ROSE:LOW);
                    if(k%3==0)p.put(u,y+2,z,CHISELED_TUFF);
                }
                if(k==w+1)for(int i=-d;i<=d;i+=4){
                    p.corbel(u,deck-1,i,DARK_OAK_STAIRS,u<0?EAST:WEST);
                    p.put(u,deck,i,JOIST);
                    p.put(u,deck+1,i,f.roof);
                }
            }
        }
        for(int z=-d;z<=d;z++){
            if(z%4==0 && h.roof()==Roof.BOW){
                for(int x=-w-1;x<=w+1;x++)p.put(x,deck+rise(x,w,h.roof())+1,z,COPPER_ROSE);
            }else slab(p,0,peak+1,z,f.tile);
        }
        for(int t:SIDES){
            var face=p.facade(0,deck,d*t,t>0?SOUTH:NORTH);
            int top=peak-deck;
            for(int x:new int[]{-2,2}){
                face.post(x,1,1,Math.min(3,top-3),JOIST);
                if(top>=7)face.rib(x,3,1,0,top-1,1,BEAM);
            }
            face.box(-1,2,0,1,3,0,HONEY);
            face.put(0,3,0,LIT);
            face.across(-2,1,1,2,BEAM);
            face.across(-1,1,2,1,SPRUCE_FENCE);
            face.put(0,2,1,DARK_OAK_FENCE);
            face.put(0,top,2,GOLD);
            face.put(0,top+1,1,BEAM);
            face.put(0,top+2,1,LANTERN);
        }
        // A cross gable reads above the neighbours on narrow streets.
        if(cross || w>=8)for(int s:SIDES){
            var wing=p.facade(w*s,deck,0,s>0?EAST:WEST);
            for(int u=-3;u<=3;u++){
                int y=6-Math.abs(u);
                wing.post(u,1,0,y,Math.abs(u)==3?RAIL:f.plaster);
                wing.box(u,y-1,-Math.min(4,w-1),u,y,1,f.roof);
                wing.post(u,y-1,1,y,BEAM);
                if(Math.abs(u)<=1){
                    wing.post(u,2,0,3,u==0?LIT:HONEY);
                    wing.put(u,1,1,SPRUCE_PLANKS);
                }
            }
            wing.across(-3,1,0,3,RAIL);
        }
        int stack=deck+rise(3,w,h.roof())+4;
        int x=3,z=-d+1;
        p.post(x,4,z,stack,BRICKS);
        p.put(x,stack-2,z,STONE_BRICKS);
        p.put(x,stack,z,LOW);
        for(int s:SIDES){
            p.corbel(x+s,stack,z,BRICK_STAIRS,s>0?WEST:EAST);
            p.corbel(x,stack,z+s,BRICK_STAIRS,s>0?NORTH:SOUTH);
        }
        p.put(x,stack+1,z,BRICK_WALL);
        p.put(x,stack+2,z,FLOWER_POT);
    }

    private static void rooms(Stonework p,House h,Finish f){
        int w=h.r(),d=h.d(),z=1-d;
        // Ground kitchen and back room. The clear centre leads to the lane.
        p.box(2,1,z,4,3,z,BRICKS);
        p.put(3,1,z,SMOKER);
        p.put(3,2,z,LIT);
        p.put(3,3,z,CHISELED_STONE_BRICKS);
        p.put(3,4,z,BRICKS);
        p.box(1-w,1,z,Math.min(-2,4-w),3,z,BOOKSHELF);
        p.put(1-w,4,z,JOIST);
        p.put(1-w,1,-1,BARREL);
        p.put(1-w,2,-1,LANTERN);
        if(w>=7){
            p.box(-3,1,z+1,-2,1,z+2,SPRUCE_PLANKS);
            p.put(-3,2,z+1,FLOWER_POT);
            p.put(-2,2,z+2,LANTERN);
            p.stair(-3,1,z+3,SPRUCE_STAIRS,SOUTH);
            p.stair(-1,1,z+1,SPRUCE_STAIRS,EAST);
        }
        int lamp=h.loft()?9:4;
        p.lamp(0,lamp,3,lamp-3,false);
        p.put(0,4,-3,BEAM);
        p.put(1,4,-3,LIT);
        p.across(2-w,4,-3,0,JOIST);

        for(int floor=1;floor<h.floors();floor++){
            int y=floor*5;
            boolean open=floor==1 && h.loft();
            int x=h.pillowX(),b=h.pillowZ();
            p.across(2-w,y+4,0,w-2,BEAM);
            p.put(0,y+4,0,LIT);
            p.box(-2,y+1,z,-1,y+3,z,BOOKSHELF);
            p.box(x-1,y+1,b-1,x+1,y+1,b-1,JOIST);
            p.put(x-1,y+2,b-1,LANTERN);
            p.put(x+1,y+2,b-1,POTTED_POPPY);
            p.across(x,y+3,b-1,x+1,BEAM);
            p.put(x-1,y+1,b,CRAFTING_TABLE);
            if(floor==1 && w==7)p.across(1,y,b+1,w-2,WOOL.blue());
            else p.across(1,y+1,b+1,w-2,floor%2==0?CARPET.red():CARPET.blue());
            if(open){
                p.across(1,y+1,1,w-2,SPRUCE_PLANKS);
                p.put(1,y+2,1,LANTERN);
                p.put(3,y+2,1,POTTED_BLUE_ORCHID);
                p.across(4,y+1,-1,w-2,SPRUCE_PLANKS);
                p.put(4,y+2,-1,CARTOGRAPHY_TABLE);
                p.put(w-2,y+2,-1,LANTERN);
            }else{
                p.across(1,y+1,d-1,w-2,SPRUCE_PLANKS);
                p.put(1,y+2,d-1,LANTERN);
                p.put(w-2,y+2,d-1,POTTED_FERN);
                p.stair(2,y+1,d-2,SPRUCE_STAIRS,NORTH);
                p.box(w-1,y+1,0,w-1,y+3,1,BOOKSHELF);
                p.put(w-2,y+1,1,floor%2==0?LOOM:BARREL);
                p.put(w-2,y+2,1,LANTERN);
                p.box(0,y+1,0,1,y+1,1,floor%2==0?CARPET.white():CARPET.orange());
            }
        }
    }

    private static void staircase(Stonework p,House h){
        // One flight per floor. Start at +3, land at -2. A flight
        // overhead leaves three blocks of headroom on the flight below it.
        for(int k=0;k<h.floors()-(h.climb()?0:1);k++){
            int y=k*5;
            for(int i=0;i<h.width();i++){
                int x=h.step()+i;
                p.put(x,y,4,SPRUCE_PLANKS);
                p.box(x,y+1,4,x,y+3,4,AIR);
                for(int j=0;j<5;j++){
                    int z=3-j,top=y+1+j;
                    p.put(x,top-1,z,JOIST);
                    p.stair(x,top,z,SPRUCE_STAIRS,NORTH);
                    p.box(x,top+1,z,x,top+4,z,AIR);
                }
                p.put(x,y+5,-2,SPRUCE_PLANKS);
                p.box(x,y+6,-2,x,y+8,-2,AIR);
            }
            p.put(1-h.r(),y+3,2,LIT);
            p.put(1-h.r(),y+5,-1,LIT);
        }
    }
}
