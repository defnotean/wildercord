package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Start at the inside approaches, continue beyond the bridges and
 * ask all ten companies to perform. Exercise real conversation options
 * and follow the matching page of the Register back into the world. */
public class SingerWalkTest extends MarketCartsTest {
    protected StreetChorus part(int i,int j){return StreetChorus.get(i*4+j+1);}
    protected OathholdCitizen player(StreetChorus f){
        var p=f.post();
        var a=level.getEntitiesOfClass(OathholdCitizen.class,
            AABB.ofSize(pos(p.lx(),1,p.lz()),41,8,41),c->c.chorus()==f);
        check(a.size()==1,"missing or duplicate "+f.name()+" "+a.size());
        return a.getFirst();
    }
    protected void build(int i){
        var f=part(i,0);
        int v=f.centre();
        out=Direction.fromYRot(f.facing());
        int low=v==704?689:v-19,high=v==704?719:v+19;
        int a=(int)x(-42,low),b=(int)x(42,high),c=(int)z(-42,low),d=(int)z(42,high);
        int x0=min(a,b),x1=max(a,b),z0=min(c,d),z1=max(c,d);
        place("company"+i,x0,z0,x1,z1,canvas->{
            OathholdFortifications.build(canvas);
            OathholdOuterLandmarks.build(canvas);
            OathholdOuterWards.build(canvas);
            OathholdPopulation.build(canvas);
        });
        time((i%3==0)?4511:(i%3==1)?12480:14485);
        eye("street",-.42,2.716,high-.26,.27,5.841,v-6);
        loaded((int)x(0,v),0,(int)z(0,v));
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            var path=new CityFootpath(level,169,x0,z0,x1,z1).from((int)x(0,v),0,(int)z(0,v));
            for(int at=low+1;at<high;at++)for(int u=-5;u<=5;u++)
                path.steps((int)x(u,at),0,(int)z(u,at));
            if(v!=704)for(int u:new int[]{-10,10})for(int k:new int[]{-10,10})
                check(at(f.x(u,k),10,f.z(u,k)).is(Blocks.SEA_LANTERN),"anchor "+i+" "+u+" "+k);
            for(int j=0;j<4;j++){
                var role=part(i,j);
                var who=player(role);
                check(who.getName().getString().contains(role.name()),role.name());
                check(who.chorusTime()==-1,"early start "+role);
                path.steps(role.post().lx(),0,role.post().lz());
            }
        });
    }
    protected void answer(int i){
        var f=part(i,i%4);
        meet(f.name(),"meet"+i,c->c.chorus()==f);
        pick(1);
        picture("page"+i);
        pick(0);
        pick(0);
        pick(0);
        picture("verse"+i);
        server(()->{
            int index=f.story().ordinal();
            check(LampBook.focus(LanternRegister.letters(user()))==index,"routed "+i);
            var guide=LanternRegister.guide(user());
            check(guide!=null && guide.story()==index,"guide "+f.banner());
            check(player(f).chorusTime()==-1,"must wait for close "+f.name());
        });
        leave();
        client.waitTicks(2);
        server(()->{
            long start=player(f).chorusTime();
            check(start>=0 && level.getGameTime()-start<30,"late "+f.banner());
            for(int j=0;j<4;j++)check(player(part(i,j)).chorusTime()==start,"shared time "+i+" "+j);
        });
    }
    protected void visit(int i){
        build(i);
        int v=part(i,0).centre();
        var here=new HashMap<Integer,Vec3>();
        server(()->{for(int j=0;j<4;j++)here.put(j,player(part(i,j)).position());});
        for(int n=0;n<4;n++){
            client.waitTicks(16);
            server(()->{
                for(int j=0;j<4;j++)if(player(part(i,j)).position().distanceToSqr(here.getOrDefault(j,
                    player(part(i,j)).position()))>.04)here.remove(j);
            });
        }
        check(here.isEmpty(),"stuck "+i+" "+here.keySet());
        answer(i);
        eye("rise",.81,3.259,v+13.89,0,3.129,v);
        client.waitTicks(55);
        server(()->{
            double t=level.getGameTime();
            for(int j=0;j<4;j++){
                var role=part(i,j);
                var who=player(role);
                var move=role.show(t-who.chorusTime());
                double error=who.distanceToSqr(pos(role.post().lx()+move.x(),1,role.post().lz()+move.z()));
                check(who.singing() && error<.48,"off step "+role.name()+" "+error+" "+who.position());
            }
        });
        eye("four",11.472,4.069,v+1.53,-.263,3.083,v);
        eye("standard",-.303,3.147,v+1.36,2.807,3.083,v-4.34);
        eye("silk",-1.438,2.947,v-2.331,2.671,2.783,v+4.619);
        eye("drum",1.109,2.764,v+1.044,-2.73,2.451,v-4.021);
        eye("lamps",.041,2.51,v-1.66,-2.912,2.636,v+4.211);
        System.out.println("CHORUS "+i+" "+part(i,0).banner()+" all four on foot, swallow, entrance, pavilion");
    }
    @Override protected void record(){
        for(int i=0;i<10;i++)visit(i);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && LampBook.focus(
                LanternRegister.letters(mc.player))==part(9,0).story().ordinal(),260);
            client.waitTicks(61);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                for(int i=0;i<4;i++){
                    var f=part(9,i);
                    var who=player(f);
                    check(who.singing() && who.getName().getString().contains(f.name()),"lost part "+i);
                    check(who.chorusTime()==-1,"show restarted without a visitor "+i);
                }
                System.out.println("CHORUS retained all parts and the last invitation across reload");
            });
        }
    }
}
