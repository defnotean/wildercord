package dev.wildercord.monster;

import dev.wildercord.aura.world.SandmawWatch;
import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import java.util.List;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.monster.SandmawRules.*;

/** First carapace and roused carapace with normal movement and AI.
 * Exercise both the held mark and the fresh retarget on the third hit. */
public final class CarapaceHearingTest extends SandmawWatch {
    private EncounterPattern form;
    private StrikeCue field;
    private int hitIndex,hits,misses,returns;
    private boolean receive;

    @Override protected void series(){
        for(int id:PICKS)for(boolean phase:List.of(false,true)){
            form=FaultSands.of(id,phase);
            if(form==null)continue;
            for(boolean damage:List.of(true,false)){
                receive=damage;
                play(id,phase,form.clip()+" "+(receive?"hit":"away"));
            }
        }
        check(hits==25 && misses==25 && returns==2,"Dune coverage "+hits+" "+misses+" "+returns);
        System.out.println("CARAPACE HEARD "+hits+" contacts "+misses+" escapes "+returns+" retargets");
    }

    @Override protected void enter(){
        hitIndex=0;
        spawn(5.5);
        wyrm.posture(hot);
        wyrm.begin(level,move,target);
        score(form,-1,null);
        place();
    }

    private void place(){
        var beat=form.beats().get(hitIndex);
        var at=switch(beat.anchor()){
            case START->origin;
            case MARK->origin.add(0,0,5.5);
            case RETARGET->target.position();
            default->throw new AssertionError(beat.anchor());
        };
        var aim=new Vec3(0,0,1);
        if(beat.anchor()==EncounterPattern.Anchor.RETARGET){
            aim=at.subtract(origin).multiply(1,0,1).normalize();
            check(at.distanceToSqr(origin.add(0,0,5.5))>.1,"stationary third mark");
            returns++;
        }
        field=new StrikeCue(at,aim,beat.field());
        stand(field,receive);
    }

    @Override protected void verifyTick(){
        if(done)return;
        int t=age();
        scene=form.clip()+" "+(receive?"hit":"away")+" "+t;
        if(hitIndex<form.beats().size() && t==form.contact(hitIndex)){
            score(form,hitIndex,field);
            check((target.getHealth()<health)==receive,scene+" hp "+health+" -> "+target.getHealth());
            if(receive){receipt();hits++;}else misses++;
            health=target.getHealth();
            if(++hitIndex<form.beats().size())place();
            return;
        }
        check(target.getHealth()==health,scene+" unannounced damage");
        if(move==SLAM){
            int tug=t-form.duration();
            var head=origin.add(0,0,actor.getBbWidth()/2+1.5);
            if(tug==0)expect("sandmaw_choke",head.add(0,.19,0));
            if(tug==12 || tug==24)expect("matter_crunch",head.add(0,.13,0));
            if(tug==STUCK_TICKS)expect("matter_scree",head.add(0,.18,0));
            if(tug>=STUCK_TICKS+4)done=true;
        }else if(t>=form.contact(form.beats().size()-1)+4)done=true;
    }
}
