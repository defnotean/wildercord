package dev.wildercord.world.sites;

import dev.wildercord.town.Town;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdInnerCore;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class LanternWalkTest extends OathholdWalk {
    private int beds,far;
    private void sleep(CityFootpath map,int x,int y,int z){
        check(at(x,y,z).getBlock() instanceof BedBlock && at(x+1,y,z).getBlock() instanceof BedBlock,
            "bed pair "+x+","+y+","+z);
        far=Math.max(far,map.near(x,y-1,z));
        beds++;
    }

    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }

    private void doors(){
        var way=new CityFootpath(level,169,30,91,79,151).from(55,0,150);
        for(int x:new int[]{42,54,66})sleep(way,x,6,120);
        sleep(way,68,6,110);
        sleep(way,71,11,98);
        for(int y:new int[]{11,17})for(int row:new int[]{-1,1})for(int x=40;x<=64;x+=8){
            if(x<64 || row>0)sleep(way,x,y,113+row*10);
        }
        check(beds==19,"all rooms");
        int cook=way.steps(50,0,118);
        check(at(44,5,106).is(SPRUCE_PLANKS) && at(44,6,106).is(DARK_OAK_PLANKS),"upstairs lounge");
        check(at(54,1,132).is(Town.BOUNTY_BOARD),"bounties");
        way.near(54,0,132);
        book(48,1,117,3);
        way.near(48,0,117);
        check(at(43,3,97).is(CHEST) && at(43,4,97).isAir(),"inn stock");
        var guild=new CityFootpath(level,169,111,36,161,90).from(113,0,63);
        for(int z:new int[]{50,84}){
            check(at(136,1,z).is(OathholdContent.GUILD_REQUEST_BOARD),"guild board");
            guild.near(136,0,z);
        }
        book(150,1,63,4);
        guild.near(150,0,63);
        guild.near(148,0,76);
        check(at(148,1,76).is(CHEST) && at(148,2,76).isAir(),"treasury");
        int residents=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            if(x>=116 && x<=156 && z>=43 && z<=87)guild.steps(x,who.ly()-1,z);
            else if(x>=36 && x<=75 && z>=96 && z<=149)way.steps(x,who.ly()-1,z);
            else continue;
            residents++;
        }
        check(residents==22,"posts");
        var a=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(115,-1,41),pos(158,20,89)));
        var b=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(34,-1,92),pos(76,22,152)));
        check(a.size()>=16 && b.size()>=6,"live posts "+a.size()+"+"+b.size());
        System.out.println("LANTERN HOUSE routes to 19 beds up to "+far+" blocks, cook "+cook+
            ", 2 books, 3 boards, gallery "+guild.steps(130,10,49)+", 22 positions, "+a.size()+"+"+b.size()+" people");
    }

    @Override protected void record(){
        place("lantern",16,32,169,158,c->{
            OathholdInnerCore.build(c);
            OathholdPopulation.build(c);
        });
        server(this::doors);
        view("yard",49,13,155,55,14,125);
        loaded(55,16,130);
        view("tavern",55,16,161,55,15,124);
        view("canal",6,15,135,51,13,113);
        view("street",22,3,145,49,10,124);
        view("sign",15,8,113,30,12,124);
        view("bow",54,3,146,55,4,125);
        view("fire",50,3,113,44,2,104);
        view("pantry",64,2,103,50,2,96);
        view("common",55,3,125,55,4,108);
        view("bar",55,3,118,43,2,122);
        view("study",52,8,108,42,7,105);
        view("rooms",46,8,117,40,7,122);
        view("stair",72,3,102,65,5,102);
        view("balcony",59,8,133,46,7,142);
        view("bed",41,13,108,39,12,102);
        view("rooftop",74,42,148,50,14,115);
        view("guild",136,21,119,136,21,79);
        loaded(136,26,87);
        view("crest",139,20,106,136,23,82);
        view("approach",115,4,104,135,18,71);
        view("west",100,9,64,120,15,65);
        view("portal",133,3,88,135,6,61);
        view("hall",136,3,80,136,5,50);
        view("desk",131,3,60,126,2,51);
        view("upstairs",128,14,51,145,9,74);
        view("deeds",138,3,64,151,3,65);
        view("sun",118,25,91,137,13,55);
        time(18000);
        view("shields",134,17,116,136,18,80);
        view("return",39,7,154,54,13,127);
        view("flame",12,14,139,43,11,118);
    }
}
