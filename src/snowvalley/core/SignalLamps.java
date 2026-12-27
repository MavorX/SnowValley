package snowvalley.core;

/** 西岸船库的三盏引灯。一次操作翻转选中灯及左右相邻灯，再按一次可以撤回。 */
public final class SignalLamps {
    private static final int[] SWITCHES = {3, 7, 6};
    private final int start;
    private int lights;
    private int moves;

    SignalLamps(int start) {
        this.start = start;
        lights = start;
    }

    public boolean lit(int lamp) { return lamp >= 0 && lamp < 3 && (lights & (1 << lamp)) != 0; }
    public boolean aligned() { return lights == 7; }
    public int moves() { return moves; }

    void flip(int lamp) {
        lights ^= SWITCHES[lamp];
        moves++;
    }

    void reset() {
        lights = start;
        moves = 0;
    }
}
