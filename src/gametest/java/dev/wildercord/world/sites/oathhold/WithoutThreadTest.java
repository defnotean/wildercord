package dev.wildercord.world.sites.oathhold;

public final class WithoutThreadTest extends BlueThreadTest {
    @Override protected Response answer(){return Response.LISTEN;}
}
