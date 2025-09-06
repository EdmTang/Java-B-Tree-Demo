import javax.naming.OperationNotSupportedException;

public class test {
    public static void main(String ... args) throws OperationNotSupportedException{
        BTree<String> tree=new BTree<>(2);
        tree.add("hello there");
        tree.add("how are you");
        tree.add("general kenobi");
        tree.add("no need to aim");
        tree.add("Bad aim");
        tree.add("no one is perfect");
        tree.add("that is not real");
        tree.show();
        System.out.println(tree.find("that is not real"));

    }
}
