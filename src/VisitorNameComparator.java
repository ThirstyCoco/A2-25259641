import java.util.Comparator;

/*
   Orders visitors by name, and by age when two visitors share the same name.
   This is a second ordering that lives outside Visitor, so the natural order
   defined by compareTo is left untouched.
*/
public class VisitorNameComparator implements Comparator<Visitor> {

    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = first.getName().compareTo(second.getName());
        if (byName != 0) {
            return byName;
        }
        return Integer.compare(first.getAge(), second.getAge());
    }
}
