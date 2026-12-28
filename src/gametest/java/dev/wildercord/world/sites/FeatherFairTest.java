package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.world.sites.oathhold.FeatherFair.*;
import static java.lang.Math.*;

/** Books under the moving fan. Compare the first morning angle with
 * QuietStreetsTest. Walk the length of the real boulevard in survival. */
public class FeatherFairTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 72;}
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean first){return first?74:14;}
    protected void ready(){
        street("books",409,-316,564,-201,true);
        time(3160);
        view("top",493.368,48.652,-264.412,486.51,2,-258.5);
        loaded(481,4,CART);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,293);
    }
    private void floor(int x,int z,double height){
        var box=new AABB(x+.041,170.021,z+.041,x+.959,170+height,z+.959);
        check(level.noCollision(box) && !level.noCollision(box.move(0,-.157,0)),
            "walkway at "+x+" "+z);
    }
    private void inspect(){
        var green=Blocks.CHISELED_COPPER.waxed().oxidized();
        var hinge=Blocks.CHISELED_COPPER.waxed().exposed();
        check(level.getBlockState(new BlockPos(481,173,CART)).is(hinge),"spindle");
        check(level.getBlockState(new BlockPos(482,171,CART)).is(green),"axle");
        for(int i=0;i<4;i++){
            for(int x:new int[]{480,494})
                check(level.getBlockState(new BlockPos(x,178,chain(i))).is(green),"chain "+i);
            if(i==3)break;
            check(level.getBlockState(new BlockPos(492,170,stall(i))).is(hinge),"panel "+i);
            check(level.getBlockState(new BlockPos(493,173,stall(i))).is(Blocks.OCHRE_FROGLIGHT),"lamp "+i);
        }
        for(var at:new BlockPos[]{new BlockPos(481,170,-251),new BlockPos(493,170,-257)}){
            var state=level.getBlockState(at);
            check(state.is(Blocks.LECTERN) && state.getValue(LecternBlock.HAS_BOOK),"book "+at);
        }
        int dark=15;
        for(int z=FIRST;z<=LAST;z++){
            for(int x=484;x<=490;x++){
                floor(x,z,4.242);
                dark=min(dark,level.getBrightness(LightLayer.BLOCK,new BlockPos(x,170,z)));
            }
            for(int x:new int[]{479,483,491})floor(x,z,2.599);
        }
        for(int z=-256;z<=-254;z++)for(int x=492;x<=495;x++)floor(x,z,2.71);
        check(dark>=7,"missing lamp along the compass walk "+dark);
        System.out.println("BOOKFAIR 294 central, 126 side, 12 arcade stones. Lowest road light "+dark);
    }
    protected void unfold(int a,int b){
        client.waitFor(mc->{
            long age=floorMod(mc.level.getGameTime(),331L);
            return age>=a && age<=b;
        },451);
    }
    private void walk(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,487.5,170,-241.63,Set.of(),180,-17,false);
            p.resetFallDistance();
            p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitTicks(14);
        var k=client.getInput();
        try{
            k.holdKey(o->o.keyUp);
            client.waitFor(mc->{
                var p=mc.player;
                check(!p.isPassenger() && p.isAlive() && !p.getAbilities().flying && p.onGround()
                    && abs(p.getY()-170)<.031 && abs(p.getX()-487.5)<.228,"stay on the compass "+p.position());
                return p.getZ()< -282.616;
            },261);
        }finally{k.releaseKey(o->o.keyUp);}
        client.waitTicks(7);
        server(()->{
            check(user().getZ()< -282.516,"the length of the road");
            System.out.println("BOOKFAIR walked "+(-241.63-user().getZ()));
        });
    }
    @Override protected void record(){
        ready();
        server(this::inspect);
        unfold(88,143);
        view("approach",487.252,2.656,-241.43,487.052,4.23,-256.61);
        view("sun",488.58,2.679,-244.728,485.801,5.213,-256.343);
        view("open",491.13,3.63,-250.571,480.893,6.69,-256.04);
        view("face",486.854,9.719,-251.862,481.76,9.368,-255.851);
        view("feather",484.465,9.871,-259.437,480.214,9.626,-259.404);
        view("wheel",485.12,1.842,-250.471,481.63,2.154,-253.581);
        view("books",484.719,2.764,-255.1,481.637,3.31,-254.316);
        view("cover",484.872,2.636,-248.042,481.489,2.383,-251.121);
        view("morning",479.53,2.62,-264.58,479.5,3.92,-254.5);
        view("return",479.37,2.62,-244.46,479.5,3.41,-254.5);
        view("sidewalk",478.827,2.624,-244.46,478.916,3.313,-256.5);
        view("arcade",487.266,3.117,-256.313,495.133,3.071,-255.874);
        view("plum",487.47,2.737,-244.197,493.38,3.37,-246.531);
        view("ink",490.284,2.673,-264.161,493.127,2.26,-265.134);
        view("two",487.182,2.79,-266.103,493.147,2.793,-264.632);
        view("red",486.732,2.967,-279.031,493.351,3.147,-275.52);
        view("sunwheel",487.071,5.849,-254.41,486.952,6.937,-249.739);
        unfold(1,10);
        view("folded",491.13,3.63,-250.571,480.893,6.69,-256.04);
        time(12902);unfold(87,154);
        view("evening",488.022,2.643,-243.112,485.615,5.616,-256.31);
        view("evening_road",485.989,2.913,-282.193,486.433,4.991,-266.855);
        time(15312);unfold(86,192);
        view("night",488.58,2.679,-244.728,485.801,5.213,-256.343);
        view("stalls",486.616,2.748,-258.143,493.261,3.116,-266.289);
        walk();
    }
    @Override protected void afterClose(TestWorldSave save){}
}
