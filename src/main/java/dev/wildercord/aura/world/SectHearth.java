package dev.wildercord.aura.world;

import static dev.wildercord.content.WildercordSounds.house;

import dev.wildercord.aura.world.SectDay.Plan;
import dev.wildercord.aura.world.SectPantry.Dish;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import static dev.wildercord.aura.world.SectDuty.*;

/** The kitchen is a four-stop job. Only time spent at the right
 * workstation advances the recipe. Save the whole unfinished batch,
 * including the elapsed strokes, on the cook. */
final class SectHearth {
    private static final Plan LARDER=SectDay.doAt(DELIVER,66,-20,0,-1);
    private static final Plan BOARD=SectDay.doAt(PREPARE,67,-16,-1,0);
    private static final Plan FIRE=SectDay.doAt(COOK,68,-12,1,0);
    private static final Plan BELL=SectDay.doAt(SERVE,67,-9,-1,0);
    private static final Plan TIDY=SectDay.doAt(DELIVER,67,-7,1,0);
    private static final Plan TASTE=SectDay.at(EAT,SectDay.Place.TABLE,1,0);
    private static final Plan HUNGRY=SectDay.at(WAIT,SectDay.Place.TABLE,1,0);
    private static final Plan STAY=SectDay.at(LISTEN,SectDay.Place.TABLE,1,0);
    private long shift=Long.MIN_VALUE;
    private int stage,ticks,chewing;
    private Dish batch=Dish.NONE;
    private Dish last=Dish.NONE;
    private boolean missing;
    private long nextCheck;

    Dish last(){return last;}
    boolean working(){return batch!=Dish.NONE;}
    boolean canHelp(Plan plan){return plan==LARDER || plan==BOARD || plan==FIRE;}
    boolean canSplit(Plan plan){return plan==TASTE && chewing==0;}
    void shared(Dish dish){last=dish;missing=false;chewing=0;}
    boolean movingPot(Plan task){return task==BOARD || task==BELL || task==FIRE;}
    boolean dining(Plan task){return task==TASTE || task==STAY || task==HUNGRY;}

    Plan choose(SectMember cook,Plan calendar,long time){
        if(calendar.duty()==SLEEP || calendar.event()!=SectDay.Incident.NONE)return calendar;
        int t=Math.floorMod(time,24000);
        var life=cook.life();
        long now=cook.level().getGameTime();
        if(working() && t<16300 && (!missing || now>=nextCheck))return switch(stage){
            case 1->BOARD;
            case 2->FIRE;
            default->BELL;
        };
        if(calendar.duty()==COOK){
            if(shift!=Math.floorDiv(time,24000) && (!missing || now>=nextCheck))return LARDER;
            return life.hungry()?meal(life,now):TIDY;
        }
        if(calendar.duty()==EAT || chewing>0 && t<16500)return meal(life,now);
        if(life.hungry() && t>=900 && t<15300 && !life.ateRecently(now)
                && (!missing || now>=nextCheck))return TASTE;
        if(life.tired() && t>1870 && t<11000 && calendar.duty()==DRILL)
            return SectDay.at(SNOOZE,SectDay.Place.MARK,0,0);
        return calendar;
    }

    private Plan meal(DiscipleLife member,long now){
        if(chewing>0)return TASTE;
        if(member.ateRecently(now) || member.full())return STAY;
        return missing && now<nextCheck?HUNGRY:TASTE;
    }

    void pause(){chewing=0;}

    void work(ServerLevel level,SectMember cook,Plan task,long time){
        long now=level.getGameTime();
        long address=cook.address();
        if(task==TASTE){
            if(chewing==0){
                Dish dish=SectPantry.of(level).serve(address,cook.life(),now);
                if(dish==Dish.NONE){
                    missing=true;
                    nextCheck=now+320;
                    cook.reconsider();
                    return;
                }
                cook.updateFitness();
                missing=false;
                chewing=124;
                last=dish;
            }
            if(chewing%34==24){
                steam(level,cook.blockPosition(),1.2,1);
                noise(level,cook.blockPosition(),SoundEvents.GENERIC_EAT.value(),.12F);
            }
            if(--chewing==0)cook.reconsider();
            return;
        }
        chewing=0;
        if(task==LARDER){
            if(++ticks<60)return;
            ticks=0;
            var store=SectPantry.of(level);
            batch=store.reserve(address);
            if(batch==Dish.NONE){
                missing=true;
                nextCheck=now+340;
                if(store.at(address).portions()>=24)shift=Math.floorDiv(time,24000);
            }else{
                stage=1;
                missing=false;
                noise(level,cook.local(66,-21),house("unlatch",SoundEvents.BARREL_OPEN),.36F);
            }
            cook.reconsider();
        }else if(task==BOARD){
            ticks+=1+cook.outing.lend(cook,SectOuting.Job.POT,28);
            if(ticks%15==6){
                noise(level,cook.blockPosition(),house("chop",SoundEvents.WOOD_HIT),.42F);
                var board=cook.local(66,-16);
                level.sendParticles(ParticleTypes.COMPOSTER,board.getX()+.5,board.getY()+1.05,
                    board.getZ()+.5,2,.23,.05,.23,.012);
            }
            if(ticks>=112)advance(cook,2);
        }else if(task==FIRE){
            BlockPos range=cook.local(69,-12);
            if(!level.getBlockState(range).is(Blocks.SMOKER) && !level.getBlockState(range.above()).is(Blocks.CAULDRON)){
                missing=true;
                nextCheck=now+1800;
                cook.reconsider();
                return;
            }
            missing=false;
            ticks+=1+cook.outing.lend(cook,SectOuting.Job.POT,33);
            if(ticks%7==0)steam(level,range,2,3);
            if(ticks%36==4)noise(level,range,house("stir",SoundEvents.BUBBLE_COLUMN_BUBBLE_POP),.46F);
            if(ticks>=154)advance(cook,3);
        }else if(task==BELL && ++ticks>=76){
            SectPantry.of(level).finish(address,batch);
            cook.outing.cooked(cook,batch);
            batch=Dish.NONE;
            shift=Math.floorDiv(time,24000);
            cook.life().brighten(now);
            steam(level,cook.local(66,-9),1.15,6);
            noise(level,cook.blockPosition(),house("chit",SoundEvents.NOTE_BLOCK_BELL.value()),.41F);
            advance(cook,0);
        }
    }

    private void advance(SectMember cook,int to){
        stage=to;
        ticks=0;
        cook.reconsider();
    }

    private static void steam(ServerLevel level,BlockPos p,double top,int count){
        level.sendParticles(ParticleTypes.POOF,p.getX()+.5,p.getY()+top,p.getZ()+.5,
            count,.19,.08,.19,.013);
    }

    static void noise(ServerLevel level,BlockPos p,SoundEvent event,float volume){
        level.playSound(null,p,event,SoundSource.NEUTRAL,volume,.87F+level.getRandom().nextFloat()*.19F);
    }

    void write(ValueOutput out){
        out.putLong("CookedDay",shift);
        out.putInt("Recipe",batch.ordinal());
        out.putInt("Stove",stage);
        out.putInt("Minutes",ticks);
        out.putInt("Dish",last.ordinal());
    }
    void read(ValueInput in){
        shift=in.getLongOr("CookedDay",Long.MIN_VALUE);
        batch=Dish.read(in.getIntOr("Recipe",0));
        stage=Math.clamp(in.getIntOr("Stove",0),batch==Dish.NONE?0:1,3);
        ticks=Math.clamp(in.getIntOr("Minutes",0),0,154);
        last=Dish.read(in.getIntOr("Dish",0));
    }
}
