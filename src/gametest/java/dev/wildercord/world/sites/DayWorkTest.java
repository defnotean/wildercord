package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.GuildHand.*;

/** Normal clock, movement and interactions. Use two branches of the
 * clockmakers, then visit the owl, noodle stall and pearl divers. The
 * cameras move between addresses. Nothing positions the workers. */
public final class DayWorkTest extends CrewWalkTest {
    private final HashMap<Integer,UUID> residents=new HashMap<>();
    private final HashMap<Integer,Vec3> starts=new HashMap<>();
    private final HashSet<Integer> movers=new HashSet<>();
    private int passes,paid;
    private GuildLetters receipt;
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?34:7;}
    @Override protected int fieldOfView(){return 58;}

    private OathholdCitizen find(GuildHand f){
        var a=level.getEntity(residents.get(f.id()));
        check(a instanceof OathholdCitizen c && c.guildHand()==f && c.getName().getString().equals(f.name()),
            "missing "+f+" found "+a);
        return (OathholdCitizen)a;
    }
    private void begin(GuildSquare a){
        int x=a.x(),z=a.z();
        street("work"+a.number(),x-24,z-24,x+23,z+23);
        loaded(x,1,z+20);
        view("road",x+1,5.363,z+20.67,x,4,z+10);
        server(()->{
            var set=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(x-21,168,z-21,x+22,179,z+22),
                c->c.guildHand()!=null && c.guildHand().square()==a);
            check(set.size()==6,"crew "+a+" found "+set.size());
            for(var actor:set){
                var f=actor.guildHand();
                var p=f.post();
                check(actor.workplace().equals(new BlockPos(p.lx(),169+p.ly(),p.lz())),"workplace "+f);
                check(residents.put(f.id(),actor.getUUID())==null,"twice "+f);
                starts.put(f.id(),actor.position());
                find(f);
            }
        });
    }
    private void watch(GuildSquare a){
        int x=a.x(),z=a.z();
        var lead=assigned(a,0);
        boolean together=false,tools=false;
        // Photograph actual pauses at the workbench and in the three-
        // way exchange. Also check the two people on the opposite side.
        for(int i=0;i<lead.period()+232;i+=5){
            int flags=world.getServer().computeOnServer(s->{
                long now=level.getGameTime();
                double t=lead.local(now);
                boolean togetherNow=t>.327 && t<.439;
                for(int j=0;j<6;j++){
                    var f=lead.peer(j);
                    var p=find(f);
                    check(Math.abs(p.getY()-171)<.136,"off pavement "+f+" "+p.position());
                    if(p.position().subtract(starts.get(f.id())).horizontalDistance()>.74)movers.add(f.id());
                    if(f.side()>0 && !p.lighting())togetherNow=false;
                }
                return (togetherNow?1:0)|((t>.643 && t<.741 && find(lead).lighting())?2:0);
            });
            if(!together && (flags&1)!=0){
                together=true;
                boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
                if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
                try{
                    view("news",x-4.13,4.027,z+9.15,x+.12,3.393,z+13.58);
                }finally{
                    if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
                }
            }
            if(!tools && (flags&2)!=0){
                tools=true;
                view("hands",x-4.153,3.921,z+18.478,x-2.749,3.039,z+15.758);
                view("counter",x-1.261,4.132,z+18.034,x-2.77,3.249,z+15.88);
            }
            if(together && tools && movers.size()==residents.size())break;
            client.waitTicks(5);
        }
        check(together && tools && movers.size()==residents.size(),"shift "+a+" exchange "+together+
            " tools "+tools+" moved "+movers+" at "+residents.keySet());
        System.out.println("BENCH "+a+" at work and in conversation, "+movers.size()+" people moved");
    }
    private void hello(GuildSquare a,int seat,String tag){
        var f=assigned(a,seat);
        meet(f.name(),"bench_"+a.number()+"_"+tag,c->c.guildHand()==f,f.clerk());
        server(()->check(FolkTalk.book(user()).find("square/"+f.id())>0,"missing greeting "+f));
    }
    private void suggest(GuildSquare a,boolean right){
        hello(a,1,"question");
        pick(0);
        picture("choose_"+a.number());
        pick(right?1:0);
        picture("answer_"+a.number());
        leave();
        server(()->{
            var b=GuildLetters.read(user());
            check(b.origin(a)==a && b.second(a)==right && !b.sealed(a),"bad answer "+b);
            check(user().totalExperience==paid,"early XP");
        });
    }
    private void report(GuildSquare a,GuildSquare from){
        hello(a,0,"owner");
        pick(0);
        picture("owner_"+a.number());
        leave();
        paid+=28;
        passes++;
        server(()->{
            var b=GuildLetters.read(user());
            check(b.seals()==passes && b.sealed(a) && b.origin(a)==from && user().totalExperience==paid,
                "missing stamp "+b+" XP "+user().totalExperience);
        });
    }
    @Override protected void record(){
        time(6260);
        var clock=GuildSquare.get(13);
        begin(clock);
        server(()->paid=user().totalExperience);
        watch(clock);
        for(int i=2;i<=5;i++){
            hello(clock,i,"shift_"+i);
            pick(1);
            leave();
        }
        suggest(clock,true);
        var abroad=GuildSquare.get(19);
        begin(abroad);
        report(abroad,clock);
        watch(abroad);
        hello(abroad,0,"again");
        pick(0);leave();
        server(()->check(user().totalExperience==paid,"a second trade paid for the same letter"));
        for(int n:new int[]{55,83,133}){
            var a=GuildSquare.get(n);
            begin(a);
            watch(a);
            suggest(a,n==83);
            report(a,a);
        }
        server(()->{
            receipt=GuildLetters.read(user());
            check(movers.size()==30 && receipt.seals()==4 && residents.size()==30,"final roll "+receipt);
            System.out.println("TRADE LETTERS "+receipt+" XP "+paid+" moved "+movers.size());
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,366);
            client.waitTicks(55);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(GuildLetters.read(user()).equals(receipt) && user().totalExperience==paid,"lost trade letters");
                for(int j=0;j<6;j++)find(assigned(GuildSquare.get(133),j));
                System.out.println("TRADE LETTERS restored, six posts and all four answers");
            });
        }
    }
}
