package dev.wildercord.world.sites.oathhold;

import java.util.List;

/** Fixed berths in the tidal basin. Local +x is forward, z is
 * starboard. Positive turn has the bow toward the sea gates. */
enum ShipRegister {
    SUN_CROWN("Sun Crown",626,58,-1,43,13,8,16,13,
        "The admiral came aboard at the second bell. I had given his gig to the fruit sellers and the King's cutter to a woman with a kitchen knife.",
        "He rolled up his sleeves, kicked his boots into the sea and helped her cut a second hole in the roof.",
        "No colours flown. Red on the roof of the market and blue on the front of the abbey. If either goes under, carry everyone east."),
    SCARLET_KITE("Scarlet Kite",626,-58,-1,40,12,8,16,13,
        "On the islands we hang lights on the safe side of the water. Here they were on the wrong side of the sea gate. We dropped our own boat and went in.",
        "My father was paid in wet flour. Mother made the first buns in the city that morning, and the second dozen for the men at the capstan.",
        "Seven red lanterns counted. One lamp with yellow glass borrowed from the inn. We climbed the signal house to see how far off it would show."),
    PEARL_HART("Pearl Hart",760,-58,1,39,10,7,14,12,
        "All night the deer on the prow had her nose to the current. The messenger came through the north gate with a chart inside his shirt.",
        "He had drawn the waterline on it in red. Over the spire of the weighing house, through the painted sign of the inn, up to the bolt of the river door.",
        "Carry this warning to the locks. Your gauge is lying. Drop your own lead. When the mark on the rope disappears, let the ships through."),
    GREEN_BELL("Green Bell",760,58,1,33,14,8,14,12,
        "A bell is better than a flag in fog. My brother took ours down to make room for barley. When the tide came we were obliged to beat a pan.",
        "The girl on the steps heard us. She beat a spoon on a door until we came alongside. My brother still has the pan, and sleeps under the bell.",
        "Twenty bags of barley to be divided at the guild. The baker put the first loaf in the hand of a child who had pulled his little boy out of a barrel."),
    TWILIGHT_SCHOOL("Twilight School",844,-150,-1,38,12,8,16,13,
        "Our pupils took turns at the glass. All could see two lamps on the water. I put one hand across the lower half of the lens and lost a sun.",
        "The sky over the city had been clouded since supper. The only star any of us saw was the one cut into the east keeper's lamp.",
        "At the turn of the glass the mark stood at six fathoms. Verify against the line in the bell tower at the southeast bend."),
    FIRE_SALT("Fire Salt",844,150,1,37,9,5,8,8,
        "Every time we passed the gate he was there. A boy with no shoes and a coil of line. He waved us on each time and stayed behind.",
        "We found him swimming with an old brass key in his teeth. I pulled him in. His sister was up at the abbey and he was in a hurry.",
        "Three loads ashore. Cut twelve shields loose and send them back with soup. Anyone caught trying to sell the soup gets to swim.");

    final String name;
    final int x,z,turn,length,beam,deck,stern,bow;
    final List<String> log;
    final String order;

    ShipRegister(String name,int x,int z,int turn,int length,int beam,int deck,int stern,int bow,
                 String first,String second,String order){
        this.name=name;
        this.x=x;
        this.z=z;
        this.turn=turn;
        this.length=length;
        this.beam=beam;
        this.deck=deck;
        this.stern=stern;
        this.bow=bow;
        log=List.of(first,second);
        this.order=order;
    }

    boolean outer(){return Math.abs(z)>120;}
    int x(int u){return x+turn*u;}
    int z(int w){return z+turn*w;}
    int berth(){return (outer()?1:-1)*Integer.signum(z)*turn;}
    int bridge(){return outer()?60:52;}
    int mast(){return this==GREEN_BELL?-5:-2;}
}
