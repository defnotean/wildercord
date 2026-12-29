package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.content.WildercordSounds.house;

import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** A catch belongs to one person. Striking the water, landing a fish and
 * exchanging it at the drying racks are three different events. Trading
 * or a rescue can interrupt the first two without duplicating anything. */
public final class QuayAngler {
    public static final int CAST=184,THROW=24,WET=46,BITE=112,LAND=159;
    private final WillowBank bank;
    private int sequence,cod,salmon,smoked;
    private long ready,unload;
    private int trips;
    private int waiting,leg;
    int batches(){return trips;}

    private QuayAngler(WillowBank bank){this.bank=bank;}
    static @Nullable QuayAngler at(int x,int y,int z){
        if(y!=1)return null;
        for(var lot:WillowBank.LOTS){
            if(!lot.corner() && lot.x(2,23)==x && lot.z(2,23)==z)return new QuayAngler(lot);
        }
        return null;
    }
    public static long pack(long time,int face,int hit){return (time+1)<<4 | face<<2 | hit;}
    public static long start(long code){return (code>>>4)-1;}
    public static int fish(long code){return (int)(code&3);}
    public static float yaw(long code){return (code>>2&3)*90F+180F;}

    static boolean hours(long day,int style){
        int t=Math.floorMod(day,24000)-Math.floorMod(style*19,520);
        return t>=0 && t<5450 || t>=7430 && t<12400 || (style&4)!=0 && t>=16600 && t<18300;
    }

    static int take(int sequence,int seed){
        if(sequence%4==3)return 0;
        return Math.floorMod(sequence+seed,3)==1?2:1;
    }

    int stock(){return cod+salmon+smoked;}
    void save(ValueOutput out){
        out.putInt("OsierBerth",WillowBank.LOTS.indexOf(bank));
        out.putInt("OsierLines",sequence);
        out.putInt("OsierCod",cod);
        out.putInt("OsierSalmon",salmon);
        out.putInt("OsierSmoked",smoked);
        out.putInt("OsierTrips",trips);
    }

    static @Nullable QuayAngler load(ValueInput in){
        int slot=in.getIntOr("OsierBerth",-1);
        if(slot<0 || slot>=WillowBank.LOTS.size())return null;
        var q=WillowBank.LOTS.get(slot);
        if(q.corner())return null;
        var hand=new QuayAngler(q);
        hand.sequence=Math.max(0,in.getIntOr("OsierLines",0));
        hand.cod=Math.clamp(in.getIntOr("OsierCod",0),0,3);
        hand.salmon=Math.clamp(in.getIntOr("OsierSalmon",0),0,3);
        hand.smoked=Math.clamp(in.getIntOr("OsierSmoked",0),0,3);
        hand.trips=Math.max(0,in.getIntOr("OsierTrips",0));
        return hand;
    }

    boolean swap(ServerPlayer player,OathholdCitizen person){
        var held=player.getMainHandItem();
        if(!held.is(Items.WHEAT_SEEDS) && !held.is(Items.FISHING_ROD))return false;
        String msg;
        if(stock()==0)msg="Nothing in the basket yet. Stay for the next cast.";
        else if(!held.is(Items.WHEAT_SEEDS) || held.getCount()<3)
            msg="Three wheat seeds for a fish. I use them in my groundbait.";
        else{
            ItemStack give;
            if(smoked>0){smoked--;give=new ItemStack(Items.COOKED_COD);}
            else if(salmon>0){salmon--;give=new ItemStack(Items.SALMON);}
            else{cod--;give=new ItemStack(Items.COD);}
            held.consume(3,player);
            msg=give.is(Items.COOKED_COD)?"That one came off the racks this morning. Mind the bones.":
                "Watch the cork go under twice. Strike the second time.";
            if(!player.getInventory().add(give) && !give.isEmpty())player.spawnAtLocation(player.level(),give);
            player.level().playSound(null,person.blockPosition(),SoundEvents.ITEM_PICKUP,SoundSource.NEUTRAL,.55F,1.21F);
        }
        player.sendOverlayMessage(Component.literal(msg).withStyle(ChatFormatting.AQUA));
        return true;
    }

    private boolean onDuty(OathholdCitizen p){
        return p.freeForWork() && hours(p.level().getOverworldClockTime(),p.style());
    }

    private void stop(OathholdCitizen p){
        p.line(0);
        unload=0;
        leg=0;
        waiting=0;
        p.getNavigation().stop();
    }

    private boolean approach(OathholdCitizen p,BlockPos target,double distance){
        if(Math.abs(p.getY()-target.getY())<.42 &&
            p.distanceToSqr(target.getX()+.5,target.getY(),target.getZ()+.5)<distance*distance){
            p.getNavigation().stop();
            waiting=0;
            return true;
        }
        if(p.line()!=0)p.line(0);
        // MoveControl consumes the request on its next tick. Renew it
        // every step to close the small gap after pathfinding lets go.
        waiting++;
        if(Math.abs(p.getY()-target.getY())<.42 &&
            p.distanceToSqr(target.getX()+.5,target.getY(),target.getZ()+.5)<3.5){
            p.getNavigation().stop();
            p.getMoveControl().setWantedPosition(target.getX()+.5,target.getY(),target.getZ()+.5,.43);
        }else if(waiting%18==1){
            p.getNavigation().moveTo(target.getX()+.5,target.getY(),target.getZ()+.5,.65);
        }
        return false;
    }

    private void turn(OathholdCitizen p,Direction toward){
        var pt=p.position().relative(toward,6);
        p.getLookControl().setLookAt(pt.x,pt.y+.12,pt.z,45,20);
        p.setYRot(net.minecraft.util.Mth.rotLerp(.36F,p.getYRot(),toward.toYRot()));
        p.setYBodyRot(p.getYRot());
    }

    private BlockPos stopAt(BlockPos home,int u,int v){
        return home.offset(bank.x(u,v)-bank.x(2,23),0,bank.z(u,v)-bank.z(2,23));
    }

    private void update(OathholdCitizen p,ServerLevel level){
        var home=p.workplace();
        long now=level.getGameTime();
        var toward=bank.side().face.getOpposite();
        // Walk the length of the pier before turning onto the towpath.
        // The shortest diagonal path can lead over the counter and into
        // the sales stall, where the clerk blocks the way back out.
        if(trips<sequence/2 || leg>0){
            int booth=-bank.hand()*10;
            var target=switch(leg){
                case 0,4 -> stopAt(home,0,10);
                case 1,3 -> stopAt(home,booth,10);
                case 2 -> stopAt(home,booth,12);
                default -> home;
            };
            if(!approach(p,target,leg==2?.81:1.12)){
                unload=0;
                if(waiting>318){leg=trips<sequence/2?0:4;waiting=0;}
                return;
            }
            if(leg!=2){
                leg=leg>=5?0:leg+1;
                return;
            }
            turn(p,toward);
            if(unload==0)unload=now+58;
            if(now>=unload){
                if(cod>0 && smoked<3){
                    cod--;smoked++;
                    level.playSound(null,p.blockPosition(),SoundEvents.FIRE_EXTINGUISH,SoundSource.NEUTRAL,.25F,1.6F);
                    var oven=stopAt(home,-bank.hand()*11+2,13);
                    level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,oven.getX()+.5,oven.getY()+1.2,oven.getZ()+.5,4,.25,.08,.25,.02);
                }
                trips=sequence/2;
                unload=0;
                leg=3;
            }
            return;
        }
        if(!approach(p,home,.89))return;
        turn(p,toward);
        if(p.line()==0){
            if(ready==0)ready=now+10+(p.style()%44);
            if(now<ready)return;
        }
        var water=home.relative(toward,6).below(2);
        if(!level.hasChunkAt(water) || !level.getBlockState(water).is(Blocks.WATER) ||
            !level.getBlockState(water.above()).isAir()){
            if(p.line()!=0)p.line(0);
            ready=now+50;
            return;
        }
        if(p.line()==0){
            p.line(pack(now,bank.side().ordinal(),take(sequence,p.style())));
            return;
        }
        int t=(int)(now-start(p.line()));
        int catchId=fish(p.line());
        if(t==THROW)level.playSound(null,home,house("line",SoundEvents.FISHING_BOBBER_THROW),SoundSource.NEUTRAL,.43F,1.08F);
        if(t==WET || catchId!=0 && t==BITE){
            level.sendParticles(ParticleTypes.SPLASH,water.getX()+.5,water.getY()+1.05,water.getZ()+.5,
                t==WET?7:16,.25,.12,.25,.087);
            level.playSound(null,water,house(t==WET?"float":"catch",SoundEvents.FISHING_BOBBER_SPLASH),SoundSource.NEUTRAL,t==WET?.32F:.54F,1.23F);
        }
        if(t==LAND && catchId!=0){
            if(stock()<6){
                if(catchId==1)cod=Math.min(3,cod+1);
                else salmon=Math.min(3,salmon+1);
            }
            level.playSound(null,home,house("land",SoundEvents.FISHING_BOBBER_RETRIEVE),SoundSource.NEUTRAL,.5F,1.1F);
        }
        if(t>=CAST){
            p.line(0);
            sequence++;
            ready=now+27+Math.floorMod(p.style()+sequence*31,38);
        }
    }

    static final class Shift extends Goal {
        private final OathholdCitizen citizen;
        Shift(OathholdCitizen p){citizen=p;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        @Override public boolean canUse(){var a=citizen.angler();return a!=null && a.onDuty(citizen);}
        @Override public boolean canContinueToUse(){return canUse();}
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public void tick(){
            var a=citizen.angler();
            if(a!=null && citizen.level() instanceof ServerLevel level)a.update(citizen,level);
        }
        @Override public void stop(){
            var a=citizen.angler();
            if(a!=null)a.stop(citizen);
        }
    }
}
