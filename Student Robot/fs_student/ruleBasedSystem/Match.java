package fs_student.ruleBasedSystem;

import java.util.*;

public abstract class Match {

    public boolean Matches(Database db, Databinding bindings)
    {
        if(db == null || db.data == null) return false;
        for(DataNode node : db.data){
            Map<String, Object> snap = Snapshot(bindings);
            if(MatchesItem(node, bindings)) return true;
            Restore(bindings, snap);
        }
        return false;
    }

    public abstract boolean MatchesItem(DataNode node, Databinding bindings);

    public static Map<String, Object> Snapshot(Databinding bindings)
    {
        if(bindings == null) return null;

        return new HashMap<String, Object>(bindings.getBindings());
    }

    protected static void Restore(Databinding b, Map<String, Object> snap) {
        if (b == null || snap == null) return;
        b.getBindings().clear();
        b.getBindings().putAll(snap);
    }

    public static abstract class BooleanMatch extends Match {
        @Override
        public boolean MatchesItem(DataNode node, Databinding bindings) {
            return false;
        }
    }

    public static class NotMatch extends BooleanMatch {
        Match _match;

       public NotMatch(Match match){
            _match = match;
        }

        @Override
        public boolean Matches(Database db, Databinding bindings) {
            return !_match.Matches(db, new Databinding());
        }

    }

    public static class ORMatch extends BooleanMatch {
        Match[] submatches = new Match[2];
        ORMatch(Match one, Match two){
            submatches[0] = one;
            submatches[1] = two;
        }

        @Override
        public boolean Matches(Database db, Databinding bindings) {
            if(bindings != null)
            {
                return submatches[0].Matches(db, bindings) | submatches[1].Matches(db, bindings);
            }
            else
            {
                return submatches[0].Matches(db, null) ||  submatches[1].Matches(db, null);
            }
        }
    }

    public static class ANDMatch extends BooleanMatch {
        Match[] submatches = new Match[2];
        ANDMatch(Match one, Match two){
            submatches[0] = one;
            submatches[1] = two;
        }

        @Override
        public boolean Matches(Database db, Databinding bindings){
            return(submatches[0].Matches(db, bindings) && submatches[1].Matches(db, bindings));
        }

    }

    public static abstract class DataNodeMatch extends Match {
        DataNodeMatch nextSibling;

        @Override
        public boolean MatchesItem(DataNode node, Databinding bindings) {
            return MatchesNode(node, bindings);
        }

        public boolean MatchesChildren(DataGroup dataGroup, Databinding bindings)
        {
            if(dataGroup == null || dataGroup.children == null) return false;

            for(DataNode child : dataGroup.children){
                Map<String, Object> snap = Snapshot(bindings);
                if(MatchesNode(child, bindings)) return true;
                Restore(bindings, snap);
            }
            return false;
        }

        public abstract boolean MatchesNode(DataNode node, Databinding bindings);
    }

    public static class DatumMatch extends DataNodeMatch {
        String identifier;
        Object minValue;
        Object maxValue;

        public DatumMatch(String identifier, Object minValue, Object maxValue) {
            this.identifier = identifier;
            this.minValue = minValue;
            this.maxValue = maxValue;
        }

        @Override
        public boolean MatchesNode(DataNode node, Databinding bindings) {
            if (!(node instanceof Datum)) return false;

            // identifier must match (or be wildcard)
            if (!Identifiers.isWildcard(identifier) && !identifier.equals(node.identifier)) {
                return false;
            }

            Object v = ((Datum) node).value;

            if (!WithinRange(v, minValue, maxValue)) {
                return false;
            }

            if (bindings != null && Identifiers.isWildcard(identifier)) {
                bindings.bind(identifier, node);
            }
            return true;
        }

        private boolean WithinRange(Object value, Object minValue, Object maxValue) {
            if (value instanceof Boolean) {
                return (Boolean) value;  // only match if true
            }

            if(!(value instanceof Number)) return false;

            double v = ((Number) value).doubleValue();

            // Lower bound (inclusive)
            if (minValue != null) {
                if (!(minValue instanceof Number)) return false;
                double min = ((Number) minValue).doubleValue();
                if (v < min) return false;
            }

            // Upper bound (inclusive)
            if (maxValue != null) {
                if (!(maxValue instanceof Number)) return false;
                double max = ((Number) maxValue).doubleValue();
                if (v > max) return false;
            }

            return true;
        }

    }

    public static class DataGroupMatch extends DataNodeMatch {
        String identifier;
        Vector<DataNodeMatch> children = new Vector<DataNodeMatch>();

        public boolean MatchesItem(DataNode node, Databinding bindings)
        {
            if(!(node instanceof DataGroup)) return false;

            if(!Identifiers.isWildcard(identifier) && !identifier.equals(node.identifier)) return false;

            DataGroup dataGroup = (DataGroup)node;

            for(DataNodeMatch child : children)
            {
                boolean found = false;
                Map<String, Object> snap = Snapshot(bindings);

                if(child.MatchesChildren(dataGroup, bindings))
                {
                    found = true;
                }

                if(!found)
                {
                    Restore(bindings, snap);
                    return false;
                }
            }

            if(Identifiers.isWildcard(identifier))
            {
                bindings.bind(identifier, node);
            }
            return true;
        }

        @Override
        public boolean MatchesNode(DataNode node, Databinding bindings) {
            if(!(node instanceof DataGroup)) return false;

            if(!Identifiers.isWildcard(identifier) && !identifier.equals(node.identifier)) return false;

            DataGroup dataGroup = (DataGroup)node;

            for(DataNodeMatch child : children)
            {
                Map<String, Object> snap = Snapshot(bindings);
                boolean found = child.MatchesChildren(dataGroup, bindings);
                if(!found)
                {
                    Restore(bindings, snap);
                    return false;
                }
            }

            if(bindings != null && Identifiers.isWildcard(identifier))
            {
                bindings.bind(identifier, node);
            }
            return true;
        }
    }
}
