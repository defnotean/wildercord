package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** A residential member of a great school. Practice weapons are parts
 * of the model. There is no attack goal, damage volume or dropped sword. */
public final class SectMember extends PathfinderMob {
    private static final EntityDataAccessor<Integer> RANK=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HOUSE=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> CHANGED=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    public static final int STILL=0,WORK=1,BOW=2,TALK=3,REST=4;
    private final BlockPos[] posts=new BlockPos[4];
    private List<BlockPos> aisles=List.of();
    private float yaw;
    private int campus;
    private int line;
    private long until;
    private @Nullable Player visitor;
    private SectRole.@Nullable Period last;

    public SectMember(EntityType<? extends SectMember> type,Level level){
        super(type,level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes(){
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,28).add(Attributes.FOLLOW_RANGE,64)
            .add(Attributes.MOVEMENT_SPEED,.34).add(Attributes.KNOCKBACK_RESISTANCE,1);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){
        super.defineSynchedData(builder);
        builder.define(RANK,0);
        builder.define(HOUSE,0);
        builder.define(SEAT,0);
        builder.define(ACTION,STILL);
        builder.define(CHANGED,0L);
    }

    public SectRole rank(){return SectRole.get(entityData.get(RANK));}
    public int school(){return entityData.get(HOUSE);}
    public void recordSchool(int seed){campus=seed;}
    public int campus(){return campus;}
    public SectCast person(){return SectCast.at(seat());}
    public int seat(){return entityData.get(SEAT);}
    public int action(){return entityData.get(ACTION);}
    public long changed(){return entityData.get(CHANGED);}
    public BlockPos post(SectRole.Period when){
        return posts[when.ordinal()]==null?blockPosition():posts[when.ordinal()];
    }

    public void assign(String house,SectRole role,int seat,String name,float facing,
                       BlockPos training,BlockPos study,BlockPos supper,BlockPos night){
        entityData.set(HOUSE,SectRole.school(house));
        entityData.set(RANK,role.ordinal());
        entityData.set(SEAT,seat);
        yaw=facing;
        posts[0]=training.immutable();
        posts[1]=study.immutable();
        posts[2]=supper.immutable();
        posts[3]=night.immutable();
        snapTo(training.getX()+.5,training.getY(),training.getZ()+.5,yaw,0);
        face();
        setCustomName(Component.translatable("sect.wildercord.name",name,role.title()));
        act(WORK);
    }

    /** Walk long trips in legs. Querying the opposite wing from inside
     * a room would exceed mob navigation range. Never force-load it. */
    public void courtyard(List<BlockPos> route){
        aisles=List.copyOf(route);
    }

    private BlockPos nextStop(BlockPos goal){
        if(goal.closerToCenterThan(position(),38))return goal;
        BlockPos best=goal;
        double nearest=goal.distSqr(blockPosition());
        for(BlockPos via:aisles){
            if(!via.closerToCenterThan(position(),39) || via.closerToCenterThan(position(),2))continue;
            double remaining=goal.distSqr(via);
            if(remaining<nearest){
                nearest=remaining;
                best=via;
            }
        }
        return best;
    }

    private void act(int next){
        if(action()==next)return;
        entityData.set(ACTION,next);
        entityData.set(CHANGED,level().getGameTime());
    }

    private void face(){
        setYRot(yaw);
        setYHeadRot(yaw);
        setYBodyRot(yaw);
        setXRot(0);
    }

    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
    @Override public boolean isPushable(){return false;}
    @Override public boolean removeWhenFarAway(double distance){return false;}
    @Override public boolean hurtServer(ServerLevel level,DamageSource source,float amount){
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level,source,amount);
    }

    @Override protected void customServerAiStep(ServerLevel level){
        super.customServerAiStep(level);
        if(posts[0]==null)return;
        long now=level.getGameTime();
        if(now<until && visitor!=null && visitor.isAlive() && !visitor.isRemoved()
                && visitor.level()==level && distanceToSqr(visitor)<100){
            getLookControl().setLookAt(visitor,22,18);
            return;
        }
        visitor=null;
        var period=SectRole.Period.at(level.getOverworldClockTime());
        BlockPos target=post(period);
        var nav=getNavigation();
        boolean change=last!=period;
        last=period;
        if(!target.closerToCenterThan(position(),.8)){
            act(STILL);
            if(!change && (tickCount+seat()*7)%41!=0)return;
            if(!change && !nav.isDone())return;
            target=nextStop(target);
            if(!target.closerToCenterThan(position(),56) || !level.hasChunkAt(target))return;
            nav.moveTo(target.getX()+.5,target.getY(),target.getZ()+.5,.69);
            return;
        }
        if(!nav.isDone())nav.stop();
        if(period==SectRole.Period.DRILL){
            face();
            act(WORK);
        }else if(period==SectRole.Period.VIGIL){
            act(REST);
        }else{
            act(period==SectRole.Period.SUPPER && rank()==SectRole.SWEEPER?WORK:STILL);
            if((tickCount+seat())%35==0){
                Player guest=level.getNearestPlayer(this,4);
                if(guest!=null && !guest.isSpectator())getLookControl().setLookAt(guest,18,12);
            }
        }
    }

    @Override public InteractionResult mobInteract(Player player,InteractionHand hand){
        if(hand!=InteractionHand.MAIN_HAND || player.isSpectator())return InteractionResult.PASS;
        if(player instanceof ServerPlayer server && distanceToSqr(player)<=36){
            visitor=server;
            getNavigation().stop();
            until=level().getGameTime()+54;
            boolean greet=line++%3==0;
            act(greet?BOW:TALK);
            var key="sect.wildercord.say."+rank().id()+"."+Math.floorMod(line+seat(),3);
            Component schoolName=Component.translatable("sect.wildercord.school."+MastersRules.schoolId(school()));
            server.sendSystemMessage(getName().copy().withStyle(ChatFormatting.GOLD).append("  ")
                .append(Component.translatable(key,schoolName).withStyle(ChatFormatting.WHITE)));
        }
        return InteractionResult.SUCCESS;
    }

    @Override protected void addAdditionalSaveData(ValueOutput out){
        super.addAdditionalSaveData(out);
        out.putString("House",MastersRules.schoolId(school()));
        out.putString("Rank",rank().id());
        out.putInt("Seat",seat());
        out.putInt("Line",line);
        out.putInt("Campus",campus);
        out.putFloat("Facing",yaw);
        for(int i=0;i<aisles.size();i++)out.putLong("Aisle"+i,aisles.get(i).asLong());
        for(int i=0;i<posts.length;i++)if(posts[i]!=null)out.putLong("Post"+i,posts[i].asLong());
    }

    @Override protected void readAdditionalSaveData(ValueInput in){
        super.readAdditionalSaveData(in);
        entityData.set(HOUSE,SectRole.school(in.getStringOr("House","ember")));
        entityData.set(RANK,SectRole.read(in.getStringOr("Rank","novice")).ordinal());
        entityData.set(SEAT,in.getIntOr("Seat",0));
        line=in.getIntOr("Line",0);
        campus=in.getIntOr("Campus",0);
        yaw=in.getFloatOr("Facing",0);
        var path=new java.util.ArrayList<BlockPos>();
        for(int i=0;i<8;i++){
            long packed=in.getLongOr("Aisle"+i,Long.MAX_VALUE);
            if(packed!=Long.MAX_VALUE)path.add(BlockPos.of(packed));
        }
        courtyard(path);
        for(int i=0;i<posts.length;i++){
            long packed=in.getLongOr("Post"+i,Long.MAX_VALUE);
            posts[i]=packed==Long.MAX_VALUE?null:BlockPos.of(packed);
        }
    }
}
