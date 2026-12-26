package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Compile the stonework of a landmark once. Later sectors visit only the
 * columns inside their own generation clip, with no writes outside it.
 * Null is untouched terrain. Explicit air is a carve, even through walls.
 * Loot, books and residents live on the canvas, never in shared plans. */
final class CivicPlan {
    static final int BASE=-24, HIGH=132;
    private final Int2ObjectOpenHashMap<Column> columns=new Int2ObjectOpenHashMap<>();
    private int x0=Integer.MAX_VALUE,z0=Integer.MAX_VALUE;
    private int x1=Integer.MIN_VALUE,z1=Integer.MIN_VALUE;
    private boolean frozen;

    private static final class Column {
        int start=HIGH,end=BASE;
        BlockState[] layers=new BlockState[HIGH-BASE+1];
        void put(int y,BlockState b){
            start=Math.min(start,y);
            end=Math.max(end,y);
            layers[y-BASE]=b;
        }
        /** A planter of leaves can take a flower in the structural drawing,
         * but the flower drops on the first neighbour update in the world. */
        void plantBoxes(){
            for(int i=1;i<layers.length;i++){
                if(layers[i]==null || layers[i-1]==null ||
                    !(layers[i-1].getBlock() instanceof net.minecraft.world.level.block.LeavesBlock))continue;
                if(layers[i].getBlock() instanceof net.minecraft.world.level.block.FlowerBlock ||
                    layers[i].is(Blocks.LANTERN) || layers[i].is(Blocks.SOUL_LANTERN))
                    layers[i-1]=Blocks.MOSS_BLOCK.defaultBlockState();
            }
        }
        void trim(){layers=Arrays.copyOfRange(layers,start-BASE,end-BASE+1);}
    }

    private static int key(int x,int z){return x<<16|(z&0xffff);}

    CivicPlan(Consumer<Stonework> build){
        this(build,false);
    }

    CivicPlan(Consumer<Stonework> build,boolean linkFences){
        build.accept(new Stonework(this::put,this::put));
        frozen=true;
        for(var c:columns.values()){
            c.trim();
            c.plantBoxes();
        }
        if(linkFences)joinRails();
    }

    // Structure placement suppresses neighbour updates. Connect the whole
    // rig before clipping. A later chunk cannot see the previous one's rails.
    private static boolean rail(BlockState state){
        return state!=null && (state.getBlock() instanceof FenceBlock || state.is(Blocks.IRON_BARS));
    }

    private void joinRails(){
        for(var entry:columns.int2ObjectEntrySet()){
            int key=entry.getIntKey(),x=key>>16,z=(short)key;
            var column=entry.getValue();
            for(int i=0;i<column.layers.length;i++){
                var state=column.layers[i];
                if(!rail(state))continue;
                for(var edge:CrossCollisionBlock.PROPERTY_BY_DIRECTION.entrySet()){
                    var d=edge.getKey();
                    var next=at(x+d.getStepX(),column.start+i,z+d.getStepZ());
                    if(rail(next) || next!=null && next.isSolidRender())
                        state=state.setValue(edge.getValue(),true);
                }
                column.layers[i]=state;
            }
        }
    }

    private void put(int x,int y,int z,BlockState block){
        if(frozen)throw new IllegalStateException("Finished city plan");
        if(x< -1024 || x>1023 || z< -1024 || z>1023 || y<BASE || y>HIGH)
            throw new IllegalArgumentException("Outside Oathhold sector "+x+","+y+","+z);
        int k=key(x,z);
        var c=columns.get(k);
        if(c==null){
            x0=Math.min(x0,x);x1=Math.max(x1,x);
            z0=Math.min(z0,z);z1=Math.max(z1,z);
            c=new Column();
            columns.put(k,c);
        }
        c.put(y,block);
    }

    BlockState at(int x,int y,int z){
        var c=columns.get(key(x,z));
        return c==null || y<c.start || y>c.end?null:c.layers[y-c.start];
    }

    int[] bounds(){return new int[]{x0,z0,x1,z1};}

    void place(OathholdCanvas canvas){place(canvas,0,0,0);}

    void place(OathholdCanvas canvas,int dx,int dy,int dz){
        if(!canvas.intersects(x0+dx,z0+dz,x1+dx,z1+dz))return;
        int a=Math.max(x0,canvas.clipMinLx()-dx),b=Math.min(x1,canvas.clipMaxLx()-dx);
        int f=Math.max(z0,canvas.clipMinLz()-dz),g=Math.min(z1,canvas.clipMaxLz()-dz);
        for(int z=f;z<=g;z++)for(int x=a;x<=b;x++){
            Column c=columns.get(key(x,z));
            if(c==null)continue;
            int floor=c.start+dy;
            for(int i=0;i<c.layers.length;i++){
                BlockState block=c.layers[i];
                if(block!=null)canvas.set(x+dx,floor+i,z+dz,block);
            }
        }
    }
}
