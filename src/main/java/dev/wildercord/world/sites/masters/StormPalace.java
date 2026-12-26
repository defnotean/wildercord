package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.TempleTiers.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** Two schools reached by climbing the standards. The first keeps
 * prayer slips in the throat of the wind. The second holds a charged
 * sword between the conductors of a broken basilica. */
final class StormPalace extends GreatCourt {
    private static final Block JADE=DARK_PRISMARINE;
    private static final Block MARBLE=SMOOTH_QUARTZ;
    private static final Block CLOUD=STAINED_GLASS.white();
    private static final Block WAVE=STAINED_GLASS.lightBlue();
    private static final Block STORM=POLISHED_DEEPSLATE;
    private static final Block PLATE=CHISELED_DEEPSLATE;
    private static final Block BOLT=GOLD_BLOCK;

    private StormPalace(SchoolPlan.Drawing plan,boolean thunder){
        super(plan,thunder?
            new SchoolPlan.Stone(DEEPSLATE,DEEPSLATE_BRICKS,PLATE,POLISHED_ANDESITE,STONE_BRICK_STAIRS,GLOW,AMBER):
            new SchoolPlan.Stone(TUFF,STONE_BRICKS,CHISELED_STONE_BRICKS,SMOOTH_STONE,STONE_BRICK_STAIRS,SEA_LANTERN,JADE));
    }
    static void raise(SchoolPlan.Drawing plan,boolean thunder){
        var court=new StormPalace(plan,thunder);
        if(thunder)court.strike();
        else court.wind();
    }

    private void wind(){
        court(33,44,8);
        for(int s:SIDES){
            crag(s*17,-32,10,15,-2,STONE_BRICKS);
            crag(s*43,0,21,31,17,MOSS_BLOCK);
            crag(s*39,-26,17,21,8,MOSS_BLOCK);
            crag(s*24,33,19,24,21,STONE_BRICKS);
            plinth(s*17,-32,6,7,-4,2,POLISHED_ANDESITE);
            GaleWings.lion(p,s);
            for(int i=0;i<3;i++){
                int a=s*(33+i*6),v=-28-i*3;
                crag(a,v,5,5,9-i*3,MOSS_BLOCK);
                pine(a,9-i*3,v,6+i*3,s);
            }
            // Two exposed drops in each aqueduct, lit behind glass.
            for(int u:new int[]{28,47}){
                int v=u==28?-24:-28;
                int h=u==28?28:21;
                p.box(u*s-4,h-2,v+1,u*s+4,h,-19,STONE_BRICKS);
                cascade(s*u,v,h,-7);
                for(int a:SIDES){
                    int c=s*(u+5*a);
                    p.post(c,1,v,h+2,CHISELED_STONE_BRICKS);
                    p.put(c,h+3,v,SEA_LANTERN);
                    p.along(c,h+1,v,-19,JADE);
                }
            }
            int x=s*43;
            cascade(x,-5,19,-17);
            gallery(x,17,1);
            gallery(s*24,21,33);
            skyRock(s*48,99,24,7);
            skyRock(s*52,56,-28,4);
            skyRock(s*30,107,23,5);
            gatePillar(s);
        }
        // A deep timber transom. The ends curl nearly nine blocks up.
        for(int x=-36;x<=36;x++){
            int d=Math.abs(x);
            int arch=(int)Math.round(Math.pow(Math.max(0,d-23)/13.0,2.7)*7);
            int h=76+arch;
            for(int z=-14;z<=-6;z++){
                p.post(x,h-6,z,h-2,JADE);
                p.put(x,h-6,z,d%4==0?BRASS:NIGHT);
                p.put(x,h-1,z,VERDIGRIS);
                p.put(x,h,z,BRASS);
                if(d>=34)p.put(x,h-2,z,AMBER);
                if(d%6==0 && z<=-12)p.put(x,h-3,z,PRISMARINE_BRICKS);
            }
            if(d<=29){
                p.box(x,59,-12,x,63,-8,JADE);
                p.put(x,59,-12,VERDIGRIS);
                if(d%5==0)p.lamp(x,58,-11,2,false);
            }
            if(d>33)p.put(x,h+1,-10,GLOW);
        }
        p.box(-4,59,-15,4,75,-13,BRASS);
        p.panel(-4,75,-16,new Block[]{BRASS,AMBER,JADE,GLOW,WHITE},
            "011111110","132222231","122242221","122242221","122141221","121141121","122141221","122242221",
            "122242221","122242221","122242221","122242221","122232221","122212221","132222231","011111110");
        shrineRope();
        for(int s:SIDES){
            int x=s*18;
            tier(p,x,75,-10,6,5,8,3,4,MARBLE,CLOUD,BRASS,PRISMARINE_BRICKS);
            spike(p,x,86,-10,s,9,0,2,JADE,BRASS,GLOW);
            for(int i=0;i<3;i++)riser(s,12+i*4,28,5+i*5);
        }
        GaleWings.fly(p);
    }

    private void gatePillar(int s){
        int x=s*18;
        pier(p,x,0,-10,7,11,STONE_BRICKS,CHISELED_STONE_BRICKS,JADE);
        pier(p,x,10,-10,5,35,POLISHED_DIORITE,WHITE,BRASS);
        pier(p,x,35,-10,4,75,WHITE,MARBLE,JADE);
        for(int j:new int[]{12,32,55,65}){
            int d=j>=55?5:6;
            p.frame(x-d,j-1,-10-d,x+d,-10+d,BRASS);
            p.frame(x-d,j,-10-d,x+d,-10+d,AMBER);
            p.frame(x-d,j+1,-10-d,x+d,-10+d,NIGHT);
            p.box(x-d-1,j+2,-11-d,x+d+1,j+2,-9+d,j==32?WHITE:JADE);
        }
        for(int j=15;j<31;j+=3)for(int u:SIDES)p.put(x+u*3,j,-15,SEA_LANTERN);
        for(int i=0;i<=22;i++){
            int a=x+i*s;
            int h=28+(int)Math.round(9*Math.pow(1-i/22.0,2));
            p.box(a,h-2,-20,a,h,-11,WHITE);
            p.put(a,h,-21,JADE);
            if(i%4==0)p.put(a,h+1,-21,SEA_LANTERN);
            if(i==15 || i==5)p.box(a-1,1,-19,a+1,h-1,-16,POLISHED_ANDESITE);
        }
        for(int z=-22;z<32;z+=6)beacon(p,s*10,0,z,JADE,SEA_LANTERN);
    }

    private void shrineRope(){
        for(int x=-25;x<=25;x++){
            int d=Math.abs(x);
            int y=47+(int)Math.round(d*d*.025);
            p.box(x,y-1,-19,x,y+1,-17,Math.floorMod(x,5)<2?BRASS:STRIPPED_SPRUCE_LOG);
            p.put(x,y-1+Math.floorMod(x,3),-20,AMBER);
            if(d==7 || d==23)bell(x,y-1,-18,d<20?6:10);
            if(d%4==0 && d<=16){
                for(int i=0;i<10;i++){
                    int j=x+i%5/2;
                    p.across(j-1,y-2-i,-19,j,i==9?BRASS:i%5==0?POLISHED_DIORITE:MARBLE);
                }
            }
        }
    }

    private void gallery(int x,int y,int z){
        p.box(x-8,y-2,z-6,x+8,y,z+6,STONE_BRICKS);
        tier(p,x,y,z,7,5,9,3,5,MARBLE,CLOUD,BRASS,PRISMARINE_BRICKS);
        tier(p,x,y+12,z,5,4,7,3,4,MARBLE,WAVE,BRASS,PRISMARINE_BRICKS);
        spike(p,x,y+22,z,0,10,0,2,JADE,AMBER,GLOW);
    }

    private void skyRock(int x,int y,int z,int r){
        for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
            double d=Math.sqrt(a*a+b*b)/r;
            if(d>1)continue;
            int h=(int)((1-d)*r*2)+grain(a,x,b)%4;
            p.post(x+a,y-h,z+b,y-1,a%3==0?POLISHED_ANDESITE:TUFF);
            p.put(x+a,y,z+b,d<.78?MOSS_BLOCK:MOSSY_STONE_BRICKS);
            if(d>.8 && grain(a,x,b)<13)p.put(x+a,y+1,z+b,SEA_LANTERN);
        }
        pine(x,y,z,r,-Integer.signum(x));
        for(int i=0;i<r*4;i++){
            p.put(x,y-i,z-r,i%5==0?SEA_LANTERN:WAVE);
            if(i>7 && i%4==0)p.put(x+1,y-i,z-r,CLOUD);
        }
    }

    private void pine(int x,int y,int z,int h,int s){
        for(int j=0;j<=h;j++){
            int a=x+s*(j/4);
            p.post(a,y+j-1,z,y+j,STRIPPED_SPRUCE_LOG);
            if(j<h/2 || j%3!=h%3)continue;
            int r=1+(h-j)/2;
            for(int u=-r;u<=r;u++)for(int v=-r;v<=r;v++){
                if(Math.abs(u)+Math.abs(v)>r+1)continue;
                p.leaf(a+u,y+j+1,z+v,SPRUCE_LEAVES);
                if(Math.abs(u)+Math.abs(v)<r)p.leaf(a+u,y+j+2,z+v,SPRUCE_LEAVES);
            }
        }
    }

    private void cascade(int x,int z,int y,int floor){
        for(int i=-4;i<=4;i++){
            int end=floor+grain(i,y,z)%5;
            int v=z-Math.abs(i)/3;
            p.post(x+i,end,v,y,i%2==0?STAINED_GLASS.cyan():WAVE);
            p.post(x+i,end,v+1,y,i%3==0?SEA_LANTERN:CLOUD);
            for(int j=end+2;j<y;j+=3)p.put(x+i,j,v-1,i%3==0?CLOUD:WAVE);
            p.put(x+i,end,v-1,SEA_LANTERN);
        }
    }

    private void riser(int side,int x,int z,int h){
        int u=side*x;
        pier(p,u,0,z,1,h,STONE_BRICKS,POLISHED_DIORITE,BRASS);
        p.put(u,h+1,z,SEA_LANTERN);
    }

    private void strike(){
        court(33,46,9);
        for(int s:SIDES){
            crag(40*s,3,24,38,13,STORM);
            crag(45*s,-30,18,22,8,PLATE);
            crag(22*s,36,18,26,16,SLATE);
            plinth(s*28,-24,11,17,5,3,DEEPSLATE_BRICKS);
            conductor(s);
            spur(s*52,21,6,61,5);
            spur(s*46,-18,5,43,4);
            spur(s*27,-30,5,34,4);
            spur(s*19,34,15,51,4);
            pennant(p,s*27,32,-36,21,NIGHT,BOLT);
            arch(p,s*46,11,13,9,30,43,4,STORM,SLATE,PLATE);
            // Two suspension lines meet the guard at different depths.
            // Run a short downhaul through the low link to each bell.
            chain(p,s*33,101,-3,s*9,97,-10,11,NIGHT,BRASS);
            chain(p,s*26,100,-2,s*12,99,-10,6,PLATE,BRASS);
            chain(p,s*34,98,-3,s*19,51,33,7,BRASS,SLATE);
            p.rib(s*14,91,-9,s*14,85,-8,NIGHT);
            bell(s*14,87,-8,9);
            arch(p,s*45,2,-4,13,39,55,6,STORM,PLATE,BRASS);
            arch(p,s*44,0,-15,11,16,29,5,DEEPSLATE_BRICKS,SLATE,PLATE);
            // Extend the lightning beyond the black pennants and down
            // the exposed faces of the outer buttresses.
            bolt(s,-25,new int[][]{{47,48},{49,38},{46,34},{51,36},{48,29},
                {57,22},{53,18},{58,16},{59,9},{55,6}});
            bolt(s,-25,new int[][]{{50,28},{45,23},{41,25},{38,17}});
            for(int j=0;j<4;j++){
                int u=s*(38+6*j),z=-23+j*2,h=18-j*4;
                pier(p,u,-4,z,2,h,STORM,PLATE,SLATE);
                spike(p,u,h,z,0,6,0,2,SLATE,PLATE,AMBER);
                p.post(u,h-6,z-3,h-1,GLOW);
                p.box(u-2,h-2,z-2,u+2,h,2,STORM);
            }
            stairs(s);
        }
        // The high arch is set back from the blade. The horizontal walk
        // has teeth like the crown of each conductor.
        arch(p,0,0,12,28,36,57,9,STORM,SLATE,PLATE);
        for(int x=-34;x<=34;x++){
            int d=Math.abs(x);
            int top=62-d/10;
            int floor=36+(int)Math.round(21*Math.pow(Math.max(0,1-d/28.0),.67));
            if(d%6<=1 || d>24)p.box(x,floor+2,14,x,top,18,STORM);
            p.box(x,top-3,10,x,top,22,DEEPSLATE_BRICKS);
            p.put(x,top-3,9,BRASS);
            p.put(x,top,10,CHISELED_STONE_BRICKS);
            if(x%4==0){
                p.post(x,top-5,9,top+2,STORM);
                p.put(x,top-4,8,GLOW);
                spike(p,x,top+2,10,0,x%8==0?6:3,0,1,SLATE,BRASS,GLOW);
            }
        }
        for(int d=0;d<3;d++){
            arch(p,0,0,23+3*d,10+d*2,14+d*3,27+d*4,3,DEEPSLATE_BRICKS,STORM,d==0?GLOW:PLATE);
            for(int s:SIDES)spike(p,s*(10+2*d),14+3*d,23+3*d,0,11,0,2,STORM,SLATE,BOLT);
        }
        arch(p,0,0,-8,13,22,35,5,STORM,PLATE,BRASS);
        arch(p,0,0,-12,11,18,30,4,SLATE,STORM,GLOW);
        for(int a:SIDES){
            p.rib(a*11,24,-9,a*17,50,10,PLATE);
            p.rib(a*8,26,-6,a*9,51,12,DEEPSLATE_BRICKS);
            for(int u=0;u<4;u++){
                int x=a*(2+u*3);
                spike(p,x,34-u*3,-7,0,11,0,1,STORM,NIGHT,AMBER);
            }
        }
        spike(p,0,38,30,0,10,0,2,STORM,PLATE,BOLT);
        SuspendedBlade.sword(p,0,96,-10,47,true);
    }

    private void conductor(int s){
        int x=34*s;
        pier(p,x,10,0,11,33,DEEPSLATE_BRICKS,STORM,PLATE);
        pier(p,x,29,0,9,87,STORM,SLATE,POLISHED_BASALT);
        for(int j:new int[]{29,41,63,79,85}){
            p.frame(x-10,j,-10,x+10,10,BRASS);
            p.frame(x-10,j+1,-10,x+10,10,SLATE);
            p.frame(x-9,j+2,-9,x+9,9,PLATE);
        }
        for(int a:SIDES)for(int b:SIDES){
            int u=x+8*a,z=8*b;
            pier(p,u,17,z,2,91,STORM,SLATE,PLATE);
            spike(p,u,91,z,s*2,13,0,2,SLATE,STORM,GLOW);
            p.post(u,24,z+3*b,82,PLATE);
            for(int j=24;j<84;j+=6){
                p.put(u,j,z+3*b,GLOW);
                p.put(u,j+1,z+4*b,POLISHED_BLACKSTONE_WALL);
            }
        }
        for(int a=-1;a<=1;a++){
            int u=x+9*a;
            int h=a==0?119:110;
            int z=a==0?0:-2;
            pier(p,u,80,z,4,h-17,DEEPSLATE_BRICKS,SLATE,BRASS);
            spike(p,u,h-17,z,a,17,0,4,SLATE,STORM,BOLT);
            p.put(u+a,h+1,z,LIGHTNING_ROD.waxed().unaffected());
            for(int j=76;j<h-16;j+=5)p.post(u,j,z-4,j+2,GLOW);
        }
        bolt(s,-14,new int[][]{{34,114},{32,97},{38,98},{37,86},{43,87},{38,76},{29,71},{30,63},
            {25,60},{31,53},{30,46},{36,47},{33,35},{41,33},{44,23},{53,19},{57,6}});
        bolt(s,-15,new int[][]{{29,71},{27,74},{24,69},{23,60}});
        bolt(s,-15,new int[][]{{33,35},{30,25},{26,27},{25,12}});
        bolt(s,-14,new int[][]{{39,86},{43,90},{43,99},{44,105}});
        bolt(s,10,new int[][]{{33,105},{37,96},{32,82},{38,83},{38,70},{29,59},{31,49},{34,53},{32,40}});
        for(int q=0;q<4;q++){
            int u=s*(15+q*3);
            int h=33+q*5;
            p.box(u-1,0,-14,u+1,h,7,STORM);
            p.box(u-1,0,-15,u+1,h-5,-14,PLATE);
            p.post(u,5,-16,h-6,DEEPSLATE_BRICKS);
            p.post(u,h-11,-16,h-7,GLOW);
            spike(p,u,h,-13,0,12,0,2,NIGHT,SLATE,BRASS);
        }
        pennant(p,19*s,39,-17,26,NIGHT,BOLT);
    }

    private void bolt(int s,int z,int[][] path){
        for(int i=1;i<path.length;i++){
            int x=path[i-1][0]*s,y=path[i-1][1],u=path[i][0]*s,v=path[i][1];
            p.rib(x-1,y,z,u-1,v,z,AMBER);
            p.rib(x+1,y,z,u+1,v,z,BOLT);
            p.rib(x,y-1,z,u,v-1,z,AMBER);
            p.rib(x,y,z-1,u,v,z-1,GLOW);
            p.rib(x,y,z,u,v,z,GLOW);
            if(x*s<=44 && y<95 && y>33)p.along(x,y,Math.min(z,0),Math.max(0,z),AMBER);
        }
    }

    private void spur(int x,int z,int bottom,int h,int r){
        pier(p,x,bottom,z,r,h,DEEPSLATE_BRICKS,SLATE,PLATE);
        for(int a:SIDES){
            p.post(x+a*r,bottom,z-r,h,STORM);
            p.post(x+a*r,h-5,z-r,h+2,BRASS);
            p.post(x+a*r,h-4,z-r-1,h+1,GLOW);
        }
        for(int j=h;j>bottom;j-=9)p.frame(x-r-1,j,z-r-1,x+r+1,z+r+1,j==h?BOLT:PLATE);
        spike(p,x,h,z,0,r*3,0,r+1,SLATE,STORM,BOLT);
        p.post(x,h-5,z-r,h+5,GLOW);
    }

    private void stairs(int s){
        for(int i=0;i<=22;i++){
            int x=s*(12+i);
            int h=-6+(i+1)/2;
            int z=-44+i/3;
            for(int j=z-2;j<=z+2;j++){
                land.floor(x,h,j,POLISHED_ANDESITE);
                if(i%2==1)p.stair(x,h,j,STONE_BRICK_STAIRS,s<0?WEST:EAST);
                if(j==z-2){
                    p.put(x,h+1,j,STONE_BRICKS);
                    if(i%5==0)beacon(p,x,h+1,j,BRASS,GLOW);
                }
            }
        }
        for(int x=10;x<=13;x++)land.tile(x*s,-6,-46,x*s,-36,DEEPSLATE_BRICKS);
        for(int x=33;x<=35;x++)land.tile(x*s,5,-38,x*s,-27,DEEPSLATE_BRICKS);
        for(int z=-24;z<=30;z+=6)beacon(p,10*s,0,z,BRASS,GLOW);
    }

    private void bell(int x,int from,int z,int drop){
        int y=from-drop;
        p.post(x,y,z,from,IRON_CHAIN);
        p.box(x-1,y-1,z-1,x+1,y,z+1,BRASS);
        for(int j=0;j<=7;j++){
            int r=j<2?2:j<6?3:4;
            for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
                double d=Math.hypot(a,b);
                if(d>r+.35 || d<r-1.2)continue;
                Block metal=j==7 || j==1?AMBER:j==6?NIGHT:j==3 && (a+b)%3==0?GLOW:BRASS;
                p.put(x+a,y-j-1,z+b,metal);
            }
        }
        p.post(x,y-9,z,y-2,NIGHT);
        p.put(x,y-10,z,GLOW);
    }
}
