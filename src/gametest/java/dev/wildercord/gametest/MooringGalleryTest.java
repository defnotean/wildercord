package dev.wildercord.gametest;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.world.cartographer.*;
import dev.wildercord.world.ferryman.*;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** Two complete rotations of each guardian at each phase. The challenger
 * chooses known footholds without asking the strike field for an answer. */
public final class MooringGalleryTest extends CombatGallery {
    private EncounterPattern action;
    private boolean ferry,second,hit,done;
    private int move,count,index,hits,misses;
    private float before;

    @Override protected void record() {
        for(boolean river:List.of(false,true)) for(boolean hot:List.of(false,true)) {
            for(boolean hurt:List.of(true,false)){
                server(()->{
                    ferry=river;second=hot;hit=hurt;count=index=move=0;
                    before=HEALTH;done=false;
                    challenger(origin.add(0,0,4));
                    if(ferry){
                        var boat=FerrymanContent.FERRYMAN.create(level,EntitySpawnReason.COMMAND);
                        actor=boat;
                        boat.bind(center,center.offset(0,0,12));
                        level.addFreshEntity(boat);
                        check(boat.challenge(target),"Ferry did not start");
                    }else{
                        var globe=CartographerContent.CARTOGRAPHER.create(level,EntitySpawnReason.COMMAND);
                        actor=globe;
                        globe.bind(center.below(),center.offset(0,0,12));
                        level.addFreshEntity(globe);
                        check(globe.challenge(target),"Survey did not start");
                    }
                    if(hot)actor.setHealth(.4F*actor.getMaxHealth());
                });
                if(hurt)for(int turn=0;turn<3;turn++){
                    int expected=turn;
                    until(()->count==expected && move!=0,139);
                    for(int i=0;i<action.beats().size();i++){
                        int at=action.contact(i);
                        until(()->age()>=at-5,86);
                        shot("tell_"+action.clip()+"_"+i);
                        until(()->age()>=at,40);
                        shot("hit_"+action.clip()+"_"+i);
                    }
                }
                until(()->done,540);
                server(this::clear);
            }
        }
        check(hits==30 && misses==30,"Missing contacts "+hits+" / "+misses);
        System.out.println("Survey and ferry confirmed "+hits+" contacts and "+misses+" escapes");
    }

    private int current() {
        return ferry?((ReedCrownedFerryman)actor).move():((GlassCartographer)actor).move();
    }
    private int age() {
        return (int)(ferry?((ReedCrownedFerryman)actor).elapsed(0):((GlassCartographer)actor).elapsed(0));
    }

    @Override protected void verifyTick() {
        if(done)return;
        check(actor.isAlive() && target.isAlive(),"Lost guardian or passenger");
        int id=current();
        if(id==0){
            if(move!=0){
                check(index==action.beats().size(),action.clip()+" interrupted "+index+" / "+action.beats().size());
                done=++count==3;
                index=move=0;
                moveTarget(origin.add(0,0,4));
            }
            return;
        }
        if(move==0){
            move=id;
            int wanted=second?(count+2)%3+1:count+1;
            check(id==wanted && age()==0,"Unexpected opening "+id+" age "+age());
            action=ferry?Passage.animation(id,second):Survey.animation(id,second);
            System.out.println("MOOR "+action.clip()+" hit="+hit+" hp="+before);
            if(id==3)camera(-4,12.4,17.88,0,.3,1);
            else camera(-5.2,5.7,13.36,0,1.2,1.9);
            step();
        }
        int elapsed=age();
        if(index==action.beats().size() || elapsed!=action.contact(index)){
            check(target.getHealth()==before,"Unannounced damage "+action.clip()+" age "+elapsed);
            return;
        }
        boolean landed=target.getHealth()<before;
        check(landed==hit,action.clip()+" #"+index+" at "+elapsed+" hit="+landed+" stance="+target.position());
        if(landed) {
            check(target.getLastDamageSource().getEntity()==actor,"Lost damage attribution");
            hits++;
        }else misses++;
        before=target.getHealth();
        if(++index<action.beats().size())step();
    }

    private void step(){
        Vec3 at;
        if(move==1){
            if(ferry)at=switch(index){
                case 0 -> spot(0,4,5,0);
                case 1 -> spot(0,-5,0,4);
                default -> spot(0,4,9,0);
            };
            else at=switch(index){
                case 0 -> spot(0,4,3,4);
                case 1 -> spot(-4,2.35,0,4);
                default -> spot(0,8,0,4);
            };
        }else if(move==2)at=switch(index){
            case 0 -> spot(0,4,3.39,4);
            case 1 -> spot(3.33,4,ferry?5:0,4);
            default -> spot(0,ferry?4:-4,4,4);
        };
        else if(ferry)at=switch(index){
            case 0 -> second?spot(4,4,4,0):spot(4,4,0,4);
            case 1 -> second?spot(4,0,4,4):spot(0,4,4,4);
            default -> spot(7,7,4,4);
        };
        else at=switch(index){
            case 0 -> spot(3,3,5,5);
            case 1 -> second?spot(3,0,5,5):spot(0,3,5,5);
            default -> spot(0,5,3,7.5);
        };
        moveTarget(at);
    }

    private Vec3 spot(double x,double z,double safeX,double safeZ) {
        return origin.add(hit?x:safeX,0,hit?z:safeZ);
    }
}
