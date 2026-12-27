package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Watch bells at the four turns. A quarter flight per side leads
 * to the upper signal book. All landings turn on a solid 3x3 corner. */
final class CanalTurn {
    private CanalTurn(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    private static final String[] TITLES={"Bell of Lead","Bell of Salt","Bell of Fire","Bell of Rain"};
    private static final String[] NOTE={
        "The lead came up shining. I thought I had found silver on the bottom. It was the tin roof of the bait shop.",
        "I could taste the sea in the rain barrel. Across the river, five white cloths went up on the market spire. Five families waiting.",
        "We opened the ovens and ruined a month's coal drying blankets. The girl who rang first got the one with a black border.",
        "My glass was too wet for me to see who rang the cathedral bell. I heard a rope slide through a pair of small hands. I rang back."
    };
    private static final String[] ANSWER={
        "I sent the mark on the line to the harbor. They put it in the tide book as a depth of six fathoms. A week later the page was clean.",
        "Six boats came back with the last people off the roofs. Five cloths came down. One of the boatmen kept his sail up, looking for someone.",
        "When I carried the blanket to the abbey she was asleep at the table. The bursar was charging her for six hours of stolen daylight.",
        "She used both hands. I know because I found the high priest's gloves drying here. Their fingers were stuffed with paper to make them fit."
    };

    private static final CivicPlan[] TOWERS=new CivicPlan[4];
    static{
        for(int i=0;i<4;i++){
            int index=i;
            TOWERS[i]=new CivicPlan(p->draw(p.facade(0,0,0,FACES[index]),index));
        }
    }

    static CivicPlan tower(int i){return TOWERS[i];}

    static void place(OathholdCanvas c){
        for(int k=0;k<4;k++){
            var d=FACES[k];
            int x=(d.getStepZ()+d.getStepX())*600,z=(d.getStepZ()-d.getStepX())*600;
            if(!c.intersects(x-76,z-76,x+76,z+76))continue;
            tower(k).place(c,x,0,z);
            c.lecternBook(x,1,z,d,TITLES[k],"Sounding Ledger",java.util.List.of(NOTE[k],
                "After the flood we took the keeper's pages up the four flights. A single fire should never cost us both copies."));
            c.lecternBook(x,37,z,d,"What Came Back","Bell Keeper",java.util.List.of(ANSWER[k]));
        }
    }

    private static void draw(Stonework p,int k){
        Theme district=switch(k){
            case 0 -> Theme.MARITIME_SE;
            case 1 -> Theme.MERCHANTS_SW;
            case 2 -> Theme.IRONWORKS_NW;
            default -> Theme.SCHOLARS_NE;
        };
        Block tile=SmallGardens.color(district);
        // Two shores. Leave y=0 and above clear over the entire bend.
        for(int x=-24;x<=70;x++)for(int z=-24;z<=70;z++){
            int r=Math.max(x,z);
            if(r>=23 && r<=37)continue;
            int v=r==22 || r==38?1:0;
            p.put(x,v,z,v==1?LOW:r%6==0?PALE:MID);
            if(v==1){
                p.put(x,2,z,IRON_BARS);
                if((x+z)%9==0){
                    p.put(x,2,z,LOW);
                    p.put(x,3,z,LANTERN);
                }
            }
        }
        for(int x:new int[]{-10,13,36}){
            landing(p.facade(x,0,49,NORTH),tile,k);
            if(x<36)landing(p.facade(49,0,x,WEST),tile,k+1);
        }
        for(int t:SIDES){
            for(int i=-5;i<=5;i++){
                if(Math.abs(i)<3)continue;
                p.stair(i,1,16*t,QUARTZ_STAIRS,t<0?NORTH:SOUTH);
                p.stair(16*t,1,i,QUARTZ_STAIRS,t<0?WEST:EAST);
                if(i%2==0){
                    p.put(i,1,17*t,BOND);
                    p.put(i,2,17*t,POTTED_POPPY);
                    p.put(17*t,1,i,BOND);
                    p.put(17*t,2,i,POTTED_BLUE_ORCHID);
                }
            }
        }
        for(int i=-16;i<=64;i+=16){
            SmallGardens.tree(p,i,57,district,k%3);
            if(i<48)SmallGardens.tree(p,57,i,district,(k+1)%3);
        }
        for(int s:SIDES)for(int t:SIDES)flambeau(p,s*15,1,t*15);
        base(p,0,0,0,12,12,5,BOND);
        for(int r:new int[]{13,18})octagon(p,0,0,0,r,1,tile);
        for(int s:SIDES)for(int t:SIDES){
            int x=8*s,z=8*t;
            p.box(x-1,1,z-1,x+1,35,z+1,PALE);
            p.post(x,1,z,36,QUARTZ_PILLAR);
            for(int y=1;y<35;y+=9){
                base(p,x,y,z,2,2,1,LOW);
                p.put(x+2*s,y+1,z+2*t,GOLD);
                p.post(x+2*s,y+2,z+t,y+7,tile);
                p.post(x+s,y+2,z+2*t,y+7,tile);
            }
            needle(p,x,36,z,3,9,tile,COPPER_ROSE);
        }
        for(Direction d:FACES){
            var a=p.facade(0,0,0,d);
            a.box(-7,1,9,7,35,9,ASHLAR);
            arch(a,0,1,9,3,5,4,1,BOND,tile);
            for(int u:new int[]{-5,5}){
                a.post(u,10,10,34,BOND);
                a.put(u,13,11,GOLD);
                a.put(u,22,11,GOLD);
                a.put(u,31,11,GOLD);
            }
            lancet(a,0,13,9,4,6,5,HONEY,tile);
            wheel(a,0,29,9,5,6,k==2 || k==1);
            for(int j=0;j<=3;j++){
                a.across(-8,35,8+j,8,LOW);
                a.across(-10,36,8+j,10,PALE);
            }
            a.across(-9,37,11,9,tile);
            for(int i=-9;i<=9;i+=3)a.put(i,38,11,i%2==0?LANTERN:GOLD);
            for(int i:new int[]{-5,5}){
                a.post(i,37,6,48,OAK);
                a.put(i,39,6,BRASS);
                a.rib(i,44,6,i/2,48,6,OAK);
                a.put(i,47,6,GOLD);
                a.put(i,45,5,OAK);
                a.lamp(i,44,5,3,false);
            }
            a.across(-6,48,6,6,OAK);
        }
        base(p,0,36,0,10,10,2,BOND);
        base(p,0,49,0,8,8,4,OAK);
        base(p,0,50,0,8,8,4,LOW);
        needle(p,0,51,0,9,21,tile,BRASS);
        // The great bell and its rope occupy only the centre of the tower.
        p.post(0,46,0,48,OAK);
        for(int j=0;j<4;j++)octagon(p,0,42+j,0,4-j,1,j==0?GOLD:BRASS);
        p.post(0,41,0,46,COPPER_ROSE);
        p.put(0,41,0,LIT);
        p.post(0,4,0,35,IRON_CHAIN);
        p.put(0,3,0,LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));

        for(int i=0;i<4;i++){
            int y=i*9;
            var a=p.facade(0,y,0,FACES[(4-i)%4]);
            for(int x=-4;x<=4;x++){
                int j=x+5;
                for(int z=5;z<=7;z++){
                    a.stair(x,j,z,SPRUCE_STAIRS,EAST);
                    a.box(x,j+1,z,x,j+4,z,AIR);
                }
                a.put(x,j,4,OAK);
                a.put(x,j+1,4,x%3==0?GOLD:SPRUCE_FENCE);
                if(x%3==0)a.put(x,j+2,4,LANTERN);
            }
            a.box(5,9,5,7,9,7,SPRUCE_PLANKS);
            a.box(5,10,5,7,13,7,AIR);
            a.put(4,9,4,LOW);
        }
        ClothQuay.dress(p,k);
    }

    private static void landing(Stonework p,Block tile,int k){
        p.box(-7,0,-4,7,0,4,SPRUCE_PLANKS);
        p.frame(-8,0,-5,8,5,tile);
        for(int s:SIDES){
            p.along(6*s,1,-4,1,BARREL);
            p.put(6*s,2,-4,LANTERN);
            p.put(6*s,2,1,k%2==1?RAW_COPPER_BLOCK:HAY_BLOCK);
            for(int t:SIDES){
                p.post(5*s,1,3*t,6,OAK);
                p.put(5*s,4,3*t,BRASS);
                p.rib(5*s,4,3*t,3*s,6,3*t,OAK);
            }
            p.across(-6,6,s*3,6,OAK);
            p.lamp(s*4,5,3,2,false);
        }
        p.across(-4,1,-3,4,OAK);
        p.across(-3,1,2,3,STRIPPED_SPRUCE_LOG);
        for(int x=-4;x<=4;x++){
            Block goods=switch(Math.floorMod(k+x,5)){
                case 0 -> HAY_BLOCK;
                case 1 -> BARREL;
                case 2 -> BOOKSHELF;
                case 3 -> WOOL.white();
                default -> WET_SPONGE;
            };
            p.put(x,2,-3,goods);
            if(x%3==0)p.put(x,3,-3,goods);
            if(x%2==0 && Math.abs(x)<=2)p.put(x,2,2,x==0?LANTERN:POTTED_FERN);
        }
        for(int z=-4;z<=4;z++){
            int y=10-Math.abs(z);
            for(int x=-6;x<=6;x++)p.put(x,y,z,x%4==0?WOOL.white():tile);
            for(int s:SIDES)p.put(6*s,y,z,OAK);
        }
    }
}
