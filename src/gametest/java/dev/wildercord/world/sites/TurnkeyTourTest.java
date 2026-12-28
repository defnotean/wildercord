package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.WEST;

/** Two guest rooms, two views of the brass fish, a walk around the
 * paper town and the guest book that brings a traveller back again. */
public final class TurnkeyTourTest extends CrewWalkTest {
    private static final BlockPos HOME=new BlockPos(0,169,0);
    private final HashMap<Integer,UUID> met=new HashMap<>();
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?72:21;}
    private void measure(int address){
        for(var f:Visitors.ALL)if(f.address()==address){
            var b=f.post();
            var mark=HOME.offset(b.lx(),b.ly(),b.lz());
            var group=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mark).inflate(10,4,10),a->a.atExhibit()==f);
            check(group.size()==1,f.name()+" count "+group.size());
            var c=group.getFirst();
            check(c.getName().getString().contains(f.name()) && mark.equals(c.workplace()),f.name());
            check(c.getUUID().equals(met.computeIfAbsent(f.id(),k->c.getUUID())),f.name()+" replaced");
            for(int i=0;i<400;i+=2){
                var a=f.step(i);
                double x=mark.getX()+.5+a.dx(),y=mark.getY(),z=mark.getZ()+.5+a.dz();
                var box=new AABB(x-.31,y+.003,z-.31,x+.31,y+1.87,z+.31);
                check(level.noCollision(box) && !level.noCollision(box.move(0,-.144,0)),
                    f.name()+" at "+i+" "+box);
            }
        }
        if(address==Visitors.LODGE){
            for(int i:new int[]{269,272})for(int x=-275;x<=-274;x++){
                var bed=level.getBlockState(HOME.offset(x,7,i));
                check(bed.getBlock() instanceof BedBlock && bed.getValue(BedBlock.FACING)==WEST,
                    "bed missing at "+x+" "+i);
            }
            for(int x=-281;x<=-264;x++){
                var through=new AABB(x+.11,170.012,269.06,x+.894,172.214,269.94);
                check(level.noCollision(through) && !level.noCollision(through.move(0,-.14,0)),
                    "lobby passage "+x);
            }
        }
        System.out.println("TURNKEY "+met.size()+" people so far");
    }
    private void checkIn(int x,int y,int z,int address){
        loaded(x,y,z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,274);
        server(()->measure(address));
    }
    private void talk(int id,String tag,int choice){
        var f=Visitors.get(id);
        meet(f.name(),tag,a->a.atExhibit()==f);
        pick(choice);picture(tag+"_reply");leave();
        server(()->check(FolkTalk.book(user()).find("turnkey/"+id)==choice+1,tag));
    }
    @Override protected void record(){
        street("turnkey",-350,211,-208,341,true);
        time(3182);
        view("key",-288.113,3.232,271.417,-277.231,5.733,269.921);
        checkIn(-280,6,270,Visitors.LODGE);
        view("carriage",-285.644,2.672,278.936,-277.333,4.623,269.033);
        view("luggage",-284.332,2.264,264.099,-279.458,2.743,271.149);
        view("valance",-283.665,2.627,270.676,-275.141,3.49,269.667);
        view("welcome",-280.473,2.738,271.238,-277.05,2.243,272.214);
        view("interior",-271.623,2.604,269.418,-279.713,2.638,270.038);
        view("red",-270.526,8.834,271.085,-275.469,8.634,271.052);
        talk(1,"novey",0);talk(2,"fold",1);talk(3,"alba",1);
        time(13843);
        view("brass",-287.633,2.647,266.433,-277.714,5.391,269.429);

        street("dolphin",279,-100,411,33,true);
        time(3289);
        view("port",355.947,4.122,-37.344,346.02,6.617,-28.928);
        checkIn(344,3,-29,Visitors.BOAT);
        view("bow",347.534,3.753,-39.553,345.719,5.789,-31.344);
        view("figurehead",343.387,3.613,-36.653,346.081,4.421,-33.119);
        view("wave",350.994,3.168,-32.557,347,3.62,-28.199);
        view("water",337.381,3.627,-32.789,346.45,5.914,-28.944);
        view("gold",343.778,6.317,-36.864,346.514,8.422,-29.101);
        talk(4,"wake",1);talk(5,"flax",0);
        time(14424);
        view("aft",342.997,4.127,-19.673,345.868,6.217,-29.774);

        street("paper",-97,-512,36,-384,true);
        time(2716);
        view("tower",-25.419,4.267,-445.869,-34.761,6.43,-450.491);
        checkIn(-34,5,-453,Visitors.BOOK);
        world.getServer().waitFor(s->floorMod(level.getGameTime(),389L)<219,218);
        view("gate",-27.628,5.442,-450.266,-34.517,7.853,-450.729);
        view("ink",-30.122,3.645,-444.47,-31.317,4.917,-451.345);
        view("paths",-38.632,3.672,-445.358,-33.051,5.71,-448.063);
        talk(6,"jules",0);talk(7,"kitty",2);
        time(14238);
        view("night",-26.363,4.957,-450.584,-33.789,6.633,-450.576);

        view("back",-287.887,2.681,269.137,-277.264,5.795,270.137);
        checkIn(-280,6,270,Visitors.LODGE);
        talk(1,"guest_book",2);
        view("door",-283.682,2.653,268.356,-276.408,3.257,270.273);
        client.waitFor(mc->RopeDogs.book(mc.player).letters(),107);
        world.getServer().waitFor(s->floorMod(level.getGameTime(),389L)<187,244);
        view("story",-270.896,8.857,270.501,-274.286,8.33,270.5);
        view("handprint",-272.581,8.93,270.501,-275,8.899,270.5);
        view("pocket",-273.341,8.444,270.317,-274.63,8.434,270.38);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var open=save.open()){
            client.waitFor(mc->mc.player!=null && Playbill.watching(mc.player)!=null,420);
            var host=open.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->level.getEntity(met.get(1))!=null,416);
            host.runOnServer(s->{
                var b=FolkTalk.book(user());
                for(int i=1;i<=7;i++)check(b.find("turnkey/"+i)>0,"post "+i);
                check(b.find("turnkey/1")==3 && b.find("turnkey/7")==3,"two keys");
                measure(Visitors.LODGE);
                System.out.println("TURNKEY book kept both sides of the story");
            });
        }
    }
}
