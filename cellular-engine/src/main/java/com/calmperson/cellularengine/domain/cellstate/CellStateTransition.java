package com.calmperson.cellularengine.domain.cellstate;

public class CellStateTransition {

    private static final int[][] rotations = {
            {1,2,3,4,5,6,7,8}, // 0°
            {8,1,2,3,4,5,6,7}, // 45°
            {7,8,1,2,3,4,5,6}, // 90°
            {6,7,8,1,2,3,4,5}, // 135°
            {5,6,7,8,1,2,3,4}, // 180°
            {4,5,6,7,8,1,2,3}, // 225°
            {3,4,5,6,7,8,1,2}, // 270°
            {2,3,4,5,6,7,8,1}  // 315°
    };

    public enum Symmetry {

        NONE((neighbors, pattern) ->
                neighbors[0][0] == pattern[8] && neighbors[0][1] == pattern[1] && neighbors[0][2] == pattern[2] &&
                neighbors[1][0] == pattern[7] && neighbors[1][1] == pattern[0] && neighbors[1][2] == pattern[3] &&
                neighbors[2][0] == pattern[6] && neighbors[2][1] == pattern[5] && neighbors[2][2] == pattern[4]
        ),

        ROTATE_4((neighbors, pattern) -> {
            for (int i = 0; i < 8; i += 2) {
                int[] r = rotations[i];
                if (
                        neighbors[0][0] == pattern[r[7]] && neighbors[0][1] == pattern[r[0]] && neighbors[0][2] == pattern[r[1]] &&
                        neighbors[1][0] == pattern[r[6]] && neighbors[1][1] == pattern[0] &&    neighbors[1][2] == pattern[r[2]] &&
                        neighbors[2][0] == pattern[r[5]] && neighbors[2][1] == pattern[r[4]] && neighbors[2][2] == pattern[r[3]]
                ) {
                    return true;
                }
            }
            return false;
        }),
        ROTATE_8((neighbors, pattern) -> {
            for (int i = 0; i < 8; i++) {
                int[] r = rotations[i];
                if (
                        neighbors[0][1] == pattern[r[0]] && neighbors[0][2] == pattern[r[1]] &&
                                neighbors[1][2] == pattern[r[2]] && neighbors[2][2] == pattern[r[3]] &&
                                neighbors[2][1] == pattern[r[4]] && neighbors[2][0] == pattern[r[5]] &&
                                neighbors[1][0] == pattern[r[6]] && neighbors[0][0] == pattern[r[7]]
                ) {
                    return true;
                }
            }
            return false;
        }),
        REFLECT((neighbors, pattern) ->
                neighbors[0][0] == pattern[8] && neighbors[0][1] == pattern[1] && neighbors[0][2] == pattern[2] &&
                neighbors[1][0] == pattern[7] && neighbors[1][1] == pattern[0] && neighbors[1][2] == pattern[3] &&
                neighbors[2][0] == pattern[6] && neighbors[2][1] == pattern[5] && neighbors[2][2] == pattern[4] &&

                neighbors[0][0] == pattern[2] && neighbors[0][1] == pattern[1] && neighbors[0][2] == pattern[8] &&
                neighbors[1][0] == pattern[3] &&                                  neighbors[1][2] == pattern[7] &&
                neighbors[2][0] == pattern[4] && neighbors[2][1] == pattern[5] && neighbors[2][2] == pattern[6]
        ),
        ROTATE_4_REFLECT((neighbors, pattern) -> {
            for (int i = 0; i < 8; i += 2) {
                int[] r = rotations[i];
                if (
                        neighbors[0][0] == pattern[r[7]] && neighbors[0][1] == pattern[r[0]] && neighbors[0][2] == pattern[r[1]] &&
                        neighbors[1][0] == pattern[r[6]] && neighbors[1][1] == pattern[0] &&    neighbors[1][2] == pattern[r[2]] &&
                        neighbors[2][0] == pattern[r[5]] && neighbors[2][1] == pattern[r[4]] && neighbors[2][2] == pattern[r[3]] &&

                        neighbors[0][0] == pattern[r[1]] && neighbors[0][1] == pattern[r[0]] && neighbors[0][2] == pattern[r[7]] &&
                        neighbors[1][0] == pattern[r[2]] &&                                  neighbors[1][2] == pattern[r[6]] &&
                        neighbors[2][0] == pattern[r[3]] && neighbors[2][1] == pattern[r[4]] && neighbors[2][2] == pattern[r[5]]
                ) {
                    return true;
                }
            }
            return false;
        }),
        ROTATE_8_REFLECT((neighbors, pattern) -> {
            /*
            for (int i = 0; i < 8; i++) {
                int[] r = rotations[i];
                if (matchesRotation(neighbors, pattern, r)) return true;
                if (matchesRotation(reflect(neighbors), pattern, r)) return true;
            }
             */
            return false;
        }),
        PERMUTE((neighbors, pattern) -> {
            return false;
        });


        @FunctionalInterface
        interface SymmetryFunction {
            /**
            * @param pattern C,N,NE,E,SE,S,SW,W,NW
            **/
            boolean apply(byte[][] neighbors, byte[] pattern);
        }

        private final SymmetryFunction function;

        Symmetry(SymmetryFunction function) {
            this.function = function;
        }

    }


    private final CellStateTransitionFunction function;

    public CellStateTransition(byte[] pattern, Symmetry symmetry, byte nextState) {
        this.function = (neighbors -> symmetry.function.apply(neighbors, pattern) ? nextState : neighbors[1][1] );
    }

    public CellStateTransition(CellStateTransitionFunction function) {
        this.function = function;
    }

    public byte nextState(byte[][] neighbors) {
        return function.apply(neighbors);
    }
}
