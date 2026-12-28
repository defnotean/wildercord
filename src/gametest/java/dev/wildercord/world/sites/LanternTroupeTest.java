package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Both banks of the Silk River. Listen, take a story across the
 * street and come back after a relog to the same cast and notes. */
public final class LanternTroupeTest extends CrewWalkTest {
    private final HashMap<Integer,UUID> cast=new HashMap<>();
    @Override protected int fieldOfView(){return 65;}
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean first){return first?68:16;}
    private void rollCall(){
        for(var f:WillowFolk.ALL){
            var p=f.post();
            var home=new BlockPos(p.lx(),169+p.ly(),p.lz());
            var actors=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(home).inflate(8,3,8),a->a.underCarp()==f);
            check(actors.size()==1,f.name()+" count "+actors.size());
            var member=actors.getFirst();
            check(cast.computeIfAbsent(f.id(),x->member.getUUID()).equals(member.getUUID()),f.name()+" replaced");
            check(member.getName().getString().contains(f.name()) && home.equals(member.workplace()),"desk "+f.name());
            for(int t=0;t<240;t++){
                var q=f.step(t);
                double x=p.lx()+.5+q.dx(),z=p.lz()+.5+q.dz();
                var box=new AABB(x-.303,170.02,z-.303,x+.303,171.97,z+.303);
                check(level.noCollision(box) && !level.noCollision(box.move(0,-.189,0)),
                    f.name()+" path "+t+" at "+x+" "+z);
            }
        }
        check(cast.size()==8,"company");
        System.out.println("SILK "+cast.size()+" names, 1920 positions");
    }
    private void ask(int id,String label,int option,int note){
        var f=WillowFolk.get(id);
        meet(f.name(),label,a->a.underCarp()==f);
        pick(option);
        picture(label+"_answer");leave();
        server(()->check(FolkTalk.book(user()).find("willow/"+id)==note,"what I heard from "+f.name()));
    }
    @Override protected void record(){
        street("willowfolk",-130,-107,18,37,true);
        time(3383);
        view("entrance",-71.539,2.617,-35.653,-64.136,4.561,-36.789);
        loaded(-66,8,-37);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,265);
        server(this::rollCall);
        view("wings",-69.412,2.667,-36.061,-62.818,3.087,-36.638);
        view("crank",-60.859,2.361,-35.296,-62.711,2.061,-37.312);
        view("fans",-63.91,2.825,-36.982,-63.5,2.759,-33.762);
        view("sphere",-54.262,2.827,-36.949,-55.509,2.987,-33.884);
        view("duet",-58.273,2.329,-36.191,-52.858,2.248,-36.021);
        view("drums",-45.594,2.626,-36.935,-42.31,2.076,-34.603);
        view("flowers",-43.727,2.997,-36.941,-43.521,2.839,-33.834);
        view("presents",-36.475,2.77,-36.991,-35.553,2.951,-33.739);
        view("home",-37.059,2.539,-36.109,-31.711,2.391,-36.24);
        view("paper",-30.64,2.587,-35.368,-32.58,2.587,-37.295);
        ask(2,"father",1,2);
        ask(1,"hat",2,4);
        ask(1,"knees",1,6);
        ask(2,"dance",2,6);
        ask(4,"song",1,2);
        ask(3,"moon",2,4);
        ask(6,"rain",1,2);
        ask(5,"waves",2,4);
        ask(7,"eye",0,1);
        ask(8,"supper",2,4);
        time(14200);
        view("east",-26.184,2.652,-35.342,-32.699,4.333,-36.694);
        view("west",-71.091,2.673,-35.501,-64.3,4.524,-36.738);
        view("nose",-68.475,4.531,-34.918,-65.06,5.423,-36.373);
        view("market",-59.362,2.714,-36.287,-52.057,4.13,-36.222);
        view("last",-46.607,2.647,-35.484,-39.626,4.702,-36.674);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && Playbill.watching(mc.player)!=null,416);
            var host=again.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->level.getEntity(cast.get(1))!=null && level.getEntity(cast.get(8))!=null,426);
            host.runOnServer(s->{
                rollCall();
                var b=FolkTalk.book(user());
                int[] states={6,6,4,2,4,2,1,4};
                for(int i=1;i<=8;i++)check(b.find("willow/"+i)==states[i-1],"lost line "+i);
                System.out.println("SILK eight saved conversations, five stories returned");
            });
        }
    }
}
