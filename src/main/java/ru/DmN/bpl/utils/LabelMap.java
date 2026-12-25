package ru.DmN.bpl.utils;

import org.objectweb.asm.Label;
import org.objectweb.asm.tree.LabelNode;

import java.util.HashMap;

public class LabelMap extends HashMap<String, LabelNode> {

    public LabelMap() {
    }

    @Override
    public LabelNode get(Object key) {
        if (this.containsKey(key))
            return super.get(key);
        var label = new LabelNode(new Label());
        this.put((String) key, label);
        return label;
    }
}
