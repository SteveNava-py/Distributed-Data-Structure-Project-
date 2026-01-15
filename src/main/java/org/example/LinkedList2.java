package org.example;

import java.io.*;
import java.util.Objects;

/**
 * Marian Zaki (COSC 2454)
 * As a group, we extended our previous LinkedList to support ,
 * meaning we can now commit and rollback changes made to the list. This is especially useful
 * in distributed systems where consistency is key.
 */
public class LinkedList2<T> implements Serializable {
    private Node currentHead;
    public int size;
    private static final String DATA_FILE = "list2_data.txt";  // Single file used for commit/rollback

    private class Node implements Serializable {
        T data;
        Node next;

        Node(T data) { this.data = data; }
        Node(T data, Node next) { this.data = data; this.next = next; }
    }

    public LinkedList2() {
        this.currentHead = null;
        this.size = 0;
    }

    public void add(T value) {
        Node newNode = new Node(value);
        if (currentHead == null) {
            currentHead = newNode;
        } else {
            Node ptr = currentHead;
            while (ptr.next != null) ptr = ptr.next;
            ptr.next = newNode;
        }
        size++;
    }

    public void delete(int index) {
        if (index < 0 || index >= size) return;
        if (index == 0) {
            currentHead = currentHead.next;
        } else {
            Node ptr = currentHead;
            for (int i = 0; i < index - 1; i++) ptr = ptr.next;
            ptr.next = ptr.next.next;
        }
        size--;
    }

    public void insert(int index, T value) {
        if (index < 0 || index > size) throw new IndexOutOfBoundsException("Invalid index");
        if (index == 0) {
            currentHead = new Node(value, currentHead);
        } else {
            Node ptr = currentHead;
            for (int i = 0; i < index - 1; i++) ptr = ptr.next;
            ptr.next = new Node(value, ptr.next);
        }
        size++;
    }

    public void commit() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(this);
        } catch (IOException e) {
            System.out.println("Commit failed: " + e.getMessage());
        }
    }

    public LinkedList2<T> rollback() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            return (LinkedList2<T>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Rollback failed: " + e.getMessage());
            return this;
        }
    }

    public String toString() {
        if (currentHead == null) return "[]";
        StringBuilder sb = new StringBuilder("[");
        Node ptr = currentHead;
        while (ptr.next != null) {
            sb.append(ptr.data).append(", ");
            ptr = ptr.next;
        }
        sb.append(ptr.data).append("]");
        return sb.toString();
    }
}
