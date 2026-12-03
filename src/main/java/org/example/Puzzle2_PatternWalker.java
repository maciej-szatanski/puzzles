package org.example;

import java.util.Map;
import java.util.stream.Collectors;

@SuppressWarnings("SpellCheckingInspection")
public class Puzzle2_PatternWalker {
    private static final String PATTERN = "roygbv";
    private static final Integer PATTERN_LENGTH = PATTERN.length();

    void main() {
        walkFollowingInstructions("rrbbyy");
        walkMaximizingInstructionSteps("rybryb");

        String fullInstruction = "vygyrrvgvggvyogooyvgrygvygyyyygvyyvgogyyrgvrggoyyvgvgvrovvygoyrygroggyvgvoyyorggoygovgygvgygvyrvyrryyvyvgyyorvvyyvrygvvvvyggvggygvovygogyvyvovyoyggvrvgvvggyogvvooyryyggyvyygrgygvgvgryyyyvvvyogrvyyoggyyvvovrvygrvyvgrgrvvovvygrrvogrgggryyvggvyggogyoryvgyyvovvggyvgvyoogygroyvvggyoyvgvoogvgyyygrgyvvrrgoovgyggogryryvgygvyrgvorygyyogggovyyyyvyvgyvgyvygoovgvooryroyygvvvvovgoyyygvyrovrvggovvgooyygovyovgyrgyyvygyovoygvyvggoyrygrygoryrvryvvyrryoygggovvyyvgogyyyovvygvygggyoyyvvryyvyggvrygyvgoyygvvgogvvooyvyyygyvvvvoovvvgrvgvgyvgvygvyyvvvgoyyoygovgvrgygggroygyoooyvrggvoyggyvrvvyryyoyygvyvgroyvyvoyovrvvvvvyygyvvrvyygrvvryvrovvoyoyyooyygggvvrrgygvvvygyoyyyyovggyvyyyvvvryogyygyvggvgoyrggyyyoorvygyvgogyrggggggyroogvgygvgggyyyyrovoygovrrrggggyyvvrvgygyyvvvvvyoggryrogyvrgvygrggrryyrvvogvgggyvvygoryygogovgyyyooyvvyggyrgryogvoyvryggovvvrrrgyggvrrgryyoryvgryoyyvyvvoovygvrgvooygyvyyryvgvvyrvvyygrrrygoryrvgvorvroyrvygggyygyvyyyrygyrvgyoyyyvgvyyvyvgryygvoggyyrygyoryroyyygvgyggovyyvgvvyvygvroyyygggvgvrygrrvrgyogyogvygroyvgy";
        walkFollowingInstructions(fullInstruction);
        walkMaximizingInstructionSteps(fullInstruction);
    }

    private static void walkFollowingInstructions(String instruction) {
        final PatternWalker walker = new PatternWalker();
        instruction.chars().forEach(walker::walk);
        IO.println("Follow instructions Steps: " + walker.steps());
    }

    private void walkMaximizingInstructionSteps(String instruction) {
        final PatternWalker walker = new PatternWalker();
        Map<Integer, Integer> charCountsMap =
                instruction.chars().boxed()
                        .collect(Collectors.toMap(c -> c, c -> 1, Integer::sum));

        while (!charCountsMap.isEmpty()) {
            CharWithCount maxChar = walker.findAndRemoveFurthestChar(charCountsMap);

            for (int idx = 0; idx < maxChar.count(); idx++) {
                walker.walk(maxChar.c());
            }
        }
        IO.println("Longest walk steps: " + walker.steps());
    }


    private static class PatternWalker {
        private int steps;
        private int position;

        public void walk(int instruction) {
            int distance = distanceToChar((char) instruction);
            steps += distance;
            position = (position + distance) % PATTERN_LENGTH;
        }

        public int steps() {
            return steps;
        }

        public CharWithCount findAndRemoveFurthestChar(Map<Integer, Integer> charCountsMap) {
            int maxDistance = 0;
            char maxDistanceChar = 0;
            for (Map.Entry<Integer, Integer> entry : charCountsMap.entrySet()) {
                final char charCode = (char) (int) (entry.getKey());

                int distance = distanceToChar(charCode);
                if (distance > maxDistance) {
                    maxDistance = distance;
                    maxDistanceChar = charCode;
                    if (maxDistance == PATTERN_LENGTH) {
                        break;
                    }
                }
            }
            int maxDistanceCharCount = charCountsMap.remove((int) maxDistanceChar);
            return new CharWithCount(maxDistanceChar, maxDistanceCharCount);
        }

        private int distanceToChar(char c) {
            int charPos = PATTERN.indexOf(c);
            return charPos > position ? charPos - position : PATTERN_LENGTH - position + charPos;
        }
    }

    public static record CharWithCount(char c, int count) {
    }
}
