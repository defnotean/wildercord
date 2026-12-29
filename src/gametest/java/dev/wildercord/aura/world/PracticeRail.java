package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndRodBlock;
import net.minecraft.world.phys.Vec3;

/** Probe a loaded school's actual practice weapons on the thread that
 * owns the arena. This control replays a slice of a pass in a single
 * server call, separate from the uninterrupted client film. */
public final class PracticeRail {
    private PracticeRail(){}
    public static void verify(ServerLevel level,SectMember a,SectMember b){
        if(!probe(level,a,b) && !probe(level,b,a))
            throw new AssertionError("No between-frame rail crossing for this class");
    }
    private static boolean probe(ServerLevel level,SectMember a,SectMember b){
        var pass=a.sparring().observed(a);
        if(pass==null)return false;
        var mark=a.matchMark();
        var origin=Vec3.atBottomCenterOf(mark);
        float h=a.person().height;
        int code=a.matchCode();
        boolean lead=pass.leader()==a.seat();
        var steel=SwordMesh.practice(a.school(),DiscipleForm.of(a.person()).grade(a.strength()));
        var floor=a.sparring().ground(a);
        var previous=PracticeLane.frame(pass.sample(0),lead,code,h,steel,floor);
        for(int tick=1;tick<=pass.duration();tick++){
            var end=PracticeLane.frame(pass.sample(tick),lead,code,h,steel,floor);
            var interval=PracticeLane.path(pass,tick,lead,code,h,steel,floor,end);
            var old=new BladeSweep(steel,List.of(previous),h);
            var next=new BladeSweep(steel,List.of(end),h);
            previous=end;
            var bounds=interval.bounds(origin);
            var min=BlockPos.containing(bounds.minX,bounds.minY,bounds.minZ);
            var max=BlockPos.containing(bounds.maxX,bounds.maxY,bounds.maxZ);
            for(var cursor:BlockPos.betweenClosed(min,max)){
                var p=cursor.immutable();
                if(p.getY()<=mark.getY() || !level.hasChunkAt(p))continue;
                var original=level.getBlockState(p);
                if(!original.isAir())continue;
                for(var axis:List.of(Direction.UP,Direction.EAST,Direction.SOUTH)){
                    var rail=Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING,axis);
                    for(var local:rail.getCollisionShape(level,p).toAabbs()){
                        var box=local.move(p.getX(),p.getY(),p.getZ());
                        if(!bounds.intersects(box) || old.hits(origin,box) || next.hits(origin,box))continue;
                        var inside=box.deflate(.001);
                        var touch=interval.touch(origin,inside,inside);
                        if(touch==null || touch.t()<=0 || touch.t()>=1)continue;
                        if(!PracticeLane.clear(level,a,b,mark,code,pass,tick,lead,h,steel,floor))continue;
                        try{
                            level.setBlock(p,rail,2);
                            if(PracticeLane.clear(level,a,b,mark,code,pass,tick,lead,h,steel,floor))
                                throw new AssertionError("Swing passed through a rail "+p+" t="+touch.t());
                        }finally{
                            level.setBlock(p,original,2);
                        }
                        if(!PracticeLane.clear(level,a,b,mark,code,pass,tick,lead,h,steel,floor))
                            throw new AssertionError("Pass remained obstructed after taking up rail");
                        System.out.println("YARD RAIL seat="+a.seat()+" at="+p+" axis="+axis+
                            " tick="+tick+" fraction="+touch.t()+" point="+touch.point()+
                            " endpoints=clear interval=blocked removed=clear");
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
