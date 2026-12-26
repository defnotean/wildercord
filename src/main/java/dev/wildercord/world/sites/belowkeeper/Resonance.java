package dev.wildercord.world.sites.belowkeeper;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** A listening horn leading to the great bell, both inside the stone line. */
final class Resonance {
    private Resonance(){}

    private static final Block BRONZE=CUT_COPPER.waxed().unaffected();
    private static final Block GILT=HONEYCOMB_BLOCK;
    private static final Block LIGHT=OCHRE_FROGLIGHT;
    private static final Block BELL=DYED_TERRACOTTA.orange();
    private static final Block SILK=WOOL.cyan();
    private static final Block GOLDEN=WOOL.yellow();
    private static final Block SHADE=DEEPSLATE_TILES;
    private static final Block TEAL=DARK_PRISMARINE;
    private static final Block RIM=CHISELED_DEEPSLATE;
    private static final Block GLINT=SEA_LANTERN;

    static void receiver(Stonework p){
        // Lift the old ceiling into a sprung masonry vault. The flared
        // mouth and its brass stem are the first thing seen from the south.
        for(int x=0;x<=20;x++)for(int z=0;z<=20;z++){
            int d=Math.min(Math.min(x,20-x),Math.min(z,20-z));
            int top=Math.min(16,10+d*2);
            p.post(x,9,z,top-1,d==0?DEEPSLATE_BRICKS:AIR);
            p.put(x,top,z,(z%6==4 || x%6==4)?TEAL:SHADE);
            if(d<3)p.post(x,top+1,z,Math.min(16,top+2),RIM);
            if(d>3 && (z==4 || z==16)){
                p.put(x,8,z,AIR);
                p.put(x,15,z,BEAM);
            }
        }
        p.across(3,8,10,17,AIR);
        for(int s:new int[]{-1,1}){
            for(int z:new int[]{4,10,16}){
                int x=10+8*s;
                p.post(x,6,z,12,STRIPPED_SPRUCE_LOG);
                p.put(x,8,z,VERDIGRIS);
                p.rib(x,11,z,x-3*s,14,z,BEAM);
                p.put(x-2*s,13,z,BRONZE);
                if(z!=10)p.lamp(x-2*s,12,z,2,true);
            }
            p.post(10+3*s,3,2,9,RIM);
            p.post(10+3*s,3,18,9,RIM);
            p.post(10+3*s,4,18,7,TEAL);
            p.put(10+3*s,6,17,BRONZE);
            for(int z=1;z<=19;z++){
                p.put(10+2*s,2,z,z%4==0?BRONZE:TEAL);
                if(z%3==1)p.put(10+s,2,z,VERDIGRIS);
            }
            p.post(10+5*s,4,17,7,STRIPPED_DARK_OAK_LOG);
            p.put(10+5*s,7,17,BRONZE);
        }
        for(int d:new int[]{-1,1}){
            p.across(9,8,16,11,AIR);
            p.rib(10+d*5,8,17,10+d*4,11,17,BEAM);
            p.rib(10+d*4,11,17,10+d*2,14,17,BRONZE);
            p.put(10+d*3,8,17,BEAM);
        }
        for(int a:new int[]{7,13})p.lamp(a,7,17,1,false);

        // The small timber frame over the instrument desk sits above
        // the lever and leaves the entrance, listener and crop bed alone.
        for(int z:new int[]{4,15}){
            p.post(14,3,z,7,BEAM);
            p.put(14,6,z,BRONZE);
            p.across(13,7,z,19,BEAM);
            p.put(13,6,z,LIGHT);
        }
        for(int i=0;i<4;i++){
            int x=12+i;
            p.box(x,7+i,3,x,7+i,16,i%2==0?TEAL:VERDIGRIS);
            p.box(18-i,7+i,3,18-i,7+i,16,TEAL);
            for(int z:new int[]{3,16})p.across(x,7+i,z,18-i,SPRUCE_PLANKS);
        }
        p.along(15,11,3,16,BEAM);
        p.along(14,8,4,14,STRIPPED_SPRUCE_LOG);
        p.put(15,8,16,STAINED_GLASS.orange());
        p.put(15,8,15,LIGHT);
        p.put(15,8,3,LIGHT);
        p.lamp(13,7,12,1,false);
        p.lamp(13,7,8,1,false);

        // The rim is thicker than the bell. Use overlapping courses,
        // leaving a dark hollow into which the player can look.
        p.box(13,8,4,15,12,6,BRONZE);
        p.frame(13,11,4,15,6,GILT);
        p.box(10,10,4,14,12,6,RUSSET);
        p.put(14,12,5,LIGHT);
        for(int step=0;step<=7;step++){
            int z=3+step,cy=11;
            double r=1.55+step*.1+step*step*.056;
            for(int u=-5;u<=5;u++)for(int v=-5;v<=5;v++){
                double m=Math.hypot(u,v);
                if(m>r+.38)continue;
                boolean rib=u==0 || v==0 || Math.abs(u)==Math.abs(v);
                Block b=m<r-1.48?(step==0?POLISHED_BLACKSTONE:AIR)
                    :step==7?(rib?LIGHT:GILT)
                    :step==2 || step==5?(rib?GOLDEN:RUSSET)
                    :rib?BRONZE:step<4?BELL:RUSSET;
                p.put(10+u,cy+v,z,b);
            }
        }
        p.put(10,11,3,LIGHT);
        p.put(10,11,4,STAINED_GLASS.orange());
        for(int z:new int[]{7,13})p.put(10,8,z,AIR);
        p.put(10,15,10,GILT);
        // Replace lamp tails originally seated in an eight-block roof.
        for(int a:new int[]{6,14})for(int z:new int[]{4,16})p.put(a,8,z,BEAM);
        p.put(15,8,10,BEAM);
    }

    static void choir(Stonework p,int height){
        // Raise just the north nave. The south end of the roof at 11
        // remains the landing for shafts in saves with different depths.
        int top=height==BellSanctumRules.ROOM?20:Math.min(20,height-BellSanctumRules.ABOVE-2);
        for(int x=1;x<=33;x++)for(int z=1;z<=22;z++){
            int d=Math.min(Math.min(x-1,33-x),Math.min(z-1,22-z));
            int cap=Math.min(top,11+2*d);
            p.post(x,11,z,cap-1,AIR);
            p.put(x,cap,z,Math.floorMod(x+2*z,5)==0?TEAL:SHADE);
            p.post(x,cap+1,z,Math.min(top,cap+2),DEEPSLATE_BRICKS);
            if(d>0 && x>6 && x<28)p.put(x,10,z,AIR);
            if(z==17 && d>1)p.put(x,cap-1,z,TEAL);
            if(x==17 && z%4==1)p.put(x,cap,z,GLINT);
        }
        for(int x=12;x<=22;x++)for(int z=2;z<=10;z++){
            if(z<8 && x>=13 && x<=21)p.post(x,7,z,9,AIR);
        }
        p.across(14,6,6,20,BEAM);
        p.across(14,6,7,20,TEAL);
        p.put(17,6,7,GLINT);
        for(int a:new int[]{10,24}){
            p.post(a,7,17,top-2,IRON_CHAIN);
            p.lamp(a,8,17,1,true);
        }
        p.post(17,7,10,9,AIR);
        p.post(17,7,24,9,AIR);
        for(int side:new int[]{-1,1}){
            int a=17+side*12;
            for(int z:new int[]{5,15,26}){
                int h=z==26?10:Math.min(15,top-1);
                p.box(a-1,3,z-1,a+1,h,z+1,SHADE);
                p.frame(a-1,4,z-1,a+1,z+1,TEAL);
                p.frame(a-1,8,z-1,a+1,z+1,POLISHED_DEEPSLATE);
                p.post(a,5,z+1,7,STAINED_GLASS.cyan());
                p.post(a,5,z,7,GLINT);
                p.put(a,8,z+1,BRONZE);
                p.post(a-side,5,z,7,VERDIGRIS);
                if(z!=26){
                    p.put(a,h,z+1,GLINT);
                    p.put(a,h-1,z+1,GILT);
                }
            }
            for(int z:new int[]{9,19,30}){
                int x=17+side*15;
                p.post(x,3,z,9,TEAL);
                p.post(x-side,4,z,7,RIM);
                p.put(x-side,7,z,GLINT);
                p.post(x,4,z-1,8,SILK);
                p.post(x,4,z+1,8,SILK);
                p.put(x,6,z,GILT);
            }
            for(int j=-12;j<=12;j++){
                int offset=2+Math.abs(j)/5;
                int u=17+side*offset;
                if(Math.abs(j)<3 || Math.abs(j)>10)continue;
                p.put(u,2,17+j,Math.abs(j)==8?GLINT:TEAL);
                p.put(17+j,2,u,Math.abs(j)==8?GLINT:TEAL);
            }
        }
        if(top<18){
            p.across(11,top-1,7,23,MILK);
            for(int a=13;a<=21;a+=4){
                p.post(a,8,7,top-2,IRON_CHAIN);
                p.put(a,9,7,BRONZE);
                p.put(a,8,7,LIGHT);
                p.put(a,7,7,GILT);
            }
            return;
        }
        // A nave the width of the ring, upheld by a pair of listening
        // figures. One hand cups the ear. The other holds the arc.
        for(int side:new int[]{-1,1}){
            supplicant(p,17+side*9,7,-side);
            for(int n=0;n<=13;n++){
                int x=17+n*side;
                int h=top-1-(n*2+1)/5;
                p.box(x,h-2,6,x,h,8,TEAL);
                p.post(x,h-1,9,h,VERDIGRIS);
                p.put(x,h,10,MILK);
                p.put(x,h-2,9,POLISHED_DIORITE);
                if(n%3==1)p.put(x,h-1,9,GLINT);
                if(n<=2)p.put(x,h-1,10,SILK);
            }
        }
        int beam=top-2;
        p.across(15,beam,11,19,GILT);
        p.post(17,beam-1,11,beam+1,LIGHT);
        p.post(17,15,7,beam,IRON_CHAIN);
        // Bronze bell, hollow inside. Thin stripes below the shoulder,
        // four raised casting seams and a glass inset on the lip.
        for(int y=8;y<=15;y++){
            double radius=switch(y){case 8->4.6;case 9->3.9;case 10,11->3.5;case 12,13->3.1;case 14->2.4;default->1.5;};
            for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){
                double d=Math.hypot(x,z);
                if(d>radius+.37)continue;
                boolean seam=x==0 || z==0;
                Block block=d<radius-1.1?AIR:seam?LIGHT:y==8 || y==13?GILT:y==10?BRONZE:OCHRE;
                if(y==9 && Math.abs(x)==Math.abs(z))block=GOLDEN;
                p.put(17+x,y,7+z,block);
            }
        }
        p.post(17,8,7,14,IRON_CHAIN);
        p.put(17,7,7,BRONZE);
        p.put(17,8,12,LIGHT);
        p.put(17,9,11,STAINED_GLASS.cyan());
        p.put(17,10,11,GILT);
    }

    private static void supplicant(Stonework p,int x,int z,int s){
        for(int h=3;h<=10;h++){
            int r=h<=5?2:1;
            octagon(p,x,h,z,r,h==3?RIM:h==4?TEAL:MILK,POLISHED_DIORITE);
            p.put(x,h,z+r,h==8?GILT:QUARTZ_PILLAR);
            p.put(x-s*r,h,z,SILK);
            p.put(x+s*r,h,z+1,VERDIGRIS);
        }
        p.box(x-1,11,z-1,x+1,13,z+1,MILK);
        p.put(x,11,z+1,BEAM);p.put(x,12,z+1,RIM);
        p.put(x,13,z+2,POLISHED_DIORITE_SLAB);
        p.put(x,12,z,GLINT);
        p.put(x,12,z+1,STAINED_GLASS.cyan());
        p.rib(x-s,9,z,x-2*s,10,z+1,POLISHED_DIORITE);
        p.post(x-2*s,10,z+1,12,MILK);
        p.rib(x+s,9,z,x+s*3,11,z,MILK);
        p.rib(x+s*3,11,z,x+s*4,14,z,POLISHED_DIORITE);
        p.put(x+s*4,13,z+1,GILT);
        p.put(x+s*4,15,z,MILK);
        for(int i=0;i<=3;i++){
            int u=x-s*(1+i/2);
            p.post(u,5+i,z+2,6+i,SILK);
            p.put(u,5+i,z+2,TEAL);
        }
    }
}
