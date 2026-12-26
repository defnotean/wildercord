package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Outside the three open-air dens. Keep the floor, relics and sleeping places intact. */
final class LastVigil {
    private LastVigil(){}

    private static final Block CREAM=BONE_BLOCK;
    private static final Block GILT=HONEYCOMB_BLOCK;
    private static final Block WARM=OCHRE_FROGLIGHT;
    private static final Block EMBER=STAINED_GLASS.orange();
    private static final Block BLUE=STAINED_GLASS.lightBlue();
    private static final Block FOAM=WOOL.cyan();
    private static final Block ROCK=MOSSY_COBBLESTONE;
    private static final Block IRON=POLISHED_DEEPSLATE;
    private static final Block SLATE=DEEPSLATE_TILES;
    private static final Block VOID=CONCRETE.black();
    private static final Block DAWN=STAINED_GLASS.yellow();

    static void wreath(Stonework p){
        var gate=p.at(25,8,9,NORTH);
        // The oak trees curl toward each other. Above the small,
        // lantern-lit door is a weathered replica of his collar.
        for(int s:new int[]{-1,1}){
            for(int x=5;x<=14;x++)for(int z=-4;z<=4;z++){
                int a=x-9,r=a*a+z*z;
                if(r>21)continue;
                int h=r<5?6:r<10?5:r<17?3:1;
                gate.pile(x*s,-1,z,ROCK);
                gate.post(x*s,0,z,h,(z+x)%4==0?ROCK:MOSSY_STONE_BRICKS);
                gate.put(x*s,h,z,r>9?MOSS_BLOCK:STONE_BRICKS);
                if((a*z)%3==1)gate.put(x*s,h+1,z,FLOWERING_AZALEA);
            }
            int u=s*9;
            gate.box(u-1,1,-4,u+1,6,-3,STONE_BRICKS);
            gate.post(u,2,-4,6,CHISELED_STONE_BRICKS);
            gate.box(u-1,6,-4,u+1,6,-2,MOSSY_STONE_BRICK_SLAB);
            gate.put(u,4,-5,WARM);
            gate.put(u,4,-6,DAWN);
            gate.stair(u,3,-5,STONE_BRICK_STAIRS,NORTH);
            gate.corbel(u,5,-5,STONE_BRICK_STAIRS,SOUTH);
            for(int j:new int[]{-1,1})gate.post(u+j,3,-5,5,MOSSY_STONE_BRICK_WALL);
            for(int i=0;i<=29;i++){
                double t=Math.PI*i/29;
                int x=(int)Math.round((6+Math.sin(t)*8-i*.153)*s);
                int y=4+(int)Math.round(10.7*(1-Math.cos(t)));
                int z=i<10?1:i<19?2:i<25?1:0;
                int r=i<16?2:1;
                for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
                    if(dx*dx+dz*dz>r*r+1)continue;
                    gate.post(x+dx,y-1,z+dz,y+1,Math.floorMod(i+dz,5)<2?DARK_OAK_WOOD:OAK_WOOD);
                }
                if(i%4==0){
                    gate.put(x-s*r,y,z-1,STRIPPED_SPRUCE_WOOD);
                    gate.put(x-s*r,y+1,z-1,STRIPPED_SPRUCE_WOOD);
                }
                if(i==9 || i==16 || i==22 || i==26){
                    int bx=x+3*s,by=y+2;
                    gate.rib(x,y,z,bx,by,z-3,OAK_WOOD);
                    gate.rib(x,y+1,z,bx+s,by,z+4,OAK_WOOD);
                    blossom(gate,bx,by,z-3,i==16?4:3);
                    blossom(gate,bx+s,by,z+4,3);
                }
            }
            gate.rib(11*s,13,2,8*s,19,1,OAK_WOOD);
            gate.rib(8*s,19,1,8*s,22,0,DARK_OAK_WOOD);
            gate.rib(7*s,23,0,5*s,27,-1,OAK_WOOD);
            blossom(gate,6*s,28,-1,4);
            gate.leaf(6*s,31,-1,AZALEA_LEAVES);
            gate.leaf(6*s,32,-1,FLOWERING_AZALEA_LEAVES);
            for(int i=0;i<3;i++){
                int h=17-i*2;
                gate.rib((12+i)*s,h,3,(17+i)*s,h+3,9+i,OAK_WOOD);
                blossom(gate,(17+i)*s,h+4,9+i,i==0?4:3);
            }
            for(int i=0;i<=7;i++){
                int h=23+i*i/18;
                gate.put(i*s,h,0,i%2==0?RUSSET:BEAM);
                gate.put(i*s,h,1,BEAM);
                if(i==5)gate.put(i*s,h,-1,GILT);
            }
            int x=8*s;
            gate.rib(x,18,0,x,23,0,DARK_OAK_FENCE);
            for(int i=0;i<=3;i++){
                int h=i==0||i==3?10:8;
                int b=(7+i)*s,z=i==3?-2:-1;
                gate.post(b,h,z,20,i==0||i==3?WARPED_PLANKS:FOAM);
                gate.put(b,21,z,BEAM);
                gate.put(b,20,z,GILT);
                gate.put(b,h+1,z,OCHRE);
                gate.put(b,h,z,RUSSET);
                gate.put(b,12+Math.abs(i-1),z,i==1||i==2?GILT:FOAM);
                if(i==3)gate.put(b,21,-1,BEAM);
            }
            // Hinge stones, lamp and garlands over the smaller opening.
            gate.post(s*3,1,0,6,MOSSY_STONE_BRICKS);
            gate.put(s*3,2,0,CHISELED_STONE_BRICKS);
            gate.put(s*3,4,-1,WARM);
            gate.put(s*3,3,-1,STONE_BRICK_WALL);
            gate.corbel(s*3,5,-1,MOSSY_STONE_BRICK_STAIRS,SOUTH);
            gate.rib(s*5,3,1,s*3,7,0,ROCK);
            gate.put(s*2,7,0,MOSS_BLOCK);
            gate.put(s*2,8,0,AZALEA);
            gate.rib(s*2,7,1,s*5,9,1,OAK_WOOD);
            blossom(gate,s*5,9,1,2);
        }
        gate.post(0,21,0,24,RUSSET);
        gate.post(0,25,0,26,OAK_WOOD);
        // Paw print, on a stepped brass disk.
        for(int a=-5;a<=5;a++)for(int b=-5;b<=5;b++){
            int d=a*a+b*b;
            if(d>27)continue;
            gate.put(a,17+b,0,d>20?RUSSET:WARM);
            gate.put(a,17+b,-1,d>18?GILT:BEAM);
            if(d<19)gate.put(a,17+b,1,BEAM);
        }
        for(int z:new int[]{-2,2})gate.panel(-3,20,z,new Block[]{WARM,GILT},
            "  0 0  ","  1 1  ","01   10","   0   ","  111  "," 11111 "," 10 01 ");
        gate.put(0,11,0,LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
        // At the far side of the bed, a smaller pair of collar studs.
        p.post(25,13,33,15,MOSSY_STONE_BRICKS);
        p.put(25,14,32,WARM);
        p.put(25,13,32,GILT);
        p.put(25,15,33,MOSS_BLOCK);
        p.put(25,16,33,FLOWERING_AZALEA);
        for(int s:new int[]{-1,1}){
            p.put(25+s,12,32,MOSS_BLOCK);
            p.put(25+s,13,32,OXEYE_DAISY);
            for(int z=0;z<=6;z++){
                int x=25+5*s;
                p.pile(x,7,z,DIRT);
                p.put(x,8,z,GRASS_BLOCK);
                p.put(x,9,z,z%2==0?LILY_OF_THE_VALLEY:z%3==0?OXEYE_DAISY:WHITE_TULIP);
            }
        }
        for(int k=1;k<=9;k++){
            double t=k*Math.PI/5-Math.PI/2;
            int x=25+(int)Math.round(Math.cos(t)*20),z=33+(int)Math.round(Math.sin(t)*20);
            p.post(x,10,z,14,switch(k%3){case 1->MOSSY_COBBLESTONE;case 2->OAK_LOG;default->STONE_BRICKS;});
            p.put(x,13,z,SHROOMLIGHT);
            p.leaf(x,15,z,AZALEA_LEAVES);
            blossom(p,x,15,z,2);
        }
    }

    private static void blossom(Stonework p,int x,int y,int z,int size){
        for(int i=-size;i<=size;i++)for(int j=-size;j<=size;j++){
            int r=i*i+j*j;
            if(r>size*size+1)continue;
            int n=Math.floorMod((x+i)*37+(z+j)*23+i*j,13);
            int h=(int)Math.round(Math.sqrt(Math.max(0,size*size-r))*.61);
            for(int k=-h;k<=h;k++){
                if(h==0 && n%3==0)continue;
                p.leaf(x+i,y+k,z+j,n%6==0?FLOWERING_AZALEA_LEAVES:k>=0?AZALEA_LEAVES:OAK_LEAVES);
            }
            if(n==3 && size>=3){
                p.leaf(x+i,y-h-1,z+j,FLOWERING_AZALEA_LEAVES);
                p.leaf(x+i,y-h-2,z+j,OAK_LEAVES);
                if(i%3==1)p.put(x+i,y-h-3,z+j,HANGING_ROOTS);
            }
            if(n==9 && j<0){
                p.put(x+i,y,z+j,MILK);
                p.put(x+i,y,z+j-1,WARM);
                p.put(x+i,y+1,z+j,MILK);
                p.put(x+i,y-1,z+j,MILK);
                p.put(x+i+1,y,z+j,MILK);
                p.put(x+i-1,y,z+j,MILK);
            }
        }
    }

    static void antlers(Stonework p){
        // The old stump is the skull's pedestal. Smoke escapes through
        // the cheeks. Everything below the chin still belongs to the stag.
        var q=p.at(24,8,30,NORTH);
        for(int s:new int[]{-1,1}){
            q.post(s*2,4,2,15,BASALT);
            q.post(s,6,2,16,POLISHED_BLACKSTONE);
            q.post(s*3,5,1,12,BLACKSTONE);
            q.post(s*2,7,1,12,DARK_OAK_WOOD);
            q.post(s,7,1,12,SHROOMLIGHT);
            // A main tine curving away, then back. Each fork has a
            // flame-coloured face which comes and goes through the bark.
            int[][] shaft={{1,7,2},{4,12,2},{7,14,2},{11,16,1},{14,20,1},
                {15,25,2},{14,30,2},{12,34,3},{9,36,4},{8,38,4}};
            for(int k=1;k<shaft.length;k++){
                int[] a=shaft[k-1],b=shaft[k];
                limb(q,s*a[0],a[1],a[2],s*b[0],b[1],b[2],k<5?2:k<8?1:0,k+s);
            }
            limb(q,s*9,15,1,s*16,17,-2,1,s);
            limb(q,s*16,17,-2,s*21,23,-4,1,s+1);
            limb(q,s*21,23,-4,s*21,27,-5,0,s+2);
            limb(q,s*19,21,-3,s*17,26,-4,0,s+1);
            limb(q,s*17,26,-4,s*15,28,-4,0,s);
            limb(q,s*13,18,3,s*12,23,6,1,s);
            limb(q,s*12,23,6,s*7,26,7,0,s+1);
            limb(q,s*7,26,7,s*6,29,7,0,s+2);
            limb(q,s*15,25,2,s*18,29,3,1,s);
            limb(q,s*18,29,3,s*19,34,2,0,s+1);
            limb(q,s*14,29,2,s*9,30,1,1,s);
            limb(q,s*9,30,1,s*6,34,-1,0,s+2);
            limb(q,s*9,30,1,s*8,33,-2,0,s);
            q.put(s*8,39,4,BLACKSTONE_WALL);
            // The red remnants hang asymmetrically, away from the centre.
            int x=s*17;
            q.rib(x,17,-3,s*14,16,-2,BEAM);
            for(int j=0;j<4;j++){
                int y=17-j/2;
                int px=x-j*s,z=j>=2?-2:-3;
                int h=y-4-Math.floorMod(s*3+j*5,4);
                q.post(px,h,z,y,(j==1 || j==3)?MAROON:RED_NETHER_BRICKS);
                q.put(px,y-2,z,j==1?GILT:WOOL.red());
                if(j==1)q.put(px,h-1,z,IRON_CHAIN);
            }
            q.lamp(s*9,29,1,s<0?3:6,false);
            q.post(s*9,27,0,29,IRON_CHAIN);
            // Charred carving. The lower fangs are just clear of the
            // smouldering crown. No support enters the attack lanes.
            for(int y=7;y<=16;y++){
                int w=y<10?1:y<12?2:y<16?4:3;
                int z=y<12?-3:-2;
                q.along(s*w,y,z,1,y%2==0?MILK:CREAM);
                q.across(s>0?0:-w,y,z,s>0?w:0,y<10?CREAM:MILK);
                if(y>9)q.along(s,y,z,0,CREAM);
            }
            q.rib(s*5,16,0,s*2,13,-3,CREAM);
            q.post(s*4,11,-2,13,CREAM);
            q.rib(s*3,12,-2,s,11,-2,VOID);
            q.post(s*2,12,-3,13,VOID);
            q.put(s*3,13,-3,VOID);
            q.put(s*2,12,-3,SHROOMLIGHT);
            q.put(s*2,12,-4,EMBER);
            q.rib(s*4,15,-3,s,13,-3,MILK);
            q.rib(s*5,17,-1,s*3,16,-3,CREAM);
            q.post(s,8,-4,10,MILK);
            q.put(s*2,9,-3,DIORITE_WALL);
            q.post(2*s,6,-3,8,END_ROD);
        }
        q.post(0,9,-3,16,CREAM);
        q.post(0,11,-4,15,MILK);
        q.put(0,10,-4,CREAM);
        q.post(0,7,-4,9,VOID);
        q.put(0,14,-5,SHROOMLIGHT);
        q.put(0,14,-6,EMBER);
        q.put(0,15,-5,RUSSET);
        // A small eclipse held between the two antlers. White at its
        // heart, with a rim that breaks away into separate coals.
        for(int x=-5;x<=5;x++)for(int y=-5;y<=5;y++){
            int d=x*x+y*y;
            if(d>24)continue;
            int k=27+y;
            q.along(x,k,0,2,d<9?WARM:d<17?SHROOMLIGHT:MAGMA_BLOCK);
            if(d>3)for(int z:new int[]{-1,3})q.put(x,k,z,d<10?DAWN:EMBER);
        }
        for(int i=0;i<12;i++){
            double t=i*Math.PI/6;
            int x=(int)Math.round(Math.sin(t)*6),y=(int)Math.round(Math.cos(t)*6);
            q.put(x,27+y,1,i%3==0?SHROOMLIGHT:EMBER);
        }
        // Six low towers fire the eyes of the outer henge. Their
        // copper bands repeat the colour of the sun in the ash.
        for(int k=1;k<=7;k++){
            double a=k*Math.PI/4-Math.PI/2;
            int x=(int)Math.round(Math.cos(a)*20),z=(int)Math.round(Math.sin(a)*20);
            int h=k%2==0?8:13;
            for(int i=0;i<h;i++){
                int u=i<3?2:i<h-3?1:0;
                if(u==0)q.put(x,i,z,BASALT);
                else octagon(q,x,i,z,u,i==5?BLACKSTONE:i%3==2?BASALT:SMOOTH_BASALT,BLACKSTONE);
            }
            q.post(x,5,z,7,SHROOMLIGHT);
            q.put(x,h-1,z,SHROOMLIGHT);
            q.put(x,h,z,EMBER);
            for(int s:new int[]{-1,1}){
                q.post(x+s,5,z,h-5,BASALT);
                q.put(x+s,h-3,z,RED_NETHER_BRICKS);
                if(h>10){
                    q.put(x+s,h-4,z,SHROOMLIGHT);
                    q.put(x+s,h-2,z,BLACKSTONE_WALL);
                }
            }
        }
        for(int s:new int[]{-1,1}){
            int x=24+6*s;
            p.pile(x,7,6,BLACKSTONE);
            p.post(x,8,6,18,BLACKSTONE);
            p.post(x+s,9,6,15,BASALT);
            p.post(x,12,5,15,RED_NETHER_BRICKS);
            p.put(x,14,5,SHROOMLIGHT);
            p.put(x,14,4,EMBER);
            p.rib(x,17,6,24+s*3,20,6,BASALT);
            p.rib(x+s,14,6,x+4*s,17,6,BLACKSTONE);
            p.rib(x,18,6,x+s*2,21,7,BASALT);
            p.put(x+2*s,22,7,BLACKSTONE_WALL);
            p.post(x-2*s,9,8,12,POLISHED_BLACKSTONE);
            p.put(x-2*s,13,8,SHROOMLIGHT);
            p.put(x-2*s,14,8,BLACKSTONE_SLAB);
        }
    }

    private static void limb(Stonework p,int x,int y,int z,int u,int v,int w,int r,int seed){
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
            if(i*i+j*j>r*r+1)continue;
            Block b=Math.floorMod(i+2*j+seed,4)==0?SMOOTH_BASALT:i==r?BASALT:BLACKSTONE;
            p.rib(x+i,y,z+j,u+i,v,w+j,b);
            if(r>1)p.rib(x+i,y-1,z+j,u+i,v-1,w+j,BASALT);
        }
        if(r>0){
            p.rib(x,y,z,u,v,w,POLISHED_BLACKSTONE);
            int a=(x+u)/2,c=(z+w)/2-r,b=(y+v)/2;
            p.put(a,b,c,SHROOMLIGHT);
            p.put(a,b,c-1,EMBER);
            p.put(a,b+1,c,MAGMA_BLOCK);
            if(Math.floorMod(seed,3)==0)p.put(a,b+2,c,EMBER);
        }
    }

    static void mourning(Stonework p){
        var q=p.at(22,6,9,NORTH);
        // The lych-gate sits in the folds of a stone cloak. From the
        // ground the entrance below the hood frames the real gibbet.
        Block fold=POLISHED_BLACKSTONE,edge=DEEPSLATE_BRICKS;
        for(int s:new int[]{-1,1}){
            for(int d=4;d<=12;d++)for(int j=-2;j<=4;j++){
                int x=d*s;
                int h=23-(d-7)*(d-7)/4-Math.abs(j-1);
                if(d>=9 && j>3)continue;
                q.pile(x,-1,j,ROCK);
                q.post(x,0,j,h,(d+j)%3==0?SLATE:IRON);
                if(j<0 && d>5){
                    int depth=-3-(d+1)%3;
                    if(j==-2){
                        for(int y=1;y<h;y++){
                            int k=depth+y/12;
                            q.along(x,y,k,-2,d%3==2?fold:d%3==1?edge:IRON);
                            if(y<=4 && Math.floorMod(d+y,5)==0)q.put(x,y,k,MOSSY_STONE_BRICKS);
                        }
                        q.put(x,h,depth+1,CHISELED_DEEPSLATE);
                    }
                }
            }
            for(int d=1;d<=7;d++){
                int y=13-d;
                q.rib(s*d,y,-3,s*(d+1),y-1,-3,IRON);
                q.put(s*d,y+1,-3,SLATE);
                q.put(s*d,y+1,-4,POLISHED_ANDESITE);
                q.put(s*d,y,-4,DEEPSLATE_BRICK_SLAB);
                q.post(s*d,y+2,-2,20,fold);
                if(d>=3)q.post(s*d,8,-2,y,SLATE);
                if(d<=4)q.along(s*d,y,-2,3,edge);
            }
            q.post(s*4,1,-4,8,DEEPSLATE_BRICKS);
            q.put(s*4,6,-5,SEA_LANTERN);
            q.put(s*4,6,-6,BLUE);
            q.put(s*4,5,-5,CHISELED_DEEPSLATE);
            q.put(s*4,7,-5,BLACKSTONE_SLAB);
            q.post(s*4,1,-5,3,ROCK);
            q.post(s*4,2,-4,5,CHISELED_DEEPSLATE);
            q.put(s*3,3,-2,CHISELED_DEEPSLATE);
            for(int z=-8;z<=-5;z++){
                q.pile(s*3,-1,z,COBBLESTONE);
                q.put(s*3,0,z,GRASS_BLOCK);
                q.put(s*3,1,z,z==-7?MOSSY_COBBLESTONE:STONE_BRICK_SLAB);
                if(z==-7)q.put(s*3,2,z,SOUL_LANTERN);
            }
            // Diagonal folds gathered into a clasp at the throat.
            for(int i=0;i<4;i++){
                q.rib(s*11,25-i,-3,s*2,20-i,-4,i==0?POLISHED_ANDESITE:i==2?SLATE:IRON);
                q.rib(s*10,25-i,4,s,20-i,5,i==1?fold:edge);
                q.rib(s*11,22-i,-2,s*6,17-i,-5,i==2?POLISHED_ANDESITE:fold);
            }
            for(int z:new int[]{0,2,4}){
                q.rib(s*5,17,z,s*4,24,z,IRON);
                q.rib(s*11,18,z,s*7,24,z,edge);
            }
        }
        q.box(-5,13,-2,5,23,3,SLATE);
        q.post(0,12,-3,21,IRON);
        q.post(0,12,-4,14,POLISHED_ANDESITE);
        q.put(0,11,-3,SOUL_LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
        q.post(0,18,-4,22,IRON);
        for(int u=-2;u<=2;u++)for(int v=-2;v<=2;v++){
            int r=Math.abs(u)+Math.abs(v);
            if(r<=2)q.put(u,19+v,-5,r==2?CHISELED_DEEPSLATE:r==1?BLUE:SEA_LANTERN);
        }

        // Deep, empty hood with a thick stone selvedge. The face is
        // deliberately recessed, the darkness remains even in sunlight.
        for(int y=21;y<=41;y++){
            int i=y-21;
            int half=i<=4?3+i:i<12?7:i<=15?6:Math.max(1,21-i);
            int front=i<4?-3:i<10?-4:i<17?-5:-4+(i-17);
            int rear=i<15?5:5-(i-15)/2;
            for(int x=-half;x<=half;x++){
                int a=Math.abs(x),z=front+a/4;
                int w=half-a;
                q.along(x,y,z,rear,w==0?edge:w==1?SLATE:fold);
                if(i>=3 && i<=15 && w>=2){
                    int opening=half-2-(i<=6?1:i>=13?1:0);
                    if(a<=opening){
                        q.along(x,y,z,0,AIR);
                        q.put(x,y,1,VOID);
                        q.put(x,y,0,i<=4 || i>=15?BLACKSTONE:VOID);
                    }else q.put(x,y,z,IRON);
                }else q.put(x,y,z,w==1?POLISHED_ANDESITE:IRON);
                if(w==1 || i==16 && a<5)q.put(x,y,z-1,i%5==0?STONE_BRICKS:POLISHED_ANDESITE);
                if(w>=2 && i>16)q.put(x,y,z,edge);
                if(i>=4 && i<16 && w==0 && i%4==0)q.put(x,y,rear,MOSSY_STONE_BRICKS);
            }
        }
        // A billowing right sleeve and trailing torn hems.
        for(int i=0;i<=13;i++){
            int x=-9-i,y=25-i/3,z=1+i/5;
            q.post(x,y-2-i%4,z,y,i%3==0?IRON:SLATE);
            q.put(x,y+1,z,edge);
            q.put(x,y,z-1,POLISHED_DEEPSLATE);
            if(i<=6)q.post(x,y-8+i/2,z-1,y-1,fold);
            if(i>7 && i%3==2)q.post(x,y-7,z,y-5,SLATE);
            if(i<=8)q.rib(x,y-5,z+1,x-3,y-8,z+4,edge);
        }
        // An outstretched wrist curls down over a chain. The forearm
        // and light clear the entrance by more than eight blocks.
        for(int x=7;x<=18;x++){
            int y=24+(x-7)/2,z=-(x-7)/3;
            int radius=x<13?3:x<17?2:1;
            for(int k=-radius;k<=radius;k++){
                q.post(x,y-radius,z+k,y+radius,Math.abs(k)==radius?IRON:SLATE);
                q.put(x,y+radius,z+k,x%3==0?POLISHED_ANDESITE:edge);
            }
            if(x>=9 && x<=13)q.post(x,y-9-x%4,z+1,y-3,x%2==0?fold:IRON);
        }
        q.box(16,27,-5,19,30,-2,IRON);
        for(int x=16;x<=19;x++){
            q.post(x,26+(x%2),-6,29,POLISHED_ANDESITE);
            q.put(x,30,-5,STONE_BRICKS);
        }
        q.post(17,19,-5,26,IRON_CHAIN);
        q.put(17,23,-5,CHISELED_POLISHED_BLACKSTONE);
        q.post(17,19,-4,21,IRON_CHAIN);
        for(int h=9;h<=19;h++){
            int r=h==9||h==19?1:h==11||h==17?3:2;
            boolean casing=h<12 || h>16;
            octagon(q,17,h,-5,r,casing?(h%2==0?CHISELED_DEEPSLATE:IRON):BLUE,casing?SLATE:SEA_LANTERN);
            if(casing)continue;
            for(int s:new int[]{-1,1})for(int j:new int[]{-1,1}){
                q.put(17+2*s,h,-5+2*j,IRON);
                q.put(17+s,h,-5+2*j,STAINED_GLASS.cyan());
            }
        }
        q.lamp(17,8,-5,1,true);

        // The corner grave markers point toward the authentic lantern.
        for(int s:new int[]{-1,1})for(int j:new int[]{-1,1}){
            int x=22+s*14,z=28+13*j;
            p.pile(x,5,z,COBBLESTONE);
            p.post(x,6,z,12,MOSSY_STONE_BRICKS);
            p.put(x,10,z-1,CHISELED_DEEPSLATE);
            p.across(x-1,11,z,x+1,IRON);
            p.put(x,13,z,SOUL_LANTERN);
        }
    }
}
