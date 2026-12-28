package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

/** A clock can start the walk but it can't put an absent apprentice's
 * goods on a tray. Both must be there. Hold the tray through a save if
 * the trip home is interrupted. Only the maker signs for the parcel. */
final class ParcelWork {
    private ParcelWork(){}
    static BlockPos base(OathholdCitizen citizen,YardHand f){
        var p=f.post();
        return citizen.workplace().offset(-p.lx(),-p.ly(),-p.lz());
    }
    static boolean bench(OathholdCitizen citizen,YardHand f){
        var g=f.yard();
        var table=base(citizen,f).offset(g.x(5,-15),2,g.z(5,-15));
        var w=citizen.level();
        return w.getChunkSource().hasChunk(table.getX()>>4,table.getZ()>>4)
            && w.getBlockState(table).is(Blocks.CRAFTING_TABLE);
    }
    private static OathholdCitizen near(OathholdCitizen actor,YardHand f,YardHand other){
        var base=base(actor,f);
        var list=actor.level().getEntitiesOfClass(OathholdCitizen.class,actor.getBoundingBox().inflate(1.87,.4,1.87),
            a->a.isAlive() && a.yard()==other && a.lighting() && a.freeForWork()
                && a.distanceToSqr(actor)<3.72 && base.equals(base(a,other)) && actor.hasLineOfSight(a));
        return list.isEmpty()?null:list.getFirst();
    }
    static void visit(OathholdCitizen actor,YardHand f){
        if(f.maker())return;
        double q=f.tick(actor.level().getGameTime());
        if(f.low() && q>=340 && q<=352 && !actor.parcel()){
            var b=near(actor,f,f.partner());
            if(b==null || b.parcel())return;
            b.parcel(true);
            actor.parcel(true);
        }else if(q>=601 && q<=627 && actor.parcel() && bench(actor,f)){
            var b=near(actor,f,f.master());
            if(b==null)return;
            actor.parcel(false);
            b.parcel(true);
        }
    }
}
