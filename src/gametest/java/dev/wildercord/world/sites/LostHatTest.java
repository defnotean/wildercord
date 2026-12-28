package dev.wildercord.world.sites;

/** Return the first hat instead of asking the ferryman to dance. */
public final class LostHatTest extends FifthShadowTest {
    @Override protected boolean dance(){return false;}
}
