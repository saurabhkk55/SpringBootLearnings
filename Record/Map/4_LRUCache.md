To implement an LRU (Least Recently Used) Cache with a fixed size in Java, we use `LinkedHashMap`, not `HashMap`.

You're correct about passing the third parameter to the constructor. The third parameter, `accessOrder`, enables LRU ordering.

### 1. LinkedHashMap constructor

```
LinkedHashMap(int initialCapacity, float loadFactor, boolean accessOrder)
```

- initialCapacity: Initial capacity of the internal hash table (not the maximum cache size).
- loadFactor: Default is `0.75f`.
- accessOrder: `true` maintains entries based on access order (LRU); `false` maintains insertion order.

### 2. Implement fixed-size LRU Cache

```
import java.util.LinkedHashMap;
import java.util.Map;

public class LRUCache<K, V> extends LinkedHashMap<K, V> {

    private final int maxSize;

    public LRUCache(int maxSize) {
        super(maxSize, 0.75f, true);
        this.maxSize = maxSize;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maxSize;
    }

    public static void main(String[] args) {

        LRUCache<Integer, String> cache = new LRUCache<>(3);

        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");

        System.out.println(cache); // {1=A, 2=B, 3=C}

        cache.get(1); // Access 1, making it most recently used

        System.out.println(cache); // {2=B, 3=C, 1=A}

        cache.put(4, "D"); // Removes 2 (least recently used)

        System.out.println(cache); // {3=C, 1=A, 4=D}
    }
}
```

### 3. Important interview points

| Operation  | Time complexity |
| ---------- | --------------- |
| `put()`    | O(1) average    |
| `get()`    | O(1) average    |
| Remove LRU | O(1)            |

Important: `super(maxSize, 0.75f, true)` does not enforce a fixed cache size. The `removeEldestEntry()` method is responsible for automatically removing the least recently used entry when the cache exceeds `maxSize`.

Interview answer: We can implement a fixed-size LRU Cache using `LinkedHashMap` with `accessOrder=true` and override `removeEldestEntry()` to evict the least recently used entry when the cache exceeds its maximum size.

---

If we don't set `maxSize`, the `LinkedHashMap` will still maintain LRU access order, but it will not automatically remove the least recently used entry.

### Example

```
LinkedHashMap<Integer, String> cache =
        new LinkedHashMap<>(3, 0.75f, true);

cache.put(1, "A");
cache.put(2, "B");
cache.put(3, "C");

cache.get(1);

System.out.println(cache);
// {2=B, 3=C, 1=A}

cache.put(4, "D");

System.out.println(cache);
// {2=B, 3=C, 1=A, 4=D}
```

Notice that even though we specified `3` in the constructor, the map now contains 4 entries.

### Why?

```
new LinkedHashMap<>(3, 0.75f, true);
```

- `3` → Initial capacity, not maximum size.
- `0.75f` → Load factor.
- `true` → Maintains access order (least recently accessed to most recently accessed).

### What happens without maxSize?

| Feature                            | Behavior |
| ---------------------------------- | -------- |
| Access-order maintenance           | Yes      |
| Least recently used entry tracking | Yes      |
| Automatic LRU eviction             | No       |
| Fixed maximum size                 | No       |
| Automatic resizing                 | Yes      |

Interview takeaway: Setting `accessOrder=true` makes `LinkedHashMap` maintain LRU ordering, but it does not make it a fixed-size LRU cache.

To implement a fixed-size LRU cache, we must enforce a maximum size, typically by overriding `removeEldestEntry()`.

Without that restriction, `LinkedHashMap` continues growing as new entries are added, subject to available memory.
