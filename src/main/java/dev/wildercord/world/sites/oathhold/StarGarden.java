package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;
import static dev.wildercord.world.sites.oathhold.RoseWalk.X;
import static dev.wildercord.world.sites.oathhold.RoseWalk.Y;
import static dev.wildercord.world.sites.oathhold.RoseWalk.Z;

/** Scholars' rose walk. White rays are paths above the dark reflecting
 * pool. The eight recessed lenses can all be reached from dry paving. */
final class StarGarden {
    private StarGarden(){}
    static final CivicPlan ROSE=new CivicPlan(StarGarden::garden,true);
    static final CivicPlan MEMORIAL=new CivicPlan(AfterWatch::build,true);

    static void place(OathholdCanvas c){
        ROSE.place(c,X,Y,Z);
        Armillary.place(c);
        MEMORIAL.place(c,RoseWalk.WEST,Y,RoseWalk.NORTH);
        c.lecternBook(X-4,Y+1,Z+20,SOUTH,"An Hour in Glass","Observatory porters",List.of(
            "Each face of the star holds a little glass. Follow the gold lines under your feet. Touch each of the eight lamps with an empty hand.",
            "The first bell was heard at the north tower. Then the shutters opened, one by one, as if dawn had walked clockwise round the garden.",
            "I was standing at the east glass with a loaf of hot bread. If that was sunrise, why was I still looking at the stars?"));
        c.lecternBook(X+26,Y+1,Z-19,SOUTH,"The Blue Register","Tev, night porter",List.of(
            "The officer asked me twice if it was fog. I gave him the six hours straight out of my own book.",
            "When I had it back I found somebody had sewn the middle pages back to front. Whoever did it even used the right blue thread."));
        c.lecternBook(RoseWalk.WEST+6,Y+1,RoseWalk.NORTH-2,SOUTH,"The Empty Chair","Old Marren",List.of(
            "Once a week the retired guard have tea in the orchard behind the practice yard. We keep a place for the woman who took in all the children.",
            "The little ones insisted Mrs Pike took them in. Our man went to the quay by the bread mill to invite her. He came back with the most peculiar measuring stick."));
    }

    private static void garden(Stonework p){
        for(int x=-34;x<=34;x++)for(int z=-26;z<=26;z++){
            int u=Math.abs(x),v=Math.abs(z);
            Block b=(u+v)%3==0?CALCITE:BOND;
            if(u==33 || v==25 || u==31 || v==23)b=PALE;
            if(u==32 || v==24)b=(u+v)%7==0?LIT:TEAL;
            if((u%8==0 && v%8==0) || u==0 || v==0)b=GOLD;
            if(u>=22 && v>=4 && v<=10 && u<=31)b=GRASS_BLOCK;
            p.put(x,0,z,b);
            if(u>=22 && u<=31 && v>=4 && v<=10){
                if(u==22 || u==31 || v==4 || v==10)p.leaf(x,1,z,FLOWERING_AZALEA_LEAVES);
                else p.put(x,1,z,flower(x,z));
            }
        }
        for(int s:SIDES){
            for(int j:SIDES){
                WallGardens.tree(p,s*27,j*7,j<0?1:3);
                palm(p,20*s,j*11);
                for(int i=11;i<=17;i++){
                    int x=s*i,z=j*16;
                    p.put(x,0,z,GRASS_BLOCK);
                    p.put(x,1,z,flower(x,z));
                    p.leaf(x,1,z+j,AZALEA_LEAVES);
                }
            }
            gazebo(p.facade(26*s,0,-17,SOUTH),s);
            for(int v:new int[]{14,20})for(int x:new int[]{21,31}){
                p.post(s*x,1,v,2,BOND);
                p.put(s*x,3,v,LANTERN);
            }
            for(int i=0;i<4;i++){
                p.stair(s*23,1,14+i,CHERRY_STAIRS,s>0?WEST:EAST);
                p.stair(s*29,1,14+i,CHERRY_STAIRS,s>0?EAST:WEST);
            }
            p.box(s*26-1,1,15,s*26+1,1,16,CHERRY_PLANKS);
            p.put(s*26,2,15,POTTED_BLUE_ORCHID);
            p.put(s*26+1,2,16,CAKE);
            p.put(s*26-1,2,15,LANTERN);
        }
        pool(p);
        // A low gallery links the two vine-covered belvederes.
        for(int i=-1;i<=1;i++){
            int u=12*i;
            for(int z:new int[]{-24,-20}){
                mould(p,u,1,z,6,5,5,WHITE);
                mould(p,u,1,z+1,6,5,4,PALE);
            }
            p.along(u,10,-24,-19,BOND);
            p.lamp(u,9,-22,3,false);
            for(int s:SIDES){
                int x=u+6*s;
                p.post(x,1,-20,7,QUARTZ_PILLAR);
                p.post(x,1,-24,7,QUARTZ_PILLAR);
                p.along(x,7,-24,-20,PALE);
                p.put(x,9,-20,END_ROD);
                for(int v=-24;v<=-20;v++)p.leaf(x,8,v,FLOWERING_AZALEA_LEAVES);
            }
            overhang(p,u,-20);
        }
        p.put(-4,0,20,TEAL);
    }

    private static Block flower(int x,int z){
        return switch(OathholdOrigin.hash(x,19,z)%8){
            case 0 -> BLUE_ORCHID;
            case 1,2 -> WHITE_TULIP;
            case 3,4 -> ALLIUM;
            case 5 -> AZURE_BLUET;
            default -> PINK_TULIP;
        };
    }

    private static void pool(Stonework p){
        for(int x=-18;x<=18;x++)for(int z=-18;z<=18;z++){
            double r=Math.hypot(x,z);
            if(r>18.45)continue;
            int u=Math.abs(x),v=Math.abs(z);
            int diagonal=Math.abs(u-v);
            int closest=Math.min(u,v);
            boolean ray=closest<=1 || diagonal<=2;
            boolean center=closest==0 || diagonal==0;
            int k=OathholdOrigin.hash(x,13,z);
            p.put(x,-2,z,k<16?SEA_LANTERN:k<60?PRISMARINE:DARK_PRISMARINE);
            p.put(x,-1,z,ray || r>=17?PALE:WATER);
            if(ray){
                p.put(x,0,z,center?(k<17?LIT:GOLD):WHITE);
            }else if(r>16.8){
                p.put(x,0,z,r>17.66?PALE:GOLD);
            }else if(r<14.55){
                // Eight narrow leaves edged with low evergreen hedges.
                p.put(x,0,z,GRASS_BLOCK);
                if(closest<=2 || diagonal<=4 || r>13.44){
                    p.leaf(x,1,z,k<27?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                }else{
                    p.put(x,1,z,flower(x,z));
                    if(k>87){
                        p.leaf(x,1,z,AZALEA_LEAVES);
                        p.leaf(x,2,z,FLOWERING_AZALEA_LEAVES);
                    }
                }
            }else{
                p.put(x,0,z,WATER);
                if(k<19)p.put(x,1,z,LILY_PAD);
            }
        }
        for(int i=0;i<8;i++){
            int x=RoseWalk.U[i],z=RoseWalk.V[i];
            base(p,x,0,z,2,2,1,WHITE);
            p.box(x-1,1,z-1,x+1,3,z+1,AIR);
            p.put(x,0,z,GOLD);
            p.put(x,1,z,QUARTZ_PILLAR);
            p.put(x,2,z,lens(i));
        }
        base(p,0,0,0,4,4,3,PALE);
        base(p,0,1,0,3,3,2,BOND);
        base(p,0,2,0,2,2,1,TEAL);
        base(p,0,3,0,1,1,0,GOLD);
        p.put(0,4,0,CHISELED_QUARTZ_BLOCK);
        p.post(0,5,0,12,IRON_BARS);
        p.put(0,6,0,GOLD);
        p.put(0,8,0,GOLD);
        p.put(0,9,0,LIT);
        p.put(0,10,0,GOLD);
        p.put(0,12,0,GOLD);
        p.put(0,13,0,END_ROD);
        for(var d:FACES){
            var a=p.facade(0,0,0,d);
            a.stair(0,1,4,QUARTZ_STAIRS,NORTH);
            a.stair(0,2,3,QUARTZ_STAIRS,NORTH);
            a.put(0,3,2,LANTERN);
            a.put(0,4,1,CUT_COPPER.waxed().exposed());
            a.put(0,9,1,LIT);
            a.stair(0,10,1,CUT_COPPER_STAIRS.waxed().unaffected(),NORTH);
            a.corbel(0,8,1,CUT_COPPER_STAIRS.waxed().unaffected(),NORTH);
        }
    }

    static Block lens(int i){
        return switch(i){
            case 0 -> SEA_LANTERN;
            case 1 -> OCHRE_FROGLIGHT;
            case 2 -> HONEY_BLOCK;
            case 3 -> SHROOMLIGHT;
            case 4 -> PEARLESCENT_FROGLIGHT;
            case 5 -> AMETHYST_BLOCK;
            case 6 -> VERDANT_FROGLIGHT;
            default -> TEAL;
        };
    }

    private static void palm(Stonework p,int x,int z){
        p.post(x,1,z,2,BOND);
        p.put(x,3,z,GOLD);
        p.put(x,4,z,LANTERN);
    }

    private static void overhang(Stonework p,int x,int z){
        for(int i=-5;i<=5;i++){
            int y=6+profile(i,6,5);
            int k=OathholdOrigin.hash(x+i,16,z);
            p.leaf(x+i,y+1,z,k<53?FLOWERING_AZALEA_LEAVES:OAK_LEAVES);
            p.leaf(x+i,y,z+1,FLOWERING_AZALEA_LEAVES);
            p.put(x+i,y,z,WHITE);
            int h=k%5;
            for(int t=0;t<h;t++)p.leaf(x+i,y-t,z+2,t%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            if(h>0)p.put(x+i,y-h,z+2,HANGING_ROOTS);
        }
        p.put(x,12,z,GOLD);
        p.put(x,13,z,LIT);
    }

    private static void gazebo(Stonework p,int side){
        for(var d:FACES){
            var a=p.facade(0,0,0,d);
            mould(a,0,1,6,5,5,5,WHITE);
            mould(a,0,1,7,5,5,4,PALE);
            a.put(0,10,7,GOLD);
            a.lamp(0,9,7,3,false);
            for(int s:SIDES){
                a.post(s*5,1,6,10,QUARTZ_PILLAR);
                a.across(s*5-1,1,6,s*5+1,LOW);
                a.put(s*5,6,7,CHISELED_QUARTZ_BLOCK);
                a.put(s*5,7,7,GOLD);
                a.put(s*5,8,7,LANTERN);
            }
            overhang(a,0,6);
        }
        for(int u:SIDES)for(int v:SIDES)p.post(5*u,1,5*v,13,BOND);
        base(p,0,11,0,6,6,2,BOND);
        for(int i=0;i<8;i++){
            int r=(int)Math.round(Math.sqrt(1-i*i/49.0)*5.4);
            base(p,0,12+i,0,r,r,(r+1)/2,i%2==0?MINT:TEAL);
            for(int s:SIDES){
                p.put(s*r,12+i,0,GOLD);
                p.put(0,12+i,s*r,GOLD);
            }
        }
        mast(p,0,20,0,5,false);
        panier(p,0,10,0,5);
        for(int x=-3;x<=3;x++)p.stair(x,1,-4,CHERRY_STAIRS,NORTH);
        p.across(-2,1,-2,2,side<0?CARTOGRAPHY_TABLE:SPRUCE_PLANKS);
        if(side>0)p.put(0,1,-2,AIR);
        p.put(-2,2,-2,LANTERN);
        p.put(2,2,-2,POTTED_AZURE_BLUET);
    }
}
