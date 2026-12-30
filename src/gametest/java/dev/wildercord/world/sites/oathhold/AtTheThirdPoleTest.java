package dev.wildercord.world.sites.oathhold;

/** Ask to take part while Kavi is talking. Wait through Elva's
 * answer, then hear the original participants finish without help. */
public final class AtTheThirdPoleTest extends BlueThreadTest {
    @Override protected Response answer(){return Response.ADVISE;}
    @Override protected boolean interrupt(){return true;}
}
