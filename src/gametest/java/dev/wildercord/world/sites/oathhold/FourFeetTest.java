package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.oathhold.MasquePose;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Temperament;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.DogAtTheDance.*;

/** A real raised hand and a tame wolf at the fourth pole. On the return
 * the names and live entity numbers are allowed to change. */
public class FourFeetTest extends AtTheFourthPole<Wolf> {
    protected boolean wary(){return false;}
    private static UUID nature(boolean cautious){
        for(int i=1;i<=10000;i++){
            var id=new UUID(4241430,i);
            if(cautious
                    ? Temperament.innate(id,CAUTION)>72 && Temperament.innate(id,SOCIABILITY)<27 &&
                        Temperament.innate(id,CURIOSITY)<45
                    : Temperament.innate(id,CAUTION)<32 && Temperament.innate(id,SOCIABILITY)>71 &&
                        Temperament.innate(id,CURIOSITY)>60)return id;
        }
        throw new AssertionError("no suitable companion");
    }
    @Override protected void create(){
        actor=cast(DancersBow.REMI);
        dog=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
        dog.setUUID(nature(wary()));
        dog.setCustomName(Component.literal("Almond"));
        dog.snapTo(actor.getX()+1.67,actor.getY(),actor.getZ()-2.57,28,0);
        dog.tame(user());
        dog.setOrderedToSit(false);dog.setInSittingPose(false);
        check(level.addFreshEntity(dog),"wolf denied");
        keeper=user().getUUID();
        System.out.println("PAW id "+actor.getUUID()+" "+dog.getUUID()+" "+keeper+" caution "+
            Life.trait(dog,CAUTION)+" curiosity "+Life.trait(dog,CURIOSITY)+" sociability "+Life.trait(dog,SOCIABILITY));
    }
    private void bow(StreetSoundRoll roll,boolean again){
        int dancer=actor.getId();
        int witness=dog.getId();
        boolean reached=false;
        int count=0;
        double closest=Double.POSITIVE_INFINITY;
        String result=wary()?"far":again?"back":"cold";
        String span=again?"again":"first";
        standBack(roll,again && !wary());
        for(int i=0;i<182;i++){
            var gap=client.computeOnClient(mc->{
                if(!(mc.level.getEntity(dancer) instanceof OathholdCitizen d)
                        || !(mc.level.getEntity(witness) instanceof Wolf pet))return -1.;
                var state=new LivingEntityRenderState();
                MasquePose.capture(d,state,.5F);
                var pose=MasquePose.read(state);
                if(pose==null || DancersBow.bow(d.poleState(),pose.time())<.99 || d.uncovered(.5F)<.98)return -1.;
                var hand=DancersBow.fingers(d.position(),pose.yaw(),pose.size(),d.poleState());
                var nose=dev.wildercord.pet.GreetingNose.point(pet);
                return nose.distanceTo(hand);
            });
            if(gap>=0){
                count++;closest=Math.min(closest,gap);
                if(count==4 || count==27)picture(span+"_bow_"+count);
            }
            reached|=capture(roll,result);
            if(reached)break;
            if(i%24==0)server(()->System.out.println("PAW beat "+detail()));
            client.waitTicks(1);
        }
        System.out.println("PAW measured "+count+" closest "+closest);
        server(()->check(reachedPose(counted(),memory(),again),detail()));
        check(count>=8 && reached,"bow or reply missing "+count+" "+result);
        check(wary()?closest>.35:closest<.095,"client nose and hand "+closest);
        picture(span+"_answer");
        // Leave the dog on this paving through the save during the first
        // answer. Otherwise a free wolf may be browsing a stall on return.
        if(!again)server(()->order(true));
        var feet=world.getServer().computeOnServer(s->actor.position());
        listen(roll,result);
        server(()->check(actor.distanceToSqr(feet)<.23,"walking off mid-sentence "+detail()));
        until(26,"never rejoined the dance",()->actor.poleState()==0 && !actor.day().stage().dog().busy());
    }
    private void order(boolean wait){
        check(user().getMainHandItem().isEmpty() && user().hasLineOfSight(dog)
            && user().distanceToSqr(dog)<13 && dog.isOrderedToSit()!=wait,"cannot give order "+detail());
        dog.interact(user(),net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.phys.Vec3.ZERO);
        check(dog.isOrderedToSit()==wait,"order ignored "+detail());
    }
    private boolean counted(){return Life.history(dog).last(Life.identity(actor),SHARED)!=null;}
    private boolean reachedPose(boolean contact,Before state,boolean again){
        return contact && state==(wary()?Before.SHOES:again?Before.BOTH:Before.PALM);
    }
    @Override protected void exercise(boolean back){
        try(var roll=startRoll(back)){
            visit(back?"dog_returns":"dog_introduction");
            listen(roll,back?(wary()?"quiet":"again"):"nose");
            pick(0);picture(back?"another_bow":"ask_first");
            listen(roll,"offer");
            pick(0);listen(roll,"hand");
            closeWindow();
            bow(roll,back);
        }
        server(()->{
            check(dog.isOwnedBy(user()) && dog.isOrderedToSit()!=back && actor.poleState()==0,"normal duty "+detail());
            check(Life.history(user()).last(Life.identity(actor),back && !wary()?RETURN:SHARED)!=null,
                "keeper has no memory");
            if(back && !wary())check(Life.history(dog).last(Life.identity(actor),RETURN)!=null,"dog forgot the return");
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        var id=actor.getUUID();
        var friend=dog.getUUID();
        try(var reopened=save.open()){
            world=reopened;
            world.getServer().waitFor(s->s.overworld().getEntity(id)!=null && s.overworld().getEntity(friend)!=null,370);
            world.getServer().runOnServer(s->{
                level=s.overworld();
                actor=(OathholdCitizen)level.getEntity(id);
                dog=(Wolf)level.getEntity(friend);
                check(memory()==(wary()?Before.SHOES:Before.PALM) && actor.poleState()==0,"stale bow or missing history");
                check(!actor.day().stage().dog().busy() && !Utterance.speaking(actor),"stale visit");
                dog.setCustomName(Component.literal("Hazel"));
            });
            time(73920);
            // Walk-up range is measured from the dog. The keeper may
            // stand near a different part of the circle after a reload.
            until(219,"missed the pass",()->actor.day().stage().working() && actor.freeForWork()
                && actor.distanceToSqr(dog)<17 && actor.hasLineOfSight(dog));
            server(()->order(false));
            until(32,"not ready",()->dev.wildercord.folk.OfferedHand.ready(dog,user()));
            exercise(true);
        }
    }
}
