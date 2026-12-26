package dev.wildercord.world.sites.oathhold;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import static dev.wildercord.world.sites.oathhold.CornerMill.*;

/** One small batch per use of a particular mill's iron plate. The
 * output is paid immediately to the person who supplied the material. */
record MillTrade(Item input,int count,Item output,int amount,String name,String instructions) {
    static MillTrade at(GateRoad r){
        return switch(r){
            case SOUTH -> new MillTrade(Items.WHEAT,2,Items.BREAD,1,"Breadwheel",
                "Bring two wheat. The baker will bake one loaf while the next batch goes through the stones.");
            case WEST -> new MillTrade(Items.OAK_LOG,1,Items.OAK_PLANKS,6,"The Six Boards",
                "Bring one oak log for six planks. Mind the saw. My father points with his other hand these days.");
            case NORTH -> new MillTrade(Items.SUGAR_CANE,2,Items.PAPER,4,"The Last Leaf",
                "Bring two sugar cane for four sheets. If you are writing home, tell your mother the truth at least once.");
            case EAST -> new MillTrade(Items.STRING,3,Blocks.WOOL.white().asItem(),1,"Cradlecloth",
                "Bring three string for one white wool. Leave your first blanket in the infirmary if you can spare it.");
        };
    }

    static InteractionResult use(ServerPlayer p,BlockPos hit){
        if(p.isSpectator() || !p.isAlive() || !hit.closerToCenterThan(p.position(),6))return InteractionResult.PASS;
        var level=p.level();
        var city=OathholdLaw.findContainingCity(level,hit).orElse(null);
        if(city==null)return InteractionResult.PASS;
        int y=hit.getY()-city.baseY();
        if(y!=1 && y!=2)return InteractionResult.PASS;
        for(var q:WillowBank.LOTS){
            if(!q.corner() || hit.getX()!=city.originX()+q.x(FEED_X,FEED_Z)
                || hit.getZ()!=city.originZ()+q.z(FEED_X,FEED_Z))continue;
            var pos=y==1?hit:hit.below();
            if(!level.getBlockState(pos).is(Blocks.CHISELED_TUFF_BRICKS)
                || !level.getBlockState(pos.above()).is(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE))return InteractionResult.PASS;
            var mill=at(q.side());
            var held=p.getMainHandItem();
            if(!held.is(mill.input) || held.getCount()<mill.count){
                p.sendOverlayMessage(Component.literal(mill.instructions).withStyle(ChatFormatting.YELLOW));
                return InteractionResult.SUCCESS;
            }
            var stack=new ItemStack(mill.output,mill.amount);
            held.consume(mill.count,p);
            String message=mill.name+"  +"+mill.amount+" "+stack.getHoverName().getString();
            if(!p.getInventory().add(stack) && !stack.isEmpty())p.spawnAtLocation(level,stack);
            p.sendOverlayMessage(Component.literal(message).withStyle(ChatFormatting.GOLD));
            level.playSound(null,pos,SoundEvents.GRINDSTONE_USE,SoundSource.BLOCKS,.72F,1.22F);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
