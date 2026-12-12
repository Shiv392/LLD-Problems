package DesignHashMap;

import DesignHashMap.Classes.CustomHashMap;

public class Main {
    void main() {
        CustomHashMap map = new CustomHashMap();

        IO.println("Size of the map......."+map.getSize());

        //insert one key and value
        map.put("name", "Shiv Soni");
        map.put("city", "Raipur");
        map.put("age", "26");

        IO.println("Size of the map......."+map.getSize());

    }
}
