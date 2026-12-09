package cat.esliceu.practica1.controllers;

import cat.esliceu.practica1.model.Access;
import cat.esliceu.practica1.model.Drawing;
import cat.esliceu.practica1.service.EditorService;
import cat.esliceu.practica1.service.PermissionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    @Autowired
    PermissionService permissionService;

    @GetMapping("/editor/nou")
    public String nouDibuix(HttpSession session, Model model){
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        model.addAttribute("esPropietari", true);
        model.addAttribute("potEscriure", true);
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
        Access access = permissionService.accessFor(dibuix, username);
        if (access == Access.NONE || dibuix.isInTrash()) {
            return "redirect:/llista";
        }
        model.addAttribute("esPropietari", access == Access.OWNER);
        model.addAttribute("potEscriure", access == Access.OWNER || access == Access.WRITE);
        model.addAttribute("dibuix", dibuix);
        model.addAttribute("id", dibuix.getId());
        model.addAttribute("versions", editorService.obtenirVersions(id, username));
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

    @PostMapping("/editor/autodesa")
    public ResponseEntity<String> autodesarDibuix(HttpSession session, @RequestParam int id, @RequestParam String nom, @RequestParam int amplada, @RequestParam int alcada, @RequestParam String formes){
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("");
        }
        int idDesat = editorService.desarDibuix(id, username, nom, amplada, alcada, formes);
        if (idDesat == 0) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("");
        }
        return ResponseEntity.ok(String.valueOf(idDesat));
    }

    @PostMapping("/editor/{id}/versio/{versionId}/restaura")
    public String restaurarVersio(@PathVariable int id, @PathVariable int versionId, HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        editorService.restaurarVersio(id, versionId, username);
        return "redirect:/editor/" + id;
    }
}
