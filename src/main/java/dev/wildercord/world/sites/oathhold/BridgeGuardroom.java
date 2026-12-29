package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/**
 * A vaulted gallery for each shift, with the seven central road tiles
 * open even beside the widest tower. Stairs run up one edge of the
 * carriageway. Every fitting, including half a bed, belongs to its clip.
 */
final class BridgeGuardroom {
    private final OathholdCanvas city;
    private final GarrisonRoll.Site row;
    private final int team;
    private final Block wall,roof,inlay,brass,wood;
    private final DyeColor dye;
    private final boolean outside;

    static void place(OathholdCanvas c){
        for(int i=0;i<GarrisonRoll.HOUSES.size();i++){
            var row=GarrisonRoll.HOUSES.get(i);
            var center=row.at(0,0,-2);
            int x=center.getX(),z=center.getZ();
            if(c.intersects(x-7,z-7,x+7,z+7))
                new BridgeGuardroom(c,row,i).build();
        }
    }

    private BridgeGuardroom(OathholdCanvas c,GarrisonRoll.Site site,int id){
        city=c;row=site;team=id;outside=id>=4;
        wall=outside?POLISHED_TUFF:QUARTZ_BRICKS;
        roof=switch(site.road()){
            case SOUTH->outside?POLISHED_DEEPSLATE:BRICKS;
            case WEST->DEEPSLATE_TILES;
            case NORTH->PRISMARINE_BRICKS;
            case EAST->CUT_COPPER.waxed().weathered();
        };
        dye=switch(site.road()){
            case SOUTH->DyeColor.RED;
            case WEST->DyeColor.BLUE;
            case NORTH->DyeColor.GREEN;
            case EAST->DyeColor.CYAN;
        };
        inlay=DYED_TERRACOTTA.pick(dye);
        brass=outside?RAW_GOLD_BLOCK:GOLD_BLOCK;
        wood=outside?STRIPPED_SPRUCE_LOG:STRIPPED_DARK_OAK_LOG;
    }
    private void put(int u,int h,int v,BlockState state){
        var b=row.at(u,h,v);
        city.set(b.getX(),b.getY(),b.getZ(),state);
    }
    private void put(int u,int h,int v,Block block){put(u,h,v,block.defaultBlockState());}
    private void timber(int u,int h,int v){
        put(u,h,v,h==8 || h==11?brass:wood);
    }
    private void build(){
        Direction front=row.forward();
        // Two open lancets facing the nearest checkpoint.
        for(int end:new int[]{-4,4}){
            for(int u=-5;u<=5;u++){
                int a=abs(u);
                if(u==5)for(int h=0;h<=6;h++)
                    put(u,h,end,h==0 || h==4?CHISELED_TUFF_BRICKS:h==1?POLISHED_TUFF:TUFF_BRICKS);
                if(u>1 && u<5){
                    int spring=9-a;
                    for(int h=spring;h<=6;h++)
                        put(u,h,end,h==spring?OathholdCanvas.stair(STONE_BRICK_STAIRS,row.across(),true):wall.defaultBlockState());
                }
                if(u<=-2 && u>=-3)put(u,6,end,OathholdCanvas.stair(STONE_BRICK_STAIRS,row.across().getOpposite(),true));
                if(a<2)put(u,6,end,u==0?brass:CHISELED_QUARTZ_BLOCK);
            }
        }
        for(int h=0;h<8;h++){
            int v=-8+h;
            for(int u=-5;u<=-4;u++){
                for(int y=0;y<h;y++)
                    put(u,y,v,y==h-1?CHISELED_STONE_BRICKS:y<2?TUFF_BRICKS:POLISHED_ANDESITE);
                put(u,h,v,OathholdCanvas.stair(STONE_BRICK_STAIRS,front,false));
            }
            if(h<7)put(-5,h+1,v,h==0 || h==6?CHISELED_TUFF_BRICKS:wall);
            if(h==0 || h==6)put(-5,h+2,v,LANTERN);
        }
        for(int v=-4;v<=4;v++)for(int u=-5;u<=5;u++){
            int a=abs(u),b=abs(v);
            if(v<0 && u<=-4){
                // Unbroken headroom from the steps into the gallery.
                if(u==-5)for(int h=8;h<=11;h++)timber(u,h,v);
                continue;
            }
            if(a==5 || b==4 || v==0)put(u,6,v,u==0 && v==0?OCHRE_FROGLIGHT:wood);
            put(u,7,v,a==5 || b==4?POLISHED_ANDESITE:v==0?BIRCH_PLANKS:SPRUCE_PLANKS);
            if(a!=5 && b!=4)continue;
            boolean post=a==5 && (b==4 || b==0) || b==4 && (a==0 || a==3);
            if(post){
                for(int h=8;h<=11;h++)timber(u,h,v);
            }else{
                put(u,8,v,a==4?wood:wall);
                put(u,11,v,wall);
                // Open shutters on the inward face, glazed on the windward side.
                if(v*row.flow()>0 || a==5){
                    put(u,9,v,GLASS);
                    put(u,10,v,GLASS);
                }else put(u,10,v,OathholdCanvas.slab(DARK_OAK_SLAB,true));
            }
        }
        for(int v=-4;v<=4;v++){
            for(int u=-5;u<=5;u++){
                int elevation=12+(outside?(5-abs(u))/2:(4-abs(v))/2);
                for(int h=12;h<elevation;h++){
                    if(abs(v)==4 || abs(u)==5)put(u,h,v,h==13 && u==0?OCHRE_FROGLIGHT:wall);
                }
                put(u,elevation,v,roof);
                if(outside?u==0:v==0)put(u,elevation+1,v,abs(u)+abs(v)>=4?brass:roof);
                if(abs(v)==4 && (abs(u)==3 || u==0)){
                    put(u,elevation+1,v,abs(u)==3?wood:brass);
                    put(u,elevation+2,v,abs(u)==3?LANTERN:OCHRE_FROGLIGHT);
                }
            }
        }
        for(int u:new int[]{-2,2})for(int v:new int[]{-3,3}){
            put(u,11,v,wood);
            if(v==3)put(u,10,v,OathholdCanvas.HANGING_LANTERN);
        }
        for(int v:new int[]{-4,4}){
            for(int u:new int[]{-3,3}){
                for(int h=5;h<=9;h++)put(u,h,v,h==5?brass:h==7?OCHRE_FROGLIGHT:inlay);
                put(u,4,v,OathholdCanvas.HANGING_LANTERN);
            }
        }
        quarters();
    }

    private void quarters(){
        int[] names=GarrisonRoll.GROUPS[team];
        var pages=new ArrayList<String>();
        pages.add(row.name()+"\n"+row.road().road+"\n\n"+row.bell());
        StringBuilder roll=new StringBuilder("Relief book\n");
        for(int i=0;i<4;i++){
            int u=row.pillow(i);
            if(i<names.length){
                var post=GarrisonRoll.ALL.get(names[i]);
                var foot=row.at(u,8,2);
                city.bed(foot.getX(),foot.getY(),foot.getZ(),dye,row.forward());
                roll.append("\n").append(CityHours.clock(post.arrival())).append("   ").append(post.name());
            }else{
                put(u,8,3,BARREL);
                put(u,9,3,FLOWER_POT);
            }
            put(u+1,8,3,SPRUCE_PLANKS);
            put(u+1,9,3,i%2==0?BOOKSHELF:LANTERN);
        }
        pages.add(roll.toString());
        // Four clear places at the counter, and a notch to let a
        // returning patrol step aside for someone coming upstairs.
        for(int i=-2;i<=3;i++)put(i,8,-3,i==3?SMOKER:i==0?BARREL:STRIPPED_OAK_LOG);
        var local=row.at(0,8,-3);
        if(city.inClip(local.getX(),local.getY(),local.getZ())){
            var wp=new net.minecraft.core.BlockPos(city.wx(local.getX()),city.wy(local.getY()),city.wz(local.getZ()));
            if(city.level().getBlockEntity(wp) instanceof net.minecraft.world.level.block.entity.BarrelBlockEntity supplies
                    && supplies.isEmpty()){
                supplies.setItem(0,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD,names.length*4));
                supplies.setItem(1,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COOKED_COD,names.length*3));
                supplies.setChanged();
            }
        }
        for(int i=-1;i<=2;i++)if(i!=0)put(i,9,-3,CARPET.pick(dye));
        put(3,9,-3,CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT,false));
        put(-2,9,-3,LANTERN);
        put(4,8,0,CRAFTING_TABLE);
        put(4,9,0,FLOWER_POT);
        put(4,8,2,BOOKSHELF);
        put(4,9,2,LANTERN);
        var log=row.at(3,8,0);
        city.lecternBook(log.getX(),log.getY(),log.getZ(),row.across().getOpposite(),row.name(),
            GarrisonRoll.ALL.get(names[0]).name(),List.copyOf(pages));
    }
}
