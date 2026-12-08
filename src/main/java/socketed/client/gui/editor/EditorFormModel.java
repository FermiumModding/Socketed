package socketed.client.gui.editor;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import socketed.api.socket.gem.GemCombinationType;
import socketed.api.socket.gem.GemType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * State and edit operations of the editor form, independent of any gui widgets
 * The json itself is edited rather than the loaded object, so that anything the schema doesn't know of isn't lost
 */
public class EditorFormModel {
    public static final String UNSET = "<unset>";
    private static final String GEM_TYPES_KEY = "Gem Types";

    private final boolean combination;
    private final JsonObject root;
    private final String rootLabel;
    private final Runnable onListChanged;
    @Nullable
    private String name;
    private String newName = "";
    private boolean dirty = false;

    private final List<TreeNode> nodes = new ArrayList<>();
    private final List<TreeNode> visibleNodes = new ArrayList<>();
    private final Set<String> collapsedPaths = new HashSet<>();
    private final Map<String, String> invalidTexts = new HashMap<>();
    private String selectedPath = "";
    private TreeNode selected;

    public interface Slot {
        @Nullable JsonElement get();
        void set(@Nullable JsonElement value);
    }

    public static class ObjectSlot implements Slot {
        private final JsonObject object;
        private final String key;

        public ObjectSlot(JsonObject object, String key) {
            this.object = object;
            this.key = key;
        }

        @Override
        public JsonElement get() {
            JsonElement element = this.object.get(this.key);
            return element == null || element.isJsonNull() ? null : element;
        }

        @Override
        public void set(JsonElement value) {
            if(value == null) this.object.remove(this.key);
            else this.object.add(this.key, value);
        }
    }

    public static class ArraySlot implements Slot {
        private final JsonArray array;
        private final int index;

        public ArraySlot(JsonArray array, int index) {
            this.array = array;
            this.index = index;
        }

        @Override
        public JsonElement get() {
            JsonElement element = this.array.get(this.index);
            return element.isJsonNull() ? null : element;
        }

        @Override
        public void set(JsonElement value) {
            this.array.set(this.index, value == null ? JsonNull.INSTANCE : value);
        }
    }

    public static class TreeNode {
        public final String path;
        public final String label;
        @Nullable
        public final String value;
        public final int depth;
        public final Slot slot;
        public final EditorSchema schema;
        @Nullable
        public final JsonObject object;
        @Nullable
        public final Map<String, EditorSchema> fields;
        public final boolean gemTypeList;
        @Nullable
        public final Runnable remove;
        private boolean hasChildren = false;

        private TreeNode(String path, String label, @Nullable String value, int depth, Slot slot, EditorSchema schema, @Nullable JsonObject object, @Nullable Map<String, EditorSchema> fields, boolean gemTypeList, @Nullable Runnable remove) {
            this.path = path;
            this.label = label;
            this.value = value;
            this.depth = depth;
            this.slot = slot;
            this.schema = schema;
            this.object = object;
            this.fields = fields;
            this.gemTypeList = gemTypeList;
            this.remove = remove;
        }

        public boolean isCollapsible() {
            return this.hasChildren && this.depth > 0;
        }
    }

    /**
     * @param rootLabel the outline label of the root node
     * @param onListChanged called after a list element is removed through a node or list remove action
     */
    public EditorFormModel(boolean combination, @Nullable String name, @Nullable String json, String rootLabel, Runnable onListChanged) {
        this.combination = combination;
        this.name = name;
        this.root = json != null ? new JsonParser().parse(json).getAsJsonObject() : createTemplate(combination);
        this.rootLabel = rootLabel;
        this.onListChanged = onListChanged;
    }

    private static JsonObject createTemplate(boolean combination) {
        JsonObject object = new JsonObject();
        object.addProperty("Display Name", "");
        object.addProperty("Text Color", "GRAY");
        if(combination) {
            object.addProperty("Strict Order", false);
            object.addProperty("Strict Count", false);
            object.addProperty("Allows Wrapping", true);
            object.addProperty("Replaces Original Effects", true);
            object.add(GEM_TYPES_KEY, new JsonArray());
        }
        else {
            object.addProperty("Gem Tier", 0);
            object.add("Filters", new JsonArray());
        }
        object.add("Effects", new JsonArray());
        return object;
    }

    //
    // Accessors
    //

    public boolean isCombination() {
        return this.combination;
    }

    @Nullable
    public String getName() {
        return this.name;
    }

    public boolean isNew() {
        return this.name == null;
    }

    public String getNewName() {
        return this.newName;
    }

    public void setNewName(String newName) {
        this.newName = newName.trim();
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public void markDirty() {
        this.dirty = true;
    }

    public TreeNode getSelected() {
        return this.selected;
    }

    public List<TreeNode> getVisibleNodes() {
        return Collections.unmodifiableList(this.visibleNodes);
    }

    public boolean isCollapsed(TreeNode node) {
        return this.collapsedPaths.contains(node.path);
    }

    @Nullable
    public String getInvalidText(String path) {
        return this.invalidTexts.get(path);
    }

    /**
     * Tracks text that could not be committed for the given path, or clears it if null
     */
    public void setInvalidText(String path, @Nullable String text) {
        if(text == null) this.invalidTexts.remove(path);
        else this.invalidTexts.put(path, text);
    }

    /**
     * @return true if the node has a direct invalid field, or contains one while collapsed
     */
    public boolean hasInvalid(TreeNode node) {
        boolean collapsed = node.isCollapsible() && this.collapsedPaths.contains(node.path);
        for(String path : this.invalidTexts.keySet()) {
            if(path.substring(0, path.lastIndexOf('/')).equals(node.path)) return true;
            if(collapsed && path.startsWith(node.path + "/")) return true;
        }
        return false;
    }

    //
    // Tree
    //

    /**
     * Rebuilds the outline from the json, keeping the selection on the closest remaining node and expanding its parents
     */
    public void rebuild() {
        this.nodes.clear();
        Class<?> rootClass = this.combination ? GemCombinationType.class : GemType.class;
        Map<String, EditorSchema> rootFields = EditorSchema.fieldsOf(rootClass);
        this.nodes.add(new TreeNode("", this.rootLabel, null, 0, null, EditorSchema.object(rootClass), this.root, rootFields, false, null));
        this.addChildNodes(this.root, rootFields, "", 1);
        for(int i = 0; i + 1 < this.nodes.size(); i++) {
            this.nodes.get(i).hasChildren = this.nodes.get(i + 1).depth > this.nodes.get(i).depth;
        }

        String path = this.selectedPath;
        TreeNode found = this.findNode(path);
        while(found == null) {
            int separator = path.lastIndexOf('/');
            path = separator < 0 ? "" : path.substring(0, separator);
            found = this.findNode(path);
        }
        this.selected = found;
        this.selectedPath = path;

        for(int separator = path.lastIndexOf('/'); separator > 0; separator = path.lastIndexOf('/', separator - 1)) {
            this.collapsedPaths.remove(path.substring(0, separator));
        }
        this.updateVisibleNodes();
    }

    private void updateVisibleNodes() {
        this.visibleNodes.clear();
        int hiddenBelowDepth = -1;
        for(TreeNode node : this.nodes) {
            if(hiddenBelowDepth >= 0) {
                if(node.depth > hiddenBelowDepth) continue;
                hiddenBelowDepth = -1;
            }
            this.visibleNodes.add(node);
            if(node.isCollapsible() && this.collapsedPaths.contains(node.path)) hiddenBelowDepth = node.depth;
        }
    }

    @Nullable
    public TreeNode findNode(String path) {
        for(TreeNode node : this.nodes) {
            if(node.path.equals(path)) return node;
        }
        return null;
    }

    private void addChildNodes(JsonObject object, @Nullable Map<String, EditorSchema> fields, String path, int depth) {
        if(fields == null) return;
        for(Map.Entry<String, EditorSchema> field : fields.entrySet()) {
            this.addNode(new ObjectSlot(object, field.getKey()), field.getValue(), field.getKey(), path + "/" + field.getKey(), depth, field.getKey(), null);
        }
    }

    private void addNode(Slot slot, EditorSchema schema, String label, String path, int depth, @Nullable String key, @Nullable Runnable remove) {
        JsonElement value = slot.get();
        if(schema.kind == EditorSchema.Kind.LIST && (value == null || value.isJsonArray())) {
            int size = value == null ? 0 : value.getAsJsonArray().size();
            boolean gemTypeList = this.combination && GEM_TYPES_KEY.equals(key);
            this.nodes.add(new TreeNode(path, label + " (" + size + ")", null, depth, slot, schema, null, null, gemTypeList, remove));
            if(value == null || !isNodeKind(schema.element)) return;
            JsonArray array = value.getAsJsonArray();
            for(int i = 0; i < array.size(); i++) {
                int index = i;
                this.addNode(new ArraySlot(array, i), schema.element, "#" + (i + 1), path + "/" + i, depth + 1, null, () -> this.removeFromList(array, index, path));
            }
        }
        else if(schema.kind == EditorSchema.Kind.POLYMORPHIC && (value == null || value.isJsonObject())) {
            JsonObject object = value == null ? null : value.getAsJsonObject();
            String type = getPolymorphicType(object, schema);
            Class<?> typeClass = schema.types.get(type);
            Map<String, EditorSchema> fields = typeClass == null ? null : EditorSchema.fieldsOf(typeClass);
            this.nodes.add(new TreeNode(path, label, type, depth, slot, schema, object, fields, false, remove));
            if(object != null) this.addChildNodes(object, fields, path, depth + 1);
        }
    }

    public static boolean isNodeKind(EditorSchema schema) {
        return schema.kind == EditorSchema.Kind.LIST || schema.kind == EditorSchema.Kind.POLYMORPHIC;
    }

    public static String getPolymorphicType(@Nullable JsonObject object, EditorSchema schema) {
        JsonElement type = object == null ? null : object.get(schema.typeField);
        return type != null && type.isJsonPrimitive() ? type.getAsString() : UNSET;
    }

    //
    // Navigation
    //

    public void select(String path) {
        this.selectedPath = path;
    }

    /**
     * @return true if the selection moved up to the collapsed node
     */
    public boolean toggleCollapsed(TreeNode node) {
        if(!this.collapsedPaths.remove(node.path)) {
            this.collapsedPaths.add(node.path);
            if(this.selectedPath.startsWith(node.path + "/")) {
                this.selectedPath = node.path;
                return true;
            }
        }
        return false;
    }

    //
    // Edits, the caller marks dirty and rebuilds after these unless noted
    //

    /**
     * Removes the element, selects the list, marks dirty and notifies onListChanged
     */
    public void removeFromList(JsonArray array, int index, String listPath) {
        array.remove(index);
        this.shiftPaths(listPath, index);
        this.selectedPath = listPath;
        this.markDirty();
        this.onListChanged.run();
    }

    private void shiftPaths(String listPath, int removedIndex) {
        Set<String> collapsed = new HashSet<>();
        for(String path : this.collapsedPaths) {
            String shifted = shiftPath(path, listPath, removedIndex);
            if(shifted != null) collapsed.add(shifted);
        }
        this.collapsedPaths.clear();
        this.collapsedPaths.addAll(collapsed);

        Map<String, String> invalid = new HashMap<>();
        for(Map.Entry<String, String> entry : this.invalidTexts.entrySet()) {
            String shifted = shiftPath(entry.getKey(), listPath, removedIndex);
            if(shifted != null) invalid.put(shifted, entry.getValue());
        }
        this.invalidTexts.clear();
        this.invalidTexts.putAll(invalid);
    }

    @Nullable
    private static String shiftPath(String path, String listPath, int removedIndex) {
        String prefix = listPath + "/";
        if(!path.startsWith(prefix)) return path;
        String relative = path.substring(prefix.length());
        int separator = relative.indexOf('/');
        int index = Integer.parseInt(separator < 0 ? relative : relative.substring(0, separator));
        if(index == removedIndex) return null;
        String remainder = separator < 0 ? "" : relative.substring(separator);
        return prefix + (index > removedIndex ? index - 1 : index) + remainder;
    }

    /**
     * Replaces the polymorphic node with an empty object of the selected type, or removes it if unset
     */
    public void setPolymorphicType(TreeNode node, String type) {
        if(type.equals(UNSET)) node.slot.set(null);
        else {
            JsonObject replacement = new JsonObject();
            replacement.addProperty(node.schema.typeField, type);
            node.slot.set(replacement);
        }
        this.invalidTexts.keySet().removeIf(path -> path.startsWith(node.path + "/"));
        this.collapsedPaths.removeIf(path -> path.startsWith(node.path + "/"));
    }

    /**
     * Appends a default element to the list node
     * @return true if the new element is a node and was selected
     */
    public boolean addListElement(TreeNode node) {
        JsonElement current = node.slot.get();
        JsonArray array = current != null ? current.getAsJsonArray() : new JsonArray();
        array.add(createDefault(node.schema.element));
        node.slot.set(array);
        if(isNodeKind(node.schema.element)) {
            this.selectedPath = node.path + "/" + (array.size() - 1);
            return true;
        }
        return false;
    }

    /**
     * Parses and sets the text for the given kind, an empty text unsets the value
     * @return false if the text is invalid for the kind
     */
    public static boolean commitScalar(Slot slot, EditorSchema.Kind kind, String text) {
        String trimmed = text.trim();
        if(trimmed.isEmpty()) {
            slot.set(null);
            return true;
        }
        try {
            switch(kind) {
                case INTEGER:
                    slot.set(new JsonPrimitive(Long.parseLong(trimmed)));
                    return true;
                case DECIMAL:
                    slot.set(new JsonPrimitive(Double.parseDouble(trimmed)));
                    return true;
                case RANGE:
                    if(trimmed.startsWith("[")) {
                        String[] split = trimmed.substring(1).split("]")[0].split(":");
                        Float.parseFloat(split[0].trim());
                        Float.parseFloat(split[1].trim());
                        slot.set(new JsonPrimitive(trimmed));
                    }
                    else slot.set(new JsonPrimitive(Double.parseDouble(trimmed)));
                    return true;
                case RAW:
                    slot.set(new JsonParser().parse(trimmed));
                    return true;
                default:
                    slot.set(new JsonPrimitive(text));
                    return true;
            }
        }
        catch(Exception e) {
            return false;
        }
    }

    /**
     * Splits a matcher entry into its matcher and values, a plain entry is an item id
     * @return null if the entry has a matcher prefix that is not one of the given matchers
     */
    @Nullable
    public static String[] splitMatcher(@Nullable String entry, List<String> matchers) {
        if(entry == null) return new String[]{matchers.get(0), ""};
        int separator = entry.indexOf(';');
        if(separator < 0) return new String[]{matchers.get(0), entry.trim()};
        String matcher = entry.substring(0, separator).trim().toUpperCase(Locale.ROOT);
        return matchers.contains(matcher) ? new String[]{matcher, entry.substring(separator + 1).trim()} : null;
    }

    /**
     * Sets the entry as MATCHER;values, even if invalid so that the selected matcher is kept
     * @return false if the values are empty or not valid for the matcher
     */
    public static boolean commitMatcher(Slot slot, String matcher, String values) {
        String trimmed = values.trim();
        slot.set(new JsonPrimitive(matcher + ";" + trimmed));
        if(trimmed.isEmpty()) return false;
        if(!"REGEX".equals(matcher)) return true;
        try {
            Pattern.compile(trimmed);
            return true;
        }
        catch(PatternSyntaxException e) {
            return false;
        }
    }

    private static JsonElement createDefault(EditorSchema schema) {
        switch(schema.kind) {
            case POLYMORPHIC:
                JsonObject object = new JsonObject();
                if(!schema.types.isEmpty()) object.addProperty(schema.typeField, schema.types.keySet().iterator().next());
                return object;
            case LIST:
                return new JsonArray();
            default:
                return JsonNull.INSTANCE;
        }
    }

    //
    // Saving
    //

    /**
     * @return the path of the first field with invalid text, or null if there are none
     */
    @Nullable
    public String getFirstInvalidPath() {
        Iterator<String> invalid = this.invalidTexts.keySet().iterator();
        return invalid.hasNext() ? invalid.next() : null;
    }

    /**
     * @return the name the form would be saved under, empty if a new entry has no name yet
     */
    public String getSaveName() {
        return this.isNew() ? this.newName : this.name;
    }

    public String toJson() {
        return new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(this.root);
    }

    public void markSaved(String savedName) {
        this.name = savedName;
        this.dirty = false;
    }
}
