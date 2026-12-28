package dev.wildercord.world.sites.oathhold;

import dev.wildercord.cooking.Fold;
import dev.wildercord.cooking.Pleats;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.*;
import static dev.wildercord.world.sites.oathhold.TouchKitchen.*;

/** A fold you can read. The ordinary conversations stay available
 * during a lesson. A serving uses the same food the player can eat. */
final class Fingers {
    private Fingers(){}
    private static Fold teaches(int id){
        for(var f:Fold.ALL)if(f.teacher==id)return f;
        return null;
    }
    private static Fold wants(int id){
        for(var f:Fold.ALL)if(f.guest==id)return f;
        return null;
    }
    private static String name(int id){return Teahouse.get(id).name().split(" ")[0];}
    private static String lesson(Fold f){
        return switch(f){
            case SAIL->"When Dad came ashore I used to ask which way the wind blew. Pinch a sail for him. Left, middle, right, middle. June has the cod.";
            case CROWN->"Poe's always up here watching me mend the lights. Make him the little red one. Middle, left, right, left, middle. I'll pay for the beetroot.";
            case PAWS->"Greta's lost a boot to that cat. Make her another cat. Left ear, right ear, left paw, right paw, nose in the middle. The berries are on me.";
        };
    }
    private static String memory(Fold f,boolean later){
        return switch(f){
            case SAIL->later?"I put the bit of red wool on my good coat. Tilda can pick me out in a crowd now.":
                "East by north. You can tell by the way the sail pulls. And here I thought she'd forgotten how to ask.";
            case CROWN->later?"I asked Fen if there's such a thing as a lamp you can eat. He said we'd better start with the other kind.":
                "It's the lamp! Even the bit I mended with the red paper off a box of matches. Did Fen tell you?";
            case PAWS->later?"I've had to make another bed. There's a second white cat.":
                "Two little ears. Two little paws. You even got the stripe on her tail. Can we leave it like this just a little longer?";
        };
    }
    private static String option(FoldBook b,int id){
        if(id<=2){
            if(b.served()==7 && b.mark()==0 && id==1)return "Will you teach me a signature?";
            return b.presses()>0?"Where was I?":b.known()==0?"Can you teach me to cook?":"May I use the board?";
        }
        var t=teaches(id);
        if(t!=null)return b.sent(t)?"They tried your recipe.":b.knows(t)?"Show me the fold again.":"Teach me a fold?";
        var g=wants(id);
        if(g!=null && b.made(g))return b.sent(g)?"How was it?":"I made you something.";
        return null;
    }
    static Page talk(ServerPlayer p,OathholdCitizen actor,int n,VisitorBook v){
        var f=actor.atSteamer();
        var old=order(p);
        var base=LunchVoices.scene(f,n,v);
        if(n>0 && n<=3)return base;
        var option=option(old,f.id());
        if(option==null)return base;
        if(n==0){
            var menu=new ArrayList<>(base.menu());
            menu.add(ask(option,4));
            return new Page(base.words(),menu,base.remember());
        }
        int mark=v.find(LunchVoices.key(f.id()))|1;
        if(!inKitchen(p,actor,f))return next("Find me at Eight Ladles. I'll show you there.",mark);
        if(f.id()<=2)return cook(p,f.id(),old,n,mark);
        var t=teaches(f.id());
        if(t!=null){
            if(old.sent(t))return next(switch(t){
                case SAIL->"He got the wind right? Then he knows where we're going next Sunday.";
                case CROWN->"He noticed the patch. A good eye matters more than steady hands. I think he's ready.";
                case PAWS->"Was she pleased? Good. I've got something to tell her about the other boot.";
            },mark);
            var b=old.learn(t);
            save(p,old,b);
            if(n==5 && b.presses()==0){
                save(p,b,b.lay(t));
                return next("Use the three little boards in front of June with an empty hand. Follow the gold. Then the high basket on the right.   /adventurer folds",mark);
            }
            if(b.presses()>0)return next(lesson(t)+" Finish this batch first.",mark);
            String note=old.made(t)?t.title+" for "+name(t.guest)+". Bring one wheat and one "+t.material+" this time.":lesson(t);
            return new Page(Component.literal(note),mark,ask("Set up the "+t.title+".",5),ask("Later.",0));
        }
        var g=wants(f.id());
        if(old.sent(g))return next(memory(g,true),mark);
        var serving=plain(p,Pleats.ALL.get(g));
        if(serving.isEmpty())return next("Save me a "+g.title+" next time. I can wait. June keeps the wrappers under the board.",mark);
        if(n!=6)return new Page(Component.literal(switch(g){
            case SAIL->"My daughter's hands used to come up just over the edge of this counter. What have you got there?";
            case CROWN->"Can it wait? I'm supposed to be watching the stock. Oh, just the one then.";
            case PAWS->"Tell me it hasn't got four legs. I'm running out of boots.";
        }),mark,ask("Give one "+g.title+".",6),ask("Keep it for now.",0));
        serving.shrink(1);
        var after=old.give(g);
        save(p,old,after);
        return next(memory(g,false)+(after.served()==7?" June wants a word.":""),mark);
    }
    private static Page cook(ServerPlayer p,int id,FoldBook b,int n,int mark){
        if(b.served()==7 && b.mark()==0 && id==1){
            if(n==10 || n==11){
                save(p,b,b.sign(n-9));
                return next((n==10?"Twin seams. A little road he can follow with his finger. ":
                    "Three dimples. He'll know it's you before I get the lid off. ")+
                    "Three to a batch from now on. One for the road.",mark);
            }
            return new Page(Component.literal("Dad can tell who made a dumpling by touch. He asked me whose hands these were. It's time you signed your work."),mark,
                ask("Fold two seams together.",10),ask("Press three little dimples.",11),ask("Let me think.",0));
        }
        if(b.presses()>0)return next(instructions(b,p.level().getGameTime()),mark);
        if(b.known()==0)return next("Dad liked to know what he was eating. Three regulars folded clues into the dough for him. Ask Tilda on the bench, Fen across the lane or Hal by the ice.",mark);
        if(n>=7 && n<=9){
            var f=Fold.ALL.get(n-7);
            if(b.knows(f)){
                var after=b.lay(f);
                save(p,b,after);
                return next(instructions(after,p.level().getGameTime())+". Use the gold mark on the counter. Finish on the right and collect on the left.",mark);
            }
        }
        var menu=new ArrayList<dev.wildercord.folk.FolkTalk.Choice>();
        for(var f:Fold.ALL)if(b.knows(f))menu.add(ask(f.title+"   ·   "+(b.made(f)?f.material:"for "+name(f.guest)),7+f.ordinal()));
        menu.add(ask("Maybe later.",0));
        return new Page(Component.literal("First batch of each is on us. After that keep one wheat and the filling in your pack. The first press uses both."+
            (b.mark()>0?" I saved you room for three.":"")),menu,mark);
    }
}
