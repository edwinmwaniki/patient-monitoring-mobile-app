package com.example.hbc;

import java.util.HashMap;

interface DataManager {
    void saveData(HashMap<String, String> data);
    HashMap<String, String> getData();
}
