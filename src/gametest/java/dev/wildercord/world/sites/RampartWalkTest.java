package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.core.Direction;
import static net.minecraft.world.level.block.Blocks.*;

/** Sample ordinary and right-angle joins on both curtains and the landing
 * on the high terrace, with all neighboring sector writers enabled. */
public final class RampartWalkTest extends FleetWalk {
    private Direction face;
    private boolean outer;
    private int x0,z0;

    private int x(int u,int v){return x0+u*face.getStepZ()+v*face.getStepX();}
    private int z(int u,int v){return z0-u*face.getStepX()+v*face.getStepZ();}
    private int step(int u,int y,int v){
        return path.steps(x(u,v),y,z(u,v));
    }
    private CityFootpath path;

    private void draw(OathholdCanvas c){
        for(int x=c.clipMinLx();x<=c.clipMaxLx();x++)for(int z=c.clipMinLz();z<=c.clipMaxLz();z++){
            var zone=OathholdOrigin.classify(x,z);
            if(zone==OathholdOrigin.Zone.INNER_MOAT || zone==OathholdOrigin.Zone.OUTER_MOAT ||
                OathholdTerrain.isHarborBasinWater(x,z)){
                c.fill(x,-7,z,x,-1,z,OathholdCanvas.WATER);
                c.set(x,0,z,OathholdCanvas.AIR);
            }
        }
        OathholdFortifications.build(c);
        OathholdInnerCore.build(c);
        OathholdGreatHall.build(c);
        OathholdAcropolisHalls.build(c);
        OathholdOuterLandmarks.build(c);
        OathholdOuterWards.build(c);
        OathholdPopulation.build(c);
    }


    private void inspect(boolean corner,boolean high){
        int h=outer?20:17;
        var r=new CityFootpath(level,169,x0-40,z0-40,x0+40,z0+40);
        path=r.from(x(-39,0),h,z(-39,0));
        step(-4,h,0);
        step(0,h,0);
        int steps=corner?step(0,h,-39):step(39,h,0);
        if(corner){
            step(-10,0,-6);
            int y=outer?13:12;
            book(x(-4,-1),y+1,z(-4,-1),2);
            path.near(x(-4,-1),y,z(-4,-1));
        }else step(0,high?16:0,-10);
        int n=0;
        for(var f:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.max(Math.abs(f.lx()-x0),Math.abs(f.lz()-z0))>9)continue;
            path.steps(f.lx(),f.ly()-1,f.lz());
            n++;
        }
        check(n==(corner?3:2),"staff "+n);
        for(int floor:outer?new int[]{0,6,13,20,27,34}:new int[]{0,6,12,17,23,29}){
            step(3,floor,-1);
        }
        int light=step(3,outer?34:29,1);
        System.out.println("RAMPART "+x0+" "+z0+" around "+steps+" lamp "+light);
    }

    private void look(String name,int u,int y,int v,int a,int b,int d){
        view(name,x(u,v),y,z(u,v),x(a,d),b,z(a,d));
    }
    private void stretch(String name,Direction f,int index,boolean outside){
        face=f;
        outer=outside;
        boolean high=!outer && f==Direction.NORTH;
        int r=outer?960:224;
        boolean end=r==index;
        x0=0;z0=0;
        x0=x(index,r);z0=z(index,r);
        int width=outer?61:68;
        int left=Math.max(-1023,x0-107),right=Math.min(1022,x0+107);
        int front=Math.min(1022,z0+(face==Direction.NORTH?85:width));
        int back=Math.max(-1023,z0-(face==Direction.NORTH?width:end?100:77));
        place(name,left,back,right,front,this::draw);
        server(()->inspect(end,high));
        look("approach",-50,6,30,5,20,0);
        loaded(x(0,0),outer?20:17,z(0,0));
        look("face",-16,26,58,1,25,0);
        look("cross",-30,outer?23:20,0,0,outer?21:18,0);
        if(outer || high){
            look("rise",2,8,2,4,11,-5);
            look("books",-2,outer?16:15,2,-5,outer?15:14,-2);
            look("wings",27,44,30,0,40,0);
            look("lamp",4,outer?37:32,3,-1,outer?38:33,0);
            if(!end)look("back",5,high?19:4,-27,0,high?23:10,-1);
            time(16900);
            look("evening",-75,12,36,6,19,0);
            time(2400);
        }
    }
    @Override protected void record(){
        stretch("lower",Direction.SOUTH,240,true);
        stretch("turn",Direction.SOUTH,960,true);
        stretch("innerbay",Direction.SOUTH,112,false);
        stretch("innercorner",Direction.SOUTH,224,false);
        stretch("high",Direction.NORTH,112,false);
    }
}
