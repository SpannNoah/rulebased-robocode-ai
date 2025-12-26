package fs_student.ruleBasedSystem;

import java.util.Vector;

public class DataGroup extends DataNode {
    public Vector<DataNode> children = new Vector<DataNode>();

    @Override
    public boolean isDatum() { return false; }
    @Override
    public boolean isGroup() { return true; }
}
