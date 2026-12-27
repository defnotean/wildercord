package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.TreeSet;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.BarrowFolk.*;
import static java.lang.Math.*;

/** Confirm that people walk to both ends and a real pair can meet.
 * An unloaded partner, a bell from an earlier visit or a person one
 * block away on another street cannot stand in for this neighbour. */
public class CartCallsTest extends MarketCartsTest {
    protected int ward(){return 0;}
    protected int wards(){return 2;}
    private void watch(int first,int last){
        int middle=(cart(first).centre()+cart(last).centre())/2;
        eye("long",0,3.04,middle,0,5.11,middle-67);
        var min=new HashMap<Integer,Double>();
        var max=new HashMap<Integer,Double>();
        var log=new HashMap<Integer,String>();
        var met=new TreeSet<Integer>();
        var far=new TreeSet<Integer>();
        long start=world.getServer().computeOnServer(s->level.getGameTime());
        var bounds=AABB.ofSize(pos(x(0,middle),1,z(0,middle)),267,10,267);
        int target=(last-first+1)*2;
        for(int i=0;i<104;i++){
            client.waitTicks(12);
            server(()->{
                long now=level.getGameTime();
                var actors=new HashMap<Integer,OathholdCitizen>();
                for(var a:level.getEntitiesOfClass(OathholdCitizen.class,bounds,c->c.barrow()!=null)){
                    var f=a.barrow();
                    actors.put(f.id(),a);
                    double south=(a.getZ()-.5)*out.getStepZ()+(a.getX()-.5)*out.getStepX();
                    double east=(a.getX()-.5)*out.getStepZ()-(a.getZ()-.5)*out.getStepX();
                    var mark=f.step(now);
                    min.merge(f.id(),south,Math::min);
                    max.merge(f.id(),south,Math::max);
                    if(max.get(f.id())-min.get(f.id())>(f.seller()?30:9.6))far.add(f.id());
                    check(a.getY()>169.83 && abs(east)<5.58,"off the road "+f.name()+" at "+a.position());
                    if(mark.local()<48 || !a.onRound())log.put(f.id(),f.name()+" at "+a.position()+" working "+a.onRound()+
                        " call "+a.lastCall()+" span "+(max.get(f.id())-min.get(f.id()))+" goal "+mark);
                }
                for(int n=first;n<=last;n++){
                    var r=cart(n);
                    var vendor=actors.get(r.id());
                    if(vendor==null || vendor.lastCall()<start || now-vendor.lastCall()>25)continue;
                    long when=vendor.lastCall();
                    int slot=r.step(when).guest();
                    var guest=actors.get(r.person(slot).id());
                    if(guest==null || guest.lastCall()!=when)continue;
                    check(guest.distanceTo(vendor)<2.6,"too far "+r.name()+" "+guest.distanceTo(vendor));
                    met.add(guest.barrow().id());
                }
            });
            if(met.size()==target && far.size()==target*3/2)break;
        }
        System.out.println("CALLS "+first+" to "+last+" pairs "+met+" walked "+far);
        for(int j=first*3+1;j<=(last+1)*3;j++){
            if(!far.contains(j) || !BarrowFolk.get(j).seller() && !met.contains(j))System.out.println("CALLS missed "+j+" "+log.get(j));
        }
        check(met.size()==target && far.size()==target*3/2,"calls "+met.size()+" of "+target+" walked "+far.size());
    }

    private void poses(int n){
        var f=cart(n);
        var worker=f.post();
        eye("near"+n,0,2.813,f.centre()-14,worker.lx()*out.getStepZ()-worker.lz()*out.getStepX(),3.482,f.centre());
        server(()->{
            var keeper=find(f);
            double theta=toRadians(keeper.getYRot());
            double a=keeper.getX()-.5-1.31*sin(theta),b=keeper.getZ()-.5+1.31*cos(theta);
            double side=(1.0-2*(n%2))*4.691;
            angle(level.getGameTime(),a+cos(theta)*side-sin(theta)*2.961,3.292,
                b+sin(theta)*side+cos(theta)*2.961,a,2.51,b);
        });
        client.waitTicks(4);
        picture("barrow"+f.cargo());
    }

    @Override protected void record(){
        server(()->level.getServer().getPlayerList().setSimulationDistance(11));
        for(int i=ward();i<ward()+wards();i++){
            district(roads[i],279,i==3?476:531);
            watch(9*i,9*i+(i==3?3:4));
            for(int k=0;k<4;k++)poses(i*9+k);
            if(i==3)continue;
            district(roads[i],715,914);
            watch(9*i+5,9*i+8);
        }
    }
    @Override protected void afterClose(TestWorldSave save){}
}
