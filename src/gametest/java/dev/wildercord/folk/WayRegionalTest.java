package dev.wildercord.folk;

import dev.wildercord.content.WildercordItems;
import dev.wildercord.ocean.OceanEntities;
import dev.wildercord.ocean.OceanRules.MerchantProfession;
import dev.wildercord.town.Town;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.wildlife.SakuraVillager;
import dev.wildercord.wildlife.ShrineCatContent;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.WayFavor.Phase.*;
import static dev.wildercord.folk.WayRole.*;

/** All 17 actual entity paths with working AI. Control only the test
 * guest, floor, workstations and clock, never the merchants' offers. */
public final class WayRegionalTest extends BuildingGallery {
    private final EnumMap<WayRole,Mob> people=new EnumMap<>(WayRole.class);
    private int sales,gifts;
    private boolean ready,shared;
    private Mob washhouse;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    @Override protected int fieldOfView(){return 64;}

    private static Block station(WayRole job){
        return switch(job){
            case COOK -> Blocks.SMOKER;
            case STABLEMASTER,CARAVANEER -> Blocks.HAY_BLOCK;
            case EMISSARY -> Blocks.LECTERN;
            case REEDKEEPER,KOI_FISHER -> Blocks.BARREL;
            case CAIRNKEEPER -> Blocks.STONECUTTER;
            case KILNKEEPER -> Blocks.FURNACE;
            case BELOWKEEPER -> Blocks.NOTE_BLOCK;
            case TEA_MASTER,HOSTESS -> Blocks.CAULDRON;
            case MAIDEN -> Blocks.LANTERN;
            case LANTERN_MAKER -> Blocks.LOOM;
            case SWORDSMITH -> Blocks.ANVIL;
            case PEARL_JEWELER -> Blocks.SEA_LANTERN;
            case ABYSSAL_CARTOGRAPHER -> Blocks.CARTOGRAPHY_TABLE;
            case KELP_ALCHEMIST -> Blocks.BREWING_STAND;
        };
    }

    private Mob place(WayRole job,Vec3 at){
        Mob actor;
        if(job.inn() || job==CARAVANEER){
            var keeper=Town.KEEPER.create(level,EntitySpawnReason.STRUCTURE);
            keeper.setRole(WayfarerKeeper.Role.valueOf(job.name()));
            actor=keeper;
        }else if(job.spring()){
            var host=ShrineCatContent.SAKURA_VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
            host.configure(job.ordinal()-TEA_MASTER.ordinal());
            actor=host;
        }else if(job.coast()){
            var host=OceanEntities.BRINE_MERCHANT.create(level,EntitySpawnReason.STRUCTURE);
            host.setMerchantProfession(MerchantProfession.valueOf(job.name()));
            actor=host;
        }else{
            var worker=EntityTypes.VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
            worker.addTag("wildercord.site_resident");
            worker.addTag(LocalFolk.valueOf(job.name()).tag);
            worker.setVillagerData(worker.getVillagerData().withProfession(level.registryAccess(),
                    VillagerProfession.FARMER).withLevel(2));
            worker.setVillagerXp(10);
            actor=worker;
        }
        actor.snapTo(at.x,at.y,at.z,0,0);
        actor.setPersistenceRequired();
        check(level.addFreshEntity(actor),"spawn "+job);
        check(WayRole.of(actor)==job && RoadVoice.find(actor).work()==RoadBook.job(job.id),"identity "+job);
        return actor;
    }

    private void watch(Mob host){
        var p=user();
        var at=host.position().add(0,0,2.45);
        if(!level.noCollision(p,p.getBoundingBox().move(at.subtract(p.position()))))
            at=host.position().add(1.6,0,1.6);
        var look=host.position().subtract(at);
        p.teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),
            (float)Math.toDegrees(Math.atan2(-look.x,look.z)),12,false);
        check(RoadCompany.near(p,host),"no line of sight "+host.position());
    }

    private void trade(WayRole job,Mob m){
        var p=user();
        check(WayVendor.last(m,job,p)==null,"imaginary receipt "+job);
        if(m instanceof SakuraVillager sakura){
            var reward=switch(job){
                case TEA_MASTER -> ShrineCatContent.CAT_BELL_CHARM;
                case MAIDEN -> Items.COOKED_SALMON;
                case SWORDSMITH -> WildercordItems.BLANK_RUNE;
                case LANTERN_MAKER -> Items.LANTERN;
                case HOSTESS -> Items.GOLDEN_CARROT;
                default -> Items.SALMON;
            };
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.EMERALD,2));
            sakura.mobInteract(p,InteractionHand.MAIN_HAND);
            int wanted=job==TEA_MASTER?1:job==HOSTESS?3:4;
            var note=WayVendor.last(sakura,job,p);
            check(p.getInventory().countItem(Items.EMERALD)==1 && p.getInventory().countItem(reward)==wanted
                    && note!=null && note.kind().equals("gift") && note.item()==reward,
                "wrong spring exchange "+job+" "+note);
            gifts++;
            return;
        }
        var merchant=(AbstractVillager)m;
        merchant.interact(p,InteractionHand.MAIN_HAND,Vec3.ZERO);
        check(merchant.isTrading() && p.containerMenu instanceof MerchantMenu,"no menu "+job);
        var menu=(MerchantMenu)p.containerMenu;
        int row=-1;
        for(int i=0;i<merchant.getOffers().size();i++){
            var option=merchant.getOffers().get(i);
            if(!option.isOutOfStock() && option.getCostB().isEmpty() && !option.getCostA().isEmpty()
                    && option.getResult().getItem()!=option.getCostA().getItem()){
                row=i;
                break;
            }
        }
        check(row>=0,"no simple trade "+job);
        var offer=merchant.getOffers().get(row);
        int before=offer.getUses();
        var cost=offer.getCostA().copy();
        var output=offer.getResult().copy();
        p.getInventory().setItem(5,cost.copy());
        menu.setSelectionHint(row);
        menu.tryMoveItems(row);
        check(!menu.quickMoveStack(p,2).isEmpty(),"purchase "+job+" "+offer);
        p.closeContainer();
        var receipt=WayVendor.last(m,job,p);
        var signed=output.is(Items.EMERALD)?cost:output;
        check(receipt!=null && receipt.item()==signed.getItem() && offer.getUses()==before+1
                && p.getInventory().countItem(output.getItem())==output.getCount()
                && p.getInventory().countItem(cost.getItem())==0,
            "paid exchange "+job+" "+receipt+" "+cost+" to "+output);
        var history=Life.history(m);
        WayVendor.traded(merchant,offer);
        check(history==Life.history(m),"closed menu touched a sale");
        sales++;
    }

    private void supply(WayRole job,Mob actor){
        var p=user();
        var bag=p.getInventory();
        bag.clearContent();
        if(job==CARAVANEER)
            check(WayLife.choose(actor,job,p,PROMISED).equals("departing"),"an impossible caravan promise");
        if(job==REEDKEEPER){
            check(WayLife.choose(actor,job,p,PROMISED).equals("promised"),"missed appointment");
            return;
        }
        var special=new ItemStack(job.supply);
        special.set(DataComponents.CUSTOM_NAME,Component.literal("Keepsake"));
        bag.setItem(3,special);
        check(WayLife.choose(actor,job,p,SUPPLIED).equals("missing") && !special.isEmpty()
                && WayLife.stored(actor)==null,"valuables consumed "+job);
        bag.setItem(5,new ItemStack(job.supply,2));
        check(WayLife.choose(actor,job,p,SUPPLIED).equals("received"),"supply "+job);
        check(WayLife.choose(actor,job,p,SUPPLIED).equals("changed"),"duplicate payment "+job);
        var held=WayLife.stored(actor);
        check(held!=null && held.is(job.supply) && held.getCount()==1
                && special.getCount()==1 && bag.getItem(5).getCount()==1,"wrong inventory "+job);
    }

    @Override protected void record(){
        square("working posts",27);
        time(3770);
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            for(var job:ALL){
                var at=pos(-16+4*(job.ordinal()%9),0,job.ordinal()<9?-2:6);
                level.setBlock(BlockPos.containing(at).north(),station(job).defaultBlockState(),3);
                people.put(job,place(job,at));
            }
            for(var job:ALL){
                var m=people.get(job);
                watch(m);
                user().getInventory().clearContent();
                trade(job,m);
                supply(job,m);
                var voice=new WayVoice(m,job,user());
                var menu=voice.page(WayVoice.VISIT);
                check(menu.menu().size()<=6 && menu.menu().stream().anyMatch(c->c.text().equals(
                        RoadCompany.text("way.sale"))),"personal menu "+job+" "+menu);
            }
            check(sales==11 && gifts==6 && RoadBook.of(user()).equals(RoadBook.EMPTY),"trade count");
            // The first hostess has an empty pot, so she must walk to
            // a free face of the fisher's barrel. A second hostess can
            // work from the full basin beside her own door.
            var at=pos(-20,0,9);
            level.setBlock(BlockPos.containing(at).north(),Blocks.WATER_CAULDRON.defaultBlockState(),3);
            washhouse=place(HOSTESS,at);
            watch(washhouse);
            supply(HOSTESS,washhouse);
            watch(people.get(TEA_MASTER));
        });
        client.waitTicks(39);
        client.takeScreenshot(TestScreenshotOptions.of("way_tea_work").disableCounterPrefix());
        server(()->{
            var potter=people.get(KILNKEEPER);
            var floor=WayLife.home(potter,level);
            var tool=floor.north();
            check(level.getBlockState(tool).is(Blocks.FURNACE),"no kiln");
            check(WayLife.working(potter)<0 || new WayStation(floor,tool,0).arrived(potter.position()),
                "working while off the floor "+potter.position());
        });
        // A customer takes the cairnkeeper away from her stonecutter.
        // No work may accrue while speaking, or pass to a different order.
        final int[] before={0};
        for(int i=0;i<74 && before[0]<16;i++){
            server(()->before[0]=WayLife.worked(people.get(CAIRNKEEPER)));
            if(before[0]<16)client.waitTicks(3);
        }
        server(()->{
            check(before[0]>=16 && before[0]<105,"could not start shift "+before[0]);
            var actor=people.get(CAIRNKEEPER);
            WayLife.listen(actor,user(),false);
            check(WayLife.home(actor,level).closerToCenterThan(actor.position(),1.5),"began beside the bench");
            before[0]=WayLife.worked(actor);
        });
        client.waitTicks(19);
        server(()->{
            var actor=people.get(CAIRNKEEPER);
            check(WayLife.working(actor)<0 && WayLife.worked(actor)==before[0]
                && WayLife.stored(actor)!=null,"made progress during a visit");
            check(WayLife.home(actor,level).closerToCenterThan(actor.position(),1.5),"walked off during the visit");
            WayLife.listen(actor,user(),true);
            System.out.println("WAY paused at "+before[0]+" with material retained");
        });
        for(int i=0;i<130 && !ready;i++){
            server(()->{
                var host=people.get(HOSTESS);
                var fish=people.get(KOI_FISHER);
                var barrel=WayLife.home(fish,level).north();
                long now=level.getGameTime();
                var side=WayLife.claimed(host,now);
                var other=WayLife.claimed(fish,now);
                if(side!=null && other!=null)check(!side.equals(other),"claimed one face "+side);
                if(WayLife.worked(host)>0 && WayLife.stored(host)!=null && WayLife.working(host)>=0
                        && side!=null && new WayStation(side,barrel,0).inReach(host.position()))shared=true;
                ready=WayLife.mine(washhouse,HOSTESS,user()).phase()==READY &&
                        people.entrySet().stream().allMatch(e->e.getKey()==REEDKEEPER
                                || WayLife.mine(e.getValue(),e.getKey(),user()).phase()==READY);
            });
            if(!ready)client.waitTicks(5);
        }
        server(()->{
            int notices=0;
            var p=user();
            for(var job:ALL){
                var m=people.get(job);
                check(level.getEntity(m.getUUID())==m && WayLife.stored(m)==null,"unworked "+job+" "+m.position()+" clock "+WayLife.working(m)+
                    " work "+WayLife.worked(m)+" home "+WayLife.home(m,level)+" shift "+WayLife.current(m,job)+" order "+WayLife.mine(m,job,p));
                var status=WayLife.mine(m,job,p);
                check(status.phase()==(job==REEDKEEPER?PROMISED:READY),"work status "+job+" "+status);
                if(Life.history(m).last(Life.identity(p),LifeHistory.Event.INVITED)!=null)notices++;
            }
            check(shared,"the empty-pot hostess never reached the barrel");
            check(WayLife.mine(washhouse,HOSTESS,p).phase()==READY && WayLife.stored(washhouse)==null,
                    "the washhouse order was abandoned");
            check(notices<=1,"a crowd asked at once "+notices);
        });
        world.getServer().runCommand("time add 36000");
        client.waitTicks(14);
        server(()->{
            var reed=people.get(REEDKEEPER);
            var p=user();
            watch(reed);
            check(WayLife.mine(reed,REEDKEEPER,p).phase()==MISSED,"overdue pledge");
            check(WayLife.choose(reed,REEDKEEPER,p,CLOSED).equals("repaired"),"make amends");
            check(Life.history(reed).last(Life.identity(p),LifeHistory.Event.FORGOT)!=null
                    && Life.history(reed).last(Life.identity(p),LifeHistory.Event.APOLOGY)!=null,"lost apology");
            check(RoadBook.of(p).equals(RoadBook.EMPTY),"personal task altered mail");
        });
        System.out.println("WAY REGIONAL 17 trades, 18 workers, "+sales+" real sales, "+gifts+
                " direct gifts, protected possessions, 17 physical jobs, 1 missed deadline and apology");
    }
}
