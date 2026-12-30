package dev.wildercord.world.sites.oathhold;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.CivicRoads.Walk;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.READ;

/** A reading break can pass by a real desk in the same room. The book
 * stays on its stand, with its redstone and page entirely under player
 * control. Only a page seen long enough at the stand can be discussed. */
final class ReadingDesk {
    static final int RANGE=15, STUDY=48, LIMIT=100;
    private final BlockPos book,front;
    private final Direction facing;
    private final Walk visit,onward;
    private int held,seen;
    private @Nullable OpenPage open,finished;
    private ReadingDesk(BlockPos book,Direction facing,BlockPos front,Walk visit,Walk onward){
        this.book=book;this.facing=facing;this.front=front;this.visit=visit;this.onward=onward;
    }
    BlockPos book(){return book;}
    Walk visit(){return visit;}
    Walk onward(){return onward;}
    @Nullable OpenPage page(){return finished;}
    // At a window or a table the space just in front can be solid.
    // Read over the edge if there is a dry floor at one side. The
    // back is never a reading place. A person at the front has priority.
    static @Nullable BlockPos stand(BlockPos post,BlockPos book,Direction face,Predicate<BlockPos> level){
        var front=book.relative(face);
        if(level.test(front))return front;
        var a=book.relative(face.getClockWise());
        var b=book.relative(face.getCounterClockWise());
        var near=post.distManhattan(a)<=post.distManhattan(b)?a:b;
        var far=near==a?b:a;
        if(level.test(near))return near;
        return level.test(far)?far:null;
    }
    static @Nullable ReadingDesk route(BlockPos base,BlockPos post,BlockPos book,Direction face,BlockPos front,
            MarketStop stop,int room,int pace,Predicate<BlockPos> clear){
        var seat=stop.place().stop();
        if(front.distManhattan(book)!=1 || front.equals(book.relative(face.getOpposite())) ||
                front.getY()!=book.getY() || book.getY()!=post.getY()
                || front.equals(post) || front.equals(seat) || book.distManhattan(post)>RANGE)return null;
        var a=MarketPath.across(base,post,front,clear);
        if(a==null || a.last()>16)return null;
        var b=MarketPath.across(base,front,seat,clear);
        if(b==null || a.last()+b.last()>42)return null;
        int steps=CivicCommute.walk(a,0,pace)+CivicCommute.walk(b,0,pace)+CivicCommute.walk(stop.path(),0,pace);
        if(steps+LIMIT+stop.stay()+76>room)return null;
        return new ReadingDesk(book,face,front,a,b);
    }
    static @Nullable ReadingDesk find(AfterWork day,BlockPos base,MarketStop stop,int room){
        var actor=day.actor;
        var level=actor.level();
        var post=actor.workplace();
        int pace=day.hours().pace();
        if(stop.place().stop().getY()!=post.getY() ||
            2*CivicCommute.walk(stop.path(),0,pace)+LIMIT+stop.stay()+76>room)return null;
        // One floor, at most 480 nearby blocks once per selected reading
        // break. Never load the next chunk or search every city's lecterns.
        var q=new BlockPos.MutableBlockPos();
        for(int d=1;d<=RANGE;d++)for(var side:Direction.Plane.HORIZONTAL)for(int i=0;i<d;i++){
            q.set(post).move(side,d-i).move(side.getClockWise(),i);
            if(!level.hasChunkAt(q))continue;
            var state=level.getBlockState(q);
            if(!state.is(Blocks.LECTERN) || !state.getValue(LecternBlock.HAS_BOOK) ||
                    !level.getBlockState(q.above()).isAir() ||
                    !(level.getBlockEntity(q) instanceof LecternBlockEntity shelf) ||
                    !OpenPage.publicCopy(shelf.getBook()))continue;
            var book=q.immutable();
            var face=state.getValue(LecternBlock.FACING);
            if(!level.hasChunkAt(book.relative(face)))continue;
            var front=stand(post,book,face,p->MarketPath.level(actor,p));
            if(front==null || !MarketPath.place(actor,front))continue;
            var area=new AABB(book).inflate(17,1.1,17);
            if(!level.getEntitiesOfClass(OathholdCitizen.class,area,other->other!=actor &&
                    other.day().market!=null && other.day().market.readingAt(book)).isEmpty())continue;
            return route(base,post,book,face,front,stop,room,pace,p->MarketPath.level(actor,p));
        }
        return null;
    }
    /** A page turn restarts the reading. Removing the book, losing the
     * place or hitting the time limit lets the reader go on empty-handed. */
    boolean study(@Nullable OpenPage page){
        if(page==null || finished!=null || ++held>LIMIT){held=LIMIT+1;return false;}
        if(page!=open){open=page;seen=0;}
        if(++seen<STUDY)return true;
        finished=page;
        return false;
    }
    boolean reading(AfterWork day,ServerLevel level){
        var actor=day.actor;
        if(!level.hasChunkAt(book) || !actor.onGround() ||
                actor.position().distanceToSqr(Vec3.atBottomCenterOf(front))>.04 ||
                held%6==0 && !MarketPath.place(actor,front) || !level.getBlockState(book.above()).isAir() ||
                !(level.getBlockEntity(book) instanceof LecternBlockEntity lectern))
            return false;
        var state=lectern.getBlockState();
        if(!state.getValue(LecternBlock.HAS_BOOK) || state.getValue(LecternBlock.FACING)!=facing)return false;
        day.feet.look(book.getX()-front.getX(),book.getZ()-front.getZ(),.49F);
        actor.getLookControl().setLookAt(book.getX()+.5,book.getY()+.96,book.getZ()+.5,26,24);
        actor.showTask(READ);
        return study(OpenPage.at(lectern.getBook(),lectern.getPage()));
    }
}
