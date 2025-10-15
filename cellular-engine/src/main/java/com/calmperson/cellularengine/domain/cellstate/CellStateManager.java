package com.calmperson.cellularengine.domain.cellstate;


import com.badlogic.gdx.graphics.Color;


import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class CellStateManager {

    public final static int CELL_STATES_NUMBER = Byte.MAX_VALUE;

    private static final CellState[] states = new CellState[CELL_STATES_NUMBER];

    static {
        states[0] = new CellState((byte) 0, Color.BLUE, new ObjectArrayList<>());
        states[1] = new CellState((byte) 1, Color.WHITE, new ObjectArrayList<>());

        CellStateTransition transition0 = new CellStateTransition(
                neighbors -> {
                    int count = 0;
                    count += neighbors[0][0] == 1 ? 1 : 0;
                    count += neighbors[0][1] == 1 ? 1 : 0;
                    count += neighbors[0][2] == 1 ? 1 : 0;

                    count += neighbors[1][0] == 1 ? 1 : 0;
                    count += neighbors[1][2] == 1 ? 1 : 0;

                    count += neighbors[2][0] == 1 ? 1 : 0;
                    count += neighbors[2][1] == 1 ? 1 : 0;
                    count += neighbors[2][2] == 1 ? 1 : 0;

                    return count == 3 ? (byte) 1 : neighbors[1][1];
                }
        );
        states[0].getTransitions().add(transition0);

        CellStateTransition transition1 = new CellStateTransition(
                neighbors -> {
                    int count = 0;
                    count += neighbors[0][0] == 1 ? 1 : 0;
                    count += neighbors[0][1] == 1 ? 1 : 0;
                    count += neighbors[0][2] == 1 ? 1 : 0;

                    count += neighbors[1][0] == 1 ? 1 : 0;
                    count += neighbors[1][2] == 1 ? 1 : 0;

                    count += neighbors[2][0] == 1 ? 1 : 0;
                    count += neighbors[2][1] == 1 ? 1 : 0;
                    count += neighbors[2][2] == 1 ? 1 : 0;

                    return count < 2 || count > 3 ? 0 : neighbors[1][1];
                }
        );
        states[1].getTransitions().add(transition1);

        /*
        CellStateTransition transition01 = new CellStateTransition(new byte[] {0,1,0,0,0,1,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition02 = new CellStateTransition(new byte[] {0,0,1,0,0,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition03 = new CellStateTransition(new byte[] {0,1,1,1,0,0,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition04 = new CellStateTransition(new byte[] {0,1,1,0,1,0,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition05 = new CellStateTransition(new byte[] {0,1,1,0,0,1,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition06 = new CellStateTransition(new byte[] {0,1,1,0,0,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition07 = new CellStateTransition(new byte[] {0,1,1,0,0,0,0,1,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition08 = new CellStateTransition(new byte[] {0,1,1,0,0,0,0,0,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition09 = new CellStateTransition(new byte[] {0,1,0,1,0,1,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition10 = new CellStateTransition(new byte[] {0,1,0,1,0,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition11 = new CellStateTransition(new byte[] {0,1,0,0,1,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        CellStateTransition transition12 = new CellStateTransition(new byte[] {0,0,1,0,1,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)1);
        states[0].getTransitions().add(transition01);
        states[0].getTransitions().add(transition02);
        states[0].getTransitions().add(transition03);
        states[0].getTransitions().add(transition04);
        states[0].getTransitions().add(transition05);
        states[0].getTransitions().add(transition06);
        states[0].getTransitions().add(transition07);
        states[0].getTransitions().add(transition08);
        states[0].getTransitions().add(transition09);
        states[0].getTransitions().add(transition10);
        states[0].getTransitions().add(transition11);
        states[0].getTransitions().add(transition12);

        CellStateTransition transition13 = new CellStateTransition(new byte[] {1,0,0,0,0,0,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition14 = new CellStateTransition(new byte[] {1,1,1,0,1,0,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition15 = new CellStateTransition(new byte[] {1,1,1,0,0,1,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition16 = new CellStateTransition(new byte[] {1,1,1,0,0,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition17 = new CellStateTransition(new byte[] {1,1,1,0,0,0,0,1,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition18 = new CellStateTransition(new byte[] {1,1,1,0,0,0,0,0,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition19 = new CellStateTransition(new byte[] {1,1,0,1,0,1,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition20 = new CellStateTransition(new byte[] {1,1,0,1,0,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition21 = new CellStateTransition(new byte[] {1,1,0,0,1,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition22 = new CellStateTransition(new byte[] {1,0,1,0,1,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition23 = new CellStateTransition(new byte[] {1,1,1,1,1,0,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition24 = new CellStateTransition(new byte[] {1,1,1,1,0,1,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition25 = new CellStateTransition(new byte[] {1,1,1,1,0,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition26 = new CellStateTransition(new byte[] {1,1,1,0,1,1,0,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition27 = new CellStateTransition(new byte[] {1,1,1,0,1,0,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition28 = new CellStateTransition(new byte[] {1,1,1,0,1,0,0,1,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition29 = new CellStateTransition(new byte[] {1,1,1,0,1,0,0,0,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition30 = new CellStateTransition(new byte[] {1,1,1,0,0,1,1,0,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition31 = new CellStateTransition(new byte[] {1,1,1,0,0,1,0,1,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition32 = new CellStateTransition(new byte[] {1,1,1,0,0,1,0,0,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition33 = new CellStateTransition(new byte[] {1,1,1,0,0,0,1,1,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition34 = new CellStateTransition(new byte[] {1,1,0,1,0,1,0,1,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition35 = new CellStateTransition(new byte[] {1,0,1,0,1,0,1,0,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition36 = new CellStateTransition(new byte[] {1,0,0,0,1,1,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition37 = new CellStateTransition(new byte[] {1,0,0,1,0,1,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition38 = new CellStateTransition(new byte[] {1,0,0,1,1,0,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition39 = new CellStateTransition(new byte[] {1,0,0,1,1,1,0,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition40 = new CellStateTransition(new byte[] {1,0,0,1,1,1,1,0,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition41 = new CellStateTransition(new byte[] {1,0,0,1,1,1,1,1,0}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition42 = new CellStateTransition(new byte[] {1,0,1,0,1,0,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition43 = new CellStateTransition(new byte[] {1,0,1,0,1,1,0,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition44 = new CellStateTransition(new byte[] {1,0,1,1,0,1,0,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition45 = new CellStateTransition(new byte[] {1,1,0,1,0,1,0,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition46 = new CellStateTransition(new byte[] {1,0,0,1,1,1,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition47 = new CellStateTransition(new byte[] {1,0,1,0,1,1,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition48 = new CellStateTransition(new byte[] {1,0,1,1,0,1,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition49 = new CellStateTransition(new byte[] {1,0,1,1,1,0,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition50 = new CellStateTransition(new byte[] {1,1,0,1,0,1,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition51 = new CellStateTransition(new byte[] {1,1,0,1,1,1,0,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition52 = new CellStateTransition(new byte[] {1,0,1,1,1,1,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition53 = new CellStateTransition(new byte[] {1,1,0,1,1,1,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        CellStateTransition transition54 = new CellStateTransition(new byte[] {1,1,1,1,1,1,1,1,1}, CellStateTransition.Symmetry.ROTATE_8_REFLECT, (byte)0);
        states[1].getTransitions().add(transition13);
        states[1].getTransitions().add(transition14);
        states[1].getTransitions().add(transition15);
        states[1].getTransitions().add(transition16);
        states[1].getTransitions().add(transition17);
        states[1].getTransitions().add(transition18);
        states[1].getTransitions().add(transition19);
        states[1].getTransitions().add(transition20);
        states[1].getTransitions().add(transition21);
        states[1].getTransitions().add(transition22);
        states[1].getTransitions().add(transition23);
        states[1].getTransitions().add(transition24);
        states[1].getTransitions().add(transition25);
        states[1].getTransitions().add(transition26);
        states[1].getTransitions().add(transition27);
        states[1].getTransitions().add(transition28);
        states[1].getTransitions().add(transition29);
        states[1].getTransitions().add(transition30);
        states[1].getTransitions().add(transition31);
        states[1].getTransitions().add(transition32);
        states[1].getTransitions().add(transition33);
        states[1].getTransitions().add(transition34);
        states[1].getTransitions().add(transition35);
        states[1].getTransitions().add(transition36);
        states[1].getTransitions().add(transition37);
        states[1].getTransitions().add(transition38);
        states[1].getTransitions().add(transition39);
        states[1].getTransitions().add(transition40);
        states[1].getTransitions().add(transition41);
        states[1].getTransitions().add(transition42);
        states[1].getTransitions().add(transition43);
        states[1].getTransitions().add(transition44);
        states[1].getTransitions().add(transition45);
        states[1].getTransitions().add(transition46);
        states[1].getTransitions().add(transition47);
        states[1].getTransitions().add(transition48);
        states[1].getTransitions().add(transition49);
        states[1].getTransitions().add(transition50);
        states[1].getTransitions().add(transition51);
        states[1].getTransitions().add(transition52);
        states[1].getTransitions().add(transition53);
        states[1].getTransitions().add(transition54);

         */



    }


    public static byte nextState(byte[][] neighbors) {
        byte currState = neighbors[1][1];
        ObjectArrayList<CellStateTransition> transitions = states[currState].getTransitions();
        int size = transitions.size();
        for (int i = 0; i < size; i++) {
            byte nextState = transitions.get(i).nextState(neighbors);
            if (nextState != currState) return nextState;
        }
        return currState;
    }

    public static Color getColor(byte stateId) {
        return states[stateId].getColor();
    }

}



