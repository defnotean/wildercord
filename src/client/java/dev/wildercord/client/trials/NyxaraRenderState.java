package dev.wildercord.client.trials;

import dev.wildercord.trials.TrialStation;
import java.util.List;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Client render snapshot for Nyxara, the Eclipse Sovereign and its astral telegraphs. */
public final class NyxaraRenderState extends EntityRenderState {
	public float bodyYaw;
	public int move;
	public float elapsedTicks;
	public float aimYaw;
	public boolean phaseTwo;
	public boolean staggered;
	public float hurtFlash;
	public List<TrialStation> stations = List.of();
}
