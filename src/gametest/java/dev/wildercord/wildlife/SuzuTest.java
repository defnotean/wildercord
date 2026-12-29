package dev.wildercord.wildlife;

import com.mojang.authlib.GameProfile;
import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Temperament;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.RETURN;
import static dev.wildercord.folk.LifeHistory.Event.SHARED;
import static dev.wildercord.wildlife.ShrineCatRules.Variant;
import static dev.wildercord.wildlife.ShrineCatRules.Variant.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

/** All four normal Sakura Village tame paths and player responses.
 * Two sessions bracket a genuine death. One simulated former keeper
 * tests transfers, and is never treated as a second connected client. */
public final class SuzuTest extends BuildingGallery {
    private ServerPlayer p;
    private UUID owner,fallen;
    private int patience;
    private final EnumMap<Variant,ShrineCat> cats=new EnumMap<>(Variant.class);
    private static final class Visitor extends FakePlayer {
        Visitor(ServerLevel l){super(l,new GameProfile(new UUID(914521,202310),"Visitor"));}
    }
    private void stand(double x,double z,float pitch){
        p.teleportTo(level,x,169,z,Set.of(),180,pitch,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private static double x(Variant v){return .5+v.id*7;}
    private static ItemStack bell(){return new ItemStack(ShrineCatContent.CAT_BELL_CHARM);}
    private void porch(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();
        owner=p.getUUID();p.setGameMode(GameType.SURVIVAL);
        for(int x=-19;x<=25;x++)for(int z=-5;z<=6;z++){
            var at=new BlockPos(x,168,z);
            level.setBlock(at,Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
            for(int y=1;y<5;y++)level.setBlock(at.above(y),Blocks.AIR.defaultBlockState(),2);
            if(z==-4 && x%3==0)level.setBlock(at.above(),Blocks.FLOWERING_AZALEA.defaultBlockState(),2);
        }
        // Isolated pier with no adjacent ground. A tempting neighbouring
        // magma block and a blocked cell must not enable a recall.
        for(int x=30;x<=38;x++)for(int z=-4;z<=4;z++)for(int y=165;y<=173;y++)
            level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        level.setBlock(new BlockPos(34,168,0),Blocks.STONE.defaultBlockState(),2);
        level.setBlock(new BlockPos(35,168,0),Blocks.MAGMA_BLOCK.defaultBlockState(),2);
        for(int y=168;y<173;y++)level.setBlock(new BlockPos(34,y,-1),Blocks.STONE.defaultBlockState(),2);
        stand(.5,2.5,27);
    }
    private void tame(Variant v){
        stand(x(v),2.5,29);
        var cat=ShrineCatContent.SHRINE_CAT.create(level,EntitySpawnReason.STRUCTURE);
        cat.snapTo(x(v),169,.5,0,0);
        cat.configureVillage(v,cat.blockPosition());
        check(level.addFreshEntity(cat),"resident "+v);
        p.setItemInHand(MAIN_HAND,bell());
        cat.mobInteract(p,MAIN_HAND);
        check(cat.isOwnedBy(p) && cat.isTame() && Life.history(cat).last(owner,SHARED)!=null,"tame "+v);
        p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
        p.setShiftKeyDown(v==ODIE);
        try{cat.mobInteract(p,MAIN_HAND);}finally{p.setShiftKeyDown(false);}
        check(cat.isOrderedToSit() && cat.isLoafing()==(v==ODIE),"order "+v);
        cats.put(v,cat);
    }
    private void transfer(){
        var visitor=new Visitor(level);var cat=cats.get(YUKI);
        var journal=ShrineCatJournal.of(level.getServer());
        var before=Life.identity(cat);
        cat.setOwner(visitor);
        check(journal.get(owner,YUKI)==null && ShrineCatJournal.liveCat(owner,YUKI)==null,"old claim");
        check(ShrineCatJournal.liveCat(visitor.getUUID(),YUKI)==cat,"new claim");
        var was=cat.position();
        p.setItemInHand(MAIN_HAND,bell());
        p.setShiftKeyDown(true);
        try{p.getMainHandItem().use(level,p,MAIN_HAND);}finally{p.setShiftKeyDown(false);}
        check(cat.isOrderedToSit() && was.equals(cat.position()),"former keeper displaced the cat");
        cat.setOwnerReference(EntityReference.of(p));
        check(cat.isOwnedBy(p) && journal.get(visitor.getUUID(),YUKI)==null,"return transfer");
        check(Life.identity(cat).equals(before) && Life.history(cat).last(owner,SHARED)!=null,"forgot first friend");
    }
    private static boolean welcome(ShrineCat cat,boolean answer){
        return cat.welcome()>0 && ((cat.welcome()&4)!=0)==answer;
    }
    private void shot(String mark){
        client.takeScreenshot(TestScreenshotOptions.of("suzu_"+mark).disableCounterPrefix());
    }
    private void circle(ShrineCat cat){
        var key=client.getInput();
        var centre=world.getServer().computeOnServer(s->cat.position());
        try{
            key.holdKey(o->o.keyRight);
            for(int tick=0;tick<49;tick++){
                client.runOnClient(mc->{
                    var d=centre.subtract(mc.player.position());
                    mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
                    mc.player.setXRot((float)Math.toDegrees(Math.atan2(.94,d.horizontalDistance())));
                });
                client.waitTicks(1);
                if(world.getServer().computeOnServer(s->welcome(cat,true)))return;
            }
        }finally{key.releaseKey(o->o.keyRight);}
    }
    private void greet(Variant v){
        var cat=cats.get(v);
        server(()->{
            p.setItemInHand(MAIN_HAND,v==FREYA?bell():ItemStack.EMPTY);
            stand(x(v),2.21,30);
        });
        world.getServer().waitFor(s->welcome(cat,false),95);
        client.waitFor(mc->mc.level.getEntity(cat.getId()) instanceof ShrineCat animal &&
            animal.welcome()>0 && animal.isInSittingPose(),61);
        client.waitTicks(5);
        shot(v.key+"_request");
        var key=client.getInput();
        if(v==ODIE)key.holdKey(o->o.keyShift);
        try{
            if(v==KURO)circle(cat);
            if(v==FREYA)server(()->p.getMainHandItem().use(level,p,MAIN_HAND));
            world.getServer().waitFor(s->welcome(cat,true),126);
            client.waitFor(mc->mc.level.getEntity(cat.getId()) instanceof ShrineCat animal && welcome(animal,true),38);
            client.waitTicks(11);
            shot(v.key+"_answer");
        }finally{if(v==ODIE)key.releaseKey(o->o.keyShift);}
        server(()->{
            var story=Life.history(cat).last(owner,RETURN);
            check(story!=null && story.subject().equals("suzu.welcome."+v.key),"answer "+v);
            check(Life.history(p).last(Life.identity(cat),RETURN)!=null,"visitor forgot "+v);
            check(cat.isOrderedToSit() && cat.isLoafing()==(v==ODIE),"broke rest "+v);
            System.out.println("SUZU "+v+" "+Life.identity(cat)+" "+story);
        });
    }
    private void blocked(){
        var freya=cats.get(FREYA);
        var at=freya.position();
        p.setItemInHand(MAIN_HAND,bell());
        p.setShiftKeyDown(true);
        try{p.getMainHandItem().use(level,p,MAIN_HAND);}finally{p.setShiftKeyDown(false);}
        check(at.equals(freya.position()) && freya.isOrderedToSit(),"unsafe recall");
        fallen=freya.getUUID();patience=Life.trait(freya,Temperament.Trait.PATIENCE);
        freya.hurtServer(level,level.damageSources().genericKill(),1000F);
        var journal=ShrineCatJournal.of(level.getServer());
        var last=journal.get(owner,FREYA);
        check(!freya.isAlive() && last.retired() && last.memory().isPresent(),"retired without a story");
        p.getMainHandItem().use(level,p,MAIN_HAND);
        check(last.equals(journal.get(owner,FREYA)) && ShrineCatJournal.liveCat(owner,FREYA)==null,
            "unsafe recovery consumed the record");
    }
    @Override protected void record(){
        server(this::porch);
        world.getServer().waitFor(s->p.onGround() && !p.isInvisible(),111);
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        server(()->{tame(YUKI);stand(-15.5,2.5,4);transfer();});
        client.waitTicks(8);
        server(()->{tame(ODIE);tame(FREYA);tame(KURO);stand(-15.5,2.5,4);});
        client.waitTicks(224);
        for(var v:values())greet(v);
        server(()->stand(34.5,.5,13));
        world.getServer().waitFor(s->p.onGround(),92);
        server(this::blocked);
        client.waitTicks(29);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            var server=again.getServer();
            server.waitFor(s->s.getPlayerList().getPlayer(owner)!=null && s.overworld().getEntity(cats.get(YUKI).getUUID())!=null,498);
            server.runOnServer(s->{
                level=s.overworld();p=s.getPlayerList().getPlayer(owner);
                check(ShrineCatJournal.of(s).get(owner,FREYA).retired(),"lost waiting cat");
                stand(14.5,2.5,27);
            });
            server.waitFor(s->p.onGround(),116);
            server.runOnServer(s->{
                p.setItemInHand(MAIN_HAND,bell());
                p.getMainHandItem().use(level,p,MAIN_HAND);
                var next=ShrineCatJournal.liveCat(owner,FREYA);
                check(next!=null && !next.getUUID().equals(fallen) && Life.identity(next).equals(fallen),"body or individual");
                check(next.isOwnedBy(p) && Life.trait(next,Temperament.Trait.PATIENCE)==patience,"temperament");
                check(Life.history(next).last(owner,SHARED)!=null && Life.history(p).last(fallen,RETURN)!=null,"lost shared life");
                check(Everyday.ground(next).keeper().equals(owner),"keeper mismatch");
                check(level.noCollision(next,next.getBoundingBox()) && next.distanceToSqr(p)<=16,"unsafe reunion");
                p.getMainHandItem().use(level,p,MAIN_HAND);
                check(ShrineCatJournal.liveCat(owner,FREYA)==next && level.getEntitiesOfClass(ShrineCat.class,
                    p.getBoundingBox().inflate(20),m->m.isAlive() && m.variant()==FREYA).size()==1,"duplicate after recovery");
                var d=next.getEyePosition().subtract(p.getEyePosition());
                p.teleportTo(level,p.getX(),p.getY(),p.getZ(),Set.of(),
                    (float)Math.toDegrees(Math.atan2(-d.x,d.z)),
                    (float)Math.toDegrees(-Math.atan2(d.y,d.horizontalDistance())),false);
                System.out.println("SUZU retired "+fallen+" new body "+next.getUUID()+" remembered "+Life.identity(next));
            });
            client.waitTicks(13);
            shot("rejoined");
        }
    }
}
