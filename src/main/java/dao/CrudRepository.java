package dao;

import java.util.List;

public interface CrudRepository<T> {
    boolean tambah(T obj);
    List<T> tampilkanSemua();
    boolean ubah(T obj);
    boolean hapus(int id);
}