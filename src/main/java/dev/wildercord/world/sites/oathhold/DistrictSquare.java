package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** A heavy stamping yard, orrery in a book garden, covered silk
 * market and boatwright's school. Four public posts at (+/-4,+/-6)
 * always have a clear walk back to the pavement. */
final class DistrictSquare {
    private DistrictSquare(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    private static final Block BEAM=STRIPPED_SPRUCE_LOG;

    static void build(Stonework p,Theme area,int trim){
        var edge=SmallGardens.color(area);
        for(int u=-20;u<=20;u++)for(int v=-20;v<=20;v++){
            int x=Math.abs(u),z=Math.abs(v);
            int r=x+z;
            Block color=r==14 || r==17?edge:r==15 || r==16?PALE:
                Math.min(x,z)==3?MID:Math.min(x,z)<3?MUD_BRICKS:ASHLAR;
            if(r==15 && x%3==0)color=LIT;
            if(Math.min(x,z)>=10)color=area==Theme.SCHOLARS_NE?GRASS_BLOCK:LOW;
            if(Math.max(x,z)==20)color=edge;
            p.put(u,0,v,color);
        }
        for(int s:SIDES)for(int t:SIDES){
            int x=13*s,z=13*t;
            var a=p.facade(x,0,z,t<0?SOUTH:NORTH);
            if(trim==1 && s==t || trim==2 && s!=t){
                SmallGardens.tree(p,x,z,area,trim);
                a.across(-4,1,4,4,edge);
                for(int j=-3;j<=3;j++){
                    a.leaf(j,2,4,j%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                    a.stair(j,1,5,SPRUCE_STAIRS,NORTH);
                }
                a.put(-4,2,4,LANTERN);
                a.put(4,2,4,LANTERN);
            }else kiosk(a,area,s==t);
            int lamp=19;
            p.post(s*lamp,1,t*6,4,OAK);
            p.put(s*lamp,5,t*6,edge);
            p.put(s*lamp,6,t*6,LIT);
            p.put(s*lamp,7,t*6,COPPER_ROSE);
        }
        switch(area){
            case IRONWORKS_NW -> stamp(p,trim);
            case SCHOLARS_NE -> sky(p,trim);
            case MERCHANTS_SW -> silks(p,trim);
            case MARITIME_SE -> model(p,trim);
            default -> throw new IllegalArgumentException("Unknown outer ward");
        }
    }

    private static void kiosk(Stonework a,Theme area,boolean odd){
        Block edge=SmallGardens.color(area);
        a.box(-4,0,-3,4,0,3,SPRUCE_PLANKS);
        for(int s:SIDES)for(int t:SIDES){
            int x=4*s,z=3*t;
            a.post(x,1,z,6,OAK);
            a.put(x,1,z,LOW);
            a.put(x,5,z,COPPER_ROSE);
            a.corbel(x-s,5,z,SPRUCE_STAIRS,s>0?EAST:WEST);
            a.put(x,6,z,GOLD);
        }
        for(int t:SIDES){
            a.across(-4,6,t*3,4,OAK);
            a.along(t*4,6,-3,3,OAK);
            a.lamp(2*t,5,3,2,false);
        }
        for(int x=-5;x<=5;x++)for(int z=-4;z<=4;z++){
            int h=6+Math.min(5-Math.abs(x),4-Math.abs(z));
            a.put(x,h,z,h==10?GOLD:Math.abs(x)==Math.abs(z)+1?BEAM:edge);
            if(h==6)a.put(x,h-1,z,x%2==0?BEAM:edge);
        }
        a.across(-3,1,-2,3,SPRUCE_PLANKS);
        a.across(-2,1,2,2,BEAM);
        a.put(0,5,0,LIT);
        a.post(0,6,0,9,OAK);
        a.put(-2,2,2,LANTERN);
        a.put(2,2,2,odd?FLOWER_POT:CAKE);
        switch(area){
            case IRONWORKS_NW -> {
                a.across(-3,2,-2,3,odd?RAW_COPPER_BLOCK:RAW_IRON_BLOCK);
                a.put(2,1,0,BLAST_FURNACE);
                a.put(-2,1,0,ANVIL);
                a.put(-1,1,2,SMITHING_TABLE);
                a.put(0,2,2,odd?GOLD:IRON_BLOCK);
            }
            case SCHOLARS_NE -> {
                a.box(-3,2,-2,3,4,-2,BOOKSHELF);
                a.put(-2,3,-2,LIT);
                a.put(2,3,-2,LIT);
                for(int t:SIDES)a.stair(t,1,0,SPRUCE_STAIRS,NORTH);
                a.put(0,2,2,LECTERN);
            }
            case MERCHANTS_SW -> {
                for(int x=-3;x<=3;x++){
                    a.post(x,2,-2,5-Math.abs(x)%3,x%2==0?WOOL.white():odd?WOOL.pink():WOOL.yellow());
                }
                a.put(-2,1,0,LOOM);
                a.put(2,1,0,LOOM);
                a.put(0,2,2,odd?WOOL.magenta():WOOL.orange());
            }
            case MARITIME_SE -> {
                a.across(-3,2,-2,3,BARREL);
                a.put(2,3,-2,LANTERN);
                a.put(-2,3,-2,WET_SPONGE);
                a.put(0,2,2,cargo(DEAD_HORN_CORAL));
                a.put(0,1,2,CARTOGRAPHY_TABLE);
                a.put(2,1,0,CRAFTING_TABLE);
            }
            default -> {}
        }
    }

    private static void stamp(Stonework p,int trim){
        // A walking beam: iron hammer at one end and the counterweight at the other.
        for(int t:SIDES){
            var a=p.facade(0,0,2*t,t>0?SOUTH:NORTH);
            for(int s:SIDES){
                a.box(s*6-1,1,-1,s*6+1,14,1,BRICKS);
                for(int k=2;k<=14;k+=4)a.box(s*6-1,k,-1,s*6+1,k,1,NIGHT);
                a.post(s*6,3,2,13,IRON_BARS);
                a.put(s*6,8,2,LIT);
                a.rib(5*s,10,1,2*s,14,1,NIGHT);
            }
            a.across(-8,15,0,8,DARK);
            a.across(-8,16,0,8,COPPER);
            a.lamp(4,14,0,5,false);
            a.lamp(-4,14,0,5,false);
            a.box(-1,1,-1,1,9,0,OAK);
            ring(a,0,9,1,4,NIGHT);
            for(int i=0;i<8;i++)ray(a,0,9,1,Math.PI*i/4,0,4,COPPER_ROSE);
            a.put(0,9,2,GOLD);
            a.put(0,9,3,GRINDSTONE);
            a.put(0,2,1,SMITHING_TABLE);
            a.put(2,1,1,ANVIL);
            a.put(-2,1,1,BLAST_FURNACE);
            a.put(-2,2,1,LIT);
        }
        int h=trim+5;
        p.rib(-9,h,0,9,18-h,0,BEAM);
        p.rib(-9,h+1,0,9,19-h,0,OAK);
        p.box(-11,h-3,-1,-9,h+1,1,IRON_BLOCK);
        p.box(-11,h-3,-1,-9,h-3,1,NIGHT);
        p.box(-11,1,-1,-9,1,1,LOW);
        p.put(-10,1,0,LIT);
        p.box(9,15-h,-1,11,19-h,1,DARK);
        p.box(9,16-h,-1,11,16-h,1,GOLD);
        pitch(p,0,16,3,-3,9,5,DARK,BRICKS);
        for(int t:SIDES){
            int x=t*6;
            p.box(x-1,17,-1,x+1,24+trim,1,BRICKS);
            p.box(x-1,23+trim,-1,x+1,23+trim,1,NIGHT);
            p.put(x,25+trim,0,CAMPFIRE);
            octagon(p,x,25+trim,0,1,1,BRICK_WALL);
        }
    }

    private static void sky(Stonework p,int trim){
        // Armillary, with two perpendicular gilded bands and a tilted orbit.
        base(p,0,1,0,4,4,2,PALE);
        base(p,0,2,0,3,3,2,LOW);
        base(p,0,3,0,2,2,1,BOND);
        p.box(-1,4,-1,1,6,1,QUARTZ_PILLAR);
        base(p,0,7,0,2,2,1,GOLD);
        ring(p,0,14,0,7,MINT);
        ring(p.facade(0,0,0,WEST),0,14,0,7,GOLD);
        for(int k=0;k<45;k++){
            double angle=k*Math.PI*2/45;
            int x=(int)Math.round(Math.sin(angle)*7),z=(int)Math.round(Math.cos(angle)*6);
            int y=14+(int)Math.round(Math.cos(angle)*(trim+2));
            p.put(x,y,z,k%3==0?LIT:COPPER_ROSE);
            if(k%11==0)p.put(x,y+1,z,END_ROD);
        }
        p.rib(-4,8,0,4,20,0,BRASS);
        for(int t=-2;t<=2;t++)base(p,0,14+t,0,Math.abs(t)<2?2:1,Math.abs(t)<2?2:1,1,Math.abs(t)==1?GOLD:LIT);
        for(int t:SIDES){
            p.across(-3,1,9*t,3,BOOKSHELF);
            p.put(0,2,9*t,LECTERN);
            for(int k:SIDES)p.put(3*k,2,9*t,LANTERN);
            p.box(9*t,1,-3,9*t,1,3,BEAM);
            p.put(9*t,2,0,CARTOGRAPHY_TABLE);
        }
        mast(p,0,22,0,6,false);
    }

    private static void silks(Stonework p,int trim){
        Block[] dyed={WOOL.purple(),WOOL.red(),WOOL.magenta(),WOOL.yellow()};
        for(int s:SIDES)for(int t:SIDES){
            int x=s*7,z=t*7;
            p.post(x,1,z,11,OAK);
            p.put(x,2,z,BRASS);
            p.put(x,10,z,GOLD);
            p.rib(x,8,z,s*4,11,z,BEAM);
            p.rib(x,8,z,x,11,t*4,BEAM);
        }
        for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++){
            int r=Math.max(Math.abs(x),Math.abs(z));
            int h=11+(8-r)*(8-r)/7;
            int panel=(Math.abs(x)>Math.abs(z)?x>0?1:3:z>0?2:0);
            Block cloth=Math.abs(x)==Math.abs(z)?BRASS:r==1 || r==5?WOOL.white():dyed[(trim+panel)%4];
            p.put(x,h,z,cloth);
            if(r<4)p.post(x,h-1,z,h,cloth);
            if(r==8 && (x+z)%2==0)p.post(x,9,z,10,(x+z)%4==0?GOLD:cloth);
        }
        for(int t:SIDES){
            p.across(-7,10,7*t,7,OAK);
            p.along(7*t,10,-7,7,OAK);
            for(int s:SIDES)p.lamp(s*5,9,t*7,4,false);
            for(int k=-4;k<=4;k++){
                p.put(k,1,3*t,OAK);
                p.put(k,2,3*t,k%2==0?dyed[(k+trim+4)%4]:WOOL.white());
            }
            p.put(-5,1,t*3,LOOM);
            p.put(5,1,t*3,LOOM);
            p.stair(4*t,1,0,SPRUCE_STAIRS,t>0?EAST:WEST);
        }
        panier(p,0,18,0,11);
        mast(p,0,20,0,8,true);
    }

    private static void model(Stonework p,int trim){
        // Bow to the west. The last rib has no planking yet.
        Block sail=trim==0?WOOL.lightBlue():trim==1?WOOL.green():WOOL.orange();
        p.across(-11,1,0,10,OAK);
        for(int x=-10;x<=9;x++){
            int r=x<=-7?11+x:x>=8?3:4;
            int deck=Math.abs(x)>7?6:4;
            for(int t:SIDES){
                if(x%3==0){
                    p.along(x,1,-4,4,LOW);
                    p.rib(x,1,0,x,deck,r*t,OAK);
                    p.rib(x,1,5*t,x,3,t*(r-1),BEAM);
                }else{
                    p.put(x,2,t,SPRUCE_PLANKS);
                    if(x<6||t<0){
                        p.put(x,2,(r-2)*t,SPRUCE_PLANKS);
                        p.put(x,3,(r-1)*t,SPRUCE_PLANKS);
                    }
                }
                if(x<6||t<0)p.post(x,4,r*t,deck,SPRUCE_PLANKS);
                if(x<6||t<0)p.put(x,deck+1,t*r,DARK_PRISMARINE);
            }
            if(x<=4)p.along(x,4,1-r,r-1,BIRCH_PLANKS);
        }
        p.rib(-9,4,0,-14,9,0,OAK);
        p.put(-14,10,0,GOLD);
        p.put(-14,11,0,LANTERN);
        p.post(-2,4,0,23,OAK);
        p.across(-9,18,0,5,OAK);
        for(int x=-8;x<=4;x++)for(int y=8;y<=17;y++){
            int z=1+(int)Math.round(2.2*Math.sin((y-8)*Math.PI/10));
            if(Math.abs(x+2)+y<10)continue;
            p.put(x,y,z,x==-8 || x==4 || y==8 || y==17?sail:
                Math.abs(x+2)+Math.abs(y-13)<=3?GOLD:WOOL.white());
        }
        for(int y=20;y<=22;y++)p.across(-1,y,0,3-(y%2),sail);
        for(int s:SIDES){
            p.rib(-2,19,0,6,6,3*s,SPRUCE_FENCE);
            p.along(s*12,1,-2,2,BEAM);
            p.put(s*12,1,0,CRAFTING_TABLE);
            p.put(s*12,2,-2,LANTERN);
            for(int i=0;i<4;i++)p.stair(1,i+1,(7-i)*s,SPRUCE_STAIRS,s>0?NORTH:SOUTH);
        }
    }
}
