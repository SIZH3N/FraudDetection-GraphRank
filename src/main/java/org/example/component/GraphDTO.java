package org.example.component;

import java.util.*;

public class GraphDTO {
    public List<NodeDTO> nodes = new ArrayList<>();
    public List<EdgeDTO> edges = new ArrayList<>();


    public static class NodeDTO {
        public String key;
        public Map<String, Object> attributes = new HashMap<>();
    }

    public static class EdgeDTO {
        public String source;
        public String target;
    }
}
