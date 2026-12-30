package dev.wildercord.monster;

import dev.wildercord.aura.world.SandmawSound;
import dev.wildercord.aura.world.SandmawWatch;
import dev.wildercord.cast.Runebound;
import dev.wildercord.player.Heart;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.monster.SandmawRules.*;

/** Reactive Sandmaw moves. Cover, stopped jumps, breaking a hold,
 * denied damage, second volleys and hitting the actual far print. */
public final class SandmawHearingTest extends SandmawWatch {
    private enum Pass {
        LIFE(RUMBLE,2.65,43,true), BOUND(RUMBLE,2.65,43,true), RETIRE(RUMBLE,2.65,73,false),
        JET(SPIT,8,32,true), TURN(SPIT,8,62,true), IRON(SPIT,8,32,false), EVASION(SPIT,8,32,false),
        HOLD(GULP,6.5,97,true), ESCAPE(GULP,6.5,70,true),
        EMPTY(GULP,6.5,61,false), DOOR(GULP,6.5,59,false),
        BOWL(SINKHOLE,1.95,74,true), RUN(SINKHOLE,1.95,84,false),
        VENT(GEYSER,6,62,true), CROSS(GEYSER,6,66,false),
        VAULT(BREACH,6,69,true), BLOCKED(BREACH,6,55,false), RETURN(BREACH,6,76,false),
        CORE(THRASH,2.5,36,true), RING(THRASH,5,36,true), OUTSIDE(THRASH,9,36,false);

        final int move,stop;
        final double range;
        final boolean harm;
        Pass(int move,double range,int stop,boolean harm){
            this.move=move;
            this.range=range;
            this.stop=stop;
            this.harm=harm;
        }
    }
    private Pass pass;
    private final List<Vec3> vents=new ArrayList<>();
    private int stamps,dive,choking,contacts;
    private boolean barrier;
    private Vec3 lip,aim;

    @Override protected void series(){
        for(var p:Pass.values()){
            pass=p;
            boolean hot=p==Pass.TURN || p==Pass.RUN || p==Pass.CROSS || p==Pass.RETURN;
            play(p.move,hot,p.name());
        }
        System.out.println("SANDMAW HEARD "+Pass.values().length+" scenes "+contacts+" admitted impacts");
    }

    private void wall(boolean build){
        barrier=build;
        for(int x=-3;x<=3;x++)for(int y=0;y<7;y++)
            level.setBlockAndUpdate(center.offset(x,y,4),(build?Blocks.IRON_BLOCK:Blocks.AIR).defaultBlockState());
    }

    @Override protected void leave(){
        if(barrier)wall(false);
    }

    @Override protected void enter(){
        stamps=0;
        dive=choking=-1;
        vents.clear();
        spawn(pass.range);
        if(pass==Pass.BOUND){
            Runebound.bind(wyrm,wyrm.runeboundSpells().getFirst(),false);
            Runebound.interrupt(wyrm,100);
        }
        check(Runebound.spellOf(wyrm).isEmpty()==(pass!=Pass.BOUND),"cord roll");
        if(pass==Pass.IRON)wall(true);
        lip=origin.add(0,3.63*.85,1.12);
        aim=target.getEyePosition().subtract(lip).normalize();
        wyrm.posture(hot);
        wyrm.begin(level,move,target);
        switch(move){
            case RUMBLE,SINKHOLE,GEYSER->expect("sandmaw_dig",origin.add(0,.12,0));
            case BREACH->expect("sandmaw_dig",origin.add(0,.16,0));
            case SPIT,GULP->expect("sandmaw_breath",SandmawSound.resting(wyrm));
            case THRASH->expect("sandmaw_quills",SandmawSound.resting(wyrm));
            default->throw new AssertionError(pass);
        }
    }

    private void hitWyrm(float amount,boolean fatal){
        var center=actor.getBoundingBox().getCenter();
        int kills=Heart.runeboundSlain(target);
        check(actor.hurtServer(level,target.damageSources().playerAttack(target),amount),"counter refused");
        check(actor.isAlive()!=fatal,"wrong response");
        expect(fatal?"sandmaw_death":"sandmaw_hurt",center);
        boolean broken=fatal && pass==Pass.BOUND;
        check(Heart.runeboundSlain(target)==kills+(broken?1:0),"wrong slayer credit");
        if(broken)expect("matter_unravel",actor.position().add(0,.5,0));
    }

    private void rise(int t){
        if(t==2)check(!actor.hurtServer(level,target.damageSources().playerAttack(target),22),
            "hit buried wyrm");
        if(pass==Pass.RETIRE && t==5)moveTarget(origin.add(0,0,9));
        if(t==12)expect("matter_crunch",origin.add(0,.13,0));
        if(t==20)expect("sandmaw_rise",origin.add(0,.17,0));
        if(t==24)hitWyrm(pass!=Pass.RETIRE?19:actor.getMaxHealth()*.46F,false);
        if(pass!=Pass.RETIRE && t==38)hitWyrm(8192,true);
        if(pass==Pass.RETIRE){
            if(wyrm.move()==DIVE && dive<0){
                dive=t;
                expect("sandmaw_dig",actor.position().add(0,.16,0));
            }
            if(dive>=0 && t==dive+10)expect("matter_crunch",actor.position().add(0,.13,0));
            if(t==pass.stop)check(dive>0 && wyrm.burrowed(),"failed to retire");
        }
    }

    private void fan(int t){
        if(pass==Pass.EVASION && t==5)moveTarget(origin.add(0,0,-8));
        if(t==SPIT_TELL-6)expect("matter_grains",lip);
        int into=t-SPIT_TELL;
        if(into>=0 && into%SPIT_GOUT==0 && into/SPIT_GOUT<(hot?3:1))
            expect("sandmaw_spit",lip);
        if(pass==Pass.IRON && into==1){
            // The steel wall's front face is 3.5 blocks from origin.
            // Its contact falls in the second eighth of this jet.
            double distance=(3.5-1.12)/aim.z;
            check(distance>SPIT_RANGE/8 && distance<=SPIT_RANGE/4,"fixture moved");
            expect("matter_strike",lip.add(aim.scale(distance-.03)));
        }
    }

    private void jaw(int t){
        int land=GULP_TELL+GULP_PLUNGE;
        var print=origin.add(0,0,6.5);
        var hold=print.add(0,2.73,1.42);
        if(pass==Pass.EMPTY && t==6)moveTarget(origin.add(6,0,5));
        if(pass==Pass.DOOR && t==26)wall(true);
        if(t==GULP_TELL-5)expect("matter_snap",lip);
        if(t==GULP_TELL)expect("matter_gust",origin.add(0,3.63/2,0));
        if(pass==Pass.DOOR && choking<0 && wyrm.move()==CHOKING){
            check(t<land && actor.getBoundingBox().maxZ<=origin.z+3.501,"passed the door");
            expect("matter_stop",actor.getBoundingBox().getCenter());
            choking=t;
        }
        if(t==land && pass!=Pass.DOOR){
            expect("sandmaw_bite",print.add(0,.22,0));
            check(wyrm.move()==(pass==Pass.EMPTY?CHOKING:GULPED),"wrong mouth state");
            if(pass==Pass.EMPTY)choking=t;
        }
        int held=t-land;
        if((pass==Pass.HOLD || pass==Pass.ESCAPE) && held==6)
            expect("sandmaw_swallow",hold);
        if(pass==Pass.HOLD){
            if(held==20 || held==40)expect("sandmaw_swallow",hold);
            if(held==60)expect("sandmaw_spit",hold);
        }
        if(pass==Pass.ESCAPE && held==10){
            hitWyrm(42,false);
            check(wyrm.move()==CHOKING,"hold was not interrupted");
            expect("sandmaw_spit",hold);
            choking=t;
        }
        if(choking>0 && (t==choking+9 || t==choking+24))
            expect("sandmaw_choke",actor.position().add(0,3.63*.85,1.12));
    }

    private void sink(int t){
        int snap=SINK_TELL+(hot?ROUSED_SINK_PULL:SINK_PULL);
        if(t==12)expect("matter_crunch",origin.add(0,.13,0));
        if(t>=SINK_TELL && t%10==0 && t<snap-SINK_MARK)expect("matter_sand",null);
        if(t==snap-SINK_MARK)expect("sandmaw_quills",origin.add(0,.21,0));
        if(pass==Pass.RUN && t==snap-SINK_MARK+1)moveTarget(origin.add(0,0,11));
        if(t==snap)expect("sandmaw_bite",origin.add(0,.18,0));
    }

    private void vents(int t,boolean hurt){
        int along=t-GEYSER_TELL;
        int pace=hot?ROUSED_GEYSER_EVERY:GEYSER_EVERY;
        int count=hot?ROUSED_GEYSER_COUNT:GEYSER_COUNT;
        if(t==9)expect("matter_crunch",origin.add(0,.13,2.12));
        int fired=along-GEYSER_FUSE;
        if(fired>=0 && fired%pace==0 && fired/pace<count){
            expect("matter_billow",vents.get(fired/pace).add(0,.47,0));
            if(hurt)receipt();
        }else check(!hurt,scene+" premature geyser");
        if(along>=0 && along%pace==0 && along/pace<count){
            var at=target.position();
            vents.add(at);
            expect("matter_grains",at.add(0,.18,0));
            if(pass==Pass.CROSS)moveTarget(switch(vents.size()%3){
                case 1->origin.add(-4,0,6);
                case 2->origin.add(-1.8,0,3);
                default->origin.add(0,0,6);
            });
        }
        if(t==pass.stop)check(vents.size()==count,"missing geysers");
    }

    private void breach(int t){
        int tell=hot?ROUSED_BREACH_TELL:BREACH_TELL;
        int flight=tell+BREACH_FLIGHT-1;
        boolean back=hot && t>flight;
        int age=back?t-flight:t;
        var far=origin.add(0,0,10);
        var from=back?far:origin;
        var to=back?origin.add(0,0,2):far;
        if(pass==Pass.VAULT && t==3)moveTarget(origin.add(0,0,12.3));
        if(pass==Pass.BLOCKED && t==8)wall(true);
        if(age==tell/2 || age==tell-4)
            expect("matter_crunch",from.lerp(to,(double)age/tell).add(0,.13,0));
        if(pass==Pass.BLOCKED){
            if(t==tell)expect("matter_stop",actor.getBoundingBox().getCenter());
        }else{
            if(age==tell)expect("sandmaw_rise",from.add(0,.23,0));
            if(age==tell+BREACH_FLIGHT/2-1)expect("matter_gust",actor.getBoundingBox().getCenter());
            if(age==flight){
                expect("matter_slam",to.add(0,.18,0));
                if(hot && !back)expect("sandmaw_dig",to.add(0,.16,0));
            }
        }
        if(wyrm.move()==BEACHED){
            int grounded=(int)wyrm.since(0);
            if(grounded==7)expect("sandmaw_choke",actor.getBoundingBox().getCenter());
            if(grounded==23)expect("matter_crunch",actor.position().add(0,.13,0));
        }
        if(t==pass.stop)check(wyrm.move()==BEACHED,"vault did not finish");
    }

    private void thrash(int t){
        if(t==8 || t==24)expect("matter_crunch",origin.add(0,.13,0));
        if(t==18){
            check(wyrm.roused(),"failed to change phase");
            expect("sandmaw_rise",actor.getBoundingBox().getCenter());
        }
        if(t==32)expect("matter_fracture",origin.add(0,.19,4.27));
    }

    @Override protected void verifyTick(){
        if(done)return;
        int t=age();
        scene=pass.name()+" "+t;
        boolean hurt=target.getHealth()<health;
        switch(move){
            case RUMBLE->rise(t);
            case SPIT->fan(t);
            case GULP->jaw(t);
            case SINKHOLE->sink(t);
            case GEYSER->vents(t,hurt);
            case BREACH->breach(t);
            case THRASH->thrash(t);
            default->throw new AssertionError(pass);
        }
        if(hurt){
            check(pass.harm && target.getLastDamageSource().getEntity()==actor,
                scene+" unintended damage");
            if(move!=GEYSER && !(move==GULP && t>GULP_TELL+GULP_PLUNGE))receipt();
            contacts++;
            stamps++;
        }
        health=target.getHealth();
        if(t>=pass.stop){
            check((stamps>0)==pass.harm,scene+" damage count "+stamps);
            if(pass==Pass.TURN)check(stamps==3,"lost one of the three fans");
            if(pass==Pass.HOLD)check(stamps==4,"lost a chew");
            done=true;
        }
    }
}
