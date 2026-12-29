package dev.wildercord.aura.world;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.OathForm.House;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.EnumSet;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Only the four knights stationed here practise. They still use their
 * ordinary targets and defences. An alarm interrupts both participants.
 * Nothing in a training pass can damage a player, spectator or partner. */
public final class OrderDrill extends Goal {
    public record Session(BlockPos court,long start,int partner){}
    private static final class Data {
        static final AttachmentType<BlockPos> HOME=AttachmentRegistry.create(Wildercord.id("order_station"),
            b->b.persistent(BlockPos.CODEC));
        static final AttachmentType<Session> PASS=AttachmentRegistry.create(Wildercord.id("order_drill"),
            b->b.syncWith(StreamCodec.composite(BlockPos.STREAM_CODEC,Session::court,
                ByteBufCodecs.VAR_LONG,Session::start,ByteBufCodecs.VAR_INT,Session::partner,
                Session::new),AttachmentSyncPredicate.all()));
        static final AttachmentType<Long> LANDED=AttachmentRegistry.create(Wildercord.id("order_boot"));
        static void init(){}
    }
    public static void init(){Data.init();}
    public static void place(Mob knight,BlockPos court){
        if(knight!=null)knight.setAttached(Data.HOME,court);
    }
    public static boolean posted(Mob knight){return knight.hasAttached(Data.HOME);}
    public static Session current(Mob knight){return knight.getAttached(Data.PASS);}
    private final Mob self;
    private long next;
    private int pause;

    OrderDrill(Mob self){
        this.self=self;
        setFlags(EnumSet.of(Flag.LOOK,Flag.MOVE,Flag.JUMP));
    }
    private static boolean free(Mob mob){
        return mob.isAlive() && !mob.isNoAi() && !mob.isPassenger() && !mob.isInWater()
            && mob.getTarget()==null && mob instanceof OathForm.Knight k && k.move()<=0;
    }
    @Override public boolean canUse(){
        return self.hasAttached(Data.HOME) && free(self);
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}

    private void finish(){
        Session s=self.removeAttached(Data.PASS);
        if(s==null)return;
        next=self.level().getGameTime()+43;
        if(self.level().getEntity(s.partner) instanceof Mob other){
            Session t=current(other);
            if(t!=null && t.partner==self.getId() && t.start==s.start)other.removeAttached(Data.PASS);
        }
    }
    @Override public void stop(){finish();}

    private void step(Vec3 mark,float yaw,double speed){
        self.getNavigation().stop();
        Vec3 delta=mark.subtract(self.position()).multiply(1,0,1);
        if(delta.lengthSqr()>speed*speed)delta=delta.normalize().scale(speed);
        self.setDeltaMovement(0,Math.min(0,self.getDeltaMovement().y),0);
        if(delta.lengthSqr()>1.0e-9)self.move(MoverType.SELF,delta);
        self.setYRot(yaw);
        self.setYBodyRot(yaw);
        self.setYHeadRot(yaw);
    }

    private void prepare(ServerLevel level,KnightPass pass,House house,BlockPos court,long now){
        var mark=pass.mark(house,0);
        Vec3 origin=mark.in(court);
        double distance=self.distanceToSqr(origin);
        // A heavy suit may finish its navigation several steps off the
        // mark. Walk in the last few paces if there is a clear approach.
        if(distance>16 || Math.abs(origin.y-self.getY())>.11 || distance>1.0 &&
                !level.noCollision(self,self.getBoundingBox().expandTowards(origin.subtract(self.position())))){
            if(--pause<=0){
                self.getNavigation().moveTo(origin.x,origin.y,origin.z,.76);
                pause=19;
            }
            return;
        }
        step(origin,Mth.rotLerp(.36F,self.getYRot(),mark.yaw()),.202);
        if(house!=pass.lead() || distance>.001 || !self.onGround() || now<next)return;
        next=now+9;
        if(!level.isBrightOutside())return;
        Vec3 other=pass.mark(pass.reply(),0).in(court);
        for(var mob:level.getEntitiesOfClass(Mob.class,AABB.ofSize(other,1,2,1))){
            if(!free(mob) || current(mob)!=null || ((OathForm.Knight)mob).house()!=pass.reply()
                    || !court.equals(mob.getAttached(Data.HOME)) || mob.distanceToSqr(other)>.001 || !mob.onGround())continue;
            long start=now+(house==House.FALCON?14:6);
            self.setAttached(Data.PASS,new Session(court,start,mob.getId()));
            mob.setAttached(Data.PASS,new Session(court,start,self.getId()));
            break;
        }
    }

    @Override public void tick(){
        if(!(self.level() instanceof ServerLevel level))return;
        var home=self.getAttached(Data.HOME);
        if(home==null || !free(self)){finish();return;}
        var house=((OathForm.Knight)self).house();
        var pass=KnightPass.of(house);
        var s=current(self);
        long now=level.getGameTime();
        if(s==null){prepare(level,pass,house,home,now);return;}
        long elapsed=now-s.start;
        if(elapsed>pass.duration() || !(level.getEntity(s.partner) instanceof Mob other) || !free(other)){
            finish();
            return;
        }
        Session t=current(other);
        if(t==null || t.partner!=self.getId() || t.start!=s.start){finish();return;}
        int age=(int)elapsed;
        var mark=pass.mark(house,age);
        Vec3 at=mark.in(home);
        if(self.distanceToSqr(at)>1.12 || Math.abs(self.getY()-at.y)>.36){finish();return;}
        step(at,mark.yaw(),.61);
        if(self.distanceToSqr(at)>.031){finish();return;}
        self.setAttached(Data.LANDED,now);
        // Resolve on the second arrival regardless of entity tick order.
        if(other.getAttachedOrElse(Data.LANDED,-1L)!=now)return;
        for(var touch:pass.touches()){
            if(!touch.ring() || age!=touch.tick())continue;
            Vec3 point=Vec3.atBottomCenterOf(home).add(touch.point());
            boolean shield=touch.part().equals("board");
            boolean last=pass.duration()-age<52;
            level.playSound(null,point.x,point.y,point.z,
                shield?SoundEvents.SHIELD_BLOCK.value():SoundEvents.ANVIL_LAND,
                SoundSource.NEUTRAL,shield?.84F:.28F,(pass.lead()==House.FALCON?1.32F:.86F)+age%4*.09F);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,point.x,point.y,point.z,
                last?14:7,.065,.1,.074,.125);
            for(Mob actor:new Mob[]{self,other}){
                var floor=level.getBlockState(actor.blockPosition().below());
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,floor),
                    actor.getX(),actor.getY()+.041,actor.getZ(),6,.24,.04,.28,.098);
            }
            OathholdCitizen.watchDrill(level,home,point,last?3:touch.hook()!=0 || touch.depth()<32?2:1);
        }
    }
}
