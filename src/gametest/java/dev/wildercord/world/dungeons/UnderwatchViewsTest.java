package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;
import dev.wildercord.aura.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.Relative;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class UnderwatchViewsTest extends BuildingGallery {
    @Override protected int spacing(){return 177;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?50:15;}

    private void block(int x,int y,int z,Block b){
        check(at(x,y,z).is(b),"wanted "+b+" at "+x+","+y+","+z+", found "+at(x,y,z));
    }

    private void open(int x,int y,int z){
        var shape=at(x,y,z).getCollisionShape(level,BlockPos.containing(pos(x,y,z)));
        // Shed scales are a single carpet layer. Demand two clear
        // blocks above them as well, so the player's head still fits.
        int floor=!shape.isEmpty() && shape.max(net.minecraft.core.Direction.Axis.Y)<=1.0/16?1:0;
        for(int i=floor;i<floor+2;i++){
            var state=at(x,y+i,z);
            check(state.getCollisionShape(level,net.minecraft.core.BlockPos.containing(pos(x,y+i,z))).isEmpty(),
                "blocked entrance "+x+","+y+","+z+" by "+state);
        }
    }

    @Override protected void record(){
        mount("silkhollow",new SilkHollowPiece(0,0,0,SOUTH,36),35);
        server(()->hollow(36));
        view("face",22,46,-42,22,50,10);
        view("shoulder",56,61,-24,22,48,14);
        view("return",6,78,54,22,49,15);
        view("pit",22,40,-3,22,37,8);
        view("body",14,41,-7,22,50,7);
        view("drift",22,5.62,14,22,5,26);
        view("nest",22,6,30,22,10,45);
        view("thread",26,9,39,22,10,45);
        view("silk",18,6,45,22,5,48);
        time(12800);
        view("evening",22,45,-34,22,49,10);
        time(2700);
        climb(22,7,36);
        mount("serpentgrove",new SerpentGrovePiece(0,0,0,WEST,41),40);
        server(()->grove(41));
        daylight();
        view("face",23,51,-42,24,58,13);
        view("shoulder",69,74,-31,24,57,13);
        view("return",-18,90,56,24,54,19);
        view("fangs",8,44,-13,22,58,4);
        view("entry",24,43,-9,24,41,8);
        view("track",23,5.62,14,25,5,20);
        view("island",24,6,24,24,10,41);
        view("pool",12,12,34,24,6,43);
        view("bed",28,6,31,24,6,37);
        climb(24,8,41);
        mount("glacierden",new GlacierDenPiece(0,0,0,EAST,26),25);
        server(()->glacier(26));
        view("face",20,33,-37,20,39,14);
        view("shoulder",57,50,-19,20,39,12);
        view("profile",67,39,15,20,40,14);
        view("return",3,71,59,20,39,16);
        view("mouth",21,28,-12,20,32,13);
        view("descent",20,27,2,20,21,9);
        view("camp",20,5.65,24,25,5,28);
        view("hoard",20,7,38,20,9,54);
        view("scale",27,8,56,20,6,57);
        mount("shortglacier",new GlacierDenPiece(0,0,0,NORTH,8),7);
        server(()->glacier(8));
        view("short",61,24,-11,20,21,15);
        mount("shortmine",new SilkHollowPiece(0,0,0,EAST,32),31);
        server(()->hollow(32));
        view("step",22,7,7,22,12,4);
        mount("shortgrove",new SerpentGrovePiece(0,0,0,NORTH,36),35);
        server(()->grove(36));
        daylight();
        view("step",24,7,8,24,12,5);
    }

    @Override protected void terrain(net.minecraft.world.level.levelgen.structure.BoundingBox b,int g,Block floor){
        super.terrain(b,g,floor);
        for(int x=b.minX();x<=b.maxX();x++)for(int z=b.minZ();z<=b.maxZ();z++)
            for(int y=b.minY()-1;y<g;y++)level.setBlock(new BlockPos(x,y,z),STONE.defaultBlockState(),18);
    }

    private void resident(net.minecraft.world.entity.EntityType<?> type,int x,int y,int z){
        var a=new net.minecraft.world.phys.AABB(BlockPos.containing(pos(x,y,z))).inflate(2.0);
        var den=level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,a,e->e.getType()==type);
        check(den.size()==1,"expected one sleeping "+type+" but found "+den.size());
        System.out.println("DEN "+type+" "+den.getFirst().blockPosition());
    }

    private void chute(int x,int z,int top){
        for(int y=4;y<top;y++){
            block(x,y,z-3,LADDER);
            var b=BlockPos.containing(pos(x,y,z-3));
            check(at(x,y,z-3).canSurvive(level,b),"floating ladder "+y);
            check(at(x,y,z-2).isAir(),"obstructed ladder at "+y);
        }
        for(int i=0;i<=z-3;i++)open(x,top,i);
        for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++)for(int h=1;h<=3;h++)block(x+a,h,z+b,WATER);
        for(int i=-3;i<=3;i++){
            open(x+2,4,z+i);
            open(x-2,4,z+i);
        }
        open(x,4,z+4);
    }

    private void hollow(int top){
        chute(22,7,top);
        resident(Guardians.HOLLOW_MATRON,22,9,45);
        block(22,4,48,WeaversSilk.BLOCK);
        block(21,4,17,CHEST);
        for(int[] p:SilkHollowPiece.PILLARS)block(p[0],4,p[1],WOOL.white());
        for(int[] p:SilkHollowPiece.SACS)check(!at(p[0],4,p[1]).isAir(),"missing egg sac");
        for(int z=12;z<=28;z++)open(22,4,z);
    }

    private void grove(int top){
        chute(24,8,top);
        resident(Guardians.SERPENT,24,5,41);
        block(24,4,35,Coilroot.BLOCK);
        block(26,4,19,CHEST);
        for(int z=12;z<=22;z++)open(24+(int)Math.round(Math.sin(z*.45)*1.2),4,z);
        for(int u=9;u<=13;u++)for(int h=1;h<=3;h++)block(24,h,41+u,WATER);
        // Confirm all nine columns through the rock outright. Skylight
        // updates in the light engine are asynchronous after placement.
        for(int x=23;x<=25;x++)for(int z=40;z<=42;z++)
            for(int y=22;y<=top;y++)block(x,y,z,AIR);
    }

    private void daylight(){
        var point=BlockPos.containing(pos(24,23,41));
        for(int i=0;i<30;i++){
            client.waitTicks(3);
            if(world.getServer().computeOnServer(s->level.canSeeSky(point))){
                System.out.println("SHAFT open "+point+" after "+(i*3+3)+" ticks");
                return;
            }
        }
        server(()->{
            int top=level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,point.getX(),point.getZ());
            check(level.canSeeSky(point),"canopy sealed above "+point+" highest surface "+top);
        });
    }

    private void glacier(int top){
        resident(Guardians.FROST_WYRMLING,20,6,56);
        block(24,4,60,CHEST);
        block(25,4,29,CHEST);
        block(22,4+GlacierDenPiece.mound(Math.sqrt(13)),59,Rimescale.BLOCK);
        for(int z=0;z<=33;z++){
            int y=(int)Math.floor(((GlacierDenPiece)piece).ramp(z));
            for(int x=19;x<=21;x++){
                check(!at(x,y,z).isAir(),"void on ramp at "+x+","+z);
                if(!at(x,y+1,z).is(SNOW))open(x,y+1,z);
                open(x,y+2,z);
            }
        }
    }

    private void climb(int x,int z,int top){
        server(()->{
            var hero=level.getServer().getPlayerList().getPlayers().getFirst();
            var foot=pos(x,4.02,z-3);
            var look=pos(x,4.02,z-4).subtract(foot);
            float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
            hero.setGameMode(GameType.SURVIVAL);
            hero.teleportTo(level,foot.x,foot.y,foot.z,java.util.Set.<Relative>of(),yaw,0,false);
        });
        client.waitTicks(8);
        var forward=pos(x,0,z-4).subtract(pos(x,0,z-3));
        var landing=pos(x,top,z-3);
        float yaw=(float)Math.toDegrees(Math.atan2(-forward.x,forward.z));
        boolean up=client.computeOnClient(mc->mc.options.keyUp.isDown());
        boolean jump=client.computeOnClient(mc->mc.options.keyJump.isDown());
        try{
            // Keep walking into the ladder until the player's body is over
            // the landing, then release jump and let them come to rest.
            for(int k=0;k<150;k++){
                client.runOnClient(mc->{
                    mc.player.setYRot(yaw);
                    mc.player.setXRot(-25);
                    mc.options.keyUp.setDown(true);
                    mc.options.keyJump.setDown(true);
                });
                client.waitTicks(3);
                var loc=world.getServer().computeOnServer(s->s.getPlayerList().getPlayers().getFirst().position());
                var diff=loc.subtract(landing);
                if(k%15==0)System.out.println("FOOTHOLD "+loc+" target="+landing+" up="+diff.y+" forward="+diff.dot(forward));
                if(diff.y>=-.1 && diff.dot(forward)>.75)break;
            }
            client.runOnClient(mc->mc.options.keyJump.setDown(false));
            client.waitTicks(3);
        }finally{
            client.runOnClient(mc->{mc.options.keyUp.setDown(up);mc.options.keyJump.setDown(jump);});
        }
        client.waitTicks(14);
        server(()->{
            var hero=level.getServer().getPlayerList().getPlayers().getFirst();
            double y=hero.getY()-pos(0,0,0).y;
            double clear=hero.position().subtract(pos(x,top,z-3)).dot(pos(x,top,z-4).subtract(pos(x,top,z-3)));
            System.out.println("CLIMB start=4 top="+top+" reached="+y+" exit="+clear);
            check(hero.isAlive() && y>=top-.2 && clear>.5,"ladder landed "+y+" exit "+clear);
            hero.setGameMode(GameType.SPECTATOR);
        });
    }
}
