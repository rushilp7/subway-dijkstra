import java.util.*;

/**
 * @param <V>   {@inheritDoc}
 * @param <Key> {@inheritDoc}
 */
public class BinaryMinHeapImpl<Key extends Comparable<Key>, V> implements BinaryMinHeap<Key, V> {

    ArrayList<Entry<Key, V>> elems; //Each Entry is of type (Frequency, Node)
    HashMap<V, Integer> map; //Maps node (V) to its index in the heap
    //

    public BinaryMinHeapImpl() {
        elems = new ArrayList<>();
        elems.add(new Entry<>(null, null));
        map = new HashMap<>();
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return elems.size() - 1;
    }

    @Override
    public boolean isEmpty() {
        return elems.size() < 2;
    }

    Integer getParentIndex(V value) {
        int index = map.get(value);
        if (index < 2) {
            return null;
        }
        return (index / 2);
    }


    Integer getLeftChildIndex(int i) {
        return i * 2;
    }

    Integer getRightChildIndex(int i) {
        return i * 2 + 1;
    }


    V getParentValue(V value) {
        Integer i = getParentIndex(value);
        if (i == null) {
            return null;
        }
        return elems.get(i).getValue();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsValue(V value) {
        return map.containsKey(value);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void add(Key key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Key is null");
        }
        if (map.containsKey(value)) {
            throw new IllegalArgumentException("Value already exists on the heap");
        }

        map.put(value, map.size() + 1);
        elems.add(new Entry<>(key, value));
        decreaseKey(value, key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void decreaseKey(V value, Key newKey) {
        if (newKey == null) {
            throw new IllegalArgumentException("Key is null");
        }
        if (!containsValue(value)) {
            throw new NoSuchElementException("Value does not belong to heap");
        }
        int currIndex = map.get(value);
        Key currKey = elems.get(currIndex).getKey();

        V parentValue = getParentValue(value);
        elems.remove(currIndex);
        elems.add(currIndex, new Entry<>(newKey, value));

        if (newKey.compareTo(currKey) > 0) {
            throw new IllegalArgumentException("New key is greater than the current key");
        }
        if (parentValue != null) {
            int pIndex = map.get(parentValue);
            Key pKey = elems.get(pIndex).getKey();



            while (currIndex > 1 && pKey.compareTo(newKey) > 0) {
                swap(currIndex, pIndex);
                currIndex = pIndex;
                parentValue = getParentValue(value);
                if (parentValue != null) {
                    pIndex = map.get(parentValue);
                    pKey = elems.get(pIndex).getKey();
                } else {
                    break;
                }
            }
        }
    }

    void swap(int x, int y) {
        Entry<Key, V> xElem = elems.get(x);
        Entry<Key, V> yElem = elems.get(y);
        elems.set(x, yElem);
        elems.set(y, xElem);
        V xOnMap = xElem.getValue();
        V yOnMap = yElem.getValue();
        map.put(xOnMap, y);
        map.put(yOnMap, x);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Entry<Key, V> peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap empty");
        }
        return elems.get(1);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Entry<Key, V> extractMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap empty");
        }
        Entry<Key, V> min = elems.get(1);
        swap(1, elems.size() - 1);
        elems.remove(elems.size() - 1);
        map.remove(min.getValue());
        if (size() >= 1) {
            minHeapify(1);
        }
        return min;

    }

    void minHeapify(int i) {
        int lIndex = getLeftChildIndex(i);
        int rIndex = getRightChildIndex(i);
        Key thisKey = elems.get(i).getKey();
        Key lKey = null;
        Key rKey = null;
        if (elems.size() > lIndex) {
            lKey = elems.get(lIndex).getKey();
        }
        if (elems.size() > rIndex) {
            rKey = elems.get(rIndex).getKey();
        }
        int smallestIndex = i;
        if (lKey != null && lKey.compareTo(thisKey) < 0) {
            smallestIndex = lIndex;
        }
        Key smallestKey = elems.get(smallestIndex).getKey();
        if (rKey != null && rKey.compareTo(smallestKey) < 0) {
            smallestIndex = rIndex;
        }
        if (smallestIndex != i) {
            swap(smallestIndex, i);
            minHeapify(smallestIndex);
        }

    }
    /**
     * {@inheritDoc}
     */
    @Override
    public Set<V> values() {
        Set<V> values = new HashSet<>();
        for (int i = 1; i < elems.size(); i++) {
            values.add(elems.get(i).getValue());
        }
        return values;
    }



}