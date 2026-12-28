package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Street-level counterparts to the survey plate. Keep these cameras
 * fixed across revisions so a roofline cannot stand in for a busy street.
 * The crowded arena and the quay in OuterCornersTest are useful controls. */
public class OpenStreetTest extends FleetWalk {
    @Override protected int delay(boolean initial){return initial?66:14;}
    @Override protected int fieldOfView(){return 70;}
    @Override protected int distance(){return 8;}
    private final HashSet<BlockPos> made=new HashSet<>();

    protected void corner(String district,int x,int y,int z){
        place(district,x-58,z-58,x+58,z+58,c->{
            if(!made.add(new BlockPos(c.clipMinLx(),0,c.clipMinLz())))return;
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdGreatHall.build(c);
            OathholdAcropolisHalls.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(2310);
        view("plan",x+.02,y+46,z+.26,x,y,z);
        loaded(x,y-1,z);
        server(()->{
            var at=pos(x,y,z);
            var nearby=level.getEntitiesOfClass(OathholdCitizen.class,AABB.ofSize(at,78,10,78));
            var floor=BlockPos.containing(at).below();
            check(!level.getBlockState(floor).isAir(),"no ground "+floor);
            check(level.noCollision(AABB.ofSize(at.add(0,.93,0),.59,1.78,.59)),"camera blocked "+floor);
            check(!nearby.isEmpty(),"no homes within 39 blocks of "+district);
            int seen=0,players=0,riggers=0;
            var eye=at.add(0,1.62,0);
            for(var a:nearby){
                var hit=level.clip(new net.minecraft.world.level.ClipContext(eye,a.getEyePosition(),
                    net.minecraft.world.level.ClipContext.Block.VISUAL,
                    net.minecraft.world.level.ClipContext.Fluid.NONE,a));
                if(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS){
                    seen++;
                    if(a.rig()!=null && a.distanceToSqr(at)<14*14)riggers++;
                    if(a.puppets()!=null && a.distanceToSqr(at)<25*25)players++;
                }
            }
            if(district.equals("northwest") || district.equals("northeast") ||
                    district.equals("terrace") || district.equals("westyard"))
                check(seen>0,"vacant at street level "+district);
            if(district.equals("outwall"))check(riggers>=2,"deserted wheel ("+riggers+")");
            if(district.equals("eastbank") || district.equals("southroad") || district.equals("quay"))
                check(players>=2,"no performance at "+district+" ("+players+")");
            System.out.println("CORNER "+district+" "+x+" "+y+" "+z+" neighbours "+nearby.size()+" visible "+seen);
        });
        view("north",x,y+1.62,z,x,y+2.02,z-20);
        view("east",x,y+1.62,z,x+20,y+2.02,z);
        view("south",x,y+1.62,z,x,y+2.02,z+20);
        view("west",x,y+1.62,z,x-20,y+2.02,z);
        time(17918);
        view("night",x,y+3.04,z,x+(x<0?1:-1)*12,y+3.86,z+(z<0?1:-1)*11);
    }
    @Override protected void record(){
        corner("terrace",-177,17,-151);
        corner("northwest",-204,1,-210);
        corner("northeast",204,1,-210);
        corner("guild",146,1,34);
        corner("westyard",-283,1,-58);
        corner("eastward",281,1,50);
        corner("abbeybank",45,2,-261);
        corner("sunbank",-47,1,260);
    }
}
