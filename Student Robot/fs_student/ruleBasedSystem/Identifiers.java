package fs_student.ruleBasedSystem;

public class Identifiers {
    private Identifiers(){}

    public static boolean isWildcard(String identifier)
    {
        return identifier != null && identifier.startsWith("?");
    }
}
