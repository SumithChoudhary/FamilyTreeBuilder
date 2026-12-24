
import java.util.*;

public class FamilyTree {

    private FamilyMember root;

    private final Map<Integer, FamilyMember> members =
            new LinkedHashMap<>();

    public void createRoot(int id, String name) {

        if (root != null) {
            throw new IllegalStateException(
                    "Root already exists!"
            );
        }

        if (members.containsKey(id)) {
            throw new IllegalArgumentException(
                    "ID already exists!"
            );
        }

        root = new FamilyMember(id, name);
        members.put(id, root);
    }

    public void addMember(int parentId, int id, String name) {

        if (members.containsKey(id)) {
            throw new IllegalArgumentException(
                    "ID already exists!"
            );
        }

        FamilyMember parent = members.get(parentId);

        if (parent == null) {
            throw new IllegalArgumentException(
                    "Parent not found!"
            );
        }

        FamilyMember child = new FamilyMember(id, name);

        parent.addChild(child);
        members.put(id, child);
    }

    public FamilyMember searchById(int id) {
        return members.get(id);
    }

    public List<FamilyMember> searchByName(String name) {

        List<FamilyMember> result = new ArrayList<>();

        for (FamilyMember member : members.values()) {

            if (member.getName().equalsIgnoreCase(name)) {
                result.add(member);
            }
        }

        return result;
    }

    public void editMember(int id, String newName) {

        FamilyMember member = searchById(id);

        if (member == null) {
            throw new IllegalArgumentException(
                    "Member not found!"
            );
        }

        member.setName(newName);
    }

    public List<FamilyMember> preorder() {

        List<FamilyMember> result = new ArrayList<>();

        preorderHelper(root, result);

        return result;
    }

    private void preorderHelper(
            FamilyMember member,
            List<FamilyMember> result) {

        if (member == null) return;

        result.add(member);

        for (FamilyMember child : member.getChildren()) {
            preorderHelper(child, result);
        }
    }

    public List<FamilyMember> levelOrder() {

        List<FamilyMember> result = new ArrayList<>();

        if (root == null) return result;

        Queue<FamilyMember> queue = new LinkedList<>();

        queue.add(root);

        while (!queue.isEmpty()) {

            FamilyMember current = queue.poll();

            result.add(current);

            queue.addAll(current.getChildren());
        }

        return result;
    }

    public List<FamilyMember> getChildren(int id) {

        FamilyMember member = searchById(id);

        if (member == null) {
            throw new IllegalArgumentException(
                    "Member not found!"
            );
        }

        return new ArrayList<>(member.getChildren());
    }

    public List<FamilyMember> getDescendants(int id) {

        FamilyMember member = searchById(id);

        if (member == null) {
            throw new IllegalArgumentException(
                    "Member not found!"
            );
        }

        List<FamilyMember> result = new ArrayList<>();

        collectDescendants(member, result);

        return result;
    }

    private void collectDescendants(
            FamilyMember member,
            List<FamilyMember> result) {

        for (FamilyMember child : member.getChildren()) {

            result.add(child);

            collectDescendants(child, result);
        }
    }

    public int getGeneration(int id) {

        FamilyMember member = searchById(id);

        if (member == null) {
            throw new IllegalArgumentException(
                    "Member not found!"
            );
        }

        int generation = 0;

        while (member.getParent() != null) {

            generation++;

            member = member.getParent();
        }

        return generation;
    }

    public FamilyMember getRoot() {
        return root;
    }

    public int getMemberCount() {
        return members.size();
    }

    public boolean isEmpty() {
        return root == null;
    }

    public Collection<FamilyMember> getAllMembers() {
        return Collections.unmodifiableCollection(
                members.values()
        );
    }

    public void clear() {
        root = null;
        members.clear();
    }
}
