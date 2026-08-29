package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.HashMap;
import java.util.Map;

public class RiderService {

    private final Map<String, Rider> riders = new HashMap<>();

    public Rider register(String name, double locationX, double locationY) {
        String id = IdGenerator.generate("RIDER");
        Rider rider = new Rider(id, name, locationX, locationY);
        riders.put(id, rider);
        return rider;
    }

    public Rider getById(String id) {
        return riders.get(id);
    }
}
