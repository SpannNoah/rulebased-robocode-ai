package fs_student.ruleBasedSystem;


public class Datum<T> extends DataNode {
    T value;

    public Datum(String identifier, T value)
    {
        this.identifier = identifier;
        this.value = value;
    }
    @Override
    public boolean isDatum() { return true; }
    @Override
    public boolean isGroup() { return false; }
}
