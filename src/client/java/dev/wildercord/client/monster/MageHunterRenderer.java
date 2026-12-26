package dev.wildercord.client.monster;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.client.auraworld.TravellerView;
import dev.wildercord.monster.MageHunter;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.VindicatorRenderer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;

/**
 * A mage-hunter: a vindicator's frame in its own skin (tools/magic_art.py), a deep hood over the hat layer and a grey coat
 * stitched with broken runes.
 */
public class MageHunterRenderer extends VindicatorRenderer {
    private final TravellerView travellers=new TravellerView();

    @Override
    public void extractRenderState(Vindicator mob,IllagerRenderState state,float partial){
        super.extractRenderState(mob,state,partial);
        if(mob instanceof MageHunter hunter)TravellerView.capture(hunter.crossing(),state,partial,mob.level().getGameTime(),true);
    }
    @Override
    protected @Nullable RenderType getRenderType(IllagerRenderState state,boolean visible,boolean translucent,boolean glowing){
        return TravellerView.present(state)?null:super.getRenderType(state,visible,translucent,glowing);
    }
    @Override
    protected boolean shouldRenderLayers(IllagerRenderState state){
        return !TravellerView.present(state) && super.shouldRenderLayers(state);
    }
    @Override
    public void submit(IllagerRenderState state,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
        super.submit(state,stack,collector,camera);
        travellers.draw(state,stack,collector);
    }

	private static final Identifier TEXTURE = Wildercord.id("textures/entity/mage_hunter.png");

	public MageHunterRenderer(EntityRendererProvider.Context context) {
		super(context);
		// The hood: the illager model's hat layer, which vindicators leave hidden.
		getModel().getHat().visible = true;
	}

	@Override
	public Identifier getTextureLocation(IllagerRenderState state) {
		return TEXTURE;
	}
}
