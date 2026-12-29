package dev.wildercord.world.sites;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.aura.world.OathboundCombat;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** One real survival visitor under observation. Throw a screen across
 * the street, double back on the far side, settle a second charge and
 * check the bystander rule during an unrelated monster attack. */
public final class FourWitnessesTest extends BuildingGallery {
    private final List<Mob> line=new ArrayList<>();
    private List<Mob> following;
    private ServerPlayer visitor;
    private Vec3 seen;
    @Override protected int delay(boolean intro){return intro?20:2;}

    private void post(){
        for(var c:line)c.discard();
        line.clear();
        for(var kind:OathForm.House.values()){
            Mob knight=switch(kind){
                case BASTION->AuraWorld.OATHBOUND_BASTION.create(level,EntitySpawnReason.STRUCTURE);
                case CHAMPION->AuraWorld.OATHBOUND_BLADE_CHAMPION.create(level,EntitySpawnReason.STRUCTURE);
                case MARSHAL->AuraWorld.OATHBOUND_BANNER_MARSHAL.create(level,EntitySpawnReason.STRUCTURE);
                case FALCON->AuraWorld.OATHBOUND_HALBERDIER.create(level,EntitySpawnReason.STRUCTURE);
            };
            var p=pos((line.size()-1.5)*3,0,-4);
            knight.snapTo(p.x,p.y,p.z,0,0);
            knight.setYBodyRot(0);knight.setYHeadRot(0);
            knight.addTag(GuardDetail.CITY);
            knight.setPersistenceRequired();
            line.add(knight);
            check(level.addFreshEntity(knight),"post "+kind);
        }
    }
    private List<Mob> active(){
        return line.stream().filter(k->visitor.getUUID().equals(GuardDetail.subject(k))).toList();
    }
    private void step(int x,int z){
        var p=pos(x,0,z);
        visitor.teleportTo(level,p.x,p.y,p.z,Set.<Relative>of(),180,0,false);
    }
    private void charge(){
        OathholdLaw.recordCrime(visitor,OathholdLawRules.CrimeKind.ASSAULT);
        following=active();
        check(following.size()==2,"wrong squad size "+following.size());
        for(var m:line){
            check(m.getTarget()==null,"a warrant provoked violence");
            var report=Life.history(m).last(visitor.getUUID(),LifeHistory.Event.REPORTED);
            check(following.contains(m)==(report!=null),"knowledge leaked");
        }
    }
    private void screen(boolean shut){
        for(int x=-14;x<=14;x++)for(int y=0;y<4;y++)
            level.setBlock(BlockPos.containing(pos(x,y,4)),(shut?Blocks.BRICKS:Blocks.AIR).defaultBlockState(),2);
    }

    private void snap(String name){
        client.runOnClient(c->c.gui.toastManager().clear());
        client.takeScreenshot(net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions
            .of("witness_"+name).disableCounterPrefix());
    }
    private Mob witness,replacement;
    private OathholdCitizen buyer,watchman;
    private double range;
    private void swordInACrowd(){
        server(()->{
            for(var m:line)m.discard();
            line.clear();
            step(0,3);
            visitor.setSprinting(false);
            visitor.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_SWORD));
        });
        client.waitTicks(32);
        server(()->{
            var danger=EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND);
            var at=pos(0,0,1.29);
            danger.snapTo(at.x,at.y,at.z,0,0);
            danger.setNoAi(true);
            check(level.addFreshEntity(danger),"attacker missing");
            buyer=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
            at=pos(.84,0,1.39);
            buyer.configure(OathholdCitizenRules.Archetype.TOWNSFOLK,2042,14,3,BlockPos.containing(at),6);
            buyer.snapTo(at.x,at.y,at.z,0,0);
            buyer.setNoAi(true);
            check(level.addFreshEntity(buyer),"buyer missing");
            danger.setTarget(visitor);
            visitor.attack(danger);
            check(danger.getHealth()<danger.getMaxHealth(),"rescue stroke missed");
            check(buyer.getHealth()<buyer.getMaxHealth(),"sweep did not touch buyer");
            check(!OathholdLaw.isWanted(visitor),"light collateral contact became a charge");
            check(Life.history(buyer).memories().stream().anyMatch(m->m.other().equals(visitor.getUUID())
                && m.subject().equals("crowded_cut")),"no personal warning");
            danger.discard();
            visitor.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        });
        client.waitTicks(21);
        snap("warning");
        server(()->{
            var at=pos(2,0,-4);
            watchman=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
            watchman.configure(OathholdCitizenRules.Archetype.CITY_WATCHMAN,2058,14,3,BlockPos.containing(at),6);
            watchman.snapTo(at.x,at.y,at.z,0,0);
            check(level.addFreshEntity(watchman),"watchman");
            range=watchman.distanceTo(visitor);
            hp=visitor.getHealth();
            visitor.attack(buyer);
            check(OathholdLaw.bountyOf(visitor)==OathholdLawRules.CrimeKind.ASSAULT.bountyEmeralds,
                "direct attack escaped the charge or counted twice");
            check(visitor.getUUID().equals(GuardDetail.subject(watchman)),"watchman missed the assault");
        });
        client.waitTicks(24);
        snap("watchman");
        server(()->{
            check(watchman.distanceTo(visitor)<range-.74 && visitor.getUUID().equals(GuardDetail.subject(watchman)),
                "watchman did not approach a witnessed assault");
            check(watchman.guardCue()==0 && watchman.getTarget()==null && visitor.getHealth()>=hp,
                "a charge became a halberd attack");
            visitor.getInventory().add(new ItemStack(Items.EMERALD,OathholdLaw.bountyOf(visitor)));
            check(OathholdLaw.tryPayFine(visitor) && GuardDetail.subject(watchman)==null,"watchman ignored the fine");
            check(Life.history(watchman).last(visitor.getUUID(),LifeHistory.Event.PARDON)!=null,"missing pardon");
            buyer.discard();
            watchman.discard();
            System.out.println("DETAIL sword sweep warning, direct attack charged, watchman closed without violence");
        });
    }
    private Mob spare(double x,double z){
        Mob m=AuraWorld.OATHBOUND_HALBERDIER.create(level,EntitySpawnReason.STRUCTURE);
        var at=pos(x,0,z);
        m.snapTo(at.x,at.y,at.z,0,0);
        m.addTag(GuardDetail.CITY);
        m.setPersistenceRequired();
        check(level.addFreshEntity(m),"reserve");
        line.add(m);
        return m;
    }
    private void lostOfficer(){
        server(()->{
            step(0,9);
            spare(-2,-3);spare(2,-3);
            var damage=BlockPos.containing(pos(0,0,6));
            screen(true);
            check(!OathholdJustice.witnessedByGuard(level,visitor,damage,false),"a noise named an unseen suspect");
            screen(false);
            check(OathholdJustice.witnessedByGuard(level,visitor,damage,false),"open street lacked witnesses");
            var slab=Blocks.BRICKS.defaultBlockState();
            level.setBlock(damage,slab,2);
            level.setBlock(damage,Blocks.AIR.defaultBlockState(),2);
            OathholdJustice.onCityDamaged(level,visitor,damage,List.of(new OathholdJustice.SavedBlock(damage,slab)),false);
            check(active().size()==2 && OathholdJustice.isPersecuted(visitor),"missing structural detail");
            // A third officer arrives late, standing right beside the
            // visitor. Proximity is neither a report nor an arrest order.
            spare(-1.5,8.5);
            visitor.setHealth(2);
        });
        client.waitTicks(4);
        server(()->{
            check(!OathholdJustice.isImprisoned(visitor) && active().size()==2,"uninformed bystander arrested visitor");
            visitor.setHealth(visitor.getMaxHealth());
            line.get(2).discard();
            line.remove(2);
            witness=line.getFirst();
            line.remove(1).discard();
            replacement=spare(1.85,-2);
            check(active().size()==1,"missing post did not open");
        });
        client.waitTicks(23);
        server(()->{
            check(active().size()==2 && active().contains(replacement),"visible relief did not join");
            var note=Life.history(replacement).last(visitor.getUUID(),LifeHistory.Event.REPORTED);
            check(note!=null && note.subject().equals("watch_relay") && note.witness().equals(witness.getUUID()),
                "late arrival was treated as an eyewitness");
            int fine=OathholdLaw.bountyOf(visitor);
            visitor.getInventory().add(new ItemStack(Items.EMERALD,fine));
            check(OathholdLaw.tryPayFine(visitor),"payment failed");
            check(active().isEmpty() && !OathholdLaw.isWanted(visitor) && !OathholdJustice.isPersecuted(visitor),
                "paid charge still active");
            for(var officer:line)check(Life.history(officer).last(visitor.getUUID(),LifeHistory.Event.PARDON)!=null,
                "officer missed pardon");
        });
        client.waitTicks(21);
        snap("settled");
        server(()->{
            check(active().isEmpty() && !OathholdJustice.isImprisoned(visitor),"paid charge reopened");
            System.out.println("DETAIL obscured damage, unseen bystander, source of replacement report and payment checked");
        });
    }
    private Mob bystanderThreat;
    private float hp;
    private boolean contact;
    @Override protected void record(){
        square("witness",26);
        world.getServer().runCommand("difficulty normal");
        view("street",0,1.65,10,0,1.6,-4);
        server(()->{
            visitor=level.getServer().getPlayerList().getPlayers().getFirst();
            visitor.setGameMode(GameType.SURVIVAL);
            step(0,10);
            post();
            charge();
        });
        client.waitTicks(16);
        snap("approach");
        server(()->{
            check(active().size()==2,"more officers abandoned their stations");
            check(following.stream().allMatch(c->c.getZ()>-3.1),"failed to close the distance");
            seen=visitor.position();
            screen(true);
            step(11,10);
        });
        client.waitTicks(27);
        server(()->{
            check(active().size()==2,"did not search");
            for(var m:following){
                var known=GuardDetail.mark(m);
                check(known!=null && known.distanceTo(seen)<.4,"tracking an unseen player "+known+" expected "+seen);
                check(m.getTarget()==null && !m.hasLineOfSight(visitor),"through-wall targeting");
            }
        });
        client.waitTicks(59);
        server(()->{
            check(active().isEmpty(),"cold trail still active");
            check(OathholdLaw.isWanted(visitor),"search timeout forgave an unpaid fine");
            screen(false);
            step(0,10);
        });
        client.waitTicks(23);
        server(()->{
            check(active().isEmpty(),"resume without a report");
            OathholdLaw.clearCrime(visitor,true);
            post();charge();
            OathholdLaw.clearCrime(visitor,true);
            check(active().isEmpty() && !OathholdLaw.isWanted(visitor),"pardon did not dissolve detail");
            for(var m:following)
                check(Life.history(m).last(visitor.getUUID(),LifeHistory.Event.PARDON)!=null,"forgot the pardon");
            System.out.println("DETAIL 4 witnesses 2 assigned 2 stayed 76 ticks search, warrant retained until cleared");
        });
        client.waitTicks(16);
        snap("pardon");
        swordInACrowd();
        lostOfficer();
        server(()->{
            for(var knight:line)knight.discard();
            line.clear();
            step(0,2);
            hp=visitor.getHealth();
            bystanderThreat=EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND);
            var p=pos(0,0,1);
            bystanderThreat.snapTo(p.x,p.y,p.z,180,0);
            bystanderThreat.setNoAi(true);
            bystanderThreat.setTarget(visitor);
            check(level.addFreshEntity(bystanderThreat),"husk");
            post();
            for(var m:line){
                m.setTarget(bystanderThreat);
                var targets=OathboundCombat.targetsIn(level,m,m.position(),10);
                check(targets.size()==1 && targets.getFirst()==bystanderThreat,"unrelated visitor admitted "+m);
            }
            for(int i=1;i<line.size();i++)line.get(i).discard();
            var guard=line.getFirst();
            p=pos(0,0,-.43);
            guard.snapTo(p.x,p.y,p.z,0,0);
        });
        for(int i=0;i<94 && !contact;i++){
            client.waitTicks(1);
            server(()->{
                check(visitor.getHealth()>=hp,"bystander hurt");
                contact=bystanderThreat.getHealth()<bystanderThreat.getMaxHealth();
            });
        }
        snap("behind_the_target");
        server(()->{
            check(contact,"no attack landed");
            System.out.println("DETAIL visitor behind target "+hp+" -> "+visitor.getHealth()
                +", husk "+bystanderThreat.getMaxHealth()+" -> "+bystanderThreat.getHealth());
        });
    }
}
