package cat.esliceu.practica1.controllers;

import cat.esliceu.practica1.model.Drawing;
import cat.esliceu.practica1.service.DrawingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class DrawingController {

    @Autowired
    DrawingService drawingService;

    @GetMapping("/llista")
    public String showDashboard(@RequestParam (required = false, defaultValue = "true")boolean seeAll, HttpSession session, Model model){
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        List<Drawing> elsMeusDibuixos = drawingService.mostrarDibuixos(username, seeAll);
        model.addAttribute("usuariActual", username);
        model.addAttribute("llistaDibuixos",elsMeusDibuixos);
        return "llista";
    };

    @PostMapping("/llista/delete/{id}")
    public String esborrarDrawing(@PathVariable int id, HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        drawingService.borrarDibuix(id,username);
        return "redirect:/llista";
    }

}
