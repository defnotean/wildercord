package dev.wildercord.folk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class WatchCallTest {
    @Test void avoidDroppingAMerchantIntoARavineOrAboveTheWatch(){
        for(int y=30;y<=80;y++)assertEquals(y>=48 && y<=72,WatchCall.visibleBank(78,y));
    }
    @Test void bothFireAndGameRuleAreRequiredAfterTheWait(){
        for(boolean lit:new boolean[]{true,false})for(boolean traders:new boolean[]{true,false}){
            assertFalse(WatchCall.available(300,301,lit,traders));
            assertEquals(lit&&traders,WatchCall.available(301,301,lit,traders));
            assertEquals(lit&&traders,WatchCall.available(500,301,lit,traders));
        }
    }
}
