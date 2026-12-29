package dev.wildercord.aura.world;

import static dev.wildercord.content.WildercordSounds.house;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.aura.world.SectDuty.*;
import static dev.wildercord.aura.world.SectErrand.*;
import static dev.wildercord.aura.world.SectHearth.noise;

/** Supplies have a physical source and an actual trip home. Reserved
 * game belongs to one school's woodland or pond. No hostile goal,
 * targeting of livestock or ability to loot another player's drops. */
public final class SectGather {
    private static final SectDay.Plan STORE=SectDay.doAt(DELIVER,66,-20,0,-1);
    private static final SectDay.Plan BASKET=SectDay.doAt(DELIVER,67,-20,0,-1);
    private static final SectDay.Plan CRATE=SectDay.doAt(DELIVER,68,-20,0,-1);
    private static final SectDay.Plan BASIN=SectDay.doAt(WATER,68,-10,1,0);
    private long day=Long.MIN_VALUE;
    private SectErrand task=NONE;
    private int work,visits,catches;
    private boolean returning,finished,greens;
    private SectDay.Plan row;
    private Mob quarry;
    private long approaching;
    private long lastRestock=Long.MIN_VALUE;
    private boolean grounds;

    public SectErrand errand(){return task;}
    public boolean carrying(){return returning;}
    public boolean finished(){return finished;}
    public int deliveries(){return visits;}
    public int catches(){return catches;}
    void grounds(boolean open){grounds=open;}
    boolean grounds(){return grounds;}

    private static String tag(long address){return "wildercord.glade."+address;}

    public static void seed(WorldGenLevel level,long address,BlockPos pos,boolean fish){
        Mob mob=(fish?EntityTypes.SALMON:EntityTypes.RABBIT).create(level.getLevel(),EntitySpawnReason.STRUCTURE);
        if(mob==null)return;
        mob.snapTo(pos.getX()+.5,pos.getY()+(fish?.23:0),pos.getZ()+.5,0,0);
        mob.setPersistenceRequired();
        mob.addTag(tag(address));
        mob.setHomeTo(pos,fish?4:9);
        level.addFreshEntityWithPassengers(mob);
    }

    /** A named, bucketed, leashed or ridden animal leaves the hunt
     * permanently. A player can also simply lead it out of the grove. */
    public static boolean eligible(Mob animal,long address,boolean fish){
        if(animal.getType()!=(fish?EntityTypes.SALMON:EntityTypes.RABBIT)
                || !animal.isAlive() || animal.isBaby() || !animal.entityTags().contains(tag(address)))return false;
        if(animal.isLeashed() || animal.hasCustomName() || animal.isPassenger() || animal.isVehicle()
                || animal instanceof AbstractFish f && f.fromBucket()){
            animal.removeTag(tag(address));
            return false;
        }
        return !fish || animal.isInWater();
    }

    private List<Mob> prey(ServerLevel level,SectMember who,boolean fish){
        var patch=fish?new AABB(net.minecraft.world.phys.Vec3.atCenterOf(who.local(24,-30).below(2)),net.minecraft.world.phys.Vec3.atCenterOf(who.local(33,-23))):
            new AABB(net.minecraft.world.phys.Vec3.atCenterOf(who.local(-111,-23).below()),net.minecraft.world.phys.Vec3.atCenterOf(who.local(-82,23).above(5)));
        return level.getEntitiesOfClass(Mob.class,patch,m->eligible(m,who.address(),fish));
    }

    void update(SectMember who,ServerLevel level,long time){
        if(!grounds || !who.rank().sword())return;
        int tick=Math.floorMod(time,24000);
        if(tick<4980 || tick>=8250)return;
        long today=Math.floorDiv(time,24000L);
        if(!returning && day!=today){
            task=duty(who.person(),today,who.campus());
            day=today;
            finished=task==NONE;
            work=0;
            greens=false;
            row=null;
            quarry=null;
            if(!finished)who.reconsider();
        }
        if(finished)return;
        if(task==HARVEST){
            if(approaching>level.getGameTime() || !who.local(95,-5).closerToCenterThan(who.position(),25))return;
            approaching=level.getGameTime()+40;
            if(!returning && row==null)row=ripe(level,who,false);
            return;
        }
        if(returning || task!=GAME && task!=FISHING)return;
        boolean fish=task==FISHING;
        BlockPos target=who.local(task.stop.x(),task.stop.z());
        if(!target.closerToCenterThan(who.position(),fish?7:22))return;
        if(level.getGameTime()<approaching)return;
        approaching=level.getGameTime()+8;
        var herd=prey(level,who,fish);
        // One replacement at most per shift. Only replenish a live
        // habitat and only with the world's mob spawning rule enabled.
        if(herd.size()<3 && lastRestock!=today && level.getGameRules().get(GameRules.SPAWN_MOBS)
                && level.getGameRules().get(GameRules.MOB_DROPS)){
            lastRestock=today;
            var nursery=fish?who.local(28,-28).below():who.local(-101,-5);
            if(fish?level.getFluidState(nursery).is(FluidTags.WATER):
                    level.getBlockState(nursery).canBeReplaced() &&
                        (level.getBlockState(nursery.below()).is(Blocks.GRASS_BLOCK) || level.getBlockState(nursery.below()).is(Blocks.MOSS_BLOCK)))
                seed(level,who.address(),nursery,fish);
        }
        if(fish){
            // A salmon can linger in the far corner indefinitely. Recheck
            // the nearest open route to the float even if our first pick
            // is still in the pond. Hunting keeps its existing quarry.
            var bait=Vec3.atCenterOf(who.local(29,-26).below());
            quarry=herd.stream().filter(f->PondLine.clear(level,f,bait))
                .min(Comparator.comparingDouble(f->f.distanceToSqr(bait))).orElse(null);
        }else{
            Mob next=who.outing.signal(who,herd);
            if(next==null && quarry!=null && herd.contains(quarry))return;
            if(next==null)next=herd.stream().min(Comparator.comparingDouble(who::distanceToSqr)).orElse(null);
            if(next!=quarry)who.reconsider();
            quarry=next;
        }
    }

    public boolean active(long time){
        int t=Math.floorMod(time,24000);
        return grounds && task!=NONE && !finished && (returning?t>=550 && t<15800:
            Math.floorDiv(time,24000L)==day && t>=4980 && t<8250);
    }

    SectDay.Plan choose(SectMember m,SectDay.Plan prior,long time){
        if(!active(time) || prior.duty()==SLEEP || prior.event()!=SectDay.Incident.NONE)return prior;
        if(task==HARVEST && row!=null && Math.floorDiv(time,24000L)==day && Math.floorMod(time,24000)<8250)
            return row;
        if(returning)return switch(task){
            case WATERCOURSE->BASIN;
            case FISHING->BASKET;
            case HARVEST->CRATE;
            default->STORE;
        };
        if(task==GAME && quarry!=null && quarry.isAlive()){
            var prey=quarry.blockPosition();
            var other=prey.subtract(m.local(0,0));
            boolean near=m.distanceToSqr(quarry)<=5.5 && m.hasLineOfSight(quarry);
            var at=near?m.blockPosition().subtract(m.local(0,0)):other;
            int x=m.across(at),z=m.inward(at);
            var look=prey.subtract(m.blockPosition());
            return SectDay.doAt(near?TAKE:STALK,x,z,m.across(look),m.inward(look));
        }
        return task.stop;
    }

    SectDuty travel(SectDay.Plan plan){
        if(plan==BASIN)return WATER;
        if(plan==BASKET)return CREEL;
        if(plan==STORE)return HAUL;
        if(plan==CRATE)return PROVISIONS;
        if(plan==WATERCOURSE.stop)return FETCH;
        if(plan.duty()==STALK || plan.duty()==TAKE)return HUNT;
        return TRAVEL;
    }

    void work(SectMember m,ServerLevel level,SectDay.Plan plan,long time){
        if(!active(time))return;
        if(plan==STORE || plan==BASIN || plan==BASKET || plan==CRATE){
            if(++work<31)return;
            var kitchen=SectPantry.of(level);
            // Delivery can never work remotely. If the larder is
            // already full, share the surplus with the class instead.
            boolean stored=kitchen.bring(m.address(),task.supply,task.amount);
            if(!stored)m.life().feed(3,level.getGameTime());
            if(task==HARVEST && greens)kitchen.bring(m.address(),SectPantry.Supply.GREENS,1);
            noise(level,m.blockPosition(),plan==BASIN?house("pour",SoundEvents.BUCKET_EMPTY):house("latch",SoundEvents.BARREL_CLOSE),.4F);
            m.life().brighten(level.getGameTime());
            m.life().improve(35,level.getGameTime());
            m.updateFitness();
            finished=true;
            returning=false;
            visits++;
            m.outing.delivered(m,task,stored);
            m.reconsider();
            return;
        }
        if(plan.equals(row)){
            reap(level,m);
            return;
        }
        if(returning || plan!=task.stop && plan.duty()!=TAKE && plan.duty()!=STALK)return;
        switch(task){
            case GAME -> hunt(level,m,plan.duty()==TAKE);
            case FISHING -> fish(level,m);
            case WATERCOURSE -> draw(level,m);
            default -> {}
        }
    }

    private void loaded(SectMember m){
        returning=true;
        m.outing.packed(m,quarry);
        quarry=null;
        work=0;
        m.reconsider();
    }

    private void hunt(ServerLevel level,SectMember m,boolean near){
        if(!near || quarry==null || !eligible(quarry,m.address(),false))return;
        double dx=quarry.getX()-m.getX(),dz=quarry.getZ()-m.getZ();
        m.face((float)Math.toDegrees(Math.atan2(-dx,dz)));
        var stroke=m.practice(0);
        if(stroke.offset()<-.5 || stroke.offset()>=.5 || level.getGameTime()-m.changed()<4
                || m.distanceToSqr(quarry)>6.25 || !m.hasLineOfSight(quarry))return;
        // The visible throw already displaced air on its own clock.
        // Only a confirmed catch gets a second, material contact sound.
        var contact=quarry.position().add(0,quarry.getBbHeight()*.5,0);
        if(catchOne(level,m,false)){
            FenceSound.at(level,contact,FenceSound.Cut.CHECK,false,.24+stroke.force()*.12,1.05);
            loaded(m);
        }
    }

    private void fish(ServerLevel level,SectMember m){
        var water=m.local(29,-26).below();
        if(!level.getFluidState(water).is(FluidTags.WATER))return;
        work+=1+m.outing.lend(m,SectOuting.Job.POND,25);
        if(work%23==3)splash(level,water,2);
        if(work<59 || quarry==null || !level.getGameRules().get(GameRules.MOB_DROPS)
                || !eligible(quarry,m.address(),true))return;
        var bait=Vec3.atCenterOf(water);
        if(!PondLine.clear(level,quarry,bait))return;
        double gap=quarry.distanceToSqr(bait);
        if(gap>.49){
            quarry.setDeltaMovement(PondLine.draw(quarry.position(),bait));
            if(work%7==0)splash(level,quarry.blockPosition().atY(water.getY()),1);
        }
        if(work<139 || !PondLine.close(m.distanceToSqr(quarry),gap))return;
        splash(level,quarry.blockPosition().atY(water.getY()),14);
        noise(level,water,house("catch",SoundEvents.FISHING_BOBBER_RETRIEVE),.6F);
        if(catchOne(level,m,true))loaded(m);
    }

    private boolean catchOne(ServerLevel level,SectMember m,boolean fish){
        if(!level.getGameRules().get(GameRules.MOB_DROPS))return false;
        var space=quarry.getBoundingBox().inflate(1.25);
        var before=new HashSet<>(level.getEntitiesOfClass(ItemEntity.class,space));
        var loot=fish?Items.SALMON:Items.RABBIT;
        if(!quarry.hurtServer(level,level.damageSources().mobAttack(m),14) || quarry.isAlive())return false;
        for(var entity:level.getEntitiesOfClass(ItemEntity.class,space)){
            if(before.contains(entity) || !entity.getItem().is(loot) || entity.getAge()!=0)continue;
            entity.getItem().shrink(1);
            if(entity.getItem().isEmpty())entity.discard();
            catches++;
            return true;
        }
        return false;
    }

    private static void splash(ServerLevel level,BlockPos water,int count){
        level.sendParticles(ParticleTypes.SPLASH,water.getX()+.5,water.getY()+1,water.getZ()+.5,count,.22,.1,.22,.09);
    }

    private void draw(ServerLevel level,SectMember m){
        var basin=m.local(96,-3).below();
        if(!level.getFluidState(basin).is(FluidTags.WATER) || !level.getFluidState(basin).isSource())return;
        work+=1+m.outing.lend(m,SectOuting.Job.SPRING,26);
        if(work%13==0)splash(level,basin,3);
        if(work>=96){
            noise(level,basin,house("pour",SoundEvents.BUCKET_FILL),.56F);
            splash(level,basin,12);
            loaded(m);
        }
    }

    private static boolean ready(ServerLevel level,BlockPos p,boolean carrot){
        var state=level.getBlockState(p);
        var crop=carrot?Blocks.CARROTS:Blocks.WHEAT;
        return state.is(crop) && ((CropBlock)crop).isMaxAge(state);
    }

    private static SectDay.Plan ripe(ServerLevel level,SectMember m,boolean carrot){
        // Work in from the path. Move down the row until the first
        // complete ripe sheaf is found. Rows are never force-grown.
        for(int z=-6;z>=-21;z--){
            int x=carrot?106:92;
            if(ready(level,m.local(x,z),carrot) && ready(level,m.local(x+1,z),carrot)
                    && ready(level,m.local(x+2,z),carrot)){
                if(z==-6)return SectDay.doAt(GARDEN,x,-5,0,-1);
                return SectDay.doAt(GARDEN,carrot?x-1:x+3,z,carrot?1:-1,0);
            }
        }
        return null;
    }

    private void reap(ServerLevel level,SectMember m){
        if(!level.getGameRules().get(GameRules.MOB_GRIEFING))return;
        work+=1+m.outing.lend(m,SectOuting.Job.FIELD,25);
        if(work<89)return;
        work=0;
        boolean carrot=returning;
        int z=row.z()+row.lookZ(),start=carrot?106:92;
        for(int x=start;x<start+3;x++)if(!ready(level,m.local(x,z),carrot)){
            row=null;
            return;
        }
        for(int x=start;x<start+3;x++){
            var p=m.local(x,z);
            level.setBlock(p,(carrot?Blocks.CARROTS:Blocks.WHEAT).defaultBlockState(),3);
            level.sendParticles(ParticleTypes.COMPOSTER,p.getX()+.5,p.getY()+.5,p.getZ()+.5,6,.24,.2,.24,.024);
        }
        noise(level,m.blockPosition(),house("leaf",SoundEvents.CROP_BREAK),.4F);
        greens=carrot;
        row=carrot?null:ripe(level,m,true);
        loaded(m);
    }

    void write(ValueOutput out){
        out.putBoolean("Foraging",grounds);
        out.putBoolean("Carrots",greens);
        out.putLong("RotationDay",day);
        out.putLong("Replenished",lastRestock);
        out.putInt("Errand",task.ordinal());
        out.putInt("TripWork",work);
        out.putInt("Catches",catches);
        out.putInt("Homecomings",visits);
        out.putBoolean("OnReturn",returning);
        out.putBoolean("Unpacked",finished);
    }
    void read(ValueInput in){
        grounds=in.getBooleanOr("Foraging",false);
        greens=in.getBooleanOr("Carrots",false);
        day=in.getLongOr("RotationDay",Long.MIN_VALUE);
        lastRestock=in.getLongOr("Replenished",Long.MIN_VALUE);
        task=SectErrand.of(in.getIntOr("Errand",0));
        work=Math.clamp(in.getIntOr("TripWork",0),0,180);
        catches=Math.max(0,in.getIntOr("Catches",0));
        visits=Math.max(0,in.getIntOr("Homecomings",0));
        returning=in.getBooleanOr("OnReturn",false);
        finished=in.getBooleanOr("Unpacked",false);
    }
}
