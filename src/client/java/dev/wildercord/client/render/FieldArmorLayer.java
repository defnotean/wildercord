package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.client.GuardianPanels;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.gear.ElementalArmor;
import dev.wildercord.trials.CoopTrialContent;
import dev.wildercord.wildlife.BelowkeeperEquipment;
import dev.wildercord.wildlife.MossveilCowl;
import dev.wildercord.wildlife.TidewardEquipment;
import java.util.EnumMap;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.client.GuardianPanels.Finish.*;

/** Shaped trim over the standard equipment layers. Every plate is owned by one
 * slot and one moving limb. Mixed sets keep their own crests and cuffs. */
public final class FieldArmorLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private enum Style { EMBERWEAVE, RIMEBOUND, STONEBOUND, SOVEREIGN, MIRROR_THREAD, MOSSVEIL, REEDWATER, ROOTBOUND }
    private enum Part { CROWN, BREAST, LEFT, RIGHT, LEFT_KNEE, RIGHT_KNEE, LEFT_BOOT, RIGHT_BOOT }

    private static final class Trim extends Model<Unit> {
        private final RenderType type;

        Trim(ModelPart root, Style style) {
            super(root, RenderTypes::entityCutout);
            type = RenderTypes.entityCutout(Wildercord.id("textures/entity/armor_trim/"
                +style.name().toLowerCase(Locale.ROOT)+".png"));
        }
    }

    private final EnumMap<Style, EnumMap<Part,Trim>> layers = new EnumMap<>(Style.class);

    public FieldArmorLayer(RenderLayerParent<AvatarRenderState,PlayerModel> parent) {
        super(parent);
        for (Style style : Style.values()) {
            var set = new EnumMap<Part,Trim>(Part.class);
            layers.put(style,set);
            if (style==Style.MOSSVEIL || style==Style.SOVEREIGN || elemental(style))
                add(style,Part.CROWN,g -> helmet(g,style));
            if (style==Style.MIRROR_THREAD || style==Style.SOVEREIGN || elemental(style))
                add(style,Part.BREAST,g -> pendant(g,style));
            for (int side : new int[]{-1,1}) {
                if (style==Style.MIRROR_THREAD || style==Style.SOVEREIGN || elemental(style))
                    add(style,side<0?Part.RIGHT:Part.LEFT,g -> pauldron(g,style,side));
                if (elemental(style))
                    add(style,side<0?Part.RIGHT_KNEE:Part.LEFT_KNEE,g -> knee(g,style,side));
                if (elemental(style) || style==Style.ROOTBOUND || style==Style.REEDWATER)
                    add(style,side<0?Part.RIGHT_BOOT:Part.LEFT_BOOT,g -> boot(g,style,side));
            }
        }
    }

    private static boolean elemental(Style style) {
        return style==Style.EMBERWEAVE || style==Style.RIMEBOUND || style==Style.STONEBOUND;
    }

    private void add(Style style, Part part, Consumer<GuardianPanels> builder) {
        var mesh = new MeshDefinition();
        builder.accept(new GuardianPanels(mesh.getRoot()));
        layers.get(style).put(part,new Trim(LayerDefinition.create(mesh,256,128).bakeRoot(),style));
    }

    private static @Nullable Style style(ItemStack stack) {
        if (stack.isEmpty()) return null;
        if (stack.getItem() instanceof ElementalArmor piece)
            return switch(piece.kind) {
                case EMBERWEAVE -> Style.EMBERWEAVE;
                case STONEBOUND -> Style.STONEBOUND;
                case RIMEBOUND -> Style.RIMEBOUND;
                case MIRROR_THREAD -> Style.MIRROR_THREAD;
            };
        if (stack.is(CoopTrialContent.SOVEREIGN_CROWN) || stack.is(CoopTrialContent.SOVEREIGNS_MANTLE))
            return Style.SOVEREIGN;
        if (stack.is(MossveilCowl.ITEM)) return Style.MOSSVEIL;
        if (stack.is(TidewardEquipment.WADERS)) return Style.REEDWATER;
        if (stack.is(BelowkeeperEquipment.GREAVES)) return Style.ROOTBOUND;
        return null;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState state, float yaw, float pitch) {
        if (state.isInvisible) return;
        var m = getParentModel();
        var chest = style(state.chestEquipment);
        var legs = style(state.legsEquipment);
        var feet = style(state.feetEquipment);
        draw(pose,out,light,state,m.head,style(state.headEquipment),Part.CROWN);
        draw(pose,out,light,state,m.body,chest,Part.BREAST);
        draw(pose,out,light,state,m.rightArm,chest,Part.RIGHT);
        draw(pose,out,light,state,m.leftArm,chest,Part.LEFT);
        draw(pose,out,light,state,m.rightLeg,legs,Part.RIGHT_KNEE);
        draw(pose,out,light,state,m.leftLeg,legs,Part.LEFT_KNEE);
        draw(pose,out,light,state,m.rightLeg,feet,Part.RIGHT_BOOT);
        draw(pose,out,light,state,m.leftLeg,feet,Part.LEFT_BOOT);
    }

    private void draw(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState state,
                      ModelPart anchor, @Nullable Style style, Part part) {
        if (style==null || !anchor.visible) return;
        var model = layers.get(style).get(part);
        if (model==null) return;
        pose.pushPose();
        anchor.translateAndRotate(pose);
        RenderCompat.submitModel(out.order(0), model, Unit.INSTANCE, pose, model.type, light,
            OverlayTexture.NO_OVERLAY,-1,state.outlineColor);
        pose.popPose();
    }

    private static void helmet(GuardianPanels g, Style style) {
        switch(style) {
            case EMBERWEAVE -> {
                // Swept crests with a split fire plume, open over the eyes.
                g.panel(IRON,0,-9.35F,-.15F,2.15F,1.18F,8,-.06F,0,0);
                g.panel(BODY,0,-10.5F,1,1.7F,2.23F,6,.31F,0,0);
                g.panel(ENAMEL,0,-11.49F,3,1.25F,1.6F,6,.12F,0,0);
                g.panel(LIGHT,0,-11.95F,5.24F,.82F,.81F,3,-.22F,0,0);
                g.roll(BRASS,0,-7.34F,-5.19F,2.36F,2.36F,.64F,.785F);
                g.roll(LIGHT,0,-7.32F,-5.6F,1.28F,1.28F,.41F,.785F);
                for (int s : new int[]{-1,1}) {
                    g.panel(IRON,5*s,-6.3F,-1,1.16F,3.2F,6.4F,.22F,0,0);
                    g.panel(BRASS,5.5F*s,-7.64F,1,1.08F,4,2.72F,-.58F,0,s*.18F);
                    g.panel(ENAMEL,5.9F*s,-9.61F,2.52F,.69F,2.24F,1.5F,-.83F,0,s*.1F);
                    g.roll(BRASS,s*2.84F,-6.56F,-5.25F,4.25F,.71F,.6F,-s*.35F);
                }
            }
            case RIMEBOUND -> {
                // Stepped crystal diadem with long outer icicles.
                for (int i=-2;i<=2;i++) {
                    float h=4.7F-1.16F*Math.abs(i);
                    g.roll(GLASS,i*1.96F,-8.35F-h*.4F,-4.48F,1.72F,h,1.56F,i*.14F);
                    g.roll(WHITE,i*2.1F,-8.38F-h*.84F,-4.65F,.88F,1.56F,1.01F,i*.14F);
                }
                for (int s : new int[]{-1,1}) {
                    g.roll(IRON,s*4.72F,-8,-1,1.8F,3.35F,5,s*.22F);
                    g.panel(GLASS,5.78F*s,-8.2F,1.1F,1.21F,5.82F,1.87F,-.55F,0,s*.43F);
                    g.roll(LIGHT,5.39F*s,-5.1F,-3.75F,.87F,4,1.17F,-s*.17F);
                    g.roll(ENAMEL,s*2.32F,-6.31F,-5.28F,4.71F,.73F,.67F,-s*.29F);
                }
            }
            case STONEBOUND -> {
                // A heavy stone brow and two root horns curved back toward the crown.
                g.box(STONE,0,-8.76F,.25F,10.43F,1.47F,9.86F);
                g.box(ENAMEL,-1.1F,-9.65F,.5F,6.4F,.83F,7.3F);
                g.box(BODY,0,-7.27F,-5.2F,3.42F,2.03F,1.05F);
                g.roll(LIGHT,0,-7.12F,-5.9F,1,1,.46F,.785F);
                for (int s : new int[]{-1,1}) {
                    g.box(IRON,5.14F*s,-5.37F,-1,1.72F,5,5.8F);
                    g.roll(BODY,6.35F*s,-6.2F,-.75F,3.25F,2.43F,2.77F,-s*.54F);
                    g.roll(BRASS,7.54F*s,-7.97F,-.65F,1.98F,2.2F,2.2F,s*.19F);
                    g.roll(WHITE,7.21F*s,-9.42F,-.57F,1.14F,2.23F,1.63F,-s*.48F);
                    g.box(ENAMEL,3.31F*s,-7.14F,-5.34F,2.7F,1.07F,.76F);
                }
            }
            case SOVEREIGN -> {
                for (int i=-2;i<=2;i++) {
                    float x=i*2.2F;
                    g.roll(BRASS,x,-8.05F,-4.55F,1.34F,i%2==0?3.53F:2.18F,1.19F,.135F*i);
                    g.roll(LIGHT,x*1.106F,i%2==0?-9.96F:-9.36F,-4.57F,.91F,.91F,.89F,.79F);
                }
                g.roll(BRASS,0,-6.8F,-5.17F,2.63F,2.63F,.84F,.785F);
                g.roll(GLASS,0,-6.76F,-5.63F,1.91F,1.91F,.45F,.785F);
            }
            case MOSSVEIL -> {
                g.box(BODY,0,-8.89F,.66F,9.8F,1.2F,9);
                g.box(ENAMEL,-.37F,-9.53F,1,7.41F,1.03F,6);
                g.panel(STONE,0,-5.13F,5.15F,8,7,1.46F,-.14F,0,0);
                g.box(BODY,0,-7.48F,-5.38F,7.2F,1.6F,1.25F);
                for (int s : new int[]{-1,1}) {
                    g.roll(ENAMEL,4.86F*s,-7.26F,-4.67F,1.38F,4.36F,1.7F,.17F*s);
                    g.roll(GLASS,5.16F*s,-8.6F,-2,1.85F,4.25F,1.16F,.7F*s);
                    g.roll(LIGHT,5.25F*s,-5.16F,-4.28F,.8F,2.7F,.87F,-s*.22F);
                }
            }
            default -> throw new IllegalArgumentException(style.toString());
        }
    }

    private static void pendant(GuardianPanels g, Style style) {
        switch(style) {
            case EMBERWEAVE -> {
                g.roll(BRASS,0,4.06F,-3.17F,2.8F,2.8F,1.06F,.785F);
                g.roll(ENAMEL,0,3.97F,-3.92F,2,2,.58F,.785F);
                g.roll(LIGHT,0,3.85F,-4.26F,.96F,.96F,.36F,.785F);
                for (int s : new int[]{-1,1})
                    g.roll(BRASS,2.7F*s,4.94F,-3.16F,.85F,6.35F,.72F,.76F*s);
            }
            case STONEBOUND -> {
                g.roll(IRON,0,4.92F,-3.21F,2.64F,12.9F,.61F,.72F);
                g.roll(BODY,0,4.92F,-3.56F,1.95F,12.77F,.55F,.72F);
                g.roll(BRASS,-.46F,5.74F,-4,3.01F,3.01F,.82F,.72F);
                g.roll(GLASS,-.46F,5.74F,-4.54F,1.86F,1.86F,.44F,.72F);
            }
            case RIMEBOUND -> {
                g.roll(IRON,0,4.51F,-3.05F,4.77F,4.77F,.98F,.785F);
                g.roll(GLASS,0,4.51F,-3.63F,3.87F,3.87F,.82F,.785F);
                g.roll(WHITE,0,4.26F,-4.18F,1.71F,1.71F,.5F,.785F);
                for (int i=0;i<4;i++)
                    g.roll(GLASS,0,1.9F+i*2.2F,3.23F,1.77F,1.77F,.98F,.785F);
            }
            case MIRROR_THREAD, SOVEREIGN -> {
                boolean royal=style==Style.SOVEREIGN;
                for (int s : new int[]{-1,1}) {
                    // Folded collar and pleated mantle, open down the back
                    // centre so an equipped backpack can sit over the cloth.
                    g.roll(BRASS,s*2.63F,1.85F,-3.19F,1.2F,6.4F,.87F,s*.96F);
                    g.roll(BODY,s*4.63F,.02F,1.28F,1.84F,3.9F,5,s*.25F);
                    g.panel(ENAMEL,s*3.83F,6.4F,3.63F,2.81F,14,1.28F,.127F,0,-s*.09F);
                    g.panel(BRASS,s*4.94F,6.82F,4.1F,.73F,14,.78F,.127F,0,-s*.09F);
                    if (royal) g.roll(GLASS,s*4.4F,12.46F,4.91F,1.36F,1.36F,.5F,.785F);
                }
                g.roll(BRASS,0,3.3F,-3.57F,2.73F,2.73F,.86F,.785F);
                g.roll(GLASS,0,3.3F,-4.1F,1.84F,1.84F,.59F,.785F);
                g.box(LIGHT,0,3.17F,-4.44F,.46F,1.72F,.34F);
            }
            default -> throw new IllegalArgumentException(style.toString());
        }
    }

    private static void pauldron(GuardianPanels g, Style style, int s) {
        switch(style) {
            case EMBERWEAVE -> {
                for (int i=0;i<3;i++) {
                    g.roll(BODY,s*(2.25F+i*.16F),-2.72F+i*1.26F,0,5.47F-i*.51F,1.65F,6.71F-i*.13F,s*.24F);
                    g.roll(BRASS,s*(2.25F+i*.16F),-2.15F+i*1.26F,-3.32F,5.42F-i*.49F,.51F,.43F,s*.24F);
                }
                g.roll(ENAMEL,4.11F*s,-3.57F,.55F,1.4F,3.3F,3.76F,.73F*s);
                g.roll(BRASS,5.07F*s,-4.52F,.71F,.79F,1.97F,2,.85F*s);
            }
            case RIMEBOUND -> {
                g.roll(IRON,2.2F*s,-2.08F,0,5.46F,2.52F,6.8F,s*.14F);
                for (int i=0;i<3;i++) {
                    g.roll(i==1?GLASS:ENAMEL,(3.4F+i*.73F)*s,-2.91F+i*1.02F,1.42F-i*1.56F,
                        1.91F,5.94F-i*.69F,1.99F,(.38F+i*.32F)*s);
                    g.roll(WHITE,(4.57F+i*.98F)*s,-5.59F+i*1.74F,1.47F-i*1.56F,
                        .93F,1.8F,1.02F,(.38F+i*.32F)*s);
                }
            }
            case STONEBOUND -> {
                g.roll(STONE,2.57F*s,-1.81F,0,5.71F,4.36F,7.16F,s*.21F);
                g.roll(BODY,2.31F*s,-4,0,5.36F,1.23F,6.19F,s*.21F);
                g.roll(ENAMEL,2.11F*s,-4.39F,-.13F,4.26F,1.1F,5.54F,s*.18F);
                g.roll(BRASS,2.66F*s,-1.94F,-3.69F,2.4F,2.4F,.5F,.785F);
                g.roll(IRON,2.66F*s,-1.94F,-4.01F,1.44F,1.44F,.32F,.785F);
            }
            case MIRROR_THREAD, SOVEREIGN -> {
                boolean royal=style==Style.SOVEREIGN;
                for (int i=0;i<3;i++) {
                    g.roll(i==0?BRASS:BODY,(2.41F+.49F*i)*s,-2.25F+i,0,4.94F-i*.86F,1.53F,6.83F-.26F*i,.4F*s);
                }
                for (int i=0;i<(royal?4:2);i++)
                    g.box(royal?BRASS:GLASS,5.06F*s,1.28F,-2.24F+i*1.5F,.63F,2.3F+i*.58F,.68F);
                g.roll(GLASS,2.92F*s,-1.38F,-3.38F,1.71F,1.71F,.46F,.785F);
            }
            default -> throw new IllegalArgumentException(style.toString());
        }
    }

    private static void knee(GuardianPanels g,Style style,int s) {
        g.box(IRON,s*1.94F,5.48F,0,1.24F,2.3F,5.15F);
        switch(style) {
            case EMBERWEAVE -> g.roll(BRASS,s*.32F,5.53F,-2.87F,2.29F,2.29F,.6F,.785F);
            case STONEBOUND -> g.roll(STONE,s*.47F,5.5F,-2.81F,3.55F,2.6F,.93F,-s*.21F);
            case RIMEBOUND -> g.roll(GLASS,s*.17F,5.41F,-2.81F,2.91F,2.91F,.84F,.785F);
            default -> throw new IllegalArgumentException(style.toString());
        }
    }

    private static void boot(GuardianPanels g,Style style,int s) {
        if (style==Style.ROOTBOUND) {
            for (int i=0;i<3;i++)
                g.roll(i==1?BRASS:BODY,s*(1.92F-.95F*i),8.68F,-3.18F,.73F,5.2F,.77F,s*(.43F-i*.33F));
            g.roll(ENAMEL,s*2.78F,6.36F,.16F,1.21F,3.8F,1.2F,s*.48F);
        } else if (style==Style.REEDWATER) {
            g.box(BODY,s*.37F,1.42F,0,5.58F,1.69F,6.21F);
            g.box(BRASS,s*1.65F,1.42F,-3.17F,1.17F,1.68F,.68F);
            g.box(IRON,s*.34F,10.93F,-3.21F,4.45F,1.47F,1.21F);
        } else {
            g.box(BODY,s*.3F,10.88F,-3.16F,4.26F,1.5F,1.35F);
            g.box(BRASS,s*.36F,8.92F,-3,4.19F,.68F,.68F);
            g.roll(style==Style.STONEBOUND?STONE:ENAMEL,s*2.89F,8.84F,1.91F,1.02F,3.94F,2.13F,s*.19F);
        }
    }
}
