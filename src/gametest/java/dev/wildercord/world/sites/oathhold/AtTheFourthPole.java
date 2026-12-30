package dev.wildercord.world.sites.oathhold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.pet.RuskBond;
import dev.wildercord.pet.RuskHound;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.GameType;
import static dev.wildercord.world.sites.oathhold.DogAtTheDance.*;

abstract class AtTheFourthPole<T extends Mob> extends DragonShift {
    protected OathholdCitizen actor;
    protected T dog;
    protected UUID keeper;
    private int frame;
    private StreetSoundRoll footage;
    protected StreetSoundRoll startRoll(boolean back){
        frame=0;
        footage=back?StreetSoundRoll.returnVisit(client):new StreetSoundRoll(client,true);
        return footage;
    }
    @Override protected void waitForSpeech(int ticks){
        if(footage==null || !footage.enabled()){super.waitForSpeech(ticks);return;}
        for(int i=0;i<ticks;i++){
            capture(footage,"");
            client.waitTicks(1);
        }
    }
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 74;}
    @Override protected int delay(boolean first){return first?51:8;}
    protected void arrive(){}
    protected abstract void create();
    protected abstract void exercise(boolean back);
    protected Before memory(){return before(Life.history(actor),Life.identity(dog),keeper);}
    protected String detail(){
        int mark=actor.poleState();
        var palm=DancersBow.fingers(actor.position(),actor.getYRot(),CityDress.height(actor.archetype(),actor.style()),mark);
        var gap=dev.wildercord.pet.GreetingNose.point(dog).subtract(palm);
        return actor.position()+" dog "+dog.position()+" owner "+user().position()+" "+
            actor.day().goal()+" turn "+actor.day().stage().context()+" invite "+actor.day().stage().dog().busy()
            +" performing "+actor.day().stage().dog().posing()+" clock "+actor.poleState()+" "+memory()
            +" animal "+dev.wildercord.folk.AnimalDay.doing(dog)+" order "+(dog instanceof TamableAnimal pet && pet.isOrderedToSit())
            +" ready "+dev.wildercord.folk.OfferedHand.ready(dog,user())
            +" bearing "+dog.getYRot()+"/"+dog.yBodyRot+"/"+dog.getYHeadRot()+" pitch "+dog.getXRot()
            +" wrist "+actor.getYRot()+" gap "+gap+" size "+gap.length()+" speed "+dog.getSpeed()
            +" looking "+dog.hasLineOfSight(actor)+" distance "+dog.distanceTo(actor);
    }
    protected void until(int limit,String what,BooleanSupplier ready){
        for(int n=0;n<limit;n+=2){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(2);
        }
        server(()->check(ready.getAsBoolean(),what+" "+detail()));
    }
    protected void closeWindow(){
        try{client.getInput().pressKey(InputConstants.KEY_ESCAPE);waitForSpeech(2);}
        finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitFor(mc->mc.gui.screen()==null,30);
        until(31,"window still open",()->!FolkTalk.inConversation(user()));
    }
    protected void visit(String tag){
        server(()->System.out.println("PAW visit "+detail()));
        var id=actor.getUUID();
        meet("Remi Pick",tag,c->c.getUUID().equals(id));
        System.out.println("PAW offer "+client.computeOnClient(mc->
            ((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString()));
    }
    protected boolean capture(StreetSoundRoll roll,String expected){
        int id=actor.getId();
        if(roll.enabled())roll.throttle();
        return client.computeOnClient(mc->{
            var current=StreetVoices.status(id);
            boolean voice=current!=null && current.key().equals("remi/"+expected) && current.submitted();
            var cue=current==null?"silence":current.key()+"@"+current.ms()+"ms-"+(current.playing()?"playing":"pending");
            if(roll.enabled())roll.render(mc,"bench_"+(++frame),cue);
            return voice;
        });
    }
    protected void listen(StreetSoundRoll roll,String line){
        boolean played=false;
        for(int t=0;t<246;t++){
            played|=capture(roll,line);
            if(played && !world.getServer().computeOnServer(s->Utterance.speaking(actor)))break;
            if(!played && t>42)break;
            client.waitTicks(1);
        }
        check(played,"missing spoken reply "+line);
        server(()->System.out.println("PAW heard "+line+" "+detail()));
    }
    protected void standBack(StreetSoundRoll roll){standBack(roll,false);}
    protected void standBack(StreetSoundRoll roll,boolean across){
        int dancer=actor.getId(),witness=dog.getId();
        var controls=client.getInput();
        boolean step=dog instanceof dev.wildercord.pet.CinnamonDog;
        // Stand clear of the dog's path and look down at the two of them.
        try{
            // After the second introduction the dog often starts just
            // behind us. Walk out to the side so its name clears his face.
            if(!across)controls.holdKey(o->o.keyDown);
            if(step || across)controls.holdKey(o->o.keyLeft);
            else controls.holdKey(o->o.keyRight);
            waitForSpeech(step || across?14:9);
        }finally{
            if(step || across)controls.releaseKey(o->o.keyLeft);
            else controls.releaseKey(o->o.keyRight);
            if(!across)controls.releaseKey(o->o.keyDown);
        }
        for(int j=0;j<8;j++){
            client.runOnClient(mc->{
                var d=mc.level.getEntity(dancer);
                var animal=mc.level.getEntity(witness);
                var p=mc.player;
                var v=d.position().lerp(animal.position(),step?.491:.28).add(0,.76,0).subtract(p.getEyePosition());
                float yaw=(float)Math.toDegrees(Math.atan2(-v.x,v.z));
                float pitch=(float)Math.toDegrees(Math.atan2(-v.y,v.horizontalDistance()));
                p.setYRot(p.getYRot()+net.minecraft.util.Mth.wrapDegrees(yaw-p.getYRot())*.32F);
                p.setXRot(p.getXRot()+(pitch-p.getXRot())*.32F);
            });
            capture(roll,"");
            client.waitTicks(1);
        }
    }
    protected void acrossTheStreet(StreetSoundRoll roll){
        visit("by_the_pole");
        listen(roll,"nose");
        pick(0);listen(roll,"offer");
        pick(1);listen(roll,"wait");
        closeWindow();
        standBack(roll);
        int looking=0,visible=0;
        int friend=dog.getId(),dancer=actor.getId();
        for(int tick=0;tick<152;tick++){
            if(world.getServer().computeOnServer(s->actor.day().stage().dog().posing())){
                looking++;
                if(client.computeOnClient(mc->{
                    var p=mc.player;
                    var pet=mc.level.getEntity(friend);
                    var host=mc.level.getEntity(dancer);
                    if(host==null || pet==null)return false;
                    var direction=p.getViewVector(1);
                    var eye=p.getEyePosition();
                    return direction.dot(pet.getEyePosition().subtract(eye).normalize())>.705
                        && direction.dot(host.getEyePosition().subtract(eye).normalize())>.705;
                }))visible++;
                if(looking==46)picture("across");
                if(looking%27==0)server(()->System.out.println("PAW watch "+detail()));
            }
            if(capture(roll,"far"))break;
            client.waitTicks(1);
        }
        check(looking>=38 && visible>=29,"bow out of frame "+visible+" of "+looking);
        System.out.println("PAW watched "+visible+" of "+looking+" with both in view");
        listen(roll,"far");
        until(27,"dancer did not resume",()->!actor.day().stage().dog().busy());
        server(()->{
            check(memory()==Before.SHOES && actor.poleState()==0,"only a bow "+detail());
            check(Life.history(dog).last(Life.identity(actor),dev.wildercord.folk.LifeHistory.Event.SHARED)!=null,
                "no memory of the bow");
        });
    }
    @Override protected void record(){
        square();time(1920);
        view("four_feet",-47.8,2.62,623.9,-47.5,1.97,628);
        loaded(-48,0,628);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            user().setGameMode(GameType.SURVIVAL);
        });
        client.waitTicks(60);
        if(client.computeOnClient(mc->mc.gui.hud.isHidden()))client.runOnClient(mc->mc.gui.hud.toggle());
        arrive();
        server(this::create);
        until(100,"dancer absent",()->actor.day().stage().working() && actor.freeForWork() && dog.onGround());
        until(85,"dog not ready",()->dev.wildercord.folk.OfferedHand.ready(dog,user()));
        exercise(false);
        server(()->{
            partner=Life.identity(dog);
            saved=memory();
        });
    }

    private UUID partner;
    private Before saved;
    @Override protected void afterClose(TestWorldSave save){
        // This street contains Remi at work. Its save should have one
        // encounter, not the twelve crew members of the hall fixture.
        var id=actor.getUUID();
        var petId=dog.getUUID();
        boolean bell=dog instanceof RuskHound;
        try(var reopened=save.open()){
            world=reopened;
            world.getServer().waitFor(s->s.overworld().getEntity(id)!=null
                && (bell || s.overworld().getEntity(petId)!=null),370);
            world.getServer().runOnServer(s->{
                level=s.overworld();
                actor=(OathholdCitizen)level.getEntity(id);
                var p=user();
                check(p.getUUID().equals(keeper) && saved!=Before.NEW
                    && before(Life.history(actor),partner,keeper)==saved,"forgot the visit");
                var host=Life.identity(actor);
                check(Life.history(p).last(host,Event.SHARED)!=null,"keeper forgot the visit");
                if(bell){
                    check(partner.equals(RuskBond.friendOf(keeper))
                        && RuskBond.stories(p).last(host,Event.SHARED)!=null,"missing bell story");
                }else{
                    var pet=(Mob)level.getEntity(petId);
                    check(partner.equals(Life.identity(pet)) && Life.history(pet).last(host,Event.SHARED)!=null
                        && dev.wildercord.folk.OfferedHand.companion(pet,p),"wrong companion after reload");
                }
                var dance=actor.day().stage().dog();
                check(!dance.busy() && !dance.calling() && actor.poleState()==0
                    && !FolkTalk.inConversation(p) && !Utterance.speaking(actor),"meeting restarted on load");
                System.out.println("PAW recalled "+saved+" on all three sides");
            });
        }
    }
}
