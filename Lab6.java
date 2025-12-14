
import java.util.*;
import java.util.function.UnaryOperator;

/**
 * Laboratory work #6. Collections in Java
 *
 * <p>Record book: 14309476</p>
 * <p>C2 = n mod 2 = 0 -> Interface: List</p>
 * <p>C3 = n mod 3 = 1 -> Internal structure: Singly linked list</p>
 *
 * <p>Typed collection type: Toy (domain model from Lab #5).</p>
 */
public class Main {
    public static void main(String[] args) {
        // All initial data must be set here (per requirements).
        int n = 14309476;
        int C2 = n % 2;
        int C3 = n % 3;

        System.out.printf("n=%d -> C2=%d, C3=%d%n", n, C2, C3);
        System.out.println("Interface: " + (C2 == 0 ? "List" : "Set"));
        System.out.println("Internal structure: " + (C3 == 1 ? "Singly linked list" : (C3 == 0 ? "Array (15 + 30%)" : "Doubly linked list")));
        System.out.println();

        // Create several toys (Lab #5 domain).
        Toy t1 = new CarToy("Small car", 120.0, AgeGroup.TODDLER, 0.5, CarSize.SMALL);
        Toy t2 = new Doll("Classic doll", 250.0, AgeGroup.CHILD, 0.8);
        Toy t3 = new Ball("Football", 180.0, AgeGroup.CHILD, 0.6);
        Toy t4 = new CubeSet("Cube set", 200.0, AgeGroup.TODDLER, 1.0, 20);
        Toy t5 = new CarToy("Big car", 300.0, AgeGroup.CHILD, 1.2, CarSize.LARGE);

        // 3 constructors demonstration:
        MyToyList empty = new MyToyList();                     // empty
        MyToyList single = new MyToyList(t1);                  // one element
        MyToyList fromStd = new MyToyList(Arrays.asList(t2, t3, t4)); // from standard collection

        System.out.println("Empty list size: " + empty.size());
        System.out.println("Single list: " + single);
        System.out.println("From standard collection: " + fromStd);
        System.out.println();

        // Work with our custom List<Toy>
        MyToyList toys = new MyToyList(Arrays.asList(t1, t2, t3, t4, t5));
        System.out.println("Initial toys: " + toys);

        // add / add(index)
        toys.add(new Doll("Fashion doll", 270.0, AgeGroup.CHILD, 0.7));
        toys.add(2, new Ball("Basketball", 210.0, AgeGroup.TEEN, 0.65));
        System.out.println("After add(): " + toys);

        // get / set
        System.out.println("toys.get(3) = " + toys.get(3));
        toys.set(3, new CubeSet("Mini cubes", 90.0, AgeGroup.TODDLER, 0.3, 10));
        System.out.println("After set(3,...): " + toys);

        // remove(index) / remove(object)
        Toy removed = toys.remove(1);
        System.out.println("Removed by index(1): " + removed);
        toys.remove(t5);
        System.out.println("After remove(t5): " + toys);

        // contains / indexOf
        System.out.println("Contains t3? " + toys.contains(t3));
        System.out.println("Index of t3: " + toys.indexOf(t3));

        // sort via List API (replaceAll + sort)
        toys.sort(Comparator.comparingDouble(Toy::getPrice));
        System.out.println("Sorted by price: " + toys);

        // subList demo
        List<Toy> sub = toys.subList(0, Math.min(3, toys.size()));
        System.out.println("subList(0,3): " + sub);

        // iterator demo
        System.out.println("\nIterating:");
        for (Toy t : toys) {
            System.out.println(" - " + t);
        }

        System.out.println("\n[Execution Finished]");
    }
}

/** Age group for toys. */
enum AgeGroup { TODDLER, CHILD, TEEN }

/** Base class for Lab #5 domain (toys). */
abstract class Toy {
    protected final String name;
    protected final double price;
    protected final AgeGroup ageGroup;
    protected final double weight;

    protected Toy(String name, double price, AgeGroup ageGroup, double weight) {
        this.name = Objects.requireNonNull(name, "name");
        this.price = price;
        this.ageGroup = Objects.requireNonNull(ageGroup, "ageGroup");
        this.weight = weight;
    }

    public double getPrice() { return price; }
    public AgeGroup getAgeGroup() { return ageGroup; }
    public String getName() { return name; }
    public double getWeight() { return weight; }

    @Override
    public String toString() {
        return String.format("%s{name='%s', price=%.2f, ageGroup=%s, weight=%.2f}",
                getClass().getSimpleName(), name, price, ageGroup, weight);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Toy toy = (Toy) o;
        return Double.compare(toy.price, price) == 0
                && Double.compare(toy.weight, weight) == 0
                && Objects.equals(name, toy.name)
                && ageGroup == toy.ageGroup;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), name, price, ageGroup, weight);
    }
}

enum CarSize { SMALL, MEDIUM, LARGE }

final class CarToy extends Toy {
    private final CarSize size;

    public CarToy(String name, double price, AgeGroup ageGroup, double weight, CarSize size) {
        super(name, price, ageGroup, weight);
        this.size = Objects.requireNonNull(size, "size");
    }

    public CarSize getSize() { return size; }

    @Override
    public String toString() {
        return super.toString().replace("}", String.format(", size=%s}", size));
    }
}

final class Doll extends Toy {
    public Doll(String name, double price, AgeGroup ageGroup, double weight) {
        super(name, price, ageGroup, weight);
    }
}

final class Ball extends Toy {
    public Ball(String name, double price, AgeGroup ageGroup, double weight) {
        super(name, price, ageGroup, weight);
    }
}

final class CubeSet extends Toy {
    private final int cubesCount;

    public CubeSet(String name, double price, AgeGroup ageGroup, double weight, int cubesCount) {
        super(name, price, ageGroup, weight);
        if (cubesCount <= 0) throw new IllegalArgumentException("cubesCount must be > 0");
        this.cubesCount = cubesCount;
    }

    public int getCubesCount() { return cubesCount; }

    @Override
    public String toString() {
        return super.toString().replace("}", String.format(", cubes=%d}", cubesCount));
    }
}

/**
 * Custom typed collection (List) with singly linked list internal structure.
 *
 * <p>Implements all methods of {@link List}.</p>
 */
class MyToyList implements List<Toy> {
    private static final class Node {
        Toy value;
        Node next;
        Node(Toy value) { this.value = value; }
    }

    private Node head;
    private Node tail;
    private int size;

    /** Constructor #1: empty. */
    public MyToyList() {}

    /** Constructor #2: one object. */
    public MyToyList(Toy one) {
        add(Objects.requireNonNull(one, "one"));
    }

    /** Constructor #3: from standard collection. */
    public MyToyList(Collection<? extends Toy> src) {
        Objects.requireNonNull(src, "src");
        addAll(src);
    }

    // --------- helpers ---------
    private void rangeCheck(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index=" + index + ", size=" + size);
        }
    }

    private void rangeCheckForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("index=" + index + ", size=" + size);
        }
    }

    private Node nodeAt(int index) {
        Node cur = head;
        for (int i = 0; i < index; i++) cur = cur.next;
        return cur;
    }

    private void linkLast(Toy e) {
        Node n = new Node(e);
        if (tail == null) {
            head = tail = n;
        } else {
            tail.next = n;
            tail = n;
        }
        size++;
    }

    private void linkFirst(Toy e) {
        Node n = new Node(e);
        n.next = head;
        head = n;
        if (tail == null) tail = n;
        size++;
    }

    private Toy unlinkFirst() {
        if (head == null) throw new NoSuchElementException();
        Toy v = head.value;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return v;
    }

    private Toy unlinkAt(int index) {
        if (index == 0) return unlinkFirst();
        Node prev = nodeAt(index - 1);
        Node cur = prev.next;
        Toy v = cur.value;
        prev.next = cur.next;
        if (cur == tail) tail = prev;
        size--;
        return v;
    }

    // --------- List interface ---------
    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }

    @Override public boolean contains(Object o) { return indexOf(o) >= 0; }

    @Override
    public Iterator<Toy> iterator() {
        return new Iterator<>() {
            private Node cur = head;
            private Toy lastReturned = null;

            @Override public boolean hasNext() { return cur != null; }

            @Override public Toy next() {
                if (cur == null) throw new NoSuchElementException();
                lastReturned = cur.value;
                cur = cur.next;
                return lastReturned;
            }

            @Override public void remove() {
                if (lastReturned == null) throw new IllegalStateException();
                MyToyList.this.remove(lastReturned);
                lastReturned = null;
            }
        };
    }

    @Override public Object[] toArray() {
        Object[] a = new Object[size];
        int i = 0;
        for (Toy t : this) a[i++] = t;
        return a;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Objects.requireNonNull(a, "a");
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int i = 0;
        for (Toy t : this) a[i++] = (T) t;
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override public boolean add(Toy toy) {
        linkLast(Objects.requireNonNull(toy, "toy"));
        return true;
    }

    @Override public boolean remove(Object o) {
        Node prev = null;
        Node cur = head;
        while (cur != null) {
            if (Objects.equals(cur.value, o)) {
                if (prev == null) {
                    unlinkFirst();
                } else {
                    prev.next = cur.next;
                    if (cur == tail) tail = prev;
                    size--;
                }
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    @Override public boolean containsAll(Collection<?> c) {
        Objects.requireNonNull(c, "c");
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    @Override public boolean addAll(Collection<? extends Toy> c) {
        Objects.requireNonNull(c, "c");
        boolean changed = false;
        for (Toy t : c) {
            add(t);
            changed = true;
        }
        return changed;
    }

    @Override public boolean addAll(int index, Collection<? extends Toy> c) {
        Objects.requireNonNull(c, "c");
        rangeCheckForAdd(index);
        if (c.isEmpty()) return false;

        int i = index;
        for (Toy t : c) {
            add(i++, t);
        }
        return true;
    }

    @Override public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c, "c");
        boolean changed = false;
        for (Object x : c) {
            while (remove(x)) changed = true;
        }
        return changed;
    }

    @Override public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c, "c");
        boolean changed = false;
        Node prev = null;
        Node cur = head;
        while (cur != null) {
            if (!c.contains(cur.value)) {
                changed = true;
                if (prev == null) {
                    head = cur.next;
                    size--;
                    cur = head;
                    continue;
                } else {
                    prev.next = cur.next;
                    if (cur == tail) tail = prev;
                    size--;
                    cur = prev.next;
                    continue;
                }
            }
            prev = cur;
            cur = cur.next;
        }
        if (head == null) tail = null;
        return changed;
    }

    @Override public void clear() {
        head = tail = null;
        size = 0;
    }

    @Override public Toy get(int index) {
        rangeCheck(index);
        return nodeAt(index).value;
    }

    @Override public Toy set(int index, Toy element) {
        rangeCheck(index);
        Objects.requireNonNull(element, "element");
        Node n = nodeAt(index);
        Toy old = n.value;
        n.value = element;
        return old;
    }

    @Override public void add(int index, Toy element) {
        Objects.requireNonNull(element, "element");
        rangeCheckForAdd(index);
        if (index == size) {
            linkLast(element);
        } else if (index == 0) {
            linkFirst(element);
        } else {
            Node prev = nodeAt(index - 1);
            Node n = new Node(element);
            n.next = prev.next;
            prev.next = n;
            size++;
        }
    }

    @Override public Toy remove(int index) {
        rangeCheck(index);
        return unlinkAt(index);
    }

    @Override public int indexOf(Object o) {
        int i = 0;
        for (Toy t : this) {
            if (Objects.equals(t, o)) return i;
            i++;
        }
        return -1;
    }

    @Override public int lastIndexOf(Object o) {
        int idx = -1;
        int i = 0;
        for (Toy t : this) {
            if (Objects.equals(t, o)) idx = i;
            i++;
        }
        return idx;
    }

    @Override public ListIterator<Toy> listIterator() { return listIterator(0); }

    @Override
    public ListIterator<Toy> listIterator(int index) {
        rangeCheckForAdd(index);
        return new ListIterator<>() {
            private int cursor = index;
            private int lastRet = -1;

            @Override public boolean hasNext() { return cursor < size(); }

            @Override public Toy next() {
                if (!hasNext()) throw new NoSuchElementException();
                lastRet = cursor;
                return get(cursor++);
            }

            @Override public boolean hasPrevious() { return cursor > 0; }

            @Override public Toy previous() {
                if (!hasPrevious()) throw new NoSuchElementException();
                lastRet = --cursor;
                return get(cursor);
            }

            @Override public int nextIndex() { return cursor; }
            @Override public int previousIndex() { return cursor - 1; }

            @Override public void remove() {
                if (lastRet < 0) throw new IllegalStateException();
                MyToyList.this.remove(lastRet);
                if (lastRet < cursor) cursor--;
                lastRet = -1;
            }

            @Override public void set(Toy e) {
                if (lastRet < 0) throw new IllegalStateException();
                MyToyList.this.set(lastRet, e);
            }

            @Override public void add(Toy e) {
                MyToyList.this.add(cursor++, e);
                lastRet = -1;
            }
        };
    }

    @Override
    public List<Toy> subList(int fromIndex, int toIndex) {
        if (fromIndex < 0 || toIndex > size || fromIndex > toIndex) {
            throw new IndexOutOfBoundsException("from=" + fromIndex + ", to=" + toIndex + ", size=" + size);
        }
        MyToyList res = new MyToyList();
        for (int i = fromIndex; i < toIndex; i++) res.add(get(i));
        return res;
    }

    @Override
    public void replaceAll(UnaryOperator<Toy> operator) {
        Objects.requireNonNull(operator, "operator");
        for (int i = 0; i < size; i++) set(i, operator.apply(get(i)));
    }

    @Override
    public void sort(Comparator<? super Toy> c) {
        Objects.requireNonNull(c, "c");
        Object[] arr = toArray();
        Arrays.sort(arr, (o1, o2) -> c.compare((Toy) o1, (Toy) o2));
        clear();
        for (Object o : arr) add((Toy) o);
    }

    @Override public Spliterator<Toy> spliterator() {
        return Spliterators.spliterator(iterator(), size, Spliterator.ORDERED);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof List<?> other)) return false;
        if (other.size() != this.size) return false;
        Iterator<Toy> it1 = this.iterator();
        Iterator<?> it2 = other.iterator();
        while (it1.hasNext() && it2.hasNext()) {
            if (!Objects.equals(it1.next(), it2.next())) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hashCode = 1;
        for (Toy e : this) hashCode = 31 * hashCode + (e == null ? 0 : e.hashCode());
        return hashCode;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("MyToyList[");
        Iterator<Toy> it = iterator();
        while (it.hasNext()) {
            sb.append(it.next());
            if (it.hasNext()) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }
}
