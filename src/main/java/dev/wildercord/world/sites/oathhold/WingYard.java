package dev.wildercord.world.sites.oathhold;

import java.util.List;
import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.lore.Keepsake;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.core.Direction.*;
import static java.lang.Math.*;

/** The covered rookery by the eastern door of the market, a line of
 * brass feathers and an open workshop round the feet of the hammer.
 * Carts still turn from the north gate into the furnace road. */
public final class WingYard {
    private WingYard(){}
    public static final int ROOST=-43, ROW=58;
    public static final int FORGE=-164, WAY=115, FLIGHT=118;
    public enum Bench {
        SONG(ROOST+3,ROW,LAPIS_BLOCK,"the blue music box on Birdsong Walk"),
        HEAT(-181,112,COPPER,"the copper bellows by the hot chutes"),
        HAMMER(-171,110,IRON_BLOCK,"the iron key under the little hammer"),
        BATH(-148,110,SEA_LANTERN,"the shining button on the cooling bath");
        public static final List<Bench> ALL=List.of(values());
        public final BlockPos at;
        public final Block button;
        public final String clue;
        Bench(int x,int z,Block b,String title){at=new BlockPos(x,1,z);button=b;clue=title;}
    }

    public static int plinthX(int i){return i<8?-188+3*i:-161+3*(i-8);}
    public static BlockPos plinth(int i){return new BlockPos(plinthX(i),1,FLIGHT);}
    // The numbered rolls and the keepsake case use different orders.
    private static final class Gifts {
        static final List<Keepsake> PERCH=java.util.stream.IntStream.range(0,16)
            .mapToObj(i->java.util.Objects.requireNonNull(Keepsake.from("master_"+
                dev.wildercord.aura.world.MastersRules.schoolId(i)))).toList();
    }
    public static Keepsake gift(int i){return Gifts.PERCH.get(i);}
    public static BlockPos arrival(){return new BlockPos(FORGE,1,WAY);}
    static final CivicPlan PLAN=new CivicPlan(WingYard::draw,true);
    static void place(OathholdCanvas c){
        if(!c.intersects(-190,32,-26,125))return;
        PLAN.place(c,0,0,0);
        c.lecternBook(-39,1,61,EAST,"Two in Brass","Sela Wren",List.of(
            "After the river rose, a girl at the school asked us to send her a noise from home. She could no longer remember the sound of her father's key in the lock.",
            "We made a little box and put in every noise we could think of. The girl had moved on before the runner reached her school.",
            "So we gave the box wings. When it came back it brought us the scraping of a broom on the steps of a very distant house. I keep that sound in the blue stone.",
            "Touch the blue stone to borrow a tune. Follow the brass feathers south and then west through the market. Take your tune to the wing makers at the Great Forge.",
            "Show a pair to someone you know at a school. They can keep a bird for you. The other will always know the way back.\n\n/adventurer wings"));
        c.lecternBook(-158,1,109,SOUTH,"A Wing for Each","Tin Nur",List.of(
            "Touch the copper at the flumes with a bare hand. At the little press touch the iron when the head is down. Twice, with a rise between. Cool both birds at the shining stone.",
            "A pair only has to be made once. Speak about your school with someone you know there. If they trust you they can give the bird a home.",
            "One bird stays here on its school stand. Touch it with an empty hand to fly to your friend. Ask your friend about their bird to come home. Stand still while the birds take your weight.",
            "If you've done the rounds on all eight postal streets there are other places the birds can find you. The runners will tell you where.\n\n/adventurer wings"));
    }

    private static void draw(Stonework p){
        for(int z=32;z<=115;z++)for(int a=-8;a<=8;a++){
            int x=-35+a;
            if(abs(a)>3 && (z<34 || z>88))continue;
            int h=abs(a),r=floorMod(z-ROW,10);
            Block m=h==8?COPPER_ROSE:h==7?TEAL:h==6?MINT:h==3?(r%5==0?GOLD:COPPER):
                h==2?PALE:(r==0 || r==1)?BOND:(r+a)%3==0?ASHLAR:MID;
            if(h<3 && r==3-h)m=h==0?GOLD:BRASS;
            if(h==3 && r==8)m=LIT;
            p.put(x,0,z,m);
        }
        // A broken thread through the timbered market. Retain the
        // old mosaic below the middle arcade and its traders.
        for(int x=-186;x<=-35;x++){
            int r=floorMod(x+39,9);
            if(x< -123){
                for(int u=-5;u<=4;u++){
                    int h=abs(u);
                    Block v=h==4?COPPER:h==3?NIGHT:h==2?(r%3==0?BRASS:COPPER_ROSE):LOW;
                    if(h<3 && r==h+3)v=h==0?LIT:BRASS;
                    p.put(x,0,WAY+u,v);
                }
            }else if(x< -96 || x> -72){
                for(int u=-1;u<=1;u++)if(r==abs(u)+3)p.put(x,0,WAY+u,u==0?LIT:COPPER);
            }
        }
        for(int x=-168;x<=-160;x++)for(int z=100;z<=125;z++){
            int r=abs(x-FORGE),h=abs(z-WAY);
            Block m=r==4?COPPER:r==3?NIGHT:r==2?COPPER_ROSE:LOW;
            if(h<=4)m=r+h==4?GOLD:r+h==3?COPPER:r+h<3?DARK:m;
            else if((r+h)%5==0)m=r==3?LIT:MID;
            p.put(x,0,z,m);
        }
        p.put(FORGE,0,WAY,CHISELED_TUFF_BRICKS);
        rookery(p.facade(ROOST,0,ROW,SOUTH));
        canopy(p.facade(-29,0,44,WEST),false);
        canopy(p.facade(-29,0,76,WEST),true);
        canopy(p.facade(-132,0,97,EAST),false);
        canopy(p.facade(-132,0,64,EAST),true);
        for(int z:new int[]{39,79})stand(p,-45,z,true);
        stand(p,-29,59,false);
        stand(p,-132,111,false);
        for(int i=0;i<16;i++)altar(p,plinthX(i),i);
        bellows(p.facade(-181,0,112,SOUTH));
        press(p.facade(-171,0,110,SOUTH));
        cool(p.facade(-148,0,110,SOUTH));
        for(var a:Bench.ALL){
            var t=a.at;
            p.put(t.getX(),0,t.getZ(),GOLD);
            p.put(t.getX(),1,t.getZ(),a.button);
        }
    }
    private static void rookery(Stonework p){
        for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
            int a=abs(x),b=abs(z),r=max(a,b),j=a+b;
            if(j>9)continue;
            if(r<=5 && j<=7){
                p.put(x,0,z,j==7 || r==5?TEAL:j==6?COPPER:r<3?SKY:j%2==0?PALE:MID);
                if(r==5 && min(a,b)==2 || r==4 && min(a,b)==3){
                    p.post(x,1,z,9,STRIPPED_DARK_OAK_LOG);
                    for(int i:new int[]{1,2,7,9})p.put(x,i,z,i==1 || i==7?COPPER:BRASS);
                    if(r==5)p.put(x,6,z,LIT);
                }
                if(r<=1){
                    p.put(x,1,z,j==0?LIT:GOLD);
                    if(j<=1)p.put(x,2,z,j==0?SKY:MINT);
                }
            }
            if(r>=4 || j>=6){
                int q=r==6 || j==9?8:9;
                p.put(x,q,z,q==9?TEAL:COPPER);
                if(r==5 && j<=7 || j==7 && r<=5)p.put(x,10,z,MINT);
                if(q==8 && (x==0 || z==0))p.lamp(x,7,z,2,false);
            }
            if(r<5 && j<=6){
                int y=15-max(r,(j*2+2)/3);
                boolean rib=a==0 || b==0 || a==b;
                p.put(x,y,z,rib?COPPER:((x-z)&1)==0?WATERGLASS:AZURE);
                if(rib)p.put(x,y-1,z,GOLD);
                if(r==4 || j==6)p.put(x,10,z,LIT);
            }
        }
        p.post(0,13,0,19,COPPER);
        p.put(0,17,0,LIT);
        p.put(0,20,0,GOLD);
        for(int s:SIDES){
            p.rib(0,17,0,s*3,20,-1,GOLD);
            p.rib(0,16,0,s*3,18,-2,TEAL);
            p.rib(s,16,0,s*3,17,-2,MINT);
            p.put(s,18,-1,LIT);
            p.put(s*3,20,0,COPPER);
            for(int f:SIDES){
                p.post(2*s,1,4*f,3,TEAL);
                p.put(2*s,4,4*f,GOLD);
                p.lamp(2*s,8,4*f,2,false);
                p.put(4*s,1,2*f,TEAL);
                p.put(4*s,2,2*f,POTTED_AZURE_BLUET);
            }
        }
        p.along(3,1,-1,1,TEAL);
        p.put(3,2,-1,LANTERN);
    }
    private static void canopy(Stonework p,boolean warm){
        Block cloth=warm?WOOL.red():WOOL.cyan();
        Block inlay=warm?DYED_TERRACOTTA.red():TEAL;
        for(int x=-4;x<=4;x++){
            for(int z=-2;z<=2;z++){
                p.put(x,0,z,(abs(x)+abs(z))%2==0?BRASS:COPPER_ROSE);
                int y=7-abs(z);
                p.put(x,y,z,abs(x)==4 || z==0?COPPER:abs(x)%3==0?WOOL.white():cloth);
                if(abs(z)==2)p.put(x,y-1,z,abs(x)%3==0?WOOL.white():cloth);
            }
            if(abs(x)==3){
                for(int s:SIDES){
                    p.post(x,1,s,5,DARK_OAK_LOG);
                    p.put(x,1,s,COPPER);
                    p.put(x,4,s,GOLD);
                }
                p.put(x,3,0,inlay);
                p.put(x,7,0,GOLD);
                p.put(x,8,0,IRON_BARS);
                p.put(x,9,0,LIT);
            }
            if(abs(x)<3){
                p.put(x,1,0,abs(x)==2?inlay:warm?SMITHING_TABLE:CARTOGRAPHY_TABLE);
                if(abs(x)==2)p.put(x,2,0,x<0?POTTED_CORNFLOWER:LANTERN);
                p.put(x,3,-2,BOOKSHELF);
                p.post(x,1,-2,2,x%2==0?BARREL:CHISELED_BOOKSHELF);
            }
        }
    }
    private static void stand(Stonework p,int x,int z,boolean fruit){
        base(p,x,0,z,3,3,2,fruit?TEAL:DARK);
        for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++){
            int r=abs(a)+abs(b);
            if(r>3)continue;
            p.put(x+a,1,z+b,r==3||abs(a)==2||abs(b)==2?COPPER:GRASS_BLOCK);
            if(r!=2 || a*b==0)continue;
            p.put(x+a,2,z+b,fruit?CORNFLOWER:RED_TULIP);
        }
        p.post(x,1,z,fruit?6:11,fruit?CHERRY_LOG:DARK_OAK_LOG);
        if(fruit){
            for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){
                int r=abs(i)+abs(j);
                if(r>4)continue;
                int y=8-r/2;
                p.leaf(x+i,y,z+j,CHERRY_LEAVES);
                if(r<4)p.leaf(x+i,y-1,z+j,r%2==1?AZALEA_LEAVES:CHERRY_LEAVES);
                if(r==3 && i*j==0)p.put(x+i,y-1,z+j,LIT);
            }
        }else{
            for(int s:SIDES){
                p.rib(x,7,z,x+s*2,9,z,COPPER);
                p.post(x+s*2,9,z,11,TEAL);
                p.lamp(x+s*2,8,z,2,false);
            }
            p.across(x-2,11,z,x+2,GOLD);
            p.post(x,10,z,14,COPPER);
            p.put(x,13,z,LIT);
            p.put(x,15,z,GOLD);
        }
    }
    private static void altar(Stonework p,int x,int i){
        int z=FLIGHT;
        p.put(x,0,z,COPPER);
        p.put(x,1,z,LODESTONE);
        p.put(x,1,z+1,i%2==0?DARK:LOW);
        p.post(x,2,z+1,3,COPPER);
        p.put(x,4,z+1,LIT);
        p.put(x,5,z+1,BRASS);
        p.put(x,6,z+1,i%2==0?TEAL:BLUE);
        if(i==0 || i==7 || i==8 || i==15){
            p.post(x,7,z+1,9,COPPER);
            p.put(x,8,z+1,GOLD);
            p.put(x,10,z+1,LIT);
        }
    }
    private static void bellows(Stonework p){
        p.across(-5,1,-1,5,NIGHT);
        for(int s:SIDES){
            p.post(s*4,1,0,5,POLISHED_BASALT);
            p.put(s*4,3,0,FIREGLASS);
            p.put(s*4,6,0,COPPER);
            p.put(s*4,7,0,LIT);
            p.post(s*3,1,-1,2,COPPER);
            p.post(s*2,1,-1,3,NIGHT);
            p.put(s*2,2,-1,GOLD);
            p.rib(s*2,4,-1,0,6,-1,COPPER);
            p.put(s*2,1,0,BLACKSTONE);
        }
        p.across(-1,2,-1,1,LIT);
        p.across(-1,3,-1,1,FIREGLASS);
        p.put(0,5,-1,GOLD);
    }
    private static void press(Stonework p){
        p.box(-2,1,-2,2,1,-1,DARK);
        for(int s:SIDES){
            int x=s*2;
            p.post(x,1,-2,7,POLISHED_BASALT);
            p.post(x,1,0,7,POLISHED_BASALT);
            for(int z:new int[]{-2,0}){
                p.put(x,6,z,COPPER);
                p.put(x,2,z,GOLD);
                p.put(x,8,z,NIGHT);
                p.put(x,9,z,LIT);
            }
            p.along(x,7,-2,0,COPPER);
            p.put(s,1,0,NIGHT);
        }
        for(int z=-2;z<=0;z++)p.across(-2,7,z,2,z==-1?IRON_BLOCK:COPPER);
        p.put(0,8,-1,GOLD);
    }
    private static void cool(Stonework p){
        for(int x=-4;x<=4;x++)for(int z=-2;z<=0;z++){
            int r=abs(x);
            p.put(x,1,z,r==4 || z==0 || z==-2?(r%2==0?TEAL:MINT):WATER);
            p.put(x,0,z,r==4?COPPER:SEA_LANTERN);
            if(r==4 && z==-1){
                p.post(x,1,z,4,PRISMARINE_BRICKS);
                p.put(x,3,z,LIT);
                p.put(x,5,z,MINT);
            }
            if(r==4 && z==0)p.put(x,2,z,LANTERN);
        }
    }
}
