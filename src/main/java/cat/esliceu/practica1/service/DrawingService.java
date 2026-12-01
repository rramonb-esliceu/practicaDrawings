package cat.esliceu.practica1.service;

import cat.esliceu.practica1.model.Drawing;
import cat.esliceu.practica1.model.User;
import cat.esliceu.practica1.repo.DrawingRepo;
import cat.esliceu.practica1.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DrawingService {
    @Autowired
    DrawingRepo drawingRepo;

    @Autowired
    UserRepo userRepo;

    public List<Drawing> mostrarDibuixos(String username, boolean seAll){
        List<Drawing> dibuixosPerMostrar = drawingRepo.findAll();
        if (seAll) {
            return dibuixosPerMostrar;
        }
        List<Drawing> resultat = new ArrayList<>();
        for (int i = 0; i < dibuixosPerMostrar.size(); i++) {
            if (dibuixosPerMostrar.get(i).getUsuari().getUsername().equals(username)){
                resultat.add(dibuixosPerMostrar.get(i));
            }
        }
        return resultat;
    }
    public void borrarDibuix(int id, String username){
        Drawing dibuixPerBorrar = drawingRepo.findById(id);
        if (dibuixPerBorrar != null && username.equals(dibuixPerBorrar.getUsuari().getUsername())){
            drawingRepo.delete(id);
        }
    }
}
