
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FamilyMember {

    private final int memberId;
    private String name;
    private FamilyMember parent;
    private final List<FamilyMember> children;

    public FamilyMember(int memberId, String name) {
        this.memberId = memberId;
        this.name = name;
        this.parent = null;
        this.children = new ArrayList<>();
    }

    public int getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public FamilyMember getParent() {
        return parent;
    }

    public List<FamilyMember> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public void setName(String name) {
        this.name = name;
    }

    void addChild(FamilyMember child) {
        children.add(child);
        child.parent = this;
    }

    @Override
    public String toString() {
        return name + " (ID: " + memberId + ")";
    }
}
