package dev.wildercord.world.sites.oathhold;

import dev.wildercord.mixin.ItemEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.CatTake.Finish;

/** Observes successful vanilla actions. A held item or an attempted click
 * alone never counts. Only the current passenger gets an observer. */
final class BasketWatch {
    final CatTake take;
    private long nextLook,quietUntil;
    private BlockPos lectern;
    private boolean warned;
    private static final EquipmentSlot[] SEAMS={EquipmentSlot.CHEST,EquipmentSlot.LEGS,
        EquipmentSlot.HEAD,EquipmentSlot.FEET};

    BasketWatch(ServerPlayer p,CatInTheBasket a,long day){take=new CatTake(a,day,score(p,a));}
    static int score(ServerPlayer p,CatInTheBasket a){
        var stats=p.getStats();
        return switch(a){
            case BOBBIN->stats.getValue(Stats.CUSTOM.get(Stats.BELL_RING));
            case PITH->stats.getValue(Stats.ITEM_USED.get(Items.HONEY_BOTTLE));
            case SPARK->stats.getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM));
            case KNOT->stats.getValue(Stats.ITEM_DROPPED.get(Items.FEATHER));
            case SKIP->stats.getValue(Stats.CUSTOM.get(Stats.BOAT_ONE_CM));
            case SORREL->stats.getValue(Stats.ITEM_USED.get(Items.WHEAT_SEEDS));
            default->0;
        };
    }
    static boolean mine(ServerPlayer p,ItemEntity i){
        var ref=(ItemEntityAccessor)i;
        return i.isAlive() && !i.isRemoved() && !i.isInvisible() && p.level()==i.level() &&
            ref.wildercord$thrower()!=null && p.getUUID().equals(ref.wildercord$thrower().getUUID()) &&
            (ref.wildercord$target()==null || ref.wildercord$target().equals(p.getUUID())) &&
            p.distanceToSqr(i)<=64 && p.hasLineOfSight(i);
    }
    private static boolean feather(ServerPlayer p,ItemEntity i){
        return i.getItem().is(Items.FEATHER) && i.getItem().getCount()==1 && !i.isInWater() &&
            p.level().canSeeSky(i.blockPosition()) && mine(p,i);
    }
    private static boolean light(ServerPlayer p){
        return p.level().isBrightOutside() && !p.level().isRaining() && p.level().canSeeSky(p.blockPosition());
    }
    private static boolean dry(ServerPlayer p){
        return p.onGround() && !p.isPassenger() && !p.isInWater() && !p.isInLava() && !p.getAbilities().flying;
    }
    private Finish throwGame(ServerPlayer p,long now,int score){
        boolean dropped=take.dropped(score);
        if(!light(p))return null;
        var l=p.level();
        if(dropped){
            var candidates=l.getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(4),
                i->i.getAge()<=6 && !i.onGround() && feather(p,i));
            if(candidates.size()==1){
                var toy=candidates.getFirst();
                take.feather(now,toy.getId(),toy.position());
            }
        }
        int id=take.feather();
        if(id<0)return null;
        if(!(l.getEntity(id) instanceof ItemEntity toy) || !feather(p,toy)){
            take.landed(now,-1,Vec3.ZERO,false);
            return null;
        }
        return take.landed(now,id,toy.position(),toy.onGround())?new Finish(toy.blockPosition(),0):null;
    }
    private static boolean plate(ServerPlayer p,BlockPos at,boolean state){
        if(at==null || !at.closerToCenterThan(p.position(),6) || !p.level().hasChunkAt(at))return false;
        var block=p.level().getBlockState(at);
        return block.is(BlockTags.WOODEN_PRESSURE_PLATES) && block.hasProperty(BlockStateProperties.POWERED)
            && block.getValue(BlockStateProperties.POWERED)==state;
    }
    void lectern(BlockPos pos){lectern=pos.immutable();}
    private LecternMenu book(ServerPlayer p){
        // Check the actual open container, its location and the stack
        // in that lectern. Store only a page number, never book text.
        return p.containerMenu instanceof LecternMenu menu && lectern!=null &&
            lectern.closerToCenterThan(p.position(),6) && p.level().hasChunkAt(lectern) &&
            p.level().getBlockEntity(lectern) instanceof LecternBlockEntity holder &&
            holder.hasBook() && menu.stillValid(p) && holder.getBook()==menu.getBook()?menu:null;
    }
    Finish see(ServerPlayer p,long now){
        var at=p.blockPosition();
        int value=score(p,take.cat);
        int detail;
        switch(take.cat){
            case BOBBIN:
                return take.bells(now,value)==3?new Finish(at,3):null;
            case PITH:
                return take.sip(value)?new Finish(at,1):null;
            case SPARK:
                detail=take.feet(now,value,p.position(),dry(p));
                break;
            case PLUM:
                if(!dry(p))return null;
                return take.board(now,at,plate(p,at,true),plate(p,take.anchor(),false));
            case MARGIN:
                var open=book(p);
                detail=take.read(now,open==null?-1:open.containerId,open==null?-1:open.getPage());
                return detail>0?new Finish(lectern,detail):null;
            case KNOT:
                return throwGame(p,now,value);
            case SKIP:
                var boat=p.getVehicle() instanceof AbstractBoat vessel?vessel:null;
                boolean wet=boat==null?p.isInWater():boat.isInWater() ||
                    p.level().getFluidState(BlockPos.containing(boat.position().add(0,-.22,0))).is(FluidTags.WATER);
                detail=take.dock(now,value,boat==null?-1:boat.getId(),p.position(),wet,dry(p));
                break;
            case SORREL:
                var row=take.anchor();
                return row!=null && take.sprouted(now,value,row.closerToCenterThan(p.position(),6) &&
                    p.level().hasChunkAt(row) && p.level().getBlockState(row).is(Blocks.WHEAT))
                    ?new Finish(row,0):null;
            default: return null;
        }
        return detail>0?new Finish(at,detail):null;
    }

    static boolean behind(Vec3 facing,Vec3 toward){return facing.x*toward.x+facing.z*toward.z<-.15;}
    private static String seam(ServerPlayer p){
        for(var slot:SEAMS){
            var piece=p.getItemBySlot(slot);
            if(piece.isDamageableItem() && (piece.getMaxDamage()-piece.getDamageValue())*10L<=piece.getMaxDamage())
                return "Bobbin catches a loose thread on your "+piece.getItemName().getString()+". It needs mending.";
        }
        return null;
    }
    private static String inspect(ServerPlayer p,boolean honey){
        var hit=p.pick(5,1,false);
        if(hit.getType()!=HitResult.Type.BLOCK || !(hit instanceof BlockHitResult target))return null;
        var at=target.getBlockPos();
        if(!p.level().hasChunkAt(at))return null;
        var block=p.level().getBlockState(at);
        if(honey){
            return block.getBlock() instanceof BeehiveBlock && block.hasProperty(BeehiveBlock.HONEY_LEVEL)
                && block.getValue(BeehiveBlock.HONEY_LEVEL)==BeehiveBlock.MAX_HONEY_LEVELS
                ?"Pith sniffs at the hive. Honey right to the brim.":null;
        }
        return block.getBlock() instanceof CropBlock crop && crop.isMaxAge(block)?
            "Sorrel kneads your shoulder. This one's ready to pick.":null;
    }
    private String sign(ServerPlayer p,CatInTheBasket cat,CatKeeps.Entry entry){
        var l=p.level();
        return switch(cat){
            case BOBBIN->seam(p);
            case PITH->inspect(p,true);
            case SPARK->p.getFoodData().getFoodLevel()<=8 && dry(p) && !p.isUsingItem()?
                "Spark settles on the strap and paws at your pack. Time to eat.":null;
            case PLUM->l.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(7,3,7),
                m->m.isAlive() && m.getTarget()==p && !m.isInvisibleTo(p) && m.distanceToSqr(p)<49 &&
                behind(p.getLookAngle(),m.position().subtract(p.position())) && p.hasLineOfSight(m)).isEmpty()?
                null:"Plum's ear turns back. Someone's coming up behind you.";
            case MARGIN->entry.place().equals(lectern) && book(p)!=null?
                "Margin taps the binding. You stopped at page "+entry.detail()+" here.":null;
            case KNOT->l.getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(8,3,8),
                i->i.onGround() && i.getAge()<400 && p.distanceToSqr(i)>9 &&
                behind(p.getLookAngle(),i.position().subtract(p.position())) && mine(p,i)).isEmpty()?
                null:"Knot twists round. You've left something on the ground behind you.";
            case SKIP->p.getVehicle() instanceof AbstractBoat && !entry.place().closerToCenterThan(p.position(),20)?
                "Skip looks back. Last landing at "+entry.place().toShortString()+".":null;
            case SORREL->inspect(p,false);
        };
    }
    // Only a newly present condition prompts. Looking steadily at the
    // same ripe plant never produces a stream of messages.
    String help(ServerPlayer p,CatKeeps.Entry entry,long now){
        if(now<nextLook || now<quietUntil)return null;
        nextLook=now+switch(take.cat){case SORREL,PITH,MARGIN->8;case PLUM->12;default->24;};
        var sign=sign(p,take.cat,entry);
        if(sign==null){warned=false;return null;}
        if(warned)return null;
        warned=true;
        quietUntil=now+820;
        return sign;
    }
}
