package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

public class MasqueWalkTest extends RainGateTest {
    private final java.util.Map<Integer,Vec3> places=new java.util.HashMap<>();
    @Override protected int fieldOfView(){return 67;}
    private void count(int s,boolean first){
        var box=new AABB(pos(s*42-28,0,s==0?-677:621),pos(s*42+28,7,s==0?-669:636));
        var troupe=level.getEntitiesOfClass(OathholdCitizen.class,box,n->n.mask()!=null && n.mask().side()==s);
        check(troupe.size()==12,"performers "+s+" "+troupe.size());
        int moved=0;
        double worst=0;
        var observed=new java.util.HashSet<Integer>();
        for(var n:troupe){
            var m=n.mask();
            check(observed.add(m.id()),"repeated "+m.title());
            check(n.getName().getString().contains(m.title()),"identity "+m.title());
            if(first)places.put(m.id(),n.position());
            var a=m.step(level.getGameTime());
            double gap=n.distanceToSqr(Vec3.atBottomCenterOf(n.workplace()).add(a.x(),0,a.z()));
            worst=max(worst,sqrt(gap));
            if(n.position().distanceTo(places.get(m.id()))>(s==0?.08:.91))moved++;
        }
        if(first)return;
        System.out.println("MASQUE "+s+" moved "+moved+" performers, worst distance "+worst);
        check(moved>=(s==0?5:7) && worst<3.23,"rehearsal "+s+" "+moved+" "+worst);
    }
    protected void square(int s){
        if(s==0){
            view("approach",1.51,4.271,-695,0,8.331,-670);
            loaded(0,4,-670);
        }else{
            view("market"+s,s*67.138,2.788,631.553,s*50,6.37,628);
            loaded(44*s,0,628+4*s);
        }
        client.waitFor(mc->Playbill.watching(mc.player)!=null,159);
    }
    protected void steps(){
        row(-1);
        square(0);
        server(()->count(0,true));
        client.waitTicks(63);
        server(()->{
            count(0,false);
            var route=new CityFootpath(level,169,-40,-697,40,-666).from(0,0,-688);
            for(var m:Mummer.ALL)if(m.choir())route.steps(m.home().lx(),0,m.home().lz());
            for(int i=-1;i<=1;i++){
                route.steps(i*3,0,-672);
                check(at(i*3,1,-671).is(i==0?GOLD_BLOCK:i<0?REDSTONE_BLOCK:LAPIS_BLOCK),"organ stop");
            }
            for(int s:new int[]{1,-1})route.near(s*22,0,-674);
        });
        view("whole",0,7.281,-696,0,9.37,-670);
        view("bench",30,2.98,-677,9,4.634,-673);
        view("near",17,2.677,-681,4.53,4.087,-671);
        view("swan",-15,9.319,-679,-8,9.467,-671);
        view("dial",2.54,10.799,-683,0,11.264,-670);
        view("singers",2,2.657,-680,-1,2.34,-673);
        view("player",0,2.62,-685,0,7.345,-670);
        time(13810);
        view("night",0,4.703,-693,0,8.246,-670);
        view("moon",-14.72,3.134,-683,.8,6.36,-673);
        view("score",-4.117,3.147,-678,1,2.446,-673);
    }
    protected void companies(){
        row(1);
        for(int s:new int[]{-1,1}){
            time(s<0?2610:11620);
            String name=s<0?"red":"blue";
            square(s);
            server(()->count(s,true));
            client.waitTicks(48);
            server(()->{
                count(s,false);
                var route=new CityFootpath(level,169,-73,610,73,650).from(0,0,647);
                for(var m:Mummer.ALL)if(m.side()==s)route.steps(m.home().lx(),0,m.home().lz());
                for(int i=0;i<5;i++){
                    int x=s*SilkRoad.u(i),z=628+SilkRoad.v(s,i);
                    check(at(x,0,z).is(SEA_LANTERN),"inlay");
                    route.steps(x,0,z);
                }
            });
            view(name+"_ahead",s*72,2.692,631,s*53,5.424,628);
            view(name+"_row",s*67.545,5.848,634.912,s*44,5.115,628);
            view(name+"_onfoot",s*67.824,2.66,633.412,s*56,4.473,628);
            view(name+"_hands",s*57,2.1,633,s*59,2.281,628);
            view(name+"_side",s*48,7.765,634.674,s*54,5.767,628);
            view(name+"_head",s*66.226,6.429,634.946,s*60,6.549,628);
            view(name+"_front",s*68.311,5.766,625,s*60,6.116,628);
            view(name+"_after",s*42,2.637,624,s*61,5.079,628);
            view(name+"_back",s*38.436,4.54,622.12,s*53,4.011,628);
            view(name+"_tail",s*16,2.637,624,s*31,5.79,628);
            view(name+"_full",s*46.371,24.456,649,s*46,3.399,628);
        }
    }
    @Override protected void record(){
        steps();
        companies();
    }
}
