"""Rebuild the live practice faces from the exact pigment ramps of their still rigs."""
from pathlib import Path
from sect_court_stitch import figure, HOUSES

TARGET = (Path(__file__).resolve().parents[1] / "src/client/java/dev/wildercord/client/oathhold/PracticeInk.java")


def ink(bank, slot, index):
    return "0x%02x%02x%02x" % tuple(bank[slot][index][:3])


def source():
    out = ["""package dev.wildercord.client.oathhold;

// Regenerate with tools/sect_practice_inks.py after changing the class atlas.
// Match the seat on the roll, regardless of the camera or the speaker's name.
record PracticeInk(int brow,int eye,int skin,int blush,int lip) {
    private static final PracticeInk[][] INKS={"""]
    for house in HOUSES:
        out.append("        { // " + house)
        for seat in range(12, 16):
            bank = figure(seat, house).rig.skin.color
            parts = [ink(bank, k, i) for k, i in (("locks", 0), ("ember_eye", 2), ("skin", 2),
                                                 ("skin", 1), ("lip", 1))]
            out.append("            new PracticeInk(" + ",".join(parts) + "),")
        out.append("        },")
    out.append("""    };
    static PracticeInk on(int school,int seat){
        return INKS[Math.clamp(school,0,INKS.length-1)][seat-12];
    }
}
""")
    return "\n".join(out)


if __name__ == "__main__":
    TARGET.write_text(source(), encoding="utf-8", newline="\n")
