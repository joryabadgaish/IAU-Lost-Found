package com.example.iaulostfound;

import java.util.ArrayList;
import java.util.List;

public final class CollectionPoint {

    public final String name;
    public final String building;
    public final String instructions;
    public final double latitude;
    public final double longitude;
    public final boolean example;

    public CollectionPoint(String name, String building, String instructions,
                           double latitude, double longitude, boolean example) {
        this.name = name;
        this.building = building;
        this.instructions = instructions;
        this.latitude = latitude;
        this.longitude = longitude;
        this.example = example;
    }


    public static List<CollectionPoint> samples() {
        List<CollectionPoint> list = new ArrayList<>();
        list.add(new CollectionPoint("Library - Front Desk", "Library",
                "Hand in found items at the front desk. Bring your university ID to claim an item.",
                26.3575, 50.1785, true));
        list.add(new CollectionPoint("Student Center - Information Desk", "Student Center",
                "Ask the information desk staff. Items are kept for a limited time.",
                26.3556, 50.1765, true));
        list.add(new CollectionPoint("College Reception", "College of Computer Science and IT",
                "Leave the item with the reception and describe where you found it.",
                26.3570, 50.1760, true));
        return list;
    }
}
