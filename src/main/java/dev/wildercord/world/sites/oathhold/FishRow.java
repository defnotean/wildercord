package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import net.minecraft.world.item.DyeColor;

/** Stepped merchant houses along the quay. The ledgers stay in the
 * hands of the relevant trades. A public stair connects each counter
 * to the rooms of the family above it. */
public enum FishRow {
    SMOKEHOUSE(-44,9,2,FISHMONGER_SAILOR,
        "Smoked for the Crossing","I sold the first of the catch. The second I sent straight up to the abbey on a boy's back. He carried the empty basket home on his head."),
    CUSTOMS(-68,10,3,JEWELER_BANKER,
        "One Coat, Grey","One bolt of grey wool, ten paces. Seven blue. For lining the six small boats. I remember our foreman taking his measurements in the rain."),
    LINES(-94,11,2,CARPENTER_MASON,
        "Soundings","The end of the line is thirty knots off. Someone cut it and tied it back on. Ask the class aboard Twilight School. They have my good line."),
    KETTLES(104,8,2,BAKER_COOK,
        "My Mother Writes","Are my spoons safe? Send news of the house when you can. Your father says the painted fish is still there. Your little brother will be glad."),
    PIGMENTS(-147,12,3,ALCHEMIST_HERBALIST,
        "A Little Blue","For sails, boil it twice. For cloth, only once. For a signal flag, use every scrap. Spread it on the steps until the salt comes out."),
    PILOTS(-177,11,2,SCHOLAR_SCRIBE,
        "Without the Stars","Twenty years I have taught my students to watch the height of the light. My own boat was brought in by the smell of cinnamon. I have amended the course."),
    WARDEN(-202,9,3,CITY_WATCHMAN,
        "North Passage","Kept the gate up for six boats. A man on a roof waved his hat. I am pleased to report the hat is safe. I delivered it myself."),
    OUTFITTERS(147,12,2,CLOTHIER_TAILOR,
        "One Dry Sleeve","If you find your old coat on someone else tomorrow, have a heart. Their own is probably in the sea."),
    NAILS(177,11,3,BLACKSMITH,
        "Half a Barrel","No, I will not charge him. When I came back there was one nail on the counter and a little paper boat to say thank you."),
    PRAYER(202,9,2,PRIEST_CLERIC,
        "Three for a Penny","There are no candles left. If you would like a light, write a name on the back of a chart. The harbor will keep watch for you.");

    public static final List<FishRow> SHOPS=List.of(values());
    public final int z,side,levels;
    final int width;
    final Archetype job;
    private final String title,page;

    FishRow(int z,int width,int levels,Archetype job,
            String title,String page){
        this.z=z;
        this.width=width;
        this.levels=levels;
        this.job=job;
        this.title=title;
        this.page=page;
        side=(ordinal()&1)==0?1:-1;
    }

    public String title(){return title;}
    public String sign(){
        return switch(this){
            case SMOKEHOUSE -> "Smokehouse";
            case CUSTOMS -> "Harbour Customs";
            case LINES -> "Line & Lead";
            case KETTLES -> "Kettle Shop";
            case PIGMENTS -> "Sail Dyers";
            case PILOTS -> "Pilot School";
            case WARDEN -> "North Watch";
            case OUTFITTERS -> "Outfitters";
            case NAILS -> "Ship Nails";
            case PRAYER -> "Chart Chapel";
        };
    }

    // Inspecting the roster before game bootstrap must not initialize blocks.
    private Block wall(){
        return switch(this){
            case SMOKEHOUSE,KETTLES,PILOTS,NAILS -> BRICKS;
            case CUSTOMS,PRAYER -> BOND;
            case LINES -> DYED_TERRACOTTA.red();
            case PIGMENTS -> MUD_BRICKS;
            case WARDEN -> PALE;
            case OUTFITTERS -> DYED_TERRACOTTA.brown();
        };
    }

    private Block roof(){
        return switch(this){
            case SMOKEHOUSE,WARDEN,NAILS -> MINT;
            case CUSTOMS,KETTLES,PILOTS -> TEAL;
            case LINES,PIGMENTS,PRAYER -> BLUE;
            case OUTFITTERS -> TERRACOTTA;
        };
    }

    private DyeColor color(){
        return switch(this){
            case SMOKEHOUSE -> DyeColor.LIGHT_BLUE;
            case CUSTOMS -> DyeColor.BLUE;
            case LINES -> DyeColor.RED;
            case KETTLES -> DyeColor.LIME;
            case PIGMENTS -> DyeColor.PURPLE;
            case PILOTS -> DyeColor.CYAN;
            case WARDEN -> DyeColor.WHITE;
            case OUTFITTERS -> DyeColor.ORANGE;
            case NAILS -> DyeColor.GRAY;
            case PRAYER -> DyeColor.YELLOW;
        };
    }

    static void goods(OathholdCanvas c){
        for(var shop:values()){
            if(!c.intersects(501,shop.z-14,534,shop.z+14))continue;
            c.lecternBook(511,2,shop.z,EAST,shop.title,shop.job.title,List.of(shop.page));
            for(int i=1;i<shop.levels;i++)for(int s:SIDES)
                c.bed(510,2+i*9,shop.z+s*2,shop.color(),WEST);
        }
    }

    static void build(Stonework p){
        for(var shop:values())shop.house(p.facade(518,0,shop.z,EAST));
    }

    private void house(Stonework p){
        var walls=wall();
        var roof=roof();
        int cap=1+levels*9;
        for(int y=1;y<=cap;y+=9){
            p.box(-width,y,-12,width,y,12,SPRUCE_PLANKS);
            for(int k:new int[]{-4,4})p.along(k,y,-11,11,DARK_OAK_LOG);
            p.frame(-width,y,-12,width,12,LOW);
        }
        for(int s:SIDES){
            var q=p.facade(0,0,12*s,s>0?SOUTH:NORTH);
            q.box(-width,2,0,width,cap,0,walls);
            p.box(s*width,2,-12,s*width,cap,12,walls);
            for(int room=0;room<levels;room++){
                int floor=1+room*9;
                q.across(-width,floor,1,width,PALE);
                q.across(-width,floor+1,1,width,room==0?LOW:BOND);
                p.along(s*width,floor,-12,12,BOND);
                for(int k:SIDES){
                    int x=k*width;
                    q.post(x,floor+1,1,floor+9,WHITE);
                    q.put(x,floor+1,2,LOW);
                    q.put(x,floor+8,2,GOLD);
                    q.post(k*3,floor+1,1,floor+9,QUARTZ_PILLAR);
                    window(q,k*(width+3)/2,floor+3,room!=0);
                    int j=k*7;
                    p.box(x,floor+3,j-1,x,floor+6,j+1,PEARL);
                    p.put(x,floor+4,j,LIT);
                }
                if(room>0)window(q,0,floor+3,true);
            }
            arch(q,0,2,0,2,3,3,2,PALE,BOND);
            q.box(-2,2,-1,2,6,1,AIR);
            for(int k:SIDES){
                q.along(k*4,8,0,3,DARK_OAK_LOG);
                q.lamp(k*4,7,3,3,false);
            }
            q.across(-width,cap,1,width,WHITE);
            stepped(q,cap);
        }
        pitch(p,0,cap+1,12,-12,width+1,width+4,roof,roof==TEAL?MINT:BRASS);
        chimney(p,cap);
        furniture(p);
        for(int j=0;j<levels-1;j++)flight(p,j);
    }

    private void window(Stonework q,int center,int y,boolean flowers){
        q.box(center-2,y,0,center+2,y+4,0,HONEY);
        for(int j=-2;j<=2;j++){
            if(j==0)q.post(center,y,0,y+4,DARK_OAK_LOG);
            if(Math.abs(j)==1)q.put(center+j,y+2,0,LIT);
            q.put(center+j,y+4,1,Math.abs(j)==2?PALE:BOND);
            if(flowers){
                q.put(center+j,y-1,1,SPRUCE_PLANKS);
                if(Math.abs(j)==1)q.put(center+j,y,1,j<0?POTTED_ALLIUM:POTTED_CORNFLOWER);
                else q.leaf(center+j,y,1,FLOWERING_AZALEA_LEAVES);
            }
        }
        q.put(center,y+5,1,CHISELED_QUARTZ_BLOCK);
    }

    private void stepped(Stonework q,int cap){
        var walls=wall();
        int t=(ordinal()%3==0?3:2);
        for(int i=-width;i<=width;i++){
            int y=cap+Math.round((width+6)*(float)(width-Math.abs(i)/t*t)/width);
            q.post(i,cap+1,0,y,walls);
            int lip=(Math.abs(i)%t==0 && i!=0)?5:1;
            q.post(i,Math.max(cap,y-lip),1,y+1,WHITE);
            q.put(i,y,2,PALE);
            if(i==0){
                q.put(0,y+2,1,GOLD);
                q.put(0,y+3,1,LANTERN);
            }
        }
        lancet(q,0,cap+2,0,3,4,3,WATERGLASS,LIT);
    }

    private void chimney(Stonework p,int cap){
        int x=side*(width-2);
        p.box(x-1,cap,-7,x+1,cap+11,-5,BRICKS);
        p.box(x-1,cap+12,-7,x+1,cap+12,-5,LOW);
        for(int k:SIDES)p.post(x+k,cap+13,-6,cap+14,BRICK_WALL);
        p.across(x-1,cap+15,-6,x+1,BRICKS);
        if(this==SMOKEHOUSE || this==NAILS)p.put(x,cap+13,-6,CAMPFIRE);
    }

    private void flight(Stonework p,int level){
        int back=level==0?1:-1;
        int x=back*side*(width-3);
        for(int j=1;j<=9;j++){
            int z=(j-6)*back;
            int y=1+9*level+j;
            for(int i=-1;i<=1;i++){
                p.post(x+i,y-j,z,y-1,i==0?BRICKS:DARK_OAK_PLANKS);
                p.stair(x+i,y,z,i==0?BIRCH_STAIRS:SPRUCE_STAIRS,back==1?SOUTH:NORTH);
                p.box(x+i,y+1,z,x+i,y+4,z,AIR);
            }
            for(int i:SIDES){
                p.put(x+2*i,y,z,STRIPPED_DARK_OAK_LOG);
                p.put(x+2*i,y+1,z,DARK_OAK_FENCE);
            }
        }
    }

    private void furniture(Stonework p){
        for(int j=0;j<levels;j++){
            int y=1+9*j;
            for(int z:new int[]{-6,6}){
                p.across(-width+1,y+8,z,width-1,DARK_OAK_LOG);
                p.lamp(0,y+7,z,3,false);
            }
            if(j==0)continue;
            household(p.facade(0,y,0,SOUTH),j);
            for(int u:SIDES){
                p.put(u*3,y+1,-9,BARREL);
                p.put(u*3,y+2,-9,LANTERN);
                p.put(u*4,y+1,8,BOOKSHELF);
                p.put(u*4,y+2,8,POTTED_OAK_SAPLING);
                // A continuous ledge under the flowers, with a clear
                // passage between the desk and the window bench.
                p.put(u*3,y+1,8,SPRUCE_PLANKS);
                p.put(u*2,y+1,8,SPRUCE_PLANKS);
            }
            p.across(-1,y+1,8,1,SPRUCE_PLANKS);
            for(int i=-2;i<=2;i++)p.stair(i,y+1,10,SPRUCE_STAIRS,SOUTH);
            p.put(0,y+2,8,LANTERN);
            p.put(0,y+1,-9,CRAFTING_TABLE);
            p.put(0,y+2,-9,POTTED_FERN);
        }
        var q=p.facade(-side*5,1,0,side>0?WEST:EAST);
        q.box(-5,1,-1,5,1,-1,SPRUCE_PLANKS);
        q.box(-5,1,2,5,3,2,DARK_OAK_PLANKS);
        for(int k=-4;k<=4;k+=2)q.put(k,2,-1,tally(k));
        // The stored routes step over the bare sections of the sill.
        // Keep those at their original height and off the display.
        for(int k=-3;k<=3;k+=2){
            q.put(k,1,-1,STRIPPED_OAK_WOOD);
            q.put(k,0,-2,BRASS);
            q.put(k,0,0,BRASS);
        }
        for(int k:SIDES){
            q.post(k*5,2,-1,8,DARK_OAK_LOG);
            q.rib(k*5,6,-1,k*3,8,-1,STRIPPED_SPRUCE_LOG);
            q.put(k*5,2,-2,LANTERN);
            q.put(k*5,1,-2,BARREL);
            for(int j=1;j<=3;j++)q.put(k*j,4,2,tally(j));
        }
        q.put(0,4,2,LANTERN);
        q.along(0,1,3,4,BARREL);
        q.put(0,2,4,COMPOSTER);
        if(this==SMOKEHOUSE || this==KETTLES)q.put(0,1,2,SMOKER);
        p.put(3*side,2,9,BARREL);
        p.put(3*side,3,9,LANTERN);
        counter(p);
    }


    // A customer can use the tools opposite the sales counter
    // without going behind it or into the family rooms upstairs.
    private void counter(Stonework p){
        Direction back=side>0?WEST:EAST;
        int start=this==PILOTS?8:7;
        p.put(6*side,2,start,switch(this){
            case SMOKEHOUSE,KETTLES -> SMOKER;
            case LINES,OUTFITTERS -> LOOM;
            case PILOTS,CUSTOMS -> CARTOGRAPHY_TABLE;
            case WARDEN,NAILS -> SMITHING_TABLE;
            case PIGMENTS -> BARREL;
            case PRAYER -> CRAFTING_TABLE;
        });
        if(this==PIGMENTS)p.put(6*side,3,start,BREWING_STAND);
        p.put(6*side,2,start+1,STRIPPED_OAK_WOOD);
        p.put(6*side,3,start+1,switch(this){
            case SMOKEHOUSE -> PACKED_ICE;
            case CUSTOMS -> CARPET.gray();
            case LINES -> HAY_BLOCK;
            case KETTLES -> CAKE;
            case PIGMENTS -> POTTED_CORNFLOWER;
            case PILOTS -> HONEY;
            case WARDEN -> CARPET.blue();
            case OUTFITTERS -> CARPET.cyan();
            case NAILS -> HEAVY_WEIGHTED_PRESSURE_PLATE;
            case PRAYER -> CARPET.white();
        });
        int clerk=this==PIGMENTS || this==PILOTS?2:-3;
        for(int i=0;i<2;i++){
            p.stair(4*side,2,start+i,DARK_OAK_STAIRS,back);
            p.stair(-6*side,2,clerk+i,DARK_OAK_STAIRS,back);
            if(this==PILOTS || this==PRAYER)p.stair(-(3+i)*side,2,9,DARK_OAK_STAIRS,NORTH);
            else p.stair(-3*side,2,7+i,DARK_OAK_STAIRS,back);
        }
    }

    private void household(Stonework q,int floor){
        // The front room is a workshop in most houses. A screen and
        // tester over the twins keep the beds out of sight of a caller.
        Block trim=switch(this){
            case PRAYER,KETTLES -> WOOL.yellow();
            case LINES,NAILS -> WOOL.red();
            case WARDEN,CUSTOMS -> WOOL.blue();
            case OUTFITTERS,SMOKEHOUSE -> WOOL.cyan();
            case PIGMENTS -> WOOL.purple();
            case PILOTS -> WOOL.green();
        };
        for(int x=-3;x<=3;x++)for(int z=-5;z<=6;z++){
            int i=Math.abs(x),j=Math.min(z+5,6-z);
            if(i+j==3 && j==0)continue;
            boolean star=i+j==4 || i==0 && j>=2;
            q.put(x,0,z,i==3 || j==0?WOOL.brown():star?WOOL.yellow():i+j==3?WOOL.white():trim);
        }
        for(int s:SIDES){
            int u=s*4;
            q.post(u,1,-10,6,DARK_OAK_LOG);
            q.post(u,1,-6,6,STRIPPED_DARK_OAK_LOG);
            q.along(u,6,-10,-6,SPRUCE_PLANKS);
            q.box(s>0?1:-4,6,-10,s>0?4:-1,6,-6,trim);
            q.along(u,5,-10,-6,GOLD);
            q.post(u,2,-6,4,trim);
            q.put(u,1,-6,BARREL);
            q.put(u,5,-6,LIT);
            q.put(s*3,1,-6,BOOKSHELF);
            q.put(s*3,2,-6,s<0?POTTED_BLUE_ORCHID:CANDLE);
            q.put(s*3,5,-6,trim);
            q.put(s*2,5,-6,WOOL.white());
            q.put(s*2,4,-6,trim);
            q.put(s*2,3,-6,GOLD);
            int x=s*(width-1);
            for(int z:new int[]{-9,-5,0,5,9}){
                q.post(x,1,z,8,STRIPPED_SPRUCE_LOG);
                q.put(x,6,z,BRASS);
            }
            for(int z:new int[]{-11,-10,6,7,8,10,11}){
                q.put(x,1,z,BOOKSHELF);
                q.put(x,2,z,z==7?LANTERN:BOOKSHELF);
                if(z<0 || z>9)q.post(x,3,z,5,z==10?trim:BOOKSHELF);
            }
            q.along(x,6,-11,11,DARK_OAK_PLANKS);
            q.post(s*(width-2),1,10,2,BARREL);
            q.put(s*(width-2),3,10,s>0?POTTED_BLUE_ORCHID:LANTERN);
            q.put(s*3,2,8,s>0?POTTED_ALLIUM:FLOWER_POT);
            q.put(s,2,8,s>0?tally(floor):FLOWER_POT);
            q.across(-2,6,10,2,SPRUCE_PLANKS);
            q.post(s*3,1,10,6,STRIPPED_DARK_OAK_LOG);
        }
        q.across(-4,6,-6,4,DARK_OAK_LOG);
        for(int x:new int[]{-4,0,4})q.put(x,6,-6,BRASS);
        q.put(0,5,-6,trim);
        for(int x:new int[]{-2,-1,0,1,2})q.put(x,5,10,x==0?LIT:trim);
        int s=side*(floor==2?1:-1);
        q.along(s*3,1,-2,2,DARK_OAK_PLANKS);
        q.put(s*3,1,0,switch(this){
            case NAILS -> SMITHING_TABLE;
            case PILOTS,CUSTOMS -> CARTOGRAPHY_TABLE;
            case LINES,OUTFITTERS -> LOOM;
            case SMOKEHOUSE,KETTLES -> SMOKER;
            case PIGMENTS -> BARREL;
            case WARDEN -> FLETCHING_TABLE;
            case PRAYER -> BOOKSHELF;
        });
        q.put(s*3,2,-2,LANTERN);
        q.put(s*3,2,1,tally(2));
        q.put(s*3,2,2,side>0?POTTED_FERN:FLOWER_POT);
        if(this==PIGMENTS)q.put(s*3,2,0,BREWING_STAND);
        // The watch house's return flight takes the back of this
        // desk. Give its clerk a separate landing for drawing routes.
        if(this==WARDEN && floor==1){
            for(int z=-2;z<=0;z++){
                q.stair(2,1,z,SPRUCE_STAIRS,WEST);
                q.put(4,1,z,z==-1?CARTOGRAPHY_TABLE:DARK_OAK_PLANKS);
            }
            q.put(4,2,-2,LANTERN);
            q.put(4,2,0,CARPET.blue());
        }else for(int z=-1;z<=1;z++)q.stair(s*5,1,z,SPRUCE_STAIRS,s>0?EAST:WEST);
        q.put(-s*3,1,-3,BARREL);
        q.put(-s*3,2,-3,POTTED_BIRCH_SAPLING);
    }

    private Block tally(int x){
        return switch(this){
            case SMOKEHOUSE -> x==0?CAULDRON:x%3==0?SPONGE:PACKED_ICE;
            case CUSTOMS -> x==0?GOLD:x%2==0?IRON_BLOCK:BRASS;
            case LINES -> x==0?LOOM:x%3==0?HAY_BLOCK:STRIPPED_OAK_LOG;
            case KETTLES -> x==0?CAKE:x%3==0?MELON:PUMPKIN;
            case PIGMENTS -> x==0?BREWING_STAND:x%3==0?POTTED_FERN:POTTED_BLUE_ORCHID;
            case PILOTS -> x==0?CARTOGRAPHY_TABLE:x%2==0?BOOKSHELF:SEA_LANTERN;
            case WARDEN -> x==0?SMITHING_TABLE:x%3==0?POLISHED_BLACKSTONE:CHISELED_STONE_BRICKS;
            case OUTFITTERS -> x==0?LOOM:x%3==0?WOOL.green():x%2==0?WOOL.orange():WOOL.white();
            case NAILS -> x==0?SMITHING_TABLE:x%3==0?IRON_BLOCK:RAW_IRON_BLOCK;
            case PRAYER -> x==0?LIT:x%3==0?LANTERN:GOLD;
        };
    }
}
