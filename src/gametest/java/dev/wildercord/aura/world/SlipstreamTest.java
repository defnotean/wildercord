package dev.wildercord.aura.world;

import dev.wildercord.aura.Aura;
import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.aura.BreathingMethods;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Let a Fallen Knight commit to his own overhead attack. The player
 * can move only after the knight fixes the blade's direction. */
public final class SlipstreamTest extends BuildingGallery {
    private FallenKnight knight;
    private final Wolf[] dogs=new Wolf[3];
    private long rest;
    private int xp;
    @Override protected int fieldOfView(){return 69;}
    @Override protected int delay(boolean first){return first?46:15;}
    private ServerPlayer player(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private void picture(String name){
        client.runOnClient(mc->mc.gui.hud.getChat().clearMessages(false));
        client.takeScreenshot(TestScreenshotOptions.of("slip_"+name).disableCounterPrefix());
    }
    private void pets(){
        var p=player();
        for(int i=0;i<3;i++){
            var a=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
            if(i!=2)a.tame(p);
            a.setNoAi(true);
            a.snapTo(p.getX()+(i==0?2.56:i==1?9.3:-2.8),p.getY(),p.getZ()+2.86,180,0);
            a.setHealth(4);
            check(level.addFreshEntity(a),"hound "+i);
            dogs[i]=a;
        }
    }
    private void stand(int knot){
        var p=player();
        p.setGameMode(GameType.SURVIVAL);
        if(knot!=0)GloveOutfit.dress(p,knot);
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.DIAMOND_SWORD));
        // Two different practice cells keep ordinary hit gain
        // independent of the first exchange's repetition penalty.
        var feet=pos(knot==SecondHand.BRASS?-7:4,0,0);
        p.teleportTo(level,feet.x,feet.y+.003,feet.z,Set.of(),0,7,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        p.getFoodData().setFoodLevel(13);
        p.setHealth(knot==0?20:8);
        // A new visitor has no breathing method and no aura pool.
        // Keep the first untrained for the contact control. Learn
        // Stone before testing the two returns, with space to heal.
        if(knot!=0)p.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("stone",AuraRules.GLOW,0,3,0));
        xp=p.totalExperience;
        knight=AuraWorld.FALLEN_KNIGHT.create(level,EntitySpawnReason.EVENT);
        knight.setRank(3);
        knight.setMethod(BreathingMethods.GALE);
        knight.holdPose(AuraFighter.DRAWN);
        knight.snapTo(feet.x,feet.y,feet.z+2.82,180,0);
        knight.setYHeadRot(180);
        knight.setYBodyRot(180);
        knight.setNoAi(true);
        knight.setPersistenceRequired();
        knight.nextSlashAt=Long.MAX_VALUE;
        check(level.addFreshEntity(knight),"knight");
    }
    private void start(){
        var p=player();
        knight.setNoAi(false);
        knight.setTarget(p);
        check(knight.crossing().open(p),"no swing");
        var f=knight.crossing().current();
        System.out.println("KNOT stroke "+f.cut+" "+f.contact+" "+f.finish+" from "+knight.position());
    }
    private void pass(int color){
        boolean counter=color!=0;
        var host=world.getServer();
        host.waitFor(s->level.getGameTime()>=SlippingSteel.ready(player()),310);
        server(()->stand(color));
        client.waitTicks(14);
        client.waitFor(mc->FerryKnot.book(mc.player).worn() && mc.player.onGround(),75);
        server(this::start);
        var road=knight.crossing();
        long hit=host.computeOnServer(s->road.start()+road.current().contact);
        long clear=host.computeOnServer(s->road.start()+road.current().finish);
        host.waitFor(s->level.getGameTime()>=hit-10,80);
        picture("lift_"+color);
        if(counter){
            host.waitFor(s->level.getGameTime()>=hit-6,26);
            var keys=client.getInput();
            keys.holdKey(o->o.keyRight);
            try{client.waitTicks(6);}finally{keys.releaseKey(o->o.keyRight);}
        }
        host.waitFor(s->level.getGameTime()>=clear+1,44);
        server(()->{
            var p=player();
            var knot=SlippingSteel.open(p);
            System.out.println("KNOT "+color+" struck "+road.struck()+" health "+p.getHealth()+" "+knot+
                " at "+p.position()+" against "+knight.position()+" now "+(level.getGameTime()-clear));
            check(road.struck()!=counter,"live blade "+color);
            knight.setNoAi(true);
            if(counter){
                check(knot!=null && knot.foe()==knight.getId() && knot.began()==clear && knot.color()==color,"missing counter");
                check(p.getHealth()==8 && p.distanceToSqr(knight)<9,"out of reach");
            }else{
                check(knot==null && p.getHealth()<20 && !FerryKnot.book(p).answered(),"taking a hit");
                knight.discard();
            }
        });
        if(!counter){client.waitTicks(26);return;}
        client.waitFor(mc->SlippingSteel.open(mc.player)!=null,22);
        client.runOnClient(mc->{
            var target=mc.level.getEntity(SlippingSteel.open(mc.player).foe());
            var d=target.position().add(0,target.getBbHeight()*.6,0).subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
        });
        client.waitTicks(7);
        picture("thread_"+color);
        server(()->{
            var p=player();
            if(color==SecondHand.BRASS)pets();
            double air=Aura.aura(p);
            double coat=Aura.coated(p)?AuraRules.COAT_COST:0;
            check(Aura.capacity(p)-air>=12,"room for breath");
            float before=knight.getHealth();
            p.attack(knight);
            System.out.println("KNOT return "+color+" enemy "+before+" / "+knight.getHealth()+" player "+p.getHealth()+
                " aura "+air+" / "+Aura.aura(p));
            check(before>knight.getHealth() && p.getHealth()==(color==SecondHand.BRASS?10:12),"wrong recovery");
            double returned=Aura.aura(p)-air+coat;
            int amount=color==SecondHand.BRASS?6:12;
            double strike=AuraRules.hitGain(before-knight.getHealth(),1,1,false);
            check(Math.abs(returned-strike-amount)<.002,"counter breath "+returned+" including "+strike+" for striking");
            check(SlippingSteel.open(p)==null && FerryKnot.book(p).answered() && p.totalExperience==xp,"one counter");
            rest=SlippingSteel.ready(p);
            check(rest==level.getGameTime()+240,"cooldown");
            if(color==SecondHand.BRASS)check(dogs[0].getHealth()==8 && dogs[1].getHealth()==4 && dogs[2].getHealth()==4,"crew");
        });
        client.waitFor(mc->SlippingSteel.open(mc.player)==null && FerryKnot.book(mc.player).answered(),55);
        picture("return_"+color);
        server(()->knight.discard());
    }
    @Override protected void record(){
        square("counter",18);
        view("yard",3.28,1.81,-3.17,0,1,1.34);
        server(()->GloveOutfit.dress(player(),SecondHand.RED));
        pass(0);pass(SecondHand.RED);pass(SecondHand.BRASS);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            client.waitFor(mc->mc.player!=null && FerryKnot.book(mc.player).answered(),458);
            opened.getServer().runOnServer(s->{
                level=s.overworld();
                var p=player();
                check(FerryKnot.book(p).tie()==SecondHand.BRASS && SlippingSteel.open(p)==null &&
                    SlippingSteel.ready(p)==rest,"restored");
                System.out.println("KNOT brass, hound, answer and rest held across restart");
            });
        }
    }
}
