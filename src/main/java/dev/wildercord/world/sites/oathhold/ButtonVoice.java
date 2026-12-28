package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.ButtonFolk.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.LentButton.*;

/** There are two independent conversations at each counter.
 * The offer returning a message exists only after the player has
 * heard the other person. A visit to the watch adds a third account. */
public record ButtonVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "press/"+actor.buttonMaker().id();}
    @Override public Component place(){
        var f=actor.buttonMaker();
        String street=f.west()?"Orchard Walk":f.tree()?"Ribbon Tree":"Sixth Button";
        return Component.literal(street+"   ·   "+f.job().title+"   ·   with "+f.partner().name());
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        if(done && !first)EighthTurn.accept(p,actor);
        actor.listenAtWindow(p,first,done);
    }
    @Override public Page page(int route,VisitorBook v){return words(actor.buttonMaker(),Book.EMPTY,0,route);}
    @Override public Page page(ServerPlayer p,int route,VisitorBook v){
        var f=actor.buttonMaker();
        if(f.dancer()>=0){
            int n=f.dancer();
            if(route==13){
                boolean known=EighthTurn.knows(EighthTurn.card(p),n);
                String name=EighthTurn.title(n);
                return new Page(Component.literal((known?"You remember "+name+". ":"I call it "+name+". ")+EighthTurn.invitation(n)),2,
                    ask("Show me.",14),ask("What do I do?",15),ask("Another time.",0));
            }
            if(route==15)return new Page(Component.literal("When we pass, step into the little shoes between the posts. Go round with me. Six of eight will do. Once you know the turn you can teach it to your friends at school."),2,
                ask("Let's dance.",14),ask("Back.",0));
            if(route==14){
                if(EighthTurn.invite(p,actor))return new Page(Component.literal(
                    "Close this page. Go to the bright slippers between the posts and wait for them to flash. Keep following me. Six passes in one turn."),2);
                return new Page(Component.literal("Come back to the ribbon tree when you're free to take a turn."),1,ask("Back.",0));
            }
        }
        return words(f,LentButton.talk(p,actor,route),WatchLights.record(p),route);
    }

    static String lead(Book b){
        if(!b.met(PRESS))return "Find Rill Tupp under the big apple. Take the west road from the palace steps. Look along the foot of the aqueduct as you near the gate.";
        if(!b.full())return "At the press, catch five apples in one round. Or pass messages both ways for three pairs under the aqueduct. You've helped "+b.lenders()+" pairs. Best catch "+b.best()+" of 7.";
        if(!b.met(COAT))return "At the south end of the palace canal, just above the fountain, a red coat hangs on the west bank. Ask Miri Thimble why it has an empty buttonhole.";
        if(!b.met(HAT))return "Ask Moss Tupp who got the better bargain. Find the great blue hat on the east bank, across from the red coat at the south end of the palace canal.";
        if(b.gift()==0)return "Take a cup to Edda Pear. Go east past the hatters and the inn until you see the dancers. She's on the south side of the ribbon tree with a fiddle.";
        return "Your "+(b.gift()==COAT_GIFT?"red coat":"blue hat")+" has the new button. Miri at the coat and Moss at the hat can swap the fit. You've passed word both ways for "+b.pairs()+" of 28 pairs.";
    }

    static Page words(ButtonFolk f,Book b,int watch,int route){
        int i=f.id();
        boolean host=i==HOST && b.ready() && b.gift()==0;
        boolean coat=i==COAT && b.gift()==HAT_GIFT,hat=i==HAT && b.gift()==COAT_GIFT;
        var story=PressStories.get(i);
        var next=f.partner();
        boolean news=b.met(next.id());
        if(route==1 && b.replied(i))
            return new Page(Component.literal(story.reply()),2,ask("What did you say first?",8),
                ask("The sixth button.",2),ask("Another question.",0));
        if(route==8)return new Page(Component.literal(story.opening()),1,ask("And then?",0));
        if(route==9)return new Page(Component.literal(next.name()+" works beside me. Hear what we both have to say, then come back with the news. Each pair pays 12 XP and an apple for carrying both messages."),1,
            ask("About the press.",3),ask("Back.",0));
        if(route==2)return new Page(Component.literal(lead(b)),1,
            ask("Tell me the story.",7),b.gift()==0?ask("How do I catch them?",3):ask("Using the button.",4),ask("Back.",0));
        if(route==3)return new Page(Component.literal("Stand under the big apple by the west gate. Touch the green copper plate in the road with an empty hand. Move into the shadows of five falling apples. The last one lands in the middle."),1,
            ask("Any other way?",9),ask("Where next?",2),ask("Back.",0));
        if(route==4 && b.gift()!=0)return new Page(Component.literal(use(b.gift())),1,
            ask("Who will take one?",11),ask("Back.",0));
        if(route==11 && b.gift()!=0)return new Page(Component.literal("Feed a hungry pupil with eight bond. First catch today adds two bond. A hurt player can crouch to accept. Keep both hands as they are until it lands. Wait 30 seconds between throws."),1,
            ask("Back.",0));
        if((route==5 || route==6) && b.gift()==route-4)
            return new Page(Component.literal(b.gift()==COAT_GIFT?
                "Five buttons on her coat. One on yours. Alis says it's only a loan. She'll be collecting in apples.":
                "Moss gave you the same terms she got. One hat, one button. Don't let him find out how far it can fly."),3,
                ask("How does it work?",4),ask("What did Alis say?",7),ask("Back.",0));
        if(route==7){
            String line=WatchLights.met(watch,11)?"Alis told you herself, didn't she? She bought the hat. Moss wants to lend the button out again and she's insisted he make a copy.":
                WatchLights.met(watch,5)?"Ina put that sixth button there for luck. See Alis upstairs in the west barracks when she wakes. She can tell you what it cost.":
                "At the west barracks, two keepers stand watch for the Pearl Button. Ina sewed a coat for a little girl. Alis bought a hat with the spare button. Ask either of them about it.";
            return new Page(Component.literal(line),2,ask("How did they meet?",12),ask("Where next?",2),ask("Back.",0));
        }
        if(route==12)return new Page(Component.literal("Rill fished her out of a crate. His brother Moss came down from the roof without his hat. People called it charity until the girl grew up and made them count the buttons."),2,
            ask("Where next?",2),ask("Back.",0));
        if(route==10){
            if(host)return new Page(Component.literal("One copy of that button. Miri offers a coat that heals three hearts at nine blocks. Moss offers a hat that heals two at eighteen. They'll let you trade later."),2,
                ask("Miri's red coat.",5),ask("Moss's blue hat.",6),ask("Let me think.",0));
            if(coat || hat)return new Page(Component.literal(coat?
                "Bring it closer and I'll fix it on a red coat. Three hearts at nine blocks. Moss can trade it back.":
                "Let's put the button on a blue hat. Two hearts at eighteen blocks. Miri can trade it back."),2,
                ask("Change the fit.",coat?5:6),ask("Keep it.",0));
        }
        var greeting=new Page(Component.literal(b.replied(i)?story.reply():story.opening()),1,
            news?ask(b.replied(i)?"Remember the start?":next.name()+" sent me.",b.replied(i)?8:1):
                ask("Who's "+next.name()+"?",9),
            ask("The sixth button.",2),
            host?ask("A cup from Rill.",10):coat||hat?ask("Trade the fit.",10):
                b.gift()!=0?ask("Using the button.",4):f.west()?ask("Catching apples.",3):ask("About the coat.",7));
        if(f.dancer()<0)return greeting;
        var menu=new java.util.ArrayList<>(greeting.menu());
        menu.add(ask("Shall we dance?",13));
        return new Page(greeting.words(),menu,1);
    }
}
