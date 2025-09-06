import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Queue;

import javax.naming.OperationNotSupportedException;

class BTree<E extends Comparable<E>>{

    
    public int min;
    public Node root;

    class Node{
        private boolean leaf;
        private ArrayList<E> values;
        private ArrayList<Node> children;


        public Node(){
            this.leaf=true;

            this.values=new ArrayList<>(2*min-1);
            this.children=new ArrayList<>(2*min);
        }

        public String toString(){
            String result="[";
            for(E e: this.values){
                result+=e.toString()+", ";
            }
            result.trim();
            result+="]";
            return result;
        }
        private void add(E x){
            for(int i=0;i<values.size();i++){
                if(x.compareTo(values.get(i)) < 0){
                    values.add(i,x);
                    return;
                }
                else if(x.compareTo(values.get(i)) == 0){
                    return;
                }
            }
            values.add(x);
        }
    }

    public BTree(int minimumDegree){
        if(minimumDegree<1)
            throw new IllegalArgumentException("Min Degree Less than 1");
        this.min=minimumDegree;
        this.root=new Node();
    }
    /**
    * Search for the specified element in this B-tree. If the element is found, return
    * the node where it is located along with the index of the element in the contents
    * of that node.
    *
    * @param element The specified element being searched in this B-tree.
    * @return A {@link NodeAndIndex} instance, containing the node where the element was
    * found and its index in the node’s contents. If the element was not found in this
    * tree, <code>null</code> is returned.
    */
    public NodeAndIndex<E> find(E element){
        NodeAndIndex<E> coords=new NodeAndIndex<>();
        boolean found=false;
        Node it=this.root;
        boolean jump=false;

        while(!found){
            jump=false;
            for(int i=0;i< it.values.size();i++){//checks if element is less than value, if so, the same index but in the children array will become the new 'it' node
                if(element.compareTo(it.values.get(i)) < 0){
                    it=it.children.get(i);
                    jump=true;
                    break;
                }
                
                else if(element.compareTo(it.values.get(i)) == 0){
                    coords.arr=it.values;
                    coords.valueIndex=i;
                    return coords;
                }
                
            }
            if(element.compareTo(it.values.get(it.values.size()-1)) > 0 && !jump){
                if(it.leaf){
                    coords.valueIndex=-1;
                    return coords;
                }
                it=it.children.get(it.children.size()-1);
                    
            }
        }
        return coords;
    }
    /**
    * Adds the specified element to this B-tree. If the B-tree already contains this
    * element, this operation has no effect on the tree (i.e., it silently ignores
    * attempts to add duplicates).
    *
    * @param element The element to be added to this B-tree.
    * @throws OperationNotSupportedException If the add operation results in a call to add
    * the element to a non-full node while the node
    * is actually full.
    */
    public void add(E element) throws OperationNotSupportedException{
        Node parent=new Node();
        Node it=this.root;
        int index=0;//index of the it node in the parent node
        boolean flag=false;

        if(it.values.size()>=2*min-1/*if node is full call splitNode */){
                splitNode(it,parent,0);
                it=this.root;
        }
        while(!it.leaf){//iterates until node is a leaf, checks for duplicates and full nodes only on non leaf nodes
            flag=false;
            if(it.values.size()>=2*min-1/*if node is full call splitNode */){
                splitNode(it,parent,index);
                parent=null;
                it=this.root;
            }
            for(int i=0;i< it.values.size();i++){//checks if element is less than value, if so, the same index but in the children array will become the new 'it' node
                if(element.compareTo(it.values.get(i)) < 0){
                    parent=it;
                    it=it.children.get(i);
                    index=i;
                    flag=true;
                    break;
                }
                
                else if(element.compareTo(it.values.get(i)) == 0)//Terminates program if there is duplicate found
                    return;
                
            }
            if(element.compareTo(it.values.get(it.values.size()-1)) > 0 && !flag){//makes sure that the element detected is the greatest element
                parent=it;
                index=it.children.size()-1;
                it=it.children.get(it.children.size()-1);
                    
            }
                
        }
        if(it.values.size()>=2*min-1/*if leaf node is full call splitNode */){
                splitNode(it,parent,index);
                it=parent;//goes back to parent and starts checking through the parent values
                for(int i=0;i< it.values.size();i++){//checks if element is less than value, if so, the same index but in the children array will become the new 'it' node
                    if(element.compareTo(it.values.get(i)) < 0){
                        it=it.children.get(i);
                        break;
                    }
                else if(element.compareTo(it.values.get(i)) == 0)//Terminates program if there is duplicate found
                    return;
                
            }
            if(element.compareTo(it.values.get(it.values.size()-1)) > 0){//makes sure that if the detected element is less than the value, we don't do this if statement
                parent=it;
                it=it.children.get(it.children.size()-1);   
            }
        }
        it.add(element);


    }
private void splitNode(Node curr, Node p, int index){// to do
    Node ascend=new Node();
    Node less=new Node();
    Node more=new Node();
    if(p.values.isEmpty()){// if parent node holds no values, it is null, also means if the current node is a root
        ascend.values.add(curr.values.get(curr.values.size()/2));
//curr's middle node gets popped into its parent node, if root then new root node created
//curr's left most values to less node, curr's right most values to more node
//curr's children, left most children goes into the 'less' children node, right most children into the 'more' children node
        for(int i=0;i<curr.values.size()/2;i++){//distributing curr's values
            less.values.add(curr.values.get(i));
            more.values.add(curr.values.get(i+min));
        }
        for(int i=0;i<curr.children.size()/2;i++){//distributing curr's children; distributing children won't work if the root node is a leaf b/c children.size() would be 0
            less.children.add(curr.children.get(i));
            more.children.add(curr.children.get(i+min));
        }
        less.leaf=curr.leaf;
        more.leaf=curr.leaf;
        ascend.children.add(less);
        ascend.children.add(more);
        ascend.leaf=false;
        this.root=ascend;
        
        return;
    }
    //if it is not a root node:
    p.children.remove(index);
    p.add(curr.values.get(curr.values.size()/2));
    for(int i=0;i<curr.values.size()/2;i++){
        less.values.add(curr.values.get(i));
        more.values.add(curr.values.get(i+min));
    }
    for(int i=0;i<curr.children.size()/2;i++){//distributing curr's children
            less.children.add(curr.children.get(i));
            more.children.add(curr.children.get(i+min));
    }
    more.leaf=curr.leaf;
    less.leaf=curr.leaf;
    p.children.add(index,more);
    p.children.add(index,less);

    
    
    
}
//--------------------------------------------------------------------------------


    
    public void addAll(Collection<E> elements) throws OperationNotSupportedException {
        for (E e : elements) this.add(e);
    }

    public void show() {
        String nodesep = " ";
        Queue<Node> queue1 = new LinkedList<>();
        Queue<Node> queue2 = new LinkedList<>();
        queue1.add(root); /* root of the tree being added */
        while (true) {

            while (!queue1.isEmpty()) {
                Node node = queue1.poll();
                System.out.printf("%s%s", node.toString(), nodesep);
                if (!node.children.isEmpty())
                    queue2.addAll(node.children);
                }

            System.out.printf("%n");

            if (queue2.isEmpty())
                break;
            else {
                queue1 = queue2;
                queue2 = new LinkedList<>();
            }
        }   
    }
    public static void main(String[] args) throws OperationNotSupportedException {
        BTree<Integer> tree = new BTree<>(3); /* minimum degree is 3 */
        tree.addAll(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 11,
        12, 22, 19, 25, 100, 88, 64, 65, 16));
        tree.show();
    }
    
}