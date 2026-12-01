package cat.esliceu.practica1.service;

import cat.esliceu.practica1.model.Drawing;
import cat.esliceu.practica1.model.User;
import cat.esliceu.practica1.repo.DrawingRepo;
import cat.esliceu.practica1.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EditorService {
    @Autowired
    DrawingRepo drawingRepo;
    @Autowired
    UserRepo userRepo;

    public Drawing obtenirDibuix(int id){
        Drawing dibuix = drawingRepo.findById(id);
        if (dibuix != null) {
            return dibuix;
        }
        return null;
    }
    public void desarDibuix(int id, String username, String nom, int amplada, int alcada, String formes){
        List<String> formesList = new ArrayList<>();
        if (!formes.isEmpty()){
            String[] formesArray = formes.split("###");
            for (int i = 0; i < formesArray.length; i++) {
                formesList.add(formesArray[i]);
            }
        }
        LocalDateTime data = LocalDateTime.now();
        if (id == 0){
            User u = userRepo.findByUsername(username);
            Drawing nouDibuix = new Drawing(id, nom, data, data, u, formesList, amplada, alcada);
            drawingRepo.save(nouDibuix);
        } else {
            Drawing dibuixEditat =  drawingRepo.findById(id);
            if (dibuixEditat != null && username.equals(dibuixEditat.getUsuari().getUsername())){
                dibuixEditat.setNom(nom);
                dibuixEditat.setAmplada(amplada);
                dibuixEditat.setAlcada(alcada);
                dibuixEditat.setFormes(formesList);
                dibuixEditat.setDataModificacio(data);
                drawingRepo.save(dibuixEditat);
            }

        }

    }
}
