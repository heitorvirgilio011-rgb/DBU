package br.com.dbu.experimental.core.story;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** História imutável lida dos dados. Use {@link StoryValidator} antes de colocá-la em jogo. */
public record StoryDefinition(String id, int version, String title, String start,
        Map<String, Integer> variables, Map<String, StoryNode> nodes) {

    public StoryDefinition {
        variables = Collections.unmodifiableMap(new LinkedHashMap<>(variables));
        nodes = Collections.unmodifiableMap(new LinkedHashMap<>(nodes));
    }

    public StoryNode node(String nodeId) {
        StoryNode node = nodes.get(nodeId);
        if (node == null) throw new IllegalArgumentException("nó inexistente: " + nodeId);
        return node;
    }
}
