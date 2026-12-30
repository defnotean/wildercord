package dev.wildercord.folk;

import dev.wildercord.runesmith.Runesmith;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.RoadTrip.*;

/** Pick a stop once, from real ground in the loaded neighbourhood.
 * A candidate has to be navigable before either person makes a promise. */
final class RoadSurvey {
    private RoadSurvey(){}
    record Site(BlockPos stop,BlockPos feature,Place place,int score){}
    private static final List<Direction> SIDES=List.of(Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST);
    private static final int[] RADIUS={8,6,4,10};
    private static final int[] HEIGHT={0,1,-1,2,-2};

    static boolean clear(ServerLevel level,BlockPos pos){
        if(!level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos))return false;
        var floor=pos.below();
        var under=level.getBlockState(floor);
        if(!under.isFaceSturdy(level,floor,Direction.UP) || under.is(Blocks.MAGMA_BLOCK)
                || under.is(Blocks.CACTUS) || under.is(Blocks.POWDER_SNOW))return false;
        for(int i=0;i<2;i++){
            var spot=pos.above(i);
            var state=level.getBlockState(spot);
            if(!state.getFluidState().isEmpty() || !state.getCollisionShape(level,spot).isEmpty()
                || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.WITHER_ROSE) || state.is(Blocks.POWDER_SNOW))return false;
        }
        return true;
    }

    private static @Nullable BlockPos room(ServerLevel l,BlockPos spot,boolean dry){
        for(var side:SIDES){
            var neighbour=spot.relative(side);
            if(clear(l,neighbour) && (!dry || l.getBlockState(neighbour).isAir() && !l.isRainingAt(neighbour)))
                return neighbour;
        }
        return null;
    }

    static boolean table(ServerLevel level,RoadHand job,BlockPos at){
        if(!level.isLoaded(at))return false;
        var block=level.getBlockState(at);
        if(block.is(Blocks.CRAFTING_TABLE))return true;
        return switch(job){
            // The flour bins and the reading tables are part of the
            // existing watermill and rune library in every rotation.
            case MILLER -> block.is(Blocks.SMOKER) || block.is(Blocks.BARREL) && flour(level,at);
            case NETWEAVER,SHEPHERD -> block.is(Blocks.LOOM);
            case TUTOR -> block.is(Blocks.SMITHING_TABLE) || block.is(Blocks.CHISELED_STONE_BRICKS)
                && teachingPost(level.getBlockState(at.above()).getBlock(),level.getBlockState(at.above(2)).getBlock(),
                        level.getBlockState(at.above(3)).getBlock());
            case ASSAYER -> block.is(Blocks.SMITHING_TABLE) || block.is(Blocks.STRIPPED_SPRUCE_LOG)
                && assay(at,p->level.isLoaded(p) && level.getBlockState(p).is(Blocks.STRIPPED_SPRUCE_LOG),
                            p->level.isLoaded(p) && CampfireBlock.isLitCampfire(level.getBlockState(p)));
            case DELVER -> block.is(Blocks.SMITHING_TABLE);
            case RUNESMITH -> block.is(Runesmith.SCRIBING_DESK);
            case COURIER,SURVEYOR -> block.is(Blocks.CARTOGRAPHY_TABLE);
            case PAPERMAKER -> block.is(Blocks.CARTOGRAPHY_TABLE) || block.is(Blocks.DARK_OAK_FENCE)
                && level.getBlockState(at.above()).is(Blocks.DARK_OAK_PRESSURE_PLATE);
            case BOATWRIGHT,FACTOR,BEEKEEPER,LIGHTKEEPER -> block.is(Blocks.BARREL);
            case HERBALIST -> block.is(Blocks.BREWING_STAND);
            case LOOKOUT -> block.is(Blocks.FLETCHING_TABLE);
        };
    }

    /** The original cherry uprights and the later copper-capped
     * mangrove posts both sit on the same carved foot. */
    static boolean teachingPost(Block upright,Block brace,Block cap){
        return upright==Blocks.CHERRY_LOG || upright==Blocks.MANGROVE_LOG && brace==upright
                && cap==dev.wildercord.world.dungeons.Joinery.RUSSET;
    }

    /** At camp the tent cheek can cover the central seat's outside
     * approach. Each end of the same three-log bench is usable too.
     * Only the centre faces the fire squarely, three blocks away. */
    static boolean assay(BlockPos at,Predicate<BlockPos> log,Predicate<BlockPos> lit){
        if(!log.test(at))return false;
        for(var face:SIDES){
            var side=face.getClockWise();
            for(int offset=-1;offset<=1;offset++){
                var mid=at.relative(side,offset);
                if(lit.test(mid.relative(face,3)) && log.test(mid)
                        && log.test(mid.relative(side)) && log.test(mid.relative(side,-1)))return true;
            }
        }
        return false;
    }

    private static boolean flour(ServerLevel level,BlockPos at){
        // Work from the front bin. The pot stands on its companion
        // behind the composter, with no floor against that bin's sides.
        for(var d:SIDES){
            var bin=at.relative(d);
            if(level.isLoaded(bin) && level.getBlockState(bin).is(Blocks.BARREL)
                    && level.getBlockState(bin.above()).is(Blocks.FLOWER_POT))return true;
        }
        return false;
    }

    /** The apiary's settling shed is nine blocks up the terraces.
     * Only its honey-side barrel qualifies outside the normal search. */
    private static boolean settling(ServerLevel level,BlockPos at){
        if(!level.getBlockState(at).is(Blocks.BARREL))return false;
        for(var side:SIDES){
            var neighbour=at.relative(side);
            if(level.isLoaded(neighbour) && level.getBlockState(neighbour).is(Blocks.HONEY_BLOCK))return true;
        }
        return false;
    }

    private static void benches(ServerLevel l,RoadHand role,BlockPos origin,List<Site> options){
        int radius=role==RoadHand.BEEKEEPER?10:7;
        for(var cursor:BlockPos.betweenClosed(origin.offset(-radius,-2,-radius),origin.offset(radius,2,radius))){
            if(!table(l,role,cursor))continue;
            if((Math.abs(origin.getX()-cursor.getX())>7 || Math.abs(origin.getZ()-cursor.getZ())>7)
                    && !settling(l,cursor))continue;
            for(var edge:SIDES){
                var near=cursor.relative(edge).immutable();
                if(clear(l,near))options.add(new Site(near,cursor.immutable(),Place.TABLE,-(int)origin.distSqr(near)));
            }
        }
    }

    static Place view(ServerLevel level,BlockPos at){
        boolean daylight=level.canSeeSky(at.above());
        for(var side:SIDES){
            for(int n=1;n<=2;n++){
                var pos=at.relative(side,n);
                if(!level.isLoaded(pos))break;
                var block=level.getBlockState(pos);
                if(block.is(Blocks.CAMPFIRE) && block.getValue(CampfireBlock.LIT))return Place.FIRE;
                if(block.is(BlockTags.FLOWERS))return Place.FLOWERS;
                if(level.getFluidState(pos).is(FluidTags.WATER)
                        || level.getFluidState(pos.below()).is(FluidTags.WATER) && block.isAir())return Place.RIVER;
                if(block.is(BlockTags.LEAVES) || level.getBlockState(pos.above(2)).is(BlockTags.LEAVES))
                    return Place.TREE;
                if(!block.getCollisionShape(level,pos).isEmpty())break;
            }
        }
        if(daylight)return Place.SKY;
        if(level.getBlockState(at.below()).is(BlockTags.BASE_STONE_OVERWORLD))return Place.STONE;
        return Place.EAVES;
    }

    static Place preferred(RoadHand worker){
        return switch(worker){
            case MILLER,NETWEAVER,BOATWRIGHT,LIGHTKEEPER -> Place.RIVER;
            case HERBALIST,BEEKEEPER -> Place.FLOWERS;
            case DELVER,ASSAYER -> Place.STONE;
            case FACTOR,LOOKOUT -> Place.FIRE;
            case TUTOR,PAPERMAKER,RUNESMITH -> Place.TREE;
            case COURIER,SHEPHERD,SURVEYOR -> Place.SKY;
        };
    }

    static @Nullable Site choose(ServerLevel l,Mob worker,RoadHand job,Activity activity){
        return choose(l,worker,job,activity,null);
    }
    static @Nullable Site choose(ServerLevel l,Mob worker,RoadHand job,Activity activity,@Nullable Place interest){
        var origin=worker.blockPosition();
        var options=new ArrayList<Site>();
        if(activity==Activity.BENCH){
            benches(l,job,origin,options);
        }else{
            boolean lunch=activity==Activity.PICNIC;
            int focus=Life.trait(worker,Temperament.Trait.CURIOSITY)>47?9:6;
            int first=Math.floorMod(Temperament.seed(Life.identity(worker))+
                    Math.floorDiv(l.getOverworldClockTime(),24000),16);
            for(int radius:RADIUS)for(int i=0;i<16;i++){
                double angle=(i*5+first)*Math.PI/8;
                int x=(int)Math.round(radius*Math.cos(angle));
                int z=(int)Math.round(radius*Math.sin(angle));
                for(int y:HEIGHT){
                    var spot=origin.offset(x,y,z);
                    if(!clear(l,spot) || lunch && l.isRainingAt(spot))continue;
                    var patch=room(l,spot,lunch);
                    if(patch==null)continue;
                    Place place=view(l,spot);
                    int score=40-3*Math.abs(radius-focus)-Math.abs(y)*2;
                    if(place==preferred(job))score+=16;
                    if(interest==Place.SKY && l.canSeeSky(spot.above()) || interest==Place.RIVER && place==Place.RIVER)
                        score+=48;
                    if(place!=Place.EAVES && place!=Place.SKY)score+=7;
                    if(l.isRainingAt(spot))score-=18;
                    options.add(new Site(spot,patch,place,score));
                    break;
                }
            }
        }
        options.sort(Comparator.comparingInt(Site::score).reversed());
        int attempts=0;
        for(var option:options){
            if(option.stop.closerToCenterThan(worker.position(),1.15))return option;
            var path=worker.getNavigation().createPath(option.stop,0);
            if(path!=null && path.canReach() && path.getNodeCount()<=31)return option;
            if(++attempts==7)break;
        }
        return null;
    }
}
