import java.util.ArrayList;


public class NodeAndIndex<E> {
    ArrayList<E> arr;
    Integer valueIndex;

    public NodeAndIndex(){
        arr=new ArrayList<>();
    }
    public String toString(){
        String build="<";
        build+=this.arr.toString();
        build+=", ";
        build+=valueIndex.toString()+">";
        return build;
    }
}
