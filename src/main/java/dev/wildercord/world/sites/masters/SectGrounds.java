package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The outer wall opens into a high woodland on the west. On the east,
 * the water mill stands above a spring and two real, irrigated fields.
 * Stay inside the eight-chunk reference range of the parent structure. */
final class SectGrounds {
    private final SchoolPlan.Drawing land;
    private final Stonework p;
    private final SectSilk silk;

    private SectGrounds(SchoolPlan.Drawing drawing,SectSilk silk){
        land=drawing;
        p=drawing.p;
        this.silk=silk;
    }

    static void extend(SchoolPlan.Drawing land,SectSilk silk){
        var fields=new SectGrounds(land,silk);
        for(int sign:SIDES)fields.gate(sign);
        fields.preserve();
        fields.farm();
    }

    private void gate(int sign){
        var q=p.at(sign*80,0,0,sign<0?WEST:EAST);
        q.box(-2,1,-1,2,5,1,AIR);
        for(int s:SIDES){
            q.post(s*3,1,0,9,silk.lacquer());
            q.post(s*3,1,0,2,CHISELED_STONE_BRICKS);
            q.put(s*3,6,0,BRASS);
            q.lamp(s*3,6,-1,2,false);
            q.lamp(s*3,6,1,2,false);
        }
        q.across(-5,7,0,5,WOOD);
        q.across(-4,8,0,4,silk.thread());
        q.put(0,7,0,silk.light());
        TempleTiers.roof(q,0,9,0,6,3,3,silk.tile(),WOOD,silk.thread());
        for(int u=-1;u<=1;u++)for(int z=-9;z<=2;z++)
            q.put(u,0,z,u==0?POLISHED_ANDESITE:STONE_BRICKS);
    }

    private void preserve(){
        for(int d=82;d<=115;d++)for(int z=-29;z<=29;z++){
            int x=-d,n=grain(x,0,z);
            int edge=Math.min(115-d,Math.min(29-Math.abs(z),Math.max(0,139-d-Math.abs(z))));
            if(d+Math.abs(z)>139)continue;
            int y=Math.max(0,5-edge);
            if(Math.abs(z)<13 && d<110)y=0;
            if(d>=112 || Math.abs(z)>25){
                y+=n%3;
                if(n<8)y+=2;
            }
            boolean onPath=Math.abs(z+Math.round(Math.sin(d*.31)))<=1 || (Math.abs(d-94)<=1 && Math.abs(z)<17);
            land.floor(x,y,z,onPath?n<29?COARSE_DIRT:DIRT_PATH:
                y==0?(n<31?MOSS_BLOCK:GRASS_BLOCK):(n<35?ANDESITE:n<67?MOSSY_COBBLESTONE:MOSS_BLOCK));
            if(y>0)p.post(x,0,z,y-1,n<34?MOSSY_COBBLESTONE:STONE);
            if(!onPath && y==0 && n<28)p.put(x,1,z,n<6?LILY_OF_THE_VALLEY:n<11?FERN:SHORT_GRASS);
            if(y>0 && n<13)p.leaf(x,y+1,z,silk.tree());
        }
        // A weathered trail descends into an open glade. No pens or
        // livestock here. Older cedars shelter a small hunter's shelter.
        for(int[] v:new int[][]{{88,-15,10},{91,11,13},{87,21,15},{103,17,15},{107,6,16},
            {103,-10,17},{99,-16,9},{94,-21,14},{106,-20,13},{107,22,16},{90,-6,12}})
            cedar(-v[0],v[1],v[2]);
        for(int s:SIDES){
            for(int x=87;x<=107;x+=10){
                p.post(-x,1,4*s,2,ANDESITE_WALL);
                p.put(-x,3,4*s,LANTERN);
            }
        }
        var q=p.at(-98,0,19,SOUTH);
        q.box(-4,0,-3,4,0,3,SPRUCE_PLANKS);
        for(int a:SIDES)for(int b:SIDES){
            q.post(a*4,1,b*3,6,WOOD);
            q.lamp(a*3,5,b*3,2,false);
        }
        q.box(-3,1,3,3,4,3,SPRUCE_PLANKS);
        q.across(-2,3,3,2,SPRUCE_FENCE);
        q.across(-4,6,-3,4,WOOD);
        q.across(-4,6,3,4,WOOD);
        q.box(-4,1,-1,-4,1,2,HAY_BLOCK);
        q.box(4,1,0,4,2,2,SPRUCE_LOG);
        q.put(-3,1,2,FLETCHING_TABLE);
        q.put(3,1,2,CRAFTING_TABLE);
        TempleTiers.roof(q,0,7,0,6,5,4,silk.tile(),WOOD,silk.thread());
        for(int z:new int[]{-14,-7,7,14}){
            p.post(-110,1,z,3,STRIPPED_SPRUCE_LOG);
            p.put(-109,2,z,TARGET);
            p.put(-110,4,z,SPRUCE_SLAB);
        }
    }

    private void cedar(int x,int z,int height){
        p.post(x,1,z,height,SPRUCE_LOG);
        for(int j=5;j<=height+3;j+=2){
            int r=Math.min(4,(height+4-j)/3+1);
            int lean=(j%4==1?-1:1);
            p.rib(x,j-1,z,x+r*lean-lean,j,z,SPRUCE_LOG);
            for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
                int n=grain(x+a,j,z+b);
                if(a*a+b*b>r*r+n%4 || a==0 && b==0 && j<=height)continue;
                p.leaf(x+a,j,z+b,n<25?silk.tree():SPRUCE_LEAVES);
                if(n<27)p.leaf(x+a,j-1,z+b,SPRUCE_LEAVES);
                if(Math.abs(a)+Math.abs(b)<r)p.leaf(x+a,j+1,z+b,SPRUCE_LEAVES);
            }
        }
    }

    private void farm(){
        land.tile(82,0,-26,114,26,GRASS_BLOCK);
        for(int x=82;x<=114;x++){
            for(int s:SIDES)p.put(x,1,s*26,SPRUCE_FENCE);
            p.along(x,0,-1,1,x%4==0?POLISHED_ANDESITE:DIRT_PATH);
        }
        p.along(114,1,-25,25,SPRUCE_FENCE);
        for(int x:new int[]{91,101,109}){
            for(int z=-21;z<=-6;z++){
                for(int u=-3;u<=3;u++){
                    if(x==109 && u==3)continue;
                    if(u==0){
                        land.floor(x,-1,z,z%6==0?SEA_LANTERN:CLAY);
                        p.put(x,0,z,WATER);
                        continue;
                    }
                    p.put(x+u,0,z,FARMLAND.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.FarmlandBlock.MOISTURE,7));
                    var crop=(net.minecraft.world.level.block.CropBlock)(x==109?CARROTS:WHEAT);
                    int age=z==-6?7:3+grain(x+u,0,z)%5;
                    p.put(x+u,1,z,crop.getStateForAge(age));
                }
            }
        }
        for(int x:new int[]{86,97,104,112})for(int z:new int[]{-23,-4}){
            p.post(x,1,z,3,SPRUCE_FENCE);
            p.put(x,4,z,LANTERN);
        }
        var q=p.at(96,0,-3,NORTH);
        for(int x=-2;x<=2;x++)for(int z=-1;z<=1;z++){
            if(Math.abs(x)==2 || Math.abs(z)==1)q.put(x,0,z,STONE_BRICKS);
            else{
                land.floor(x+96,-1,-3,SEA_LANTERN);
                q.put(x,0,z,WATER);
            }
        }
        for(int s:SIDES){
            q.post(s*2,1,0,7,SPRUCE_LOG);
            q.corbel(s*2,6,1,SPRUCE_STAIRS,SOUTH);
            q.corbel(s*2,6,-1,SPRUCE_STAIRS,NORTH);
            q.lamp(s*2,4,1,1,false);
        }
        q.across(-3,4,0,3,SPRUCE_LOG);
        q.post(-1,2,0,3,IRON_CHAIN);
        q.put(-1,1,0,CAULDRON);
        TempleTiers.roof(q,0,8,0,4,3,2,silk.tile(),WOOD,silk.thread());
        mill();
    }

    private void mill(){
        var m=p.at(95,0,14,NORTH);
        m.box(-7,0,-7,7,0,7,STONE_BRICKS);
        for(int side:SIDES){
            var row=m.at(0,0,7*side,side>0?NORTH:SOUTH);
            for(int x=-7;x<=7;x++){
                if(Math.abs(x)<2)continue;
                boolean beam=Math.abs(x)==7 || Math.abs(x)==2;
                row.post(x,1,0,7,beam?WOOD:WHITE);
                if(!beam)row.post(x,3,0,4,SPRUCE_FENCE);
            }
            row.across(-7,6,0,7,WOOD);
            m.box(side*7,1,-6,side*7,6,6,SPRUCE_PLANKS);
            m.box(side*7,2,-5,side*7,5,5,DARK_OAK_FENCE);
            m.lamp(side*2,5,-8,2,false);
            m.post(6*side,1,5,3,HAY_BLOCK);
            m.put(4*side,1,-4,COMPOSTER);
            m.put(5*side,1,-4,BARREL);
        }
        m.box(-7,8,-7,7,8,7,WOOD);
        TempleTiers.roof(m,0,9,0,9,9,5,silk.tile(),WOOD,silk.thread());
        TempleTiers.gable(m,0,9,-9,6,6,3,WOOD,silk.tile(),silk.thread());
        // A second, smaller storey vents steam over the water paddles.
        TempleTiers.tier(m,0,12,0,4,4,5,3,3,WOOD,silk.glass(),silk.thread(),silk.tile());
        for(int x=103;x<=111;x++)for(int z=4;z<=23;z++){
            land.floor(x,-1,z,z%7==0?SEA_LANTERN:PRISMARINE);
            p.put(x,0,z,WATER);
        }
        m.across(0,6,0,16,STRIPPED_SPRUCE_LOG);
        m.post(16,1,0,7,STONE_BRICKS);
        m.put(16,8,0,LANTERN);
        for(int x:new int[]{11,14})for(int d=-6;d<=6;d++)for(int y=-6;y<=6;y++){
            double r=Math.hypot(d,y);
            if(r>6.45)continue;
            if(r>5.39 || r<1.51){
                m.put(x,6+y,d,r>6.08?BRASS:WOOD);
                if(x==11 && (d+y)%2==0)m.across(x,6+y,d,14,SPRUCE_PLANKS);
            }else if(d==0 || y==0 || Math.abs(y)==Math.abs(d))
                m.put(x,6+y,d,STRIPPED_SPRUCE_LOG);
        }
    }
}
