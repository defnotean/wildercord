package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import dev.wildercord.aura.world.AuraWorld;
import java.util.EnumMap;
import java.util.List;

/** All eight gatehouses. Every join, including both bridge landings,
 * belongs to the plan. A clip that misses the center still gets its
 * section of roof, tower or causeway. */
final class CityGates {
    private CityGates(){}
    private static final EnumMap<GateRoad,CivicPlan> OUTSIDE=plans(true),INSIDE=plans(false);

    private static EnumMap<GateRoad,CivicPlan> plans(boolean outer){
        var map=new EnumMap<GateRoad,CivicPlan>(GateRoad.class);
        for(var road:GateRoad.values()){
            map.put(road,new CivicPlan(w->draw(w.facade(0,0,0,road.face),road,outer),true));
        }
        return map;
    }

    static CivicPlan plan(GateRoad road,boolean outer){
        return (outer?OUTSIDE:INSIDE).get(road);
    }

    static void place(OathholdCanvas c,boolean outer){
        int r=outer?GateRoad.OUTER:GateRoad.INNER;
        for(var w:GateRoad.values()){
            int x=w.x(0,r),z=w.z(0,r);
            if(!c.intersects(x-34,z-34,x+34,z+34))continue;
            plan(w,outer).place(c,x,0,z);
            if(w==GateRoad.SOUTH || w==GateRoad.NORTH){
                c.chest(-15,2,z,EAST,OathholdSites.LOOT_ARMORY,z*13L);
                c.chest(15,2,z,WEST,OathholdSites.LOOT_ARMORY,z*17L);
            }
            if(w==GateRoad.SOUTH){
                c.spawnMob(-5,outer?2:6,r+18,AuraWorld.OATHBOUND_HALBERDIER,0F,true);
                c.spawnMob(5,outer?2:6,r+18,AuraWorld.OATHBOUND_BASTION,0F,true);
            }
            c.lecternBook(w.x(-17,r+2),2,w.z(-17,r+2),w.face.getOpposite(),
                w.badge+(outer?" Watch":" Passage"),"The gate book",List.of(ledger(w,outer),route(w,outer)));
        }
    }

    private static String ledger(GateRoad side,boolean outer){
        return switch(side){
            case SOUTH -> outer?
                "Two carts through before the sun. Both empty. The drivers asked if six hours of wages would cover a whole day at the Exchange. I wrote down their names.":
                "I saw the clock hand go round, and round again. The sun on the bridge stayed in the shade. It ought to have been shining in my eyes.";
            case WEST -> outer?
                "The champion left her wreath here in a clay pot. Said I could keep it if I watched the boy until she came back. She came back with his mother.":
                "Five ribbons returned from the lists. The red one smells of smoke. A girl at the forge told me whose hands had tied it.";
            case EAST -> outer?
                "I looked down from the bridge. Two lanterns were burning on the same bank, one high and one low. Somebody had turned a green glass around.":
                "A man in a grey coat passed me with a new book under his arm. It was raining. He held the book close and took every drop on his bare head.";
            case NORTH -> outer?
                "The abbey rang while we were still eating our night supper. Nobody here admits to jumping. There is a very good outline of me in soup on the ceiling.":
                "The girl who rang the bell came up these steps in stocking feet. I gave her dry ones out of the watch chest. I kept her wet ones by the fire for a week.";
        };
    }

    private static String route(GateRoad side,boolean outer){
        if(outer)return switch(side){
            case SOUTH -> "Follow Clock Road to the Exchange. The square splits around the great clock, with the inner bridge beyond it.";
            case WEST -> "Follow Lists Road for the arena. Speak to the promoter before you take a seat. The two flanking walks carry on into town.";
            case EAST -> "Stay on the raised pier through the fleet. Head north at the Admiralty for the baths or south for the shipwrights.";
            case NORTH -> "Follow Abbey Road. The bell towers stand on the far side of the ring canal. Leave the choir by the south gate for the palace.";
        };
        return switch(side){
            case SOUTH -> "At the fountain take the right bank for the Guild. The market is on the left. Walk straight on for the palace steps.";
            case WEST -> "Under the aqueduct you can reach the forge to the south. To visit the barracks, take the northern stairs.";
            case EAST -> "Follow the paving to the canal. The street to your left leads to the Guild. Turn right to climb to the library.";
            case NORTH -> "These fifteen steps take you up to the palace. Go left for the great glass roof. Keep going east for the library.";
        };
    }

    private static void draw(Stonework p,GateRoad side,boolean outer){
        boolean high=!outer && side==GateRoad.NORTH;
        bridge(p,outer);
        lintel(p,side,outer);
        for(int s:SIDES){
            var a=p.facade(19*s,0,0,SOUTH);
            tower(a,s,side,outer);
            if(!outer)GateGuardians.warden(p.facade(14*s,4,16,SOUTH),s);
            else chain(p,s);
        }
        alley(p,high);
        for(int s:SIDES)stairs(p,s,outer);
        GateFloor.place(p,side,outer);
    }

    private static void bridge(Stonework p,boolean outer){
        if(!outer){
            palaceBridge(p);
            return;
        }
        int end=30;
        for(int v=1;v<=end;v++){
            int w=10;
            p.across(-w,0,v,w,LOW);
            p.across(-w,1,v,w,STRIPPED_SPRUCE_WOOD);
            for(int s:SIDES){
                for(int k=0;k<3;k++)p.put((1+2*k)*s,1,v,v%6==0?DARK_OAK_WOOD:OAK_PLANKS);
                p.put(4*s,1,v,STRIPPED_DARK_OAK_WOOD);
                p.put(s*7,1,v,ASHLAR);
                p.put(s*6,1,v,v%5==0?LIT:BRASS);
                if(v<7)continue;
                int x=9*s;
                boolean post=v%5==0 || v==end-2;
                p.across(x-1,1,v,x+1,BOND);
                p.put(x,2,v,post?CHISELED_QUARTZ_BLOCK:QUARTZ_PILLAR);
                p.put(x,3,v,post?BRASS:POLISHED_DIORITE_SLAB);
                if(post){
                    p.post(x,-6,v,0,ASHLAR);
                    p.rib(x,0,v,x,-2,v-2,MID);
                    p.put(x,4,v,LANTERN);
                }
                if(v==end-1){
                    p.box(x-1,-6,v-1,x+1,2,v,LOW);
                    p.box(x-1,3,v-1,x+1,3,v,WHITE);
                    p.put(x,4,v,GOLD);
                    p.put(x,5,v,LIT);
                    p.put(x,6,v,DARK);
                }
            }
        }
        for(int u=-7;u<=7;u++)p.stair(u,1,end,SPRUCE_STAIRS,NORTH);
    }

    /** Carry the avenue over the water. The dry road in the terrain
     * plan runs right across the moat, so cut a real opening below it.
     * Keep a six-wide clear course under both the deck and the wardens. */
    private static void palaceBridge(Stonework p){
        for(int v=7;v<=24;v++){
            int y=Math.min(5,Math.min(v-5,25-v));
            boolean stair=v<=10 || v>=20;
            int width=v>=10 && v<=20?18:10;
            p.box(-width,-6,v,width,y-1,v,LOW);
            if(width==18){
                if(v>=11 && v<=18){
                    p.box(-width,-5,v,width,-1,v,WATER);
                    int top=v==11 || v==18?2:3;
                    p.box(-width,0,v,width,top,v,AIR);
                    p.across(-width,top+1,v,width,ASHLAR);
                    for(int u=-18;u<=18;u+=6){
                        p.put(u,top+1,v,v==14 || v==15?SEA_LANTERN:PALE);
                    }
                }else{
                    p.box(-width,0,v,width,y-1,v,MID);
                }
                p.across(-width,y,v,width,BOND);
                for(int s:SIDES){
                    p.put(s*18,y,v,GOLD);
                    if(v==10 || v==19){
                        p.post(s*18,-5,v,y-1,PALE);
                        p.put(s*18,1,v,CHISELED_QUARTZ_BLOCK);
                        p.put(s*18,2,v,SEA_LANTERN);
                    }
                }
            }
            for(int u=-7;u<=7;u++){
                if(stair)p.stair(u,y,v,Math.abs(u)==6?POLISHED_ANDESITE_STAIRS:QUARTZ_STAIRS,
                    v<=10?SOUTH:NORTH);
                else p.put(u,y,v,Math.abs(u)==6?BRASS:PALE);
            }
            for(int s:SIDES){
                int x=s*9;
                boolean post=v==10 || v==19 || v==23;
                p.across(x-1,y,v,x+1,BOND);
                p.put(x,y+1,v,post?CHISELED_QUARTZ_BLOCK:QUARTZ_PILLAR);
                p.put(x,y+2,v,post?GOLD:POLISHED_DIORITE_SLAB);
                if(post)p.put(x,y+3,v,SOUL_LANTERN);
            }
        }
        for(int x=-5;x<=5;x++)for(int v=-4;v<=4;v++){
            int d=Math.abs(x)+Math.abs(v);
            boolean ray=x==0 || v==0 || Math.abs(x)==Math.abs(v);
            if(d<=5)p.put(x,5,15+v,ray?(d==0?LIT:GOLD):BLUE);
        }
    }

    private static void chain(Stonework p,int s){
        p.rib(s*10,23,8,s*9,4,24,POLISHED_BLACKSTONE);
        for(int k=0;k<=8;k++){
            int x=s*(k<4?10:9);
            p.post(x,21-2*k,8+2*k,23-2*k,CHISELED_POLISHED_BLACKSTONE);
        }
        p.post(s*9,-6,24,7,LOW);
        p.put(s*9,4,24,GOLD);
        for(int v:new int[]{11,26}){
            p.post(s*11,-6,v,12,STRIPPED_DARK_OAK_LOG);
            p.put(s*11,13,v,LIT);
            p.put(s*11,14,v,END_ROD);
            var a=p.facade(11*s,0,v,SOUTH);
            banner(a,2*s,11,0,2,8,BLUE);
        }
    }

    private static void lintel(Stonework p,GateRoad side,boolean outer){
        p.box(-13,-5,-6,13,0,6,LOW);
        p.box(-12,1,-6,12,24,6,outer?ASHLAR:BOND);
        p.box(-12,25,-6,12,38,6,BOND);
        p.box(-11,26,-5,11,37,5,AIR);
        for(int u=-12;u<=12;u++){
            int top=11+profile(u,10,11);
            if(Math.abs(u)>9)continue;
            p.box(u,1,-6,u,top,6,AIR);
            if(outer){
                p.post(u,Math.abs(u)%3==1?13:14,0,top+1,IRON_BARS);
                if(Math.abs(u)%3==1)p.put(u,13,0,DARK);
            }
        }
        for(int v=-6;v<=6;v++)mould(p,0,1,v,10,10,11,v%3==0?MID:PALE);
        for(int d:SIDES){
            var a=p.facade(0,0,0,d>0?SOUTH:NORTH);
            mould(a,0,1,7,10,10,11,WHITE);
            mould(a,0,1,7,11,11,11,outer?MID:GOLD);
            mould(a,0,1,8,11,11,12,BOND);
            for(int s:SIDES){
                a.post(s*10,0,7,12,QUARTZ_PILLAR);
                a.post(s*10,10,8,11,BRASS);
                a.post(s*11,0,7,10,PALE);
                a.put(s*10,9,8,CHISELED_QUARTZ_BLOCK);
                a.put(s*10,8,8,DARK);
                a.lamp(s*10,7,8,3,false);
                a.post(s*9,30,7,44,WHITE);
                a.put(s*9,45,7,GOLD);
                a.put(s*9,46,7,END_ROD);
                a.put(s*9,33,8,GOLD);
                a.along(s*10,24,6,8,LOW);
            }
            if(d>0)GateGuardians.crest(a,side,0,33,9);
            else {
                a.box(-8,26,6,8,39,7,PALE);
                wheel(a,0,32,8,7,8,side==GateRoad.WEST || side==GateRoad.SOUTH);
                for(int u=-6;u<=6;u++){
                    int cut=(int)Math.sqrt(42-u*u);
                    a.box(u,32-cut,6,u,32+cut,7,AIR);
                }
            }
        }
        p.box(-11,38,-7,11,39,7,PALE);
        p.frame(-12,40,-7,12,7,DARK);
        for(int x=-11;x<=11;x++){
            for(int s:SIDES){
                p.post(x,40,7*s,Math.floorMod(x,4)<2?43:41,WHITE);
                if(Math.floorMod(x,4)==1)p.put(x,44,s*7,GOLD);
            }
        }
        // Central room holds the winch for the grille. Above it, the
        // inner portals have a cobalt chapel and the outer ones a cupola.
        drum(p);
        int n=outer?7:9;
        for(int i=0;i<=n;i++){
            int r=n-i/2;
            if(i>n-4)r=Math.max(2,(n-i)*2);
            base(p,0,40+i,0,r,Math.min(6,r),Math.min(3,r/2),outer?(i%3==0?MINT:TEAL):(i%3==0?SKY:BLUE));
            p.put(0,40+i,Math.min(6,r),GOLD);
        }
        mast(p,0,41+n,0,9,true);
        for(int s:SIDES)turret(p,9*s,39,0,3,7,8,outer);
    }

    private static void drum(Stonework p){
        for(int u=-7;u<=7;u++){
            p.along(u,25,-4,4,u%4==0?DARK_OAK_WOOD:SPRUCE_PLANKS);
            p.put(u,25,0,u%4==0?LIT:BRASS);
        }
        for(int s:SIDES){
            int x=s*4;
            p.box(x-1,26,3,x+1,26,5,STRIPPED_DARK_OAK_LOG);
            p.post(x,26,4,31,DARK_OAK_WOOD);
            p.put(x,31,4,GOLD);
            p.post(s*8,26,-4,28,BARREL);
            p.put(s*8,29,-4,LANTERN);
            p.post(s*8,26,4,36,STRIPPED_DARK_OAK_WOOD);
            p.rib(s*8,33,4,s*4,37,4,STRIPPED_SPRUCE_WOOD);
            p.along(s*7,37,-5,5,DARK_OAK_WOOD);
            for(int v:SIDES)p.lamp(7*s,36,3*v,5,false);
            p.across(6*s-1,26,-4,6*s+1,CARTOGRAPHY_TABLE);
            p.put(6*s,27,-4,LANTERN);
            p.stair(6*s,26,-3,SPRUCE_STAIRS,SOUTH);
        }
        p.across(-6,29,4,6,DARK_OAK_WOOD);
        for(int v=3;v<=5;v++){
            ring(p,0,29,v,2,STRIPPED_OAK_WOOD);
            p.across(-1,29,v,1,MID);
            p.post(0,28,v,30,MID);
        }
        p.put(0,29,2,GOLD);
        for(int u:new int[]{-2,2})p.post(u,26,4,37,IRON_CHAIN);
    }

    private static void tower(Stonework p,int side,GateRoad road,boolean outer){
        // Project the gate past the curtain. Empty the earlier solid slice
        // before drawing the octagon and the five occupied floors.
        p.box(-8,1,-7,8,40,7,AIR);
        for(int y=-6;y<=1;y++)base(p,0,y,0,10,10,5,y<=0?LOW:PALE);
        octagon(p,0,1,0,9,39,outer?PALE:WHITE);
        for(int y=2;y<=7;y++)octagon(p,0,y,0,9,1,outer?DARK:ASHLAR);
        for(int y:new int[]{7,9,27,38,39}){
            int r=y==39?11:10;
            octagon(p,0,y,0,r,1,y==27?INDIGO:y==38?MID:BOND);
        }
        for(int y:new int[]{9,17,25,33}){
            base(p,0,y,0,8,8,4,ASHLAR);
            for(int u=-5;u<=5;u++)p.along(u,y,-5,5,u%4==0?STRIPPED_DARK_OAK_WOOD:SPRUCE_PLANKS);
        }
        for(Direction f:FACES){
            var a=p.facade(0,0,0,f);
            for(int j:SIDES){
                a.post(4*j,8,8,35,BOND);
                a.post(3*j,9,9,36,QUARTZ_PILLAR);
                a.put(j*3,28,10,GOLD);
                a.corbel(3*j,36,10,QUARTZ_STAIRS,NORTH);
                a.put(3*j,37,10,PALE);
                a.corbel(3*j,37,11,QUARTZ_STAIRS,NORTH);
                a.put(4*j,38,10,GOLD);
                a.post(j*5,2,7,7,DARK);
                a.post(j*5,9,7,36,PALE);
                a.post(j*5,26,7,27,SKY);
            }
            a.post(0,29,9,34,STAINED_GLASS.gray());
            a.put(0,35,9,CHISELED_QUARTZ_BLOCK);
            a.put(0,28,10,GOLD);
            if(f.getAxis()==Direction.Axis.Z){
                a.post(0,24,10,26,STRIPPED_DARK_OAK_WOOD);
                banner(a,0,25,11,3,17,BLUE);
                for(int j:SIDES){
                    int u=6*j;
                    a.post(u,8,7,10,PALE);
                    a.put(u,10,8,GOLD);
                    a.lamp(u,9,8,3,false);
                    a.put(3*j,5,9,IRON_BARS);
                    a.put(3*j,4,9,IRON_BARS);
                }
            }else{
                for(int y:new int[]{11,21,32})lancet(a,0,y,9,2,2,2,HONEY,WATERGLASS);
            }
        }
        for(int j:SIDES)for(int k:SIDES){
            p.post(j*6,2,k*6,39,BOND);
            p.post(j*7,6,k*6,8,GOLD);
            p.post(j*7,9,k*6,36,PALE);
            p.post(j*6,9,k*7,36,WHITE);
            p.put(j*6,27,k*7,SKY);
            p.put(j*6,27,k*6,SKY);
            p.post(j*7,36,k*7,39,MID);
        }
        base(p,0,40,0,11,11,5,PALE);
        base(p,0,41,0,11,11,5,BOND);
        if(outer){
            octagon(p,0,42,0,11,1,WHITE);
            for(Direction f:FACES){
                var a=p.facade(0,0,0,f);
                for(int j=-1;j<=1;j++)a.box(j*4-1,43,11,j*4+1,44,11,PALE);
            }
            for(int j:SIDES)for(int k:SIDES)p.post(j*8,42,k*8,44,WHITE);
            GateGuardians.beast(p.facade(0,42,0,SOUTH),side,road);
        }else{
            for(int y=0;y<=12;y++){
                int r=(int)Math.round(Math.max(1,10*Math.sqrt(1-(y/12.4)*(y/12.4))));
                base(p,0,42+y,0,r,r,Math.max(1,r/2),y<=1?BRASS:y%4==0?SKY:BLUE);
                for(int s:SIDES){
                    p.put(r*s,42+y,0,GOLD);
                    p.put(0,42+y,r*s,GOLD);
                }
            }
            for(int j:SIDES)for(int k:SIDES)turret(p,7*j,40,7*k,2,5,5,false);
            mast(p,0,55,0,8,true);
        }
        room(p,side);
    }

    private static void room(Stonework p,int side){
        for(int y:new int[]{1,9,17,25,33}){
            for(int s:SIDES){
                p.along(s*6,y+6,-5,5,DARK_OAK_WOOD);
                p.across(-6,y+6,s*3,6,DARK_OAK_WOOD);
                p.lamp(0,y+5,s*3,2,false);
                for(int d:SIDES){
                    p.post(s*6,y+1,d*3,y+5,STRIPPED_DARK_OAK_WOOD);
                    p.put(s*6,y+4,d*3,BRASS);
                }
            }
            p.post(0,y+1,-6,y+2,BARREL);
            p.put(0,y+3,-6,LANTERN);
            p.put(1,y+1,-6,CRAFTING_TABLE);
            if(y==1 || y==17){
                p.across(-3,y+1,-2,3,DARK_OAK_PLANKS);
                p.put(0,y+1,-2,y==1?CARTOGRAPHY_TABLE:SMITHING_TABLE);
                p.put(3,y+2,-2,LANTERN);
                p.put(-3,y+2,-2,POTTED_FERN);
                p.stair(1,y+1,-3,SPRUCE_STAIRS,NORTH);
                p.stair(-1,y+1,-3,SPRUCE_STAIRS,NORTH);
            }else{
                p.put(2,y+1,-6,BOOKSHELF);
                p.put(-2,y+1,-6,BARREL);
            }
        }
        p.put(-side*4,2,0,AIR);
    }

    private static void alley(Stonework p,boolean high){
        // In the north there is a real 16-block change in grade behind
        // the portcullis. Cut a flight up to the rear of the Great Hall.
        for(int u=-7;u<=7;u++){
            for(int v=-6;v<=6;v++){
                p.put(u,1,v,Math.abs(u)==6?BRASS:Math.abs(u)==5?DARK:PALE);
            }
            if(!high){
                p.stair(u,1,-7,STONE_BRICK_STAIRS,SOUTH);
                continue;
            }
            for(int i=1;i<=15;i++){
                p.post(u,0,-i,i,ASHLAR);
                p.stair(u,i+1,-i,Math.abs(u)==6?POLISHED_ANDESITE_STAIRS:QUARTZ_STAIRS,NORTH);
                p.post(u,i+2,-i,i+7,AIR);
            }
            p.along(u,16,-17,-16,PALE);
            p.box(u,17,-17,u,21,-16,AIR);
        }
        for(int s:SIDES){
            if(high)for(int i=1;i<=15;i++){
                p.post(8*s,0,-i,i+1,ASHLAR);
                int x=8*s;
                p.put(x,i+1,-i,i%4==2?CHISELED_QUARTZ_BLOCK:WHITE);
                p.put(x,i+2,-i,i%4==2?GOLD:i%2==0?TEAL:MINT);
                if(i%4==2){
                    p.put(x,i+3,-i,LIT);
                    p.put(x,i+4,-i,CUT_COPPER.waxed().oxidized());
                    p.put(x,i+5,-i,LANTERN);
                }
            }
            int x=s*12;
            p.box(x-5,1,0,x+5,1,2,POLISHED_ANDESITE);
            p.box(x-5,2,0,x+5,6,2,AIR);
            p.put(8*s,1,1,LIT);
            var a=p.facade(x,0,0,s<0?EAST:WEST);
            mould(a,s,2,4,2,3,2,WHITE);
        }
    }

    private static void stairs(Stonework p,int side,boolean outer){
        var a=p.facade(19*side,0,0,side>0?SOUTH:NORTH);
        for(int floor=0;floor<4;floor++){
            int h=1+floor*8;
            int dir=(floor&1)==0?1:-1;
            for(int t=0;t<8;t++){
                int x=dir*(t-4);
                for(int w=4;w<=5;w++){
                    int v=w*dir;
                    a.post(x,h,v,h+t,SPRUCE_PLANKS);
                    a.stair(x,h+t+1,v,SPRUCE_STAIRS,dir>0?EAST:WEST);
                    a.post(x,h+t+2,v,h+t+5,AIR);
                }
                a.put(x,h+t,dir*4,STRIPPED_SPRUCE_LOG);
            }
        }
        // Cross the winch loft from either tower. On the inner ring
        // the lower door meets the parapet directly at level seventeen.
        a.box(-11,25,-2,-5,25,2,PALE);
        a.box(-11,26,-2,-5,31,2,AIR);
        a.box(5,17,-2,11,17,2,PALE);
        a.box(5,18,-2,11,23,2,AIR);
        a.box(9,24,-2,10,24,2,PALE);
        if(outer){
            for(int h=18;h<=20;h++)for(int v=-2;v<=2;v++){
                a.post(h-9,17,v,h-1,ASHLAR);
                a.stair(h-9,h,v,STONE_BRICK_STAIRS,EAST);
            }
        }
        a.post(4,17,0,24,STRIPPED_DARK_OAK_LOG);
        a.put(4,20,0,GOLD);
        a.put(4,21,1,LANTERN);
        a.put(4,20,1,BRASS);
        a.put(-6,25,1,LIT);
        a.put(7,17,1,LIT);
    }
}
