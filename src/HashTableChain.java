import java.util.*;

/**
 * HashTableChain class implementing the Map interface using chaining for collision resolution.
 *
 * @param <K> the type of keys maintained by this map
 * @param <V> the type of mapped values
 */
public class HashTableChain<K, V> implements Map<K, V> {
    private static class Entry<K, V> { //Entry subclass to create entries for the HashTable
        private final K key;
        private V value;

        /* Entry() - This is the constructor for the Entry subclass
         *
         * @param key - the key that is assigned to this Entry object
         * @param value - the value that is being assigned to this Entry object
         */
        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        // Getters, setters, and possibly equals() and hashCode(), depending on your implementation

        //GETTERS
        /* getKey - Returns the key of a specific Entry object
         *
         * @return returns the key of the specific object
         */
        private K getKey(){
            return this.key;
        }

        /* getValue - Returns the value of a specific Entry object
         *
         * @return - returns the value of the object
         */
        private V getValue(){
            return this.value;
        }

        //SETTERS
        // No setter for key because it is a final

        /* setValue - assigns the value of a specific
         *
         * @param value2 - The new value being assigned
         * @return - returns the old value that was replaced
         */
        public V setValue(V value2){
            V oldValue = value;
            value = value2;
            return oldValue;
        }
    }

    //VARIABLES
    private LinkedList<Entry<K, V>>[] table; //Establishes a table of linkedlists
    private int size; //is number of keys

    private static final int DEFAULT_CAPACITY = 10;
    private static final double LOAD_THRESHOLD = 1.0;

    /* HashTableChain - This method is the constructor for this class, creating a new table and starting size
     *
     */
    public HashTableChain() {
        table = new LinkedList[DEFAULT_CAPACITY];
        size = 0;
    }

    /* size - this method returns the indicated size of a table
     *
     * @return - returns the size value of the table
     */
    @Override
    public int size() {
        return size;
    }

    /* isEmpty - This method checks to see if a table or list is empty and returns the boolean results
     *
     * @return - returns true or false depending on if the size of the table indicates if it is empty or not. true if size = 0, false if size > 0
     */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /* containsKey - This method checks if a specific entry has a specific key and will return true or false depending on if it does.
     *
     * @param key - This is the provided key that the method will check to see if the table contains.
     * @result - if the table or entries do contain this key, it will return true. If the method is unable to find any matching keys, it will return false.
     */
    @Override
    public boolean containsKey(Object key) {
        int index = key.hashCode() % table.length;

        if (index < 0 ){
            index += table.length; //fixes index value if negative
        }
        if (table[index] == null){
            return false; //Indicates that this key it is looking for is not contained in the table.
        }

        for(Entry<K,V> nextItem : table[index]) { //progresses through the list at table[index] to search for the key
            if (nextItem.getKey().equals(key)){ //if the key in the list is the same as the one being searched for, return true
                return true;
            }
        }

        return false; // If the code progresses to here, it is for sure not in the table
    }

    /* containsValue - used to check if a value matches a specific value in the lists in the table
     *
     * @param value - the value being checked for in the table
     * @return - returns true if the value provided matches a value found in the table, progresses to and returns false if it cannot find anything that matches.
     */
    @Override
    public boolean containsValue(Object value) {
        for(LinkedList<Entry<K,V>> list : table){ //goes through all the lists in the table
            if (list != null) { //if the list contains something, proceed
                for(Entry<K,V> entry : list){ //for each entry in the list
                    if((value == null && entry.getValue() == null) || (value != null && value.equals(entry.getValue()))){ //If the provided value is true and the value at the specified entry is also null, return true. OR, if the value is not null and the value equals a value in the list, return true.
                        return true;
                    }
                }
            }
        }

        return false; //Will progress here and return if the whole table is searched through and a matching value cannot be found
    }

    /* get - method for getting the key for the HashTableChain class.
     *
     * @param key - The key that is being searched for in the table
     * @return - Either returns null if it cannot find the key, or returns the value of the key when found.
     */
    @Override
    public V get(Object key) {
        int index = key.hashCode() % table.length;

        if (index < 0 ){
            index += table.length; //fixes index value if negative
        }
        if (table[index] == null){
            return null; //Indicates that this key it is looking for is not present in the table.
        }

        for(Entry<K,V> nextItem : table[index]) { //progresses through the list at table[index] to search for the key
            if (nextItem.getKey().equals(key)){ //if the keys match, return the value of the found object
                return nextItem.getValue();
            }
        }
        return null; //If this is reached, then the key is for sure not in the table.
    }

    /*
    /* put - This method is a method that allows you to assign new values to objects in the linked list
     *
     * @param key - this is the key that the method looks for to replace its value
     * @param value - this is the new value for this key that the method will replace.
     * @return - Returns the old value at this key if it is able to find it and replace it. If not, it returns null.
     */
    @Override
    public V put(K key, V value) {
        int index = key.hashCode() % table.length;

        if (index < 0 ){
            index += table.length; //fixes index value if negative
        }
        if (table[index] == null){
            table[index] = new LinkedList<>(); //If it cannot find the index, it will create a new linkedlist in the table at the index
        }

        for(Entry<K,V> nextItem : table[index]){ //progresses through the list at table[index] to search for the key
            if (nextItem.getKey().equals(key)){
                V oldValue = nextItem.getValue(); //assigns old value to a new value obj
                nextItem.setValue(value); //replaces the old value

                return oldValue; //returns old value
            }
        }

        //If they key is NOT in the table
        table[index].addFirst(new Entry<>(key, value));
        size++; //updates the size of the table
        if (size > LOAD_THRESHOLD * table.length){
            rehash(); //if the table is too small, it will rehash and expand the table to fit
        }
        return null; // If this is reached, the key is not in the table for sure.
    }

    /* remove - This method acts as a remove method, allowing for an entry to be completely removed and for the map to update its size.
     *
     * @return - if the removal of an entry is successful, it will return the value of the method that was removed. If it cannot find it or remove it, it will return null.
     */
    @Override
    public V remove(Object key) {
        int index = key.hashCode() % table.length;

        if (index < 0 ){
            index += table.length; //fixes index value if negative
        }
        if (table[index] == null){
            return null; //Indicates that this key it is looking for is not present in the table.
        }

        Iterator<Entry<K,V>> iterator = table[index].iterator(); //Need to use iterator for accessing the .remove() method and to remove it while accessing it. Had to consult documentation and old module slides.

        while (iterator.hasNext()) {
            Entry<K,V> nextItem = iterator.next(); //indicates the next item using the iterator

            if(nextItem.getKey().equals(key)) { //if the entry's key matches the key provided,
                V oldValue = nextItem.value; //assigns the value of the key that it is going to remove
                iterator.remove(); //uses iterator to remove the entry as it is accessed
                size--; //sizes down the table number so that it accounts for the removed entry
                return oldValue; //returns the value of the key removed
            }
        }
        return null; //If it cannot find or remove, it will return null
    }

    /* putAll - This method extends the map method to comb through an entire table/map and then use the entrySet method to assign all of the entries to a new map
     *
     */
    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        for(Map.Entry<? extends K, ? extends V> entry : m.entrySet()) { //Combs through all entries in a specific map, using the entrySet method to help with the mapping
            put(entry.getKey(), entry.getValue()); //creates and assigns new entries to the new map
        }
    }

    /* clear - This method loops through the whole table, wiping out each list and clearing them by assigning null values.
     *
     */
    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++){ //progresses through the whole table until it reaches the end
            table[i] = null; //assigns the entry 'value' to be null
        }
        size = 0; //updates the size after the table is cleared
    }

    /* keySet - This method combs through all of the lists in the table and then compiles them all into a new HashSet
     *
     * @return - returns all of the keys in a HashSet
     */
    @Override
    public Set<K> keySet() {
        Set<K> keySet = new HashSet<>(); //Declares a new keySet HashSet to add the keys to

        for(LinkedList<Entry<K,V>> list : table) { //for every list in the table. Progresses through each list in the table.
            if (list != null){ //If the list isn't empty
                for (Entry<K,V> entry : list){ //for each entry in each list
                    keySet.add(entry.getKey()); //grab the key from each entry and add it to the HashSet
                }
            }
        }
        return keySet; //Returns the HashSet of all of the keys contained in the map
    }

    /* values - This method returns a collection of the values that are contained in all of the entries in the table/map.
     *
     * @return - returns all of the compiled values in a list
     */
    @Override
    public Collection<V> values() {
        Collection<V> values = new ArrayList<>(); //declares an arraylist because arraylists will automatically extend when they reach their max and it is an extension of a collection

        for(LinkedList<Entry<K,V>> list : table) { //progresses through the whole table, checking each list in the table
            if (list != null){ //if the list contains entries
                for (Entry<K,V> entry : list){ //progresses through each list, checking each entry in the list
                    values.add(entry.getValue()); //adds the value from the specified entry into the arraylist
                }
            }
        }

        return values; //Once everything has been checked and compiled, it will return the full list
    }

    /* entrySet() - This map compiles all of the entries in the map into a Set
     *
     * @return - Returns a Set full of the entries from the specified map.
     */
    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        Set<Map.Entry<K,V>> set = new HashSet<>(); //Creates a new HashSet to store all the maps

        for (LinkedList<Entry<K,V>> list : table) { //for every list in the table
            if (list != null) { //if the list contains objects
                for (Entry<K,V> entry : list){ //for every entry in the list,
                    set.add(new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue())); //Had to look up the oracle documentation for this one to get it to work. Looked on the Map.Entry page. Adds a new entry map to the set for each entry in the list
                }
            }
        }

        return set; //Returns the set full of maps
    }


    /* rehash - expands the table when the loadfactor is bigger than the loadthreshold. The size of the table will be doubled +1.
     *
     */
    private void rehash(){
        LinkedList<Entry<K,V>>[] oldTable = table; //saves a reference to the old table it is pulling from
        table = new LinkedList[2 * oldTable.length + 1]; //Doubles the size of the table and adds one

        size = 0; //resetting the size so that it can properly track the new size when all of the entries are inserted

        for (LinkedList<Entry<K,V>> list : oldTable){ //for all of the lists in the old table
            if (list != null) { //if the list contains values
                for(Entry<K,V> entry : list) { //for every entry in the list
                    put(entry.getKey(), entry.getValue()); //uses the put method to assign new entries to the new list.
                }
            }
        }
    }

    /* equals - this method is an implementation of equals designed for Maps specifically. It compares the entries in the maps using their keys and values
     *
     * @param object - This is the provided object that the original map will be compared to
     * @return - returns false if they do not match, returns true if they do
     */
    @Override
    public boolean equals(Object object) { //Needed to be added otherwise the tests will not pass
        Map<K,V> other = (Map<K, V>) object; //Declares the objects as maps, because the class implements Map

        for (Map.Entry<K,V> entry : this.entrySet()){ //For all entries in this entry set that is being compared
            K key = entry.getKey(); //get the key
            V value = entry.getValue(); //get the value

            if((Objects.equals(value, other.get(key)) == false)){ //if the values don't match at the same key values as well, then return false
                return false;
            }
        }
        return true; //if nothing is found to be mismatched, return true
    }

    /* hashCode - This method is used to calculate the hashCode value of an entryset or map
     *
     * @return - returns the hashCode of the specified entrySet
     */
    @Override
    public int hashCode(){
        int hashCode = 0; //resets the hashcode to zero
        for (Map.Entry<K,V> entry : entrySet()) { //for every entry in the entryset
            hashCode += entry.hashCode(); //calculates the hashcode of each entry by using the .hashCode on them and adding it to the hashcode value.
        }

        return hashCode; //returns the hashcode value
    }
}