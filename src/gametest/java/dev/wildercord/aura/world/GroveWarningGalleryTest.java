package dev.wildercord.aura.world;

import dev.wildercord.gametest.CombatGallery;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import static dev.wildercord.aura.world.MojitoRules.*;

/** Only the choice of attack is forced. Mojito's existing controller
 * still owns every animation, warning, landing, throw and hit. */
public final class GroveWarningGalleryTest extends CombatGallery {
    private Mojito dog;
    private int technique,tell,finish,first,contacts,escapes;
    private boolean evade,armed,done;
    private long start;

    @Override protected void prepareArena(){
        super.prepareArena();
        for(int x=-21;x<=21;x++)for(int z=-21;z<=21;z++){
            if(z==3 || z==4 || x==-2 || x==-1)continue;
            var block=((x*113^z*79)&7)==0?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK;
            level.setBlockAndUpdate(center.offset(x,-1,z),block.defaultBlockState());
        }
    }

    @Override protected void record(){
        for(int move:List.of(SWEEP,CHOP,FETCH,POUNCE,SHAKE,CHASE,BOLTS,DIG,HOWL,ZOOMIES)){
            boolean paired=move!=DIG && move!=ZOOMIES;
            for(boolean dodge:paired?List.of(false,true):List.of(false)){
                server(()->stage(move,dodge));
                until(()->age()>=8,38);
                server(this::startAttack);
                if(!dodge){
                    String key="grove_"+MojitoRules.key(move);
                    until(()->age()>=tell*.55,38);
                    shot(key+"_intent");
                    int release=tell+switch(move){
                        case FETCH,HOWL,BOLTS -> 6;
                        case SWEEP,CHOP -> 2;
                        case POUNCE,DIG -> 9;
                        case ZOOMIES -> 29;
                        case CHASE -> 5;
                        default -> 0;
                    };
                    until(()->age()>=release,70);
                    shot(key+"_cast");
                    if(move==POUNCE || move==ZOOMIES || move==CHOP || move==DIG){
                        int after=switch(move){
                            case POUNCE -> tell+POUNCE_TICKS+4;
                            case DIG -> tell+22;
                            case CHOP -> tell+CHOP_CRACK-2;
                            default -> tell+54;
                        };
                        until(()->age()>=after,57);
                        shot(key+"_ground");
                    }
                }
                until(()->done,150);
                server(this::clear);
            }
        }
        check(contacts==8 && escapes==8,"Mojito pairs "+contacts+"/"+escapes);
        System.out.println("Grove warnings observed 10 attacks with "+contacts+" confirmed contacts and "+escapes+" escapes");
    }

    private void stage(int move,boolean dodge){
        technique=move;
        armed=done=false;
        evade=dodge;
        first=-1;
        start=level.getGameTime();
        double distance=switch(move){
            case SWEEP,CHOP,CHASE,SHAKE -> 4.35;
            case DIG -> 11.25;
            default -> 9;
        };
        challenger(origin.add(0,0,distance));
        actor=dog=new Mojito(Guardians.MOJITO,level);
        dog.bind(center,0,BoundingBox.fromCorners(center.offset(-20,-2,-20),center.offset(20,15,20)));
        level.addFreshEntity(dog);
        switch(move){
            case CHOP -> camera(-9.12,4.51,12.35,0,1.14,4.73);
            case SWEEP -> camera(1.5,.21,11.3,0,1.79,2.4);
            case SHAKE -> camera(-7.15,.83,9.26,0,1.87,1);
            case CHASE -> camera(-9.2,6.37,11.4,0,1.45,1.1);
            case BOLTS -> camera(-5.27,1.03,12.88,0,2.8,2);
            case HOWL -> camera(-6.41,1.13,10.5,0,2.16,2.4);
            case ZOOMIES -> camera(-10.44,13,17.02,0,.46,1);
            case DIG -> camera(-6.34,2.9,16.91,0,1.36,7.82);
            default -> camera(-11.4,6.43,11.32,0,1.37,5.18);
        }
    }

    private void startAttack(){
        dog.setTarget(target);
        try{
            var choose=Mojito.class.getDeclaredMethod("begin",ServerLevel.class,int.class,LivingEntity.class,boolean.class);
            choose.setAccessible(true);
            choose.invoke(dog,level,technique,target,false);
        }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
        start=level.getGameTime();
        armed=true;
        tell=dog.tell();
        check(dog.move()==technique && tell>0,MojitoRules.key(technique));
        finish=tell+switch(technique){
            case SWEEP -> SWEEP_TICKS+1;
            case CHOP -> CHOP_CRACK+1;
            case SHAKE -> 5;
            case POUNCE -> POUNCE_TICKS+9;
            case BOLTS -> BOLT_EVERY*2+3;
            case DIG -> DIG_TICKS;
            case CHASE -> CHASE_TICKS-1;
            case HOWL -> HOWL_EVERY*2;
            case ZOOMIES -> ZOOM_TICKS+2;
            default -> 13;
        };
    }

    private long age(){return level.getGameTime()-start;}
    @Override protected void verifyTick(){
        if(!armed || done)return;
        int t=(int)age();
        String what=MojitoRules.key(technique)+" dodge="+evade;
        check(dog.isAlive() && target.isAlive(),what+" lost participant");
        if(t<tell){
            check(dog.move()==technique && dog.tell()==tell,what+" windup interrupted");
            check(target.getHealth()==HEALTH,what+" early hit at "+t);
        }
        if(evade){
            switch(technique){
                case SWEEP,HOWL -> {if(t>=tell-1 && t<=finish)moveTarget(origin.add(0,1.12,5.64));}
                case CHOP -> {if(t==tell-2)moveTarget(origin.add(3.13,0,5));}
                case POUNCE -> {if(t==tell-1)moveTarget(origin.add(-12.25,0,-8.25));}
                case FETCH -> {if(t==tell-2)moveTarget(origin.add(7.15,0,8));}
                case SHAKE,CHASE -> {if(t==tell-3)moveTarget(origin.add(0,0,15));}
                case BOLTS -> {if(t==tell+1)moveTarget(origin.add(-18.5,0,18.5));}
            }
        }
        if(first<0 && target.getHealth()<HEALTH)first=t;
        if(t>=finish){
            if(technique!=DIG && technique!=ZOOMIES){
                check(evade?first<0:first>=tell,what+" first "+first+" end "+finish+" hp "+target.getHealth());
                if(evade)escapes++;else contacts++;
            }
            done=true;
            System.out.println("Grove "+what+" first "+first+" hp "+target.getHealth());
        }
    }
}
