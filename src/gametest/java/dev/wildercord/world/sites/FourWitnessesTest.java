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
