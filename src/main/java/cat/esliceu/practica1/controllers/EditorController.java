package cat.esliceu.practica1.controllers;

import cat.esliceu.practica1.model.Drawing;
import cat.esliceu.practica1.service.EditorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class EditorController {
    @Autowired
    EditorService editorService;
    @GetMapping("/editor/nou")
    public String nouDibuix(HttpSession session, Model model){
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        model.addAttribute("esPropietari", true);
        model.addAttribute("id", 0);
        return "editor";
    }
    @GetMapping("/editor/{id}")
    public String editarDibuix(@PathVariable int id, HttpSession session, Model model){
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        Drawing dibuix = editorService.obtenirDibuix(id);
        if (dibuix == null){
            return "redirect:/llista";
        }
        boolean esPropietari = username.equals(dibuix.getUsuari().getUsername());
        model.addAttribute("esPropietari", esPropietari);
        model.addAttribute("dibuix", dibuix);
        model.addAttribute("id", dibuix.getId());
        return "editor";
    }
    @PostMapping("/editor/desa")
    public String desarDibuix(HttpSession session, @RequestParam int id, @RequestParam String nom, @RequestParam int amplada, @RequestParam int alcada, @RequestParam String formes){
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        editorService.desarDibuix(id, username, nom, amplada, alcada, formes);
        return "redirect:/llista";


    }
}
