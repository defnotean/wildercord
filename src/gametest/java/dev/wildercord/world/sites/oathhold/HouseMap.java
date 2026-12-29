package dev.wildercord.world.sites.oathhold;

import java.io.*;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPOutputStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import static java.lang.Math.*;

/**
 * Survey the builders without loading a 16,384-chunk test world. No actors
 * are admitted to the dimension. Record *attempted* positions separately
 * from those with actual standing room. Chunk origin is deliberately
 * fixed here. The production lookup still checks local clearance.
 */
public final class HouseMap implements AutoCloseable {
    private static final int BASE=-24, HEIGHT=192, EDGE=OathholdOrigin.HALF_SIZE;
    private final Path dir;
    private final DataOutputStream blocks;
    private final List<String> homes=new ArrayList<>(), palette=new ArrayList<>();
    private final Map<BlockState,Integer> ids=new IdentityHashMap<>();
    private final BlockState[] volume=new BlockState[HEIGHT*256];
    private int made,beds,refused,columns,checked;
    private final Map<Integer,List<CivicRoads.Home>> expected=new HashMap<>();
    private static int bin(int x,int z){return (x>>4)+128*(z>>4);}
    private void furnished(Tile tile){
        CivicRoads.furnish(tile);
        var sector=expected.get(bin(tile.clipMinLx(),tile.clipMinLz()));
        if(sector==null)return;
        for(var room:sector){
            var head=CivicRoads.local(room.pillow);
            for(int i=0;i<2;i++){
                var slot=head.relative(room.head.getOpposite(),i);
                if(!tile.inClip(slot.getX(),slot.getY(),slot.getZ()))continue;
                var b=tile.get(slot.getX(),slot.getY(),slot.getZ());
                if(!(b.getBlock() instanceof BedBlock) || b.getValue(BedBlock.FACING)!=room.head ||
                    (b.getValue(BedBlock.PART)==net.minecraft.world.level.block.state.properties.BedPart.HEAD)!=(i==0))
                    throw new AssertionError("missing "+i+" at "+slot+" for "+CivicRoads.local(room.post));
                checked++;
            }
        }
    }
    private final class Tile extends OathholdCanvas {
        private final boolean census;
        private Tile(ServerLevel level,int x,int z,boolean census){
            super((WorldGenLevel)Proxy.newProxyInstance(WorldGenLevel.class.getClassLoader(),
                new Class<?>[]{WorldGenLevel.class},(o,m,args)->switch(m.getName()){
                    case "getHeight" -> 0;
                    case "getLevel" -> level;
                    case "addFreshEntity" -> false;
                    case "addFreshEntityWithPassengers","getBlockEntity" -> null;
                    default -> throw new UnsupportedOperationException(m.getName());
                }),new BoundingBox(x,BASE,z,x+15,BASE+HEIGHT-1,z+15),0,0,0,RandomSource.create(20261121));
            this.census=census;
            Arrays.fill(volume,AIR);
        }
        private int col(int x,int z){return ((z&15)*16+(x&15))*HEIGHT;}
        @Override public void set(int x,int y,int z,BlockState b){
            if(inClip(x,y,z))volume[col(x,z)+y-BASE]=surface(x,y,z,b);
        }
        @Override public BlockState get(int x,int y,int z){
            return inClip(x,y,z)?volume[col(x,z)+y-BASE]:AIR;
        }
        @Override public void clearNonAirColumn(int x,int start,int end,int z){
            int from=max(start,BASE),to=min(end,BASE+HEIGHT-1);
            if(from<=to && inClip(x,from,z))Arrays.fill(volume,col(x,z)+from-BASE,col(x,z)+to+1-BASE,AIR);
        }
        @Override public <T extends Mob> T spawnMob(int x,int y,int z,EntityType<T> type,float yaw,boolean persistent){
            return null;
        }
        @Override public OathholdCitizen spawnCitizen(int x,int y,int z,OathholdCitizenRules.Archetype job,int radius,float yaw){
            if(!census || !inClip(x,y,z))return null;
            var at=findSafeStandPos(x,y,z);
            var who=OathholdCitizenRules.identityFor(x,y,z,job);
            if(at==null)refused++;else made++;
            String stand=at==null?"-\t-\t-":at.getX()+"\t"+at.getY()+"\t"+at.getZ();
            homes.add(x+"\t"+y+"\t"+z+"\t"+job.id+"\t"+radius+"\t"+who.givenName()+"\t"+
                who.title()+"\t"+stand);
            return null;
        }
        private void collect()throws IOException{
            for(int z=clipMinLz();z<=clipMaxLz();z++)for(int x=clipMinLx();x<=clipMaxLx();x++){
                int k=col(x,z);
                for(int i=0;i<HEIGHT;){
                    var b=volume[k+i];
                    int end=i+1;
                    while(end<HEIGHT && volume[k+end]==b)end++;
                    if(!b.isAir()){
                        if(b.getBlock() instanceof BedBlock && b.getValue(BedBlock.PART)==
                            net.minecraft.world.level.block.state.properties.BedPart.HEAD)beds++;
                        // Network byte order. Local x,z, vertical offset above -24,
                        // repeated length, palette index. Only non-air runs.
                        blocks.writeShort(x);blocks.writeShort(z);
                        blocks.writeByte(i);blocks.writeByte(end-i);
                        blocks.writeShort(number(b));
                    }
                    i=end;
                }
                columns++;
            }
        }
    }

    public HouseMap(Path dir)throws IOException{
        this.dir=dir;
        for(var h:CivicRoads.all()){
            var p=CivicRoads.local(h.pillow);
            var q=p.relative(h.head.getOpposite());
            int a=bin(p.getX(),p.getZ()),b=bin(q.getX(),q.getZ());
            expected.computeIfAbsent(a,k->new ArrayList<>()).add(h);
            if(a!=b)expected.computeIfAbsent(b,k->new ArrayList<>()).add(h);
        }
        Files.createDirectories(dir);
        var output=Files.newOutputStream(dir.resolve("stone.bin.gz"));
        blocks=new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(output,65536){
            {def.setLevel(1);}
        },65536));
        palette.add("id\tstate\tmin\tmax\ttop\tfluid\treplace");
        number(Blocks.AIR.defaultBlockState());
        homes.add("x\ty\tz\trole\ttether\tname\ttrade\tstandX\tstandY\tstandZ");
    }
    private int number(BlockState b){
        var before=ids.get(b);
        if(before!=null)return before;
        var space=EmptyBlockGetter.INSTANCE;
        var shape=b.getCollisionShape(space,BlockPos.ZERO);
        double low=shape.isEmpty()?0:shape.min(Direction.Axis.Y);
        double high=shape.isEmpty()?0:shape.max(Direction.Axis.Y);
        int id=ids.size();
        if(id>65535)throw new IllegalStateException("palette overflow");
        ids.put(b,id);
        palette.add(id+"\t"+b+"\t"+low+"\t"+high+"\t"+(b.isFaceSturdy(space,BlockPos.ZERO,Direction.UP)?1:0)
            +"\t"+(b.getFluidState().isEmpty()?0:1)+"\t"+(b.canBeReplaced()?1:0));
        return id;
    }
    public void band(ServerLevel l,int z){
        try{
            for(int x=-EDGE;x<EDGE;x+=16){
                var tile=new Tile(l,x,z,true);
                // Export the input used to compute extra beds, then measure the finished floor.
                OathholdSectorPiece.buildCity(tile,false);
                tile.collect();
                furnished(tile);
            }
            if((z&127)==112)System.out.println("ROOMS through "+(z+15)+" beds "+beds+" standing "+made+" missed "+refused);
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    public void compare(ServerLevel l,BlockPos origin){
        int samples=0,fail=0;
        for(int z=128;z<=144;z+=16){
            var tile=new Tile(l,-128,z,false);
            OathholdSectorPiece.buildCity(tile);
            for(int y=-2;y<=4;y++)for(int x=-127;x<=-123;x++)for(int k=0;k<16;k++){
                if(z+k<136 || z+k>155)continue;
                var actual=l.getBlockState(origin.offset(x,y,z+k));
                var expected=tile.get(x,y,z+k);
                if(!actual.is(expected.getBlock()))fail++;
                samples++;
            }
        }
        System.out.println("ROOMS compared "+samples+" discrepancies "+fail);
        if(samples!=700 || fail>10)throw new AssertionError("shore differs "+fail);
    }
    public void verify(){
        int expected=OathholdPopulation.countPlannedCitizens();
        System.out.println("ROOMS total columns "+columns+" planned "+expected+" stood "+made+" missed "+refused+
            " pillow blocks "+beds+" states "+ids.size()+" at "+dir.toAbsolutePath());
        System.out.println("ROOMS assigned bed halves checked "+checked);
        if(checked!=expected*2 || beds<5000 || columns!=EDGE*EDGE*4 || made+refused!=expected)
            throw new AssertionError("incomplete city survey");
    }
    static void leases(Path file)throws IOException{
        var data=new ArrayList<String>();
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            RailShift.Tenant bed=GateHours.at(p.lx(),p.ly(),p.lz(),p.archetype());
            if(bed==null)bed=WardFolk.at(p.lx(),p.ly(),p.lz(),p.archetype());
            if(bed==null)bed=RailWatch.at(p.lx(),p.ly(),p.lz(),p.archetype());
            if(bed==null)continue;
            boolean reserved=false;
            for(int time=0;time<24000;time+=500)reserved|=bed.asleep(time);
            if(!reserved)continue;
            var head=bed.pillow(new BlockPos(p.lx(),p.ly(),p.lz()));
            data.add(p.lx()+"\t"+p.ly()+"\t"+p.lz()+"\t"+head.getX()+"\t"+head.getY()+"\t"+head.getZ()+"\t"+bed.name());
        }
        Files.write(file,data);
    }

    @Override public void close()throws IOException{
        blocks.close();
        leases(dir.resolve("leases.tsv"));
        Files.write(dir.resolve("palette.tsv"),palette);
        Files.write(dir.resolve("people.tsv"),homes);
    }
}
