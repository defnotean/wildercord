package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The squares, back lanes and household gardens occupy one block,
 * with a one-block stair curb on all sides and a three-block public way
 * between curbs. Clips cut through the houses and never through ownership. */
final class WardStreets {
    private WardStreets(){}
    record Address(int x,int z,House house,Trade trade,int key){
        void place(OathholdCanvas c){
            OathholdBuildings.place(c,x,1,z,house,trade,key);
        }
    }
    private static final Roof[] STYLES=Roof.values();
    private static final CivicPlan PAVING=new CivicPlan(WardStreets::curb);
    private static final java.util.Map<Terrace,CivicPlan> YARDS=new java.util.concurrent.ConcurrentHashMap<>();
    private record Terrace(WardPlan.Layout street,Theme theme,int face,int trim){
        CivicPlan plan(){
            return YARDS.computeIfAbsent(this,a->new CivicPlan(p->{
                switch(a.street){
                    case COMMON -> throw new IllegalStateException("Missing workshop");
                    case HOUSE -> SmallGardens.gardens(p.facade(0,0,0,a.face>0?SOUTH:NORTH),a.theme,a.trim);
                    case COURT -> SmallGardens.lodge(p,a.theme,a.trim);
                    case STREET -> SmallGardens.street(p,a.theme,a.trim);
                }
            }));
        }
    }

    static Theme theme(WardPlan b){
        return b.east()?(b.north()?Theme.SCHOLARS_NE:Theme.MARITIME_SE)
            :(b.north()?Theme.IRONWORKS_NW:Theme.MERCHANTS_SW);
    }
    static CivicPlan yard(WardPlan b){
        if(b.layout()==WardPlan.Layout.COMMON){
            var fair=FairDay.at(b.cx(),b.cz());
            if(fair!=null)return fair.plan();
            var square=GuildSquare.at(b.cx(),b.cz());
            if(square!=null)return CraftMarket.plan(square);
        }
        return new Terrace(b.layout(),theme(b),b.layout()==WardPlan.Layout.HOUSE?b.front():1,
            (b.roll()/3)%3).plan();
    }

    static Address[] addresses(WardPlan b){
        var homes=original(b);
        for(int i=0;i<homes.length;i++)homes[i]=BalconyRow.fit(homes[i]);
        return homes;
    }

    static Address[] original(WardPlan b){
        if(b.layout()==WardPlan.Layout.COMMON)return new Address[0];
        Theme type=theme(b);
        int roll=b.roll();
        boolean manor=b.layout()==WardPlan.Layout.HOUSE;
        boolean court=b.layout()==WardPlan.Layout.COURT;
        Address[] result=new Address[manor?2:4];
        for(int i=0;i<result.length;i++){
            int side=(i&1)==0?-1:1,row=manor?b.front():i<2?-1:1;
            int x=b.cx()+12*side,z=b.cz()+row*(court?14:manor?13:12);
            int seed=OathholdOrigin.hash(x,3+i,z);
            var roof=STYLES[(seed/3+i)%STYLES.length];
            var home=new House(7,court||manor?5:6,2+seed%3,type,roof,
                (court?-row:row)>0?SOUTH:NORTH,OathholdOrigin.hash(x,195+i,z)<59);
            var trade=i==0?Trade.forOffice(OathholdPopulation.quadrantMerchant(b.east(),b.north(),roll))
                :i==result.length-1?Trade.forOffice(OathholdPopulation.quadrantSecondary(b.east(),b.north(),roll))
                :Trade.neighborhood(type,seed+i);
            result[i]=new Address(x,z,home,trade,seed);
        }
        return result;
    }

    static void build(OathholdCanvas c,WardPlan b){
        PAVING.place(c,b.cx(),1,b.cz());
        yard(b).place(c,b.cx(),1,b.cz());
        if(b.layout()==WardPlan.Layout.COMMON){
            var fair=FairDay.at(b.cx(),b.cz());
            if(fair!=null)fair.book(c);
            return;
        }
        if(b.layout()==WardPlan.Layout.HOUSE){
            int x=b.left(),z=b.back(),r=b.mainWidth()-1;
            // Both of MissToasted's full-size houses keep their original
            // interiors and entry steps. No more pasting them over an alley.
            boolean made=b.copper()
                ?OathholdSchematic.placeHouse2(c,1,x,z,x+r,z+r,false,b.rotation())
                :OathholdSchematic.placeHouse1(c,1,x,z,x+r,z+r,false,b.rotation());
            if(!made){
                var fallback=new House(8,8,3,theme(b),Roof.CROSS,b.front()>0?SOUTH:NORTH);
                OathholdBuildings.place(c,b.cx(),1,b.cz()-10*b.front(),fallback,Trade.CURIO,b.roll());
            }
        }
        var homes=addresses(b);
        for(Address address:homes){
            address.place(c);
            if(address.house().lookout())RoofGarden.fit(c,address);
        }
        for(var a:homes)LaneWindows.place(c,Lane.address(b,a));
        if(b.layout()==WardPlan.Layout.STREET)for(int i=0;i<homes.length;i++)
            ServiceWindow.at(b,homes[i],i).place(c);
        var crossing=GalleryLink.forBlock(b,homes);
        if(crossing!=null)crossing.place(c);
        for(var a:homes)if(a.house().attic())LostMail.place(c,a);
    }

    private static void curb(Stonework p){
        // Repeat up to the midline. Adjacent blocks agree on the
        // material of every shared paving stone, even at intersections.
        for(int x=-24;x<=24;x++)for(int z=-24;z<=24;z++){
            int a=Math.abs(x),b=Math.abs(z),k=Math.min(a,b);
            if(Math.max(a,b)<22)continue;
            Block tile=k>=22?(k==24?LIT:k==22?LOW:BOND):
                Math.max(a,b)==24?k==0?LIT:k%8==0?CHISELED_STONE_BRICKS:MUD_BRICKS:
                k%8==0?PALE:MID;
            p.put(x,-1,z,tile);
        }
        p.box(-22,0,-22,22,0,22,ASHLAR);
        p.frame(-21,0,-21,21,21,MID);
        for(Direction way:FACES){
            var a=p.facade(0,0,0,way);
            for(int i=-21;i<=21;i++){
                a.stair(i,0,22,STONE_BRICK_STAIRS,NORTH);
                if(i%6==0)a.put(i,0,21,CHISELED_STONE_BRICKS);
            }
            for(int s:SIDES){
                a.put(s*20,0,20,LOW);
                a.put(s*21,0,21,BOND);
            }
        }
        for(int s:SIDES){
            var a=p.facade(21*s,0,21*s,s>0?SOUTH:NORTH);
            a.post(0,1,0,6,POLISHED_BLACKSTONE_WALL);
            a.put(0,1,0,CHISELED_TUFF_BRICKS);
            a.put(0,5,0,BRASS);
            a.across(-2,6,0,0,DARK_OAK_LOG);
            a.along(0,6,-2,0,DARK_OAK_LOG);
            a.lamp(-2,5,0,2,false);
            a.lamp(0,5,-2,2,false);
            a.put(0,7,0,GOLD);
            a.put(0,8,0,LANTERN);
        }
    }
}
