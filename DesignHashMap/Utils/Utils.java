package DesignHashMap.Utils;

public class Utils {
    
    public int getHash(String key){
        return key.hashCode();
    }

    public int calculateIndex(String key, int capacity){
        int hashCode = getHash(key);
        return Math.floorMod(hashCode, capacity);
    }
}
