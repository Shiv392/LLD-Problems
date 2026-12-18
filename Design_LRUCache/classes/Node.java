package Design_LRUCache.classes;

public class Node {
    private int key;
    private int value;
    private Node next;
    private Node prev;

    public Node(int key, int value){
        this.key = key;
        this.value = value;
        this.next = null;
        this.prev = null;
    }

    public void setValue(int value){
        this.value = value;
    }
    public void setPrev(Node prev){
        this.prev = prev;
    }
    public void setNext(Node next){
        this.next = next;
    }

    public int getKey(){
        return key;
    }
    public int getValue(){
        return value;
    }

    public Node getNext(){
        return next;
    }
    public Node getPrev(){
        return prev;
    }
}
