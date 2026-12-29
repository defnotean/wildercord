package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import net.minecraft.world.item.DyeColor;
import java.util.List;

/** Timber houses at the ends of the harbour. Small trades below,
 * bedrooms and a family balcony above. Addresses face the sea. */
final class NetHouses {
    private static final Block POST=DARK_OAK_WOOD,PINE=STRIPPED_SPRUCE_WOOD,LIME=CALCITE;
    static final CivicPlan PLAN=new CivicPlan(NetHouses::build,true);
    private NetHouses(){}
    static void place(OathholdCanvas c){
        if(!c.intersects(483,-288,923,-222) && !c.intersects(483,222,923,288))return;
        PLAN.place(c);
        for(var h:Berth.LOTS){
            if(!c.intersects(h.x()-9,h.z()-11,h.x()+9,h.z()+11))continue;
            DyeColor shade=switch(h.style()){
                case 0->DyeColor.BROWN;
                case 1->DyeColor.CYAN;
                case 2->DyeColor.RED;
                case 3->DyeColor.BLUE;
                case 4->DyeColor.GREEN;
                default->DyeColor.ORANGE;
            };
            for(int j=1;j<=h.rise();j++){
                for(int s:SIDES)c.bed(h.X(s*2),j*8+1,h.Z(-5),shade,h.turn()==1?NORTH:SOUTH);
            }
        }
        c.lecternBook(839,1,-245,SOUTH,"The Line Comes In","The red house",List.of(
            "Open a window on a wet night and listen to the line. Hear that hard little tap? That's a button in a sleeve. If it is slow and heavy, that's the post. I hang the bags under the awning.",
            "I wrote to every family on the six boats. Five sent a stamp. One sent a button. I knew the coat straight away."));
        c.lecternBook(540,1,235,NORTH,"Three Parts","Rope maker",List.of(
            "Spin each strand to your left, then lay the three strands together to the right. Spin all the same way and it comes apart.",
            "My sons argue about this every time we make a line, usually while they're heading in opposite directions with it."));
        c.lecternBook(695,1,279,NORTH,"Soundings","Edda at the anvil",List.of(
            "A nail rings high if it's too short. In the summer I used to hear the water through the floor. Now the shipwrights are hammering so loud I can't hear myself whistle.",
            "When we launch her they say they'll stop for a whole minute. You can come stand here with me if you like."));
        c.lecternBook(864,1,-239,SOUTH,"Crows Have Rules","Pinned to the net tower",List.of(
            "Bring nothing sharp up into a net. Leave your boots, your knife and your sharp opinions in the house across the lane.",
            "Only children think this is a bell tower. We dry our nets here. The bell tells the porters when the catch has been weighed."));
    }

    private static void build(Stonework p){
        road(p,581,623,-1,222,287);
        road(p,781,922,-1,222,287);
        road(p,484,592,1,222,287);
        road(p,593,783,1,260,287);
        for(var h:Berth.LOTS){
            var q=p.facade(h.x(),0,h.z(),h.turn()==1?SOUTH:NORTH);
            home(q,h);
        }
        tower(p.facade(862,0,-241,SOUTH));
        rope(p.facade(540,0,241,NORTH));
        for(int x:new int[]{598,800,826,871,901})line(p,x,-257,x%3);
        for(int x:new int[]{506,530,571,620,681,731})line(p,x,261,x%3);
    }

    private static void road(Stonework p,int a,int b,int s,int front,int back){
        for(int x=a;x<=b;x++){
            int first=s>0?front:-back,last=s>0?back:-front;
            p.along(x,0,first,last,x%5==0?MID:ASHLAR);
            for(int z=front;z<=back;z++){
                int v=Math.abs(z-258);
                if(v<=3)p.put(x,0,z*s,x%12==0?PINE:v==3?STRIPPED_OAK_WOOD:SPRUCE_PLANKS);
                if(z==228 || z==265 || z==285)p.put(x,0,z*s,x%10==0?LIT:BRASS);
            }
            if(front==222 && x>=536 && x%13<6)p.stair(x,1,s*222,STONE_BRICK_STAIRS,s>0?NORTH:SOUTH);
        }
    }

    private static Block roof(int style){
        return switch(style){
            case 0->COPPER_ROSE;
            case 1->TEAL;
            case 2->BRICKS;
            case 3->DARK;
            case 4->MINT;
            default->DYED_TERRACOTTA.orange();
        };
    }

    private static void home(Stonework p,Berth h){
        Block wall=switch(h.style()){
            case 0->OAK_PLANKS;
            case 1,4->LIME;
            case 2->DYED_TERRACOTTA.red();
            case 3->MUD_BRICKS;
            default->BRICKS;
        };
        int eave=h.high()+8;
        for(int i=0;i<=h.rise();i++){
            boolean ground=i==0,top=i==h.rise();
            var q=p.facade(0,i*8,0,SOUTH);
            q.box(-8,0,-8,8,0,8,ground?STONE_BRICKS:SPRUCE_PLANKS);
            q.frame(-8,0,-8,8,8,POST);
            for(int y=1;y<=7;y++)q.frame(-8,y,-8,8,8,ground?LOW:wall);
            for(Direction d:FACES){
                var face=q.facade(8*d.getStepX(),0,8*d.getStepZ(),d);
                for(int x:new int[]{-8,-3,3,8}){
                    face.post(x,1,0,7,POST);
                    face.put(x,1,0,ground?MID:PINE);
                    face.put(x,7,0,PINE);
                }
                face.across(-8,0,0,8,POST);
                face.across(-8,7,0,8,POST);
                for(int s:SIDES){
                    int u=s*5;
                    face.box(u-1,2,0,u+1,5,0,PEARL);
                    face.post(u,2,0,5,PINE);
                    face.put(u+s,4,0,LIT);
                    face.put(u-s,4,0,HONEY);
                    face.rib(u+3*s,4,1,u+s,7,1,PINE);
                    if(!ground && d.getAxis()==Direction.Axis.Z){
                        face.across(u-2,1,1,u+2,SPRUCE_PLANKS);
                        for(int v=-2;v<=2;v++){
                            face.leaf(u+v,2,1,v%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                            if(v%2==0)face.put(u+v,3,1,v==0?POPPY:h.style()%2==0?ALLIUM:DANDELION);
                        }
                    }
                }
                boolean door=(ground && d.getAxis()==Direction.Axis.Z) || (d==SOUTH && i==1);
                if(door){
                    face.box(-2,1,0,2,5,0,AIR);
                    face.across(-2,6,0,2,PINE);
                    face.along(0,6,0,2,POST);
                    face.lamp(0,5,2,1,false);
                }else{
                    face.box(-1,3,0,1,5,0,WATERGLASS);
                    face.put(0,4,0,LIT);
                }
            }
            for(int s:SIDES){
                q.across(-7,7,s*5,7,POST);
                q.lamp(0,6,s*5,1,false);
                q.post(s*7,1,7,7,POST);
                q.post(s*7,1,-7,7,POST);
            }
            if(ground)store(q,h);
            else loft(q,h,top);
        }
        balcony(p,h);
        roof(p,h,eave);
        for(int i=0;i<h.rise();i++)stairs(p.facade(0,i*8,0,SOUTH),h.highSide(i));
    }

    private static void store(Stonework p,Berth h){
        var q=p.facade(-h.side()*5,0,0,h.side()>0?EAST:WEST);
        q.box(-4,1,1,4,1,1,SPRUCE_PLANKS);
        q.box(-4,1,-2,4,3,-2,PINE);
        Block tool=switch(h.job()){
            case BAKER_COOK -> SMOKER;
            case CARPENTER_MASON -> STONECUTTER;
            case ALCHEMIST_HERBALIST -> BREWING_STAND;
            case SCHOLAR_SCRIBE -> CARTOGRAPHY_TABLE;
            case BLACKSMITH -> ANVIL;
            case CLOTHIER_TAILOR -> LOOM;
            case FISHMONGER_SAILOR -> BARREL;
            case JEWELER_BANKER -> SMITHING_TABLE;
            default -> FLETCHING_TABLE;
        };
        q.put(0,1,1,tool);
        for(int i=-3;i<=3;i++){
            Block sample=switch(h.job()){
                case BAKER_COOK -> i%2==0?PUMPKIN:CAKE;
                case ALCHEMIST_HERBALIST -> i%2==0?POTTED_FERN:POTTED_AZURE_BLUET;
                case CARPENTER_MASON -> i%2==0?CUT_SANDSTONE:OAK_LOG;
                case SCHOLAR_SCRIBE -> BOOKSHELF;
                case CLOTHIER_TAILOR -> i%2==0?WOOL.white():WOOL.red();
                case FISHMONGER_SAILOR -> i%2==0?PACKED_ICE:SPONGE;
                case JEWELER_BANKER -> i==0?GOLD:IRON_BLOCK;
                default -> i%2==0?IRON_BLOCK:RAW_IRON_BLOCK;
            };
            q.put(i,4,-2,sample);
            if(i!=0 && i%2==0)q.put(i,2,1,sample);
        }
        for(int d:SIDES){
            q.put(4*d,1,0,BARREL);
            q.put(4*d,2,0,LANTERN);
            q.put(3*d,2,1,d==1?POTTED_BLUE_ORCHID:FLOWER_POT);
            q.post(4*d,1,-2,6,POST);
            p.put(d*3,1,6,BARREL);
            p.put(d*3,2,6,d>0?POTTED_DANDELION:LANTERN);
            p.across(-1,0,d*4,1,BRASS);
        }
        p.put(h.side()*2,1,-3,CRAFTING_TABLE);
        p.put(h.side()*2,2,-3,LANTERN);
        p.put(-h.side()*6,1,6,BARREL);
        p.put(-h.side()*6,2,6,COMPOSTER);
        // Rest out of the queue. There is still a way round either end
        // of the counter. Work left on the front bench shows through
        // the low window on the stair side of the shop.
        int s=h.side();
        for(int z=-6;z<=-5;z++)p.stair(-s*7,1,z,OAK_STAIRS,s>0?WEST:EAST);
        var coat=switch(h.style()){
            case 0->WALL_BANNER.brown(); case 1->WALL_BANNER.cyan();
            case 2->WALL_BANNER.red(); case 3->WALL_BANNER.blue();
            case 4->WALL_BANNER.green(); default->WALL_BANNER.orange();
        };
        p.put(-s*7,5,-5,coat.defaultBlockState().setValue(WallBannerBlock.FACING,s>0?EAST:WEST));
        for(int i=5;i<=6;i++)p.stair(i*s,1,5,OAK_STAIRS,NORTH);
        p.put(s*5,1,7,switch(h.job()){
            case BAKER_COOK -> SMOKER;
            case CARPENTER_MASON -> CRAFTING_TABLE;
            case ALCHEMIST_HERBALIST -> BARREL;
            case SCHOLAR_SCRIBE, FISHMONGER_SAILOR -> CARTOGRAPHY_TABLE;
            case CLOTHIER_TAILOR -> LOOM;
            default -> SMITHING_TABLE;
        });
        p.put(s*6,1,7,SPRUCE_PLANKS);
        if(h.job()==OathholdCitizenRules.Archetype.FISHMONGER_SAILOR){
            p.put(s*6,2,7,SEA_PICKLE.defaultBlockState().setValue(SeaPickleBlock.WATERLOGGED,false)
                .setValue(SeaPickleBlock.PICKLES,3));
        }else p.put(s*6,2,7,switch(h.job()){
            case BAKER_COOK -> CAKE;
            case CARPENTER_MASON -> STONECUTTER;
            case ALCHEMIST_HERBALIST -> BREWING_STAND;
            case SCHOLAR_SCRIBE -> CANDLE;
            case CLOTHIER_TAILOR -> h.style()==2?WOOL.red():WOOL.cyan();
            case CITY_WATCHMAN -> LANTERN;
            case JEWELER_BANKER -> AMETHYST_CLUSTER;
            default -> ANVIL;
        });
    }

    private static void familyTable(Stonework p,Berth h,boolean top){
        // The outside corner stays clear of the landing. A sole loft
        // has its reading nook under the rear lights. In a second loft
        // the bench faces the long shelves, away from the stairwell.
        int s=h.side();
        Direction back=s>0?WEST:EAST;
        for(int k=0;k<2;k++){
            int x,z;
            if(h.rise()==1){
                x=s*(5+k);
                z=-7;
                p.stair(x,1,-5,OAK_STAIRS,SOUTH);
            }else if(!top){
                x=s*7;
                z=5+k;
                p.stair(s*5,1,z,OAK_STAIRS,back);
            }else{
                x=s*3;
                z=(h.turn()==1?2:4)+k;
                p.stair(s,1,z,OAK_STAIRS,back);
            }
            if(k==0){
                p.put(x,1,z,!top?BARREL:h.rise()==2?LOOM:BOOKSHELF);
            }else{
                p.put(x,1,z,SPRUCE_PLANKS);
                p.put(x,2,z,!top?CAKE:h.rise()==2?CANDLE:POTTED_FERN);
            }
        }
    }

    private static void loft(Stonework p,Berth h,boolean top){
        for(int x=-2;x<=2;x++)for(int z=-3;z<=3;z++){
            p.put(x,0,z,Math.abs(x)+Math.abs(z)==3?BRASS:
                Math.abs(x)==2 || Math.abs(z)==3?WOOL.brown():h.style()%2==0?WOOL.red():WOOL.cyan());
        }
        for(int s:SIDES){
            p.put(3*s,1,-6,BARREL);
            p.put(3*s,2,-6,LANTERN);
            p.put(s*3,1,6,top?BOOKSHELF:BARREL);
            p.put(s*3,2,6,s>0?POTTED_FERN:FLOWER_POT);
            if(s==-h.side()){
                p.put(s*2,1,1,SPRUCE_PLANKS);
                p.put(s*2,2,1,s>0?CANDLE:POTTED_RED_TULIP);
            }
            p.post(s*3,1,-7,5,POST);
            p.put(s*2,5,-7,BRASS);
        }
        familyTable(p,h,top);
        p.post(0,1,-6,2,BOOKSHELF);
        p.put(0,3,-6,POTTED_AZURE_BLUET);
        if(top){
            var q=p.facade(h.highSide(0)*(h.rise()==2?6:-6),0,0,h.highSide(h.rise()-1)>0?EAST:WEST);
            q.box(-3,1,-1,3,3,-1,BOOKSHELF);
            q.across(-3,1,1,3,OAK_PLANKS);
            q.put(-2,2,1,LANTERN);
            q.put(2,2,1,POTTED_FERN);
        }
    }

    private static void stairs(Stonework p,int s){
        for(int y=1;y<=8;y++){
            int z=y-5;
            for(int i=4;i<=6;i++){
                p.post(i*s,1,z,y-1,i==5?PINE:POST);
                p.stair(i*s,y,z,SPRUCE_STAIRS,SOUTH);
                p.box(i*s,y+1,z,i*s,y+4,z,AIR);
            }
            p.put(3*s,y,z,POST);
            p.put(3*s,y+1,z,DARK_OAK_FENCE);
            if(y>=4)p.put(3*s,9,z,DARK_OAK_FENCE);
        }
    }

    private static void balcony(Stonework p,Berth h){
        int r=h.style()%2==0?8:5;
        p.box(-r,8,9,r,8,12,SPRUCE_PLANKS);
        p.across(-r,8,12,r,POST);
        p.across(-r,9,12,r,SPRUCE_FENCE);
        for(int s:SIDES){
            p.along(s*r,9,8,12,SPRUCE_FENCE);
            p.post(s*r,1,11,13,POST);
            p.put(s*r,2,11,LOW);
            p.put(s*r,7,11,GOLD);
            p.rib(s*r,4,11,s*(r-3),7,11,PINE);
            p.along(s*r,13,8,12,PINE);
            p.lamp(s*r,12,12,2,false);
            p.put(s*r,9,12,PINE);
            p.put(s*r,1,12,COMPOSTER);
            p.leaf(s*r,2,12,FLOWERING_AZALEA_LEAVES);
            p.put(s*r,3,12,POPPY);
            if(r>6)p.across(-r,8,11,r,POST);
        }
        // Keep the middle open for the walk to the rail.
        for(int x=-2;x<=-1;x++)p.stair(x,9,11,OAK_STAIRS,SOUTH);
        p.across(-3,9,12,3,SPRUCE_PLANKS);
        for(int x=-3;x<=3;x++){
            p.leaf(x,10,12,Math.abs(x)==2?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            p.put(x,11,12,x==0?LANTERN:x%2==0?POPPY:ALLIUM);
        }
        for(int u=-r;u<=r;u++){
            var stripe=Math.floorMod(u,4)<2?WOOL.white():h.style()%2==0?WOOL.orange():WOOL.cyan();
            for(int w=9;w<=13;w++){
                int y=7-(w-9)/2;
                p.put(u,y,w,stripe);
                if(w%2==0)p.put(u,y-1,w,stripe);
            }
            if(Math.abs(u)%4==2)p.lamp(u,4,13,1,false);
        }
        p.put(4,1,13,BARREL);
        p.put(4,2,13,h.job().merchant?POTTED_OAK_SAPLING:LANTERN);
        p.put(-3,1,12,BARREL);
        p.put(-3,2,12,LANTERN);
    }

    private static void roof(Stonework p,Berth h,int y){
        int style=h.style();
        Block tile=roof(style);
        boolean side=style==0 || style==3;
        var q=side?p.facade(0,0,0,EAST):p;
        int rise=style==4?6:style==1 || style==2?11:8;
        q.box(-8,y,-8,8,y,8,DARK_OAK_PLANKS);
        for(int v:SIDES){
            for(int x=-8;x<=8;x++){
                int hgt=rise-Math.abs(x)*rise/10;
                q.post(x,y,8*v,y+hgt,Math.abs(x)%4==0?POST:style==2?DYED_TERRACOTTA.red():LIME);
                q.post(x,y+hgt-1,9*v,y+hgt,PINE);
            }
            q.across(-8,y,9*v,8,POST);
            q.box(-2,y+1,8*v,2,y+3,8*v,HONEY);
            q.post(0,y+1,8*v,y+5,POST);
            q.put(-1,y+2,8*v,LIT);
            q.put(1,y+2,8*v,LIT);
        }
        for(int x=-10;x<=10;x++){
            int i=10-Math.abs(x);
            int hi=y+rise*i/10,lo=y+rise*Math.max(0,i-1)/10;
            q.box(x,lo-1,-10,x,hi-1,10,POST);
            q.box(x,lo,-10,x,hi,10,i==10?PINE:tile);
            for(int d:SIDES){
                q.post(x,lo-1,11*d,hi,style%2==0?BOND:PINE);
                if(i==10){
                    q.put(x,hi+1,11*d,GOLD);
                    q.put(x,hi+2,11*d,LANTERN);
                }
            }
        }
        if(side){
            for(int f:SIDES){
                var a=p.facade(0,y,f*8,f==1?SOUTH:NORTH);
                for(int w=-4;w<=4;w++){
                    a.post(w,0,0,5-Math.abs(w),LIME);
                    a.along(w,5-Math.abs(w),-5,2,style==0?COPPER:TEAL);
                    a.along(w,4-Math.abs(w),-5,2,PINE);
                }
                a.box(-1,1,0,1,2,0,HONEY);
                a.put(0,1,0,LIT);
                a.across(-4,0,1,4,POST);
            }
        }
        int x=5*h.side();
        p.box(x-1,y,-6,x+1,y+9,-5,BRICKS);
        p.box(x-1,y+10,-6,x+1,y+10,-5,LOW);
        p.put(x,y+11,-5,style%2==0?CAMPFIRE:GOLD);
        p.box(x-1,y+12,-6,x+1,y+12,-5,BRICKS);
    }

    private static void line(Stonework p,int x,int z,int color){
        for(int s:SIDES){
            p.post(x+s*7,1,z,10,POST);
            p.put(x+s*7,11,z,LANTERN);
            p.put(x+s*7,1,z+1,BARREL);
            p.put(x+s*7,2,z+1,s<0?POTTED_FERN:FLOWER_POT);
        }
        for(int i=-6;i<=6;i++){
            int top=8+Math.abs(i)/4;
            p.post(x+i,top,z,9,PINE);
            if(Math.floorMod(i,4)<3)p.post(x+i,top-3,z,top-1,Math.abs(i)<=1?
                (color==0?WOOL.red():WOOL.cyan()):WOOL.white());
        }
    }

    private static void tower(Stonework p){
        for(int s:SIDES){
            p.box(4*s-1,1,-4,4*s+1,4,4,LOW);
            for(int t:SIDES){
                p.post(4*s,4,t*4,22,POST);
                p.rib(4*s,8,4*t,4*s,17,-4*t,STRIPPED_OAK_WOOD);
                p.rib(4*s,8,4*t,-4*s,17,4*t,PINE);
                p.put(4*s,18,4*t,GOLD);
                p.put(4*s,21,4*t,GOLD);
            }
            for(int y:new int[]{7,13,19}){
                p.across(-9,y,s*4,9,PINE);
                p.along(4*s,y,-8,8,PINE);
                p.lamp(4*s,y-1,8,2,false);
                p.lamp(9*s,y-1,4,2,false);
            }
        }
        // The porters arrive along the back. They can sort corks on
        // the table side, sit facing the net and still reach the bell.
        for(int s:SIDES){
            // Keep the two narrow footways against the stone piers.
            for(int z=-3;z<=-1;z++)p.stair(9*s,1,z,SPRUCE_STAIRS,s>0?EAST:WEST);
            p.put(7*s,1,-3,BARREL);
            p.put(7*s,1,-2,LOOM);
            p.put(7*s,1,-1,STRIPPED_OAK_WOOD);
            p.put(7*s,2,-1,s>0?CARPET.blue():CARPET.yellow());
            p.put(7*s,1,1,WATER_CAULDRON.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL,3));
            p.put(7*s,1,2,s>0?CARTOGRAPHY_TABLE:CRAFTING_TABLE);
            p.put(7*s,1,3,BARREL);
            p.put(7*s,2,3,LANTERN);
        }
        base(p,0,22,0,7,7,3,POST);
        base(p,0,23,0,7,7,3,SPRUCE_PLANKS);
        p.box(-1,1,-1,1,28,1,DARK_OAK_LOG);
        for(int u=-7;u<=7;u++)for(int v=-7;v<=7;v++){
            int r=Math.abs(u)+Math.abs(v);
            if(r==11 || r<=11 && Math.max(Math.abs(u),Math.abs(v))==7)
                p.put(u,24,v,SPRUCE_FENCE);
        }
        for(int s:SIDES)for(int d:SIDES){
            p.post(4*s,23,4*d,28,POST);
            p.put(4*s,25,5*d,GOLD);
            p.put(4*s,26,5*d,LANTERN);
            for(int y=10;y<=18;y++)for(int i=4;i<=7;i++)
                if((i+y)%3!=0 || y==18)p.put(s*i,y,d*4,OAK_FENCE);
        }
        base(p,0,29,0,7,7,3,TEAL);
        needle(p,0,30,0,7,8,TEAL,MINT);
        mast(p,0,39,0,9,true);
        p.post(0,5,4,7,POST);
        p.put(0,4,4,BELL.defaultBlockState()
            .setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT,
                net.minecraft.world.level.block.state.properties.BellAttachType.CEILING));
    }

    private static void rope(Stonework p){
        for(int s:SIDES){
            p.post(s*5,1,0,19,POST);
            p.rib(s*5,1,-5,s*5,8,0,PINE);
            p.rib(s*5,1,5,s*5,8,0,PINE);
            p.along(s*5,1,-6,6,POST);
            p.put(s*5,2,-6,LANTERN);
            p.put(s*5,2,6,LANTERN);
            p.along(6*s,4,-8,5,PINE);
            for(int z:new int[]{-8,-3,3,5}){
                p.post(6*s,1,z,4,POST);
                p.put(6*s,5,z,LANTERN);
                p.put(5*s,1,z,BARREL);
            }
            for(int z:new int[]{-5,4})p.put(3*s,1,z,LOOM);

            // Each son has a side of the wheel. Never obstruct the
            // route between their posts or the approach to the book.
            p.put(2*s,1,-1,CRAFTING_TABLE);
            p.put(3*s,1,-1,BARREL);
            p.put(3*s,2,-1,s>0?CARPET.orange():CARPET.cyan());
            for(int x=2;x<=3;x++)p.stair(x*s,1,-3,SPRUCE_STAIRS,NORTH);
            p.put(s*2,1,4,STRIPPED_OAK_WOOD);
            p.put(s*2,2,4,s>0?CARPET.yellow():CARPET.white());
        }
        p.across(-5,18,0,5,POST);
        ring(p,0,11,0,6,SPRUCE_PLANKS);
        ring(p,0,11,1,5,STRIPPED_OAK_WOOD);
        for(int i=0;i<8;i++)ray(p,0,11,0,i*Math.PI/4,1,5,PINE);
        p.box(-1,10,-1,1,12,1,POST);
        p.put(0,11,2,GOLD);
        p.across(-6,3,-6,-4,HAY_BLOCK);
        mast(p,0,19,0,5,true);
    }
}
