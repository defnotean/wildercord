package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Two cathedrals. The smiths hang a great die from chains. The astrologers hang a sun in three orbital planes. */
final class Parallax {
    private Parallax(){}

    private static final Block SOOT=POLISHED_BLACKSTONE_BRICKS;
    private static final Block FANG=BONE_BLOCK;
    private static final Block GILT=HONEYCOMB_BLOCK;
    private static final Block IRON=POLISHED_BASALT;
    private static final Block PLATE=POLISHED_BLACKSTONE;
    private static final Block EDGE=CHISELED_POLISHED_BLACKSTONE;
    private static final Block HOT=OCHRE_FROGLIGHT;
    private static final Block COOL=PEARLESCENT_FROGLIGHT;
    private static final Block RIM=CUT_COPPER.waxed().unaffected();
    private static final Block INK=CONCRETE.black();
    private static final Block BLUE=DYED_TERRACOTTA.blue();
    private static final Block CARMINE=RED_NETHER_BRICKS;

    static void furnace(Stonework p){
        // All the bellows fit under the roof of the highest cave.
        // At the front only the chains span the two rivers.
        var q=p.at(20,0,0,NORTH);
        for(int s:new int[]{-1,1}){
            for(int i=0;i<=9;i++){
                q.put(3*s,1,i,i%3==2?GILDED_BLACKSTONE:PLATE);
                q.put(s,1,i,i%3==2?EDGE:IRON);
            }
            for(int i=0;i<3;i++){
                int x=(i==1?16:13)*s,z=i==0?5:12+i*9,h=i==1?18:14;
                for(int y=1;y<=h;y++){
                    boolean ring=y<=2 || y==6 || y==h-4 || y==h;
                    octagon(q,x,y,z,ring?4:3,ring?PLATE:CARMINE,SOOT);
                    for(int j=-1;j<=1;j+=2){
                        q.put(x+j*2,y,z-2,IRON);
                        q.put(x+2*s,y,z+j*2,IRON);
                    }
                    q.put(x,y,z-3,y%5==1?RIM:SHROOMLIGHT);
                    q.put(x+s*3,y,z,y%5==1?EDGE:MAGMA_BLOCK);
                }
                q.post(x,h+1,z,h+4,IRON);
                octagon(q,x,h+1,z,2,IRON,PLATE);
                octagon(q,x,h+3,z,1,RIM,SOOT);
                octagon(q,x,h+4,z,1,PLATE,MAGMA_BLOCK);
                q.put(x,h+5,z,IRON_BARS);
                for(int a:new int[]{-2,2}){
                    q.post(x+a,2,z-3,h,IRON);
                    for(int b:new int[]{3,6,h-4,h}){
                        q.put(x+a,b,z-3,EDGE);
                        q.put(x+a,b,z-4,b==h?SHROOMLIGHT:RIM);
                        q.put(x+a,b-1,z-4,POLISHED_BLACKSTONE_BRICK_SLAB);
                    }
                }
                if(i==0)q.lamp(x,h-3,z-4,3,false);
            }
            q.along(16*s,13,6,36,SOOT);
            for(int z=7;z<32;z++)q.put(16*s,14,z,(z%3==0)?PLATE:POLISHED_BLACKSTONE_SLAB);
            for(int z:new int[]{13,26}){
                q.rib(16*s,15,z-4,16*s,18,z,IRON);
                q.rib(16*s,18,z,16*s,15,z+4,IRON);
                q.lamp(16*s,17,z,6,false);
            }
            // Great square towers frame the sides of the gate.
            q.post(8*s,2,4,16,IRON);
            q.post(7*s,2,5,17,CARMINE);
            q.post(8*s,4,3,14,PLATE);
            q.post(8*s,7,2,12,CARMINE);
            q.put(8*s,11,1,GILT);
            q.put(8*s,10,1,EDGE);
            for(int y:new int[]{5,14,17}){
                q.rib(6*s,y,3,10*s,y,3,SOOT);
                q.rib(6*s,y,2,10*s,y,2,PLATE);
                q.put(8*s,y,1,RIM);
            }
            q.lamp(10*s,14,2,6,false);
            q.post(6*s,5,2,13,IRON_CHAIN);
            q.put(6*s,5,2,EDGE);
            q.put(6*s,4,2,SHROOMLIGHT);
            q.put(6*s,3,2,POLISHED_BLACKSTONE_WALL);
        }

        // Cheek plates slope away from the nose. The arch is open
        // through to the seal. Flickering light fills the throat.
        for(int x=-7;x<=7;x++){
            int a=Math.abs(x);
            int top=21-a/3,z=2+a/3;
            q.box(x,13,z,x,top,8,a<6?SOOT:IRON);
            q.post(x,11,8,14,(a%3==1)?MAGMA_BLOCK:SHROOMLIGHT);
            if(a<=5){
                // Backlight silhouettes the anvil against the dark gate.
                // A chase behind the jaws leaves the full five-wide
                // approach intact. There is no flowing lava over it.
                int throat=a>=4?5:6;
                q.post(x,throat,7,12,SHROOMLIGHT);
                q.post(x,throat,6,12,a%2==0?STAINED_GLASS.orange():STAINED_GLASS.yellow());
                q.put(x,12,6,MAGMA_BLOCK);
                q.put(x,throat,6,a%2==0?MAGMA_BLOCK:RIM);
                q.put(x,throat+1,7,HOT);
            }
            q.post(x,12,z,14,a%2==1?CARMINE:IRON);
            q.put(x,13,z-1,PLATE);
            q.put(x,top,z-1,EDGE);
            q.put(x,top+1,z,a%2==0?POLISHED_BLACKSTONE_BRICK_WALL:POLISHED_BLACKSTONE_SLAB);
            if(a%2==0 && a<=4)q.put(x,top+2,z,IRON_BARS);
            if(a==0 || a>4)continue;
            q.post(x,a==4?10:a==1?12:11,z,12,a%2==0?FANG:OCHRE);
            q.put(x,12,z-1,RUSSET);
            int y=15+(a-1)/2;
            q.put(x,y,z-1,HOT);
            q.put(x,y+1,z-1,SHROOMLIGHT);
            q.put(x,y+2,z-1,PLATE);
            q.put(x,y+3,z-1,BLACKSTONE);
        }
        q.post(0,14,0,20,IRON);
        q.put(0,14,0,EDGE);
        q.put(0,19,0,GILT);
        for(int s:new int[]{-1,1}){
            q.rib(s,17,0,5*s,19,2,PLATE);
            q.rib(s,18,0,5*s,20,2,SOOT);
            q.rib(s,14,0,s*5,15,2,PLATE);
            for(int i=0;i<=8;i++){
                // Broad copper band at the socket, pale tips curl back.
                int x=s*(6+Math.min(6,i)),z=4-i/3;
                int y=17+Math.max(0,i-3)+(i>=7?1:0),r=i<3?2:i<7?1:0;
                for(int j=-r;j<=r;j++){
                    int b=r-(Math.abs(j)==2?1:0);
                    q.post(x,y-b,z+j,y+b,i==1||i==4?RUSSET:i<3?OCHRE:i<6?SMOOTH_SANDSTONE:MILK);
                    if(j==0)q.put(x,y+b,z+j,FANG);
                }
            }
        }
        // Die and chain are a single silhouette, visible even against
        // the bright forge. A waist, heel, blunt horn and a copper dart.
        q.post(0,10,2,12,IRON_CHAIN);
        q.post(0,10,3,12,IRON_CHAIN);
        for(int z=1;z<=3;z++){
            q.across(-4,9,z,4,z==1?POLISHED_ANDESITE:POLISHED_DEEPSLATE);
            q.across(-3,8,z,4,POLISHED_DEEPSLATE);
            q.across(-1,7,z,2,DEEPSLATE_TILES);
            q.across(-2,6,z,3,POLISHED_DEEPSLATE);
            q.across(-3,5,z,3,CHISELED_DEEPSLATE);
            q.put(-5,9,z,SMOOTH_STONE_SLAB);
            q.corbel(-4,8,z,DEEPSLATE_BRICK_STAIRS,EAST);
        }
        q.put(0,9,0,RUSSET);
        q.put(0,8,0,GILT);
        q.put(0,7,0,LIGHTNING_ROD.waxed().unaffected().defaultBlockState()
            .setValue(net.minecraft.world.level.block.LightningRodBlock.FACING,DOWN));
        for(int s:new int[]{-1,1})q.put(s,8,0,RIM);
        for(int z:new int[]{17,23,29}){
            for(int s:new int[]{-1,1}){
                q.rib(9*s,8,z,5*s,10,z,IRON);
                q.rib(5*s,10,z,2*s,12,z,SOOT);
                q.post(3*s,8,z,10,IRON_CHAIN);
                q.put(3*s,7,z,EDGE);
                q.rib(3*s,6,z,2*s,6,z,RIM);
                q.put(2*s,7,z,SHROOMLIGHT);
                q.put(2*s,5,z,POLISHED_BLACKSTONE_BRICK_WALL);
                q.post(10*s,3,z,7,CARMINE);
                for(int a=2;a<=7;a++)q.put(a*s,1,z,a%2==0?EDGE:PLATE);
            }
        }
        for(int x=-14;x<=14;x++)for(int z=-14;z<=14;z++){
            double d=Math.hypot(x,z);
            if(d>14.5 || d<=13)continue;
            q.put(x,15,62+z,SOOT);
            q.put(x,16,62+z,(x+z)%3==0?MAGMA_BLOCK:PLATE);
        }
        // Forge grates, then an immense hot gear in the roof of
        // the ritual chamber. No tooth reaches into the combat lane.
        for(int z=37;z<46;z++){
            for(int s:new int[]{-1,1}){
                q.put(s*4,8,z,z%2==1?SHROOMLIGHT:IRON);
                q.put(s*4,7,z,IRON_BARS);
            }
        }
        for(int x=-9;x<=9;x++)for(int z=-9;z<=9;z++){
            double d=Math.hypot(x,z);
            if(d<2 || d>9)continue;
            int sector=(int)Math.round(Math.atan2(x,z)*12/Math.PI);
            boolean spoke=sector%2==0;
            if(d>7.3 && !spoke || d<5.1 && d>3 && !spoke)continue;
            q.post(x,16,62+z,18,SOOT);
            q.put(x,16,62+z,d<3.1||d>=6&&d<7?SHROOMLIGHT:d>=7?IRON:RIM);
            if(spoke&&d>7.2)q.put(x,15,62+z,EDGE);
        }
    }

    // End stone narrows to the pendants under the public terraces.
    // Leave void beneath the islands. No fill-column through the End.
    private static void island(Stonework p,int x,int y,int z,int r){
        for(int u=-r;u<=r;u++)for(int v=-r;v<=r;v++){
            double d=Math.hypot(u,v);
            if(d>r+.3)continue;
            int cut=Math.floorMod(3*u+7*v+z,4);
            int low=Math.max(0,y-(int)Math.round(1.5*(r-d))-cut);
            p.post(x+u,low,z+v,y-1,cut==0?MILK:END_STONE);
            p.put(x+u,y,z+v,d>=r-.6?QUARTZ_BRICKS:END_STONE_BRICKS);
            if(d>=r-.6 && cut==2)p.put(x+u,low,z+v,AMETHYST_BLOCK);
        }
        p.put(x,Math.max(0,y-2*r),z,COOL);
    }

    private static void spire(Stonework p,int x,int base,int z,int peak){
        for(int y=base;y<=peak;y++){
            int h=peak-y;
            int r=h<4?0:h<7?1:h==7?3:h==10?3:2;
            boolean joint=h==7 || h==10 || y==base+1;
            Block side=joint?SMOOTH_QUARTZ:h<8?BLUE:h<11?STAINED_GLASS.purple():PURPUR_BLOCK;
            octagon(p,x,y,z,r,side,h<11?COOL:END_STONE_BRICKS);
            if(joint)octagon(p,x,y-1,z,2,GILT,PURPUR_BLOCK);
            if(h>=11){
                for(int s:new int[]{-1,1}){
                    p.put(x+2*s,y,z,y%6==1?HOT:STAINED_GLASS.purple());
                    p.put(x,y,z+2*s,y%6==1?HOT:STAINED_GLASS.purple());
                    for(int k:new int[]{-1,1}){
                        p.put(x+2*s,y,z+k,QUARTZ_PILLAR);
                        p.put(x+s,y,z+2*k,QUARTZ_PILLAR);
                    }
                }
                if(y%7==2)octagon(p,x,y,z,2,QUARTZ_BRICKS,null);
            }
        }
        p.put(x,peak,z,END_ROD);
        p.put(x,peak-1,z,HOT);
        p.put(x,peak-2,z,GILT);
        for(int s:new int[]{-1,1}){
            p.post(x+2*s,peak-9,z,peak-8,COOL);
            p.post(x,peak-9,z+2*s,peak-8,COOL);
            p.put(x+2*s,peak-6,z,END_ROD);
            p.put(x,peak-6,z+2*s,END_ROD);
        }
    }

    private static int[] track(double r,double pitch,double angle,double t){
        double a=Math.cos(t)*r,b=Math.sin(t)*r;
        double x=a*Math.cos(angle)-b*Math.sin(pitch)*Math.sin(angle);
        double y=a*Math.sin(angle)+b*Math.sin(pitch)*Math.cos(angle);
        return new int[]{20+(int)Math.round(x),50+(int)Math.round(y),24+(int)Math.round(b*Math.cos(pitch))};
    }

    private static void orbit(Stonework p,int r,double pitch,double angle,int satellite){
        for(int k=0;k<144;k++){
            var a=track(r,pitch,angle,Math.PI*k/72);
            var b=track(r,pitch,angle,Math.PI*(k+1)/72);
            var c=track(r-1,pitch,angle,Math.PI*k/72);
            if(r==19)p.rib(c[0],c[1],c[2],a[0],a[1],a[2],RIM);
            p.rib(a[0],a[1],a[2],b[0],b[1],b[2],k%9==0?HOT:r==13?OCHRE:GILT);
            if(k%12==0)p.put(c[0],c[1],c[2],COOL);
        }
        var a=track(r,pitch,angle,Math.PI*satellite/72);
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++)for(int k=-2;k<=2;k++){
            if(i*i+j*j+k*k>5)continue;
            p.put(a[0]+i,a[1]+j,a[2]+k,j==0?RIM:j==-2?COOL:AMETHYST_BLOCK);
        }
        p.put(a[0],a[1],a[2]-2,HOT);
        p.put(a[0],a[1]+2,a[2],GILT);
    }

    static void orrery(Stonework p){
        // A stationary model of three inclinations, with stones for
        // the planets. The open central star reads through each ring.
        orbit(p,19,1.05,.26,23);
        orbit(p,16,.28,-.51,133);
        orbit(p,13,-.13,.71,84);
        // The declination support is behind the star as seen at
        // the gate. Carry the end pin all the way to the outer ring.
        var pin=track(19,1.05,.26,29*Math.PI/72);
        p.rib(pin[0],pin[1],pin[2],20,69,24,RIM);
        p.post(20,68,24,71,GILT);
        p.rib(20,67,25,20,68,24,COOL);
        p.rib(20,67,23,20,68,24,COOL);
        p.rib(18,67,24,22,67,24,AMETHYST_BLOCK);
        p.put(20,72,24,END_ROD);
        p.put(20,71,24,COOL);

        for(int x=-8;x<=8;x++)for(int y=-8;y<=8;y++)for(int z=-8;z<=8;z++){
            int a=Math.abs(x),b=Math.abs(y),c=Math.abs(z);
            int u=Math.max(Math.max(a,b),c),v=a+b+c-u;
            boolean cardinal=u+3*v<=8;
            boolean ray=(a==b && c==0 || b==c && a==0 || a==c && b==0) && u<=5;
            if(!cardinal && !ray && a+b+c>5)continue;
            Block material=u<=2?COOL:u<=3?HOT:ray?GILT:v==0?HOT:STAINED_GLASS.yellow();
            p.put(20+x,50+y,24+z,material);
        }
        for(int s:new int[]{-1,1}){
            // The two small islands are deliberately off axis.
            island(p,20+s*15,13,5,4);
            spire(p,20+s*15,14,5,s<0?44:36);
            island(p,20+s*16,17,40,4);
            spire(p,20+s*16,18,40,s>0?46:34);
            island(p,20+s*16,12,49,4);
            int u=20+s*15;
            // A fan of purple foliage above the dark base.
            p.post(u,13,50,17,STRIPPED_CHERRY_LOG);
            p.rib(u,15,50,u+2*s,17,49,CHERRY_WOOD);
            for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){
                int d=i*i+j*j;
                if(d>10)continue;
                p.leaf(u+i,17+(d<6?1:0),50+j,CHERRY_LEAVES);
                if(d<6)p.leaf(u+i,17,50+j,CHERRY_LEAVES);
                if(d==2)p.put(u+i,16,50+j,AMETHYST_BLOCK);
            }
            int a=20+s*10;
            spire(p,a,27,9,s==1?37:35);
            for(int i=0;i<=13;i++){
                int y=13+i;
                p.post(a,13,6,y,PURPUR_BLOCK);
                p.put(a+2*s,y,6,QUARTZ_PILLAR);
                p.put(a-2*s,y,6,QUARTZ_PILLAR);
                if(i<2 || i>10){
                    p.rib(a-2,y,5,a+2,y,5,i==1||i==10?GILT:QUARTZ_BRICKS);
                }else{
                    p.put(a,y,6,COOL);
                    p.put(a,y,5,STAINED_GLASS.purple());
                    p.put(a+s,y,5,BLUE);
                    p.put(a-s,y,5,BLUE);
                }
            }
            p.rib(a,23,4,20+s*5,27,4,QUARTZ_BRICKS);
            p.rib(20+s*5,27,4,20,31,4,SMOOTH_QUARTZ);
            p.rib(20+s*8,23,4,20,29,4,GILT);
            p.post(20+s*7,13,4,23,QUARTZ_PILLAR);
            p.post(20+s*7,13,5,23,PURPUR_BLOCK);
            p.post(20+s*7,13,3,18,QUARTZ_BRICKS);
            p.put(20+s*7,19,3,GILT);
            p.put(20+s*7,20,3,END_ROD);
            for(int x=0;x<=7;x++){
                p.put(20+x*s,12,9,x==0 || x>4?GILT:QUARTZ_BRICKS);
            }
            for(int z=0;z<10;z++){
                p.put(20+s*3,12,z,z%3==2?COOL:PURPUR_BLOCK);
                p.put(20+s*4,12,z,z%3==2?AMETHYST_BLOCK:QUARTZ_BRICKS);
                if(z%3==2)p.put(20+s*5,13,z,GILT);
            }
            // The gallery's vault is also the axle bearing.
            for(int z:new int[]{14,20,26,32}){
                int x=20+7*s;
                p.post(x,15,z,20,QUARTZ_PILLAR);
                p.put(x,21,z,GILT);
                p.put(x,22,z,PURPUR_BLOCK);
                p.rib(x-s,21,z,20+2*s,25,z,QUARTZ_BRICKS);
                p.rib(x-s,22,z,20+2*s,26,z,BLUE);
                p.put(20+2*s,25,z,HOT);
            }
            for(int z:new int[]{17,23,29}){
                for(int i=0;i<4;i++){
                    int x=20+11*s;
                    p.put(x,24+i,z,QUARTZ_PILLAR);
                    p.put(x,24+i,z-1,i==0?COOL:STAINED_GLASS.purple());
                    p.put(x,24+i,z+1,i==0?COOL:STAINED_GLASS.purple());
                }
                p.post(20+10*s,24,z,30,QUARTZ_PILLAR);
                p.post(20+10*s,31,z,32,GILT);
                p.put(20+10*s,33,z,END_ROD);
            }
            p.rib(20+s*10,29,23,20+s*2,32,23,QUARTZ_BRICKS);
            p.rib(20+s*10,29,24,20+s*2,32,24,BLUE);
            p.rib(20+s*10,29,25,20+s*2,32,25,QUARTZ_BRICKS);
            // The rear slit, the actual lens and the map stay open.
            for(int i=0;i<=11;i++){
                double t=i*Math.PI/24;
                int y=18+(int)Math.round(12*Math.sin(t));
                int d=(int)Math.round(14*Math.cos(t));
                for(int z:new int[]{-1,1}){
                    int x=20+s*2;
                    p.put(x,y,60+d*z,GILT);
                    p.put(x+s,y,60+d*z,QUARTZ_BRICKS);
                }
            }
            for(int z=62;z<=69;z++){
                p.put(20+s*4,18,z+5,z%3==0?HOT:PURPUR_BLOCK);
            }
        }
        p.post(20,27,4,31,GILT);
        p.put(20,28,3,COOL);
        p.put(20,27,3,AMETHYST_BLOCK);
        p.put(20,26,3,END_ROD.defaultBlockState().setValue(net.minecraft.world.level.block.EndRodBlock.FACING,DOWN));
        for(int i=0;i<4;i++)octagon(p,20,29+i,24,5-i,i==1?GILT:QUARTZ_BRICKS,BLUE);
        p.post(20,32,24,35,COOL);
        // An approach propped on a forked fin, with a second inverted
        // arch seen when crossing from a smaller neighbouring island.
        for(int s:new int[]{-1,1}){
            for(int i=0;i<7;i++){
                int x=20+i*s;
                p.post(x,1+i,0,10,END_STONE_BRICKS);
                p.put(x,1+i,0,GILT);
                p.put(x,2+i,0,QUARTZ_BRICKS);
                p.put(x,9,0,BLUE);
                p.put(x,10,0,i%3==0?COOL:PURPUR_PILLAR);
                p.put(x,11,0,QUARTZ_BRICKS);
                if(i>0){
                    p.put(x,0,0,END_STONE);
                    for(int y=1;y<=i;y++)p.put(x,y,0,y==i?PURPUR_BLOCK:y==1?END_STONE:END_STONE_BRICKS);
                }
            }
            for(int z=10;z<=34;z++){
                int x=20+s*12;
                p.put(x,11,z,PURPUR_PILLAR);
                p.put(x,13,z,QUARTZ_BRICKS);
                if(z%6==5){
                    p.post(x+s,4,z,21,QUARTZ_PILLAR);
                    p.put(x+s,16,z,COOL);
                    p.put(x+s,21,z,GILT);
                    p.put(x+s,22,z,END_ROD);
                }
            }
            if(s==1)for(int z=54;z<=66;z++){
                int x=40;
                p.put(x,12,z,OBSIDIAN);
                p.put(x,13,z,QUARTZ_BRICKS);
                p.put(x,19,z,QUARTZ_BRICKS);
                p.put(x,20,z,GILT);
                p.put(x,21,z,PURPUR_SLAB);
                p.put(x-1,21,z,BLUE);
                if(z%4==0){
                    p.post(x+1,4,z,21,QUARTZ_PILLAR);
                    p.put(x+1,15,z,GILT);
                    p.put(x+1,16,z,COOL);
                    p.put(x+1,21,z,GILT);
                    p.put(x+1,22,z,END_ROD);
                    p.post(x,15,z,17,AMETHYST_BLOCK);
                }else if(z%4==2){
                    p.post(x,14,z,18,COOL);
                    p.post(x+1,14,z,18,STAINED_GLASS.purple());
                }
            }
            for(int i=33;i<=40;i++){
                int z=60+s*6;
                p.put(i,19,z,GILT);
                p.put(i,20,z,QUARTZ_BRICKS);
                if(i%3==0)p.post(i,13,z,18,QUARTZ_PILLAR);
                if(i%3==1)p.put(i,15,z,COOL);
            }
        }
        for(int i=0;i<=4;i++)octagon(p,36,21+i,60,4-i,BLUE,STAINED_GLASS.purple());
        p.post(36,22,60,26,COOL);
        p.put(36,27,60,GILT);
        p.put(36,28,60,END_ROD);
        for(int z=11;z<=33;z++){
            for(int s:new int[]{-1,1}){
                int u=20+4*s;
                p.put(u,12,z,z%6==5?AMETHYST_BLOCK:QUARTZ_BRICKS);
                if(z%6!=5)continue;
                p.put(u,19,z,GILT);
                p.post(u,20,z,25,IRON_CHAIN);
                p.put(u,18,z,COOL);
                p.put(u,17,z,END_ROD.defaultBlockState().setValue(net.minecraft.world.level.block.EndRodBlock.FACING,DOWN));
            }
        }
    }
}
