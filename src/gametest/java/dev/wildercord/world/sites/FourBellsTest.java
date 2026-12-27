package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.RiverHand.*;
import static java.lang.Math.*;

/** All four bell towers clipped from the regular terrain, precinct
 * builders and population. Cross the same rails in each orientation. */
public class FourBellsTest extends ANewDay {
    protected int bend;
    private java.util.UUID tender;
    @Override protected int distance(){return 10;}
    protected final BlockPos home=new BlockPos(0,169,0);
    protected BlockPos here(int a,int y,int b){return RiverHand.offset(home,bend,a,y,b);}
    protected void stand(String tag,double u,double y,double v,double tx,double ty,double tz){
        var base=here(0,0,0);
        int x0=x(bend,1,0),x1=x(bend,0,1);
        int z0=z(bend,1,0),z1=z(bend,0,1);
        view(tag,base.getX()+x0*u+x1*v,y,base.getZ()+z0*u+z1*v,
            base.getX()+x0*tx+x1*tz,ty,base.getZ()+z0*tx+z1*tz);
    }
    protected void street(int k){
        bend=k;
        int u=here(24,0,24).getX(),v=here(24,0,24).getZ();
        place("turn"+k,u-78,v-78,u+78,v+78,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(k==0?5086:k==1?10185:k==2?15352:21320);
        stand("spire",42.12,2.68,42.46,0,28.7,0);
        var at=here(39,1,39);
        loaded(at.getX(),1,at.getZ());
        client.waitFor(mc->Playbill.watching(mc.player)!=null,155);
        server(()->{
            check(level.getBlockState(at).is(Blocks.SEA_LANTERN),"lamp lost "+at);
            for(int j=-16;j<=30;j++){
                check(level.getBlockState(here(j,-1,30)).is(Blocks.WATER),"towpath water "+j);
                check(level.getBlockState(here(30,-1,j)).is(Blocks.WATER),"far water "+j);
            }
        });
    }
    private OathholdCitizen find(RiverHand f){
        var p=f.post();
        var group=level.getEntitiesOfClass(OathholdCitizen.class,
            AABB.ofSize(pos(p.lx(),1,p.lz()),23,9,23),c->c.boatwatch()==f);
        check(group.size()==1,"missing "+f.name()+" "+group.size());
        var actor=group.getFirst();
        check(actor.getName().getString().contains(f.name()),"identity "+f);
        return actor;
    }
    @Override protected void record(){
        var seen=new HashSet<String>();
        for(int k=0;k<4;k++){
            street(k);
            var start=new HashMap<RiverHand,Vec3>();
            server(()->{
                for(var f:ALL)if(f.bend()==bend){
                    check(seen.add(f.name()),"repeated "+f.name());
                    start.put(f,find(f).position());
                }
            });
            stand("emblem",42,2.653,17,41.73,5.206,51);
            stand("grocery",61.83,2.783,38.986,28,3.663,42);
            stand("silk",18.57,2.81,23.158,-1,4.148,15);
            stand("post",18.486,2.561,-20.482,18.425,3.143,11.441);
            stand("line",-16.281,2.62,41.771,17.443,3.771,42);
            stand("fold",14.16,2.69,42.664,12,5.273,49.128);
            stand("arch",-.778,2.728,65.714,26.4,6.283,65.19);
            stand("night",42.556,2.62,65.404,4,4.06,65.517);
            stand("lookout",39.44,2.677,22.99,3.2,5.81,9.377);
            stand("bank",42.26,2.727,39.99,23,2.949,29);
            server(()->{
                long moved=start.entrySet().stream().filter(e->find(e.getKey()).position().distanceTo(e.getValue())>.55).count();
                check(moved>=20,"stalled "+moved);
                System.out.println("BELL "+BELLS[bend]+" recognised "+start.size()+" moving "+moved);
            });
            var who=get(k*32+11);
            stand("net",-10.981,2.682,41.617,-15,2.41,43.95);
            meet(who.name(),"salute"+k,a->a.boatwatch()==who);
            pick(0);pick(0);picture("sail"+k);
            Vec3[] still={null};
            server(()->{
                still[0]=find(who).position();
                tender=find(who).getUUID();
            });
            client.waitTicks(32);
            server(()->check(find(who).position().distanceTo(still[0])<.275,"walking away from talk "+who));
            leave();
            world.getServer().waitFor(s->find(who).position().distanceTo(still[0])>.61,245);
            stand("water",41.242,2.81,32.544,23.742,3.671,26.119);
        }
        check(seen.size()==128,"roll "+seen.size());
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,276);
            client.waitTicks(73);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                var f=get(107);
                var dock=Vec3.atBottomCenterOf(home.offset(f.post().lx(),1,f.post().lz()));
                var q=p.level().getEntitiesOfClass(OathholdCitizen.class,AABB.ofSize(dock,23,9,23),
                    a->a.boatwatch()==f && a.getName().getString().contains(f.name()));
                check(q.size()==1 && q.getFirst().getUUID().equals(tender),"lost line tender");
            });
        }
    }
}
