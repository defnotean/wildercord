package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Rebuild each bank in clipped chunks. Seven walkable files, both
 * paths to each bridge, real workstations and both partners at home. */
public class ReturningGardensTest extends MarketCartsTest {
    private final HashSet<Integer> people=new HashSet<>();
    protected static Gardener keeper(SeedBed f){return Gardener.get(1+f.id()*2);}
    protected OathholdCitizen worker(Gardener f){
        var p=f.post();
        var crowd=level.getEntitiesOfClass(OathholdCitizen.class,
            AABB.ofSize(pos(p.lx(),1,p.lz()),36,8,36),c->c.gardener()==f);
        check(crowd.size()==1,"missing or duplicate "+f.name()+" "+crowd.size());
        return crowd.getFirst();
    }
    protected void bed(GardenStreet g,boolean full){
        out=g.bed(0).outward();
        int u=g.middle(0),lo=u-23*g.sign,hi=full?574*g.sign:u+65*g.sign;
        int a=(int)x(lo,551),b=(int)x(hi,617),c=(int)z(lo,551),d=(int)z(hi,617);
        int x0=min(a,b),x1=max(a,b),z0=min(c,d),z1=max(c,d);
        place(g.key(),x0,z0,x1,z1,canvas->{
            OathholdFortifications.build(canvas);
            OathholdOuterLandmarks.build(canvas);
            OathholdOuterWards.build(canvas);
            OathholdPopulation.build(canvas);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(g.ordinal()%3==0?4224:g.ordinal()%3==1?10619:15151);
        eye("entry",u-19*g.sign,2.681,584.12,u+8*g.sign,6.639,584.31);
        loaded((int)x(u,584),0,(int)z(u,584));
        client.waitFor(mc->Playbill.watching(mc.player)!=null,162);
        if(!full)return;
        server(()->{
            var road=new CityFootpath(level,169,x0,z0,x1,z1).from((int)x(u,584),0,(int)z(u,584));
            for(int n=0;n<g.length();n++){
                var f=g.bed(n);
                for(int j=-22;j<=22;j++)for(int k=-9;k<=9;k++){
                    if(abs(k)<=3 || abs(j)<=2 || abs(j)==22)road.steps(f.x(j,k),0,f.z(j,k));
                }
                check(at(f.x(9,4),1,f.z(9,4)).is(Blocks.GOLD_BLOCK),"gold "+f);
                check(at(f.x(9,4),2,f.z(9,4)).is(Blocks.FLOWER_POT),"pot "+f);
                check(at(f.x(-9,-4),1,f.z(-9,-4)).is(Blocks.WATER_CAULDRON),"tap "+f);
            }
        });
        // A full street is longer than two view distances. Approach
        // the far end as well. Return via the occupied sections so
        // the last stop is next to the pair we're about to talk to.
        for(int end=g.length();end>0;end-=3){
            int from=max(0,end-3);
            int middle=g.middle((end-1+from)/2);
            eye("visit"+from,middle-10.6*g.sign,2.813,584.372,middle+12*g.sign,4.321,584);
            loaded((int)x(middle,584),0,(int)z(middle,584));
            int last=end;
            server(()->{
                for(int j=from;j<last;j++){
                    var role=keeper(g.bed(j));
                    for(var r:new Gardener[]{role,role.other()}){
                        var w=worker(r);
                        check(people.add(r.id()) && w.getName().getString().contains(r.name()),"wrong gardener "+r.name());
                    }
                }
            });
        }
        System.out.println("GARDENS "+g.name+" "+g.length()+" beds "+people.size()+" neighbours");
    }
    private void visit(GardenStreet g){
        bed(g,true);
        int u=g.middle(0);
        eye("tap",u-6.72,2.764,583.266,u-9.619,3.291,579.792);
        eye("table",u+11.766,2.822,584.212,u+8.254,3.517,588.72);
        eye("walk",u+26*g.sign,2.796,583.253,u+52*g.sign,4.51,584.844);
        eye("plants",u+31*g.sign,3.74,584.357,u+37*g.sign,4.337,590.381);
        eye("roof",u+7*g.sign,27.184,591.117,u+34*g.sign,1.642,583.75);
        var f=keeper(g.bed(0));
        if(g.ordinal()%2==0){
            world.getServer().waitFor(s->{
                var w=worker(f);
                long since=level.getGameTime()-w.lastPour();
                return w.lastPour()>=0 && since<=4;
            },f.period()*2+85);
            server(()->{
                var w=worker(f);
                var q=worker(f.other());
                check(w.tending() && q.tending() && q.lastPour()==w.lastPour(),"missed meeting "+f);
                check(w.distanceTo(q)<2.25,"water out of reach");
            });
            eye("meeting",u+4.79,2.281,584.23,u,2.122,584.12);
        }
        meet(f.name(),"seed"+g.key(),c->c.gardener()==f);
        pick(0);
        picture("packet"+g.key());
        pick(g.ordinal()%2);
        leave();
        server(()->{
            check(SeedBook.state(SeedBook.page(user()),g)==1+g.ordinal()%2,"seed choice "+g);
            var b=f.bed();
            touch(b.x(-9,-4),1,b.z(-9,-4),b.outward());
            check(SeedBook.water(SeedBook.page(user()),g),"well "+g);
            touch(b.x(9,4),1,b.z(9,4),b.outward().getOpposite());
            int now=SeedBook.state(SeedBook.page(user()),g);
            check(SeedBook.roots(now) && !SeedBook.bloom(now),"sprout "+now);
        });
        client.waitTicks(24);
        eye("sprout",u+10.603,3.176,585.31,u+9,2.873,588);
        client.waitFor(mc->SeedBook.roots(SeedBook.state(SeedBook.page(mc.player),g)),100);
    }
    @Override protected void record(){
        for(var g:GardenStreet.ALL)visit(g);
        check(people.size()==144,"roster");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null &&
                SeedBook.roots(SeedBook.state(SeedBook.page(mc.player),GardenStreet.MINT)),266);
            client.waitTicks(63);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                for(var g:GardenStreet.ALL){
                    int v=SeedBook.state(SeedBook.page(user()),g);
                    check(SeedBook.roots(v) && SeedBook.wet(v)==(g.ordinal()%2==1),"lost seed "+g);
                }
                var f=keeper(GardenStreet.MINT.bed(0));
                check(worker(f).gardener()==f && worker(f.other()).gardener()==f.other(),"lost partners");
                System.out.println("GARDENS all eight streets retained seedlings and both partners reloaded");
            });
        }
    }
}
