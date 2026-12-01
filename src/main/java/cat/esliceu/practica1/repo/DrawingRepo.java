package cat.esliceu.practica1.repo;

import cat.esliceu.practica1.model.Drawing;
import cat.esliceu.practica1.model.User;

import java.util.List;

public interface DrawingRepo {
    void save(Drawing dibuix);
    Drawing findById(int id);
    List<Drawing> findAll();
    List<Drawing> findByUser(User usuari);
    void delete(int id);
}
