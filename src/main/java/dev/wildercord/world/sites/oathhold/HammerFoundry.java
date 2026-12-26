package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The smiths work under a suspended drop hammer. Plan origin is the
 * hammer's centre line, seven blocks north of the covered bath.
 * All pouring work uses stone or metal and has a glazed safety wall. */
final class HammerFoundry {
    private HammerFoundry(){}
    private static final Block PIER=DEEPSLATE_BRICKS, BRICK=POLISHED_TUFF, EDGE=POLISHED_BLACKSTONE;
    private static final Block RUST=DYED_TERRACOTTA.red(), BLAZE=SHROOMLIGHT;
    static final CivicPlan PLAN=new CivicPlan(HammerFoundry::build);

    private static void build(Stonework p){
        paving(p);
        envelope(p);
        gallery(p);
        for(int s:SIDES)kiln(p,10*s,-11,s<0?54:47);
        drop(p);
        forecourt(p);
        coal(p);
    }

    private static void paving(Stonework p){
        for(int x=-26;x<=31;x++)for(int z=-21;z<=50;z++){
            int u=Math.abs(x),v=Math.abs(z);
            Block b=(x+z)%5==0?COBBLESTONE:ASHLAR;
            if(z==41 || z==37 || z==45)b=MUD_BRICKS;
            if(u<23 && v<20){
                b=(x+z)%6==0?POLISHED_BASALT:BRICK;
                if(u==5 || u==13 || v==4 || v==16)b=LOW;
                if(u==0 || v==0)b=COPPER_ROSE;
            }
            if(z>=20 && z<=38 && u<=9)b=u==9?RUST:u==8?DARK:v%6==0?MID:PALE;
            int r=(int)Math.round(Math.hypot(x,z-41));
            if(r<=9)b=r==9?LOW:r==8?COPPER_ROSE:r%2==0?BRICK:MID;
            p.put(x,0,z,b);
        }
    }

    private static void envelope(Stonework p){
        for(int s:SIDES){
            var face=p.facade(0,0,19*s,s<0?NORTH:SOUTH);
            var flank=p.facade(22*s,0,0,s<0?WEST:EAST);
            flank.box(-19,1,0,19,19,0,PIER);
            for(int u=-18;u<=18;u+=9){
                if(u==0)arch(flank,u,1,0,5,6,5,1,BRICK,LOW);
                else if(Math.abs(u)<18)fireWindow(flank,u,3,0,2,4);
                if(u!=0)fireWindow(flank,u,13,0,Math.abs(u)==18?1:3,3);
                if(u!=0)flank.across(u-2,10,1,u+2,COPPER_ROSE);
            }
            for(int u:new int[]{-18,-14,-6,6,14,18}){
                support(flank,u,1,19);
                flank.post(u,19,1,22,EDGE);
                flank.put(u,21,2,BLAZE);
                flank.put(u,22,1,COPPER);
            }
            flank.across(-20,11,1,20,BRICK);
            for(int x=-22;x<=22;x++){
                int u=Math.abs(x),h=20+(22-u)*3/4;
                face.post(x,1,0,h,BRICKS);
                face.post(x,h-2,1,h,EDGE);
                face.put(x,h-2,2,COPPER_ROSE);
                if(u%4==0)face.post(x,19,1,h-1,PIER);
            }
            if(s>0){
                // Broad open shop front, framed by a second heavier arch.
                arch(face,0,1,0,10,10,10,1,PIER,EDGE);
                mould(face,0,1,2,13,10,13,BRICK);
                mould(face,0,1,1,14,10,14,PIER);
                for(int t:SIDES){
                    support(face,13*t,1,19);
                    support(face,21*t,1,18);
                    insignia(face,13*t,18,3);
                    face.post(t*9,15,1,19,EDGE);
                    face.lamp(t*9,14,1,7,false);
                }
                for(int u=-7;u<=7;u++){
                    int h=6-Math.abs(u)*2/3;
                    for(int f=0;f<h;f++)face.put(u,25+f,1,u%3==0?EDGE:f==1?BLAZE:HONEY);
                }
                face.across(-8,24,1,8,EDGE);
                face.across(-7,25,2,7,COPPER_ROSE);
            }else{
                arch(face,0,1,0,4,5,3,1,BRICK,PIER);
                for(int t:SIDES){
                    for(int u:new int[]{9,16}){
                        fireWindow(face,t*u,3,0,3,4);
                        fireWindow(face,t*u,13,0,3,4);
                    }
                    support(face,t*6,1,18);
                    support(face,t*21,1,18);
                }
                wheel(face,0,20,0,7,10,true);
            }
        }
        for(int x=-24;x<=24;x++){
            int u=Math.abs(x),h=20+(22-u)*3/4;
            p.box(x,h-1,-21,x,h,21,u%6==0?EDGE:DARK);
            for(int s:SIDES)p.post(x,h-1,22*s,h,EDGE);
            for(int z=-20;z<=20;z+=10){
                p.post(x,h-2,z,h+1,PIER);
                p.put(x,h+2,z,COPPER_ROSE);
            }
            if(u>=6 && u<=11)for(int z=-7;z<=17;z++){
                if(Math.abs(z)%10<3 || 10-Math.abs(z)%10<3)continue;
                p.post(x,h-1,z,h,u%3==0?COPPER_ROSE:FIREGLASS);
            }
        }
        p.along(0,38,-21,21,EDGE);
        for(int z:new int[]{-18,-5,7,18}){
            p.across(-21,19,z,21,EDGE);
            p.across(-21,20,z,21,PIER);
            p.post(0,19,z,36,PIER);
            for(int t:SIDES){
                int x=20*t;
                p.post(x,0,z,21,POLISHED_BASALT);
                p.rib(x,11,z,11*t,19,z,EDGE);
                p.rib(0,31,z,16*t,20,z,PIER);
                p.put(12*t,19,z,COPPER);
                if(z!=7)panier(p,7*t,18,z,5);
            }
        }
    }

    private static void support(Stonework p,int u,int z,int height){
        p.box(u-1,1,z,u+1,height,z+1,PIER);
        p.post(u,1,z+2,height,BRICK);
        for(int j:new int[]{1,2,9,10,height-1})p.box(u-1,j,z,u+1,j,z+2,j==9?COPPER:EDGE);
        p.put(u,3,z+3,COPPER_ROSE);
        p.put(u,4,z+3,LANTERN);
    }

    private static void fireWindow(Stonework p,int x,int y,int z,int w,int h){
        for(int u=-w+1;u<=w-1;u++){
            for(int i=0;i<=h+1-Math.abs(u);i++){
                Block b=i==1?BLAZE:i%3==2?HONEY:FIREGLASS;
                p.put(x+u,y+i,z,b);
                p.put(x+u,y+i,z+1,IRON_BARS);
            }
        }
        mould(p,x,y,z+1,w,h,2,PIER);
        p.across(x-w,y-1,z+1,x+w,COPPER_ROSE);
    }

    private static void insignia(Stonework p,int x,int top,int z){
        p.across(x-2,top+1,z,x+2,EDGE);
        for(int v=0;v<11;v++)for(int u=-2;u<=2;u++){
            if(v>10-Math.abs(u))continue;
            boolean tool=(v==3 || v==4)&&Math.abs(u)<2 || u==0 && v>2 && v<8;
            p.put(x+u,top-v,z,tool?GOLD:Math.abs(u)==2?BRASS:RUST);
        }
        p.put(x,top-3,z,LIT);
    }

    private static void gallery(Stonework p){
        for(int s:SIDES){
            int start=s<0?-21:14;
            p.box(start,10,-18,start+7,10,17,BRICK);
            for(int z=-16;z<=17;z++){
                p.put(14*s,11,z,z%4==0?PIER:IRON_BARS);
                if(z%8==0)p.put(14*s,12,z,LANTERN);
            }
            for(int j=0;j<10;j++)for(int u=-1;u<=1;u++){
                // Left flight climbs north, right climbs south.
                int x=17*s+u,z=s<0?8-j:5+j;
                if(j>0)p.post(x,j>5?j-1:1,z,j,LOW);
                p.stair(x,j+1,z,POLISHED_TUFF_STAIRS,s<0?NORTH:SOUTH);
                p.box(x,j+2,z,x,12,z,AIR);
                if(u==0 && (s<0 || z!=7)){
                    p.put(19*s,j+1,z,EDGE);
                    p.put(19*s,j+2,z,IRON_BARS);
                }
            }
            int table=s<0?15:-12;
            p.across(start+1,11,table,start+6,EDGE);
            p.put(16*s,12,table,BARREL);
            p.put(17*s,12,table,LANTERN);
            p.put(18*s,12,table,GRINDSTONE);
            p.put(15*s,11,-9,SMITHING_TABLE);
            p.put(15*s,11,-11,BLAST_FURNACE);
        }
        p.box(-14,10,-18,14,10,-16,PIER);
        p.across(-14,11,-16,14,IRON_BARS);
        for(int x=-12;x<=12;x+=6){
            if(x==0)continue;
            p.put(x,11,-16,GOLD);
            p.put(x,12,-16,LANTERN);
        }
        p.put(0,11,-16,AIR); // Lectern facing the back walk.
        p.put(0,10,-17,LIT);
        p.put(12,1,11,GRINDSTONE);
        p.put(11,1,11,SMITHING_TABLE);
        p.put(10,1,11,BARREL);
        p.put(10,2,11,LANTERN);
        p.box(16,1,-16,18,2,-15,RAW_IRON_BLOCK);
        p.put(19,1,-15,BARREL);
        p.put(19,2,-15,LANTERN);
        p.box(-19,1,-16,-17,2,-15,COAL_BLOCK);
        p.box(-16,1,-16,-15,2,-15,RAW_GOLD_BLOCK);
    }

    private static void kiln(Stonework p,int x,int z,int height){
        for(int h=1;h<=height;h++){
            int w=h<8?4:h<15?3:h>=height-4?3:2;
            boolean belt=(h%8==5 || h==height-5 || h==height);
            if(belt)w++;
            base(p,x,h,z,w,w,w/2,belt?EDGE:h<=8?PIER:BRICKS);
            if(h>6)p.box(x-1,h,z-1,x+1,h,z+1,AIR);
            for(int s:SIDES){
                Block finish=belt?POLISHED_BLACKSTONE:h%8==6?COPPER_ROSE:BRICK;
                p.put(x-w*s,h,z,finish);
                p.put(x,h,z+w*s,finish);
            }
            if(h>=height-3 && !belt)for(Direction face:FACES){
                var a=p.facade(x,h,z,face);
                a.across(-1,0,3,1,h==height-2?BLAZE:IRON_BARS);
            }
        }
        p.box(x-1,height-2,z-1,x+1,height-2,z+1,MAGMA_BLOCK);
        p.put(x,height-1,z,CAMPFIRE);
        p.put(x-1,height-1,z,CAMPFIRE);
        p.put(x+1,height-1,z,CAMPFIRE);
        p.box(x-2,2,z+2,x+2,6,z+5,AIR);
        p.box(x-2,2,z+1,x+2,5,z+1,BLAZE);
        p.box(x-2,2,z+2,x+2,2,z+4,MAGMA_BLOCK);
        for(int u=-1;u<=1;u++){
            p.put(x+u,3,z+2,CAMPFIRE);
            p.put(x+u,2,z+4,BLAZE);
        }
        mould(p,x,1,z+5,3,3,3,BRICK);
        for(int u=-2;u<=2;u++)p.put(x+u,3,z+4,IRON_BARS);
        p.put(x-3,1,z+6,BLAST_FURNACE.defaultBlockState().setValue(
            net.minecraft.world.level.block.AbstractFurnaceBlock.FACING,SOUTH));
        p.put(x+3,1,z+6,ANVIL);
    }

    private static void drop(Stonework p){
        p.box(-5,1,4,5,1,10,EDGE);
        p.frame(-4,1,5,4,9,LOW);
        p.box(-3,1,6,3,1,8,LAVA);
        p.box(-3,2,6,3,2,8,FIREGLASS);
        p.frame(-4,2,5,4,9,COPPER);
        for(int s:SIDES){
            p.box(6*s-1,1,6,6*s+1,19,8,PIER);
            p.post(6*s,1,9,18,POLISHED_BASALT);
            for(int k:new int[]{2,6,14,18}){
                p.box(6*s-1,k,6,6*s+1,k,9,EDGE);
                p.put(6*s,k,9,COPPER);
            }
            p.put(6*s,10,9,BLAZE);
            p.post(3*s,12,7,19,IRON_CHAIN);
            p.put(s*3,17,7,COPPER);
            p.rib(0,16,7,s*6,19,7,IRON_BLOCK);
        }
        for(int k=0;k<=5;k++){
            int w=k==0?3:k>=4?3:4;
            Block b=k==0?MAGMA_BLOCK:k==1?COPPER:k==4?IRON_BLOCK:k==5?PIER:EDGE;
            base(p,0,6+k,7,w,2,1,b);
        }
        p.box(-1,12,6,1,28,8,POLISHED_BASALT);
        for(int h:new int[]{12,16,21,26})base(p,0,h,7,2,2,1,EDGE);
        p.put(0,9,9,BLAZE);
        p.across(-1,8,9,1,COPPER_ROSE);
        p.post(0,7,9,8,GOLD);
        p.box(-4,13,5,4,14,5,EDGE);
        p.box(-4,13,9,4,14,9,EDGE);
        for(int z:new int[]{5,9})for(int s:SIDES)p.put(s*3,13,z,COPPER);
    }

    private static void forecourt(Stonework p){
        // The flumes change elevation four times. Lay a continuous
        // envelope, then cut the three pours through that one envelope.
        for(int r=0;r<=14;r++){
            int h=12-2*(r/3),z=20+r;
            p.box(-22,1,z,-12,h,z,PIER);
            if(r%3==1){
                p.box(-23,1,z,-22,h,z,BRICK);
                p.box(-12,1,z,-11,h,z,BRICK);
                p.put(-11,h+1,z,COPPER_ROSE);
                p.put(-23,h+1,z,COPPER_ROSE);
            }
        }
        for(int x:new int[]{-20,-17,-14}){
            for(int r=0;r<15;r++){
                int h=12-2*(r/3),z=20+r;
                int top=h+(r>0 && r%3==0?2:0);
                p.box(x-1,h-1,z-1,x+1,top+1,z+1,FIREGLASS);
                p.post(x-1,h-1,z,top+1,EDGE);
                p.post(x+1,h-1,z,top+1,EDGE);
            }
            for(int r=0;r<15;r++){
                int h=12-2*(r/3),z=20+r;
                int top=h+(r>0 && r%3==0?2:0);
                p.post(x,h,z,top,LAVA);
            }
        }
        p.box(-23,1,36,-11,2,36,EDGE);
        for(int u=-22;u<=-12;u+=2)p.put(u,3,36,u%4==0?COPPER:MAGMA_BLOCK);
        for(int u=-22;u<=-12;u+=5){
            p.post(u,1,37,2,COPPER_ROSE);
            p.put(u,3,37,LANTERN);
        }
        // Toothed copper flywheel with two races, a crank and an axle.
        int x=17,y=11;
        for(int z:new int[]{23,24,25}){
            ring(p,x,y,z,8,z==24?COPPER_ROSE:EDGE);
            ring(p,x,y,z,7,z==24?COPPER_ROSE:COPPER);
            ring(p,x,y,z,2,EDGE);
            for(int i=0;i<12;i++){
                double a=i*Math.PI/6;
                if(i%2==0)ray(p,x,y,z,a,1,7,BRICK);
                ray(p,x,y,z,a,8,9,COPPER_ROSE);
                if(z==25)ray(p,x,y,z,a,7,7,i%2==0?GOLD:EDGE);
            }
        }
        p.box(16,10,19,18,12,26,EDGE);
        p.put(17,11,26,LIT);
        p.rib(21,8,26,25,3,26,IRON_BLOCK);
        p.box(24,1,25,26,3,27,PIER);
        p.put(25,3,27,GOLD);
        p.box(10,1,29,26,6,32,LOW);
        p.box(10,6,29,26,6,32,COPPER_ROSE);
        p.box(11,1,29,25,4,32,AIR);
        for(int i=11;i<=25;i+=7){
            p.post(i,1,32,5,PIER);
            p.corbel(i+1,4,32,DEEPSLATE_TILE_STAIRS,WEST);
            p.corbel(i-1,4,32,DEEPSLATE_TILE_STAIRS,EAST);
            p.put(i,5,33,COPPER);
            p.lamp(i,4,33,1,false);
        }
        p.box(13,1,31,15,1,32,RAW_COPPER_BLOCK);
        p.box(20,1,31,23,2,32,RAW_IRON_BLOCK);
        p.put(14,2,31,RAW_GOLD_BLOCK);
        p.put(15,2,32,BARREL);
        p.put(22,3,32,LANTERN);
        // A crane holds an ingot above the loading apron.
        p.box(25,1,15,27,17,17,PIER);
        p.box(25,15,14,27,16,29,EDGE);
        for(int z=15;z<=29;z+=3)p.put(26,17,z,COPPER_ROSE);
        for(int s:SIDES)p.rib(26+s,11,17,26+s,15,22,PIER);
        p.rib(26,20,16,26,17,28,IRON_BLOCK);
        p.post(26,17,16,20,EDGE);
        p.post(26,10,29,15,IRON_CHAIN);
        p.box(25,8,28,27,9,30,RAW_COPPER_BLOCK);
        p.frame(25,9,28,27,30,EDGE);
        p.put(26,8,30,LIT);
        for(int s:SIDES){
            flambeau(p,8*s,0,28);
            flambeau(p,8*s,0,48);
            for(int a=11;a<=24;a+=6){
                int u=s*a;
                p.box(u-1,1,47,u+1,1,49,BRICK);
                p.put(u-1,2,48,BLAST_FURNACE);
                p.put(u,2,48,a==11?ANVIL:a==17?GRINDSTONE:SMITHING_TABLE);
                p.put(u+1,2,48,LANTERN);
            }
        }
    }

    private static void coal(Stonework p){
        // Work yard at the foot of the aqueduct. Leave space under the
        // jib for the two smiths and an unbroken route to the north door.
        p.box(-18,1,-35,-15,2,-32,RAW_IRON_BLOCK);
        p.box(0,1,-37,4,2,-35,COAL_BLOCK);
        p.box(-17,3,-34,-16,3,-32,RAW_IRON_BLOCK);
        for(int x:new int[]{0,8,16}){
            p.put(x,1,-29,ANVIL);
            p.put(x+2,1,-29,SMITHING_TABLE);
            p.put(x+3,1,-29,BARREL);
            p.put(x+3,2,-29,LANTERN);
            p.box(x-1,0,-30,x+4,0,-28,POLISHED_ANDESITE);
        }
        for(int z:new int[]{-35,-27})for(int x:new int[]{-2,6,14,22}){
            p.post(x,1,z,7,PIER);
            p.put(x,2,z,COPPER);
            p.put(x,5,z,BLAZE);
            p.along(x,8,-36,-26,EDGE);
            p.corbel(x,7,z+1,DEEPSLATE_TILE_STAIRS,NORTH);
            p.corbel(x,7,z-1,DEEPSLATE_TILE_STAIRS,SOUTH);
        }
        for(int z=-36;z<=-26;z++){
            int y=9+(5-Math.abs(z+31))/2;
            p.box(-3,y-1,z,23,y,z,z%3==0?COPPER_ROSE:PIER);
        }
        for(int x:new int[]{2,10,18})p.lamp(x,9,-30,4,false);
        p.box(25,1,-36,27,1,-33,RAW_COPPER_BLOCK);
        p.post(26,2,-34,3,RAW_COPPER_BLOCK);
    }
}
