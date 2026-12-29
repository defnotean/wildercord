package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.api.AuraApi;
import dev.wildercord.aura.TechniqueRules;
import dev.wildercord.aura.world.*;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.MarinerScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Petition.*;
import static java.lang.Math.*;

/** Visit two actual school courtyards. The camera moves between the
 * three sites. Neither the pupils nor their visitors' trust are staged.
 * Six extra signatures are supplied only for the two reward thresholds. */
public final class SchoolPledgeWalkTest extends HighCourtTest {
    private final Map<Petition,UUID> friends=new EnumMap<>(Petition.class);
    private final Map<Petition,BlockPos> gates=new EnumMap<>(Petition.class);
    private Petition road;
    private int xp,bond,skill,meals;
    private long day;
    private SectPantry.Stock stock;
    private SectMember leader(){
        var who=friends.get(road);
        if(who!=null && level.getEntity(who) instanceof SectMember m)return m;
        throw new AssertionError("missing "+road+" signatory "+who);
    }
    private void travel(Petition destination,boolean first){
        road=destination;
        var upper=new SchoolCourtPiece(new BlockPos(road==KILN?1600:2256,184,56),Direction.EAST,road==KILN?"ember":"rime",-15);
        var campus=SchoolCourtPiece.campus(upper,-6);
        var gate=campus.localPosition(0,1,0);
        gates.put(road,gate);
        time(2181);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SPECTATOR);
            p.teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            if(first){
                terrain(campus.getBoundingBox(),gate.getY()-7,Blocks.GRASS_BLOCK);
                place(campus);
            }
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),412);
        client.waitTicks(64);
        server(()->{
            if(first){
                var candidates=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(66,12,66),
                    m->m.isAlive() && m.address()==gate.asLong() && m.seat()<12 && m.duty()==SectDuty.DRILL &&
                        m.plan().duty()==SectDuty.DRILL && !m.gathering().active(level.getOverworldClockTime()));
                check(candidates.size()>=3,"drill group "+candidates.size());
                candidates.sort(Comparator.comparingDouble(m->m.distanceToSqr(Vec3.atCenterOf(campus.localPosition(-25,1,2)))));
                friends.put(road,candidates.getFirst().getUUID());
            }
            var a=leader();
            check(Petition.forSchool(MastersRules.schoolId(a.school()))==road && a.address()==gate.asLong(),"campus");
            check(first?Friendship.of(user(),a).affinity()==0:CourtRoll.of(user()).host(road).here(a),"signed friend");
            System.out.println("GRANT "+road+" "+a.person()+" "+a.position()+" "+a.plan()+" first visit "+first);
        });
    }

    private void greet(){
        server(()->{
            var a=leader();
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            check(p.getMainHandItem().isEmpty(),"empty hand");
            for(double r:new double[]{3.14,2.622,2.27,1.43,1.02})for(int j=0;j<12;j++){
                double u=j*PI/6;
                var q=new Vec3(a.getX()+r*sin(u),rint(a.getY()),a.getZ()-r*cos(u));
                var box=p.getBoundingBox().move(q.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
                p.teleportTo(level,q.x,q.y,q.z,Set.of(),(float)toDegrees(u),9,false);
                p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
                if(!p.hasLineOfSight(a))continue;
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(FolkTalk.listening(p,a),"greeting");
                return;
            }
            throw new AssertionError("where to stand "+a.position());
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(9);
    }
    private void closePage(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(7);
    }
    private void show(){pick(3);pick(4);}
    private SectPantry.Stock pantry(){return SectPantry.of(level).at(leader().address());}
    private int trust(){return Friendship.of(user(),leader()).affinity();}
    private void sign(Petition p){
        travel(p,true);
        greet();
        picture(p+"_new");
        show();picture(p+"_wait");
        server(()->check(!CourtRoll.of(user()).delivered(p) && trust()<8,"stranger"));
        pick(0);pick(2); // school, home
        pick(0);pick(0);pick(0);pick(1); // story, turn, question, decision
        picture(p+"_answered");
        pick(2);show();
        picture(p+"_asked");
        server(()->{
            skill=leader().strength();
            stock=pantry();
            bond=trust();
            check(bond>=8,"trust earned");
        });
        pick(0);
        picture(p+"_signed");
        server(()->{
            var b=CourtRoll.of(user());
            check(b.delivered(p) && b.host(p).here(leader()) && !b.filed(p),"signed "+b);
            check(trust()==bond+12,"pledge trust "+trust());
            if(p==KILN)check(leader().strength()==skill+2,"new strength");
            else check(pantry().fish()==stock.fish()+4 && pantry().wheat()==stock.wheat()+8 &&
                pantry().water()==stock.water()+4,"larder "+stock+" -> "+pantry());
        });
        pick(0);pick(4);
        picture(p+"_sealed_choice");
        server(()->check(trust()==bond+12 && (p!=FALLS || pantry().fish()==stock.fish()+4),"no duplicates"));
        closePage();picture(p+"_cloth");
        if(p==KILN)homeward();
    }

    private void tap(int key){
        client.getInput().pressKey(key);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(key);}
        client.waitTicks(6);
    }

    private void chart(){
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer register map"));
        client.waitForScreen(MarinerScreen.class);
        client.waitTicks(6);
    }

    private void homeward(){
        client.waitFor(mc->CourtMap.read(mc.player).palace().isPresent(),96);
        chart();
        check(client.computeOnClient(mc->mc.gui.screen() instanceof MarinerScreen m &&
            m.route()==MarinerRoute.VOYAGES),"chart starts on voyages");
        // Wrap across the full tray of coins to the court. The reverse
        // is a separate menu and takes no space on this side.
        var coins=MarinerRoute.COINS;
        int steps=Math.floorMod(coins.indexOf(MarinerRoute.VOYAGES)-coins.indexOf(MarinerRoute.COURT),coins.size());
        for(int i=0;i<steps;i++)tap(InputConstants.KEY_UP);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof MarinerScreen m && m.route()==MarinerRoute.COURT &&
            m.moving() && m.stopIndex()==CourtMap.DESK),"signed reply points to clerk");
        picture("return_to_town");tap(InputConstants.KEY_M);
        var home=new BlockPos(0,169,0);
        var desk=home.offset(MarinerRoute.COURT.stop(CourtMap.DESK,0).local());
        client.waitFor(mc->LanternRegister.guide(mc.player)!=null && LanternRegister.guide(mc.player).at().equals(desk),97);
        // An unknown campus cannot disturb the current destination.
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer register map court 7 school"));
        client.waitTicks(18);
        server(()->check(LanternRegister.guide(user()).at().equals(desk),"lost the return address"));
    }

    private void goBack(){
        // Shift to the first arch in the court, turn its ticket over
        // and deliberately put the previous city mark away.
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            user().teleportTo(level,.5,186,-74,Set.of(),180,0,false);
            user().resetFallDistance();
            user().setDeltaMovement(Vec3.ZERO);
        });
        client.waitTicks(12);
        chart();
        int n=client.computeOnClient(mc->((MarinerScreen)mc.gui.screen()).stopIndex());
        for(int i=0;i<n;i++)tap(InputConstants.KEY_LEFT);
        picture("left_grip");tap(InputConstants.KEY_K);picture("back_to_a_friend");
        tap(InputConstants.KEY_M);
        var chosen=new MarinerChart.Pin(MarinerRoute.COURT,0,true);
        var gate=gates.get(KILN);
        client.waitFor(mc->chosen.equals(MarinerChart.pin(LanternRegister.letters(mc.player))) &&
            LanternRegister.guide(mc.player)!=null && LanternRegister.guide(mc.player).at().equals(gate),124);
    }

    private void file(){
        server(()->{
            var who=user();
            xp=who.totalExperience;
            who.setGameMode(GameType.SPECTATOR);
            who.teleportTo(level,.5,187,-110,Set.of(),180,0,false);
        });
        loaded(0,17,-110);
        client.waitTicks(28);
        talk(19,"clerk_return");
        pick(0);picture("sponsorship");leave();
        talk(22,"clerk_second");
        pick(0);picture("two_schools");leave();
        server(()->check(CourtRoll.of(user()).count()==2 && user().totalExperience==xp+180
            && user().getInventory().countItem(AuraWorld.AURA_SHARD)==4,"two payments"));
        view("gold",-3,18.92,-63,-10,19.3,-63);
        talk(KILN.number(false),"other_side");
        pick(0);picture("their_version");leave();
        talk(KILN.number(true),"success");leave();
        view("blue_seal",3.2,18.84,-75,10,19.2,-75);
    }

    private String lesson(Petition p){return p==KILN?"drill.ember":"supper.rime";}
    private UUID hear(Petition p,int turn){
        var line=net.minecraft.network.chat.Component.translatable("sect.wildercord.class."+lesson(p)+"."+turn);
        int id=world.getServer().computeOnServer(s->{
            var host=leader();
            var speakers=level.getEntitiesOfClass(SectMember.class,host.getBoundingBox().inflate(10),
                m->m.inCircle() && m.speechEnd()>level.getGameTime());
            check(speakers.size()==1,"overlapping or missing speakers "+turn+" at "+host.classBeat()+" "+speakers);
            var who=speakers.getFirst();
            check(who.words().equals(line),"wrong lesson "+turn+" "+who.words());
            check(leader()==who || who.hasLineOfSight(leader()),"absent speaker");
            System.out.println("GRANT VOICE "+p+" "+turn+" "+who.person()+" "+who.words().getString());
            return who.getId();
        });
        return client.computeOnClient(mc->{
            var actor=(SectMember)mc.level.getEntity(id);
            check(actor!=null && actor.speechEnd()>mc.level.getGameTime() && actor.words().equals(line)
                && !actor.words().getString().contains("sect.wildercord"),"client missed "+line);
            return actor.getUUID();
        });
    }

    // The bell pays for a fresh bow, not a key held before the lesson.
    private void gather(Petition p){
        travel(p,false);
        greet();show();picture(p+"_again");
        if(p==KILN)world.getServer().waitFor(s->LanternRegister.guide(user())!=null &&
            LanternRegister.guide(user()).at().equals(leader().blockPosition()),69);
        server(()->{
            bond=trust();
            day=Friendship.day(leader());
            skill=leader().strength();meals=leader().life().meals();
            if(p==FALLS)user().getFoodData().setFoodLevel(8);
        });
        pick(0);picture(p+"_invite");
        server(()->check(leader().inCircle(),"class booked "+leader().plan()+" "+leader().duty()));
        closePage();
        picture(p+"_coming");
        world.getServer().waitFor(s->!leader().inCircle() || leader().duty()==SectDuty.BOW,188);
        server(()->check(leader().inCircle(),"class dispersed"));
        var pairs=new HashMap<UUID,Integer>();
        server(()->{
            var host=leader();
            for(var m:level.getEntitiesOfClass(SectMember.class,host.getBoundingBox().inflate(16),SectMember::inCircle)){
                check(!m.isSleeping() && !m.gathering().active(level.getOverworldClockTime()) &&
                    m.matchStart()==0 && m.school()==host.school(),"on duty "+m.person());
                if(m!=host)pairs.put(m.getUUID(),m.friends().affinity(host.person()));
            }
            check(pairs.size()>=1 && pairs.size()<=5,"guests "+pairs);
        });
        client.waitTicks(22);
        check(hear(p,0).equals(friends.get(p)),"class host");
        server(()->{
            var other=(SectMember)level.getEntity(pairs.keySet().iterator().next());
            check(!Knock.free(user(),other) && Knock.free(user(),leader()),"class reservation");
            if(p==KILN){
                var stroke=leader().practice(0);
                check(Math.round(stroke.phase()*stroke.duration())==leader().classBeat()-18,"did not open at guard");
                check(stroke.correction()==0,"overlapping solo drill");
            }
        });
        picture(p+"_opening");
        client.waitTicks(18);
        picture(p+"_middle");
        server(()->check(leader().duty()==(p==KILN?SectDuty.DRILL:SectDuty.EAT),"activity "+leader().duty()));
        world.getServer().waitFor(s->leader().classBeat()>=92,100);
        var pupil=hear(p,1);
        check(pairs.containsKey(pupil),"an absent classmate answered");
        picture(p+"_second");
        server(()->check(leader().duty()==(p==KILN?SectDuty.DRILL:SectDuty.EAT),"through the turn"));
        world.getServer().waitFor(s->leader().classBeat()>=150,80);
        var third=hear(p,2);
        check(!third.equals(pupil) && (third.equals(friends.get(p)) || pairs.containsKey(third)),"missing reply");
        if(pairs.size()>1)check(!third.equals(friends.get(p)),"missing third voice");
        picture(p+"_reply");
        world.getServer().waitFor(s->leader().classBeat()>=208,84);
        check(hear(p,3).equals(pupil),"did not finish the conversation");
        picture(p+"_last_word");
        world.getServer().waitFor(s->leader().classBeat()>=220 && leader().duty()==SectDuty.BOW,84);
        server(()->check(leader().duty()==SectDuty.BOW,"bow at the bell"));
        client.getInput().holdKey(o->o.keyShift);
        try{client.waitTicks(7);picture(p+"_bow");}finally{client.getInput().releaseKey(o->o.keyShift);}
        client.waitTicks(15);
        picture(p+"_end");
        world.getServer().waitFor(s->!leader().inCircle(),116);
        server(()->{
            var host=leader();
            check(CourtRoll.of(user()).host(p).day()==day && trust()==bond+7,"bow "+bond+" -> "+trust());
            var other=(SectMember)level.getEntity(pupil);
            check(Knock.free(user(),other),"did not release visitor");
            check(Life.history(host).memories().stream().anyMatch(note->note.other().equals(Life.identity(user()))
                && note.subject().equals("class/"+lesson(p)+"/0") && note.witness().equals(Life.identity(other))),
                "wrong shared memory");
            check(Life.history(other).memories().stream().anyMatch(note->note.other().equals(Life.identity(user()))
                && note.subject().equals("class/"+lesson(p)+"/1") && note.witness().equals(Life.identity(host))),
                "missing pupil account");
            if(p==KILN)check(host.strength()>=skill+1 && user().hasEffect(MobEffects.HASTE),"training");
            else check(host.life().meals()==meals+1 && user().getFoodData().getFoodLevel()>=16,"supper "+host.food());
            for(var entry:pairs.entrySet()){
                var m=(SectMember)level.getEntity(entry.getKey());
                check(!m.inCircle() && m.friends().affinity(host.person())==entry.getValue()+3,"friends "+m.person());
            }
            System.out.println("GRANT "+p+" group of "+(pairs.size()+1)+" day "+day+" trust "+bond+" -> "+trust());
        });
        picture(p+"_done");
        greet();show();picture(p+"_dawn");closePage();
        server(()->check(!leader().inCircle() && trust()==bond+7,"already held"));
    }

    private void prizes(){
        server(()->{
            var b=CourtRoll.of(user());
            for(var q:Petition.ALL)if(!b.filed(q)){
                int n=q.number(false);
                var f=new CourtRoll.Host(SectRole.school(q.road.tokens.get(0).id),n,900+n,new UUID(109,n),
                    new BlockPos(1650,170,648+n),Long.MIN_VALUE);
                b=b.hear(q,true).hear(q,false).pledge(q,false).give(q,f).file(q);
            }
            check(b.available()==2,"two scrolls");
            b.save(user());
            user().setGameMode(GameType.SPECTATOR);
            user().teleportTo(level,.5,187,-110,Set.of(),180,0,false);
        });
        loaded(0,17,-110);
        client.waitTicks(24);
        talk(20,"all_signed");
        pick(0);picture("scroll_choice");
        pick(1);picture("scroll_next");pick(2);
        pick(0);picture("chosen");leave();
        talk(21,"one_left");
        pick(0);pick(3);picture("shards");leave();
        server(()->{
            var inv=user().getInventory();
            check(CourtRoll.of(user()).available()==0 && inv.countItem(AuraWorld.AURA_SHARD)==10 &&
                inv.countItem(AuraApi.techniqueScroll(TechniqueRules.scrollParts().getFirst()).getItem())==1
                && user().totalExperience==xp+180,"threshold awards");
        });
        talk(24,"none_left");pick(0);picture("complete");leave();
        view("both",0,19,-94,0,20,-125);
        view("honours",-4.57,19.08,-63,-10,19.32,-63);
        view("stamped",-6.5,19.71,-63,-10,19.45,-63);
        view("lamplit",4.95,18.88,-75,10,19.47,-75);
    }

    @Override protected void record(){
        buildHall();
        view("stairs",0,19.23,-57,0,21.5,-79);
        listen(KILN,true);listen(FALLS,false);
        sign(KILN);sign(FALLS);file();
        goBack();gather(KILN);gather(FALLS);
        prizes();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && CourtRoll.of(mc.player).count()==8,398);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var b=CourtRoll.of(user());
                check(b.available()==0 && b.scrolls()==2,"spending");
                check(new MarinerChart.Pin(MarinerRoute.COURT,0,true).equals(
                    MarinerChart.pin(LanternRegister.letters(user()))),"campus pin after reopening");
                var route=CourtMap.read(user());
                check(route.palace().orElseThrow().equals(new BlockPos(0,169,0)) && route.friends().size()==2,"two return addresses");
                for(var p:new Petition[]{KILN,FALLS}){
                    var host=b.host(p);
                    check(host.who().equals(friends.get(p)) && host.gate().equals(gates.get(p)) && host.day()==day,"signatory "+p);
                }
            });
        }
    }
}
