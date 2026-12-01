package cat.esliceu.practica1.repo;

import cat.esliceu.practica1.model.Drawing;
import cat.esliceu.practica1.model.User;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class DrawingRepoImp implements DrawingRepo{
    private Map<Integer, Drawing> mapDrawings = new HashMap<>();
    private int id = 1;
    @Override
    public void save(Drawing dibuix) {
        if (dibuix.getId() == 0) {
            dibuix.setId(id);
            id++;
        }
        mapDrawings.put(dibuix.getId(), dibuix);
    }

    @Override
    public Drawing findById(int id) {
        return mapDrawings.get(id);
    }

    @Override
    public List<Drawing> findAll() {
        return new ArrayList<>(mapDrawings.values());
    }

    @Override
    public List<Drawing> findByUser(User usuari) {
        List<Drawing> DrawingsPerUser = new ArrayList<>();
        for (Drawing dibuigActual : mapDrawings.values()) {
            if (dibuigActual.getUsuari().equals(usuari)){
                DrawingsPerUser.add(dibuigActual);
            }
        }
        return DrawingsPerUser;
    }

    @Override
    public void delete(int id) {
        mapDrawings.remove(id);
    }
}
