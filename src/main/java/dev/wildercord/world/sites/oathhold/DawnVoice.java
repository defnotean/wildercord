package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** The first answer changes how a returning visitor is greeted.
 * A child or clerk may help even if you found their desk out of order. */
public record DawnVoice(OathholdCitizen resident) implements FolkTalk.Speaker {
    private DawnWitness who(){return resident.witness;}
    private static Choice ask(String s,int k){return new Choice(Component.literal(s),k);}
    private static final Choice MORE=ask("I have another question.",0);
    @Override public String key(){return "dawn/"+who().name();}
    @Override public Component place(){return Component.literal(who().house);}
    @Override public void listen(ServerPlayer visitor,boolean first,boolean done){resident.listenAtWindow(visitor,first,done);}
    @Override public Page page(int n,VisitorBook history){return speak(n,history,0);}
    @Override public Page page(ServerPlayer visitor,int n,VisitorBook history){
        if(!resident.willing(visitor) || OathholdLaw.isWanted(visitor) || OathholdJustice.isPersecuted(visitor))
            return new Page(Component.literal("Later. Someone's coming."),0);
        Page page=talk(visitor,n,history);
        if(n!=0)return page;
        String thanks=FeastLantern.home(visitor,who());
        if(thanks==null)return page;
        return new Page(Component.literal(thanks),page.menu(),page.remember());
    }
    private Page talk(ServerPlayer visitor,int n,VisitorBook history){
        if(who().done==-4){
            if(n>=3)return FirstRain.answer(who(),visitor,n);
            return speak(n,history,FirstRain.pages(visitor));
        }
        if(who().done==-3){
            if(n>=3)return BlueThread.answer(who(),visitor,n);
            return speak(n,history,BlueThread.pages(visitor));
        }
        if(who()==DawnWitness.PERRIN && n==1 && (BlueThread.pages(visitor)&SevenStreets.MARRIED)!=0)
            return new Page(Component.literal("A second dance. There's a step in the first one where Vera moves the pin. I want to give her one where I move it back."),
                history.find(key())|1,MORE);
        if(who().done==-2){
            if(n>=3)return Sounding.answer(who(),visitor,n);
            return speak(n,history,Sounding.pages(visitor));
        }
        if(who().done==-1){
            if(n>=3)return PennyPost.answer(who(),visitor,n);
            return speak(n,history,PennyPost.pages(visitor));
        }
        if(who().done==0){
            if(n>=3)return FirstLaugh.answer(who(),visitor,n);
            return speak(n,history,FirstLaugh.pages(visitor));
        }
        if(who()==DawnWitness.NESSA && n>=12 && n<=14){
            int score=FifthBell.score(visitor);
            if(FifthBell.open(score))return new Page(Component.literal(FifthBell.after(score)),0,MORE);
            if(FifthBell.voices(score)<4){
                FindTheBell.read(visitor);
                return new Page(Component.literal("The watch has a little play about the night of the flood. Four people come down, one stays up. I'm the one. Will you help the bell makers under the palace steps finish it?"),0,MORE);
            }
            if(n==12)return new Page(Component.literal(
                "Kit can hear all four voices from the river now. I have a fifth one ready. It's the sound I wanted to hear after everyone was safe. A door opening."),0,
                ask("Cut a key you can keep.",13),ask("Fit a latch you can reach from inside.",14),MORE);
            if(!SeventhPane.valid(visitor))return new Page(Component.literal("Come back when it's quiet."),0,MORE);
            String answer=FifthBell.finish(visitor,n==13?FifthBell.KEY:FifthBell.LATCH);
            return new Page(Component.literal(answer),0,MORE);
        }
        if(who()==DawnWitness.LOU && n==4)return SixWages.consent(visitor);
        if(who()==DawnWitness.NESSA && n>=4 && n<=9)return SixWages.hearing(visitor,n);
        if(who()==DawnWitness.NESSA && (Daybreak.pages(visitor)&Daybreak.PAID)!=0){
            if(n==10)return new Page(Component.literal(
                "Ring it once for Rusk and again to see who he can find. Hold out a compass for the way home. He likes cod for breakfast. If you've lost your bell I could shape a new one here."),
                0,ask("Use one plain copper ingot.",11),MORE);
            if(n==11)return new Page(Component.literal(dev.wildercord.pet.RuskBell.replace(visitor)),0,MORE);
        }
        return speak(n,history,Daybreak.pages(visitor));
    }
    private Page speak(int n,VisitorBook history,int bits){
        var w=who();
        int last=history.find(key());
        if(n==1 || n==2)return new Page(Component.literal(n==1?w.tale1:w.tale2),last|n,MORE);
        if(n==3)return new Page(Component.literal((bits&w.done)==0?w.help:Daybreak.next(bits)),0,MORE);
        String first=(bits&w.done)!=0?w.later:w.greeting;
        String greeting=last==0?first:switch(w){
            case TAM->(last&2)!=0?"A goose, I told him. He wrote straight back. He'd known all along.":"The bees have been getting into the wind pump again.";
            case MIN->(last&2)!=0?"He could sit for hours. I take after my mother.":"Thank you for leaving that little harbour. I put in a jetty.";
            case OSA->(last&1)!=0?"Button's got a new trick. Stand back a bit from the glass.":"Guess who came up to be fed. She's got me wearing a ring on each hand.";
            case BRAM->(last&2)!=0?"She sent me a pair of mittens. Room in here for both of us.":"The little red fellow has a challenger. Very long claws. Come and put a penny on it.";
            case REI->(last&2)!=0?"Clear enough to see the old fellow today. Here, take a look.":"I saved you a stone from the first cherries. Somewhere nice and wet.";
            case VERA->(last&1)!=0?"How's the finger? No trouble with the colour, I hope.":"He's been in for a matching waistcoat. Should keep us busy well into spring.";
            case BALA->(last&1)!=0?"We hung a new little bell on her this morning.":"Here. This is a very good year for sand.";
            case JUNE->(last&1)!=0?"Lovely, the swans. Mind your ankles.":"My husband wants to know who told you about the beetle.";
            case IVO->(last&1)!=0?"You could have breakfast with me. Bring a lid for your tea.":"There are still seven names on the watering can.";
            case SOREL->(last&2)!=0?"There was room under my name for one more. You'd have to lean in a fair way.":"I did another sum for you on my way home.";
            case TAL->(last&1)!=0?"He brought me a second one. This time it's got a tail you can move.":"Try saying the names as you go up the stairs.";
            case ASTER->(last&1)!=0?"I got her a little plate of pears. She ate through one.":"I managed to get her into a very big pot.";
            case PERRIN->(last&1)!=0?"She's going to wear a name tag. I do love that woman.":"Have a go with your eyes closed. You can feel it, can't you?";
            case HEDDA->(last&1)!=0?"I think you could see his bedroom from number five.":"I'm starting to think I ought to take my own advice.";
            case ERI->(last&1)!=0?"They let me have my name on the bill this year.":"A little more blue next time, I think.";
            case OMMI->(last&1)!=0?"Guess who's asked for a third cherry.":"No sign of her. I left the light on just in case.";
            case ARI->(last&1)!=0?"Rent just went up. Look, she's brought a friend.":"Turned out it was an invitation to go boating.";
            case TOB->(last&1)!=0?"Me and Nim, we've been swapping jokes. Have you got any?":"Been taking a few steps before breakfast. I managed six.";
            case REN->(last&1)!=0?"Tied your shoes in a stirrup knot yet?":"I got the saw back. He'd left it outside the door in a new case.";
            case MIRI->(last&1)!=0?"You know the hand trick, don't you?":"I'm still perfecting wings. Did you bring yours?";
            case YUN->(last&1)!=0?"I know that voice. Tell me where you've been.":"I've got a new bell to show you. Listen.";
            case NIM->(last&2)!=0?"It's a good day for him today.":"You can let go of my sleeve now. Here comes the wind.";
            case KIT->(last&2)!=0?"You kept quiet about that key. Thanks. "+first:"My sister asked after you. "+first;
            case JO->(last&2)!=0?"Rusk knows that step. "+first:"You can check my thumb again if you like. "+first;
            case SEN->(last&2)!=0?"She finished drawing the peach tree. "+first:"I moved the beds together. "+first;
            case NESSA->(last&1)!=0?"Kit says you saw the signal. "+first:"I got the key. "+first;
            case PIP->"Did you get the hang of it? "+first;
            case LOU->(last&1)!=0?"I found the other button. "+first:"I told Len about you. "+first;
            case FER->"We saved you a chair. "+first;
            case CAL->(last&2)!=0?"I went to see Nessa in person. "+first:"I'm glad you came back. "+first;
        };
        if(w.done==-4)return FirstRain.greet(w,bits,last==0?w.greeting:greeting);
        if(w.done==-3)return BlueThread.greet(w,bits,last==0?w.greeting:greeting);
        if(w.done==-2)return Sounding.greet(w,bits,last==0?w.greeting:greeting);
        if(w.done==-1)return new Page(Component.literal(PennyPost.greeting(w,bits,last==0?w.greeting:greeting)),0,
            ask(w.ask1,1),ask(w.ask2,2),PennyPost.offer(w,bits));
        if(w.done==0)return new Page(Component.literal(FirstLaugh.greeting(w,bits,greeting)),0,
            ask(w.ask1,1),ask(w.ask2,2),FirstLaugh.offer(w,bits));
        boolean paid=(bits&Daybreak.PAID)!=0,aloud=(bits&Daybreak.OPEN)!=0;
        if(paid && w.done!=0)greeting=switch(w){
            case REN,MIRI,YUN,NIM,TOB,HEDDA,ERI,OMMI,ARI,SOREL,TAL,ASTER,PERRIN,VERA,BALA,JUNE,IVO,MIN,OSA,BRAM,REI,TAM->greeting;
            case KIT->"She paid for two places at the baths. We got in as far as the second step. We held hands the whole time.";
            case JO->"When we got Kit off the seventh boat, I asked what he had inside his coat. Two little eyes blinked at me. Rusk used to fit in a glove.";
            case SEN->"The little girl came running in here asking for a scrap. She wants to let the dog keep the blanket.";
            case CAL->"She handed me my letters just after the hearing. I sat down beside her and opened them one by one. Imagine having to read your own apologies out loud.";
            case PIP->aloud?"Can you spot the extra turn? That's for Len and Lou. Lou's tried it four times already.":"We've given each boat its own step. You can guess the one where you nearly fall in.";
            case FER->aloud?"Fifty handkerchiefs on washing day. All green. I hope he can see them from the tower.":"We saved you a chair. "+first;
            case LOU->aloud?"I heard my name from the end of the street. I've been finding green thread in the letter box ever since.":"Thank you for leaving us our own story. Len's been practising it on me over breakfast.";
            case NESSA->aloud?first:"Did you see Kit? He sat by the foot of the stairs the whole time, counting on his fingers along with me.";
        };
        Choice help=ask("Can I help?",3);
        if((bits&Daybreak.PROOF)!=0){
            if(w==DawnWitness.NESSA)help=ask(paid?"What happened after that?":(bits&Daybreak.CLAIM)==0?
                "I brought Cal's impression.":(bits&Daybreak.STAMP)==0?"Read the claim again.":"Six hours. They owe you.",4);
            if(w==DawnWitness.LOU && !paid)help=ask((bits&Daybreak.CONSENT)==0?
                "May we tell Len's story?":"Can I see his reply again?",4);
        }
        if(w==DawnWitness.NESSA)return new Page(Component.literal(greeting),0,
            ask(w.ask1,1),ask(w.ask2,2),help,ask("What about the tower door?",12));
        return new Page(Component.literal(greeting),0,ask(w.ask1,1),ask(w.ask2,2),help);
    }
}
