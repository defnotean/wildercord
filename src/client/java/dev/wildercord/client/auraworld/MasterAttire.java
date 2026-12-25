package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.client.GuardianPanels;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static dev.wildercord.client.GuardianPanels.Finish.*;

/**
 * Hand-built school regalia. Rest coordinates use Minecraft model pixels with
 * the origin of each part on its own joint. One set of fittings follows both
 * the native bowing/kneeling poses and the imported combat clips.
 */
final class MasterAttire extends RenderLayer<AuraFighterRenderState, MasterModel> {
    private record Fittings(Identifier texture, ModelPart head, ModelPart front,
                            ModelPart right, ModelPart left) {}

    private static final UvMapping DIRECT = new UvMapping() {
        @Override public float getU(float u) { return u; }
        @Override public float getV(float v) { return v; }
    };
    private final Map<String,Fittings> designs = new HashMap<>();

    MasterAttire(RenderLayerParent<AuraFighterRenderState,MasterModel> parent, Set<String> schools) {
        super(parent);
        for (var school : schools) designs.put(school, dress(school));
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light,
                       AuraFighterRenderState state, float yRot, float xRot) {
        var style = designs.get(state.method);
        if (style==null || state.isInvisible || state.getData(MasterMotion.RIG)!=null) return;
        var model = getParentModel();
        model.setupAnim(state);
        var type = RenderTypes.entityCutout(style.texture);
        stack.pushPose();
        model.root().translateAndRotate(stack);
        attach(stack,collector,light,type,model.head,style.head);
        attach(stack,collector,light,type,model.body,style.front);
        attach(stack,collector,light,type,model.rightArm,style.right);
        attach(stack,collector,light,type,model.leftArm,style.left);
        stack.popPose();
    }

    private static void attach(PoseStack stack,SubmitNodeCollector collector,int light,RenderType type,
                               ModelPart joint,ModelPart fittings) {
        stack.pushPose();
        joint.translateAndRotate(stack);
        collector.order(0).submitModelPart(fittings,stack,type,light,OverlayTexture.NO_OVERLAY,DIRECT);
        stack.popPose();
    }

    void combat(String school,MasterRig rig,Matrix4f[] matrices,PoseStack stack,SubmitNodeCollector collector,
                int light,int overlay,int color,int order) {
        var style = designs.get(school);
        if (style==null || (color>>>24)<4) return;
        var type = color>>>24==255 ? RenderTypes.entityCutout(style.texture) : RenderTypes.entityTranslucent(style.texture);
        var layer = collector.order(order);
        // Combat bones are Y-up, in pixels. The extra six pixels on the chest
        // restore the native shoulder origin. Leave the root mirror in place.
        piece(layer,stack,matrices[rig.head],type,style.head,0,light,overlay,color);
        piece(layer,stack,matrices[rig.index("chest")],type,style.front,6,light,overlay,color);
        piece(layer,stack,matrices[rig.index("arm_r")],type,style.right,0,light,overlay,color);
        piece(layer,stack,matrices[rig.index("arm_l")],type,style.left,0,light,overlay,color);
    }

    private static void piece(net.minecraft.client.renderer.OrderedSubmitNodeCollector layer,
                              PoseStack stack,Matrix4f joint,RenderType type,ModelPart part,
                              int lift,int light,int overlay,int color) {
        if (Math.abs(joint.determinant3x3())<1E-6F) return;
        stack.pushPose();
        stack.mulPose(joint);
        stack.translate(0,lift,0);
        stack.scale(16,-16,16);
        layer.submitModelPart(part,stack,type,light,overlay,DIRECT,color,0);
        stack.popPose();
    }

    static boolean closedHelm(String school) {
        return switch (school) {
            case "stone", "gale", "iron", "venom", "dune" -> true;
            default -> false;
        };
    }

    private static Fittings dress(String school) {
        MeshDefinition mesh = new MeshDefinition();
        var root = new GuardianPanels(mesh.getRoot());
        var hat = root.joint("head",0,0,0);
        var chest = root.joint("chest",0,0,0);
        var right = root.joint("right",0,0,0);
        var left = root.joint("left",0,0,0);

        // A common order: metal-edged gorget, split sash and a lapel pin.
        chest.box(BODY,0,1.35F,0,9.46F,2.2F,5.51F);
        chest.box(BRASS,0,.49F,0,9.63F,.58F,5.64F);
        chest.roll(ENAMEL,1,3.78F,-2.47F,1.6F,7.67F,1.18F,.81F);
        chest.roll(BRASS,.38F,3.32F,-3.11F,.41F,7.27F,.43F,.81F);
        chest.roll(IRON,-1.78F,5.68F,-3.15F,2.42F,2.42F,1,.785F);
        chest.roll(BRASS,-1.78F,5.68F,-3.76F,1.81F,1.81F,.55F,.785F);
        chest.roll(LIGHT,-1.78F,5.68F,-4.13F,1.09F,1.09F,.47F,.785F);
        hat.box(BODY,0,-6.03F,0,9.56F,1.65F,9.55F);
        hat.box(BRASS,0,-5.5F,0,9.77F,.53F,9.76F);
        for (int side : new int[]{-1,1}) {
            var arm = side<0?right:left;
            arm.box(IRON,0,.16F,0,4.86F,4.99F,4.97F);
            arm.roll(BODY,side*.44F,-.82F,0,5.63F,3.43F,5.64F,side*.21F);
            arm.roll(BRASS,side*.13F,.73F,0,5.86F,.65F,5.94F,side*.21F);
            arm.roll(ENAMEL,side*.44F,-.8F,-2.88F,2.4F,2.4F,.76F,.785F);
            arm.roll(LIGHT,side*.44F,-.8F,-3.38F,1.33F,1.33F,.53F,.785F);
        }

        switch (school) {
            case "ember" -> {
                // White-hot tips set into the blacksmith's copper fire crown.
                hat.roll(BRASS,0,-7.16F,-5,3.02F,3.02F,1,.785F);
                hat.roll(LIGHT,0,-7.16F,-5.65F,1.78F,1.78F,.67F,.785F);
                for (int s : new int[]{-1,1}) {
                    hat.roll(ENAMEL,s*3.68F,-8.19F,-3.72F,2.18F,6.77F,1.89F,s*.61F);
                    hat.roll(BRASS,s*3.77F,-8.15F,-4.98F,.74F,6.41F,.67F,s*.61F);
                    hat.roll(LIGHT,s*5.62F,-11.16F,-3.72F,1.37F,2.81F,1.62F,s*.21F);
                    hat.roll(BODY,s*2.87F,-8.94F,-3.23F,1.58F,4.77F,1.82F,s*.13F);
                }
                left.roll(ENAMEL,2,-2.33F,0,4.27F,2,5.93F,.37F);
                left.roll(LIGHT,2.41F,-2.91F,0,4.46F,.79F,5.73F,.37F);
            }
            case "gale" -> {
                // A folded travelling hat, two streamers caught to one side.
                hat.box(BRASS,0,-6.86F,0,16.49F,.88F,13.26F);
                hat.box(ENAMEL,0,-7.79F,0,14.41F,1.34F,12.56F);
                hat.box(BODY,0,-9,0,11.36F,1.72F,10.73F);
                hat.box(BRASS,0,-10,0,8.26F,.81F,8.21F);
                hat.roll(GLASS,6,-8.58F,-3,1.37F,7.75F,1.39F,.87F);
                hat.roll(WHITE,8.87F,-11.16F,-3,.76F,2.76F,.96F,.81F);
                for (int n=0;n<2;n++) hat.panel(BODY,5.54F+n,0,4,1,.83F,10.41F-n,.66F,.42F,0);
            }
            case "stone" -> {
                // Basalt steps and a single faceted brow stone.
                hat.box(STONE,0,-7.97F,0,10.03F,3.37F,10.3F);
                hat.box(IRON,0,-9.61F,0,8.27F,1.31F,8.78F);
                hat.roll(BRASS,0,-6.66F,-5.38F,3.77F,3.77F,1.51F,.785F);
                hat.roll(LIGHT,0,-6.66F,-6.33F,2.11F,2.11F,.89F,.785F);
                for(int s : new int[]{-1,1}) {
                    hat.box(STONE,s*4.51F,-3.12F,-2,2.52F,6.14F,5.64F);
                    hat.box(GLASS,s*4.58F,-3.31F,-4.98F,1.2F,4.2F,.61F);
                    var arm=s<0?right:left;
                    arm.box(STONE,s*1.37F,-1.44F,0,6.5F,4.12F,6.88F);
                    arm.box(BRASS,s*1.37F,-2.83F,0,6.72F,.72F,7.02F);
                }
            }
            case "rime" -> {
                // Rime crystals grow in staggered pairs from the temples.
                for(int s : new int[]{-1,1}) {
                    for(int j=0;j<3;j++) {
                        hat.roll(j==0?ENAMEL:GLASS,s*(2.68F+j*1.46F),-8+j*.54F,-4.17F+j*1.74F,
                            1.85F,8-j*1.51F,1.77F,s*(.12F+j*.32F));
                        hat.roll(WHITE,s*(3.16F+j*2.06F),-12.3F+j*1.57F,-4.17F+j*1.74F,1.08F,2.27F,1.15F,s*(.16F+j*.28F));
                    }
                    hat.roll(LIGHT,s*3.83F,-5.66F,-4.83F,3.15F,.81F,.61F,-s*.58F);
                    chest.roll(GLASS,s*3.18F,1.94F,-2.92F,.86F,3.07F,.81F,-s*.34F);
                }
            }
            case "thunder" -> {
                // Twin forked conductors, with a narrow gold visor bar.
                hat.box(IRON,0,-5.34F,-4.58F,8.46F,1.77F,1.02F);
                hat.box(LIGHT,0,-5.28F,-5.21F,7.42F,.61F,.45F);
                for(int s : new int[]{-1,1}) {
                    hat.roll(BRASS,s*5,-6.72F,-2.19F,1.78F,5.8F,2.53F,s*.51F);
                    hat.roll(WHITE,s*5.17F,-9.18F,-2.13F,3.36F,1.34F,1.45F,-s*.51F);
                    hat.roll(LIGHT,s*5.22F,-11.68F,-2.16F,1.28F,5.63F,1.56F,s*.61F);
                    hat.box(BRASS,s*4.71F,-3.41F,-1.73F,1.81F,3.72F,3.89F);
                }
                right.roll(BODY,-2.32F,-1.23F,0,5.31F,3.81F,6.46F,.56F);
                right.roll(LIGHT,-3.2F,-1.26F,-3.33F,.98F,4.75F,.69F,.71F);
            }
            case "verdant" -> {
                // Asymmetric spray of leaves and three seeds on a cord.
                for (int s : new int[]{-1,1}) {
                    hat.roll(BRASS,s*4.8F,-7.67F,0,1.28F,8.67F,1.19F,s*.45F);
                    for (int n=0;n<(s>0?4:2);n++) {
                        hat.roll(n%2==0?BODY:GLASS,s*(5.26F+n*.66F),-6.52F-n*1.42F,-.24F,
                            3.23F,4.76F,1.29F,s*(n%2==0?1.18F:.27F));
                        hat.roll(LIGHT,s*(5.26F+n*.66F),-6.52F-n*1.42F,-1,.53F,3.62F,.55F,s*(n%2==0?1.18F:.27F));
                    }
                }
                hat.box(BRASS,-4.82F,-2.56F,-3,.42F,6.3F,.63F);
                for (int i=0;i<3;i++) hat.roll(i==2?WHITE:LIGHT,-4.82F,-3.9F+i*1.62F,-3,1.28F,1.27F,1.31F,.785F);
                left.roll(BODY,1.65F,-2.79F,0,4.21F,3.56F,4.53F,.43F);
            }
            case "hollow" -> {
                // A ringing dark gate above the empty lower half of the mask.
                hat.wheel(IRON,-7.73F,4.76F,8.19F,1.57F,16);
                hat.wheel(BRASS,-7.73F,4.76F,7.23F,.73F,16);
                hat.box(IRON,0,-1.47F,-4.37F,8.5F,3.39F,1.48F);
                for(int s : new int[]{-1,1}) {
                    hat.roll(GLASS,s*1.87F,-1.24F,-5.14F,.83F,3.29F,.73F,s*.41F);
                    hat.roll(BODY,s*4.15F,-3.85F,-4.31F,1.21F,6.72F,1.66F,s*.31F);
                    hat.roll(LIGHT,s*7.77F,-8.2F,3.94F,1.41F,1.41F,.83F,.785F);
                }
                hat.roll(LIGHT,0,-15.57F,4.76F,2.65F,2.65F,2,.785F);
            }
            case "starlit" -> {
                // A suspended eight-ray star between two high blue sails.
                for (int s : new int[]{-1,1}) {
                    hat.roll(ENAMEL,s*4.28F,-8,-2.6F,2.66F,8.32F,1.94F,s*.55F);
                    hat.roll(GLASS,s*5.67F,-9.63F,-3.65F,.72F,8.86F,.76F,s*.57F);
                    hat.roll(LIGHT,s*6.84F,-12.45F,-3.65F,1.83F,1.83F,1.17F,.785F);
                    hat.roll(WHITE,s*2.44F,-6.06F,-5.06F,.97F,.97F,.89F,.785F);
                }
                hat.box(BRASS,0,-8.25F,-4.91F,1.06F,5.92F,.81F);
                hat.box(BRASS,0,-8.25F,-4.94F,4.93F,.89F,.94F);
                hat.roll(LIGHT,0,-8.25F,-5.39F,2.6F,2.6F,.76F,.785F);
                hat.roll(WHITE,0,-8.25F,-5.92F,1.21F,1.21F,.64F,.785F);
            }
            case "hourglass" -> {
                // Two brass clock plates, stylised hourglass in front.
                hat.box(BRASS,0,-7.15F,-4.97F,5.73F,1,.98F);
                hat.box(BRASS,0,-11.54F,-4.97F,5.73F,1,.98F);
                hat.wheel(BRASS,-6.24F,-3.88F,4.52F,.52F,12);
                for (int s : new int[]{-1,1}) {
                    hat.box(BRASS,s*2.52F,-9.27F,-4.84F,.63F,4.26F,.87F);
                    hat.roll(GLASS,0,-9.32F+s*1.5F,-4.97F,2.06F,2.06F,.89F,.785F);
                    hat.box(IRON,s*4.83F,-4.91F,-1.41F,1.81F,4.86F,4.87F);
                    hat.roll(LIGHT,s*5.09F,-4.91F,-4.07F,1.73F,1.73F,.84F,.785F);
                    for(int j=0;j<3;j++) hat.box(BRASS,s*(4.88F+j*1.05F),-7.23F+j,-.95F,1.12F,3.45F,2.14F);
                }
                hat.box(LIGHT,0,-9.32F,-5.41F,.49F,2.61F,.46F);
            }
            case "crimson" -> {
                // Swept lacquered horns with a knot of red silk.
                hat.box(BODY,0,-1.33F,-4.53F,8.71F,3.07F,1.52F);
                for (int s : new int[]{-1,1}) {
                    hat.roll(IRON,s*4.76F,-7.44F,-2.8F,2.35F,6.92F,2.6F,s*.77F);
                    hat.roll(BODY,s*6.81F,-11.38F,-2.8F,1.87F,4.33F,2.14F,-s*.12F);
                    hat.roll(LIGHT,s*6.23F,-13.65F,-2.8F,1.12F,2.89F,1.18F,-s*.46F);
                    hat.roll(BRASS,s*2.71F,-1.14F,-5.47F,.93F,3.43F,.68F,-s*.43F);
                    chest.roll(BODY,s*2.75F,3.72F,-3.31F,1.43F,8.49F,.92F,-s*.56F);
                }
                hat.roll(BRASS,0,-6.46F,-4.91F,3.1F,3.1F,1.34F,.785F);
                hat.roll(ENAMEL,0,-6.46F,-5.65F,2.05F,2.05F,.86F,.785F);
            }
            case "tide" -> {
                // Three sets of swept gill blades on a sea-green hood.
                hat.roll(BRASS,0,-7.43F,-4.74F,3.56F,3.56F,1.23F,.785F);
                hat.roll(WHITE,0,-7.43F,-5.61F,1.93F,1.93F,.8F,.785F);
                for (int s : new int[]{-1,1}) {
                    for(int j=0;j<3;j++) {
                        hat.panel(j%2==0?BODY:ENAMEL,s*5.53F,-6.74F+j*1.48F,.31F,1.74F,2.77F,9.15F-j,
                            .79F-j*.43F,s*.64F,-s*.12F);
                        hat.panel(LIGHT,s*6.34F,-7.69F+j*2.08F,1.43F,.83F,1.41F,7.88F-j,
                            .79F-j*.43F,s*.64F,-s*.12F);
                    }
                    chest.roll(GLASS,s*3.14F,2.43F,-2.94F,2.47F,2.47F,.61F,.785F);
                }
                right.panel(GLASS,-1.71F,-2.84F,.32F,1.78F,5.33F,3.46F,-.53F,0,-.71F);
            }
            case "iron" -> {
                // Two-stepped, riveted kettle helm and a broad sword shoulder.
                hat.box(IRON,0,-7.81F,0,10.2F,4.13F,10.36F);
                hat.box(GLASS,0,-6.21F,0,12.29F,1.15F,11.93F);
                hat.box(BODY,0,-9.24F,0,10.63F,1.63F,10.69F);
                hat.box(BRASS,0,-5.13F,-5.66F,1.4F,5.53F,1.25F);
                for (int s : new int[]{-1,1}) {
                    hat.box(STONE,s*4.12F,-3.03F,-3.83F,2.13F,5.81F,2.83F);
                    hat.box(GLASS,s*4.14F,-3.11F,-5.37F,.87F,4.71F,.63F);
                    for(int n=0;n<3;n++) hat.box(BRASS,s*(1.59F+1.63F*n),-6.21F,-6.03F,.79F,.78F,.61F);
                }
                for(int n=0;n<3;n++) {
                    right.roll(STONE,-1.27F-n*.37F,-2.13F+n*1.78F,0,6.9F-n,2.19F,7-n,-.27F);
                    right.roll(GLASS,-1.36F-n*.37F,-1.59F+n*1.78F,0,7.06F-n,.72F,7.21F-n,-.27F);
                }
            }
            case "dune" -> {
                // A linen wrap and a bronze sun disk set over the left ear.
                hat.box(GLASS,0,-6.82F,0,10.56F,2.77F,10.69F);
                hat.roll(BODY,0,-8.64F,0,10.89F,2.21F,10.27F,-.22F);
                hat.roll(ENAMEL,0,-10.1F,0,9.21F,2.21F,9.64F,.19F);
                hat.box(GLASS,0,-1.19F,-4.42F,8.82F,3.37F,1.37F);
                hat.roll(BRASS,0,-1.82F,-5.22F,8.78F,.71F,.62F,-.15F);
                hat.roll(BRASS,4.77F,-7.02F,-4.81F,3.52F,3.52F,1.67F,.785F);
                hat.roll(IRON,4.77F,-7.02F,-5.83F,2.43F,2.43F,.79F,.785F);
                hat.roll(WHITE,4.77F,-7.02F,-6.29F,1.24F,1.24F,.39F,.785F);
                for (int n=0;n<3;n++) {
                    hat.panel(n==1?BODY:GLASS,5.25F+n*.71F,-3.32F+n*.31F,-2.32F+n*.67F,
                        1.13F,9.68F-n,1.77F,.22F,0,-.17F*n);
                    hat.box(BRASS,5.29F+n*1.35F,1.04F-n*.26F,-1.39F+n*.68F,1.19F,1.03F,1.96F);
                }
            }
            case "echo" -> {
                // Twin resonators and chimes under the shoulder caps.
                for (int s : new int[]{-1,1}) {
                    hat.box(IRON,s*5.42F,-5.77F,-1.23F,2.77F,5.76F,5.91F);
                    hat.roll(BRASS,s*5.42F,-5.77F,-4.17F,3.71F,3.71F,1.14F,.785F);
                    hat.roll(ENAMEL,s*5.42F,-5.77F,-4.88F,2.64F,2.64F,.42F,.785F);
                    hat.roll(LIGHT,s*5.42F,-5.77F,-5.16F,1.37F,1.37F,.47F,.785F);
                    hat.box(BRASS,s*5.46F,-8.51F,-1,4.72F,.94F,2.72F);
                    for (int a : new int[]{-1,1}) {
                        hat.box(GLASS,s*(5.46F+a*1.76F),-10.96F,-1,1,5.75F,1.36F);
                        hat.box(LIGHT,s*(5.46F+a*1.76F),-13.91F,-1,1.28F,1.42F,1.64F);
                    }
                    var arm=s<0?right:left;
                    for(int j=0;j<2;j++) {
                        arm.box(BRASS,s*2.72F,1.39F,-1.84F+j*2.72F,.71F,4.31F-j,.87F);
                        arm.box(WHITE,s*2.72F,3.73F-j*.41F,-1.84F+j*2.72F,1.13F,1.17F,1.23F);
                    }
                }
            }
            case "dawn" -> {
                // A half sun rising behind the hair, with tapered rays.
                for(int j=-4;j<=4;j++) {
                    double a=j*.39;
                    float x=(float)Math.sin(a),y=-(float)Math.cos(a);
                    hat.roll(BRASS,x*7.41F,-6.07F+y*7.41F,4.4F,3.04F,1.29F,1.37F,(float)a);
                    hat.roll(j%2==0?LIGHT:BODY,x*9.49F,-6.07F+y*9.49F,4.4F,1.17F,j%2==0?4.63F:2.88F,1.24F,(float)a);
                }
                hat.roll(BRASS,0,-6.18F,-4.98F,2.7F,2.7F,1.23F,.785F);
                hat.roll(WHITE,0,-6.18F,-5.77F,1.51F,1.51F,.62F,.785F);
                for (int s : new int[]{-1,1}) chest.roll(GLASS,s*2.43F,2.93F,-2.96F,6.25F,1.19F,.81F,-s*.5F);
            }
            case "venom" -> {
                // A cobalt cobra hood with slanted chartreuse eyes.
                hat.box(ENAMEL,0,-7.51F,0,10.1F,3.31F,10.43F);
                hat.box(BODY,0,-9.12F,-1.53F,8.46F,2.57F,7.84F);
                hat.box(IRON,0,-1.31F,-4.57F,8.48F,2.62F,1.43F);
                for(int s : new int[]{-1,1}) {
                    hat.roll(LIGHT,s*2.51F,-7.32F,-5.46F,2.37F,.93F,.76F,-s*.32F);
                    hat.roll(WHITE,s*2.66F,-1.31F,-5.37F,.94F,3.68F,.88F,s*.21F);
                    hat.roll(ENAMEL,s*6.18F,-5.48F,1,3.94F,10.46F,2.87F,s*.31F);
                    for(int j=0;j<3;j++) hat.roll(j==1?LIGHT:BRASS,s*(6.77F-j*.51F),-8+j*2.13F,-.72F,
                        3.65F,.97F,1.21F,-s*.56F);
                }
            }
            default -> throw new IllegalArgumentException("No fittings for "+school);
        }
        var parts = LayerDefinition.create(mesh,256,128).bakeRoot();
        return new Fittings(Wildercord.id("textures/entity/master_regalia/"+school+".png"),
            parts.getChild("head"),parts.getChild("chest"),parts.getChild("right"),parts.getChild("left"));
    }
}
