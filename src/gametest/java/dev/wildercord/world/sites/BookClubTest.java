package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** One lap between each counter and the corresponding reader, back
 * through the busy crossing and a second visit after a cold start. */
public class BookClubTest extends FeatherFairTest {
    private final HashMap<Integer,UUID> people=new HashMap<>();
    private void checkLane(){
        int seated=0;
        for(var f:FeatherFolk.ALL){
            var p=f.post();
            var pos=new BlockPos(p.lx(),169+p.ly(),p.lz());
            var found=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos).inflate(8,4,8),a->a.atFairDesk()==f);
            check(found.size()==1,f.name()+" count "+found.size());
            var actor=found.getFirst();
            check(people.computeIfAbsent(f.id(),x->actor.getUUID()).equals(actor.getUUID()),"replaced "+f.name());
            check(actor.getName().getString().contains(f.name()) && pos.equals(actor.workplace()),"post "+f.name());
            if(f.seated())seated++;
            for(int t=0;t<332;t++){
                var q=f.step(t);
                double x=p.lx()+.5+q.dx(),z=p.lz()+.5+q.dz();
                var box=new AABB(x-.307,170.02,z-.307,x+.307,171.974,z+.307);
                check(level.noCollision(box) && !level.noCollision(box.move(0,-.179,0)),
                    f.name()+" route "+t+" at "+x+" "+z);
            }
        }
        check(people.size()==16 && seated==3,"all readers");
        System.out.println("BOOKFAIR sixteen residents, three seated readers, 5312 clear steps");
    }
    protected void page(int id,String label,int choice){
        var f=FeatherFolk.get(id);
        meet(f.name(),label,a->a.atFairDesk()==f);
        pick(choice);picture(label+"_answer");leave();
    }
    @Override protected void record(){
        ready();
        server(this::checkLane);
        unfold(81,134);
        view("live",487.423,2.631,-243.623,485.849,5.581,-256.847);
        view("live_front",491.387,3.719,-250.764,481.193,6.627,-255.813);
        view("mother",486.672,2.574,-251.949,483.256,2.337,-254.386);
        view("seller",485.211,2.536,-257.726,482.413,2.312,-255.732);
        view("bell",488.419,2.674,-260.652,490.924,2.254,-259.052);
        view("first",484.079,2.48,-277.429,481.616,2.188,-275.962);
        view("printer",489.377,2.526,-277.683,492.287,2.127,-275.969);
        view("tea",484.737,2.688,-274.858,482.392,2.102,-275.089);
        view("pilot",483.764,2.161,-265.753,481.456,2.053,-265.148);
        view("coast",488.783,2.738,-266.571,492.614,2.331,-264.902);
        view("pipe",483.74,2.534,-246.782,482.021,2.056,-245.628);
        view("singers",488.851,2.673,-247.388,492.074,2.328,-246.221);
        view("stacks",485.489,2.853,-261.439,486.612,2.521,-257.63);
        for(int i=1;i<=16;i+=2){
            page(i,"book"+i,1);
            page(i+1,"book"+(i+1),2);
            server(this::seatedReader);
        }
        time(13034);unfold(80,145);
        view("under",487.618,2.772,-247.792,485.621,5.841,-256.328);
        view("lounge",484.604,2.634,-268.412,482.031,2.549,-264.67);
        view("live_face",486.33,9.626,-250.006,481.683,9.422,-255.864);
        time(15138);
        view("live_night",488.526,2.719,-243.736,485.786,5.573,-256.35);
        view("light",484.757,2.376,-267.643,482.385,2.466,-264.504);
        server(this::conversations);
    }
    private void seatedReader(){
        int n=0;
        for(int id:new int[]{11,13,15}){
            if(level.getEntity(people.get(id)) instanceof OathholdCitizen m && m.lighting())n++;
        }
        check(n>=2,"unoccupied benches "+n);
    }
    private void conversations(){
        var memory=FolkTalk.book(user());
        for(int i=1;i<=16;i++)check(memory.find("feather/"+i)==(i%2==1?2:4),"note "+i);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && Playbill.watching(mc.player)!=null,432);
            var host=again.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->level.getEntity(people.get(1))!=null && level.getEntity(people.get(16))!=null,436);
            host.runOnServer(s->{
                checkLane();conversations();
                System.out.println("BOOKFAIR same sixteen meetings after reopening, eight stories passed on");
            });
        }
    }
}
