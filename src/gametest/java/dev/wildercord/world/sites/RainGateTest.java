package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.Season.*;
import static net.minecraft.world.level.block.Blocks.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.StairBlock;

public class RainGateTest extends ANewDay {
    @Override protected int fieldOfView(){return 62;}
    @Override protected int distance(){return 10;}
    @Override protected int delay(boolean first){return first?109:19;}
    protected final BlockPos home=new BlockPos(0,169,0);

    protected void row(int face){
        int z=face*639;
        place(face==1?"south":"north",-156,z-78,156,z+78,c->{
            int low=face>0?623:-637,high=low+14;
            // The Exchange and abbey interrupt the ring canal. Leave their
            // squares as dry streets, including both of the coping courses.
            for(int x=-156;x<=156;x++){
                if(OathholdOrigin.classify(x,low)!=OathholdOrigin.Zone.OUTER_CANAL)continue;
                c.fill(x,-5,low,x,-5,high,OathholdCanvas.STONE_BRICKS);
                c.fill(x,-4,low,x,-1,high,OathholdCanvas.WATER);
                c.fill(x,0,low,x,0,high,OathholdCanvas.AIR);
                for(int lip:new int[]{low-1,high+1})c.fill(x,0,lip,x,1,lip,OathholdCanvas.STONE_BRICKS);
            }
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            user().getInventory().clearContent();
        });
        time(3151);
    }

    protected void landing(Season g){
        var path=new CityFootpath(level,169,g.x-15,g.z-30,g.x+15,g.z+30)
            .from(g.x,0,g.z(29));
        check(at(g.x,CROWN,g.z).is(SEA_LANTERN),"crown");
        check(at(g.x,0,g.z(LINE)).is(GOLD_BLOCK),"starter");
        book(g.x(BOOK),1,g.z(LINE),3);
        path.near(g.x(BOOK),0,g.z(LINE));
        for(int u=-3;u<=3;u++){
            for(int v=LINE;v<=28;v++)path.steps(g.x(u),0,g.z(v));
            for(int v=-6;v<LINE;v++){
                int x=g.x(u),z=g.z(v);
                for(int h=0;h<=3;h++)check(at(x,h,z).isAir(),"overhead "+x+" "+h+" "+z);
                for(int h=-3;h<0;h++)check(at(x,h,z).is(WATER),"depth "+x+" "+h+" "+z);
            }
        }
        for(int s:new int[]{-1,1}){
            for(int v=3;v<=23;v++)path.steps(g.x(s*7),0,g.z(v));
            for(int v:new int[]{10,21})path.near(g.x(s*11),0,g.z(v));
            for(int v:new int[]{5,19}){
                path.steps(g.x(s*6),0,g.z(v));
                var stair=at(g.x(s*5),0,g.z(v));
                check(stair.is(STONE_BRICK_STAIRS) && stair.getValue(StairBlock.FACING).getStepX()==g.face*s,"stair");
                check(at(g.x(s*4),0,g.z(v)).isAir() && at(g.x(s*4),-1,g.z(v)).is(PRISMARINE_BRICKS),"exit");
            }
        }
        var seats=level.getEntitiesOfClass(OathholdCitizen.class,
            new net.minecraft.world.phys.AABB(g.at(home,0,0,14)).inflate(17,6,18),
            f->f.isAlive() && f.atBoats());
        var names=new java.util.HashSet<String>();
        for(var f:seats)check(names.add(f.getName().getString()),"repeat at "+g);
        check(names.size()==16,"missing at "+g+" "+names);
        System.out.println("FOUR TIDES "+g.name+" 30x7 clear, 3 deep, four escape stairs and four trading windows");
    }
    protected void lens(Season g,String label,double x,double y,double z,double u,double h,double v){
        view(g.token.toLowerCase(java.util.Locale.ROOT)+"_"+label,
            g.x+x*g.face,y,g.z+z*g.face,g.x+u*g.face,h,g.z+v*g.face);
    }
    protected void study(Season g){
        time(3214);
        lens(g,"approach",4,3.837,31,0,10.34,0);
        loaded(g.x,CROWN,g.z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,145);
        lens(g,"front",0,2.62,26,0,10.59,0);
        lens(g,"face",0,15.3,16,0,16,1);
        lens(g,"rail",7,2.62,18,0,8.255,0);
        lens(g,"roofs",-11,13.882,24,0,8.443,10);
        lens(g,"canal",-4.498,2.97,-15,0,7.161,2);
        lens(g,"stalls",-6.1,2.36,14,-12,2.317,10);
        lens(g,"judge",-3,2.62,29,-6,2.535,25.99);
        lens(g,"edge",8.21,2.62,4,-2,2.416,22);
        lens(g,"road",0,2.621,27,0,2.63,0);
        time(13841);
        lens(g,"lights",1,3.716,23,0,11,0);
        server(()->landing(g));
    }
    @Override protected void record(){
        row(-1);
        study(Season.SNOW);
        study(BUD);
        row(1);
        study(SUN);
        study(LEAF);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
