package dev.wildercord.world.sites.wilds;

import dev.wildercord.wildlife.SakuraVillager;
import dev.wildercord.wildlife.ShrineCat;
import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import static net.minecraft.core.Direction.*;

public final class CherryGalleryTest extends BuildingGallery {
    private final java.util.List<String> issues=new java.util.ArrayList<>();
    private int road;
    private CherryBanks.District district;

    private void visit(String name,CherryTownPiece piece,CherryBanks.District district,int road){
        piece.meetRoad(road);
        this.road=road;
        this.district=district;
        mount(name,piece,road);
    }

    @Override protected void record(){
        visit("festival",new SakuraVillagePiece(0,0,SOUTH),CherryBanks.District.FESTIVAL,-4);
        view("town",61,40,-25,32,8,32);
        view("street",32,3.4,13,32,6,36);
        view("cats",25,16,38,47,12,32);
        view("inn",38,18,10,14,8,31);
        view("gate",34,-1,-14,32,4,4);
        time(13200);
        view("dusk",12,24,85,33,6,33);
        view("lanterns",33,2.9,20,31,5,41);
        time(2900);

        visit("keep",new SakuraCastleTownPiece(0,0,WEST),CherryBanks.District.KEEP,4);
        view("town",-11,37,-31,32,10,32);
        view("gate",21,7,-21,32,9,6);
        view("bell",33,5.4,8,32,14,32);
        view("hall",26,8,16,16,8,31);
        view("arcade",49,3.4,14,49,4,37);
        view("crest",45,32,6,32,22,32);
        time(13400);
        view("dusk",78,45,85,32,9,32);
        time(2450);

        visit("onsen",new SakuraOnsenVillagePiece(0,0,EAST),CherryBanks.District.SPRINGS,-1);
        view("town",75,47,-15,30,7,35);
        view("falls",53,5.5,31,53,11.7,45);
        view("road",31,3,14,28,7,34);
        view("baths",29,14,48,40,7,54);
        view("jetty",20,3.5,5,14,6,32);
        view("tea",46,7,4,47,7,23);
        time(13100);
        view("dusk",40,22,-28,29,8,35);
        time(2300);

        visit("port",new SakuraCanalTownPiece(0,0,NORTH),CherryBanks.District.PORT,-6);
        view("town",6,51,-15,33,7,31);
        view("dock",31,8,21,32,4,34);
        view("wheel",38,6,32,27,6,31);
        view("river",33,2.3,8,32,4,29);
        view("temple",50,6.5,39,51,8,55);
        view("bridge",32,5,31,31,8.6,44);
        view("landing",8,6,19,11,9,9);
        view("watergate",46,3,-29,31,5,7);
        time(12800);
        view("dusk",80,43,64,31,9,33);
        check(issues.isEmpty(),String.join(" | ",issues));
    }

    @Override protected void verify(){
        var b=piece.getBoundingBox();
        var box=new AABB(b.minX(),b.minY(),b.minZ(),b.maxX()+1,b.maxY()+1,b.maxZ()+1);
        var residents=level.getEntitiesOfClass(Mob.class,box,e->e instanceof SakuraVillager || e instanceof ShrineCat);
        check(residents.size()==(district==CherryBanks.District.FESTIVAL?8:6),"missing residents "+residents.size());
        for(var e:residents){
            var hit=e.getBoundingBox();
            if(!level.noCollision(e,new AABB(hit.minX,hit.minY+.13,hit.minZ,hit.maxX,hit.maxY,hit.maxZ)))issues.add("obstructed "+e);
            if(level.noCollision(e,hit.move(0,-0.25,0)))issues.add("no floor "+e);
            if(!issues.isEmpty())System.out.println("Residents: "+issues);
        }
        for(int z=0;z<=8;z++)for(int x=district.gate-2;x<=district.gate+2;x++){
            int y=CherryBanks.rise(road,district.ground(0),z);
            check(!at(x,y,z).isAir(),"hole at "+x+"/"+z);
            for(int j=1;j<=3;j++)check(at(x,y+j,z).isAir(),"blocked stair at "+x+"/"+z);
        }
        switch(district){
            case FESTIVAL -> {
                chests(10,2,40,56,2,40);
                check(at(50,3,32).is(Blocks.BELL),"cat shrine");
            }
            case KEEP -> {
                chests(8,2,24,56,1,20);
                check(at(32,5,32).is(Blocks.BELL),"bell");
            }
            case PORT -> {
                chests(8,4,27,53,8,63);
                for(int y=3;y<=5;y++)check(at(22,y,31).isAir(),"axle blocks quay");
                for(int z:new int[]{0,67})for(int x=26;x<=37;x++){
                    var wall=at(x,0,z);
                    check(wall.isSolidRender() && wall.getFluidState().isEmpty(),"canal breach");
                }
            }
            case SPRINGS -> {
                chests(9,4,25,15,7,59);
                for(int y=2;y<=14;y++)check(at(53,y,44).is(Blocks.WATER),"waterfall");
                check(!at(23,2,54).isAir(),"hollow terrace");
            }
        }
    }

    private void chests(int x,int y,int z,int a,int b,int c){
        check(at(x,y,z).is(Blocks.CHEST) && at(a,b,c).is(Blocks.CHEST),"lost reward");
        check(!at(x,y+1,z).isSolidRender() && !at(a,b+1,c).isSolidRender(),"sealed reward");
    }
}
