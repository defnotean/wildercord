package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.Direction;
import static net.minecraft.world.level.block.Blocks.*;

/** Office order is permanent. These are the four postal rounds in the
 * delivery book. A witness has a real shop, and a mailbox on the top floor. */
public final class LostMail {
    private LostMail(){}
    public record Loft(int x,int z,int top,int turn,String sign,String writer,String bird,String page){
        public int boxX(){return x+4*turn;}
        public int boxY(){return top+3;}
        public int boxZ(){return z+turn;}
        public int depth(){return address().house().d();}
        WardStreets.Address address(){
            int u=Math.floorDiv(x,48)*48,v=Math.floorDiv(z,48)*48;
            for(var a:WardStreets.addresses(WardPlan.at(u+4,v+4)))if(a.x()==x && a.z()==z)return a;
            throw new IllegalStateException("Lost post office "+sign);
        }
    }
    record Case(String ward,String title,String question,int recipient,String reply){}
    static final List<Case> PUZZLES=List.of(
        new Case("Ironworks","The Second Key","Who cut the lamp key that Kit carried?",2,
            "Clem gives you a rubbing. There is a little leftward bend in the teeth. Two copies open the same door. Ask Kit where he put the first."),
        new Case("Scholars","The Man in the Shoe","Who saw a man climbing out of the lamp room?",0,
            "Orra takes the last pair of lenses out of the window. Lined up like this you can see he was hanging from the shoe by its lace. Kit pulled a grown man up a wall."),
        new Case("Drapers","The Coat","Who found the whole name in the grey coat?",3,
            "Lou brings a strip of green silk. The name belongs to Len, her husband and the lamp clerk. He thought a list of the dead had gone out while they were still pulling people from the water."),
        new Case("Pilots","Room for One More","Who signed the first list without a pen?",1,
            "Jo puts a thumb on the page. The nail fits exactly. The names on the wet sheet belong to the living. Len took the other page away before anyone could post it."));

    public static final List<Loft> OFFICES=List.of(
        new Loft(-324,-469,20,-1,"North Lights","Bess","Trivet",
            "The lamp key has two cuts like stairs. I made the first one. When the tide turned, Kit came looking for a second. The only brass left in the shop was my wedding ring."),
        new Loft(-372,-298,20,-1,"Twin Flues","Hazel","Gravy",
            "I melted a brass ring in the little pot. Funny what survives a fire. The date of a wedding came out backwards on the bottom. I sent the blank away in a bucket."),
        new Loft(-348,-372,20,-1,"Long Hook","Clem","Hinge",
            "I make keys while the crane is idle. One is stamped with a wedding date. I cut two steps into it and bent the tip a little left. You'll know it by the speck of tin in the bow."),
        new Loft(-324,-325,10,-1,"Yellow Wheel","Art the fitter","Dapple",
            "What would a little boy want with a lamp key? I asked him that. He asked what I would do if I knew the man inside the lamp room was too afraid of water to swim."),
        new Loft(372,-373,20,-1,"Winter Pear","Orra","Pepper",
            "From the pear house I saw Kit drop his shoes over the sill of the lamp room. One of them went straight down. Out of the other came a man the size of a thumb, crawling up a rope."),
        new Loft(324,-326,15,1,"Moon Bowl","Mae","Pudding",
            "A whole fleet of stars ran east under the glass. I knocked my best lens onto the boards before I understood what I was looking at. Lanterns on the six boats, upside down."),
        new Loft(276,-395,15,1,"Seven Stars","Arjan","Isle",
            "I put a pin in the sky for each person I could see. One for the night baker in the flour loft. One for the girl in the tower. Nobody at the door of the lamp room."),
        new Loft(372,-300,20,1,"The Long Eye","Nils","Velvet",
            "It's a costly tube. I have used it to study two moons, a nest of mice and the back of my own head. That night I had the cap on. A shameful thing to put in a sworn account."),
        new Loft(-396,277,20,1,"Odd Twins","Sabine","Plum",
            "The grey coat had two breast pockets. A dry blue thread was caught in the left seam. I would have pulled it out if a little scrap of paper hadn't come with it."),
        new Loft(-300,298,15,1,"Little Bronze","Rye","Custard",
            "A stranger asked to use my bell as a press. He had wet paper to dry. I told him that bells are hollow. I had to turn this one over before he believed me."),
        new Loft(-492,299,10,-1,"Scarlet Line","Tall Ana","Toast",
            "We washed that coat three times. The river was in it up to the shoulders. Under the arms a long dark stripe of ink looked like a signature. I could make out the last two letters."),
        new Loft(-468,277,15,1,"Rose Steps","Lou","Ladies' Maid",
            "I unpicked the collar. Under the silk I found a name stitched in green. My husband sleeps in the next room. I have been sitting on the stairs since breakfast."),
        new Loft(420,325,20,1,"Round Window","Sennett","Syrup",
            "I counted just six boats. Each left the pier with a crew of two. Coming home the boats were so low I could see little wet hands trailing in the water."),
        new Loft(324,252,20,-1,"Two Sails","Blue Jo","Gale",
            "I signed the rescue list with the edge of my thumb. The glazier at my elbow saw me. Look closely at my mark. The nail split on a cleat in the dark."),
        new Loft(300,348,20,-1,"The High Chair","Per","Gull",
            "The hand that signed the new register shook terribly. I could see the pen dancing from up here. The boatman stood beside him with both hands bandaged."),
        new Loft(372,324,20,1,"Salt Cabin","Sia","Minnow",
            "We sat the boatman on a chest and took turns feeding him. He complained that someone had taught his little girl to like crusts. I thought that a very lucky thing to have to complain of."));

    static void place(OathholdCanvas c,WardStreets.Address a){
        for(int i=0;i<OFFICES.size();i++){
            Loft h=OFFICES.get(i);
            if(a.x()!=h.x || a.z()!=h.z)continue;
            int x=h.boxX(),y=h.boxY(),z=h.boxZ(),s=h.turn;
            c.set(x,y-1,z,GILDED_BLACKSTONE.defaultBlockState());
            c.clear(x-1,y,z,x+1,y,z);
            c.set(x,y,z,OathholdCanvas.slab(DARK_OAK_SLAB,false));
            c.lecternBook(x-s,y-1,z,s>0?Direction.NORTH:Direction.SOUTH,h.sign,h.writer,
                List.of(h.page,"Roof post     ·     "+h.bird+"\n\nTap the little brown box with an empty hand to take a copy. Follow /adventurer post to the other three lofts in this ward.",
                PUZZLES.get(i/4).question+"\n\nWhen you have all four accounts, crouch and tap the box at the right address to send your reply."));
            c.set(x+s,y-1,z,STRIPPED_DARK_OAK_LOG.defaultBlockState());
            c.set(x-2*s,y-1,z,SPRUCE_PLANKS.defaultBlockState());
            c.set(x-2*s,y,z,LANTERN.defaultBlockState());
            // A clear pigeon hole above the eaves, two blocks high.
            for(int j=5;j<=8;j++)c.clear(h.x+j*s,y+1,z,h.x+j*s,y+2,z);
            // A folded white letter and a red seal, on the side opposite
            // the ordinary shop sign. Visible before you enter the shop.
            int front=h.z+s*(a.house().d()+2);
            int u=h.x-s*4;
            for(int k=-2;k<=2;k++){
                c.set(u+k,10,front,DARK_OAK_LOG.defaultBlockState());
                for(int v=0;v<3;v++)c.set(u+k,9-v,front,(v==2-Math.abs(k)?TERRACOTTA:CALCITE).defaultBlockState());
            }
            c.set(u,7,front,CONCRETE.red().defaultBlockState());
            c.set(u,8,front,WOOL.red().defaultBlockState());
            c.set(u,10,front-s,STRIPPED_DARK_OAK_LOG.defaultBlockState());
            c.set(u,10,front-s*2,STRIPPED_DARK_OAK_LOG.defaultBlockState());
            return;
        }
    }
}
