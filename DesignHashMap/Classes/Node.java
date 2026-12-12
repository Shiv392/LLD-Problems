package DesignHashMap.Classes;

import java.util.Objects;

public class Node {
    private String key;
    private String value;
    private Node next;

    public Node(){}

    public Node(String _key, String _value){
        this.key = _key;
        this.value = _value;
        this.next = null;
    }

    public Node(String _key, String _value, Node _node){
        this.key = _key;
        this.value = _value;
        this.next = _node;
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(o == null || o.getClass()!=getClass()) return false;
        Node node = (Node) o;

        return key == node.key && Objects.equals(value, node.value);
    }

    @Override
    public int hashCode(){
        return Objects.hash(key, value);
    }

    public Node getNext(){
        return next;
    }

    public String getKey(){
        return key;
    }

    public String getValue(){
        return value;
    }

    public void setValue(String _value){
        this.value = _value;
    }

    public void setNext(Node _next){
        this.next = _next;
    }
}
