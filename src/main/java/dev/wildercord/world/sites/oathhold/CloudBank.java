package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.OathholdOrigin.hash;

/** A wind-scoured piece of an orchard. Great hanging roots and
 * flutes of basalt support the lip of an old, sealed irrigation pond. */
final class CloudBank {
    private CloudBank(){}
    static final Block BLOSSOM=CONCRETE.magenta(),SHADE=DYED_TERRACOTTA.purple();
    private static final Block[] BED={TUFF,ANDESITE,TUFF,CHISELED_TUFF,STONE,ANDESITE,COBBLESTONE,MOSSY_COBBLESTONE};
    private static final Block[] DEEP={POLISHED_BASALT,BASALT,DEEPSLATE,TUFF,COBBLED_DEEPSLATE};
    private static final Block[] VERGE={OXEYE_DAISY,SHORT_GRASS,FERN,ALLIUM,AZURE_BLUET,CORNFLOWER,DANDELION};
    private static final Block[] ROAD={COARSE_DIRT,ROOTED_DIRT,PACKED_MUD,MUD_BRICKS,CUT_SANDSTONE,SMOOTH_SANDSTONE};
    static double edge(int u,int v){
        double a=atan2(v,u),d=hypot((u+1.5*sin(v*.317))/30,v/23.);
        return 1+.051*sin(a*7)+.067*cos(a*5)+.037*sin(.85*v+.61*u)-d;
    }
    static boolean in(int x,int z){
        return edge(x,z)>=0 || x>=7 && x<=22 && z>=-16 && z<3;
    }
    static boolean water(int x,int z){return hypot((x-1.92-sin(.58*z)*.78)/5.114,(z+.38)/7.824)<1;}
    static boolean path(int x,int z){
        if(z>13)return abs(x-5)<=2;
        if(z>=8 && z<=13 && x>=-7 && x<=16)
            return abs(z-(10.2+1.021*sin(x*.244)))<1.89 || abs(x-5)<=2 && z>=10;
        if(z>=-2 && z<=10 && (abs(x+7)<2 || abs(x-14)<2))return true;
        if(z>=-17 && z<10 && x<=-6 && abs(x+13.64-2.94*sin(z*.29))<1.767)return true;
        return abs(z-1)<=1 && abs(x-1)<15 || abs(z+13)<=1 && x>=-15 && x<=6;
    }

    static void build(Stonework p){
        for(int u=-36;u<=36;u++)for(int v=-31;v<=28;v++){
            if(!in(u,v))continue;
            double e=max(.019,edge(u,v));
            int h=hash(u,87,v);
            // Two long rock ridges, shallow at the tip.
            int drop=(int)round(3+e*(12+6*cos(v*.416)*sin(u*.658))+3*abs(cos(.618*u+.34*v))+
                (6.5+.13*h)*max(0,.347-hypot((u+9)/31.,(v-4)/27.)));
            int depth=min(31,drop+h%4);
            p.post(u,1,v,32,AIR);
            for(int j=1;j<=depth;j++){
                int k=hash(u,j/3,v);
                p.put(u,-j,v,j==1?(k<33?MOSS_BLOCK:DIRT):
                    j==2?ROOTED_DIRT:j>depth-2 && k<17?MOSSY_COBBLESTONE:
                    j>6?DEEP[k%DEEP.length]:BED[k%BED.length]);
            }
            if(water(u,v)){
                p.put(u,-2,v,h<7?SEA_LANTERN:h<46?DARK_PRISMARINE:PRISMARINE);
                p.post(u,-1,v,0,WATER);
                if(abs(v-1)>2 && h<15)p.put(u,1,v,LILY_PAD);
                continue;
            }
            if(path(u,v)){
                p.put(u,0,v,ROAD[(h/6)%ROAD.length]);
                continue;
            }
            boolean bank=water(u+1,v)||water(u-1,v)||water(u,v+1)||water(u,v-1);
            p.put(u,0,v,bank?BED[h%BED.length]:h<12 || e<.122?MOSS_BLOCK:GRASS_BLOCK);
            if(u>=7 && u<=24 && v>=-15 && v<4 || v>=14 && abs(u-5)<5)continue;
            if(e<.108 && h<44){
                p.leaf(u,1,v,h%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                if(h%5==0)p.leaf(u,2,v,AZALEA_LEAVES);
                if(h<14 && !in(u+Integer.signum(u),v+Integer.signum(v)))
                    trailing(p,u+Integer.signum(u),v+Integer.signum(v),h);
            }else if(!bank && h<36)p.put(u,1,v,VERGE[h%VERGE.length]);
        }
        // The mooring and entrance need a full, clear landing.
        for(int x=2;x<=8;x++)for(int z=12;z<=19;z++){
            p.put(x,0,z,abs(x-5)==3?STRIPPED_SPRUCE_WOOD:ROAD[hash(x,2,z)%4]);
            p.post(x,1,z,4,AIR);
        }
        bridge(p);
        apron(p);
        scatter(p);
        gardens(p);
    }

    private static void bridge(Stonework p){
        for(int u=-5;u<=9;u++){
            int t=7-abs(2-u);
            int y=t>=5?2:t>=2?1:0;
            for(int w=0;w<3;w++){
                if(t==2 || t==5)p.stair(u,y,w,OAK_STAIRS,u<2?EAST:WEST);
                else p.put(u,y,w,STRIPPED_OAK_WOOD);
            }
            for(int s:SIDES){
                int w=1+s*2;
                if(t==1 || t==6)p.post(u,-2,w,y+1,DARK_OAK_LOG);
                p.put(u,y,w,SPRUCE_PLANKS);
                p.put(u,y+1,w,t==6 || t==1?STRIPPED_MANGROVE_WOOD:SPRUCE_FENCE);
                if(t==1 || t==6)p.put(u,y+2,w,LANTERN);
            }
        }
    }
    private static void trailing(Stonework p,int x,int z,int h){
        p.leaf(x,1,z,FLOWERING_AZALEA_LEAVES);
        for(int j=0;j<3+h%5;j++){
            Block b=j<2?AZALEA_LEAVES:j%2==0?FLOWERING_AZALEA_LEAVES:j%3==0?SHADE:BLOSSOM;
            if(h%2==0 && j>3)b=AMETHYST_BLOCK;
            if(b==AZALEA_LEAVES || b==FLOWERING_AZALEA_LEAVES)p.leaf(x,-j,z,b);
            else p.put(x,-j,z,b);
        }
    }
    private static void apron(Stonework p){
        // Faceted runs of rock and groups of pendulous flowers under
        // the edge, with enough bare stone between the bunches.
        for(int i=0;i<28;i++){
            double a=2*i*PI/28;
            int dx=(int)round(cos(a)),dz=(int)round(sin(a));
            int u=0,v=0;
            for(int j=35;j>=14;j--){
                u=(int)round(j*cos(a));v=(int)round(j*.771*sin(a));
                if(in(u,v))break;
            }
            if(v>=14 && abs(u-5)<8)continue;
            int h=hash(u,178,v);
            int left=-dz,forward=dx;
            int l=5+h%11;
            int x=u+dx,z=v+dz;
            for(int j=-1;j<=1;j++){
                int b=left*j+x,c=forward*j+z;
                for(int n=0;n<=l;n++){
                    double t=n/(double)l;
                    if(j!=0 && (n>l-3 || hash(b,n/3,c)<9))continue;
                    int k=(int)(-4*t*t-.76*sin(t*PI));
                    p.put(b+dx*k,-2-n,c+dz*k,n<5?
                        BED[hash(b,n,c)%BED.length]:DEEP[hash(c,j,b)%DEEP.length]);
                }
            }
            if(i%3==1){
                p.rib(u-2*dx,-2,v-2*dz,x,-6,z,SPRUCE_WOOD);
                p.rib(x,-6,z,x+2*left,-9-l/2,z+2*forward,SPRUCE_WOOD);
                p.rib(x+2*left,-9-l/2,z+2*forward,x+5*left,-7-l,z+5*forward,DARK_OAK_WOOD);
                p.rib(x+5*left,-7-l,z+5*forward,u-5*dx+6*left,-8,v-5*dz+6*forward,SPRUCE_WOOD);
                p.post(x+5*left,-11-l,z+5*forward,-8-l,DARK_OAK_FENCE);
                continue;
            }
            for(int j=-2;j<=2;j++){
                int b=left*j+x+dx,c=forward*j+z+dz;
                if(in(b,c))continue;
                int n=3+hash(b,8,c)%3+(2-abs(j))*2;
                p.put(b,0,c,MOSS_BLOCK);
                p.leaf(b,1,c,AZALEA_LEAVES);
                p.leaf(b-dx,1,c-dz,FLOWERING_AZALEA_LEAVES);
                if(j==0)p.put(b,0,c,PEARLESCENT_FROGLIGHT);
                for(int k=1;k<=n;k++){
                    Block shade=k==n?SHADE:k>n-2?AMETHYST_BLOCK:k%3==0?CONCRETE.pink():BLOSSOM;
                    if(k<=2 && abs(j)==2)p.leaf(b,-k,c,FLOWERING_AZALEA_LEAVES);
                    else p.put(b,-k,c,shade);
                }
            }
        }
    }
    private static void scatter(Stonework p){
        for(int i=0;i<34;i++){
            double angle=2.39996*i;
            int x=(int)round((28+i%8)*cos(angle)),z=(int)round((22+i%7)*sin(angle));
            int y=-9-hash(x,25,z)%16;
            if(in(x,z) || z>16 && abs(x-5)<8)continue;
            p.post(x,y-2,z,y-1,BASALT);
            p.put(x,y,z,MOSS_BLOCK);
            if(i%3==0){
                for(int s:SIDES){
                    p.put(x+s,y-1,z,TUFF);
                    p.put(x,y-1,z+s,STONE);
                }
                p.put(x,y+1,z,AZURE_BLUET);
            }
        }
    }
    private static void gardens(Stonework p){
        // Each tree has an age and a different growth habit. The lower
        // branches droop beneath the fruit still left for the birds.
        int[][] trees={{-5,-14,5},{3,-16,6},{-21,9,5},{-14,14,4},{21,9,5},{-2,-18,4},{-23,-7,4}};
        for(var a:trees){
            int x=a[0],z=a[1],y=a[2];
            if(!in(x,z))continue;
            p.post(x,1,z,y,OAK_LOG);
            for(int s:SIDES){
                p.rib(x,2,z,x+2*s,y-1,z+s,OAK_WOOD);
                p.post(x+2*s,y-1,z+s,y+1,OAK_WOOD);
            }
            for(int u=-3;u<=3;u++)for(int v=-3;v<=3;v++){
                int r=u*u+v*v;
                int h=hash(x+u,y,z+v);
                if(r>10+h%4)continue;
                int top=y+2-(int)round(r*.144);
                p.leaf(x+u,top,z+v,h<20?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                p.leaf(x+u,top-1,z+v,h<29?OAK_LEAVES:AZALEA_LEAVES);
                if(r>3 && h%5==0)p.put(x+u,top-2,z+v,h%2==0?SHROOMLIGHT:CONCRETE.orange());
            }
        }
        for(int k=0;k<2;k++){
            int x=9+k*5;
            for(int i=0;i<5;i++)for(int j=0;j<5;j++){
                int u=x-2+i,z=6+j-2;
                if(i==0 || j==0 || i==4 || j==4){
                    p.put(u,0,z,OAK_WOOD);
                    p.put(u,1,z,AIR);
                }else if(i==2 && j==2){
                    p.put(u,0,z,WATER);
                    p.put(u,1,z,LILY_PAD);
                }else{
                    p.put(u,0,z,FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.MOISTURE,7));
                    p.put(u,1,z,(k==0?WHEAT:CARROTS).defaultBlockState()
                        .setValue(net.minecraft.world.level.block.CropBlock.AGE,2+hash(u,2,z)%6));
                }
            }
        }
        // The two work spots are clear even with the orchard in fruit.
        for(int u=3;u<=5;u++)for(int v=8;v<=11;v++)p.post(u,1,v,4,AIR);
        p.put(-4,0,6,STRIPPED_OAK_WOOD);
        p.post(-4,1,6,3,AIR);
        for(int[] post:new int[][]{{1,17},{9,17},{7,10},{-9,8},{-10,2},{-9,-9},{-19,-11},{5,-11},{20,3}}){
            int u=post[0],v=post[1];
            p.put(u,1,v,SANDSTONE);
            p.put(u,2,v,OAK_FENCE);
            p.put(u,3,v,LANTERN);
        }
        for(int s:SIDES){
            var q=p.facade(s==1?10:-13,0,s==1?12:7,SOUTH);
            for(int i=-2;i<=2;i++){
                q.put(i,1,0,SPRUCE_PLANKS);
                q.put(i,2,0,i==-2?LANTERN:i==2?FLOWER_POT:i==1?COMPOSTER:CONCRETE.orange());
                q.put(i,0,-1,OAK_PLANKS);
            }
            q.put(-1,3,0,HAY_BLOCK);
        }
    }
}
