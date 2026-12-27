package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** See the swans from the road first, then from the top landing.
 * Walk the station stairs with the district and all its stalls in place. */
public class SwanWalkTest extends ANewDay {
    @Override protected int fieldOfView(){return 72;}
    @Override protected int distance(){return 10;}
    @Override protected int delay(boolean first){return first?116:17;}
    protected final BlockPos home=new BlockPos(0,169,0);
    protected boolean longView(){return false;}
    protected void prepare(){
        int reach=longView()?289:236;
        place("swans",longView()?394:451,-reach,563,reach,this::basin);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            user().getInventory().clearContent();
        });
        time(4327);
        view("lamps",490,3.145,-108,487,12,-139);
        loaded(490,28,-108);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,145);
    }
    protected void tracks(){
        int far=0;
        for(int s:new int[]{-1,1}){
            var road=new CityFootpath(level,169,479,s<0?-224:47,500,s<0?-47:224).from(490,0,120*s);
            for(int i=0;i<12;i++){
                int x=platform(i),z=stop(i).z;
                if(s*z<=0)continue;
                book(x+side(i),2,z-3,3);
                check(at(x,Y,z).is(SEA_LANTERN),"landing "+i);
                check(at(board(i),Y+1,z+1).is(LAPIS_BLOCK) && at(board(i),Y+1,z+2).is(GOLD_BLOCK),"fare "+i);
                far=max(far,road.steps(x,Y,z));
                road.near(board(i),Y,z+1);
                road.near(board(i),Y,z+2);
                road.near(board(i),0,z);
            }
            for(int j=47;j<=224;j++)for(int k=-3;k<=3;k++)road.steps(X+k,0,s*j);
        }
        int variants=0;
        for(int v=-END;v<=END;v++)for(int u:new int[]{485,487,493,495}){
            var track=at(u,GUIDEWAY,v);
            check(rail(track),"guideway "+u+" "+v+" "+track);
            if(!track.is(POLISHED_DEEPSLATE))variants++;
        }
        for(int v:CARTS)check(truck(at(X+9*cartSide(v),1,v)),"cart "+v);
        System.out.println("SWANS "+variants+" inlaid rails");
        System.out.println("SWANS 12 stairs 12 reading stands both counters 2492 lane tiles, farthest "+far);
    }
    protected void waitAt(int i,int since,int until){
        world.getServer().waitFor(server->{
            long t=level.getGameTime();
            return car(t,i)>=0 && phase(t)>=since && phase(t)<=until;
        },GAP+133);
    }
    @Override protected void record(){
        prepare();
        view("crown",489.371,2.77,-106,490,14,-150);
        view("school",494.59,3.118,-113,512,9,-124);
        view("east",490.865,3.771,-125,519,10,-118);
        view("canvas",517,8,-117,517,10,-105);
        view("dye",519,8,-120,518,10,-135);
        view("steps",489,2.72,-158,483,7,-145);
        view("clock",489,2.611,-141,482,4,-145);
        view("cart",489,2.948,-138,496,2.777,-136);
        view("gilt",490,4.53,-157,489,20,-114);
        waitAt(1,0,24);
        view("face",489.488,16.38,-131,486.379,16.961,-141);
        view("doors",492.236,15.618,-138.991,486,16.38,-144);
        view("windows",490.252,16.299,-144,486.141,16.375,-144.302);
        view("plate",482,16.729,-142,486,17.164,-144);
        view("passage",490,5.936,-123,490,15,-158);
        server(this::tracks);
        view("ropewalk",490,2.855,-76,486,4,-64);
        view("glass",490,5.772,-58,490,9,-12);
        view("garden",490,14.886,-41,490,17,32);
        view("maker",489,3.393,42,484,2,44);
        server(()->{
            check(at(484,1,44).isAir() && at(484,2,44).isAir(),"occupied cart post");
            var cart=new BlockPos(484,170,44);
            check(level.getEntitiesOfClass(OathholdCitizen.class,new AABB(cart).inflate(32),
                c->c.isAlive() && c.workplace().equals(cart)).size()==1,"missing Swan cart maker");
        });
        view("marlin",490,3.262,52,488,11,95);
        view("south",490,2.641,93,490,13,131);
        view("opposite",492,2.973,124,488,11,86);
        view("west",491,6.938,145,476,11,157);
        view("ship",519,9,125,518,9,112);
        view("fleet",516,7,120,518,10,135);
        view("line",491,26,168,490,9,215);
        time(13319);
        view("ember",491,2.881,158,489,10,126);
        view("teller",491,3.72,150,483,5,144);
        view("dusk",492,5.551,100,490,15,138);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
