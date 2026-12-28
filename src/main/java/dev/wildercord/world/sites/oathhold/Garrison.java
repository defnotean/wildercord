package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.Map;
import java.util.HashMap;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.DyeColor;

/** An almost continuous service street. Each yard spans a 48-block
 * town frontage, with a clear cart track and a passage between plots. */
final class Garrison {
    private Garrison(){}
    static final Block TIMBER=DARK_OAK_LOG, BEAM=STRIPPED_SPRUCE_LOG;
    private record Shape(Direction side,WallCourt.Use use,int variety,boolean corner){}
    private static Shape key(WallCourt q){return new Shape(q.side().face,q.use(),q.turn(),q.corner());}
    private static class Designs {
        static final Map<Shape,CivicPlan> YARDS=compile();
        private static Map<Shape,CivicPlan> compile(){
            var yards=new HashMap<Shape,CivicPlan>();
            for(var q:WallCourt.COURTS)yards.computeIfAbsent(key(q),s->new CivicPlan(w->
                draw(w.facade(0,0,0,s.side.getOpposite()),q),true));
            return Map.copyOf(yards);
        }
    }
    static CivicPlan plan(WallCourt q){return Designs.YARDS.get(key(q));}

    static void place(OathholdCanvas c){
        if(c.clipMinLx()>-913 && c.clipMaxLx()<913 && c.clipMinLz()>-913 && c.clipMaxLz()<913)return;
        for(var q:WallCourt.COURTS){
            int x=q.x(0,21),z=q.z(0,21);
            if(!c.intersects(x-26,z-26,x+26,z+26))continue;
            plan(q).place(c,q.x(0,0),0,q.z(0,0));
            if(q.corner()){
                c.lecternBook(q.x(0,33),1,q.z(0,33),q.side().face,
                    "At the turn",q.side().road,List.of(note(q.side()),
                    "Take a small path out of the garden. The first long flight from either end of this street goes up to the beacons."));
            }else if(q.use()==WallCourt.Use.STABLE){
                for(int s:SIDES){
                    var horse=c.spawnMob(q.x(s*10,11),1,q.z(s*10,11),EntityTypes.HORSE,q.side().yaw()+180,true);
                    if(horse==null)continue;
                    horse.setCustomName(Component.literal(mare(q,s)));
                }
            }else if(q.use()==WallCourt.Use.INFIRMARY){
                for(int x0:new int[]{-7,-4,4,7})
                    c.bed(q.x(x0,9),1,q.z(x0,9),x0<0?DyeColor.WHITE:DyeColor.LIGHT_BLUE,q.side().face);
            }
        }
    }

    static String mare(WallCourt q,int s){
        String[] first={"Sun","Frost","Red","Gate","Bright","Honey","Copper","Wind","Fog","Storm","Bay","Bold"};
        String[] last={"cake","flight","lass","mane","bird","bell","step","boot","bean","mist","star","leaf","briar","cliff","stepper","sky"};
        int i=(q.along()+888)/48;
        return first[Math.floorMod(i,12)]+last[q.side().ordinal()*4+i/12]+(s>0?" the Younger":"");
    }

    private static String note(GateRoad r){
        return switch(r){
            case SOUTH -> "At the southwest corner a small flock lives under the stairs. They know the horses by their hoofbeats. When the grain cart comes they all go mad.";
            case WEST -> "At the northwest corner the armorer has left a training bow. Look carefully at the post above the target and you can trace my recovery as a marksman.";
            case NORTH -> "At the northeast corner the surgeon likes to walk the colonnade between calls. A warm bed and a glass of water have saved more watchmen than a sword.";
            case EAST -> "At the southeast corner we hear the blow of the ropewalk bell. If the wind is right we hear someone crossly asking for another turn in bed.";
        };
    }

    static Block color(int turn){return turn==0?WOOL.blue():turn==1?WOOL.red():WOOL.cyan();}
    private static void draw(Stonework p,WallCourt q){
        if(q.corner()){
            WallGardens.grove(p);
            return;
        }
        Block flag=color(q.turn());
        for(int x=-24;x<24;x++){
            for(int v=6;v<=44;v++){
                int mix=OathholdOrigin.hash(x,q.turn(),v);
                Block b=mix<22?STONE_BRICKS:mix<55?ANDESITE:POLISHED_ANDESITE;
                if(v==21 || v==28 || v==31 || v==42 || x==-21 || x==21)b=PALE;
                if(v==29 || v==30)b=mix<55?TUFF_BRICKS:DEEPSLATE_BRICKS;
                if(v==23 || v==26)b=mix<20?PALE:SMOOTH_STONE;
                p.put(x,0,v,b);
            }
        }
        for(int s:SIDES){
            int a=18*s;
            p.post(a,1,29,5,TIMBER);
            p.put(a,1,29,CHISELED_STONE_BRICKS);
            p.put(a,5,29,GOLD);
            p.across(a-2,6,29,a+2,TIMBER);
            for(int m:SIDES){
                p.corbel(a+m,5,29,SPRUCE_STAIRS,m>0?WEST:EAST);
                p.lamp(a+m*2,5,29,1,false);
            }
            p.put(a,7,29,POLISHED_BLACKSTONE_WALL);
            for(int j=-4;j<=4;j++){
                int x=s*(11+j);
                p.put(x,0,30,GRASS_BLOCK);
                if(Math.abs(j)%2==1)p.put(x,1,30,q.turn()==1?POPPY:ALLIUM);
                else p.leaf(x,1,30,j%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                if(j==-4 || j==4){
                    p.put(x,1,30,SMOOTH_SANDSTONE);
                    p.put(x,2,30,LANTERN);
                }
            }
        }
        switch(q.use()){
            case STAIRS -> stairs(p,flag);
            case STABLE -> Remounts.stable(p,flag);
            case ARMORER -> Remounts.armorer(p,flag);
            case MESS -> Remounts.hall(p,flag,false);
            case BOWYER -> Remounts.range(p,flag);
            case INFIRMARY -> Remounts.hall(p,flag,true);
            case ORCHARD -> WallGardens.orchard(p,flag);
        }
        WallGardens.verge(p,q);
        VergeStalls.draw(p,q);
    }

    private static void stairs(Stonework p,Block flag){
        p.box(7,0,5,17,20,14,ASHLAR);
        p.box(7,20,3,17,20,15,BOND);
        p.box(7,21,3,17,25,15,AIR);
        p.across(7,21,15,17,IRON_BARS);
        p.along(17,21,4,15,IRON_BARS);
        p.box(8,1,6,16,8,14,AIR);
        p.box(8,11,6,16,16,15,AIR);
        for(int u=-13;u<=6;u++){
            int y=u+14;
            p.box(u,0,7,u,y-1,14,LOW);
            for(int v=7;v<=14;v++){
                p.stair(u,y,v,v==14 || v==7?QUARTZ_STAIRS:POLISHED_DIORITE_STAIRS,EAST);
                if(v==7 || v==14){
                    p.put(u,y+1,v,BOND);
                    if(y%5==0){
                        p.put(u,y+2,v,GOLD);
                        p.put(u,y+3,v,LANTERN);
                    }else p.put(u,y+2,v,IRON_BARS);
                }
            }
        }
        p.box(-2,1,8,11,9,14,AIR);
        for(int center:new int[]{3,12}){
            var a=p.facade(center,0,14,SOUTH);
            mould(a,0,1,0,4,5,4,BOND);
            mould(a,0,1,1,5,5,5,PALE);
            a.put(0,10,1,CHISELED_QUARTZ_BLOCK);
            a.box(-3,1,-5,3,4,-5,BOOKSHELF);
            a.across(-2,1,-4,2,SPRUCE_PLANKS);
            a.put(0,1,-4,center==3?LOOM:CARTOGRAPHY_TABLE);
            a.put(2,2,-4,LANTERN);
            a.put(3,1,-2,BARREL);
            a.lamp(0,9,-2,2,false);
        }
        for(int x:new int[]{-2,8,17}){
            p.post(x,1,15,10,QUARTZ_PILLAR);
            p.put(x,1,15,LOW);
            p.put(x,8,15,BRASS);
            p.corbel(x,8,16,QUARTZ_STAIRS,NORTH);
            p.lamp(x,7,16,2,false);
        }
        p.across(7,10,15,17,PALE);
        p.box(7,11,15,17,12,15,IRON_BARS);
        p.box(7,17,14,17,19,15,BOND);
        for(int x:new int[]{8,12,16}){
            p.post(x,11,15,18,QUARTZ_PILLAR);
            p.put(x,16,15,GOLD);
            p.along(x,17,5,15,TIMBER);
        }
        // Turn south off the tenth tread onto a gallery above the
        // two shops. A break in the rail leads into the upper room.
        p.box(-5,10,15,17,10,18,PALE);
        p.across(-5,11,18,17,IRON_BARS);
        p.along(-5,11,15,18,IRON_BARS);
        p.along(17,11,15,18,IRON_BARS);
        p.post(-4,11,14,14,AIR);
        p.box(9,11,15,10,14,15,AIR);
        p.box(9,11,6,15,14,6,BOOKSHELF);
        p.across(10,11,8,14,SPRUCE_PLANKS);
        p.put(10,12,8,LANTERN);
        p.put(13,12,8,POTTED_FERN);
        p.stair(11,11,9,SPRUCE_STAIRS,SOUTH);
        p.stair(13,11,9,SPRUCE_STAIRS,SOUTH);
        p.put(15,11,9,LECTERN);
        for(int j:new int[]{-2,8,17}){
            p.put(j,9,15,QUARTZ_PILLAR);
            p.corbel(j,9,16,QUARTZ_STAIRS,NORTH);
            p.put(j,11,18,BOND);
            p.put(j,12,18,LANTERN);
        }
        p.across(7,19,16,17,PALE);
        banner(p,12,18,16,2,8,flag);
        for(int x:new int[]{7,17}){
            p.post(x,20,15,22,CHISELED_QUARTZ_BLOCK);
            p.put(x,23,15,LANTERN);
        }
    }
}
