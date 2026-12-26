package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.HighStreet.*;

/** The abbey's winter garden, grown around a tree that survived the
 * flood. A clear central gate opens both sides of the lantern roof. */
final class PhysicGarden {
    private PhysicGarden(){}
    private static final Block GLASS_ROOF=STAINED_GLASS.cyan();

    static void build(Stonework p){
        var center=p.facade(0,0,-3,SOUTH);
        glass(center);
        cherry(center);
        for(int s:SIDES){
            shop(p.facade(13*s,0,7,SOUTH),s);
            pool(p,s);
            p.post(16*s,1,-12,6,CHERRY_LOG);
            base(p,16*s,1,-12,1,1,0,BOND);
            p.post(16*s,2,-12,6,CHERRY_LOG);
            for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++){
                int r=a*a+b*b;
                if(r>5)continue;
                for(int y=r>1?5:4;y<=8-r/3;y++)p.leaf(16*s+a,y,-12+b,CHERRY_LEAVES);
            }
            for(int z:new int[]{-8,-2,3}){
                p.put(s*14,1,z,MOSS_BLOCK);
                p.leaf(s*14,2,z,FLOWERING_AZALEA_LEAVES);
                p.put(s*15,1,z,GRASS_BLOCK);
                p.put(s*15,2,z,CORNFLOWER);
                p.put(s*16,1,z,CHISELED_QUARTZ_BLOCK);
                p.put(s*16,2,z,LANTERN);
            }
        }
    }

    private static void glass(Stonework p){
        base(p,0,0,0,11,11,6,WHITE);
        for(int x=-11;x<=11;x++)for(int z=-11;z<=11;z++){
            int a=Math.abs(x),b=Math.abs(z),r=a+b;
            if(r>16 || Math.max(a,b)<11 && r!=16)continue;
            boolean edge=Math.min(a,b)==5 || a==b || x*z==0;
            p.put(x,1,z,BOND);
            p.put(x,2,z,edge?WHITE:TEAL);
            p.post(x,3,z,12,edge?QUARTZ_PILLAR:PEARL);
            p.put(x,11,z,edge?GOLD:TEAL);
            p.put(x,13,z,MINT);
            if(edge){
                p.put(x,4,z,GOLD);
                p.put(x,12,z,CHISELED_QUARTZ_BLOCK);
                p.put(x,14,z,GOLD);
            }
            if(Math.max(a,b)<11)p.put(x,10,z,SEA_LANTERN);
        }
        for(var f:FACES){
            var door=p.facade(0,0,0,f);
            if(f==NORTH || f==SOUTH){
                arch(door,0,1,11,4,7,5,1,WHITE,BOND);
                mould(door,0,2,13,5,6,5,BRASS);
                for(int u:SIDES){
                    door.post(u*6,1,12,13,QUARTZ_PILLAR);
                    door.put(u*6,5,12,GOLD);
                    door.put(u*6,13,12,GOLD);
                    door.put(u*6,14,12,LANTERN);
                    door.put(u*5,1,13,BOND);
                    door.put(u*5,2,13,WHITE);
                    door.put(u*5,3,13,LANTERN);
                }
            }else{
                arch(door,0,1,11,1,4,3,1,WHITE,BOND);
                for(int s:SIDES)lancet(door,4*s,4,11,1,5,2,PEARL,AZURE);
            }
            door.across(-6,13,11,6,MINT);
            door.across(-4,14,11,4,BRASS);
        }

        // Lower faceted skirt and narrower top cupola. At every change
        // of width, make the new ring bear on a shoulder of the last.
        int[] radii={11,11,11,10,10,9,9,8,7,7,7,6,5,4,3,1};
        for(int i=0;i<radii.length;i++){
            int r=radii[i],y=14+i;
            int bevel=(int)Math.round(r*.528);
            int next=i+1<radii.length?radii[i+1]:0;
            for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
                int a=Math.abs(x),b=Math.abs(z);
                if(a+b>2*r-bevel)continue;
                int d=Math.max(a,b);
                if(d<next && a+b<2*next-(int)Math.round(next*.528))continue;
                boolean rib=a==0 || b==0 || Math.min(a,b)==r-bevel || a==b;
                Block block=i==8 || i==11?MINT:i==0?TEAL:i%4==0?WATERGLASS:GLASS_ROOF;
                if(rib)block=(i%4==0 || i>10)?GOLD:BRASS;
                p.put(x,y,z,block);
            }
        }
        p.post(0,29,0,37,GOLD);
        p.put(0,30,0,SEA_LANTERN);
        for(int s:SIDES){
            p.across(-2,34,0,2,GOLD);
            p.along(0,34,-2,2,GOLD);
            for(int t:SIDES){
                p.put(s,34+t,0,BRASS);
                p.put(0,34+t,s,BRASS);
            }
            p.put(s*3,34,0,LIT);
            p.put(0,34,s*3,LIT);
        }
        p.put(0,38,0,END_ROD);
    }

    private static void cherry(Stonework p){
        base(p,0,1,0,4,4,2,MINT);
        base(p,0,1,0,3,3,2,GRASS_BLOCK);
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
            int r=x*x+z*z;
            if(r>10)continue;
            if(r<=4)p.put(x,2,z,MOSS_BLOCK);
            else p.put(x,2,z,(x*z)%2==0?PINK_TULIP:AZURE_BLUET);
        }
        for(int s:SIDES){
            p.stair(4*s,2,0,QUARTZ_STAIRS,s>0?WEST:EAST);
            for(int z:new int[]{-1,1}){
                p.put(s*4,2,z,CHISELED_QUARTZ_BLOCK);
                p.put(s*4,3,z,LANTERN);
                p.put(s*7,1,z*4,CHISELED_QUARTZ_BLOCK);
                p.put(s*7,2,z*4,POTTED_FERN);
            }
        }
        p.box(-1,2,-1,1,5,1,CHERRY_LOG);
        p.post(0,5,0,15,CHERRY_LOG);
        p.post(1,5,0,10,CHERRY_LOG);
        for(int k=0;k<9;k++){
            double a=2*Math.PI*k/9;
            int dx=(int)Math.round(Math.cos(a)*6);
            int dz=(int)Math.round(Math.sin(a)*6);
            int y=10+(k*5)%4;
            p.rib(0,3,0,dx/2,2,dz/2,CHERRY_LOG);
            p.rib(0,5+k%3,0,dx/2,y-1,dz/2,CHERRY_LOG);
            p.rib(dx/2,y-1,dz/2,dx,y,dz,CHERRY_LOG);
            p.post(dx,y,dz,y+2,CHERRY_LOG);
            cluster(p,dx,y+2,dz,3,k);
            if(k%2==1){
                p.lamp(dx,y-1,dz,2,false);
                p.put(dx,y,dz,CHERRY_LOG);
            }
        }
        cluster(p,0,16,0,5,31);
    }

    private static void cluster(Stonework p,int x,int y,int z,int r,int seed){
        for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
            int d=a*a+b*b;
            if(d>r*r+1)continue;
            int k=OathholdOrigin.hash(a,seed,b);
            int peak=d>r*r*.66?0:d>r?1:2;
            for(int i=k%3==0?-2:-1;i<=peak;i++){
                if(k<6 && i==peak)continue;
                if(k>92 && i==0)p.put(x+a,y+i,z+b,WOOL.pink());
                else p.leaf(x+a,y+i,z+b,CHERRY_LEAVES);
            }
            if(k<16 && d>=r*r-2){
                p.leaf(x+a,y-2,z+b,CHERRY_LEAVES);
                p.leaf(x+a,y-3,z+b,CHERRY_LEAVES);
                p.put(x+a,y-4,z+b,SPORE_BLOSSOM);
            }
        }
    }

    private static void pool(Stonework p,int sign){
        var a=p.facade(10*sign,0,13,SOUTH);
        base(a,0,0,0,5,2,1,PALE);
        base(a,0,-1,0,4,1,1,TEAL);
        base(a,0,0,0,4,1,1,WATER);
        for(int u:SIDES){
            a.put(u*2,1,0,LILY_PAD);
            a.put(u*4,1,-1,POTTED_AZALEA);
            a.put(u*4,1,1,LANTERN);
        }
        for(int x=-3;x<=3;x++)a.put(x,-1,0,x%3==0?SEA_LANTERN:MINT);
    }

    private static void shop(Stonework p,int s){
        p.box(-3,1,-3,3,9,-3,BOND);
        for(int u:SIDES){
            p.post(u*3,1,0,9,QUARTZ_PILLAR);
            p.post(u*3,1,-5,9,QUARTZ_PILLAR);
            p.along(u*3,9,-5,0,BOND);
            p.put(u*3,2,0,TEAL);
            p.put(u*3,8,0,GOLD);
            p.lamp(u*2,7,0,2,false);
            p.put(u*2,8,0,BOND);
        }
        p.across(-3,9,0,3,WHITE);
        p.across(-3,1,-2,3,CHERRY_PLANKS);
        p.across(-2,3,-2,2,CHERRY_PLANKS);
        for(int i=-2;i<=2;i++){
            p.put(i,2,-2,i%2==0?POTTED_LILY_OF_THE_VALLEY:POTTED_RED_TULIP);
            p.put(i,4,-2,i%2==0?FLOWER_POT:POTTED_BAMBOO);
        }
        p.across(-2,1,1,2,BAR);
        p.put(s*2,2,1,BREWING_STAND);
        p.put(-s*2,2,1,LANTERN);
        p.put(s,2,1,POTTED_FERN);
        mould(p,0,1,0,3,5,4,WHITE);
        for(int i=-3;i<=3;i++){
            p.post(i,9,0,14-Math.abs(i)*2,BOND);
            p.post(i,9,-5,14-Math.abs(i)*2,BOND);
        }
        pitch(p,0,9,1,-6,4,6,MINT,TEAL);
        lancet(p,0,10,0,1,1,2,HONEY,PEARL);
        p.post(0,15,1,17,GOLD);
        p.put(0,18,1,END_ROD);
    }
}
