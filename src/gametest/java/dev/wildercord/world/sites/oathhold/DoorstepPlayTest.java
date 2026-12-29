package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static dev.wildercord.world.sites.oathhold.TwoLoaves.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;

/** Two real addresses and a measured kitchen route. The fixture chooses
 * personalities and calendar slots before the first visit. Both walks
 * and all turns use production goals. Only the observer changes camera. */
public class DoorstepPlayTest extends CrewWalkTest {
    protected OathholdCitizen baker,tenant;
    protected UUID courier,resident,sponsor;
    private int visit,returnAt;
    private static final int X=652,Z=-949,U=643,V=-943;
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?45:12;}

    private CityHours.Rhythm hours(CivicRoads.Home h,UUID id){
        return CityHours.make(h,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
            Temperament.innate(id,SOCIABILITY),false,false);
    }
    private void choosePair(){
        var out=CivicRoads.find(X,1,Z,Archetype.BAKER_COOK);
        var home=CivicRoads.find(U,1,V,Archetype.TOWNSFOLK);
        check(out!=null && home!=null && out.friend()==home,"unlinked addresses");
        for(int k=1;k<1703;k++){
            courier=new UUID(62709,k);resident=new UUID(14117,k*71L);
            var a=hours(out,courier);var b=hours(home,resident);
            if(a.night() || b.night())continue;
            for(int t=3700;t<13100;t+=127){
                if(a.plan(t,false,false,23,22)!=Task.VISIT || b.plan(t,false,false,23,22)!=Task.DUTY)continue;
                if(fit(a,b,t,allowance(out.visit.last()))<0)continue;
                int salt=CityHours.mix(a.salt(t)^resident.hashCode());
                if(Doorstep.choose(salt,true,Archetype.TOWNSFOLK.ordinal(),0,23,
                    Temperament.innate(courier,COMPASSION))!=2)continue;
                for(int r=t+630;r<t+5800;r+=119){
                    if(a.plan(r,false,false,30,30)==Task.DUTY && b.plan(r,false,false,30,30)==Task.DUTY){
                        visit=t;returnAt=r;return;
                    }
                }
            }
        }
        throw new AssertionError("No suitable pair");
    }
    private OathholdCitizen spawn(UUID id,int x,int z,Archetype role){
        var person=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        var post=BlockPos.containing(pos(x,1,z));
        person.setUUID(id);
        person.configure(role,x,1,z,post,4);
        person.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        person.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(person.ordinary() && level.addFreshEntity(person),"ordinary address "+post);
        return person;
    }
    private String describe(){
        var door=baker.day().door();
        return "sky "+level.getOverworldClockTime()+" courier "+baker.position()+" "+baker.day().goal()+
            " road "+baker.day().road()+" host "+tenant.position()+" "+tenant.day().goal()+
            " parcel "+(door==null?"none":door.arrangement())+" stock "+loaves(baker.getInventory())+
            "/"+loaves(tenant.getInventory());
    }

    private void limits(){
        var a=new SimpleContainer(3);
        var b=new SimpleContainer(1);
        var special=new ItemStack(Items.BREAD);
        special.set(DataComponents.CUSTOM_NAME,Component.literal("A birthday"));
        a.setItem(0,special);
        check(!transfer(a,b),"custom bread taken");
        a.setItem(1,new ItemStack(Items.BREAD,2));
        b.setItem(0,new ItemStack(Items.BREAD,64));
        check(!transfer(a,b) && loaves(a)==2,"loss on a full bag");
        b.removeItem(0,1);
        check(transfer(a,b) && loaves(a)==1 && loaves(b)==64,"partial stack");
        b.clearContent();
        check(transfer(a,b) && !transfer(a,b),"empty slot");
        check(special==a.getItem(0) && loaves(b)==1 && loaves(a)==0,"personal gift moved");
    }

    protected int west(){return 619;}
    @Override protected void record(){
        place("doorstep",west(),-975,682,-914,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        server(()->{limits();choosePair();OathholdLaw.registerCityNow(level,0,169,0);});
        time(visit);
        view("street",644.15,2.62,-938.4,643.7,2.09,-943);
        loaded(U,0,V);
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            user().getInventory().clearContent();
            sponsor=user().getUUID();
            baker=spawn(courier,X,Z,Archetype.BAKER_COOK);
            tenant=spawn(resident,U,V,Archetype.TOWNSFOLK);
            System.out.println("BREAD "+baker.getName().getString()+" -> "+tenant.getName().getString()+" "+describe());
        });
        client.getInput().pressKey(o->o.keyHotbarSlots[8]);
        client.waitTicks(5);
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        String heard="";
        for(int i=0;i<210;i++){
            if(i%35==0)server(()->System.out.println("BREAD waiting "+describe()));
            heard=client.computeOnClient(mc->StreetVoices.remark());
            if(!heard.isBlank())break;
            client.waitTicks(3);
        }
        String opening=heard;
        server(()->check(!opening.isBlank() && baker.day().door()!=null &&
            baker.day().door().talking() && user().getInventory().getSelectedSlot()==8,
            "unheard "+opening+" "+describe()));
        check(client.computeOnClient(mc->mc.gui.screen()==null),"an involuntary menu");
        picture("asking");
        client.waitTicks(79);
        picture("answering");
        meet("Quinn","neighbour",c->c.getUUID().equals(resident),true);
        pick(0);picture("agreement");
        server(()->{
            check(baker.day().door().offer(user()) && tenant.day().door().offer(user()),"no invitation");
            check(FolkTalk.listening(user(),tenant),"wrong listener");
            var named=new ItemStack(Items.BREAD);
            named.set(DataComponents.CUSTOM_NAME,Component.literal("Home"));
            user().getInventory().setItem(8,named);
        });
        pick(0);
        server(()->{
            check(baker.day().door().arrangement()==null && user().getMainHandItem().has(DataComponents.CUSTOM_NAME),
                "took a named loaf");
            user().getInventory().setItem(8,new ItemStack(Items.BREAD,2));
        });
        pick(0);pick(0);pick(0);picture("endorsed");
        server(()->{
            var agreed=baker.day().door().arrangement();
            check(agreed!=null && agreed.sponsor().equals(sponsor) &&
                agreed.opposite(tenant.day().door().arrangement(),courier,resident),"agreement "+describe());
            check(user().getMainHandItem().getCount()==1 && loaves(baker.getInventory())==1 &&
                loaves(tenant.getInventory())==0,"ownership "+describe());
        });
        leave();
        time(returnAt);
        waitForTrip(0);
        int meet=world.getServer().computeOnServer(s->(int)baker.day().door().arrangement().meet());
        time(meet);
        view("next_shift",644.1,2.51,-939.54,643.55,2.11,-943.2);
        for(int i=0;i<810;i++){
            if(world.getServer().computeOnServer(s->BreadPass.passing(baker.doorstep())))break;
            client.waitTicks(1);
        }
        server(()->{
            check(BreadPass.matched(baker.doorstep(),tenant.doorstep(),baker.getId(),tenant.getId())
                && BreadPass.turn(baker.doorstep())==BreadPass.Turn.OFFER,"no paired offer "+describe());
            check(loaves(tenant.getInventory())==0 && loaves(baker.getInventory())==1,"before contact "+describe());
            System.out.println("BREAD shared clock "+BreadPass.age(baker.doorstep(),level.getGameTime())+" "+describe());
        });
        picture("offering");
        for(int i=0;i<25;i++){
            if(world.getServer().computeOnServer(s->BreadPass.age(baker.doorstep(),level.getGameTime())>=20))break;
            client.waitTicks(1);
        }
        picture("palms");
        waitForTrip(1);
        server(()->{
            var result=tenant.day().door().arrangement();
            check(result.state()==GIVEN && loaves(tenant.getInventory())==1 && loaves(baker.getInventory())==0,"loaf "+describe());
            check(Life.history(tenant).last(courier,LifeHistory.Event.KEPT)!=null,"lost visit");
            check(Life.history(tenant).last(sponsor,LifeHistory.Event.HELP)!=null,"lost sponsor");
            System.out.println("BREAD delivered "+describe());
        });
        view("loaf",644.4,2.68,-939.4,643.65,2.13,-943);
        client.waitTicks(122);
        server(()->check(loaves(tenant.getInventory())==1 && loaves(baker.getInventory())==0
            && baker.doorstep()==0 && tenant.doorstep()==0,"repeat payment or stuck pose"));
        meet("Quinn","thank_you",c->c.getUUID().equals(resident),true);
        pick(0);picture("kept");
        leave();
    }

    private void waitForTrip(int phase){
        for(int i=0;i<155;i++){
            if(world.getServer().computeOnServer(s->phase==0?baker.day().road()==0 && baker.distanceToSqr(tenant)>30:
                baker.day().door().arrangement().state()==GIVEN))return;
            if(i%26==0)server(()->System.out.println("BREAD walk "+phase+" "+describe()));
            client.waitTicks(5);
        }
        server(()->check(false,"walk "+phase+" "+describe()));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitTicks(62);
            next.getServer().runOnServer(s->{
                var l=s.overworld();
                var host=(OathholdCitizen)l.getEntity(resident);
                var guest=(OathholdCitizen)l.getEntity(courier);
                check(host!=null && guest!=null,"missing neighbours");
                check(host.day().door().arrangement().state()==GIVEN && guest.day().door().arrangement().state()==GIVEN,"lost agreement");
                check(Life.history(host).last(sponsor,LifeHistory.Event.HELP)!=null && Life.history(host).last(courier,
                    LifeHistory.Event.KEPT)!=null && loaves(host.getInventory())==1,"changed on reopen");
                System.out.println("BREAD both relationships, delivery and one loaf survived");
            });
        }
    }
}
