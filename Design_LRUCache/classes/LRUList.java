package Design_LRUCache.classes;

public class LRUList {
    private Node head;
    private Node tail;

    public LRUList(){
        this.head = null;
        this.tail = null;
    }

    public void addAtLast(Node newNode){
        if(this.head == null){
            newNode.setPrev(null);
            newNode.setNext(null);
            this.head = newNode;
            this.tail = newNode;
        }
        else{
            this.tail.setNext(newNode);
            newNode.setPrev(this.tail);
            newNode.setNext(null);
            this.tail = newNode;
        }
    }

    public void updateLRU(Node node){
        if(this.tail == node) return; //already most recent usee

        //remove from current position
        if(this.head == node){
            this.head = node.getNext();
            this.head.setPrev(null);
        }
        else{
            Node prev = node.getPrev();
            Node next = node.getNext();
            prev.setNext(next);
            next.setPrev(prev);
        }

        //add at last
        addAtLast(node);
    }

    public Node evict(){
        Node lru = this.head;
        Node next = this.head.getNext();
        this.head = next;

        if(this.head!=null){
            this.head.setPrev(null);
        }
        else this.tail = null;

        //clear pointers of removed nodes
        lru.setNext(null);
        lru.setPrev(null);
        return lru;
    }
}
