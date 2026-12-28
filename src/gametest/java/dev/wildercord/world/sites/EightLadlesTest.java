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

import static dev.wildercord.world.sites.oathhold.EightLadles.*;
import static java.lang.Math.*;

/** A continuous survival walk past the cooking stations. Enter both
 * work aisles and the loading bay, with the overhead lamps moving. */
public class EightLadlesTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 72;}
    @Override protected int distance(){return 7;}
    @Override protected int delay(boolean first){return first?61:11;}
    private double distance;

    protected void ready(){
        street("kettle",456,-92,574,37,true);
        time(2830);
        view("top",519.375,51.5,-42.41,513.5,2,-32.5);
        loaded(512,1,-31);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,269);
    }
    private void floor(int x,int z,double height){
        var box=new AABB(x+.058,171.021,z+.058,x+.942,171+height,z+.942);
        check(level.noCollision(box) && !level.noCollision(box.move(0,-.167,0)),"lane "+x+" "+z);
    }
    private void inspect(){
        var pin=Blocks.CHISELED_COPPER.waxed().exposed();
        var green=Blocks.CHISELED_COPPER.waxed().oxidized();
        int low=15;
        for(int x=505;x<=530;x++)for(int z=-32;z<=-30;z++){
            floor(x,z,3.14);
            low=min(low,level.getBrightness(LightLayer.BLOCK,new BlockPos(x,171,z)));
        }
        for(int x:new int[]{513,518,523})for(int z=-34;z<=BAR;z++)floor(x,z,2.713);
        for(int x=507;x<=512;x++)floor(x,-34,2.714);
        for(int x=519;x<=522;x++)floor(x,-34,2.713);
        for(int x=523;x<=529;x++)floor(x,BENCH,2.543);
        for(int z:new int[]{-34,BENCH}){
            for(int i=0;i<4;i++)check(level.getBlockState(new BlockPos(line(i),177,z)).is(green),"line "+i);
            check(level.getBlockState(new BlockPos(COOK,178,z)).is(green),"octopus");
        }
        check(level.getBlockState(new BlockPos(509,171,BAR)).is(pin),"bench seal");
        check(level.getBlockState(new BlockPos(520,171,BAR)).is(green),"tea seal");
        check(level.getBlockState(new BlockPos(518,171,-35)).is(Blocks.BARREL),"warehouse");
        check(level.getBlockState(new BlockPos(506,171,-34)).is(Blocks.SMOKER),"copper oven");
        var book=level.getBlockState(new BlockPos(517,171,-34));
        check(book.is(Blocks.LECTERN) && book.getValue(LecternBlock.HAS_BOOK),"sign story");
        for(int z:new int[]{-37,-27}){
            check(level.getBlockState(new BlockPos(VISTA,172,z)).is(green),"bronze foot "+z);
            check(level.getBlockState(new BlockPos(VISTA,175,z)).is(Blocks.OCHRE_FROGLIGHT),"lit corner "+z);
        }
        for(int z=-37;z<=-27;z++)for(int y=2;y<=6;y++)
            check(level.getBlockState(new BlockPos(VISTA-1,169+y,z)).isAir(),"clear frame "+y+" "+z);
        check(low>=8,"unlit paving "+low);
        System.out.println("LADLES 78 public stones, 16 work, 7 steps, minimum light "+low);
    }
    private void move(double x,double z,float pitch){
        var k=client.getInput();
        var start=client.computeOnClient(mc->mc.player.position());
        client.runOnClient(mc->{
            mc.player.setYRot((float)toDegrees(atan2(mc.player.getX()-x,z-mc.player.getZ())));
            mc.player.setXRot(pitch);
        });
        client.waitTicks(2);
        try{
            k.holdKey(o->o.keyUp);
            client.waitFor(mc->{
                var p=mc.player;
                double dx=x-p.getX(),dz=z-p.getZ();
                check(p.isAlive() && !p.isPassenger() && !p.isSpectator() && !p.getAbilities().flying && p.onGround() && abs(p.getY()-171)<.031,"leave the ground");
                if(hypot(dx,dz)<.314)return true;
                p.setYRot((float)toDegrees(atan2(-dx,dz)));p.setXRot(pitch);
                return false;
            },(int)(start.distanceTo(new Vec3(x,start.y,z))*7)+54);
        }finally{
            k.releaseKey(o->o.keyUp);
            client.waitTicks(6);
            var end=client.computeOnClient(mc->mc.player.position());
            System.out.println("LADLES target "+x+" "+z+" walked from "+start+" to "+end);
            distance+=end.distanceTo(start);
        }
    }
    private void walk(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,503.5,171,-30.537,Set.of(),-90,-11,false);
            p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitTicks(15);
        move(513.52,-30.51,-12);
        move(513.52,-33.51,17);
        move(511.778,-33.51,5);
        picture("first_kitchen");
        move(513.52,-33.51,9);
        move(513.52,-30.54,6);
        move(518.513,-30.549,-8);
        move(518.51,-33.49,12);
        picture("cargo");
        move(520.743,-33.495,3);
        picture("second_kitchen");
        move(523.49,-33.488,5);
        move(523.495,-30.511,-9);
        move(531.51,-30.511,-9);
        server(()->{
            check(user().getX()>531.007 && distance>42.7,"short walk "+distance);
            System.out.println("LADLES survival "+distance);
        });
    }
    @Override protected void record(){
        ready();
        server(this::inspect);
        view("morning",503.53,3.62,-32.58,513.5,4.92,-32.5);
        view("return",523.37,3.62,-32.46,513.5,4.41,-32.5);
        view("side",513.56,3.62,-32.57,513.31,5.68,-42.79);
        view("shop",513.797,3.718,-30.254,509.291,3.936,-33.287);
        view("chef",509.141,3.658,-30.925,508.784,3.419,-33.653);
        view("dumpling",508.037,3.581,-31.587,507.426,3.451,-32.923);
        view("tea",518.157,3.667,-30.599,521.028,3.697,-33.863);
        view("bowls",519.658,3.62,-31.525,520.494,3.257,-33.107);
        view("cat",524.818,3.424,-31.357,526.788,2.748,-34.224);
        view("banner",518.887,3.681,-32.065,512.569,4.269,-29.512);
        view("octopus",509.894,7.682,-31.12,513,7.861,-31.04);
        view("back",516.041,7.734,-31.248,513,7.767,-31.14);
        time(12600);
        view("evening",504.487,3.67,-31.261,512.775,5.117,-31.318);
        view("below",506.419,3.62,-31.139,511.825,5.399,-31.303);
        time(13069);
        view("rain",505.154,3.641,-31.32,512.689,5.061,-31.41);
        view("shell",505.872,3.621,-30.108,513.241,5.61,-31.221);
        view("even",506.738,3.66,-30.471,513.239,5.724,-31.371);
        view("close",507.441,3.704,-30.62,513.636,5.841,-31.371);
        view("open",508.237,4.349,-30.235,512.287,5.517,-31.821);
        view("gate",532.52,3.62,-32.012,539,4.507,-32.02);
        view("skipper",535.49,4.34,-32.169,539,4.294,-32.039);
        view("arch",530.887,3.62,-30.606,539,4.32,-31.984);
        view("twilight",529.228,3.63,-31.221,510.47,5.522,-31.262);
        time(14248);
        view("night",503.53,3.62,-32.58,513.5,4.92,-32.5);
        view("supper",515.466,3.637,-30.206,510.46,3.722,-33.593);
        view("store",511.672,3.415,-32.121,509.872,3.359,-33.498);
        view("late",505.472,3.663,-31.341,514.383,5.419,-31.516);
        walk();
    }
    @Override protected void afterClose(TestWorldSave save){}
}
