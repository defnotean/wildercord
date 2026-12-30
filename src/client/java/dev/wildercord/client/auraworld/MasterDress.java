package dev.wildercord.client.auraworld;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import dev.wildercord.Wildercord;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bake authored shapes onto the existing combat bones. No additional
 * hierarchy, mirrored joints or per-clip weapon offsets. Both the real
 * attack and its projection use this same wardrobe.
 */
final class MasterDress {
    private static final Map<String,Optional<MasterDress>> WARDROBE = new ConcurrentHashMap<>();
    private static final int OPEN=1,CLOSED=2,LIT=4,SMALL=8,RELAX=16,HOLD=32;
    private static final int[][] CORNERS={
        {0,2,3,1}, {5,7,6,4}, {1,3,7,5}, {4,6,2,0}, {2,6,7,3}, {4,0,1,5}
    };
    private static final int[][] NORMALS={
        {0,0,-1},{0,0,1},{1,0,0},{-1,0,0},{0,1,0},{0,-1,0}
    };
    final Identifier skin, light;
    final float[][] figure, blink, distant, jewels, dim;
    private final float[][] grasp;
    final @Nullable MasterFigure cut;

    static @Nullable MasterDress of(MasterRig rig,String school) {
        return WARDROBE.computeIfAbsent(school,id->{
            try {
                return Optional.of(read(rig,id));
            } catch (RuntimeException | IOException e) {
                Wildercord.LOGGER.warn("Using the original Sword Master clothes for {}",id,e);
                return Optional.empty();
            }
        }).orElse(null);
    }

    static MasterDress read(MasterRig rig,String id) throws IOException {
        String path="/assets/wildercord/rigs/dress/"+id+".json";
        try (var input=MasterDress.class.getResourceAsStream(path)) {
            if (input==null) throw new IOException("Missing "+path);
            var source=JsonParser.parseReader(new InputStreamReader(input,StandardCharsets.UTF_8)).getAsJsonObject();
            MasterDress dress=new MasterDress(rig,id,source.has("anatomy")?
                    new MasterFigure(rig,source.remove("anatomy").getAsJsonArray()):null);
            for(var entry:source.entrySet()){
                int bone=rig.index(entry.getKey());
                if(bone==rig.sword) throw new IOException("Weapon belongs to the forge");
                var parts=new ArrayList<Piece>();
                boolean eyes=false, fingers=false;
                for(var box:entry.getValue().getAsJsonArray()){
                    var piece=bake(box.getAsJsonArray(),bone==rig.head);
                    parts.add(piece);
                    eyes|=(piece.flags&(OPEN|CLOSED))!=0;
                    fingers|=(piece.flags&HOLD)!=0;
                }
                dress.figure[bone]=flatten(parts,CLOSED|HOLD,false);
                dress.distant[bone]=flatten(parts,CLOSED|HOLD|SMALL,false);
                dress.blink[bone]=eyes?flatten(parts,OPEN|HOLD,false):dress.figure[bone];
                if(fingers)dress.grasp[bone]=flatten(parts,CLOSED|RELAX,false);
                dress.jewels[bone]=flatten(parts,CLOSED,true);
                dress.dim[bone]=eyes?flatten(parts,OPEN,true):dress.jewels[bone];
            }
            if (dress.figure[rig.head].length==0 || dress.figure[rig.index("hand_r")].length==0)
                throw new IOException("Incomplete "+id);
            return dress;
        }
    }

    private MasterDress(MasterRig rig,String id,@Nullable MasterFigure cut) {
        this.cut=cut;
        this.grasp=new float[rig.bones.length][0];
        String path="textures/entity/master_rig/dress/"+id;
        skin=Wildercord.id(path+".png");
        light=Wildercord.id(path+"_light.png");
        int count=rig.bones.length;
        figure=new float[count][0];
        blink=new float[count][0];
        distant=new float[count][0];
        jewels=new float[count][0];
        dim=new float[count][0];
    }

    /** Change finger pose independently on the assisting hand. The
     * open and closed geometry share one texture and joint origin. */
    float[][] dress(Matrix4f[] pose,float[][] rest){
        return dress(pose,rest,null);
    }

    float[][] dress(Matrix4f[] pose,float[][] rest,MasterWalk.@Nullable Step visit){
        return dress(pose,rest,visit,null);
    }

    float[][] dress(Matrix4f[] pose,float[][] rest,MasterWalk.@Nullable Step visit,@Nullable MasterDraw draw){
        if(cut==null)return rest;
        return worn(cut.fit(pose,visit,draw),rest);
    }

    float[][] worn(int hands,float[][] rest){
        if(cut==null || hands==0)return rest;
        float[][] worn=rest.clone();
        if((hands&1)!=0)worn[cut.right]=grasp[cut.right];
        if((hands&2)!=0)worn[cut.left]=grasp[cut.left];
        return worn;
    }

    static boolean closing(String school,float age,float preparing){
        if (preparing>.04f || school.equals("iron") || school.equals("dawn"))return false;
        int salt=school.hashCode();
        int period=67+Math.floorMod(salt,53);
        int beat=Math.floorMod((int)age+Math.floorMod(salt,97),period);
        return beat<3 || (school.equals("echo") || school.equals("gale")) && beat>=8 && beat<10;
    }

    private record Piece(int flags,float[] data,float[] distant) {
        Piece(int flags,float[] data){this(flags,data,data);}
        float[] panels(int omit){return (omit&SMALL)==0 ? data : distant;}
    }

    private static float[] flatten(List<Piece> parts,int omit,boolean lit){
        int length=0;
        for(var p:parts)if((p.flags&omit)==0 && (!lit || (p.flags&LIT)!=0))length+=p.panels(omit).length;
        float[] out=new float[length];
        int offset=0;
        for(var p:parts){
            if((p.flags&omit)!=0 || lit && (p.flags&LIT)==0)continue;
            float[] mesh=p.panels(omit);
            System.arraycopy(mesh,0,out,offset,mesh.length);
            offset+=mesh.length;
        }
        return out;
    }

    /** One flag byte, lower corner, dimensions, rotation around the
     * centre and six UV rectangles in north, south, east, west, up, down order. */
    private static Piece bake(JsonArray cube,boolean head) throws IOException {
        if(cube.size()!=34 && cube.size()!=48)throw new IOException("Invalid fitting");
        int flags=cube.get(0).getAsInt();
        var origin=read(cube,1);
        var size=read(cube,4);
        if (Math.min(size.x,Math.min(size.y,size.z))<=0)throw new IOException("Zero area");
        // A relaxed finger occupies less volume than a stud. Treat the
        // articulated hand as a unit so fingers never disappear at range.
        // The rim of a floating nimbus consists of many small links.
        // Preserve those links and the beard, braids, downturned
        // horns and cheek plates beyond the skull. Interior trim
        // still uses the ordinary detail threshold.
        boolean outline=head && (origin.y+size.y>=3.79F || origin.y<=0F ||
            Math.max(-origin.x,origin.x+size.x)>=2.35F ||
            Math.max(-origin.z,origin.z+size.z)>=2.13F);
        if(size.x*size.y*size.z<(outline?.029F:.91F) && (flags&(LIT|OPEN|RELAX|HOLD))==0)flags|=SMALL;
        var angle=read(cube,7).mul((float)Math.PI/180);
        var spin=new Quaternionf().rotationZYX(angle.z,angle.y,angle.x);
        var center=new Vector3f(size).mul(.5f).add(origin);
        if(cube.size()==48){
            var full=MasterCarving.bake(cube,center,size.y,spin);
            // Keep emissive overlays exactly coincident and preserve the
            // full silhouette on the wide facets of a head, limb or boot.
            if((flags&(SMALL|LIT|CLOSED|HOLD|RELAX))!=0 ||
                    Math.max(cube.get(38).getAsFloat(),cube.get(45).getAsFloat())>(head?.49F:.71F))
                return new Piece(flags,full);
            return new Piece(flags,full,MasterCarving.distant(cube,center,size.y,spin));
        }
        var v=new Vector3f[8];
        for(int i=0;i<8;i++){
            v[i]=new Vector3f((i&1)==0?0:size.x,(i&2)==0?0:size.y,(i&4)==0?0:size.z)
                    .add(origin).sub(center).rotate(spin).add(center);
        }
        float[] data=new float[6*23];
        int pos=0;
        for(int i=0;i<6;i++){
            int k=10+i*4;
            float u=cube.get(k).getAsInt(),t=cube.get(k+1).getAsInt();
            float w=cube.get(k+2).getAsInt(),h=cube.get(k+3).getAsInt();
            if(u<0 || t<0 || w<1 || h<1 || u+w>512 || t+h>512)throw new IOException("Invalid dress tile");
            for(int j=0;j<4;j++){
                var a=v[CORNERS[i][j]];
                data[pos++]=a.x; data[pos++]=a.y; data[pos++]=a.z;
                data[pos++]=(u+(j<2?.02f:w-.02f))/512f;
                data[pos++]=(t+(j==0 || j==3?h-.02f:.02f))/512f;
            }
            var axis=NORMALS[i];
            var normal=new Vector3f(axis[0],axis[1],axis[2]).rotate(spin);
            data[pos++]=normal.x; data[pos++]=normal.y; data[pos++]=normal.z;
        }
        return new Piece(flags,data);
    }

    private static Vector3f read(JsonArray source,int k){
        return new Vector3f(source.get(k).getAsFloat(),source.get(k+1).getAsFloat(),source.get(k+2).getAsFloat());
    }
}
