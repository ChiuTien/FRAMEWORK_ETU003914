package view;

import java.util.HashMap;
import java.util.Map;

public class ViewModel {
    private String view;
    private Map<String, Object> attributes;

    public ViewModel(String view) {
        this.view = view;
        this.attributes = new HashMap<>();
    }

    public String getView() {
        return view;
    }

    public Map<String, Object> getAttributes() {
        return  attributes;
    }

    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }
}
