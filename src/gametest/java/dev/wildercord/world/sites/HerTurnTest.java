package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.ReaderCard.Ending;

/** The other ending, played from a fresh save. */
public final class HerTurnTest extends FirstReaderTest {
    @Override protected Ending ending(){return Ending.WHEELS;}
}
