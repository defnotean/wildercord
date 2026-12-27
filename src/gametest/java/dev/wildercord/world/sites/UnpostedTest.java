package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.CourierVoice.*;
import static dev.wildercord.world.sites.oathhold.PostFolk.*;
import static java.lang.Math.*;

/** Ask on each postal street and make eight different deliveries.
 * Move the camera between tables. The unbroken walk on the eastern
 * reaches belongs to ApronOnFootTest. */
public class UnpostedTest extends ANewDay {
    private int proofs;
    private UUID writer;
    @Override protected int distance(){return 11;}
    protected void desk(String photo,PostRoad a,double x,double y,double z,double dx,double dy,double dz){
        int k=a.turn();
        int ax=RiverHand.x(k,1,0),az=RiverHand.x(k,0,1);
        int bx=RiverHand.z(k,1,0),bz=RiverHand.z(k,0,1);
        view(photo,a.x0()+ax*x+az*z,y,a.z0()+bx*x+bz*z,
            a.x0()+ax*dx+az*dz,dy,a.z0()+bx*dx+bz*dz);
    }
    protected PostFolk office(int k){
        int index=1+(k*4)%5;
        var a=PostRoad.ALL.stream().filter(r->r.road()==k && r.station()==index).findFirst().orElseThrow();
        var f=get(2*a.id()+1);
        int move=3+a.wind()%3;
        var b=PostRoad.ALL.get(a.id()+move);
        place("dispatch"+k,min(a.x0(),b.x0())-33,min(a.z0(),b.z0())-33,
              max(a.x0(),b.x0())+33,max(a.z0(),b.z0())+33,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(new int[]{2600,5873,8155,10136,13777,18382,23460,11742}[k]);
        desk("walk",a,-.881,2.629,14*a.sign(),0,4.915,-7*a.sign());
        loaded(a.x0(),0,a.z0());
        client.waitFor(mc->Playbill.watching(mc.player)!=null,276);
        server(()->{
            for(int j=a.id();j<=a.id()+move;j++){
                var stop=PostRoad.ALL.get(j);
                for(int x=-2;x<=2;x++)for(int z=-11;z<=11;z++){
                    var q=stop.local(x,170,z);
                    for(int y=0;y<3;y++)check(level.getBlockState(q.above(y)).isAir(),"cart "+q+" "+y);
                }
                check(level.getBlockState(stop.local(2,169,0)).is(Blocks.GOLD_BLOCK),"press "+j);
            }
        });
        desk("paint",a,.436,4.227,-16*a.sign(),0,6.849,2*a.sign());
        return f;
    }
    private OathholdCitizen find(PostFolk f){
        var q=f.post();
        var box=AABB.ofSize(pos(q.lx(),1,q.lz()),26,8,26);
        var results=level.getEntitiesOfClass(OathholdCitizen.class,box,a->a.courierPost()==f);
        check(results.size()==1,"postal worker "+f.name()+" "+results.size());
        return results.getFirst();
    }
    private void letter(int k){
        var a=office(k);
        var u=a.road();
        if(k==0 || k==6){
            world.getServer().waitFor(s->{
                var x=find(a);var z=find(a.partner());
                return x.lighting() && z.lighting() && x.distanceToSqr(z)<16 &&
                    a.sorting(level.getGameTime())>.972;
            },678);
            desk("exchange",u,0,2.368,5.179,0,2.392,0);
        }
        meet(a.name(),"sender"+k,p->p.courierPost()==a);
        pick(0);picture("ask"+k);
        pick(0);
        leave();
        int data=world.getServer().computeOnServer(s->ink(user()));
        check(from(data)==a,"in the bag "+k+" "+data);
        var next=to(data);
        check(next!=null && next.road().road()==k,"address "+k);
        if(k==0){
            var wrong=a.partner();
            meet(wrong.name(),"partner",p->p.courierPost()==wrong);
            pick(0);leave();
            server(()->check(ink(user())==data,"wrong person"));
        }
        var b=next.road();
        desk("guide",b,0,2.673,10.368*b.sign(),next.side()*1.7,3.021,0);
        server(()->writer=find(next).getUUID());
        meet(next.name(),"reader"+k,p->p.courierPost()==next);
        pick(0);picture("decision"+k);
        pick(k%2);
        picture("reply"+k);
        leave();
        server(()->{
            int n=ink(user());
            check(count(n)==k+1 && done(n,k) && alternate(n,k)==(k%2==1),"delivery "+n);
            check(to(n)==null && from(n)==null,"wrong bag");
            proofs=n;
            System.out.println("LETTER "+u.name()+" "+a.name()+" to "+next.name()+" "+n);
        });
        if(k==7){
            meet(next.name(),"home",p->p.courierPost()==next);
            pick(0);
            leave();
        }
    }

    @Override protected void record(){
        int xp=world.getServer().computeOnServer(s->user().totalExperience);
        for(int k=0;k<8;k++)letter(k);
        server(()->check(user().totalExperience==xp+440,"eight payments"));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null && ink(mc.player)==proofs,261);
            client.waitTicks(54);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(count(ink(p))==8 && ink(p)==proofs,"lost letters");
                check(p.level().getEntity(writer) instanceof OathholdCitizen q && q.courierPost()!=null,"lost clerk");
            });
        }
    }
}
