package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

/** Pass all eight working gates. Test each bridge up to the curtain
 * walk on each side, including doors at a negative chunk boundary. */
public final class GateWalkTest extends FleetWalk {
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

    private void walk(){
        int start=outer?31:25;
        path=new CityFootpath(level,169,x0-35,z0-35,x0+35,z0+35).from(x(0,start),0,z(0,start));
        for(int u=-5;u<=5;u++){
            for(int v=0;v<start;v++)step(u,1,v);
            if(!outer && face==Direction.NORTH){
                for(int j=1;j<=15;j++)step(u,j+1,-j);
                step(u,16,-17);
            }else step(u,0,-8);
        }
        book(x(-17,2),2,z(-17,2),2);
        path.near(x(-17,2),1,z(-17,2));
        int far=0;
        for(int s:new int[]{-1,1}){
            for(int y:new int[]{1,9,17,25,33})far=Math.max(far,step(s*19,y,1));
            step(s*31,outer?20:17,0);
            check(!at(x(23*s,0),18,z(23*s,0)).isAir(),"missing tower "+s);
            if(face.getAxis()==Direction.Axis.Z){
                check(at(x(15*s,0),2,z(15*s,0)).is(CHEST) && at(x(15*s,0),3,z(15*s,0)).isAir(),"armory");
                path.near(x(15*s,0),1,z(15*s,0));
            }
        }
        int count=0;
        for(var post:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(post.lx()-x0)>23 || Math.abs(post.lz()-z0)>23)continue;
            path.steps(post.lx(),post.ly()-1,post.lz());
            count++;
        }
        check(count==5,"stations "+count);
        var crowd=level.getEntitiesOfClass(OathholdCitizen.class,
            new AABB(pos(x0-24,1,z0-24),pos(x0+24,36,z0+24)));
        check(crowd.size()>=count,"watch on duty "+crowd.size());
        System.out.println("PASSAGE "+face+" "+(outer?"outer":"inner")+" posts "+count+" longest climb "+far);
    }

    private void look(String name,int u,int y,int v,int a,int b,int d){
        view(name,x(u,v),y,z(u,v),x(a,d),b,z(a,d));
    }

    private void visit(String name,Direction normal,boolean outside){
        face=normal;
        outer=outside;
        int r=outer?960:224;
        x0=face.getStepX()*r;
        z0=face.getStepZ()*r;
        int xx=outer && face.getAxis()==Direction.Axis.X?60:72;
        int zz=outer && face.getAxis()==Direction.Axis.Z?60:72;
        place(name,x0-xx,z0-zz,x0+xx,z0+zz,this::draw);
        server(this::walk);
        look("wide",8,21,69,0,25,0);
        loaded(x(-17,2),2,z(-17,2));
        look("bridge",0,4,39,0,23,0);
        if(face==Direction.SOUTH){
            look("crown",27,47,43,9,32,0);
            look("shoulder",45,10,52,12,22,0);
            look("return",-12,16,-58,0,26,0);
            look("port",-2,4,19,-1,10,0);
            look("door",-3,4,3,-19,5,1);
            look("watch",-14,4,1,-20,4,2);
            look("rise",-15,12,1,-23,14,3);
            look("cross",22,28,0,0,27,0);
            look("winch",5,28,-1,0,29,4);
            if(outer){
                look("wings",37,59,23,18,51,0);
                look("eyes",-17,53,20,-20,54,3);
            }else{
                look("warden",4,12,31,12,15,16);
                look("sword",-4,6,24,-13,12,16);
            }
            time(17800);
            look("night",10,14,54,1,19,0);
            time(2400);
        }else{
            look("seal",1,34,36,0,32,0);
            if(!outer && face==Direction.NORTH){
                look("steps",0,4,4,0,16,-17);
                look("rise",3,20,-17,1,11,16);
            }
        }
    }

    @Override protected void record(){
        visit("drawbridge",Direction.SOUTH,true);
        visit("sovereign",Direction.SOUTH,false);
        visit("song",Direction.NORTH,false);
        visit("abbeyroad",Direction.NORTH,true);
        visit("sands",Direction.WEST,false);
        visit("lion",Direction.WEST,true);
        visit("marina",Direction.EAST,false);
        visit("fish",Direction.EAST,true);
    }
}
