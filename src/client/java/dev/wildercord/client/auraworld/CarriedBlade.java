package dev.wildercord.client.auraworld;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SwordMesh;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * The steel a visitor carries is the school master's loft, including the
 * individual openings. Bake it once into ordinary item quads. The engine
 * still owns the pose in either hand, enchantment glint and item layers.
 * Other renderers and packs can continue to read the cuboid casting.
 */
public final class CarriedBlade {
    private CarriedBlade(){}
    private static final String PATH="item/master_blade/";
    private static final String HAND="_in_hand";

    static String school(Identifier id){
        String path=id.getPath();
        if(!id.getNamespace().equals(Wildercord.MOD_ID) || !path.startsWith(PATH) || !path.endsWith(HAND))return "";
        String key=path.substring(PATH.length(),path.length()-HAND.length());
        return SwordMesh.SCHOOL.containsKey(key)?key:"";
    }

    public static void register(){
        ModelLoadingPlugin.register(context->context.modifyModelOnLoad().register((base,resource)->{
            String key=school(resource.id());
            return key.isEmpty() || base==null || base.geometry()==null ? base : new Forged(base,key);
        }));
    }

    private record Forged(UnbakedModel base,String key) implements UnbakedModel {
        @Override public Boolean ambientOcclusion(){return base.ambientOcclusion();}
        @Override public GuiLight guiLight(){return base.guiLight();}
        @Override public ItemTransforms transforms(){return base.transforms();}
        @Override public TextureSlots.Data textureSlots(){return base.textureSlots();}
        @Override public Identifier parent(){return base.parent();}
        @Override public UnbakedGeometry geometry(){
            return (slots,baker,state,debug)->{
                var surface=slots.getMaterial("metal");
                if(surface==null || !surface.sprite().equals(Wildercord.id("block/forge_"+key+"_fold")))
                    return base.geometry().bake(slots,baker,state,debug);
                var metal=baker.materials().get(surface,debug);
                var sprite=metal.sprite();
                if(sprite.contents().width()!=256 || sprite.contents().height()!=256)
                    return base.geometry().bake(slots,baker,state,debug);
                var blade=SwordMesh.SCHOOL.get(key);
                var vertices=cast(blade);
                var cache=baker.interner();
                for(int i=0;i<vertices.length;i++)vertices[i]=cache.vector(vertices[i]);
                var films=new BakedQuad.MaterialInfo[13];
                for(int light:new int[]{0,9,12})
                    films[light]=cache.materialInfo(BakedQuad.MaterialInfo.of(metal,sprite.transparency(),-1,null,light));
                var out=new QuadCollection.Builder();
                var xyz=blade.positions();
                var normal=new Vector3f();
                var other=new Vector3f();
                for(int face=0;face<blade.faceCount();face++){
                    int a=blade.point(face,0), b=blade.point(face,1), c=blade.point(face,2), d=blade.point(face,3);
                    normal.set(vertices[b]).sub(vertices[a]).cross(other.set(vertices[d]).sub(vertices[a]));
                    if(normal.lengthSquared()<1e-19F)continue;
                    int mat=blade.material(face);
                    int light=mat==9?12:mat==8 || mat==10?9:0;
                    var dir=Direction.getApproximateNearest(normal.x,normal.y,normal.z);
                    out.addUnculledFace(new BakedQuad(vertices[a],vertices[b],vertices[c],vertices[d],
                            uv(sprite,mat,xyz[a*3+2],false),uv(sprite,mat,xyz[b*3+2],true),
                            uv(sprite,mat,xyz[c*3+2],true),uv(sprite,mat,xyz[d*3+2],false),
                            dir,films[light]));
                }
                return out.build();
            };
        }
    }

    // The item strip uses 22 texels per material and the same four rows
    // per rig pixel as the actor. Leave a margin to the next facet.
    static float u(int metal,boolean right){return (metal*22+(right?19:3))/256F;}
    static float v(float rearward){return (192.5F+rearward*4)/256F;}
    private static long uv(TextureAtlasSprite sprite,int metal,float back,boolean right){
        return UVPair.pack(sprite.getU(u(metal,right)),sprite.getV(v(back)));
    }

    static Vector3fc[] cast(SwordMesh mesh){
        var xyz=mesh.positions();
        var out=new Vector3fc[xyz.length/3];
        float heel=0;
        for(int i=2;i<xyz.length;i+=3)heel=Math.max(heel,xyz[i]);
        float unit=27.6F/(16*(mesh.reach()+heel));
        float mid=(mesh.reach()-heel)*.5F;
        for(int i=0;i<out.length;i++){
            var at=new Vector3f(-xyz[3*i+1],-xyz[3*i+2]-mid,xyz[3*i]);
            out[i]=at.rotateZ(-(float)Math.PI/4).mul(unit).add(.5F,.5F,.5F);
        }
        return out;
    }
}
