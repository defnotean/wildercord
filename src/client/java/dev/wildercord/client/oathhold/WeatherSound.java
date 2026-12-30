package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Only the nearby environment. No stand-ins for an empty street or
 * room. All positions and weather are sampled from loaded client cells. */
final class WeatherSound {
    private WeatherSound(){}
    record Cue(String name,Vec3 at,float gain,float pitch){}
    private static final int[] X={0,1,-1,0,0,3,-3,0,0};
    private static final int[] Z={0,0,0,1,-1,0,0,3,-3};

    static int stir(long time,long place){
        long s=time*0x9E3779B97F4A7C15L + Long.rotateLeft(place,23);
        s=(s^s>>>30)*0xBF58476D1CE4E5B9L;
        s=(s^s>>>27)*0x94D049BB133111EBL;
        return (int)(s^s>>>31);
    }
    static int gap(int wind,boolean heard){
        return heard?49+Math.floorMod(wind,53):19+Math.floorMod(wind,15);
    }
    private static boolean open(ClientLevel room,BlockPos p){
        return room.hasChunkAt(p) && room.getBlockState(p).is(Blocks.WATER)
            && room.getBlockState(p.above()).isAir();
    }
    private static boolean surface(ClientLevel room,BlockPos p){
        if(!open(room,p))return false;
        int beside=0;
        for(int i=1;i<=4;i++)if(open(room,p.offset(X[i],0,Z[i])) && ++beside==2)return true;
        return false;
    }
    private static boolean pier(ClientLevel room,BlockPos p){
        for(int i=1;i<=4;i++){
            var edge=p.offset(X[i],1,Z[i]);
            if(!room.hasChunkAt(edge))continue;
            var state=room.getBlockState(edge);
            if(state.is(BlockTags.PLANKS) || state.is(BlockTags.WOODEN_SLABS))return true;
        }
        return false;
    }

    // A water worker visiting the market must not bring the harbour
    // along. Search one real berth, never every actor's surroundings.
    private static @Nullable Cue harbor(ClientLevel room,Entity eye,List<LivingEntity> near,int wind,boolean day){
        for(int i=0;i<near.size();i++){
            var actor=near.get(Math.floorMod(wind+i,near.size()));
            if(!(actor instanceof OathholdCitizen a) || a.level()!=room || !a.isAlive() || a.isRemoved()
                || a.isSleeping() || a.offDuty() || a.isSilent() || a.isInvisible() || a.distanceToSqr(eye)>14*14)continue;
            boolean ferry=a.atOars() && a.getVehicle() instanceof Boat boat && boat.getPaddleState(0)
                && boat.position().distanceToSqr(boat.xo,boat.yo,boat.zo)>.001;
            if(!ferry && (!a.lighting() || a.stevedore()==null && a.boatwatch()==null && a.rig()==null))continue;
            for(int j=0;j<X.length;j++){
                var p=a.blockPosition().offset(X[j],0,Z[j]);
                for(int h=0;h<=3;h++){
                    var water=p.below(h);
                    if(!surface(room,water))continue;
                    var at=Vec3.atCenterOf(water).add(0,.62,0);
                    boolean clear=RoomSound.outside(room,water) && !room.isRainingAt(water.above());
                    // Vanilla paddles already hit the water. Give the
                    // ferry a real hull creak at the boat instead.
                    if(ferry)return new Cue("hull",a.getVehicle().position().add(0,.19,0),.238F,.955F);
                    if(day && clear && (wind&3)==1)return new Cue("gull",at.add(0,4.1,0),.253F,1.037F);
                    if(a.rig()!=null && (wind&3)==2)return new Cue("block",a.position().add(0,1.43,0),.237F,.97F);
                    return new Cue("wake",at,.231F,.974F);
                }
            }
            return null;
        }
        return null;
    }

    static @Nullable Cue sample(ClientLevel room,Entity eye,List<LivingEntity> near,int wind){
        long time=Math.floorMod(room.getOverworldClockTime(),24000);
        boolean day=time<12300 || time>23300;
        if((wind&4)==0){
            var boat=harbor(room,eye,near,wind,day);
            if(boat!=null)return boat;
        }
        if((wind&1)==0){
            var rail=BerthSound.rail(room,eye.blockPosition(),wind>>>1);
            if(rail!=null && RoomSound.outside(room,BlockPos.containing(rail)))
                return new Cue("lapping",rail,room.isRainingAt(BlockPos.containing(rail))?.42F:.367F,
                    .939F+.01F*Math.floorMod(wind,12));
        }
        // Twelve short columns around the listener. Weather can
        // reach an orchard or a field even if no worker is loaded.
        // Never advance the game's random source for a mix choice.
        var p=eye.blockPosition();
        for(int i=0;i<12;i++){
            int pick=stir(wind,i);
            int x=Math.floorMod(pick,13)-6,z=Math.floorMod(pick>>>8,13)-6;
            if(x*x+z*z>44)continue;
            var column=p.offset(x,0,z);
            if(!room.hasChunkAt(column))continue;
            for(int y=5;y>=-2;y--){
                var src=column.above(y);
                var state=room.getBlockState(src);
                if(state.isAir())continue;
                boolean leaf=state.is(BlockTags.LEAVES) || state.is(BlockTags.CROPS);
                boolean banner=state.is(BlockTags.BANNERS);
                boolean shutter=state.is(BlockTags.WOODEN_TRAPDOORS)
                    && state.hasProperty(TrapDoorBlock.OPEN) && state.getValue(TrapDoorBlock.OPEN);
                boolean water=state.is(Blocks.WATER);
                if(!(leaf || banner || shutter || water) || !RoomSound.outside(room,src))continue;
                boolean wet=room.isRainingAt(src.above());
                Vec3 at=Vec3.atCenterOf(src);
                float pitch=.93F+.011F*Math.floorMod(pick,13);
                if(leaf){
                    // Keep the source on the listener-facing edge of
                    // the leaf block, outside its own collision shape.
                    Vec3 d=eye.getEyePosition().subtract(at);
                    double max=Math.max(Math.abs(d.x),Math.max(Math.abs(d.y),Math.abs(d.z)));
                    if(max<.55)continue;
                    return new Cue(wet?"drop":"leaf",at.add(d.scale(.512/max)),wet?.257F:day?.218F:.164F,pitch);
                }
                if(banner)return new Cue(wet?"cloth":"silk",at,wet?.262F:.193F,pitch);
                if(shutter && wet)return new Cue("shutter",at,.214F,pitch);
                if(water && surface(room,src) && (wet || pier(room,src)))
                    return new Cue(wet?"drop":"wake",at.add(0,.60,0),.207F,pitch);
            }
        }
        return null;
    }
}
