import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

public class SampleGenerator {
    // Edit these values directly to customize generated sample size.
    private static final String OUTPUT_PATH = "OJ_2/input.txt";
    private static final int CONFIG_INITIAL_N = 10000;
    private static final int CONFIG_K = 200;
    private static final int CONFIG_T = 10000;
    private static final long CONFIG_SEED = 208L;

    private static final int LIMIT_INITIAL_N = 10000;
    private static final int LIMIT_K = 200;
    private static final int LIMIT_T = 10000;

    private final int initialN;
    private final int k;
    private final int t;
    private final long seed;
    private final Random random;
    private final ArrayList<NodeInfo> nodes = new ArrayList<>();
    private final ArrayList<Set<Integer>> outEdges = new ArrayList<>();
    private final ArrayList<String> initialDefinitions = new ArrayList<>();
    private final ArrayList<Integer> targets = new ArrayList<>();
    private final ArrayList<String> operations = new ArrayList<>();

    private SampleGenerator(int initialN, int k, int t, long seed) {
        this.initialN = initialN;
        this.k = k;
        this.t = t;
        this.seed = seed;
        this.random = new Random(seed);
    }

    public static void main(String[] args) throws IOException {
        int initialN = clamp(CONFIG_INITIAL_N, 1, LIMIT_INITIAL_N);
        int k = clamp(CONFIG_K, 1, LIMIT_K);
        int t = clamp(CONFIG_T, 0, LIMIT_T);
        k = Math.min(k, initialN);

        GenerationConfig config = new GenerationConfig(OUTPUT_PATH, initialN, k, t, CONFIG_SEED);
        SampleGenerator generator = new SampleGenerator(config.initialN, config.k, config.t, config.seed);
        generator.generate();
        generator.writeToFile(config.outputPath);
        System.out.println("Generated sample input to: " + config.outputPath);
        System.out.println("Config => N=" + config.initialN + ", K=" + config.k + ", T=" + config.t + ", seed=" + config.seed);
    }


    private static int clamp(int x, int lo, int hi) {
        if (x < lo) {
            return lo;
        }
        return Math.min(x, hi);
    }

    private void generate() {
        buildInitialCircuit();
        chooseTargets();
        buildOperations();
    }

    private void buildInitialCircuit() {
        int inputCount = Math.max(4, initialN / 3);
        for (int i = 0; i < inputCount; i++) {
            int value = random.nextBoolean() ? 1 : 0;
            addInput(value);
        }
        for (int i = inputCount; i < initialN; i++) {
            String gateType = randomGateType();
            int src0 = randomExistingNodeId(i - 1);
            if ("NOT".equals(gateType)) {
                addGate(gateType, src0, null, true);
            } else {
                int src1 = randomExistingNodeId(i - 1);
                addGate(gateType, src0, src1, true);
            }
        }
    }

    private void chooseTargets() {
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).alive) {
                candidates.add(i);
            }
        }
        Collections.shuffle(candidates, random);
        for (int i = 0; i < k && i < candidates.size(); i++) {
            targets.add(candidates.get(i));
        }
    }

    private void buildOperations() {
        boolean loopGenerated = false;
        while (operations.size() < t) {
            int remain = t - operations.size();
            if (!loopGenerated && remain == 1) {
                loopGenerated = tryAddLoopModify();
                if (!loopGenerated) {
                    addFallbackOperation();
                }
                continue;
            }

            int choice = random.nextInt(100);
            boolean done;
            if (!loopGenerated && choice < 25) {
                done = tryAddLoopModify();
                loopGenerated = done;
            } else if (choice < 55) {
                done = tryAddSuccessfulModify();
            } else if (choice < 75) {
                done = tryAddDelete();
            } else {
                done = tryAddAddGate();
            }

            if (!done) {
                addFallbackOperation();
            }
        }
    }

    private void addFallbackOperation() {
        if (!tryAddAddGate() && !tryAddSuccessfulModify() && !tryAddDelete()) {
            throw new IllegalStateException("Unable to generate a valid operation.");
        }
    }

    private boolean tryAddAddGate() {
        List<Integer> aliveNodes = aliveNodeIds();
        if (aliveNodes.isEmpty()) {
            return false;
        }
        String gateType = randomGateType();
        int src0 = aliveNodes.get(random.nextInt(aliveNodes.size()));
        if ("NOT".equals(gateType)) {
            int newId = addGate(gateType, src0, null, false);
            operations.add("ADD NOT " + src0);
            return newId >= 0;
        }
        int src1 = aliveNodes.get(random.nextInt(aliveNodes.size()));
        int newId = addGate(gateType, src0, src1, false);
        operations.add("ADD " + gateType + " " + src0 + " " + src1);
        return newId >= 0;
    }

    private boolean tryAddDelete() {
        List<Integer> deletable = new ArrayList<>();
        for (NodeInfo node : nodes) {
            if (!node.alive || node.isInput || targets.contains(node.id)) {
                continue;
            }
            if (outEdges.get(node.id).isEmpty()) {
                deletable.add(node.id);
            }
        }
        if (deletable.isEmpty()) {
            return false;
        }
        int id = deletable.get(random.nextInt(deletable.size()));
        deleteGate(id);
        operations.add("DELETE " + id);
        return true;
    }

    private boolean tryAddSuccessfulModify() {
        List<Integer> gates = aliveGateIds();
        Collections.shuffle(gates, random);
        for (int gateId : gates) {
            NodeInfo gate = nodes.get(gateId);
            int maxInputIndex = "NOT".equals(gate.gateType) ? 1 : 2;
            List<Integer> inputOrder = new ArrayList<>();
            for (int i = 0; i < maxInputIndex; i++) {
                inputOrder.add(i);
            }
            Collections.shuffle(inputOrder, random);

            List<Integer> alive = aliveNodeIds();
            Collections.shuffle(alive, random);
            for (int inputIndex : inputOrder) {
                for (int candidateSrc : alive) {
                    int currentSrc = inputIndex == 0 ? gate.src0 : gate.src1;
                    if (candidateSrc == currentSrc) {
                        continue;
                    }
                    if (reachable(gateId, candidateSrc)) {
                        continue;
                    }
                    applyModify(gateId, inputIndex, candidateSrc);
                    operations.add("MODIFY " + gateId + " " + inputIndex + " " + candidateSrc);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryAddLoopModify() {
        List<Integer> gates = aliveGateIds();
        Collections.shuffle(gates, random);
        for (int gateId : gates) {
            List<Integer> descendants = descendantsOf(gateId);
            if (descendants.isEmpty()) {
                continue;
            }
            int newSrc = descendants.get(random.nextInt(descendants.size()));
            NodeInfo gate = nodes.get(gateId);
            int inputIndex = "NOT".equals(gate.gateType) ? 0 : random.nextInt(2);
            operations.add("MODIFY " + gateId + " " + inputIndex + " " + newSrc);
            return true;
        }
        return false;
    }

    private List<Integer> descendantsOf(int startId) {
        ArrayList<Integer> result = new ArrayList<>();
        boolean[] visited = new boolean[nodes.size()];
        Queue<Integer> queue = new ArrayDeque<>();
        queue.offer(startId);
        visited[startId] = true;

        while (!queue.isEmpty()) {
            int cur = queue.poll();
            for (int nxt : outEdges.get(cur)) {
                if (!visited[nxt] && nodes.get(nxt).alive) {
                    visited[nxt] = true;
                    queue.offer(nxt);
                    result.add(nxt);
                }
            }
        }
        return result;
    }

    private boolean reachable(int fromId, int targetId) {
        if (fromId == targetId) {
            return true;
        }
        boolean[] visited = new boolean[nodes.size()];
        Queue<Integer> queue = new ArrayDeque<>();
        queue.offer(fromId);
        visited[fromId] = true;

        while (!queue.isEmpty()) {
            int cur = queue.poll();
            for (int nxt : outEdges.get(cur)) {
                if (!nodes.get(nxt).alive || visited[nxt]) {
                    continue;
                }
                if (nxt == targetId) {
                    return true;
                }
                visited[nxt] = true;
                queue.offer(nxt);
            }
        }
        return false;
    }

    private int addInput(int value) {
        int id = nodes.size();
        NodeInfo node = new NodeInfo(id, true, "INPUT", -1, -1, value);
        nodes.add(node);
        outEdges.add(new HashSet<>());
        initialDefinitions.add("INPUT " + value);
        return id;
    }

    private int addGate(String gateType, int src0, Integer src1, boolean recordInitialDefinition) {
        int id = nodes.size();
        int source1 = src1 == null ? -1 : src1;
        NodeInfo node = new NodeInfo(id, false, gateType, src0, source1, -1);
        nodes.add(node);
        outEdges.add(new HashSet<>());
        outEdges.get(src0).add(id);
        if (src1 != null) {
            outEdges.get(src1).add(id);
            if (recordInitialDefinition) {
                initialDefinitions.add("GATE " + gateType + " " + src0 + " " + src1);
            }
        } else {
            if (recordInitialDefinition) {
                initialDefinitions.add("GATE NOT " + src0);
            }
        }
        return id;
    }

    private void applyModify(int gateId, int inputIndex, int newSrc) {
        NodeInfo gate = nodes.get(gateId);
        if (inputIndex == 0) {
            outEdges.get(gate.src0).remove(gateId);
            gate.src0 = newSrc;
            outEdges.get(newSrc).add(gateId);
        } else {
            outEdges.get(gate.src1).remove(gateId);
            gate.src1 = newSrc;
            outEdges.get(newSrc).add(gateId);
        }
    }

    private void deleteGate(int gateId) {
        NodeInfo gate = nodes.get(gateId);
        gate.alive = false;
        outEdges.get(gate.src0).remove(gateId);
        if (!"NOT".equals(gate.gateType)) {
            outEdges.get(gate.src1).remove(gateId);
        }
        outEdges.get(gateId).clear();
    }

    private List<Integer> aliveNodeIds() {
        ArrayList<Integer> list = new ArrayList<>();
        for (NodeInfo node : nodes) {
            if (node.alive) {
                list.add(node.id);
            }
        }
        return list;
    }

    private List<Integer> aliveGateIds() {
        ArrayList<Integer> list = new ArrayList<>();
        for (NodeInfo node : nodes) {
            if (node.alive && !node.isInput) {
                list.add(node.id);
            }
        }
        return list;
    }

    private int randomExistingNodeId(int upperInclusive) {
        return random.nextInt(upperInclusive + 1);
    }

    private String randomGateType() {
        int x = random.nextInt(4);
        if (x == 0) {
            return "AND";
        } else if (x == 1) {
            return "OR";
        } else if (x == 2) {
            return "XOR";
        }
        return "NOT";
    }

    private void writeToFile(String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(initialN + " " + targets.size() + " " + t);
            writer.newLine();
            for (String line : initialDefinitions) {
                writer.write(line);
                writer.newLine();
            }
            for (int i = 0; i < targets.size(); i++) {
                if (i > 0) {
                    writer.write(" ");
                }
                writer.write(String.valueOf(targets.get(i)));
            }
            writer.newLine();
            for (String op : operations) {
                writer.write(op);
                writer.newLine();
            }
        }
    }

    private static class GenerationConfig {
        String outputPath;
        int initialN;
        int k;
        int t;
        long seed;

        GenerationConfig(String outputPath, int initialN, int k, int t, long seed) {
            this.outputPath = outputPath;
            this.initialN = initialN;
            this.k = k;
            this.t = t;
            this.seed = seed;
        }
    }

    private static class NodeInfo {
        int id;
        boolean isInput;
        String gateType;
        int src0;
        int src1;
        int inputValue;
        boolean alive = true;

        NodeInfo(int id, boolean isInput, String gateType, int src0, int src1, int inputValue) {
            this.id = id;
            this.isInput = isInput;
            this.gateType = gateType;
            this.src0 = src0;
            this.src1 = src1;
            this.inputValue = inputValue;
        }
    }
}

