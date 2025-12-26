package fs_student.ruleBasedSystem;
import java.util.HashMap;
import java.util.Map;
public class Databinding {
    private Map<String, Object> bindings = new HashMap<String, Object>();

    public void bind(String key, Object value){
        this.bindings.put(key, value);
    }

    public Object getBinding(String key) {
        return this.bindings.get(key);
    }

    public Map<String, Object> getBindings() {
        return this.bindings;
    }
}
