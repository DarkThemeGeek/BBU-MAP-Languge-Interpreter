package interpreter.model.adt;


import interpreter.exceptions.MyException;
import interpreter.exceptions.NotAKeyException;

import java.util.Dictionary;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class MyDictionary<TKey,TValue> implements  IDictionary<TKey,TValue>{
    private Map<TKey,TValue> map;

    public MyDictionary (){
        map=new HashMap<>();
    }

    @Override
    public synchronized Map<TKey, TValue> getMap() {
        return map;
    }

    @Override
    public synchronized TValue get(TKey key) throws MyException {
        if (!map.containsKey(key)) {
            throw new NotAKeyException("Wrong key"+key);
        }
        return map.get(key);
    }

    @Override
    public synchronized void  add(TKey key, TValue value) {
            map.put(key,value);
    }

    @Override
    public synchronized boolean  containsKey(TKey key) {
        return map.containsKey(key);
    }

    @Override
    public synchronized void remove(TKey key) {
        map.remove(key);
    }

    @Override
    public synchronized int size() {
        return map.size();
    }

    @Override
    public synchronized boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public synchronized IDictionary<TKey,TValue> copy() {
        IDictionary<TKey, TValue> newDict = new MyDictionary<>();
        for (TKey key : map.keySet()) {
            newDict.add(key, map.get(key));
        }
        return newDict;
    }

    @Override
    public synchronized Set<TKey> keySet() {
        return map.keySet();
    }

    @Override
    public  synchronized Map<TKey, TValue> toMap() {
      return Map.copyOf(map);
    }

    @Override
    public synchronized String toString() {
        return map.toString();
    }
}
