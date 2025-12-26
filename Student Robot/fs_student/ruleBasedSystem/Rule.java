package fs_student.ruleBasedSystem;

public abstract class Rule {
    public Match _ifClause;
    public int _priority = 0;
    public Rule(Match ifClause, int priority)
    {
        _ifClause = ifClause;
        _priority = priority;
    }

    public abstract void Action(Databinding bindings);
}
