package io.jenkins.plugins.nodefileops.service;

import net.sf.json.JSONArray;
import net.sf.json.JsonConfig;
import org.junit.jupiter.api.Test;

import java.util.Collections;

public class NodeInfoTest {
    @Test
    public void testNodeInfo() {
        NodeInfo nodeInfo = new NodeInfo(
            "node1",
            "Node 1",
            "computer/node1/",
            false,
            true,
            Collections.emptyList()
        );
        JsonConfig jsonConfig = new JsonConfig();
        jsonConfig.setIgnoreDefaultExcludes(false);
        JSONArray jsonArray = JSONArray.fromObject(Collections.singletonList(nodeInfo), jsonConfig);
        System.out.println(jsonArray.toString());
    }
}
