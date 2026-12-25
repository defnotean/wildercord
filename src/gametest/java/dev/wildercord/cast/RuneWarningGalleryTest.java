package dev.wildercord.cast;

import dev.wildercord.combat.Omen;
import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.player.WildercordAttachments;
import dev.wildercord.spell.RuneDef;
import dev.wildercord.spell.SpellCompiler;
import dev.wildercord.spell.SpellNumbers;
import dev.wildercord.spell.SpellPlan;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static dev.wildercord.spell.Runes.*;

/** Exercise the actual Runebound controller, including its loaded-entity
 * registration, release, silencing and sight checks. Only navigation is off. */
public final class RuneWarningGalleryTest extends CombatGallery {
    private long began;
    private String scene;
    private boolean stop,done;
    private SpellPlan.Group group;
    private int hits,interrupts,blocked,checks;
    private Vec3 before,after;
    private List<RuneWake.Mark> preview;

    @Override protected void record(){
        action("venom",4.5,true,ZONE,VENOM,WIDEN);
        action("domain",9,true,DOMAIN,HARM,CHILL);
        action("mines",4,true,MINE,CHILL,SPLIT_MOD);
        action("rain",4.7,true,RAIN,SHOCK,WIDEN);
        action("fork",5,true,BOLT,FROST,SPLIT_MOD);
        action("gust",4,true,WAVE,ROOTSNARE);
        action("behind_wall",7,false,BEAM,HARM);
        action("track",7,false,BEAM,HARM);
        action("charge",5,false,BLITZ,HARM);
        action("cone",3,false,CONE,HARM);
        check(hits==3 && interrupts==6 && blocked==1,"Runebound outcomes "+hits+"/"+interrupts+"/"+blocked);
        System.out.println("Rune warnings verified "+checks+" live clocks, "+hits+" contacts, "+interrupts+" interruptions, "+blocked+" blocked");
    }

    private void action(String key,double range,boolean interrupt,RuneDef... runes){
        server(()->{
            scene=key;
            began=-1;
            before=after=null;
            stop=interrupt;
            done=false;
            group=SpellCompiler.compile(List.of(runes)).root().groups.getFirst();
            challenger(origin.add(0,0,range));
            actor=EntityTypes.VINDICATOR.create(level,EntitySpawnReason.COMMAND);
            actor.setNoAi(true);
            actor.snapTo(origin.x,origin.y,origin.z,0,0);
            Runebound.bind(actor,List.of(runes),true);
            level.addFreshEntity(actor);
            // A stationary NoAI fixture never takes the gravity step that
            // registers its feet. Only stand it up where the floor is solid.
            check(!level.noCollision(actor,actor.getBoundingBox().move(0,-.01,0)),key+" missing floor");
            actor.setOnGround(true);
            actor.setTarget(target);
            switch(scene){
                case "domain" -> camera(-12.3,12,14,0,.8,0);
                case "venom","mines","rain" -> camera(-13,11,14,0,.4,6);
                case "gust" -> camera(-9.4,7,17.9,0,.85,6.2);
                case "fork","cone" -> camera(-4.1,1.8,7.9,0,1.24,2);
                default -> camera(-7.5,3.2,8.3,0,1.11,3.5);
            }
        });
        until(()->began>=0 && age()>=4,120);
        if(key.equals("venom") || key.equals("track"))shot("casting_"+key+"_first");
        until(()->age()>=14,35);
        shot("casting_"+key);
        until(()->done,70);
        if(key.equals("venom") || key.equals("behind_wall"))shot("casting_"+key+"_clear");
        server(()->{wall(false);clear();});
    }

    private int age(){return (int)(level.getGameTime()-began);}

    private void wall(boolean up){
        for(int x=-2;x<=2;x++)for(int y=0;y<4;y++)
            level.setBlockAndUpdate(center.offset(x,y,4),(up?Blocks.POLISHED_BASALT:Blocks.AIR).defaultBlockState());
    }

    @Override protected void verifyTick(){
        if(done)return;
        if(began<0){
            if(!Runebound.casting(actor))return;
            var marks=actor.getAttached(WildercordAttachments.RUNE_MARKS);
            check(marks!=null && marks.castAt()>level.getGameTime(),scene+" no live clock");
            began=marks.castAt()-22;
        }
        int tick=age();
        if(tick==8){
            if(scene.equals("track") || scene.equals("venom"))
                moveTarget(target.position().add(2.4,0,-.3));
            if(scene.equals("behind_wall"))wall(true);
        }
        if(tick==4 || tick==16){
            check(Runebound.casting(actor),scene+" dropped before release");
            preview=RuneWake.signs(level,actor,group,actor.getLookAngle());
            check(!preview.isEmpty(),scene+" missing preview");
            for(var sign:preview){
                var option=sign.packet(tick,22);
                check(Omen.valid(option) && Omen.expires(option)==tick+4,scene+" invalid lease");
            }
            var first=preview.getFirst();
            Vec3 point=first.origin().add(first.extent());
            if(tick==4)before=point;
            else after=point;
            if(scene.equals("charge")){
                check(actor.onGround() && first.strip() && first.extent().horizontalDistance()>5,
                    "charge stopped early "+first+" onGround="+actor.onGround());
            }
            if(scene.equals("domain"))check(first.origin().distanceTo(actor.position())<.01 &&
                first.width()==SpellNumbers.domainRadius(group),"domain missed caster");
            if(scene.equals("mines") || scene.equals("fork"))check(preview.size()==SpellNumbers.copies(group)
                && preview.size()>1,"missing copies");
            if(scene.equals("venom") || scene.equals("mines") || scene.equals("rain")){
                Vec3 delivered=CastEngine.aimPoint(new Cast(actor),Cast.Trigger.self(actor));
                check(first.origin().distanceTo(delivered)<.01,scene+" disagrees with delivery "+first.origin()+" vs "+delivered);
                check(first.origin().distanceTo(target.position())>1.0,scene+" stuck to feet");
            }
            checks++;
        }
        if(tick==18 && stop){
            check(Runebound.interrupt(actor),scene+" interrupt rejected");
            check(actor.getAttached(WildercordAttachments.RUNE_MARKS).castAt()==0,"glow persisted");
        }
        if(tick<21)check(target.getHealth()==HEALTH,scene+" damaged while winding");
        if(tick<33)return;
        check(before!=null && after!=null,scene+" samples skipped");
        check(!Runebound.casting(actor),scene+" still casting");
        if(scene.equals("venom") || scene.equals("track"))check(after.x-before.x>1.9,scene+" missed sidestep");
        if(stop){
            check(target.getHealth()==HEALTH,scene+" cast after interruption");
            interrupts++;
        }else if(scene.equals("behind_wall")){
            check(after.z<=origin.z+3.51 && before.z>after.z+2 && target.getHealth()==HEALTH,"cover failed");
            blocked++;
        }else{
            check(target.getHealth()<HEALTH,scene+" missed "+target.position());
            if(scene.equals("charge"))check(actor.position().distanceTo(after)<.06,"charge departed from warning");
            hits++;
        }
        System.out.println("Runebound "+scene+" marks "+preview.size()+" hp "+target.getHealth());
        done=true;
    }
}
