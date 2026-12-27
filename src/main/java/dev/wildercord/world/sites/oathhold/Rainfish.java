package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.RainCourse.*;

/** The crossing and the glider use the same seat and clearance.
 * No loaded-world assumptions at the far end of a journey. A missing
 * landing or a closed route turns the fish around with its rider. */
public final class Rainfish extends Entity {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,Wildercord.id("rainfish"));
    public static final EntityType<Rainfish> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
        EntityType.Builder.<Rainfish>of(Rainfish::new,MobCategory.MISC)
            .sized(1.59F,1.076F).noLootTable().noSummon().fireImmune()
            .updateInterval(1).clientTrackingRange(10).build(KEY));
    private static final EntityDataAccessor<Integer> GUIDE=SynchedEntityData.defineId(Rainfish.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MODE=SynchedEntityData.defineId(Rainfish.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CHART=SynchedEntityData.defineId(Rainfish.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BANK=SynchedEntityData.defineId(Rainfish.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIGHTS=SynchedEntityData.defineId(Rainfish.class,EntityDataSerializers.INT);
    private static final int FERRY=1,BACK=2,KEEPER=4,STORM=8,DETOUR=16,SAPLING=32;
    private int stalled,held;
    private BlockPos home;
    private double lane,speed=.662;

    private Rainfish(EntityType<? extends Rainfish> type,Level level){
        super(type,level);
        setNoGravity(true);
    }
    static void init(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder d){
        d.define(GUIDE,-1);d.define(CHART,0);d.define(MODE,0);d.define(BANK,0);d.define(LIGHTS,0);
    }
    private boolean flag(int mask){return (getEntityData().get(MODE)&mask)!=0;}
    private int owner(){return getEntityData().get(GUIDE);}
    public boolean keeper(){return flag(KEEPER);}
    public boolean slip(){return flag(SAPLING);}
    public boolean inbound(){return flag(BACK);}
    public boolean passage(){return flag(FERRY);}
    public boolean courseOpen(){return passage() && !flag(DETOUR) && !inbound();}
    public boolean storm(){return flag(STORM);}
    public float bank(){return getEntityData().get(BANK)*.01F;}
    public int progress(){return getEntityData().get(CHART);}
    public int lights(){return getEntityData().get(LIGHTS);}

    private static boolean inView(ServerLevel level,AABB hull){
        return hull.minY>=level.getMinY() && hull.maxY<=level.getMaxY()+1 &&
            level.getWorldBorder().isWithinBounds(hull) &&
            level.hasChunksAt(BlockPos.containing(hull.minX,hull.minY,hull.minZ),
                BlockPos.containing(hull.maxX,hull.maxY,hull.maxZ));
    }
    private static boolean clear(ServerLevel level,Entity self,AABB hull){
        if(!inView(level,hull) || !level.noCollision(self,hull))return false;
        for(var cell:BlockPos.betweenClosed(BlockPos.containing(hull.minX,hull.minY,hull.minZ),
            BlockPos.containing(hull.maxX,hull.maxY,hull.maxZ))){
            if(!level.getFluidState(cell).isEmpty())return false;
        }
        return true;
    }
    static boolean ferry(ServerPlayer p,BlockPos home,boolean back){
        if(!EchoWhale.ready(p) || p.level().dimension()!=Level.OVERWORLD)return false;
        int story=FirstRain.pages(p);
        if(!back && (story&RainLog.MASTER)==0)return false;
        int mode=FERRY;
        if(back){
            mode|=BACK;
            if((story&(RainLog.ASKED|RainLog.RETURN))==RainLog.ASKED)
                mode|=(story&RainLog.HOME)!=0?KEEPER:SAPLING;
        }
        int start=back?LENGTH:0;
        Vec3 berth=course(home,start,0);
        if(!berth.closerThan(p.position(),9.25))return false;
        var seat=mount(p,berth,bearing(start)+(back?180:0),mode,start,home);
        if(seat==null)return false;
        Daybreak.say(p,back?seat.keeper()?"Tam   ·   Keep talking, I'm all ears.":"Rei   ·   Head for home. I'll put the kettle on.":
            "Rei   ·   Look east. Aim through the arches or bank with left and right. I'll see you on the other side.");
        return true;
    }
    static boolean launch(ServerPlayer p,boolean storm){
        if(!EchoWhale.ready(p) || !p.level().canSeeSky(p.blockPosition())){
            Daybreak.say(p,"She needs to see sky. Try a clearing with room for her wings.");
            return false;
        }
        var seat=mount(p,p.position(),p.getYRot(),storm?STORM:0,0,null);
        if(seat==null)return false;
        Daybreak.say(p,storm?"The Storm Conductor gives her twelve more seconds. Dive and rise. Hold back to glide down.":
            "Dive to build speed. Rise to spend it. Hold back for a gentle descent.");
        return true;
    }
    private static Rainfish mount(ServerPlayer p,Vec3 at,float dir,int mode,int tick,BlockPos home){
        var level=p.level();
        if(!clear(level,p,space(at))){
            Daybreak.say(p,"There's something in the way. She needs three clear blocks above her back.");
            return null;
        }
        var seat=new Rainfish(TYPE,level);
        seat.home=home;
        var data=seat.getEntityData();
        data.set(GUIDE,p.getId());data.set(MODE,mode);data.set(CHART,tick);
        seat.setPos(at);
        seat.setYRot(dir);
        seat.setOldPosAndRot();
        if(!level.addFreshEntity(seat))return null;
        if(!p.startRiding(seat,false,true)){
            seat.discard();
            Daybreak.say(p,"Steady. A moment to untangle the reins.");
            return null;
        }
        seat.protect(p);
        level.playSound(null,p.blockPosition(),SoundEvents.DOLPHIN_JUMP,SoundSource.PLAYERS,.83F,1.49F);
        return seat;
    }

    private void protect(ServerPlayer p){
        p.resetFallDistance();
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,644,0,false,false,true));
    }
    private void land(){
        if(getFirstPassenger() instanceof ServerPlayer rider && rider.isAlive())protect(rider);
        ejectPassengers();
        discard();
    }
    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel l))return;
        if(!(getFirstPassenger() instanceof ServerPlayer p) || p.getId()!=owner() || !p.isAlive() ||
                p.isRemoved() || p.isSpectator() || p.isSleeping() || p.isFallFlying() ||
                OathholdJustice.isImprisoned(p) || tickCount>2080){
            land();return;
        }
        p.resetFallDistance();
        if(tickCount%39==1)protect(p);
        if(passage())pass(l,p);else glideFree(l,p);
        if(!isRemoved() && tickCount%3==1){
            var wake=position().add(Vec3.directionFromRotation(0,getYRot()).scale(-2.15));
            l.sendParticles(storm()?ParticleTypes.ELECTRIC_SPARK:ParticleTypes.END_ROD,wake.x,wake.y+.71,wake.z,2,.427,.133,.451,.017);
        }
    }
    private boolean dock(ServerLevel l,boolean back){
        var q=back?home.offset(FairDay.KOI.x+10,20,FairDay.KOI.z-3):
            home.offset(FigIsland.MOOR_X-3,FigIsland.DECK+1,FigIsland.MOOR_Z);
        var deck=BlockPos.containing(course(home,back?0:LENGTH,0)).below();
        return l.hasChunkAt(q) && l.hasChunkAt(deck) && l.getBlockState(q).is(Blocks.LODESTONE) &&
            (back?l.getBlockState(deck).isSolidRender():l.getBlockState(deck).is(Blocks.SEA_LANTERN));
    }
    private void wheel(ServerPlayer p){
        if(flag(DETOUR)){
            Daybreak.say(p,"Rei   ·   The way is blocked on both sides. Keep the little feather. It'll see you down gently.");
            land();
            return;
        }
        getEntityData().set(MODE,getEntityData().get(MODE)^BACK^DETOUR);
        held=32;stalled=0;
        Daybreak.say(p,"Rei   ·   That landing isn't clear. We'll go back together.");
    }
    private void turn(float yaw,double lean,double tilt){
        float now=getYRot();
        setYRot(now+Mth.clamp(Mth.wrapDegrees(yaw-now),-8.4F,8.4F));
        setXRot((float)(getXRot()*.826+tilt*.174));
        int bank=(int)round(clamp(bank()*.84+.16*lean,-1.,1.)*100);
        if(getEntityData().get(BANK)!=bank)getEntityData().set(BANK,bank);
    }
    private void pass(ServerLevel l,ServerPlayer p){
        if(home==null){land();return;}
        boolean back=inbound();
        int last=progress();
        if(tickCount<=LINES || held>0){
            if(held>0)held--;
            turn(bearing(last)+(back?180:0),0,0);
            if(tickCount%10==1)p.sendOverlayMessage(Component.literal(back?"Return to the Flying Orchard":
                "Face east   ·   Aim at the open arches   ·   "+(1+(LINES-tickCount)/20)));
            return;
        }
        if(last==(back?0:LENGTH)){
            if(!flag(DETOUR))FirstRain.landed(p,Integer.bitCount(lights()),back);
            l.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,1.06F,1.084F);
            land();return;
        }
        int step=last+(back?-1:1);
        var keys=p.getLastClientInput();
        double slide=back || flag(DETOUR)?lane-clamp(lane,-.428,.428):
            drift(step,lane,p.getYRot(),keys.left(),keys.right());
        if(step==(back?0:LENGTH) && !dock(l,back)){wheel(p);return;}
        Vec3 end=course(home,step,slide),delta=end.subtract(position());
        AABB hull=space(position()).expandTowards(delta);
        if(!inView(l,hull)){
            if(++stalled>134)wheel(p);
            else if(stalled%20==1)p.sendOverlayMessage(Component.literal("Holding for the wind"));
            return;
        }
        if(!clear(l,this,hull)){wheel(p);return;}
        stalled=0;
        double tilt=toDegrees(atan2(-delta.y,delta.horizontalDistance()));
        turn(bearing(step)+(back?180:0)+(float)(-19*(slide-lane)),(slide-lane)*1.83,clamp(tilt,-31.,29.));
        lane=slide;
        setPos(end);
        getEntityData().set(CHART,step);
        if(courseOpen())cross(p,l,step);
        else if(!flag(DETOUR) && step%76==29){
            String text=keeper()?switch(step/76){
                case 5->"Tam   ·   The water looks like glass from here.";
                case 4->"Tam   ·   Is that my hat you have hold of?";
                case 3->"Tam   ·   Good. Keep hold of it.";
                case 2->"Tam   ·   I can see them. On the gangway.";
                case 1->"Tam   ·   You can let go. I need both hands to wave.";
                default->"Tam   ·   Oh. They've all got hats.";
            }:slip()?"Talla's tree   ·   A little green root in the palm of your hand.":"Homeward bound";
            p.sendOverlayMessage(Component.literal(text));
        }
    }
    private void cross(ServerPlayer p,ServerLevel l,int step){
        for(int i=0;i<GATES;i++){
            int left=gate(i)-step;
            if(left<0)continue;
            if(left==0){
                boolean hit=hit(i,lane);
                if(hit){
                    getEntityData().set(LIGHTS,lights()|(1<<i));
                    l.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.89F,.93F+i*.163F);
                    l.sendParticles(ParticleTypes.END_ROD,getX(),getY()+PERCH,getZ(),32,1.762,.93,1.242,.113);
                }
                p.sendOverlayMessage(Component.literal((hit?"Caught":"Just past")+"   ·   "+Integer.bitCount(lights())+" of 5"));
            }else if(step%9==1 && left<52 && left>4){
                double error=offset(i)-lane;
                p.sendOverlayMessage(Component.literal((abs(error)<APERTURE?"Steady":error>0?"Bank left":"Bank right")+
                    "   ·   "+Integer.bitCount(lights())+" of 5"));
            }
            break;
        }
    }
    private void glideFree(ServerLevel l,ServerPlayer p){
        int left=range(storm())-tickCount;
        if(left<=0){land();return;}
        if(tickCount<19)return;
        boolean brake=p.getLastClientInput().backward();
        speed=pace(speed,p.getXRot(),brake,storm());
        double bank=-Mth.wrapDegrees(p.getYRot()-getYRot())/38.;
        turn(p.getYRot(),bank,brake?0:clamp(p.getXRot(),-29F,34F));
        Vec3 delta=glide(getYRot(),p.getXRot(),speed,brake);
        var box=space(position());
        if(!clear(l,this,box.expandTowards(delta))){
            var flat=delta.multiply(1,0,1);
            if(flat.lengthSqr()>.0001 && clear(l,this,box.expandTowards(flat)))delta=flat;
            else{
                speed=.269;
                delta=Vec3.ZERO;
                if(++stalled>=16){land();return;}
            }
        }
        if(delta.lengthSqr()>.00001){setPos(position().add(delta));stalled=0;}
        if(tickCount%10==0){
            String words=left<=110?"Look for a landing":brake?"Coasting":speed<.325?"Dive to gain speed":
                "Wind "+(int)round(speed*20)+" m/s";
            p.sendOverlayMessage(Component.literal(words+"   ·   "+(left+19)/20+" s"));
        }
    }
    @Override protected boolean canAddPassenger(Entity p){return !isVehicle() && p instanceof Player && p.getId()==owner();}
    @Override public Vec3 getPassengerRidingPosition(Entity rider){return position().add(0,PERCH,0);}
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity rider){return getPassengerRidingPosition(rider);}
    @Override public boolean canUsePortal(boolean passenger){return false;}
    @Override public boolean hurtServer(ServerLevel level,DamageSource damage,float amount){return false;}
    @Override protected void readAdditionalSaveData(ValueInput in){}
    @Override protected void addAdditionalSaveData(ValueOutput out){}
}
