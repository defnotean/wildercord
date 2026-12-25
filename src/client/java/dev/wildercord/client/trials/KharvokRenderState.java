package dev.wildercord.client.trials;

import dev.wildercord.trials.TrialStation;
import java.util.List;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Client render snapshot for Kharvok, the Crucible Sovereign and its foundry telegraphs. */
public final class KharvokRenderState extends EntityRenderState {
	public float bodyYaw;
	@org.jspecify.annotations.Nullable TrialIntent intent;
	public int move;
	public float elapsedTicks;
	public float aimYaw;
	public boolean phaseTwo;
	public boolean staggered;
	public float hurtFlash;
	public List<TrialStation> stations = List.of();
}
