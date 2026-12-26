package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.House;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Roof;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Theme;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Sixteen working roofs. All are approached by a fifth riser through the
 * deck, with an open landing on the west and a public table on the east.
 * Keep within the original gutter line, including hooks and weather vanes. */
final class Roofwork {
    private Roofwork(){}
    static final Block BEAM=STRIPPED_DARK_OAK_LOG,WOOD=STRIPPED_SPRUCE_LOG,DECK=SPRUCE_PLANKS;
    static final Block IRON=POLISHED_BLACKSTONE,RED=MANGROVE_PLANKS,LINEN=WOOL.white(),ROSE=DYED_TERRACOTTA.pink();

    record Palette(Block leg,Block wall,Block cap,Block glass,Block metal){}
    private static Palette colors(Theme t){
        return switch(t){
            case IRONWORKS_NW -> new Palette(IRON,BRICKS,DARK,HONEY,COPPER);
            case SCHOLARS_NE -> new Palette(BOND,WHITE,TEAL,WATERGLASS,BRASS);
            case MERCHANTS_SW -> new Palette(SMOOTH_SANDSTONE,ROSE,RED,HONEY,QUARTZ_BRICKS);
            case MARITIME_SE -> new Palette(BEAM,CALCITE,BLUE,WATERGLASS,MINT);
            default -> throw new IllegalArgumentException("Private roof outside a ward");
        };
    }

    static void draw(Stonework p,House h){
        int d=h.d();
        var a=colors(h.theme());
        boolean terrace=switch(h.theme()){
            case IRONWORKS_NW -> h.roof()==Roof.CROSS;
            case SCHOLARS_NE -> h.roof()==Roof.STEPPED;
            case MERCHANTS_SW -> h.roof()==Roof.BOW;
            case MARITIME_SE -> h.roof()==Roof.CROSS || h.roof()==Roof.BOW;
            default -> false;
        };
        p.frame(-7,1,-d,7,d,a.leg);
        p.frame(-7,0,-d,7,d,a.metal);
        for(int s:SIDES){
            for(int t:SIDES){
                p.post(7*s,2,d*t,terrace?2:5,a.leg);
                p.put(7*s,2,d*t,GOLD);
                if(terrace)p.put(7*s,3,d*t,LANTERN);
            }
            if(terrace){
                p.along(7*s,2,1-d,d-1,DARK_OAK_FENCE);
                p.across(-6,2,s*d,6,DARK_OAK_FENCE);
            }else{
                panels(p.facade(0,0,s*d,s>0?SOUTH:NORTH),7,a);
                panels(p.facade(7*s,0,0,s>0?EAST:WEST),d,a);
            }
        }
        switch(h.theme()){
            case IRONWORKS_NW -> FoundryRoof.draw(p,h.roof(),d);
            case SCHOLARS_NE -> StudyRoof.draw(p,h.roof(),d);
            case MERCHANTS_SW -> DrapersRoof.draw(p,h.roof(),d);
            case MARITIME_SE -> PilotRoof.draw(p,h.roof(),d);
            default -> throw new IllegalArgumentException();
        }
        fittings(p,h,terrace);
    }

    private static void panels(Stonework p,int r,Palette a){
        for(int x=1-r;x<r;x++){
            boolean pier=x==0 || Math.abs(x)==r-1 || Math.abs(x)==4;
            p.put(x,1,0,a.leg);
            p.post(x,2,0,4,pier?a.wall:a.glass);
            p.put(x,5,0,a.leg);
            p.put(x,1,1,a.metal);
            if(pier){
                p.post(x,2,1,4,a.leg);
                p.put(x,4,1,a.metal);
                if(x==0)p.put(x,3,0,LIT);
            }else{
                p.put(x,4,0,x%3==0?a.glass:HONEY);
                p.put(x,4,1,a.metal);
            }
        }
    }

    private static void fittings(Stonework p,House h,boolean open){
        int d=h.d();
        p.across(-5,0,-2,4,DECK);
        p.box(3,1,1,5,1,1,WOOD);
        p.put(5,2,1,LANTERN);
        p.put(3,2,1,switch(h.theme()){
            case MERCHANTS_SW -> POTTED_RED_TULIP;
            case SCHOLARS_NE -> POTTED_FERN;
            case IRONWORKS_NW -> GRINDSTONE;
            default -> POTTED_CORNFLOWER;
        });
        p.put(4,1,-1,switch(h.theme()){
            case IRONWORKS_NW -> SMITHING_TABLE;
            case SCHOLARS_NE -> CARTOGRAPHY_TABLE;
            case MARITIME_SE -> FLETCHING_TABLE;
            default -> LOOM;
        });
        for(int i=1;i<=5;i++){
            p.put(i,1,1-d,i==2?BARREL:h.theme()==Theme.SCHOLARS_NE?BOOKSHELF:
                i==4?CRAFTING_TABLE:i==1?STRIPPED_BIRCH_LOG:DECK);
            if(i%2==0)p.put(i,2,1-d,i==4?LANTERN:FLOWER_POT);
        }
        if(!open){
            p.across(-6,5,0,6,BEAM);
            p.lamp(-1,4,0,1,false);
            p.lamp(5,4,0,1,false);
        }
        // Keep the walking line, the stair head and the workbench distinct.
        p.box(-5,1,-2,2,3,-2,AIR);
        p.box(-3,1,-1,1,2,0,AIR);
        p.box(2,1,-1,3,3,0,AIR);
    }

    static void gear(Stonework p,int x,int y,int z,int r){
        ring(p,x,y,z,r,BRASS);
        for(int n=0;n<12;n++){
            double angle=n*Math.PI/6;
            ray(p,x,y,z,angle,n%2==0?0:r,r+1,n%2==0?GOLD:COPPER);
        }
        p.put(x,y,z,IRON_BLOCK);
    }

    /** Half-round side lights and two iron bands at each joint. */
    static void tube(Stonework p,int x,int z,int y,int sign){
        p.rib(x,y+1,z,x,y+5,z,WOOD);
        for(int s:SIDES){
            p.rib(x+s*2,y+1,z,x,y+4,z,BEAM);
            p.rib(x,y+1,z+2*s,x,y+4,z,BEAM);
        }
        for(int u=-2;u<=3;u++){
            int h=y+5+(u+2)/2;
            p.post(x+u*sign,h-1,z,h,u==3?GOLD:u==0?IRON:BRASS);
            if(u==3){
                p.post(x+4*sign,h-1,z,h,AZURE);
                p.post(x+u*sign,h-2,z,h+1,GOLD);
                p.along(x+u*sign,h,z-1,z+1,GOLD);
            }
        }
    }
}
