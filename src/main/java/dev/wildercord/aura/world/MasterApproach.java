package dev.wildercord.aura.world;

/** An introduction is a walk across a yard, before either person has
 * consented to a trial. Distances are in blocks, delays in server ticks. */
public record MasterApproach(double space, double side, double pace, int waitTicks, int pause,
                          float stride, float lift, float tread, float roll) {
    /** Only the ceremonial presentation uses this clock. A direct
     * challenge or gauntlet already has steel in hand. */
    public static int drawTicks(String school){
        return switch(school){
            case "thunder","crimson" -> 18;
            case "ember","gale","venom","echo" -> 21;
            case "dawn","stone","hourglass","iron" -> 27;
            default -> 24;
        };
    }

    public static MasterApproach of(String school) {
        return switch (school) {
            // Leave the heavy shoulder back, the free hand nearest the student.
            case "ember" -> new MasterApproach(2.68, 1.19, .54, 5, 4, 19.5f, 2.31f, 2.08f, 9);
            case "gale" -> new MasterApproach(3.12, -1.64, .57, 3, 0, 20.8f, 1.47f, .92f, 4);
            case "stone" -> new MasterApproach(2.93, 0, .36, 12, 0, 16.4f, 1.85f, 2.68f, 14);
            case "rime" -> new MasterApproach(3.24, .97, .413, 9, 0, 16.9f, 1.35f, 1.25f, 6);
            case "thunder" -> new MasterApproach(2.55, -.96, .58, 3, 9, 18.9f, 2.53f, 2.06f, 16);
            case "verdant" -> new MasterApproach(2.66, .58, .427, 8, 0, 16.7f, 2.07f, 1.41f, 8);
            case "hollow" -> new MasterApproach(3.19, -1.73, .396, 13, 0, 19.3f, 1.02f, 1.17f, 3);
            case "starlit" -> new MasterApproach(3.16, 1.24, .412, 7, 6, 17.7f, 1.58f, 1.29f, 5);
            case "hourglass" -> new MasterApproach(2.88, -.94, .379, 6, 12, 15.7f, 1.97f, 1.65f, 11);
            case "crimson" -> new MasterApproach(2.94, 1.65, .536, 7, 0, 18.5f, 1.71f, 1.09f, 7);
            case "tide" -> new MasterApproach(2.96, -1.25, .474, 5, 0, 18.2f, 2.04f, 2.33f, 9);
            case "iron" -> new MasterApproach(3.23, 0, .387, 8, 0, 16.2f, 2.17f, 2.49f, 13);
            case "dune" -> new MasterApproach(2.89, 1.32, .452, 4, 5, 17.9f, 2.62f, 1.69f, 10);
            case "echo" -> new MasterApproach(2.7, -1.37, .502, 4, 7, 15.8f, 2.48f, 1.28f, 12);
            case "dawn" -> new MasterApproach(2.97, -.54, .369, 11, 0, 15.6f, 1.65f, 1.92f, 7);
            case "venom" -> new MasterApproach(3.16, 1.61, .453, 9, 10, 18.1f, 1.37f, 1.16f, 4);
            default -> throw new IllegalArgumentException(school);
        };
    }
}
