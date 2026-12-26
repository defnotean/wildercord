package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.aura.world.OathboundCombat;
import java.util.List;
import java.util.Set;
import java.util.Optional;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Controlled victories on the actual tournament floor. A visiting
 * test player tries to poach the opponent. Damage is accelerated here.
 * Timing and weapon paths belong to the knight and road duel suites. */
public final class TournamentRoundTest extends OathholdWalk {
    private static final BlockPos BOARD=new BlockPos(-544,170,-6);
    private static final BlockPos RING=new BlockPos(-612,170,0);
    private static final AABB AREA=new AABB(RING).inflate(80,40,80);
    private ServerPlayer p;
    private Display.TextDisplay lens;
    private Mob other;

    private void send(int x,int y,int z){
        p.teleportTo(level,-611.5+x,169+y,.5+z,Set.of(),90,0,false);
        p.setDeltaMovement(Vec3.ZERO);
    }

    private void aim(Vec3 from,Vec3 at){
        server(()->{
            if(lens==null){
                lens=EntityTypes.TEXT_DISPLAY.create(level,EntitySpawnReason.COMMAND);
                lens.snapTo(from.x,from.y,from.z,0,0);
                level.addFreshEntity(lens);
            }
            var v=at.subtract(from);
            float yaw=(float)Math.toDegrees(Math.atan2(-v.x,v.z));
            float pitch=(float)-Math.toDegrees(Math.atan2(v.y,v.horizontalDistance()));
            lens.teleportTo(level,from.x,from.y,from.z,Set.of(),yaw,pitch,false);
        });
        int id=lens.getId();
        for(int i=0;i<9;i++){
            client.waitTicks(2);
            if(client.computeOnClient(mc->mc.level.getEntity(id)!=null))break;
        }
        client.runOnClient(mc->{
            var camera=mc.level.getEntity(id);
            check(camera!=null,"untracked camera");
            mc.setCameraEntity(camera);
        });
        client.waitTicks(5);
    }

    private void shot(String name){
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.takeScreenshot(TestScreenshotOptions.of("arena_"+name).disableCounterPrefix());
    }

    private List<Mob> challengers(){
        return level.getEntitiesOfClass(Mob.class,AREA,m->m.isAlive() && TournamentRound.duelist(m));
    }

    private void crowd(int phase){
        long n=level.getEntitiesOfClass(OathholdCitizen.class,AREA,c->(c.spectator()&3)==phase).size();
        check(n>=24,"crowd "+phase+" found "+n);
    }

    private void enter(){
        send(11,1,1);
        check(OathholdQuests.tryStartArenaBout(p,level,BOARD),"call to sand");
        check(OathholdQuests.tryStartArenaBout(p,level,BOARD),"second call to sand");
        var all=challengers();
        check(all.size()==1,"expected one opponent "+all);
        other=all.getFirst();
        check(other.isNoAi() && other.getY()==170 && other.distanceTo(p)>5,"count on sand "+other);
        check(!other.hurtServer(level,level.damageSources().playerAttack(p),20),"hit before first bell");
        crowd(1);
    }

    private void begin(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();
        OathholdLaw.registerCityNow(level,0,169,0);
        p.setGameMode(GameType.SURVIVAL);
        p.setAttached(OathholdQuests.PROFILE,new OathholdQuests.AdventurerProfile(2000,0,Optional.empty()));
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.DIAMOND_AXE));
        send(67,1,0);
        check(OathholdQuests.acceptJob(p,BOARD,OathholdQuestRules.byId("arena_fallen_squire")),"accept");
        OathholdQuests.tryStartArenaBout(p,level,BOARD);
        check(challengers().isEmpty(),"bout started on street");
        send(0,17,0);
        OathholdQuests.tryStartArenaBout(p,level,BOARD);
        check(challengers().isEmpty(),"bout started in air");
        enter();
        OathholdQuests.abandonJob(p);
        check(challengers().isEmpty(),"abandon left fighter active");
        check(OathholdQuests.acceptJob(p,BOARD,OathholdQuestRules.byId("arena_fallen_squire")),"accept again");
        enter();
        send(55,1,0);
    }

    private void finishBout(int i,String job){
        check(!other.isNoAi() && other.isAlive() && other.getTarget()==p,"lost opponent "+job+" "+other.getTarget());
        var guest=FakePlayer.get(level);
        check(!TournamentRound.opponent(other,guest),"visitor eligible");
        check(!other.hurtServer(level,level.damageSources().playerAttack(guest),500.0F),"visitor stole victory");
        check(other.isAlive() && TournamentRound.opponent(other,p),"owner missing");
        var targets=OathboundCombat.targetsIn(level,other,p.position(),14);
        check(targets.size()==1 && targets.getFirst()==p,"area targets "+targets);
        for(var guard:level.getEntitiesOfClass(Mob.class,AREA,
            m->OathholdLaw.isKnightEntity(m) && !TournamentRound.duelist(m)))
            check(guard.getTarget()!=other && guard.getTarget()!=p,"guard joined tournament");
        other.setHealth(other.getMaxHealth()*.43F);
    }

    private void victory(int i,String job){
        crowd(2);
        // Strike from behind any raised shield. Keep normal player kill credit.
        other.setYRot((float)Math.toDegrees(Math.atan2(p.getX()-other.getX(),other.getZ()-p.getZ())));
        other.hurtServer(level,level.damageSources().playerAttack(p),8000);
        check(!other.isAlive(),"scripted victory "+job);
        var profile=OathholdQuests.profile(p);
        check(profile.activeJob().isEmpty() && profile.completedCount()==i+1,"completion "+profile);
        check(!OathholdLaw.isWanted(p),"sanctioned crime");
        crowd(3);
    }

    private void call(String job,int i){
        if(i==0)check(challengers().isEmpty(),"leaving the sand did not end the round");
        else check(OathholdQuests.acceptJob(p,BOARD,OathholdQuestRules.byId(job)),"accept "+job);
        p.setHealth(p.getMaxHealth());
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.RESISTANCE,400,3,false,false));
        enter();
    }

    private OathholdCitizen helper(Archetype role){
        var hosts=level.getEntitiesOfClass(OathholdCitizen.class,AREA,c->c.archetype()==role && !c.isTemporaryCrew());
        if(!hosts.isEmpty())return hosts.getFirst();
        var actor=OathholdContent.CITIZEN.create(level,EntitySpawnReason.COMMAND);
        actor.configure(role,-549,1,1,new BlockPos(-549,170,1),3);
        actor.snapTo(-548.5,170,1.5,90,0);
        level.addFreshEntity(actor);
        return actor;
    }

    private void ask(Archetype job){
        var actor=helper(job);
        p.setShiftKeyDown(true);
        actor.mobInteract(p,InteractionHand.MAIN_HAND);
        p.setShiftKeyDown(false);
    }

    private void benefits(){
        send(63,1,1);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        int before=p.getInventory().countItem(Items.GOLDEN_CARROT);
        ask(Archetype.BAKER_COOK);
        check(p.getInventory().countItem(Items.GOLDEN_CARROT)==before+3,"first lunch");
        // The baker can put lunch straight into our open hand.
        if(!p.getMainHandItem().isEmpty()){
            var inv=p.getInventory();
            int free=inv.getFreeSlot();
            check(free>=0,"room for lunch");
            inv.setItem(free,inv.setSelectedItem(ItemStack.EMPTY));
        }
        check(p.getMainHandItem().isEmpty(),"free hand");
        ask(Archetype.BAKER_COOK);
        check(p.getInventory().countItem(Items.GOLDEN_CARROT)==before+3,"one lunch");
        ask(Archetype.FISHMONGER_SAILOR);
        check(p.hasEffect(MobEffects.DOLPHINS_GRACE) && p.hasEffect(MobEffects.WATER_BREATHING),"breath");
        ask(Archetype.CLOTHIER_TAILOR);
        check(p.hasEffect(MobEffects.JUMP_BOOST) && p.hasEffect(MobEffects.SLOW_FALLING),"silk");
        ask(Archetype.PRIEST_CLERIC);
        check(p.hasEffect(MobEffects.ABSORPTION),"shield");
        ask(Archetype.BLACKSMITH);
        var tool=new ItemStack(Items.IRON_AXE);
        tool.setDamageValue(200);
        p.setItemInHand(InteractionHand.MAIN_HAND,tool);
        ask(Archetype.BLACKSMITH);
        int want=200-tool.getMaxDamage()/4;
        check(tool.getDamageValue()==want,"damaged tool "+tool.getDamageValue());
        ask(Archetype.BLACKSMITH);
        check(tool.getDamageValue()==want,"double repair");
    }

    @Override protected void record(){
        place("round",-721,-98,-534,98,c->{
            OathholdOuterLandmarks.build(c);
            OathholdPopulation.build(c);
        });
        view("ready",-596,4,13,-620,8,3);
        loaded(-612,0,0);
        world.getServer().runCommand("difficulty normal");
        server(this::begin);
        client.waitTicks(39);
        String[] bouts={"arena_fallen_squire","arena_halberdier","arena_blade_champion",
                        "arena_bastion","arena_banner_marshal"};
        for(int i=0;i<bouts.length;i++){
            int j=i;
            String id=bouts[i];
            server(()->call(id,j));
            aim(pos(-619,3,4),pos(-624,2,-1));
            shot(id);
            aim(pos(-612,17,34),pos(-612,16,40));
            shot("lean_"+i);
            client.waitTicks(37);
            server(()->finishBout(j,id));
            client.waitTicks(17);
            shot("gasp_"+i);
            server(()->victory(j,id));
            client.waitTicks(21);
            shot("cheer_"+i);
            client.waitTicks(14);
            shot("cheer_again_"+i);
            client.runOnClient(mc->mc.setCameraEntity(mc.player));
        }
        server(()->{
            benefits();
            var tool=p.getMainHandItem();
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            PaddockVisitTest.bags(p);
            PaddockVisitTest.wheels(p);
            PaddockVisitTest.claim(p,true);
            p.setItemInHand(InteractionHand.MAIN_HAND,tool);
            send(63,1,1);
            System.out.println("TOURNAMENT ROUND Five laurels earned Ink, a second choice was refused.");
        });
        System.out.println("TOURNAMENT ROUND 5 sanctioned victories, visitor refused, five favors, same-day repeat refused");
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(44);
            again.getServer().runOnServer(s->{
                p=s.getPlayerList().getPlayers().getFirst();
                level=s.overworld();
                check(Nosebag.winner(Nosebag.book(p)).equals("Ink"),"lost mount right");
                check(OathholdQuests.profile(p).completedCount()==5,"lost victories");
                var axe=p.getMainHandItem();
                check(axe.is(Items.IRON_AXE),"lost axe");
                int damage=axe.getDamageValue();
                ask(Archetype.BLACKSMITH);
                check(axe.getDamageValue()==damage,"reload refilled repair");
                check(challengers().isEmpty(),"old fighter returned");
            });
            again.getServer().runCommand("time add 24000");
            client.waitTicks(3);
            again.getServer().runOnServer(s->{
                var axe=p.getMainHandItem();
                ask(Archetype.BLACKSMITH);
                check(axe.getDamageValue()==200-2*(axe.getMaxDamage()/4),"day change");
            });
            System.out.println("TOURNAMENT ROUND reload and new day passed");
        }
    }
}
