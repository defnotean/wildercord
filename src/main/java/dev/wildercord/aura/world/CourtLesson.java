package dev.wildercord.aura.world;

import java.util.List;
import static dev.wildercord.aura.world.RoadForm.Cut.*;

/** A pair of three-cut fencing lessons in each school's oral history.
 * A pupil uses their own sword, line and speed to perform the cuts. */
enum CourtLesson {
    EMBER    (ASCEND,HEW,SCYTHE,        BELL,ANSWER,ASCEND),
    GALE     (SWITCH,ASCEND,RUSH,       SCYTHE,BAIT,SWITCH),
    STONE    (HEAD,BELL,HEW,            BAIT,HEAD,RIPOSTE),
    RIME     (PIERCE,ANSWER,BAIT,       BELL,SWITCH,PIERCE),
    THUNDER  (SWITCH,HEW,RUSH,          BAIT,PIERCE,HEW),
    VERDANT  (SCYTHE,ASCEND,ANSWER,     PIERCE,BAIT,ASCEND),
    HOLLOW   (BAIT,SWITCH,ANSWER,       SCYTHE,RIPOSTE,PIERCE),
    STARLIT  (HEW,PIERCE,ASCEND,        BELL,BAIT,SWITCH),
    HOURGLASS(BAIT,ANSWER,PIERCE,       ASCEND,SWITCH,RIPOSTE),
    CRIMSON  (RUSH,HEAD,ASCEND,         HEW,ANSWER,SWITCH),
    TIDE     (BELL,SCYTHE,ASCEND,       ANSWER,HEW,BELL),
    IRON     (HEAD,RIPOSTE,HEW,         BELL,ANSWER,SCYTHE),
    DUNE     (SWITCH,BAIT,RUSH,         HEW,SCYTHE,PIERCE),
    ECHO     (BELL,BAIT,BELL,           SCYTHE,ANSWER,SCYTHE),
    DAWN     (RUSH,ASCEND,HEW,          HEAD,PIERCE,RIPOSTE),
    VENOM    (BAIT,SWITCH,PIERCE,       PIERCE,SCYTHE,ANSWER);

    private final List<RoadForm.Cut> first,second;

    CourtLesson(RoadForm.Cut a,RoadForm.Cut b,RoadForm.Cut c,
                RoadForm.Cut d,RoadForm.Cut e,RoadForm.Cut f){
        first=List.of(a,b,c);
        second=List.of(d,e,f);
    }

    List<RoadForm.Cut> form(int path){
        return switch(path){
            case 1 -> first;
            case 2 -> second;
            default -> throw new IllegalArgumentException("unlearned");
        };
    }

    static CourtLesson of(int school){
        return valueOf(SchoolCadence.of(MastersRules.schoolId(school)).name());
    }
}
