package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;
import java.util.Map;
import java.util.HashMap;

/** Each tower has an ammunition room, records, a through walk,
 * two more flights of stairs and a lantern visible from the water. */
final class BeaconTower {
    private BeaconTower(){}
    private record Shape(GateRoad road,boolean outer,boolean corner,boolean high){}
    private static final Map<Shape,CivicPlan> TOWERS=plans();
    private static Shape shape(BeaconPost t){return new Shape(t.road(),t.outer(),t.corner(),t.high());}
    private static Map<Shape,CivicPlan> plans(){
        var map=new HashMap<Shape,CivicPlan>();
        for(var t:BeaconPost.TOWERS)map.computeIfAbsent(shape(t),k->
            new CivicPlan(w->draw(w.facade(0,0,0,t.road().face),t),true));
        return Map.copyOf(map);
    }

    static CivicPlan plan(BeaconPost t){return TOWERS.get(shape(t));}

    static void place(OathholdCanvas c,boolean outer){
        for(var t:BeaconPost.TOWERS){
            if(t.outer()!=outer)continue;
            int x=t.x(0,0),z=t.z(0,0);
            if(!c.intersects(x-13,z-13,x+13,z+13))continue;
            plan(t).place(c,x,0,z);
            if(t.corner())c.lecternBook(t.x(-4,-1),outer?14:13,t.z(-4,-1),
                t.road().face.getCounterClockWise(),(outer?"Outer ":"Inner ")+t.road().badge,
                "The corner books",List.of(lesson(t),watch(t)));
        }
    }

    private static String lesson(BeaconPost t){
        return switch(t.road()){
            case SOUTH -> t.outer()?
                "On a frost night count the kitchen chimneys. See the last one still smoking? That is the best bread in the west of the city.":
                "When you have the lower watch, send the dry kindling to the market children. They go down the long way for it otherwise.";
            case WEST -> t.outer()?
                "No gongs during a bout. The time I tried it, three men took off their helmets and the fourth did not.":
                "I know three sword schools from the sound alone. The best I ever heard was a silent one. She took the watchman's spear without waking him.";
            case NORTH -> t.outer()?
                "The first light in the east is ours. Never claim the sun until the keeper at the mouth of the harbor has seen it too.":
                "An hour before dawn the upper library glows green. It is all those little glass panes. Open the shutter if you doubt me.";
            case EAST -> t.outer()?
                "Bring string. In fog the lamps are lost, but the boats can trail a line along the wall. Knots mean the distance to the south arch.":
                "From here the Guild is a copper dome. Watch the pigeons when a courier comes home. Half of them follow the smell of his lunch.";
        };
    }

    private static String watch(BeaconPost t){
        return t.outer()?"Last watch passes along the wall to the next gate. Take the stairs up two more flights if you want to see the lamp.":
            "At the parapet step out into the open. Follow the wall around the corner. Every guardian on this ring has a matching one across the water.";
    }

    private static void draw(Stonework p,BeaconPost t){
        int h=t.walk(),light=t.light();
        for(int y=-7;y<=0;y++)base(p,0,y,0,9,9,4,y==0?PALE:LOW);
        for(int y=1;y<=light;y++){
            base(p,0,y,0,8,8,4,AIR);
            Block body=y<6?DARK:t.outer()?ASHLAR:BOND;
            if(y==6 || y==h-2 || y==h+6 || y==light-2)body=PALE;
            octagon(p,0,y,0,8,1,body);
        }
        for(int y:new int[]{6,h-2,h,light-2,light-1}){
            octagon(p,0,y,0,9,1,y==h?WHITE:y==light-2?DARK:PALE);
        }
        for(var face:FACES){
            var a=p.facade(0,0,0,face);
            exterior(a,h,light,t);
        }
        for(int sx:SIDES)for(int sz:SIDES){
            p.post(sx*6,0,sz*6,light-2,BOND);
            p.post(sx*7,2,sz*6,h-3,LOW);
            p.post(sx*6,2,sz*7,h-3,LOW);
            p.put(sx*6,h+1,sz*6,BRASS);
            p.put(sx*6,light-3,sz*7,GOLD);
        }
        int[] floor=t.outer()?new int[]{0,6,13,h,27,light}:new int[]{0,6,12,h,23,light};
        for(int y:floor){
            base(p,0,y,0,7,7,3,y==h?PALE:SPRUCE_PLANKS);
            p.across(-6,y,0,6,y==h?BOND:STRIPPED_DARK_OAK_WOOD);
            if(y!=light)fit(p,y,y==h,t);
        }
        lantern(p.facade(0,light,0,SOUTH),t);
        for(int i=1;i<floor.length;i++)flight(p,floor[i-1],floor[i],(i&1)==1?1:-1);
        // The wall turns left at the corner. Exposed faces stay glazed.
        open(p.facade(0,h,0,WEST),false);
        open(p.facade(0,h,0,t.corner()?NORTH:EAST),t.corner());
        if(t.corner()){
            p.box(-10,0,-7,-4,0,-5,ASHLAR);
            p.box(-10,1,-7,-4,4,-5,AIR);
            p.box(-5,1,-5,-4,4,-2,AIR);
        }else if(t.high()){
            p.box(-2,16,-12,2,16,-8,PALE);
            p.box(-2,17,-12,2,22,-7,AIR);
            for(int x=-2;x<=2;x++)p.stair(x,17,-8,QUARTZ_STAIRS,SOUTH);
            p.box(-2,17,-7,2,17,-6,PALE);
        }else open(p.facade(0,0,0,NORTH),false);
    }

    private static void open(Stonework a,boolean inside){
        a.box(-2,0,6,2,0,10,PALE);
        a.box(-2,1,6,2,5,10,AIR);
        a.corbel(-2,5,8,QUARTZ_STAIRS,WEST);
        a.corbel(2,5,8,QUARTZ_STAIRS,EAST);
        // A level cap over the last flight leaves two clear blocks
        // below it and a path into the perpendicular curtain.
        if(inside){
            a.box(1,0,3,3,0,6,PALE);
            a.box(1,1,3,3,4,6,AIR);
        }
    }

    private static void exterior(Stonework a,int h,int light,BeaconPost t){
        // Project the footing into the water and step it back as it rises.
        for(int s:SIDES){
            int x=4*s;
            a.box(x-1,-6,8,x+1,5,10,DARK);
            a.box(x-1,6,8,x+1,10,9,LOW);
            for(int j=-1;j<=1;j++){
                a.stair(x+j,6,10,DEEPSLATE_TILE_STAIRS,NORTH);
                a.stair(x+j,11,9,STONE_BRICK_STAIRS,NORTH);
            }
            a.post(x,11,8,h-1,PALE);
            a.post(x,12,9,h-1,BOND);
            a.post(x,h+1,9,light-2,QUARTZ_PILLAR);
            a.put(x,h+1,9,GOLD);
            a.put(x,light-4,9,BRASS);
            a.corbel(x,light-3,10,QUARTZ_STAIRS,NORTH);
            a.corbel(x,light-2,11,QUARTZ_STAIRS,NORTH);
            a.put(x,light-1,11,BOND);
            if(t.outer()){
                a.post(x,h-3,10,h-1,MID);
                a.put(x,h,10,LIT);
                a.stair(x,h+1,10,POLISHED_DIORITE_STAIRS,NORTH);
            }
        }
        a.across(-4,h,8,4,WHITE);
        for(int i=-2;i<=2;i+=2){
            a.post(i,7,8,9,STAINED_GLASS.gray());
            a.post(i,7,9,9,IRON_BARS);
            a.put(i,10,9,PALE);
        }
        lancet(a,0,h-7,8,2,2,2,PEARL,HONEY);
        int pane=light-h-8;
        lancet(a,0,h+2,8,3,Math.max(2,pane),3,AZURE,LIT);
        a.put(0,h+3,8,LIT);
        a.across(-4,light-2,9,4,DARK);
        a.across(-5,light-1,10,5,BOND);
        for(int x=-2;x<=2;x+=2){
            a.corbel(x,light-2,10,QUARTZ_STAIRS,NORTH);
            a.put(x,light-1,10,CHISELED_QUARTZ_BLOCK);
        }
    }

    private static void flight(Stonework a,int from,int to,int dir){
        for(int i=1;i<=to-from;i++){
            int x=dir*(i+3-(to-from));
            for(int w:new int[]{4,5}){
                int z=-dir*w;
                a.put(x,from+i-1,z,DARK_OAK_PLANKS);
                a.stair(x,from+i,z,SPRUCE_STAIRS,dir>0?EAST:WEST);
                a.post(x,from+i+1,z,from+i+4,AIR);
            }
        }
        for(int i=-3;i<=3;i++){
            a.put(i,from,-dir*6,DARK_OAK_PLANKS);
            if(i==-1 || i==2)a.put(i,from+1,-dir*6,LANTERN);
        }
    }

    private static void fit(Stonework a,int floor,boolean walk,BeaconPost t){
        var p=a.facade(0,floor,0,SOUTH);
        int beam=floor+5<t.light()?4:3;
        p.across(-6,beam,0,6,STRIPPED_SPRUCE_LOG);
        p.post(0,beam+1,0,t.outer()?6:5,STRIPPED_SPRUCE_LOG);
        p.put(0,beam,0,LIT);
        if(walk){
            p.across(-2,1,2,2,STRIPPED_DARK_OAK_WOOD);
            p.put(-2,2,2,LANTERN);
            p.put(0,1,2,CARTOGRAPHY_TABLE);
            p.put(2,1,2,SMITHING_TABLE);
            return;
        }
        for(int s:SIDES){
            if(t.corner() && s<0 && floor==0)continue;
            int x=s*6;
            p.box(x,1,-3,x,3,3,floor==0?DARK_OAK_PLANKS:BOOKSHELF);
            p.along(x-s,1,-1,2,STRIPPED_DARK_OAK_LOG);
            p.put(x-s,2,-1,LANTERN);
            p.put(x-s,2,2,POTTED_FERN);
            p.put(x-s,1,-2,floor==0?BARREL:CRAFTING_TABLE);
        }
        if(floor==0){
            p.across(-2,1,1,2,BARREL);
            p.put(0,2,1,ANVIL);
            p.put(-2,2,1,LANTERN);
            p.put(2,2,1,GRINDSTONE);
        }else{
            p.across(-2,1,2,1,SPRUCE_PLANKS);
            p.put(0,2,2,LANTERN);
            p.put(-2,2,2,FLOWER_POT);
            p.stair(-1,1,1,SPRUCE_STAIRS,NORTH);
            p.stair(1,1,1,SPRUCE_STAIRS,NORTH);
        }
    }

    private static void lantern(Stonework p,BeaconPost t){
        base(p,0,0,0,11,11,6,BOND);
        base(p,0,0,0,9,9,5,WHITE);
        octagon(p,0,1,0,10,1,IRON_BARS);
        octagon(p,0,1,0,7,1,t.outer()?MINT:SKY);
        octagon(p,0,2,0,7,8,HONEY);
        for(int s:SIDES)for(int k:SIDES){
            p.post(5*s,1,5*k,10,QUARTZ_PILLAR);
            p.put(5*s,8,5*k,GOLD);
            p.post(7*s,1,7*k,3,CHISELED_QUARTZ_BLOCK);
            p.put(7*s,4,7*k,LANTERN);
        }
        for(Direction d:FACES){
            var a=p.facade(0,0,0,d);
            for(int s:SIDES){
                int x=3*s;
                a.post(x,1,7,10,QUARTZ_PILLAR);
                a.post(x,1,8,9,BOND);
                a.put(x,8,8,BRASS);
                a.corbel(x,9,9,QUARTZ_STAIRS,NORTH);
                a.put(x,10,9,PALE);
                a.put(x,1,10,GOLD);
                a.put(x,2,10,LANTERN);
            }
            for(int x=-2;x<=2;x++){
                a.post(x,2,7,9,x%2==0?FIREGLASS:HONEY);
                a.post(x,3+Math.abs(x),7,8-Math.abs(x),LIT);
            }
            a.rib(-2,3,8,2,7,8,SPRUCE_FENCE);
            a.rib(2,3,8,-2,7,8,SPRUCE_FENCE);
            a.across(-3,10,8,3,BOND);
        }
        p.box(-1,1,-1,1,2,1,LOW);
        p.post(0,3,0,9,GLOWSTONE);
        for(int i=2;i<=8;i+=3)base(p,0,i,0,2,2,1,GOLD);
        for(int s:SIDES){
            p.post(s,3,0,7,LIT);
            p.post(0,3,s,7,LIT);
        }
        base(p,0,10,0,10,10,5,DARK);
        octagon(p,0,10,0,10,1,BRASS);
        needle(p,0,11,0,10,t.corner()?17:12,t.outer()?TEAL:BLUE,t.outer()?MINT:SKY);
        int top=t.corner()?32:27;
        p.post(0,top-1,0,top+4,GOLD);
        p.across(-2,top+1,0,2,GOLD);
        p.along(0,top+1,-2,2,GOLD);
        p.put(0,top+1,0,LIT);
    }
}
