package dev.wildercord.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashSet;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** The keyboard handler delivers press and auto-repeat through the same
 * Screen method. An answer is a deliberate press, even when the server
 * already sent the next offer. Reading and focus keys can still repeat. */
final class ReplyKeys {
    private final HashSet<Integer> down=new HashSet<>();

    boolean repeat(KeyEvent event,boolean live){
        int key=event.key();
        if((key<InputConstants.KEY_1 || key>InputConstants.KEY_6) && key!=InputConstants.KEY_L && !event.isSelection())
            return false;
        boolean held=!down.add(key);
        return held && !(live && key==InputConstants.KEY_SPACE);
    }
    void release(int key){down.remove(key);}
    void clear(){down.clear();}

    /** Keep each literal button label intact for keyboard/controller
     * navigation. Give the narrator a word for a symbol and the same
     * shortcut number a sighted reader sees beside every response. */
    static Component spoken(int index,Component label,@Nullable Component explanation){
        if(index<0)return explanation==null?label:explanation;
        var words=Component.literal((index+1)+". ").append(label);
        return explanation==null?words:words.append(". ").append(explanation);
    }
}
