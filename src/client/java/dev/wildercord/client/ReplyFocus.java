package dev.wildercord.client;

/** Keyboard navigation and reading take priority until the pointer
 * reaches a different GUI pixel. A resize or an inactive window can
 * update the rendered cursor without dispatching Screen.mouseMoved. */
final class ReplyFocus {
    enum Mode { POINTER, KEYS, READING }
    private Mode mode=Mode.POINTER;
    private int x,y;
    void reset(){mode=Mode.POINTER;}
    void claim(Mode next,double mx,double my){
        mode=next;
        x=(int)mx;
        y=(int)my;
    }
    Mode at(int mx,int my){
        if(mx!=x || my!=y)reset();
        return mode;
    }
}
