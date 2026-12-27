package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import java.util.HashSet;
import static java.lang.Math.*;

/** One exposure per simulation tick. Follow three distinct pairs
 * from the salutes to the return to guard without replacing a pass. */
public final class ThreeCirclesTest extends RedAndBlueTest {
    private final HashSet<SandFighter> seen=new HashSet<>();
    private int skip=-1;
    @Override protected int fieldOfView(){return 52;}
    private SandCard ready(){
        var q=first(-6,-2,skip);
        return q==null || seen.contains(q.red())?null:q;
    }
    private void exhibition(int i){
        var host=world.getServer();
        host.waitFor(s->ready()!=null,907);
        var card=host.computeOnServer(s->first(-6,3,skip));
        check(card!=null && seen.add(card.red()),"draw changed");
        skip=card.lane();
        int side=card.lane()==2?-1:1;
        int row=SandCard.row(card.lane());
        long remaining=host.computeOnServer(s->card.start()+card.pass().duration()-level.getGameTime());
        int frames=(int)remaining-3;
        System.out.println("SAND REEL "+i+" "+card.red()+" "+card.blue()+" lane "+card.lane()+" form "+
            card.pass().style()+" leader "+card.pass().leader()+" winner "+card.pass().winner()+" frames "+frames);
        roll("circles"+i,frames,(j,t)->{
            double q=j/(frames-1.),u=q*q*(3-2*q);
            if(j+2<frames)same(card);
            double a=sin(PI*u);
            double dx=switch(i){
                case 1->-1.313+2.269*u;
                case 2->1.92-3.396*u;
                default->.893-2.034*u;
            };
            double h=switch(i){
                case 1->2.10+.591*u;
                case 2->4.88-2.761*u;
                default->2.597-.41*a;
            };
            double range=switch(i){
                case 2->5.161-.374*a;
                case 3->5.815-.537*a;
                default->5.117-.521*a;
            };
            angle(t,-611.5+dx*side,h,row+range*side,-611.5,2.432+.033*a,row);
        });
    }
    @Override protected void record(){
        arena();
        world.getServer().waitFor(s->first(2,85,-1)!=null,649);
        roll("circles0",86,(j,t)->{
            double u=j/85.;
            angle(t,-582.742-12.661*u,17.62-10.807*u,16.144-14.67*u,-614,6.579-2.929*u,-1.32);
        });
        exhibition(1);
        time(9530);
        exhibition(2);
        time(12730);
        server(this::checkLight);
        exhibition(3);
        roll("circles4",82,(j,t)->{
            double u=j/81.;
            angle(t,-613.27-3.385*u,8.771+19.882*u,17.601+2.789*u,-611,2.661,-2.447);
        });
        check(seen.size()==3,"same draw");
    }
    @Override protected void afterClose(TestWorldSave save){}
}
