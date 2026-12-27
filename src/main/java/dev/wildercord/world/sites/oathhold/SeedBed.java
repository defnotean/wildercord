package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import static java.lang.Math.*;

/** Between radius 575 and 593 inclusive. u is measured along the road
 * from the centre of each patch. v increases towards the water.
 * All eight streets have an uninterrupted path along the middle. */
public record SeedBed(GardenStreet street,int row,int id,int cx,int cz,Direction outward) {
    public static final List<SeedBed> ALL=beds();
    public static final int POT=9,WELL=-9,RIM=4;
    private static List<SeedBed> beds(){
        var lots=new ArrayList<SeedBed>();
        for(var k:GardenStreet.ALL){
            for(int i=0;i<k.length();i++){
                var r=new RingReach(k.side,k.middle(i));
                lots.add(new SeedBed(k,i,lots.size(),r.x(0,-46),r.z(0,-46),Direction.fromYRot(90*k.side)));
            }
        }
        return List.copyOf(lots);
    }
    public int x(int u,int v){return cx+outward.getStepX()*v+outward.getStepZ()*u;}
    public int z(int u,int v){return cz+outward.getStepZ()*v-outward.getStepX()*u;}
    public float yaw(){return outward.toYRot();}
    public BlockPos at(BlockPos origin,int u,int y,int v){return origin.offset(x(u,v),y,z(u,v));}
    public BlockPos pot(BlockPos origin){return at(origin,POT,1,RIM);}
    public BlockPos well(BlockPos origin){return at(origin,WELL,1,-RIM);}
    public int start(){return (street.sign<0?row==street.length()-1:row==0)?-22:-24;}
    public int end(){return (street.sign>0?row==street.length()-1:row==0)?22:23;}
    public int cut(){return floorMod(row*5+street.ordinal(),7);}
    static SeedBed at(int x,int z){
        int r=max(abs(x),abs(z));
        if(r<575 || r>593)return null;
        for(var lot:ALL){
            int dx=x-lot.cx,dz=z-lot.cz;
            if(abs(dx)>24 || abs(dz)>24)continue;
            int u=lot.outward.getStepZ()*dx-lot.outward.getStepX()*dz;
            int v=lot.outward.getStepX()*dx+lot.outward.getStepZ()*dz;
            if(u>=lot.start() && u<=lot.end() && abs(v)<=9)return lot;
        }
        return null;
    }
}
