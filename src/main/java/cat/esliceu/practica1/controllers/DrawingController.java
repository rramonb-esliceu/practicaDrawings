package cat.esliceu.practica1.controllers;

import cat.esliceu.practica1.model.Drawing;
import cat.esliceu.practica1.model.Permis;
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
    public String showDashboard(@RequestParam (required = false, defaultValue = "false")boolean soloMeus, HttpSession session, Model model){
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuariActual", username);
        model.addAttribute("llistaDibuixos",drawingService.mostrarDibuixos(username, soloMeus));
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

    @GetMapping("/paperera")
    public String paperera(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuariActual", username);
        model.addAttribute("llistaDibuixos", drawingService.mostrarPaperera(username));
        return "paperera";
    }

    @PostMapping("/paperera/restaura/{id}")
    public String restaurar(@PathVariable int id, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        drawingService.restaurarDibuix(id, username);
        return "redirect:/paperera";
    }

    @PostMapping("/paperera/elimina/{id}")
    public String eliminarDefinitivament(@PathVariable int id, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        drawingService.eliminarDefinitivament(id, username);
        return "redirect:/paperera";
    }

    @PostMapping("/llista/share/{id}")
    public String compartir(@PathVariable int id, @RequestParam String username, @RequestParam Permis permis, HttpSession session) {
        String owner = (String) session.getAttribute("username");
        if (owner == null) {
            return "redirect:/login";
        }
        drawingService.compartir(id, owner, username, permis);
        return "redirect:/llista";
    }

    @PostMapping("/llista/public/{id}")
    public String canviarPublic(@PathVariable int id, @RequestParam boolean isPublic, HttpSession session) {
        String owner = (String) session.getAttribute("username");
        if (owner == null) {
            return "redirect:/login";
        }
        drawingService.canviarPublic(id, owner, isPublic);
        return "redirect:/llista";
    }

    @PostMapping("/llista/copia/{id}")
    public String copiar(@PathVariable int id, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        drawingService.copiarDibuix(id, username);
        return "redirect:/llista";
    }
}
