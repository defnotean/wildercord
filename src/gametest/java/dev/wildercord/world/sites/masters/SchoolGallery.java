package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

abstract class SchoolGallery extends BuildingGallery {
    private MasterSitePiece hall;
    private BlockPos book,vault;

    @Override protected int spacing(){return 416;}
    @Override protected int fieldOfView(){return 69;}
    @Override protected int distance(){return 13;}
    @Override protected int delay(boolean initial){return initial?144:46;}

    protected void visit(MasterSitePiece hall,int x,int y,int z,int vx,int vy,int vz,int grade){
        this.hall=hall;
        book=new BlockPos(x,y,z);
        vault=new BlockPos(vx,vy,vz);
        Direction facing=hall.getOrientation();
        var court=new SchoolCourtPiece(BlockPos.ZERO,facing,hall.school(),grade);
        mount(hall.school(),court,grade,Blocks.GRASS_BLOCK);
    }

    protected BlockState inside(int x,int y,int z){
        return level.getBlockState(hall.localPosition(x,y,z));
    }

    @Override protected final void verify(){
        SchoolCourtPiece court=(SchoolCourtPiece)piece;
        SchoolLocation.placeHall(hall,court.localPosition(0,0,0));
        place(hall);
        check(inside(book.getX(),book.getY(),book.getZ()).is(Blocks.LECTERN),"missing lectern");
        check(inside(vault.getX(),vault.getY(),vault.getZ()).is(Blocks.CHEST),"missing reward");
        check(!inside(vault.getX(),vault.getY()+1,vault.getZ()).isSolidRender(),"blocked reward");
        for(int u=-4;u<=4;u++){
            int h=court.approach();
            for(int z=-64;z< -16;z++){
                int y=z< -36?SchoolCourtPiece.tread(court.approach(),z):SchoolPlan.of(court.school()).column(u,z).grade;
                check(!at(u,y,z).isAir() && Math.abs(y-h)<=1,"broken step "+u+"/"+z);
                for(int i=1;i<=3;i++)check(at(u,y+i,z).isAir(),"road blocked at "+u+"/"+(y+i)+"/"+z+" "+at(u,y+i,z));
                h=y;
            }
        }
        checkHall();
        System.out.println("GREAT COURT "+hall.school()+" "+SchoolPlan.of(court.school()).blocks+" cells "+court.getBoundingBox());
    }

    protected void checkHall(){}

    protected void approach(){
        var court=(SchoolCourtPiece)piece;
        view("near",2,5,-76,0,29,0);
        view("front",7,21,-101,0,44,0);
        view("road",0,court.approach()+2.62,-72,0,30,1);
        view("arrival",0,-3.38,-36,0,11,-9);
    }
}
