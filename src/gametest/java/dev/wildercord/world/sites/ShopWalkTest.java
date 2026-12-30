package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdInnerCore;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import dev.wildercord.world.sites.oathhold.ShopRow;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class ShopWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }


    private void dry(){
        for(int x=34;x<=46;x++)for(int z=-23;z<=-9;z++)for(int y=1;y<=3;y++){
            check(at(x,y,z).getFluidState().isEmpty(),"wet counter at "+x+","+y+","+z);
        }
    }

    private int visits;
    private void room(CityFootpath map,int x,int y,int z){
        check(at(x,y,z).getBlock() instanceof BedBlock && at(x+1,y,z).getBlock() instanceof BedBlock,
            "missing bed "+x+","+y+","+z);
        map.near(x,y-1,z);
        visits++;
    }

    private void trades(){
        var path=new CityFootpath(level,169,-96,-31,128,94).from(0,0,-3);
        int chests=0;
        for(int i=0;i<9;i++){
            int x=(i-4)*20,w=new int[]{5,7,8}[i%3],d=w==8?8:7,floors=2+i/2%3;
            path.steps(x,0,-16);
            path.steps(x,0,-16-d-1);
            path.near(x+Math.min(3,w-3),0,-15);
            for(int k=1;k<floors;k++)room(path,x+Math.min(4,w-3),1+k*5,-19);
            if(w==8||w==7 && i%4==0){
                int u=x+w-2,v=-14-d;
                check(at(u,1,v).is(CHEST)&&at(u,2,v).isAir(),"stock "+i);
                path.near(u,0,v);
                chests++;
            }
        }
        check(visits==16 && chests==4,"show street "+visits+" / "+chests);
        room(path,49,6,75);
        path.near(46,0,83);
        book(46,1,83,2);
        check(at(41,2,84).is(STAINED_GLASS.cyan()) && at(40,1,84).is(CARTOGRAPHY_TABLE),
              "salvage counter");
        check(at(45,9,81).is(STRIPPED_DARK_OAK_LOG) && at(48,9,81).is(WOOL.orange()),
              "missing ferry pennant on the gallery");
        check(at(53,1,69).is(CHEST) && at(53,2,69).isAir(),"blocked curio store");
        for(int z=71;z<=88;z++)path.steps(45,0,z);
        path.near(40,0,84);
        path.near(52,0,82);
        path.near(53,0,69);
        var stands=level.getEntitiesOfClass(ArmorStand.class,new AABB(pos(51,0,81),pos(53,4,83)));
        check(!stands.isEmpty(),"iron display");
        int n=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            if(x<32||x>126||z<0||z>91)continue;
            path.steps(x,who.ly()-1,z);
            n++;
        }
        check(n>=10,"neighbours "+n);
        var people=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(33,0,65),pos(60,18,91)));
        check(people.size()>=2,"armorer and visitor");
        System.out.println("SHOP HOUSES nine trades, "+visits+" beds, "+chests+" tills, "+n+" town posts, curios and armour");
    }

    private void oldLamp(){
        // Only alter the disposable room, after its daytime and evening
        // visits. Demonstrate the older pendant and both missing supports.
        var hook=BlockPos.containing(pos(45,9,81));
        server(()->level.setBlock(hook.west(2),AIR.defaultBlockState(),2));
        client.waitFor(mc->mc.level.getBlockState(hook.west(2)).isAir(),120);
        view("unhooked",45.5,5.73,87.7,45.5,6.32,81.5);
        server(()->{
            for(int x=-3;x<=3;x++)level.setBlock(hook.offset(x,0,0),AIR.defaultBlockState(),2);
            for(int i=0;i<6;i++)level.setBlock(hook.below(i),IRON_CHAIN.defaultBlockState(),2);
            level.setBlock(hook.below(6),LANTERN.defaultBlockState().setValue(
                net.minecraft.world.level.block.LanternBlock.HANGING,true),2);
        });
        client.waitFor(mc->mc.level.getBlockState(hook.below(6)).is(LANTERN),120);
        view("pendant",45.5,5.73,87.7,45.5,6.32,81.5);
        server(()->level.setBlock(hook.below(4),AIR.defaultBlockState(),2));
        client.waitFor(mc->mc.level.getBlockState(hook.below(4)).isAir(),120);
        view("loose",45.5,5.73,87.7,45.5,6.32,81.5);
    }

    @Override protected void record(){
        place("shops",-112,-47,159,111,c->{
            ShopRow.row(c);
            // Extend the ground beyond the last populated sector. Tilly
            // can walk east of x=131 on her way to the next address.
            if(c.clipMinLx()>=32 && c.clipMinLx()<=128 && c.clipMinLz()>=0 && c.clipMinLz()<=80){
                OathholdInnerCore.build(c);
                OathholdPopulation.build(c);
            }
        });
        server(()->{
            dev.wildercord.world.sites.oathhold.OathholdLaw.registerCityNow(level,0,169,0);
            check(!at(140,0,33).isAir(),"missing eastern pavement");
            trades();
        });
        view("street",-70,16,23,-48,11,-15);
        loaded(-80,5,-16);
        view("signs",-69,8,9,-12,9,-10);
        String[] titles={"bread","cloth","roots","smith","timber","maps","fish","coins","curios"};
        for(int i=0;i<9;i++){
            int x=(i-4)*20;
            view(titles[i],x-4,10,i>=6?1:9,x+1,11,-12);
            view(titles[i]+"_trade",x,3,-12,x+4,2,-16);
        }
        view("stair",-46,2,-11,-46,5,-17);
        view("hearth",-39,3,-17,-36,2,-23);
        view("upper",-40,8,-16,-36,7,-20);
        view("rafters",-42,9,-13,-35,6,-19);
        view("passage",113,4,32,36,7,32);
        view("shops",45,2,91,46,3,82);
        view("iron",44,3,84,52,3,82);
        view("stone_loach",45.5,2.6,86.2,44,4.2,69);
        client.waitFor(mc->dev.wildercord.world.sites.oathhold.Playbill.watching(mc.player)!=null,110);
        view("hoist",45.5,5.73,87.7,45.5,6.32,81.5);
        view("tackle",48.8,6.81,84.57,45.678,6.2,81.5);
        view("salvage",43,2.6,81,39,2.71,83.7);
        view("repair",45,2.67,77,50,2.62,72);
        view("case",49.93,2.56,86.1,52.48,2.18,81.87);
        view("curator",50,4,86,43,3,80);
        view("mezzanine",42,3,86,48,7,75);
        view("house",43,8,76,51,7,75);
        view("bridge",60,40,11,52,11,39);
        view("blocks",99,48,8,60,3,35);
        time(18000);
        view("oils",-47,8,4,-59,10,-13);
        view("tally",62,6,1,41,8,-14);
        view("uncollected",45,3,87,51,4,79);
        server(this::dry);
        oldLamp();
    }
}
