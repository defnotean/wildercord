package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.aura.world.FencingPass;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.SandCard.*;
import static java.lang.Math.*;

/** Visit the real terraces, break a bind for a conversation, choose a
 * corner through the client, stay for its victory and claim its banner.
 * Choose via the draw and bow on contact through the ordinary input. */
public class RedAndBlueTest extends ANewDay {
    protected static final BlockPos FLOOR=new BlockPos(-612,169,0);
    protected static final AABB AREA=new AABB(FLOOR).inflate(58,32,58);
    protected final Map<SandFighter,OathholdCitizen> athletes=new EnumMap<>(SandFighter.class);
    private final Map<SandStand,OathholdCitizen> fans=new HashMap<>();
    private SandFighter chosen;
    private long call;
    private int court,offset;
    private UUID fighter,fan;
    private SandStand family;
    @Override protected int fieldOfView(){return 63;}
    protected void arena(){
        place("circles",-696,-82,-528,82,c->{
            OathholdOuterLandmarks.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(2600);
        view("clubs",-589,6,9,-613,8,0);
        loaded(-612,0,0);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,142);
        server(()->{
            for(var a:level.getEntitiesOfClass(OathholdCitizen.class,AREA)){
                if(a.fighter()!=null)check(athletes.put(a.fighter(),a)==null,"repeat "+a.fighter());
                if(a.stand()!=null)check(fans.put(a.stand(),a)==null,"repeat "+a.stand().id());
            }
            System.out.println("SAND "+athletes.size()+" schools and "+fans.size()+" guests at "+level.getGameTime());
            check(athletes.size()==16 && fans.size()==96,"missing party");
            checkLight();
            for(var f:SandFighter.ALL){
                var banner=CornerFlag.gift(level,f);
                var layers=banner.get(DataComponents.BANNER_PATTERNS);
                check(layers!=null && layers.layers().size()==5 && banner.getHoverName().getString().contains(f.name),"flag "+f);
                check(banner.is(f.side()==0?Items.BANNER.red():Items.BANNER.blue()),"wrong corner "+f);
                check(athletes.get(f).getName().getString().equals(f.name),"name "+f);
            }
        });
    }
    protected void checkLight(){
        int dim=15;
        for(int k=0;k<3;k++)for(int n=0;n<2;n++){
            var eye=mark(FLOOR,k,n).above();
            int d=level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,eye);
            dim=Math.min(dim,d);
            check(d>=10,"no light over "+eye+" at "+d);
        }
        System.out.println("SAND block light at eye height on all six marks at least "+dim);
    }
    protected SandCard first(int youngest,int oldest,int skip){
        long now=level.getGameTime();
        for(var a:athletes.values()){
            var card=a.exhibition();
            if(card==null || card.lane()==skip || card.red()!=a.fighter())continue;
            if(now-card.start()>=youngest && now-card.start()<=oldest)return card;
        }
        return null;
    }
    protected void same(SandCard card){
        var a=athletes.get(card.red());
        var b=athletes.get(card.blue());
        check(a.exhibition()!=null && b.exhibition()!=null && a.exhibition().start()==card.start()
            && b.exhibition().start()==card.start() && a.exhibition().code()==b.exhibition().code()
            && a.hasLineOfSight(b),"bad bind "+card.red()+" "+card.blue());
    }
    private void audience(){
        var contact=world.getServer();
        contact.waitFor(s->{
            long t=level.getGameTime();
            if(t%60==0){
                for(var f:SandFighter.ALL){
                    long draw=when(t,f);
                    if(draw==Long.MIN_VALUE)continue;
                    var a=athletes.get(f);
                    var p=mark(FLOOR,lane(draw),f.side());
                    System.out.println("SAND STEP "+t+" "+f+" at "+a.position()+" target "+p+" ground "+a.onGround()+
                        " signal "+a.game()+" centre "+level.getBlockState(FLOOR));
                }
            }
            return first(10,60,-1)!=null;
        },653);
        var card=contact.computeOnServer(s->first(0,88,-1));
        server(()->same(card));
        meet(card.red().name,"interruption",a->a.fighter()==card.red());
        server(()->check(athletes.get(card.red()).exhibition()==null && athletes.get(card.blue()).exhibition()==null,
            "swords kept moving in conversation"));
        pick(0);picture("flood_story");
        leave();
        view("ring",-613,4,4,-613,3,-10);
        view("west_fans",-627,6,-12,-643,8,-18);
        view("east_fans",-591,5,13,-581,9,18);
        view("colours",-597,19,-6,-578,23,-19);
        view("emblem",-617,12,28,-610,11,-38);
        view("seats",-609,18,6,-628,9,-31);
        view("crowd",-612,20,5,-615,6,-2);
        server(()->{
            call=floorDiv(level.getGameTime()+217,INTERVAL)+1;
            court=lane(call);
            offset=row(court);
            int tally=0;
            SandCard guess;
            do{
                guess=draw(call,tally,153,0,0,0,0);
                tally=guess.after();
            }while(!guess.finalTouch());
            chosen=guess.side(guess.pass().winner());
            family=fans.keySet().stream().filter(q->q.favourite()==chosen && q.id()%6==0).findFirst().orElseThrow();
            fan=fans.get(family).getUUID();
            fighter=athletes.get(chosen).getUUID();
            System.out.println("SAND choose "+chosen+" at "+level.getGameTime()+" for "+(call*INTERVAL)+" board "+court);
        });
        meet(chosen.name,"family",a->a.stand()==family);
        pick(1);picture("hint");
        leave();
        view("salute",-612,4,1,-612,2,7);
        meet(chosen.name,"second",a->a.fighter()==chosen);
        pick(1);picture("offer");
        pick(chosen.attack?0:1);picture("advice");
        leave();
        server(()->{
            var old=SandCorner.read(user());
            check(old.coach()==chosen && old.favours(chosen) && old.total()==0 && !old.seen(chosen),"no advice");
            check(level.getGameTime()<call*INTERVAL,"arrived late");
            user().setGameMode(GameType.SURVIVAL);
            user().teleportTo(level,-611,170,offset+8.21,Set.of(),180,5,false);
            user().resetFallDistance();
        });
    }
    private int count(){
        var stack=user().getInventory();
        return stack.countItem(chosen.side()==0?Items.BANNER.red():Items.BANNER.blue());
    }
    private void watch(){
        var host=world.getServer();
        var pupil=athletes.get(chosen);
        host.waitFor(s->level.getGameTime()>=call*INTERVAL,582);
        int score=0;
        int advances=0;
        for(int n=0;n<3;n++){
            int before=score;
            host.waitFor(s->{
                var card=pupil.exhibition();
                return card!=null && card.lane()==court && card.score()==before;
            },n==0?249:135);
            var card=host.computeOnServer(s->pupil.exhibition());
            server(()->{
                same(card);
                check(card.pass().leader()==(chosen.attack?chosen.side():1-chosen.side()),"ignored the second");
                check(card.red()==red(call) && card.blue()==blue(call),"wrong entrants");
            });
            long start=card.start();
            var hit=card.pass().beats().stream().filter(b->b.cue()==FencingPass.Cue.CROSS).findFirst().orElseThrow();
            var touch=card.pass().beats().stream().filter(b->b.cue()==FencingPass.Cue.YIELD).findFirst().orElseThrow();
            host.waitFor(s->level.getGameTime()>=start+hit.tick()-1,117);
            boolean bow=n==0;
            if(bow){
                try{
                    client.getInput().holdKey(o->o.keyShift);
                    client.waitTicks(4);
                }finally{client.getInput().releaseKey(o->o.keyShift);}
            }
            picture("cross"+n);
            host.waitFor(s->level.getGameTime()>=start+hit.tick()+13,54);
            var answer=bow?card.signal(chosen.side()==0,chosen.side()==1):card;
            if(bow)server(()->check(SandCorner.signalTime(user())>=start,"bow not received"));
            server(()->{
                same(answer);
                var m=answer.pass().sample(level.getGameTime()-start);
                for(int k=0;k<2;k++){
                    var f=athletes.get(card.side(k));
                    var predicted=card.place(FLOOR,k,m);
                    check(f.distanceToSqr(predicted)<.92,"moved outside sword measure "+f.position()+" expected "+predicted);
                }
            });
            host.waitFor(s->level.getGameTime()>=start+touch.tick()+4,227);
            picture("yield"+n);
            score=answer.after();
            if(answer.pass().winner()==chosen.side())advances++;
            server(()->{
                long elated=fans.entrySet().stream().filter(e->e.getKey().favourite()==answer.side(answer.pass().winner()) &&
                    (e.getValue().spectator()&3)==3).count();
                long worried=fans.entrySet().stream().filter(e->e.getKey().favourite()!=answer.side(answer.pass().winner()) &&
                    (e.getValue().spectator()&3)==2).count();
                System.out.println("SAND "+card.red()+" v "+card.blue()+" school "+card.pass().leader()+
                    " form "+card.pass().style()+" award "+answer.pass().winner()+" bow "+SandCorner.signalTime(user())+" crowd "+elated+"/"+worried);
                check(elated>=4 && worried>=4,"no following");
            });
            if(answer.finalTouch())break;
        }
        check(advances==2,"wrong prediction "+advances);
        server(()->{
            check(user().isAlive() && SandCorner.read(user()).earned(chosen) && !SandCorner.read(user()).taken(chosen),"unsigned");
            user().setGameMode(GameType.SPECTATOR);
        });
        host.waitFor(s->pupil.distanceToSqr(Vec3.atBottomCenterOf(pupil.workplace()))<.34,279);
        view("after",-611,3,-2,-612,4,19);
        int xp=host.computeOnServer(s->user().totalExperience);
        int num=host.computeOnServer(s->count());
        meet(chosen.name,"claim",a->a.fighter()==chosen);
        pick(0);picture("colours");leave();
        server(()->{
            var book=SandCorner.read(user());
            check(book.total()==1 && book.taken(chosen) && user().totalExperience==xp+80 && count()==num+1,"flag payment");
        });
        meet(chosen.name,"paid",a->a.fighter()==chosen);
        pick(0);leave();
        server(()->check(count()==num+1 && user().totalExperience==xp+80,"paid twice"));
    }
    private void sixVoices(){
        int heard=0;
        view("letters",-612,6,1,-619,4,13);
        for(var seat:SandStand.ALL){
            if(seat.favourite()!=chosen)continue;
            meet(chosen.name,"witness"+heard,a->a.stand()==seat);
            if(heard==5){pick(2);picture("whole");}
            leave();
            heard++;
        }
        check(heard==6,"six seats");
        view("return",-612,4,0,-609,3,3);
        meet(chosen.name,"side",a->a.fighter()==chosen);
        pick(3);
        picture("last_word");
        server(()->check(dev.wildercord.folk.FolkTalk.book(user()).find("sand."+chosen.school())==3,"missing last word"));
        leave();
    }
    private void challenge(){
        view("gold",-613,6,15,-615,5,-17);
        var host=world.getServer();
        host.waitFor(s->first(14,81,-1)!=null,538);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.setAttached(OathholdQuests.PROFILE,new OathholdQuests.AdventurerProfile(2000,0,Optional.empty()));
            var board=new BlockPos(-544,170,-6);
            p.teleportTo(level,-544.5,170,.5,Set.of(),90,0,false);
            check(OathholdQuests.acceptJob(p,board,OathholdQuestRules.byId("arena_fallen_squire")),"call from street");
            p.teleportTo(level,-600.5,170,1.5,Set.of(),90,0,false);
            check(OathholdQuests.tryStartArenaBout(p,level,board),"herald");
            check(level.getEntitiesOfClass(Mob.class,AREA,TournamentRound::duelist).size()==1,"no opponent");
            for(var f:athletes.values()){
                check(f.exhibition()==null,"ongoing spar");
                check(f.position().distanceToSqr(Vec3.atBottomCenterOf(FLOOR))>25*25,"fighter left on floor "+f.fighter());
            }
        });
        client.waitTicks(24);picture("herald");
        server(()->{
            for(var f:athletes.values())check(f.exhibition()==null,"spar during count");
            OathholdQuests.abandonJob(user());
            user().setGameMode(GameType.SPECTATOR);
        });
        host.waitFor(s->first(8,124,-1)!=null,643);
        time(13260);
        view("again",-606,11,20,-619,5,-6);
        view("moon",-611,22,-11,-613,1,1);
    }
    @Override protected void record(){
        arena();audience();watch();sixVoices();challenge();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(95);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                var b=SandCorner.read(p);
                check(b.coach()==chosen && b.total()==1 && b.taken(chosen) && b.seen(chosen),"lost corner");
                check(s.overworld().getEntity(fighter) instanceof OathholdCitizen a && a.fighter()==chosen,"lost pupil");
                check(s.overworld().getEntity(fan) instanceof OathholdCitizen g && g.stand()==family,"lost family");
                check(dev.wildercord.folk.FolkTalk.book(p).find("sand."+chosen.school())==3,"forgot the stories");
                System.out.println("SAND restored "+chosen+" and gallery "+family.id()+" with flag, advice and tally");
            });
        }
    }
}
